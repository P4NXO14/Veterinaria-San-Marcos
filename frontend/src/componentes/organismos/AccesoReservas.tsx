import type {ReactNode} from "react";
import type {Sesion} from "../../datos/usuarios";

interface AccesoReservasProps {
sesion: Sesion | null;
tipo: "cliente" | "personal";
children: ReactNode;
}

function AccesoReservas({sesion,tipo,children}: AccesoReservasProps) {
const tienePermiso = tipo === "cliente"
    ? sesion?.rol === "cliente"
    : sesion?.rol === "admin" || sesion?.rol === "recepcionista";

if (!tienePermiso) {
    return (
        <main className="contenedor-principal">
            <h1>Acceso restringido</h1>
            <p>No tienes permisos para acceder a esta seccion</p>
        </main>
    );
}

return <>{children}</>;
}

export default AccesoReservas;