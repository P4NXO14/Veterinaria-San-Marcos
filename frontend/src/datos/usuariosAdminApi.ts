import {obtenerAutorizacionJwt,invalidarSesionJwt} from "./sesionJwt";
import type {DatosEdicionPersonal,DatosNuevoPersonal} from "./usuarios";

export interface UsuarioAdministracion {
id: number;
rut: string;
nombre: string;
apellidos: string;
correo: string;
direccion: string;
rol: string;
activo: boolean;
}

const API_URL = "http://localhost:8081/api/usuarios/admin";

async function verificarRespuesta(respuesta: Response): Promise<void> {
if (respuesta.ok) {
    return;
}

if (respuesta.status === 401) {
    invalidarSesionJwt();
}

const mensajes: Record<number,string> = {
    400: "Los datos enviados no son validos",
    401: "Tu sesion ha expirado, vuelve a iniciar sesion",
    403: "Esta cuenta no tiene permisos de administrador",
    404: "El usuario solicitado no existe",
    409: "El RUT o correo ya se encuentra registrado",
    500: "Ocurrio un error interno en Usuarios",
    503: "El microservicio Usuarios no esta disponible"
};

throw new Error(mensajes[respuesta.status] || `Error HTTP ${respuesta.status}`);
}

export async function listarUsuariosAdministrador(): Promise<UsuarioAdministracion[]> {
const respuesta = await fetch(`${API_URL}/usuarios`,{
    headers: {Authorization: obtenerAutorizacionJwt()},
    cache: "no-store"
});

await verificarRespuesta(respuesta);
return (await respuesta.json()) as UsuarioAdministracion[];
}

export async function crearPersonalAdministrador(datos: DatosNuevoPersonal): Promise<UsuarioAdministracion> {
const respuesta = await fetch(`${API_URL}/personal`,{
    method: "POST",
    headers: {
    "Content-Type": "application/json",
    Authorization: obtenerAutorizacionJwt()
    },
    body: JSON.stringify(datos)
});

await verificarRespuesta(respuesta);
return (await respuesta.json()) as UsuarioAdministracion;
}

export async function editarPersonalAdministrador(id: number,datos: DatosEdicionPersonal): Promise<UsuarioAdministracion> {
const respuesta = await fetch(`${API_URL}/personal/${id}`,{
    method: "PUT",
    headers: {
    "Content-Type": "application/json",
    Authorization: obtenerAutorizacionJwt()
    },
    body: JSON.stringify(datos)
});

await verificarRespuesta(respuesta);
return (await respuesta.json()) as UsuarioAdministracion;
}

export async function cambiarEstadoPersonalAdministrador(id: number,activo: boolean): Promise<UsuarioAdministracion> {
const respuesta = await fetch(`${API_URL}/personal/${id}/estado`,{
    method: "PATCH",
    headers: {
    "Content-Type": "application/json",
    Authorization: obtenerAutorizacionJwt()
    },
    body: JSON.stringify({activo})
});

await verificarRespuesta(respuesta);
return (await respuesta.json()) as UsuarioAdministracion;
}

export async function eliminarClienteAdministrador(id: number): Promise<void> {
const respuesta = await fetch(`${API_URL}/clientes/${id}`,{
    method: "DELETE",
    headers: {Authorization: obtenerAutorizacionJwt()}
});

await verificarRespuesta(respuesta);
}

export async function eliminarPersonalAdministrador(id: number): Promise<void> {
const respuesta = await fetch(`${API_URL}/personal/${id}`,{
    method: "DELETE",
    headers: {Authorization: obtenerAutorizacionJwt()}
});

await verificarRespuesta(respuesta);
}