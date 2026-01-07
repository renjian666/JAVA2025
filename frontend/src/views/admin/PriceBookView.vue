<template>
  <div class="price-book-page">
    <div class="hero">
      <div class="hero-main">
        <div class="hero-title">价格本管理</div>
        <div class="hero-subtitle">按产品类型与部门维护报价清单</div>
        <div class="hero-tags">
          <span class="tag">当前类型：{{ activeType }}</span>
          <span class="tag">部门筛选：{{ deptFilterId ? '已选择' : '全部' }}</span>
        </div>
      </div>
      <div class="hero-actions">
        <el-button :disabled="!canAdd" @click="openCreate">添加行</el-button>
        <el-button :disabled="!canUpdate || !selectedId" @click="openEditSelected">修改</el-button>
        <el-button type="danger" :disabled="!canUpdate || !selectedId" @click="removeSelected">删除</el-button>
        <el-button @click="loadRows">刷新</el-button>
      </div>
    </div>

    <div class="toolbar">
      <div class="tabs-block">
        <div class="block-title">产品类型</div>
        <el-tabs v-model="activeType" @tab-change="loadRows" class="type-tabs">
          <el-tab-pane label="单泵" name="DEVICE" />
          <el-tab-pane label="成套设备" name="PACKAGE" />
          <el-tab-pane label="备品备件" name="SPARE" />
        </el-tabs>
      </div>
      <div class="filters-block">
        <div class="block-title">部门筛选</div>
        <el-select
          v-model="deptFilterId"
          filterable
          clearable
          placeholder="全部"
          class="filter-select"
          @change="loadRows"
        >
          <el-option v-for="o in deptOptions" :key="o.id" :label="o.title" :value="o.id" />
        </el-select>
        <div class="stats">
          <div class="stat-card">
            <div class="stat-label">记录数</div>
            <div class="stat-value">{{ total }}</div>
          </div>
          <div class="stat-card">
            <div class="stat-label">已选择</div>
            <div class="stat-value">{{ selectedId ? 1 : 0 }}</div>
          </div>
        </div>
      </div>
    </div>

    <div class="table-card">
      <el-radio-group v-model="selectedId" class="table-wrap">
        <el-table
          :data="rows"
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
          <el-table-column prop="deptOption.title" label="部门" width="140" />
          <el-table-column prop="productName" label="产品名称" />
          <el-table-column prop="productModel" label="产品型号" />
          <el-table-column prop="quantity" label="数量" width="100" />
          <el-table-column prop="price" label="价格" width="140" />
          <el-table-column prop="remark" label="备注" />
        </el-table>
      </el-radio-group>
      <div class="pager-wrap">
        <el-pagination
          v-model:current-page="page"
          v-model:page-size="pageSize"
          :total="total"
          :page-sizes="[10, 20, 50, 100]"
          layout="total, sizes, prev, pager, next, jumper"
          background
          @size-change="onPageSizeChange"
          @current-change="onPageChange"
        />
      </div>
    </div>

    <el-dialog v-model="dlg.open" :title="dlg.mode === 'create' ? '新增价格' : '修改价格'">
      <el-form :model="dlg.form" label-width="90px">
        <el-form-item label="部门" required>
          <el-select v-model="dlg.form.deptOptionId" filterable clearable placeholder="请选择" style="width: 100%">
            <el-option v-for="o in deptOptions" :key="o.id" :label="o.title" :value="o.id" />
          </el-select>
        </el-form-item>
        <el-form-item label="产品" required>
          <el-select v-model="dlg.form.productId" filterable clearable placeholder="请选择" style="width: 100%">
            <el-option v-for="p in productOptions" :key="p.id" :label="p.label" :value="p.id" />
          </el-select>
        </el-form-item>
        <el-form-item label="数量">
          <el-input-number v-model="dlg.form.quantity" :min="1" />
        </el-form-item>
        <el-form-item label="价格">
          <el-input v-model="dlg.form.price" />
        </el-form-item>
        <el-form-item label="备注">
          <el-input v-model="dlg.form.remark" type="textarea" :rows="4" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="cancel">取消</el-button>
        <el-button type="primary" :loading="dlg.loading" @click="save">保存</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup lang="ts">
import { computed, onMounted, reactive, ref, watch } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { http, unwrap } from '@/lib/http'
import { useAuthStore } from '@/stores/auth'
import { useEnterSave } from '@/lib/enterSave'

