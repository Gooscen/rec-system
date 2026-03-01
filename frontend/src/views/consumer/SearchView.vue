<template>
  <div class="search-page">
    <div class="toolbar">
      <el-input
        v-model="keyword"
        placeholder="搜索商户名称或地址"
        clearable
        style="width: 240px; margin-right: 12px"
        @keyup.enter="onSearch"
      />
      <el-select v-model="category" placeholder="类别" clearable style="width: 120px; margin-right: 12px">
        <el-option label="中餐" value="中餐" />
        <el-option label="日料" value="日料" />
        <el-option label="咖啡" value="咖啡" />
        <el-option label="烘焙" value="烘焙" />
        <el-option label="火锅" value="火锅" />
        <el-option label="西餐" value="西餐" />
      </el-select>
      <el-button type="primary" @click="onSearch">搜索</el-button>
    </div>
    <div class="card-list">
      <el-card v-for="item in list" :key="item.itemId" class="item-card" shadow="hover" @click="goDetail(item.itemId)">
        <div class="card-body">
          <h3>{{ item.itemName }}</h3>
          <el-tag v-if="item.category" size="small">{{ item.category }}</el-tag>
          <el-rate v-model="item.avgRating" disabled show-score text-color="#ff9900" :max="1" />
          <p class="address">{{ item.address }}</p>
        </div>
      </el-card>
    </div>
    <el-pagination
      v-if="total > 0"
      :current-page="page"
      :page-size="size"
      :total="total"
      layout="prev, pager, next"
      @current-change="(p) => { page = p; load(); }"
    />
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { searchItems } from '../../api/item'

const router = useRouter()
const keyword = ref('')
const category = ref('')
const list = ref([])
const page = ref(1)
const size = ref(10)
const total = ref(0)

async function load() {
  const data = await searchItems({
    keyword: keyword.value || undefined,
    category: category.value || undefined,
    page: page.value,
    size: size.value
  })
  list.value = data?.list || []
  total.value = data?.total ?? 0
}

function onSearch() {
  page.value = 1
  load()
}

function goDetail(itemId) {
  router.push('/item/' + itemId)
}

onMounted(load)
</script>

<style scoped>
.search-page {
  padding: 20px;
  max-width: 900px;
  margin: 0 auto;
}
.toolbar {
  margin-bottom: 16px;
}
.card-list {
  display: flex;
  flex-direction: column;
  gap: 12px;
  margin-bottom: 16px;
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
</style>
