<template>
  <div class="home-page">
    <section class="hero-section">
      <div class="hero-content">
        <h1 class="hero-title">找到理想工作<br/>开启职业新篇章</h1>
        <p class="hero-subtitle">百万优质职位，智能匹配，快速投递</p>
        <div class="hero-buttons">
          <el-button type="primary" size="large" class="hero-btn" @click="router.push('/jobs')">
            搜索职位
          </el-button>
          <el-button size="large" class="hero-btn-outline" @click="scrollToJobs">
            浏览热门职位
          </el-button>
        </div>
        <div class="hero-stats">
          <div class="stat-item">
            <span class="stat-number">10万+</span>
            <span class="stat-label">活跃职位</span>
          </div>
          <div class="stat-item">
            <span class="stat-number">5万+</span>
            <span class="stat-label">合作企业</span>
          </div>
          <div class="stat-item">
            <span class="stat-number">50万+</span>
            <span class="stat-label">注册用户</span>
          </div>
        </div>
      </div>
      <div class="hero-image">
        <el-icon :size="200" color="rgba(102, 126, 234, 0.2)"><OfficeBuilding /></el-icon>
      </div>
    </section>

    <section class="search-section">
      <div class="search-container">
        <el-form :inline="true" :model="searchForm" class="search-form">
          <el-form-item>
            <el-input 
              v-model="searchForm.keyword" 
              placeholder="搜索职位、公司或关键词" 
              prefix-icon="Search"
              size="large"
              class="search-input"
            />
          </el-form-item>
          <el-form-item>
            <el-select v-model="searchForm.city" placeholder="选择城市" size="large" clearable style="width: 140px;">
              <el-option label="北京" value="北京" />
              <el-option label="上海" value="上海" />
              <el-option label="广州" value="广州" />
              <el-option label="深圳" value="深圳" />
              <el-option label="杭州" value="杭州" />
              <el-option label="成都" value="成都" />
            </el-select>
          </el-form-item>
          <el-form-item>
            <el-select v-model="searchForm.category" placeholder="职位类别" size="large" clearable style="width: 140px;">
              <el-option label="技术开发" value="技术开发" />
              <el-option label="产品设计" value="产品设计" />
              <el-option label="市场营销" value="市场营销" />
              <el-option label="人力资源" value="人力资源" />
              <el-option label="财务金融" value="财务金融" />
            </el-select>
          </el-form-item>
          <el-form-item>
            <el-button type="primary" size="large" @click="handleSearch" class="search-btn">
              <el-icon><Search /></el-icon>
              搜索
            </el-button>
          </el-form-item>
        </el-form>
      </div>
    </section>

    <section class="hot-jobs-section page-container" id="hot-jobs">
      <h2 class="section-title">热门职位</h2>
      <div class="jobs-grid">
        <div v-for="job in jobs" :key="job.id" class="job-card" @click="goToJobDetail(job.id)">
          <div class="job-header">
            <h3 class="job-title">{{ job.title }}</h3>
            <span class="job-salary">{{ job.salaryDisplay || '面议' }}</span>
          </div>
          <div class="job-tags">
            <span class="tag" v-if="job.city">{{ job.city }}</span>
            <span class="tag" v-if="job.education">{{ job.education }}</span>
            <span class="tag" v-if="job.workExperience">{{ job.workExperience }}</span>
          </div>
          <div class="company-info">
            <div class="company-logo" v-if="job.recruiter?.companyName">
              {{ job.recruiter?.companyName?.charAt(0) }}
            </div>
            <div class="company-details">
              <div class="company-name">{{ job.recruiter?.companyName || '未知公司' }}</div>
              <div class="company-meta">
                <span>{{ job.category || '互联网' }}</span>
                <span>·</span>
                <span>{{ job.jobType || '全职' }}</span>
              </div>
            </div>
          </div>
        </div>
      </div>
      <div v-if="jobs.length === 0 && loading" class="loading-container">
        <el-icon class="is-loading" :size="40"><Loading /></el-icon>
      </div>
      <div class="view-more">
        <el-button type="primary" size="large" @click="router.push('/jobs')">
          查看更多职位
          <el-icon><ArrowRight /></el-icon>
        </el-button>
      </div>
    </section>

    <section class="feature-section">
      <div class="page-container">
        <h2 class="section-title center-title">为什么选择我们</h2>
        <div class="features-grid">
          <div class="feature-item">
            <div class="feature-icon blue">
              <el-icon :size="32"><TrendCharts /></el-icon>
            </div>
            <h3>智能匹配</h3>
            <p>基于AI算法，精准匹配人才与职位，提升求职效率</p>
          </div>
          <div class="feature-item">
            <div class="feature-icon green">
              <el-icon :size="32"><Promotion /></el-icon>
            </div>
            <h3>海量职位</h3>
            <p>汇聚十万+优质职位，覆盖各行各业，满足各种需求</p>
          </div>
          <div class="feature-item">
            <div class="feature-icon purple">
              <el-icon :size="32"><ChatDotRound /></el-icon>
            </div>
            <h3>实时沟通</h3>
            <p>求职者与招聘者可实时沟通，快速推进招聘流程</p>
          </div>
          <div class="feature-item">
            <div class="feature-icon orange">
              <el-icon :size="32"><Document /></el-icon>
            </div>
            <h3>在线笔试</h3>
            <p>支持在线笔试功能，高效筛选人才，节省面试时间</p>
          </div>
        </div>
      </div>
    </section>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import api from '@/api'

