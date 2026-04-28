<template>
  <div class="apply-role-page page-container">
    <div class="apply-content">
      <h2 class="page-title">申请角色</h2>
      <p class="page-desc">申请成为求职者或招聘者，解锁更多功能</p>
      
      <div class="role-cards">
        <div 
          class="role-card" 
          :class="{ active: selectedRole === 'JOB_SEEKER' }"
          @click="selectedRole = 'JOB_SEEKER'"
        >
          <div class="role-icon job-seeker">
            <el-icon :size="48"><User /></el-icon>
          </div>
          <h3 class="role-title">求职者</h3>
          <p class="role-desc">
            搜索心仪职位，投递简历，与招聘者沟通，开启您的职业新篇章
          </p>
          <div class="role-features">
            <div class="feature-item">
              <el-icon><Check /></el-icon>
              <span>搜索浏览职位</span>
            </div>
            <div class="feature-item">
              <el-icon><Check /></el-icon>
              <span>投递简历申请</span>
            </div>
            <div class="feature-item">
              <el-icon><Check /></el-icon>
              <span>与招聘者沟通</span>
            </div>
            <div class="feature-item">
              <el-icon><Check /></el-icon>
              <span>参加在线笔试</span>
            </div>
          </div>
        </div>
        
        <div 
          class="role-card" 
          :class="{ active: selectedRole === 'RECRUITER' }"
          @click="selectedRole = 'RECRUITER'"
        >
          <div class="role-icon recruiter">
            <el-icon :size="48"><OfficeBuilding /></el-icon>
          </div>
          <h3 class="role-title">招聘者</h3>
          <p class="role-desc">
            发布招聘信息，搜索人才简历，筛选候选人，助力企业发展
          </p>
          <div class="role-features">
            <div class="feature-item">
              <el-icon><Check /></el-icon>
              <span>发布招聘职位</span>
            </div>
            <div class="feature-item">
              <el-icon><Check /></el-icon>
              <span>查看简历申请</span>
            </div>
            <div class="feature-item">
              <el-icon><Check /></el-icon>
              <span>与求职者沟通</span>
            </div>
            <div class="feature-item">
              <el-icon><Check /></el-icon>
              <span>创建在线笔试</span>
            </div>
          </div>
        </div>
      </div>
      
      <div class="apply-form-section" v-if="selectedRole">
        <el-card>
          <template #header>
            <span>填写申请信息</span>
          </template>
          
          <el-form :model="applyForm" :rules="applyRules" ref="applyFormRef" label-width="120px">
            <el-form-item 
              v-if="selectedRole === 'JOB_SEEKER'" 
              label="真实姓名" 
              prop="realName"
            >
              <el-input v-model="applyForm.realName" placeholder="请输入真实姓名" />
            </el-form-item>
            
            <el-form-item 
              v-if="selectedRole === 'JOB_SEEKER'" 
              label="联系电话" 
              prop="phone"
            >
              <el-input v-model="applyForm.phone" placeholder="请输入联系电话" />
            </el-form-item>
            
            <el-form-item 
              v-if="selectedRole === 'RECRUITER'" 
              label="公司名称" 
              prop="companyName"
            >
              <el-input v-model="applyForm.companyName" placeholder="请输入公司名称" />
            </el-form-item>
            
            <el-form-item 
              v-if="selectedRole === 'RECRUITER'" 
              label="联系人" 
              prop="contactName"
            >
              <el-input v-model="applyForm.contactName" placeholder="请输入联系人姓名" />
            </el-form-item>
            
            <el-form-item 
              v-if="selectedRole === 'RECRUITER'" 
              label="联系电话" 
              prop="contactPhone"
            >
              <el-input v-model="applyForm.contactPhone" placeholder="请输入联系电话" />
            </el-form-item>
            
            <el-form-item label="申请理由" prop="reason">
              <el-input
                v-model="applyForm.reason"
                type="textarea"
                :rows="4"
                placeholder="请简要描述您的申请理由..."
              />
            </el-form-item>
            
            <el-form-item>
              <el-button 
                type="primary" 
                size="large" 
                :loading="submitting"
                @click="handleSubmit"
              >
                提交申请
              </el-button>
            </el-form-item>
          </el-form>
        </el-card>
      </div>
      
      <div class="applications-section" v-if="applications.length > 0">
        <h3 class="section-title">我的申请记录</h3>
        <el-table :data="applications" style="width: 100%">
          <el-table-column prop="targetRole" label="申请角色" width="120">
            <template #default="{ row }">
              {{ row.targetRole === 'JOB_SEEKER' ? '求职者' : '招聘者' }}
            </template>
          </el-table-column>
          <el-table-column prop="status" label="状态" width="100">
            <template #default="{ row }">
              <el-tag :type="getStatusType(row.status)">
                {{ getStatusText(row.status) }}
              </el-tag>
            </template>
          </el-table-column>
          <el-table-column prop="reason" label="申请理由" />
          <el-table-column prop="rejectReason" label="拒绝原因" v-if="applications.some(a => a.status === 2)">
            <template #default="{ row }">
              {{ row.rejectReason || '-' }}
            </template>
          </el-table-column>
          <el-table-column prop="createdAt" label="申请时间" width="180">
            <template #default="{ row }">
              {{ row.createdAt }}
            </template>
          </el-table-column>
        </el-table>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { useUserStore } from '@/stores/user'
