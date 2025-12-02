<template>
    <form @submit.prevent="inscription">
        <div class="form-group">
            <label for="username">Nom d'Utilisateur : </label>
            <input type="text" v-model="form.nomUtilisateur" placeholder="Nom d'Utilisateur" required>
        </div>

        <div class="form-group">
            <label for="email">Email : </label>
            <input type="email" v-model="form.email" placeholder="email" required>
        </div>

        <div class="form-group">
            <label for="password">Mot De Passe : </label>
            <input type="password" v-model="form.motDePasse" placeholder="Mot De Passe" required>
        </div>

        <button type="submit">S'inscrire</button>
        
        <p v-if="message" class="error">{{ message }}</p>
    </form>
</template>

<script>
export default {
    name: 'ConnexionView',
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
                const response = await fetch('https://serveur-api-crypto-service:8080/auth/register', {
                    method: 'POST',
                    headers: {
                        'Content-Type': 'application/json'
                    },
                    // On transforme l'objet Javascript en texte JSON
                    body: JSON.stringify(this.form)
                });

                if (response.ok) {
                    this.message = "Inscription réussie !";
                    // Optionnel : Rediriger vers la page de login après succès
                    // this.$router.push('/login');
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