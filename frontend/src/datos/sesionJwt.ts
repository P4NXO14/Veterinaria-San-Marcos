const CLAVE_SESION_JWT = "sesionJwtSanMarcos";
let token: string | null = null;
let vencimiento = 0;
let temporizador: ReturnType<typeof setTimeout> | null = null;

function programarVencimiento(): void {
    if (temporizador !== null) {
        clearTimeout(temporizador);
    }

    temporizador = setTimeout(() => {
        invalidarSesionJwt();
    },Math.max(0,vencimiento - Date.now()));
}

function restaurarSesionJwt(): void {
    const datos = localStorage.getItem(CLAVE_SESION_JWT);

    if (!datos) {
        return;
    }

    try {
        const sesion = JSON.parse(datos) as {token: string; vencimiento: number};

        if (typeof sesion.token !== "string" || !sesion.token || !Number.isFinite(sesion.vencimiento) || sesion.vencimiento <= Date.now()) {
            limpiarSesionJwt();
            return;
        }

        token = sesion.token;
        vencimiento = sesion.vencimiento;
        programarVencimiento();
    } catch {
        limpiarSesionJwt();
    }
}

export function guardarSesionJwt(nuevoToken: string,expiraEn: number): void {
    limpiarSesionJwt();

    token = nuevoToken;
    vencimiento = Date.now() + expiraEn * 1000;
    localStorage.setItem(CLAVE_SESION_JWT,JSON.stringify({token,vencimiento}));
    programarVencimiento();
}

export function limpiarSesionJwt(): void {
    token = null;
    vencimiento = 0;
    localStorage.removeItem(CLAVE_SESION_JWT);

    if (temporizador !== null) {
        clearTimeout(temporizador);
        temporizador = null;
    }
}

export function invalidarSesionJwt(): void {
    limpiarSesionJwt();
    window.dispatchEvent(new Event("sesionJwtInvalida"));
}

export function tieneSesionJwt(): boolean {
    return token !== null && Date.now() < vencimiento;
}

export function obtenerAutorizacionJwt(): string {
    if (!tieneSesionJwt()) {
        invalidarSesionJwt();
        throw new Error("Tu sesion ha expirado, vuelve a iniciar sesion");
    }

    return `Bearer ${token}`;
}

restaurarSesionJwt();