import { reactive } from 'vue';

const savedUser = JSON.parse(localStorage.getItem('user'));
export const store = reactive({
  isLoggedIn: savedUser ? savedUser.isLoggedIn : false,
  role: savedUser ? savedUser.role : null,
  token: savedUser ? savedUser.token : null,
  username: savedUser ? savedUser.username : null,
  refreshToken: savedUser ? savedUser.refreshToken : null,

  setInfo(role, token, refreshToken, userName) {
        this.isLoggedIn = true;
        this.token = token;
        this.refreshToken = refreshToken;
        this.userName = userName;
        this.role = role;

        localStorage.setItem('isLoggedIn', true)
        localStorage.setItem('token', token);
        localStorage.setItem('refreshToken', refreshToken);
        localStorage.setItem('userName', userName);
        localStorage.setItem('role', role);
    },

  // Fonction de déconnexion
  logout() {
    this.isLoggedIn = false;
    this.role = null;
    this.token = null;
    this.username = null;
    this.refreshToken = null;
    localStorage.removeItem('user');
  }
});