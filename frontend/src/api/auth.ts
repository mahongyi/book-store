import request from './request'
import type { LoginRequest, RegisterRequest, LoginResponse, UserVO } from '@/types/user'

export function login(data: LoginRequest): Promise<LoginResponse> {
  return request.post('/auth/login', data)
}

export function register(data: RegisterRequest): Promise<void> {
  return request.post('/auth/register', data)
}

export function refreshToken(refreshToken: string): Promise<LoginResponse> {
  return request.post(`/auth/refresh?refreshToken=${refreshToken}`)
}

export function getCurrentUser(): Promise<UserVO> {
  return request.get('/users/me')
}

export function updateProfile(data: { phone?: string; avatarUrl?: string }): Promise<UserVO> {
  return request.put('/users/me', data)
}
