<template>
  <div class="job-list-page page-container">
    <div class="search-box">
      <el-form :inline="true" :model="searchForm" class="search-form">
        <el-form-item label="关键词">
          <el-input 
            v-model="searchForm.keyword" 
            placeholder="搜索职位、公司或关键词" 
            prefix-icon="Search"
            clearable
            @clear="handleSearch"
            @keyup.enter="handleSearch"
          />
        </el-form-item>
        <el-form-item label="城市">
          <el-select v-model="searchForm.city" placeholder="选择城市" clearable @change="handleSearch" style="width: 130px;">
            <el-option label="北京" value="北京" />
            <el-option label="上海" value="上海" />
            <el-option label="广州" value="广州" />
            <el-option label="深圳" value="深圳" />
            <el-option label="杭州" value="杭州" />
            <el-option label="成都" value="成都" />
          </el-select>
        </el-form-item>
        <el-form-item label="类别">
          <el-select v-model="searchForm.category" placeholder="职位类别" clearable @change="handleSearch" style="width: 130px;">
            <el-option label="技术开发" value="技术开发" />
            <el-option label="产品设计" value="产品设计" />
            <el-option label="市场营销" value="市场营销" />
            <el-option label="人力资源" value="人力资源" />
            <el-option label="财务金融" value="财务金融" />
          </el-select>
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="handleSearch">
            <el-icon><Search /></el-icon>
            搜索
          </el-button>
        </el-form-item>
      </el-form>
    </div>

    <div class="content-area">
      <div class="jobs-area">
        <div class="results-header">
          <h3>共 {{ total }} 个职位</h3>
        </div>
        
        <div class="jobs-list" v-loading="loading">
          <div 
            v-for="job in jobs" 
            :key="job.id" 
            class="job-card"
            @click="goToDetail(job.id)"
          >
            <div class="job-main">
              <div class="job-info">
                <h3 class="job-title">{{ job.title }}</h3>
                <span class="job-salary">{{ job.salaryDisplay || '面议' }}</span>
              </div>
              <div class="job-tags">
                <el-tag type="info" size="small" v-if="job.city">
                  <el-icon><Location /></el-icon>
                  {{ job.city }}
                </el-tag>
                <el-tag type="info" size="small" v-if="job.education">
                  <el-icon><Document /></el-icon>
                  {{ job.education }}
                </el-tag>
                <el-tag type="info" size="small" v-if="job.workExperience">
                  <el-icon><Clock /></el-icon>
                  {{ job.workExperience }}
                </el-tag>
                <el-tag type="info" size="small" v-if="job.jobType">
                  {{ job.jobType }}
                </el-tag>
              </div>
              <p class="job-desc" v-if="job.description">
                {{ job.description.substring(0, 100) }}...
              </p>
            </div>
            <div class="job-company">
              <div class="company-logo" v-if="job.recruiter?.companyLogo">
                <img :src="job.recruiter.companyLogo" />
              </div>
              <div class="company-logo default" v-else>
                {{ job.recruiter?.companyName?.charAt(0) || '未知' }}
              </div>
              <div class="company-info">
                <div class="company-name">{{ job.recruiter?.companyName || '未知公司' }}</div>
                <div class="company-meta">
                  <span>{{ job.category || '互联网' }}</span>
                  <span>·</span>
                  <span>{{ job.viewCount || 0 }} 次浏览</span>
                </div>
              </div>
            </div>
          </div>
          
          <el-empty v-if="jobs.length === 0 && !loading" description="暂无职位" />
        </div>
        
        <div class="pagination-area" v-if="total > 0">
          <el-pagination
            v-model:current-page="currentPage"
            v-model:page-size="pageSize"
            :page-sizes="[10, 20, 50]"
            layout="total, sizes, prev, pager, next, jumper"
            :total="total"
            @size-change="handleSearch"
            @current-change="handleSearch"
          />
        </div>
      </div>
      
      <div class="side-panel">
        <div class="side-card">
          <h4 class="side-title">热门城市</h4>
          <div class="city-list">
            <el-tag 
              v-for="city in hotCities" 
              :key="city"
              :type="searchForm.city === city ? 'primary' : 'info'"
              class="city-tag"
              @click="searchForm.city = searchForm.city === city ? '' : city; handleSearch()"
            >
              {{ city }}
            </el-tag>
          </div>
        </div>
        
        <div class="side-card">
          <h4 class="side-title">热门类别</h4>
          <div class="category-list">
            <el-tag 
              v-for="cat in hotCategories" 
              :key="cat"
              :type="searchForm.category === cat ? 'primary' : 'info'"
              class="category-tag"
              @click="searchForm.category = searchForm.category === cat ? '' : cat; handleSearch()"
            >
              {{ cat }}
            </el-tag>
          </div>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted, watch } from 'vue'
import { useRouter, useRoute } from 'vue-router'
import api from '@/api'

const router = useRouter()
const route = useRoute()

const loading = ref(false)
const jobs = ref([])
const total = ref(0)
const currentPage = ref(1)
const pageSize = ref(10)

const searchForm = reactive({
  keyword: '',
  city: '',
  category: ''
})

const hotCities = ['北京', '上海', '深圳', '杭州', '广州', '成都']
const hotCategories = ['技术开发', '产品设计', '市场营销', '人力资源', '财务金融']

