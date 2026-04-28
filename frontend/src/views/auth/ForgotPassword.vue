<template>
  <div class="forgot-password-page">
    <div class="forgot-password-container">
      <div class="forgot-password-left">
        <div class="logo" @click="router.push('/')">
          <el-icon :size="40" color="#667eea"><Briefcase /></el-icon>
          <span class="logo-text">求职招聘</span>
        </div>
        <h1 class="welcome-text">找回密码</h1>
        <p class="welcome-desc">请按以下步骤完成密码找回</p>
        
        <el-steps :active="step - 1" finish-status="success" class="steps">
          <el-step title="输入用户名" />
          <el-step title="验证密保" />
          <el-step title="重置密码" />
        </el-steps>
        
        <div class="form-wrapper">
          <div v-if="step === 1" class="step-content">
            <el-form
              ref="usernameFormRef"
              :model="usernameForm"
              :rules="usernameRules"
              class="forgot-password-form"
            >
              <el-form-item prop="username">
                <el-input
                  v-model="usernameForm.username"
                  placeholder="请输入用户名"
                  prefix-icon="User"
                  size="large"
                />
              </el-form-item>
              
              <el-form-item>
                <el-button
                  type="primary"
                  size="large"
                  :loading="loading"
                  class="submit-btn"
                  @click="handleCheckUsername"
                >
                  下一步
                </el-button>
              </el-form-item>
            </el-form>
          </div>
          
          <div v-if="step === 2" class="step-content">
            <el-form
              ref="answerFormRef"
              :model="answerForm"
              :rules="answerRules"
              class="forgot-password-form"
            >
              <div class="security-question">
                <el-icon :size="40" color="#667eea"><QuestionFilled /></el-icon>
                <p class="question-text">{{ securityQuestion }}</p>
              </div>
              
              <el-form-item prop="answer">
                <el-input
                  v-model="answerForm.answer"
                  placeholder="请输入您的答案"
                  prefix-icon="Key"
                  size="large"
                  show-password
                />
              </el-form-item>
              
              <el-form-item>
                <el-button
                  type="primary"
                  size="large"
                  :loading="loading"
                  class="submit-btn"
                  @click="handleVerifyAnswer"
                >
                  验证
                </el-button>
                <el-button size="large" class="back-btn" @click="goBack">
                  返回
                </el-button>
              </el-form-item>
            </el-form>
          </div>
          
          <div v-if="step === 3" class="step-content">
            <el-form
              ref="passwordFormRef"
              :model="passwordForm"
              :rules="passwordRules"
              class="forgot-password-form"
            >
              <el-form-item prop="newPassword">
                <el-input
                  v-model="passwordForm.newPassword"
                  type="password"
                  placeholder="请输入新密码"
                  prefix-icon="Lock"
                  size="large"
                  show-password
                />
              </el-form-item>
              
              <el-form-item prop="confirmPassword">
                <el-input
                  v-model="passwordForm.confirmPassword"
                  type="password"
                  placeholder="请确认新密码"
                  prefix-icon="Lock"
                  size="large"
                  show-password
                />
              </el-form-item>
              
              <el-form-item>
                <el-button
                  type="primary"
                  size="large"
                  :loading="loading"
                  class="submit-btn"
                  @click="handleResetPassword"
                >
                  重置密码
                </el-button>
              </el-form-item>
            </el-form>
          </div>
        </div>
        
        <div class="login-link">
          想起密码了？
          <el-link type="primary" @click="router.push('/login')">立即登录</el-link>
        </div>
      </div>
      
      <div class="forgot-password-right">
        <div class="right-content">
          <el-icon :size="80" color="rgba(255,255,255,0.3)"><Key /></el-icon>
          <h2>安全便捷</h2>
          <p>安全找回您的密码</p>
          <div class="feature-list">
            <div class="feature">
              <el-icon><Check /></el-icon>
              <span>三步快速找回</span>
            </div>
            <div class="feature">
              <el-icon><Check /></el-icon>
              <span>密保验证保护</span>
            </div>
            <div class="feature">
              <el-icon><Check /></el-icon>
              <span>安全加密存储</span>
            </div>
          </div>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, reactive } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import api from '@/api'

const router = useRouter()

const usernameFormRef = ref(null)
const answerFormRef = ref(null)
const passwordFormRef = ref(null)
const loading = ref(false)
const step = ref(1)
const securityQuestion = ref('')

const usernameForm = reactive({
  username: ''
})

const answerForm = reactive({
  answer: ''
})

const passwordForm = reactive({
  newPassword: '',
  confirmPassword: ''
})

const validateConfirmPassword = (rule, value, callback) => {
  if (value !== passwordForm.newPassword) {
    callback(new Error('两次输入的密码不一致'))
  } else {
    callback()
  }
}

const usernameRules = {
  username: [{ required: true, message: '请输入用户名', trigger: 'blur' }]
}

const answerRules = {
  answer: [{ required: true, message: '请输入密保答案', trigger: 'blur' }]
}

