import React, { useEffect, useState } from "react";
import { createRoot } from "react-dom/client";
import TablaViajes from "./TablaViajes.jsx";

function Resultados({ formulario, inicial }) {
  const [viajes, setViajes] = useState(null);
  const [cargando, setCargando] = useState(false);

  useEffect(() => {
    let solicitud;
    async function buscar(evento) {
      evento.preventDefault();
      solicitud?.abort();
      const actual = new AbortController();
      solicitud = actual;
      const query = new URLSearchParams(new FormData(formulario));
      setCargando(true);
      try {
        const respuesta = await fetch(`/api/v1/viajes?${query}`, { signal: actual.signal });
        if (!respuesta.ok) throw new Error();
        const resultados = await respuesta.json();
        if (actual.signal.aborted) return;
        setViajes(resultados);
        inicial.hidden = true;
        history.replaceState(null, "", `/?${query}`);
      } catch {
        if (!actual.signal.aborted) formulario.submit();
      } finally {
        if (!actual.signal.aborted) setCargando(false);
      }
    }
    formulario.addEventListener("submit", buscar);
    return () => {
      solicitud?.abort();
      formulario.removeEventListener("submit", buscar);
    };
  }, [formulario, inicial]);

  return <>
    <p className="solo-lectores" role="status">{cargando ? "Buscando viajes" : ""}</p>
    {viajes && <TablaViajes viajes={viajes} tituloId="salidas-react" cargando={cargando} />}
  </>;
}

createRoot(document.querySelector("#resultados-react")).render(
  <Resultados formulario={document.querySelector("#filtros-cartelera")} inicial={document.querySelector("#resultados-iniciales")} />
);
