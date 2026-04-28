<template>
  <div class="login-page">
    <div class="login-container">
      <div class="login-left">
        <div class="logo" @click="router.push('/')">
          <el-icon :size="40" color="#667eea"><Briefcase /></el-icon>
          <span class="logo-text">求职招聘</span>
        </div>
        <h1 class="welcome-text">欢迎回来</h1>
        <p class="welcome-desc">登录您的账号，继续您的求职/招聘之旅</p>
        
        <el-form
          ref="loginFormRef"
          :model="loginForm"
          :rules="loginRules"
          class="login-form"
        >
          <el-form-item prop="username">
            <el-input
              v-model="loginForm.username"
              placeholder="请输入用户名"
              prefix-icon="User"
              size="large"
            />
          </el-form-item>
          
          <el-form-item prop="password">
            <el-input
              v-model="loginForm.password"
              type="password"
              placeholder="请输入密码"
              prefix-icon="Lock"
              size="large"
              show-password
              @keyup.enter="handleLogin"
            />
          </el-form-item>
          
          <el-form-item>
            <div class="form-options">
              <el-checkbox v-model="loginForm.remember">记住我</el-checkbox>
              <el-link type="primary" @click="router.push('/forgot-password')">忘记密码？</el-link>
            </div>
          </el-form-item>
          
          <el-form-item>
            <el-button
              type="primary"
              size="large"
              :loading="loading"
              class="login-btn"
              @click="handleLogin"
            >
              登录
            </el-button>
          </el-form-item>
        </el-form>
        
        <div class="register-link">
          还没有账号？
          <el-link type="primary" @click="router.push('/register')">立即注册</el-link>
        </div>
      </div>
      
      <div class="login-right">
        <div class="right-content">
          <el-icon :size="80" color="rgba(255,255,255,0.3)"><OfficeBuilding /></el-icon>
          <h2>开启职业新篇章</h2>
          <p>海量优质职位，精准匹配</p>
          <div class="feature-list">
            <div class="feature">
              <el-icon><Check /></el-icon>
              <span>智能职位推荐</span>
            </div>
            <div class="feature">
              <el-icon><Check /></el-icon>
              <span>实时消息沟通</span>
            </div>
            <div class="feature">
              <el-icon><Check /></el-icon>
              <span>在线笔试功能</span>
            </div>
          </div>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, reactive } from 'vue'
import { useRouter, useRoute } from 'vue-router'
import { useUserStore } from '@/stores/user'
import { ElMessage } from 'element-plus'

const router = useRouter()
const route = useRoute()
const userStore = useUserStore()

const loginFormRef = ref(null)
const loading = ref(false)

const loginForm = reactive({
  username: '',
  password: '',
  remember: false
})

const loginRules = {
  username: [{ required: true, message: '请输入用户名', trigger: 'blur' }],
  password: [{ required: true, message: '请输入密码', trigger: 'blur' }]
}

const handleLogin = async () => {
  const valid = await loginFormRef.value.validate().catch(() => false)
  if (!valid) return
  
  loading.value = true
  try {
    console.log('开始登录，用户名:', loginForm.username)
    const result = await userStore.login(loginForm)
    console.log('登录成功:', result)
    ElMessage.success('登录成功')
    
    const redirect = route.query.redirect || '/'
    router.push(redirect)
  } catch (error) {
    console.error('登录失败:', error)
    const errorMessage = error.response?.data?.error || 
                        error.response?.data?.message || 
                        error.message || 
                        '登录失败，请检查用户名和密码'
    ElMessage.error(errorMessage)
  } finally {
    loading.value = false
  }
}
</script>

<style lang="scss" scoped>
.login-page {
  min-height: 100vh;
  display: flex;
  align-items: center;
  justify-content: center;
  background: linear-gradient(135deg, #f5f7fa 0%, #c3cfe2 100%);
  padding: 20px;
}

.login-container {
  width: 100%;
  max-width: 1000px;
  background: white;
  border-radius: 20px;
  display: flex;
  overflow: hidden;
  box-shadow: 0 20px 60px rgba(0, 0, 0, 0.15);
}

.login-left {
  flex: 1;
  padding: 60px;
  min-width: 400px;
  
  .logo {
    display: flex;
    align-items: center;
    gap: 10px;
    margin-bottom: 40px;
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
    margin-bottom: 40px;
  }
  
  .login-form {
    .form-options {
      display: flex;
      justify-content: space-between;
      align-items: center;
    }
    
    .login-btn {
      width: 100%;
      background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
      border: none;
      font-size: 16px;
      font-weight: 600;
      height: 50px;
    }
  }
  
  .register-link {
    text-align: center;
    margin-top: 30px;
    color: #666;
  }
}

.login-right {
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
