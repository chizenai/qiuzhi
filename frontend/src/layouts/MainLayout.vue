<template>
  <div class="main-layout">
    <el-header class="header">
      <div class="header-container">
        <div class="logo" @click="router.push('/')">
          <el-icon :size="32" color="#667eea"><Briefcase /></el-icon>
          <span class="logo-text">求职招聘</span>
        </div>
        
        <el-menu
          :default-active="activeMenu"
          mode="horizontal"
          background-color="transparent"
          text-color="#333"
          active-text-color="#667eea"
          router
          :ellipsis="false"
        >
          <el-menu-item index="/">首页</el-menu-item>
          <el-menu-item index="/jobs">职位列表</el-menu-item>
          <el-menu-item v-if="userStore.isRecruiter" index="/my-jobs">我的职位</el-menu-item>
          <el-menu-item v-if="userStore.isRecruiter" index="/publish-job">发布职位</el-menu-item>
          <el-menu-item v-if="userStore.isJobSeeker" index="/my-applications">我的投递</el-menu-item>
          <el-menu-item v-if="userStore.isRecruiter" index="/received-applications">收到的简历</el-menu-item>
          <el-menu-item v-if="userStore.isLoggedIn" index="/exams">笔试</el-menu-item>
          <el-menu-item index="/help">帮助中心</el-menu-item>
        </el-menu>
        
        <div class="header-right">
          <template v-if="userStore.isLoggedIn">
            <el-badge :value="unreadCount" :hidden="unreadCount === 0" class="message-badge">
              <el-button type="text" @click="router.push('/messages')">
                <el-icon :size="22"><ChatDotRound /></el-icon>
              </el-button>
            </el-badge>
            
            <el-dropdown @command="handleCommand">
              <span class="user-dropdown">
                <el-avatar :size="36" class="user-avatar">
                  <template v-if="userStore.userInfo?.avatar">
                    <img :src="userStore.userInfo.avatar" />
                  </template>
                  <template v-else>
                    {{ userStore.userInfo?.username?.charAt(0)?.toUpperCase() }}
                  </template>
                </el-avatar>
                <span class="username">{{ userStore.userInfo?.username }}</span>
                <el-icon><ArrowDown /></el-icon>
              </span>
              <template #dropdown>
                <el-dropdown-menu>
                  <el-dropdown-item command="profile">个人中心</el-dropdown-item>
                  <el-dropdown-item command="settings">个人设置</el-dropdown-item>
                  <el-dropdown-item command="change-password">修改密码</el-dropdown-item>
                  <el-dropdown-item command="notifications">通知中心</el-dropdown-item>
                  <el-dropdown-item divided v-if="userStore.isJobSeeker" command="resume">简历编辑</el-dropdown-item>
                  <el-dropdown-item v-if="userStore.isJobSeeker" command="favorites">我的收藏</el-dropdown-item>
                  <el-dropdown-item v-if="userStore.isJobSeeker" command="interviews">面试邀请</el-dropdown-item>
                  <el-dropdown-item divided v-if="userStore.isRecruiter" command="company">公司管理</el-dropdown-item>
                  <el-dropdown-item command="apply-role">申请角色</el-dropdown-item>
                  <el-dropdown-item divided v-if="userStore.isAdmin" command="admin">管理后台</el-dropdown-item>
                  <el-dropdown-item v-if="userStore.isAdmin" command="faq-manage">FAQ管理</el-dropdown-item>
                  <el-dropdown-item divided command="logout">退出登录</el-dropdown-item>
                </el-dropdown-menu>
              </template>
            </el-dropdown>
          </template>
          <template v-else>
            <el-button type="text" @click="router.push('/login')">登录</el-button>
            <el-button type="primary" class="register-btn" @click="router.push('/register')">注册</el-button>
          </template>
        </div>
      </div>
    </el-header>
    
    <main class="main-content">
      <router-view />
    </main>
    
    <el-footer class="footer">
      <div class="footer-container">
        <div class="footer-left">
          <div class="footer-logo">
            <el-icon :size="24" color="#667eea"><Briefcase /></el-icon>
            <span>求职招聘管理系统</span>
          </div>
          <p class="footer-desc">专业的求职招聘平台，连接人才与企业</p>
        </div>
        <div class="footer-links">
          <div class="link-group">
            <h4>求职者</h4>
            <a href="#">找工作</a>
            <a href="#">简历管理</a>
            <a href="#">职业指导</a>
          </div>
          <div class="link-group">
            <h4>招聘者</h4>
            <a href="#">发布职位</a>
            <a href="#">人才搜索</a>
            <a href="#">企业服务</a>
          </div>
          <div class="link-group">
            <h4>帮助中心</h4>
            <a href="#">常见问题</a>
            <a href="#">联系我们</a>
            <a href="#">关于我们</a>
          </div>
        </div>
      </div>
      <div class="footer-bottom">
        <p>© 2024 求职招聘管理系统 版权所有</p>
      </div>
    </el-footer>
  </div>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import { useRouter, useRoute } from 'vue-router'
