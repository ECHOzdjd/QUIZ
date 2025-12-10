<template>
  <el-container>
    <el-header style="font-size: 40px; background-color: rgb(238, 241, 246)">
      <span>Quiz后台管理</span>
      <el-button type="text" @click="logout" style="float: right; margin-top: 15px;">退出登录</el-button>
    </el-header>
    <el-container>
      <el-aside width="200px" style="background-color: rgb(238, 241, 246)">
        <el-menu :default-openeds="['1']">
          <el-submenu index="1">
            <template slot="title">管理选项</template>
            <el-menu-item-group>
              <el-menu-item index="1-1"><router-link to="/user">用户管理</router-link></el-menu-item>
              <el-menu-item index="1-2"><router-link to="/question">题目管理</router-link></el-menu-item>
            </el-menu-item-group>
          </el-submenu>
        </el-menu>
      </el-aside>
      <el-main>
        <!-- 顶部的查询表单 -->
        <el-form :inline="true" :model="formInline" class="demo-form-inline">
          <el-form-item label="用户名">
            <el-input
              v-model="formInline.keyword"
              placeholder="请输入用户名"
              clearable
            ></el-input>
          </el-form-item>

          <el-form-item>
            <el-button type="primary" @click="onSearch">查询</el-button>
          </el-form-item>

          <el-form-item>
            <el-button @click="onReset">重置</el-button>
          </el-form-item>

          <el-form-item>
            <el-button type="success" @click="onAddNewUser">添加用户</el-button>
          </el-form-item>
        </el-form>
        <!-- 显示的table -->
        <el-table :data="tableData" style="width: 100%" v-loading="loading">
          <el-table-column label="ID" width="80" prop="id"></el-table-column>
          <el-table-column label="用户名" width="180" prop="username"></el-table-column>
          <el-table-column label="角色" width="120">
            <template slot-scope="scope">
              <el-tag :type="scope.row.role === 'admin' ? 'danger' : 'info'">
                {{ scope.row.role === 'admin' ? '管理员' : '普通用户' }}
              </el-tag>
            </template>
          </el-table-column>
          <el-table-column label="创建时间" width="200" prop="createTime"></el-table-column>
          <el-table-column label="操作">
            <template slot-scope="scope">
              <el-button
                size="mini"
                @click="handleEdit(scope.row)"
                >编辑</el-button
              >
              <el-button
                size="mini"
                type="warning"
                @click="handleResetPassword(scope.row)"
                >重置密码</el-button
              >
              <el-button
                size="mini"
                type="danger"
                @click="handleDelete(scope.row)"
                >删除</el-button
              >
            </template>
          </el-table-column>
        </el-table>
        <br />
        <!-- 分页 -->
        <el-pagination
          background
          layout="total, prev, pager, next, sizes"
          :total="total"
          :page-size="pageSize"
          :current-page="currentPage"
          :page-sizes="[10, 20, 50, 100]"
          @current-change="handlePageChange"
          @size-change="handleSizeChange"
        >
        </el-pagination>

        <!-- 添加/编辑用户Dialog -->
        <el-dialog :title="dialogTitle" :visible.sync="dialogFormVisible">
          <el-form :model="form" :rules="rules" ref="userForm">
            <el-form-item label="用户名" :label-width="formLabelWidth" prop="username">
              <el-input v-model="form.username" autocomplete="off" :disabled="isEdit"></el-input>
            </el-form-item>
            <el-form-item label="密码" :label-width="formLabelWidth" prop="password" v-if="!isEdit">
              <el-input v-model="form.password" type="password" autocomplete="off"></el-input>
            </el-form-item>
            <el-form-item label="确认密码" :label-width="formLabelWidth" prop="confirmPassword" v-if="!isEdit">
              <el-input v-model="form.confirmPassword" type="password" autocomplete="off"></el-input>
            </el-form-item>
            <el-form-item label="角色" :label-width="formLabelWidth" prop="role">
              <el-select v-model="form.role" placeholder="请选择用户角色">
                <el-option label="普通用户" value="user"></el-option>
                <el-option label="管理员" value="admin"></el-option>
              </el-select>
            </el-form-item>
          </el-form>
          <div slot="footer" class="dialog-footer">
            <el-button @click="dialogFormVisible = false">取 消</el-button>
            <el-button type="primary" @click="submitForm">确 定</el-button>
          </div>
        </el-dialog>
      </el-main>
    </el-container>
  </el-container>
</template>

<script>
import { getUserList, searchUser, addUser, updateUser, deleteUser, resetPassword } from '@/api/admin'

