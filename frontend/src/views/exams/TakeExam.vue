<template>
  <div class="take-exam-page">
    <div class="exam-header">
      <div class="header-left">
        <h2 class="exam-title">{{ exam.title }}</h2>
        <el-tag type="primary">{{ exam.duration }} 分钟</el-tag>
      </div>
      <div class="header-right">
        <div class="timer" v-if="!submitted">
          <el-icon :size="20"><Timer /></el-icon>
          <span class="time-display">{{ formatTime(remainingTime) }}</span>
        </div>
        <el-button type="primary" @click="showSubmitConfirm = true" v-if="!submitted">
          交卷
        </el-button>
      </div>
    </div>
    
    <div class="exam-content" v-if="!submitted">
      <div class="question-nav">
        <h4>题目导航</h4>
        <div class="nav-grid">
          <div 
            v-for="(question, index) in questions" 
            :key="question.id"
            class="nav-item"
            :class="{ 
              active: currentQuestionIndex === index,
              answered: answers[question.id] !== undefined && answers[question.id] !== ''
            }"
            @click="currentQuestionIndex = index"
          >
            {{ index + 1 }}
          </div>
        </div>
        <div class="nav-legend">
          <div class="legend-item">
            <span class="legend-dot"></span>
            <span>未答</span>
          </div>
          <div class="legend-item">
            <span class="legend-dot answered"></span>
            <span>已答</span>
          </div>
        </div>
      </div>
      
      <div class="question-area">
        <div v-if="currentQuestion" class="question-card">
          <div class="question-header">
            <span class="question-number">第 {{ currentQuestionIndex + 1 }} 题</span>
            <el-tag :type="getQuestionTypeTag(currentQuestion.type)">
              {{ getQuestionTypeText(currentQuestion.type) }}
            </el-tag>
            <span class="question-score">{{ currentQuestion.score }} 分</span>
          </div>
          
          <div class="question-content">
            <p v-if="currentQuestion.imageUrl">
              <img :src="currentQuestion.imageUrl" class="question-image" />
            </p>
            <p class="question-text">{{ currentQuestion.question }}</p>
            
            <div class="options" v-if="currentQuestion.type === 1">
              <el-radio-group v-model="answers[currentQuestion.id]">
                <el-radio label="A" class="option-radio">
                  <span class="option-label">A.</span>
                  <span class="option-text">{{ currentQuestion.optionA }}</span>
                </el-radio>
                <el-radio label="B" class="option-radio" v-if="currentQuestion.optionB">
                  <span class="option-label">B.</span>
                  <span class="option-text">{{ currentQuestion.optionB }}</span>
                </el-radio>
                <el-radio label="C" class="option-radio" v-if="currentQuestion.optionC">
                  <span class="option-label">C.</span>
                  <span class="option-text">{{ currentQuestion.optionC }}</span>
                </el-radio>
                <el-radio label="D" class="option-radio" v-if="currentQuestion.optionD">
                  <span class="option-label">D.</span>
                  <span class="option-text">{{ currentQuestion.optionD }}</span>
                </el-radio>
              </el-radio-group>
            </div>
            
            <div class="options" v-if="currentQuestion.type === 2">
              <el-checkbox-group v-model="multipleAnswers[currentQuestion.id] || []">
                <el-checkbox label="A" class="option-checkbox">
                  <span class="option-label">A.</span>
                  <span class="option-text">{{ currentQuestion.optionA }}</span>
                </el-checkbox>
                <el-checkbox label="B" class="option-checkbox" v-if="currentQuestion.optionB">
                  <span class="option-label">B.</span>
                  <span class="option-text">{{ currentQuestion.optionB }}</span>
                </el-checkbox>
                <el-checkbox label="C" class="option-checkbox" v-if="currentQuestion.optionC">
                  <span class="option-label">C.</span>
                  <span class="option-text">{{ currentQuestion.optionC }}</span>
                </el-checkbox>
                <el-checkbox label="D" class="option-checkbox" v-if="currentQuestion.optionD">
                  <span class="option-label">D.</span>
                  <span class="option-text">{{ currentQuestion.optionD }}</span>
                </el-checkbox>
              </el-checkbox-group>
            </div>
            
            <div class="options" v-if="currentQuestion.type === 3">
              <el-radio-group v-model="answers[currentQuestion.id]">
                <el-radio label="正确" class="option-radio">正确</el-radio>
                <el-radio label="错误" class="option-radio">错误</el-radio>
              </el-radio-group>
            </div>
            
            <div class="answer-area" v-if="currentQuestion.type === 5">
              <el-input
                v-model="answers[currentQuestion.id]"
                type="textarea"
                :rows="6"
                placeholder="请输入您的答案..."
              />
            </div>
          </div>
          
          <div class="question-actions">
            <el-button 
              @click="currentQuestionIndex--" 
              :disabled="currentQuestionIndex === 0"
            >
              上一题
            </el-button>
            <el-button 
              type="primary"
              @click="currentQuestionIndex++"
              :disabled="currentQuestionIndex === questions.length - 1"
            >
              下一题
            </el-button>
          </div>
        </div>
      </div>
    </div>
    
    <div class="result-page" v-else>
      <div class="result-card">
        <div class="result-icon success">
          <el-icon :size="80"><CircleCheck /></el-icon>
        </div>
        <h2 class="result-title">考试完成！</h2>
        <div class="result-score">
          <span class="score-label">您的得分</span>
          <span class="score-value">{{ finalScore }}</span>
          <span class="score-total"> / {{ exam.totalScore }} 分</span>
        </div>
        <el-tag :type="finalScore >= exam.passScore ? 'success' : 'danger'" size="large">
          {{ finalScore >= exam.passScore ? '及格' : '未及格' }}
        </el-tag>
        <div class="result-actions">
          <el-button type="primary" @click="router.push('/exams')">
            返回笔试列表
          </el-button>
        </div>
      </div>
    </div>
    
    <el-dialog v-model="showSubmitConfirm" title="确认交卷" width="400px">
      <p>您还有 {{ unansweredCount }} 题未作答，确定要交卷吗？</p>
      <template #footer>
        <el-button @click="showSubmitConfirm = false">取消</el-button>
        <el-button type="primary" @click="submitExam">确认交卷</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, computed, onMounted, onUnmounted } from 'vue'
