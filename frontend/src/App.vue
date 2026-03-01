<template>
  <div class="app">
    <header v-if="showConsumerNav" class="consumer-nav">
      <router-link to="/home">首页</router-link>
      <router-link to="/search">搜索</router-link>
      <router-link to="/profile/history">个人中心</router-link>
      <template v-if="auth.token">
        <span class="user">{{ auth.userInfo?.username }}</span>
        <a href="#" @click.prevent="logout">退出</a>
      </template>
      <template v-else>
        <router-link to="/login">登录</router-link>
        <router-link to="/register">注册</router-link>
      </template>
    </header>
    <router-view />
  </div>
</template>

<script setup>
import { computed } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { useAuthStore } from './stores/auth'

const route = useRoute()
const router = useRouter()
const auth = useAuthStore()

const showConsumerNav = computed(() => {
  const p = route.path
  return p === '/home' || p === '/search' || p.startsWith('/item') || p.startsWith('/profile')
})

function logout() {
  auth.logout()
  router.push('/login')
}
</script>

<style scoped>
.consumer-nav {
  display: flex;
  align-items: center;
  gap: 24px;
  padding: 12px 24px;
  background: #fff;
  border-bottom: 1px solid #e6e6e6;
}
.consumer-nav a {
  color: #333;
  text-decoration: none;
}
.consumer-nav a.router-link-active {
  color: #409eff;
}
.consumer-nav .user {
  margin-left: auto;
  color: #666;
  font-size: 14px;
}
.consumer-nav a[href="#"] {
  margin-left: 8px;
}
</style>
