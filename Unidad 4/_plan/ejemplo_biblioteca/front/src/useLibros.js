import { useEffect, useState } from "react";
import axios from "axios";
import { api } from "./api";

export function useLibros() {
  const [libros, setLibros] = useState([]);
  const [cargando, setCargando] = useState(true);
  const [error, setError] = useState(null);

  useEffect(() => {
    const ctrl = new AbortController();
    api.get("/libros", { signal: ctrl.signal })
      .then((res) => setLibros(res.data))
      .catch((e) => { if (!axios.isCancel(e)) setError(e.response?.status ?? "red"); })
      .finally(() => setCargando(false));
    return () => ctrl.abort();
  }, []);

  async function eliminar(id) {
    await api.delete(`/libros/${id}`);
    setLibros((actual) => actual.filter((l) => l.id !== id));
  }

  return { libros, cargando, error, eliminar };
}