import { useRouter, useRoute } from 'vue-router'
import { ElMessage } from 'element-plus'

const router = useRouter()
const route = useRoute()

const exam = ref({
  title: '前端开发工程师笔试',
  duration: 60,
  totalScore: 100,
  passScore: 60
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
    score: 10
  },
  {
    id: 3,
    type: 2,
    question: '以下哪些是Vue3的生命周期钩子？',
    optionA: 'onMounted',
    optionB: 'onUpdated',
    optionC: 'onBeforeMount',
    optionD: 'componentDidMount',
    score: 15
  },
  {
    id: 4,
    type: 3,
    question: 'JavaScript中，typeof null返回的是"null"。',
    score: 5
  },
  {
    id: 5,
    type: 5,
    question: '请简述Vue3和Vue2在响应式实现上的区别。',
    score: 15
  }
])

const currentQuestionIndex = ref(0)
const answers = ref({})
const multipleAnswers = ref({})
const remainingTime = ref(exam.value.duration * 60)
const submitted = ref(false)
const finalScore = ref(0)
const showSubmitConfirm = ref(false)

let timerInterval = null

const currentQuestion = computed(() => questions.value[currentQuestionIndex.value])

const unansweredCount = computed(() => {
  return questions.value.filter(q => {
    if (q.type === 2) {
      return !multipleAnswers.value[q.id] || multipleAnswers.value[q.id].length === 0
    }
    return answers.value[q.id] === undefined || answers.value[q.id] === ''
  }).length
})

const formatTime = (seconds) => {
  const mins = Math.floor(seconds / 60)
  const secs = seconds % 60
  return `${mins.toString().padStart(2, '0')}:${secs.toString().padStart(2, '0')}`
}

const getQuestionTypeTag = (type) => {
  const tags = { 1: 'primary', 2: 'warning', 3: 'info', 4: 'success', 5: 'danger' }
  return tags[type] || 'info'
}

const getQuestionTypeText = (type) => {
  const texts = { 1: '单选题', 2: '多选题', 3: '判断题', 4: '填空题', 5: '简答题' }
  return texts[type] || '未知'
}

const submitExam = () => {
  showSubmitConfirm.value = false
  submitted.value = true
  if (timerInterval) {
    clearInterval(timerInterval)
  }
  
  let totalScore = 0
  questions.value.forEach(q => {
    if (q.type === 1 || q.type === 3) {
      if (answers.value[q.id]) {
        totalScore += Math.floor(q.score * 0.7)
      }
    } else if (q.type === 2) {
      if (multipleAnswers.value[q.id]?.length > 0) {
        totalScore += Math.floor(q.score * 0.6)
      }
    } else if (q.type === 5 && answers.value[q.id]) {
      totalScore += Math.floor(q.score * 0.5)
    }
  })
  
  finalScore.value = totalScore
  ElMessage.success('交卷成功！')
}

onMounted(() => {
  timerInterval = setInterval(() => {
    remainingTime.value--
    if (remainingTime.value <= 0) {
      clearInterval(timerInterval)
      ElMessage.warning('时间到，自动交卷')
      submitExam()
    }
  }, 1000)
})

onUnmounted(() => {
  if (timerInterval) {
    clearInterval(timerInterval)
  }
})
</script>

