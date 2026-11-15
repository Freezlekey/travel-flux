const TIPO_DETALLE = {
    hotel: "hotel",
    vuelo: "vuelo",
    oferta: "oferta"
};

async function obtenerJSON(url) {
    const respuesta = await fetch(url);
    if (!respuesta.ok) {
        throw new Error(`Error HTTP ${respuesta.status}`);
    }
    return respuesta.json();
}

function crearEnlaceDetalle(id, tipo) {
    const parametros = new URLSearchParams({ id: String(id), tipo });
    return `detail.html?${parametros.toString()}`;
}

function crearTarjeta({ id, tipo, titulo, subtitulo, imagenUrl, extra, clase = "col-12 col-md-6 col-lg-4" }) {
    const columna = document.createElement("div");
    columna.className = clase;

    const articulo = document.createElement("article");
    articulo.className = tipo === "oferta" ? "offer-card h-100" : "catalog-card h-100";

    if (imagenUrl) {
        const enlaceImagen = document.createElement("a");
        enlaceImagen.className = "card-image-link";
        enlaceImagen.href = crearEnlaceDetalle(id, tipo);
        const imagen = document.createElement("img");
        imagen.className = "img-fluid card-image";
        imagen.src = imagenUrl;
        imagen.alt = titulo;
        imagen.onerror = () => enlaceImagen.remove();
        enlaceImagen.append(imagen);
        articulo.append(enlaceImagen);
    }

    const cuerpo = document.createElement("div");
    cuerpo.className = "catalog-card-body";
    const encabezado = document.createElement("h3");
    encabezado.className = "card-title";
    const enlaceTitulo = document.createElement("a");
    enlaceTitulo.href = crearEnlaceDetalle(id, tipo);
    enlaceTitulo.textContent = titulo;
    encabezado.append(enlaceTitulo);
    cuerpo.append(encabezado);

    if (subtitulo) {
        const resumen = document.createElement("p");
        resumen.textContent = subtitulo;
        cuerpo.append(resumen);
    }
    if (extra) cuerpo.append(extra);
    articulo.append(cuerpo);

    columna.append(articulo);
    return columna;
}

function crearMensaje(texto) {
    const mensaje = document.createElement("p");
    mensaje.className = "col-12";
    mensaje.textContent = texto;
    return mensaje;
}

function formatearFecha(fecha) {
    if (!fecha) return "No disponible";
    const valor = new Date(`${fecha}T00:00:00`);
    return Number.isNaN(valor.getTime())
        ? fecha
        : new Intl.DateTimeFormat("es-ES", { dateStyle: "long" }).format(valor);
}

function renderizarHoteles(hoteles) {
    const contenedor = document.getElementById("hoteles-container");
    contenedor.replaceChildren();
    if (hoteles.length === 0) {
        contenedor.append(crearMensaje("No hay hoteles disponibles."));
        return;
    }
    hoteles.forEach(hotel => {
        const columna = document.createElement("div");
        columna.className = "col-12 col-md-6 col-lg-3 d-flex";

        const tarjeta = document.createElement("article");
        tarjeta.className = "catalog-card hotel-card h-100 w-100";

        const enlaceImagen = document.createElement("a");
        enlaceImagen.className = "card-image-link";
        enlaceImagen.href = crearEnlaceDetalle(hotel.id, TIPO_DETALLE.hotel);
        const imagen = document.createElement("img");
        imagen.className = "img-fluid card-image";
        imagen.src = hotel.imagenUrl;
        imagen.alt = hotel.nombre;
        imagen.onerror = () => enlaceImagen.remove();
        enlaceImagen.append(imagen);

        const categoria = document.createElement("span");
        categoria.className = "hotel-rating-badge";
        categoria.setAttribute("aria-label", `Hotel de ${hotel.estrellas} estrellas`);
        const estrellas = document.createElement("span");
        estrellas.className = "hotel-stars";
        estrellas.setAttribute("aria-hidden", "true");
        estrellas.textContent = `${"★".repeat(Math.max(0, Math.min(5, Number(hotel.estrellas) || 0)))}${"☆".repeat(Math.max(0, 5 - Number(hotel.estrellas || 0)))}`;
        const valorEstrellas = document.createElement("span");
        valorEstrellas.textContent = `${hotel.estrellas} estrellas`;
        categoria.append(estrellas, valorEstrellas);
        enlaceImagen.append(categoria);

        const cuerpo = document.createElement("div");
        cuerpo.className = "hotel-card-body";
        const titulo = document.createElement("h3");
        titulo.className = "card-title";
        const enlaceTitulo = document.createElement("a");
        enlaceTitulo.href = crearEnlaceDetalle(hotel.id, TIPO_DETALLE.hotel);
        enlaceTitulo.textContent = hotel.nombre;
        titulo.append(enlaceTitulo);

        const ubicacion = document.createElement("p");
        ubicacion.className = "hotel-location";
        ubicacion.textContent = hotel.ubicacion || "Ubicación no disponible";

        const descripcion = document.createElement("p");
        descripcion.className = "hotel-description";
        descripcion.textContent = hotel.descripcion || "Consulta la ficha del hotel para conocer más detalles.";

        const detalles = document.createElement("details");
        detalles.className = "hotel-more";
        const resumen = document.createElement("summary");
        resumen.textContent = "Más información";
        detalles.append(resumen);
        if (hotel.historia) {
            const historia = document.createElement("p");
            const etiqueta = document.createElement("strong");
            etiqueta.textContent = "Historia. ";
            historia.append(etiqueta, document.createTextNode(hotel.historia));
            detalles.append(historia);
        }
        if (hotel.popularidad) {
            const popularidad = document.createElement("p");
            const etiqueta = document.createElement("strong");
            etiqueta.textContent = "Por qué destaca. ";
            popularidad.append(etiqueta, document.createTextNode(hotel.popularidad));
            detalles.append(popularidad);
        }

        const enlaceDetalle = document.createElement("a");
        enlaceDetalle.className = "hotel-details-link";
        enlaceDetalle.href = crearEnlaceDetalle(hotel.id, TIPO_DETALLE.hotel);
        enlaceDetalle.textContent = "Ver ficha del hotel";

        cuerpo.append(titulo, ubicacion, descripcion, detalles, enlaceDetalle);
        tarjeta.append(enlaceImagen, cuerpo);
        columna.append(tarjeta);
        contenedor.append(columna);
    });
}

