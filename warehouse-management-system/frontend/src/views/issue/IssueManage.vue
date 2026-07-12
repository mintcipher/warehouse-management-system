<template>
  <div class="issue-container">
    <!-- 标题行 - 搜索框左 -->
    <div class="header">
      <div style="display:flex;width:100%;">
        <input 
          type="text" 
          class="search-input" 
            placeholder="搜索物料/申请人..." 
          v-model="searchKeyword" 
          @input="handleSearch"
        >
      </div>
    </div>

    <div class="two-columns">
      <!-- 左侧：出入库申请表单 -->
      <div class="form-panel">
        <div class="panel-header">
          <h3>出入库申请</h3>
        </div>
        <div class="form-content">
          <div class="form-item">
            <label class="form-label">申请类型 <span class="required">*</span></label>
            <div class="type-selector">
              <button 
                class="type-btn" 
                :class="{ active: applyForm.type === 'OUT' }"
                @click="applyForm.type = 'OUT'"
              >
                📤 出库
              </button>
              <button 
                class="type-btn" 
                :class="{ active: applyForm.type === 'IN' }"
                @click="applyForm.type = 'IN'"
              >
                📥 入库
              </button>
            </div>
          </div>

          <div class="form-item">
            <label class="form-label">物料 <span class="required">*</span></label>
            <el-select 
              v-model="applyForm.materialId" 
              placeholder="请选择物料" 
              filterable 
              @change="onMaterialChange"
              class="full-width"
            >
              <el-option 
                v-for="m in materialOptions" 
                :key="m.id" 
                :label="`${m.name} (库存: ${m.stock || 0})`" 
                :value="m.id"
              />
            </el-select>
          </div>
          
          <div class="form-item">
            <label class="form-label">当前库存</label>
            <div class="stock-display" :class="{ low: currentStock < 10 }">
              {{ currentStock }}
              <span v-if="currentStock < 10 && currentStock > 0" class="stock-warning">⚠️ 库存较低</span>
              <span v-if="currentStock === 0" class="stock-warning">⚠️ 无库存</span>
            </div>
          </div>
          
          <div class="form-item">
            <label class="form-label">{{ applyForm.type === 'OUT' ? '出库' : '入库' }}数量 <span class="required">*</span></label>
            <el-input 
              v-model.number="applyForm.count" 
              type="number"
              :min="1" 
              :max="applyForm.type === 'OUT' ? currentStock : null"
              :disabled="!selectedMaterial || (applyForm.type === 'OUT' && currentStock === 0)"
              @input="validateQuantity"
              placeholder="请输入数量"
            />
            <div v-if="applyForm.type === 'OUT' && quantityExceeded" class="error-tip">
              ⚠️ 出库数量不能超过当前库存（{{ currentStock }}）
            </div>
            <div v-if="applyForm.type === 'OUT' && currentStock === 0 && selectedMaterial" class="error-tip">
              ⚠️ 该物料当前无库存，无法出库
            </div>
          </div>
          
          <div class="form-item">
            <label class="form-label">用途/说明</label>
            <el-input 
              v-model="applyForm.reason" 
              type="textarea" 
              :rows="2" 
              :placeholder="applyForm.type === 'OUT' ? '可选，如：研发测试、生产使用等' : '可选，如：退货入库、盘盈入库等'" 
            />
          </div>
          
          <button class="submit-btn" @click="submitApply" :disabled="!canSubmit" :loading="submitting">
            提交{{ applyForm.type === 'OUT' ? '出库' : '入库' }}申请
          </button>
        </div>
      </div>

      <!-- 右侧：出入库记录列表 -->
      <div class="records-panel">
        <div class="panel-header">
          <h3>出入库记录</h3>
        </div>
        
        <div class="records-table-wrapper" v-loading="recordsLoading">
          <div class="table-scroll">
            <table class="records-table" v-if="issueRecords.length > 0">
              <thead>
                <tr>
                  <th style="width:8%">类型</th>
                  <th style="width:20%">物料名称</th>
                  <th style="width:8%">数量</th>
                  <th style="width:12%">申请人</th>
                  <th style="width:16%">用途</th>
                  <th style="width:10%">状态</th>
                  <th style="width:14%">时间</th>
                  <th style="width:12%">操作</th>
                </tr>
              </thead>
              <tbody>
                <tr v-for="record in issueRecords" :key="record.id">
                  <td>
                    <span class="type-badge" :class="record.type === 'OUT' ? 'type-out' : 'type-in'">
                      {{ record.type === 'OUT' ? '出库' : '入库' }}
                    </span>
                  </td>
                  <td>{{ getMaterialName(record.materialId) }}</td>
                  <td class="quantity-cell">{{ record.count }}</td>
                  <td>{{ getUserName(record) }}</td>
                  <td class="purpose-cell">{{ record.reason || '-' }}</td>
                  <td>
                    <span class="status-badge" :class="getStatusClass(record.status)">
                      {{ getStatusText(record.status) }}
                    </span>
                  </td>
                  <td class="time-cell">{{ record.createTime }}</td>
                  <td class="actions">
                    <button 
                      v-if="canReview && record.status === 0" 
                      class="action-btn approve"
                      @click="handleApprove(record)"
                    >
                      通过
                    </button>
                    <button 
                      v-if="canReview && record.status === 0" 
                      class="action-btn reject"
                      @click="handleReject(record)"
                    >
                      拒绝
                    </button>
                    <span v-else class="no-action">-</span>
                  </td>
                </tr>
              </tbody>
            </table>
            <div v-else-if="!recordsLoading" class="empty-state">
              <div class="empty-icon">📭</div>
              <div>暂无出入库记录</div>
            </div>
          </div>
        </div>
        
        <div class="pagination" v-if="recordsTotal > 0">
          <div class="page-buttons">
            <button class="page-btn" :disabled="recordsPage === 1" @click="recordsPage--; fetchIssueRecords()">‹</button>
            <span class="page-info">{{ recordsPage }} / {{ recordsTotalPages }}</span>
            <button class="page-btn" :disabled="recordsPage === recordsTotalPages" @click="recordsPage++; fetchIssueRecords()">›</button>
          </div>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, computed, onMounted, watch } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import request from '@/utils/request'

