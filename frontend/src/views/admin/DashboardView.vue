<template>
  <div class="dashboard">
    <div class="page-header">
      <h2>数据统计看板</h2>
    </div>
    <el-row :gutter="16" class="stat-cards">
      <el-col :span="6">
        <el-card shadow="hover">
          <div class="stat-label">总用户数</div>
          <div class="stat-value">{{ stats.totalUsers }}</div>
        </el-card>
      </el-col>
      <el-col :span="6">
        <el-card shadow="hover">
          <div class="stat-label">总商户数</div>
          <div class="stat-value">{{ stats.totalItems }}</div>
        </el-card>
      </el-col>
      <el-col :span="6">
        <el-card shadow="hover">
          <div class="stat-label">今日推荐次数</div>
          <div class="stat-value">{{ stats.todayRecommendations }}</div>
        </el-card>
      </el-col>
      <el-col :span="6">
        <el-card shadow="hover">
          <div class="stat-label">推荐点击率(%)</div>
          <div class="stat-value">{{ stats.clickRate }}</div>
        </el-card>
      </el-col>
    </el-row>
    <el-card class="chart-card" shadow="never">
      <template #header>
        <span>商户曝光量 Top 10</span>
      </template>
      <el-table :data="stats.topExposure" stripe>
        <el-table-column prop="itemId" label="商户ID" />
        <el-table-column prop="count" label="曝光次数" />
      </el-table>
    </el-card>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { getStats } from '../../api/admin/stats'

const stats = ref({
  totalUsers: 0,
  totalItems: 0,
  todayRecommendations: 0,
  todayClicks: 0,
  clickRate: 0,
  topExposure: []
})

async function load() {
  try {
    const data = await getStats()
    stats.value = data || stats.value
  } catch {
    stats.value.topExposure = []
  }
}

onMounted(load)
</script>

<style scoped>
.dashboard {
  padding: 0;
}
.page-header h2 {
  margin: 0 0 16px 0;
  font-size: 18px;
  font-weight: 500;
}
.stat-cards {
  margin-bottom: 20px;
}
.stat-label {
  font-size: 14px;
  color: #909399;
  margin-bottom: 8px;
}
.stat-value {
  font-size: 24px;
  font-weight: 500;
}
.chart-card {
  margin-top: 16px;
}
</style>
