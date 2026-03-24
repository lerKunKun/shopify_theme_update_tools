<template>
  <div>
    <a-row :gutter="16" style="margin-bottom: 16px;">
      <a-col :span="8">
        <a-select v-model:value="selectedMappingId" placeholder="按版本映射筛选" style="width: 100%" :options="mappingOptions" allowClear @change="loadData" />
      </a-col>
      <a-col>
        <a-button type="primary" @click="showModal()">新增类型映射</a-button>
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
            <a-tooltip title="该类型映射规则所属的版本映射关系">
              <question-circle-outlined style="margin-left: 4px; color: #999;" />
            </a-tooltip>
          </template>
          <a-select v-model:value="form.versionMappingId" :options="mappingOptions" placeholder="选择版本映射" />
        </a-form-item>
        <a-form-item>
          <template #label>
            Section名称
            <a-tooltip title="限制此规则只作用于指定 section（如 main、header），留空则对所有 section 生效">
              <question-circle-outlined style="margin-left: 4px; color: #999;" />
            </a-tooltip>
          </template>
          <a-input v-model:value="form.sectionName" placeholder="留空表示所有 section" />
        </a-form-item>
        <a-form-item>
          <template #label>
            源类型
            <a-tooltip title="需要被替换的旧 block type 值，例如 @app/old-gallery">
              <question-circle-outlined style="margin-left: 4px; color: #999;" />
            </a-tooltip>
          </template>
          <a-input v-model:value="form.sourceType" placeholder="如 @app/old-gallery" />
        </a-form-item>
        <a-form-item>
          <template #label>
            目标类型
            <a-tooltip title="替换后的新 block type 值，例如 shopify://apps/new-gallery">
              <question-circle-outlined style="margin-left: 4px; color: #999;" />
            </a-tooltip>
          </template>
          <a-input v-model:value="form.targetType" placeholder="如 shopify://apps/new-gallery" />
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
const form = reactive({ versionMappingId: null as number | null, sectionName: '', sourceType: '', targetType: '' })

const columns = [
  { title: 'ID', dataIndex: 'id', key: 'id', width: 60 },
  { title: 'Section', dataIndex: 'sectionName', key: 'sectionName', customRender: ({ text }: any) => text || '(全部)' },
  { title: '源类型', dataIndex: 'sourceType', key: 'sourceType' },
  { title: '目标类型', dataIndex: 'targetType', key: 'targetType' },
  { title: '操作', key: 'action', width: 160 }
]

const loadData = async () => {
  loading.value = true
  try {
    const params = selectedMappingId.value ? { versionMappingId: selectedMappingId.value } : {}
    const res: any = await api.get('/type-mappings', { params })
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
    Object.assign(form, { versionMappingId: record.versionMappingId, sectionName: record.sectionName || '', sourceType: record.sourceType, targetType: record.targetType })
  } else {
    editingId.value = null
    Object.assign(form, { versionMappingId: selectedMappingId.value, sectionName: '', sourceType: '', targetType: '' })
  }
  modalVisible.value = true
}

const handleSave = async () => {
  try {
    const data = { ...form, sectionName: form.sectionName || null }
    if (editingId.value) {
      await api.put(`/type-mappings/${editingId.value}`, data)
    } else {
      await api.post('/type-mappings', data)
    }
    message.success('保存成功')
    modalVisible.value = false
    loadData()
  } catch { message.error('保存失败') }
}

const handleDelete = async (id: number) => {
  try {
    await api.delete(`/type-mappings/${id}`)
    message.success('删除成功')
    loadData()
  } catch { message.error('删除失败') }
}
</script>
