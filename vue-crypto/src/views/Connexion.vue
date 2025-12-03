<template>
    <form @submit.prevent="inscription">
        <div class="form-group">
            <label for="email">Email : </label>
            <input type="email" v-model="form.email" placeholder="email" required>
        </div>

        <div class="form-group">
            <label for="password">Mot De Passe : </label>
            <input type="password" v-model="form.motDePasse" placeholder="Mot De Passe" required>
        </div>

        <button type="submit">Se Connecter</button>
        
        <p v-if="message" class="error">{{ message }}</p>
    </form>
</template>

<script>
export default {
    name: 'ConnexionView',
    data() {
        return {
            form: {
                email: '',
                motDePasse: ''
            },
            message: ''
        }
    },
    methods: {
        async connexion() {
            console.log("Envoi du formulaire...", this.form);

            try {
                const response = await fetch('https://serveur-api-crypto-service:8080/auth/login', {
                    method: 'POST',
                    headers: {
                        'Content-Type': 'application/json'
                    },
                    // On transforme l'objet Javascript en texte JSON
                    body: JSON.stringify(this.form)
                });

                if (response.ok) {
                    this.message = "Connexion réussie !";
                    this.$router.push('/');
                } else {
                    this.message = "Mauvais mot de passe/email";
                }

            } catch (error) {
                console.error("Erreur réseau :", error);
                this.message = "Impossible de contacter le serveur.";
            }
        }
    }
}
</script>