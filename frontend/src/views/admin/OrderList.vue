<script setup lang="ts">
import { onMounted, reactive, ref } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { adminPageOrders, adminRefundOrder, type OrderQuery } from '@/api/order'
import type { CourseOrder } from '@/types'

const loading = ref(false)
const list = ref<CourseOrder[]>([])
const total = ref(0)
const query = reactive<OrderQuery>({ page: 1, size: 10 })

async function fetchList() {
  loading.value = true
  try {
    const data = await adminPageOrders(query)
    list.value = data.records
    total.value = data.total
  } finally { loading.value = false }
}
function onSearch() { query.page = 1; fetchList() }

async function onRefund(row: CourseOrder) {
  await ElMessageBox.confirm(`对订单 ${row.orderNo} 退款？`, '提示', { type: 'warning' })
  await adminRefundOrder(row.id)
  ElMessage.success('已退款'); fetchList()
}

onMounted(fetchList)
</script>

<template>
  <div>
    <el-card shadow="never">
      <el-form inline>
        <el-form-item label="订单号"><el-input v-model="query.orderNo" clearable @keyup.enter="onSearch" /></el-form-item>
        <el-form-item label="状态">
          <el-select v-model="query.status" clearable placeholder="全部" style="width:130px;">
            <el-option label="已支付" value="PAID" />
            <el-option label="已取消" value="CANCELLED" />
            <el-option label="已退款" value="REFUNDED" />
          </el-select>
        </el-form-item>
        <el-form-item label="会员ID"><el-input-number v-model="query.memberId" :min="1" controls-position="right" /></el-form-item>
        <el-form-item label="课程ID"><el-input-number v-model="query.courseId" :min="1" controls-position="right" /></el-form-item>
        <el-form-item><el-button type="primary" @click="onSearch">查询</el-button></el-form-item>
      </el-form>
    </el-card>

    <el-card shadow="never" style="margin-top:12px;">
      <el-table v-loading="loading" :data="list" border stripe>
        <el-table-column prop="orderNo" label="订单号" width="180" />
        <el-table-column prop="memberName" label="会员" width="120" />
        <el-table-column prop="courseName" label="课程" min-width="160" />
        <el-table-column prop="courseStartTime" label="开课时间" width="170" />
        <el-table-column prop="amount" label="金额" width="90" />
        <el-table-column label="状态" width="100">
          <template #default="{ row }">
            <el-tag :type="row.status === 'PAID' ? 'success' : (row.status === 'REFUNDED' ? 'warning' : 'info')">{{ row.status }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="payTime" label="支付时间" width="170" />
        <el-table-column prop="createTime" label="下单时间" width="170" />
        <el-table-column label="操作" width="120" fixed="right">
          <template #default="{ row }">
            <el-button size="small" type="warning" v-if="row.status === 'PAID'" @click="onRefund(row)">退款</el-button>
          </template>
        </el-table-column>
      </el-table>
      <el-pagination
        style="margin-top:12px; justify-content:flex-end;"
        background v-model:current-page="query.page" v-model:page-size="query.size" :total="total"
        :page-sizes="[10, 20, 50]" layout="total, sizes, prev, pager, next, jumper"
        @current-change="fetchList" @size-change="fetchList"
      />
    </el-card>
  </div>
</template>
