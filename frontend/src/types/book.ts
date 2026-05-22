export interface BookVO {
  id: number
  categoryId: number
  categoryName: string
  isbn: string
  title: string
  author: string
  publisher: string
  publishDate: string
  language: string
  pageCount: number
  description: string
  coverImageUrl: string
  price: number
  discountPrice: number
  stockQuantity: number
  salesCount: number
}

export interface BookQuery {
  categoryId?: number
  keyword?: string
  sortBy?: string
  sortDir?: string
  page?: number
  pageSize?: number
}
