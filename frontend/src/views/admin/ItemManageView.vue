<template>
  <div class="item-manage">
    <div class="page-header">
      <h2>商户管理</h2>
    </div>
    <el-card class="toolbar-card">
      <el-input
        v-model="searchKeyword"
        placeholder="商户名称"
        clearable
        style="width: 200px; margin-right: 12px"
      />
      <el-select v-model="searchCategory" placeholder="类别" clearable style="width: 120px; margin-right: 12px">
        <el-option label="中餐" value="中餐" />
        <el-option label="日料" value="日料" />
        <el-option label="咖啡" value="咖啡" />
        <el-option label="烘焙" value="烘焙" />
        <el-option label="火锅" value="火锅" />
        <el-option label="西餐" value="西餐" />
      </el-select>
      <el-button type="primary" style="margin-right: 12px" @click="load">搜索</el-button>
      <el-button type="primary" @click="openDialog()">新增商户</el-button>
    </el-card>
    <el-card class="table-card">
      <el-table :data="tableData" stripe>
        <el-table-column prop="itemName" label="商户名称" min-width="120" />
        <el-table-column prop="category" label="类别" width="100" />
        <el-table-column prop="avgRating" label="评分" width="80" />
        <el-table-column prop="isActive" label="状态" width="100">
          <template #default="{ row }">
            <el-switch
              v-model="row.isActive"
              :active-value="1"
              :inactive-value="0"
              active-text="上架"
              inactive-text="下架"
              @change="onStatusChange(row)"
            />
          </template>
        </el-table-column>
        <el-table-column prop="sourcePlatform" label="来源" width="100" />
        <el-table-column label="操作" width="120" fixed="right">
          <template #default="{ row }">
            <el-button type="primary" link size="small" @click="openDialog(row)">编辑</el-button>
          </template>
        </el-table-column>
      </el-table>
      <el-pagination
        :current-page="page"
        :page-size="size"
        :total="total"
        layout="prev, pager, next"
        @current-change="(p) => { page = p; load(); }"
      />
    </el-card>
    <el-dialog v-model="dialogVisible" :title="editingItem?.itemId ? '编辑商户' : '新增商户'" width="500px">
      <el-form :model="form" label-width="80px">
        <el-form-item label="名称">
          <el-input v-model="form.itemName" placeholder="商户名称" />
        </el-form-item>
        <el-form-item label="类别">
          <el-input v-model="form.category" placeholder="如中餐、日料" />
        </el-form-item>
        <el-form-item label="地址">
          <el-input v-model="form.address" placeholder="地址" />
        </el-form-item>
        <el-form-item label="评分">
          <el-input-number v-model="form.avgRating" :min="0" :max="1" :step="0.1" />
        </el-form-item>
        <el-form-item label="来源">
          <el-input v-model="form.sourcePlatform" placeholder="如 Yelp、Foursquare" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" @click="saveItem">确定</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { getItemList, createItem, updateItem, updateItemStatus } from '../../api/admin/item'

const searchKeyword = ref('')
const searchCategory = ref('')
const tableData = ref([])
const page = ref(1)
const size = ref(10)
const total = ref(0)
const dialogVisible = ref(false)
const editingItem = ref(null)
const form = ref({
  itemName: '',
  category: '',
  address: '',
  avgRating: 0.8,
  sourcePlatform: ''
})

async function load() {
  const data = await getItemList({
    page: page.value,
    size: size.value,
    keyword: searchKeyword.value || undefined,
    category: searchCategory.value || undefined
  })
  tableData.value = data?.list || []
  total.value = data?.total ?? 0
}

function openDialog(row) {
  editingItem.value = row || null
  if (row) {
    form.value = {
      itemName: row.itemName,
      category: row.category || '',
      address: row.address || '',
      avgRating: row.avgRating != null ? Number(row.avgRating) : 0.8,
      sourcePlatform: row.sourcePlatform || ''
    }
  } else {
    form.value = {
      itemName: '',
      category: '',
      address: '',
      avgRating: 0.8,
      sourcePlatform: ''
    }
  }
  dialogVisible.value = true
}

async function saveItem() {
  if (editingItem.value?.itemId) {
    await updateItem(editingItem.value.itemId, form.value)
  } else {
    await createItem(form.value)
  }
  dialogVisible.value = false
  load()
}

async function onStatusChange(row) {
  await updateItemStatus(row.itemId, row.isActive)
}

onMounted(load)
</script>

<style scoped>
.item-manage {
  display: flex;
  flex-direction: column;
  gap: 16px;
}
.page-header h2 {
  margin: 0;
  font-size: 18px;
  font-weight: 500;
}
.toolbar-card,
.table-card {
  margin-bottom: 0;
}
.el-pagination {
  margin-top: 16px;
}
</style>
