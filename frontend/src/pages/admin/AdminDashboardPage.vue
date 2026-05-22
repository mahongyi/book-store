<template>
  <div class="admin-layout">
    <el-menu mode="vertical" class="admin-sidebar" router>
      <el-menu-item index="/admin">仪表盘</el-menu-item>
      <el-menu-item index="/admin/books">图书管理</el-menu-item>
      <el-menu-item index="/admin/orders">订单管理</el-menu-item>
    </el-menu>

    <div class="admin-content">
      <h2>管理后台</h2>
      <el-row :gutter="20">
        <el-col :span="8">
          <el-card>
            <p>欢迎使用网上书店管理后台</p>
          </el-card>
        </el-col>
      </el-row>
    </div>
  </div>
</template>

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