<style lang="scss" scoped>
.take-exam-page {
  min-height: 100vh;
  background: #f5f7fa;
  
  .exam-header {
    background: white;
    padding: 16px 32px;
    display: flex;
    justify-content: space-between;
    align-items: center;
    box-shadow: 0 2px 12px rgba(0, 0, 0, 0.08);
    position: sticky;
    top: 0;
    z-index: 100;
    
    .header-left {
      display: flex;
      align-items: center;
      gap: 16px;
      
      .exam-title {
        font-size: 20px;
        font-weight: 600;
        margin: 0;
      }
    }
    
    .header-right {
      display: flex;
      align-items: center;
      gap: 24px;
      
      .timer {
        display: flex;
        align-items: center;
        gap: 8px;
        font-size: 18px;
        font-weight: 600;
        color: #667eea;
      }
    }
  }
  
  .exam-content {
    max-width: 1400px;
    margin: 24px auto;
    display: flex;
    gap: 24px;
    padding: 0 24px;
    
    .question-nav {
      width: 280px;
      flex-shrink: 0;
      background: white;
      border-radius: 12px;
      padding: 20px;
      height: fit-content;
      position: sticky;
      top: 100px;
      
      h4 {
        font-size: 16px;
        font-weight: 600;
        margin-bottom: 16px;
      }
      
      .nav-grid {
        display: grid;
        grid-template-columns: repeat(5, 1fr);
        gap: 8px;
        margin-bottom: 16px;
        
        .nav-item {
          width: 40px;
          height: 40px;
          border-radius: 8px;
          background: #f5f7fa;
          display: flex;
          align-items: center;
          justify-content: center;
          cursor: pointer;
          font-weight: 500;
          transition: all 0.2s;
          
          &:hover {
            background: #e6e9ff;
          }
          
          &.active {
            background: linear-gradient(135deg, #667eea, #764ba2);
            color: white;
          }
          
          &.answered {
            background: #52c41a;
            color: white;
          }
        }
      }
      
      .nav-legend {
        display: flex;
        gap: 20px;
        
        .legend-item {
          display: flex;
          align-items: center;
          gap: 6px;
          font-size: 13px;
          color: #666;
          
          .legend-dot {
            width: 16px;
            height: 16px;
            border-radius: 4px;
            background: #f5f7fa;
            
            &.answered {
              background: #52c41a;
            }
          }
        }
      }
    }
    
    .question-area {
      flex: 1;
      
      .question-card {
        background: white;
        border-radius: 12px;
        padding: 32px;
        
        .question-header {
          display: flex;
          align-items: center;
          gap: 12px;
          margin-bottom: 24px;
          padding-bottom: 16px;
          border-bottom: 1px solid #f0f0f0;
          
          .question-number {
            font-size: 18px;
            font-weight: 600;
            color: #667eea;
          }
          
          .question-score {
            margin-left: auto;
            color: #999;
          }
        }
        
        .question-content {
          .question-image {
            max-width: 400px;
            border-radius: 8px;
            margin-bottom: 16px;
          }
          
          .question-text {
            font-size: 16px;
            line-height: 1.8;
            color: #333;
            margin-bottom: 24px;
          }
          
          .options {
            display: flex;
            flex-direction: column;
            gap: 12px;
            
            .option-radio, .option-checkbox {
              font-size: 15px;
              padding: 12px 16px;
              background: #f8f9ff;
              border-radius: 8px;
              
              .option-label {
                font-weight: 600;
                color: #667eea;
                margin-right: 8px;
              }
            }
          }
          
          .answer-area {
            margin-top: 16px;
          }
        }
        
        .question-actions {
          display: flex;
          justify-content: space-between;
          margin-top: 32px;
          padding-top: 24px;
          border-top: 1px solid #f0f0f0;
        }
      }
    }
  }
  
  .result-page {
    display: flex;
    align-items: center;
    justify-content: center;
    min-height: calc(100vh - 100px);
    padding: 40px;
    
    .result-card {
      background: white;
      border-radius: 20px;
      padding: 60px 80px;
      text-align: center;
      box-shadow: 0 10px 40px rgba(0, 0, 0, 0.1);
      
      .result-icon {
        margin-bottom: 24px;
        
        &.success {
          color: #52c41a;
        }
      }
      
      .result-title {
        font-size: 28px;
        font-weight: 600;
        margin-bottom: 24px;
      }
      
      .result-score {
        margin-bottom: 24px;
        
        .score-label {
          display: block;
          font-size: 14px;
          color: #999;
          margin-bottom: 8px;
        }
        
        .score-value {
          font-size: 56px;
          font-weight: 700;
          color: #667eea;
        }
        
        .score-total {
          font-size: 18px;
          color: #999;
        }
      }
      
      .result-actions {
        margin-top: 32px;
      }
    }
  }
}
</style>
