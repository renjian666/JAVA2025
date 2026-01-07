<template>
  <div>
    <div style="display: flex; justify-content: space-between; align-items: center; margin-bottom: 12px">
      <div style="font-weight: 600">账号管理</div>
      <el-button type="primary" @click="load">刷新</el-button>
    </div>

    <el-tabs v-model="activeTab">
      <el-tab-pane name="all" label="全部账号">
        <el-table :data="allRows" stripe>
          <el-table-column prop="name" label="姓名" />
          <el-table-column prop="idCard" label="身份证号" width="200" />
          <el-table-column prop="phone" label="手机号" width="150" />
          <el-table-column prop="username" label="账号" width="150" />
          <el-table-column label="状态" width="120">
            <template #default="{ row }">{{ row.status || '-' }}</template>
          </el-table-column>
          <el-table-column label="岗位">
            <template #default="{ row }">{{ row.postOption?.title || '-' }}</template>
          </el-table-column>
          <el-table-column label="片区">
            <template #default="{ row }">{{ row.areaOption?.title || '-' }}</template>
          </el-table-column>
          <el-table-column label="角色" width="200">
            <template #default="{ row }">
              <el-select v-model="rolePick[row.id]" placeholder="请选择角色" style="width: 180px" @keyup.enter="saveRole(row.id)">
                <el-option v-for="r in roles" :key="r.id" :label="r.roleName" :value="r.id" />
              </el-select>
            </template>
          </el-table-column>
          <el-table-column label="操作" width="320">
            <template #default="{ row }">
              <el-button size="small" :disabled="!canUpdate" @click="openEdit(row)">编辑</el-button>
              <el-button size="small" type="primary" :disabled="!canUpdate" @click="saveRole(row.id)">保存角色</el-button>
              <el-button size="small" :disabled="!canUpdate" @click="resetPwd(row.id)">重置密码</el-button>
            </template>
          </el-table-column>
        </el-table>
      </el-tab-pane>

      <el-tab-pane name="pending" label="待审核">
        <el-table :data="pendingRows" stripe>
          <el-table-column prop="name" label="姓名" />
          <el-table-column prop="idCard" label="身份证号" width="200" />
          <el-table-column prop="phone" label="手机号" width="150" />
          <el-table-column label="岗位">
            <template #default="{ row }">{{ row.postOption?.title || '-' }}</template>
          </el-table-column>
          <el-table-column label="片区">
            <template #default="{ row }">{{ row.areaOption?.title || '-' }}</template>
          </el-table-column>
          <el-table-column label="操作" width="360">
            <template #default="{ row }">
              <el-select v-model="rolePick[row.id]" placeholder="角色" style="width: 160px">
                <el-option v-for="r in roles" :key="r.id" :label="r.roleName" :value="r.id" />
              </el-select>
              <el-button type="success" :disabled="!canUpdate" @click="approve(row.id)">通过</el-button>
              <el-button :disabled="!canUpdate" @click="resetPwd(row.id)">重置密码</el-button>
            </template>
          </el-table-column>
        </el-table>
      </el-tab-pane>
    </el-tabs>

    <el-dialog v-model="editing" title="编辑账号信息" width="520px">
      <el-form :model="editForm" label-width="90px">
        <el-form-item label="姓名" required>
          <el-input v-model="editForm.name" />
        </el-form-item>
        <el-form-item label="身份证号" required>
          <el-input v-model="editForm.idCard" />
        </el-form-item>
        <el-form-item label="手机号" required>
          <el-input v-model="editForm.phone" />
        </el-form-item>
        <el-form-item label="账号">
          <el-input v-model="editForm.username" />
        </el-form-item>
        <el-form-item label="状态">
          <el-select v-model="editForm.status" placeholder="请选择状态" style="width: 240px">
            <el-option label="待审核" value="PENDING" />
            <el-option label="启用" value="ACTIVE" />
            <el-option label="已拒绝" value="REJECTED" />
          </el-select>
        </el-form-item>
        <el-form-item label="岗位">
          <el-select v-model="editForm.postOptionId" placeholder="请选择岗位" style="width: 240px" @visible-change="onPostVisible">
            <el-option v-for="o in postOptions" :key="o.id" :label="o.title" :value="o.id" />
          </el-select>
        </el-form-item>
        <el-form-item label="片区">
          <el-select v-model="editForm.areaOptionId" placeholder="请选择片区" style="width: 240px" @visible-change="onAreaVisible">
            <el-option v-for="o in areaOptions" :key="o.id" :label="o.title" :value="o.id" />
          </el-select>
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="editing = false">取消</el-button>
        <el-button type="primary" :loading="savingInfo" @click="saveInfo">保存</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup lang="ts">
