<template>
  <el-header class="app-header">
    <div class="container header-content">
      <router-link to="/" class="logo">📚 网上书店</router-link>

      <div class="search-bar">
        <el-input
          v-model="keyword"
          placeholder="搜索图书、作者、ISBN..."
          :prefix-icon="Search"
          clearable
          @keyup.enter="doSearch"
        />
      </div>

      <div class="nav-links">
        <router-link to="/cart" class="nav-link">
          <el-badge :value="cartStore.totalCount()" :hidden="cartStore.totalCount() === 0">
            <el-icon size="22"><ShoppingCart /></el-icon>
          </el-badge>
          <span>购物车</span>
        </router-link>

        <template v-if="authStore.isLoggedIn">
          <el-dropdown>
            <span class="nav-link user-link">
              <el-icon><User /></el-icon>
              {{ authStore.user?.username }}
              <el-icon><ArrowDown /></el-icon>
            </span>
            <template #dropdown>
              <el-dropdown-menu>
                <el-dropdown-item @click="$router.push('/orders')">我的订单</el-dropdown-item>
                <el-dropdown-item v-if="authStore.isAdmin" @click="$router.push('/admin')">管理后台</el-dropdown-item>
                <el-dropdown-item divided @click="logout">退出登录</el-dropdown-item>
              </el-dropdown-menu>
            </template>
          </el-dropdown>
        </template>

        <template v-else>
          <router-link to="/login" class="nav-link">登录</router-link>
          <router-link to="/register" class="nav-link">注册</router-link>
        </template>
      </div>
    </div>
  </el-header>
</template>

<script setup lang="ts">
import { ref } from 'vue'
import { useRouter } from 'vue-router'
import { useAuthStore } from '@/stores/authStore'
import { useCartStore } from '@/stores/cartStore'
import { Search, ShoppingCart, User, ArrowDown } from '@element-plus/icons-vue'

const router = useRouter()
const authStore = useAuthStore()
const cartStore = useCartStore()
const keyword = ref('')

function doSearch() {
  if (keyword.value.trim()) {
    router.push({ name: 'search', query: { keyword: keyword.value.trim() } })
  }
}

function logout() {
  authStore.logout()
  router.push('/')
}
</script>

<style scoped>
.app-header {
  background: #fff;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.06);
  height: 60px;
  padding: 0;
  position: sticky;
  top: 0;
  z-index: 100;
}

.header-content {
  display: flex;
  align-items: center;
  height: 60px;
  gap: 24px;
}

.logo {
  font-size: 20px;
  font-weight: 700;
  color: #409eff;
  white-space: nowrap;
}

.search-bar {
  flex: 1;
  max-width: 500px;
}

.nav-links {
  display: flex;
  align-items: center;
  gap: 16px;
  margin-left: auto;
}

.nav-link {
  display: flex;
  align-items: center;
  gap: 4px;
  color: #666;
  font-size: 14px;
  cursor: pointer;
}

.nav-link:hover {
  color: #409eff;
}

.user-link {
  white-space: nowrap;
}
</style>
