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

    const userToSave = {
      isLoggedIn: true,
      role: role,
      token: token,
      username: userName,
      refreshToken: refreshToken
    };
    localStorage.setItem('user', JSON.stringify(userToSave));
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