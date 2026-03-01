<template>
  <div class="profile-page">
    <div class="page-header">
      <h2>个人中心</h2>
    </div>
    <el-tabs v-model="activeTab">
      <el-tab-pane label="历史足迹" name="history" />
      <el-tab-pane label="历史评价" name="reviews" />
      <el-tab-pane label="收藏夹" name="favorites" />
    </el-tabs>
    <div v-if="activeTab === 'history'" class="tab-content">
      <el-table :data="historyList" stripe>
        <el-table-column prop="itemName" label="商户名称" />
        <el-table-column prop="category" label="类别" width="100" />
        <el-table-column prop="address" label="地址" show-overflow-tooltip />
        <el-table-column label="操作" width="100">
          <template #default="{ row }">
            <el-button type="primary" link size="small" @click="goDetail(row.itemId)">查看</el-button>
          </template>
        </el-table-column>
      </el-table>
      <el-pagination
        :current-page="historyPage"
        :page-size="10"
        :total="historyTotal"
        layout="prev, pager, next"
        @current-change="(p) => { historyPage = p; loadHistory(); }"
      />
    </div>
    <div v-if="activeTab === 'reviews'" class="tab-content">
      <el-table :data="reviewList" stripe>
        <el-table-column prop="itemName" label="商户名称" />
        <el-table-column prop="rating" label="评分" width="100">
          <template #default="{ row }">
            <el-rate :model-value="row.rating" disabled :max="1" />
          </template>
        </el-table-column>
        <el-table-column prop="reviewText" label="评价内容" show-overflow-tooltip />
        <el-table-column prop="reviewDate" label="评价时间" width="180">
          <template #default="{ row }">
            {{ formatDate(row.reviewDate) }}
          </template>
        </el-table-column>
        <el-table-column label="操作" width="100">
          <template #default="{ row }">
            <el-button type="primary" link size="small" @click="goDetail(row.itemId)">查看商户</el-button>
          </template>
        </el-table-column>
      </el-table>
      <el-pagination
        :current-page="reviewPage"
        :page-size="10"
        :total="reviewTotal"
        layout="prev, pager, next"
        @current-change="(p) => { reviewPage = p; loadReviews(); }"
      />
    </div>
    <div v-if="activeTab === 'favorites'" class="tab-content">
      <el-table :data="favoriteList" stripe>
        <el-table-column prop="itemName" label="商户名称" />
        <el-table-column prop="category" label="类别" width="100" />
        <el-table-column prop="address" label="地址" show-overflow-tooltip />
        <el-table-column label="操作" width="100">
          <template #default="{ row }">
            <el-button type="primary" link size="small" @click="goDetail(row.itemId)">查看</el-button>
          </template>
        </el-table-column>
      </el-table>
      <el-pagination
        :current-page="favoritePage"
        :page-size="10"
        :total="favoriteTotal"
        layout="prev, pager, next"
        @current-change="(p) => { favoritePage = p; loadFavorites(); }"
      />
    </div>
  </div>
</template>

<script setup>
import { ref, computed, onMounted, watch } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { getHistoryList } from '../../api/history'
import { getFavoriteList } from '../../api/favorite'
import { getMyReviews } from '../../api/review'

const route = useRoute()
const router = useRouter()
const activeTab = ref('history')
const historyList = ref([])
const historyPage = ref(1)
const historyTotal = ref(0)
const reviewList = ref([])
const reviewPage = ref(1)
const reviewTotal = ref(0)
const favoriteList = ref([])
const favoritePage = ref(1)
const favoriteTotal = ref(0)

const tabFromRoute = computed(() => {
  const p = route.path
  if (p.includes('reviews')) return 'reviews'
  if (p.includes('favorites')) return 'favorites'
  return 'history'
})

watch(tabFromRoute, (t) => { activeTab.value = t }, { immediate: true })
watch(activeTab, (name) => {
  if (route.path !== '/profile/' + name) router.replace('/profile/' + name)
  if (name === 'history') loadHistory()
  if (name === 'reviews') loadReviews()
  if (name === 'favorites') loadFavorites()
})

async function loadHistory() {
  const data = await getHistoryList(historyPage.value, 10)
  historyList.value = data?.list || []
  historyTotal.value = data?.total ?? 0
}

async function loadReviews() {
  const data = await getMyReviews(reviewPage.value, 10)
  reviewList.value = data?.list || []
  reviewTotal.value = data?.total ?? 0
}

function formatDate(d) {
  if (!d) return ''
  return new Date(d).toLocaleString('zh-CN')
}

async function loadFavorites() {
  const data = await getFavoriteList(favoritePage.value, 10)
  favoriteList.value = data?.list || []
  favoriteTotal.value = data?.total ?? 0
}

function goDetail(itemId) {
  router.push('/item/' + itemId)
}

watch(activeTab, (name) => {
  if (name === 'history') loadHistory()
  if (name === 'reviews') loadReviews()
  if (name === 'favorites') loadFavorites()
})
onMounted(() => {
  if (activeTab.value === 'history') loadHistory()
  if (activeTab.value === 'reviews') loadReviews()
  if (activeTab.value === 'favorites') loadFavorites()
})
</script>

<style scoped>
.profile-page {
  padding: 20px;
  max-width: 900px;
  margin: 0 auto;
}
.page-header h2 {
  margin: 0 0 16px 0;
  font-size: 18px;
  font-weight: 500;
}
.tab-content {
  margin-top: 16px;
}
.tip {
  color: #909399;
  font-size: 14px;
}
.el-pagination {
  margin-top: 16px;
}
</style>
