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
                <!-- Loading state -->
                <div v-if="validating" class="loading-container">
                    <div class="spinner-large"></div>
                    <p>Vérification du lien...</p>
                </div>

                <!-- Token invalide -->
                <div v-else-if="!tokenValid && !resetSuccess" class="error-state">
                    <div class="error-icon">
                        <svg xmlns="http://www.w3.org/2000/svg" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
                            <circle cx="12" cy="12" r="10"></circle>
                            <line x1="15" y1="9" x2="9" y2="15"></line>
                            <line x1="9" y1="9" x2="15" y2="15"></line>
                        </svg>
                    </div>
                    <h1>Lien invalide</h1>
                    <p>Ce lien de réinitialisation est invalide ou a expiré.</p>
                    <router-link to="/mot-de-passe-oublie" class="btn-primary">
                        Demander un nouveau lien
                    </router-link>
                </div>

                <!-- Formulaire de reset -->
                <template v-else-if="tokenValid && !resetSuccess">
                    <div class="header">
                        <div class="icon-wrapper">
                            <svg xmlns="http://www.w3.org/2000/svg" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
                                <rect x="5" y="11" width="14" height="10" rx="2" ry="2"></rect>
                                <path d="M7 11V7a5 5 0 0 1 10 0v4"></path>
                            </svg>
                        </div>
                        <h1>Nouveau mot de passe</h1>
                        <p class="subtitle">Choisissez un nouveau mot de passe sécurisé</p>
                    </div>

                    <form @submit.prevent="resetPassword">
                        <div class="form-group">
                            <label for="password">Nouveau mot de passe</label>
                            <div class="input-wrapper">
                                <svg class="input-icon" xmlns="http://www.w3.org/2000/svg" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
                                    <rect x="5" y="11" width="14" height="10" rx="2" ry="2"></rect>
                                    <path d="M7 11V7a5 5 0 0 1 10 0v4"></path>
                                </svg>
                                <input 
                                    :type="showPassword ? 'text' : 'password'"
                                    id="password"
                                    v-model="password" 
                                    placeholder="••••••••" 
                                    required
                                    minlength="6"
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
                            <div class="password-strength">
                                <div class="strength-bar">
                                    <div class="strength-fill" :style="{ width: passwordStrength + '%', background: strengthColor }"></div>
                                </div>
                                <span class="strength-text" :style="{ color: strengthColor }">{{ strengthText }}</span>
                            </div>
                        </div>

                        <div class="form-group">
                            <label for="confirmPassword">Confirmer le mot de passe</label>
                            <div class="input-wrapper">
                                <svg class="input-icon" xmlns="http://www.w3.org/2000/svg" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
                                    <rect x="5" y="11" width="14" height="10" rx="2" ry="2"></rect>
                                    <path d="M7 11V7a5 5 0 0 1 10 0v4"></path>
                                </svg>
                                <input 
                                    :type="showConfirmPassword ? 'text' : 'password'"
                                    id="confirmPassword"
                                    v-model="confirmPassword" 
                                    placeholder="••••••••" 
                                    required
                                >
                                <button type="button" @click="showConfirmPassword = !showConfirmPassword" class="toggle-password">
                                    <svg v-if="!showConfirmPassword" xmlns="http://www.w3.org/2000/svg" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
                                        <path d="M1 12s4-8 11-8 11 8 11 8-4 8-11 8-11-8-11-8z"></path>
                                        <circle cx="12" cy="12" r="3"></circle>
                                    </svg>
                                    <svg v-else xmlns="http://www.w3.org/2000/svg" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
                                        <path d="M17.94 17.94A10.07 10.07 0 0 1 12 20c-7 0-11-8-11-8a18.45 18.45 0 0 1 5.06-5.94M9.9 4.24A9.12 9.12 0 0 1 12 4c7 0 11 8 11 8a18.5 18.5 0 0 1-2.16 3.19m-6.72-1.07a3 3 0 1 1-4.24-4.24"></path>
                                        <line x1="1" y1="1" x2="23" y2="23"></line>
                                    </svg>
                                </button>
                            </div>
                            <p v-if="confirmPassword && password !== confirmPassword" class="field-error">
                                Les mots de passe ne correspondent pas
                            </p>
                        </div>

                        <button type="submit" class="btn-primary" :disabled="loading || !canSubmit">
                            <span v-if="!loading">Réinitialiser le mot de passe</span>
                            <span v-else class="loading-state">
                                <span class="spinner"></span>
                                Réinitialisation...
                            </span>
                        </button>
                        
                        <p v-if="error" class="error-message">{{ error }}</p>
                    </form>
                </template>

                <!-- Succès -->
                <div v-else-if="resetSuccess" class="success-state">
                    <div class="success-icon">
                        <svg xmlns="http://www.w3.org/2000/svg" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
                            <path d="M22 11.08V12a10 10 0 1 1-5.93-9.14"></path>
                            <polyline points="22 4 12 14.01 9 11.01"></polyline>
                        </svg>
                    </div>
                    <h1>Mot de passe réinitialisé !</h1>
                    <p>Votre mot de passe a été modifié avec succès. Vous pouvez maintenant vous connecter.</p>
                    <router-link to="/login" class="btn-primary">
                        Se connecter
                    </router-link>
                </div>

                <p class="switch-text" v-if="!resetSuccess">
                    <router-link to="/login">← Retour à la connexion</router-link>
                </p>
            </div>
        </div>
    </div>