import { computed, reactive, ref } from 'vue'
import { ElMessage } from 'element-plus'
import { http, unwrap } from '@/lib/http'
import { useAuthStore } from '@/stores/auth'

type OptionItem = { id: string; groupKey: string; title: string; value: string; orderNo: number }

const store = useAuthStore()
const canUpdate = computed(() => store.has('au/user', 'update'))

const activeTab = ref<'all' | 'pending'>('all')
const allRows = ref<any[]>([])
const pendingRows = ref<any[]>([])
const roles = ref<any[]>([])
const rolePick = reactive<Record<string, string>>({})

const postOptions = ref<OptionItem[]>([])
const areaOptions = ref<OptionItem[]>([])

const editing = ref(false)
const savingInfo = ref(false)
const editingId = ref<string | null>(null)
const editForm = reactive({
  name: '',
  idCard: '',
  phone: '',
  username: '',
  status: '' as '' | 'PENDING' | 'ACTIVE' | 'REJECTED',
  postOptionId: '' as string | '',
  areaOptionId: '' as string | ''
})

async function load() {
  try {
    const [allList, pendingList, roleList] = await Promise.all([
      unwrap<any[]>(http.get('/api/admin/users')),
      unwrap<any[]>(http.get('/api/admin/users/pending')),
      unwrap<any[]>(http.get('/api/admin/roles'))
    ])
    allRows.value = allList
    pendingRows.value = pendingList
    roles.value = roleList
    for (const u of allList) {
      if (typeof u?.id === 'string') {
        rolePick[u.id] = u?.role?.id || ''
      }
    }
    for (const u of pendingList) {
      if (typeof u?.id === 'string') {
        rolePick[u.id] = rolePick[u.id] || u?.role?.id || ''
      }
    }
  } catch (e: any) {
    ElMessage.error(e?.message || '加载失败')
  }
}

load()

async function loadOptions() {
  try {
    postOptions.value = await unwrap<OptionItem[]>(http.get('/api/public/options', { params: { groupKey: 'POST' } }))
    areaOptions.value = await unwrap<OptionItem[]>(http.get('/api/public/options', { params: { groupKey: 'AREA' } }))
  } catch (e: any) {
    ElMessage.error(e?.message || '加载选项失败')
  }
}

function onPostVisible(open: boolean) {
  if (open && postOptions.value.length === 0) {
    loadOptions()
  }
}

function onAreaVisible(open: boolean) {
  if (open && areaOptions.value.length === 0) {
    loadOptions()
  }
}

function openEdit(row: any) {
  editingId.value = row.id
  editForm.name = row.name || ''
  editForm.idCard = row.idCard || ''
  editForm.phone = row.phone || ''
  editForm.username = row.username || ''
  editForm.status = row.status || ''
  editForm.postOptionId = row.postOption?.id || ''
  editForm.areaOptionId = row.areaOption?.id || ''
  if (postOptions.value.length === 0 || areaOptions.value.length === 0) {
    loadOptions()
  }
  editing.value = true
}

async function approve(id: string) {
  try {
    await unwrap(http.post(`/api/admin/users/${id}/approve`, null, { params: { roleId: rolePick[id] || '' } }))
    ElMessage.success('已通过')
    load()
  } catch (e: any) {
    ElMessage.error(e?.message || '操作失败')
  }
}

async function saveRole(id: string) {
  const roleId = rolePick[id] || ''
  if (!roleId) {
    ElMessage.error('请选择角色')
    return
  }
  try {
    await unwrap(http.post(`/api/admin/users/${id}/set-role`, null, { params: { roleId } }))
    ElMessage.success('角色已更新')
    load()
  } catch (e: any) {
    ElMessage.error(e?.message || '操作失败')
  }
}

async function resetPwd(id: string) {
  try {
    await unwrap(http.post(`/api/admin/users/${id}/reset-password`))
    ElMessage.success('密码已重置为123456')
  } catch (e: any) {
    ElMessage.error(e?.message || '操作失败')
  }
}

async function saveInfo() {
  if (!editingId.value) return
  if (!editForm.name || !editForm.idCard || !editForm.phone) {
    ElMessage.error('姓名、身份证号、手机号为必填')
    return
  }
  savingInfo.value = true
  try {
    await unwrap(
      http.post(`/api/admin/users/${editingId.value}/update-info`, {
        name: editForm.name,
        idCard: editForm.idCard,
        phone: editForm.phone,
        username: editForm.username || null,
        status: editForm.status || null,
        postOptionId: editForm.postOptionId || null,
        areaOptionId: editForm.areaOptionId || null
      })
    )
    ElMessage.success('账号信息已保存')
    editing.value = false
    await load()
  } catch (e: any) {
    ElMessage.error(e?.message || '保存失败')
  } finally {
    savingInfo.value = false
  }
}
</script>
