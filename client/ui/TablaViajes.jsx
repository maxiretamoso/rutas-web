import React from "react";

function fecha(valor) {
  const [dia, hora] = valor.split("T");
  return `${dia.split("-").reverse().join("/")} · ${hora.slice(0, 5)}`;
}

export default function TablaViajes({ viajes, tituloId, cargando = false }) {
  return (
    <section className="seccion resultados-react" aria-labelledby={tituloId} aria-busy={cargando}>
      <div className="titulo-seccion">
        <h2 id={tituloId}>Salidas registradas</h2>
        <p role="status">{viajes.length} {viajes.length === 1 ? "viaje" : "viajes"}</p>
      </div>
      {viajes.length === 0 ? <p className="vacio">No encontramos viajes con estos filtros.</p> :
        <div className="tabla" tabIndex="0" role="region" aria-labelledby={tituloId}>
          <table>
            <caption className="solo-lectores">Viajes y horarios</caption>
            <thead><tr>{["Recorrido", "Salida", "Llegada", "Servicio", "Estado"].map((titulo) =>
              <th key={titulo} scope="col">{titulo}</th>
            )}</tr></thead>
            <tbody>{viajes.map((viaje) => <tr key={viaje.id} className="fila-resultado">
              <th scope="row">{viaje.origen} → {viaje.destino}</th>
              <td><time dateTime={viaje.salida}>{fecha(viaje.salida)}</time></td>
              <td><time dateTime={viaje.llegada}>{fecha(viaje.llegada)}</time></td>
              <td>{viaje.servicio}</td>
              <td><span className={`estado ${viaje.estado.toLowerCase()}`}>{viaje.etiqueta}</span></td>
            </tr>)}</tbody>
          </table>
        </div>}
    </section>
  );
}
