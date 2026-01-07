import { http, unwrap } from '@/lib/http'

export type ContractItem = {
  id: string
  type: string
  model: string
  productType: string
  subType: string
  productName: string
  remark: string
}

export type PaymentStage = {
  id: string
  stage: string
  payableAmount: string
  paidAmount: string
  stageName: string
  payDate: string
  actualPayDate?: string
  responsible?: string
  remark: string
}

export type ApprovalConfig = {
  areaManagers: string[]
  deptManagers: string[]
  leaders: string[]
  financeLeads: string[]
}

export type FlowStatus = {
  node: string
  operator: string
  status: string
  time: string
}

export type ContractProgress = {
  design: string
  production: string
  purchase: string
  manufacture: string
  assembly: string
}

export type ContractRecord = {
  id: string
  code: string
  name: string
  customerName: string
  signDate: string
  deliveryDate: string
  totalPrice: string
  remark: string
  info: Record<string, string>
  items: ContractItem[]
  paymentStages: PaymentStage[]
  approval?: ApprovalConfig
  flowStatus?: FlowStatus[]
  progress?: ContractProgress
  attachments?: string[]
  ratios?: Array<{ id: string; owner: string; area: string; ratio: number | null }>
  handler?: { dept: string; name: string; date: string }
}

export async function listContracts(): Promise<ContractRecord[]> {
  const list = await unwrap<ContractRecord[]>(http.get('/api/admin/contracts'))
  return Array.isArray(list) ? list : []
}

export async function getContract(id: string): Promise<ContractRecord | null> {
  if (!id) return null
  try {
    return await unwrap<ContractRecord>(http.get(`/api/admin/contracts/${id}`))
  } catch {
    return null
  }
}

export async function upsertContract(record: ContractRecord): Promise<string> {
  return await unwrap<string>(http.post('/api/admin/contracts/upsert', record))
}

export async function deleteContracts(ids: string[]): Promise<number> {
  if (!ids.length) return 0
  return await unwrap<number>(http.post('/api/admin/contracts/delete', { ids }))
}

export function ensureProgress(progress?: ContractProgress): ContractProgress {
  return (
    progress || {
      design: '未开始',
      production: '未开始',
      purchase: '未开始',
      manufacture: '未开始',
      assembly: '未开始'
    }
  )
}

export function createId(): string {
  return `c_${Date.now()}_${Math.random().toString(16).slice(2, 8)}`
}
