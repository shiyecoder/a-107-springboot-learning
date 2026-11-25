<template>
  <div class="role-manage-page">
    <div class="table-container">
      <div class="table-header">
        <el-button type="primary" @click="handleAdd"><el-icon><Plus /></el-icon>新增</el-button>
      </div>
      
      <el-table :data="roles" v-loading="loading" stripe>
        <el-table-column prop="id" label="ID" width="80" />
        <el-table-column prop="roleName" label="角色名称" width="150" />
        <el-table-column prop="roleKey" label="权限标识" width="150" />
        <el-table-column prop="sort" label="排序" width="80" />
        <el-table-column prop="remark" label="备注" min-width="200" />
        <el-table-column label="状态" width="80">
          <template #default="{ row }">
            <el-tag :type="row.status === 1 ? 'success' : 'danger'">{{ row.status === 1 ? '正常' : '禁用' }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="createTime" label="创建时间" width="170" />
        <el-table-column label="操作" width="180" fixed="right">
          <template #default="{ row }">
            <el-button type="primary" link @click="handleEdit(row)">编辑</el-button>
            <el-button type="primary" link @click="handlePermission(row)">权限</el-button>
            <el-button type="danger" link @click="handleDelete(row)">删除</el-button>
          </template>
        </el-table-column>
      </el-table>
    </div>
    
    <!-- 编辑对话框 -->
    <el-dialog v-model="dialogVisible" :title="editId ? '编辑角色' : '新增角色'" width="500px">
      <el-form :model="form" :rules="rules" ref="formRef" label-width="80px">
        <el-form-item label="角色名称" prop="roleName">
          <el-input v-model="form.roleName" />
        </el-form-item>
        <el-form-item label="权限标识" prop="roleKey">
          <el-input v-model="form.roleKey" />
        </el-form-item>
        <el-form-item label="排序">
          <el-input-number v-model="form.sort" :min="0" />
        </el-form-item>
        <el-form-item label="状态">
          <el-radio-group v-model="form.status">
            <el-radio :label="1">正常</el-radio>
            <el-radio :label="0">禁用</el-radio>
          </el-radio-group>
        </el-form-item>
        <el-form-item label="备注">
          <el-input v-model="form.remark" type="textarea" :rows="3" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" @click="submitForm" :loading="submitting">确定</el-button>
      </template>
    </el-dialog>
    
    <!-- 权限对话框 -->
    <el-dialog v-model="permDialogVisible" title="分配权限" width="500px">
      <el-tree ref="menuTreeRef" :data="menuTree" show-checkbox node-key="id" default-expand-all
               :props="{ label: 'menuName', children: 'children' }" />
      <template #footer>
        <el-button @click="permDialogVisible = false">取消</el-button>
        <el-button type="primary" @click="savePermission" :loading="savingPerm">确定</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted, nextTick } from 'vue'
import { getRoleList, getRoleDetail, addRole, updateRole, deleteRole, getMenuTree, getRoleMenuIds } from '@/api/system'
import { ElMessage, ElMessageBox } from 'element-plus'

const loading = ref(false)
const submitting = ref(false)
const dialogVisible = ref(false)
const permDialogVisible = ref(false)
const savingPerm = ref(false)
const editId = ref(null)
const currentRoleId = ref(null)
const roles = ref([])
const menuTree = ref([])
const formRef = ref()
const menuTreeRef = ref()

const form = reactive({ roleName: '', roleKey: '', sort: 0, status: 1, remark: '' })
const rules = {
  roleName: [{ required: true, message: '请输入角色名称', trigger: 'blur' }],
  roleKey: [{ required: true, message: '请输入权限标识', trigger: 'blur' }]
}

const loadRoles = async () => {
  loading.value = true
  try {
    const res = await getRoleList({ pageNum: 1, pageSize: 100 })
    roles.value = res.data.list || []
  } finally {
    loading.value = false
  }
}

const handleAdd = () => {
  editId.value = null
  Object.assign(form, { roleName: '', roleKey: '', sort: 0, status: 1, remark: '' })
  dialogVisible.value = true
}

const handleEdit = async (row) => {
  editId.value = row.id
  Object.assign(form, { roleName: row.roleName, roleKey: row.roleKey, sort: row.sort, status: row.status, remark: row.remark })
  dialogVisible.value = true
}

const submitForm = async () => {
  const valid = await formRef.value.validate().catch(() => false)
  if (!valid) return
  
  submitting.value = true
  try {
    if (editId.value) {
      await updateRole({ ...form, id: editId.value })
      ElMessage.success('修改成功')
    } else {
      await addRole(form)
      ElMessage.success('新增成功')
    }
    dialogVisible.value = false
    loadRoles()
  } finally {
    submitting.value = false
  }
}

const handlePermission = async (row) => {
  currentRoleId.value = row.id
  const [menuRes, roleMenuRes] = await Promise.all([getMenuTree(), getRoleMenuIds(row.id)])
  menuTree.value = menuRes.data || []
  permDialogVisible.value = true
  
  await nextTick()
  menuTreeRef.value.setCheckedKeys(roleMenuRes.data || [])
}

const savePermission = async () => {
  savingPerm.value = true
  try {
    const menuIds = menuTreeRef.value.getCheckedKeys()
    await updateRole({ id: currentRoleId.value, menuIds })
    ElMessage.success('保存成功')
    permDialogVisible.value = false
  } finally {
    savingPerm.value = false
  }
}

const handleDelete = async (row) => {
  try {
    await ElMessageBox.confirm(`确定要删除角色【${row.roleName}】吗？`, '提示', { type: 'warning' })
    await deleteRole(row.id)
    ElMessage.success('删除成功')
    loadRoles()
  } catch {}
}

onMounted(() => loadRoles())
</script>

<style lang="scss" scoped>
.table-container {
  background: #fff;
  padding: 20px;
  border-radius: 8px;
  
  .table-header {
    margin-bottom: 16px;
  }
}
</style>