function renderizarVuelos(vuelos) {
    const contenedor = document.getElementById("vuelos-container");
    contenedor.replaceChildren();
    if (vuelos.length === 0) {
        contenedor.append(crearMensaje("No hay vuelos disponibles."));
        return;
    }
    vuelos.forEach(vuelo => contenedor.append(crearTarjeta({
        id: vuelo.id,
        tipo: TIPO_DETALLE.vuelo,
        titulo: `${vuelo.origen} → ${vuelo.destino}`,
        subtitulo: `${vuelo.paisOrigen} · ${vuelo.duracion} · ${vuelo.tipo}`,
        imagenUrl: vuelo.imagenUrl,
        clase: "col-12 col-md-6 col-lg-3"
    })));
}

function renderizarOfertas(ofertas) {
    const contenedor = document.getElementById("ofertas-container");
    const lateral = document.getElementById("ofertas-sidebar-container");
    contenedor.replaceChildren();
    lateral.replaceChildren();

    if (ofertas.length === 0) {
        contenedor.append(crearMensaje("No hay ofertas disponibles."));
        lateral.append(crearListaVacia("No hay ofertas disponibles."));
        return;
    }

    ofertas.forEach(oferta => {
        const extra = document.createElement("p");
        extra.className = "offer-discount";
        extra.textContent = `${oferta.descuento}% de descuento`;
        contenedor.append(crearTarjeta({
            id: oferta.id,
            tipo: TIPO_DETALLE.oferta,
            titulo: `Viaje a ${oferta.destino}`,
            subtitulo: oferta.descripcion,
            imagenUrl: oferta.imagenUrl,
            extra,
            clase: "col-12 col-md-6"
        }));

        const item = document.createElement("li");
        const enlace = document.createElement("a");
        enlace.href = crearEnlaceDetalle(oferta.id, TIPO_DETALLE.oferta);
        enlace.textContent = `Viaje a ${oferta.destino}`;
        item.append(enlace);
        const fechas = document.createElement("p");
        fechas.textContent = `${formatearFecha(oferta.fechaInicio)} – ${formatearFecha(oferta.fechaFin)} · ${oferta.descuento}% de descuento`;
        item.append(fechas);
        lateral.append(item);
    });
}

function crearListaVacia(texto) {
    const item = document.createElement("li");
    item.textContent = texto;
    return item;
}

async function cargarColeccion(url, renderizar, selector, mensaje) {
    try {
        renderizar(await obtenerJSON(url));
    } catch (error) {
        console.error(`No se pudo cargar ${mensaje}:`, error);
        const contenedor = document.querySelector(selector);
        contenedor.replaceChildren(crearMensaje(`No se pudieron cargar ${mensaje}. Comprueba que el servidor esté funcionando.`));
        if (selector === "#ofertas-container") {
            document.getElementById("ofertas-sidebar-container").replaceChildren(
                crearListaVacia("No se pudieron cargar las ofertas.")
            );
        }
    }
}

async function cargarDestacados() {
    const contenedor = document.getElementById("destacados-container");
    try {
        const destacados = await obtenerJSON("/api/destacados");
        contenedor.replaceChildren();
        if (destacados.length === 0) {
            contenedor.append(crearListaVacia("No hay destacados disponibles."));
            return;
        }
        destacados.forEach(destacado => {
            const item = document.createElement("li");
            const enlace = document.createElement("a");
            enlace.href = crearEnlaceDetalle(destacado.id, destacado.tipo);
            enlace.textContent = destacado.titulo;
            item.append(enlace);
            if (destacado.ubicacion && destacado.ubicacion !== destacado.titulo) {
                const descripcion = document.createElement("p");
                descripcion.textContent = destacado.ubicacion;
                item.append(descripcion);
            }
            contenedor.append(item);
        });
    } catch (error) {
        console.error("No se pudieron cargar los destacados:", error);
        contenedor.replaceChildren(crearListaVacia("No se pudieron cargar los destacados."));
    }
}

document.addEventListener("DOMContentLoaded", () => {
    cargarColeccion("/api/hoteles", renderizarHoteles, "#hoteles-container", "los hoteles");
    cargarColeccion("/api/vuelos", renderizarVuelos, "#vuelos-container", "los vuelos");
    cargarColeccion("/api/ofertas", renderizarOfertas, "#ofertas-container", "las ofertas");
    cargarDestacados();
});
