<template>
  <div class="exam-list-page page-container">
    <div class="page-header">
      <h2 class="page-title">笔试管理</h2>
      <el-button 
        type="primary" 
        @click="router.push('/exams/create')"
        v-if="userStore.isRecruiter"
      >
        <el-icon><Plus /></el-icon>
        创建笔试
      </el-button>
    </div>
    
    <el-tabs v-model="activeTab">
      <el-tab-pane label="我创建的笔试" name="created" v-if="userStore.isRecruiter">
        <div class="exam-grid">
          <div 
            v-for="exam in createdExams" 
            :key="exam.id"
            class="exam-card"
            @click="goToDetail(exam.id)"
          >
            <div class="exam-header">
              <h3 class="exam-title">{{ exam.title }}</h3>
              <el-tag :type="getStatusType(exam.status)">
                {{ getStatusText(exam.status) }}
              </el-tag>
            </div>
            <p class="exam-desc">{{ exam.description || '暂无描述' }}</p>
            <div class="exam-stats">
              <div class="stat">
                <el-icon><Timer /></el-icon>
                <span>{{ exam.duration }} 分钟</span>
              </div>
              <div class="stat">
                <el-icon><Trophy /></el-icon>
                <span>满分 {{ exam.totalScore }} 分</span>
              </div>
              <div class="stat">
                <el-icon><CircleCheck /></el-icon>
                <span>及格 {{ exam.passScore }} 分</span>
              </div>
            </div>
            <div class="exam-actions" @click.stop>
              <el-button size="small" @click="goToDetail(exam.id)">
                查看详情
              </el-button>
              <el-button 
                v-if="exam.status === 0" 
                size="small" 
                type="primary"
                @click="publishExam(exam.id)"
              >
                发布
              </el-button>
            </div>
          </div>
          
          <el-empty v-if="createdExams.length === 0" description="暂无创建的笔试" />
        </div>
      </el-tab-pane>
      
      <el-tab-pane label="分配给我的笔试" name="assigned">
        <div class="exam-grid">
          <div 
            v-for="assignment in assignedExams" 
            :key="assignment.id"
            class="exam-card"
          >
            <div class="exam-header">
              <h3 class="exam-title">{{ assignment.exam?.title || '笔试' }}</h3>
              <el-tag :type="getAssignmentStatusType(assignment.status)">
                {{ getAssignmentStatusText(assignment.status) }}
              </el-tag>
            </div>
            <div class="exam-stats">
              <div class="stat">
                <el-icon><Timer /></el-icon>
                <span>{{ assignment.exam?.duration || 60 }} 分钟</span>
              </div>
              <div v-if="assignment.score !== null" class="stat">
                <el-icon><Trophy /></el-icon>
                <span>得分 {{ assignment.score }} 分</span>
              </div>
            </div>
            <div class="exam-actions">
              <el-button 
                v-if="assignment.status === 0" 
                type="primary" 
                @click="startExam(assignment.id)"
              >
                开始考试
              </el-button>
              <el-button 
                v-else-if="assignment.status === 1" 
                type="primary" 
                @click="startExam(assignment.id)"
              >
                继续考试
              </el-button>
              <el-button 
                v-else
                @click="viewExamResults(assignment)"
              >
                查看结果
              </el-button>
            </div>
          </div>
          
          <el-empty v-if="assignedExams.length === 0" description="暂无分配的笔试" />
        </div>
      </el-tab-pane>
      
      <el-tab-pane label="收到的笔试成绩" name="received" v-if="userStore.isRecruiter">
        <el-table :data="receivedExams" style="width: 100%">
          <el-table-column prop="exam.title" label="笔试名称" width="200" />
          <el-table-column prop="jobSeeker.realName" label="求职者" width="120">
            <template #default="{ row }">
              {{ row.jobSeeker?.realName || row.jobSeeker?.user?.username || '未知' }}
            </template>
          </el-table-column>
          <el-table-column prop="score" label="得分" width="100">
            <template #default="{ row }">
              <span :style="{ color: row.score >= (row.exam?.passScore || 60) ? '#52c41a' : '#ff4d4f' }">
                {{ row.score ?? '未评分' }}
              </span>
            </template>
          </el-table-column>
          <el-table-column prop="status" label="状态" width="120">
            <template #default="{ row }">
              <el-tag :type="getAssignmentStatusType(row.status)">
                {{ getAssignmentStatusText(row.status) }}
              </el-tag>
            </template>
          </el-table-column>
          <el-table-column prop="submitTime" label="提交时间" width="180">
            <template #default="{ row }">
              {{ row.submitTime || '-' }}
            </template>
          </el-table-column>
        </el-table>
        
        <el-empty v-if="receivedExams.length === 0" description="暂无收到的笔试成绩" />
      </el-tab-pane>
    </el-tabs>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { useUserStore } from '@/stores/user'
