<template>
  <!-- ========================================
       仪表盘页面
       ======================================== -->
  <div class="dashboard">
    <el-row :gutter="20">
      <el-col :span="6" v-for="item in statsList" :key="item.title">
        <el-card class="stat-card" shadow="hover">
          <div class="stat-content">
            <div class="stat-icon" :style="{ backgroundColor: item.color }">
              <el-icon><component :is="item.icon" /></el-icon>
            </div>
            <div class="stat-info">
              <div class="stat-value">{{ item.value }}</div>
              <div class="stat-title">{{ item.title }}</div>
            </div>
          </div>
        </el-card>
      </el-col>
    </el-row>
  </div>
</template>

<script setup>
/**
 * ========================================
 * 仪表盘页面
 * ========================================
 * 
 * 功能概述：
 * 展示商城的核心数据统计。
 */
import { ref, onMounted } from 'vue'

// 统计数据
const statsList = ref([
  { title: '今日订单', value: '0', icon: 'List', color: '#409EFF' },
  { title: '今日销售额', value: '¥0', icon: 'Money', color: '#67C23A' },
  { title: '商品总数', value: '10', icon: 'Goods', color: '#E6A23C' },
  { title: '用户总数', value: '1', icon: 'User', color: '#F56C6C' }
])

onMounted(() => {
  // 加载统计数据
})
</script>

<style lang="scss" scoped>
.dashboard {
  .stat-card {
    .stat-content {
      display: flex;
      align-items: center;
    }
    
    .stat-icon {
      width: 60px;
      height: 60px;
      border-radius: 8px;
      display: flex;
      align-items: center;
      justify-content: center;
      
      .el-icon {
        font-size: 28px;
        color: #fff;
      }
    }
    
    .stat-info {
      margin-left: 16px;
    }
    
    .stat-value {
      font-size: 24px;
      font-weight: bold;
      color: #333;
    }
    
    .stat-title {
      font-size: 14px;
      color: #999;
      margin-top: 4px;
    }
  }
}
</style>
