<template>
  <!-- ========================================
       订单管理页面
       ======================================== -->
  <div class="order-list">
    <div class="page-card">
      <!-- 搜索栏 -->
      <div class="search-bar">
        <el-input v-model="searchForm.orderNo" placeholder="订单号" clearable style="width: 200px" />
        <el-select v-model="searchForm.status" placeholder="订单状态" clearable style="width: 120px">
          <el-option label="待支付" :value="0" />
          <el-option label="待发货" :value="1" />
          <el-option label="待收货" :value="2" />
          <el-option label="已完成" :value="3" />
          <el-option label="已取消" :value="4" />
        </el-select>
        <el-button type="primary" @click="handleSearch">搜索</el-button>
      </div>

      <!-- 订单表格 -->
      <el-table :data="tableData" v-loading="loading" stripe>
        <el-table-column prop="orderNo" label="订单号" width="180" />
        <el-table-column prop="receiver" label="收货人" width="100" />
        <el-table-column prop="receiverPhone" label="电话" width="120" />
        <el-table-column prop="payAmount" label="金额" width="100">
          <template #default="{ row }">¥{{ row.payAmount }}</template>
        </el-table-column>
        <el-table-column prop="status" label="状态" width="100">
          <template #default="{ row }">
            <el-tag :type="getStatusType(row.status)">{{ getStatusText(row.status) }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="createTime" label="创建时间" width="180" />
        <el-table-column label="操作" width="150" fixed="right">
          <template #default="{ row }">
            <el-button type="primary" link @click="handleDetail(row)">详情</el-button>
            <el-button v-if="row.status === 1" type="success" link @click="handleShip(row)">发货</el-button>
          </template>
        </el-table-column>
      </el-table>

      <!-- 分页 -->
      <div class="pagination-wrap">
        <el-pagination v-model:current-page="pageNum" v-model:page-size="pageSize" :total="total" :page-sizes="[10, 20, 50]" layout="total, sizes, prev, pager, next" @size-change="loadData" @current-change="loadData" />
      </div>
    </div>
  </div>
</template>

<script setup>
/**
 * ========================================
 * 订单管理页面
 * ========================================
 */
import { ref, reactive, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { getOrderList, shipOrder } from '@/api/order'

const loading = ref(false)
const tableData = ref([])
const pageNum = ref(1)
const pageSize = ref(10)
const total = ref(0)

const searchForm = reactive({
  orderNo: '',
  status: null
})

// 获取状态类型
const getStatusType = (status) => {
  const map = { 0: 'danger', 1: 'primary', 2: 'primary', 3: 'success', 4: 'info' }
  return map[status] || 'info'
}

// 获取状态文本
const getStatusText = (status) => {
  const map = { 0: '待支付', 1: '待发货', 2: '待收货', 3: '已完成', 4: '已取消' }
  return map[status] || '未知'
}

// 加载订单列表
const loadData = async () => {
  loading.value = true
  try {
    const res = await getOrderList({ ...searchForm, pageNum: pageNum.value, pageSize: pageSize.value })
    tableData.value = res.data.records || []
    total.value = res.data.total || 0
  } catch (error) {
    console.error(error)
  } finally {
    loading.value = false
  }
}

// 搜索
const handleSearch = () => {
  pageNum.value = 1
  loadData()
}

// 查看详情
const handleDetail = (row) => {
  ElMessage.info('订单详情功能待实现')
}

// 发货
const handleShip = async (row) => {
  await ElMessageBox.confirm('确定发货吗？', '提示', { type: 'warning' })
  await shipOrder(row.id)
  ElMessage.success('发货成功')
  loadData()
}

onMounted(() => {
  loadData()
})
</script>
