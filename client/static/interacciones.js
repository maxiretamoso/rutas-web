function elemento(etiqueta, clase, texto) {
  const nodo = document.createElement(etiqueta);
  nodo.className = clase;
  if (texto) nodo.textContent = texto;
  return nodo;
}

function boton(texto, clase = "secundario") {
  const control = elemento("button", clase, texto);
  control.type = "button";
  return control;
}

function crearDialogo(titulo) {
  const dialogo = elemento("dialog", "dialogo panel");
  dialogo.setAttribute("aria-label", titulo);
  const cabecera = elemento("div", "dialogo-cabecera");
  const cerrar = boton("×", "secundario dialogo-cierre");
  cerrar.setAttribute("aria-label", "Cerrar ventana");
  cerrar.addEventListener("click", () => dialogo.close());
  cabecera.append(elemento("h2", "", titulo), cerrar);
  dialogo.append(cabecera);
  return dialogo;
}

if (typeof HTMLDialogElement !== "undefined" && typeof HTMLDialogElement.prototype.showModal === "function") {
  document.querySelectorAll("details[data-modal]").forEach((detalle) => {
    const resumen = detalle.querySelector("summary");
    const disparador = boton(resumen.textContent.trim());
    const dialogo = crearDialogo(detalle.dataset.titulo || disparador.textContent);
    disparador.setAttribute("aria-haspopup", "dialog");
    disparador.addEventListener("click", () => dialogo.showModal());
    resumen.remove();
    dialogo.append(...detalle.childNodes);
    dialogo.addEventListener("close", () => disparador.focus());
    detalle.replaceWith(disparador, dialogo);
  });

  document.querySelectorAll("[data-confirmar]").forEach((accion) => {
    const formulario = accion.form;
    let confirmado = false;
    formulario.addEventListener("submit", (evento) => {
      if (confirmado || evento.submitter !== accion) return;
      evento.preventDefault();
      const dialogo = crearDialogo(accion.dataset.confirmar);
      const acciones = elemento("div", "acciones cierre");
      const volver = boton("Volver");
      const confirmar = boton("Confirmar cancelación", "secundario peligro");
      volver.autofocus = true;
      volver.addEventListener("click", () => dialogo.close());
      confirmar.addEventListener("click", () => {
        confirmado = true;
        dialogo.close();
        formulario.requestSubmit(accion);
        confirmado = false;
      });
      acciones.append(volver, confirmar);
      dialogo.append(elemento("p", "", accion.dataset.pregunta), acciones);
      dialogo.addEventListener("close", () => { dialogo.remove(); accion.focus(); }, { once: true });
      document.body.append(dialogo);
      dialogo.showModal();
    });
  });
}

document.querySelectorAll("[data-cerrar-aviso]").forEach((cerrar) => {
  cerrar.hidden = false;
  cerrar.addEventListener("click", () => cerrar.closest("[data-aviso]").remove());
});

const acceso = document.querySelector("[data-acceso]");
if (acceso) {
  const clave = acceso.elements.password;
  const ver = acceso.querySelector("[data-ver-clave]");
  const ingresar = acceso.querySelector("[type=submit]");
  const mensaje = acceso.querySelector("[data-error-acceso]");
  ver.hidden = false;
  ver.addEventListener("click", () => {
    const mostrar = clave.type === "password";
    clave.type = mostrar ? "text" : "password";
    ver.setAttribute("aria-pressed", String(mostrar));
    ver.textContent = mostrar ? "Ocultar" : "Mostrar";
  });
  mensaje?.focus();
  acceso.addEventListener("submit", () => {
    ingresar.textContent = "Ingresando…";
    ingresar.disabled = true;
  });
  window.addEventListener("pageshow", () => {
    ingresar.textContent = "Ingresar";
    ingresar.disabled = false;
  });
}