export default {
  data() {
    const validatePassword = (rule, value, callback) => {
      if (!this.isEdit && !value) {
        callback(new Error('请输入密码'))
      } else if (!this.isEdit && value.length < 6) {
        callback(new Error('密码长度不能少于6位'))
      } else {
        callback()
      }
    }
    const validateConfirmPassword = (rule, value, callback) => {
      if (!this.isEdit && value !== this.form.password) {
        callback(new Error('两次输入密码不一致'))
      } else {
        callback()
      }
    }
    
    return {
      loading: false,
      dialogFormVisible: false,
      dialogTitle: '添加用户',
      isEdit: false,
      formLabelWidth: '120px',
      form: {
        id: null,
        username: '',
        password: '',
        confirmPassword: '',
        role: 'user'
      },
      rules: {
        username: [
          { required: true, message: '请输入用户名', trigger: 'blur' },
          { min: 3, max: 20, message: '长度在 3 到 20 个字符', trigger: 'blur' }
        ],
        password: [
          { validator: validatePassword, trigger: 'blur' }
        ],
        confirmPassword: [
          { validator: validateConfirmPassword, trigger: 'blur' }
        ],
        role: [
          { required: true, message: '请选择角色', trigger: 'change' }
        ]
      },
      formInline: {
        keyword: ''
      },
      tableData: [],
      total: 0,
      currentPage: 1,
      pageSize: 10
    }
  },
  mounted() {
    this.checkLogin()
    this.loadUserList()
  },
  methods: {
    checkLogin() {
      const token = localStorage.getItem('adminToken')
      const role = localStorage.getItem('role')
      if (!token || role !== 'admin') {
        this.$message.error('请先登录')
        window.location.href = '/admin-login.html'
      }
    },
    async loadUserList() {
      this.loading = true
      try {
        const res = await getUserList({
          page: this.currentPage,
          pageSize: this.pageSize
        })
        if (res.code === 1) {
          this.tableData = res.data.list || res.data
          this.total = res.data.total || res.data.length
        }
      } catch (error) {
        this.$message.error('加载用户列表失败')
      } finally {
        this.loading = false
      }
    },
    async onSearch() {
      if (!this.formInline.keyword) {
        this.loadUserList()
        return
      }
      
      this.loading = true
      try {
        const res = await searchUser(this.formInline.keyword, {
          page: this.currentPage,
          pageSize: this.pageSize
        })
        if (res.code === 1) {
          this.tableData = res.data.list || res.data
          this.total = res.data.total || res.data.length
        }
      } catch (error) {
        this.$message.error('搜索失败')
      } finally {
        this.loading = false
      }
    },
    onReset() {
      this.formInline.keyword = ''
      this.currentPage = 1
      this.loadUserList()
    },
    onAddNewUser() {
      this.dialogTitle = '添加用户'
      this.isEdit = false
      this.form = {
        id: null,
        username: '',
        password: '',
        confirmPassword: '',
        role: 'user'
      }
      this.dialogFormVisible = true
      this.$nextTick(() => {
        this.$refs.userForm && this.$refs.userForm.clearValidate()
      })
    },
    handleEdit(row) {
      this.dialogTitle = '编辑用户'
      this.isEdit = true
      this.form = {
        id: row.id,
        username: row.username,
        role: row.role,
        password: '',
        confirmPassword: ''
      }
      this.dialogFormVisible = true
      this.$nextTick(() => {
        this.$refs.userForm && this.$refs.userForm.clearValidate()
      })
    },
    async handleResetPassword(row) {
      this.$confirm(`确定要将用户 ${row.username} 的密码重置为 123456 吗？`, '提示', {
        confirmButtonText: '确定',
        cancelButtonText: '取消',
        type: 'warning'
      }).then(async () => {
        try {
          const res = await resetPassword(row.id)
          if (res.code === 1) {
            this.$message.success('密码重置成功，新密码为：123456')
          }
        } catch (error) {
          this.$message.error('重置密码失败')
        }
      }).catch(() => {})
    },
    async handleDelete(row) {
      this.$confirm(`确定要删除用户 ${row.username} 吗？`, '提示', {
        confirmButtonText: '确定',
        cancelButtonText: '取消',
        type: 'warning'
      }).then(async () => {
        try {
          const res = await deleteUser(row.id)
          if (res.code === 1) {
            this.$message.success('删除成功')
            this.loadUserList()
          }
        } catch (error) {
          this.$message.error('删除失败')
        }
      }).catch(() => {})
    },
    submitForm() {
      this.$refs.userForm.validate(async (valid) => {
        if (valid) {
          try {
            if (this.isEdit) {
              // 编辑用户
              const res = await updateUser(this.form.id, {
                role: this.form.role
              })
              if (res.code === 1) {
                this.$message.success('更新成功')
                this.dialogFormVisible = false
                this.loadUserList()
              }
            } else {
              // 添加用户
              const res = await addUser({
                username: this.form.username,
                password: this.form.password,
                role: this.form.role
              })
              if (res.code === 1) {
                this.$message.success('添加成功')
                this.dialogFormVisible = false
                this.loadUserList()
              }
            }
          } catch (error) {
            this.$message.error(this.isEdit ? '更新失败' : '添加失败')
          }
        }
      })
    },
    handlePageChange(page) {
      this.currentPage = page
      if (this.formInline.keyword) {
        this.onSearch()
      } else {
        this.loadUserList()
      }
    },
    handleSizeChange(size) {
      this.pageSize = size
      this.currentPage = 1
      if (this.formInline.keyword) {
        this.onSearch()
      } else {
        this.loadUserList()
      }
    },
    logout() {
      this.$confirm('确定要退出登录吗？', '提示', {
        confirmButtonText: '确定',
        cancelButtonText: '取消',
        type: 'warning'
      }).then(() => {
        localStorage.removeItem('adminToken')
        localStorage.removeItem('adminUsername')
        localStorage.removeItem('role')
        this.$message.success('已退出登录')
        window.location.href = '/admin-login.html'
      }).catch(() => {})
    }
  }
}
</script>

<style scoped>
.el-header {
  display: flex;
  align-items: center;
  justify-content: space-between;
}
</style>
