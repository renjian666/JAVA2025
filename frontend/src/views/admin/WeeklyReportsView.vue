<template>
  <div>
    <div style="margin-bottom: 12px; display: flex; gap: 8px; align-items: center">
      <el-input v-model="q" placeholder="周报名称/内容/人员" style="width: 260px" />
      <el-button type="primary" @click="load">查询</el-button>
      <el-button :disabled="!canAdd" @click="add">新建</el-button>
      <el-button :disabled="!canUpdate || !selectedId" @click="editSelected">修改</el-button>
      <el-button :disabled="!canUpdate || !selectedId" @click="submitSelected">提交</el-button>
      <el-button type="danger" :disabled="!canUpdate || !selectedId" @click="removeSelected">删除</el-button>
      <el-button @click="load">刷新</el-button>
    </div>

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
        <el-table-column label="" width="60" align="center">
          <template #default="{ row }">
            <el-radio :label="row.id"><span /></el-radio>
          </template>
        </el-table-column>
        <el-table-column prop="reportTime" label="周报时间" width="180" />
        <el-table-column prop="reportName" label="周报名称" min-width="160" show-overflow-tooltip />
        <el-table-column prop="content" label="周报内容" min-width="220" show-overflow-tooltip />
        <el-table-column prop="remark" label="周报备注" min-width="200" show-overflow-tooltip />
        <el-table-column label="人员" width="140">
          <template #default="{ row }">
            {{ row?.user?.name || '' }}
          </template>
        </el-table-column>
        <el-table-column prop="status" label="状态" width="120" />
      </el-table>
    </el-radio-group>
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

const canAdd = computed(() => store.has('daily/weekly-report', 'add'))
const canUpdate = computed(() => store.has('daily/weekly-report', 'update'))

const filtered = computed(() => {
  const v = q.value.trim()
  if (!v) return list.value
  return list.value.filter((it) => {
    return (
      it?.reportName?.includes(v) ||
      it?.content?.includes(v) ||
      it?.user?.name?.includes(v)
    )
  })
})

async function load() {
  try {
    list.value = await unwrap(http.get('/api/admin/daily/weekly-reports'))
    if (selectedId.value && !list.value.some((it) => it.id === selectedId.value)) {
      selectedId.value = ''
    }
  } catch (e: any) {
    ElMessage.error(e?.message || '加载失败')
  }
}

function add() {
  router.push('/admin/weekly-reports/new')
}

function edit(id: string) {
  router.push(`/admin/weekly-reports/${id}`)
}

function editSelected() {
  if (!selectedId.value) return
  edit(selectedId.value)
}

async function submitSelected() {
  if (!selectedId.value) return
  try {
    await ElMessageBox.confirm('确认提交该周报？', '提示', { type: 'warning' })
    await unwrap(http.post(`/api/admin/daily/weekly-reports/${selectedId.value}/submit`))
    ElMessage.success('已提交')
    await load()
  } catch (e: any) {
    if (e?.message) ElMessage.error(e.message)
  }
}

async function removeSelected() {
  if (!selectedId.value) return
  try {
    await ElMessageBox.confirm('确认删除该周报？', '提示', { type: 'warning' })
    await unwrap(http.post(`/api/admin/daily/weekly-reports/${selectedId.value}/delete`))
    ElMessage.success('已删除')
    selectedId.value = ''
    await load()
  } catch (e: any) {
    if (e?.message) ElMessage.error(e.message)
  }
}

function onRowClick(row: any) {
  if (row?.id) selectedId.value = row.id
}

onMounted(load)
</script>
