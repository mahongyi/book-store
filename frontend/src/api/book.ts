import request from './request'
import type { BookVO, BookQuery } from '@/types/book'
import type { Page } from '@/types/api'

export function getBooks(params: BookQuery): Promise<Page<BookVO>> {
  return request.get('/books', { params })
}

export function getBookById(id: number): Promise<BookVO> {
  return request.get(`/books/${id}`)
}

export function searchBooks(keyword: string, page = 1, pageSize = 20): Promise<Page<BookVO>> {
  return request.get('/books/search', { params: { keyword, page, pageSize } })
}
