<script setup>
import { computed } from 'vue'

const props = defineProps({
  text: { type: String, required: true },
})

const map = {
  待分配: 'badge-yellow',
  待接单: 'badge-blue',
  处理中: 'badge-blue',
  待验收: 'badge-violet',
  已完成: 'badge-green',
  驳回: 'badge-red',
  已取消: 'badge-gray',
  紧急: 'badge-red',
  高: 'badge-yellow',
  中: 'badge-blue',
  低: 'badge-gray',
  运行中: 'badge-green',
  待保养: 'badge-yellow',
  异常: 'badge-red',
  正常: 'badge-green',
  低库存: 'badge-red',
  执行中: 'badge-blue',
  待执行: 'badge-gray',
}

const cls = computed(() => map[props.text] || 'badge-gray')
</script>

<template>
  <span class="badge" :class="cls"><span class="dot"></span>{{ text }}</span>
</template>
