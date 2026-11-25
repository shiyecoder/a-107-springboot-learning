<template>
  <div class="profile-page">
    <div class="page-container">
      <div class="profile-card">
        <div class="avatar-section">
          <el-avatar :size="100">{{ userStore.user?.nickname?.charAt(0) }}</el-avatar>
          <h3>{{ userStore.user?.nickname || userStore.user?.username }}</h3>
          <p>{{ userStore.roles?.map(r => r.roleName).join(', ') }}</p>
        </div>
        
        <el-tabs v-model="activeTab">
          <el-tab-pane label="基本信息" name="info">
            <el-form :model="form" label-width="80px" class="info-form">
              <el-form-item label="用户名">
                <el-input v-model="form.username" disabled />
              </el-form-item>
              <el-form-item label="昵称">
                <el-input v-model="form.nickname" />
              </el-form-item>
              <el-form-item label="邮箱">
                <el-input v-model="form.email" />
              </el-form-item>
              <el-form-item label="手机号">
                <el-input v-model="form.phone" />
              </el-form-item>
              <el-form-item label="性别">
                <el-radio-group v-model="form.gender">
                  <el-radio :label="0">保密</el-radio>
                  <el-radio :label="1">男</el-radio>
                  <el-radio :label="2">女</el-radio>
                </el-radio-group>
              </el-form-item>
              <el-form-item>
                <el-button type="primary" @click="saveProfile" :loading="saving">保存修改</el-button>
              </el-form-item>
            </el-form>
          </el-tab-pane>
          
          <el-tab-pane label="修改密码" name="password">
            <el-form :model="pwdForm" :rules="pwdRules" ref="pwdFormRef" label-width="100px" class="info-form">
              <el-form-item label="旧密码" prop="oldPassword">
                <el-input v-model="pwdForm.oldPassword" type="password" show-password />
              </el-form-item>
              <el-form-item label="新密码" prop="newPassword">
                <el-input v-model="pwdForm.newPassword" type="password" show-password />
              </el-form-item>
              <el-form-item label="确认密码" prop="confirmPassword">
                <el-input v-model="pwdForm.confirmPassword" type="password" show-password />
              </el-form-item>
              <el-form-item>
                <el-button type="primary" @click="changePassword" :loading="changingPwd">修改密码</el-button>
              </el-form-item>
            </el-form>
          </el-tab-pane>
        </el-tabs>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { useUserStore } from '@/stores/user'
import { updateProfile, updatePassword } from '@/api/system'
import { ElMessage } from 'element-plus'

const userStore = useUserStore()
const activeTab = ref('info')
const saving = ref(false)
const changingPwd = ref(false)
const pwdFormRef = ref()

const form = reactive({
  username: '',
  nickname: '',
  email: '',
  phone: '',
  gender: 0
})

const pwdForm = reactive({
  oldPassword: '',
  newPassword: '',
  confirmPassword: ''
})

const validateConfirm = (rule, value, callback) => {
  if (value !== pwdForm.newPassword) {
    callback(new Error('两次输入的密码不一致'))
  } else {
    callback()
  }
}

const pwdRules = {
  oldPassword: [{ required: true, message: '请输入旧密码', trigger: 'blur' }],
  newPassword: [
    { required: true, message: '请输入新密码', trigger: 'blur' },
    { min: 6, message: '密码至少6位', trigger: 'blur' }
  ],
  confirmPassword: [
    { required: true, message: '请确认密码', trigger: 'blur' },
    { validator: validateConfirm, trigger: 'blur' }
  ]
}

const initForm = () => {
  const user = userStore.user
  if (user) {
    form.username = user.username
    form.nickname = user.nickname
    form.email = user.email
    form.phone = user.phone
    form.gender = user.gender || 0
  }
}

const saveProfile = async () => {
  saving.value = true
  try {
    await updateProfile(form)
    ElMessage.success('保存成功')
    await userStore.getUserInfo()
  } finally {
    saving.value = false
  }
}

const changePassword = async () => {
  const valid = await pwdFormRef.value.validate().catch(() => false)
  if (!valid) return
  
  changingPwd.value = true
  try {
    await updatePassword(pwdForm)
    ElMessage.success('密码修改成功，请重新登录')
    await userStore.logout()
  } finally {
    changingPwd.value = false
  }
}

onMounted(() => initForm())
</script>

<style lang="scss" scoped>
.profile-page {
  background: var(--bg-color);
  min-height: calc(100vh - 124px);
}

.page-container {
  max-width: 700px;
  margin: 0 auto;
  padding: 24px 20px;
}

.profile-card {
  background: #fff;
  border-radius: 8px;
  padding: 32px;
  
  .avatar-section {
    text-align: center;
    margin-bottom: 32px;
    
    h3 {
      margin-top: 16px;
      font-size: 20px;
      color: #1f2937;
    }
    
    p {
      font-size: 13px;
      color: #6b7280;
      margin-top: 4px;
    }
  }
  
  .info-form {
    max-width: 400px;
    margin: 0 auto;
    padding-top: 20px;
  }
}
</style>