const router = useRouter()

const searchForm = ref({
  keyword: '',
  city: '',
  category: ''
})

const jobs = ref([])
const loading = ref(false)

const fetchJobs = async () => {
  loading.value = true
  try {
    const response = await api.get('/jobs/public', {
      params: { page: 0, size: 8 }
    })
    jobs.value = response.data.content || []
  } catch (error) {
    console.error('Failed to fetch jobs:', error)
    jobs.value = [
      { id: 1, title: '高级前端工程师', salaryDisplay: '25K-35K', city: '北京', education: '本科', workExperience: '3-5年', category: '技术开发', jobType: '全职', recruiter: { companyName: '字节跳动' } },
      { id: 2, title: 'Java开发工程师', salaryDisplay: '20K-30K', city: '上海', education: '本科', workExperience: '3-5年', category: '技术开发', jobType: '全职', recruiter: { companyName: '阿里巴巴' } },
      { id: 3, title: '产品经理', salaryDisplay: '18K-25K', city: '深圳', education: '本科', workExperience: '1-3年', category: '产品设计', jobType: '全职', recruiter: { companyName: '腾讯' } },
      { id: 4, title: 'UI设计师', salaryDisplay: '12K-18K', city: '杭州', education: '本科', workExperience: '1-3年', category: '产品设计', jobType: '全职', recruiter: { companyName: '美团' } },
      { id: 5, title: 'Python开发工程师', salaryDisplay: '15K-25K', city: '成都', education: '本科', workExperience: '1-3年', category: '技术开发', jobType: '全职', recruiter: { companyName: '滴滴' } },
      { id: 6, title: '数据分析师', salaryDisplay: '18K-28K', city: '广州', education: '本科', workExperience: '3-5年', category: '技术开发', jobType: '全职', recruiter: { companyName: '京东' } }
    ]
  } finally {
    loading.value = false
  }
}

const handleSearch = () => {
  router.push({
    path: '/jobs',
    query: {
      keyword: searchForm.value.keyword,
      city: searchForm.value.city,
      category: searchForm.value.category
    }
  })
}

const goToJobDetail = (id) => {
  router.push(`/jobs/${id}`)
}

const scrollToJobs = () => {
  document.getElementById('hot-jobs')?.scrollIntoView({ behavior: 'smooth' })
}

onMounted(() => {
  fetchJobs()
})
</script>

