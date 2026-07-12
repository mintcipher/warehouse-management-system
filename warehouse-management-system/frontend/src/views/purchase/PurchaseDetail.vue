<!-- views/purchase/PurchaseDetail.vue -->
<template>
  <div class="detail-container">
    <!-- 返回按钮 -->
    <div class="back-bar">
      <button class="back-btn" @click="goBack">
        <i class="fas fa-arrow-left"></i> 返回列表
      </button>
      <button v-if="purchase.status === 1" class="instock-btn" @click="handleInStock">
        入库
      </button>
    </div>

    <!-- 骨架屏 -->
    <div v-if="loading" class="skeleton">
      <div class="skeleton-card"></div>
      <div class="skeleton-card"></div>
    </div>

    <div v-else>
      <!-- 订单信息卡片 -->
      <div class="detail-card">
        <h3 class="card-title">📋 订单信息</h3>
        <div class="info-grid">
          <div class="info-item">
            <span class="info-label">订单单号</span>
            <span class="info-value">{{ purchase.orderNo }}</span>
          </div>
          <div class="info-item">
            <span class="info-label">订单状态</span>
            <span class="status-badge" :class="purchase.status === 0 ? 'status-pending' : (purchase.status === 2 ? 'status-completed' : 'status-other')">
              {{ purchase.statusDesc || '未知' }}
            </span>
          </div>
          <div class="info-item">
            <span class="info-label">创建时间</span>
            <span class="info-value">{{ purchase.createTime }}</span>
          </div>
          <div class="info-item" v-if="purchase.status === 2">
            <span class="info-label">入库时间</span>
            <span class="info-value">{{ purchase.updateTime }}</span>
          </div>
        </div>
      </div>

      <!-- 物料信息卡片 -->
      <div class="detail-card">
        <h3 class="card-title">📦 物料信息</h3>
        <div class="info-grid">
          <div class="info-item">
            <span class="info-label">物料名称</span>
            <span class="info-value">{{ purchase.materialName }}</span>
          </div>
          <div class="info-item">
            <span class="info-label">规格型号</span>
            <span class="info-value">{{ purchase.materialSpec }}</span>
          </div>
          <div class="info-item">
            <span class="info-label">数量</span>
            <span class="info-value">{{ purchase.quantity }} {{ purchase.unit }}</span>
          </div>
          <div class="info-item">
            <span class="info-label">单价</span>
            <span class="info-value price">¥{{ purchase.price }}</span>
          </div>
          <div class="info-item">
            <span class="info-label">总金额</span>
            <span class="info-value total">¥{{ purchase.totalAmount }}</span>
          </div>
        </div>
      </div>

      <!-- 供应商信息卡片 -->
      <div class="detail-card">
        <h3 class="card-title">🏺 供应商信息</h3>
        <div class="info-grid">
          <div class="info-item">
            <span class="info-label">供应商名称</span>
            <span class="info-value">{{ purchase.supplierName }}</span>
          </div>
          <div class="info-item">
            <span class="info-label">联系人</span>
            <span class="info-value">{{ purchase.supplierContact || '张师傅' }}</span>
          </div>
          <div class="info-item">
            <span class="info-label">联系电话</span>
            <span class="info-value">{{ purchase.supplierPhone || '138****0001' }}</span>
          </div>
        </div>
      </div>

      <!-- 备注 -->
      <div class="detail-card" v-if="purchase.remark">
        <h3 class="card-title">📌 备注</h3>
        <div class="remark-text">{{ purchase.remark }}</div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { useRouter, useRoute } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import request from '@/utils/request'

const router = useRouter()
const route = useRoute()

const loading = ref(true)
const purchase = ref({
  id: null,
  orderNo: '',
  materialId: null,
  materialName: '',
  materialSpec: '',
  unit: '',
  quantity: 0,
  price: 0,
  totalAmount: 0,
  status: 0,
  statusDesc: '',
  createTime: '',
  updateTime: '',
  inStockTime: '',
  supplierId: null,
  supplierName: '',
  supplierContact: '',
  supplierPhone: '',
  remark: ''
})

