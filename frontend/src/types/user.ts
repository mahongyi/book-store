export interface LoginRequest {
  username: string
  password: string
}

export interface RegisterRequest {
  username: string
  password: string
  email: string
  phone?: string
}

export interface LoginResponse {
  accessToken: string
  refreshToken: string
  user: UserVO
}

export interface UserVO {
  id: number
  username: string
  email: string
  phone: string
  avatarUrl: string
  role: string
  status: number
}
