<template>
    <div class="d-flex flex-column align-items-center bg-dark p-4 login-bar">
        <form @submit.prevent="inscription" class="d-flex flex-column justify-content-center">
            <div class="d-flex flex-column mb-3">
                <label for="username">Nom d'Utilisateur : </label>
                <input type="text" v-model="form.nomUtilisateur" class="form-control" placeholder="Nom d'Utilisateur" required>
            </div>

            <div class="d-flex flex-column mb-3">
                <label for="email">Email : </label>
                <input type="email" v-model="form.email" class="form-control" placeholder="email" required>
            </div>

            <div class="d-flex flex-column mb-3">
                <label for="password">Mot De Passe : </label>
                <input type="password" v-model="form.motDePasse" class="form-control" placeholder="Mot De Passe" required>
            </div>

            <button type="submit" class="btn register-btn">S'inscrire</button>
            
            <p v-if="message" class="error">{{ message }}</p>
        </form>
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
            message: ''
        }
    },
    methods: {
        async inscription() {
            console.log("Envoi du formulaire...", this.form);

            try {
                const response = await fetch('https://localhost:32080/auth/register', {
                    method: 'POST',
                    headers: {
                        'Content-Type': 'application/json'
                    },
                    // On transforme l'objet Javascript en texte JSON
                    body: JSON.stringify(this.form)
                });

                if (response.ok) {
                    this.message = "Inscription réussie !";
                    this.$router.push('/login');
                } else {
                    this.message = "Erreur lors de l'inscription.";
                }

            } catch (error) {
                console.error("Erreur réseau :", error);
                this.message = "Impossible de contacter le serveur.";
            }
        }
    }
}
</script>