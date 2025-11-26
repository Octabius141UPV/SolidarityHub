# SolidarityHub (Frontend)

Aplicación web construida con Vaadin 24 + Spring Boot 3 para gestionar operaciones de solidaridad en terreno. Se conecta al backend de SolidarityHub (API REST en `http://localhost:8081`) y ofrece una interfaz rica en componentes para coordinadores y voluntarios.

## Funcionalidades clave
- **Dashboard operativo**: gráficos (Vaadin Charts) con conteos de afectados y voluntarios activos/registrados, necesidades por urgencia y distribución de disponibilidades/skills.
- **Gestión de afectados**: tabla con filtrado por nombre, DNI, fecha y contacto; visualización de necesidades asociadas y localizaciones; indicador de estado activo/inactivo.
- **Gestión de voluntarios**: listado paginado con filtros por nombre, DNI, habilidades y categorías; visualización de disponibilidad semanal (mañana/tarde) y datos de contacto.
- **Seguimiento de necesidades**: vista dedicada para priorizar/filtrar por urgencia, categoría, fechas y asignaciones; soporte para archivado y actualización vía backend.
- **Mapas y rutas**: vistas Leaflet para mostrar puntos de reunión y necesidades en mapa; cálculo y guardado de rutas usando OpenRouteService (requiere API key); alternancia de capas OSM/Topo/WMS.
- **Tareas y recursos**: pestañas en Dashboard para revisar estado de tareas, recursos y responsables asociados (lectura desde backend).
- **Autenticación básica**: el cliente usa Basic Auth contra el backend (`admin` / `ClaseDDS` por defecto en `BackendService`).

## Requisitos
- JDK 21
- Maven (usa el wrapper `./mvnw`)
- Backend de SolidarityHub corriendo en `http://localhost:8081` con las credenciales configuradas.
- API key de OpenRouteService (variable `OPEN_ROUTE_SERVICE_KEY`) para las vistas de rutas.

## Puesta en marcha rápida
```bash
cd SolidarityHub
./mvnw spring-boot:run
```
La UI queda en `http://localhost:8080` (vaadin.launch-browser=true). Ajusta el puerto en `application.properties` si lo necesitas.

## Configuración
- **Backend y credenciales**: si el backend no está en `http://localhost:8081` o cambian las credenciales, actualiza `BackendService.BACKEND`, `USERNAME` y `PASSWORD` en `src/main/java/com/is1102/solidarityhub/layerbackend/backend/BackendService.java`.
- **OpenRouteService**: crea un `.env` en la raíz con `OPEN_ROUTE_SERVICE_KEY=<tu_api_key>` para habilitar cálculo y guardado de rutas en `RouteView`.
- **Estilos**: los temas están en `src/main/frontend/themes/solidarity/`.

## Scripts útiles
- Ejecutar en modo desarrollo: `./mvnw spring-boot:run`
- Construir jar: `./mvnw package`
- Tests (si aplican): `./mvnw test`

## Estructura rápida
- `src/main/java/com/is1102/solidarityhub/views`: vistas Vaadin (dashboard, afectados, voluntarios, necesidades, mapas, rutas, login).
- `src/main/java/com/is1102/solidarityhub/service`: servicios de orquestación del dashboard.
- `src/main/java/com/is1102/solidarityhub/layerbackend`: DTOs y clientes REST hacia el backend.
- `src/main/frontend/`: recursos web y temas personalizados.

## Notas
- Esta app es solo el cliente: necesita el backend de SolidarityHub activo y con datos.
- Se usan hilos (`TaskExecutor`) para cargar datos sin bloquear la UI; revisa `AsyncConfig` si necesitas ajustar la concurrencia.
