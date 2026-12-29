import { createContext, useContext, useState } from 'react';
import { api } from './api.js';

const AuthContext = createContext(null);

function loadUser() {
  try {
    return JSON.parse(sessionStorage.getItem('authUser'));
  } catch {
    return null;
  }
}

export function AuthProvider({ children }) {
  const [user, setUser] = useState(loadUser);

  async function login(email, password) {
    const token = btoa(`${email.trim()}:${password}`);
    const me = await api('/auth/me', { token });
    sessionStorage.setItem('authToken', token);
    sessionStorage.setItem('authUser', JSON.stringify(me));
    setUser(me);
    return me;
  }

  function logout() {
    sessionStorage.removeItem('authToken');
    sessionStorage.removeItem('authUser');
    setUser(null);
  }

  return <AuthContext.Provider value={{ user, login, logout }}>{children}</AuthContext.Provider>;
}

export function useAuth() {
  return useContext(AuthContext);
}
