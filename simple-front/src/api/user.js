import axios from 'axios'
export function getUserList() {
  return axios.get('/api/user/list')
}
export function addUser(data) {
  return axios.post('/api/user/add', data)
}
export function delUser(id) {
  return axios.delete(`/api/user/${id}`)
}
