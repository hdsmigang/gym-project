<script setup lang="ts">
import { onMounted, reactive, ref } from 'vue'
import { ElMessage, type FormInstance } from 'element-plus'
import { getMyProfile, updateMyProfile, changeMyPassword } from '@/api/me'
import type { Member } from '@/types'

const profile = ref<Member | null>(null)
const form = reactive<Partial<Member>>({})
const saving = ref(false)

const pwdForm = reactive({ oldPassword: '', newPassword: '', confirm: '' })
const pwdRef = ref<FormInstance>()
const pwdSaving = ref(false)

async function load() {
  profile.value = await getMyProfile()
  Object.assign(form, profile.value)
}
async function onSave() {
  saving.value = true
  try {
    profile.value = await updateMyProfile(form)
    ElMessage.success('已保存')
  } finally { saving.value = false }
}
async function onChangePwd() {
  if (!pwdRef.value) return
  if (pwdForm.newPassword !== pwdForm.confirm) {
    ElMessage.error('两次密码不一致'); return
  }
  pwdSaving.value = true
  try {
    await changeMyPassword({ oldPassword: pwdForm.oldPassword, newPassword: pwdForm.newPassword })
    ElMessage.success('密码已修改')
    pwdForm.oldPassword = ''; pwdForm.newPassword = ''; pwdForm.confirm = ''
  } finally { pwdSaving.value = false }
}
onMounted(load)
</script>

<template>
  <el-row :gutter="16">
    <el-col :xs="24" :md="14">
      <el-card shadow="never">
        <template #header>个人资料</template>
        <el-form :model="form" label-width="100px">
          <el-form-item label="用户名"><el-input :model-value="profile?.username" disabled /></el-form-item>
          <el-form-item label="姓名"><el-input v-model="form.realName" /></el-form-item>
          <el-form-item label="性别">
            <el-select v-model="form.gender" clearable>
              <el-option label="男" :value="1" />
              <el-option label="女" :value="2" />
            </el-select>
          </el-form-item>
          <el-form-item label="手机"><el-input v-model="form.phone" /></el-form-item>
          <el-form-item label="邮箱"><el-input v-model="form.email" /></el-form-item>
          <el-form-item label="生日">
            <el-date-picker v-model="form.birthday" type="date" value-format="YYYY-MM-DD" />
          </el-form-item>
          <el-form-item label="身高(cm)"><el-input-number v-model="form.heightCm" :min="0" :max="300" /></el-form-item>
          <el-form-item label="体重(kg)"><el-input-number v-model="form.weightKg" :min="0" :max="500" /></el-form-item>
          <el-form-item label="会员等级"><el-input :model-value="profile?.membership" disabled /></el-form-item>
          <el-form-item label="到期日"><el-input :model-value="profile?.expireDate" disabled /></el-form-item>
          <el-form-item><el-button type="primary" :loading="saving" @click="onSave">保存</el-button></el-form-item>
        </el-form>
      </el-card>
    </el-col>

    <el-col :xs="24" :md="10">
      <el-card shadow="never">
        <template #header>修改密码</template>
        <el-form ref="pwdRef" :model="pwdForm" label-width="100px">
          <el-form-item label="原密码"><el-input v-model="pwdForm.oldPassword" type="password" show-password /></el-form-item>
          <el-form-item label="新密码"><el-input v-model="pwdForm.newPassword" type="password" show-password /></el-form-item>
          <el-form-item label="确认新密码"><el-input v-model="pwdForm.confirm" type="password" show-password /></el-form-item>
          <el-form-item><el-button type="warning" :loading="pwdSaving" @click="onChangePwd">提交</el-button></el-form-item>
        </el-form>
      </el-card>
    </el-col>
  </el-row>
</template>