<style lang="scss" scoped>
.home-page {
  .hero-section {
    background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
    padding: 80px 20px;
    display: flex;
    justify-content: center;
    align-items: center;
    position: relative;
    overflow: hidden;
    
    &::before {
      content: '';
      position: absolute;
      width: 500px;
      height: 500px;
      background: rgba(255, 255, 255, 0.05);
      border-radius: 50%;
      top: -100px;
      right: -100px;
    }
    
    .hero-content {
      max-width: 600px;
      color: white;
      z-index: 1;
      
      .hero-title {
        font-size: 48px;
        font-weight: 700;
        line-height: 1.3;
        margin-bottom: 20px;
      }
      
      .hero-subtitle {
        font-size: 18px;
        opacity: 0.9;
        margin-bottom: 40px;
      }
      
      .hero-buttons {
        display: flex;
        gap: 16px;
        margin-bottom: 60px;
        
        .hero-btn {
          padding: 16px 40px;
          font-size: 16px;
          border-radius: 50px;
          background: white;
          color: #667eea;
          border: none;
          font-weight: 600;
          
          &:hover {
            transform: translateY(-2px);
            box-shadow: 0 8px 30px rgba(0, 0, 0, 0.2);
          }
        }
        
        .hero-btn-outline {
          padding: 16px 40px;
          font-size: 16px;
          border-radius: 50px;
          background: transparent;
          color: white;
          border: 2px solid white;
          font-weight: 600;
          
          &:hover {
            background: white;
            color: #667eea;
          }
        }
      }
      
      .hero-stats {
        display: flex;
        gap: 40px;
        
        .stat-item {
          display: flex;
          flex-direction: column;
          
          .stat-number {
            font-size: 28px;
            font-weight: 700;
          }
          
          .stat-label {
            font-size: 14px;
            opacity: 0.8;
            margin-top: 4px;
          }
        }
      }
    }
    
    .hero-image {
      margin-left: 60px;
    }
  }
  
  .search-section {
    background: transparent;
    padding: 0 20px;
    margin-top: -40px;
    position: relative;
    z-index: 10;
    
    .search-container {
      max-width: 1200px;
      margin: 0 auto;
      background: white;
      padding: 32px 40px;
      border-radius: 16px;
      box-shadow: 0 10px 40px rgba(0, 0, 0, 0.1);
      
      .search-form {
        display: flex;
        gap: 12px;
        align-items: center;
        justify-content: center;
        flex-wrap: nowrap;
        width: 100%;
        
        .el-form-item {
          margin-bottom: 0;
          flex-shrink: 0;
        }
        
        .el-form-item:first-child {
          flex: 1;
          min-width: 0;
        }
        
        .search-input {
          width: 100%;
        }
        
        .search-btn {
          background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
          border: none;
          white-space: nowrap;
          padding-left: 32px;
          padding-right: 32px;
        }
      }
    }
  }
  
  .hot-jobs-section {
    padding: 60px 20px;
    
    .jobs-grid {
      display: grid;
      grid-template-columns: repeat(auto-fill, minmax(350px, 1fr));
      gap: 24px;
    }
    
    .loading-container {
      text-align: center;
      padding: 60px;
    }
    
    .view-more {
      text-align: center;
      margin-top: 40px;
    }
  }
  
  .feature-section {
    background: #f8f9ff;
    padding: 80px 0;
    
    .center-title {
      text-align: center;
      
      &::after {
        left: 50%;
        transform: translateX(-50%);
      }
    }
    
    .features-grid {
      display: grid;
      grid-template-columns: repeat(auto-fit, minmax(250px, 1fr));
      gap: 40px;
      margin-top: 50px;
      
      .feature-item {
        text-align: center;
        padding: 30px;
        background: white;
        border-radius: 16px;
        transition: all 0.3s;
        
        &:hover {
          transform: translateY(-8px);
          box-shadow: 0 20px 40px rgba(102, 126, 234, 0.15);
        }
        
        .feature-icon {
          width: 80px;
          height: 80px;
          border-radius: 20px;
          display: flex;
          align-items: center;
          justify-content: center;
          margin: 0 auto 20px;
          color: white;
          
          &.blue { background: linear-gradient(135deg, #667eea, #4facfe); }
          &.green { background: linear-gradient(135deg, #43e97b, #38f9d7); }
          &.purple { background: linear-gradient(135deg, #fa709a, #fee140); }
          &.orange { background: linear-gradient(135deg, #f093fb, #f5576c); }
        }
        
        h3 {
          font-size: 20px;
          font-weight: 600;
          margin-bottom: 12px;
          color: #1a1a2e;
        }
        
        p {
          color: #666;
          font-size: 14px;
          line-height: 1.6;
        }
      }
    }
  }
}
</style>
