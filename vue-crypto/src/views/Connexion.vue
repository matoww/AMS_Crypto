<template>
    <div class="auth-container">
        <!-- Arrière-plan animé -->
        <div class="background-blobs">
            <div class="blob blob-1"></div>
            <div class="blob blob-2"></div>
            <div class="blob blob-3"></div>
        </div>

        <!-- Animations de cryptos -->
        <div class="crypto-animations">
            <div class="crypto-symbol">₿</div>
            <div class="crypto-symbol">Ξ</div>
            <div class="crypto-symbol">₮</div>
            <div class="crypto-symbol">◎</div>
            <div class="crypto-symbol">Ł</div>
            <div class="crypto-symbol">Ð</div>
        </div>

        <!-- Contenu principal -->
        <div class="auth-wrapper">
            <!-- Carte de connexion -->
            <div class="auth-card">
                <!-- Header -->
                <div class="header">
                    <div class="icon-wrapper">
                        <svg xmlns="http://www.w3.org/2000/svg" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
                            <rect x="3" y="6" width="18" height="12" rx="2"></rect>
                            <path d="M3 10h18"></path>
                        </svg>
                    </div>
                    <h1>CryptoVault</h1>
                    <p class="subtitle">Votre plateforme de trading sécurisée</p>
                </div>

                <!-- Formulaire -->
                <form @submit.prevent="connexion">
                    <!-- Email -->
                    <div class="form-group">
                        <label for="email">Email</label>
                        <div class="input-wrapper">
                            <svg class="input-icon" xmlns="http://www.w3.org/2000/svg" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
                                <path d="M4 4h16c1.1 0 2 .9 2 2v12c0 1.1-.9 2-2 2H4c-1.1 0-2-.9-2-2V6c0-1.1.9-2 2-2z"></path>
                                <polyline points="22,6 12,13 2,6"></polyline>
                            </svg>
                            <input 
                                type="email" 
                                id="email"
                                v-model="form.email" 
                                placeholder="vous@exemple.com" 
                                required
                            >
                        </div>
                    </div>

                    <!-- Mot de passe -->
                    <div class="form-group">
                        <label for="password">Mot de passe</label>
                        <div class="input-wrapper">
                            <svg class="input-icon" xmlns="http://www.w3.org/2000/svg" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
                                <rect x="5" y="11" width="14" height="10" rx="2" ry="2"></rect>
                                <path d="M7 11V7a5 5 0 0 1 10 0v4"></path>
                            </svg>
                            <input 
                                :type="showPassword ? 'text' : 'password'"
                                id="password"
                                v-model="form.motDePasse" 
                                placeholder="••••••••" 
                                required
                            >
                            <button type="button" @click="showPassword = !showPassword" class="toggle-password">
                                <svg v-if="!showPassword" xmlns="http://www.w3.org/2000/svg" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
                                    <path d="M1 12s4-8 11-8 11 8 11 8-4 8-11 8-11-8-11-8z"></path>
                                    <circle cx="12" cy="12" r="3"></circle>
                                </svg>
                                <svg v-else xmlns="http://www.w3.org/2000/svg" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
                                    <path d="M17.94 17.94A10.07 10.07 0 0 1 12 20c-7 0-11-8-11-8a18.45 18.45 0 0 1 5.06-5.94M9.9 4.24A9.12 9.12 0 0 1 12 4c7 0 11 8 11 8a18.5 18.5 0 0 1-2.16 3.19m-6.72-1.07a3 3 0 1 1-4.24-4.24"></path>
                                    <line x1="1" y1="1" x2="23" y2="23"></line>
                                </svg>
                            </button>
                        </div>
                    </div>

                    <!-- Remember & Forgot -->
                    <div class="options">
                        <label class="remember-me">
                            <input type="checkbox" v-model="rememberMe">
                            <span>Se souvenir de moi</span>
                        </label>
                        <a href="#" class="forgot-link">Mot de passe oublié?</a>
                    </div>

                    <!-- Bouton de connexion -->
                    <button type="submit" class="btn-primary" :disabled="loading">
                        <span v-if="!loading">Se connecter</span>
                        <span v-else class="loading-state">
                            <span class="spinner"></span>
                            Connexion en cours...
                        </span>
                    </button>
                    
                    <p v-if="message" class="error-message">{{ message }}</p>
                </form>

                <!-- Inscription -->
                <p class="switch-text">
                    Pas encore de compte?
                    <router-link to="/register">S'inscrire</router-link>
                </p>
            </div>
        </div>
    </div>
</template>

<script>
import {store} from "@/store.js"
export default {
    name: 'ConnexionView',
    data() {
        return {
            form: {
                email: '',
                motDePasse: ''
            },
            message: '',
            loading: false,
            showPassword: false,
            rememberMe: false
        }
    },
    methods: {
        async connexion() {
            console.log("Envoi du formulaire...", this.form);
            this.loading = true;
            this.message = '';

            try {
                const response = await fetch('https://localhost:32080/auth/login', {
                    method: 'POST',
                    headers: {
                        'Content-Type': 'application/json'
                    },
                    body: JSON.stringify(this.form)
                });

                if (response.ok) {
                    this.message = "Connexion réussie !";
                    const infoConnexion= await response.json()
                    store.setInfo(infoConnexion.role, infoConnexion.token, infoConnexion.userName)
                    setTimeout(() => {
                        this.$router.push('/');
                    }, 500);
                } else {
                    this.message = "Mauvais mot de passe/email";
                }

            } catch (error) {
                console.error("Erreur réseau :", error);
                this.message = "Impossible de contacter le serveur.";
            } finally {
                this.loading = false;
            }
        }
    }
}
</script>

<style scoped src="@/assets/auth.css"/>