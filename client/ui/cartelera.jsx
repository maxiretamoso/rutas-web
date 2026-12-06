import React, { useEffect, useState } from "react";
import { createRoot } from "react-dom/client";
import TablaViajes from "./TablaViajes.jsx";
import { activarBusqueda, direccionConFiltros, limitarEspera } from "../static/busqueda.js";

function Resultados({ formulario, inicial }) {
  const [viajes, setViajes] = useState(null);
  const [cargando, setCargando] = useState(false);
  const [error, setError] = useState(false);

  useEffect(() => activarBusqueda(formulario, async (query, signal) => {
    setCargando(true);
    setError(false);
    try {
      const respuesta = await fetch(direccionConFiltros("/api/v1/viajes", query), { signal: limitarEspera(signal) });
      if (!respuesta.ok) throw new Error();
      const resultados = await respuesta.json();
      if (signal.aborted) return;
      setViajes(resultados);
      inicial.hidden = true;
      history.replaceState(null, "", direccionConFiltros("/", query));
    } catch {
      if (!signal.aborted) setError(true);
    } finally {
      if (!signal.aborted) setCargando(false);
    }
  }), [formulario, inicial]);

  return <div className="busqueda-cartelera" aria-busy={cargando}>
    <p className="solo-lectores" role="status">{cargando ? "Buscando viajes" : ""}</p>
    {error && <p className="aviso error aviso-filtro" role="alert">No pudimos actualizar los resultados. Volvé a cambiar un filtro o recargá la cartelera.</p>}
    {cargando && !viajes && <div className="carga-cartelera" aria-hidden="true"><span /><span /><span /></div>}
    {viajes && <TablaViajes viajes={viajes} tituloId="salidas-react" cargando={cargando} />}
  </div>;
}

createRoot(document.querySelector("#resultados-react")).render(
  <Resultados formulario={document.querySelector("#filtros-cartelera")} inicial={document.querySelector("#resultados-iniciales")} />
);