import { useUserStore } from '@/stores/user'
import api from '@/api'

const router = useRouter()
const route = useRoute()
const userStore = useUserStore()

const unreadCount = ref(0)

const activeMenu = computed(() => route.path)

const handleCommand = (command) => {
  switch (command) {
    case 'profile':
      router.push('/profile')
      break
    case 'settings':
      router.push('/profile/settings')
      break
    case 'change-password':
      router.push('/profile/change-password')
      break
    case 'notifications':
      router.push('/profile/notifications')
      break
    case 'resume':
      router.push('/resume')
      break
    case 'favorites':
      router.push('/favorites')
      break
    case 'interviews':
      router.push('/interviews')
      break
    case 'company':
      router.push('/company')
      break
    case 'apply-role':
      router.push('/apply-role')
      break
    case 'admin':
      router.push('/admin')
      break
    case 'faq-manage':
      router.push('/admin/faq')
      break
    case 'logout':
      userStore.logout()
      router.push('/')
      break
  }
}

const fetchUnreadCount = async () => {
  if (userStore.isLoggedIn) {
    try {
      const response = await api.get('/messages/unread-count')
      unreadCount.value = response.data.count
    } catch (e) {
      console.error(e)
    }
  }
}

onMounted(() => {
  fetchUnreadCount()
})
</script>

<style lang="scss" scoped>
.main-layout {
  min-height: 100vh;
  display: flex;
  flex-direction: column;
}

.header {
  background: white;
  box-shadow: 0 2px 12px rgba(0, 0, 0, 0.08);
  padding: 0;
  height: 70px !important;
  position: sticky;
  top: 0;
  z-index: 100;
  overflow: hidden;
}

.header-container {
  max-width: 1400px;
  margin: 0 auto;
  height: 100%;
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 0 20px;
  overflow: hidden;
}

.logo {
  display: flex;
  align-items: center;
  gap: 10px;
  cursor: pointer;
  
  .logo-text {
    font-size: 22px;
    font-weight: 700;
    background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
    -webkit-background-clip: text;
    -webkit-text-fill-color: transparent;
    background-clip: text;
  }
}

.header-right {
  display: flex;
  align-items: center;
  gap: 20px;
}

.message-badge {
  cursor: pointer;
}

.register-btn {
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  border: none;
}

.user-dropdown {
  display: flex;
  align-items: center;
  gap: 10px;
  cursor: pointer;
  
  .user-avatar {
    background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
    color: white;
    font-weight: 600;
  }
  
  .username {
    font-weight: 500;
    color: #333;
  }
}

.main-content {
  flex: 1;
}

.footer {
  background: #1a1a2e;
  color: #fff;
  padding: 0;
  height: auto !important;
}

.footer-container {
  max-width: 1400px;
  margin: 0 auto;
  padding: 40px 20px;
  display: flex;
  justify-content: space-between;
  gap: 40px;
}

.footer-left {
  max-width: 300px;
  
  .footer-logo {
    display: flex;
    align-items: center;
    gap: 10px;
    font-size: 18px;
    font-weight: 600;
    margin-bottom: 16px;
  }
  
  .footer-desc {
    color: #999;
    font-size: 14px;
    line-height: 1.6;
  }
}

.footer-links {
  display: flex;
  gap: 60px;
  
  .link-group {
    h4 {
      color: #fff;
      font-size: 16px;
      margin-bottom: 16px;
    }
    
    a {
      display: block;
      color: #999;
      font-size: 14px;
      margin-bottom: 10px;
      transition: color 0.3s;
      
      &:hover {
        color: #667eea;
      }
    }
  }
}

.footer-bottom {
  border-top: 1px solid #333;
  padding: 20px;
  text-align: center;
  color: #666;
  font-size: 14px;
}
</style>
