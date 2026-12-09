<script setup>
import { onMounted, ref } from 'vue'
import { Building2, ShieldCheck, Bell, SlidersHorizontal } from 'lucide-vue-next'
import { api } from '../api/http'

const roles = ref([
  { name: '系统管理员', code: 'ADMIN', members: 2, desc: '全部权限' },
  { name: '运维主管', code: 'MANAGER', members: 5, desc: '工单、巡检、报表' },
  { name: '维修工程师', code: 'ENGINEER', members: 18, desc: '工单处理、巡检执行' },
  { name: '巡检员', code: 'INSPECTOR', members: 24, desc: '巡检任务、异常上报' },
])

const org = ref({
  name: '智维云 · 设备运维中心',
  code: 'ZW-OM-001',
  manager: '李星宇',
  region: '甘肃 · 兰州',
})

const save = async () => {
  try {
    await api.put('/settings/org', org.value)
  } catch (e) {
    console.warn('settings api:', e.message)
  }
}

onMounted(async () => {
  try {
    const [data, roleList] = await Promise.all([api.get('/settings/org'), api.get('/settings/roles')])
    if (data) org.value = { ...org.value, ...data }
    if (roleList) roles.value = roleList
  } catch (e) {
    console.warn('settings api fallback:', e.message)
  }
})

const toggles = [
  { label: '工单超时提醒', desc: 'SLA 即将超时时推送站内信', on: true },
  { label: '低库存预警', desc: '备件低于安全库存时通知管理员', on: true },
  { label: '巡检异常通知', desc: '巡检发现异常自动通知主管', on: true },
  { label: '周报邮件', desc: '每周一发送运营周报', on: false },
]
</script>

<template>
  <div class="page">
    <div class="page-head">
      <div>
        <h1 class="page-title">系统设置</h1>
        <p class="page-sub">组织、角色权限与系统参数</p>
      </div>
    </div>

    <div class="settings-grid">
      <section class="card block">
        <div class="block-head">
          <div class="block-icon"><Building2 :size="17" /></div>
          <div>
            <h2>组织信息</h2>
            <p>当前工作空间的基础信息</p>
          </div>
        </div>
        <div class="form-grid">
          <label><span>组织名称</span><input v-model="org.name" class="input" /></label>
          <label><span>组织编码</span><input v-model="org.code" class="input" disabled /></label>
          <label><span>管理员</span><input v-model="org.manager" class="input" /></label>
          <label><span>所在地区</span><input v-model="org.region" class="input" /></label>
        </div>
        <button class="btn btn-primary save" @click="save">保存修改</button>
      </section>

      <section class="card block">
        <div class="block-head">
          <div class="block-icon"><ShieldCheck :size="17" /></div>
          <div>
            <h2>角色权限</h2>
            <p>按角色控制菜单、接口与数据范围</p>
          </div>
        </div>
        <div class="role-list">
          <div v-for="role in roles" :key="role.code" class="role-row">
            <div class="role-main">
              <strong>{{ role.name }}</strong>
              <span>{{ role.code }} · {{ role.desc }}</span>
            </div>
            <span class="role-members">{{ role.members }} 人</span>
            <button class="role-edit">配置</button>
          </div>
        </div>
      </section>

      <section class="card block">
        <div class="block-head">
          <div class="block-icon"><Bell :size="17" /></div>
          <div>
            <h2>通知设置</h2>
            <p>控制站内信与邮件提醒</p>
          </div>
        </div>
        <div class="toggle-list">
          <div v-for="item in toggles" :key="item.label" class="toggle-row">
            <div>
              <strong>{{ item.label }}</strong>
              <span>{{ item.desc }}</span>
            </div>
            <button class="switch" :class="{ on: item.on }" role="switch" :aria-checked="item.on">
              <i></i>
            </button>
          </div>
        </div>
      </section>

      <section class="card block">
        <div class="block-head">
          <div class="block-icon"><SlidersHorizontal :size="17" /></div>
          <div>
            <h2>系统参数</h2>
            <p>工单与巡检的默认规则</p>
          </div>
        </div>
        <div class="param-list">
          <div><span>默认 SLA 时长</span><b>4 小时</b></div>
          <div><span>巡检超时提前提醒</span><b>30 分钟</b></div>
          <div><span>工单自动关闭</span><b>验收后 7 天</b></div>
          <div><span>备件安全库存预警</span><b>开启</b></div>
        </div>
      </section>
    </div>
  </div>
