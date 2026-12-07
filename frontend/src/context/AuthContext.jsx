import { createContext, useContext, useEffect, useState, useCallback } from 'react';
import { authService, studentService } from '../services/campusCartServices';

const AuthContext = createContext(null);

export function AuthProvider({ children }) {
  const [user, setUser] = useState(() => {
    try {
      const saved = localStorage.getItem('campuscart_user');
      return saved ? JSON.parse(saved) : null;
    } catch {
      return null;
    }
  });
  const [token, setToken] = useState(() => localStorage.getItem('campuscart_token'));
  const [loading, setLoading] = useState(Boolean(localStorage.getItem('campuscart_token')));

  const persistSession = useCallback((jwt, student) => {
    localStorage.setItem('campuscart_token', jwt);
    localStorage.setItem('campuscart_user', JSON.stringify(student));
    setToken(jwt);
    setUser(student);
  }, []);

  const logout = useCallback(() => {
    localStorage.removeItem('campuscart_token');
    localStorage.removeItem('campuscart_user');
    setToken(null);
    setUser(null);
  }, []);

  const refreshProfile = useCallback(async () => {
    if (!localStorage.getItem('campuscart_token')) {
      setLoading(false);
      return;
    }
    try {
      const profile = await studentService.getProfile();
      localStorage.setItem('campuscart_user', JSON.stringify(profile));
      setUser(profile);
    } catch {
      logout();
    } finally {
      setLoading(false);
    }
  }, [logout]);

  useEffect(() => {
    if (token) {
      refreshProfile();
    } else {
      setLoading(false);
    }
  }, [token, refreshProfile]);

  const login = async (credentials) => {
    const data = await authService.login(credentials);
    persistSession(data.token, data.student);
    return data.student;
  };

  const register = async (payload) => {
    const data = await authService.register(payload);
    persistSession(data.token, data.student);
    return data.student;
  };

  const updateUser = (updatedStudent) => {
    localStorage.setItem('campuscart_user', JSON.stringify(updatedStudent));
    setUser(updatedStudent);
  };

  return (
    <AuthContext.Provider
      value={{
        user,
        token,
        loading,
        isAuthenticated: Boolean(token && user),
        isAdmin: user?.role === 'ADMIN',
        login,
        register,
        logout,
        updateUser,
        refreshProfile,
      }}
    >
      {children}
    </AuthContext.Provider>
  );
}

export function useAuth() {
  const ctx = useContext(AuthContext);
  if (!ctx) {
    throw new Error('useAuth must be used within AuthProvider');
  }
  return ctx;
}
