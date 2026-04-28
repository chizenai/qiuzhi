<template>
  <div class="chat-page page-container">
    <div class="chat-container">
      <div class="chat-sidebar">
        <div class="sidebar-header">
          <h3>消息</h3>
        </div>
        <div class="conversation-list">
          <div 
            v-for="conversation in conversations" 
            :key="conversation.id"
            class="conversation-item"
            :class="{ active: currentConversationId === conversation.id }"
            @click="selectConversation(conversation)"
          >
            <el-avatar :size="48" class="avatar">
              <template v-if="conversation.avatar">
                <img :src="conversation.avatar" />
              </template>
              <template v-else>
                {{ conversation.name?.charAt(0) }}
              </template>
            </el-avatar>
            <div class="conversation-info">
              <div class="conversation-header">
                <span class="conversation-name">{{ conversation.name }}</span>
                <span class="conversation-time">{{ conversation.lastTime }}</span>
              </div>
              <div class="conversation-preview">
                <span class="last-message">{{ conversation.lastMessage }}</span>
                <el-badge 
                  :value="conversation.unreadCount" 
                  :hidden="conversation.unreadCount === 0"
                  class="unread-badge"
                />
              </div>
            </div>
          </div>
          
          <el-empty v-if="conversations.length === 0" description="暂无消息" />
        </div>
      </div>
      
      <div class="chat-area" v-if="currentConversation">
        <div class="chat-header">
          <el-avatar :size="36" class="avatar">
            <template v-if="currentConversation.avatar">
              <img :src="currentConversation.avatar" />
            </template>
            <template v-else>
              {{ currentConversation.name?.charAt(0) }}
            </template>
          </el-avatar>
          <span class="chat-name">{{ currentConversation.name }}</span>
        </div>
        
        <div class="chat-messages" ref="messagesContainer">
          <div 
            v-for="message in messages" 
            :key="message.id"
            class="message-item"
            :class="{ 'message-self': message.isSelf }"
          >
            <el-avatar :size="36" class="message-avatar">
              <template v-if="message.isSelf && userStore.userInfo?.avatar">
                <img :src="userStore.userInfo.avatar" />
              </template>
              <template v-else-if="message.isSelf">
                {{ userStore.userInfo?.username?.charAt(0) }}
              </template>
              <template v-else-if="currentConversation.avatar">
                <img :src="currentConversation.avatar" />
              </template>
              <template v-else>
                {{ currentConversation.name?.charAt(0) }}
              </template>
            </el-avatar>
            <div class="message-bubble">
              <div class="message-content">{{ message.content }}</div>
              <div class="message-time">{{ message.time }}</div>
            </div>
          </div>
          
          <el-empty v-if="messages.length === 0" description="暂无消息" />
        </div>
        
        <div class="chat-input-area">
          <el-input
            v-model="messageInput"
            type="textarea"
            :rows="2"
            placeholder="输入消息..."
            resize="none"
            @keyup.enter.ctrl="sendMessage"
          />
          <div class="input-actions">
            <span class="hint">Ctrl + Enter 发送</span>
            <el-button type="primary" :loading="sending" @click="sendMessage">
              发送
            </el-button>
          </div>
        </div>
      </div>
      
      <div class="chat-area empty-chat" v-else>
        <el-empty description="选择一个会话开始聊天" />
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { useUserStore } from '@/stores/user'
import api from '@/api'

const route = useRoute()
const router = useRouter()
const userStore = useUserStore()

const conversations = ref([
  {
    id: 101,
    userId: 2,
    name: '字节跳动HR',
    avatar: '',
    lastMessage: '您好，您的简历我们已经收到了...',
    lastTime: '10:30',
    unreadCount: 2
  },
  {
    id: 102,
    userId: 3,
    name: '阿里巴巴招聘',
    avatar: '',
    lastMessage: '请问您什么时候方便面试？',
    lastTime: '昨天',
    unreadCount: 0
  }
])

const currentConversationId = ref(null)
const currentConversation = ref(null)
const messages = ref([
  { id: 1, content: '您好，请问您对这个职位有什么疑问吗？', time: '10:00', isSelf: false },
  { id: 2, content: '您好，我想了解一下这个职位的具体工作内容', time: '10:05', isSelf: true },
  { id: 3, content: '主要负责前端开发，包括需求分析和功能开发，使用Vue技术栈', time: '10:10', isSelf: false },
  { id: 4, content: '好的，谢谢！我对这个职位很感兴趣', time: '10:15', isSelf: true },
  { id: 5, content: '您好，您的简历我们已经收到了，请问方便安排面试吗？', time: '10:30', isSelf: false }
])

const messageInput = ref('')
const sending = ref(false)
const messagesContainer = ref(null)

