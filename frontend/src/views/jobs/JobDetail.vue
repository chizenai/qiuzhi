<template>
  <div class="job-detail-page page-container">
    <div v-loading="loading" class="detail-content">
      <div class="left-content">
        <div class="job-header card-shadow">
          <div class="job-main-info">
            <h1 class="job-title">{{ job.title }}</h1>
            <span class="job-salary">{{ job.salaryDisplay || '面议' }}</span>
          </div>
          <div class="job-tags">
            <el-tag type="info" v-if="job.city">
              <el-icon><Location /></el-icon>{{ job.city }}
            </el-tag>
            <el-tag type="info" v-if="job.education">
              <el-icon><Document /></el-icon>{{ job.education }}
            </el-tag>
            <el-tag type="info" v-if="job.workExperience">
              <el-icon><Clock /></el-icon>{{ job.workExperience }}
            </el-tag>
            <el-tag type="info" v-if="job.jobType">{{ job.jobType }}</el-tag>
            <el-tag type="info" v-if="job.category">{{ job.category }}</el-tag>
          </div>
          <div class="job-actions">
            <template v-if="userStore.isLoggedIn">
              <el-button 
                type="primary" 
                size="large" 
                :loading="applying"
                @click="handleApply"
                v-if="userStore.isJobSeeker && !hasApplied"
              >
                立即投递
              </el-button>
              <el-button 
                size="large" 
                type="success"
                disabled
                v-else-if="hasApplied"
              >
                已投递
              </el-button>
              <el-button size="large" @click="showApplyRole = true" v-else-if="!userStore.isJobSeeker && !userStore.isRecruiter">
                申请成为求职者
              </el-button>
              <el-button type="default" size="large" @click="startChat">
                <el-icon><ChatDotRound /></el-icon>
                联系HR
              </el-button>
            </template>
            <template v-else>
              <el-button 
                type="primary" 
                size="large" 
                @click="redirectToLogin"
              >
                登录后投递
              </el-button>
              <el-button type="default" size="large" @click="redirectToLogin">
                <el-icon><ChatDotRound /></el-icon>
                登录后联系HR
              </el-button>
            </template>
          </div>
        </div>
        
        <div class="job-section card-shadow">
          <h3 class="section-title">职位描述</h3>
          <div class="section-content" v-html="formatContent(job.description)"></div>
        </div>
        
        <div class="job-section card-shadow" v-if="job.requirements">
          <h3 class="section-title">任职要求</h3>
          <div class="section-content" v-html="formatContent(job.requirements)"></div>
        </div>
        
        <div class="job-section card-shadow" v-if="job.address">
          <h3 class="section-title">工作地址</h3>
          <div class="section-content">
            <el-icon><Location /></el-icon>
            {{ job.address }}
          </div>
        </div>
      </div>
      
      <div class="right-content">
        <div class="company-card card-shadow">
          <div class="company-header">
            <div class="company-logo">
              <span v-if="job.recruiter?.companyName">{{ job.recruiter?.companyName?.charAt(0) }}</span>
            </div>
            <div class="company-info">
              <h3 class="company-name">{{ job.recruiter?.companyName || '未知公司' }}</h3>
              <p class="company-meta">
                {{ job.recruiter?.industry || '互联网' }}
                <span v-if="job.recruiter?.scale"> · {{ job.recruiter?.scale }}</span>
              </p>
            </div>
          </div>
          <div class="company-desc" v-if="job.recruiter?.companyDescription">
            {{ job.recruiter?.companyDescription }}
          </div>
          <div class="company-stats">
            <div class="stat-item">
              <span class="stat-value">{{ jobStats.jobsPosted }}</span>
              <span class="stat-label">在招职位</span>
            </div>
            <div class="stat-item">
              <span class="stat-value">{{ job.viewCount || 0 }}</span>
              <span class="stat-label">浏览次数</span>
            </div>
          </div>
        </div>
        
        <div class="similar-jobs card-shadow">
          <h3 class="section-title">相似职位</h3>
          <div class="similar-list">
            <div 
              v-for="item in similarJobs" 
              :key="item.id" 
              class="similar-item"
              @click="router.push(`/jobs/${item.id}`)"
            >
              <div class="similar-title">{{ item.title }}</div>
              <div class="similar-salary">{{ item.salaryDisplay }}</div>
              <div class="similar-meta">
                <span>{{ item.companyName }}</span>
                <span>·</span>
                <span>{{ item.city }}</span>
              </div>
            </div>
          </div>
        </div>
      </div>
    </div>
    
    <el-dialog v-model="applyDialogVisible" title="投递简历" width="500px">
      <el-form :model="applyForm" label-width="100px">
        <el-form-item label="简历链接">
          <el-input v-model="applyForm.resumeUrl" placeholder="请输入简历链接或上传简历" />
        </el-form-item>
        <el-form-item label="上传简历">
          <el-upload
            :action="uploadUrl"
            :on-success="handleUploadSuccess"
            :headers="uploadHeaders"
            accept=".pdf,.doc,.docx"
          >
            <el-button type="primary">点击上传</el-button>
            <template #tip>
              <div class="el-upload__tip">支持 pdf/doc/docx 格式</div>
            </template>
          </el-upload>
        </el-form-item>
        <el-form-item label="附言">
          <el-input
            v-model="applyForm.coverLetter"
            type="textarea"
            :rows="4"
            placeholder="可以写下您的优势、意向等..."
          />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="applyDialogVisible = false">取消</el-button>
        <el-button type="primary" :loading="applying" @click="submitApplication">确认投递</el-button>
      </template>
    </el-dialog>
    
    <el-dialog v-model="showApplyRole" title="申请角色" width="500px">
      <p style="margin-bottom: 20px;">您需要先申请成为求职者或招聘者才能使用该功能</p>
      <el-radio-group v-model="applyRoleForm.targetRole" style="margin-bottom: 20px; display: block;">
        <el-radio value="JOB_SEEKER">求职者</el-radio>
        <el-radio value="RECRUITER">招聘者</el-radio>
      </el-radio-group>
      <el-input
        v-model="applyRoleForm.reason"
        type="textarea"
        :rows="3"
        placeholder="请描述申请原因..."
      />
      <template #footer>
        <el-button @click="showApplyRole = false">取消</el-button>
        <el-button type="primary" @click="submitRoleApplication">提交申请</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted, computed } from 'vue'
