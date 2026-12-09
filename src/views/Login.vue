<script setup>
import { ref } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ArrowRight, ShieldCheck, ClipboardCheck, Wrench, Activity } from 'lucide-vue-next'
import { api, setSession } from '../api/http'

const router = useRouter()
const route = useRoute()

const form = ref({ username: 'admin', password: '123456' })
const loading = ref(false)
const error = ref('')

const submit = async () => {
  if (loading.value) return
  error.value = ''
  loading.value = true
  try {
    const data = await api.post('/auth/login', form.value)
    setSession(data.token, data.user)
    const redirect = typeof route.query.redirect === 'string' ? route.query.redirect : '/'
    router.replace(redirect)
  } catch (e) {
    error.value = e.message || '登录失败'
  } finally {
    loading.value = false
  }
}
</script>

<template>
  <div class="login-page">
    <aside class="visual">
      <div class="visual-inner">
        <div class="brand">
          <div class="brand-mark">
            <svg viewBox="0 0 32 32" fill="none" aria-hidden="true">
              <path d="M16 3.5 27 9.6v12.8L16 28.5 5 22.4V9.6L16 3.5Z" stroke="currentColor" stroke-width="1.6" />
              <path d="M10.5 17.2h3.1l1.7-4.1 2.2 7 1.6-2.9h2.4" stroke="currentColor" stroke-width="1.7" stroke-linecap="round" stroke-linejoin="round" />
            </svg>
          </div>
          <div class="brand-text">
            <strong>智维云</strong>
            <span>FIELD OPS OS</span>
          </div>
        </div>

        <div class="copy">
          <span class="eyebrow">设备巡检 · 工单履约</span>
          <h1>让每一次巡检<br />都有迹可循</h1>
          <p>从设备台账、扫码巡检到七态工单与 SLA 时限，一套系统覆盖设备运维全流程。</p>
        </div>

        <ul class="features">
          <li><ShieldCheck :size="16" /><span>七态工单 · 状态机与流转轨迹</span></li>
          <li><ClipboardCheck :size="16" /><span>巡检计划 · 异常自动转工单</span></li>
          <li><Wrench :size="16" /><span>备件库存 · 低库存自动预警</span></li>
          <li><Activity :size="16" /><span>实时看板 · SLA 超时提醒</span></li>
        </ul>

        <div class="visual-foot">
          <span class="pulse"></span>
          系统运行正常 · 99.98% 可用性
        </div>
      </div>
    </aside>

    <main class="panel">
      <div class="card">
        <div class="mobile-brand">
          <div class="brand-mark">
            <svg viewBox="0 0 32 32" fill="none" aria-hidden="true">
              <path d="M16 3.5 27 9.6v12.8L16 28.5 5 22.4V9.6L16 3.5Z" stroke="currentColor" stroke-width="1.6" />
              <path d="M10.5 17.2h3.1l1.7-4.1 2.2 7 1.6-2.9h2.4" stroke="currentColor" stroke-width="1.7" stroke-linecap="round" stroke-linejoin="round" />
            </svg>
          </div>
          <strong>智维云</strong>
        </div>

        <header>
          <h2>登录工作台</h2>
          <p>使用管理员账号进入设备运维中心</p>
        </header>

        <form @submit.prevent="submit">
          <label class="field">
            <span>账号</span>
            <input v-model.trim="form.username" autocomplete="username" placeholder="请输入账号" />
          </label>
          <label class="field">
            <span>密码</span>
            <input v-model="form.password" type="password" autocomplete="current-password" placeholder="请输入密码" />
          </label>

          <p v-if="error" class="error">{{ error }}</p>

          <button class="submit" type="submit" :disabled="loading">
            {{ loading ? '登录中…' : '进入工作台' }}
            <ArrowRight v-if="!loading" :size="16" />
          </button>
        </form>

        <div class="demo">
          演示账号 <code>admin</code><span>/</span><code>123456</code>
        </div>
      </div>
    </main>
  </div>
</template>

<style scoped>
.login-page {
  min-height: 100vh;
  display: grid;
  grid-template-columns: minmax(0, 1.08fr) minmax(460px, 0.92fr);
  background: var(--bg);
}