const currentUserId = localStorage.getItem('userId')
const currentRole = localStorage.getItem('role')
const currentUsername = localStorage.getItem('username') || '未知用户'

const applyForm = ref({
  type: 'OUT',
  materialId: null,
  count: 0,
  reason: ''
})

const materialOptions = ref([])
const selectedMaterial = ref(null)
const currentStock = ref(0)
const submitting = ref(false)
const materialMap = ref({})
const userMap = ref({})

const recordsLoading = ref(false)
const issueRecords = ref([])
const recordsTotal = ref(0)
const recordsPage = ref(1)
const recordsPageSize = ref(5)
const searchKeyword = ref('')

const quantityExceeded = computed(() => {
  if (applyForm.value.type === 'OUT') {
    return applyForm.value.count > currentStock.value && currentStock.value > 0
  }
  return false
})

const canSubmit = computed(() => {
  return applyForm.value.materialId && 
         applyForm.value.count > 0 && 
         (applyForm.value.type === 'IN' || applyForm.value.count <= currentStock.value) &&
         !submitting.value
})

const canReview = computed(() => {
  return currentRole === 'ADMIN' || currentRole === 'WAREHOUSE_ADMIN'
})

const recordsTotalPages = computed(() => Math.ceil(recordsTotal.value / recordsPageSize.value))

const handleSearch = () => {
  recordsPage.value = 1
  fetchIssueRecords()
}

const fetchMaterialOptions = async () => {
  try {
    const res = await request.post('/api/material/page', {
      current: 1,
      size: 100
    })
    if (res.code === 200) {
      materialOptions.value = res.data.records || []
      const map = {}
      res.data.records.forEach(m => {
        map[m.id] = m
      })
      materialMap.value = map
    }
  } catch (error) {
    ElMessage.error('加载物料失败')
  }
}

const fetchUserMap = async () => {
  if (currentRole !== 'ADMIN') {
    return
  }
  
  try {
    const res = await request.post('/api/user/page', {
      current: 1,
      size: 1000
    })
    if (res.code === 200) {
      const map = {}
      res.data.records.forEach(u => {
        map[u.id] = u
      })
      userMap.value = map
    }
  } catch (error) {
    console.error('获取用户信息失败', error)
  }
}

const onMaterialChange = async (materialId) => {
  selectedMaterial.value = materialOptions.value.find(m => m.id === materialId)
  if (selectedMaterial.value) {
    try {
      const res = await request.get(`/api/stock/${materialId}`)
      if (res.code === 200 && res.data) {
        currentStock.value = res.data.quantity || 0
      } else {
        currentStock.value = 0
      }
    } catch (e) {
      currentStock.value = 0
    }
    
    if (currentStock.value === 0) {
      applyForm.value.count = 0
    } else if (applyForm.value.type === 'OUT' && applyForm.value.count > currentStock.value) {
      applyForm.value.count = currentStock.value
    } else if (applyForm.value.count < 1) {
      applyForm.value.count = 1
    }
  } else {
    currentStock.value = 0
    applyForm.value.count = 0
  }
}

