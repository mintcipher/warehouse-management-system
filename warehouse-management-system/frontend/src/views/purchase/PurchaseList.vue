<template>
  <div class="purchase-container">
    <!-- 标题行 - 搜索框左，添加按钮右 -->
    <div class="header">
      <div style="display:flex;justify-content:space-between;width:100%;align-items:center;">
        <input 
          type="text" 
          class="search-input" 
          placeholder="搜索物料/供应商..." 
          v-model="searchKeyword" 
          @input="handleSearch"
        >
        <button class="add-btn" @click="openCreateDialog">+ 新建采购单</button>
      </div>
    </div>

    <!-- 状态筛选标签 -->
    <div class="status-tabs">
      <span 
        v-for="status in statusOptions" 
        :key="status.value"
        class="status-tab"
        :class="{ active: currentStatus === status.value }"
        @click="currentStatus = status.value; handleSearch()"
      >
        {{ status.label }}
      </span>
    </div>

    <!-- 表格 -->
    <div class="table-wrapper" v-loading="loading">
      <div class="table-scroll">
        <table class="data-table" v-if="purchaseList.length > 0">
          <thead>
            <tr>
              <th style="width:12%">单号</th>
              <th style="width:18%">物料名称</th>
              <th style="width:12%">供应商</th>
              <th style="width:8%">数量</th>
              <th style="width:8%">单价</th>
              <th style="width:10%">总金额</th>
              <th style="width:10%">状态</th>
              <th style="width:22%">操作</th>
            </tr>
          </thead>
          <tbody>
            <tr v-for="item in purchaseList" :key="item.id">
              <td class="order-no">{{ item.orderNo }}</td>
              <td>
                {{ item.materialName }}
                <span class="spec-text">{{ item.materialSpec }}</span>
              </td>
              <td>{{ item.supplierName }}</td>
              <td class="text-center">{{ item.quantity }} {{ item.unit }}</td>
              <td class="price">¥{{ item.price }}</td>
              <td class="price total">¥{{ item.totalAmount }}</td>
              <td class="text-center">
                <span class="status-badge" :class="getStatusClass(item.status)">
                  {{ getStatusText(item.status) }}
                </span>
              </td>
              <td class="actions">
                <button class="action-btn detail" @click="viewDetail(item.id)">详情</button>
                <button v-if="item.status === 0" class="action-btn approve" @click="handleApprove(item)">审核</button>
                <button v-if="item.status === 1" class="action-btn instock" @click="handleInStock(item)">入库</button>
                <button v-if="item.status === 0" class="action-btn cancel" @click="handleCancel(item)">取消</button>
              </td>
            </tr>
          </tbody>
        </table>
        <div v-else-if="!loading" class="empty-state">
          <div class="empty-icon">📭</div>
          <div>暂无采购订单</div>
        </div>
      </div>
    </div>

    <!-- 分页 - 只保留翻页按钮 -->
    <div class="pagination" v-if="total > 0">
      <div class="page-buttons">
        <button class="page-btn" :disabled="currentPage === 1" @click="currentPage--; fetchPurchaseList()">‹</button>
        <span class="page-info">{{ currentPage }} / {{ totalPages }}</span>
        <button class="page-btn" :disabled="currentPage === totalPages" @click="currentPage++; fetchPurchaseList()">›</button>
      </div>
    </div>

    <!-- 新建采购单弹窗 -->
    <el-dialog 
      v-model="createDialogVisible" 
      title="新建采购单" 
      width="560px"
      class="glass-dialog"
      :append-to-body="true"
      @close="resetCreateForm"
    >
      <el-form :model="createForm" :rules="createRules" ref="createFormRef" label-width="90px">
        <el-form-item label="物料" prop="materialId">
          <el-select v-model="createForm.materialId" placeholder="请选择物料" filterable @change="onMaterialChange">
            <el-option 
              v-for="m in materialOptions" 
              :key="m.id" 
              :label="m.name" 
              :value="m.id"
            />
          </el-select>
        </el-form-item>
        <el-form-item label="供应商" prop="supplierId">
          <el-select v-model="createForm.supplierId" placeholder="请选择供应商" filterable>
            <el-option 
              v-for="s in supplierOptions" 
              :key="s.id" 
              :label="s.name" 
              :value="s.id"
            />
          </el-select>
        </el-form-item>
        <el-form-item label="数量" prop="quantity">
          <el-input-number v-model="createForm.quantity" :min="1" :step="1" @change="calcTotal" />
        </el-form-item>
        <el-form-item label="单价" prop="price">
          <el-input-number v-model="createForm.price" :min="0.01" :precision="2" :step="1" @change="calcTotal" />
          <span class="unit-text">元</span>
        </el-form-item>
        <el-form-item label="总金额">
          <span class="total-amount">¥{{ createForm.totalAmount.toFixed(2) }}</span>
        </el-form-item>
        <el-form-item label="备注">
          <el-input v-model="createForm.remark" type="textarea" :rows="2" placeholder="可选" />
        </el-form-item>
      </el-form>
      <template #footer>
        <div class="dialog-footer">
          <el-button @click="createDialogVisible = false">取消</el-button>
          <el-button type="primary" @click="submitCreateOrder" :loading="submitting">提交</el-button>
        </div>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import request from '@/utils/request'

