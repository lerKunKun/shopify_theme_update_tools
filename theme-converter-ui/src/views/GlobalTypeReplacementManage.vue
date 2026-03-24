<template>
  <div>
    <a-row :gutter="16" style="margin-bottom: 16px;">
      <a-col :span="8">
        <a-select v-model:value="selectedMappingId" placeholder="按版本映射筛选" style="width: 100%" :options="mappingOptions" allowClear @change="loadData" />
      </a-col>
      <a-col>
        <a-button type="primary" @click="showModal()">新增全局替换</a-button>
      </a-col>
    </a-row>
    <a-table :dataSource="dataSource" :columns="columns" rowKey="id" :loading="loading">
      <template #bodyCell="{ column, record }">
        <template v-if="column.key === 'action'">
          <a-button type="link" @click="showModal(record)">编辑</a-button>
          <a-popconfirm title="确定删除？" @confirm="handleDelete(record.id)">
            <a-button type="link" danger>删除</a-button>
          </a-popconfirm>
        </template>
      </template>
    </a-table>

    <a-modal v-model:open="modalVisible" :title="editingId ? '编辑' : '新增'" @ok="handleSave">
      <a-form :label-col="{ span: 6 }" :wrapper-col="{ span: 16 }">
        <a-form-item>
          <template #label>
            版本映射
            <a-tooltip title="该全局替换规则所属的版本映射关系">
              <question-circle-outlined style="margin-left: 4px; color: #999;" />
            </a-tooltip>
          </template>
          <a-select v-model:value="form.versionMappingId" :options="mappingOptions" placeholder="选择版本映射" />
        </a-form-item>
        <a-form-item>
          <template #label>
            源值
            <a-tooltip title="在整个 JSON 中搜索的原始 type 值，会递归匹配所有层级中的 &quot;type&quot; 字段">
              <question-circle-outlined style="margin-left: 4px; color: #999;" />
            </a-tooltip>
          </template>
          <a-input v-model:value="form.sourceValue" placeholder="如 old-banner" />
        </a-form-item>
        <a-form-item>
          <template #label>
            替换值
            <a-tooltip title="匹配到源值后替换为的新 type 值">
              <question-circle-outlined style="margin-left: 4px; color: #999;" />
            </a-tooltip>
          </template>
          <a-input v-model:value="form.targetValue" placeholder="如 new-hero" />
        </a-form-item>
      </a-form>
    </a-modal>
  </div>
</template>

<script setup lang="ts">
import { ref, onMounted, reactive } from 'vue'
import { message } from 'ant-design-vue'
import { QuestionCircleOutlined } from '@ant-design/icons-vue'
import api from '../api'

const dataSource = ref<any[]>([])
const mappingOptions = ref<any[]>([])
const selectedMappingId = ref<number | null>(null)
const loading = ref(false)
const modalVisible = ref(false)
const editingId = ref<number | null>(null)
const form = reactive({ versionMappingId: null as number | null, sourceValue: '', targetValue: '' })

const columns = [
  { title: 'ID', dataIndex: 'id', key: 'id', width: 60 },
  { title: '源值', dataIndex: 'sourceValue', key: 'sourceValue' },
  { title: '替换值', dataIndex: 'targetValue', key: 'targetValue' },
  { title: '操作', key: 'action', width: 160 }
]

const loadData = async () => {
  loading.value = true
  try {
    const params = selectedMappingId.value ? { versionMappingId: selectedMappingId.value } : {}
    const res: any = await api.get('/global-type-replacements', { params })
    dataSource.value = res.data || []
  } catch { message.error('加载失败') }
  finally { loading.value = false }
}

const loadMappings = async () => {
  try {
    const res: any = await api.get('/version-mappings')
    mappingOptions.value = (res.data || []).map((m: any) => ({
      value: m.id,
      label: `${m.sourceVersionName || m.sourceVersionId} → ${m.targetVersionName || m.targetVersionId}`
    }))
  } catch { /* ignore */ }
}

onMounted(() => { loadData(); loadMappings() })

const showModal = (record?: any) => {
  if (record) {
    editingId.value = record.id
    Object.assign(form, { versionMappingId: record.versionMappingId, sourceValue: record.sourceValue, targetValue: record.targetValue })
  } else {
    editingId.value = null
    Object.assign(form, { versionMappingId: selectedMappingId.value, sourceValue: '', targetValue: '' })
  }
  modalVisible.value = true
}

const handleSave = async () => {
  try {
    if (editingId.value) {
      await api.put(`/global-type-replacements/${editingId.value}`, form)
    } else {
      await api.post('/global-type-replacements', form)
    }
    message.success('保存成功')
    modalVisible.value = false
    loadData()
  } catch { message.error('保存失败') }
}

const handleDelete = async (id: number) => {
  try {
    await api.delete(`/global-type-replacements/${id}`)
    message.success('删除成功')
    loadData()
  } catch { message.error('删除失败') }
}
</script>
