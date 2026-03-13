import axios from 'axios';

const API_URL = process.env.REACT_APP_API_URL || 'http://localhost:8080/api';

const authConfig = (token) => ({
  headers: {
    Authorization: `Basic ${token}`
  }
});

export const login = async (credentials) => {
  const response = await axios.post(`${API_URL}/auth/login`, credentials);
  return response.data;
};

export const getTasks = async (token) => {
  const response = await axios.get(`${API_URL}/tasks`, authConfig(token));
  return response.data;
};

export const createTask = async (token, payload) => {
  const response = await axios.post(`${API_URL}/tasks`, payload, authConfig(token));
  return response.data;
};

export const approveTask = async (token, taskId) => {
  const response = await axios.put(`${API_URL}/tasks/${taskId}/approve`, {}, authConfig(token));
  return response.data;
};

export const rejectTask = async (token, taskId) => {
  const response = await axios.put(`${API_URL}/tasks/${taskId}/reject`, {}, authConfig(token));
  return response.data;
};

export const getUsers = async (token) => {
  const response = await axios.get(`${API_URL}/users`, authConfig(token));
  return response.data;
};

export const exportTasks = async (token) => {
  const response = await axios.get(`${API_URL}/tasks/export`, {
    ...authConfig(token),
    responseType: 'blob'
  });
  return response.data;
};
