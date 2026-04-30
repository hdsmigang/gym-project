<script setup lang="ts">
import { onMounted, reactive, ref } from 'vue'
import { ElMessage, ElMessageBox, type FormInstance, type FormRules } from 'element-plus'
import {
  pageMembers,
  createMember,
  updateMember,
  changeMemberStatus,
  resetMemberPassword,
  deleteMember,
  type MemberQuery
} from '@/api/member'
import type { Member } from '@/types'

const loading = ref(false)
const list = ref<Member[]>([])
const total = ref(0)

const query = reactive<MemberQuery>({ page: 1, size: 10, keyword: '', status: undefined })

async function fetchList() {
  loading.value = true
  try {
    const data = await pageMembers(query)
    list.value = data.records
    total.value = data.total
  } finally {
    loading.value = false
  }
}

function onSearch() {
  query.page = 1
  fetchList()
}
function onReset() {
  query.keyword = ''
  query.status = undefined
  query.page = 1
  fetchList()
}

// ============ 编辑弹窗 ============
const dialogVisible = ref(false)
const editingId = ref<number | null>(null)
const formRef = ref<FormInstance>()
const form = reactive({
  username: '', password: '', realName: '', gender: undefined as number | undefined,
  phone: '', email: '', birthday: '', heightCm: undefined as number | undefined,
  weightKg: undefined as number | undefined, membership: '', expireDate: ''
})

const rules: FormRules = {
  username: [{ required: true, min: 3, max: 32, message: '用户名 3-32 位', trigger: 'blur' }],
  password: [{ required: true, min: 6, max: 32, message: '密码 6-32 位', trigger: 'blur' }],
  phone: [{ pattern: /^$|^1[3-9]\d{9}$/, message: '手机号格式不正确', trigger: 'blur' }]
}

function resetForm() {
  Object.assign(form, {
    username: '', password: '', realName: '', gender: undefined,
    phone: '', email: '', birthday: '', heightCm: undefined,
    weightKg: undefined, membership: '', expireDate: ''
  })
}

function openCreate() {
  editingId.value = null
  resetForm()
  dialogVisible.value = true
}

function openEdit(row: Member) {
  editingId.value = row.id
  resetForm()
  Object.assign(form, {
    realName: row.realName ?? '',
    gender: row.gender,
    phone: row.phone ?? '',
    email: row.email ?? '',
    birthday: row.birthday ?? '',
    heightCm: row.heightCm,
    weightKg: row.weightKg,
    membership: row.membership ?? '',
    expireDate: row.expireDate ?? ''
  })
  dialogVisible.value = true
}

async function onSubmit() {
  if (!formRef.value) return
  const isEdit = editingId.value != null
  // 编辑时不校验账号密码
  await formRef.value.validate((valid, fields) => {
    if (!valid && !isEdit) throw fields
  }).catch(() => { /* allow edit to continue */ })

  if (isEdit) {
    await updateMember(editingId.value!, {
      realName: form.realName, gender: form.gender, phone: form.phone, email: form.email,
      birthday: form.birthday || undefined, heightCm: form.heightCm, weightKg: form.weightKg,
      membership: form.membership, expireDate: form.expireDate || undefined
    })
    ElMessage.success('已更新')
  } else {
    await createMember({ ...form, expireDate: form.expireDate || undefined, birthday: form.birthday || undefined })
    ElMessage.success('已创建')
  }
  dialogVisible.value = false
  fetchList()
}

async function onToggleStatus(row: Member) {
  const next = row.status === 1 ? 0 : 1
  await ElMessageBox.confirm(`确定${next === 0 ? '禁用' : '启用'}该会员？`, '提示', { type: 'warning' })
  await changeMemberStatus(row.id, next)
  ElMessage.success('已更新')
  fetchList()
}

async function onResetPwd(row: Member) {
  await ElMessageBox.confirm(`重置 ${row.username} 的密码？`, '提示', { type: 'warning' })
  const r = await resetMemberPassword(row.id)
  ElMessageBox.alert(`新密码：${r.newPassword}`, '重置成功', { confirmButtonText: '已记下' })
}

