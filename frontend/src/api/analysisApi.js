import axiosInstance from './axiosInstance';

export const analysisApi = {
  analyzeSubmission: async (submissionId) => {
    const response = await axiosInstance.post(`/submissions/${submissionId}/analyze`);
    return response.data;
  },

  getSubmissionAnalysis: async (submissionId) => {
    const response = await axiosInstance.get(`/submissions/${submissionId}/analysis`);
    return response.data;
  },
};
