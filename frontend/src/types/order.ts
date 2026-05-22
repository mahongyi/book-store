export interface CreateOrderRequest {
  addressId: number
  cartItemIds: number[]
  remark?: string
}

export interface OrderItem {
  id: number
  orderId: number
  bookId: number
  bookSnapshot: string
  quantity: number
  unitPrice: number
  subtotal: number
}

export interface OrderVO {
  id: number
  orderNo: string
  totalAmount: number
  discountAmount: number
  paymentAmount: number
  orderStatus: string
  paymentMethod: string
  paymentTime: string
  remark: string
  createdAt: string
  items: OrderItem[]
}
