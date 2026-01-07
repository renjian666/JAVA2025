<template>
  <div v-if="canSee" class="notice-widget" :class="{ collapsed }">
    <div class="notice-header">
      <div class="notice-title">
        审批通知
        <el-badge :value="unreadCount" :hidden="unreadCount === 0" class="notice-badge" />
      </div>
      <div class="notice-actions">
        <el-button size="small" link @click="toggle">{{ collapsed ? '展开' : '收起' }}</el-button>
        <el-button size="small" link @click="viewAll">查看全部</el-button>
      </div>
    </div>

    <div v-if="!collapsed" class="notice-body">
      <div v-if="!notices.length" class="notice-empty">暂无待办通知</div>
      <div v-else class="notice-list">
        <div v-for="item in notices" :key="item.id" class="notice-item" @click="open(item)">
          <div class="notice-main">
            <div class="notice-line">
              <span class="notice-contract">{{ item.contractCode }}</span>
              <span class="notice-node">{{ item.nodeLabel }}</span>
            </div>
            <div class="notice-sub">{{ item.contractName }}</div>
          </div>
          <div class="notice-meta">
            <el-tag size="small" :type="statusTagType(item.nodeStatus)">
              {{ statusText(item.nodeStatus) }}
            </el-tag>
            <div class="notice-time">{{ formatTime(item.createdAt) }}</div>
          </div>
        </div>
      </div>
      <div class="notice-footer">
        <el-button size="small" @click="markAll">标记已读</el-button>
      </div>
    </div>
  </div>
</template>

<script setup lang="ts">
import { computed, onBeforeUnmount, onMounted, ref } from 'vue'
import { useRouter } from 'vue-router'
import { useAuthStore } from '@/stores/auth'
import { listApprovalNotices, markAllNoticesRead, markNoticeRead, type ApprovalNotice } from '@/lib/approvalNoticeStore'

const router = useRouter()
const store = useAuthStore()
const permKey = 'crm/contract-approval-notice'
const canSee = computed(() => store.has(permKey, 'see'))
const collapsed = ref(true)
const notices = ref<ApprovalNotice[]>([])
const loading = ref(false)
let timer: number | null = null

async function load() {
  if (!canSee.value || loading.value) return
  loading.value = true
  try {
    notices.value = await listApprovalNotices()
    if (notices.value.length === 0) {
      collapsed.value = true
    }
  } catch {
  } finally {
    loading.value = false
  }
}

const unreadCount = computed(() => notices.value.filter((item) => item.nodeStatus === 'PENDING').length)

function toggle() {
  collapsed.value = !collapsed.value
}

function viewAll() {
  router.push('/admin/contract-approval-notices')
}

async function open(item: ApprovalNotice) {
  await markNoticeRead(item.id)
  await load()
  if (item.contractId && store.has('crm/contract-basic', 'read')) {
    router.push(`/admin/contracts/${item.contractId}/flow`)
  } else {
    viewAll()
  }
}

async function markAll() {
  await markAllNoticesRead()
  await load()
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

onMounted(() => {
  load()
  timer = window.setInterval(load, 30000)
})

onBeforeUnmount(() => {
  if (timer) window.clearInterval(timer)
})
</script>

<style scoped>
.notice-widget {
  position: fixed;
  right: 16px;
  bottom: 16px;
  width: 320px;
  max-width: calc(100vw - 32px);
  background: #fff;
  border: 1px solid #e6e6e6;
  border-radius: 10px;
  box-shadow: 0 10px 30px rgba(0, 0, 0, 0.12);
  overflow: hidden;
  z-index: 1000;
}

.notice-widget.collapsed .notice-body {
  display: none;
}

.notice-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 10px 12px;
  background: #fafafa;
  border-bottom: 1px solid #eee;
}

.notice-title {
  display: flex;
  align-items: center;
  gap: 6px;
  font-weight: 600;
}

.notice-actions {
  display: flex;
  gap: 6px;
}

.notice-body {
  padding: 8px 12px 12px;
}

.notice-list {
  display: flex;
  flex-direction: column;
  gap: 10px;
  max-height: 260px;
  overflow: auto;
}

.notice-item {
  display: flex;
  justify-content: space-between;
  gap: 8px;
  padding: 8px 10px;
  border: 1px solid #eee;
  border-radius: 8px;
  cursor: pointer;
  transition: background 0.2s ease, border 0.2s ease;
}

.notice-item:hover {
  background: #f7fbff;
  border-color: #cfe5ff;
}

.notice-main {
  min-width: 0;
}

.notice-line {
  display: flex;
  align-items: center;
  gap: 8px;
  font-weight: 600;
  color: #1f2a37;
}

.notice-contract {
  font-size: 13px;
}

.notice-node {
  font-size: 12px;
  color: #409eff;
}

.notice-sub {
  margin-top: 4px;
  font-size: 12px;
  color: #666;
}

.notice-meta {
  display: flex;
  flex-direction: column;
  align-items: flex-end;
  gap: 6px;
  min-width: 80px;
}

.notice-time {
  font-size: 11px;
  color: #999;
  text-align: right;
}

.notice-footer {
  display: flex;
  justify-content: flex-end;
  padding-top: 8px;
}

.notice-empty {
  padding: 16px 0;
  text-align: center;
  color: #999;
}

@media (max-width: 640px) {
  .notice-widget {
    right: 12px;
    left: 12px;
    width: auto;
  }
}
</style>
