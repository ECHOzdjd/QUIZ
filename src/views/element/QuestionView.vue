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
          <el-form-item label="题目">
            <el-input
              v-model="formInline.keyword"
              placeholder="请输入题目关键词"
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
            <el-button type="success" @click="onAddNewQuestion">添加题目</el-button>
          </el-form-item>
        </el-form>
        <!-- 显示的table -->
        <el-table :data="tableData" style="width: 100%" v-loading="loading">
          <el-table-column label="ID" width="60" prop="id"></el-table-column>
          <el-table-column label="题目" min-width="300">
            <template slot-scope="scope">
              <div class="question-text">{{ scope.row.question }}</div>
            </template>
          </el-table-column>
          <el-table-column label="选项" min-width="400">
            <template slot-scope="scope">
              <div v-for="(answer, index) in scope.row.answers" :key="index" class="answer-item">
                <el-tag :type="answer.correct ? 'success' : 'info'" size="mini">
                  {{ answer.text }}
                  <span v-if="answer.correct"> ✓</span>
                </el-tag>
              </div>
            </template>
          </el-table-column>
          <el-table-column label="操作" width="200">
            <template slot-scope="scope">
              <el-button
                size="mini"
                @click="handleEdit(scope.row)"
                >编辑</el-button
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

        <!-- 添加/编辑题目Dialog -->
        <el-dialog :title="dialogTitle" :visible.sync="dialogFormVisible" width="600px">
          <el-form :model="form" :rules="rules" ref="questionForm">
            <el-form-item label="题目" :label-width="formLabelWidth" prop="question">
              <el-input v-model="form.question" type="textarea" :rows="3" autocomplete="off"></el-input>
            </el-form-item>
            
            <el-divider>选项设置</el-divider>
            
            <el-form-item
              v-for="(answer, index) in form.answers"
              :key="index"
              :label="`选项 ${String.fromCharCode(65 + index)}`"
              :label-width="formLabelWidth"
              :prop="'answers.' + index + '.text'"
              :rules="{ required: true, message: '请输入选项内容', trigger: 'blur' }"
            >
              <el-row :gutter="10">
                <el-col :span="18">
                  <el-input v-model="answer.text" placeholder="请输入选项内容"></el-input>
                </el-col>
                <el-col :span="6">
                  <el-checkbox v-model="answer.correct" @change="handleCorrectChange(index)">正确答案</el-checkbox>
                </el-col>
              </el-row>
            </el-form-item>
            
            <el-form-item :label-width="formLabelWidth">
              <el-button size="small" @click="addAnswer" v-if="form.answers.length < 6">添加选项</el-button>
              <el-button size="small" type="danger" @click="removeAnswer" v-if="form.answers.length > 2">删除最后一项</el-button>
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
import { getQuestionList, searchQuestion, addQuestion, updateQuestion, deleteQuestion } from '@/api/admin'

export default {
  data() {
    return {
      loading: false,
      dialogFormVisible: false,
      dialogTitle: '添加题目',
      isEdit: false,
      formLabelWidth: '120px',
      form: {
        id: null,
        question: '',
        answers: [
          { text: '', correct: false },
          { text: '', correct: false },
          { text: '', correct: false },
          { text: '', correct: false }
        ]
      },
      rules: {
        question: [
          { required: true, message: '请输入题目', trigger: 'blur' },
          { min: 5, message: '题目长度不能少于5个字符', trigger: 'blur' }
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
    this.loadQuestionList()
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
    async loadQuestionList() {
      this.loading = true
      try {
        const res = await getQuestionList({
          page: this.currentPage,
          pageSize: this.pageSize
        })
        if (res.code === 1) {
          this.tableData = res.data.list || res.data
          this.total = res.data.total || res.data.length
        }
      } catch (error) {
        this.$message.error('加载题目列表失败')
      } finally {
        this.loading = false
      }
    },
    async onSearch() {
      if (!this.formInline.keyword) {
        this.loadQuestionList()
        return
      }
      
      this.loading = true
      try {
        const res = await searchQuestion(this.formInline.keyword, {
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
      this.loadQuestionList()
    },
    onAddNewQuestion() {
      this.dialogTitle = '添加题目'
      this.isEdit = false
      this.form = {
        id: null,
        question: '',
        answers: [
          { text: '', correct: false },
          { text: '', correct: false },
          { text: '', correct: false },
          { text: '', correct: false }
        ]
      }
      this.dialogFormVisible = true
      this.$nextTick(() => {
        this.$refs.questionForm && this.$refs.questionForm.clearValidate()
      })
    },
    handleEdit(row) {
      this.dialogTitle = '编辑题目'
      this.isEdit = true
      this.form = {
        id: row.id,
        question: row.question,
        answers: JSON.parse(JSON.stringify(row.answers))
      }
      this.dialogFormVisible = true
      this.$nextTick(() => {
        this.$refs.questionForm && this.$refs.questionForm.clearValidate()
      })
    },
    async handleDelete(row) {
      this.$confirm(`确定要删除这道题目吗？`, '提示', {
        confirmButtonText: '确定',
        cancelButtonText: '取消',
        type: 'warning'
      }).then(async () => {
        try {
          const res = await deleteQuestion(row.id)
          if (res.code === 1) {
            this.$message.success('删除成功')
            this.loadQuestionList()
          }
        } catch (error) {
          this.$message.error('删除失败')
        }
      }).catch(() => {})
    },
    submitForm() {
      this.$refs.questionForm.validate(async (valid) => {
        if (valid) {
          // 验证是否有正确答案
          const hasCorrect = this.form.answers.some(a => a.correct)
          if (!hasCorrect) {
            this.$message.warning('请至少设置一个正确答案')
            return
          }
          
          // 验证所有选项是否都有内容
          const hasEmpty = this.form.answers.some(a => !a.text.trim())
          if (hasEmpty) {
            this.$message.warning('请填写所有选项内容')
            return
          }
          
          try {
            if (this.isEdit) {
              const res = await updateQuestion(this.form.id, {
                question: this.form.question,
                answers: this.form.answers
              })
              if (res.code === 1) {
                this.$message.success('更新成功')
                this.dialogFormVisible = false
                this.loadQuestionList()
              }
            } else {
              const res = await addQuestion({
                question: this.form.question,
                answers: this.form.answers
              })
              if (res.code === 1) {
                this.$message.success('添加成功')
                this.dialogFormVisible = false
                this.loadQuestionList()
              }
            }
          } catch (error) {
            this.$message.error(this.isEdit ? '更新失败' : '添加失败')
          }
        }
      })
    },
    handleCorrectChange() {
      // 可选：单选模式，只允许一个正确答案
      // this.form.answers.forEach((answer, i) => {
      //   if (i !== index) answer.correct = false
      // })
    },
    addAnswer() {
      if (this.form.answers.length < 6) {
        this.form.answers.push({ text: '', correct: false })
      }
    },
    removeAnswer() {
      if (this.form.answers.length > 2) {
        this.form.answers.pop()
      }
    },
    handlePageChange(page) {
      this.currentPage = page
      if (this.formInline.keyword) {
        this.onSearch()
      } else {
        this.loadQuestionList()
      }
    },
    handleSizeChange(size) {
      this.pageSize = size
      this.currentPage = 1
      if (this.formInline.keyword) {
        this.onSearch()
      } else {
        this.loadQuestionList()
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

.question-text {
  line-height: 1.6;
  word-break: break-word;
}

.answer-item {
  margin: 3px 0;
}

.el-divider {
  margin: 10px 0;
}
</style>
