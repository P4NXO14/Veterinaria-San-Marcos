import {obtenerAutorizacionJwt,invalidarSesionJwt} from "./sesionJwt";

export interface MensajeContacto {
    id: number;
    nombre: string;
    correo: string;
    comentario: string;
    correoCuenta: string;
    fechaEnvio: string;
    estado: string;
    respuesta: string;
    respondidoPor: string;
    fechaRespuesta: string | null;
}

interface ContactoApi {
    id: number;
    nombreCompleto: string;
    correo: string;
    correoCuenta: string | null;
    mensaje: string;
    fechaCreacion: string;
    estado: string;
    respuesta: string | null;
    respondidoPor: string | null;
    fechaRespuesta: string | null;
}

type NuevoMensaje = Pick<MensajeContacto,"nombre" | "correo" | "comentario">;

const API_URL = "http://localhost:8084/api/contactos";

function convertirMensaje(contacto: ContactoApi): MensajeContacto {
    return {
        id: contacto.id,
        nombre: contacto.nombreCompleto,
        correo: contacto.correo,
        comentario: contacto.mensaje,
        correoCuenta: contacto.correoCuenta ?? "",
        fechaEnvio: contacto.fechaCreacion,
        estado: contacto.estado,
        respuesta: contacto.respuesta ?? "",
        respondidoPor: contacto.respondidoPor ?? "",
        fechaRespuesta: contacto.fechaRespuesta ?? null
    };
}

async function verificarRespuesta(respuesta: Response): Promise<void> {
    if (respuesta.ok) {
        return;
    }

    if (respuesta.status === 401) {
        invalidarSesionJwt();
        throw new Error("Tu sesion ha expirado, vuelve a iniciar sesion");
    }

    const mensajes: Record<number,string> = {
        400: "Los datos enviados no son validos",
        401: "Credenciales invalidas",
        403: "No tienes permisos para realizar esta operacion",
        404: "El mensaje solicitado no existe",
        500: "Ocurrio un error interno en Contacto",
        503: "El microservicio Usuarios no esta disponible"
    };

    throw new Error(mensajes[respuesta.status] ?? `Error HTTP ${respuesta.status}`);
}

export async function obtenerMensajesContacto(): Promise<MensajeContacto[]> {
    const respuesta = await fetch(API_URL,{
        headers: {
            Authorization: obtenerAutorizacionJwt()
        },
        cache: "no-store"
    });

    await verificarRespuesta(respuesta);

    const contactos = await respuesta.json() as ContactoApi[];

    return contactos.map(convertirMensaje);
}

export async function obtenerMisMensajesContacto(): Promise<MensajeContacto[]> {
    const respuesta = await fetch(`${API_URL}/mis-mensajes`,{
        headers: {
            Authorization: obtenerAutorizacionJwt()
        },
        cache: "no-store"
    });

    await verificarRespuesta(respuesta);

    const contactos = await respuesta.json() as ContactoApi[];

    return contactos.map(convertirMensaje);
}

export async function guardarMensajeContacto(datos: NuevoMensaje): Promise<MensajeContacto> {
    const respuesta = await fetch(API_URL,{
        method: "POST",
        headers: {
            "Content-Type": "application/json",
            Authorization: obtenerAutorizacionJwt()
        },
        body: JSON.stringify({
            nombreCompleto: datos.nombre,
            correo: datos.correo,
            mensaje: datos.comentario
        })
    });

    await verificarRespuesta(respuesta);

    return convertirMensaje(await respuesta.json() as ContactoApi);
}

export async function atenderMensajeContacto(id: number): Promise<MensajeContacto> {
    const respuesta = await fetch(`${API_URL}/${id}`,{
        method: "PUT",
        headers: {
            Authorization: obtenerAutorizacionJwt()
        }
    });

    await verificarRespuesta(respuesta);

    return convertirMensaje(await respuesta.json() as ContactoApi);
}

export async function responderMensajeContacto(id: number,texto: string): Promise<MensajeContacto> {
    const respuesta = await fetch(`${API_URL}/${id}/respuesta`,{
        method: "PUT",
        headers: {
            "Content-Type": "application/json",
            Authorization: obtenerAutorizacionJwt()
        },
        body: JSON.stringify({
            respuesta: texto
        })
    });

    await verificarRespuesta(respuesta);

    return convertirMensaje(await respuesta.json() as ContactoApi);
}

export async function eliminarMensajeContacto(id: number): Promise<void> {
    const respuesta = await fetch(`${API_URL}/${id}`,{
        method: "DELETE",
        headers: {
            Authorization: obtenerAutorizacionJwt()
        }
    });

    await verificarRespuesta(respuesta);
}