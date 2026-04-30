<script setup lang="ts">
import { onMounted, reactive, ref } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import {
  adminPageReservations, adminMarkUsed, adminDeleteReservation,
  type ReservationQuery
} from '@/api/reservation'
import type { Reservation } from '@/types'

const loading = ref(false)
const list = ref<Reservation[]>([])
const total = ref(0)
const query = reactive<ReservationQuery>({ page: 1, size: 10 })

async function fetchList() {
  loading.value = true
  try {
    const data = await adminPageReservations(query)
    list.value = data.records
    total.value = data.total
  } finally { loading.value = false }
}
function onSearch() { query.page = 1; fetchList() }

async function onMarkUsed(row: Reservation) {
  await ElMessageBox.confirm('标记为已使用？', '提示', { type: 'warning' })
  await adminMarkUsed(row.id); ElMessage.success('已更新'); fetchList()
}
async function onDelete(row: Reservation) {
  await ElMessageBox.confirm('删除该预约？', '危险', { type: 'error' })
  await adminDeleteReservation(row.id); ElMessage.success('已删除'); fetchList()
}

onMounted(fetchList)
</script>

<template>
  <div>
    <el-card shadow="never">
      <el-form inline>
        <el-form-item label="状态">
          <el-select v-model="query.status" clearable placeholder="全部" style="width:130px;">
            <el-option label="已预约" value="BOOKED" />
            <el-option label="已使用" value="USED" />
            <el-option label="已取消" value="CANCELLED" />
          </el-select>
        </el-form-item>
        <el-form-item label="会员ID"><el-input-number v-model="query.memberId" controls-position="right" /></el-form-item>
        <el-form-item label="日期范围">
          <el-date-picker v-model="query.dateFrom" type="date" value-format="YYYY-MM-DD" placeholder="起" style="width:160px;" />
          <el-date-picker v-model="query.dateTo" type="date" value-format="YYYY-MM-DD" placeholder="止" style="width:160px; margin-left:8px;" />
        </el-form-item>
        <el-form-item><el-button type="primary" @click="onSearch">查询</el-button></el-form-item>
      </el-form>
    </el-card>

    <el-card shadow="never" style="margin-top:12px;">
      <el-table v-loading="loading" :data="list" border stripe>
        <el-table-column prop="id" label="ID" width="80" />
        <el-table-column prop="memberName" label="会员" width="140" />
        <el-table-column prop="reserveDate" label="日期" width="130" />
        <el-table-column prop="timeSlot" label="时段" width="160" />
        <el-table-column label="状态" width="120">
          <template #default="{ row }">
            <el-tag :type="row.status === 'BOOKED' ? 'success' : (row.status === 'USED' ? 'info' : 'warning')">{{ row.status }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="remark" label="备注" min-width="180" />
        <el-table-column prop="createTime" label="创建时间" width="170" />
        <el-table-column label="操作" width="180" fixed="right">
          <template #default="{ row }">
            <el-button size="small" v-if="row.status === 'BOOKED'" @click="onMarkUsed(row)">标记已使用</el-button>
            <el-button size="small" type="danger" @click="onDelete(row)">删除</el-button>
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
