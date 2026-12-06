# Rutas S.A.

**[Abrir la cartelera de ejemplo](https://rutas-sa-cartelera.vercel.app/)** · [Abrir el sistema completo](https://rutas-web-7i90.onrender.com/)

Aplicación web para consultar salidas, planificar recorridos y gestionar la asignación de vehículos y choferes. La cartelera y los informes son públicos. Las operaciones de escritura requieren un acceso privado.

Es una adaptación web del [taller de Programación II](https://github.com/maxiretamoso/P2_Taller), con datos ficticios para la demostración.

## Desarrollo local

Para compilar la cartelera interactiva con Node.js 24, ejecutá `npm ci --prefix client/ui` y `npm run --prefix client/ui build` antes de empaquetar con Maven. La cartelera también funciona con formularios HTML cuando JavaScript está desactivado.

Requiere Java 21, Maven y PostgreSQL. Creá una base dedicada y un usuario con permisos para sus migraciones. Copiá `.env.example` como `.env` y completá las variables de conexión. Para habilitar el acceso a operaciones, configurá `RUTAS_ADMIN_USUARIO` y un hash bcrypt en `RUTAS_ADMIN_HASH`.

En Windows, ejecutá `./iniciar-local.ps1` desde PowerShell. Con las variables ya exportadas, también podés ejecutar `mvn package` y `java -jar target/rutas-web-1.0.0.jar`. La configuración de ejemplo usa el puerto 8085. Flyway crea el esquema y carga los ejemplos en el primer arranque.

## Arquitectura

| Carpeta | Responsabilidad |
|---|---|
| `client/templates` | Páginas Thymeleaf y formularios. |
| `client/static` | Estilos de la interfaz. |
| `server/src/main/java/ar/rutas/web/vista` | Controladores web y validación de entrada. |
| `server/src/main/java/ar/rutas/web/aplicacion` | Casos de uso y contrato de persistencia. |
| `server/src/main/java/ar/rutas/web/dominio` | Reglas de horarios, estados y habilitaciones. |
| `server/src/main/java/ar/rutas/web/persistencia` | Implementación PostgreSQL. |
| `server/src/main/java/ar/rutas/web/seguridad` | Autenticación, permisos por ruta y protección CSRF. |

La asignación bloquea el viaje, el vehículo y el chofer durante la transacción. PostgreSQL comprueba la intersección entre horarios y el dominio exige una habilitación vigente al salir. Un viaje realizado debe contar con una asignación y haber completado su horario previsto.

Ejecutá `mvn test` para comprobar las reglas de fechas, habilitaciones y disponibilidad.

## Despliegue

La cartelera pública, la [página de acceso](https://rutas-sa-cartelera.vercel.app/acceso.html) y la [demo de gestión](https://rutas-sa-cartelera.vercel.app/gestion-demo.html) se publican como sitios estáticos en Vercel. Ejecutá `npm run --prefix client/ui build:demo` para generar `client/ui/dist-demo`. Los filtros se actualizan al escribir y usan datos de ejemplo del navegador. El acceso público permite abrir la demo de solo lectura o continuar al inicio de sesión en Render. La cabecera de Render vuelve a la cartelera pública y el formulario privado también ofrece el enlace a la demo. El contenedor define `RUTAS_DEMO_URL` para esas direcciones. En ejecución local, si no configurás esa variable, la cabecera usa la cartelera de Java.

Render ejecuta Spring Boot y la base PostgreSQL de producción está en Neon, en un esquema dedicado a Rutas. El `Dockerfile` empaqueta cliente y servidor en una sola aplicación Java. Configurá las credenciales de PostgreSQL y operaciones como secretos del servicio. Usá HTTPS para la sesión de operaciones y configurá `/salud` como control de disponibilidad. Para una base con un esquema dedicado, configurá el mismo esquema para el pool JDBC y Flyway. En producción, verificá el certificado TLS de PostgreSQL.
