<template>
  <div class="user-manage">
    <div class="page-header">
      <h2 class="page-title">用户管理</h2>
    </div>
    <el-card class="toolbar-card">
      <el-input
        v-model="searchKeyword"
        placeholder="用户名"
        clearable
        style="width: 200px; margin-right: 12px"
      />
      <el-button type="primary" @click="load">搜索</el-button>
    </el-card>
    <el-card class="table-card">
      <el-table :data="tableData" stripe style="width: 100%">
        <el-table-column prop="username" label="用户名" min-width="120" />
        <el-table-column prop="role" label="角色" min-width="100">
          <template #default="{ row }">
            {{ row.role === 1 ? '管理员' : '注册用户' }}
          </template>
        </el-table-column>
        <el-table-column prop="status" label="账号状态" min-width="120">
          <template #default="{ row }">
            <el-switch
              v-model="row.status"
              :active-value="1"
              :inactive-value="0"
              active-text="启用"
              inactive-text="禁用"
              @change="onStatusChange(row)"
            />
          </template>
        </el-table-column>
        <el-table-column prop="createdAt" label="注册时间" min-width="180">
          <template #default="{ row }">
            {{ formatDate(row.createdAt) }}
          </template>
        </el-table-column>
        <el-table-column label="操作" width="100" fixed="right">
          <template #default="{ row }">
            <el-button type="primary" link size="small" disabled>编辑</el-button>
          </template>
        </el-table-column>
      </el-table>
      <el-pagination
        v-model:current-page="page"
        :page-size="size"
        :total="total"
        layout="prev, pager, next"
        @current-change="load"
      />
    </el-card>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { getUserList, updateUserStatus } from '../../api/admin/user'

const searchKeyword = ref('')
const tableData = ref([])
const page = ref(1)
const size = ref(10)
const total = ref(0)

function formatDate(d) {
  if (!d) return ''
  return new Date(d).toLocaleString('zh-CN')
}

async function load() {
  const data = await getUserList({
    page: page.value,
    size: size.value,
    keyword: searchKeyword.value || undefined
  })
  tableData.value = data?.list || []
  total.value = data?.total ?? 0
}

async function onStatusChange(row) {
  await updateUserStatus(row.userId, row.status)
}

onMounted(load)
</script>

<style scoped>
.user-manage {
  display: flex;
  flex-direction: column;
  gap: 16px;
}
.page-header {
  margin-bottom: 0;
}
.page-title {
  margin: 0;
  font-size: 18px;
  font-weight: 500;
  color: #333;
}
.toolbar-card,
.table-card {
  margin-bottom: 0;
}
.el-pagination {
  margin-top: 16px;
}
</style>
