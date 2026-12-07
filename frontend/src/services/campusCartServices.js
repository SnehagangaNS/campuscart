import api from './api';

export const authService = {
  register: (payload) => api.post('/auth/register', payload).then((r) => r.data),
  login: (payload) => api.post('/auth/login', payload).then((r) => r.data),
};

export const studentService = {
  getProfile: () => api.get('/students/me').then((r) => r.data),
  updateProfile: (payload) => api.put('/students/me', payload).then((r) => r.data),
};

export const categoryService = {
  getAll: () => api.get('/categories').then((r) => r.data),
};

export const productService = {
  search: (params) => api.get('/products', { params }).then((r) => r.data),
  getFeatured: () => api.get('/products/featured').then((r) => r.data),
  getRecent: () => api.get('/products/recent').then((r) => r.data),
  getRecommended: () => api.get('/products/recommended').then((r) => r.data),
  getMyListings: () => api.get('/products/my-listings').then((r) => r.data),
  getById: (id) => api.get(`/products/${id}`).then((r) => r.data),
  create: (productData, files) => {
    const formData = new FormData();
    formData.append('product', new Blob([JSON.stringify(productData)], { type: 'application/json' }));
    files.forEach((file) => formData.append('images', file));
    return api.post('/products', formData).then((r) => r.data);
  },
  update: (id, productData, files = []) => {
    const formData = new FormData();
    formData.append('product', new Blob([JSON.stringify(productData)], { type: 'application/json' }));
    files.forEach((file) => formData.append('images', file));
    return api.put(`/products/${id}`, formData).then((r) => r.data);
  },
  markSold: (id) => api.patch(`/products/${id}/sold`).then((r) => r.data),
  remove: (id) => api.delete(`/products/${id}`),
};

export const wishlistService = {
  getAll: () => api.get('/wishlist').then((r) => r.data),
  add: (productId) => api.post(`/wishlist/${productId}`).then((r) => r.data),
  remove: (productId) => api.delete(`/wishlist/${productId}`),
};

export const chatService = {
  getConversations: () => api.get('/conversations').then((r) => r.data),
  startOrGet: (payload) => api.post('/conversations', payload).then((r) => r.data),
  getMessages: (conversationId) => api.get(`/conversations/${conversationId}/messages`).then((r) => r.data),
  sendMessage: (conversationId, content) =>
    api.post(`/conversations/${conversationId}/messages`, { content }).then((r) => r.data),
};

export const purchaseRequestService = {
  create: (payload) => api.post('/purchase-requests', payload).then((r) => r.data),
  getAll: (type = 'sent') => api.get('/purchase-requests', { params: { type } }).then((r) => r.data),
  accept: (id, note) => api.put(`/purchase-requests/${id}/accept`, { note }).then((r) => r.data),
  reject: (id, note) => api.put(`/purchase-requests/${id}/reject`, { note }).then((r) => r.data),
  cancel: (id, note) => api.put(`/purchase-requests/${id}/cancel`, { note }).then((r) => r.data),
};

export const meetupService = {
  propose: (payload) => api.post('/meetups', payload).then((r) => r.data),
  getAll: () => api.get('/meetups').then((r) => r.data),
  update: (id, payload) => api.put(`/meetups/${id}`, payload).then((r) => r.data),
  confirm: (id) => api.put(`/meetups/${id}/confirm`).then((r) => r.data),
};

export const transactionService = {
  getAll: () => api.get('/transactions').then((r) => r.data),
  confirm: (id) => api.put(`/transactions/${id}/confirm`).then((r) => r.data),
};

export const reportService = {
  submit: (payload) => api.post('/reports', payload).then((r) => r.data),
};

export const adminService = {
  getDashboard: () => api.get('/admin/dashboard').then((r) => r.data),
  getStudents: () => api.get('/admin/students').then((r) => r.data),
  disableStudent: (id) => api.put(`/admin/students/${id}/disable`).then((r) => r.data),
  enableStudent: (id) => api.put(`/admin/students/${id}/enable`).then((r) => r.data),
  getProducts: () => api.get('/admin/products').then((r) => r.data),
  removeProduct: (id) => api.delete(`/admin/products/${id}`),
  getReports: () => api.get('/admin/reports').then((r) => r.data),
  updateReport: (id, payload) => api.put(`/admin/reports/${id}`, payload).then((r) => r.data),
};
