<template>
  <div class="login-container">
    <h2 class="login-title">电影推荐系统</h2>
    <el-tabs v-model="activeTab" stretch>
      <el-tab-pane label="登录" name="login">
        <el-form :model="loginForm" :rules="loginRules" ref="loginFormRef" label-width="80px">
          <el-form-item label="用户名" prop="username">
            <el-input v-model="loginForm.username" placeholder="请输入用户名" />
          </el-form-item>
          <el-form-item label="密码" prop="password">
            <el-input v-model="loginForm.password" type="password" placeholder="请输入密码" show-password />
          </el-form-item>
          <el-form-item label="验证码" prop="captcha">
            <div class="captcha-row">
              <el-input v-model="loginForm.captcha" placeholder="请输入验证码" style="flex: 1" />
              <img :src="loginCaptchaUrl" class="captcha-img" @click="refreshLoginCaptcha" alt="验证码" />
            </div>
          </el-form-item>
          <el-form-item>
            <el-button type="primary" @click="handleLogin" style="width: 100%">登录</el-button>
          </el-form-item>
        </el-form>
      </el-tab-pane>
      
      <el-tab-pane label="注册" name="register">
        <el-form :model="registerForm" :rules="registerRules" ref="registerFormRef" label-width="80px">
          <el-form-item label="用户名" prop="username">
            <el-input v-model="registerForm.username" placeholder="请输入用户名" />
          </el-form-item>
          <el-form-item label="密码" prop="password">
            <el-input v-model="registerForm.password" type="password" placeholder="请输入密码" show-password />
          </el-form-item>
          <el-form-item label="昵称" prop="nickname">
            <el-input v-model="registerForm.nickname" placeholder="请输入昵称" />
          </el-form-item>
          <el-form-item label="验证码" prop="captcha">
            <div class="captcha-row">
              <el-input v-model="registerForm.captcha" placeholder="请输入验证码" style="flex: 1" />
              <img :src="registerCaptchaUrl" class="captcha-img" @click="refreshRegisterCaptcha" alt="验证码" />
            </div>
          </el-form-item>
          <el-form-item>
            <el-button type="primary" @click="handleRegister" style="width: 100%">注册</el-button>
          </el-form-item>
        </el-form>
      </el-tab-pane>
    </el-tabs>
    
    <div class="login-tips">
      <p>管理员账号：admin / 123456</p>
      <p>普通用户：user1 / 123456</p>
    </div>
  </div>
</template>

<script>
import { userApi } from '../api'
import { ElMessage } from 'element-plus'

export default {
  name: 'Login',
  data() {
    return {
      activeTab: 'login',
      loginForm: {
        username: '',
        password: '',
        captcha: ''
      },
      registerForm: {
        username: '',
        password: '',
        nickname: '',
        captcha: ''
      },
      loginRules: {
        username: [{ required: true, message: '请输入用户名', trigger: 'blur' }],
        password: [{ required: true, message: '请输入密码', trigger: 'blur' }],
        captcha: [{ required: true, message: '请输入验证码', trigger: 'blur' }]
      },
      registerRules: {
        username: [{ required: true, message: '请输入用户名', trigger: 'blur' }],
        password: [{ required: true, message: '请输入密码', trigger: 'blur' }],
        nickname: [{ required: true, message: '请输入昵称', trigger: 'blur' }],
        captcha: [{ required: true, message: '请输入验证码', trigger: 'blur' }]
      },
      loginCaptchaUrl: '',
      registerCaptchaUrl: ''
    }
  },
  mounted() {
    this.refreshLoginCaptcha()
    this.refreshRegisterCaptcha()
  },
  methods: {
    refreshLoginCaptcha() {
      this.loginCaptchaUrl = `http://localhost:8080/api/captcha/image?t=${Date.now()}`
    },
    refreshRegisterCaptcha() {
      this.registerCaptchaUrl = `http://localhost:8080/api/captcha/image?t=${Date.now()}`
    },
    async handleLogin() {
      try {
        await this.$refs.loginFormRef.validate()
        const res = await userApi.login(this.loginForm)
        console.log('登录返回数据:', res.data)
        localStorage.removeItem('user')
        localStorage.setItem('user', JSON.stringify(res.data))
        ElMessage.success('登录成功')
        
        this.$emit('user-login', res.data)
        
        this.$router.push('/home')
      } catch (error) {
        console.error('登录失败:', error)
        this.refreshLoginCaptcha()
        this.loginForm.captcha = ''
      }
    },
    async handleRegister() {
      try {
        await this.$refs.registerFormRef.validate()
        await userApi.register(this.registerForm)
        ElMessage.success('注册成功，请登录')
        this.activeTab = 'login'
        this.loginForm.username = this.registerForm.username
        this.registerForm = { username: '', password: '', nickname: '', captcha: '' }
        this.refreshLoginCaptcha()
        this.refreshRegisterCaptcha()
      } catch (error) {
        console.error('注册失败:', error)
        this.refreshRegisterCaptcha()
        this.registerForm.captcha = ''
      }
    }
  }
}
</script>

<style scoped>
.login-container {
  max-width: 440px;
  margin: 60px auto;
  padding: 40px 36px;
  background: var(--surface);
  border-radius: var(--radius-xl);
  border: 1px solid var(--edge);
  box-shadow: var(--shadow-card-hover);
  position: relative;
}

.login-title {
  text-align: center;
  margin-bottom: 28px;
  font-size: 1.5rem;
  font-weight: 700;
  color: var(--ink);
  letter-spacing: -0.02em;
}

.captcha-row {
  display: flex;
  gap: 12px;
  align-items: center;
}

.captcha-img {
  width: 120px;
  height: 40px;
  border-radius: var(--radius-sm);
  cursor: pointer;
  border: 1px solid var(--edge);
  transition: transform 0.2s;
}

.captcha-img:hover {
  transform: scale(1.03);
}

.login-tips {
  margin-top: 20px;
  padding: 14px 16px;
  background: var(--surface-muted);
  border-radius: var(--radius-md);
  font-size: 13px;
  color: var(--ink-muted);
  border: 1px solid var(--edge);
}

.login-tips p {
  margin: 4px 0;
}
</style>
