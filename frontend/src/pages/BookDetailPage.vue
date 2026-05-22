<template>
  <div class="container" v-loading="loading">
    <div class="book-detail" v-if="book">
      <el-row :gutter="40">
        <el-col :span="8">
          <div class="detail-cover">
            <el-image :src="book.coverImageUrl || '/placeholder-book.svg'" fit="contain">
              <template #error>
                <div class="cover-placeholder">📖</div>
              </template>
            </el-image>
          </div>
        </el-col>
        <el-col :span="16">
          <h1 class="detail-title">{{ book.title }}</h1>
          <div class="detail-meta">
            <p><strong>作者：</strong>{{ book.author }}</p>
            <p><strong>出版社：</strong>{{ book.publisher }}</p>
            <p><strong>ISBN：</strong>{{ book.isbn }}</p>
            <p><strong>分类：</strong>{{ book.categoryName }}</p>
            <p><strong>出版日期：</strong>{{ book.publishDate }}</p>
            <p><strong>页数：</strong>{{ book.pageCount }}</p>
          </div>
          <div class="detail-price">
            <span class="price-current">¥{{ book.discountPrice || book.price }}</span>
            <span v-if="book.discountPrice" class="price-original">¥{{ book.price }}</span>
          </div>
          <div class="detail-stock">
            <span :class="book.stockQuantity > 0 ? 'in-stock' : 'out-of-stock'">
              {{ book.stockQuantity > 0 ? `库存 ${book.stockQuantity} 件` : '暂时缺货' }}
            </span>
            <span class="sales-count">已售 {{ book.salesCount }} 件</span>
          </div>
          <div class="detail-actions">
            <el-input-number v-model="quantity" :min="1" :max="book.stockQuantity" />
            <el-button type="primary" size="large" @click="handleAddToCart" :disabled="book.stockQuantity === 0">
              加入购物车
            </el-button>
          </div>
        </el-col>
      </el-row>

      <el-divider />

      <div class="book-description">
        <h3>图书简介</h3>
        <p>{{ book.description }}</p>
      </div>
    </div>

    <el-empty v-else-if="!loading" description="图书不存在" />
  </div>
</template>

<script setup lang="ts">
import { ref, onMounted } from 'vue'
import { useRoute } from 'vue-router'
import { ElMessage } from 'element-plus'
import { getBookById } from '@/api/book'
import { addToCart } from '@/api/cart'
import { useAuthStore } from '@/stores/authStore'
import { useRouter } from 'vue-router'
import type { BookVO } from '@/types/book'

const route = useRoute()
const router = useRouter()
const authStore = useAuthStore()
const book = ref<BookVO | null>(null)
const loading = ref(true)
const quantity = ref(1)

async function handleAddToCart() {
  if (!authStore.isLoggedIn) {
    router.push({ name: 'login', query: { redirect: route.fullPath } })
    return
  }
  await addToCart(book.value!.id, quantity.value)
  ElMessage.success('已添加到购物车')
}

onMounted(async () => {
  try {
    book.value = await getBookById(Number(route.params.id))
  } finally {
    loading.value = false
  }
})
</script>

<style scoped>
.book-detail {
  background: #fff;
  border-radius: 8px;
  padding: 40px;
  margin: 20px 0;
}

.detail-cover {
  width: 100%;
  min-height: 300px;
  background: #fafafa;
  display: flex;
  align-items: center;
  justify-content: center;
  border-radius: 8px;
  overflow: hidden;
}

.detail-title {
  font-size: 24px;
  margin-bottom: 20px;
}

.detail-meta p {
  margin-bottom: 8px;
  color: #666;
}

.detail-price {
  margin: 20px 0;
}

.price-current {
  font-size: 28px;
  color: #e4393c;
  font-weight: 700;
}

.price-original {
  font-size: 16px;
  color: #ccc;
  text-decoration: line-through;
  margin-left: 12px;
}

.detail-stock {
  margin-bottom: 20px;
}

.in-stock {
  color: #67c23a;
}

.out-of-stock {
  color: #f56c6c;
}

.sales-count {
  color: #999;
  margin-left: 16px;
}

.detail-actions {
  display: flex;
  align-items: center;
  gap: 16px;
}

.book-description {
  line-height: 1.8;
  color: #666;
}

.book-description h3 {
  margin-bottom: 12px;
  color: #333;
}
</style>
