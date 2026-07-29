<template>
  <div class="ai-recommend-container">
    <div class="ai-header">
      <h2>🤖 AI电影推荐</h2>
      <p class="ai-subtitle">告诉我你的喜好，AI为你推荐最适合的电影</p>
    </div>

    <div class="chat-container">
      <div class="messages" ref="messagesContainer">
        <div v-for="(msg, index) in messages" :key="index" :class="['message', msg.role]">
          <div class="message-avatar">
            <span v-if="msg.role === 'user'">👤</span>
            <span v-else>🤖</span>
          </div>
          <div class="message-content">
            <div class="message-text" v-html="formatMessage(msg.content)"></div>
            <div class="message-time">{{ msg.time }}</div>
          </div>
        </div>
        <div v-if="loading" class="message ai">
          <div class="message-avatar">🤖</div>
          <div class="message-content">
            <div class="message-text">
              <span class="typing-indicator">
                <span></span><span></span><span></span>
              </span>
            </div>
          </div>
        </div>
      </div>

      <div class="input-container">
        <div class="quick-prompts">
          <el-button size="small" @click="sendQuickPrompt('推荐几部科幻电影')">科幻电影</el-button>
          <el-button size="small" @click="sendQuickPrompt('推荐适合情侣一起看的电影')">情侣电影</el-button>
          <el-button size="small" @click="sendQuickPrompt('推荐高分悬疑电影')">悬疑电影</el-button>
          <el-button size="small" @click="sendQuickPrompt('推荐轻松治愈的电影')">治愈电影</el-button>
        </div>
        <div class="input-row">
          <el-input
            v-model="userInput"
            placeholder="例如：推荐几部好看的科幻电影..."
            @keyup.enter="sendMessage"
            :disabled="loading"
          />
          <el-button type="primary" @click="sendMessage" :loading="loading" :disabled="!userInput.trim()">
            <el-icon><Promotion /></el-icon>
            发送
          </el-button>
        </div>
      </div>
    </div>
  </div>
</template>

<script>
import { recommendApi } from '../api'
import { Promotion } from '@element-plus/icons-vue'

export default {
  name: 'AIRecommend',
  components: { Promotion },
  data() {
    return {
      messages: [
        {
          role: 'ai',
          content: '你好！我是AI电影推荐助手。告诉我你喜欢什么类型的电影，或者有什么特定的需求，我会为你推荐最适合的电影！',
          time: this.getCurrentTime()
        }
      ],
      userInput: '',
      loading: false
    }
  },
  methods: {
    async sendMessage() {
      if (!this.userInput.trim() || this.loading) return

      const userMessage = {
        role: 'user',
        content: this.userInput,
        time: this.getCurrentTime()
      }
      this.messages.push(userMessage)
      const currentInput = this.userInput
      this.userInput = ''
      this.loading = true

      this.$nextTick(() => {
        this.scrollToBottom()
      })

      try {
        const res = await recommendApi.aiRecommend({ message: currentInput })
        const aiMessage = {
          role: 'ai',
          content: res.data,
          time: this.getCurrentTime()
        }
        this.messages.push(aiMessage)
      } catch (error) {
        console.error('AI推荐错误:', error)
        const msg = error.message || ''
        let hint = msg
        if (msg.includes('timeout') || error.code === 'ECONNABORTED') {
          hint = '请求超时。大模型生成较慢，请稍后再试或缩短问题描述。'
        }
        const errorMessage = {
          role: 'ai',
          content: '抱歉，AI推荐服务暂时不可用。' + hint,
          time: this.getCurrentTime()
        }
        this.messages.push(errorMessage)
      } finally {
        this.loading = false
        this.$nextTick(() => {
          this.scrollToBottom()
        })
      }
    },
    sendQuickPrompt(text) {
      this.userInput = text
      this.sendMessage()
    },
    formatMessage(text) {
      if (!text) return ''
      return text.replace(/\n/g, '<br>')
    },
    getCurrentTime() {
      const now = new Date()
      return now.getHours().toString().padStart(2, '0') + ':' + 
             now.getMinutes().toString().padStart(2, '0')
    },
    scrollToBottom() {
      const container = this.$refs.messagesContainer
      if (container) {
        container.scrollTop = container.scrollHeight
      }
    }
  }
}
</script>

<style scoped>
.ai-recommend-container {
  max-width: 880px;
  margin: 0 auto;
  padding: 16px 0 28px;
}

.ai-header {
  text-align: center;
  margin-bottom: 20px;
}

.ai-header h2 {
  margin: 0 0 8px 0;
  font-size: 26px;
  font-weight: 700;
  color: var(--ink);
  letter-spacing: -0.02em;
}

.ai-subtitle {
  color: var(--ink-soft);
  margin: 0;
  font-size: 14px;
}

.chat-container {
  background: var(--surface);
  border-radius: var(--radius-lg);
  box-shadow: var(--shadow-card);
  overflow: hidden;
  border: 1px solid var(--edge);
}

.messages {
  height: 500px;
  overflow-y: auto;
  padding: 20px;
  scroll-behavior: smooth;
  background: var(--surface-muted);
}

.message {
  display: flex;
  margin-bottom: 18px;
  animation: msgIn 0.28s ease;
}

@keyframes msgIn {
  from {
    opacity: 0;
    transform: translateY(8px);
  }
  to {
    opacity: 1;
    transform: translateY(0);
  }
}

.message.user {
  flex-direction: row-reverse;
}

.message-avatar {
  width: 40px;
  height: 40px;
  border-radius: 50%;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 20px;
  flex-shrink: 0;
  background: var(--gradient-accent);
  box-shadow: 0 2px 10px rgba(37, 99, 235, 0.25);
}

.message-content {
  max-width: 72%;
  margin: 0 12px;
}

.message-text {
  padding: 12px 16px;
  border-radius: var(--radius-md);
  line-height: 1.6;
  word-break: break-word;
  border: 1px solid transparent;
}

.message.user .message-text {
  background: var(--gradient-accent);
  color: #fff;
  border-bottom-right-radius: 4px;
  box-shadow: var(--shadow-xs);
}

.message.ai .message-text {
  background: var(--surface);
  color: var(--ink);
  border-bottom-left-radius: 4px;
  border-color: var(--edge);
  box-shadow: var(--shadow-xs);
}

.message-time {
  font-size: 12px;
  color: var(--ink-faint);
  margin-top: 4px;
  text-align: right;
}

.message.ai .message-time {
  text-align: left;
}

.input-container {
  padding: 16px 18px 18px;
  background: var(--surface);
  border-top: 1px solid var(--edge);
}

.quick-prompts {
  display: flex;
  gap: 8px;
  margin-bottom: 12px;
  flex-wrap: wrap;
}

.quick-prompts .el-button {
  border-radius: 999px;
}

.input-row {
  display: flex;
  gap: 12px;
}

.input-row .el-input {
  flex: 1;
}

.typing-indicator {
  display: flex;
  gap: 4px;
  align-items: center;
  padding: 8px 0;
}

.typing-indicator span {
  width: 8px;
  height: 8px;
  border-radius: 50%;
  background: var(--primary);
  animation: typing 1.4s infinite;
}

.typing-indicator span:nth-child(2) {
  animation-delay: 0.2s;
}

.typing-indicator span:nth-child(3) {
  animation-delay: 0.4s;
}

@keyframes typing {
  0%, 60%, 100% {
    transform: translateY(0);
    opacity: 0.3;
  }
  30% {
    transform: translateY(-6px);
    opacity: 1;
  }
}
</style>
