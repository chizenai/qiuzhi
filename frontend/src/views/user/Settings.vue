<template>
  <div class="settings-page page-container">
    <div class="page-header">
      <el-breadcrumb separator="/">
        <el-breadcrumb-item :to="{ path: '/' }">首页</el-breadcrumb-item>
        <el-breadcrumb-item :to="{ path: '/profile' }">个人中心</el-breadcrumb-item>
        <el-breadcrumb-item>个人设置</el-breadcrumb-item>
      </el-breadcrumb>
      <h2 class="page-title">个人设置</h2>
    </div>
    
    <el-card class="info-card">
      <template #header>
        <div class="card-header">
          <span><el-icon color="#667eea"><Setting /></el-icon> 基本信息</span>
        </div>
      </template>
      
      <el-form
        ref="settingsFormRef"
        :model="settingsForm"
        :rules="settingsRules"
        label-width="100px"
      >
        <el-form-item label="用户名">
          <el-input :value="userStore.userInfo?.username" disabled />
        </el-form-item>
        
        <el-form-item label="邮箱">
          <el-input :value="userStore.userInfo?.email" disabled />
        </el-form-item>
        
        <el-form-item label="手机号" prop="phone">
          <el-input
            v-model="settingsForm.phone"
            placeholder="请输入手机号"
            style="width: 300px;"
          />
        </el-form-item>
        
        <el-form-item>
          <el-button type="primary" :loading="loading" @click="saveSettings">
            保存修改
          </el-button>
        </el-form-item>
      </el-form>
    </el-card>
    
    <el-card class="info-card" style="margin-top: 24px;">
      <template #header>
        <div class="card-header">
          <span><el-icon color="#667eea"><QuestionFilled /></el-icon> 密保问题</span>
        </div>
      </template>
      
      <el-form
        ref="securityFormRef"
        :model="securityForm"
        :rules="securityRules"
        label-width="100px"
      >
        <el-form-item label="密保问题" prop="securityQuestion">
          <el-select
            v-model="securityForm.securityQuestion"
            placeholder="请选择密保问题"
            style="width: 300px;"
          >
            <el-option
              v-for="q in securityQuestions"
              :key="q.id"
              :label="q.questionText"
              :value="q.questionText"
            />
          </el-select>
        </el-form-item>
        
        <el-form-item label="密保答案" prop="securityAnswer">
          <el-input
            v-model="securityForm.securityAnswer"
            placeholder="请输入密保答案"
            style="width: 300px;"
          />
          <div class="form-tip">请记住您的答案，用于找回密码</div>
        </el-form-item>
        
        <el-form-item>
          <el-button type="primary" :loading="securityLoading" @click="saveSecurityQuestion">
            保存密保问题
          </el-button>
        </el-form-item>
      </el-form>
    </el-card>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { useUserStore } from '@/stores/user'
import { ElMessage } from 'element-plus'
import api from '@/api'

const userStore = useUserStore()

const settingsFormRef = ref(null)
const securityFormRef = ref(null)
const loading = ref(false)
const securityLoading = ref(false)
const securityQuestions = ref([])

const settingsForm = reactive({
  phone: ''
})

const securityForm = reactive({
  securityQuestion: '',
  securityAnswer: ''
})

const settingsRules = {
  phone: [
    { pattern: /^1[3-9]\d{9}$/, message: '请输入正确的手机号', trigger: 'blur' }
  ]
}

const securityRules = {
  securityQuestion: [
    { required: true, message: '请选择密保问题', trigger: 'change' }
  ],
  securityAnswer: [
    { required: true, message: '请输入密保答案', trigger: 'blur' }
  ]
}

const saveSettings = async () => {
  const valid = await settingsFormRef.value.validate().catch(() => false)
  if (!valid) return
  
  loading.value = true
  try {
    await api.put('/user/profile', {
      phone: settingsForm.phone
    })
    await userStore.fetchCurrentUser()
    ElMessage.success('保存成功')
  } catch (error) {
    ElMessage.error('保存失败')
  } finally {
    loading.value = false
  }
}

const saveSecurityQuestion = async () => {
  const valid = await securityFormRef.value.validate().catch(() => false)
  if (!valid) return
  
  securityLoading.value = true
  try {
    await api.put('/user/security-question', {
      securityQuestion: securityForm.securityQuestion,
      securityAnswer: securityForm.securityAnswer
    })
    await userStore.fetchCurrentUser()
    ElMessage.success('密保问题保存成功')
  } catch (error) {
    ElMessage.error('保存失败')
  } finally {
    securityLoading.value = false
  }
}

const fetchSecurityQuestions = async () => {
  try {
    const response = await api.get('/password-reset/questions')
    securityQuestions.value = response.data
  } catch (error) {
    securityQuestions.value = [
      { id: 1, questionText: '您的出生地是哪里？' },
      { id: 2, questionText: '您母亲的 maiden name 是？' },
      { id: 3, questionText: '您最喜欢的颜色是？' },
      { id: 4, questionText: '您小学的名字是？' },
      { id: 5, questionText: '您的第一个宠物名字是？' }
    ]
  }
}

onMounted(() => {
  settingsForm.phone = userStore.userInfo?.phone || ''
  fetchSecurityQuestions()
})
</script>

<style lang="scss" scoped>
.settings-page {
  padding: 24px;
  max-width: 800px;
  margin: 0 auto;
  
  .page-header {
    margin-bottom: 24px;
    
    .page-title {
      margin-top: 16px;
      font-size: 24px;
      font-weight: 600;
      color: #1a1a2e;
    }
  }
  
  .info-card {
    .card-header {
      display: flex;
      align-items: center;
      gap: 8px;
      font-weight: 600;
    }
    
    .form-tip {
      font-size: 12px;
      color: #999;
      margin-top: 8px;
    }
  }
}
</style>
