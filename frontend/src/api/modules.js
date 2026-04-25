import request from './request'

export const loginApi = (payload) => request.post('/auth/login', payload)

export const getCustomersApi = () => request.get('/customers')
export const createCustomerApi = (payload) => request.post('/customers', payload)
export const updateCustomerApi = (id, payload) => request.put(`/customers/${id}`, payload)
export const deleteCustomerApi = (id) => request.delete(`/customers/${id}`)

export const getVehiclesApi = () => request.get('/vehicles')
export const createVehicleApi = (payload) => request.post('/vehicles', payload)

export const getPartsApi = () => request.get('/parts')
export const createPartApi = (payload) => request.post('/parts', payload)

export const getOrdersApi = () => request.get('/orders')
export const createOrderApi = (payload) => request.post('/orders', payload)
export const assignApi = (payload) => request.post('/orders/assign', payload)
export const addItemApi = (payload) => request.post('/orders/items', payload)
export const issuePartApi = (payload) => request.post('/orders/issue-part', payload)
export const updateStatusApi = (payload) => request.post('/orders/status', payload)
export const settleApi = (payload) => request.post('/orders/settle', payload)
export const settlementViewApi = () => request.get('/orders/settlement-view')
export const dashboardApi = () => request.get('/orders/dashboard')

export const getUsersApi = () => request.get('/users')
export const createUserApi = (payload) => request.post('/users', payload)
export const updateUserApi = (id, payload) => request.put(`/users/${id}`, payload)
export const resetUserPasswordApi = (id, payload) => request.post(`/users/${id}/reset-password`, payload)
