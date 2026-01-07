<template>
  <div class="page">
    <el-card class="hero" shadow="never">
      <div class="hero-left">
        <div class="hero-title">公司信息发布</div>
        <div class="hero-sub">统一发布新产品资料、培训资料、公司政策等，让一线快速获取</div>
      </div>
      <div class="hero-actions">
        <el-button plain @click="load">刷新</el-button>
        <el-button type="primary" :disabled="!canAdd" @click="add">新建发布</el-button>
      </div>
    </el-card>

    <el-card class="toolbar" shadow="never">
      <div class="filters">
        <el-input v-model="q" placeholder="搜索标题 / 内容" clearable prefix-icon="Search" class="w-240" />
        <el-select v-model="typeFilter" placeholder="按类型筛选" clearable class="w-180">
          <el-option v-for="opt in typeOptions" :key="opt.value" :label="opt.label" :value="opt.value" />
        </el-select>
      </div>
      <div class="actions">
        <el-button :disabled="!canUpdate || !selectedId" @click="editSelected">编辑</el-button>
        <el-button type="danger" :disabled="!canUpdate || !selectedId" @click="removeSelected">删除</el-button>
      </div>
    </el-card>

    <el-card shadow="never">
      <el-radio-group v-model="selectedId" style="width: 100%">
        <el-table
          :data="filtered"
          border
          style="width: 100%"
          highlight-current-row
          :current-row-key="selectedId"
          row-key="id"
          @row-click="onRowClick"
        >
          <el-table-column label="" width="54" align="center">
            <template #default="{ row }">
              <el-radio :label="row.id"><span /></el-radio>
            </template>
          </el-table-column>
          <el-table-column prop="title" label="标题" min-width="200" show-overflow-tooltip />
          <el-table-column label="类型" width="140">
            <template #default="{ row }">
              <el-tag type="info" size="small">{{ typeLabel(row?.infoType) }}</el-tag>
            </template>
          </el-table-column>
          <el-table-column prop="content" label="内容" min-width="280" show-overflow-tooltip />
          <el-table-column label="附件" width="120" align="center">
            <template #default="{ row }">
              <el-button link type="primary" @click.stop="view(row.id)">查看</el-button>
            </template>
          </el-table-column>
          <el-table-column prop="createTime" label="发布时间" width="180" />
        </el-table>
      </el-radio-group>
    </el-card>
  </div>
</template>

<script setup lang="ts">
import { computed, onMounted, ref } from 'vue'
import { http, unwrap } from '@/lib/http'
import { useRouter } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import { useAuthStore } from '@/stores/auth'

const router = useRouter()
const store = useAuthStore()
const q = ref('')
const list = ref<any[]>([])
const selectedId = ref<string>('')
const typeFilter = ref<string | undefined>(undefined)

const canAdd = computed(() => store.has('crm/company-info', 'add'))
const canUpdate = computed(() => store.has('crm/company-info', 'update'))

const typeOptions = [
  { label: '新产品资料', value: 'PRODUCT' },
  { label: '培训资料', value: 'TRAINING' },
  { label: '公司政策', value: 'POLICY' },
  { label: '其他', value: 'OTHER' }
]

const filtered = computed(() => {
  const v = q.value.trim()
  return list.value.filter((it) => {
    const typeText = typeLabel(it?.infoType)
    const hitSearch = !v || it?.title?.includes(v) || it?.content?.includes(v) || typeText.includes(v)
    const hitType = !typeFilter.value || it?.infoType === typeFilter.value
    return hitSearch && hitType
  })
})

function typeLabel(value: string) {
  return typeOptions.find((it) => it.value === value)?.label || value || ''
}

async function load() {
  try {
    list.value = await unwrap(http.get('/api/admin/crm/company-infos'))
    if (selectedId.value && !list.value.some((it) => it.id === selectedId.value)) {
      selectedId.value = ''
    }
  } catch (e: any) {
    ElMessage.error(e?.message || '加载失败')
  }
}

function add() {
  router.push('/admin/company-info/new')
}

function view(id: string) {
  router.push(`/admin/company-info/${id}`)
}

function editSelected() {
  if (!selectedId.value) return
  view(selectedId.value)
}

async function removeSelected() {
  if (!selectedId.value) return
  try {
    await ElMessageBox.confirm('确认删除该公司信息？', '提示', { type: 'warning' })
    await unwrap(http.post(`/api/admin/crm/company-infos/${selectedId.value}/delete`))
    ElMessage.success('已删除')
    selectedId.value = ''
    await load()
  } catch (e: any) {
    if (e?.message) ElMessage.error(e.message)
  } finally {
    ElMessageBox.close()
  }
}

function onRowClick(row: any) {
  if (row?.id) selectedId.value = row.id
}

onMounted(load)
</script>

<style scoped>
.page {
  display: flex;
  flex-direction: column;
  gap: 12px;
}
.hero {
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 16px 20px;
  background: linear-gradient(135deg, #eef4ff, #f7fbff);
}
.hero-title {
  font-size: 18px;
  font-weight: 600;
  color: #1f2d3d;
}
.hero-sub {
  color: #5c6b7a;
  margin-top: 4px;
  font-size: 13px;
}
.hero-actions {
  display: flex;
  gap: 8px;
}
.toolbar {
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 10px 16px;
}
.filters,
.actions {
  display: flex;
  gap: 10px;
  align-items: center;
}
.w-240 {
  width: 240px;
}
.w-180 {
  width: 180px;
}
</style>
