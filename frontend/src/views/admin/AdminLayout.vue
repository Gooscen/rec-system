<template>
  <el-container class="admin-layout">
    <el-aside width="200px" class="admin-aside">
      <div class="logo">商户推荐后台</div>
      <el-menu
        :default-active="$route.path"
        router
        background-color="#304156"
        text-color="#bfcbd9"
        active-text-color="#409EFF"
      >
        <el-menu-item index="/admin/dashboard">看板</el-menu-item>
        <el-menu-item index="/admin/users">用户管理</el-menu-item>
        <el-menu-item index="/admin/items">商户管理</el-menu-item>
      </el-menu>
    </el-aside>
    <el-container>
      <el-header class="admin-header">
        <span class="header-title">商户推荐后台</span>
        <div class="header-right">
          <span class="username">当前用户：{{ auth.userInfo?.username || '管理员' }}</span>
          <el-button type="primary" plain size="small" @click="handleLogout">退出</el-button>
        </div>
      </el-header>
      <el-main class="admin-main">
        <router-view />
      </el-main>
    </el-container>
  </el-container>
</template>

<script setup>
import { useRouter } from 'vue-router'
import { useAuthStore } from '../../stores/auth'

const router = useRouter()
const auth = useAuthStore()

function handleLogout() {
  auth.logout()
  router.push('/login')
}
</script>

<style scoped>
.admin-layout {
  height: 100vh;
}
.admin-aside {
  background-color: #304156;
}
.admin-aside .logo {
  height: 50px;
  line-height: 50px;
  text-align: center;
  color: #fff;
  font-size: 14px;
  background-color: #263445;
}
.admin-header {
  display: flex;
  align-items: center;
  justify-content: space-between;
  background: #fff;
  border-bottom: 1px solid #e6e6e6;
  padding: 0 20px;
}
.header-title {
  font-size: 16px;
  color: #333;
}
.header-right {
  display: flex;
  align-items: center;
  gap: 16px;
}
.username {
  font-size: 14px;
  color: #666;
}
.admin-main {
  background: #f0f2f5;
  padding: 20px;
  overflow: auto;
}
</style>
