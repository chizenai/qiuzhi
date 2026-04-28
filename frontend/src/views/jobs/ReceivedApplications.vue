<template>
  <div class="received-applications-page page-container">
    <h2 class="page-title">收到的简历</h2>
    
    <el-table :data="applications" style="width: 100%" v-loading="loading">
      <el-table-column prop="jobSeeker.realName" label="求职者" width="120">
        <template #default="{ row }">
          <div class="applicant-info">
            <el-avatar size="36" class="avatar">
              {{ row.jobSeeker?.realName?.charAt(0) || row.jobSeeker?.user?.username?.charAt(0) }}
            </el-avatar>
            <div class="info">
              <div class="name">{{ row.jobSeeker?.realName || row.jobSeeker?.user?.username }}</div>
              <div class="meta">{{ row.jobSeeker?.education }} · {{ row.jobSeeker?.workExperience }}年经验</div>
            </div>
          </div>
        </template>
      </el-table-column>
      <el-table-column prop="job.title" label="应聘职位" width="200">
        <template #default="{ row }">
          {{ row.job?.title }}
        </template>
      </el-table-column>
      <el-table-column prop="status" label="状态" width="120">
        <template #default="{ row }">
          <el-tag :type="getStatusType(row.status)">
            {{ getStatusText(row.status) }}
          </el-tag>
        </template>
      </el-table-column>
      <el-table-column prop="createdAt" label="投递时间" width="180" />
      <el-table-column label="操作" width="280" fixed="right">
        <template #default="{ row }">
          <el-dropdown @command="(command) => updateStatus(row, command)">
            <el-button type="primary" link>
              更新状态
              <el-icon class="el-icon--right"><ArrowDown /></el-icon>
            </el-button>
            <template #dropdown>
              <el-dropdown-menu>
                <el-dropdown-item command="1">已查看</el-dropdown-item>
                <el-dropdown-item command="2">面试中</el-dropdown-item>
                <el-dropdown-item command="3">已录用</el-dropdown-item>
                <el-dropdown-item command="4">已拒绝</el-dropdown-item>
              </el-dropdown-menu>
            </template>
          </el-dropdown>
          <el-button type="info" link @click="contactApplicant(row)">
            联系求职者
          </el-button>
          <el-button type="warning" link @click="viewResume(row)">
            查看简历
          </el-button>
        </template>
      </el-table-column>
    </el-table>
    
    <el-empty v-if="applications.length === 0 && !loading" description="暂无收到的简历" />
    
    <el-dialog v-model="resumeDialogVisible" title="简历详情" width="600px">
      <div v-if="currentApplication" class="resume-detail">
        <el-descriptions :column="2" border>
          <el-descriptions-item label="姓名">
            {{ currentApplication.jobSeeker?.realName || currentApplication.jobSeeker?.user?.username }}
          </el-descriptions-item>
          <el-descriptions-item label="手机号">
            {{ currentApplication.jobSeeker?.phone || '未设置' }}
          </el-descriptions-item>
          <el-descriptions-item label="邮箱">
            {{ currentApplication.jobSeeker?.email || '未设置' }}
          </el-descriptions-item>
          <el-descriptions-item label="学历">
            {{ currentApplication.jobSeeker?.education || '未设置' }}
          </el-descriptions-item>
          <el-descriptions-item label="专业">
            {{ currentApplication.jobSeeker?.major || '未设置' }}
          </el-descriptions-item>
          <el-descriptions-item label="工作年限">
            {{ currentApplication.jobSeeker?.workExperience ? currentApplication.jobSeeker.workExperience + '年' : '未设置' }}
          </el-descriptions-item>
          <el-descriptions-item label="期望职位" :span="2">
            {{ currentApplication.jobSeeker?.expectedPosition || '未设置' }}
          </el-descriptions-item>
          <el-descriptions-item label="期望薪资" :span="2">
            {{ currentApplication.jobSeeker?.expectedSalary || '未设置' }}
          </el-descriptions-item>
          <el-descriptions-item label="自我介绍" :span="2">
            {{ currentApplication.jobSeeker?.selfIntroduction || '未设置' }}
          </el-descriptions-item>
        </el-descriptions>
        
        <div class="resume-actions" style="margin-top: 20px;">
          <el-button v-if="currentApplication.resumeUrl" type="primary" @click="downloadResume">
            下载简历
          </el-button>
          <el-button v-if="currentApplication.coverLetter" @click="showCoverLetter = true">
            查看附言
          </el-button>
        </div>
        
        <el-dialog v-model="showCoverLetter" title="附言" width="500px">
          <p>{{ currentApplication.coverLetter }}</p>
        </el-dialog>
      </div>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import api from '@/api'
