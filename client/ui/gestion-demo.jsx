import React, { useState } from "react";
import { createRoot } from "react-dom/client";
import ViajesDemo, { normalizar } from "./ViajesDemo.jsx";
import "../static/estilos.css";

const catalogos = [
  {
    titulo: "Ciudades",
    accion: "Registrar ciudad",
    columnas: ["Ciudad", "Provincia"],
    filas: [["Concordia", "Entre Ríos"], ["Rosario", "Santa Fe"], ["Paraná", "Entre Ríos"], ["Córdoba", "Córdoba"], ["Resistencia", "Chaco"]],
  },
  {
    titulo: "Vehículos",
    accion: "Registrar vehículo",
    columnas: ["Patente de ejemplo", "Tipo", "Capacidad"],
    filas: [["DEMO-01", "Colectivo", "52"], ["DEMO-02", "Colectivo", "46"], ["DEMO-03", "Minibús", "18"]],
  },
  {
    titulo: "Choferes",
    accion: "Registrar chofer",
    columnas: ["Chofer de ejemplo", "Licencia", "Habilitaciones"],
    filas: [["Lucía Paredes", "DEMO-01", "Colectivo"], ["Tomás Cabrera", "DEMO-02", "Minibús"], ["Inés Varela", "DEMO-03", "Colectivo, minibús"]],
  },
];

function CatalogosDemo() {
  const [texto, setTexto] = useState("");
  const consulta = normalizar(texto);

  return <>
    <div className="panel filtros-directos">
      <label>Buscar en catálogos
        <input type="search" value={texto} onChange={evento => setTexto(evento.target.value)}
               placeholder="Ej. Concordia, Minibús o Lucía" maxLength="90" />
      </label>
    </div>
    {catalogos.map(({ titulo, accion, columnas, filas }) => {
      const resultados = filas.filter(fila => fila.some(celda => normalizar(celda).includes(consulta)));
      return <section className="seccion" key={titulo}>
        <div className="titulo-seccion cabecera-demo">
          <h3>{titulo}</h3>
          <button className="secundario" type="button" disabled>{accion}</button>
        </div>
        <p className="solo-lectores" role="status">{resultados.length} resultados en {titulo}</p>
        {!resultados.length ? <p className="vacio">No hay coincidencias.</p> :
          <div className="tabla" tabIndex="0" role="region" aria-label={titulo}>
            <table>
              <caption className="solo-lectores">{titulo}</caption>
              <thead><tr>{columnas.map(columna => <th key={columna} scope="col">{columna}</th>)}</tr></thead>
              <tbody>{resultados.map(([nombre, ...valores]) => <tr key={nombre}>
                <th scope="row">{nombre}</th>
                {valores.map((valor, indice) => <td key={columnas[indice + 1]}>{valor}</td>)}
              </tr>)}</tbody>
            </table>
          </div>}
      </section>;
    })}
  </>;
}

createRoot(document.querySelector("#demo-planificacion")).render(<ViajesDemo gestion />);
createRoot(document.querySelector("#demo-catalogos")).render(<CatalogosDemo />);
