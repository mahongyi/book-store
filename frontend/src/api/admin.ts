import request from './request'
import type { Page } from '@/types/api'

export interface AdminBook {
  id?: number
  categoryId?: number
  isbn: string
  title: string
  author: string
  publisher?: string
  publishDate?: string
  price: number
  discountPrice?: number
  stockQuantity: number
  description?: string
  coverImageUrl?: string
  isActive?: number
}

export function getAdminBooks(page = 1, pageSize = 20): Promise<Page<AdminBook>> {
  return request.get('/admin/books', { params: { page, pageSize } })
}

export function createAdminBook(data: AdminBook): Promise<void> {
  return request.post('/admin/books', data)
}

export function updateAdminBook(id: number, data: AdminBook): Promise<void> {
  return request.put(`/admin/books/${id}`, data)
}

export function deleteAdminBook(id: number): Promise<void> {
  return request.delete(`/admin/books/${id}`)
}

export function getAdminBookById(id: number): Promise<AdminBook> {
  return request.get(`/admin/books/${id}`)
}
