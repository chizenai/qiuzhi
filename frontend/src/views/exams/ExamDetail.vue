<template>
  <div class="exam-detail-page page-container">
    <div class="exam-header">
      <el-button link @click="router.back()">
        <el-icon><ArrowLeft /></el-icon>
        返回
      </el-button>
      <h2 class="exam-title">{{ exam.title }}</h2>
      <el-tag :type="getStatusType(exam.status)" size="large">
        {{ getStatusText(exam.status) }}
      </el-tag>
    </div>
    
    <div class="exam-info">
      <el-card>
        <el-descriptions :column="3" border>
          <el-descriptions-item label="考试时长">
            {{ exam.duration }} 分钟
          </el-descriptions-item>
          <el-descriptions-item label="总分">
            {{ exam.totalScore }} 分
          </el-descriptions-item>
          <el-descriptions-item label="及格分数">
            {{ exam.passScore }} 分
          </el-descriptions-item>
          <el-descriptions-item label="题目数量" :span="3">
            {{ questions.length }} 题
          </el-descriptions-item>
        </el-descriptions>
      </el-card>
    </div>
    
    <div class="questions-section">
      <h3 class="section-title">题目列表</h3>
      
      <div class="questions-list" v-if="questions.length > 0">
        <div v-for="(question, index) in questions" :key="question.id" class="question-card">
          <div class="question-header">
            <span class="question-number">第 {{ index + 1 }} 题</span>
            <el-tag :type="getQuestionTypeTag(question.type)">
              {{ getQuestionTypeText(question.type) }}
            </el-tag>
            <span class="question-score">{{ question.score }} 分</span>
          </div>
          
          <div class="question-content">
            <p v-if="question.imageUrl">
              <img :src="question.imageUrl" class="question-image" />
            </p>
            <p class="question-text">{{ question.question }}</p>
            
            <div class="options" v-if="question.type === 1 || question.type === 2">
              <div class="option" v-if="question.optionA">
                <span class="option-label">A.</span>
                <span class="option-text">{{ question.optionA }}</span>
              </div>
              <div class="option" v-if="question.optionB">
                <span class="option-label">B.</span>
                <span class="option-text">{{ question.optionB }}</span>
              </div>
              <div class="option" v-if="question.optionC">
                <span class="option-label">C.</span>
                <span class="option-text">{{ question.optionC }}</span>
              </div>
              <div class="option" v-if="question.optionD">
                <span class="option-label">D.</span>
                <span class="option-text">{{ question.optionD }}</span>
              </div>
            </div>
            
            <div class="correct-answer" v-if="question.correctAnswer">
              <el-tag type="success">正确答案：{{ question.correctAnswer }}</el-tag>
            </div>
          </div>
        </div>
      </div>
      
      <el-empty v-else description="暂无题目" />
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { useRouter, useRoute } from 'vue-router'
import api from '@/api'

const router = useRouter()
const route = useRoute()

const exam = ref({
  id: route.params.id,
  title: '前端开发工程师笔试',
  duration: 60,
  totalScore: 100,
  passScore: 60,
  status: 1
})

const questions = ref([
  {
    id: 1,
    type: 1,
    question: '以下哪个不是JavaScript的基本数据类型？',
    optionA: 'String',
    optionB: 'Number',
    optionC: 'Array',
    optionD: 'Boolean',
    correctAnswer: 'C',
    score: 10
  },
  {
    id: 2,
    type: 1,
    question: 'Vue3中用于响应式数据的API是？',
    optionA: 'Object.defineProperty',
    optionB: 'Proxy',
    optionC: 'defineComponent',
    optionD: 'createApp',
    correctAnswer: 'B',
    score: 10
  },
  {
    id: 3,
    type: 1,
    question: 'CSS中flex-direction的默认值是？',
    optionA: 'column',
    optionB: 'row',
    optionC: 'row-reverse',
    optionD: 'column-reverse',
    correctAnswer: 'B',
    score: 10
  },
  {
    id: 4,
    type: 3,
    question: 'JavaScript中，typeof null返回的是"null"。',
    correctAnswer: '错误',
    score: 5
  },
  {
    id: 5,
    type: 5,
    question: '请简述Vue3和Vue2在响应式实现上的区别。',
    score: 15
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

const getQuestionTypeTag = (type) => {
  const tags = { 1: 'primary', 2: 'warning', 3: 'info', 4: 'success', 5: 'danger' }
  return tags[type] || 'info'
}

const getQuestionTypeText = (type) => {
  const texts = { 1: '单选题', 2: '多选题', 3: '判断题', 4: '填空题', 5: '简答题' }
  return texts[type] || '未知'
}
</script>

<style lang="scss" scoped>
.exam-detail-page {
  padding: 24px;
  max-width: 1000px;
  margin: 0 auto;
  
  .exam-header {
    display: flex;
    align-items: center;
    gap: 16px;
    margin-bottom: 24px;
    
    .exam-title {
      font-size: 24px;
      font-weight: 600;
      flex: 1;
    }
  }
  
  .exam-info {
    margin-bottom: 32px;
  }
  
  .questions-section {
    .section-title {
      font-size: 18px;
      font-weight: 600;
      margin-bottom: 20px;
    }
    
    .questions-list {
      display: flex;
      flex-direction: column;
      gap: 24px;
    }
    
    .question-card {
      background: white;
      border-radius: 12px;
      padding: 24px;
      border: 1px solid #eee;
      
      .question-header {
        display: flex;
        align-items: center;
        gap: 12px;
        margin-bottom: 16px;
        
        .question-number {
          font-weight: 600;
          color: #667eea;
          font-size: 16px;
        }
        
        .question-score {
          margin-left: auto;
          color: #999;
          font-size: 14px;
        }
      }
      
      .question-content {
        .question-image {
          max-width: 300px;
          border-radius: 8px;
          margin-bottom: 12px;
        }
        
        .question-text {
          font-size: 15px;
          line-height: 1.6;
          color: #333;
          margin-bottom: 16px;
        }
        
        .options {
          display: flex;
          flex-direction: column;
          gap: 12px;
          margin-bottom: 16px;
          
          .option {
            display: flex;
            gap: 8px;
            padding: 12px;
            background: #f8f9ff;
            border-radius: 8px;
            
            .option-label {
              font-weight: 600;
              color: #667eea;
            }
            
            .option-text {
              color: #333;
            }
          }
        }
        
        .correct-answer {
          padding: 8px 16px;
          background: #f6ffed;
          border-radius: 6px;
          display: inline-block;
        }
      }
    }
  }
}
</style>
