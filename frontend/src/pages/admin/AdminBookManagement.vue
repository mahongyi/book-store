<template>
  <div class="admin-layout">
    <el-menu mode="vertical" class="admin-sidebar" router>
      <el-menu-item index="/admin">仪表盘</el-menu-item>
      <el-menu-item index="/admin/books">图书管理</el-menu-item>
      <el-menu-item index="/admin/orders">订单管理</el-menu-item>
    </el-menu>

    <div class="admin-content">
      <div class="admin-header">
        <h2>图书管理</h2>
        <el-button type="primary" @click="openCreateDialog">新增图书</el-button>
      </div>

      <el-table :data="books" border stripe>
        <el-table-column prop="id" label="ID" width="60" />
        <el-table-column prop="title" label="书名" min-width="180" show-overflow-tooltip />
        <el-table-column prop="author" label="作者" width="130" />
        <el-table-column prop="categoryName" label="分类" width="100" />
        <el-table-column prop="price" label="价格" width="100">
          <template #default="{ row }">¥{{ row.price }}</template>
        </el-table-column>
        <el-table-column prop="stockQuantity" label="库存" width="70" />
        <el-table-column prop="salesCount" label="销量" width="70" />
        <el-table-column label="操作" width="160" fixed="right">
          <template #default="{ row }">
            <el-button size="small" @click="openEditDialog(row)">编辑</el-button>
            <el-button size="small" type="danger" @click="handleDelete(row)">删除</el-button>
          </template>
        </el-table-column>
      </el-table>

      <div class="pagination-wrap">
        <el-pagination
          v-model:current="currentPage"
          v-model:page-size="pageSize"
          :total="total"
          :page-sizes="[10, 20, 50]"
          layout="total, sizes, prev, pager, next"
          @size-change="fetchBooks"
          @current-change="fetchBooks"
        />
      </div>

      <el-dialog v-model="dialogVisible" :title="isEditing ? '编辑图书' : '新增图书'" width="600px" destroy-on-close>
        <el-form ref="formRef" :model="form" :rules="rules" label-width="100px">
          <el-form-item label="书名" prop="title">
            <el-input v-model="form.title" />
          </el-form-item>
          <el-form-item label="作者" prop="author">
            <el-input v-model="form.author" />
          </el-form-item>
          <el-form-item label="ISBN" prop="isbn">
            <el-input v-model="form.isbn" />
          </el-form-item>
          <el-form-item label="分类" prop="categoryId">
            <el-select v-model="form.categoryId" placeholder="请选择" style="width:100%">
              <el-option
                v-for="cat in flatCategories"
                :key="cat.id"
                :label="cat.name"
                :value="cat.id"
              />
            </el-select>
          </el-form-item>
          <el-form-item label="出版社" prop="publisher">
            <el-input v-model="form.publisher" />
          </el-form-item>
          <el-form-item label="出版日期" prop="publishDate">
            <el-date-picker v-model="form.publishDate" type="date" value-format="YYYY-MM-DD" style="width:100%" />
          </el-form-item>
          <el-form-item label="价格" prop="price">
            <el-input-number v-model="form.price" :precision="2" :min="0" :step="0.1" style="width:100%" />
          </el-form-item>
          <el-form-item label="折扣价" prop="discountPrice">
            <el-input-number v-model="form.discountPrice" :precision="2" :min="0" :step="0.1" style="width:100%" />
          </el-form-item>
          <el-form-item label="库存" prop="stockQuantity">
            <el-input-number v-model="form.stockQuantity" :min="0" style="width:100%" />
          </el-form-item>
          <el-form-item label="描述" prop="description">
            <el-input v-model="form.description" type="textarea" :rows="3" />
          </el-form-item>
          <el-form-item label="封面URL" prop="coverImageUrl">
            <el-input v-model="form.coverImageUrl" placeholder="可选" />
          </el-form-item>
        </el-form>
        <template #footer>
          <el-button @click="dialogVisible = false">取消</el-button>
          <el-button type="primary" :loading="submitting" @click="handleSubmit">确定</el-button>
        </template>
      </el-dialog>
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { getAdminBooks, createAdminBook, updateAdminBook, deleteAdminBook, type AdminBook } from '@/api/admin'
import { getCategoryTree } from '@/api/category'
import type { Category } from '@/types/category'

