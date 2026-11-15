const TIPOS_DETALLE = new Set(["hotel", "vuelo", "oferta"]);

async function obtenerJSON(url) {
    const respuesta = await fetch(url);
    if (!respuesta.ok) {
        const error = new Error(`Error HTTP ${respuesta.status}`);
        error.status = respuesta.status;
        throw error;
    }
    return respuesta.json();
}

function urlDetalle(id, tipo) {
    return `detail.html?${new URLSearchParams({ id: String(id), tipo }).toString()}`;
}

function elemento(tag, texto, clase) {
    const nodo = document.createElement(tag);
    if (texto !== undefined && texto !== null) nodo.textContent = String(texto);
    if (clase) nodo.className = clase;
    return nodo;
}

function crearHero(titulo, subtitulo, calificacion) {
    const hero = elemento("header", undefined, "hotel-detail-header");
    const contenido = elemento("div", undefined, "hotel-navigation");
    contenido.append(elemento("h2", titulo));
    if (subtitulo) contenido.append(elemento("p", subtitulo, "detail-subtitle"));
    if (calificacion) contenido.append(elemento("p", calificacion, "hotel-rating"));
    contenido.append(elemento("hr"));
    const regresar = elemento("a", "Ver más viajes", "detail-button");
    regresar.href = "index.html";
    contenido.append(regresar);
    hero.append(contenido);
    return hero;
}

function crearImagen(url, alt) {
    if (!url) return null;
    const imagen = elemento("img", undefined, "hotel-detail-image");
    imagen.src = url;
    imagen.alt = alt || "Imagen del viaje";
    imagen.onerror = () => imagen.remove();
    return imagen;
}

function crearCampo(etiqueta, valor) {
    const fila = elemento("p");
    const nombre = elemento("strong", `${etiqueta}: `);
    fila.append(nombre, document.createTextNode(valor || "No disponible"));
    return fila;
}

function crearSeccion(titulo, texto) {
    const seccion = elemento("section", undefined, "detail-section");
    seccion.append(elemento("h3", titulo), elemento("p", texto || "Información no disponible."));
    return seccion;
}

function crearBloqueImagenYDatos(imagenUrl, tituloAlt, contenido) {
    const seccion = elemento("section", undefined, "hotel-detail");
    const fila = elemento("div", undefined, "row align-items-start");
    const imagen = crearImagen(imagenUrl, tituloAlt);
    const columnaDatos = elemento("div", undefined, imagen ? "col-md-7" : "col-12");
    columnaDatos.append(contenido);
    if (imagen) {
        const columnaImagen = elemento("div", undefined, "col-md-5");
        columnaImagen.append(imagen);
        fila.append(columnaImagen);
    }
    fila.append(columnaDatos);
    seccion.append(fila);
    return seccion;
}

function crearFichaHotel(hotel) {
    const calificacion = `${hotel.estrellas} estrellas`;
    const subtitulo = `Hotel de ${calificacion} · ${hotel.ubicacion || "Ubicación no disponible"}`;
    document.title = `TravelFlux - ${hotel.nombre}`;
    document.getElementById("detail-container").replaceChildren(
        crearHero(hotel.nombre || "Hotel", subtitulo, "★".repeat(Math.max(0, Math.min(5, Number(hotel.estrellas) || 0))))
    );

    const contenido = document.getElementById("entity-content");
    contenido.replaceChildren();
    contenido.append(crearSeccion("Historia del hotel", hotel.historia));
    const datos = elemento("div");
    datos.append(
        elemento("h2", hotel.nombre),
        elemento("p", hotel.descripcion || "Información no disponible."),
        crearCampo("Categoría", calificacion),
        crearCampo("Ubicación", hotel.ubicacion)
    );
    if (hotel.urlOficial && /^https?:\/\//i.test(hotel.urlOficial)) {
        const enlace = elemento("a", "Visitar página oficial", "booking-button");
        enlace.href = hotel.urlOficial;
        enlace.target = "_blank";
        enlace.rel = "noopener noreferrer";
        datos.append(enlace);
    }
    contenido.append(crearBloqueImagenYDatos(hotel.imagenUrl, hotel.nombre, datos));
    contenido.append(crearSeccion("¿Por qué es popular?", hotel.popularidad));
    contenido.append(crearSeccion("Información útil", `${hotel.nombre || "Hotel"} · ${calificacion} · ${hotel.ubicacion || "Ubicación no disponible"}`));
}

function crearFichaVuelo(vuelo) {
    const ruta = `${vuelo.origen || "Origen"} → ${vuelo.destino || "Destino"}`;
    document.title = `TravelFlux - ${ruta}`;
    document.getElementById("detail-container").replaceChildren(
        crearHero(ruta, `${vuelo.paisOrigen || ""} · ${vuelo.paisDestino || ""}`, vuelo.tipo || "Vuelo")
    );

    const contenido = document.getElementById("entity-content");
    contenido.replaceChildren();
    const datos = elemento("div");
    datos.append(
        elemento("h2", ruta),
        crearCampo("Origen", `${vuelo.origen || "No disponible"} (${vuelo.codigoOrigen || "—"}), ${vuelo.paisOrigen || ""}`),
        crearCampo("Destino", `${vuelo.destino || "No disponible"} (${vuelo.codigoDestino || "—"}), ${vuelo.paisDestino || ""}`),
        crearCampo("Duración", vuelo.duracion),
        crearCampo("Tipo de vuelo", vuelo.tipo),
        crearCampo("Aerolíneas", vuelo.aerolineas)
    );
    contenido.append(crearBloqueImagenYDatos(vuelo.imagenUrl, ruta, datos));
}

