import { StrictMode, useState } from "react";
import { createRoot } from "react-dom/client";
import { AuthProvider, useAuth } from "./AuthContext";
import { useLibros } from "./useLibros";
import { api } from "./api";

function Login() {
  const { login } = useAuth();
  const [error, setError] = useState("");
  async function enviar(e) {
    e.preventDefault();
    const f = new FormData(e.currentTarget);
    try { await login(f.get("email"), f.get("password")); }
    catch { setError("Credenciales inválidas"); }
  }
  return (
    <form onSubmit={enviar}>
      <input name="email" placeholder="email" />
      <input name="password" type="password" placeholder="contraseña" />
      <button>Entrar</button>
      {error && <p role="alert">{error}</p>}
    </form>
  );
}

function Libros() {
  const { usuario, logout } = useAuth();
  const { libros, cargando, error, eliminar } = useLibros();
  const [aviso, setAviso] = useState("");
  const esAdmin = usuario.roles.includes("ADMIN");
  async function probarBorradoDirecto() {
    try { await api.delete("/libros/1"); setAviso("borrado"); }
    catch (e) { setAviso(`servidor respondió ${e.response?.status}`); }
  }
  if (cargando) return <p>Cargando…</p>;
  if (error) return <p role="alert">Error {error}</p>;
  return (
    <section>
      <p id="quien">{usuario.email} ({usuario.roles.join(", ")})</p>
      <ul>
        {libros.map((l) => (
          <li key={l.id}>
            {l.titulo}
            {esAdmin && <button onClick={() => eliminar(l.id)}>Eliminar {l.id}</button>}
          </li>
        ))}
      </ul>
      <button onClick={probarBorradoDirecto}>Probar borrado directo</button>
      <p id="aviso">{aviso}</p>
      <button onClick={logout}>Salir</button>
    </section>
  );
}

function App() {
  const { usuario } = useAuth();
  return usuario ? <Libros /> : <Login />;
}

createRoot(document.getElementById("root")).render(
  <StrictMode><AuthProvider><App /></AuthProvider></StrictMode>
);
