export interface Category {
  id: number
  parentId: number | null
  name: string
  description: string
  sortOrder: number
  children: Category[]
}
