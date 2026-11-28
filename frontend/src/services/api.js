import axios from 'axios';

const BASE = import.meta.env.VITE_API_BASE_URL || '';

export const api = axios.create({
  baseURL: `${BASE}/api`,
  timeout: 30000,
  headers: { 'Content-Type': 'application/json' },
});

// Attach JWT token to every request
api.interceptors.request.use(config => {
  const token = localStorage.getItem('cqa_token');
  if (token) config.headers.Authorization = `Bearer ${token}`;
  return config;
});

// Global error handler
api.interceptors.response.use(
  r => r,
  err => {
    const msg = err.response?.data?.error || err.response?.data?.message || err.message || 'Request failed';
    return Promise.reject(new Error(msg));
  }
);

// ─── Auth ─────────────────────────────────────────────────────────────────────
export const authApi = {
  login:  data => api.post('/auth/login', data),
  signup: data => api.post('/auth/signup', data),
  me:     ()   => api.get('/auth/me'),
};

// ─── Health ──────────────────────────────────────────────────────────────────
export const healthApi = {
  status: () => api.get('/health/status'),
  ping:   () => api.get('/health/ping'),
};

// ─── Patients ─────────────────────────────────────────────────────────────────
export const patientApi = {
  list:            (page=0, size=20, search='') => api.get('/patients', { params:{page,size,search:search||undefined} }),
  get:             id  => api.get(`/patients/${id}`),
  overview:        id  => api.get(`/patients/${id}/overview`),
  history:         id  => api.get(`/patients/${id}/history`),
  encounters:      (id,page=0,size=20) => api.get(`/patients/${id}/encounters`,{params:{page,size}}),
  conditions:      (id,page=0,size=50) => api.get(`/patients/${id}/conditions`,{params:{page,size}}),
  medications:     (id,page=0,size=50) => api.get(`/patients/${id}/medications`,{params:{page,size}}),
  observations:    (id,page=0,size=100)=> api.get(`/patients/${id}/observations`,{params:{page,size}}),
  procedures:      (id,page=0,size=50) => api.get(`/patients/${id}/procedures`,{params:{page,size}}),
  allergies:       id  => api.get(`/patients/${id}/allergies`),
  timeline:        (id,from,to)  => api.get(`/patients/${id}/timeline`,{params:{from:from||undefined,to:to||undefined}}),
  labTrend:        (id,name)     => api.get(`/patients/${id}/lab-trends`,{params:{observationName:name}}),
  labTypes:        id  => api.get(`/patients/${id}/lab-types`),
  contradictions:  id  => api.get(`/patients/${id}/contradictions`),
  detectContradictions: id => api.post(`/patients/${id}/contradictions/detect`),
  ask:             (id,question,maxEvidence=10) => api.post(`/patients/${id}/ask`,{question,maxEvidence}),
  documents:       id  => api.get(`/patients/${id}/documents`),
  uploadDocument:  (id,form) => api.post(`/patients/${id}/documents/upload`,form,{headers:{'Content-Type':'multipart/form-data'}}),
  buildEvidence:   id  => api.post(`/patients/${id}/evidence/build`),
};

// ─── Import ───────────────────────────────────────────────────────────────────
export const importApi = {
  start:  dir => api.post('/import/synthea',{csvDirectory:dir}),
  status: ()  => api.get('/import/status'),
  job:    id  => api.get(`/import/status/${id}`),
};

// ─── Evidence ─────────────────────────────────────────────────────────────────
export const evidenceApi = {
  get: id => api.get(`/evidence/${id}`),
};

// ─── Evaluation ───────────────────────────────────────────────────────────────
export const evalApi = {
  run:        pid => api.post(`/evaluation/run/${pid}`),
  results:    pid => api.get(`/evaluation/results/${pid}`),
  allResults: ()  => api.get('/evaluation/results'),
};

export default api;
