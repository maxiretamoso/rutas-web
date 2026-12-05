export function direccionConFiltros(direccion, parametros) {
  const query = parametros.toString();
  return `${direccion}${query ? `?${query}` : ""}`;
}

export function limitarEspera(signal) {
  return AbortSignal.any && AbortSignal.timeout ? AbortSignal.any([signal, AbortSignal.timeout(10000)]) : signal;
}

export function activarBusqueda(formulario, consultar) {
  const enviar = formulario.querySelector("[type=submit]");
  const limpiar = formulario.querySelector("[data-limpiar-filtros]");
  let solicitud;
  let demora;

  function programar() {
    solicitud?.abort();
    clearTimeout(demora);
    const actual = new AbortController();
    solicitud = actual;
    demora = setTimeout(() => {
      const parametros = new URLSearchParams();
      for (const [nombre, valor] of new FormData(formulario)) {
        if (valor.trim()) parametros.set(nombre, valor.trim());
      }
      consultar(parametros, actual.signal);
    }, 230);
  }

  function enviarFormulario(evento) {
    evento.preventDefault();
    programar();
  }

  function limpiarFormulario(evento) {
    if (evento.ctrlKey || evento.metaKey || evento.shiftKey || evento.altKey) return;
    evento.preventDefault();
    for (const control of formulario.querySelectorAll("input, select")) control.value = "";
    programar();
  }

  formulario.addEventListener("input", programar);
  formulario.addEventListener("submit", enviarFormulario);
  limpiar.addEventListener("click", limpiarFormulario);
  enviar.hidden = true;
  return () => {
    solicitud?.abort();
    clearTimeout(demora);
    formulario.removeEventListener("input", programar);
    formulario.removeEventListener("submit", enviarFormulario);
    limpiar.removeEventListener("click", limpiarFormulario);
    enviar.hidden = false;
  };
}