import api from '@/api'
import { ElMessage } from 'element-plus'

const userStore = useUserStore()

const selectedRole = ref('')
const submitting = ref(false)
const applications = ref([])
const applyFormRef = ref(null)

const applyForm = reactive({
  realName: '',
  phone: '',
  companyName: '',
  contactName: '',
  contactPhone: '',
  reason: ''
})

const applyRules = {
  reason: [{ required: true, message: '请输入申请理由', trigger: 'blur' }],
  realName: [{ required: true, message: '请输入真实姓名', trigger: 'blur' }],
  phone: [{ required: true, message: '请输入联系电话', trigger: 'blur' }],
  companyName: [{ required: true, message: '请输入公司名称', trigger: 'blur' }],
  contactName: [{ required: true, message: '请输入联系人姓名', trigger: 'blur' }],
  contactPhone: [{ required: true, message: '请输入联系电话', trigger: 'blur' }]
}

const getStatusType = (status) => {
  const types = ['warning', 'success', 'danger']
  return types[status] || 'info'
}

const getStatusText = (status) => {
  const texts = ['待审核', '已通过', '已拒绝']
  return texts[status] || '未知'
}

const fetchApplications = async () => {
  try {
    const response = await api.get('/users/my-applications')
    applications.value = response.data
  } catch (error) {
    console.error('Failed to fetch applications:', error)
  }
}

