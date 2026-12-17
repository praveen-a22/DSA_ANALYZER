import axiosInstance from './axiosInstance';

export const problemApi = {
  getProblems: async (params = {}) => {
    const response = await axiosInstance.get('/problems', { params });
    return response.data;
  },

  getProblem: async (idOrSlug) => {
    const response = await axiosInstance.get(`/problems/${idOrSlug}`);
    return response.data;
  },

  createProblem: async (data) => {
    const response = await axiosInstance.post('/problems', data);
    return response.data;
  },

  updateProblem: async (id, data) => {
    const response = await axiosInstance.put(`/problems/${id}`, data);
    return response.data;
  },

  deleteProblem: async (id) => {
    const response = await axiosInstance.delete(`/problems/${id}`);
    return response.data;
  },

  addTestCases: async (id, testCases) => {
    const response = await axiosInstance.post(`/problems/${id}/testcases`, testCases);
    return response.data;
  },
};
