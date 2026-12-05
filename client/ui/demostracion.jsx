import React, { useState } from "react";
import { createRoot } from "react-dom/client";
import TablaViajes from "./TablaViajes.jsx";
import "../static/estilos.css";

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

const normalizar = (valor) => valor.normalize("NFD").replace(/\p{M}/gu, "").toLowerCase();
const fechaValida = (valor) => /^\d{4}-\d{2}-\d{2}$/.test(valor ?? "") ? valor : "";

function CarteleraDemo() {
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

  function aplicar(evento) {
    evento.preventDefault();
    const datos = new FormData(evento.currentTarget);
    const buscar = String(datos.get("buscar") ?? "").trim();
    const estado = String(datos.get("estado") ?? "");
    const desde = fechaValida(datos.get("desde"));
    const hasta = fechaValida(datos.get("hasta"));
    const query = new URLSearchParams();
    if (buscar) query.set("buscar", buscar);
    if (estado) query.set("estado", estado);
    if (desde) query.set("desde", desde);
    if (hasta) query.set("hasta", hasta);
    const sufijo = query.size ? `?${query}` : "";
    history.replaceState(null, "", `${window.location.pathname}${sufijo}`);
    setFiltros({ buscar, estado, desde, hasta });
  }

  return <>
    <form className="panel filtros filtros-ampliados" onSubmit={aplicar}>
      <label>Ciudad de origen o destino
        <input type="search" name="buscar" defaultValue={filtros.buscar} maxLength="90" placeholder="Por ejemplo, Concordia" />
      </label>
      <label>Salida desde<input name="desde" type="date" defaultValue={filtros.desde} /></label>
      <label>Salida hasta<input name="hasta" type="date" defaultValue={filtros.hasta} /></label>
      <label>Estado
        <select name="estado" defaultValue={filtros.estado}>
          <option value="">Todos</option>
          {Object.entries(estados).map(([estado, etiqueta]) => <option key={estado} value={estado}>{etiqueta}</option>)}
        </select>
      </label>
      <div className="acciones">
        <button type="submit">Buscar</button>
        <a className="enlace" href="/">Limpiar</a>
      </div>
    </form>
    {fechasInvalidas
      ? <p className="aviso error aviso-filtro" role="alert">La fecha «Hasta» tiene que ser igual o posterior a «Desde».</p>
      : <TablaViajes viajes={resultados} tituloId="salidas-demo" />}
  </>;
}

createRoot(document.querySelector("#demo-cartelera")).render(<CarteleraDemo />);
