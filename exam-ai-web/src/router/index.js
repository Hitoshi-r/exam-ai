import { createRouter, createWebHistory } from 'vue-router'

import Login from '../views/Login.vue'
import Home from '../views/Home.vue'
import QuestionList from '../views/QuestionList.vue'
import QuestionImport from '../views/QuestionImport.vue'
import Practice from '../views/Practice.vue'
import WrongList from '../views/WrongList.vue'
import AiChat from '../views/AiChat.vue'
import StudyReport from '../views/StudyReport.vue'
import OcrImport from '../views/OcrImport.vue'
import CorrectionList from '../views/CorrectionList.vue'
import MobileApp from '../views/MobileApp.vue'

const routes = [
    { path: '/', redirect: '/home' },
    { path: '/login', component: Login, meta: { public: true } },
    { path: '/home', component: Home },
    { path: '/questions', component: QuestionList },
    { path: '/question-import', component: QuestionImport },
    { path: '/practice', component: Practice },
    { path: '/wrong', component: WrongList },
    { path: '/ai-chat', component: AiChat },
    { path: '/report', component: StudyReport },
    { path: '/ocr-import', component: OcrImport },
    { path: '/corrections', component: CorrectionList },
    { path: '/mobile', component: MobileApp }
]

const router = createRouter({
    history: createWebHistory(),
    routes
})

router.beforeEach(to => {
    const token = localStorage.getItem('token')
    if (!to.meta.public && !token) {
        return '/login'
    }
    if (to.path === '/login' && token) {
        return '/home'
    }
    return true
})

export default router
