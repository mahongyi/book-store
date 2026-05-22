<template>
  <div class="container">
    <h2 class="page-title">确认订单</h2>

    <el-row :gutter="24">
      <el-col :span="16">
        <el-card class="section">
          <template #header>收货地址</template>
          <el-empty description="请先添加收货地址" />
        </el-card>

        <el-card class="section">
          <template #header>商品信息</template>
          <el-table :data="cartItems" style="width: 100%">
            <el-table-column label="图书" min-width="250">
              <template #default="{ row }">
                <div class="checkout-book">
                  <span>📖</span>
                  <div>
                    <p class="book-title">{{ row.title }}</p>
                    <p class="book-author">{{ row.author }}</p>
                  </div>
                </div>
              </template>
            </el-table-column>
            <el-table-column label="单价" width="100">
              <template #default="{ row }">
                ¥{{ row.discountPrice || row.price }}
              </template>
            </el-table-column>
            <el-table-column label="数量" width="80">
              <template #default="{ row }">× {{ row.quantity }}</template>
            </el-table-column>
            <el-table-column label="小计" width="100">
              <template #default="{ row }">
                ¥{{ ((row.discountPrice || row.price) * row.quantity).toFixed(2) }}
              </template>
            </el-table-column>
          </el-table>
        </el-card>
      </el-col>

      <el-col :span="8">
        <el-card class="section">
          <template #header>订单摘要</template>
          <div class="summary-row">
            <span>商品数量</span>
            <span>{{ cartItems.length }} 件</span>
          </div>
          <div class="summary-row">
            <span>合计</span>
            <span class="total-price">¥{{ totalAmount.toFixed(2) }}</span>
          </div>
          <el-divider />
          <el-button type="primary" size="large" class="submit-btn" @click="submitOrder" :loading="submitting">
            提交订单
          </el-button>
        </el-card>
      </el-col>
    </el-row>
  </div>
</template>

<script setup lang="ts">
import { ref, computed, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { useCartStore } from '@/stores/cartStore'
import { createOrder } from '@/api/order'

const router = useRouter()
const cartStore = useCartStore()
const submitting = ref(false)

const cartItems = computed(() => cartStore.items)
const totalAmount = computed(() => cartStore.totalAmount())

async function submitOrder() {
  submitting.value = true
  try {
    const order = await createOrder({
      addressId: 1,
      cartItemIds: cartItems.value.map(i => i.id),
    })
    ElMessage.success('下单成功')
    cartStore.fetchItems()
    router.push(`/orders/${order.orderNo}`)
  } finally {
    submitting.value = false
  }
}

onMounted(() => {
  cartStore.fetchItems()
})
</script>

<style scoped>
.page-title {
  margin: 16px 0;
}

.section {
  margin-bottom: 16px;
}

.checkout-book {
  display: flex;
  align-items: center;
  gap: 8px;
}

.book-title {
  font-weight: 600;
}

.book-author {
  font-size: 12px;
  color: #999;
}

.summary-row {
  display: flex;
  justify-content: space-between;
  margin-bottom: 8px;
}

.total-price {
  color: #e4393c;
  font-size: 20px;
  font-weight: 700;
}

.submit-btn {
  width: 100%;
}
</style>
