<script setup lang="ts">
import { onMounted, reactive, ref } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { browseCourses, type CourseQuery } from '@/api/course'
import { enroll } from '@/api/order'
import type { Course } from '@/types'

const loading = ref(false)
const list = ref<Course[]>([])
const total = ref(0)
const query = reactive<CourseQuery>({ page: 1, size: 9, name: '' })

async function fetchList() {
  loading.value = true
  try {
    const data = await browseCourses(query)
    list.value = data.records
    total.value = data.total
  } finally { loading.value = false }
}

async function onEnroll(c: Course) {
  await ElMessageBox.confirm(`报名 [${c.name}] 课程？金额 ¥${c.price}`, '确认', { type: 'warning' })
  const order = await enroll(c.id)
  ElMessage.success(`报名成功，订单号 ${order.orderNo}`)
  fetchList()
}

onMounted(fetchList)
</script>

<template>
  <div>
    <el-card shadow="never" style="margin-bottom:12px;">
      <el-form inline>
        <el-form-item label="课程名">
          <el-input v-model="query.name" clearable placeholder="搜索..." @keyup.enter="() => { query.page = 1; fetchList() }" />
        </el-form-item>
        <el-form-item><el-button type="primary" @click="() => { query.page = 1; fetchList() }">搜索</el-button></el-form-item>
      </el-form>
    </el-card>

    <el-row v-loading="loading" :gutter="16">
      <el-col v-for="c in list" :key="c.id" :xs="24" :sm="12" :md="8" style="margin-bottom:16px;">
        <el-card shadow="hover">
          <template #header>
            <div style="display:flex; justify-content:space-between; align-items:center;">
              <span style="font-weight:600;">{{ c.name }}</span>
              <el-tag>¥ {{ c.price }}</el-tag>
            </div>
          </template>
          <p><el-icon><Avatar /></el-icon> 教练: {{ c.coachName || '待定' }}</p>
          <p><el-icon><Location /></el-icon> 场地: {{ c.location || '-' }}</p>
          <p><el-icon><Clock /></el-icon> {{ c.startTime }} ~ {{ c.endTime }}</p>
          <p>
            <el-progress :percentage="Math.round(c.enrolled / c.capacity * 100)" :stroke-width="10" />
            <span style="font-size:12px; color:#909399;">{{ c.enrolled }}/{{ c.capacity }} 人</span>
          </p>
          <p v-if="c.description" style="color:#606266; font-size:13px;">{{ c.description }}</p>
          <el-button
            type="primary"
            style="width:100%; margin-top:8px;"
            :disabled="c.enrolled >= c.capacity"
            @click="onEnroll(c)"
          >
            {{ c.enrolled >= c.capacity ? '已满' : '立即报名' }}
          </el-button>
        </el-card>
      </el-col>
      <el-col v-if="!loading && list.length === 0" :span="24">
        <el-empty description="暂无开放课程" />
      </el-col>
    </el-row>

    <el-pagination
      v-if="total > 0"
      style="margin-top:12px; justify-content:center;"
      background v-model:current-page="query.page" v-model:page-size="query.size" :total="total"
      layout="prev, pager, next, jumper"
      @current-change="fetchList"
    />
  </div>
</template>
