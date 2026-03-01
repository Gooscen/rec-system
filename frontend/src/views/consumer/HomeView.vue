<template>
  <div class="home-page">
    <div class="page-header">
      <h2>为你推荐</h2>
    </div>
    <div v-if="loading" class="skeleton-wrap">
      <el-skeleton :rows="5" animated />
    </div>
    <div v-else class="card-list">
      <el-card v-for="item in list" :key="item.itemId" class="item-card" shadow="hover" @click="goDetail(item.itemId)">
        <div class="card-body">
          <h3>{{ item.itemName }}</h3>
          <el-tag v-if="item.category" size="small">{{ item.category }}</el-tag>
          <el-rate v-model="item.avgRating" disabled show-score text-color="#ff9900" :max="1" />
          <p class="address">{{ item.address }}</p>
        </div>
      </el-card>
    </div>
    <div v-if="!loading && list.length === 0" class="empty">暂无推荐，请先<router-link to="/login">登录</router-link></div>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { getRecommend } from '../../api/item'

const router = useRouter()
const loading = ref(true)
const list = ref([])

async function load() {
  loading.value = true
  try {
    const data = await getRecommend(10)
    list.value = Array.isArray(data) ? data : []
  } catch {
    list.value = []
  } finally {
    loading.value = false
  }
}

function goDetail(itemId) {
  router.push('/item/' + itemId)
}

onMounted(load)
</script>

<style scoped>
.home-page {
  padding: 20px;
  max-width: 900px;
  margin: 0 auto;
}
.page-header h2 {
  margin: 0 0 16px 0;
  font-size: 18px;
  font-weight: 500;
}
.skeleton-wrap {
  padding: 20px 0;
}
.card-list {
  display: flex;
  flex-direction: column;
  gap: 12px;
}
.item-card {
  cursor: pointer;
}
.card-body h3 {
  margin: 0 0 8px 0;
  font-size: 16px;
}
.address {
  margin: 8px 0 0 0;
  font-size: 12px;
  color: #909399;
}
.empty {
  text-align: center;
  color: #909399;
  padding: 40px 0;
}
.empty a {
  color: #409eff;
}
</style>
