export interface PayRequest {
  orderNo: string
  paymentMethod: 'ALIPAY' | 'WECHAT_PAY'
}

export interface PayResponse {
  payUrl?: string
  qrCodeUrl?: string
  tradeNo?: string
  totalAmount?: number
  orderNo?: string
  orderStatus?: string
  paymentMethod?: string
  paymentTime?: string
}
