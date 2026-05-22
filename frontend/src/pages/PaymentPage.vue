<template>
  <div class="container">
    <h2 class="page-title">订单支付</h2>

    <el-card v-if="order" class="payment-card">
      <div class="order-info">
        <p><strong>订单号：</strong>{{ order.orderNo }}</p>
        <p><strong>应付金额：</strong><span class="price">¥{{ order.paymentAmount?.toFixed(2) }}</span></p>
      </div>

      <el-divider />

      <div class="pay-methods" v-if="!paying">
        <h3>选择支付方式</h3>
        <div class="method-list">
          <div class="method-item" :class="{ active: selectedMethod === 'ALIPAY' }" @click="selectedMethod = 'ALIPAY'">
            <span class="method-icon alipay-icon">支</span>
            <span>支付宝</span>
          </div>
          <div class="method-item" :class="{ active: selectedMethod === 'WECHAT_PAY' }" @click="selectedMethod = 'WECHAT_PAY'">
            <span class="method-icon wechat-icon">微</span>
            <span>微信支付</span>
          </div>
        </div>
        <el-button type="primary" size="large" class="pay-btn" :loading="submitting" @click="handlePay">
          立即支付 ¥{{ order.paymentAmount?.toFixed(2) }}
        </el-button>
      </div>

      <div v-if="paying && selectedMethod === 'ALIPAY'" class="pay-processing">
        <p>正在跳转到支付宝...</p>
        <p v-if="payUrl" class="redirect-hint">如果未自动跳转，请<el-link type="primary" :href="payUrl" target="_blank">点击这里</el-link></p>
      </div>

      <div v-if="paying && selectedMethod === 'WECHAT_PAY'" class="pay-processing">
        <p class="qr-tip">请使用微信扫码支付</p>
        <div class="qr-container" v-if="qrCodeUrl">
          <img :src="`https://api.qrserver.com/v1/create-qr-code/?size=200x200&data=${encodeURIComponent(qrCodeUrl)}`" alt="QR Code" />
        </div>
        <div class="poll-status">
          <el-tag v-if="polling" type="warning">等待支付...</el-tag>
          <el-tag v-if="!polling && paid" type="success">支付成功</el-tag>
        </div>
      </div>
    </el-card>

    <el-result v-if="paid" icon="success" title="支付成功" sub-title="您的订单已完成支付">
      <template #extra>
        <el-button type="primary" @click="router.push('/orders')">查看订单</el-button>
      </template>
    </el-result>
  </div>
</template>

<script setup lang="ts">
import { ref, onMounted, onUnmounted } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { getOrderByNo } from '@/api/order'
import { createPayment, queryPaymentStatus } from '@/api/payment'
import type { OrderVO } from '@/types/order'

const route = useRoute()
const router = useRouter()
const order = ref<OrderVO | null>(null)
const selectedMethod = ref<'ALIPAY' | 'WECHAT_PAY'>('ALIPAY')
const submitting = ref(false)
const paying = ref(false)
const payUrl = ref('')
const qrCodeUrl = ref('')
const polling = ref(false)
const paid = ref(false)
let pollTimer: ReturnType<typeof setInterval> | null = null

async function loadOrder() {
  try {
    order.value = await getOrderByNo(route.params.orderNo as string)
    if (order.value.orderStatus !== 'PENDING_PAYMENT') {
      paid.value = true
    }
  } catch {
    ElMessage.error('订单不存在')
    router.push('/orders')
  }
}

async function handlePay() {
  submitting.value = true
  try {
    const res = await createPayment({
      orderNo: route.params.orderNo as string,
      paymentMethod: selectedMethod.value,
    })
    paying.value = true

    if (selectedMethod.value === 'ALIPAY' && res.payUrl) {
      payUrl.value = res.payUrl
      window.open(res.payUrl, '_blank')
      startPolling()
    } else if (selectedMethod.value === 'WECHAT_PAY' && res.qrCodeUrl) {
      qrCodeUrl.value = res.qrCodeUrl
      startPolling()
    }
  } catch (e: any) {
    ElMessage.error(e.message || '支付创建失败')
  } finally {
    submitting.value = false
  }
}

function startPolling() {
  polling.value = true
  pollTimer = setInterval(async () => {
    try {
      const res = await queryPaymentStatus(route.params.orderNo as string)
      if (res.orderStatus === 'PAID') {
        polling.value = false
        paid.value = true
        if (pollTimer) clearInterval(pollTimer)
      }
    } catch {
      // continue polling
    }
  }, 3000)
}

onMounted(loadOrder)
onUnmounted(() => {
  if (pollTimer) clearInterval(pollTimer)
})
</script>

<style scoped>
.page-title { margin: 16px 0; }
.payment-card { max-width: 600px; margin: 0 auto; }
.order-info p { margin-bottom: 8px; font-size: 15px; }
.price { color: #e4393c; font-size: 22px; font-weight: 700; }
.pay-methods { text-align: center; }
.pay-methods h3 { margin-bottom: 16px; }
.method-list { display: flex; gap: 16px; justify-content: center; margin-bottom: 24px; }
.method-item {
  display: flex; align-items: center; gap: 8px;
  padding: 14px 28px; border: 2px solid #dcdfe6; border-radius: 8px;
  cursor: pointer; transition: all 0.2s; font-size: 15px;
}
.method-item:hover { border-color: #409eff; }
.method-item.active { border-color: #409eff; color: #409eff; background: #ecf5ff; }
.method-icon {
  display: inline-flex; align-items: center; justify-content: center;
  width: 28px; height: 28px; border-radius: 50%; color: #fff; font-weight: 700; font-size: 14px;
}
.alipay-icon { background: #1677ff; }
.wechat-icon { background: #07c160; }
.pay-btn { width: 280px; }
.pay-processing { text-align: center; }
.redirect-hint { margin-top: 12px; font-size: 14px; color: #999; }
.qr-tip { margin-bottom: 16px; font-size: 16px; }
.qr-container {
  display: inline-block; padding: 16px; background: #fff;
  border: 1px solid #eee; border-radius: 8px;
}
.qr-container img { width: 200px; height: 200px; }
.poll-status { margin-top: 16px; }
</style>