const fetchDetail = async () => {
  loading.value = true
  try {
    const id = Number(route.params.id)
    const res = await request.get(`/api/purchase/get/${id}`)
    if (res.code === 200 && res.data) {
      purchase.value = res.data
    } else {
      ElMessage.error('加载失败')
    }
  } catch (error) {
    console.error('加载详情失败', error)
    ElMessage.error('加载失败')
  } finally {
    loading.value = false
  }
}

const goBack = () => {
  router.push('/dashboard/purchase')
}

const handleInStock = async () => {
  try {
    await ElMessageBox.confirm(`确认将采购单 ${purchase.value.orderNo} 入库吗？`, '入库确认', {
      confirmButtonText: '确认入库',
      cancelButtonText: '取消',
      type: 'info'
    })
    
    const res = await request.put(`/api/purchase/receive/${purchase.value.id}`)
    if (res.code === 200) {
      ElMessage.success('入库成功')
      // 触发库存更新事件
      window.dispatchEvent(new CustomEvent('stockUpdated'))
      // 刷新详情
      await fetchDetail()
    } else {
      ElMessage.error(res.message || '入库失败')
    }
  } catch (error) {
    if (error !== 'cancel') {
      console.error('入库失败', error)
      ElMessage.error('入库失败')
    }
  }
}

onMounted(() => {
  fetchDetail()
})
</script>

<style scoped>
.detail-container {
  padding: 20px;
  background: #F5F0E8;
  min-height: 100vh;
  width: 100%;
}

.back-bar {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 24px;
}

.back-btn {
  background: #F0EBE0;
  border: none;
  padding: 8px 20px;
  border-radius: 40px;
  cursor: pointer;
  font-size: 14px;
  color: #5C4E3D;
  display: flex;
  align-items: center;
  gap: 8px;
  transition: 0.2s;
}

.back-btn:hover {
  background: #C23B22;
  color: #F5F0E8;
}

.instock-btn {
  background: #C23B22;
  border: none;
  padding: 8px 24px;
  border-radius: 40px;
  cursor: pointer;
  font-size: 14px;
  color: #F5F0E8;
  transition: 0.2s;
}

.instock-btn:hover {
  background: #A52A1A;
  transform: translateY(-2px);
}

.detail-card {
  background: #FFFCF8;
  border-radius: 20px;
  border: 1px solid #E8DFD1;
  padding: 24px;
  margin-bottom: 20px;
}

.card-title {
  font-size: 18px;
  font-weight: 600;
  color: #2D2B26;
  margin-bottom: 20px;
  padding-left: 12px;
  border-left: 3px solid #C23B22;
}

.info-grid {
  display: grid;
  grid-template-columns: repeat(2, 1fr);
  gap: 16px 24px;
}

.info-item {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.info-label {
  font-size: 13px;
  color: #8B7A66;
}

.info-value {
  font-size: 14px;
  color: #2D2B26;
  font-weight: 500;
}

.info-value.price {
  color: #C23B22;
}

.info-value.total {
  color: #C23B22;
  font-size: 16px;
  font-weight: 700;
}

.status-badge {
  display: inline-block;
  padding: 4px 12px;
  border-radius: 20px;
  font-size: 12px;
}

.status-pending {
  background: #FFE4B5;
  color: #E67E22;
}

.status-completed {
  background: #D5E8D4;
  color: #27AE60;
}

.status-other {
  background: #E8DFD1;
  color: #5C4E3D;
}

.record-item {
  background: #FDFBF7;
  padding: 16px;
  border-radius: 12px;
  font-size: 14px;
  color: #5C4E3D;
  display: flex;
  flex-direction: column;
  gap: 8px;
}

.remark-text {
  color: #5C4E3D;
  line-height: 1.6;
}

/* 骨架屏 */
.skeleton {
  display: flex;
  flex-direction: column;
  gap: 20px;
}

.skeleton-card {
  background: linear-gradient(90deg, #F0EBE0 25%, #E8DFD1 50%, #F0EBE0 75%);
  background-size: 200% 100%;
  animation: skeleton-loading 1.5s infinite;
  border-radius: 20px;
  height: 180px;
}

@keyframes skeleton-loading {
  0% { background-position: 200% 0; }
  100% { background-position: -200% 0; }
}

@media (max-width: 600px) {
  .info-grid {
    grid-template-columns: 1fr;
    gap: 12px;
  }
  .detail-card {
    padding: 18px;
  }
}
</style>