const validateQuantity = () => {
  if (applyForm.value.type === 'OUT' && currentStock.value === 0) {
    applyForm.value.count = 0
    ElMessage.warning('该物料当前无库存，无法出库')
    return
  }
  if (applyForm.value.type === 'OUT' && applyForm.value.count > currentStock.value) {
    ElMessage.error(`库存不足！当前库存仅剩 ${currentStock.value}`)
    return
  }
  if (applyForm.value.count < 1) {
    applyForm.value.count = 1
  }
}

const fetchIssueRecords = async () => {
  recordsLoading.value = true
  try {
    const res = await request.post('/api/issue/page', {
      current: recordsPage.value,
      size: recordsPageSize.value
    })
    if (res.code === 200) {
      let records = res.data.records || []

      if (currentRole === 'USER' && currentUserId) {
        records = records.filter(r => r.userId == currentUserId)
      }

      if (currentRole === 'WAREHOUSE_ADMIN' && currentUserId) {
        records = records.filter(r => r.userId != 1)
        
        const map = {}
        records.forEach(r => {
          if (!map[r.userId]) {
            map[r.userId] = {
              id: r.userId,
              username: r.userName || `用户${r.userId}`,
              role: 'USER'
            }
          }
        })
        map[currentUserId] = {
          id: currentUserId,
          username: currentUsername,
          role: 'WAREHOUSE_ADMIN'
        }
        userMap.value = map
      }

      if (searchKeyword.value) {
        const keyword = searchKeyword.value.toLowerCase()
        records = records.filter(record => {
          const materialName = getMaterialName(record.materialId).toLowerCase()
          return materialName.includes(keyword)
        })
      }

      issueRecords.value = records
      recordsTotal.value = records.length
    }
  } catch (error) {
    ElMessage.error('加载记录失败')
  } finally {
    recordsLoading.value = false
  }
}

const submitApply = async () => {
  if (!applyForm.value.materialId) {
    ElMessage.warning('请选择物料')
    return
  }
  if (applyForm.value.type === 'OUT' && currentStock.value === 0) {
    ElMessage.error('该物料当前无库存，无法出库')
    return
  }
  if (applyForm.value.type === 'OUT' && applyForm.value.count > currentStock.value) {
    ElMessage.error(`库存不足！当前库存仅剩 ${currentStock.value}`)
    return
  }
  if (applyForm.value.count <= 0) {
    ElMessage.warning('数量必须大于0')
    return
  }
  
  submitting.value = true
  try {
    await request.post('/api/issue/create', {
      materialId: applyForm.value.materialId,
      count: applyForm.value.count,
      reason: applyForm.value.reason,
      type: applyForm.value.type
    })

    ElMessage.success(applyForm.value.type === 'OUT' ? '出库申请已提交' : '入库申请已提交')
    
    applyForm.value = {
      type: applyForm.value.type,
      materialId: null,
      count: 0,
      reason: ''
    }
    selectedMaterial.value = null
    currentStock.value = 0
    
    await fetchIssueRecords()
    await fetchMaterialOptions()
  } catch (error) {
    ElMessage.error(error.message || '提交失败')
  } finally {
    submitting.value = false
  }
}

const getMaterialName = (materialId) => {
  const material = materialMap.value[materialId]
  return material ? material.name : `物料ID:${materialId}`
}

const getUserName = (record) => {
  const userId = record.userId
  
  if (currentRole === 'ADMIN') {
    const user = userMap.value[userId]
    if (user) {
      return user.nickname || user.username || `用户ID:${userId}`
    }
    return `用户ID:${userId}`
  }

  if (currentRole === 'USER') {
    if (userId == currentUserId) {
      return currentUsername
    }
    return `用户ID:${userId}`
  }

  if (currentRole === 'WAREHOUSE_ADMIN') {
    if (userId == currentUserId) {
      return currentUsername
    }
    const user = userMap.value[userId]
    if (user) {
      return user.username || `用户ID:${userId}`
    }
    return record.userName || `用户${userId}`
  }

  return `用户ID:${userId}`
}

