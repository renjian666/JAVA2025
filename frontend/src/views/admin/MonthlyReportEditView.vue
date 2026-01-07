<template>
  <div style="max-width: 900px">
    <div style="border: 1px solid #eee; padding: 16px">
      <el-form :model="form" label-width="100px">
        <el-row :gutter="16">
          <el-col :span="12">
            <el-form-item label="月报名称" required>
              <el-input v-model="form.reportName" :disabled="!canEdit" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="月报时间">
              <el-date-picker
                v-model="form.reportTime"
                type="datetime"
                value-format="YYYY-MM-DD HH:mm:ss"
                format="YYYY-MM-DD HH:mm:ss"
                placeholder="选择时间"
                style="width: 100%"
                :disabled="!canEdit"
              />
            </el-form-item>
          </el-col>

          <el-col :span="24">
            <el-form-item label="月报内容">
              <el-input v-model="form.content" type="textarea" :rows="6" :disabled="!canEdit" />
            </el-form-item>
          </el-col>
          <el-col :span="24">
            <el-form-item label="月报备注">
              <el-input v-model="form.remark" type="textarea" :rows="4" :disabled="!canEdit" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="状态">
              <el-input v-model="form.status" disabled />
            </el-form-item>
          </el-col>
        </el-row>

        <div style="margin-top: 12px; display: flex; justify-content: center; gap: 12px">
          <el-button v-if="canEdit" type="primary" :loading="saving" @click="save">保存</el-button>
          <el-button v-if="canUpdate && id && id !== 'new' && form.status !== 'SUBMITTED'" @click="submit">提交</el-button>
          <el-button @click="back">返回</el-button>
        </div>
      </el-form>
    </div>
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
const id = route.params.id as string | undefined

const form = ref<any>({ status: 'DRAFT' })
const saving = ref(false)

const canAdd = computed(() => store.has('daily/monthly-report', 'add'))
const canUpdate = computed(() => store.has('daily/monthly-report', 'update'))
const canEdit = computed(() => (id === 'new' ? canAdd.value : canUpdate.value))

async function load() {
  if (!id || id === 'new') return
  try {
    const data: any = await unwrap(http.get(`/api/admin/daily/monthly-reports/${id}`))
    form.value = data || {}
  } catch (e: any) {
    ElMessage.error(e?.message || '加载失败')
  }
}

async function save() {
  if (!canEdit.value) return
  if (!form.value?.reportName) {
    ElMessage.error('请填写月报名称')
    return
  }
  saving.value = true
  const payload = { ...form.value }
  payload.id = id && id !== 'new' ? id : ''
  try {
    const newId = await unwrap<string>(http.post('/api/admin/daily/monthly-reports/upsert', payload))
    ElMessage.success('保存成功')
    if (!id || id === 'new') {
      router.replace(`/admin/monthly-reports/${newId}`)
      return
    }
    await load()
  } catch (e: any) {
    ElMessage.error(e?.message || '保存失败')
  } finally {
    saving.value = false
  }
}

async function submit() {
  if (!id || id === 'new') return
  try {
    await ElMessageBox.confirm('确认提交该月报？', '提示', { type: 'warning' })
    await unwrap(http.post(`/api/admin/daily/monthly-reports/${id}/submit`))
    ElMessage.success('已提交')
    await load()
  } catch (e: any) {
    if (e?.message) ElMessage.error(e.message)
  }
}

function back() {
  router.back()
}

onMounted(load)

useEnterSave(() => {
  if (canEdit.value) save()
})
</script>