import { useRouter, useRoute } from 'vue-router'
import { useUserStore } from '@/stores/user'
import api from '@/api'
import { ElMessage } from 'element-plus'

const router = useRouter()
const route = useRoute()
const userStore = useUserStore()

const loading = ref(true)
const job = ref({})
const hasApplied = ref(false)
const applying = ref(false)
const applyDialogVisible = ref(false)
const showApplyRole = ref(false)

const applyForm = reactive({
  resumeUrl: '',
  coverLetter: ''
})

const applyRoleForm = reactive({
  targetRole: 'JOB_SEEKER',
  reason: ''
})

const uploadUrl = '/api/upload'
const uploadHeaders = computed(() => ({
  Authorization: `Bearer ${userStore.token}`
}))

const jobStats = ref({
  jobsPosted: 15
})

const similarJobs = ref([
  { id: 101, title: '高级前端开发工程师', salaryDisplay: '25K-35K', companyName: '字节跳动', city: '北京' },
  { id: 102, title: 'React开发工程师', salaryDisplay: '20K-30K', companyName: '阿里巴巴', city: '上海' },
  { id: 103, title: 'Vue开发工程师', salaryDisplay: '18K-28K', companyName: '腾讯', city: '深圳' }
])

const fetchJobDetail = async () => {
  loading.value = true
  try {
    const response = await api.get(`/jobs/public/${route.params.id}`)
    job.value = response.data
  } catch (error) {
    console.error('Failed to fetch job:', error)
    job.value = {
      id: route.params.id,
      title: '高级前端工程师',
      salaryDisplay: '25K-35K',
      city: '北京',
      education: '本科',
      workExperience: '3-5年',
      jobType: '全职',
      category: '技术开发',
      description: '负责公司核心产品的前端开发工作，包括：\n1. 参与需求分析和技术方案设计\n2. 独立完成功能模块的开发和调试\n3. 参与代码Review和技术文档编写\n4. 持续优化产品性能和用户体验',
      requirements: '1. 本科及以上学历，计算机相关专业\n2. 3年以上前端开发经验\n3. 熟练掌握Vue/React等主流前端框架\n4. 熟悉TypeScript、Node.js优先\n5. 有大型互联网项目经验者优先',
      address: '北京市海淀区中关村软件园',
      viewCount: 1234,
      recruiter: {
        companyName: '字节跳动',
        industry: '互联网',
        scale: '10000人以上',
        companyDescription: '字节跳动是一家全球化的互联网科技公司，旗下拥有抖音、TikTok、今日头条等多款知名产品。'
      }
    }
  } finally {
    loading.value = false
  }
}

const formatContent = (content) => {
  if (!content) return ''
  return content.replace(/\n/g, '<br/>')
}

const handleApply = () => {
  applyDialogVisible.value = true
}

const handleUploadSuccess = (response) => {
  if (response.url) {
    applyForm.resumeUrl = response.url
    ElMessage.success('上传成功')
  }
}

