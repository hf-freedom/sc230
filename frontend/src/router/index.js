import { createRouter, createWebHistory } from 'vue-router'
import SurveyList from '../views/SurveyList.vue'
import CreateSurvey from '../views/CreateSurvey.vue'
import TakeSurvey from '../views/TakeSurvey.vue'
import SurveyStatistics from '../views/SurveyStatistics.vue'

const routes = [
  {
    path: '/',
    name: 'SurveyList',
    component: SurveyList
  },
  {
    path: '/create',
    name: 'CreateSurvey',
    component: CreateSurvey
  },
  {
    path: '/take/:id',
    name: 'TakeSurvey',
    component: TakeSurvey
  },
  {
    path: '/statistics/:id',
    name: 'SurveyStatistics',
    component: SurveyStatistics
  }
]

const router = createRouter({
  history: createWebHistory(),
  routes
})

export default router
