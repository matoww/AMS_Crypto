<template>
  <header>
    <nav>
        <router-link to="/">Accueil</router-link>
        <router-link to="/login">Connexion</router-link>
      </nav>
  </header>
  <main>
      <router-view />
  </main>
</template>