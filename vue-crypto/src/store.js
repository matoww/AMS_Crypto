import { reactive } from 'vue';

const savedUser = JSON.parse(localStorage.getItem('user'));
export const store = reactive({
  isLoggedIn: savedUser ? savedUser.isLoggedIn : false,
  role: savedUser ? savedUser.role : null,
  token: savedUser ? savedUser.token : null,
  username: savedUser ? savedUser.username : null,

  setInfo(role, token,username) {
    this.isLoggedIn = true;
    this.role = role;
    this.token = token;
    this.username = username;
    
    // CORRECTION : On enregistre un OBJET propre
    const dataToSave = { 
      role: this.role, 
      isLoggedIn: this.isLoggedIn, 
      token: token,
      username: username
    };
    localStorage.setItem('user', JSON.stringify(dataToSave));
  },

  // Fonction de déconnexion
  logout() {
    this.isLoggedIn = false;
    this.role = null;
    this.token = null;
    this.username = null;
    localStorage.removeItem('user');
  }
});