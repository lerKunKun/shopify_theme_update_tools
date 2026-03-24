<template>
  <div>
    <a-row :gutter="16" style="margin-bottom: 16px;">
      <a-col :span="8">
        <a-select v-model:value="selectedMappingId" placeholder="按版本映射筛选" style="width: 100%" :options="mappingOptions" allowClear @change="loadData" />
      </a-col>
      <a-col>
        <a-button type="primary" @click="showModal()">新增注入规则</a-button>
      </a-col>
    </a-row>
    <a-table :dataSource="dataSource" :columns="columns" rowKey="id" :loading="loading">
      <template #bodyCell="{ column, record }">
        <template v-if="column.key === 'isDisabled'">
          <a-tag :color="record.isDisabled ? 'orange' : 'green'">{{ record.isDisabled ? '禁用' : '启用' }}</a-tag>
        </template>
        <template v-if="column.key === 'action'">
          <a-button type="link" @click="showModal(record)">编辑</a-button>
          <a-popconfirm title="确定删除？" @confirm="handleDelete(record.id)">
            <a-button type="link" danger>删除</a-button>
          </a-popconfirm>
        </template>
      </template>
    </a-table>

    <a-modal v-model:open="modalVisible" :title="editingId ? '编辑' : '新增'" @ok="handleSave" width="600px">
      <a-form :label-col="{ span: 8 }" :wrapper-col="{ span: 14 }">
        <a-form-item>
          <template #label>
            版本映射
            <a-tooltip title="该注入规则所属的版本映射关系">
              <question-circle-outlined style="margin-left: 4px; color: #999;" />
            </a-tooltip>
          </template>
          <a-select v-model:value="form.versionMappingId" :options="mappingOptions" placeholder="选择版本映射" />
        </a-form-item>
        <a-form-item>
          <template #label>
            Section名称
            <a-tooltip title="注入 block 到哪个 section 中，需精确匹配 section 的 key 或 type">
              <question-circle-outlined style="margin-left: 4px; color: #999;" />
            </a-tooltip>
          </template>
          <a-input v-model:value="form.sectionName" placeholder="如 main、header" />
        </a-form-item>
        <a-form-item>
          <template #label>
            触发位置
            <a-tooltip title="在哪个现有 block key 之后插入新 block。留空则插入到 section 的最前面">
              <question-circle-outlined style="margin-left: 4px; color: #999;" />
            </a-tooltip>
          </template>
          <a-input v-model:value="form.triggerAfterBlockKey" placeholder="留空=插入到最前面" />
        </a-form-item>
        <a-form-item>
          <template #label>
            注入Block ID
            <a-tooltip title="注入的新 block 在 JSON 中的唯一标识 key">
              <question-circle-outlined style="margin-left: 4px; color: #999;" />
            </a-tooltip>
          </template>
          <a-input v-model:value="form.injectBlockId" placeholder="如 announcement" />
        </a-form-item>
        <a-form-item>
          <template #label>
            注入Block Type
            <a-tooltip title="注入的新 block 的 type 值，即该组件的类型标识">
              <question-circle-outlined style="margin-left: 4px; color: #999;" />
            </a-tooltip>
          </template>
          <a-input v-model:value="form.injectBlockType" placeholder="如 shopify://apps/announcement-bar" />
        </a-form-item>
        <a-form-item>
          <template #label>
            默认禁用
            <a-tooltip title="开启后注入的 block 会带有 &quot;disabled&quot;: true 属性，用户需手动启用">
              <question-circle-outlined style="margin-left: 4px; color: #999;" />
            </a-tooltip>
          </template>
          <a-switch v-model:checked="form.isDisabled" />
        </a-form-item>
        <a-form-item>
          <template #label>
            排序
            <a-tooltip title="多条注入规则的执行顺序，数字越小越先执行">
              <question-circle-outlined style="margin-left: 4px; color: #999;" />
            </a-tooltip>
          </template>
          <a-input-number v-model:value="form.sortOrder" :min="0" />
        </a-form-item>
        <a-form-item>
          <template #label>
            Settings JSON
            <a-tooltip title="注入 block 的 settings 配置，JSON 格式，如 {&quot;text&quot;: &quot;Welcome&quot;}">
              <question-circle-outlined style="margin-left: 4px; color: #999;" />
            </a-tooltip>
          </template>
          <a-textarea v-model:value="form.settingsJson" :rows="4" placeholder='{"key": "value"}' style="font-family: monospace;" />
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
const form = reactive({
  versionMappingId: null as number | null, sectionName: '', triggerAfterBlockKey: '',
  injectBlockId: '', injectBlockType: '', isDisabled: false, settingsJson: '', sortOrder: 0
})

const columns = [
  { title: 'ID', dataIndex: 'id', key: 'id', width: 60 },
  { title: 'Section', dataIndex: 'sectionName', key: 'sectionName' },
  { title: '触发位置', dataIndex: 'triggerAfterBlockKey', key: 'triggerAfterBlockKey', customRender: ({ text }: any) => text || '(最前面)' },
  { title: '注入ID', dataIndex: 'injectBlockId', key: 'injectBlockId' },
  { title: '注入Type', dataIndex: 'injectBlockType', key: 'injectBlockType' },
  { title: '状态', key: 'isDisabled', width: 80 },
  { title: '排序', dataIndex: 'sortOrder', key: 'sortOrder', width: 60 },
  { title: '操作', key: 'action', width: 160 }
]

const loadData = async () => {
  loading.value = true
  try {
    const params = selectedMappingId.value ? { versionMappingId: selectedMappingId.value } : {}
    const res: any = await api.get('/block-injections', { params })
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
    Object.assign(form, {
      versionMappingId: record.versionMappingId, sectionName: record.sectionName,
      triggerAfterBlockKey: record.triggerAfterBlockKey || '', injectBlockId: record.injectBlockId,
      injectBlockType: record.injectBlockType, isDisabled: record.isDisabled || false,
      settingsJson: record.settingsJson || '', sortOrder: record.sortOrder || 0
    })
  } else {
    editingId.value = null
    Object.assign(form, {
      versionMappingId: selectedMappingId.value, sectionName: '', triggerAfterBlockKey: '',
      injectBlockId: '', injectBlockType: '', isDisabled: false, settingsJson: '', sortOrder: 0
    })
  }
  modalVisible.value = true
}

const handleSave = async () => {
  try {
    const data = { ...form, triggerAfterBlockKey: form.triggerAfterBlockKey || null }
    if (editingId.value) {
      await api.put(`/block-injections/${editingId.value}`, data)
    } else {
      await api.post('/block-injections', data)
    }
    message.success('保存成功')
    modalVisible.value = false
    loadData()
  } catch { message.error('保存失败') }
}

const handleDelete = async (id: number) => {
  try {
    await api.delete(`/block-injections/${id}`)
    message.success('删除成功')
    loadData()
  } catch { message.error('删除失败') }
}
</script>
