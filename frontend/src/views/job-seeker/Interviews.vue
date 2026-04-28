<template>
  <div class="interviews-page page-container">
    <div class="page-header">
      <el-breadcrumb separator="/">
        <el-breadcrumb-item :to="{ path: '/' }">首页</el-breadcrumb-item>
        <el-breadcrumb-item :to="{ path: '/profile' }">个人中心</el-breadcrumb-item>
        <el-breadcrumb-item>面试邀请</el-breadcrumb-item>
      </el-breadcrumb>
      <h2 class="page-title">面试邀请</h2>
    </div>
    
    <div class="interviews-list" v-if="interviews.length > 0">
      <div
        v-for="item in interviews"
        :key="item.id"
        class="interview-card"
        :class="getStatusClass(item.status)"
      >
        <div class="interview-header">
          <div class="interview-info">
            <h3 class="job-title">{{ item.jobApplication?.jobTitle || '未知职位' }}</h3>
            <p class="company-name">
              <el-icon><OfficeBuilding /></el-icon>
              {{ item.recruiter?.companyName || '未知公司' }}
            </p>
          </div>
          <el-tag :type="getStatusTagType(item.status)" size="large">
            {{ getStatusText(item.status) }}
          </el-tag>
        </div>
        
        <div class="interview-content">
          <div class="interview-item">
            <el-icon><Calendar /></el-icon>
            <span class="label">面试时间：</span>
            <span class="value">{{ formatTime(item.interviewTime) }}</span>
          </div>
          <div class="interview-item">
            <el-icon><Location /></el-icon>
            <span class="label">面试地点：</span>
            <span class="value">{{ item.interviewLocation || '待定' }}</span>
          </div>
          <div class="interview-item">
            <el-icon><User /></el-icon>
            <span class="label">面试方式：</span>
            <span class="value">{{ item.interviewType || '待定' }}</span>
          </div>
          <div class="interview-item" v-if="item.contactPerson">
            <el-icon><Phone /></el-icon>
            <span class="label">联系人：</span>
            <span class="value">{{ item.contactPerson }} {{ item.contactPhone || '' }}</span>
          </div>
          <div class="interview-item" v-if="item.notes">
            <el-icon><Document /></el-icon>
            <span class="label">备注：</span>
            <span class="value">{{ item.notes }}</span>
          </div>
        </div>
        
        <div class="interview-actions" v-if="item.status === 0">
          <el-button type="success" @click="acceptInvitation(item)">
            <el-icon><Check /></el-icon> 接受邀请
          </el-button>
          <el-button type="danger" @click="declineInvitation(item)">
            <el-icon><Close /></el-icon> 拒绝邀请
          </el-button>
        </div>
      </div>
    </div>
    
    <el-empty v-else description="暂无面试邀请" />
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import api from '@/api'

const interviews = ref([])

const getStatusText = (status) => {
  const texts = {
    0: '待确认',
    1: '已接受',
    2: '已拒绝',
    3: '已完成'
  }
  return texts[status] || '未知'
}

const getStatusTagType = (status) => {
  const types = {
    0: 'warning',
    1: 'success',
    2: 'danger',
    3: 'info'
  }
  return types[status] || 'info'
}

const getStatusClass = (status) => {
  const classes = {
    0: 'pending',
    1: 'accepted',
    2: 'declined',
    3: 'completed'
  }
  return classes[status] || ''
}

const formatTime = (time) => {
  if (!time) return '待定'
  const date = new Date(time)
  return date.toLocaleString('zh-CN', {
    year: 'numeric',
    month: '2-digit',
    day: '2-digit',
    hour: '2-digit',
    minute: '2-digit'
  })
}

const fetchInterviews = async () => {
  try {
    const response = await api.get('/interviews/my-invitations')
    interviews.value = response.data
  } catch (error) {
    ElMessage.error('获取面试邀请失败')
  }
}

const acceptInvitation = async (item) => {
  try {
    await ElMessageBox.confirm('确定要接受该面试邀请吗？', '提示', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'success'
    })
    await api.put(`/interviews/${item.id}/accept`)
    ElMessage.success('已接受面试邀请')
    fetchInterviews()
  } catch (error) {
    if (error !== 'cancel') {
      ElMessage.error('操作失败')
    }
  }
}

const declineInvitation = async (item) => {
  try {
    await ElMessageBox.confirm('确定要拒绝该面试邀请吗？', '提示', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    })
    await api.put(`/interviews/${item.id}/decline`)
    ElMessage.success('已拒绝面试邀请')
    fetchInterviews()
  } catch (error) {
    if (error !== 'cancel') {
      ElMessage.error('操作失败')
    }
  }
}

onMounted(() => {
  fetchInterviews()
})
</script>

<style lang="scss" scoped>
.interviews-page {
  padding: 24px;
  max-width: 900px;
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
  
  .interviews-list {
    .interview-card {
      background: white;
      border-radius: 12px;
      padding: 24px;
      margin-bottom: 20px;
      border: 2px solid #eee;
      
      &.pending {
        border-color: #e6a23c;
        background: #fdf6ec;
      }
      
      &.accepted {
        border-color: #67c23a;
        background: #f0f9eb;
      }
      
      &.declined {
        border-color: #f56c6c;
        background: #fef0f0;
      }
      
      &.completed {
        border-color: #909399;
        background: #f4f4f5;
      }
      
      .interview-header {
        display: flex;
        justify-content: space-between;
        align-items: flex-start;
        margin-bottom: 20px;
        padding-bottom: 16px;
        border-bottom: 1px solid #eee;
        
        .interview-info {
          .job-title {
            font-size: 18px;
            font-weight: 600;
            color: #1a1a2e;
            margin: 0 0 8px 0;
          }
          
          .company-name {
            display: flex;
            align-items: center;
            gap: 6px;
            color: #666;
            margin: 0;
          }
        }
      }
      
      .interview-content {
        .interview-item {
          display: flex;
          align-items: flex-start;
          margin-bottom: 12px;
          color: #666;
          
          .el-icon {
            margin-right: 8px;
            color: #667eea;
          }
          
          .label {
            width: 80px;
            color: #999;
          }
          
          .value {
            color: #333;
            flex: 1;
          }
        }
      }
      
      .interview-actions {
        display: flex;
        gap: 16px;
        margin-top: 20px;
        padding-top: 16px;
        border-top: 1px solid #eee;
      }
    }
  }
}
</style>
