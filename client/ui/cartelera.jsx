import React, { useEffect, useState } from "react";
import { createRoot } from "react-dom/client";

function fecha(valor) {
  const [dia, hora] = valor.split("T");
  return `${dia.split("-").reverse().join("/")} · ${hora.slice(0, 5)}`;
}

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
    <p className="solo-lectores" role="status">{cargando ? "Buscando viajes" : viajes && `${viajes.length} viajes`}</p>
    {viajes && <section className="seccion resultados-react" aria-labelledby="salidas-react" aria-busy={cargando}>
      <div className="titulo-seccion"><h2 id="salidas-react">Salidas registradas</h2><p>{viajes.length} {viajes.length === 1 ? "viaje" : "viajes"}</p></div>
      {viajes.length === 0 ? <p className="vacio">No encontramos viajes con estos filtros.</p> :
        <div className="tabla" tabIndex="0" role="region" aria-labelledby="salidas-react">
          <table>
            <caption className="solo-lectores">Viajes y horarios</caption>
            <thead><tr>{["Recorrido","Salida","Llegada","Servicio","Estado"].map((titulo) => <th key={titulo} scope="col">{titulo}</th>)}</tr></thead>
            <tbody>{viajes.map((viaje) => <tr key={viaje.id} className="fila-resultado">
              <th scope="row">{viaje.origen} → {viaje.destino}</th>
              <td><time dateTime={viaje.salida}>{fecha(viaje.salida)}</time></td>
              <td><time dateTime={viaje.llegada}>{fecha(viaje.llegada)}</time></td>
              <td>{viaje.servicio}</td><td><span className={`estado ${viaje.estado.toLowerCase()}`}>{viaje.etiqueta}</span></td>
            </tr>)}</tbody>
          </table>
        </div>}
    </section>}
  </>;
}

createRoot(document.querySelector("#resultados-react")).render(
  <Resultados formulario={document.querySelector("#filtros-cartelera")} inicial={document.querySelector("#resultados-iniciales")} />
);