async function onDelete(row: Member) {
  await ElMessageBox.confirm(`删除会员 ${row.username}？`, '危险操作', { type: 'error' })
  await deleteMember(row.id)
  ElMessage.success('已删除')
  fetchList()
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
        <el-form-item label="状态">
          <el-select v-model="query.status" clearable placeholder="全部" style="width:120px;">
            <el-option label="启用" :value="1" />
            <el-option label="禁用" :value="0" />
          </el-select>
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="onSearch">查询</el-button>
          <el-button @click="onReset">重置</el-button>
          <el-button type="success" @click="openCreate">新建会员</el-button>
        </el-form-item>
      </el-form>
    </el-card>

    <el-card shadow="never" style="margin-top:12px;">
      <el-table v-loading="loading" :data="list" border stripe>
        <el-table-column prop="id" label="ID" width="70" />
        <el-table-column prop="username" label="用户名" width="140" />
        <el-table-column prop="realName" label="姓名" width="120" />
        <el-table-column label="性别" width="70">
          <template #default="{ row }">
            <span v-if="row.gender === 1">男</span>
            <span v-else-if="row.gender === 2">女</span>
            <span v-else>-</span>
          </template>
        </el-table-column>
        <el-table-column prop="phone" label="手机" width="130" />
        <el-table-column prop="membership" label="等级" width="100" />
        <el-table-column prop="expireDate" label="到期" width="120" />
        <el-table-column label="状态" width="90">
          <template #default="{ row }">
            <el-tag :type="row.status === 1 ? 'success' : 'info'">{{ row.status === 1 ? '启用' : '禁用' }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="createTime" label="创建时间" width="170" />
        <el-table-column label="操作" width="280" fixed="right">
          <template #default="{ row }">
            <el-button size="small" @click="openEdit(row)">编辑</el-button>
            <el-button size="small" :type="row.status === 1 ? 'warning' : 'success'" @click="onToggleStatus(row)">
              {{ row.status === 1 ? '禁用' : '启用' }}
            </el-button>
            <el-button size="small" @click="onResetPwd(row)">重置密码</el-button>
            <el-button size="small" type="danger" @click="onDelete(row)">删除</el-button>
          </template>
        </el-table-column>
      </el-table>

      <el-pagination
        style="margin-top:12px; justify-content:flex-end;"
        background
        v-model:current-page="query.page"
        v-model:page-size="query.size"
        :total="total"
        :page-sizes="[10, 20, 50]"
        layout="total, sizes, prev, pager, next, jumper"
        @current-change="fetchList"
        @size-change="fetchList"
      />
    </el-card>

    <el-dialog v-model="dialogVisible" :title="editingId ? '编辑会员' : '新建会员'" width="640px" destroy-on-close>
      <el-form ref="formRef" :model="form" :rules="rules" label-width="90px">
        <el-row :gutter="12">
          <el-col :span="12">
            <el-form-item label="用户名" prop="username">
              <el-input v-model="form.username" :disabled="editingId !== null" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="密码" prop="password" v-if="editingId === null">
              <el-input v-model="form.password" type="password" show-password />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="姓名"><el-input v-model="form.realName" /></el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="性别">
              <el-select v-model="form.gender" clearable placeholder="-">
                <el-option label="男" :value="1" />
                <el-option label="女" :value="2" />
              </el-select>
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="手机" prop="phone"><el-input v-model="form.phone" /></el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="邮箱"><el-input v-model="form.email" /></el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="生日">
              <el-date-picker v-model="form.birthday" type="date" value-format="YYYY-MM-DD" style="width:100%;" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="会员等级"><el-input v-model="form.membership" /></el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="身高(cm)"><el-input-number v-model="form.heightCm" :min="0" :max="300" /></el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="体重(kg)"><el-input-number v-model="form.weightKg" :min="0" :max="500" /></el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="到期日">
              <el-date-picker v-model="form.expireDate" type="date" value-format="YYYY-MM-DD" style="width:100%;" />
            </el-form-item>
          </el-col>
        </el-row>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" @click="onSubmit">保存</el-button>
      </template>
    </el-dialog>
  </div>
</template>