let searchTimer = null
watch(searchKeyword, () => {
  if (searchTimer) clearTimeout(searchTimer)
  searchTimer = setTimeout(() => {
    recordsPage.value = 1
    fetchIssueRecords()
  }, 300)
})

const getStatusText = (status) => {
  const statusMap = {
    0: '待审批',
    1: '已完成',
    2: '已拒绝'
  }
  return statusMap[status] || '未知'
}

const getStatusClass = (status) => {
  const classMap = {
    0: 'status-pending',
    1: 'status-approved',
    2: 'status-rejected'
  }
  return classMap[status] || ''
}

const handleApprove = async (record) => {
  if (!canReview.value) {
    ElMessage.warning('当前账号没有审批权限')
    return
  }

  const typeText = record.type === 'OUT' ? '出库' : '入库'
  try {
    await ElMessageBox.confirm(`确认通过${typeText}申请？物料：${getMaterialName(record.materialId)}，数量: ${record.count}`, '审批确认', {
      confirmButtonText: '确认通过',
      cancelButtonText: '取消',
      type: 'info',
      customClass: 'glass-message-box'
    })
    
    await request.put(`/api/issue/approve/${record.id}`)
    ElMessage.success('审批通过，库存已更新')
    
    await fetchIssueRecords()
    await fetchMaterialOptions()
    window.dispatchEvent(new CustomEvent('stockUpdated'))
  } catch (error) {
    if (error !== 'cancel') {
      ElMessage.error(error.message || '审批失败')
    }
  }
}

const handleReject = async (record) => {
  if (!canReview.value) {
    ElMessage.warning('当前账号没有审批权限')
    return
  }

  const typeText = record.type === 'OUT' ? '出库' : '入库'
  try {
    await ElMessageBox.confirm(`确认拒绝${typeText}申请？物料：${getMaterialName(record.materialId)}，数量: ${record.count}`, '拒绝确认', {
      confirmButtonText: '确认拒绝',
      cancelButtonText: '取消',
      type: 'warning',
      customClass: 'glass-message-box'
    })
    
    await request.put(`/api/issue/reject/${record.id}`)
    ElMessage.success('已拒绝该申请')
    
    await fetchIssueRecords()
  } catch (error) {
    if (error !== 'cancel') {
      ElMessage.error(error.message || '操作失败')
    }
  }
}

onMounted(async () => {
  await fetchMaterialOptions()
  await fetchUserMap()
  await fetchIssueRecords()
  
  window.addEventListener('stockUpdated', async () => {
    await fetchMaterialOptions()
    await fetchIssueRecords()
  })
})
</script>

<style scoped>
.issue-container {
  padding: 24px 32px;
  width: 100%;
  height: calc(100vh - 118px);
  display: flex;
  flex-direction: column;
  gap: 16px;
  overflow: hidden;
  box-sizing: border-box;
  border-radius: 20px;
  background: transparent;
}

.header {
  display: flex;
  justify-content: flex-start;
  align-items: center;
  flex-shrink: 0;
  padding-bottom: 8px;
}

.search-input {
  padding: 10px 16px;
  border: 1px solid #E8839A;
  border-radius: 40px;
  width: 280px;
  font-size: 14px;
  background: rgba(255, 252, 248, 0.5);
  backdrop-filter: blur(8px);
  outline: none;
  transition: border-color 0.3s ease;
  box-shadow: 0 2px 8px rgba(232, 131, 154, 0.15);
}

.search-input:focus {
  border-color: #D45A7A;
  box-shadow: 0 2px 12px rgba(212, 90, 122, 0.25);
}

.two-columns {
  display: grid;
  grid-template-columns: 380px 1fr;
  gap: 16px;
  flex: 1;
  min-height: 0;
}

.form-panel {
  background: rgba(255, 252, 248, 0.7);
  backdrop-filter: blur(8px);
  border-radius: 20px;
  border: 1px solid rgba(200, 180, 160, 0.15);
  box-shadow: 
    inset 0 6px 18px rgba(160, 140, 120, 0.4),
    inset 0 -2px 8px rgba(255, 255, 255, 0.6);
  overflow: hidden;
  display: flex;
  flex-direction: column;
}

.panel-header {
  padding: 14px 20px;
  border-bottom: 1px solid rgba(200, 180, 160, 0.15);
  background: rgba(245, 240, 232, 0.2);
  flex-shrink: 0;
}

