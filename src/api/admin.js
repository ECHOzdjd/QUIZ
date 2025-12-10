import request from '@/utils/request'

// 用户登录
export function login(data) {
  return request({
    url: '/admin/login',
    method: 'post',
    data
  })
}

// 获取用户列表（分页）
export function getUserList(params) {
  return request({
    url: '/admin/users',
    method: 'get',
    params
  })
}

// 搜索用户
export function searchUser(keyword, params) {
  return request({
    url: '/admin/users/search',
    method: 'get',
    params: { keyword, ...params }
  })
}

// 添加用户
export function addUser(data) {
  return request({
    url: '/admin/users',
    method: 'post',
    data
  })
}

// 更新用户
export function updateUser(id, data) {
  return request({
    url: `/admin/users/${id}`,
    method: 'put',
    data
  })
}

// 删除用户
export function deleteUser(id) {
  return request({
    url: `/admin/users/${id}`,
    method: 'delete'
  })
}

// 重置用户密码
export function resetPassword(id) {
  return request({
    url: `/admin/users/${id}/reset-password`,
    method: 'put'
  })
}

// 获取题目列表（分页）
export function getQuestionList(params) {
  return request({
    url: '/admin/questions',
    method: 'get',
    params
  })
}

// 搜索题目
export function searchQuestion(keyword, params) {
  return request({
    url: '/admin/questions/search',
    method: 'get',
    params: { keyword, ...params }
  })
}

// 添加题目
export function addQuestion(data) {
  return request({
    url: '/admin/questions',
    method: 'post',
    data
  })
}

// 更新题目
export function updateQuestion(id, data) {
  return request({
    url: `/admin/questions/${id}`,
    method: 'put',
    data
  })
}

// 删除题目
export function deleteQuestion(id) {
  return request({
    url: `/admin/questions/${id}`,
    method: 'delete'
  })
}
