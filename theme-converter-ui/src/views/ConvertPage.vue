<template>
  <div>
    <a-alert message="选择一个版本映射，在左侧粘贴原始模板 JSON，点击「执行转换」后右侧将显示转换结果" type="info" show-icon style="margin-bottom: 16px;" />
    <a-row :gutter="16" style="margin-bottom: 16px;">
      <a-col :span="12">
        <span style="margin-right: 8px;">
          版本映射
          <a-tooltip title="选择需要转换的版本映射关系，需提前在「版本映射」页面配置">
            <question-circle-outlined style="margin-left: 4px; color: #999;" />
          </a-tooltip>
        </span>
        <a-select
          v-model:value="selectedMappingId"
          placeholder="选择版本映射（源版本 → 目标版本）"
          style="width: 70%"
          :options="mappingOptions"
        />
      </a-col>
      <a-col :span="12">
        <a-button type="primary" @click="doConvert" :loading="loading" :disabled="!selectedMappingId">
          执行转换
        </a-button>
        <a-button style="margin-left: 8px;" @click="copyResult" :disabled="!outputJson">
          复制结果
        </a-button>
      </a-col>
    </a-row>
    <a-row :gutter="16">
      <a-col :span="12">
        <div style="margin-bottom: 8px; font-weight: bold;">
          输入 JSON
          <a-tooltip title="粘贴 Shopify 模板的 JSON 内容，通常来自 templates/*.json 文件">
            <question-circle-outlined style="margin-left: 4px; color: #999;" />
          </a-tooltip>
        </div>
        <a-textarea
          v-model:value="inputJson"
          :rows="25"
          placeholder="粘贴 Shopify 模板 JSON（templates/*.json 文件内容）..."
          style="font-family: monospace; font-size: 12px;"
        />
      </a-col>
      <a-col :span="12">
        <div style="margin-bottom: 8px; font-weight: bold;">
          输出 JSON
          <a-tooltip title="转换后的 JSON 结果，可直接复制粘贴替换原文件内容">
            <question-circle-outlined style="margin-left: 4px; color: #999;" />
          </a-tooltip>
        </div>
        <a-textarea
          v-model:value="outputJson"
          :rows="25"
          readonly
          placeholder="转换结果将显示在这里..."
          style="font-family: monospace; font-size: 12px;"
        />
      </a-col>
    </a-row>
  </div>
</template>

<script setup lang="ts">
import { ref, onMounted } from 'vue'
import { message } from 'ant-design-vue'
import api from '../api'

const selectedMappingId = ref<number | null>(null)
const inputJson = ref('')
const outputJson = ref('')
const loading = ref(false)
const mappingOptions = ref<any[]>([])

onMounted(async () => {
  try {
    const res: any = await api.get('/version-mappings')
    mappingOptions.value = (res.data || []).map((m: any) => ({
      value: m.id,
      label: `${m.sourceVersionName || m.sourceVersionId} → ${m.targetVersionName || m.targetVersionId}`
    }))
  } catch (e) {
    message.error('加载版本映射失败')
  }
})

const doConvert = async () => {
  if (!selectedMappingId.value || !inputJson.value.trim()) {
    message.warning('请选择版本映射并输入 JSON')
    return
  }
  loading.value = true
  try {
    const res: any = await api.post('/convert', {
      versionMappingId: selectedMappingId.value,
      inputJson: inputJson.value
    })
    if (res.code === 200) {
      outputJson.value = res.data.outputJson
      message.success('转换成功')
    } else {
      message.error(res.message || '转换失败')
    }
  } catch (e: any) {
    message.error('转换失败: ' + (e.message || e))
  } finally {
    loading.value = false
  }
}

const copyResult = async () => {
  try {
    await navigator.clipboard.writeText(outputJson.value)
    message.success('已复制到剪贴板')
  } catch {
    message.error('复制失败')
  }
}
</script>
