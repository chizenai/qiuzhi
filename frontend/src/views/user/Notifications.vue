<template>
  <div class="notifications-page page-container">
    <div class="page-header">
      <el-breadcrumb separator="/">
        <el-breadcrumb-item :to="{ path: '/' }">首页</el-breadcrumb-item>
        <el-breadcrumb-item :to="{ path: '/profile' }">个人中心</el-breadcrumb-item>
        <el-breadcrumb-item>通知中心</el-breadcrumb-item>
      </el-breadcrumb>
      <div class="header-actions">
        <h2 class="page-title">通知中心</h2>
        <div class="action-buttons">
          <el-button type="primary" link @click="markAllRead">
            <el-icon><Check /></el-icon> 全部已读
          </el-button>
          <el-button type="danger" link @click="clearAll">
            <el-icon><Delete /></el-icon> 清空通知
          </el-button>
        </div>
      </div>
    </div>
    
    <div class="notifications-list" v-if="notifications.length > 0">
      <div
        v-for="item in notifications"
        :key="item.id"
        class="notification-item"
        :class="{ unread: !item.isRead }"
        @click="markAsRead(item)"
      >
        <div class="notification-icon" :class="getIconClass(item.type)">
          <el-icon :size="20">
            <component :is="getIcon(item.type)" />
          </el-icon>
        </div>
        <div class="notification-content">
          <div class="notification-header">
            <span class="notification-title">{{ item.title }}</span>
            <span class="notification-time">{{ formatTime(item.createdAt) }}</span>
          </div>
          <div class="notification-body" v-if="item.content">
            {{ item.content }}
          </div>
        </div>
        <div class="notification-status" v-if="!item.isRead">
          <el-badge is-dot />
        </div>
      </div>
    </div>
    
    <el-empty v-else description="暂无通知" />
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import api from '@/api'

const notifications = ref([])

const getIcon = (type) => {
  const icons = {
    SYSTEM: 'Bell',
    JOB: 'Briefcase',
    APPLICATION: 'Document',
    INTERVIEW: 'Calendar',
    MESSAGE: 'ChatDotRound'
  }
  return icons[type] || 'Bell'
}

const getIconClass = (type) => {
  const classes = {
    SYSTEM: 'system',
    JOB: 'job',
    APPLICATION: 'application',
    INTERVIEW: 'interview',
    MESSAGE: 'message'
  }
  return classes[type] || 'system'
}

const formatTime = (time) => {
  if (!time) return ''
  const date = new Date(time)
  const now = new Date()
  const diff = now - date
  const minutes = Math.floor(diff / 60000)
  const hours = Math.floor(diff / 3600000)
  const days = Math.floor(diff / 86400000)
  
  if (minutes < 1) return '刚刚'
  if (minutes < 60) return `${minutes}分钟前`
  if (hours < 24) return `${hours}小时前`
  if (days < 7) return `${days}天前`
  
  return date.toLocaleDateString()
}

const fetchNotifications = async () => {
  try {
    const response = await api.get('/notifications')
    notifications.value = response.data
  } catch (error) {
    console.error('获取通知失败:', error)
  }
}

const markAsRead = async (item) => {
  if (item.isRead) return
  try {
    await api.put(`/notifications/${item.id}/read`)
    item.isRead = true
  } catch (error) {
    console.error('标记已读失败:', error)
  }
}

const markAllRead = async () => {
  try {
    await api.put('/notifications/read-all')
    notifications.value.forEach(item => {
      item.isRead = true
    })
    ElMessage.success('已全部标记为已读')
  } catch (error) {
    ElMessage.error('操作失败')
  }
}

const clearAll = async () => {
  try {
    await ElMessageBox.confirm('确定要清空所有通知吗？', '提示', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    })
    await api.delete('/notifications/all')
    notifications.value = []
    ElMessage.success('已清空所有通知')
  } catch (error) {
    if (error !== 'cancel') {
      ElMessage.error('操作失败')
    }
  }
}

onMounted(() => {
  fetchNotifications()
})
</script>

<style lang="scss" scoped>
.notifications-page {
  padding: 24px;
  max-width: 800px;
  margin: 0 auto;
  
  .page-header {
    margin-bottom: 24px;
    
    .header-actions {
      display: flex;
      justify-content: space-between;
      align-items: center;
      margin-top: 16px;
      
      .page-title {
        font-size: 24px;
        font-weight: 600;
        color: #1a1a2e;
        margin: 0;
      }
    }
  }
  
  .notifications-list {
    .notification-item {
      display: flex;
      align-items: flex-start;
      padding: 16px;
      background: white;
      border-radius: 12px;
      margin-bottom: 12px;
      cursor: pointer;
      transition: all 0.3s;
      border: 1px solid #eee;
      
      &:hover {
        box-shadow: 0 4px 12px rgba(0, 0, 0, 0.08);
      }
      
      &.unread {
        background: #f8f9ff;
        border-color: #e6e8ff;
      }
      
      .notification-icon {
        width: 48px;
        height: 48px;
        border-radius: 50%;
        display: flex;
        align-items: center;
        justify-content: center;
        margin-right: 16px;
        flex-shrink: 0;
        
        &.system {
          background: #e6f7ff;
          color: #1890ff;
        }
        
        &.job {
          background: #f6ffed;
          color: #52c41a;
        }
        
        &.application {
          background: #fff7e6;
          color: #fa8c16;
        }
        
        &.interview {
          background: #fff1f0;
          color: #ff4d4f;
        }
        
        &.message {
          background: #f9f0ff;
          color: #722ed1;
        }
      }
      
      .notification-content {
        flex: 1;
        
        .notification-header {
          display: flex;
          justify-content: space-between;
          align-items: center;
          margin-bottom: 8px;
          
          .notification-title {
            font-weight: 600;
            color: #1a1a2e;
          }
          
          .notification-time {
            font-size: 12px;
            color: #999;
          }
        }
        
        .notification-body {
          font-size: 14px;
          color: #666;
          line-height: 1.5;
        }
      }
      
      .notification-status {
        margin-left: 12px;
      }
    }
  }
}
</style>
