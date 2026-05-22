import request from './request'
import type { Category } from '@/types/category'

export function getCategoryTree(): Promise<Category[]> {
  return request.get('/categories/tree')
}
