<template>
  <div class="container">
    <el-breadcrumb separator="/">
      <el-breadcrumb-item :to="{ path: '/' }">首页</el-breadcrumb-item>
      <el-breadcrumb-item>{{ categoryName }}</el-breadcrumb-item>
    </el-breadcrumb>

    <el-row :gutter="20" class="category-content">
      <el-col :span="4">
        <el-menu default-active="1" class="category-menu">
          <el-menu-item
            v-for="cat in categories"
            :key="cat.id"
            @click="switchCategory(cat.id)"
          >
            {{ cat.name }}
          </el-menu-item>
        </el-menu>
      </el-col>
      <el-col :span="20">
        <el-row :gutter="16">
          <el-col v-for="book in books" :key="book.id" :span="6" class="book-col">
            <el-card class="book-card" shadow="hover" @click="$router.push(`/books/${book.id}`)">
              <div class="book-cover">
                <div class="cover-placeholder">📖</div>
              </div>
              <div class="book-info">
                <h4 class="book-title">{{ book.title }}</h4>
                <p class="book-author">{{ book.author }}</p>
                <span class="price">¥{{ book.discountPrice || book.price }}</span>
              </div>
            </el-card>
          </el-col>
        </el-row>

        <div class="pagination-wrap" v-if="total > 0">
          <el-pagination
            v-model:current-page="page"
            :page-size="20"
            :total="total"
            layout="prev, pager, next"
            @current-change="handlePageChange"
          />
        </div>
      </el-col>
    </el-row>
  </div>
</template>

<script setup lang="ts">
import { ref, onMounted, watch } from 'vue'
import { useRoute } from 'vue-router'
import { getBooks } from '@/api/book'
import { getCategoryTree } from '@/api/category'
import type { BookVO } from '@/types/book'
import type { Category } from '@/types/category'

const route = useRoute()
const books = ref<BookVO[]>([])
const categories = ref<Category[]>([])
const categoryName = ref('')
const page = ref(1)
const total = ref(0)

async function fetchBooks() {
  const result = await getBooks({
    categoryId: Number(route.params.id),
    page: page.value,
    pageSize: 20,
  })
  books.value = result.records
  total.value = result.total
}

function switchCategory(id: number) {
  page.value = 1
  getBooks({ categoryId: id, page: 1, pageSize: 20 }).then(result => {
    books.value = result.records
    total.value = result.total
  })
}

function handlePageChange(p: number) {
  page.value = p
  fetchBooks()
}

onMounted(async () => {
  categories.value = await getCategoryTree()
  fetchBooks()
})

watch(() => route.params.id, () => {
  page.value = 1
  fetchBooks()
})
</script>

<style scoped>
.category-content {
  margin: 16px 0;
}

.category-menu {
  border-right: none;
  background: #fff;
  border-radius: 8px;
}

.book-card {
  cursor: pointer;
  margin-bottom: 16px;
}

.book-cover {
  height: 180px;
  display: flex;
  align-items: center;
  justify-content: center;
  background: #fafafa;
}

.cover-placeholder {
  font-size: 48px;
}

.book-info {
  padding: 8px;
}

.book-title {
  font-size: 13px;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.book-author {
  font-size: 12px;
  color: #999;
  margin: 4px 0;
}

.price {
  color: #e4393c;
  font-weight: 700;
}

.pagination-wrap {
  text-align: center;
  margin: 20px 0;
}
</style>
