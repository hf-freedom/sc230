<template>
  <div class="create-survey">
    <el-card>
      <template #header>
        <span>创建问卷</span>
      </template>
      <el-form :model="surveyForm" label-width="100px">
        <el-form-item label="问卷标题">
          <el-input v-model="surveyForm.title" placeholder="请输入问卷标题"></el-input>
        </el-form-item>
        <el-form-item label="问卷描述">
          <el-input v-model="surveyForm.description" type="textarea" :rows="3" placeholder="请输入问卷描述"></el-input>
        </el-form-item>
        <el-form-item label="答题时限(秒)">
          <el-input-number v-model="surveyForm.timeLimitSeconds" :min="60" :max="3600"></el-input-number>
        </el-form-item>
        <el-form-item label="题目列表">
          <div v-for="(question, index) in surveyForm.questions" :key="index" style="margin-bottom: 10px;">
            <el-input v-model="surveyForm.questions[index]" placeholder="请输入题目" style="width: 400px; margin-right: 10px;"></el-input>
            <el-button type="danger" size="small" @click="surveyForm.questions.splice(index, 1)">删除</el-button>
          </div>
          <el-button type="primary" size="small" @click="surveyForm.questions.push('')">添加题目</el-button>
          <el-button type="info" size="small" @click="addDefaultQuestions" style="margin-left: 10px;">添加默认题目</el-button>
        </el-form-item>
        <el-form-item label="配额设置">
          <el-table :data="surveyForm.quotas" border style="width: 800px; margin-bottom: 10px;">
            <el-table-column prop="city" label="城市" width="120">
              <template #default="scope">
                <el-input v-model="scope.row.city" size="small"></el-input>
              </template>
            </el-table-column>
            <el-table-column prop="ageMin" label="最小年龄" width="100">
              <template #default="scope">
                <el-input-number v-model="scope.row.ageMin" size="small" :min="0"></el-input-number>
              </template>
            </el-table-column>
            <el-table-column prop="ageMax" label="最大年龄" width="100">
              <template #default="scope">
                <el-input-number v-model="scope.row.ageMax" size="small" :min="0"></el-input-number>
              </template>
            </el-table-column>
            <el-table-column prop="gender" label="性别" width="100">
              <template #default="scope">
                <el-select v-model="scope.row.gender" size="small" placeholder="选择性别">
                  <el-option label="男" value="男"></el-option>
                  <el-option label="女" value="女"></el-option>
                </el-select>
              </template>
            </el-table-column>
            <el-table-column prop="total" label="样本数量" width="120">
              <template #default="scope">
                <el-input-number v-model="scope.row.total" size="small" :min="1"></el-input-number>
              </template>
            </el-table-column>
            <el-table-column label="操作">
              <template #default="scope">
                <el-button size="small" type="danger" @click="surveyForm.quotas.splice(scope.$index, 1)">删除</el-button>
              </template>
            </el-table-column>
          </el-table>
          <el-button type="primary" size="small" @click="addQuota">添加配额</el-button>
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="createSurvey">创建问卷</el-button>
          <el-button @click="$router.push('/')">取消</el-button>
        </el-form-item>
      </el-form>
    </el-card>
  </div>
</template>

<script>
import axios from 'axios'

export default {
  name: 'CreateSurvey',
  data() {
    return {
      surveyForm: {
        title: '',
        description: '',
        timeLimitSeconds: 600,
        questions: [],
        quotas: []
      }
    }
  },
  methods: {
    addQuota() {
      this.surveyForm.quotas.push({
        city: '北京',
        ageMin: 18,
        ageMax: 60,
        gender: '男',
        total: 10
      })
    },
    addDefaultQuestions() {
      const defaultQuestions = [
        '您对我们的产品整体满意度如何？',
        '您对客服服务的满意度如何？',
        '您对产品功能的满意度如何？',
        '您对产品易用性的满意度如何？',
        '您对产品性价比的满意度如何？'
      ]
      this.surveyForm.questions = [...this.surveyForm.questions, ...defaultQuestions]
    },
    createSurvey() {
      if (!this.surveyForm.title) {
        this.$message.error('请输入问卷标题')
        return
      }
      if (this.surveyForm.questions.length === 0) {
        this.$message.error('请至少添加一个题目')
        return
      }
      if (this.surveyForm.quotas.length === 0) {
        this.$message.error('请至少添加一个配额')
        return
      }
      axios.post('/api/surveys', this.surveyForm).then(() => {
        this.$message.success('问卷创建成功')
        this.$router.push('/')
      })
    }
  }
}
</script>

<style scoped>
.create-survey {
  max-width: 1000px;
  margin: 0 auto;
}
</style>
