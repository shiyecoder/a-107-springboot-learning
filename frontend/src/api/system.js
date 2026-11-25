import request from '@/utils/request'

// 用户管理
export function getUserList(params) {
  return request({ url: '/system/user/list', method: 'get', params })
}

export function getUserDetail(id) {
  return request({ url: `/system/user/${id}`, method: 'get' })
}

export function addUser(data) {
  return request({ url: '/system/user', method: 'post', data })
}

export function updateUser(data) {
  return request({ url: '/system/user', method: 'put', data })
}

export function deleteUser(id) {
  return request({ url: `/system/user/${id}`, method: 'delete' })
}

export function resetPassword(data) {
  return request({ url: '/system/user/resetPwd', method: 'put', data })
}

export function updateProfile(data) {
  return request({ url: '/system/user/profile', method: 'put', data })
}

export function updatePassword(data) {
  return request({ url: '/system/user/updatePwd', method: 'put', data })
}

// 角色管理
export function getRoleList(params) {
  return request({ url: '/system/role/list', method: 'get', params })
}

export function getAllRoles() {
  return request({ url: '/system/role/all', method: 'get' })
}

export function getRoleDetail(id) {
  return request({ url: `/system/role/${id}`, method: 'get' })
}

export function addRole(data) {
  return request({ url: '/system/role', method: 'post', data })
}

export function updateRole(data) {
  return request({ url: '/system/role', method: 'put', data })
}

export function deleteRole(id) {
  return request({ url: `/system/role/${id}`, method: 'delete' })
}

// 菜单管理
export function getMenuList(params) {
  return request({ url: '/system/menu/list', method: 'get', params })
}

export function getMenuTree() {
  return request({ url: '/system/menu/tree', method: 'get' })
}

export function getRoleMenuIds(roleId) {
  return request({ url: `/system/menu/roleMenuIds/${roleId}`, method: 'get' })
}

export function getMenuDetail(id) {
  return request({ url: `/system/menu/${id}`, method: 'get' })
}

export function addMenu(data) {
  return request({ url: '/system/menu', method: 'post', data })
}

export function updateMenu(data) {
  return request({ url: '/system/menu', method: 'put', data })
}

export function deleteMenu(id) {
  return request({ url: `/system/menu/${id}`, method: 'delete' })
}