</template>

<style scoped>
.settings-grid {
  display: grid;
  grid-template-columns: 1fr 1fr;
  gap: 16px;
}

.block {
  padding: 18px;
}

.block-head {
  display: flex;
  align-items: flex-start;
  gap: 11px;
  margin-bottom: 16px;
}

.block-icon {
  width: 34px;
  height: 34px;
  border-radius: 10px;
  display: grid;
  place-items: center;
  color: #8A6A4F;
  background: #F5EFE7;
  flex: none;
}

.block-head h2 {
  margin: 0;
  color: var(--ink);
  font-size: 14px;
  font-weight: 600;
}

.block-head p {
  margin: 4px 0 0;
  color: var(--muted);
  font-size: 11.5px;
}

.form-grid {
  display: grid;
  grid-template-columns: 1fr 1fr;
  gap: 12px;
}

.form-grid label {
  display: flex;
  flex-direction: column;
  gap: 6px;
}

.form-grid span {
  color: var(--muted);
  font-size: 11px;
}

.form-grid .input:disabled {
  background: #f7f9fc;
  color: #8F8B82;
}

.save {
  margin-top: 16px;
}

.role-list {
  display: flex;
  flex-direction: column;
}

.role-row {
  display: flex;
  align-items: center;
  gap: 12px;
  padding: 11px 0;
  border-bottom: 1px solid #f0f3f8;
}

.role-row:last-child {
  border-bottom: none;
}

.role-main {
  flex: 1;
  display: flex;
  flex-direction: column;
  gap: 2px;
}

.role-main strong {
  color: var(--ink-2);
  font-size: 12.5px;
  font-weight: 550;
}

.role-main span {
  color: var(--muted);
  font-size: 10.5px;
}

.role-members {
  color: var(--muted);
  font-size: 11px;
}

.role-edit {
  height: 28px;
  padding: 0 10px;
  border: 1px solid var(--line);
  border-radius: 7px;
  background: #fff;
  color: var(--ink-2);
  font-size: 11px;
}

.role-edit:hover {
  color: var(--primary);
  border-color: #bdd4f2;
}

.toggle-list {
  display: flex;
  flex-direction: column;
}

.toggle-row {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 12px;
  padding: 11px 0;
  border-bottom: 1px solid #f0f3f8;
}

.toggle-row:last-child {
  border-bottom: none;
}

.toggle-row strong {
  display: block;
  color: var(--ink-2);
  font-size: 12.5px;
  font-weight: 550;
}

.toggle-row span {
  display: block;
  margin-top: 3px;
  color: var(--muted);
  font-size: 10.5px;
}

.switch {
  width: 38px;
  height: 22px;
  border: none;
  border-radius: 999px;
  background: #dfe6f0;
  padding: 2px;
  transition: background 0.18s ease;
  flex: none;
}

.switch i {
  display: block;
  width: 18px;
  height: 18px;
  border-radius: 50%;
  background: #fff;
  box-shadow: 0 1px 3px rgba(24, 22, 18, 0.2);
  transition: transform 0.18s ease;
}

.switch.on {
  background: #A67C52;
}

.switch.on i {
  transform: translateX(16px);
}

.param-list {
  display: flex;
  flex-direction: column;
}

.param-list div {
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 12px 0;
  border-bottom: 1px solid #f0f3f8;
  font-size: 12px;
}

.param-list div:last-child {
  border-bottom: none;
}

.param-list span {
  color: var(--muted);
}

.param-list b {
  color: var(--ink-2);
  font-weight: 500;
}

@media (max-width: 1000px) {
  .settings-grid {
    grid-template-columns: 1fr;
  }
}

@media (max-width: 560px) {
  .form-grid {
    grid-template-columns: 1fr;
  }
}
</style>
