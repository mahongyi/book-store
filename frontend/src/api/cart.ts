import request from './request'
import type { CartItemVO } from '@/types/cart'

export function getCartItems(): Promise<CartItemVO[]> {
  return request.get('/cart')
}

export function addToCart(bookId: number, quantity: number): Promise<void> {
  return request.post('/cart', { bookId, quantity })
}

export function updateCartItem(itemId: number, quantity: number): Promise<void> {
  return request.put(`/cart/${itemId}`, null, { params: { quantity } })
}

export function removeCartItem(itemId: number): Promise<void> {
  return request.delete(`/cart/${itemId}`)
}

export function clearCart(): Promise<void> {
  return request.delete('/cart')
}
