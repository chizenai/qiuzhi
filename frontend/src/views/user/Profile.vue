<template>
  <div class="profile-page page-container">
    <div class="profile-content">
      <el-card class="info-card">
        <template #header>
          <div class="card-header">
            <span>个人信息</span>
            <el-button type="primary" link @click="editMode = !editMode">
              {{ editMode ? '取消' : '编辑' }}
            </el-button>
          </div>
        </template>
        
        <el-descriptions :column="2" border>
          <el-descriptions-item label="用户名">
            {{ userStore.userInfo?.username }}
          </el-descriptions-item>
          <el-descriptions-item label="邮箱">
            {{ userStore.userInfo?.email }}
          </el-descriptions-item>
          <el-descriptions-item label="手机号">
            <template v-if="editMode">
              <el-input v-model="profileForm.phone" placeholder="请输入手机号" />
            </template>
            <template v-else>
              {{ userStore.userInfo?.phone || '未设置' }}
            </template>
          </el-descriptions-item>
          <el-descriptions-item label="角色">
            <el-tag v-for="role in userStore.userInfo?.roles" :key="role" :type="getRoleType(role)" style="margin-right: 8px;">
              {{ getRoleText(role) }}
            </el-tag>
          </el-descriptions-item>
        </el-descriptions>
        
        <el-button 
          v-if="editMode" 
          type="primary" 
          style="margin-top: 20px;"
          @click="saveProfile"
        >
          保存修改
        </el-button>
      </el-card>
      
      <div class="role-cards" v-if="userStore.isJobSeeker || userStore.isRecruiter">
        <el-card v-if="userStore.isJobSeeker" class="role-info-card">
          <template #header>
            <div class="card-header">
              <span><el-icon color="#667eea"><User /></el-icon> 求职者信息</span>
            </div>
          </template>
          
          <el-descriptions :column="2" border size="small">
            <el-descriptions-item label="真实姓名">
              {{ jobSeekerInfo?.realName || '未设置' }}
            </el-descriptions-item>
            <el-descriptions-item label="性别">
              {{ jobSeekerInfo?.gender === 1 ? '男' : jobSeekerInfo?.gender === 2 ? '女' : '未设置' }}
            </el-descriptions-item>
            <el-descriptions-item label="联系电话">
              {{ jobSeekerInfo?.phone || '未设置' }}
            </el-descriptions-item>
            <el-descriptions-item label="邮箱">
              {{ jobSeekerInfo?.email || '未设置' }}
            </el-descriptions-item>
            <el-descriptions-item label="学历">
              {{ jobSeekerInfo?.education || '未设置' }}
            </el-descriptions-item>
            <el-descriptions-item label="专业">
              {{ jobSeekerInfo?.major || '未设置' }}
            </el-descriptions-item>
            <el-descriptions-item label="工作年限">
              {{ jobSeekerInfo?.workExperience ? jobSeekerInfo.workExperience + '年' : '未设置' }}
            </el-descriptions-item>
            <el-descriptions-item label="期望薪资">
              {{ jobSeekerInfo?.expectedSalary || '未设置' }}
            </el-descriptions-item>
            <el-descriptions-item label="期望职位" :span="2">
              {{ jobSeekerInfo?.expectedPosition || '未设置' }}
            </el-descriptions-item>
            <el-descriptions-item label="期望城市" :span="2">
              {{ jobSeekerInfo?.expectedCity || '未设置' }}
            </el-descriptions-item>
            <el-descriptions-item label="自我介绍" :span="2">
              {{ jobSeekerInfo?.selfIntroduction || '未设置' }}
            </el-descriptions-item>
          </el-descriptions>
        </el-card>
        
        <el-card v-if="userStore.isRecruiter" class="role-info-card">
          <template #header>
            <div class="card-header">
              <span><el-icon color="#52c41a"><OfficeBuilding /></el-icon> 招聘者信息</span>
            </div>
          </template>
          
          <el-descriptions :column="2" border size="small">
            <el-descriptions-item label="公司名称">
              {{ recruiterInfo?.companyName || '未设置' }}
            </el-descriptions-item>
            <el-descriptions-item label="联系人">
              {{ recruiterInfo?.contactName || '未设置' }}
            </el-descriptions-item>
            <el-descriptions-item label="联系电话">
              {{ recruiterInfo?.contactPhone || '未设置' }}
            </el-descriptions-item>
            <el-descriptions-item label="联系邮箱">
              {{ recruiterInfo?.contactEmail || '未设置' }}
            </el-descriptions-item>
            <el-descriptions-item label="公司地址">
              {{ recruiterInfo?.companyAddress || '未设置' }}
            </el-descriptions-item>
            <el-descriptions-item label="所属行业">
              {{ recruiterInfo?.industry || '未设置' }}
            </el-descriptions-item>
            <el-descriptions-item label="公司规模">
              {{ recruiterInfo?.scale || '未设置' }}
            </el-descriptions-item>
            <el-descriptions-item label="公司简介" :span="2">
              {{ recruiterInfo?.companyDescription || '未设置' }}
            </el-descriptions-item>
          </el-descriptions>
        </el-card>
      </div>
      
      <div class="apply-role-hint" v-if="!userStore.isJobSeeker && !userStore.isRecruiter">
        <el-alert
          title="您还未申请角色"
          type="info"
          :closable="false"
        >
          <template #default>
            申请成为求职者或招聘者，解锁更多功能
          </template>
          <template #action>
            <el-button type="primary" size="small" @click="router.push('/apply-role')">
              立即申请
            </el-button>
          </template>
        </el-alert>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, reactive, computed, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { useUserStore } from '@/stores/user'
import api from '@/api'
import { ElMessage } from 'element-plus'

const router = useRouter()
const userStore = useUserStore()

const editMode = ref(false)
const profileForm = reactive({
  phone: ''
})

const jobSeekerInfo = ref({})
const recruiterInfo = ref({})

const getRoleType = (role) => {
  const types = {
    ADMIN: 'danger',
    USER: 'info',
    JOB_SEEKER: 'primary',
    RECRUITER: 'success'
  }
  return types[role] || 'info'
}

const getRoleText = (role) => {
  const texts = {
    ADMIN: '管理员',
    USER: '普通用户',
    JOB_SEEKER: '求职者',
    RECRUITER: '招聘者'
  }
  return texts[role] || role
}

const saveProfile = async () => {
  try {
    await api.put('/users/profile', profileForm)
    await userStore.fetchCurrentUser()
    editMode.value = false
    ElMessage.success('保存成功')
  } catch (error) {
    ElMessage.error('保存失败')
  }
}

onMounted(() => {
  profileForm.phone = userStore.userInfo?.phone || ''
})
</script>

<style lang="scss" scoped>
.profile-page {
  padding: 24px;
  max-width: 1200px;
  margin: 0 auto;
  
  .profile-content {
    .info-card {
      margin-bottom: 24px;
      
      .card-header {
        display: flex;
        justify-content: space-between;
        align-items: center;
        font-weight: 600;
      }
    }
    
    .role-cards {
      display: grid;
      grid-template-columns: repeat(auto-fit, minmax(400px, 1fr));
      gap: 24px;
      
      .role-info-card {
        .card-header {
          display: flex;
          align-items: center;
          gap: 8px;
          font-weight: 600;
        }
      }
    }
    
    .apply-role-hint {
      margin-top: 24px;
    }
  }
}
</style>
