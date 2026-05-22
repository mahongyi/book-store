import request from './request'
import type { CreateOrderRequest, OrderVO } from '@/types/order'
import type { Page } from '@/types/api'

export function createOrder(data: CreateOrderRequest): Promise<OrderVO> {
  return request.post('/orders', data)
}

export function getOrders(page = 1, pageSize = 10): Promise<Page<OrderVO>> {
  return request.get('/orders', { params: { page, pageSize } })
}

export function getOrderByNo(orderNo: string): Promise<OrderVO> {
  return request.get(`/orders/${orderNo}`)
}

export function cancelOrder(orderNo: string): Promise<void> {
  return request.put(`/orders/${orderNo}/cancel`)
}
