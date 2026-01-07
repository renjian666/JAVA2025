<template>
  <div class="page">
    <el-page-header @back="back" content="公司信息发布" class="page-header" />

    <el-card shadow="never" class="card">
      <el-form :model="form" label-width="90px" :disabled="!canEdit">
        <el-row :gutter="16">
          <el-col :span="12">
            <el-form-item label="标题" required>
              <el-input v-model="form.title" placeholder="输入标题" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="类型" required>
              <el-select v-model="form.infoType" placeholder="请选择" class="w-100">
                <el-option v-for="opt in typeOptions" :key="opt.value" :label="opt.label" :value="opt.value" />
              </el-select>
            </el-form-item>
          </el-col>

          <el-col :span="24">
            <el-form-item label="内容">
              <el-input v-model="form.content" type="textarea" :rows="10" placeholder="简要介绍或补充说明" />
            </el-form-item>
          </el-col>

          <el-col :span="24">
            <el-form-item label="附件">
              <div class="attach-row">
                <el-input :model-value="attachText" disabled class="w-260" />
                <el-button type="primary" plain :disabled="!canUpload" @click="pickFile">上传附件</el-button>
                <input ref="fileRef" type="file" multiple style="display: none" @change="onFiles" />
              </div>
              <div class="hint">支持多文件，发布前也可直接上传（系统会自动保存再上传）。</div>
            </el-form-item>
          </el-col>
        </el-row>

        <div class="form-actions">
          <el-button v-if="canEdit" type="primary" :loading="saving" @click="save">发布</el-button>
          <el-button @click="back">取消</el-button>
        </div>
      </el-form>
    </el-card>

    <el-card v-if="currentId && currentId !== 'new'" shadow="never" class="card">
      <div class="card-title">附件列表</div>
      <el-table :data="attachments" border>
        <el-table-column prop="fileName" label="附件" min-width="240" />
        <el-table-column prop="createTime" label="上传时间" width="180" />
        <el-table-column label="操作" width="200">
          <template #default="{ row }">
            <el-button size="small" @click="download(row)">下载</el-button>
            <el-button v-if="canUpdate" size="small" type="danger" @click="removeAttachment(row)">删除</el-button>
          </template>
        </el-table-column>
      </el-table>
    </el-card>
  </div>
</template>

<script setup lang="ts">
import { computed, onMounted, ref } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { http, unwrap } from '@/lib/http'
import { ElMessage, ElMessageBox } from 'element-plus'
import { useAuthStore } from '@/stores/auth'
import { useEnterSave } from '@/lib/enterSave'

const route = useRoute()
const router = useRouter()
const store = useAuthStore()
const currentId = computed(() => route.params.id as string | undefined)

const form = ref<any>({ infoType: 'PRODUCT' })
const attachments = ref<any[]>([])
const fileRef = ref<HTMLInputElement | null>(null)
const saving = ref(false)

const canAdd = computed(() => store.has('crm/company-info', 'add'))
const canUpdate = computed(() => store.has('crm/company-info', 'update'))
const canEdit = computed(() => (currentId.value === 'new' ? canAdd.value : canUpdate.value))
const canUpload = computed(() => canUpdate.value)

const typeOptions = [
  { label: '新产品资料', value: 'PRODUCT' },
  { label: '培训资料', value: 'TRAINING' },
  { label: '公司政策', value: 'POLICY' },
  { label: '其他', value: 'OTHER' }
]

const attachText = computed(() => `已上传${attachments.value.length}个`)

async function load() {
  if (!currentId.value || currentId.value === 'new') return
  try {
    const data: any = await unwrap(http.get(`/api/admin/crm/company-infos/${currentId.value}`))
    form.value = data.base || {}
    attachments.value = data.attachments || []
  } catch (e: any) {
    ElMessage.error(e?.message || '加载失败')
  }
}

async function save(stay = false) {
  if (!canEdit.value) return
  if (!form.value?.title) {
    ElMessage.error('请填写标题')
    return
  }
  if (!form.value?.infoType) {
    ElMessage.error('请选择类型')
    return
  }
  saving.value = true
  const payload = { ...form.value }
  payload.id = currentId.value && currentId.value !== 'new' ? currentId.value : ''
  try {
    const newId = await unwrap<string>(http.post('/api/admin/crm/company-infos/upsert', payload))
    ElMessage.success('保存成功')
    if (stay) {
      // 上传附件等场景：仅保存，不跳转
      if (!currentId.value || currentId.value === 'new') {
        router.replace(`/admin/company-info/${newId}`)
      } else {
        await load()
      }
      return newId
    }
    // 发布按钮：保存后回到列表
    await router.push('/admin/company-info')
    return newId
  } catch (e: any) {
    ElMessage.error(e?.message || '保存失败')
    return null
  } finally {
    saving.value = false
  }
}

function pickFile() {
  fileRef.value?.click()
}

async function onFiles(e: Event) {
  const el = e.target as HTMLInputElement
  const files = el.files ? Array.from(el.files) : []
  if (!files.length) return
  const ensuredId = currentId.value && currentId.value !== 'new' ? currentId.value : await save(true)
  if (!ensuredId) return
  try {
    for (const file of files) {
      const fd = new FormData()
      fd.append('file', file)
      await unwrap(
        http.post(`/api/admin/crm/company-infos/${ensuredId}/attachments/upload`, fd, {
          headers: { 'Content-Type': 'multipart/form-data' }
        })
      )
    }
    ElMessage.success('上传成功')
    await load()
  } catch (err: any) {
    ElMessage.error(err?.message || '上传失败')
  } finally {
    el.value = ''
  }
}

async function download(row: any) {
  if (!row?.id) return
  try {
    const resp = await http.get(`/api/admin/crm/company-infos/attachments/${row.id}/download`, { responseType: 'blob' })
    const blob = resp.data as Blob
    const url = URL.createObjectURL(blob)
    const a = document.createElement('a')
    a.href = url
    a.download = row?.fileName || 'attachment'
    document.body.appendChild(a)
    a.click()
    a.remove()
    URL.revokeObjectURL(url)
  } catch (e: any) {
    ElMessage.error(e?.message || '下载失败')
  }
}

async function removeAttachment(row: any) {
  if (!row?.id) return
  try {
    await ElMessageBox.confirm('确认删除该附件？', '提示', { type: 'warning' })
    await unwrap(http.post(`/api/admin/crm/company-infos/attachments/${row.id}/delete`))
    ElMessage.success('已删除')
    await load()
  } catch (e: any) {
    if (e?.message) ElMessage.error(e.message)
  }
}

function back() {
  if (window.history.length > 1) {
    router.back()
  } else {
    router.push('/admin/company-info')
  }
}

onMounted(load)

useEnterSave(() => {
  if (canEdit.value) save()
})
</script>

<style scoped>
.page {
  display: flex;
  flex-direction: column;
  gap: 12px;
  max-width: 1020px;
  margin: 0 auto;
}
.page-header {
  padding: 6px 0 0 4px;
}
.card {
  padding: 12px 12px 16px;
}
.card-title {
  font-weight: 600;
  margin-bottom: 8px;
}
.attach-row {
  display: flex;
  align-items: center;
  gap: 10px;
  flex-wrap: wrap;
}
.hint {
  margin-top: 6px;
  color: #8c99aa;
  font-size: 12px;
}
.form-actions {
  display: flex;
  justify-content: center;
  gap: 12px;
  margin-top: 12px;
}
.w-100 {
  width: 100%;
}
.w-260 {
  width: 260px;
}
</style>