.panel-header h3 {
  font-size: 16px;
  font-weight: 600;
  color: #2D2B26;
  margin: 0;
  font-family: 'Quicksand', sans-serif;
}

.form-content {
  padding: 16px 20px;
  flex: 1;
  overflow-y: auto;
}

.form-item {
  margin-bottom: 14px;
}

.form-item:last-child {
  margin-bottom: 0;
}

.form-label {
  display: block;
  font-size: 13px;
  font-weight: 500;
  color: #5C4E3D;
  margin-bottom: 4px;
  font-family: 'Quicksand', sans-serif;
}

.required {
  color: #D45A7A;
}

.full-width {
  width: 100%;
}

.type-selector {
  display: flex;
  gap: 6px;
}

.type-btn {
  flex: 1;
  padding: 6px 12px;
  border: 1px solid rgba(200, 180, 160, 0.3);
  border-radius: 40px;
  background: rgba(255, 252, 248, 0.5);
  cursor: pointer;
  font-size: 13px;
  transition: all 0.2s;
  color: #8B7A66;
  font-family: 'Quicksand', sans-serif;
}

.type-btn:hover {
  border-color: #D45A7A;
}

.type-btn.active {
  background: #D45A7A;
  color: white;
  border-color: #D45A7A;
}

.stock-display {
  padding: 8px 14px;
  background: rgba(255, 252, 248, 0.5);
  border-radius: 40px;
  font-size: 18px;
  font-weight: 600;
  color: #2D2B26;
  text-align: center;
  font-family: 'Quicksand', sans-serif;
}

.stock-display.low {
  color: #D45A7A;
}

.stock-warning {
  margin-left: 8px;
  font-size: 12px;
  color: #D45A7A;
}

.error-tip {
  margin-top: 4px;
  font-size: 12px;
  color: #D45A7A;
}

.submit-btn {
  width: 100%;
  background: #D45A7A;
  color: white;
  border: none;
  padding: 10px 20px;
  border-radius: 40px;
  font-size: 14px;
  font-weight: 500;
  cursor: pointer;
  transition: all 0.3s ease;
  margin-top: 8px;
  font-family: 'Quicksand', sans-serif;
}

.submit-btn:hover:not(:disabled) {
  background: #B83A5E;
  transform: translateY(-2px);
}

.submit-btn:disabled {
  background: rgba(200, 180, 160, 0.4);
  cursor: not-allowed;
  transform: none;
}

.records-panel {
  background: rgba(255, 252, 248, 0.7);
  backdrop-filter: blur(8px);
  border-radius: 20px;
  border: 1px solid rgba(200, 180, 160, 0.15);
  box-shadow: 
    inset 0 6px 18px rgba(160, 140, 120, 0.4),
    inset 0 -2px 8px rgba(255, 255, 255, 0.6);
  overflow: hidden;
  display: flex;
  flex-direction: column;
}

.records-table-wrapper {
  flex: 1;
  min-height: 0;
  overflow: hidden;
}

.table-scroll {
  height: 100%;
  overflow-y: auto;
  overflow-x: auto;
  padding: 0 4px;
}

.records-table {
  width: 100%;
  min-width: 800px;
  border-collapse: collapse;
}

.records-table th,
.records-table td {
  padding: 10px 14px;
  text-align: left;
  border-bottom: 2px solid rgba(200, 180, 160, 0.3);
}

.records-table th {
  background: rgba(245, 240, 232, 0.3);
  color: #5C4E3D;
  font-weight: 600;
  font-size: 12px;
  position: sticky;
  top: 0;
  z-index: 2;
  font-family: 'Quicksand', sans-serif;
}

.records-table td {
  font-family: 'Quicksand', sans-serif;
}

.records-table tr:hover {
  background: rgba(200, 180, 160, 0.05);
}

.records-table tr:last-child td {
  border-bottom: none;
}

.type-badge {
  display: inline-block;
  padding: 2px 12px;
  border-radius: 20px;
  font-size: 12px;
  font-weight: 500;
  font-family: 'Quicksand', sans-serif;
}

.type-out {
  background: rgba(212, 90, 122, 0.15);
  color: #D45A7A;
}

.type-in {
  background: rgba(39, 174, 96, 0.15);
  color: #27AE60;
}

.quantity-cell {
  font-weight: 600;
  color: #2D2B26;
}

