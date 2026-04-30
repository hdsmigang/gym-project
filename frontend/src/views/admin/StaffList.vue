<script setup lang="ts">
import { onMounted, reactive, ref } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import {
  pageStaff, createStaff, updateStaff, changeStaffStatus, resetStaffPassword, deleteStaff,
  type StaffQuery
} from '@/api/staff'
import type { Staff } from '@/types'

const loading = ref(false)
const list = ref<Staff[]>([])
const total = ref(0)
const query = reactive<StaffQuery>({ page: 1, size: 10, keyword: '' })

const dialogVisible = ref(false)
const editingId = ref<number | null>(null)
const form = reactive({ username: '', password: '', realName: '', role: 'STAFF' as 'ADMIN' | 'STAFF', phone: '' })

async function fetchList() {
  loading.value = true
  try {
    const data = await pageStaff(query)
    list.value = data.records
    total.value = data.total
  } finally { loading.value = false }
}
function onSearch() { query.page = 1; fetchList() }

function openCreate() {
  editingId.value = null
  Object.assign(form, { username: '', password: '', realName: '', role: 'STAFF', phone: '' })
  dialogVisible.value = true
}
function openEdit(row: Staff) {
  editingId.value = row.id
  Object.assign(form, { username: row.username, password: '', realName: row.realName ?? '', role: row.role, phone: row.phone ?? '' })
  dialogVisible.value = true
}
async function onSubmit() {
  if (editingId.value) {
    await updateStaff(editingId.value, { realName: form.realName, role: form.role, phone: form.phone })
  } else {
    await createStaff({ ...form })
  }
  ElMessage.success('已保存')
  dialogVisible.value = false
  fetchList()
}
async function onToggle(row: Staff) {
  const next = row.status === 1 ? 0 : 1
  await ElMessageBox.confirm(`确定${next === 0 ? '禁用' : '启用'}该员工？`, '提示', { type: 'warning' })
  await changeStaffStatus(row.id, next)
  ElMessage.success('已更新'); fetchList()
}
async function onReset(row: Staff) {
  await ElMessageBox.confirm(`重置 ${row.username} 的密码？`, '提示', { type: 'warning' })
  const r = await resetStaffPassword(row.id)
  ElMessageBox.alert(`新密码：${r.newPassword}`, '重置成功')
}
async function onDelete(row: Staff) {
  await ElMessageBox.confirm(`删除 ${row.username}？`, '危险', { type: 'error' })
  await deleteStaff(row.id); ElMessage.success('已删除'); fetchList()
}

onMounted(fetchList)
</script>

<template>
  <div>
    <el-card shadow="never">
      <el-form inline>
        <el-form-item label="关键字">
          <el-input v-model="query.keyword" clearable placeholder="用户名/姓名/手机" @keyup.enter="onSearch" />
        </el-form-item>
        <el-form-item label="角色">
          <el-select v-model="query.role" clearable placeholder="全部" style="width:120px;">
            <el-option label="管理员" value="ADMIN" />
            <el-option label="员工" value="STAFF" />
          </el-select>
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="onSearch">查询</el-button>
          <el-button type="success" @click="openCreate">新建员工</el-button>
        </el-form-item>
      </el-form>
    </el-card>

    <el-card shadow="never" style="margin-top:12px;">
      <el-table v-loading="loading" :data="list" border stripe>
        <el-table-column prop="id" label="ID" width="70" />
        <el-table-column prop="username" label="用户名" width="140" />
        <el-table-column prop="realName" label="姓名" width="120" />
        <el-table-column label="角色" width="100">
          <template #default="{ row }">
            <el-tag :type="row.role === 'ADMIN' ? 'danger' : 'primary'">{{ row.role }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="phone" label="手机" width="130" />
        <el-table-column label="状态" width="90">
          <template #default="{ row }">
            <el-tag :type="row.status === 1 ? 'success' : 'info'">{{ row.status === 1 ? '启用' : '禁用' }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="createTime" label="创建时间" width="170" />
        <el-table-column label="操作" width="280" fixed="right">
          <template #default="{ row }">
            <el-button size="small" @click="openEdit(row)">编辑</el-button>
            <el-button size="small" :type="row.status === 1 ? 'warning' : 'success'" @click="onToggle(row)">
              {{ row.status === 1 ? '禁用' : '启用' }}
            </el-button>
            <el-button size="small" @click="onReset(row)">重置密码</el-button>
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

    <el-dialog v-model="dialogVisible" :title="editingId ? '编辑员工' : '新建员工'" width="520px">
      <el-form :model="form" label-width="80px">
        <el-form-item label="用户名"><el-input v-model="form.username" :disabled="!!editingId" /></el-form-item>
        <el-form-item label="密码" v-if="!editingId"><el-input v-model="form.password" type="password" show-password /></el-form-item>
        <el-form-item label="姓名"><el-input v-model="form.realName" /></el-form-item>
        <el-form-item label="角色">
          <el-radio-group v-model="form.role">
            <el-radio value="STAFF">STAFF</el-radio>
            <el-radio value="ADMIN">ADMIN</el-radio>
          </el-radio-group>
        </el-form-item>
        <el-form-item label="手机"><el-input v-model="form.phone" /></el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" @click="onSubmit">保存</el-button>
      </template>
    </el-dialog>
  </div>
</template>