const handleSubmit = async () => {
  if (!selectedRole.value) {
    ElMessage.warning('请先选择要申请的角色类型')
    return
  }
  
  if (selectedRole.value === 'JOB_SEEKER') {
    if (!applyForm.realName.trim()) {
      ElMessage.warning('请输入真实姓名')
      return
    }
    if (!applyForm.phone.trim()) {
      ElMessage.warning('请输入联系电话')
      return
    }
  } else {
    if (!applyForm.companyName.trim()) {
      ElMessage.warning('请输入公司名称')
      return
    }
    if (!applyForm.contactName.trim()) {
      ElMessage.warning('请输入联系人姓名')
      return
    }
    if (!applyForm.contactPhone.trim()) {
      ElMessage.warning('请输入联系电话')
      return
    }
  }
  
  if (!applyForm.reason.trim()) {
    ElMessage.warning('请输入申请理由')
    return
  }
  
  const valid = await applyFormRef.value?.validate().catch(() => false)
  if (!valid) return
  
  submitting.value = true
  try {
    let reason = applyForm.reason
    if (selectedRole.value === 'JOB_SEEKER') {
      reason = `姓名：${applyForm.realName}\n电话：${applyForm.phone}\n${reason}`
    } else {
      reason = `公司：${applyForm.companyName}\n联系人：${applyForm.contactName}\n电话：${applyForm.contactPhone}\n${reason}`
    }
    
    await api.post('/users/apply-role', {
      targetRole: selectedRole.value,
      reason
    })
    
    ElMessage.success('申请已提交，请等待管理员审核')
    fetchApplications()
    
    applyForm.realName = ''
    applyForm.phone = ''
    applyForm.companyName = ''
    applyForm.contactName = ''
    applyForm.contactPhone = ''
    applyForm.reason = ''
    selectedRole.value = ''
  } catch (error) {
    console.error('申请角色失败:', error)
    let errorMsg = '提交失败'
    
    if (error.response) {
      if (error.response.status === 401) {
        errorMsg = '登录已过期，请重新登录'
      } else if (error.response.status === 403) {
        errorMsg = error.response.data?.error || '权限不足'
      } else if (error.response.status === 400) {
        errorMsg = error.response.data?.error || '请求参数有误'
      } else if (error.response.data?.error) {
        errorMsg = error.response.data.error
      } else if (error.response.data?.message) {
        errorMsg = error.response.data.message
      }
    } else if (error.message) {
      errorMsg = error.message
    }
    
    ElMessage.error(errorMsg)
  } finally {
    submitting.value = false
  }
}

onMounted(() => {
  fetchApplications()
})
</script>

<style lang="scss" scoped>
.apply-role-page {
  padding: 40px 20px;
  max-width: 1200px;
  margin: 0 auto;
  
  .apply-content {
    .page-title {
      font-size: 28px;
      font-weight: 600;
      color: #1a1a2e;
      text-align: center;
      margin-bottom: 12px;
    }
    
    .page-desc {
      text-align: center;
      color: #999;
      margin-bottom: 40px;
    }
    
    .role-cards {
      display: grid;
      grid-template-columns: repeat(2, 1fr);
      gap: 30px;
      margin-bottom: 40px;
      
      .role-card {
        background: white;
        border-radius: 16px;
        padding: 32px;
        cursor: pointer;
        transition: all 0.3s;
        border: 2px solid transparent;
        box-shadow: 0 4px 20px rgba(0, 0, 0, 0.05);
        
        &:hover {
          transform: translateY(-4px);
          box-shadow: 0 12px 40px rgba(102, 126, 234, 0.15);
        }
        
        &.active {
          border-color: #667eea;
          box-shadow: 0 12px 40px rgba(102, 126, 234, 0.2);
        }
        
        .role-icon {
          width: 100px;
          height: 100px;
          border-radius: 50%;
          display: flex;
          align-items: center;
          justify-content: center;
          margin: 0 auto 24px;
          color: white;
          
          &.job-seeker {
            background: linear-gradient(135deg, #667eea, #4facfe);
          }
          
          &.recruiter {
            background: linear-gradient(135deg, #43e97b, #38f9d7);
          }
        }
        
        .role-title {
          font-size: 22px;
          font-weight: 600;
          text-align: center;
          color: #1a1a2e;
          margin-bottom: 12px;
        }
        
        .role-desc {
          text-align: center;
          color: #666;
          font-size: 14px;
          line-height: 1.6;
          margin-bottom: 24px;
        }
        
        .role-features {
          display: grid;
          grid-template-columns: repeat(2, 1fr);
          gap: 12px;
          
          .feature-item {
            display: flex;
            align-items: center;
            gap: 8px;
            font-size: 14px;
            color: #666;
            
            .el-icon {
              color: #52c41a;
            }
          }
        }
      }
    }
    
    .apply-form-section {
      max-width: 600px;
      margin: 0 auto 40px;
    }
    
    .applications-section {
      .section-title {
        font-size: 18px;
        font-weight: 600;
        margin-bottom: 16px;
      }
    }
  }
}
</style>
