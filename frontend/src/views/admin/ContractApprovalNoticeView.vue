<template>
  <div>
    <div style="display: flex; justify-content: space-between; align-items: center; margin-bottom: 12px">
      <div style="font-weight: 600">审批通知</div>
      <div style="display: flex; gap: 8px">
        <el-button size="small" @click="markAll">全部标记已读</el-button>
        <el-button size="small" type="primary" @click="load">刷新</el-button>
      </div>
    </div>

    <div v-if="!canSee" style="padding: 24px 0">
      <el-empty description="暂无权限查看审批通知" />
    </div>

    <div v-else>
      <el-table :data="rows" border>
        <el-table-column prop="contractCode" label="合同编号" width="140" />
        <el-table-column prop="contractName" label="合同名称" />
        <el-table-column prop="nodeLabel" label="审批节点" width="160" />
        <el-table-column label="状态" width="120">
          <template #default="{ row }">
            <el-tag size="small" :type="statusTagType(row.nodeStatus)">
              {{ statusText(row.nodeStatus) }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column label="时间" width="180">
          <template #default="{ row }">
            {{ formatTime(row.createdAt) }}
          </template>
        </el-table-column>
        <el-table-column label="操作" width="240">
          <template #default="{ row }">
            <el-button size="small" type="primary" @click="open(row)">查看</el-button>
            <el-button size="small" :disabled="row.nodeStatus !== 'PENDING'" @click="approve(row)">通过</el-button>
            <el-button size="small" type="warning" :disabled="row.nodeStatus !== 'PENDING'" @click="doReturn(row)">退回</el-button>
            <el-button size="small" type="danger" :disabled="row.nodeStatus !== 'PENDING'" @click="reject(row)">驳回</el-button>
          </template>
        </el-table-column>
      </el-table>
    </div>
  </div>
</template>

<script setup lang="ts">
import { computed, ref } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import { http, unwrap } from '@/lib/http'
import { useAuthStore } from '@/stores/auth'
import { listApprovalNotices, markAllNoticesRead, markNoticeRead, type ApprovalNotice } from '@/lib/approvalNoticeStore'

const router = useRouter()
const store = useAuthStore()
const permKey = 'crm/contract-approval-notice'
const canSee = computed(() => store.has(permKey, 'see'))
const rows = ref<ApprovalNotice[]>([])
const loading = ref(false)

async function load() {
  if (loading.value) return
  loading.value = true
  try {
    rows.value = await listApprovalNotices()
  } catch (e: any) {
    ElMessage.error(e?.message || '加载失败')
  } finally {
    loading.value = false
  }
}

async function open(row: ApprovalNotice) {
  try {
    await markNoticeRead(row.id)
    await load()
  } catch (e: any) {
    ElMessage.error(e?.message || '操作失败')
  }
  if (row.contractId) {
    router.push(`/admin/contracts/${row.contractId}/flow`)
  }
}

async function markAll() {
  try {
    await markAllNoticesRead()
    await load()
  } catch (e: any) {
    ElMessage.error(e?.message || '操作失败')
  }
}

function formatTime(value: string) {
  if (!value) return '-'
  const date = new Date(value)
  if (Number.isNaN(date.getTime())) return value
  return date.toLocaleString()
}

function statusText(status: ApprovalNotice['nodeStatus']) {
  if (status === 'PENDING') return '待审批'
  if (status === 'APPROVED') return '已通过'
  if (status === 'REJECTED') return '已驳回'
  if (status === 'RETURNED') return '已退回'
  return '未开始'
}

function statusTagType(status: ApprovalNotice['nodeStatus']) {
  if (status === 'PENDING') return 'warning'
  if (status === 'APPROVED') return 'success'
  if (status === 'REJECTED') return 'danger'
  if (status === 'RETURNED') return 'info'
  return 'info'
}

async function approve(row: ApprovalNotice) {
  try {
    await unwrap(http.post(`/api/admin/contract-approvals/nodes/${row.nodeId}/approve`))
    ElMessage.success('已通过')
    load()
  } catch (e: any) {
    ElMessage.error(e?.message || '操作失败')
  }
}

async function reject(row: ApprovalNotice) {
  try {
    const { value } = await ElMessageBox.prompt('请输入驳回原因（可选）', '驳回', {
      confirmButtonText: '确认',
      cancelButtonText: '取消',
      inputPlaceholder: '驳回原因'
    })
    await unwrap(http.post(`/api/admin/contract-approvals/nodes/${row.nodeId}/reject`, { comment: value || '' }))
    ElMessage.success('已驳回')
    load()
  } catch (e: any) {
    if (e === 'cancel' || e === 'close' || e?.message === 'cancel' || e?.message === 'close') return
    if (e?.message) ElMessage.error(e.message)
  }
}

async function doReturn(row: ApprovalNotice) {
  try {
    const { value } = await ElMessageBox.prompt('请输入退回原因（可选）', '退回', {
      confirmButtonText: '确认',
      cancelButtonText: '取消',
      inputPlaceholder: '退回原因'
    })
    await unwrap(http.post(`/api/admin/contract-approvals/nodes/${row.nodeId}/return`, { comment: value || '' }))
    ElMessage.success('已退回到上一步')
    load()
  } catch (e: any) {
    if (e === 'cancel' || e === 'close' || e?.message === 'cancel' || e?.message === 'close') return
    if (e?.message) ElMessage.error(e.message)
  }
}

load()
</script>
