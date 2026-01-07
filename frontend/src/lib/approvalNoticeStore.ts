import { http, unwrap } from '@/lib/http'

export type ApprovalNotice = {
  id: string
  contractId: string
  contractCode: string
  contractName: string
  nodeLabel: string
  nodeId: string
  nodeStatus: 'WAITING' | 'PENDING' | 'APPROVED' | 'REJECTED' | 'RETURNED'
  createdAt: string
  read: boolean
}

export async function listApprovalNotices(): Promise<ApprovalNotice[]> {
  return unwrap<ApprovalNotice[]>(http.get('/api/admin/contract-approvals/notices'))
}

export async function markNoticeRead(id: string) {
  await unwrap(http.post(`/api/admin/contract-approvals/notices/${id}/read`))
}

export async function markAllNoticesRead() {
  await unwrap(http.post('/api/admin/contract-approvals/notices/read-all'))
}
