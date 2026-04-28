<template>
  <div class="help-center-page page-container">
    <div class="page-header">
      <h2 class="page-title">帮助中心</h2>
      <p class="page-desc">常见问题解答，助您快速上手</p>
    </div>
    
    <div class="search-section">
      <el-input
        v-model="searchKeyword"
        placeholder="搜索常见问题..."
        size="large"
        prefix-icon="Search"
        clearable
        style="max-width: 500px;"
        @clear="handleSearch"
        @keyup.enter="handleSearch"
      >
        <template #append>
          <el-button @click="handleSearch">搜索</el-button>
        </template>
      </el-input>
    </div>
    
    <div class="category-section">
      <div
        v-for="category in categories"
        :key="category"
        class="category-card"
        @click="selectCategory(category)"
        :class="{ active: selectedCategory === category }"
      >
        <div class="category-icon" :class="getCategoryIconClass(category)">
          <el-icon :size="32">
            <component :is="getCategoryIcon(category)" />
          </el-icon>
        </div>
        <div class="category-info">
          <h3 class="category-name">{{ category }}</h3>
          <p class="category-count">{{ getCategoryCount(category) }} 个问题</p>
        </div>
      </div>
    </div>
    
    <div class="faq-section" v-if="filteredFAQs.length > 0">
      <h3 class="section-title">
        {{ selectedCategory ? selectedCategory : '全部问题' }}
      </h3>
      <el-collapse v-model="activeNames">
        <el-collapse-item
          v-for="item in filteredFAQs"
          :key="item.id"
          :name="item.id"
        >
          <template #title>
            <div class="faq-title">
              <span class="question-number">Q{{ item.id }}.</span>
              <span>{{ item.question }}</span>
            </div>
          </template>
          <div class="faq-answer">
            <div class="answer-label">A:</div>
            <div class="answer-content">{{ item.answer }}</div>
          </div>
        </el-collapse-item>
      </el-collapse>
    </div>
    
    <el-empty v-else description="暂无相关问题" />
  </div>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import api from '@/api'

const searchKeyword = ref('')
const selectedCategory = ref('')
const faqs = ref([])
const activeNames = ref([])

const categories = computed(() => {
  const cats = [...new Set(faqs.value.map(f => f.category))]
  return cats
})

const filteredFAQs = computed(() => {
  let result = [...faqs.value]
  
  if (selectedCategory.value) {
    result = result.filter(f => f.category === selectedCategory.value)
  }
  
  if (searchKeyword.value) {
    const keyword = searchKeyword.value.toLowerCase()
    result = result.filter(f => 
      f.question.toLowerCase().includes(keyword) || 
      f.answer.toLowerCase().includes(keyword)
    )
  }
  
  return result
})

const getCategoryIcon = (category) => {
  const icons = {
    '账户相关': 'User',
    '求职者相关': 'UserFilled',
    '招聘者相关': 'OfficeBuilding',
    '其他问题': 'QuestionFilled'
  }
  return icons[category] || 'QuestionFilled'
}

const getCategoryIconClass = (category) => {
  const classes = {
    '账户相关': 'account',
    '求职者相关': 'jobseeker',
    '招聘者相关': 'recruiter',
    '其他问题': 'other'
  }
  return classes[category] || 'other'
}

const getCategoryCount = (category) => {
  return faqs.value.filter(f => f.category === category).length
}

const selectCategory = (category) => {
  selectedCategory.value = selectedCategory.value === category ? '' : category
}

const handleSearch = () => {
  // 搜索功能通过 computed 属性自动处理
}

