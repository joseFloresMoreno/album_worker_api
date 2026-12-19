import { createContext, use, useEffect, useState } from "react";
import { api, setToken } from "./api";

const AuthContext = createContext(null);

export function AuthProvider({ children }) {
  const [usuario, setUsuario] = useState(null);

  async function login(email, password) {
    const { data } = await api.post("/auth/login", { email, password });
    setToken(data.token);
    setUsuario({ email, roles: data.roles });
  }

  function logout() {
    setToken(null);
    setUsuario(null);
  }

  useEffect(() => {
    const salir = () => setUsuario(null);
    window.addEventListener("sesion-expirada", salir);
    return () => window.removeEventListener("sesion-expirada", salir);
  }, []);

  return <AuthContext value={{ usuario, login, logout }}>{children}</AuthContext>;
}

export const useAuth = () => use(AuthContext);
