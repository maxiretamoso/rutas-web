import React from "react";
import { createRoot } from "react-dom/client";
import ViajesDemo from "./ViajesDemo.jsx";
import "../static/estilos.css";

createRoot(document.querySelector("#demo-cartelera")).render(<ViajesDemo />);