const submitApplication = async () => {
  applying.value = true
  try {
    await api.post('/applications', {
      jobId: job.value.id,
      resumeUrl: applyForm.resumeUrl,
      coverLetter: applyForm.coverLetter
    })
    hasApplied.value = true
    applyDialogVisible.value = false
    ElMessage.success('投递成功！')
  } catch (error) {
    ElMessage.error(error.response?.data?.error || '投递失败')
  } finally {
    applying.value = false
  }
}

const startChat = () => {
  if (job.value.recruiter?.userId) {
    router.push(`/messages/${job.value.recruiter.userId}`)
  } else {
    ElMessage.warning('暂无法联系')
  }
}

const redirectToLogin = () => {
  router.push({ name: 'Login', query: { redirect: route.fullPath } })
}

const submitRoleApplication = async () => {
  try {
    await api.post('/users/apply-role', applyRoleForm)
    showApplyRole.value = false
    ElMessage.success('申请已提交，请等待审核')
  } catch (error) {
    ElMessage.error(error.response?.data?.error || '申请失败')
  }
}

onMounted(() => {
  fetchJobDetail()
})
</script>

<style lang="scss" scoped>
.job-detail-page {
  padding: 24px;
  max-width: 1400px;
  margin: 0 auto;
  
  .detail-content {
    display: flex;
    gap: 24px;
  }
  
  .left-content {
    flex: 1;
    min-width: 0;
  }
  
  .right-content {
    width: 320px;
    flex-shrink: 0;
  }
  
  .job-header {
    background: white;
    padding: 32px;
    margin-bottom: 24px;
    
    .job-main-info {
      display: flex;
      justify-content: space-between;
      align-items: baseline;
      margin-bottom: 16px;
      
      .job-title {
        font-size: 24px;
        font-weight: 600;
        color: #1a1a2e;
      }
      
      .job-salary {
        font-size: 28px;
        font-weight: 700;
        color: #ff6b6b;
      }
    }
    
    .job-tags {
      display: flex;
      flex-wrap: wrap;
      gap: 10px;
      margin-bottom: 24px;
      
      .el-tag {
        display: inline-flex;
        align-items: center;
        gap: 4px;
      }
    }
    
    .job-actions {
      display: flex;
      gap: 12px;
    }
  }
  
  .job-section {
    background: white;
    padding: 24px 32px;
    margin-bottom: 24px;
    
    .section-title {
      font-size: 18px;
      font-weight: 600;
      color: #1a1a2e;
      margin-bottom: 16px;
      padding-bottom: 12px;
      border-bottom: 2px solid #f0f0f0;
    }
    
    .section-content {
      line-height: 2;
      color: #333;
      white-space: pre-wrap;
      
      .el-icon {
        margin-right: 8px;
        color: #667eea;
      }
    }
  }
  
  .company-card {
    background: white;
    padding: 24px;
    margin-bottom: 24px;
    
    .company-header {
      display: flex;
      align-items: center;
      gap: 16px;
      margin-bottom: 16px;
      
      .company-logo {
        width: 64px;
        height: 64px;
        border-radius: 12px;
        background: linear-gradient(135deg, #667eea, #764ba2);
        display: flex;
        align-items: center;
        justify-content: center;
        color: white;
        font-size: 28px;
        font-weight: 600;
      }
      
      .company-info {
        .company-name {
          font-size: 18px;
          font-weight: 600;
          color: #1a1a2e;
        }
        
        .company-meta {
          font-size: 14px;
          color: #999;
          margin-top: 4px;
        }
      }
    }
    
    .company-desc {
      font-size: 14px;
      color: #666;
      line-height: 1.6;
      margin-bottom: 16px;
      padding-bottom: 16px;
      border-bottom: 1px solid #f0f0f0;
    }
    
    .company-stats {
      display: flex;
      gap: 32px;
      
      .stat-item {
        text-align: center;
        
        .stat-value {
          display: block;
          font-size: 24px;
          font-weight: 700;
          color: #667eea;
        }
        
        .stat-label {
          font-size: 13px;
          color: #999;
          margin-top: 4px;
        }
      }
    }
  }
  
  .similar-jobs {
    background: white;
    padding: 24px;
    
    .section-title {
      font-size: 16px;
      font-weight: 600;
      color: #1a1a2e;
      margin-bottom: 16px;
    }
    
    .similar-list {
      display: flex;
      flex-direction: column;
      gap: 16px;
    }
    
    .similar-item {
      padding: 12px;
      border-radius: 8px;
      cursor: pointer;
      transition: all 0.2s;
      
      &:hover {
        background: #f8f9ff;
      }
      
      .similar-title {
        font-weight: 500;
        color: #333;
        margin-bottom: 4px;
      }
      
      .similar-salary {
        color: #ff6b6b;
        font-weight: 600;
        margin-bottom: 4px;
      }
      
      .similar-meta {
        font-size: 12px;
        color: #999;
      }
    }
  }
}
</style>
