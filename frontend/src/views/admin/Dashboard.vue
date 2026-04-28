<template>
  <div class="admin-dashboard page-container">
    <h2 class="page-title">管理后台</h2>
    
    <div class="stats-cards">
      <div class="stat-card">
        <div class="stat-icon blue">
          <el-icon :size="32"><User /></el-icon>
        </div>
        <div class="stat-info">
          <span class="stat-value">{{ stats.totalUsers }}</span>
          <span class="stat-label">总用户数</span>
        </div>
      </div>
      <div class="stat-card">
        <div class="stat-icon green">
          <el-icon :size="32"><Briefcase /></el-icon>
        </div>
        <div class="stat-info">
          <span class="stat-value">{{ stats.totalJobs }}</span>
          <span class="stat-label">总职位数</span>
        </div>
      </div>
      <div class="stat-card">
        <div class="stat-icon purple">
          <el-icon :size="32"><Document /></el-icon>
        </div>
        <div class="stat-info">
          <span class="stat-value">{{ stats.totalApplications }}</span>
          <span class="stat-label">申请数量</span>
        </div>
      </div>
      <div class="stat-card">
        <div class="stat-icon orange">
          <el-icon :size="32"><Clock /></el-icon>
        </div>
        <div class="stat-info">
          <span class="stat-value">{{ stats.pendingRoleApps }}</span>
          <span class="stat-label">待审核申请</span>
        </div>
      </div>
    </div>
    
    <div class="pending-section">
      <h3 class="section-title">待审核的角色申请</h3>
      <el-table :data="pendingApplications" style="width: 100%">
        <el-table-column prop="user.username" label="申请人" width="150" />
        <el-table-column prop="targetRole" label="申请角色" width="120">
          <template #default="{ row }">
            <el-tag :type="row.targetRole === 'JOB_SEEKER' ? 'primary' : 'success'">
              {{ row.targetRole === 'JOB_SEEKER' ? '求职者' : '招聘者' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="reason" label="申请理由" />
        <el-table-column prop="createdAt" label="申请时间" width="180" />
        <el-table-column label="操作" width="200" fixed="right">
          <template #default="{ row }">
            <el-button type="primary" link @click="approveApplication(row)">
              批准
            </el-button>
            <el-button type="danger" link @click="showRejectDialog(row)">
              拒绝
            </el-button>
          </template>
        </el-table-column>
      </el-table>
      <el-empty v-if="pendingApplications.length === 0" description="暂无待审核申请" />
    </div>
    
    <el-dialog v-model="rejectDialogVisible" title="拒绝申请" width="400px">
      <el-input
        v-model="rejectReason"
        type="textarea"
        :rows="3"
        placeholder="请输入拒绝原因..."
      />
      <template #footer>
        <el-button @click="rejectDialogVisible = false">取消</el-button>
        <el-button type="primary" @click="rejectApplication">确定</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import api from '@/api'
import { ElMessage } from 'element-plus'

const stats = ref({
  totalUsers: 0,
  totalJobs: 0,
  totalApplications: 0,
  pendingRoleApps: 0
})

const pendingApplications = ref([
  {
    id: 1,
    user: { username: 'zhangsan' },
    targetRole: 'JOB_SEEKER',
    reason: '想找一份前端开发工作',
    createdAt: '2024-01-15 10:30:00'
  },
  {
    id: 2,
    user: { username: 'lisi' },
    targetRole: 'RECRUITER',
    reason: '公司需要招聘技术人才',
    createdAt: '2024-01-14 14:20:00'
  }
])

const rejectDialogVisible = ref(false)
const currentRejectId = ref(null)
const rejectReason = ref('')

const approveApplication = async (row) => {
  try {
    await api.post(`/users/admin/role-applications/${row.id}/approve`)
    ElMessage.success('批准成功')
    pendingApplications.value = pendingApplications.value.filter(a => a.id !== row.id)
  } catch (error) {
    ElMessage.error('操作失败')
  }
}

const showRejectDialog = (row) => {
  currentRejectId.value = row.id
  rejectReason.value = ''
  rejectDialogVisible.value = true
}

const rejectApplication = async () => {
  try {
    await api.post(`/users/admin/role-applications/${currentRejectId.value}/reject`, {
      reason: rejectReason.value
    })
    ElMessage.success('已拒绝')
    pendingApplications.value = pendingApplications.value.filter(a => a.id !== currentRejectId.value)
    rejectDialogVisible.value = false
  } catch (error) {
    ElMessage.error('操作失败')
  }
}

onMounted(() => {
  stats.value = {
    totalUsers: 156,
    totalJobs: 89,
    totalApplications: 234,
    pendingRoleApps: pendingApplications.value.length
  }
})
</script>

<style lang="scss" scoped>
.admin-dashboard {
  padding: 24px;
  max-width: 1400px;
  margin: 0 auto;
  
  .page-title {
    font-size: 24px;
    font-weight: 600;
    margin-bottom: 24px;
  }
  
  .stats-cards {
    display: grid;
    grid-template-columns: repeat(auto-fit, minmax(250px, 1fr));
    gap: 24px;
    margin-bottom: 32px;
    
    .stat-card {
      background: white;
      border-radius: 12px;
      padding: 24px;
      display: flex;
      align-items: center;
      gap: 20px;
      box-shadow: 0 4px 20px rgba(0, 0, 0, 0.05);
      
      .stat-icon {
        width: 64px;
        height: 64px;
        border-radius: 12px;
        display: flex;
        align-items: center;
        justify-content: center;
        color: white;
        
        &.blue { background: linear-gradient(135deg, #667eea, #4facfe); }
        &.green { background: linear-gradient(135deg, #43e97b, #38f9d7); }
        &.purple { background: linear-gradient(135deg, #fa709a, #fee140); }
        &.orange { background: linear-gradient(135deg, #f093fb, #f5576c); }
      }
      
      .stat-info {
        display: flex;
        flex-direction: column;
        
        .stat-value {
          font-size: 32px;
          font-weight: 700;
          color: #1a1a2e;
        }
        
        .stat-label {
          font-size: 14px;
          color: #999;
        }
      }
    }
  }
  
  .pending-section {
    background: white;
    border-radius: 12px;
    padding: 24px;
    
    .section-title {
      font-size: 18px;
      font-weight: 600;
      margin-bottom: 16px;
    }
  }
}
</style>
