<template>
  <div style="max-width: 900px; display: flex; gap: 16px">
    <div style="flex: 1; border: 1px solid #eee; padding: 12px">
      <div style="font-weight: 600; margin-bottom: 8px">流程进度状态</div>
      <el-table :data="rows" border>
        <el-table-column prop="node" label="节点" width="160" />
        <el-table-column prop="operator" label="操作者" width="160" />
        <el-table-column prop="status" label="状态" width="140" />
        <el-table-column prop="time" label="操作时间" />
      </el-table>
    </div>
    <div style="width: 260px; border: 1px solid #eee; padding: 12px; height: fit-content">
      <div style="font-weight: 600; margin-bottom: 8px">当前审批</div>
      <div v-if="!currentNode" style="color: #666">暂无待审批节点</div>
      <div v-else>
        <div style="font-size: 13px; margin-bottom: 8px">
          {{ currentNode.nodeLabel }} - {{ currentNode.assigneeName || '-' }}
        </div>
        <div style="display: flex; flex-direction: column; gap: 8px">
          <el-button type="primary" :disabled="!canHandle" @click="approve">通过</el-button>
          <el-button type="warning" :disabled="!canHandle" @click="doReturn">退回</el-button>
          <el-button type="danger" :disabled="!canHandle" @click="reject">驳回</el-button>
        </div>
        <div v-if="!canHandle" style="margin-top: 8px; color: #999; font-size: 12px">
          仅当前节点审批人可操作
        </div>
      </div>
      <div style="margin-top: 16px">
        <el-button @click="back">返回</el-button>
      </div>
    </div>
  </div>
</template>

<script setup lang="ts">
import { computed, ref } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import { http, unwrap } from '@/lib/http'
import { useAuthStore } from '@/stores/auth'

const route = useRoute()
const router = useRouter()
const id = route.params.id as string
const store = useAuthStore()

type FlowItem = {
  nodeId: string
  nodeLabel: string
  assigneeId: string | null
  assigneeName: string | null
  status: 'WAITING' | 'PENDING' | 'APPROVED' | 'REJECTED' | 'RETURNED'
  time: string
  comment: string | null
}

const flowRows = ref<FlowItem[]>([])

const rows = computed(() =>
  flowRows.value.map((item) => ({
    node: item.nodeLabel,
    operator: item.assigneeName || '-',
    status: statusText(item.status),
    time: item.time || '-'
  }))
)

const currentNode = computed(() => flowRows.value.find((item) => item.status === 'PENDING') || null)
const canHandle = computed(
  () =>
    store.has('crm/contract-approval-notice', 'see') &&
    currentNode.value?.assigneeId &&
    currentNode.value.assigneeId === store.profile?.id
)

function back() {
  router.back()
}

async function load() {
  try {
    flowRows.value = await unwrap<FlowItem[]>(
      http.get('/api/admin/contract-approvals/flow', { params: { contractId: id } })
    )
  } catch (e: any) {
    ElMessage.error(e?.message || '加载流程失败')
  }
}

function statusText(status: FlowItem['status']) {
  if (status === 'PENDING') return '待审批'
  if (status === 'APPROVED') return '已通过'
  if (status === 'REJECTED') return '已驳回'
  if (status === 'RETURNED') return '已退回'
  return '未开始'
}

async function approve() {
  if (!currentNode.value) return
  if (!canHandle.value) {
    ElMessage.error('无权限操作该节点')
    return
  }
  try {
    await unwrap(http.post(`/api/admin/contract-approvals/nodes/${currentNode.value.nodeId}/approve`))
    ElMessage.success('已通过')
    load()
  } catch (e: any) {
    ElMessage.error(e?.message || '操作失败')
  }
}

async function reject() {
  if (!currentNode.value) return
  if (!canHandle.value) {
    ElMessage.error('无权限操作该节点')
    return
  }
  try {
    const { value } = await ElMessageBox.prompt('请输入驳回原因（可选）', '驳回', {
      confirmButtonText: '确认',
      cancelButtonText: '取消',
      inputPlaceholder: '驳回原因'
    })
    await unwrap(http.post(`/api/admin/contract-approvals/nodes/${currentNode.value.nodeId}/reject`, { comment: value || '' }))
    ElMessage.success('已驳回')
    load()
  } catch (e: any) {
    if (e === 'cancel' || e === 'close' || e?.message === 'cancel' || e?.message === 'close') return
    if (e?.message) ElMessage.error(e.message)
  }
}

async function doReturn() {
  if (!currentNode.value) return
  if (!canHandle.value) {
    ElMessage.error('无权限操作该节点')
    return
  }
  try {
    const { value } = await ElMessageBox.prompt('请输入退回原因（可选）', '退回', {
      confirmButtonText: '确认',
      cancelButtonText: '取消',
      inputPlaceholder: '退回原因'
    })
    await unwrap(http.post(`/api/admin/contract-approvals/nodes/${currentNode.value.nodeId}/return`, { comment: value || '' }))
    ElMessage.success('已退回到上一步')
    load()
  } catch (e: any) {
    if (e === 'cancel' || e === 'close' || e?.message === 'cancel' || e?.message === 'close') return
    if (e?.message) ElMessage.error(e.message)
  }
}

load()
</script>