const fetchJobs = async () => {
  loading.value = true
  try {
    const response = await api.get('/jobs/public/search', {
      params: {
        keyword: searchForm.keyword,
        city: searchForm.city,
        category: searchForm.category,
        page: currentPage.value - 1,
        size: pageSize.value
      }
    })
    jobs.value = response.data.content || []
    total.value = response.data.totalElements || 0
    
    if (jobs.value.length === 0) {
      jobs.value = [
        { id: 1, title: '高级前端工程师', salaryDisplay: '25K-35K', city: '北京', education: '本科', workExperience: '3-5年', category: '技术开发', jobType: '全职', description: '负责公司核心产品的前端开发工作...', viewCount: 1234, recruiter: { companyName: '字节跳动' } },
        { id: 2, title: 'Java开发工程师', salaryDisplay: '20K-30K', city: '上海', education: '本科', workExperience: '3-5年', category: '技术开发', jobType: '全职', description: '参与公司核心业务系统的设计与开发...', viewCount: 987, recruiter: { companyName: '阿里巴巴' } },
        { id: 3, title: '产品经理', salaryDisplay: '18K-25K', city: '深圳', education: '本科', workExperience: '1-3年', category: '产品设计', jobType: '全职', description: '负责产品规划、需求分析和产品设计...', viewCount: 765, recruiter: { companyName: '腾讯' } },
        { id: 4, title: 'UI设计师', salaryDisplay: '12K-18K', city: '杭州', education: '本科', workExperience: '1-3年', category: '产品设计', jobType: '全职', description: '负责产品界面设计、视觉设计...', viewCount: 543, recruiter: { companyName: '美团' } },
        { id: 5, title: 'Python开发工程师', salaryDisplay: '15K-25K', city: '成都', education: '本科', workExperience: '1-3年', category: '技术开发', jobType: '全职', description: '负责数据处理和分析相关开发...', viewCount: 432, recruiter: { companyName: '滴滴' } },
        { id: 6, title: '数据分析师', salaryDisplay: '18K-28K', city: '广州', education: '本科', workExperience: '3-5年', category: '技术开发', jobType: '全职', description: '负责业务数据分析和报告...', viewCount: 321, recruiter: { companyName: '京东' } }
      ]
      total.value = 50
    }
  } catch (error) {
    console.error('Failed to fetch jobs:', error)
  } finally {
    loading.value = false
  }
}

const handleSearch = () => {
  currentPage.value = 1
  fetchJobs()
}

const goToDetail = (id) => {
  router.push(`/jobs/${id}`)
}

onMounted(() => {
  if (route.query.keyword) searchForm.keyword = route.query.keyword
  if (route.query.city) searchForm.city = route.query.city
  if (route.query.category) searchForm.category = route.query.category
  fetchJobs()
})
</script>

<style lang="scss" scoped>
.job-list-page {
  padding: 24px;
  max-width: 1400px;
  margin: 0 auto;
  
  .content-area {
    display: flex;
    gap: 24px;
    margin-top: 24px;
  }
  
  .jobs-area {
    flex: 1;
    min-width: 0;
    
    .results-header {
      margin-bottom: 16px;
      
      h3 {
        font-size: 16px;
        color: #333;
      }
    }
    
    .jobs-list {
      display: flex;
      flex-direction: column;
      gap: 16px;
    }
    
    .job-card {
      background: white;
      border-radius: 12px;
      padding: 20px;
      cursor: pointer;
      transition: all 0.3s;
      border: 1px solid #eee;
      
      &:hover {
        border-color: #667eea;
        box-shadow: 0 8px 30px rgba(102, 126, 234, 0.15);
      }
      
      .job-main {
        .job-info {
          display: flex;
          justify-content: space-between;
          align-items: center;
          margin-bottom: 12px;
          
          .job-title {
            font-size: 18px;
            font-weight: 600;
            color: #1a1a2e;
          }
          
          .job-salary {
            font-size: 20px;
            font-weight: 700;
            color: #ff6b6b;
          }
        }
        
        .job-tags {
          display: flex;
          gap: 8px;
          margin-bottom: 12px;
          
          .el-tag {
            display: inline-flex;
            align-items: center;
            gap: 4px;
          }
        }
        
        .job-desc {
          color: #666;
          font-size: 14px;
          line-height: 1.6;
        }
      }
      
      .job-company {
        margin-top: 16px;
        padding-top: 16px;
        border-top: 1px solid #f0f0f0;
        display: flex;
        align-items: center;
        gap: 12px;
        
        .company-logo {
          width: 48px;
          height: 48px;
          border-radius: 8px;
          overflow: hidden;
          
          &.default {
            background: linear-gradient(135deg, #667eea, #764ba2);
            display: flex;
            align-items: center;
            justify-content: center;
            color: white;
            font-weight: 600;
            font-size: 18px;
          }
          
          img {
            width: 100%;
            height: 100%;
            object-fit: cover;
          }
        }
        
        .company-info {
          .company-name {
            font-weight: 500;
            color: #333;
          }
          
          .company-meta {
            font-size: 13px;
            color: #999;
            margin-top: 4px;
          }
        }
      }
    }
    
    .pagination-area {
      margin-top: 24px;
      display: flex;
      justify-content: center;
    }
  }
  
  .side-panel {
    width: 280px;
    flex-shrink: 0;
    
    .side-card {
      background: white;
      border-radius: 12px;
      padding: 20px;
      margin-bottom: 16px;
      
      .side-title {
        font-size: 16px;
        font-weight: 600;
        color: #1a1a2e;
        margin-bottom: 16px;
      }
      
      .city-list, .category-list {
        display: flex;
        flex-wrap: wrap;
        gap: 8px;
        
        .city-tag, .category-tag {
          cursor: pointer;
          transition: all 0.2s;
        }
      }
    }
  }
}
</style>
