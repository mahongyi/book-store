import request from './request'
import type { PayRequest, PayResponse } from '@/types/payment'

export function createPayment(data: PayRequest): Promise<PayResponse> {
  return request.post('/payment/pay', data)
}

export function queryPaymentStatus(orderNo: string): Promise<PayResponse> {
  return request.get(`/payment/status/${orderNo}`)
}
