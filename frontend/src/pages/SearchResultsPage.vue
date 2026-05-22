<template>
  <div class="container">
    <h2 class="search-title">搜索结果：{{ keyword }}</h2>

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

    <el-empty v-if="!loading && books.length === 0" description="未找到相关图书" />

    <div class="pagination-wrap" v-if="total > 0">
      <el-pagination
        v-model:current-page="page"
        :page-size="20"
        :total="total"
        layout="prev, pager, next"
        @current-change="handlePageChange"
      />
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref, onMounted, watch } from 'vue'
import { useRoute } from 'vue-router'
import { searchBooks } from '@/api/book'
import type { BookVO } from '@/types/book'

const route = useRoute()
const books = ref<BookVO[]>([])
const keyword = ref('')
const page = ref(1)
const total = ref(0)
const loading = ref(false)

async function fetchBooks() {
  loading.value = true
  try {
    const result = await searchBooks(keyword.value, page.value)
    books.value = result.records
    total.value = result.total
  } finally {
    loading.value = false
  }
}

function handlePageChange(p: number) {
  page.value = p
  fetchBooks()
}

onMounted(() => {
  keyword.value = route.query.keyword as string || ''
  if (keyword.value) fetchBooks()
})

watch(() => route.query.keyword, (val) => {
  keyword.value = (val as string) || ''
  page.value = 1
  if (keyword.value) fetchBooks()
})
</script>

<style scoped>
.search-title {
  margin: 16px 0;
  font-size: 18px;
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