.purpose-cell {
  max-width: 150px;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.time-cell {
  font-size: 12px;
  color: #8B7A66;
}

.status-badge {
  display: inline-block;
  padding: 3px 12px;
  border-radius: 20px;
  font-size: 12px;
  font-weight: 500;
  font-family: 'Quicksand', sans-serif;
}

.status-pending {
  background: #FFE4B5;
  color: #E67E22;
}

.status-approved {
  background: #D5E8D4;
  color: #27AE60;
}

.status-rejected {
  background: rgba(212, 90, 122, 0.15);
  color: #D45A7A;
}

.actions {
  white-space: nowrap;
}

.action-btn {
  padding: 3px 12px;
  border-radius: 20px;
  border: none;
  font-size: 12px;
  font-weight: 500;
  cursor: pointer;
  transition: all 0.2s ease;
  margin-right: 4px;
  font-family: 'Quicksand', sans-serif;
}

.action-btn:last-child {
  margin-right: 0;
}

.action-btn.approve {
  background: #27AE60;
  color: white;
}

.action-btn.approve:hover {
  background: #1e8449;
}

.action-btn.reject {
  background: #D45A7A;
  color: white;
}

.action-btn.reject:hover {
  background: #B83A5E;
}

.no-action {
  color: #B8A990;
  font-size: 12px;
}

.empty-state {
  text-align: center;
  padding: 40px;
  color: #B8A990;
}

.empty-icon {
  font-size: 48px;
  margin-bottom: 8px;
}

.pagination {
  display: flex;
  justify-content: flex-end;
  align-items: center;
  flex-shrink: 0;
  padding: 12px 20px;
  border-top: 1px solid rgba(200, 180, 160, 0.7);
}

.page-buttons {
  display: flex;
  align-items: center;
  gap: 10px;
}

.page-btn {
  padding: 4px 12px;
  border-radius: 8px;
  background: rgba(200, 180, 160, 0.2);
  cursor: pointer;
  font-size: 16px;
  transition: all 0.3s ease;
  font-family: 'Quicksand', sans-serif;
  color: #5C4E3D;
}

.page-btn:hover:not(:disabled) {
  border-color: #D45A7A;
  color: #D45A7A;
}

.page-btn:disabled {
  opacity: 0.4;
  cursor: not-allowed;
}

.page-info {
  font-size: 13px;
  color: #5C4E3D;
  font-family: 'Quicksand', sans-serif;
}

.table-scroll::-webkit-scrollbar {
  width: 5px;
  height: 5px;
}

.table-scroll::-webkit-scrollbar-track {
  background: rgba(200, 180, 160, 0.1);
  border-radius: 3px;
}

.table-scroll::-webkit-scrollbar-thumb {
  background: rgba(200, 180, 160, 0.3);
  border-radius: 3px;
}

.table-scroll::-webkit-scrollbar-thumb:hover {
  background: rgba(200, 180, 160, 0.5);
}

.form-content::-webkit-scrollbar {
  width: 4px;
}

.form-content::-webkit-scrollbar-track {
  background: rgba(200, 180, 160, 0.1);
  border-radius: 3px;
}

.form-content::-webkit-scrollbar-thumb {
  background: rgba(200, 180, 160, 0.3);
  border-radius: 3px;
}

@media (max-width: 1100px) {
  .two-columns {
    grid-template-columns: 1fr;
  }
  .issue-container {
    height: calc(100vh - 120px);
  }
}

@media (max-width: 768px) {
  .issue-container {
    padding: 16px;
    height: calc(100vh - 120px);
  }
  .search-input {
    width: 100%;
  }
  .form-content {
    padding: 12px 16px;
  }
}
</style>

<style>
.glass-message-box {
  background: rgba(255, 248, 245, 0.96) !important;
  backdrop-filter: blur(20px);
  border-radius: 24px !important;
  border: 1px solid rgba(200, 180, 160, 0.4);
}

.glass-message-box .el-message-box__header {
  border-bottom: 1px solid rgba(200, 180, 160, 0.3);
}

.glass-message-box .el-message-box__content {
  color: #5a4a3a;
}

.glass-message-box .el-button--primary {
  background: #D45A7A !important;
  border: none !important;
  border-radius: 40px !important;
}

.glass-message-box .el-button--primary:hover {
  background: #B83A5E !important;
}

.glass-message-box .el-button:not(.el-button--primary) {
  background: rgba(220, 200, 180, 0.4) !important;
  border: none !important;
  border-radius: 40px !important;
  color: #6a5a4a !important;
}

.glass-message-box .el-button:not(.el-button--primary):hover {
  background: rgba(200, 170, 140, 0.5) !important;
}
</style>