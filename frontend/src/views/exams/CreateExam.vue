<template>
  <div class="create-exam-page page-container">
    <div class="create-content">
      <h2 class="page-title">创建笔试</h2>
      
      <el-card>
        <el-form :model="examForm" :rules="examRules" ref="examFormRef" label-width="120px">
          <el-form-item label="笔试标题" prop="title">
            <el-input v-model="examForm.title" placeholder="请输入笔试标题" />
          </el-form-item>
          
          <el-form-item label="笔试描述">
            <el-input
              v-model="examForm.description"
              type="textarea"
              :rows="3"
              placeholder="请输入笔试描述"
            />
          </el-form-item>
          
          <el-form-item label="考试时长">
            <el-input-number v-model="examForm.duration" :min="10" :max="180" />
            <span style="margin-left: 10px; color: #999;">分钟</span>
          </el-form-item>
          
          <el-form-item label="总分">
            <el-input-number v-model="examForm.totalScore" :min="10" :max="500" />
          </el-form-item>
          
          <el-form-item label="及格分数">
            <el-input-number v-model="examForm.passScore" :min="0" :max="examForm.totalScore" />
          </el-form-item>
        </el-form>
      </el-card>
      
      <div class="questions-section">
        <div class="section-header">
          <h3>题目列表</h3>
          <div class="header-actions">
            <el-upload
              :action="uploadUrl"
              :on-success="handleImportSuccess"
              :headers="uploadHeaders"
              accept=".xlsx,.xls"
              :show-file-list="false"
            >
              <el-button>
                <el-icon><Upload /></el-icon>
                导入Excel
              </el-button>
            </el-upload>
            <el-button type="primary" @click="showAddQuestion = true">
              <el-icon><Plus /></el-icon>
              添加题目
            </el-button>
          </div>
        </div>
        
        <div class="questions-list" v-if="questions.length > 0">
          <div v-for="(question, index) in questions" :key="index" class="question-item">
            <div class="question-header">
              <span class="question-number">第 {{ index + 1 }} 题</span>
              <el-tag :type="getQuestionTypeTag(question.type)">
                {{ getQuestionTypeText(question.type) }}
              </el-tag>
              <span class="question-score">{{ question.score }} 分</span>
              <div class="question-actions">
                <el-button type="primary" link size="small" @click="editQuestion(question, index)">
                  编辑
                </el-button>
                <el-button type="danger" link size="small" @click="deleteQuestion(index)">
                  删除
                </el-button>
              </div>
            </div>
            <div class="question-content">
              <p>{{ question.question }}</p>
              <div class="options" v-if="question.type === 1 || question.type === 2">
                <div class="option" v-if="question.optionA">A. {{ question.optionA }}</div>
                <div class="option" v-if="question.optionB">B. {{ question.optionB }}</div>
                <div class="option" v-if="question.optionC">C. {{ question.optionC }}</div>
                <div class="option" v-if="question.optionD">D. {{ question.optionD }}</div>
              </div>
              <div class="correct-answer" v-if="question.correctAnswer">
                正确答案：{{ question.correctAnswer }}
              </div>
            </div>
          </div>
        </div>
        
        <el-empty v-else description="暂无题目，请添加或导入题目" />
      </div>
      
      <div class="form-actions">
        <el-button size="large" @click="router.back()">取消</el-button>
        <el-button size="large" :loading="saving" @click="saveExam">保存草稿</el-button>
        <el-button type="primary" size="large" :loading="saving" @click="saveAndPublish">保存并发布</el-button>
      </div>
    </div>
    
    <el-dialog v-model="showAddQuestion" :title="editingIndex >= 0 ? '编辑题目' : '添加题目'" width="600px">
      <el-form :model="questionForm" :rules="questionRules" ref="questionFormRef" label-width="100px">
        <el-form-item label="题目类型" prop="type">
          <el-select v-model="questionForm.type" placeholder="选择题型">
            <el-option :value="1" label="单选题" />
            <el-option :value="2" label="多选题" />
            <el-option :value="3" label="判断题" />
            <el-option :value="5" label="简答题" />
          </el-select>
        </el-form-item>
        
        <el-form-item label="分数" prop="score">
          <el-input-number v-model="questionForm.score" :min="1" :max="100" />
        </el-form-item>
        
        <el-form-item label="题目内容" prop="question">
          <el-input
            v-model="questionForm.question"
            type="textarea"
            :rows="3"
            placeholder="请输入题目内容"
          />
        </el-form-item>
        
        <el-form-item label="图片">
          <el-upload
            :action="uploadUrl"
            :on-success="handleImageUploadSuccess"
            :headers="uploadHeaders"
            accept="image/*"
            :limit="1"
          >
            <el-button>上传图片</el-button>
          </el-upload>
          <div v-if="questionForm.imageUrl" class="image-preview">
            <img :src="questionForm.imageUrl" />
          </div>
        </el-form-item>
        
        <template v-if="questionForm.type === 1 || questionForm.type === 2">
          <el-form-item label="选项A">
            <el-input v-model="questionForm.optionA" placeholder="请输入选项A" />
          </el-form-item>
          <el-form-item label="选项B">
            <el-input v-model="questionForm.optionB" placeholder="请输入选项B" />
          </el-form-item>
          <el-form-item label="选项C">
            <el-input v-model="questionForm.optionC" placeholder="请输入选项C" />
          </el-form-item>
          <el-form-item label="选项D">
            <el-input v-model="questionForm.optionD" placeholder="请输入选项D" />
          </el-form-item>
        </template>
        
        <el-form-item label="正确答案" prop="correctAnswer" v-if="questionForm.type !== 5">
          <template v-if="questionForm.type === 1">
            <el-select v-model="questionForm.correctAnswer" placeholder="选择正确答案">
              <el-option value="A" label="A" />
              <el-option value="B" label="B" />
              <el-option value="C" label="C" />
              <el-option value="D" label="D" />
            </el-select>
          </template>
          <template v-else-if="questionForm.type === 2">
            <el-select v-model="questionForm.correctAnswer" multiple placeholder="选择正确答案">
              <el-option value="A" label="A" />
              <el-option value="B" label="B" />
              <el-option value="C" label="C" />
              <el-option value="D" label="D" />
            </el-select>
          </template>
          <template v-else-if="questionForm.type === 3">
            <el-select v-model="questionForm.correctAnswer" placeholder="选择正确答案">
              <el-option value="正确" label="正确" />
              <el-option value="错误" label="错误" />
            </el-select>
          </template>
          <template v-else>
            <el-input v-model="questionForm.correctAnswer" placeholder="请输入正确答案" />
          </template>
        </el-form-item>
        
        <el-form-item label="排序">
          <el-input-number v-model="questionForm.sortOrder" :min="0" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="showAddQuestion = false">取消</el-button>
        <el-button type="primary" @click="saveQuestion">确定</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, computed } from 'vue'
