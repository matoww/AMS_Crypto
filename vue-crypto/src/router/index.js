import { createRouter, createWebHistory } from 'vue-router'

// 1. On importe les pages (les "Vues")
import RegisterView from '../views/Register.vue'
import ConnexionView from '@/views/Connexion.vue'
import AccueilView from '@/views/Accueil.vue'

const router = createRouter({
  history: createWebHistory(import.meta.env.BASE_URL),
  
  routes: [
    {
      path: '/',
      redirect: '/accueil'
    },
    {
      path: '/accueil',
      name: 'accueil',
      component: AccueilView
    },  
    {
      path: '/register',
      name: 'register',
      component: RegisterView 
    },
    {
      path: '/login',
      name: 'login',
      component: ConnexionView
    }
  ]
})

export default router