const selectConversation = (conversation) => {
  currentConversationId.value = conversation.id
  currentConversation.value = conversation
  conversation.unreadCount = 0
}

const sendMessage = async () => {
  if (!messageInput.value.trim() || sending.value) return
  
  sending.value = true
  
  const newMessage = {
    id: Date.now(),
    content: messageInput.value.trim(),
    time: new Date().toLocaleTimeString('zh-CN', { hour: '2-digit', minute: '2-digit' }),
    isSelf: true
  }
  
  messages.value.push(newMessage)
  messageInput.value = ''
  
  if (currentConversation.value) {
    currentConversation.value.lastMessage = newMessage.content
    currentConversation.value.lastTime = newMessage.time
  }
  
  setTimeout(() => {
    messagesContainer.value?.scrollTo(0, messagesContainer.value.scrollHeight)
  }, 100)
  
  sending.value = false
}

onMounted(() => {
  if (route.params.userId) {
    const conv = conversations.value.find(c => c.userId === parseInt(route.params.userId))
    if (conv) {
      selectConversation(conv)
    }
  }
})
</script>

<style lang="scss" scoped>
.chat-page {
  padding: 24px;
  max-width: 1400px;
  margin: 0 auto;
  height: calc(100vh - 120px);
  
  .chat-container {
    display: flex;
    height: 100%;
    background: white;
    border-radius: 12px;
    overflow: hidden;
    box-shadow: 0 4px 20px rgba(0, 0, 0, 0.05);
  }
  
  .chat-sidebar {
    width: 320px;
    border-right: 1px solid #f0f0f0;
    display: flex;
    flex-direction: column;
    
    .sidebar-header {
      padding: 20px;
      border-bottom: 1px solid #f0f0f0;
      
      h3 {
        font-size: 18px;
        font-weight: 600;
        margin: 0;
      }
    }
    
    .conversation-list {
      flex: 1;
      overflow-y: auto;
      
      .conversation-item {
        padding: 16px 20px;
        display: flex;
        gap: 12px;
        cursor: pointer;
        transition: background 0.2s;
        
        &:hover {
          background: #f8f9ff;
        }
        
        &.active {
          background: #f0f4ff;
        }
        
        .avatar {
          background: linear-gradient(135deg, #667eea, #764ba2);
          color: white;
          flex-shrink: 0;
        }
        
        .conversation-info {
          flex: 1;
          min-width: 0;
          
          .conversation-header {
            display: flex;
            justify-content: space-between;
            align-items: center;
            margin-bottom: 4px;
            
            .conversation-name {
              font-weight: 500;
              color: #333;
            }
            
            .conversation-time {
              font-size: 12px;
              color: #999;
            }
          }
          
          .conversation-preview {
            display: flex;
            justify-content: space-between;
            align-items: center;
            
            .last-message {
              font-size: 13px;
              color: #999;
              overflow: hidden;
              text-overflow: ellipsis;
              white-space: nowrap;
              flex: 1;
            }
          }
        }
      }
    }
  }
  
  .chat-area {
    flex: 1;
    display: flex;
    flex-direction: column;
    
    &.empty-chat {
      justify-content: center;
      align-items: center;
    }
    
    .chat-header {
      padding: 16px 24px;
      border-bottom: 1px solid #f0f0f0;
      display: flex;
      align-items: center;
      gap: 12px;
      
      .avatar {
        background: linear-gradient(135deg, #667eea, #764ba2);
        color: white;
      }
      
      .chat-name {
        font-weight: 500;
        font-size: 16px;
      }
    }
    
    .chat-messages {
      flex: 1;
      padding: 24px;
      overflow-y: auto;
      
      .message-item {
        display: flex;
        gap: 12px;
        margin-bottom: 20px;
        
        &.message-self {
          flex-direction: row-reverse;
          
          .message-bubble {
            background: linear-gradient(135deg, #667eea, #764ba2);
            color: white;
            border-radius: 12px 12px 0 12px;
            
            .message-time {
              color: rgba(255, 255, 255, 0.7);
            }
          }
        }
        
        .message-avatar {
          background: #f0f0f0;
          color: #666;
          flex-shrink: 0;
        }
        
        .message-bubble {
          max-width: 60%;
          background: #f5f7fa;
          padding: 12px 16px;
          border-radius: 12px 12px 12px 0;
          
          .message-content {
            line-height: 1.5;
          }
          
          .message-time {
            font-size: 12px;
            color: #999;
            margin-top: 4px;
          }
        }
      }
    }
    
    .chat-input-area {
      padding: 16px 24px;
      border-top: 1px solid #f0f0f0;
      
      .input-actions {
        display: flex;
        justify-content: space-between;
        align-items: center;
        margin-top: 12px;
        
        .hint {
          font-size: 12px;
          color: #999;
        }
      }
    }
  }
}
</style>
