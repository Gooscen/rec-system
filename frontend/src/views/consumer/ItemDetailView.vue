<template>
  <div class="detail-page" v-loading="loading">
    <el-card v-if="item" class="main-card">
      <div class="header">
        <h2>{{ item.itemName }}</h2>
        <el-tag v-if="item.category" size="small">{{ item.category }}</el-tag>
        <el-rate v-model="item.avgRating" disabled show-score text-color="#ff9900" :max="1" />
        <p class="address">{{ item.address }}</p>
        <el-button :type="isFavorite ? 'primary' : 'default'" @click="toggleFavorite">
          {{ isFavorite ? '已收藏' : '收藏' }}
        </el-button>
      </div>
      <el-divider />
      <h3>评价</h3>
      <el-form v-if="auth.token" class="review-form" @submit.prevent="submitReview">
        <el-rate v-model="form.rating" :max="1" show-score />
        <el-input v-model="form.reviewText" type="textarea" placeholder="写下你的评价" :rows="3" />
        <el-button type="primary" size="small" native-type="submit">提交</el-button>
      </el-form>
      <div class="review-list">
        <el-card v-for="r in reviews" :key="r.reviewId" class="review-card">
          <div class="review-meta">用户 {{ r.userId }} · {{ formatDate(r.reviewDate) }}</div>
          <el-rate v-model="r.rating" disabled :max="1" />
          <p v-if="r.reviewText">{{ r.reviewText }}</p>
        </el-card>
      </div>
      <el-pagination
        v-if="reviewTotal > size"
        :current-page="reviewPage"
        :page-size="size"
        :total="reviewTotal"
        layout="prev, pager, next"
        @current-change="(p) => { reviewPage = p; loadReviews(); }"
      />
    </el-card>
  </div>
</template>

<script setup>
import { ref, computed, onMounted, watch } from 'vue'
import { useRoute } from 'vue-router'
import { ElMessage } from 'element-plus'
import { useAuthStore } from '../../stores/auth'
import { getItemDetail } from '../../api/item'
import { getReviewList, submitReview as submitReviewApi } from '../../api/review'
import { checkFavorite, addFavorite, removeFavorite } from '../../api/favorite'
import { recordHistory } from '../../api/history'

const route = useRoute()
const auth = useAuthStore()
const loading = ref(true)
const item = ref(null)
const isFavorite = ref(false)
const reviews = ref([])
const reviewPage = ref(1)
const reviewTotal = ref(0)
const size = ref(10)
const form = ref({ rating: 0.8, reviewText: '' })

const itemId = computed(() => route.params.itemId)

async function loadItem() {
  if (!itemId.value) return
  loading.value = true
  try {
    item.value = await getItemDetail(itemId.value)
    recordHistory(itemId.value).catch(() => {})
    if (auth.token) {
      isFavorite.value = await checkFavorite(itemId.value)
    }
  } finally {
    loading.value = false
  }
}

async function loadReviews() {
  const data = await getReviewList(itemId.value, reviewPage.value, size.value)
  reviews.value = data?.list || []
  reviewTotal.value = data?.total ?? 0
}

function formatDate(d) {
  if (!d) return ''
  const t = new Date(d)
  return t.toLocaleString('zh-CN')
}

async function toggleFavorite() {
  if (!auth.token) {
    ElMessage.warning('请先登录')
    return
  }
  try {
    if (isFavorite.value) {
      await removeFavorite(itemId.value)
      isFavorite.value = false
    } else {
      await addFavorite(itemId.value)
      isFavorite.value = true
    }
  } catch (_) {}
}

async function submitReview() {
  if (!auth.token) return
  if (form.value.rating == null) {
    ElMessage.warning('请选择评分')
    return
  }
  await submitReviewApi({
    itemId: itemId.value,
    rating: form.value.rating,
    reviewText: form.value.reviewText
  })
  ElMessage.success('评价成功')
  form.value.reviewText = ''
  loadReviews()
}

watch(itemId, loadItem)
onMounted(() => {
  loadItem()
  loadReviews()
})
</script>

<style scoped>
.detail-page {
  padding: 20px;
  max-width: 700px;
  margin: 0 auto;
}
.header h2 {
  margin: 0 0 8px 0;
  font-size: 20px;
}
.address {
  margin: 8px 0;
  font-size: 14px;
  color: #606266;
}
.review-form {
  margin-bottom: 16px;
}
.review-form .el-rate {
  margin-bottom: 8px;
}
.review-form .el-input {
  margin-bottom: 8px;
}
.review-list {
  display: flex;
  flex-direction: column;
  gap: 8px;
}
.review-card .review-meta {
  font-size: 12px;
  color: #909399;
  margin-bottom: 4px;
}
</style>
