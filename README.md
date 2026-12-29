# TravelFlux

TravelFlux es una aplicación web para consultar y administrar hoteles, vuelos y ofertas de viaje. El proyecto utiliza React para la SPA y Spring Boot para la API REST y la persistencia con JPA/H2.

## Funcionalidades

- Página de inicio con novedades obtenidas desde endpoints específicos.
- Catálogos de hoteles, vuelos y ofertas, con búsqueda en cada sección.
- Vistas de detalle con imágenes, fechas y enlaces para volver al catálogo.
- Panel de Administración para crear, editar y eliminar hoteles, vuelos, ofertas y tipos de descanso.
- Asociación de hoteles y ofertas con tipos de descanso.
- Carga de imágenes desde formularios mediante `FormData`.
- Interfaz adaptable a escritorio y dispositivos móviles.

## Requisitos

- JDK 17 o posterior.
- Node.js y npm.
- IntelliJ IDEA (opcional, para iniciar Spring Boot desde el IDE).

## Ejecutar en desarrollo

### 1. Iniciar Spring Boot

Desde IntelliJ IDEA, ejecuta la clase `TravelFluxApplication`. El backend queda disponible en `http://localhost:8080`.

También se puede iniciar desde PowerShell, en la raíz del proyecto:

```powershell
.\mvnw.cmd spring-boot:run
```

### 2. Iniciar React con Vite

En otra terminal, desde la raíz del proyecto:

```powershell
cd frontend
npm ci
npm run dev
```

Abre `http://localhost:5173`. Mantén abiertas las dos terminales mientras trabajas. Vite reenvía las peticiones `/api` y `/uploads` al backend en el puerto `8080`.

Si PowerShell no reconoce `npm`, instala Node.js o añade su carpeta de instalación a la variable `Path` de Windows.

## Construir React para Spring Boot

Desde la carpeta `frontend`:

```powershell
npm ci
npm run build
```

Vite genera los archivos de producción en `src/main/resources/static`. Después, Spring Boot sirve la SPA y la API desde el mismo servidor en `http://localhost:8080`.

## Ejecutar las pruebas

Desde la raíz del repositorio:

```powershell
.\mvnw.cmd test
```

Las pruebas verifican la carga del contexto, los endpoints del catálogo, el CRUD de tipos de descanso, la eliminación de registros relacionados, el rechazo de archivos que no son imágenes sin crear un registro y la asignación de fechas distintas a los datos iniciales.

## API REST

| Recurso | Endpoints principales |
| --- | --- |
| Hoteles | `/api/hoteles`, `/api/hoteles/novedades`, `/api/hoteles/{id}` |
| Vuelos | `/api/vuelos`, `/api/vuelos/novedades`, `/api/vuelos/{id}` |
| Ofertas | `/api/ofertas`, `/api/ofertas/novedades`, `/api/ofertas/{id}` |
| Tipos de descanso | `/api/tipos-descanso`, `/api/tipos-descanso/{id}` |

Los recursos administrables admiten las operaciones `GET`, `POST`, `PUT` y `DELETE`. La documentación interactiva está disponible en `http://localhost:8080/swagger-ui.html`.

## Imágenes

Las imágenes incluidas con el proyecto están en `frontend/public/images` y se sirven directamente desde React/Vite. Las imágenes nuevas se envían al backend como `multipart/form-data`: el campo `datos` contiene la información JSON y el campo `imagen` contiene el archivo.

El backend acepta imágenes JPEG, PNG, GIF y WEBP, comprueba el tipo y la firma del contenido antes de guardar el registro, y almacena los archivos en la carpeta `uploads/`. Se pueden abrir desde `/uploads/`. Al sustituir o eliminar imágenes, el backend elimina los archivos subidos que ya no están asociados a registros.

## Persistencia y datos iniciales

La aplicación utiliza H2 en memoria para el entorno local. Al reiniciar el backend, la base de datos se crea de nuevo. `DataInitializer` incorpora el catálogo inicial de hoteles, vuelos, ofertas y tipos de descanso si las tablas correspondientes están vacías, con fechas de publicación diferentes.

## Estructura principal

```text
frontend/                         React, Vite y recursos de interfaz
src/main/java/.../controller/     Controladores REST
src/main/java/.../model/          Entidades JPA
src/main/java/.../repository/     Repositorios Spring Data
src/main/java/.../service/        Almacenamiento y validación de imágenes
src/main/resources/static/        SPA compilada y recursos estáticos
src/test/java/                    Pruebas de backend
```
