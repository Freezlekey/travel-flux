# TravelFlux

Aplicación SPA para consultar y administrar hoteles, vuelos y ofertas de viaje. El frontend está hecho con React y Vite; el backend usa Spring Boot, Spring Data JPA y H2.

## Requisitos

- Java 17 o posterior
- Node.js y npm

## Inicio en desarrollo

1. Inicia `TravelFluxApplication` desde IntelliJ IDEA (puerto `8080`). Esto habilita la API REST, la base H2 y las imágenes subidas.
2. En una terminal, entra en `frontend` e instala dependencias la primera vez:

   ```powershell
   cd frontend
   npm ci
   npm run dev
   ```

3. Abre `http://localhost:5173`. Vite reenvía `/api` y `/uploads` al backend en `localhost:8080`.

También se puede usar el wrapper Maven desde la raíz para ejecutar las pruebas o iniciar el backend:

```powershell
.\mvnw.cmd test
.\mvnw.cmd spring-boot:run
```

## Construir el frontend

```powershell
cd frontend
npm ci
npm run build
```

Vite genera los archivos de la SPA en `src/main/resources/static`, que Spring Boot sirve desde el mismo servidor.

## API

- `GET /api/hoteles`, `/api/vuelos`, `/api/ofertas`
- `GET /api/{entidad}/novedades`
- `GET /api/{entidad}/{id}`
- `POST`, `PUT` y `DELETE` en los recursos administrables
- `GET /api/tipos-descanso` para los tipos asociados a hoteles y ofertas
- Swagger UI: `http://localhost:8080/swagger-ui.html`

Las altas y ediciones de hoteles, vuelos y ofertas usan `multipart/form-data`: JSON en `datos` e imagen en `imagen`. Se aceptan JPEG, PNG, GIF y WEBP. Los archivos se guardan en `uploads/` y se sirven desde `/uploads/`.

## Datos

H2 se configura para uso local. `DataInitializer` crea el catálogo inicial si las tablas correspondientes están vacías. Las imágenes fijas del frontend están en `frontend/public/images`; las imágenes cargadas desde Administración se guardan en `uploads/`.
