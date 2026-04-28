<template>
  <div class="register-page">
    <div class="register-container">
      <div class="register-left">
        <div class="logo" @click="router.push('/')">
          <el-icon :size="40" color="#667eea"><Briefcase /></el-icon>
          <span class="logo-text">求职招聘</span>
        </div>
        <h1 class="welcome-text">创建账号</h1>
        <p class="welcome-desc">注册成为会员，开启您的求职/招聘之旅</p>
        
        <el-form
          ref="registerFormRef"
          :model="registerForm"
          :rules="registerRules"
          class="register-form"
        >
          <el-form-item prop="username">
            <el-input
              v-model="registerForm.username"
              placeholder="请输入用户名"
              prefix-icon="User"
              size="large"
            />
          </el-form-item>
          
          <el-form-item prop="email">
            <el-input
              v-model="registerForm.email"
              placeholder="请输入邮箱"
              prefix-icon="Message"
              size="large"
            />
          </el-form-item>
          
          <el-form-item prop="password">
            <el-input
              v-model="registerForm.password"
              type="password"
              placeholder="请输入密码"
              prefix-icon="Lock"
              size="large"
              show-password
            />
          </el-form-item>
          
          <el-form-item prop="confirmPassword">
            <el-input
              v-model="registerForm.confirmPassword"
              type="password"
              placeholder="请确认密码"
              prefix-icon="Lock"
              size="large"
              show-password
            />
          </el-form-item>
          
          <el-form-item label="选择角色" prop="role">
            <el-radio-group v-model="registerForm.role" class="role-selector">
              <el-radio label="JOB_SEEKER" class="role-radio">
                <span class="role-content">
                  <span class="role-icon job-seeker">
                    <el-icon><User /></el-icon>
                  </span>
                  <span class="role-text">求职者</span>
                </span>
              </el-radio>
              <el-radio label="RECRUITER" class="role-radio">
                <span class="role-content">
                  <span class="role-icon recruiter">
                    <el-icon><OfficeBuilding /></el-icon>
                  </span>
                  <span class="role-text">招聘者</span>
                </span>
              </el-radio>
            </el-radio-group>
          </el-form-item>
          
          <el-divider content-position="left">密保问题（用于找回密码）</el-divider>
          
          <el-form-item label="密保问题" prop="securityQuestion">
            <el-select
              v-model="registerForm.securityQuestion"
              placeholder="请选择密保问题"
              size="large"
              style="width: 100%;"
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
              v-model="registerForm.securityAnswer"
              placeholder="请输入密保答案"
              prefix-icon="Key"
              size="large"
            />
            <div class="form-tip">请记住您的答案，用于找回密码</div>
          </el-form-item>
          
          <el-form-item>
            <el-checkbox v-model="registerForm.agreement">
              我已阅读并同意
              <el-link type="primary">《用户协议》</el-link>
              和
              <el-link type="primary">《隐私政策》</el-link>
            </el-checkbox>
          </el-form-item>
          
          <el-form-item>
            <el-button
              type="primary"
              size="large"
              :loading="loading"
              class="register-btn"
              @click="handleRegister"
            >
              注册
            </el-button>
          </el-form-item>
        </el-form>
        
        <div class="login-link">
          已有账号？
          <el-link type="primary" @click="router.push('/login')">立即登录</el-link>
        </div>
      </div>
      
      <div class="register-right">
        <div class="right-content">
          <el-icon :size="80" color="rgba(255,255,255,0.3)"><UserPlus /></el-icon>
          <h2>加入我们</h2>
          <p>开启您的职业新篇章</p>
          <div class="feature-list">
            <div class="feature">
              <el-icon><Check /></el-icon>
              <span>免费注册使用</span>
            </div>
            <div class="feature">
              <el-icon><Check /></el-icon>
              <span>海量优质职位</span>
            </div>
            <div class="feature">
              <el-icon><Check /></el-icon>
              <span>企业直招机会</span>
            </div>
          </div>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { useUserStore } from '@/stores/user'
import { ElMessage } from 'element-plus'
import api from '@/api'

const router = useRouter()
const userStore = useUserStore()

const registerFormRef = ref(null)
const loading = ref(false)
const securityQuestions = ref([])

const registerForm = reactive({
  username: '',
  email: '',
  password: '',
  confirmPassword: '',
  role: 'JOB_SEEKER',
  securityQuestion: '',
  securityAnswer: '',
  agreement: false
})

const validateConfirmPassword = (rule, value, callback) => {
  if (value !== registerForm.password) {
    callback(new Error('两次输入的密码不一致'))
  } else {
    callback()
  }
}

const validateAgreement = (rule, value, callback) => {
  if (!value) {
    callback(new Error('请阅读并同意用户协议'))
  } else {
    callback()
  }
}