interface BookRow {
  id: number
  title: string
  author: string
  categoryName: string
  price: number
  stockQuantity: number
  salesCount: number
}

const books = ref<BookRow[]>([])
const currentPage = ref(1)
const pageSize = ref(20)
const total = ref(0)

const dialogVisible = ref(false)
const isEditing = ref(false)
const editingId = ref<number | null>(null)
const submitting = ref(false)

const defaultForm: AdminBook = {
  isbn: '',
  title: '',
  author: '',
  publisher: '',
  publishDate: '',
  price: 0,
  discountPrice: undefined,
  stockQuantity: 0,
  description: '',
  coverImageUrl: '',
  categoryId: undefined,
}
const form = ref<AdminBook>({ ...defaultForm })
const formRef = ref<any>(null)

const rules = {
  title: [{ required: true, message: '请输入书名', trigger: 'blur' }],
  author: [{ required: true, message: '请输入作者', trigger: 'blur' }],
  isbn: [{ required: true, message: '请输入ISBN', trigger: 'blur' }],
  price: [{ required: true, message: '请输入价格', trigger: 'blur' }],
  stockQuantity: [{ required: true, message: '请输入库存', trigger: 'blur' }],
}

const categories = ref<Category[]>([])
const flatCategories = ref<Category[]>([])

function flattenTree(list: Category[], result: Category[] = []) {
  for (const item of list) {
    result.push(item)
    if (item.children?.length) {
      flattenTree(item.children, result)
    }
  }
  return result
}

async function fetchBooks() {
  const res = await getAdminBooks(currentPage.value, pageSize.value)
  books.value = res.records as any
  total.value = res.total
}

async function fetchCategories() {
  categories.value = await getCategoryTree()
  flatCategories.value = flattenTree(categories.value)
}

function openCreateDialog() {
  isEditing.value = false
  editingId.value = null
  form.value = { ...defaultForm }
  dialogVisible.value = true
}

function openEditDialog(row: BookRow) {
  isEditing.value = true
  editingId.value = row.id
  form.value = { ...defaultForm }
  dialogVisible.value = true
  // load full detail
  import('@/api/admin').then(({ getAdminBookById }) => {
    getAdminBookById(row.id).then((data: any) => {
      form.value = {
        isbn: data.isbn || '',
        title: data.title || '',
        author: data.author || '',
        publisher: data.publisher || '',
        publishDate: data.publishDate || '',
        price: data.price ?? 0,
        discountPrice: data.discountPrice,
        stockQuantity: data.stockQuantity ?? 0,
        description: data.description || '',
        coverImageUrl: data.coverImageUrl || '',
        categoryId: data.categoryId,
      }
    })
  })
}

async function handleSubmit() {
  const valid = await formRef.value.validate().catch(() => false)
  if (!valid) return
  submitting.value = true
  try {
    if (isEditing.value && editingId.value) {
      await updateAdminBook(editingId.value, form.value)
      ElMessage.success('更新成功')
    } else {
      await createAdminBook(form.value)
      ElMessage.success('新增成功')
    }
    dialogVisible.value = false
    fetchBooks()
  } catch {
    ElMessage.error('操作失败')
  } finally {
    submitting.value = false
  }
}

async function handleDelete(row: BookRow) {
  await ElMessageBox.confirm(`确认删除图书「${row.title}」？`, '提示', { type: 'warning' })
  await deleteAdminBook(row.id)
  ElMessage.success('删除成功')
  fetchBooks()
}

onMounted(() => {
  fetchBooks()
  fetchCategories()
})
</script>

<style scoped>
.admin-layout {
  display: flex;
  min-height: calc(100vh - 140px);
  gap: 20px;
}

.admin-sidebar {
  width: 200px;
  background: #fff;
  border-radius: 8px;
  min-height: 400px;
}

.admin-content {
  flex: 1;
}

.admin-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 16px;
}

.pagination-wrap {
  margin-top: 20px;
  display: flex;
  justify-content: flex-end;
}
</style>