type OptionItem = { id: string; title: string }
type ProductItem = { id: string; name?: string; model?: string }

const store = useAuthStore()
const canAdd = computed(() => store.has('crm/price', 'add'))
const canUpdate = computed(() => store.has('crm/price', 'update'))

const activeType = ref<'DEVICE' | 'PACKAGE' | 'SPARE'>('DEVICE')
const rows = ref<any[]>([])
const selectedId = ref<string>('')
const deptFilterId = ref<string>('')

const page = ref(1)
const pageSize = ref(20)
const total = ref(0)

const deptOptions = ref<OptionItem[]>([])
const devices = ref<ProductItem[]>([])
const spares = ref<ProductItem[]>([])
const packages = ref<ProductItem[]>([])

const productOptions = computed(() => {
  const list = activeType.value === 'DEVICE' ? devices.value : activeType.value === 'SPARE' ? spares.value : packages.value
  return list.map((p) => ({
    id: p.id,
    label: `${p.name || ''}${p.model ? `（${p.model}）` : ''}`
  }))
})

const dlg = reactive({
  open: false,
  loading: false,
  mode: 'create' as 'create' | 'edit',
  form: {
    id: '',
    deptOptionId: '',
    productId: '',
    quantity: 1,
    price: '',
    remark: ''
  }
})

function onRowClick(row: any) {
  if (row?.id) selectedId.value = row.id
}

async function loadOptions() {
  try {
    deptOptions.value = await unwrap<OptionItem[]>(http.get('/api/public/options', { params: { groupKey: 'DEPT' } }))
  } catch (e: any) {
    ElMessage.error(e?.message || '加载部门选项失败')
  }
}

async function loadProducts() {
  try {
    const [d, s, p] = await Promise.all([
      unwrap<ProductItem[]>(http.get('/api/admin/crm/devices')),
      unwrap<ProductItem[]>(http.get('/api/admin/crm/spare-parts')),
      unwrap<ProductItem[]>(http.get('/api/admin/crm/packages'))
    ])
    devices.value = d || []
    spares.value = s || []
    packages.value = p || []
  } catch (e: any) {
    ElMessage.error(e?.message || '加载产品失败')
  }
}

async function loadRows() {
  try {
    const data = await unwrap<any>(
      http.get('/api/admin/crm/price-book', {
        params: {
          type: activeType.value,
          deptOptionId: deptFilterId.value || undefined,
          page: page.value,
          size: pageSize.value
        }
      })
    )
    rows.value = Array.isArray(data?.records) ? data.records : []
    total.value = typeof data?.total === 'number' ? data.total : 0
    page.value = typeof data?.page === 'number' ? data.page : page.value
    pageSize.value = typeof data?.size === 'number' ? data.size : pageSize.value
    if (selectedId.value && !rows.value.some((it) => it.id === selectedId.value)) {
      selectedId.value = ''
    }
  } catch (e: any) {
    ElMessage.error(e?.message || '加载失败')
  }
}

function resetDlg() {
  dlg.form.id = ''
  dlg.form.deptOptionId = ''
  dlg.form.productId = ''
  dlg.form.quantity = 1
  dlg.form.price = ''
  dlg.form.remark = ''
}

function openCreate() {
  dlg.mode = 'create'
  resetDlg()
  dlg.open = true
}

function openEditSelected() {
  const row = rows.value.find((it) => it.id === selectedId.value)
  if (!row) return
  dlg.mode = 'edit'
  dlg.form.id = row.id
  dlg.form.deptOptionId = row?.deptOption?.id || ''
  dlg.form.productId = row?.productId || ''
  dlg.form.quantity = typeof row?.quantity === 'number' ? row.quantity : row?.quantity ? Number(row.quantity) : 1
  dlg.form.price = row?.price || ''
  dlg.form.remark = row?.remark || ''
  dlg.open = true
}

async function removeSelected() {
  if (!selectedId.value) return
  try {
    await ElMessageBox.confirm('确认删除该价格记录？', '提示', { type: 'warning' })
    await unwrap(http.post(`/api/admin/crm/price-book/${selectedId.value}/delete`))
    ElMessage.success('已删除')
    selectedId.value = ''
    await loadRows()
  } catch (e: any) {
    if (e?.message) ElMessage.error(e.message)
  }
}

