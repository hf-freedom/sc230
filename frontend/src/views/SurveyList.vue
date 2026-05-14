<template>
  <div class="survey-list">
    <div style="margin-bottom: 20px;">
      <el-button type="primary" @click="$router.push('/create')">创建问卷</el-button>
    </div>
    
    <el-card v-if="surveys.length > 0" style="margin-bottom: 20px;">
      <template #header>
        <span style="font-weight: bold; font-size: 16px;">📊 问卷概览</span>
      </template>
      <el-row :gutter="20">
        <el-col :span="8" v-for="survey in surveys" :key="survey.id">
          <el-card shadow="hover" style="height: 100%;">
            <h4 style="margin-bottom: 10px;">{{ survey.title }}</h4>
            <p style="color: #909399; margin-bottom: 15px; font-size: 13px;">{{ survey.description }}</p>
            <el-tag :type="getStatusType(survey.status)" style="margin-bottom: 15px;">
              {{ getStatusText(survey.status) }}
            </el-tag>
            <div style="margin-bottom: 15px;">
              <el-button type="success" size="small" @click="$router.push('/take/' + survey.id)"
                         v-if="survey.status === 'PUBLISHED'">
                答题
              </el-button>
              <el-button type="info" size="small" @click="$router.push('/statistics/' + survey.id)">
                查看统计
              </el-button>
            </div>
          </el-card>
        </el-col>
      </el-row>
    </el-card>

    <el-empty v-else description="暂无问卷，点击上方按钮创建问卷" style="margin: 50px 0;"></el-empty>

    <el-table :data="surveys" border style="width: 100%">
      <el-table-column prop="title" label="问卷标题" width="250"></el-table-column>
      <el-table-column prop="description" label="描述" width="250"></el-table-column>
      <el-table-column prop="status" label="状态" width="120">
        <template #default="scope">
          <el-tag :type="getStatusType(scope.row.status)">
            {{ getStatusText(scope.row.status) }}
          </el-tag>
        </template>
      </el-table-column>
      <el-table-column prop="createdAt" label="创建时间" width="200"></el-table-column>
      <el-table-column label="操作">
        <template #default="scope">
          <el-button size="small" @click="publishSurvey(scope.row.id)" 
                     v-if="scope.row.status === 'DRAFT'">
            发布
          </el-button>
          <el-button size="small" type="success" @click="$router.push('/take/' + scope.row.id)"
                     v-if="scope.row.status === 'PUBLISHED'">
            答题
          </el-button>
          <el-button size="small" type="info" @click="$router.push('/statistics/' + scope.row.id)">
            统计
          </el-button>
        </template>
      </el-table-column>
    </el-table>
  </div>
</template>

<script>
import axios from 'axios'

export default {
  name: 'SurveyList',
  data() {
    return {
      surveys: []
    }
  },
  computed: {
    publishedSurveys() {
      return this.surveys.filter(s => s.status === 'PUBLISHED')
    }
  },
  mounted() {
    this.loadSurveys()
  },
  methods: {
    loadSurveys() {
      axios.get('/api/surveys').then(response => {
        this.surveys = response.data
      })
    },
    publishSurvey(id) {
      axios.post(`/api/surveys/${id}/publish`).then(() => {
        this.$message.success('问卷发布成功')
        this.loadSurveys()
      })
    },
    getStatusType(status) {
      const types = { DRAFT: 'info', PUBLISHED: 'success', CLOSED: 'danger' }
      return types[status] || 'info'
    },
    getStatusText(status) {
      const texts = { DRAFT: '草稿', PUBLISHED: '已发布', CLOSED: '已关闭' }
      return texts[status] || status
    }
  }
}
</script>

<style scoped>
.survey-list {
  max-width: 1200px;
  margin: 0 auto;
}
</style>
