<template>
  <div class="admin-shell">
    <aside class="admin-sider">
      <div class="brand">
        <div class="brand-mark">PERM</div>
        <div>
          <div class="brand-title">权限平台</div>
          <div class="brand-subtitle">Business Console</div>
        </div>
      </div>
      <el-tree
        class="menu-tree"
        :data="menu"
        node-key="id"
        :props="{ label: 'cnName', children: 'children' }"
        :default-expand-all="true"
        @node-click="onNodeClick"
      />
      <div class="sider-footer">
        <div class="user-chip">
          <span class="user-dot" />
          <span class="user-name">{{ store.profile?.username || '未登录' }}</span>
        </div>
        <el-button size="small" @click="logout">退出</el-button>
      </div>
    </aside>
    <main class="admin-main">
      <div class="page">
        <RouterView />
      </div>
    </main>
  </div>
  <ApprovalNoticeWidget />
</template>

<script setup lang="ts">
import { computed } from 'vue'
import { useRouter, RouterView } from 'vue-router'
import { useAuthStore } from '@/stores/auth'
import ApprovalNoticeWidget from '@/components/ApprovalNoticeWidget.vue'

const store = useAuthStore()
const router = useRouter()

const menu = computed(() => store.menu || [])

function onNodeClick(node: any) {
  const path = node?.path
  if (typeof path === 'string' && path.startsWith('/')) {
    router.push(path)
    return
  }
  const permKey = node?.permKey
  if (permKey === 'au/user') router.push('/admin/users')
  if (permKey === 'au/role') router.push('/admin/roles')
  if (permKey === 'au/option') router.push('/admin/options')
  if (permKey === 'au/module') router.push('/admin/modules')
  if (permKey === 'au/perm') router.push('/admin/perms')
}

function logout() {
  store.logout()
  router.replace('/login')
}
</script>

<style scoped>
.admin-shell {
  display: flex;
  min-height: 100vh;
  background: var(--brand-bg);
}
.admin-sider {
  width: 268px;
  display: flex;
  flex-direction: column;
  padding: 18px 16px;
  background: #0f172a;
  color: #e2e8f0;
}
.brand {
  display: flex;
  align-items: center;
  gap: 12px;
  padding-bottom: 16px;
  border-bottom: 1px solid rgba(148, 163, 184, 0.2);
  margin-bottom: 16px;
}
.brand-mark {
  width: 46px;
  height: 46px;
  border-radius: 12px;
  background: linear-gradient(135deg, #2f6fed, #4f46e5);
  display: grid;
  place-items: center;
  font-weight: 700;
  color: #fff;
  letter-spacing: 1px;
}
.brand-title {
  font-size: 16px;
  font-weight: 700;
}
.brand-subtitle {
  font-size: 12px;
  color: rgba(226, 232, 240, 0.7);
}
.sider-title {
  font-size: 12px;
  text-transform: uppercase;
  letter-spacing: 1px;
  color: rgba(226, 232, 240, 0.7);
  margin-bottom: 8px;
}
.menu-tree {
  flex: 1;
  background: transparent;
  color: #e2e8f0;
}
.menu-tree :deep(.el-tree-node__content) {
  height: 34px;
  border-radius: 8px;
  margin-bottom: 4px;
}
.menu-tree :deep(.el-tree-node__content:hover) {
  background: rgba(148, 163, 184, 0.2);
}
.menu-tree :deep(.is-current > .el-tree-node__content) {
  background: rgba(59, 130, 246, 0.3);
  color: #fff;
}
.sider-footer {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 8px;
  margin-top: 16px;
  padding-top: 12px;
  border-top: 1px solid rgba(148, 163, 184, 0.2);
}
.user-chip {
  display: flex;
  align-items: center;
  gap: 6px;
  font-size: 12px;
  color: rgba(226, 232, 240, 0.8);
}
.user-dot {
  width: 8px;
  height: 8px;
  border-radius: 999px;
  background: #22c55e;
}
.admin-main {
  flex: 1;
  overflow: auto;
}
</style>