async function save() {
  if (!dlg.open) return
  if (!dlg.form.deptOptionId) {
    ElMessage.error('请选择部门')
    return
  }
  if (!dlg.form.productId) {
    ElMessage.error('请选择产品')
    return
  }
  dlg.loading = true
  try {
    const payload: any = {
      id: dlg.mode === 'edit' ? dlg.form.id : '',
      productType: activeType.value,
      deptOptionId: dlg.form.deptOptionId,
      productId: dlg.form.productId,
      quantity: dlg.form.quantity,
      price: dlg.form.price,
      remark: dlg.form.remark
    }
    await unwrap<string>(http.post('/api/admin/crm/price-book/upsert', payload))
    ElMessage.success('保存成功')
    dlg.open = false
    await loadRows()
  } catch (e: any) {
    ElMessage.error(e?.message || '保存失败')
  } finally {
    dlg.loading = false
  }
}

function cancel() {
  dlg.open = false
}

function onPageChange(p: number) {
  page.value = p
  loadRows()
}

function onPageSizeChange(s: number) {
  pageSize.value = s
  page.value = 1
  loadRows()
}

watch(activeType, () => {
  selectedId.value = ''
  page.value = 1
  if (dlg.open) dlg.open = false
})

onMounted(async () => {
  await Promise.all([loadOptions(), loadProducts()])
  await loadRows()
})

useEnterSave(() => {
  if (!dlg.open) return
  save()
})
</script>

<style scoped>
.price-book-page {
  padding: 8px 4px 20px;
}
.hero {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 20px;
  padding: 16px 18px;
  border-radius: 16px;
  background: #ffffff;
  border: 1px solid var(--brand-line);
  box-shadow: 0 14px 28px rgba(15, 23, 42, 0.08);
}
.hero-title {
  font-size: 22px;
  font-weight: 700;
  color: var(--brand-ink);
}
.hero-subtitle {
  margin-top: 6px;
  font-size: 13px;
  color: var(--brand-muted);
}
.hero-tags {
  margin-top: 10px;
  display: flex;
  flex-wrap: wrap;
  gap: 8px;
}
.tag {
  padding: 4px 10px;
  border-radius: 999px;
  background: var(--brand-primary-weak);
  font-size: 12px;
  color: var(--brand-ink);
}
.hero-actions {
  display: flex;
  flex-wrap: wrap;
  gap: 10px;
}
.toolbar {
  display: grid;
  grid-template-columns: minmax(280px, 1.2fr) minmax(220px, 0.8fr);
  gap: 12px;
  margin: 14px 0 12px;
}
.tabs-block,
.filters-block,
.table-card {
  background: #ffffff;
  border-radius: 14px;
  padding: 14px 16px;
  border: 1px solid var(--brand-line);
  box-shadow: 0 10px 24px rgba(15, 23, 42, 0.06);
}
.block-title {
  font-size: 12px;
  color: var(--brand-muted);
  text-transform: uppercase;
  letter-spacing: 1px;
  margin-bottom: 6px;
}
.type-tabs :deep(.el-tabs__nav-wrap) {
  margin-bottom: 0;
}
.filters-block {
  display: flex;
  flex-direction: column;
  gap: 10px;
}
.filter-select {
  width: 100%;
}
.stats {
  display: grid;
  grid-template-columns: repeat(2, minmax(0, 1fr));
  gap: 10px;
}
.stat-card {
  padding: 10px 12px;
  border-radius: 12px;
  background: #f8fafc;
  border: 1px dashed rgba(148, 163, 184, 0.4);
}
.stat-label {
  font-size: 12px;
  color: var(--brand-muted);
}
.stat-value {
  margin-top: 6px;
  font-size: 20px;
  font-weight: 700;
  color: var(--brand-ink);
}
.table-card {
  border-radius: 16px;
  overflow: hidden;
}
.table-wrap {
  width: 100%;
}
.table-card :deep(.el-table) {
  border-radius: 12px;
}
.table-card :deep(.el-table__header-wrapper th) {
  background: #f8fafc;
  color: #1f2937;
  font-weight: 600;
}
.table-card :deep(.el-table__row) {
  transition: background-color 0.2s ease;
}
.table-card :deep(.el-table__row:hover) {
  background: #f1f5f9;
}
.pager-wrap {
  margin-top: 10px;
  display: flex;
  justify-content: flex-end;
}
@media (max-width: 960px) {
  .hero {
    flex-direction: column;
    align-items: flex-start;
  }
  .toolbar {
    grid-template-columns: 1fr;
  }
}
</style>