const router = useRouter()

// 数据
const loading = ref(false)
const purchaseList = ref([])
const total = ref(0)
const currentPage = ref(1)
const pageSize = ref(5)
const currentStatus = ref('ALL')
const searchKeyword = ref('')

const statusOptions = [
  { value: 'ALL', label: '全部' },
  { value: 'PENDING', label: '待入库' },
  { value: 'COMPLETED', label: '已入库' }
]

// 新建表单
const createDialogVisible = ref(false)
const submitting = ref(false)
const createFormRef = ref(null)
const materialOptions = ref([])
const supplierOptions = ref([])
const selectedMaterial = ref(null)

const createForm = ref({
  materialId: null,
  supplierId: null,
  quantity: 1,
  price: 0,
  totalAmount: 0,
  remark: ''
})

const createRules = {
  materialId: [{ required: true, message: '请选择物料', trigger: 'change' }],
  supplierId: [{ required: true, message: '请选择供应商', trigger: 'change' }],
  quantity: [{ required: true, message: '请输入数量', trigger: 'blur' }],
  price: [{ required: true, message: '请输入单价', trigger: 'blur' }]
}

const totalPages = computed(() => Math.ceil(total.value / pageSize.value))

const getStatusText = (status) => {
  const statusMap = {
    0: '待审核',
    1: '已审核',
    2: '已入库',
    3: '已取消'
  }
  return statusMap[status] || '未知'
}

const getStatusClass = (status) => {
  const classMap = {
    0: 'status-pending',
    1: 'status-approved',
    2: 'status-completed',
    3: 'status-cancelled'
  }
  return classMap[status] || ''
}

// 获取采购单列表
const fetchPurchaseList = async () => {
  loading.value = true
  try {
    const res = await request.post('/api/purchase/page', {
      current: currentPage.value,
      size: pageSize.value
    })
    if (res.code === 200) {
      let records = res.data.records || []
      
      if (currentStatus.value !== 'ALL') {
        if (currentStatus.value === 'PENDING') {
          records = records.filter(item => item.status === 0 || item.status === 1)
        } else if (currentStatus.value === 'COMPLETED') {
          records = records.filter(item => item.status === 2)
        }
      }
      
      records = records.map(item => ({
        ...item,
        totalAmount: item.totalAmount || (item.quantity * item.price)
      }))
      
      if (searchKeyword.value) {
        const kw = searchKeyword.value.toLowerCase()
        records = records.filter(item => 
          (item.materialName && item.materialName.toLowerCase().includes(kw)) || 
          (item.supplierName && item.supplierName.toLowerCase().includes(kw))
        )
      }
      
      purchaseList.value = records
      total.value = records.length
    }
  } catch (error) {
    ElMessage.error('加载失败')
  } finally {
    loading.value = false
  }
}

