import { defineStore } from 'pinia'
import { ref } from 'vue'
import type { CartItemVO } from '@/types/cart'
import { getCartItems, addToCart, updateCartItem, removeCartItem, clearCart } from '@/api/cart'

export const useCartStore = defineStore('cart', () => {
  const items = ref<CartItemVO[]>([])
  const loading = ref(false)

  const totalCount = () => items.value.reduce((sum, item) => sum + item.quantity, 0)
  const totalAmount = () => items.value.reduce((sum, item) => sum + (item.discountPrice || item.price) * item.quantity, 0)

  async function fetchItems() {
    loading.value = true
    try {
      items.value = await getCartItems()
    } finally {
      loading.value = false
    }
  }

  async function addItem(bookId: number, quantity: number) {
    await addToCart(bookId, quantity)
    await fetchItems()
  }

  async function updateItemQuantity(itemId: number, quantity: number) {
    await updateCartItem(itemId, quantity)
    const item = items.value.find(i => i.id === itemId)
    if (item) item.quantity = quantity
  }

  async function removeItem(itemId: number) {
    await removeCartItem(itemId)
    items.value = items.value.filter(i => i.id !== itemId)
  }

  async function clear() {
    await clearCart()
    items.value = []
  }

  return { items, loading, totalCount, totalAmount, fetchItems, addItem, updateItemQuantity, removeItem, clear }
})
