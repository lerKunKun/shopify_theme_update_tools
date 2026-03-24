<template>
  <div>
    <a-row :gutter="16" style="margin-bottom: 16px;">
      <a-col :span="8">
        <a-select v-model:value="selectedMappingId" placeholder="按版本映射筛选" style="width: 100%" :options="mappingOptions" allowClear @change="loadData" />
      </a-col>
      <a-col>
        <a-button type="primary" @click="showModal()">新增嵌套规则</a-button>
      </a-col>
    </a-row>
    <a-table :dataSource="dataSource" :columns="columns" rowKey="id" :loading="loading">
      <template #bodyCell="{ column, record }">
        <template v-if="column.key === 'isStatic'">
          <a-tag :color="record.isStatic ? 'blue' : 'default'">{{ record.isStatic ? '是' : '否' }}</a-tag>
        </template>
        <template v-if="column.key === 'receivesOriginalBlocks'">
          <a-tag :color="record.receivesOriginalBlocks ? 'green' : 'default'">{{ record.receivesOriginalBlocks ? '是' : '否' }}</a-tag>
        </template>
        <template v-if="column.key === 'action'">
          <a-button type="link" @click="showModal(record)">编辑</a-button>
          <a-button type="link" @click="showChildrenDrawer(record)">子Block</a-button>
          <a-popconfirm title="确定删除？" @confirm="handleDelete(record.id)">
            <a-button type="link" danger>删除</a-button>
          </a-popconfirm>
        </template>
      </template>
    </a-table>

    <!-- 主规则编辑弹窗 -->
    <a-modal v-model:open="modalVisible" :title="editingId ? '编辑' : '新增'" @ok="handleSave" width="600px">
      <a-form :label-col="{ span: 7 }" :wrapper-col="{ span: 15 }">
        <a-form-item>
          <template #label>
            版本映射
            <a-tooltip title="该嵌套规则所属的版本映射关系">
              <question-circle-outlined style="margin-left: 4px; color: #999;" />
            </a-tooltip>
          </template>
          <a-select v-model:value="form.versionMappingId" :options="mappingOptions" placeholder="选择版本映射" />
        </a-form-item>
        <a-form-item>
          <template #label>
            Section名称
            <a-tooltip title="此嵌套规则应用于哪个 section，如 main、header。需要精确匹配 section 的 key 或 type">
              <question-circle-outlined style="margin-left: 4px; color: #999;" />
            </a-tooltip>
          </template>
          <a-input v-model:value="form.sectionName" placeholder="如 main" />
        </a-form-item>
        <a-form-item>
          <template #label>
            Wrapper Key
            <a-tooltip title="包装层 block 的唯一标识 key，如 Gallery、Details，会作为新 block 的 key 出现在 JSON 中">
              <question-circle-outlined style="margin-left: 4px; color: #999;" />
            </a-tooltip>
          </template>
          <a-input v-model:value="form.wrapperBlockKey" placeholder="如 Gallery、Details" />
        </a-form-item>
        <a-form-item>
          <template #label>
            Wrapper Type
            <a-tooltip title="包装层 block 的 type 值，即新版本中这个包装层对应的组件类型">
              <question-circle-outlined style="margin-left: 4px; color: #999;" />
            </a-tooltip>
          </template>
          <a-input v-model:value="form.wrapperBlockType" placeholder="如 @theme/gallery" />
        </a-form-item>
        <a-form-item>
          <template #label>
            Static
            <a-tooltip title="开启后会在 block 中添加 &quot;static&quot;: true 属性，表示该 block 不可被用户移动或删除">
              <question-circle-outlined style="margin-left: 4px; color: #999;" />
            </a-tooltip>
          </template>
          <a-switch v-model:checked="form.isStatic" />
        </a-form-item>
        <a-form-item>
          <template #label>
            排序
            <a-tooltip title="多个 wrapper 之间的排列顺序，数字越小越靠前">
              <question-circle-outlined style="margin-left: 4px; color: #999;" />
            </a-tooltip>
          </template>
          <a-input-number v-model:value="form.sortOrder" :min="0" />
        </a-form-item>
        <a-form-item>
          <template #label>
            接收原Blocks
            <a-tooltip title="开启后，原 section 中的所有 blocks 会被移入此 wrapper 内部作为子 block">
              <question-circle-outlined style="margin-left: 4px; color: #999;" />
            </a-tooltip>
          </template>
          <a-switch v-model:checked="form.receivesOriginalBlocks" />
        </a-form-item>
        <a-form-item>
          <template #label>
            Settings JSON
            <a-tooltip title="wrapper block 的 settings 配置，以 JSON 格式填写，如 {&quot;padding_top&quot;: 20}">
              <question-circle-outlined style="margin-left: 4px; color: #999;" />
            </a-tooltip>
          </template>
          <a-textarea v-model:value="form.settingsJson" :rows="4" placeholder='{"key": "value"}' style="font-family: monospace;" />
        </a-form-item>
      </a-form>
    </a-modal>

    <!-- 子Block抽屉 -->
    <a-drawer v-model:open="childrenDrawerVisible" :title="`静态子Block - ${currentRule?.wrapperBlockKey || ''}`" width="600" @close="childrenDrawerVisible = false">
      <a-alert message="静态子 Block 会被固定添加到此 Wrapper 的内部，不受原 section blocks 影响" type="info" show-icon style="margin-bottom: 16px;" />
      <a-button type="primary" @click="showChildModal()" style="margin-bottom: 16px;">新增子Block</a-button>
      <a-table :dataSource="childrenData" :columns="childColumns" rowKey="id" size="small">
        <template #bodyCell="{ column, record }">
          <template v-if="column.key === 'action'">
            <a-button type="link" size="small" @click="showChildModal(record)">编辑</a-button>
            <a-popconfirm title="确定删除？" @confirm="handleDeleteChild(record.id)">
              <a-button type="link" size="small" danger>删除</a-button>
            </a-popconfirm>
          </template>
        </template>
      </a-table>

      <a-modal v-model:open="childModalVisible" :title="editingChildId ? '编辑子Block' : '新增子Block'" @ok="handleSaveChild">
        <a-form :label-col="{ span: 7 }" :wrapper-col="{ span: 15 }">
          <a-form-item>
            <template #label>
              Block Key
              <a-tooltip title="子 block 在 JSON 中的唯一标识 key，如 media-gallery">
                <question-circle-outlined style="margin-left: 4px; color: #999;" />
              </a-tooltip>
            </template>
            <a-input v-model:value="childForm.blockKey" placeholder="如 media-gallery" />
          </a-form-item>
          <a-form-item>
            <template #label>
              Block Type
              <a-tooltip title="子 block 的 type 值，即该组件的类型标识">
                <question-circle-outlined style="margin-left: 4px; color: #999;" />
              </a-tooltip>
            </template>
            <a-input v-model:value="childForm.blockType" placeholder="如 @theme/media-gallery" />
          </a-form-item>
          <a-form-item>
            <template #label>
              排序
              <a-tooltip title="在 wrapper 内部子 block 的排列顺序，数字越小越靠前">
                <question-circle-outlined style="margin-left: 4px; color: #999;" />
              </a-tooltip>
            </template>
            <a-input-number v-model:value="childForm.sortOrder" :min="0" />
          </a-form-item>
          <a-form-item>
            <template #label>
              Settings JSON
              <a-tooltip title="子 block 的 settings 配置，JSON 格式">
                <question-circle-outlined style="margin-left: 4px; color: #999;" />
              </a-tooltip>
            </template>
            <a-textarea v-model:value="childForm.settingsJson" :rows="4" placeholder='{"key": "value"}' style="font-family: monospace;" />
          </a-form-item>
        </a-form>
      </a-modal>
    </a-drawer>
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
  versionMappingId: null as number | null, sectionName: '', wrapperBlockKey: '', wrapperBlockType: '',
  isStatic: false, settingsJson: '', sortOrder: 0, receivesOriginalBlocks: false
})