// 实时搜索（输入即搜索）
const handleSearch = () => {
  currentPage.value = 1
  fetchPurchaseList()
}

const fetchMaterialOptions = async () => {
  try {
    const res = await request.post('/api/material/page', {
      current: 1,
      size: 100
    })
    if (res.code === 200) {
      materialOptions.value = res.data.records || []
    }
  } catch (error) {
    console.error('获取物料列表失败', error)
  }
}

const fetchSupplierOptions = async () => {
  try {
    const res = await request.post('/api/supplier/page', {
      current: 1,
      size: 100
    })
    if (res.code === 200) {
      supplierOptions.value = res.data.records || []
    }
  } catch (error) {
    console.error('获取供应商列表失败', error)
  }
}

const onMaterialChange = (materialId) => {
  selectedMaterial.value = materialOptions.value.find(m => m.id === materialId)
  if (selectedMaterial.value) {
    createForm.value.price = selectedMaterial.value.price || 0
    calcTotal()
  }
}

const calcTotal = () => {
  createForm.value.totalAmount = createForm.value.quantity * createForm.value.price
}

const openCreateDialog = () => {
  fetchMaterialOptions()
  fetchSupplierOptions()
  createDialogVisible.value = true
}

const resetCreateForm = () => {
  createForm.value = {
    materialId: null,
    supplierId: null,
    quantity: 1,
    price: 0,
    totalAmount: 0,
    remark: ''
  }
  selectedMaterial.value = null
}

const submitCreateOrder = async () => {
  try {
    await createFormRef.value?.validate()
    submitting.value = true
    
    await request.post('/api/purchase/create', {
      materialId: createForm.value.materialId,
      supplierId: createForm.value.supplierId,
      quantity: createForm.value.quantity,
      price: createForm.value.price,
      remark: createForm.value.remark
    })
    
    ElMessage.success('采购单创建成功')
    createDialogVisible.value = false
    resetCreateForm()
    fetchPurchaseList()
  } catch (error) {
    if (error !== 'validate failed') {
      ElMessage.error('创建失败')
    }
  } finally {
    submitting.value = false
  }
}

const handleApprove = (item) => {
  ElMessageBox.confirm(`确认审核通过采购单 ${item.orderNo} 吗？`, '审核确认', {
    confirmButtonText: '确认审核',
    cancelButtonText: '取消',
    type: 'info',
    customClass: 'glass-message-box'
  }).then(async () => {
    try {
      await request.put(`/api/purchase/approve/${item.id}`)
      ElMessage.success('审核通过，可以入库了')
      fetchPurchaseList()
    } catch (error) {
      ElMessage.error('审核失败')
    }
  }).catch(() => {})
}

const handleInStock = (item) => {
  ElMessageBox.confirm(`确认将采购单 ${item.orderNo} 入库吗？`, '入库确认', {
    confirmButtonText: '确认入库',
    cancelButtonText: '取消',
    type: 'info',
    customClass: 'glass-message-box'
  }).then(async () => {
    try {
      await request.put(`/api/purchase/receive/${item.id}`)
      ElMessage.success('入库成功，库存已更新')
      fetchPurchaseList()
      window.dispatchEvent(new CustomEvent('stockUpdated'))
    } catch (error) {
      ElMessage.error('入库失败')
    }
  }).catch(() => {})
}

const handleCancel = (item) => {
  ElMessageBox.confirm(`确定取消采购单 ${item.orderNo} 吗？此操作不可恢复。`, '取消确认', {
    confirmButtonText: '确认取消',
    cancelButtonText: '返回',
    type: 'warning',
    customClass: 'glass-message-box'
  }).then(async () => {
    try {
      await request.put(`/api/purchase/cancel/${item.id}`)
      ElMessage.success('采购单已取消')
      fetchPurchaseList()
    } catch (error) {
      ElMessage.error('取消失败')
    }
  }).catch(() => {})
}

const viewDetail = (id) => {
  router.push(`/dashboard/purchase/detail/${id}`)
}

onMounted(() => {
  fetchPurchaseList()
})
</script>