const validateRole = (rule, value, callback) => {
  if (!value) {
    callback(new Error('请选择角色类型'))
  } else {
    callback()
  }
}

const validateSecurityQuestion = (rule, value, callback) => {
  if (!value) {
    callback(new Error('请选择密保问题'))
  } else {
    callback()
  }
}

const validateSecurityAnswer = (rule, value, callback) => {
  if (!value || value.trim() === '') {
    callback(new Error('请输入密保答案'))
  } else {
    callback()
  }
}

const registerRules = {
  username: [
    { required: true, message: '请输入用户名', trigger: 'blur' },
    { min: 3, max: 20, message: '用户名长度为3-20个字符', trigger: 'blur' }
  ],
  email: [
    { required: true, message: '请输入邮箱', trigger: 'blur' },
    { type: 'email', message: '请输入正确的邮箱格式', trigger: 'blur' }
  ],
  password: [
    { required: true, message: '请输入密码', trigger: 'blur' },
    { min: 6, max: 20, message: '密码长度为6-20个字符', trigger: 'blur' }
  ],
  confirmPassword: [
    { required: true, message: '请确认密码', trigger: 'blur' },
    { validator: validateConfirmPassword, trigger: 'blur' }
  ],
  role: [
    { validator: validateRole, trigger: 'change' }
  ],
  securityQuestion: [
    { validator: validateSecurityQuestion, trigger: 'change' }
  ],
  securityAnswer: [
    { validator: validateSecurityAnswer, trigger: 'blur' }
  ],
  agreement: [
    { validator: validateAgreement, trigger: 'change' }
  ]
}

const handleRegister = async () => {
  const valid = await registerFormRef.value.validate().catch(() => false)
  if (!valid) return
  
  loading.value = true
  try {
    console.log('开始注册，用户名:', registerForm.username, '邮箱:', registerForm.email)
    const result = await userStore.register({
      username: registerForm.username,
      password: registerForm.password,
      email: registerForm.email,
      role: registerForm.role,
      securityQuestion: registerForm.securityQuestion,
      securityAnswer: registerForm.securityAnswer
    })
    console.log('注册成功:', result)
    ElMessage.success('注册成功，请登录')
    router.push('/login')
  } catch (error) {
    console.error('注册失败:', error)
    const errorMessage = error.response?.data?.error || 
                        error.response?.data?.message || 
                        error.message || 
                        '注册失败'
    ElMessage.error(errorMessage)
  } finally {
    loading.value = false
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
  fetchSecurityQuestions()
})
</script>

<style lang="scss" scoped>
.register-page {
  min-height: 100vh;
  display: flex;
  align-items: center;
  justify-content: center;
  background: linear-gradient(135deg, #f5f7fa 0%, #c3cfe2 100%);
  padding: 20px;
}

.register-container {
  width: 100%;
  max-width: 1000px;
  background: white;
  border-radius: 20px;
  display: flex;
  overflow: hidden;
  box-shadow: 0 20px 60px rgba(0, 0, 0, 0.15);
}

.register-left {
  flex: 1;
  padding: 50px 60px;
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
  
  .register-form {
    .form-tip {
      font-size: 12px;
      color: #999;
      margin-top: 8px;
    }
    
    .register-btn {
      width: 100%;
      background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
      border: none;
      font-size: 16px;
      font-weight: 600;
      height: 50px;
    }
    
    .role-selector {
      display: flex;
      gap: 20px;
      flex-wrap: wrap;
      
      .role-radio {
        margin-right: 0;
      }
      
      :deep(.el-radio) {
        display: flex;
        align-items: center;
        padding: 16px 24px;
        border: 2px solid #e8e8e8;
        border-radius: 12px;
        transition: all 0.3s;
        min-width: 140px;
        margin: 0;
        
        &:hover {
          border-color: #667eea;
        }
        
        &.is-checked {
          border-color: #667eea;
          background: #f8f9ff;
        }
        
        .el-radio__input {
          display: none;
        }
        
        .el-radio__label {
          padding: 0;
          margin: 0;
        }
      }
      
      .role-content {
        display: flex;
        align-items: center;
        pointer-events: none;
      }
      
      .role-icon {
        width: 40px;
        height: 40px;
        border-radius: 50%;
        display: flex;
        align-items: center;
        justify-content: center;
        margin-right: 12px;
        color: white;
        flex-shrink: 0;
        
        .el-icon {
          font-size: 20px;
        }
        
        &.job-seeker {
          background: linear-gradient(135deg, #667eea, #4facfe);
        }
        
        &.recruiter {
          background: linear-gradient(135deg, #43e97b, #38f9d7);
        }
      }
      
      .role-text {
        font-size: 16px;
        font-weight: 600;
        color: #333;
        white-space: nowrap;
      }
    }
  }
  
  .login-link {
    text-align: center;
    margin-top: 20px;
    color: #666;
  }
}

.register-right {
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
