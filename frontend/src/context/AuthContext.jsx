import React, { createContext, useContext, useState, useEffect, useCallback } from 'react';
import { tokenStorage } from '../utils/tokenStorage';
import { authApi } from '../api/authApi';

const AuthContext = createContext(null);

export function AuthProvider({ children }) {
  const [token, setToken] = useState(() => tokenStorage.getToken());
  const [user, setUser] = useState(() => tokenStorage.getUser());
  const [loading, setLoading] = useState(true);

  // Initialize and verify session on initial mount
  const checkAuth = useCallback(async () => {
    const storedToken = tokenStorage.getToken();
    if (!storedToken) {
      setUser(null);
      setToken(null);
      setLoading(false);
      return;
    }

    try {
      const response = await authApi.getCurrentUser();
      if (response && response.success && response.data) {
        setUser(response.data);
        tokenStorage.setUser(response.data);
      } else {
        tokenStorage.clearAuth();
        setUser(null);
        setToken(null);
      }
    } catch (err) {
      console.warn('Session verification failed, clearing auth:', err);
      tokenStorage.clearAuth();
      setUser(null);
      setToken(null);
    } finally {
      setLoading(false);
    }
  }, []);

  useEffect(() => {
    checkAuth();
  }, [checkAuth]);

  const login = async (email, password) => {
    const response = await authApi.login({ email, password });
    if (response && response.success && response.data) {
      const { token: jwtToken, user: userData } = response.data;
      tokenStorage.setToken(jwtToken);
      tokenStorage.setUser(userData);
      setToken(jwtToken);
      setUser(userData);
      return userData;
    }
    throw new Error(response.message || 'Login failed');
  };

  const register = async (name, email, password) => {
    const response = await authApi.register({ name, email, password });
    if (response && response.success && response.data) {
      const { token: jwtToken, user: userData } = response.data;
      tokenStorage.setToken(jwtToken);
      tokenStorage.setUser(userData);
      setToken(jwtToken);
      setUser(userData);
      return userData;
    }
    throw new Error(response.message || 'Registration failed');
  };

  const logout = () => {
    tokenStorage.clearAuth();
    setToken(null);
    setUser(null);
  };

  const value = {
    user,
    token,
    loading,
    isAuthenticated: !!token && !!user,
    isAdmin: user?.role === 'ROLE_ADMIN',
    login,
    register,
    logout,
    checkAuth,
  };

  return <AuthContext.Provider value={value}>{children}</AuthContext.Provider>;
}

export function useAuth() {
  const context = useContext(AuthContext);
  if (!context) {
    throw new Error('useAuth must be used within an AuthProvider');
  }
  return context;
}
