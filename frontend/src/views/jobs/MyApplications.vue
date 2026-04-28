<template>
  <div class="my-applications-page page-container">
    <h2 class="page-title">我的投递</h2>
    
    <el-table :data="applications" style="width: 100%" v-loading="loading">
      <el-table-column prop="job.title" label="职位名称" min-width="200">
        <template #default="{ row }">
          <span class="job-title" @click="goToJob(row.job?.id)">{{ row.job?.title }}</span>
        </template>
      </el-table-column>
      <el-table-column prop="job.recruiter.companyName" label="公司名称" width="180">
        <template #default="{ row }">
          {{ row.job?.recruiter?.companyName }}
        </template>
      </el-table-column>
      <el-table-column prop="job.salaryDisplay" label="薪资" width="120">
        <template #default="{ row }">
          <span class="salary">{{ row.job?.salaryDisplay || '面议' }}</span>
        </template>
      </el-table-column>
      <el-table-column prop="status" label="状态" width="120">
        <template #default="{ row }">
          <el-tag :type="getStatusType(row.status)">
            {{ getStatusText(row.status) }}
          </el-tag>
        </template>
      </el-table-column>
      <el-table-column prop="createdAt" label="投递时间" width="180">
        <template #default="{ row }">
          {{ row.createdAt }}
        </template>
      </el-table-column>
      <el-table-column label="操作" width="150" fixed="right">
        <template #default="{ row }">
          <el-button type="primary" link @click="contactRecruiter(row)" v-if="row.status >= 1">
            联系HR
          </el-button>
          <el-button type="info" link @click="goToJob(row.job?.id)">
            查看职位
          </el-button>
        </template>
      </el-table-column>
    </el-table>
    
    <el-empty v-if="applications.length === 0 && !loading" description="暂无投递记录">
      <el-button type="primary" @click="router.push('/jobs')">去看看职位</el-button>
    </el-empty>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import api from '@/api'
import { ElMessage } from 'element-plus'

const router = useRouter()

const loading = ref(false)

const applications = ref([
  {
    id: 1,
    job: {
      id: 1,
      title: '高级前端工程师',
      salaryDisplay: '25K-35K',
      recruiter: { companyName: '字节跳动' }
    },
    status: 1,
    createdAt: '2024-01-15 10:30'
  },
  {
    id: 2,
    job: {
      id: 2,
      title: 'Java开发工程师',
      salaryDisplay: '20K-30K',
      recruiter: { companyName: '阿里巴巴' }
    },
    status: 2,
    createdAt: '2024-01-14 14:20'
  },
  {
    id: 3,
    job: {
      id: 3,
      title: '产品经理',
      salaryDisplay: '18K-25K',
      recruiter: { companyName: '腾讯' }
    },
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

const goToJob = (jobId) => {
  if (jobId) {
    router.push(`/jobs/${jobId}`)
  }
}

const contactRecruiter = (row) => {
  const recruiterUserId = row.job?.recruiter?.userId
  if (recruiterUserId) {
    router.push(`/messages/${recruiterUserId}`)
  } else {
    ElMessage.warning('暂无法联系')
  }
}
</script>

<style lang="scss" scoped>
.my-applications-page {
  padding: 24px;
  max-width: 1400px;
  margin: 0 auto;
  
  .page-title {
    font-size: 24px;
    font-weight: 600;
    margin-bottom: 24px;
  }
  
  .job-title {
    color: #667eea;
    cursor: pointer;
    font-weight: 500;
    
    &:hover {
      text-decoration: underline;
    }
  }
  
  .salary {
    color: #ff6b6b;
    font-weight: 600;
  }
}
</style>
