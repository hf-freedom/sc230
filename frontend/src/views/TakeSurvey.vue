<template>
  <div class="take-survey">
    <el-card v-if="!started">
      <template #header>
        <span>{{ survey ? survey.title : '加载中...' }}</span>
      </template>
      <p v-if="survey">{{ survey.description }}</p>
      <el-divider></el-divider>
      <h4>请填写您的信息</h4>
      <el-form :model="userInfo" label-width="80px" style="max-width: 400px;">
        <el-form-item label="用户ID">
          <el-input v-model="userInfo.userId" placeholder="请输入用户ID"></el-input>
        </el-form-item>
        <el-form-item label="城市">
          <el-input v-model="userInfo.city" placeholder="请输入城市"></el-input>
        </el-form-item>
        <el-form-item label="年龄">
          <el-input-number v-model="userInfo.age" :min="1"></el-input-number>
        </el-form-item>
        <el-form-item label="性别">
          <el-radio-group v-model="userInfo.gender">
            <el-radio label="男">男</el-radio>
            <el-radio label="女">女</el-radio>
          </el-radio-group>
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="startSurvey">开始答题</el-button>
          <el-button @click="$router.push('/')">返回</el-button>
        </el-form-item>
      </el-form>
    </el-card>

    <el-card v-else-if="started && !submitted">
      <template #header>
        <span>答题中 - 剩余时间: {{ formatTime(remainingTime) }}</span>
      </template>
      <el-form :model="answers" label-width="0">
        <div v-for="(question, index) in questions" :key="index" style="margin-bottom: 30px;">
          <p><strong>{{ index + 1 }}. {{ question }}</strong></p>
          <el-radio-group v-model="answers[index]">
            <el-radio label="A">非常满意</el-radio>
            <el-radio label="B">满意</el-radio>
            <el-radio label="C">一般</el-radio>
            <el-radio label="D">不满意</el-radio>
            <el-radio label="E">非常不满意</el-radio>
          </el-radio-group>
        </div>
        <el-form-item>
          <el-button type="primary" @click="submitSurvey" :loading="submitting">提交答卷</el-button>
        </el-form-item>
      </el-form>
    </el-card>

    <el-card v-else-if="submitted">
      <template #header>
        <span>提交结果</span>
      </template>
      <el-alert :title="resultMessage" :type="resultType" :description="resultDescription" show-icon style="margin-bottom: 20px;"></el-alert>
      
      <el-descriptions title="答题详情" border :column="2">
        <el-descriptions-item label="用户ID">{{ lastSubmission.userId }}</el-descriptions-item>
        <el-descriptions-item label="答题用时">{{ lastSubmission.durationSeconds }}秒</el-descriptions-item>
        <el-descriptions-item label="提交状态" :span="2">
          <el-tag :type="resultType">{{ getStatusText(lastSubmission.status) }}</el-tag>
        </el-descriptions-item>
        <el-descriptions-item label="备注" v-if="lastSubmission.invalidReason" :span="2">
          <span style="color: #E6A23C;">{{ lastSubmission.invalidReason }}</span>
        </el-descriptions-item>
      </el-descriptions>

      <el-divider></el-divider>
      <h4 style="margin-bottom: 15px;">答题答案</h4>
      <el-table :data="answerList" border style="width: 100%;">
        <el-table-column label="题号" prop="index" width="80"></el-table-column>
        <el-table-column label="题目" prop="question"></el-table-column>
        <el-table-column label="答案" prop="answer" width="120"></el-table-column>
      </el-table>

      <el-divider></el-divider>
      <el-button type="primary" @click="$router.push('/')">返回列表</el-button>
      <el-button type="info" @click="$router.push('/statistics/' + surveyId)">查看统计</el-button>
    </el-card>
  </div>
</template>

<script>
import axios from 'axios'

export default {
  name: 'TakeSurvey',
  data() {
    return {
      surveyId: this.$route.params.id,
      survey: null,
      started: false,
      submitted: false,
      submitting: false,
      submissionId: null,
      questions: [],
      answers: [],
      userInfo: {
        userId: 'user_' + Math.random().toString(36).substr(2, 9),
        city: '北京',
        age: 25,
        gender: '男'
      },
      remainingTime: 0,
      timer: null,
      resultMessage: '',
      resultType: 'success',
      resultDescription: '',
      lastSubmission: {},
      answerList: []
    }
  },
  computed: {
    answerLabels() {
      return {
        'A': '非常满意',
        'B': '满意',
        'C': '一般',
        'D': '不满意',
        'E': '非常不满意'
      }
    }
  },
  mounted() {
    this.loadSurvey()
  },
  beforeUnmount() {
    if (this.timer) {
      clearInterval(this.timer)
    }
  },
  methods: {
    loadSurvey() {
      axios.get(`/api/surveys/${this.surveyId}`).then(response => {
        this.survey = response.data
      })
    },
    startSurvey() {
      if (!this.userInfo.userId || !this.userInfo.city || !this.userInfo.age || !this.userInfo.gender) {
        this.$message.error('请填写完整信息')
        return
      }
      axios.post('/api/surveys/start', {
        surveyId: this.surveyId,
        ...this.userInfo
      }).then(response => {
        this.submissionId = response.data.submissionId
        this.questions = response.data.questions
        this.answers = new Array(this.questions.length).fill('')
        this.remainingTime = response.data.timeLimit
        this.started = true
        this.timer = setInterval(() => {
          this.remainingTime--
          if (this.remainingTime <= 0) {
            clearInterval(this.timer)
            this.$message.error('答题超时')
          }
        }, 1000)
      }).catch(error => {
        this.$message.error(error.response.data.message || '开始答题失败')
      })
    },
    submitSurvey() {
      if (this.answers.some(a => !a)) {
        this.$message.error('请回答所有问题')
        return
      }
      this.submitting = true
      if (this.timer) {
        clearInterval(this.timer)
      }
      axios.post('/api/surveys/submit', {
        submissionId: this.submissionId,
        answers: this.answers
      }).then(response => {
        this.submitted = true
        this.submitting = false
        this.lastSubmission = response.data
        
        this.answerList = this.questions.map((q, i) => ({
          index: i + 1,
          question: q,
          answer: this.answerLabels[this.answers[i]] || this.answers[i]
        }))
        
        if (response.data.status === 'INVALID') {
          this.resultType = 'warning'
          this.resultMessage = '答卷已标记为疑似无效'
          this.resultDescription = '检测原因: ' + response.data.invalidReason
        } else {
          this.resultType = 'success'
          this.resultMessage = '答卷提交成功'
          this.resultDescription = '感谢您的参与！答卷已被标记为有效。'
        }
      }).catch(error => {
        this.submitting = false
        this.$message.error(error.response.data.message || '提交失败')
      })
    },
    formatTime(seconds) {
      const mins = Math.floor(seconds / 60)
      const secs = seconds % 60
      return `${mins.toString().padStart(2, '0')}:${secs.toString().padStart(2, '0')}`
    },
    getStatusText(status) {
      const texts = { SUBMITTED: '有效', INVALID: '疑似无效', LOCKED: '答题中' }
      return texts[status] || status
    }
  }
}
</script>

<style scoped>
.take-survey {
  max-width: 800px;
  margin: 0 auto;
}
</style>
