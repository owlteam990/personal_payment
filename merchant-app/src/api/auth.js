import request from './index'

/**
 * 商家登录
 */
export function login(username, password) {
  return request.post('/merchant/auth/login', { username, password })
}
