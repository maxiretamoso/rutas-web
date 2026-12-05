import React, { useState } from "react";
import TablaViajes from "./TablaViajes.jsx";

const estados = {
  PLANIFICADO: "Por asignar",
  PROGRAMADO: "Programado",
  REALIZADO: "Realizado",
  CANCELADO: "Cancelado",
};
const hoy = new Intl.DateTimeFormat("sv-SE", { timeZone: "America/Argentina/Buenos_Aires" }).format(new Date());
const viajes = [
  ["Concordia", "Rosario", 1, "08:00", "13:00", "Colectivo", "PROGRAMADO"],
  ["Paraná", "Concordia", 1, "09:00", "12:00", "Minibús", "PROGRAMADO"],
  ["Concordia", "Córdoba", 2, "10:00", "17:00", "Por definir", "PLANIFICADO"],
  ["Concordia", "Paraná", 3, "09:00", "12:00", "Por definir", "CANCELADO"],
  ["Concordia", "Resistencia", -1, "07:00", "15:00", "Colectivo", "REALIZADO"],
  ["Rosario", "Concordia", -3, "10:00", "15:00", "Colectivo", "REALIZADO"],
].map(([origen, destino, dias, salida, llegada, servicio, estado], index) => {
  const fecha = new Date(`${hoy}T12:00:00Z`);
  fecha.setUTCDate(fecha.getUTCDate() + dias);
  const dia = fecha.toISOString().slice(0, 10);
  return { id: index, origen, destino, salida: `${dia}T${salida}`, llegada: `${dia}T${llegada}`, servicio, estado, etiqueta: estados[estado] };
});

export const normalizar = (valor) => valor.trim().normalize("NFD").replace(/\p{M}/gu, "").toLowerCase();
const fechaValida = (valor) => /^\d{4}-\d{2}-\d{2}$/.test(valor ?? "") ? valor : "";
const sinFiltros = { buscar: "", estado: "", desde: "", hasta: "" };

function fechaLocal(valor) {
  const [dia, hora] = valor.split("T");
  return `${dia.split("-").reverse().join("/")} · ${hora}`;
}

function ViajesGestion({ viajes }) {
  return <div className="seccion">
    <p className="cuenta-demo" role="status">{viajes.length} {viajes.length === 1 ? "viaje" : "viajes"}</p>
    {!viajes.length && <p className="vacio">No encontramos viajes con estos filtros.</p>}
    {viajes.map(viaje => <article key={viaje.id} className="ficha panel">
      <div className="ficha-titulo">
        <h3>{viaje.origen} → {viaje.destino}</h3>
        <span className={`estado ${viaje.estado.toLowerCase()}`}>{viaje.etiqueta}</span>
      </div>
      <dl className="datos">
        <div><dt>Salida</dt><dd><time dateTime={viaje.salida}>{fechaLocal(viaje.salida)}</time></dd></div>
        <div><dt>Llegada</dt><dd><time dateTime={viaje.llegada}>{fechaLocal(viaje.llegada)}</time></dd></div>
        <div><dt>Servicio</dt><dd>{viaje.servicio}</dd></div>
      </dl>
      {["PROGRAMADO", "PLANIFICADO"].includes(viaje.estado) && <button type="button" className="secundario" disabled>Gestionar viaje</button>}
    </article>)}
  </div>;
}

export default function ViajesDemo({ gestion = false }) {
  const [filtros, setFiltros] = useState(() => {
    const query = new URLSearchParams(window.location.search);
    const estado = query.get("estado") ?? "";
    return {
      buscar: (query.get("buscar") ?? "").trim().slice(0, 90),
      estado: Object.hasOwn(estados, estado) ? estado : "",
      desde: fechaValida(query.get("desde")),
      hasta: fechaValida(query.get("hasta")),
    };
  });
  const busqueda = normalizar(filtros.buscar);
  const fechasInvalidas = filtros.desde && filtros.hasta && filtros.hasta < filtros.desde;
  const resultados = viajes.filter(({ origen, destino, estado, salida }) =>
    (!filtros.estado || estado === filtros.estado) &&
    (!filtros.desde || salida.slice(0, 10) >= filtros.desde) &&
    (!filtros.hasta || salida.slice(0, 10) <= filtros.hasta) &&
    [origen, destino].some((ciudad) => normalizar(ciudad).includes(busqueda))
  );

  function aplicar(valores) {
    const query = new URLSearchParams();
    for (const [nombre, valor] of Object.entries(valores)) {
      if (valor.trim()) query.set(nombre, valor.trim());
    }
    const sufijo = query.size ? `?${query}` : "";
    history.replaceState(null, "", `${window.location.pathname}${sufijo}${window.location.hash}`);
    setFiltros(valores);
  }

  function cambiar(evento) {
    aplicar({ ...filtros, [evento.target.name]: evento.target.value });
  }

  return <>
    <form className="panel filtros filtros-ampliados filtros-directos"
          onChange={cambiar} onSubmit={(evento) => evento.preventDefault()}>
      <label>Ciudad de origen o destino
        <input type="search" name="buscar" value={filtros.buscar} maxLength="90" placeholder="Por ejemplo, Concordia" />
      </label>
      <label>Salida desde<input name="desde" type="date" value={filtros.desde} /></label>
      <label>Salida hasta<input name="hasta" type="date" value={filtros.hasta} /></label>
      <label>Estado
        <select name="estado" value={filtros.estado}>
          <option value="">Todos</option>
          {Object.entries(estados).map(([estado, etiqueta]) => <option key={estado} value={estado}>{etiqueta}</option>)}
        </select>
      </label>
      <div className="acciones">
        <button type="button" className="enlace" onClick={() => aplicar(sinFiltros)}>Limpiar filtros</button>
      </div>
    </form>
    {fechasInvalidas
      ? <p className="aviso error aviso-filtro" role="alert">La fecha «Hasta» tiene que ser igual o posterior a «Desde».</p>
      : gestion ? <ViajesGestion viajes={resultados} /> : <TablaViajes viajes={resultados} tituloId="salidas-demo" />}
  </>;
}
