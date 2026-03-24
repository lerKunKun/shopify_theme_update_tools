<template>
  <div>
    <a-button type="primary" @click="showModal()" style="margin-bottom: 16px;">新增映射</a-button>
    <a-table :dataSource="dataSource" :columns="columns" rowKey="id" :loading="loading">
      <template #bodyCell="{ column, record }">
        <template v-if="column.key === 'enabled'">
          <a-tag :color="record.enabled ? 'green' : 'red'">{{ record.enabled ? '启用' : '禁用' }}</a-tag>
        </template>
        <template v-if="column.key === 'action'">
          <a-button type="link" @click="showModal(record)">编辑</a-button>
          <a-popconfirm title="确定删除？" @confirm="handleDelete(record.id)">
            <a-button type="link" danger>删除</a-button>
          </a-popconfirm>
        </template>
      </template>
    </a-table>

    <a-modal v-model:open="modalVisible" :title="editingId ? '编辑映射' : '新增映射'" @ok="handleSave">
      <a-form :label-col="{ span: 6 }" :wrapper-col="{ span: 16 }">
        <a-form-item>
          <template #label>
            源版本
            <a-tooltip title="转换的起始版本，即当前模板 JSON 所属的版本">
              <question-circle-outlined style="margin-left: 4px; color: #999;" />
            </a-tooltip>
          </template>
          <a-select v-model:value="form.sourceVersionId" :options="versionOptions" placeholder="选择源版本" />
        </a-form-item>
        <a-form-item>
          <template #label>
            目标版本
            <a-tooltip title="转换的目标版本，即希望转换成的新版本格式">
              <question-circle-outlined style="margin-left: 4px; color: #999;" />
            </a-tooltip>
          </template>
          <a-select v-model:value="form.targetVersionId" :options="versionOptions" placeholder="选择目标版本" />
        </a-form-item>
        <a-form-item>
          <template #label>
            描述
            <a-tooltip title="对这个版本映射关系的备注说明">
              <question-circle-outlined style="margin-left: 4px; color: #999;" />
            </a-tooltip>
          </template>
          <a-textarea v-model:value="form.description" :rows="3" />
        </a-form-item>
        <a-form-item>
          <template #label>
            启用
            <a-tooltip title="关闭后该映射不会出现在转换页面的下拉选项中">
              <question-circle-outlined style="margin-left: 4px; color: #999;" />
            </a-tooltip>
          </template>
          <a-switch v-model:checked="form.enabled" />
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
const versionOptions = ref<any[]>([])
const loading = ref(false)
const modalVisible = ref(false)
const editingId = ref<number | null>(null)
const form = reactive({ sourceVersionId: null as number | null, targetVersionId: null as number | null, description: '', enabled: true })

const columns = [
  { title: 'ID', dataIndex: 'id', key: 'id', width: 60 },
  { title: '源版本', dataIndex: 'sourceVersionName', key: 'sourceVersionName' },
  { title: '目标版本', dataIndex: 'targetVersionName', key: 'targetVersionName' },
  { title: '描述', dataIndex: 'description', key: 'description' },
  { title: '状态', key: 'enabled', width: 80 },
  { title: '操作', key: 'action', width: 160 }
]

const loadData = async () => {
  loading.value = true
  try {
    const res: any = await api.get('/version-mappings')
    dataSource.value = res.data || []
  } catch { message.error('加载失败') }
  finally { loading.value = false }
}

const loadVersions = async () => {
  try {
    const res: any = await api.get('/versions')
    versionOptions.value = (res.data || []).map((v: any) => ({ value: v.id, label: `${v.versionName} (${v.versionCode})` }))
  } catch { /* ignore */ }
}

onMounted(() => { loadData(); loadVersions() })

const showModal = (record?: any) => {
  if (record) {
    editingId.value = record.id
    Object.assign(form, { sourceVersionId: record.sourceVersionId, targetVersionId: record.targetVersionId, description: record.description || '', enabled: record.enabled })
  } else {
    editingId.value = null
    Object.assign(form, { sourceVersionId: null, targetVersionId: null, description: '', enabled: true })
  }
  modalVisible.value = true
}

const handleSave = async () => {
  try {
    if (editingId.value) {
      await api.put(`/version-mappings/${editingId.value}`, form)
    } else {
      await api.post('/version-mappings', form)
    }
    message.success('保存成功')
    modalVisible.value = false
    loadData()
  } catch { message.error('保存失败') }
}

const handleDelete = async (id: number) => {
  try {
    await api.delete(`/version-mappings/${id}`)
    message.success('删除成功')
    loadData()
  } catch { message.error('删除失败') }
}
</script>