const fetchFAQs = async () => {
  try {
    const response = await api.get('/faq/list')
    faqs.value = response.data
  } catch (error) {
    faqs.value = [
      { id: 1, category: '账户相关', question: '如何注册账号？', answer: '点击首页右上角的"注册"按钮，填写用户名、邮箱、密码，并选择您的角色（求职者或招聘者），完成注册后即可登录使用。' },
      { id: 2, category: '账户相关', question: '忘记密码怎么办？', answer: '在登录页面点击"忘记密码"链接，输入您的用户名，系统会显示您注册时设置的密保问题，回答正确后即可重置密码。' },
      { id: 3, category: '求职者相关', question: '如何编辑简历？', answer: '登录后，点击右上角头像进入个人中心，选择"简历编辑"即可完善您的个人简历信息。' },
      { id: 4, category: '招聘者相关', question: '如何发布职位？', answer: '登录后，点击顶部导航的"发布职位"，填写职位信息（包括职位名称、薪资、要求等），提交后即可发布。' },
      { id: 5, category: '其他问题', question: '系统支持哪些浏览器？', answer: '本系统支持主流现代浏览器，包括 Chrome、Firefox、Safari、Edge 等。' }
    ]
  }
}

onMounted(() => {
  fetchFAQs()
})
</script>

<style lang="scss" scoped>
.help-center-page {
  padding: 24px;
  max-width: 1000px;
  margin: 0 auto;
  
  .page-header {
    text-align: center;
    margin-bottom: 40px;
    
    .page-title {
      font-size: 32px;
      font-weight: 700;
      color: #1a1a2e;
      margin-bottom: 12px;
    }
    
    .page-desc {
      color: #666;
      font-size: 16px;
    }
  }
  
  .search-section {
    display: flex;
    justify-content: center;
    margin-bottom: 40px;
  }
  
  .category-section {
    display: grid;
    grid-template-columns: repeat(auto-fit, minmax(200px, 1fr));
    gap: 20px;
    margin-bottom: 40px;
    
    .category-card {
      display: flex;
      align-items: center;
      padding: 20px;
      background: white;
      border-radius: 12px;
      cursor: pointer;
      transition: all 0.3s;
      border: 2px solid transparent;
      
      &:hover {
        box-shadow: 0 4px 16px rgba(0, 0, 0, 0.1);
      }
      
      &.active {
        border-color: #667eea;
        background: #f8f9ff;
      }
      
      .category-icon {
        width: 56px;
        height: 56px;
        border-radius: 12px;
        display: flex;
        align-items: center;
        justify-content: center;
        margin-right: 16px;
        
        &.account {
          background: linear-gradient(135deg, #667eea, #764ba2);
          color: white;
        }
        
        &.jobseeker {
          background: linear-gradient(135deg, #4facfe, #00f2fe);
          color: white;
        }
        
        &.recruiter {
          background: linear-gradient(135deg, #43e97b, #38f9d7);
          color: white;
        }
        
        &.other {
          background: linear-gradient(135deg, #fa709a, #fee140);
          color: white;
        }
      }
      
      .category-info {
        .category-name {
          font-size: 16px;
          font-weight: 600;
          color: #1a1a2e;
          margin-bottom: 4px;
        }
        
        .category-count {
          font-size: 13px;
          color: #999;
        }
      }
    }
  }
  
  .faq-section {
    .section-title {
      font-size: 18px;
      font-weight: 600;
      color: #1a1a2e;
      margin-bottom: 20px;
      padding-left: 12px;
      border-left: 4px solid #667eea;
    }
    
    :deep(.el-collapse) {
      background: #fff;
      border-radius: 12px;
      overflow: hidden;
    }
    
    :deep(.el-collapse-item__header) {
      font-weight: 500;
      padding-left: 24px !important;
      padding-right: 24px !important;
    }
    
    .faq-title {
      display: flex;
      align-items: center;
      
      .question-number {
        color: #667eea;
        font-weight: 600;
        margin-right: 12px;
      }
    }
    
    :deep(.el-collapse-item__wrap) {
      background-color: #f8f9ff;
      border-top: 1px solid #ebeef5;
    }
    
    :deep(.el-collapse-item__content) {
      padding: 20px 24px !important;
    }
    
    .faq-answer {
      display: flex;
      padding: 16px 20px;
      background: #fff;
      border-radius: 8px;
      margin-left: 0;
      border: 1px solid #e8eaed;
      
      .answer-label {
        color: #52c41a;
        font-weight: 600;
        margin-right: 12px;
        flex-shrink: 0;
        font-size: 15px;
      }
      
      .answer-content {
        color: #666;
        line-height: 1.8;
        padding-left: 0;
      }
    }
  }
}
</style>
