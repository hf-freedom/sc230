<template>
  <div class="survey-statistics">
    <el-card v-if="loading">
      <el-skeleton :rows="10" animated />
    </el-card>
    
    <el-card v-else-if="statistics">
      <template #header>
        <span>{{ statistics.survey.title }} - 统计数据</span>
        <el-button type="primary" size="small" style="float: right;" @click="refreshData" :loading="refreshing">刷新</el-button>
        <el-button size="small" style="float: right; margin-right: 10px;" @click="$router.push('/')">返回列表</el-button>
      </template>
      <el-row :gutter="20" style="margin-bottom: 30px;">
        <el-col :span="6">
          <el-statistic title="有效答卷" :value="statistics.validCount || 0" value-style="color: #67C23A;">
            <template #suffix>份</template>
          </el-statistic>
        </el-col>
        <el-col :span="6">
          <el-statistic title="无效答卷" :value="statistics.invalidCount || 0" value-style="color: #E6A23C;">
            <template #suffix>份</template>
          </el-statistic>
        </el-col>
        <el-col :span="6">
          <el-statistic title="锁定中" :value="statistics.lockedCount || 0" value-style="color: #409EFF;">
            <template #suffix>份</template>
          </el-statistic>
        </el-col>
        <el-col :span="6">
          <el-statistic title="平均答题时间" :value="Math.round(statistics.avgDuration || 0)" value-style="color: #909399;">
            <template #suffix>秒</template>
          </el-statistic>
        </el-col>
      </el-row>
      <el-divider></el-divider>
      <h3>配额完成情况</h3>
      <el-table :data="statistics.quotaStats || []" border style="width: 100%; margin-top: 20px;">
        <el-table-column label="城市" prop="quota.city" width="100">
          <template #default="scope">
            {{ scope.row.quota.city }}
          </template>
        </el-table-column>
        <el-table-column label="年龄范围" width="120">
          <template #default="scope">
            {{ scope.row.quota.ageMin }} - {{ scope.row.quota.ageMax }}岁
          </template>
        </el-table-column>
        <el-table-column label="性别" prop="quota.gender" width="80">
          <template #default="scope">
            {{ scope.row.quota.gender }}
          </template>
        </el-table-column>
        <el-table-column label="目标数量" width="100">
          <template #default="scope">
            {{ scope.row.quota.total }}
          </template>
        </el-table-column>
        <el-table-column label="已完成" width="100">
          <template #default="scope">
            <span style="color: #67C23A; font-weight: bold;">{{ scope.row.quota.completed }}</span>
          </template>
        </el-table-column>
        <el-table-column label="锁定中" width="100">
          <template #default="scope">
            <el-tag v-if="scope.row.quota.locked > 0" type="info" size="small">{{ scope.row.quota.locked }}</el-tag>
            <span v-else>0</span>
          </template>
        </el-table-column>
        <el-table-column label="可用配额" width="100">
          <template #default="scope">
            <el-tag :type="(scope.row.quota.total - scope.row.quota.completed - scope.row.quota.locked) > 0 ? 'success' : 'danger'" size="small">
              {{ scope.row.quota.total - scope.row.quota.completed - scope.row.quota.locked }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column label="完成率" width="150">
          <template #default="scope">
            <el-progress :percentage="Math.round((scope.row.quota.completed / scope.row.quota.total) * 100)" :format="() => `${((scope.row.quota.completed / scope.row.quota.total) * 100).toFixed(1)}%`"></el-progress>
          </template>
        </el-table-column>
        <el-table-column label="状态" width="100">
          <template #default="scope">
            <el-tag :type="(scope.row.quota.total - scope.row.quota.completed - scope.row.quota.locked) > 0 ? 'success' : 'danger'">
              {{ (scope.row.quota.total - scope.row.quota.completed - scope.row.quota.locked) > 0 ? '进行中' : '已满' }}
            </el-tag>
          </template>
        </el-table-column>
      </el-table>
      <el-empty v-if="!statistics.quotaStats || statistics.quotaStats.length === 0" description="暂无配额数据" style="padding: 30px 0;"></el-empty>
      <el-divider></el-divider>
      <h3>锁定中的配额记录</h3>
      <el-table :data="lockedSubmissions" border style="width: 100%; margin-top: 20px;" v-if="lockedSubmissions.length > 0">
        <el-table-column label="用户ID" prop="userId" width="150"></el-table-column>
        <el-table-column label="配额信息" width="250">
          <template #default="scope">
            {{ getQuotaInfo(scope.row.quotaId) }}
          </template>
        </el-table-column>
        <el-table-column label="开始时间" prop="startTime" width="200"></el-table-column>
        <el-table-column label="状态" width="120">
          <template #default="scope">
            <el-tag type="info">锁定中</el-tag>
          </template>
        </el-table-column>
        <el-table-column label="超时状态" width="150">
          <template #default="scope">
            <el-tag :type="isTimeout(scope.row) ? 'danger' : 'warning'" size="small">
              {{ isTimeout(scope.row) ? '已超时' : `${getRemainingTime(scope.row)}秒后超时` }}
            </el-tag>
          </template>
        </el-table-column>
      </el-table>
      <el-empty v-else description="暂无锁定的配额记录"></el-empty>
      <el-divider></el-divider>
      <h3>答卷结果列表</h3>
      <el-table :data="submissions" border style="width: 100%; margin-top: 20px;" row-key="id">
        <el-table-column type="expand">
          <template #default="scope">
            <div style="padding: 10px;">
              <h5 style="margin-bottom: 10px;">答题详情</h5>
              <el-table :data="getAnswerList(scope.row)" border size="small">
                <el-table-column label="题号" prop="index" width="80"></el-table-column>
                <el-table-column label="答案" prop="answer"></el-table-column>
              </el-table>
            </div>
          </template>
        </el-table-column>
        <el-table-column label="用户ID" prop="userId" width="150"></el-table-column>
        <el-table-column label="提交时间" prop="submitTime" width="180">
          <template #default="scope">
            {{ scope.row.submitTime || '-' }}
          </template>
        </el-table-column>
        <el-table-column label="答题用时" prop="durationSeconds" width="120">
          <template #default="scope">
            <span v-if="scope.row.durationSeconds">
              {{ scope.row.durationSeconds }}秒
              <el-tag v-if="scope.row.durationSeconds < 30" type="warning" size="small" style="margin-left: 5px;">
                过短
              </el-tag>
            </span>
            <span v-else>-</span>
          </template>
        </el-table-column>
        <el-table-column label="答案一致性" width="120">
          <template #default="scope">
            <el-tag v-if="checkAnswerConsistency(scope.row)" type="warning" size="small">
              高度一致
            </el-tag>
            <span v-else>正常</span>
          </template>
        </el-table-column>
        <el-table-column label="有效性" width="100">
          <template #default="scope">
            <el-tag :type="getStatusType(scope.row.status)" size="small">
              {{ getStatusText(scope.row.status) }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column label="无效原因">
          <template #default="scope">
            <span v-if="scope.row.invalidReason" style="color: #E6A23C;">{{ scope.row.invalidReason }}</span>
            <span v-else style="color: #909399;">-</span>
          </template>
        </el-table-column>
      </el-table>
      <el-divider></el-divider>
      <h3>配额释放记录</h3>
      <el-alert title="系统每30秒自动检查并释放超时锁定的配额" type="info" show-icon style="margin-bottom: 20px;"></el-alert>
      <el-table :data="releaseLogs" border style="width: 100%; margin-top: 20px;" v-if="releaseLogs.length > 0">
        <el-table-column label="时间" prop="time" width="200"></el-table-column>
        <el-table-column label="用户ID" prop="userId" width="150"></el-table-column>
        <el-table-column label="配额信息" prop="quotaInfo" width="250"></el-table-column>
        <el-table-column label="结果" prop="result" width="100">
          <template #default="scope">
            <el-tag type="success" size="small">已释放</el-tag>
          </template>
        </el-table-column>
      </el-table>
      <el-empty v-else description="暂无配额释放记录"></el-empty>
    </el-card>
  </div>
</template>

<script>
import axios from 'axios'

export default {
  name: 'SurveyStatistics',
  data() {
    return {
      surveyId: this.$route.params.id,
      statistics: null,
      submissions: [],
      quotas: [],
      lockedSubmissions: [],
      releaseLogs: [],
      refreshTimer: null,
      loading: true,
      refreshing: false
    }
  },
  mounted() {
    this.loadAllData()
    this.startAutoRefresh()
  },
  beforeUnmount() {
    if (this.refreshTimer) {
      clearInterval(this.refreshTimer)
    }
  },
  computed: {
    timeLimit() {
      if (this.statistics && this.statistics.survey) {
        return this.statistics.survey.timeLimitSeconds || 600
      }
      return 600
    }
  },
  methods: {
    startAutoRefresh() {
      this.refreshTimer = setInterval(() => {
        this.refreshData()
      }, 10000)
    },
    async loadAllData() {
      this.loading = true
      try {
        await Promise.all([
          this.loadStatistics(),
          this.loadSubmissions(),
          this.loadQuotas(),
          this.loadReleaseLogs()
        ])
      } catch (e) {
        console.error('加载数据失败', e)
      } finally {
        this.loading = false
      }
    },
    async refreshData() {
      this.refreshing = true
      try {
        await Promise.all([
          this.loadStatistics(),
          this.loadSubmissions(),
          this.loadQuotas(),
          this.loadReleaseLogs()
        ])
      } catch (e) {
        console.error('刷新数据失败', e)
      } finally {
        this.refreshing = false
      }
    },
    loadStatistics() {
      return axios.get(`/api/surveys/${this.surveyId}/statistics`).then(response => {
        this.statistics = response.data
      }).catch(e => {
        console.error('加载统计失败', e)
        this.statistics = {
          validCount: 0,
          invalidCount: 0,
          lockedCount: 0,
          avgDuration: 0,
          quotaStats: []
        }
      })
    },
    loadSubmissions() {
      return axios.get(`/api/surveys/${this.surveyId}/submissions`).then(response => {
        this.submissions = response.data
        this.lockedSubmissions = this.submissions.filter(s => s.status === 'LOCKED')
      }).catch(e => {
        console.error('加载答卷失败', e)
        this.submissions = []
      })
    },
    loadQuotas() {
      return axios.get(`/api/surveys/${this.surveyId}/quotas`).then(response => {
        this.quotas = response.data
      }).catch(e => {
        console.error('加载配额失败', e)
        this.quotas = []
      })
    },
    loadReleaseLogs() {
      return axios.get(`/api/surveys/${this.surveyId}/release-logs`).then(response => {
        this.releaseLogs = response.data
      }).catch(e => {
        console.error('加载释放日志失败', e)
        this.releaseLogs = []
      })
    },
    getStatusText(status) {
      const texts = { SUBMITTED: '有效', INVALID: '疑似无效', LOCKED: '答题中' }
      return texts[status] || status
    },
    getStatusType(status) {
      const types = { SUBMITTED: 'success', INVALID: 'warning', LOCKED: 'info' }
      return types[status] || 'info'
    },
    checkAnswerConsistency(submission) {
      if (!submission.answers || submission.answers.length <= 3) return false
      const distinctAnswers = [...new Set(submission.answers)]
      return distinctAnswers.length === 1
    },
    getAnswerList(submission) {
      if (!submission.answers) return []
      const labels = {
        'A': '非常满意',
        'B': '满意',
        'C': '一般',
        'D': '不满意',
        'E': '非常不满意'
      }
      return submission.answers.map((a, i) => ({
        index: i + 1,
        answer: labels[a] || a
      }))
    },
    getQuotaInfo(quotaId) {
      const quota = this.quotas.find(q => q.id === quotaId)
      if (quota) {
        return `${quota.city} | ${quota.ageMin}-${quota.ageMax}岁 | ${quota.gender}`
      }
      return '未知配额'
    },
    isTimeout(submission) {
      if (!submission.startTime) return false
      const start = new Date(submission.startTime).getTime()
      const now = Date.now()
      const elapsed = (now - start) / 1000
      return elapsed > this.timeLimit
    },
    getRemainingTime(submission) {
      if (!submission.startTime) return 0
      const start = new Date(submission.startTime).getTime()
      const now = Date.now()
      const elapsed = (now - start) / 1000
      const remaining = Math.max(0, this.timeLimit - elapsed)
      return Math.round(remaining)
    }
  }
}
</script>

<style scoped>
.survey-statistics {
  max-width: 1200px;
  margin: 0 auto;
}
</style>
