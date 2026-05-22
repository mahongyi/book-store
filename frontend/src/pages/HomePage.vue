<template>
  <div class="container">
    <!-- Category Navigation -->
    <div class="category-bar">
      <el-menu mode="horizontal" :ellipsis="false" router>
        <el-menu-item index="/">全部</el-menu-item>
        <el-menu-item
          v-for="cat in categories"
          :key="cat.id"
          :index="`/category/${cat.id}`"
        >
          {{ cat.name }}
        </el-menu-item>
      </el-menu>
    </div>

    <!-- Books Grid -->
    <div class="books-section">
      <h2 class="section-title">热门推荐</h2>
      <el-row :gutter="20">
        <el-col v-for="book in books" :key="book.id" :xs="12" :sm="8" :md="6" :lg="4" class="book-col">
          <el-card class="book-card" shadow="hover" @click="$router.push(`/books/${book.id}`)">
            <div class="book-cover">
              <el-image :src="book.coverImageUrl || '/placeholder-book.svg'" fit="contain">
                <template #error>
                  <div class="cover-placeholder">📖</div>
                </template>
              </el-image>
            </div>
            <div class="book-info">
              <h3 class="book-title">{{ book.title }}</h3>
              <p class="book-author">{{ book.author }}</p>
              <div class="book-price">
                <span class="price-current">¥{{ book.discountPrice || book.price }}</span>
                <span v-if="book.discountPrice" class="price-original">¥{{ book.price }}</span>
              </div>
            </div>
          </el-card>
        </el-col>
      </el-row>

      <div class="load-more" v-if="hasMore">
        <el-button @click="loadMore" :loading="loading">加载更多</el-button>
      </div>
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref, onMounted } from 'vue'
import { getBooks } from '@/api/book'
import { getCategoryTree } from '@/api/category'
import type { BookVO } from '@/types/book'
import type { Category } from '@/types/category'

const books = ref<BookVO[]>([])
const categories = ref<Category[]>([])
const loading = ref(false)
const page = ref(1)
const hasMore = ref(true)

async function fetchBooks() {
  loading.value = true
  try {
    const result = await getBooks({ page: page.value, pageSize: 12 })
    books.value.push(...result.records)
    hasMore.value = page.value < result.pages
  } finally {
    loading.value = false
  }
}

function loadMore() {
  page.value++
  fetchBooks()
}

onMounted(async () => {
  categories.value = await getCategoryTree()
  fetchBooks()
})
</script>

<style scoped>
.category-bar {
  background: #fff;
  border-radius: 8px;
  margin: 16px 0;
  padding: 0 8px;
}

.books-section {
  margin: 20px 0;
}

.section-title {
  font-size: 18px;
  margin-bottom: 16px;
  color: #333;
}

.book-card {
  cursor: pointer;
  margin-bottom: 20px;
  transition: transform 0.2s;
}

.book-card:hover {
  transform: translateY(-4px);
}

.book-cover {
  height: 200px;
  display: flex;
  align-items: center;
  justify-content: center;
  background: #fafafa;
  overflow: hidden;
}

.book-cover .el-image {
  width: 100%;
  height: 100%;
}

.cover-placeholder {
  font-size: 48px;
}

.book-info {
  padding: 8px 0;
}

.book-title {
  font-size: 14px;
  font-weight: 600;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
  margin-bottom: 4px;
}

.book-author {
  font-size: 12px;
  color: #999;
  margin-bottom: 8px;
}

.price-current {
  color: #e4393c;
  font-size: 16px;
  font-weight: 700;
}

.price-original {
  color: #ccc;
  font-size: 12px;
  text-decoration: line-through;
  margin-left: 6px;
}

.load-more {
  text-align: center;
  margin: 20px 0;
}
</style>
