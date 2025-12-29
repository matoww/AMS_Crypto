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
            <!-- Carte d'inscription -->
            <div class="auth-card">
                <!-- Header -->
                <div class="header">
                    <div class="icon-wrapper">
                        <svg xmlns="http://www.w3.org/2000/svg" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
                            <path d="M20 21v-2a4 4 0 0 0-4-4H8a4 4 0 0 0-4 4v2"></path>
                            <circle cx="12" cy="7" r="4"></circle>
                        </svg>
                    </div>
                    <h1>Créer un compte</h1>
                    <p class="subtitle">Rejoignez CryptoVault dès maintenant</p>
                </div>

                <!-- Formulaire -->
                <form @submit.prevent="inscription">
                    <!-- Nom d'utilisateur -->
                    <div class="form-group">
                        <label for="username">Nom d'utilisateur</label>
                        <div class="input-wrapper">
                            <svg class="input-icon" xmlns="http://www.w3.org/2000/svg" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
                                <path d="M20 21v-2a4 4 0 0 0-4-4H8a4 4 0 0 0-4 4v2"></path>
                                <circle cx="12" cy="7" r="4"></circle>
                            </svg>
                            <input 
                                type="text" 
                                id="username"
                                v-model="form.nomUtilisateur" 
                                placeholder="johndoe" 
                                required
                            >
                        </div>
                    </div>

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

                    <!-- Bouton d'inscription -->
                    <button type="submit" class="btn-primary" :disabled="loading">
                        <span v-if="!loading">S'inscrire</span>
                        <span v-else class="loading-state">
                            <span class="spinner"></span>
                            Création en cours...
                        </span>
                    </button>
                    
                    <p v-if="message" :class="messageClass">{{ message }}</p>
                </form>
                <!-- Connexion -->
                <p class="switch-text">
                    Déjà un compte?
                    <router-link to="/login">Se connecter</router-link>
                </p>
            </div>
        </div>
    </div>
</template>

<script>
export default {
    name: 'RegisterView',
    data() {
        return {
            form: {
                nomUtilisateur: '',
                email: '',
                motDePasse: ''
            },
            message: '',
            loading: false,
            showPassword: false,
            acceptTerms: false
        }
    },
    computed: {
        messageClass() {
            return this.message.includes('réussie') ? 'success-message' : 'error-message';
        }
    },
    methods: {
        async inscription() {
            console.log("Envoi du formulaire...", this.form);
            this.loading = true;
            this.message = '';

            try {
                const response = await fetch('https://localhost:32080/auth/register', {
                    method: 'POST',
                    headers: {
                        'Content-Type': 'application/json'
                    },
                    body: JSON.stringify(this.form)
                });

                if (response.ok) {
                    this.message = "Inscription réussie ! Redirection...";
                    setTimeout(() => {
                        this.$router.push('/login');
                    }, 1500);
                } else {
                    this.message = "Erreur lors de l'inscription.";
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

<style scoped src="@/assets/auth.css"></style>