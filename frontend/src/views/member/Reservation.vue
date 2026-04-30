<script setup lang="ts">
import { computed, onMounted, ref } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { getAvailability, book, myReservations, cancelMyReservation } from '@/api/reservation'
import type { Availability, Reservation } from '@/types'

function formatDate(d: Date) {
  const y = d.getFullYear()
  const m = String(d.getMonth() + 1).padStart(2, '0')
  const day = String(d.getDate()).padStart(2, '0')
  return `${y}-${m}-${day}`
}

const date = ref(formatDate(new Date()))
const remark = ref('')
const availability = ref<Availability | null>(null)
const myList = ref<Reservation[]>([])
const loading = ref(false)
const submitting = ref(false)

const minDate = computed(() => formatDate(new Date()))
const maxDate = computed(() => {
  const d = new Date()
  d.setDate(d.getDate() + 6)
  return formatDate(d)
})

async function refresh() {
  loading.value = true
  try {
    const [av, page] = await Promise.all([
      getAvailability(date.value),
      myReservations({ page: 1, size: 20 })
    ])
    availability.value = av
    myList.value = page.records
  } finally { loading.value = false }
}

async function onBook(slot: string) {
  await ElMessageBox.confirm(`预约 ${date.value} ${slot}？`, '确认', { type: 'warning' })
  submitting.value = true
  try {
    await book({ reserveDate: date.value, timeSlot: slot, remark: remark.value })
    ElMessage.success('预约成功')
    remark.value = ''
    refresh()
  } finally { submitting.value = false }
}

async function onCancel(row: Reservation) {
  await ElMessageBox.confirm('取消该预约？', '提示', { type: 'warning' })
  await cancelMyReservation(row.id)
  ElMessage.success('已取消'); refresh()
}

onMounted(refresh)
</script>

<template>
  <el-row :gutter="16">
    <el-col :xs="24" :md="14">
      <el-card shadow="never">
        <template #header>选择时段</template>
        <el-form inline>
          <el-form-item label="日期">
            <el-date-picker
              v-model="date" type="date" value-format="YYYY-MM-DD"
              :disabled-date="(d: Date) => formatDate(d) < minDate || formatDate(d) > maxDate"
              @change="refresh"
            />
          </el-form-item>
          <el-form-item label="备注">
            <el-input v-model="remark" placeholder="可选" style="width:200px;" />
          </el-form-item>
        </el-form>

        <div v-loading="loading" class="slots">
          <el-button
            v-for="s in availability?.slots"
            :key="s.slot"
            :type="s.remaining > 0 ? 'primary' : 'info'"
            :disabled="s.remaining === 0 || submitting"
            class="slot-btn"
            @click="onBook(s.slot)"
          >
            <div>{{ s.slot }}</div>
            <div class="cap">余 {{ s.remaining }}/{{ availability?.maxPerSlot }}</div>
          </el-button>
        </div>
      </el-card>
    </el-col>

    <el-col :xs="24" :md="10">
      <el-card shadow="never">
        <template #header>我的预约</template>
        <el-table :data="myList" border stripe>
          <el-table-column prop="reserveDate" label="日期" width="110" />
          <el-table-column prop="timeSlot" label="时段" width="130" />
          <el-table-column label="状态" width="100">
            <template #default="{ row }">
              <el-tag :type="row.status === 'BOOKED' ? 'success' : (row.status === 'USED' ? 'info' : 'warning')">{{ row.status }}</el-tag>
            </template>
          </el-table-column>
          <el-table-column label="操作" width="80">
            <template #default="{ row }">
              <el-button size="small" type="danger" v-if="row.status === 'BOOKED'" @click="onCancel(row)">取消</el-button>
            </template>
          </el-table-column>
        </el-table>
      </el-card>
    </el-col>
  </el-row>
</template>

<style scoped>
.slots { display: flex; flex-wrap: wrap; gap: 12px; margin-top: 8px; }
.slot-btn {
  width: 130px; height: 70px;
  display: flex; flex-direction: column; align-items: center; justify-content: center;
}
.cap { font-size: 12px; opacity: .85; margin-top: 4px; }
</style>
