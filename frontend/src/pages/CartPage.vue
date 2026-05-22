<template>
  <div class="container">
    <h2 class="page-title">购物车</h2>

    <el-card v-if="cartStore.items.length > 0">
      <el-table :data="cartStore.items" style="width: 100%">
        <el-table-column label="图书" min-width="300">
          <template #default="{ row }">
            <div class="cart-book">
              <div class="cart-book-cover">📖</div>
              <div>
                <p class="cart-book-title">{{ row.title }}</p>
                <p class="cart-book-author">{{ row.author }}</p>
              </div>
            </div>
          </template>
        </el-table-column>
        <el-table-column label="单价" width="120">
          <template #default="{ row }">
            <span class="price">¥{{ row.discountPrice || row.price }}</span>
          </template>
        </el-table-column>
        <el-table-column label="数量" width="180">
          <template #default="{ row }">
            <el-input-number
              v-model="row.quantity"
              :min="1"
              :max="row.stockQuantity"
              size="small"
              @change="(val: number) => cartStore.updateItemQuantity(row.id, val)"
            />
          </template>
        </el-table-column>
        <el-table-column label="小计" width="120">
          <template #default="{ row }">
            <span class="price">¥{{ ((row.discountPrice || row.price) * row.quantity).toFixed(2) }}</span>
          </template>
        </el-table-column>
        <el-table-column label="操作" width="100">
          <template #default="{ row }">
            <el-button type="danger" link @click="cartStore.removeItem(row.id)">删除</el-button>
          </template>
        </el-table-column>
      </el-table>

      <div class="cart-footer">
        <el-button @click="cartStore.clear()">清空购物车</el-button>
        <div class="cart-summary">
          <span class="total-text">合计：<b class="total-price">¥{{ cartStore.totalAmount().toFixed(2) }}</b></span>
          <el-button type="primary" size="large" @click="$router.push('/checkout')">去结算</el-button>
        </div>
      </div>
    </el-card>

    <el-empty v-else description="购物车是空的" />
  </div>
</template>

<script setup lang="ts">
import { onMounted } from 'vue'
import { useCartStore } from '@/stores/cartStore'

const cartStore = useCartStore()

onMounted(() => {
  cartStore.fetchItems()
})
</script>

<style scoped>
.page-title {
  margin: 16px 0;
}

.cart-book {
  display: flex;
  align-items: center;
  gap: 12px;
}

.cart-book-cover {
  font-size: 36px;
}

.cart-book-title {
  font-weight: 600;
  margin-bottom: 4px;
}

.cart-book-author {
  font-size: 12px;
  color: #999;
}

.price {
  color: #e4393c;
  font-weight: 600;
}

.cart-footer {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 16px 0 0;
  border-top: 1px solid #eee;
  margin-top: 16px;
}

.cart-summary {
  display: flex;
  align-items: center;
  gap: 16px;
}

.total-text {
  font-size: 14px;
}

.total-price {
  font-size: 22px;
  color: #e4393c;
}
</style>