.visual {
  background:
    radial-gradient(900px 500px at 0% 0%, rgba(166, 124, 82, 0.16), transparent 55%),
    linear-gradient(160deg, #111110 0%, #171714 55%, #111110 100%);
  color: #e9e4da;
  display: flex;
  align-items: center;
  padding: 56px 64px;
  position: relative;
  overflow: hidden;
}

.visual::after {
  content: '';
  position: absolute;
  right: -140px;
  bottom: -180px;
  width: 460px;
  height: 460px;
  border: 1px solid rgba(201, 168, 127, 0.14);
  border-radius: 50%;
  box-shadow: 0 0 0 60px rgba(201, 168, 127, 0.035), 0 0 0 120px rgba(201, 168, 127, 0.02);
}

.visual-inner {
  position: relative;
  z-index: 1;
  max-width: 520px;
  width: 100%;
}

.brand {
  display: flex;
  align-items: center;
  gap: 11px;
}

.brand-mark {
  width: 40px;
  height: 40px;
  border-radius: 11px;
  display: grid;
  place-items: center;
  color: #d8b98f;
  background: rgba(166, 124, 82, 0.14);
  border: 1px solid rgba(201, 168, 127, 0.3);
}

.brand-mark svg {
  width: 24px;
  height: 24px;
}

.brand-text {
  display: flex;
  flex-direction: column;
  line-height: 1.15;
}

.brand-text strong {
  font-size: 16px;
  letter-spacing: 0.08em;
  color: #f4f1ea;
}

.brand-text span {
  margin-top: 3px;
  font-size: 8px;
  letter-spacing: 0.24em;
  color: #6e6a62;
}

.copy {
  margin-top: 72px;
}

.eyebrow {
  display: inline-block;
  color: #a99277;
  font-size: 11px;
  letter-spacing: 0.22em;
  text-transform: uppercase;
}

.copy h1 {
  margin: 16px 0 0;
  font-size: 42px;
  line-height: 1.28;
  letter-spacing: 0.01em;
  font-weight: 600;
  color: #f7f3eb;
}

.copy p {
  margin: 18px 0 0;
  max-width: 420px;
  color: #9a958b;
  font-size: 13.5px;
  line-height: 1.9;
}

.features {
  list-style: none;
  padding: 0;
  margin: 44px 0 0;
  display: grid;
  grid-template-columns: 1fr 1fr;
  gap: 14px 22px;
}

.features li {
  display: flex;
  align-items: center;
  gap: 8px;
  color: #b9b3a7;
  font-size: 12px;
}

.features svg {
  color: #a99277;
  flex: none;
}

.visual-foot {
  margin-top: 64px;
  display: flex;
  align-items: center;
  gap: 8px;
  color: #6e6a62;
  font-size: 11px;
}

.pulse {
  width: 6px;
  height: 6px;
  border-radius: 50%;
  background: #7fa08a;
  box-shadow: 0 0 0 4px rgba(127, 160, 138, 0.12);
}

.panel {
  display: flex;
  align-items: center;
  justify-content: center;
  padding: 40px;
}

.card {
  width: 100%;
  max-width: 420px;
  padding: 34px 32px 30px;
  border: 1px solid var(--line);
  border-radius: 16px;
  background: var(--surface);
  box-shadow: 0 24px 60px -40px rgba(24, 22, 18, 0.45);
}

.mobile-brand {
  display: none;
  align-items: center;
  gap: 10px;
  margin-bottom: 32px;
  color: var(--ink);
}

.card header h2 {
  margin: 0;
  color: var(--ink);
  font-size: 26px;
  font-weight: 650;
  letter-spacing: -0.02em;
}

.card header p {
  margin: 8px 0 0;
  color: var(--muted);
  font-size: 13px;
}

form {
  margin-top: 30px;
  display: flex;
  flex-direction: column;
  gap: 16px;
}

.field {
  display: flex;
  flex-direction: column;
  gap: 8px;
}

.field span {
  color: var(--ink-2);
  font-size: 12px;
  font-weight: 500;
}

.field input {
  width: 100%;
  min-width: 0;
  height: 44px;
  border: 1px solid var(--line);
  border-radius: 10px;
  background: var(--surface);
  padding: 0 13px;
  font-size: 13.5px;
  color: var(--ink);
  outline: none;
  transition: border-color 0.18s ease, box-shadow 0.18s ease;
}

.field input:focus {
  border-color: #d3b58f;
  box-shadow: 0 0 0 3px rgba(166, 124, 82, 0.10);
}

.error {
  margin: 0;
  padding: 9px 12px;
  border-radius: 8px;
  background: #f7edea;
  color: #8f3f3a;
  font-size: 12px;
}

.submit {
  height: 44px;
  border: none;
  border-radius: 10px;
  background: #1b1b18;
  color: #fff;
  font-size: 13.5px;
  font-weight: 500;
  display: inline-flex;
  align-items: center;
  justify-content: center;
  gap: 8px;
  transition: background 0.18s ease;
  margin-top: 4px;
}

.submit:hover:not(:disabled) {
  background: #2a2a26;
}

.submit:disabled {
  opacity: 0.65;
  cursor: default;
}

.demo {
  margin-top: 26px;
  padding-top: 18px;
  border-top: 1px solid var(--line);
  color: var(--muted);
  font-size: 11.5px;
  display: flex;
  align-items: center;
  gap: 6px;
}

.demo code {
  font-family: Consolas, monospace;
  background: #f2efe8;
  color: var(--ink-2);
  border-radius: 5px;
  padding: 2px 6px;
  font-size: 11px;
}

.demo span {
  color: #c3bdb0;
}

@media (max-width: 900px) {
  .login-page {
    grid-template-columns: 1fr;
  }

  .visual {
    display: none;
  }

  .panel {
    padding: 24px;
  }

  .mobile-brand {
    display: flex;
  }

  .card {
    max-width: 420px;
    padding: 28px 24px 24px;
  }
}
</style>
