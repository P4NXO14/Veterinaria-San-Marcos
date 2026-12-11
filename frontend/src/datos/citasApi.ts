import {obtenerAutorizacionJwt,invalidarSesionJwt} from "./sesionJwt";

export interface CitaServidor {
    id: number;
    propietario: string;
    propietarioNombre: string;
    servicio: string;
    profesional: string;
    mascota: string;
    especie: string;
    motivo: string;
    fecha: string;
    hora: string;
    estado: string;
    fechaPropuesta: string;
    horaPropuesta: string;
}

export type NuevaCita = Omit<CitaServidor,"id" | "estado" | "fechaPropuesta" | "horaPropuesta">;

interface OcupacionServidor {
    servicio: string;
    profesional: string;
    fecha: string;
    hora: string;
    estado: string;
    fechaPropuesta: string;
    horaPropuesta: string;
}

interface SesionGuardada {
    correo: string;
    rol: string;
}

const URL_CITAS = "http://localhost:8082/api/citas";
function obtenerSesion(): SesionGuardada | null {
    const datos = localStorage.getItem("sesionSanMarcos");

    if (!datos) {
        return null;
    }

    try {
        const sesion = JSON.parse(datos) as SesionGuardada;
        return sesion.correo && sesion.rol ? sesion : null;
    } catch {
        return null;
    }
}

async function verificarRespuesta(respuesta: Response): Promise<void> {
    if (respuesta.ok) {
        return;
    }

    if (respuesta.status === 401) {
        invalidarSesionJwt();
    }

    const mensajes: Record<number,string> = {
        400: "Los datos de la cita no son validos",
        401: "Tu sesion ha expirado, vuelve a iniciar sesion",
        403: "No tienes permisos para realizar esta operacion",
        404: "La cita solicitada ya no existe",
        409: "Existe un conflicto de horario o el estado de la cita cambio, actualiza el listado",
        500: "Ocurrio un error interno en Reservas",
        503: "Usuarios o un microservicio necesario para Reservas no esta disponible"
    };

    throw new Error(mensajes[respuesta.status] || `Error HTTP ${respuesta.status} al consultar Reservas`);
}

export async function obtenerTodasCitasServidor(): Promise<CitaServidor[]> {
    const sesion = obtenerSesion();
    const esPersonal = sesion?.rol === "admin" || sesion?.rol === "recepcionista";

    if (esPersonal) {
        const respuesta = await fetch(URL_CITAS,{
            headers: {Authorization: obtenerAutorizacionJwt()},
            cache: "no-store"
        });

        await verificarRespuesta(respuesta);
        return (await respuesta.json()) as CitaServidor[];
    }

    const respuesta = await fetch(`${URL_CITAS}/ocupaciones`,{cache: "no-store"});
    await verificarRespuesta(respuesta);
    const ocupaciones = (await respuesta.json()) as OcupacionServidor[];

    return ocupaciones.map((ocupacion,indice) => ({
        ...ocupacion,
        id: -(indice + 1),
        propietario: "",
        propietarioNombre: "",
        mascota: "",
        especie: "",
        motivo: ""
    }));
}

export async function obtenerCitasServidor(propietario: string): Promise<CitaServidor[]> {
    const respuesta = await fetch(`${URL_CITAS}?propietario=${encodeURIComponent(propietario)}`,{
        headers: {Authorization: obtenerAutorizacionJwt()},
        cache: "no-store"
    });

    await verificarRespuesta(respuesta);
    return (await respuesta.json()) as CitaServidor[];
}

export async function crearCitaServidor(cita: NuevaCita): Promise<CitaServidor> {
    const respuesta = await fetch(URL_CITAS,{
        method: "POST",
        headers: {
            "Content-Type": "application/json",
            Authorization: obtenerAutorizacionJwt()
        },
        body: JSON.stringify(cita)
    });

    await verificarRespuesta(respuesta);
    return (await respuesta.json()) as CitaServidor;
}

export async function actualizarCitaServidor(id: number,cita: CitaServidor): Promise<CitaServidor> {
    const respuesta = await fetch(`${URL_CITAS}/${id}`,{
        method: "PUT",
        headers: {
            "Content-Type": "application/json",
            Authorization: obtenerAutorizacionJwt()
        },
        body: JSON.stringify(cita)
    });

    await verificarRespuesta(respuesta);
    return (await respuesta.json()) as CitaServidor;
}

export async function eliminarCitaServidor(id: number): Promise<void> {
    const respuesta = await fetch(`${URL_CITAS}/${id}`,{
        method: "DELETE",
        headers: {Authorization: obtenerAutorizacionJwt()}
    });

    await verificarRespuesta(respuesta);
}