function formatearFecha(fecha) {
    if (!fecha) return "No disponible";
    const valor = new Date(`${fecha}T00:00:00`);
    return Number.isNaN(valor.getTime()) ? fecha : new Intl.DateTimeFormat("es-ES", { dateStyle: "long" }).format(valor);
}

function crearEnlaceRecurso(nombre, recurso, tipo) {
    if (!recurso || !recurso.id) return elemento("p", `${nombre}: No disponible`);
    const fila = elemento("p");
    fila.append(elemento("strong", `${nombre}: `));
    const enlace = elemento("a", nombre === "Hotel"
        ? (recurso.nombre || recurso.ubicacion || "Ver hotel")
        : `${recurso.origen || "Origen"} → ${recurso.destino || "Destino"}`);
    enlace.href = urlDetalle(recurso.id, tipo);
    fila.append(enlace);
    return fila;
}

function crearFichaOferta(oferta) {
    const titulo = `Viaje a ${oferta.destino || "destino"}`;
    const fechas = `${formatearFecha(oferta.fechaInicio)} – ${formatearFecha(oferta.fechaFin)}`;
    document.title = `TravelFlux - ${titulo}`;
    document.getElementById("detail-container").replaceChildren(
        crearHero(titulo, fechas, `${oferta.descuento}% de descuento`)
    );

    const contenido = document.getElementById("entity-content");
    contenido.replaceChildren();
    const datos = elemento("div");
    datos.append(
        elemento("h2", titulo),
        elemento("p", oferta.descripcion || "Información no disponible."),
        crearCampo("Descuento", `${oferta.descuento}%`),
        crearCampo("Válida desde", formatearFecha(oferta.fechaInicio)),
        crearCampo("Válida hasta", formatearFecha(oferta.fechaFin)),
        crearEnlaceRecurso("Hotel", oferta.hotel, "hotel"),
        crearEnlaceRecurso("Vuelo", oferta.vuelo, "vuelo")
    );
    contenido.append(crearBloqueImagenYDatos(oferta.imagenUrl, titulo, datos));
}

async function cargarSidebar() {
    const listaDestacados = document.getElementById("destacados-container");
    const listaOfertas = document.getElementById("ofertas-sidebar-container");
    try {
        const destacados = await obtenerJSON("/api/destacados");
        listaDestacados.replaceChildren();
        if (destacados.length === 0) listaDestacados.append(elemento("li", "No hay destacados disponibles."));
        destacados.forEach(destacado => {
            const item = elemento("li");
            const enlace = elemento("a", destacado.titulo);
            enlace.href = urlDetalle(destacado.id, destacado.tipo);
            item.append(enlace);
            listaDestacados.append(item);
        });
    } catch (error) {
        console.error("No se pudieron cargar los destacados:", error);
        listaDestacados.replaceChildren(elemento("li", "No se pudieron cargar los destacados."));
    }

    try {
        const ofertas = await obtenerJSON("/api/ofertas");
        listaOfertas.replaceChildren();
        if (ofertas.length === 0) listaOfertas.append(elemento("li", "No hay ofertas disponibles."));
        ofertas.forEach(oferta => {
            const item = elemento("li");
            const enlace = elemento("a", `Viaje a ${oferta.destino}`);
            enlace.href = urlDetalle(oferta.id, "oferta");
            item.append(enlace, elemento("p", `${oferta.descuento}% de descuento · ${formatearFecha(oferta.fechaInicio)} – ${formatearFecha(oferta.fechaFin)}`));
            listaOfertas.append(item);
        });
    } catch (error) {
        console.error("No se pudieron cargar las ofertas:", error);
        listaOfertas.replaceChildren(elemento("li", "No se pudieron cargar las ofertas."));
    }
}

async function cargarDetalle() {
    const contenedor = document.getElementById("detail-container");
    const parametros = new URLSearchParams(window.location.search);
    const id = parametros.get("id");
    const tipo = parametros.get("tipo");

    if (!id || !TIPOS_DETALLE.has(tipo)) {
        contenedor.replaceChildren(elemento("p", "No se ha especificado un recurso válido. Vuelve a la página principal.", "text-center"));
        return;
    }

    const endpoints = {
        hotel: `/api/hoteles/${encodeURIComponent(id)}`,
        vuelo: `/api/vuelos/${encodeURIComponent(id)}`,
        oferta: `/api/ofertas/${encodeURIComponent(id)}`
    };

    try {
        const recurso = await obtenerJSON(endpoints[tipo]);
        if (tipo === "hotel") crearFichaHotel(recurso);
        if (tipo === "vuelo") crearFichaVuelo(recurso);
        if (tipo === "oferta") crearFichaOferta(recurso);
    } catch (error) {
        console.error(`No se pudo cargar el detalle de ${tipo}:`, error);
        const mensaje = error.status === 404
            ? "No se encontró el recurso solicitado."
            : "No se pudo cargar la información. Comprueba que el servidor esté funcionando.";
        contenedor.replaceChildren(elemento("p", mensaje, "text-center"));
    }
}

document.addEventListener("DOMContentLoaded", () => {
    cargarDetalle();
    cargarSidebar();
});