import { ElMessage } from 'element-plus'

const router = useRouter()

const loading = ref(false)
const resumeDialogVisible = ref(false)
const showCoverLetter = ref(false)
const currentApplication = ref(null)

const applications = ref([
  {
    id: 1,
    job: { title: '高级前端工程师' },
    jobSeeker: {
      realName: '张三',
      phone: '13800138000',
      email: 'zhangsan@example.com',
      education: '本科',
      workExperience: 3,
      major: '计算机科学与技术',
      expectedPosition: '前端开发工程师',
      expectedSalary: '20K-30K',
      selfIntroduction: '5年前端开发经验，熟练掌握Vue、React等框架...',
      user: { username: 'zhangsan' }
    },
    resumeUrl: '/uploads/resume1.pdf',
    coverLetter: '您好，我对这个职位非常感兴趣，希望能够获得面试机会。',
    status: 1,
    createdAt: '2024-01-15 10:30'
  },
  {
    id: 2,
    job: { title: 'Java开发工程师' },
    jobSeeker: {
      realName: '李四',
      phone: '13900139000',
      email: 'lisi@example.com',
      education: '硕士',
      workExperience: 5,
      major: '软件工程',
      expectedPosition: '后端开发工程师',
      expectedSalary: '25K-35K',
      selfIntroduction: '7年Java开发经验，熟悉Spring生态...',
      user: { username: 'lisi' }
    },
    resumeUrl: '/uploads/resume2.pdf',
    status: 2,
    createdAt: '2024-01-14 14:20'
  },
  {
    id: 3,
    job: { title: '产品经理' },
    jobSeeker: {
      realName: '王五',
      phone: '13700137000',
      email: 'wangwu@example.com',
      education: '本科',
      workExperience: 2,
      major: '市场营销',
      expectedPosition: '产品经理',
      expectedSalary: '15K-25K',
      selfIntroduction: '2年产品相关经验...',
      user: { username: 'wangwu' }
    },
    resumeUrl: '/uploads/resume3.pdf',
    status: 0,
    createdAt: '2024-01-13 09:15'
  }
])

const getStatusType = (status) => {
  const types = ['warning', 'info', 'primary', 'success', 'danger']
  return types[status] || 'info'
}

const getStatusText = (status) => {
  const texts = ['待处理', '已查看', '面试中', '已录用', '已拒绝']
  return texts[status] || '未知'
}

const updateStatus = (row, status) => {
  row.status = parseInt(status)
  ElMessage.success('状态已更新')
}

const contactApplicant = (row) => {
  const applicantUserId = row.jobSeeker?.user?.id
  if (applicantUserId) {
    router.push(`/messages/${applicantUserId}`)
  } else {
    ElMessage.warning('暂无法联系')
  }
}

const viewResume = (row) => {
  currentApplication.value = row
  resumeDialogVisible.value = true
}

const downloadResume = () => {
  ElMessage.info('开始下载简历...')
}
</script>

<style lang="scss" scoped>
.received-applications-page {
  padding: 24px;
  max-width: 1400px;
  margin: 0 auto;
  
  .page-title {
    font-size: 24px;
    font-weight: 600;
    margin-bottom: 24px;
  }
  
  .applicant-info {
    display: flex;
    align-items: center;
    gap: 12px;
    
    .avatar {
      background: linear-gradient(135deg, #667eea, #764ba2);
      color: white;
    }
    
    .info {
      .name {
        font-weight: 500;
        color: #333;
      }
      
      .meta {
        font-size: 12px;
        color: #999;
        margin-top: 2px;
      }
    }
  }
  
  .resume-detail {
    .resume-actions {
      display: flex;
      gap: 12px;
    }
  }
}
</style>