import api from '@/api'
import { ElMessage } from 'element-plus'

const router = useRouter()
const userStore = useUserStore()

const activeTab = ref(userStore.isRecruiter ? 'created' : 'assigned')

const createdExams = ref([
  {
    id: 1,
    title: '前端开发工程师笔试',
    description: '考察前端基础技术能力，包括JavaScript、CSS、Vue等',
    duration: 60,
    totalScore: 100,
    passScore: 60,
    status: 1
  },
  {
    id: 2,
    title: 'Java开发工程师笔试',
    description: '考察Java基础、Spring框架、数据库等知识',
    duration: 90,
    totalScore: 100,
    passScore: 60,
    status: 0
  }
])

const assignedExams = ref([
  {
    id: 101,
    exam: { title: '前端开发工程师笔试', duration: 60, passScore: 60 },
    status: 0,
    score: null
  },
  {
    id: 102,
    exam: { title: 'Java开发工程师笔试', duration: 90, passScore: 60 },
    status: 3,
    score: 85
  }
])

const receivedExams = ref([
  {
    exam: { title: '前端开发工程师笔试', passScore: 60 },
    jobSeeker: { realName: '张三', user: { username: 'zhangsan' } },
    score: 85,
    status: 3,
    submitTime: '2024-01-15 14:30'
  },
  {
    exam: { title: '前端开发工程师笔试', passScore: 60 },
    jobSeeker: { realName: '李四', user: { username: 'lisi' } },
    score: 55,
    status: 3,
    submitTime: '2024-01-14 16:00'
  }
])

const getStatusType = (status) => {
  const types = ['info', 'success', 'warning']
  return types[status] || 'info'
}

const getStatusText = (status) => {
  const texts = ['草稿', '已发布', '已归档']
  return texts[status] || '未知'
}

const getAssignmentStatusType = (status) => {
  const types = ['warning', 'primary', 'info', 'success']
  return types[status] || 'info'
}

const getAssignmentStatusText = (status) => {
  const texts = ['待开始', '进行中', '已提交', '已评分']
  return texts[status] || '未知'
}

const goToDetail = (id) => {
  router.push(`/exams/${id}`)
}

const publishExam = async (id) => {
  try {
    await api.post(`/exams/${id}/publish`)
    const exam = createdExams.value.find(e => e.id === id)
    if (exam) exam.status = 1
    ElMessage.success('发布成功')
  } catch (error) {
    ElMessage.error('发布失败')
  }
}

const startExam = (assignmentId) => {
  router.push(`/exams/take/${assignmentId}`)
}

const viewExamResults = (assignment) => {
  ElMessage.info(`考试得分: ${assignment.score} 分`)
}
</script>

<style lang="scss" scoped>
.exam-list-page {
  padding: 24px;
  max-width: 1400px;
  margin: 0 auto;
  
  .page-header {
    display: flex;
    justify-content: space-between;
    align-items: center;
    margin-bottom: 24px;
    
    .page-title {
      font-size: 24px;
      font-weight: 600;
      color: #1a1a2e;
    }
  }
  
  .exam-grid {
    display: grid;
    grid-template-columns: repeat(auto-fill, minmax(350px, 1fr));
    gap: 24px;
    margin-top: 20px;
  }
  
  .exam-card {
    background: white;
    border-radius: 12px;
    padding: 24px;
    cursor: pointer;
    transition: all 0.3s;
    border: 1px solid #eee;
    
    &:hover {
      border-color: #667eea;
      box-shadow: 0 8px 30px rgba(102, 126, 234, 0.15);
    }
    
    .exam-header {
      display: flex;
      justify-content: space-between;
      align-items: flex-start;
      margin-bottom: 12px;
      
      .exam-title {
        font-size: 18px;
        font-weight: 600;
        color: #1a1a2e;
        flex: 1;
        margin-right: 12px;
      }
    }
    
    .exam-desc {
      color: #666;
      font-size: 14px;
      line-height: 1.6;
      margin-bottom: 16px;
    }
    
    .exam-stats {
      display: flex;
      gap: 20px;
      margin-bottom: 16px;
      padding-bottom: 16px;
      border-bottom: 1px solid #f0f0f0;
      
      .stat {
        display: flex;
        align-items: center;
        gap: 6px;
        font-size: 13px;
        color: #999;
        
        .el-icon {
          color: #667eea;
        }
      }
    }
    
    .exam-actions {
      display: flex;
      gap: 12px;
    }
  }
}
</style>
