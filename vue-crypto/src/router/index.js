import { createRouter, createWebHistory } from 'vue-router'

// 1. On importe les pages (les "Vues")
import RegisterView from '../views/Register.vue'
import ConnexionView from '@/views/Connexion.vue'
import AccueilView from '@/views/Accueil.vue'
import CryptoDetails from '@/views/DetailCrypto.vue'
import PredictionView from '@/views/Previsions.vue'
import PortefeuilleView from '@/views/Portefeuille.vue'
import ComparaisonView from '@/views/Comparaison.vue'
import TableauBordView from '@/views/TableauBord.vue'
import MotDePasseOublie from '@/views/MotDePasseOublie.vue'
import ResetPassword from '@/views/ResetPassword.vue'

const router = createRouter({
  history: createWebHistory(import.meta.env.BASE_URL),
  
  routes: [
    {
      path: '/',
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
    },
    {
      path: '/details',
      name: 'details',
      component: CryptoDetails
    },
    {
      path: '/prevision',
      name: 'prevision',
      component: PredictionView
    },
    {
      path: '/portefeuille',
      name: 'portefeuille',
      component: PortefeuilleView
    },
    {
      path: '/comparaison',
      name: 'Comparaison',
      component: ComparaisonView
    },
    {
      path: '/tableau-bord',
      name: 'TableauBord',
      component: TableauBordView
    },
    {
      path: '/mot-de-passe-oublie',
      name: 'MotDePasseOublie',
      component: MotDePasseOublie
    },
    {
      path: '/reset-password',
      name: 'ResetPassword',
      component: ResetPassword
    }
  ]
})

export default router