const passwordRules = {
  newPassword: [
    { required: true, message: '请输入新密码', trigger: 'blur' },
    { min: 6, max: 20, message: '密码长度为6-20个字符', trigger: 'blur' }
  ],
  confirmPassword: [
    { required: true, message: '请确认新密码', trigger: 'blur' },
    { validator: validateConfirmPassword, trigger: 'blur' }
  ]
}

const handleCheckUsername = async () => {
  const valid = await usernameFormRef.value.validate().catch(() => false)
  if (!valid) return
  
  loading.value = true
  try {
    const response = await api.post('/password-reset/check-username', {
      username: usernameForm.username
    })
    securityQuestion.value = response.data.securityQuestion
    step.value = 2
  } catch (error) {
    ElMessage.error(error.response?.data?.error || '用户名不存在或未设置密保')
  } finally {
    loading.value = false
  }
}

const handleVerifyAnswer = async () => {
  const valid = await answerFormRef.value.validate().catch(() => false)
  if (!valid) return
  
  loading.value = true
  try {
    await api.post('/password-reset/verify-answer', {
      username: usernameForm.username,
      answer: answerForm.answer
    })
    step.value = 3
  } catch (error) {
    ElMessage.error(error.response?.data?.error || '密保答案错误')
  } finally {
    loading.value = false
  }
}

const handleResetPassword = async () => {
  const valid = await passwordFormRef.value.validate().catch(() => false)
  if (!valid) return
  
  loading.value = true
  try {
    await api.post('/password-reset/reset', {
      username: usernameForm.username,
      answer: answerForm.answer,
      newPassword: passwordForm.newPassword
    })
    ElMessage.success('密码重置成功，请登录')
    router.push('/login')
  } catch (error) {
    ElMessage.error(error.response?.data?.error || '密码重置失败')
  } finally {
    loading.value = false
  }
}

const goBack = () => {
  step.value = 1
  answerForm.answer = ''
}
</script>

<style lang="scss" scoped>
.forgot-password-page {
  min-height: 100vh;
  display: flex;
  align-items: center;
  justify-content: center;
  background: linear-gradient(135deg, #f5f7fa 0%, #c3cfe2 100%);
  padding: 20px;
}

.forgot-password-container {
  width: 100%;
  max-width: 1000px;
  background: white;
  border-radius: 20px;
  display: flex;
  overflow: hidden;
  box-shadow: 0 20px 60px rgba(0, 0, 0, 0.15);
}

.forgot-password-left {
  flex: 1;
  padding: 40px 60px;
  min-width: 400px;
  
  .logo {
    display: flex;
    align-items: center;
    gap: 10px;
    margin-bottom: 30px;
    cursor: pointer;
    
    .logo-text {
      font-size: 24px;
      font-weight: 700;
      background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
      -webkit-background-clip: text;
      -webkit-text-fill-color: transparent;
    }
  }
  
  .welcome-text {
    font-size: 28px;
    font-weight: 600;
    color: #1a1a2e;
    margin-bottom: 10px;
  }
  
  .welcome-desc {
    color: #999;
    margin-bottom: 30px;
  }
  
  .steps {
    margin-bottom: 30px;
  }
  
  .form-wrapper {
    .step-content {
      min-height: 200px;
    }
  }
  
  .forgot-password-form {
    .submit-btn {
      width: 100%;
      background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
      border: none;
      font-size: 16px;
      font-weight: 600;
      height: 50px;
    }
    
    .back-btn {
      width: 100%;
      margin-top: 15px;
    }
  }
  
  .security-question {
    text-align: center;
    padding: 20px;
    background: #f8f9ff;
    border-radius: 12px;
    margin-bottom: 20px;
    
    .question-text {
      margin-top: 12px;
      font-size: 16px;
      color: #333;
      font-weight: 500;
    }
  }
  
  .login-link {
    text-align: center;
    margin-top: 20px;
    color: #666;
  }
}

.forgot-password-right {
  width: 400px;
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  display: flex;
  align-items: center;
  justify-content: center;
  position: relative;
  overflow: hidden;
  
  &::before {
    content: '';
    position: absolute;
    width: 300px;
    height: 300px;
    background: rgba(255, 255, 255, 0.1);
    border-radius: 50%;
    top: -100px;
    right: -100px;
  }
  
  &::after {
    content: '';
    position: absolute;
    width: 200px;
    height: 200px;
    background: rgba(255, 255, 255, 0.1);
    border-radius: 50%;
    bottom: -50px;
    left: -50px;
  }
  
  .right-content {
    text-align: center;
    color: white;
    z-index: 1;
    position: relative;
    padding: 40px;
    
    h2 {
      font-size: 28px;
      margin-top: 20px;
      margin-bottom: 10px;
    }
    
    p {
      opacity: 0.9;
      margin-bottom: 40px;
    }
    
    .feature-list {
      text-align: left;
      
      .feature {
        display: flex;
        align-items: center;
        gap: 12px;
        margin-bottom: 16px;
        font-size: 15px;
        
        .el-icon {
          width: 24px;
          height: 24px;
          background: rgba(255, 255, 255, 0.2);
          border-radius: 50%;
          display: flex;
          align-items: center;
          justify-content: center;
          padding: 4px;
        }
      }
    }
  }
}
</style>
