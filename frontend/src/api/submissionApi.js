import axiosInstance from './axiosInstance';

export const submissionApi = {
  createSubmission: async (payload) => {
    const response = await axiosInstance.post('/submissions', payload);
    return response.data;
  },

  getSubmissions: async (params = {}) => {
    const queryParams = new URLSearchParams();
    if (params.page !== undefined) queryParams.append('page', params.page);
    if (params.size !== undefined) queryParams.append('size', params.size);
    if (params.problemId) queryParams.append('problemId', params.problemId);
    if (params.status && params.status !== 'ALL') queryParams.append('status', params.status);
    if (params.dateFrom) queryParams.append('dateFrom', params.dateFrom);
    if (params.dateTo) queryParams.append('dateTo', params.dateTo);
    if (params.sort) queryParams.append('sort', params.sort);

    const qs = queryParams.toString();
    const url = qs ? `/submissions?${qs}` : '/submissions';
    const response = await axiosInstance.get(url);
    return response.data;
  },

  getSubmissionById: async (id) => {
    const response = await axiosInstance.get(`/submissions/${id}`);
    return response.data;
  },
};
