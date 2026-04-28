<template>
  <div class="favorites-page page-container">
    <div class="page-header">
      <el-breadcrumb separator="/">
        <el-breadcrumb-item :to="{ path: '/' }">首页</el-breadcrumb-item>
        <el-breadcrumb-item :to="{ path: '/profile' }">个人中心</el-breadcrumb-item>
        <el-breadcrumb-item>我的收藏</el-breadcrumb-item>
      </el-breadcrumb>
      <h2 class="page-title">我的收藏</h2>
    </div>
    
    <div class="jobs-list" v-if="favorites.length > 0">
      <div
        v-for="item in favorites"
        :key="item.id"
        class="job-card"
      >
        <div class="job-info" @click="goToJobDetail(item.jobId)">
          <div class="job-header">
            <h3 class="job-title">{{ item.jobTitle }}</h3>
            <span class="job-salary">{{ item.salaryDisplay }}</span>
          </div>
          <div class="job-meta">
            <el-tag v-if="item.city" size="small" type="info">{{ item.city }}</el-tag>
            <el-tag v-if="item.education" size="small" type="info">{{ item.education }}</el-tag>
            <el-tag v-if="item.workExperience" size="small" type="info">{{ item.workExperience }}</el-tag>
          </div>
        </div>
        <div class="job-actions">
          <el-button type="danger" link @click="removeFavorite(item)">
            <el-icon><Delete /></el-icon> 取消收藏
          </el-button>
          <el-button type="primary" link @click="goToJobDetail(item.jobId)">
            查看详情
          </el-button>
        </div>
      </div>
    </div>
    
    <el-empty v-else description="暂无收藏的职位">
      <el-button type="primary" @click="$router.push('/jobs')">
        去逛逛
      </el-button>
    </el-empty>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import api from '@/api'

const router = useRouter()
const favorites = ref([])

const fetchFavorites = async () => {
  try {
    const response = await api.get('/favorites')
    favorites.value = response.data
  } catch (error) {
    ElMessage.error('获取收藏列表失败')
  }
}

const removeFavorite = async (item) => {
  try {
    await ElMessageBox.confirm('确定要取消收藏该职位吗？', '提示', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    })
    await api.delete(`/favorites/${item.jobId}`)
    ElMessage.success('已取消收藏')
    fetchFavorites()
  } catch (error) {
    if (error !== 'cancel') {
      ElMessage.error('操作失败')
    }
  }
}

const goToJobDetail = (jobId) => {
  router.push(`/jobs/${jobId}`)
}

onMounted(() => {
  fetchFavorites()
})
</script>

<style lang="scss" scoped>
.favorites-page {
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
  
  .jobs-list {
    .job-card {
      background: white;
      border-radius: 12px;
      padding: 20px;
      margin-bottom: 16px;
      border: 1px solid #eee;
      transition: all 0.3s;
      
      &:hover {
        box-shadow: 0 4px 16px rgba(0, 0, 0, 0.08);
      }
      
      .job-info {
        cursor: pointer;
        
        .job-header {
          display: flex;
          justify-content: space-between;
          align-items: center;
          margin-bottom: 12px;
          
          .job-title {
            font-size: 18px;
            font-weight: 600;
            color: #1a1a2e;
            margin: 0;
          }
          
          .job-salary {
            font-size: 18px;
            font-weight: 600;
            color: #ff4d4f;
          }
        }
        
        .job-meta {
          display: flex;
          gap: 8px;
        }
      }
      
      .job-actions {
        display: flex;
        justify-content: flex-end;
        gap: 16px;
        margin-top: 16px;
        padding-top: 16px;
        border-top: 1px solid #f0f0f0;
      }
    }
  }
}
</style>
