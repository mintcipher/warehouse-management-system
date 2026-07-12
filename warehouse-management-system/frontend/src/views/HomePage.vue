<template>
  <div class="home-container">
    <!-- 欢迎卡片 -->
    <div class="welcome-card" style="background: rgba(253, 241, 226, 0.75);">
      <h1 class="welcome-title">{{ welcomeTitle }}</h1>
      <p class="welcome-desc">{{ welcomeDesc }}</p>
    </div>

    <!-- 统计卡片网格（根据角色动态显示） -->
    <div class="stats-grid">
      <!-- 1. 总库存量（所有角色可见） -->
      <div class="stat-card" :style="{ background: getCardColor(0) }">
        <div class="stat-number">{{ stats.totalStock }}</div>
        <div class="stat-label">总库存量</div>
      </div>

      <!-- 2. 待审批领用（仅 ADMIN 和 WAREHOUSE_ADMIN） -->
      <div v-if="userRole === 'ADMIN' || userRole === 'WAREHOUSE_ADMIN'" class="stat-card" :style="{ background: getCardColor(1) }">
        <div class="stat-number" :class="{ 'has-pending': stats.pendingIssue > 0 }">{{ stats.pendingIssue }}</div>
        <div class="stat-label">待审批领用</div>
      </div>

      <!-- 3. 今日出库（所有角色可见） -->
      <div class="stat-card" :style="{ background: getCardColor(2) }">
        <div class="stat-number">{{ stats.todayOut }}</div>
        <div class="stat-label">今日出库</div>
      </div>

      <!-- 4. 今日入库（所有角色可见） -->
      <div class="stat-card" :style="{ background: getCardColor(3) }">
        <div class="stat-number">{{ stats.todayIn }}</div>
        <div class="stat-label">今日入库</div>
      </div>

      <!-- 5. 低库存预警（所有角色可见） -->
      <div class="stat-card" :style="{ background: getCardColor(4) }">
        <div class="stat-number" :class="{ 'has-warning': stats.lowStockCount > 0 }">{{ stats.lowStockCount }}</div>
        <div class="stat-label">低库存预警</div>
      </div>

      <!-- 6. 物料种类（仅 ADMIN） -->
      <div v-if="userRole === 'ADMIN'" class="stat-card" :style="{ background: getCardColor(5) }">
        <div class="stat-number">{{ stats.materialCount }}</div>
        <div class="stat-label">物料种类</div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import request from '@/utils/request'

const userRole = localStorage.getItem('role') || 'GUEST'
const username = localStorage.getItem('username') || '访客'

// ===== 欢迎语配置 =====
const welcomeConfig = {
  ADMIN: { title: `你好，管理员 ${username}`, desc: '您拥有所有权限，可以管理系统中的所有功能。' },
  WAREHOUSE_ADMIN: { title: `你好，仓库管理员 ${username}`, desc: '您负责仓库管理工作，可以管理物料。' },
  USER: { title: `你好，${username}`, desc: '您可以查询库存信息。' },
  GUEST: { title: `你好，${username}`, desc: '欢迎使用仓库管理系统。' }
}

const welcome = computed(() => welcomeConfig[userRole] || welcomeConfig.GUEST)
const welcomeTitle = computed(() => welcome.value.title)
const welcomeDesc = computed(() => welcome.value.desc)

// ===== 卡片颜色 =====
const cardColors = [
  'rgba(252, 248, 203, 0.5)',
  'rgba(252, 232, 208, 0.5)',
  'rgba(178, 223, 254, 0.5)',
  'rgba(210, 245, 210, 0.5)',
  'rgba(255, 220, 220, 0.5)',
  'rgba(220, 230, 255, 0.5)'
]

const getCardColor = (index) => {
  return cardColors[index % cardColors.length]
}

// ===== 统计数据 =====
const stats = ref({
  totalStock: 0,      // 总库存量
  pendingIssue: 0,    // 待审批领用
  todayOut: 0,        // 今日出库
  todayIn: 0,         // 今日入库
  lowStockCount: 0,   // 低库存预警（库存 < 10 的物料数）
  materialCount: 0    // 物料种类
})

// ===== 获取统计数据（静默失败） =====
const fetchStats = async () => {
  // 1. 获取物料种类
  try {
    const res = await request.post('/api/material/page', { current: 1, size: 1 })
    if (res.code === 200) {
      stats.value.materialCount = res.data.total || 0
    }
  } catch (e) {
    // 静默失败
  }

  // 2. 获取库存数据（总库存量 + 低库存预警）
  try {
    const res = await request.post('/api/stock/page', { current: 1, size: 1000 })
    if (res.code === 200) {
      const stocks = res.data.records || []
      let totalStock = 0
      let lowCount = 0
      for (const s of stocks) {
        totalStock += s.quantity || 0
        if (s.quantity < 10) lowCount++
      }
      stats.value.totalStock = totalStock
      stats.value.lowStockCount = lowCount
    }
  } catch (e) {
    // 静默失败
  }

  // 3. 获取流水数据（今日出库 + 今日入库）- 使用 /flow/all 接口
  try {
    const res = await request.post('/api/stock/flow/all', { current: 1, size: 1000 })
    if (res.code === 200) {
      const flows = res.data.records || []
      const today = new Date().toISOString().slice(0, 10)
      let outCount = 0
      let inCount = 0
      for (const f of flows) {
        const flowDate = f.createTime?.slice(0, 10)
        if (flowDate === today) {
          if (f.type === 'OUT') outCount += f.quantity || 0
          else if (f.type === 'IN') inCount += f.quantity || 0
        }
      }
      stats.value.todayOut = outCount
      stats.value.todayIn = inCount
    }
  } catch (e) {
    // 静默失败
  }

  // 4. 获取领用记录（待审批数量）
  try {
    const res = await request.post('/api/issue/page', { current: 1, size: 1000 })
    if (res.code === 200) {
      const records = res.data.records || []
      const pending = records.filter(r => r.status === 0)
      stats.value.pendingIssue = pending.length
    }
  } catch (e) {
    // 静默失败
  }
}