<style scoped>
/* ===== 父容器 ===== */
.purchase-container {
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

/* ===== 标题行 - 搜索框左，添加按钮右 ===== */
.header {
  display: flex;
  justify-content: space-between;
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

.add-btn {
  background: #D45A7A;
  color: #F5F0E8;
  border: none;
  padding: 10px 22px;
  border-radius: 40px;
  cursor: pointer;
  transition: 0.2s;
  white-space: nowrap;
}

.add-btn:hover {
  background: #B83A5E;
  transform: translateY(-2px);
}

/* ===== 状态标签 ===== */
.status-tabs {
  display: flex;
  gap: 12px;
  flex-shrink: 0;
}

.status-tab {
  padding: 6px 20px;
  border-radius: 40px;
  background: rgba(255, 252, 248, 0.4);
  border: 1px solid rgba(200, 180, 160, 0.2);
  cursor: pointer;
  font-size: 14px;
  color: #8B7A66;
  transition: 0.2s;
}

.status-tab:hover {
  border-color: #D45A7A;
  color: #D45A7A;
}

.status-tab.active {
  background: #D45A7A;
  color: white;
  border-color: #D45A7A;
}

/* ===== 表格容器 ===== */
.table-wrapper {
  flex: 1;
  min-height: 0;
  background: rgba(255, 252, 248, 0.7);
  border-radius: 20px;
  padding: 12px;
  box-shadow: 
    inset 0 6px 18px rgba(160, 140, 120, 0.4),
    inset 0 -2px 8px rgba(255, 255, 255, 0.6);
  overflow: hidden;
  display: flex;
  flex-direction: column;
}

.table-scroll {
  flex: 1;
  overflow-y: auto;
  overflow-x: auto;
}

/* ===== 表格 ===== */
.data-table {
  width: 100%;
  min-width: 800px;
  border-collapse: collapse;
  table-layout: fixed;
}

.data-table th,
.data-table td {
  padding: 10px 14px;
  text-align: left;
  border-bottom: 2px solid rgba(200, 180, 160, 0.3);
  vertical-align: middle;
}

.data-table th {
  background: rgba(245, 240, 232, 0.3);
  color: #5C4E3D;
  font-weight: 600;
  font-size: 12px;
  white-space: nowrap;
  position: sticky;
  top: 0;
  z-index: 2;
}

.data-table tr:hover {
  background: rgba(200, 180, 160, 0.05);
}

.data-table tr:last-child td {
  border-bottom: none;
}

.order-no {
  font-family: monospace;
  font-size: 13px;
  color: #5C4E3D;
}

.spec-text {
  font-size: 11px;
  color: #B8A990;
  display: block;
  margin-top: 2px;
}

.text-center {
  text-align: center;
}

.price {
  color: #D45A7A;
  font-weight: 500;
}

.total {
  font-weight: 600;
}

.status-badge {
  display: inline-block;
  padding: 4px 12px;
  border-radius: 20px;
  font-size: 12px;
  font-weight: 500;
  text-align: center;
  min-width: 64px;
}

.status-pending {
  background: #FFE4B5;
  color: #E67E22;
}

.status-approved {
  background: #D4E8FF;
  color: #2E5A7F;
}

.status-completed {
  background: #D5E8D4;
  color: #27AE60;
}

.status-cancelled {
  background: rgba(200, 180, 160, 0.2);
  color: #8B7A66;
}

.actions {
  white-space: nowrap;
}

.action-btn {
  display: inline-block;
  padding: 4px 12px;
  border-radius: 20px;
  font-size: 12px;
  cursor: pointer;
  border: none;
  transition: 0.2s;
  margin-right: 4px;
}

.action-btn:last-child {
  margin-right: 0;
}

.action-btn.detail {
  background: rgba(200, 180, 160, 0.2);
  color: #5C4E3D;
}

.action-btn.detail:hover {
  background: #D45A7A;
  color: white;
}

.action-btn.approve {
  background: #4A7C59;
  color: white;
}

.action-btn.approve:hover {
  background: #3d6649;
}

.action-btn.instock {
  background: #D45A7A;
  color: white;
}

.action-btn.instock:hover {
  background: #B83A5E;
}

.action-btn.cancel {
  background: none;
  border: 1px solid #C23B22;
  color: #C23B22;
}

.action-btn.cancel:hover {
  background: #C23B22;
  color: white;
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

/* ===== 分页 ===== */
.pagination {
  display: flex;
  justify-content: flex-end;
  align-items: center;
  flex-shrink: 0;
  padding-top: 10px;
}

.page-buttons {
  display: flex;
  align-items: center;
  gap: 10px;
}

.page-btn {
  padding: 4px 12px;
  border-radius: 8px;
  background:rgba(200, 180, 160, 0.3);
  cursor: pointer;
  font-size: 17px;
  transition: all 0.3s ease;
  font-family: 'Quicksand', sans-serif;
  color: black;  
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
}

.unit-text {
  margin-left: 8px;
  color: #8B7A66;
  font-size: 14px;
}

.total-amount {
  font-size: 20px;
  font-weight: 600;
  color: #D45A7A;
}

.dialog-footer {
  display: flex;
  justify-content: flex-end;
  gap: 12px;
}

/* ===== 滚动条 ===== */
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

@media (max-width: 768px) {
  .purchase-container {
    padding: 16px;
    height: calc(100vh - 120px);
  }
  .search-input {
    width: 160px;
  }
  .add-btn {
    padding: 8px 14px;
    font-size: 13px;
  }
}
</style>

<!-- ===== 弹窗样式 ===== -->
<style>
.glass-dialog .el-overlay-dialog {
  backdrop-filter: blur(8px);
  -webkit-backdrop-filter: blur(8px);
}

.glass-dialog.el-dialog {
  background: rgba(255, 248, 245, 0.92) !important;
  backdrop-filter: blur(20px);
  -webkit-backdrop-filter: blur(20px);
  border-radius: 28px !important;
  border: 1px solid rgba(200, 180, 160, 0.4);
  box-shadow: 0 20px 40px rgba(0, 0, 0, 0.1);
}

.glass-dialog .el-dialog__header {
  border-bottom: 1px solid rgba(200, 180, 160, 0.3);
  padding: 18px 24px;
}

.glass-dialog .el-dialog__title {
  color: #5a4a3a;
  font-weight: 500;
  font-size: 18px;
}

.glass-dialog .el-dialog__headerbtn .el-dialog__close {
  color: #8b7a66;
}

.glass-dialog .el-dialog__body {
  padding: 24px;
}

.glass-dialog .el-form-item__label {
  color: #6a5a4a;
}

.glass-dialog .el-input__wrapper {
  background: rgba(245, 240, 235, 0.7);
  border-radius: 12px;
  box-shadow: none;
  border: 1px solid rgba(200, 180, 160, 0.3);
}

.glass-dialog .el-input__wrapper:hover {
  border-color: #D45A7A;
}

.glass-dialog .el-select .el-input__wrapper {
  background: rgba(245, 240, 235, 0.7);
}

.glass-dialog .el-textarea__inner {
  background: rgba(245, 240, 235, 0.7);
  border-radius: 12px;
  border: 1px solid rgba(200, 180, 160, 0.3);
}

.glass-dialog .el-textarea__inner:focus {
  border-color: #D45A7A;
}

.glass-dialog .el-input-number .el-input__wrapper {
  background: rgba(245, 240, 235, 0.7);
}

.glass-dialog .el-button--primary {
  background: #D45A7A !important;
  border: none !important;
  border-radius: 40px !important;
  padding: 10px 24px !important;
}

.glass-dialog .el-button--primary:hover {
  background: #B83A5E !important;
}

.glass-dialog .el-button:not(.el-button--primary) {
  background: rgba(220, 200, 180, 0.4) !important;
  border: none !important;
  border-radius: 40px !important;
  padding: 10px 24px !important;
  color: #6a5a4a !important;
}

.glass-dialog .el-button:not(.el-button--primary):hover {
  background: rgba(200, 170, 140, 0.5) !important;
}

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
</style>