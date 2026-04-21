import api from './api';

export const borrowService = {
  borrow: (bookId)        => api.post(`/borrow/${bookId}`),
  returnBook: (recordId)  => api.put(`/borrow/return/${recordId}`),
  myHistory: ()           => api.get('/borrow/my-history'),
  allRecords: ()          => api.get('/borrow/all'),
  overdue: ()             => api.get('/borrow/overdue'),
};

export const adminService = {
  getStats: ()            => api.get('/admin/stats'),
  getMembers: ()          => api.get('/admin/members'),
};
