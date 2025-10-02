import axios from 'axios';
import type { License, LoginRequest, LoginResponse, CompanyLocation, ComparisonResponse } from '../types';

const api = axios.create({
  baseURL: '/api',
});

api.interceptors.request.use((config) => {
  const token = localStorage.getItem('token');
  if (token) {
    config.headers.Authorization = `Bearer ${token}`;
  }
  return config;
});

export const authService = {
  login: (credentials: LoginRequest) =>
    api.post<LoginResponse>('/auth/login', credentials),

  logout: () => {
    localStorage.removeItem('token');
    localStorage.removeItem('user');
  },

  getUser: () => {
    const user = localStorage.getItem('user');
    return user ? JSON.parse(user) : null;
  },

  setUser: (user: any) => {
    localStorage.setItem('user', JSON.stringify(user));
  }
};

export const licenseService = {
  getAll: (params?: { type?: string; companyName?: string; expiringSoon?: boolean }) =>
    api.get<License[]>('/licenses', { params }),

  getById: (id: number) =>
    api.get<License>(`/licenses/${id}`),

  create: (license: License) =>
    api.post<License>('/licenses', license),

  update: (id: number, license: License) =>
    api.put<License>(`/licenses/${id}`, license),

  delete: (id: number) =>
    api.delete(`/licenses/${id}`),

  adjustFee: (id: number, percentage: number) =>
    api.post<License>(`/licenses/${id}/adjust-application-fee`, { percentage }),

  getYearsBeforeExpiry: (id: number) =>
    api.get<{ years: number }>(`/licenses/${id}/years-before-expiry`),

  compare: (idA: number, idB: number) =>
    api.post<ComparisonResponse>('/licenses/compare', { idA, idB })
};

export const companyService = {
  getLocations: () =>
    api.get<CompanyLocation[]>('/companies/locations')
};

export const reportService = {
  download: async (format: 'pdf' | 'docx' | 'csv' | 'xlsx') => {
    const response = await api.get(`/reports/${format}`, {
      responseType: 'blob'
    });

    const url = window.URL.createObjectURL(new Blob([response.data]));
    const link = document.createElement('a');
    link.href = url;
    link.setAttribute('download', `licenses_report.${format}`);
    document.body.appendChild(link);
    link.click();
    link.remove();
  }
};

export default api;
