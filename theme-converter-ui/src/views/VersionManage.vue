<template>
  <div>
    <a-button type="primary" @click="showModal()" style="margin-bottom: 16px;">新增版本</a-button>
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

    <a-modal v-model:open="modalVisible" :title="editingId ? '编辑版本' : '新增版本'" @ok="handleSave">
      <a-form :label-col="{ span: 6 }" :wrapper-col="{ span: 16 }">
        <a-form-item>
          <template #label>
            版本编码
            <a-tooltip title="用于标识版本的唯一编码，例如 v1.0、v2.0、dawn-13.0 等">
              <question-circle-outlined style="margin-left: 4px; color: #999;" />
            </a-tooltip>
          </template>
          <a-input v-model:value="form.versionCode" placeholder="如 v1.0、dawn-13.0" />
        </a-form-item>
        <a-form-item>
          <template #label>
            版本名称
            <a-tooltip title="版本的显示名称，用于在前台展示，例如 Dawn 13.0、Starter Theme v1">
              <question-circle-outlined style="margin-left: 4px; color: #999;" />
            </a-tooltip>
          </template>
          <a-input v-model:value="form.versionName" placeholder="如 Dawn 13.0" />
        </a-form-item>
        <a-form-item>
          <template #label>
            描述
            <a-tooltip title="版本的详细描述，方便区分不同版本的用途和特点">
              <question-circle-outlined style="margin-left: 4px; color: #999;" />
            </a-tooltip>
          </template>
          <a-textarea v-model:value="form.description" :rows="3" placeholder="可选，记录该版本的特点或来源" />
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
const loading = ref(false)
const modalVisible = ref(false)
const editingId = ref<number | null>(null)
const form = reactive({ versionCode: '', versionName: '', description: '' })

const columns = [
  { title: 'ID', dataIndex: 'id', key: 'id', width: 60 },
  { title: '版本编码', dataIndex: 'versionCode', key: 'versionCode' },
  { title: '版本名称', dataIndex: 'versionName', key: 'versionName' },
  { title: '描述', dataIndex: 'description', key: 'description' },
  { title: '操作', key: 'action', width: 160 }
]

const loadData = async () => {
  loading.value = true
  try {
    const res: any = await api.get('/versions')
    dataSource.value = res.data || []
  } catch { message.error('加载失败') }
  finally { loading.value = false }
}

onMounted(loadData)

const showModal = (record?: any) => {
  if (record) {
    editingId.value = record.id
    Object.assign(form, { versionCode: record.versionCode, versionName: record.versionName, description: record.description || '' })
  } else {
    editingId.value = null
    Object.assign(form, { versionCode: '', versionName: '', description: '' })
  }
  modalVisible.value = true
}

const handleSave = async () => {
  try {
    if (editingId.value) {
      await api.put(`/versions/${editingId.value}`, form)
    } else {
      await api.post('/versions', form)
    }
    message.success('保存成功')
    modalVisible.value = false
    loadData()
  } catch { message.error('保存失败') }
}

const handleDelete = async (id: number) => {
  try {
    await api.delete(`/versions/${id}`)
    message.success('删除成功')
    loadData()
  } catch { message.error('删除失败') }
}
</script>