// 子Block
const childrenDrawerVisible = ref(false)
const childrenData = ref<any[]>([])
const currentRule = ref<any>(null)
const childModalVisible = ref(false)
const editingChildId = ref<number | null>(null)
const childForm = reactive({ blockKey: '', blockType: '', sortOrder: 0, settingsJson: '' })

const columns = [
  { title: 'ID', dataIndex: 'id', key: 'id', width: 60 },
  { title: 'Section', dataIndex: 'sectionName', key: 'sectionName' },
  { title: 'Wrapper Key', dataIndex: 'wrapperBlockKey', key: 'wrapperBlockKey' },
  { title: 'Wrapper Type', dataIndex: 'wrapperBlockType', key: 'wrapperBlockType' },
  { title: 'Static', key: 'isStatic', width: 70 },
  { title: '接收Blocks', key: 'receivesOriginalBlocks', width: 90 },
  { title: '排序', dataIndex: 'sortOrder', key: 'sortOrder', width: 60 },
  { title: '操作', key: 'action', width: 200 }
]

const childColumns = [
  { title: 'ID', dataIndex: 'id', key: 'id', width: 60 },
  { title: 'Block Key', dataIndex: 'blockKey', key: 'blockKey' },
  { title: 'Block Type', dataIndex: 'blockType', key: 'blockType' },
  { title: '排序', dataIndex: 'sortOrder', key: 'sortOrder', width: 60 },
  { title: '操作', key: 'action', width: 140 }
]

