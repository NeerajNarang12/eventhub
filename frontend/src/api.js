import axios from 'axios';

const api = axios.create({ baseURL: import.meta.env.VITE_API_URL || '/api' });

api.interceptors.request.use((config) => {
  const token = localStorage.getItem('token');
  if (token) config.headers.Authorization = `Bearer ${token}`;
  return config;
});

export const msg = (e) => e.response?.data?.message || (e.response?.status === 403 ? 'Please log in first' : 'Something went wrong');

export default api;