import { useRouter } from 'vue-router'
import { useUserStore } from '@/stores/user'
import api from '@/api'
import { ElMessage } from 'element-plus'

const router = useRouter()
const userStore = useUserStore()

const examFormRef = ref(null)
const questionFormRef = ref(null)

const saving = ref(false)
const showAddQuestion = ref(false)
const editingIndex = ref(-1)

const uploadUrl = '/api/upload'
const uploadHeaders = computed(() => ({
  Authorization: `Bearer ${userStore.token}`
}))

const examForm = reactive({
  title: '',
  description: '',
  duration: 60,
  totalScore: 100,
  passScore: 60
})

const examRules = {
  title: [{ required: true, message: '请输入笔试标题', trigger: 'blur' }]
}

const questions = ref([
  {
    type: 1,
    question: '以下哪个不是JavaScript的基本数据类型？',
    optionA: 'String',
    optionB: 'Number',
    optionC: 'Array',
    optionD: 'Boolean',
    correctAnswer: 'C',
    score: 10,
    sortOrder: 1
  },
  {
    type: 1,
    question: 'Vue3中用于响应式数据的API是？',
    optionA: 'Object.defineProperty',
    optionB: 'Proxy',
    optionC: 'defineComponent',
    optionD: 'createApp',
    correctAnswer: 'B',
    score: 10,
    sortOrder: 2
  }
])

const questionForm = reactive({
  type: 1,
  question: '',
  optionA: '',
  optionB: '',
  optionC: '',
  optionD: '',
  correctAnswer: '',
  score: 10,
  imageUrl: '',
  sortOrder: 0
})

