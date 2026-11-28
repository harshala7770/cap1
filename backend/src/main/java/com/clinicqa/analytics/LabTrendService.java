package com.clinicqa.analytics;

import com.clinicqa.dto.LabTrendDTO;
import com.clinicqa.repository.ObservationRepository;
import com.clinicqa.service.PatientService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
@Transactional(readOnly = true)
public class LabTrendService {

    private final ObservationRepository observationRepository;
    private final PatientService patientService;

    /**
     * Calculates the trend for a named lab/observation type for a given patient.
     *
     * @param patientId       the patient ID
     * @param observationName the description/name of the observation (e.g. "Hemoglobin")
     * @return a {@link LabTrendDTO} with data points and trend direction
     */
    public LabTrendDTO getLabTrend(Long patientId, String observationName) {
        patientService.validatePatientExists(patientId);

        var observations = observationRepository
            .findByPatientIdAndDescriptionOrderByDate(patientId, observationName);

        if (observations.isEmpty()) {
            return LabTrendDTO.builder()
                .observationName(observationName)
                .hasTrend(false)
                .trend("INSUFFICIENT_DATA")
                .message("No measurements found for '" + observationName + "'")
                .build();
        }

        // Build numeric data points
        List<LabTrendDTO.DataPoint> dataPoints = observations.stream()
            .filter(o -> o.getObservationValueNumeric() != null)
            .map(o -> LabTrendDTO.DataPoint.builder()
                .date(o.getObservationDate())
                .value(o.getObservationValueNumeric())
                .rawValue(o.getObservationValue())
                .unit(o.getUnit())
                .build())
            .collect(Collectors.toList());

        String unit = observations.isEmpty() ? null : observations.get(0).getUnit();

        if (dataPoints.size() < 2) {
            return LabTrendDTO.builder()
                .observationName(observationName)
                .unit(unit)
                .dataPoints(dataPoints)
                .hasTrend(false)
                .trend("INSUFFICIENT_DATA")
                .message("Only " + dataPoints.size() + " numeric measurement(s) found. Need at least 2 to show a trend.")
                .firstValue(dataPoints.isEmpty() ? null : dataPoints.get(0).getValue())
                .build();
        }

        double firstValue = dataPoints.get(0).getValue();
        double lastValue = dataPoints.get(dataPoints.size() - 1).getValue();
        double absoluteChange = lastValue - firstValue;

        Double percentageChange = null;
        if (firstValue != 0.0) {
            percentageChange = (absoluteChange / Math.abs(firstValue)) * 100.0;
        }

        // Classify trend direction
        String trend;
        if (Math.abs(absoluteChange) < 0.001) {
            trend = "STABLE";
        } else if (absoluteChange > 0) {
            trend = "INCREASING";
        } else {
            trend = "DECREASING";
        }

        return LabTrendDTO.builder()
            .observationName(observationName)
            .unit(unit)
            .dataPoints(dataPoints)
            .firstValue(firstValue)
            .lastValue(lastValue)
            .absoluteChange(absoluteChange)
            .percentageChange(percentageChange)
            .trend(trend)
            .hasTrend(true)
            .message(dataPoints.size() + " measurements from " +
                dataPoints.get(0).getDate().toLocalDate() + " to " +
                dataPoints.get(dataPoints.size() - 1).getDate().toLocalDate())
            .build();
    }

    /**
     * Returns all distinct observation/lab names available for a patient.
     */
    public List<String> getAvailableLabTypes(Long patientId) {
        patientService.validatePatientExists(patientId);
        return observationRepository.findDistinctDescriptionsByPatientId(patientId);
    }
}
