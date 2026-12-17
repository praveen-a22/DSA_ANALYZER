import axiosInstance from './axiosInstance';

export const dashboardApi = {
  getDashboardStats: async () => {
    const response = await axiosInstance.get('/dashboard/stats');
    return response.data;
  },
};
