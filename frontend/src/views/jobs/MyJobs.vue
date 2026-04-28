<template>
  <div class="my-jobs-page page-container">
    <div class="page-header">
      <h2 class="page-title">我的职位</h2>
      <el-button type="primary" @click="router.push('/publish-job')">
        <el-icon><Plus /></el-icon>
        发布新职位
      </el-button>
    </div>
    
    <el-table :data="jobs" style="width: 100%" v-loading="loading">
      <el-table-column prop="title" label="职位名称" min-width="200">
        <template #default="{ row }">
          <span class="job-title">{{ row.title }}</span>
        </template>
      </el-table-column>
      <el-table-column prop="salaryDisplay" label="薪资" width="120">
        <template #default="{ row }">
          <span class="salary">{{ row.salaryDisplay || '面议' }}</span>
        </template>
      </el-table-column>
      <el-table-column prop="city" label="城市" width="100" />
      <el-table-column prop="viewCount" label="浏览量" width="100" />
      <el-table-column prop="status" label="状态" width="100">
        <template #default="{ row }">
          <el-tag :type="row.status === 1 ? 'success' : 'info'">
            {{ row.status === 1 ? '发布中' : '已下线' }}
          </el-tag>
        </template>
      </el-table-column>
      <el-table-column prop="createdAt" label="发布时间" width="180" />
      <el-table-column label="操作" width="200" fixed="right">
        <template #default="{ row }">
          <el-button type="primary" link @click="toggleStatus(row)">
            {{ row.status === 1 ? '下线' : '上线' }}
          </el-button>
          <el-button type="info" link @click="goToDetail(row.id)">
            查看
          </el-button>
          <el-button type="danger" link @click="deleteJob(row)">
            删除
          </el-button>
        </template>
      </el-table-column>
    </el-table>
    
    <el-empty v-if="jobs.length === 0 && !loading" description="暂无发布的职位">
      <el-button type="primary" @click="router.push('/publish-job')">发布第一个职位</el-button>
    </el-empty>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import api from '@/api'
import { ElMessage, ElMessageBox } from 'element-plus'

const router = useRouter()

const loading = ref(false)

const jobs = ref([
  {
    id: 1,
    title: '高级前端工程师',
    salaryDisplay: '25K-35K',
    city: '北京',
    viewCount: 1234,
    status: 1,
    createdAt: '2024-01-10 10:30'
  },
  {
    id: 2,
    title: 'Java开发工程师',
    salaryDisplay: '20K-30K',
    city: '上海',
    viewCount: 987,
    status: 1,
    createdAt: '2024-01-08 14:20'
  },
  {
    id: 3,
    title: '产品经理',
    salaryDisplay: '18K-25K',
    city: '深圳',
    viewCount: 654,
    status: 0,
    createdAt: '2024-01-05 09:15'
  }
])

const toggleStatus = (row) => {
  row.status = row.status === 1 ? 0 : 1
  ElMessage.success(row.status === 1 ? '已上线' : '已下线')
}

const goToDetail = (id) => {
  router.push(`/jobs/${id}`)
}

const deleteJob = async (row) => {
  try {
    await ElMessageBox.confirm('确定要删除该职位吗？', '提示', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    })
    
    jobs.value = jobs.value.filter(j => j.id !== row.id)
    ElMessage.success('删除成功')
  } catch {
    // 用户取消
  }
}
</script>

<style lang="scss" scoped>
.my-jobs-page {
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
      margin: 0;
    }
  }
  
  .job-title {
    color: #667eea;
    font-weight: 500;
  }
  
  .salary {
    color: #ff6b6b;
    font-weight: 600;
  }
}
</style>
