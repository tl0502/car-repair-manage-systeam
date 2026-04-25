<template>
  <div class="page login-wrap">
    <div class="login-card">
      <div class="lang-switch-wrap">
        <LanguageSwitch />
      </div>
      <h2>{{ t('common.systemName') }}</h2>
      <p>{{ t('login.subtitle') }}</p>
      <el-form :model="form" label-position="top" @submit.prevent="onSubmit">
        <el-form-item :label="t('login.username')">
          <el-input v-model="form.username" placeholder="admin / advisor / tech / cashier" />
        </el-form-item>
        <el-form-item :label="t('login.password')">
          <el-input v-model="form.password" type="password" show-password :placeholder="t('login.passwordHint')" />
        </el-form-item>
        <el-button type="primary" class="w-full" @click="onSubmit">{{ t('login.button') }}</el-button>
      </el-form>
      <div class="hint">{{ t('login.defaultHint') }}</div>
    </div>
  </div>
</template>

<script setup>
import { reactive } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { loginApi } from '../api/modules'
import { useAuthStore } from '../stores/auth'
import LanguageSwitch from '../components/LanguageSwitch.vue'
import { useLocale } from '../composables/useLocale'

const router = useRouter()
const auth = useAuthStore()
const { t } = useLocale()

const form = reactive({
  username: 'admin',
  password: 'Admin@123'
})

const onSubmit = async () => {
  const data = await loginApi(form)
  auth.setAuth(data)
  ElMessage.success(t('login.success'))
  router.push('/')
}
</script>

<style scoped>
.login-wrap {
  display: grid;
  place-items: center;
  background: linear-gradient(145deg, #cffafe, #f8fafc 45%, #ccfbf1);
}

.login-card {
  position: relative;
  width: min(92vw, 420px);
  background: rgba(255, 255, 255, 0.92);
  border: 1px solid #dbeafe;
  border-radius: 18px;
  padding: 28px;
  box-shadow: 0 24px 60px rgba(15, 118, 110, 0.15);
}

.lang-switch-wrap {
  position: absolute;
  top: 12px;
  right: 12px;
}

h2 {
  margin: 0;
}

p {
  margin: 8px 0 20px;
  color: #4b5563;
}

.w-full {
  width: 100%;
}

.hint {
  margin-top: 14px;
  color: #6b7280;
  font-size: 13px;
}
</style>
