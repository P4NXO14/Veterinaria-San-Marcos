import {obtenerAutorizacionJwt,invalidarSesionJwt} from "./sesionJwt";
export interface ProductoServidor {
id: string;
nombre: string;
categoria: string;
precio: number;
precioAnterior: number | null;
stock: number;
imagen: string;
requiereReceta: boolean;
}

export interface ProductoPedido {
id: string;
cantidad: number;
}

export interface DetallePedidoServidor {
id: number;
productoId: string;
productoNombre: string;
precioUnitario: number;
cantidad: number;
subtotal: number;
}

export interface PedidoServidor {
id: number;
clienteCorreo: string;
fecha: string;
estado: string;
total: number;
detalles: DetallePedidoServidor[];
}

const URL_FARMACIA = "http://localhost:8086/api";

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
    403: "No tienes permisos para realizar esta operacion",
    404: "El registro solicitado no existe",
    405: "La operacion solicitada no esta permitida",
    409: "La operacion genera un conflicto con los datos existentes",
    500: "Ocurrio un error interno en el servidor",
    503: "Uno de los microservicios necesarios no esta disponible"
};

throw new Error(
    mensajes[respuesta.status] || `Error HTTP ${respuesta.status}`
);
}

export async function obtenerProductosServidor(): Promise<ProductoServidor[]> {
const respuesta = await fetch(`${URL_FARMACIA}/productos`,{
    cache: "no-store"
});

await verificarRespuesta(respuesta);

return (await respuesta.json()) as ProductoServidor[];
}

export async function obtenerProductoServidor(id: string): Promise<ProductoServidor> {
const respuesta = await fetch(
    `${URL_FARMACIA}/productos/${encodeURIComponent(id)}`
);

await verificarRespuesta(respuesta);

return (await respuesta.json()) as ProductoServidor;
}

export async function crearProductoServidor(
producto: ProductoServidor
): Promise<ProductoServidor> {
const respuesta = await fetch(`${URL_FARMACIA}/productos`,{
    method: "POST",
    headers: {
    "Content-Type": "application/json",
    Authorization: obtenerAutorizacionJwt()
    },
    body: JSON.stringify(producto)
});

await verificarRespuesta(respuesta);

return (await respuesta.json()) as ProductoServidor;
}

export async function actualizarProductoServidor(
id: string,
producto: ProductoServidor
): Promise<ProductoServidor> {
const respuesta = await fetch(
    `${URL_FARMACIA}/productos/${encodeURIComponent(id)}`,{
    method: "PUT",
    headers: {
        "Content-Type": "application/json",
        Authorization: obtenerAutorizacionJwt()
    },
    body: JSON.stringify(producto)
    }
);

await verificarRespuesta(respuesta);

return (await respuesta.json()) as ProductoServidor;
}

export async function eliminarProductoServidor(
id: string
): Promise<void> {
const respuesta = await fetch(
    `${URL_FARMACIA}/productos/${encodeURIComponent(id)}`,{
    method: "DELETE",
    headers: {
        Authorization: obtenerAutorizacionJwt()
    }
    }
);

await verificarRespuesta(respuesta);
}

export async function crearPedidoServidor(
productos: ProductoPedido[]
): Promise<PedidoServidor> {
const respuesta = await fetch(`${URL_FARMACIA}/pedidos`,{
    method: "POST",
    headers: {
    "Content-Type": "application/json",
    Authorization: obtenerAutorizacionJwt()
    },
    body: JSON.stringify({productos})
});

await verificarRespuesta(respuesta);

return (await respuesta.json()) as PedidoServidor;
}

export async function obtenerMisPedidosServidor(): Promise<PedidoServidor[]> {
const respuesta = await fetch(`${URL_FARMACIA}/pedidos/mis-pedidos`,{
    headers: {
    Authorization: obtenerAutorizacionJwt()
    },
    cache: "no-store"
});

await verificarRespuesta(respuesta);

return (await respuesta.json()) as PedidoServidor[];
}

export async function obtenerTodosPedidosServidor(): Promise<PedidoServidor[]> {
const respuesta = await fetch(`${URL_FARMACIA}/pedidos`,{
    headers: {
    Authorization: obtenerAutorizacionJwt()
    },
    cache: "no-store"
});

await verificarRespuesta(respuesta);

return (await respuesta.json()) as PedidoServidor[];
}