<template>
  <div class="container">
    <h2 class="page-title">我的订单</h2>

    <el-card v-for="order in orders" :key="order.id" class="order-card" shadow="hover">
      <div class="order-header">
        <span class="order-no">订单号：{{ order.orderNo }}</span>
        <el-tag :type="statusTag(order.orderStatus)" size="small">{{ statusLabel(order.orderStatus) }}</el-tag>
      </div>
      <div v-for="item in order.items" :key="item.id" class="order-item">
        <span>📖</span>
        <div class="item-info">
          <p class="item-title">{{ item.bookSnapshot ? JSON.parse(item.bookSnapshot).title : '' }}</p>
          <p class="item-meta">¥{{ item.unitPrice }} × {{ item.quantity }}</p>
        </div>
        <span class="item-subtotal">¥{{ item.subtotal.toFixed(2) }}</span>
      </div>
      <div class="order-footer">
        <span>合计：<b class="total-price">¥{{ order.paymentAmount.toFixed(2) }}</b></span>
        <div class="order-actions">
          <el-button
            v-if="order.orderStatus === 'PENDING_PAYMENT'"
            type="primary"
            size="small"
            @click="handlePay(order.orderNo)"
          >
            去支付
          </el-button>
          <el-button
            v-if="order.orderStatus === 'PENDING_PAYMENT'"
            type="danger"
            link
            @click="handleCancel(order.orderNo)"
          >
            取消订单
          </el-button>
        </div>
      </div>
    </el-card>

    <el-empty v-if="orders.length === 0" description="暂无订单" />

    <div class="pagination-wrap" v-if="total > 0">
      <el-pagination
        v-model:current-page="page"
        :page-size="10"
        :total="total"
        layout="prev, pager, next"
        @current-change="handlePageChange"
      />
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import { getOrders, cancelOrder } from '@/api/order'
import type { OrderVO } from '@/types/order'

const router = useRouter()
const orders = ref<OrderVO[]>([])
const page = ref(1)
const total = ref(0)

async function fetchOrders() {
  const result = await getOrders(page.value)
  orders.value = result.records
  total.value = result.total
}

function handlePageChange(p: number) {
  page.value = p
  fetchOrders()
}

async function handleCancel(orderNo: string) {
  try {
    await ElMessageBox.confirm('确定要取消订单吗？')
    await cancelOrder(orderNo)
    ElMessage.success('订单已取消')
    fetchOrders()
  } catch {}
}

function handlePay(orderNo: string) {
  router.push({ name: 'payment', params: { orderNo } })
}

function statusTag(status: string) {
  const map: Record<string, string> = {
    PENDING_PAYMENT: 'warning',
    PAID: 'primary',
    SHIPPED: '',
    DELIVERED: 'success',
    CANCELLED: 'info',
  }
  return map[status] || 'info'
}

function statusLabel(status: string) {
  const map: Record<string, string> = {
    PENDING_PAYMENT: '待付款',
    PAID: '已付款',
    SHIPPED: '已发货',
    DELIVERED: '已送达',
    CANCELLED: '已取消',
    REFUNDED: '已退款',
  }
  return map[status] || status
}

onMounted(fetchOrders)
</script>

<style scoped>
.page-title {
  margin: 16px 0;
}

.order-card {
  margin-bottom: 12px;
}

.order-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding-bottom: 12px;
  border-bottom: 1px solid #eee;
  margin-bottom: 12px;
}

.order-no {
  font-size: 13px;
  color: #999;
}

.order-item {
  display: flex;
  align-items: center;
  gap: 12px;
  padding: 8px 0;
}

.item-info {
  flex: 1;
}

.item-title {
  font-weight: 600;
}

.item-meta {
  font-size: 12px;
  color: #999;
}

.item-subtotal {
  color: #e4393c;
  font-weight: 600;
}

.order-footer {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding-top: 12px;
  border-top: 1px solid #eee;
  margin-top: 8px;
}

.total-price {
  color: #e4393c;
  font-size: 16px;
}

.pagination-wrap {
  text-align: center;
  margin: 20px 0;
}
</style>