onMounted(() => {
  fetchStats()
})
</script>

<style scoped>
/* ===== 主容器 ===== */
.home-container {
  height: calc(100vh - 118px);
  width: 100%;
  padding: 24px 32px;
  border-radius: 20px;
  display: flex;
  flex-direction: column;
  gap: 20px;
  overflow: hidden;
  box-sizing: border-box;
  box-shadow: 
    inset 0 6px 18px rgba(160, 140, 120, 0.4),
    inset 0 -2px 8px rgba(255, 255, 255, 0.6);
  background: rgba(255, 252, 248, 0.7);
}

/* ===== 欢迎卡片 ===== */
.welcome-card {
  backdrop-filter: blur(8px);
  border-radius: 16px;
  padding: 20px 28px;
  flex-shrink: 0;
  box-shadow: 
    inset 0 6px 18px rgba(180, 160, 140, 0.5),
    inset 0 -2px 6px rgba(255, 255, 255, 0.8),
    0 2px 4px rgba(180, 160, 140, 0.08);
  border: 1px solid rgba(200, 180, 160, 0.15);
}

.welcome-title {
  font-size: 22px;
  font-weight: 600;
  color: #2D2B26;
  margin: 0 0 4px 0;
}

.welcome-desc {
  font-size: 15px;
  color: #6B5A4A;
  margin: 0;
}

/* ===== 统计卡片网格 ===== */
.stats-grid {
  display: grid;
  grid-template-columns: repeat(6, 1fr);
  gap: 16px;
  flex: 1;
  align-content: start;
}

/* 根据实际卡片数量自动调整 */
.stats-grid:has(.stat-card:nth-child(4):last-child) {
  grid-template-columns: repeat(4, 1fr);
}
.stats-grid:has(.stat-card:nth-child(5):last-child) {
  grid-template-columns: repeat(5, 1fr);
}
.stats-grid:has(.stat-card:nth-child(6):last-child) {
  grid-template-columns: repeat(6, 1fr);
}

/* ===== 统计卡片 ===== */
.stat-card {
  backdrop-filter: blur(8px);
  border-radius: 16px;
  padding: 20px 16px;
  text-align: center;
  border: 1px solid rgba(200, 180, 160, 0.15);
  box-shadow: 
    inset 0 4px 8px rgba(180, 160, 140, 0.5),
    inset 0 -2px 6px rgba(255, 255, 255, 0.5),
    0 2px 4px rgba(180, 160, 140, 0.06);
  transition: all 0.3s ease;
}

.stat-card:hover {
  box-shadow: 
    inset 0 6px 12px rgba(180, 160, 140, 0.3),
    inset 0 -1px 4px rgba(255, 255, 255, 0.35),
    0 1px 2px rgba(180, 160, 140, 0.04);
  transform: translateY(2px);
}

.stat-number {
  font-size: 28px;
  font-weight: 700;
  color: #2D2B26;
  line-height: 1.2;
  margin-bottom: 4px;
}

.stat-number.has-pending {
  color: #D45A7A;
  animation: pulse-pending 2s ease-in-out infinite;
}

.stat-number.has-warning {
  color: #E67E22;
  animation: pulse-warning 2s ease-in-out infinite;
}

@keyframes pulse-pending {
  0%, 100% { opacity: 1; }
  50% { opacity: 0.6; }
}

@keyframes pulse-warning {
  0%, 100% { opacity: 1; }
  50% { opacity: 0.6; }
}

.stat-label {
  font-size: 13px;
  color: #6B5A4A;
  font-weight: 500;
  letter-spacing: 0.3px;
}

/* ===== 响应式 ===== */
@media (max-width: 1200px) {
  .stats-grid {
    grid-template-columns: repeat(3, 1fr) !important;
  }
}

@media (max-width: 900px) {
  .home-container {
    padding: 16px 20px;
    height: calc(100vh - 120px);
  }
  .stats-grid {
    grid-template-columns: repeat(3, 1fr) !important;
    gap: 10px;
  }
  .stat-number {
    font-size: 22px;
  }
  .welcome-card {
    padding: 16px 20px;
  }
  .welcome-title {
    font-size: 19px;
  }
}

@media (max-width: 650px) {
  .home-container {
    padding: 12px 16px;
  }
  .stats-grid {
    grid-template-columns: repeat(2, 1fr) !important;
    gap: 8px;
  }
  .stat-card {
    padding: 14px 10px;
  }
  .stat-number {
    font-size: 20px;
  }
  .stat-label {
    font-size: 11px;
  }
  .welcome-card {
    padding: 12px 16px;
  }
  .welcome-title {
    font-size: 17px;
  }
  .welcome-desc {
    font-size: 13px;
  }
}

@media (max-width: 400px) {
  .stats-grid {
    grid-template-columns: repeat(2, 1fr) !important;
    gap: 6px;
  }
  .stat-card {
    padding: 10px 6px;
    border-radius: 12px;
  }
  .stat-number {
    font-size: 18px;
  }
  .stat-label {
    font-size: 10px;
  }
}
</style>