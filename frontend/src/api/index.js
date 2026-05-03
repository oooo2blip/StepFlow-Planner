import axios from 'axios'

const api = axios.create({
  baseURL: '/api',
  headers: {
    'Content-Type': 'application/json'
  }
})

api.interceptors.response.use(
  response => response,
  error => {
    console.error('API Error:', error)
    return Promise.reject(error)
  }
)

export const goalApi = {
  getAll: () => api.get('/goals'),
  getById: (id) => api.get(`/goals/${id}`),
  create: (data) => api.post('/goals', data),
  update: (id, data) => api.put(`/goals/${id}`, data),
  delete: (id) => api.delete(`/goals/${id}`)
}

export const stepApi = {
  getByGoalId: (goalId) => api.get(`/steps/goal/${goalId}`),
  getById: (id) => api.get(`/steps/${id}`),
  create: (data) => api.post('/steps', data),
  update: (id, data) => api.put(`/steps/${id}`, data),
  delete: (id) => api.delete(`/steps/${id}`),
  addDependency: (stepId, prerequisiteStepId) => 
    api.post(`/steps/${stepId}/dependencies`, { prerequisiteStepId }),
  removeDependency: (stepId, prerequisiteStepId) => 
    api.delete(`/steps/${stepId}/dependencies/${prerequisiteStepId}`),
  getExecutable: (goalId) => api.get(`/steps/executable/goal/${goalId}`),
  getRecommended: (goalId) => api.get(`/steps/recommended/goal/${goalId}`)
}

export default api