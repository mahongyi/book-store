<template>
  <el-footer class="app-footer">
    <div class="container footer-content">
      <p>&copy; {{ new Date().getFullYear() }} 网上书店. All rights reserved.</p>
    </div>
  </el-footer>
</template>

<style scoped>
.app-footer {
  background: #fff;
  border-top: 1px solid #eee;
  padding: 0;
  height: 60px;
}

.footer-content {
  display: flex;
  align-items: center;
  justify-content: center;
  height: 60px;
  color: #999;
  font-size: 13px;
}
</style>
