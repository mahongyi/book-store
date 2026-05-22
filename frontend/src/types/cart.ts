export interface CartItemVO {
  id: number
  bookId: number
  title: string
  author: string
  coverImageUrl: string
  price: number
  discountPrice: number
  quantity: number
  stockQuantity: number
  selected: boolean
}
