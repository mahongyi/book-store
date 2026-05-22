<template>
  <div class="admin-layout">
    <el-menu mode="vertical" class="admin-sidebar" router>
      <el-menu-item index="/admin">仪表盘</el-menu-item>
      <el-menu-item index="/admin/books">图书管理</el-menu-item>
      <el-menu-item index="/admin/orders">订单管理</el-menu-item>
    </el-menu>

    <div class="admin-content">
      <h2>订单管理</h2>

      <el-table :data="orders" border stripe>
        <el-table-column prop="orderNo" label="订单号" width="200" />
        <el-table-column label="金额" width="120">
          <template #default="{ row }">¥{{ row.paymentAmount }}</template>
        </el-table-column>
        <el-table-column label="状态" width="120">
          <template #default="{ row }">{{ row.orderStatus }}</template>
        </el-table-column>
        <el-table-column label="时间" width="180">
          <template #default="{ row }">{{ row.createdAt }}</template>
        </el-table-column>
        <el-table-column label="操作" width="200">
          <template #default="{ row }">
            <el-button
              v-if="row.orderStatus === 'PAID'"
              size="small"
              @click="ship(row.id)"
            >
              发货
            </el-button>
          </template>
        </el-table-column>
      </el-table>
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref, onMounted } from 'vue'
import { ElMessage } from 'element-plus'

const orders = ref<any[]>([])

async function fetchOrders() {
  // TODO: implement admin order API
  orders.value = []
}

async function ship(id: number) {
  ElMessage.success('发货成功')
  fetchOrders()
}

onMounted(fetchOrders)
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
</style>
