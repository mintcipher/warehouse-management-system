<template>
  <div class="stock-container">
    <!-- 标题行 - 只保留搜索框 -->
    <div class="header">
      <div style="display:flex;width:100%;">
        <input 
          type="text" 
          class="search-input" 
          placeholder="搜索物料/库存..." 
          v-model="searchKeyword" 
          @input="handleSearch"
        >
      </div>
    </div>

    <!-- 表格 -->
    <div class="table-wrapper" v-loading="loading">
      <div class="table-scroll">
        <table class="data-table" v-if="displayList.length > 0">
          <thead>
            <tr>
              <th style="width:40%">物料名称</th>
              <th style="width:20%">当前库存</th>
              <th style="width:25%">状态</th>
              <th style="width:15%">操作</th>
            </tr>
          </thead>
          <tbody>
            <tr v-for="item in displayList" :key="item.id" :class="{ 'warning-row': item.quantity < 10 }">
              <td>
                <span class="material-name">{{ getMaterialName(item.materialId) }}</span>
              </td>
              <td class="stock-num">{{ item.quantity }}</td>
              <td>
                <span class="stock-status" :class="item.quantity < 10 ? 'status-warning' : 'status-normal'">
                  {{ item.quantity < 10 ? ' 低库存' : '正常' }}
                </span>
              </td>
              <td>
                <button class="action-btn" @click="openFlowDialog(item)">查看流水</button>
              </td>
            </tr>
          </tbody>
        </table>
        <div v-else-if="!loading" class="empty-state">
          <div class="empty-icon">📭</div>
          <div>暂无库存数据</div>
        </div>
      </div>
    </div>

    <!-- 分页 - 只保留翻页按钮 -->
    <div class="pagination" v-if="total > 0">
      <div class="page-buttons">
        <button class="page-btn" :disabled="currentPage === 1" @click="currentPage--; fetchStockList()">‹</button>
        <span class="page-info">{{ currentPage }} / {{ totalPages }}</span>
        <button class="page-btn" :disabled="currentPage === totalPages" @click="currentPage++; fetchStockList()">›</button>
      </div>
    </div>

    <!-- 流水弹窗 -->
    <el-dialog 
      v-model="flowDialogVisible" 
      :title="`${getMaterialName(currentMaterial?.materialId)} - 库存流水`" 
      width="700px"
      class="glass-dialog"
      :append-to-body="true"
    >
      <div class="flow-table-wrapper" v-loading="flowLoading">
        <table class="flow-table" v-if="flowList.length > 0">
          <thead>
            <tr>
              <th>时间</th>
              <th>类型</th>
              <th>数量</th>
              <th>操作人</th>
            </tr>
          </thead>
          <tbody>
            <tr v-for="record in flowList" :key="record.id">
              <td>{{ record.time }}</td>
              <td>
                <span class="flow-type" :class="record.type === '入库' ? 'type-in' : 'type-out'">
                  {{ record.type }}
                </span>
              </td>
              <td :class="record.type === '入库' ? 'flow-in' : 'flow-out'">
                {{ record.type === '入库' ? '+' : '-' }}{{ record.quantity }}
              </td>
              <td>{{ record.operator }}</td>
            </tr>
          </tbody>
        </table>
        <div v-else class="empty-flow">暂无流水记录</div>
      </div>
      <template #footer>
        <div class="dialog-footer">
          <el-button class="glass-btn" @click="flowDialogVisible = false">关闭</el-button>
        </div>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import { ElMessage } from 'element-plus'
import request from '@/utils/request'

const loading = ref(false)
const stockList = ref([])
const total = ref(0)
const currentPage = ref(1)
const pageSize = ref(5)
const searchKeyword = ref('')
const materialMap = ref({})

const flowDialogVisible = ref(false)
const flowLoading = ref(false)
const flowList = ref([])
const currentMaterial = ref(null)

const totalPages = computed(() => Math.ceil(total.value / pageSize.value))

const displayList = computed(() => {
  const start = (currentPage.value - 1) * pageSize.value
  const end = start + pageSize.value
  return stockList.value.slice(start, end)
})

const fetchMaterialMap = async () => {
  try {
    const res = await request.post('/api/material/page', {
      current: 1,
      size: 1000
    })
    if (res.code === 200) {
      const map = {}
      res.data.records.forEach(m => {
        map[m.id] = m
      })
      materialMap.value = map
    }
  } catch (error) {
    console.error('获取物料信息失败', error)
  }
}

const fetchStockList = async () => {
  loading.value = true
  try {
    const res = await request.post('/api/stock/page', {
      current: 1,
      size: 1000
    })
    if (res.code === 200) {
      let records = res.data.records || []
      
      if (searchKeyword.value) {
        const keyword = searchKeyword.value.toLowerCase()
        records = records.filter(item => {
          const materialName = getMaterialName(item.materialId).toLowerCase()
          return materialName.includes(keyword)
        })
      }
      
      stockList.value = records
      total.value = records.length
    }
  } catch (error) {
    ElMessage.error('加载失败')
  } finally {
    loading.value = false
  }
}