</template>

<script>
export default {
    name: 'ResetPasswordView',
    data() {
        return {
            token: '',
            password: '',
            confirmPassword: '',
            validating: true,
            tokenValid: false,
            resetSuccess: false,
            loading: false,
            error: '',
            showPassword: false,
            showConfirmPassword: false
        }
    },
    computed: {
        canSubmit() {
            return this.password.length >= 6 && this.password === this.confirmPassword;
        },
        passwordStrength() {
            if (!this.password) return 0;
            let strength = 0;
            if (this.password.length >= 6) strength += 25;
            if (this.password.length >= 10) strength += 25;
            if (/[A-Z]/.test(this.password)) strength += 25;
            if (/[0-9]/.test(this.password)) strength += 15;
            if (/[^A-Za-z0-9]/.test(this.password)) strength += 10;
            return Math.min(100, strength);
        },
        strengthColor() {
            if (this.passwordStrength < 30) return '#ef4444';
            if (this.passwordStrength < 60) return '#f59e0b';
            if (this.passwordStrength < 80) return '#3b82f6';
            return '#22c55e';
        },
        strengthText() {
            if (!this.password) return '';
            if (this.passwordStrength < 30) return 'Faible';
            if (this.passwordStrength < 60) return 'Moyen';
            if (this.passwordStrength < 80) return 'Bon';
            return 'Excellent';
        }
    },
    async mounted() {
        this.token = this.$route.query.token;
        
        if (!this.token) {
            this.validating = false;
            this.tokenValid = false;
            return;
        }
        
        await this.validateToken();
    },
    methods: {
        async validateToken() {
            try {
                const response = await fetch('https://localhost:32080/auth/validate-reset-token?token=' + this.token);
                const data = await response.json();
                this.tokenValid = data.valid;
            } catch (error) {
                console.error('Erreur validation:', error);
                this.tokenValid = false;
            } finally {
                this.validating = false;
            }
        },
        async resetPassword() {
            if (!this.canSubmit) return;
            
            this.loading = true;
            this.error = '';

            try {
                const response = await fetch('https://localhost:32080/auth/reset-password', {
                    method: 'POST',
                    headers: { 'Content-Type': 'application/json' },
                    body: JSON.stringify({
                        token: this.token,
                        newPassword: this.password
                    })
                });

                const data = await response.json();
                
                if (response.ok && data.success) {
                    this.resetSuccess = true;
                } else {
                    this.error = data.message || 'Une erreur est survenue';
                }
            } catch (error) {
                console.error('Erreur:', error);
                this.error = 'Impossible de contacter le serveur';
            } finally {
                this.loading = false;
            }
        }
    }
}
</script>

<style scoped src="@/assets/auth.css"></style>

<style scoped>
.loading-container {
    text-align: center;
    padding: 3rem 0;
}

.spinner-large {
    width: 48px;
    height: 48px;
    border: 3px solid rgba(59, 130, 246, 0.2);
    border-top-color: #3b82f6;
    border-radius: 50%;
    animation: spin 1s linear infinite;
    margin: 0 auto 1.5rem;
}

@keyframes spin {
    to { transform: rotate(360deg); }
}

.loading-container p {
    color: #94a3b8;
}

.error-state, .success-state {
    text-align: center;
    padding: 2rem 0;
}

.error-icon, .success-icon {
    width: 80px;
    height: 80px;
    margin: 0 auto 1.5rem;
    border-radius: 50%;
    display: flex;
    align-items: center;
    justify-content: center;
}

.error-icon {
    background: linear-gradient(135deg, rgba(239, 68, 68, 0.2), rgba(239, 68, 68, 0.1));
}

.error-icon svg {
    width: 40px;
    height: 40px;
    color: #ef4444;
}

.success-icon {
    background: linear-gradient(135deg, rgba(34, 197, 94, 0.2), rgba(34, 197, 94, 0.1));
}

.success-icon svg {
    width: 40px;
    height: 40px;
    color: #22c55e;
}

.error-state h1, .success-state h1 {
    color: white;
    font-size: 1.5rem;
    margin-bottom: 1rem;
}

.error-state p, .success-state p {
    color: #94a3b8;
    margin-bottom: 1.5rem;
    line-height: 1.6;
}

.password-strength {
    display: flex;
    align-items: center;
    gap: 0.75rem;
    margin-top: 0.5rem;
}

.strength-bar {
    flex: 1;
    height: 4px;
    background: rgba(71, 85, 105, 0.5);
    border-radius: 2px;
    overflow: hidden;
}

.strength-fill {
    height: 100%;
    border-radius: 2px;
    transition: all 0.3s ease;
}

.strength-text {
    font-size: 0.75rem;
    font-weight: 500;
    min-width: 60px;
}

.field-error {
    color: #ef4444;
    font-size: 0.8125rem;
    margin-top: 0.5rem;
}
</style>