<template>
  <div class="register-page">
    <el-card class="register-card" shadow="never">
      <template #header>
        <div class="card-header">注册</div>
      </template>
      <el-form :model="form" label-position="top">
        <el-form-item label="用户名">
          <el-input v-model="form.username" placeholder="请输入用户名" />
        </el-form-item>
        <el-form-item label="密码">
          <el-input v-model="form.password" type="password" placeholder="请输入密码" show-password />
        </el-form-item>
        <el-form-item label="确认密码">
          <el-input v-model="form.confirmPassword" type="password" placeholder="请再次输入密码" show-password />
        </el-form-item>
        <el-form-item>
          <el-button type="primary" style="width: 100%" :loading="loading" @click="onRegister">注册</el-button>
        </el-form-item>
      </el-form>
      <p class="tip">已有账号？<router-link to="/login">去登录</router-link></p>
    </el-card>
  </div>
</template>

<script setup>
import { ref } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { useAuthStore } from '../stores/auth'
import { register } from '../api/auth'

const router = useRouter()
const auth = useAuthStore()
const loading = ref(false)
const form = ref({ username: '', password: '', confirmPassword: '' })

async function onRegister() {
  if (!form.value.username?.trim()) {
    ElMessage.warning('请输入用户名')
    return
  }
  if (form.value.password !== form.value.confirmPassword) {
    ElMessage.warning('两次密码不一致')
    return
  }
  loading.value = true
  try {
    const res = await register({ username: form.value.username, password: form.value.password })
    auth.setAuth(res.token, { user_id: res.userId, username: res.username, role: res.role })
    router.push('/home')
  } finally {
    loading.value = false
  }
}
</script>

<style scoped>
.register-page {
  min-height: 100vh;
  display: flex;
  align-items: center;
  justify-content: center;
  background: #f0f2f5;
}
.register-card {
  width: 400px;
}
.card-header {
  font-size: 18px;
  font-weight: 500;
  text-align: center;
}
.tip {
  margin-top: 16px;
  font-size: 12px;
  color: #909399;
  text-align: center;
}
.tip a {
  color: #409eff;
}
</style>