// 实时搜索
const handleSearch = () => {
  currentPage.value = 1
  fetchStockList()
}

const refreshMaterialMap = async () => {
  await fetchMaterialMap()
}

const getMaterialName = (materialId) => {
  const material = materialMap.value[materialId]
  return material ? material.name : `物料ID:${materialId}`
}

const fetchFlowRecords = async (materialId) => {
  flowLoading.value = true
  try {
    const res = await request.post('/api/stock/flow/page', {
      current: 1,
      size: 100
    }, {
      params: { materialId }
    })
    if (res.code === 200) {
      flowList.value = (res.data.records || []).map(record => ({
        id: record.id,
        time: record.createTime,
        type: record.type === 'IN' ? '入库' : '出库',
        quantity: record.quantity,
        operator: record.operatorName || '系统'
      }))
    } else {
      ElMessage.error('加载流水失败')
    }
  } catch (error) {
    console.error('加载流水失败', error)
    ElMessage.error('加载流水失败')
  } finally {
    flowLoading.value = false
  }
}

const openFlowDialog = (stock) => {
  currentMaterial.value = stock
  flowDialogVisible.value = true
  fetchFlowRecords(stock.materialId)
}

defineExpose({
  refreshMaterialMap,
  fetchStockList
})

onMounted(async () => {
  await fetchMaterialMap()
  await fetchStockList()
  
  const handleStockUpdate = async () => {
    await fetchMaterialMap()
    await fetchStockList()
  }
  
  window.addEventListener('stockUpdated', handleStockUpdate)
  
  return () => {
    window.removeEventListener('stockUpdated', handleStockUpdate)
  }
})
</script>

<style scoped>
/* ===== 父容器 ===== */
.stock-container {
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

/* ===== 标题行 - 只保留搜索框 ===== */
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
  max-width: 400px;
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
  border-collapse: collapse;
}

.data-table th,
.data-table td {
  padding: 10px 14px;
  text-align: left;
  border-bottom: 2px solid rgba(200, 180, 160, 0.3);
}

.data-table th {
  background: rgba(245, 240, 232, 0.3);
  color: #5C4E3D;
  font-weight: 600;
  font-size: 12px;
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

.data-table tr.warning-row {
  background: rgba(212, 90, 122, 0.05);
}

.data-table tr.warning-row:hover {
  background: rgba(212, 90, 122, 0.1);
}

.material-name {
  font-weight: 500;
  color: #2D2B26;
  font-size: 14px;
}

.stock-num {
  font-weight: 600;
  font-size: 16px;
  color: #2D2B26;
}

.warning-row .stock-num {
  color: #D45A7A;
}

.stock-status {
  display: inline-block;
  padding: 3px 14px;
  border-radius: 20px;
  font-size: 12px;
  font-weight: 500;
}

.status-normal {
  background: rgba(39, 174, 96, 0.15);
  color: #27AE60;
}

.status-warning {
  background: rgba(230, 126, 34, 0.15);
  color: #E67E22;
}

.action-btn {
  padding: 4px 16px;
  border: 1px solid rgba(200, 180, 160, 0.3);
  border-radius: 40px;
  font-size: 12px;
  font-weight: 500;
  cursor: pointer;
  background: transparent;
  color: #5C4E3D;
  font-family: 'Quicksand', sans-serif;
  transition: all 0.3s ease;
}

.action-btn:hover {
  background: #D45A7A;
  color: white;
  border-color: #D45A7A;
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

/* ===== 分页 - 简化版 ===== */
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

.dialog-footer {
  display: flex;
  justify-content: flex-end;
}

/* ===== 流水弹窗 ===== */
.flow-table-wrapper {
  max-height: 350px;
  overflow-y: auto;
}

.flow-table {
  width: 100%;
  border-collapse: collapse;
}

.flow-table th,
.flow-table td {
  padding: 8px 14px;
  text-align: left;
  border-bottom: 1px solid rgba(200, 180, 160, 0.15);
}

.flow-table th {
  background: rgba(245, 240, 232, 0.3);
  color: #5C4E3D;
  font-weight: 600;
  font-size: 12px;
}

.flow-type {
  display: inline-block;
  padding: 2px 12px;
  border-radius: 20px;
  font-size: 12px;
  font-weight: 500;
}

.type-in {
  background: rgba(39, 174, 96, 0.15);
  color: #27AE60;
}

.type-out {
  background: rgba(230, 126, 34, 0.15);
  color: #E67E22;
}

.flow-in {
  color: #27AE60;
  font-weight: 600;
}

.flow-out {
  color: #E67E22;
  font-weight: 600;
}

.empty-flow {
  text-align: center;
  padding: 30px;
  color: #B8A990;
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
  .stock-container {
    padding: 16px;
    height: calc(100vh - 120px);
  }
  .search-input {
    max-width: 100%;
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
</style>