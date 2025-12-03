import { createRouter, createWebHistory } from 'vue-router'

// 1. On importe les pages (les "Vues")
// Attention : Assure-toi que ces fichiers existent bien dans le dossier 'views' !
import HomeView from '../App.vue'
import RegisterView from '../views/Register.vue'
import ConnexionView from '@/views/Connexion.vue'

const router = createRouter({
  history: createWebHistory(import.meta.env.BASE_URL),
  
  routes: [
    {
      path: '/', 
      name: 'home',
      component: HomeView 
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