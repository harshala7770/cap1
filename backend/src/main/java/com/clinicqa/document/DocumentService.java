package com.clinicqa.document;

import com.clinicqa.dto.MedicalDocumentDTO;
import com.clinicqa.entity.EvidenceChunk;
import com.clinicqa.entity.MedicalDocument;
import com.clinicqa.entity.Patient;
import com.clinicqa.exception.ResourceNotFoundException;
import com.clinicqa.repository.EvidenceChunkRepository;
import com.clinicqa.repository.MedicalDocumentRepository;
import com.clinicqa.service.PatientService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.text.PDFTextStripper;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
public class DocumentService {

    private final MedicalDocumentRepository documentRepository;
    private final EvidenceChunkRepository evidenceChunkRepository;
    private final PatientService patientService;

    @Value("${app.upload.directory:./uploads}")
    private String uploadDir;

    private static final long MAX_FILE_SIZE_BYTES = 50L * 1024 * 1024; // 50MB
    private static final List<String> ALLOWED_TYPES = List.of("application/pdf", "text/plain");
    private static final int CHUNK_SIZE = 500; // characters per evidence chunk

    @Transactional
    public MedicalDocumentDTO uploadDocument(Long patientId, MultipartFile file, String documentType, LocalDate documentDate) {
        Patient patient = patientService.findPatientOrThrow(patientId);

        // Validate file
        validateFile(file);

        // Sanitize filename
        String originalFilename = sanitizeFilename(file.getOriginalFilename());
        String storedFilename = UUID.randomUUID() + "_" + originalFilename;

        // Ensure upload directory exists
        Path uploadPath = Paths.get(uploadDir, String.valueOf(patientId));
        try {
            Files.createDirectories(uploadPath);
        } catch (IOException ex) {
            throw new RuntimeException("Could not create upload directory: " + ex.getMessage());
        }

        // Save file to disk
        Path filePath = uploadPath.resolve(storedFilename);
        try (InputStream is = file.getInputStream()) {
            Files.copy(is, filePath, StandardCopyOption.REPLACE_EXISTING);
        } catch (IOException ex) {
            throw new RuntimeException("Failed to store file: " + ex.getMessage());
        }

        // Create document record
        MedicalDocument doc = MedicalDocument.builder()
            .patient(patient)
            .filename(storedFilename)
            .originalFilename(originalFilename)
            .documentType(documentType != null ? documentType : "Clinical Document")
            .documentDate(documentDate)
            .fileSize(file.getSize())
            .mimeType(file.getContentType())
            .status(MedicalDocument.DocumentStatus.UPLOADED)
            .build();

        doc = documentRepository.save(doc);

        // Trigger async processing
        processDocumentAsync(doc.getId(), filePath.toString());

        return toDTO(doc);
    }

    @Async
    @Transactional
    public void processDocumentAsync(Long documentId, String filePath) {
        MedicalDocument doc = documentRepository.findById(documentId).orElse(null);
        if (doc == null) return;

        try {
            doc.setStatus(MedicalDocument.DocumentStatus.PROCESSING);
            documentRepository.save(doc);

            String text = extractText(filePath, doc.getMimeType());

            if (text == null || text.isBlank()) {
                doc.setStatus(MedicalDocument.DocumentStatus.FAILED);
                doc.setErrorMessage("No text could be extracted from the document.");
            } else {
                doc.setExtractedText(text);
                doc.setStatus(MedicalDocument.DocumentStatus.PROCESSED);
                doc.setProcessedDate(LocalDateTime.now());

                // Chunk and store evidence
                storeDocumentChunks(doc, text);
            }
        } catch (Exception ex) {
            log.error("Document processing failed for doc {}: {}", documentId, ex.getMessage());
            doc.setStatus(MedicalDocument.DocumentStatus.FAILED);
            doc.setErrorMessage("Processing error: " + ex.getMessage());
        }

        documentRepository.save(doc);
    }

