import { reactive } from 'vue';

const savedUser = JSON.parse(localStorage.getItem('user'));
export const store = reactive({
  isLoggedIn: savedUser ? savedUser.isLoggedIn : false,
  role: savedUser ? savedUser.role : null,
  token: savedUser ? savedUser.token : null,

  setInfo(role, token) {
    this.isLoggedIn = true;
    this.role = role;
    this.token = token;
    
    // CORRECTION : On enregistre un OBJET propre
    const dataToSave = { 
      role: this.role, 
      isLoggedIn: this.isLoggedIn, 
      token: token
    };
    localStorage.setItem('user', JSON.stringify(dataToSave));
  },

  // Fonction de déconnexion
  logout() {
    this.isLoggedIn = false;
    this.role = null;
    this.token = null;
    localStorage.removeItem('user');
  }
});