const loadData = async () => {
  loading.value = true
  try {
    const params = selectedMappingId.value ? { versionMappingId: selectedMappingId.value } : {}
    const res: any = await api.get('/nesting-rules', { params })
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
      versionMappingId: record.versionMappingId, sectionName: record.sectionName, wrapperBlockKey: record.wrapperBlockKey,
      wrapperBlockType: record.wrapperBlockType, isStatic: record.isStatic || false, sortOrder: record.sortOrder || 0,
      receivesOriginalBlocks: record.receivesOriginalBlocks || false, settingsJson: record.settingsJson || ''
    })
  } else {
    editingId.value = null
    Object.assign(form, {
      versionMappingId: selectedMappingId.value, sectionName: '', wrapperBlockKey: '', wrapperBlockType: '',
      isStatic: false, settingsJson: '', sortOrder: 0, receivesOriginalBlocks: false
    })
  }
  modalVisible.value = true
}

const handleSave = async () => {
  try {
    if (editingId.value) {
      await api.put(`/nesting-rules/${editingId.value}`, form)
    } else {
      await api.post('/nesting-rules', form)
    }
    message.success('保存成功')
    modalVisible.value = false
    loadData()
  } catch { message.error('保存失败') }
}

const handleDelete = async (id: number) => {
  try {
    await api.delete(`/nesting-rules/${id}`)
    message.success('删除成功')
    loadData()
  } catch { message.error('删除失败') }
}

// 子Block
const showChildrenDrawer = async (record: any) => {
  currentRule.value = record
  childrenDrawerVisible.value = true
  try {
    const res: any = await api.get(`/nesting-rules/${record.id}/static-children`)
    childrenData.value = res.data || []
  } catch { message.error('加载子Block失败') }
}

const showChildModal = (record?: any) => {
  if (record) {
    editingChildId.value = record.id
    Object.assign(childForm, { blockKey: record.blockKey, blockType: record.blockType, sortOrder: record.sortOrder || 0, settingsJson: record.settingsJson || '' })
  } else {
    editingChildId.value = null
    Object.assign(childForm, { blockKey: '', blockType: '', sortOrder: 0, settingsJson: '' })
  }
  childModalVisible.value = true
}

const handleSaveChild = async () => {
  try {
    if (editingChildId.value) {
      await api.put(`/nesting-rules/static-children/${editingChildId.value}`, childForm)
    } else {
      await api.post(`/nesting-rules/${currentRule.value.id}/static-children`, childForm)
    }
    message.success('保存成功')
    childModalVisible.value = false
    showChildrenDrawer(currentRule.value)
  } catch { message.error('保存失败') }
}

const handleDeleteChild = async (id: number) => {
  try {
    await api.delete(`/nesting-rules/static-children/${id}`)
    message.success('删除成功')
    showChildrenDrawer(currentRule.value)
  } catch { message.error('删除失败') }
}
</script>