    private String extractText(String filePath, String mimeType) throws IOException {
        if ("application/pdf".equals(mimeType)) {
            try (PDDocument pdfDoc = org.apache.pdfbox.Loader.loadPDF(new java.io.File(filePath))) {
                PDFTextStripper stripper = new PDFTextStripper();
                return stripper.getText(pdfDoc);
            } catch (Exception ex) {
                log.warn("PDFBox extraction failed: {}", ex.getMessage());
                return null;
            }
        } else {
            return Files.readString(Paths.get(filePath));
        }
    }

    private void storeDocumentChunks(MedicalDocument doc, String text) {
        // Delete old chunks for this document
        evidenceChunkRepository.deleteByPatientIdAndSourceDocumentId(
            doc.getPatient().getId(), doc.getId());

        List<EvidenceChunk> chunks = new ArrayList<>();
        // Split text into chunks
        int start = 0;
        while (start < text.length()) {
            int end = Math.min(start + CHUNK_SIZE, text.length());
            // Try to end at sentence boundary
            if (end < text.length()) {
                int lastPeriod = text.lastIndexOf('.', end);
                if (lastPeriod > start + 100) end = lastPeriod + 1;
            }

            String chunkText = text.substring(start, end).trim();
            if (!chunkText.isBlank()) {
                chunks.add(EvidenceChunk.builder()
                    .patient(doc.getPatient())
                    .chunkText(chunkText)
                    .recordType("DOCUMENT")
                    .sourceDocumentId(doc.getId())
                    .sourceDocumentName(doc.getOriginalFilename())
                    .recordDate(doc.getDocumentDate())
                    .build());
            }
            start = end;
        }
        evidenceChunkRepository.saveAll(chunks);
        log.info("Stored {} chunks for document {}", chunks.size(), doc.getId());
    }

    @Transactional(readOnly = true)
    public List<MedicalDocumentDTO> getPatientDocuments(Long patientId) {
        patientService.validatePatientExists(patientId);
        return documentRepository.findByPatientIdOrderByUploadDateDesc(patientId)
            .stream().map(this::toDTO).collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public MedicalDocumentDTO getDocumentById(Long documentId, Long patientId) {
        patientService.validatePatientExists(patientId);
        MedicalDocument doc = documentRepository.findById(documentId)
            .filter(d -> d.getPatient().getId().equals(patientId))
            .orElseThrow(() -> new ResourceNotFoundException("Document not found for this patient"));
        return toDTO(doc);
    }

    private void validateFile(MultipartFile file) {
        if (file == null || file.isEmpty()) {
            throw new IllegalArgumentException("File cannot be empty");
        }
        if (file.getSize() > MAX_FILE_SIZE_BYTES) {
            throw new IllegalArgumentException("File size exceeds maximum of 50MB");
        }
        String contentType = file.getContentType();
        if (contentType == null || !ALLOWED_TYPES.contains(contentType)) {
            throw new IllegalArgumentException("Only PDF and plain text files are allowed");
        }
    }

    private String sanitizeFilename(String filename) {
        if (filename == null) return "document.bin";
        // Remove path traversal
        String name = Paths.get(filename).getFileName().toString();
        // Replace unsafe chars
        name = name.replaceAll("[^a-zA-Z0-9._-]", "_");
        return name.length() > 200 ? name.substring(0, 200) : name;
    }

    private MedicalDocumentDTO toDTO(MedicalDocument doc) {
        return MedicalDocumentDTO.builder()
            .id(doc.getId())
            .patientId(doc.getPatient().getId())
            .originalFilename(doc.getOriginalFilename())
            .documentType(doc.getDocumentType())
            .documentDate(doc.getDocumentDate())
            .status(doc.getStatus() != null ? doc.getStatus().name() : null)
            .fileSize(doc.getFileSize())
            .uploadDate(doc.getUploadDate())
            .processedDate(doc.getProcessedDate())
            .errorMessage(doc.getErrorMessage())
            .build();
    }
}
