<template>
    <div class="auth-container">
        <div class="background-blobs">
            <div class="blob blob-1"></div>
            <div class="blob blob-2"></div>
            <div class="blob blob-3"></div>
        </div>

        <div class="crypto-animations">
            <div class="crypto-symbol">₿</div>
            <div class="crypto-symbol">Ξ</div>
            <div class="crypto-symbol">₮</div>
            <div class="crypto-symbol">◎</div>
            <div class="crypto-symbol">Ł</div>
            <div class="crypto-symbol">Ð</div>
        </div>

        <div class="auth-wrapper">
            <div class="auth-card">
                <div class="header">
                    <div class="icon-wrapper">
                        <svg xmlns="http://www.w3.org/2000/svg" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
                            <circle cx="12" cy="12" r="10"></circle>
                            <path d="M9.09 9a3 3 0 0 1 5.83 1c0 2-3 3-3 3"></path>
                            <line x1="12" y1="17" x2="12.01" y2="17"></line>
                        </svg>
                    </div>
                    <h1>Mot de passe oublié</h1>
                    <p class="subtitle">Entrez votre email pour recevoir un lien de réinitialisation</p>
                </div>

                <!-- Formulaire de demande -->
                <form v-if="!emailSent" @submit.prevent="requestReset">
                    <div class="form-group">
                        <label for="email">Adresse email</label>
                        <div class="input-wrapper">
                            <svg class="input-icon" xmlns="http://www.w3.org/2000/svg" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
                                <path d="M4 4h16c1.1 0 2 .9 2 2v12c0 1.1-.9 2-2 2H4c-1.1 0-2-.9-2-2V6c0-1.1.9-2 2-2z"></path>
                                <polyline points="22,6 12,13 2,6"></polyline>
                            </svg>
                            <input 
                                type="email" 
                                id="email"
                                v-model="email" 
                                placeholder="vous@exemple.com" 
                                required
                            >
                        </div>
                    </div>

                    <button type="submit" class="btn-primary" :disabled="loading">
                        <span v-if="!loading">Envoyer le lien</span>
                        <span v-else class="loading-state">
                            <span class="spinner"></span>
                            Envoi en cours...
                        </span>
                    </button>
                    
                    <p v-if="error" class="error-message">{{ error }}</p>
                </form>

                <!-- Message de succès -->
                <div v-else class="success-state">
                    <div class="success-icon">
                        <svg xmlns="http://www.w3.org/2000/svg" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
                            <path d="M22 11.08V12a10 10 0 1 1-5.93-9.14"></path>
                            <polyline points="22 4 12 14.01 9 11.01"></polyline>
                        </svg>
                    </div>
                    <h2>Email envoyé !</h2>
                    <p>Si un compte existe avec l'adresse <strong>{{ email }}</strong>, vous recevrez un email avec les instructions pour réinitialiser votre mot de passe.</p>
                    <p class="hint">Pensez à vérifier vos spams si vous ne trouvez pas l'email.</p>
                    
                    <button @click="resetForm" class="btn-secondary">
                        Renvoyer un email
                    </button>
                </div>

                <p class="switch-text">
                    <router-link to="/login">← Retour à la connexion</router-link>
                </p>
            </div>
        </div>
    </div>
</template>

<script>
import apiFetch from '@/WrapperAppelApi';

export default {
    name: 'MotDePasseOublieView',
    data() {
        return {
            email: '',
            loading: false,
            error: '',
            emailSent: false
        }
    },
    methods: {
        async requestReset() {
            this.loading = true;
            this.error = '';

            try {
                const response = await apiFetch('https://localhost:32080/auth/forgot-password', {
                    method: 'POST',
                    headers: { 'Content-Type': 'application/json' },
                    body: JSON.stringify({ email: this.email })
                });

                const data = await response.json();
                
                if (response.ok && data.success) {
                    this.emailSent = true;
                } else {
                    this.error = data.message || 'Une erreur est survenue';
                }
            } catch (error) {
                console.error('Erreur:', error);
                this.error = 'Impossible de contacter le serveur';
            } finally {
                this.loading = false;
            }
        },
        resetForm() {
            this.emailSent = false;
            this.email = '';
            this.error = '';
        }
    }
}
</script>

<style scoped src="@/assets/auth.css"></style>

<style scoped>
.success-state {
    text-align: center;
    padding: 1rem 0;
}

.success-icon {
    width: 80px;
    height: 80px;
    margin: 0 auto 1.5rem;
    background: linear-gradient(135deg, rgba(34, 197, 94, 0.2), rgba(34, 197, 94, 0.1));
    border-radius: 50%;
    display: flex;
    align-items: center;
    justify-content: center;
}

.success-icon svg {
    width: 40px;
    height: 40px;
    color: #22c55e;
}

.success-state h2 {
    color: white;
    font-size: 1.5rem;
    margin-bottom: 1rem;
}

.success-state p {
    color: #94a3b8;
    margin-bottom: 0.5rem;
    line-height: 1.6;
}

.success-state p strong {
    color: #3b82f6;
}

.success-state .hint {
    font-size: 0.875rem;
    color: #64748b;
    margin-top: 1rem;
}

.btn-secondary {
    margin-top: 1.5rem;
    width: 100%;
    padding: 0.875rem;
    background: rgba(51, 65, 85, 0.5);
    border: 1px solid rgba(71, 85, 105, 0.5);
    border-radius: 12px;
    color: #94a3b8;
    font-size: 1rem;
    cursor: pointer;
    transition: all 0.2s ease;
}

.btn-secondary:hover {
    background: rgba(51, 65, 85, 0.8);
    color: white;
}
</style>