const questionRules = {
  type: [{ required: true, message: '请选择题型', trigger: 'change' }],
  question: [{ required: true, message: '请输入题目内容', trigger: 'blur' }],
  score: [{ required: true, message: '请输入分数', trigger: 'blur' }]
}

const getQuestionTypeTag = (type) => {
  const tags = { 1: 'primary', 2: 'warning', 3: 'info', 4: 'success', 5: 'danger' }
  return tags[type] || 'info'
}

const getQuestionTypeText = (type) => {
  const texts = { 1: '单选题', 2: '多选题', 3: '判断题', 4: '填空题', 5: '简答题' }
  return texts[type] || '未知'
}

const editQuestion = (question, index) => {
  editingIndex.value = index
  Object.assign(questionForm, question)
  showAddQuestion.value = true
}

const deleteQuestion = (index) => {
  questions.value.splice(index, 1)
}

const saveQuestion = () => {
  if (editingIndex.value >= 0) {
    questions.value[editingIndex.value] = { ...questionForm }
  } else {
    questions.value.push({ ...questionForm })
  }
  showAddQuestion.value = false
  editingIndex.value = -1
  Object.keys(questionForm).forEach(key => {
    if (typeof questionForm[key] === 'string') questionForm[key] = ''
    else if (typeof questionForm[key] === 'number') questionForm[key] = key === 'type' ? 1 : key === 'score' ? 10 : 0
    else if (Array.isArray(questionForm[key])) questionForm[key] = []
  })
}

const handleImportSuccess = (response) => {
  ElMessage.success('导入成功')
}

const handleImageUploadSuccess = (response) => {
  if (response.url) {
    questionForm.imageUrl = response.url
    ElMessage.success('上传成功')
  }
}

const saveExam = async () => {
  saving.value = true
  try {
    await api.post('/exams', examForm)
    ElMessage.success('保存成功')
  } catch (error) {
    ElMessage.error('保存失败')
  } finally {
    saving.value = false
  }
}

const saveAndPublish = async () => {
  saving.value = true
  try {
    const response = await api.post('/exams', examForm)
    const examId = response.data?.id
    if (examId) {
      await api.post(`/exams/${examId}/publish`)
    }
    ElMessage.success('发布成功')
    router.push('/exams')
  } catch (error) {
    ElMessage.error('发布失败')
  } finally {
    saving.value = false
  }
}
</script>

<style lang="scss" scoped>
.create-exam-page {
  padding: 24px;
  max-width: 1000px;
  margin: 0 auto;
  
  .page-title {
    font-size: 24px;
    font-weight: 600;
    color: #1a1a2e;
    margin-bottom: 24px;
  }
  
  .questions-section {
    margin-top: 24px;
    
    .section-header {
      display: flex;
      justify-content: space-between;
      align-items: center;
      margin-bottom: 16px;
      
      h3 {
        font-size: 18px;
        font-weight: 600;
      }
      
      .header-actions {
        display: flex;
        gap: 12px;
      }
    }
    
    .questions-list {
      display: flex;
      flex-direction: column;
      gap: 16px;
    }
    
    .question-item {
      background: white;
      border-radius: 12px;
      padding: 20px;
      border: 1px solid #eee;
      
      .question-header {
        display: flex;
        align-items: center;
        gap: 12px;
        margin-bottom: 12px;
        
        .question-number {
          font-weight: 600;
          color: #667eea;
        }
        
        .question-score {
          color: #999;
          font-size: 14px;
        }
        
        .question-actions {
          margin-left: auto;
        }
      }
      
      .question-content {
        .options {
          margin-top: 12px;
          
          .option {
            margin-bottom: 8px;
            color: #666;
          }
        }
        
        .correct-answer {
          margin-top: 12px;
          padding: 8px 12px;
          background: #f6ffed;
          border-radius: 4px;
          color: #52c41a;
          font-size: 14px;
        }
      }
    }
  }
  
  .form-actions {
    margin-top: 32px;
    display: flex;
    justify-content: flex-end;
    gap: 12px;
  }
  
  .image-preview {
    margin-top: 12px;
    
    img {
      max-width: 200px;
      max-height: 200px;
      border-radius: 8px;
    }
  }
}
</style>
