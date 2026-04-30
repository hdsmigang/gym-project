<script setup lang="ts">
import { onMounted, reactive, ref } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import {
  adminPageCourses, adminCreateCourse, adminUpdateCourse,
  adminChangeCourseStatus, adminDeleteCourse, type CourseQuery
} from '@/api/course'
import type { Course } from '@/types'

const loading = ref(false)
const list = ref<Course[]>([])
const total = ref(0)
const query = reactive<CourseQuery>({ page: 1, size: 10, name: '' })

const dialogVisible = ref(false)
const editingId = ref<number | null>(null)
const form = reactive<Partial<Course>>({
  name: '', coachId: undefined, description: '', capacity: 20,
  startTime: '', endTime: '', location: '', price: 0
})

async function fetchList() {
  loading.value = true
  try {
    const data = await adminPageCourses(query)
    list.value = data.records
    total.value = data.total
  } finally { loading.value = false }
}
function onSearch() { query.page = 1; fetchList() }

function openCreate() {
  editingId.value = null
  Object.assign(form, { name: '', coachId: undefined, description: '', capacity: 20, startTime: '', endTime: '', location: '', price: 0 })
  dialogVisible.value = true
}
function openEdit(row: Course) {
  editingId.value = row.id
  Object.assign(form, { ...row })
  dialogVisible.value = true
}
async function onSubmit() {
  if (editingId.value) await adminUpdateCourse(editingId.value, form)
  else await adminCreateCourse(form)
  ElMessage.success('已保存')
  dialogVisible.value = false
  fetchList()
}
async function onChangeStatus(row: Course, status: Course['status']) {
  await ElMessageBox.confirm(`将 [${row.name}] 状态改为 ${status}？`, '提示', { type: 'warning' })
  await adminChangeCourseStatus(row.id, status)
  ElMessage.success('已更新'); fetchList()
}
async function onDelete(row: Course) {
  await ElMessageBox.confirm(`删除课程 ${row.name}？`, '危险', { type: 'error' })
  await adminDeleteCourse(row.id); ElMessage.success('已删除'); fetchList()
}

onMounted(fetchList)
</script>

<template>
  <div>
    <el-card shadow="never">
      <el-form inline>
        <el-form-item label="名称">
          <el-input v-model="query.name" clearable @keyup.enter="onSearch" />
        </el-form-item>
        <el-form-item label="状态">
          <el-select v-model="query.status" clearable placeholder="全部" style="width:120px;">
            <el-option label="开放" value="OPEN" />
            <el-option label="关闭" value="CLOSED" />
            <el-option label="已结束" value="FINISHED" />
          </el-select>
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="onSearch">查询</el-button>
          <el-button type="success" @click="openCreate">新建课程</el-button>
        </el-form-item>
      </el-form>
    </el-card>

    <el-card shadow="never" style="margin-top:12px;">
      <el-table v-loading="loading" :data="list" border stripe>
        <el-table-column prop="id" label="ID" width="70" />
        <el-table-column prop="name" label="名称" min-width="160" />
        <el-table-column prop="coachName" label="教练" width="120" />
        <el-table-column prop="location" label="场地" width="120" />
        <el-table-column label="时间" width="320">
          <template #default="{ row }">{{ row.startTime }} ~ {{ row.endTime }}</template>
        </el-table-column>
        <el-table-column label="人数" width="100">
          <template #default="{ row }">{{ row.enrolled }}/{{ row.capacity }}</template>
        </el-table-column>
        <el-table-column prop="price" label="价格" width="90" />
        <el-table-column label="状态" width="100">
          <template #default="{ row }">
            <el-tag :type="row.status === 'OPEN' ? 'success' : (row.status === 'CLOSED' ? 'info' : '')">{{ row.status }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column label="操作" width="320" fixed="right">
          <template #default="{ row }">
            <el-button size="small" @click="openEdit(row)">编辑</el-button>
            <el-button size="small" v-if="row.status !== 'OPEN'" @click="onChangeStatus(row, 'OPEN')">开放</el-button>
            <el-button size="small" v-if="row.status === 'OPEN'" @click="onChangeStatus(row, 'CLOSED')">关闭</el-button>
            <el-button size="small" v-if="row.status !== 'FINISHED'" @click="onChangeStatus(row, 'FINISHED')">结束</el-button>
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

    <el-dialog v-model="dialogVisible" :title="editingId ? '编辑课程' : '新建课程'" width="640px">
      <el-form :model="form" label-width="90px">
        <el-form-item label="名称"><el-input v-model="form.name" /></el-form-item>
        <el-form-item label="教练ID"><el-input-number v-model="form.coachId" :min="1" /></el-form-item>
        <el-form-item label="容量"><el-input-number v-model="form.capacity" :min="1" /></el-form-item>
        <el-form-item label="开始时间">
          <el-date-picker v-model="form.startTime" type="datetime" value-format="YYYY-MM-DDTHH:mm:ss" style="width:100%;" />
        </el-form-item>
        <el-form-item label="结束时间">
          <el-date-picker v-model="form.endTime" type="datetime" value-format="YYYY-MM-DDTHH:mm:ss" style="width:100%;" />
        </el-form-item>
        <el-form-item label="场地"><el-input v-model="form.location" /></el-form-item>
        <el-form-item label="价格"><el-input-number v-model="form.price" :min="0" :precision="2" /></el-form-item>
        <el-form-item label="描述"><el-input v-model="form.description" type="textarea" :rows="3" /></el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" @click="onSubmit">保存</el-button>
      </template>
    </el-dialog>
  </div>
</template>
