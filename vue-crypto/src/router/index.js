import { createRouter, createWebHistory } from 'vue-router'

// 1. On importe les pages (les "Vues")
// Attention : Assure-toi que ces fichiers existent bien dans le dossier 'views' !
import HomeView from '../App.vue'
import AuthView from '../views/Connexion.vue'

const router = createRouter({
  history: createWebHistory(import.meta.env.BASE_URL),
  
  routes: [
    {
      path: '/', 
      name: 'home',
      component: HomeView 
    },
    {
      path: '/login',
      name: 'login',
      component: AuthView 
    }
  ]
})

export default router