import {useEffect,useState} from "react";
import {useNavigate} from "react-router-dom";
import FormularioContacto from "../componentes/organismos/FormularioContacto";
import {obtenerMisMensajesContacto} from "../datos/mensajesContacto";
import type {MensajeContacto} from "../datos/mensajesContacto";
import type {Sesion} from "../datos/usuarios";

interface ContactoProps {
  sesion: Sesion | null;
}

function Contacto({sesion}: ContactoProps) {
  const navigate = useNavigate();

  const [mensajes,setMensajes] = useState<MensajeContacto[]>([]);
  const [cargando,setCargando] = useState(true);
  const [error,setError] = useState("");
  const [actualizacion,setActualizacion] = useState(0);

  const correo = sesion?.rol === "cliente" ? sesion.correo : null;

  useEffect(() => {
    if (!sesion) {
      navigate("/login",{
        replace: true,
        state: {
          destino: "/contacto"
        }
      });
    }
  },[sesion,navigate]);

  useEffect(() => {
    if (!correo) {
      setMensajes([]);
      return;
    }

    let activo = true;

    setCargando(true);
    setError("");
    setMensajes([]);

    obtenerMisMensajesContacto()
      .then((datos) => {
        if (activo) {
          setMensajes(datos);
        }
      })
      .catch((error: unknown) => {
        if (activo) {
          setError(
            error instanceof Error
              ? error.message
              : "No se pudieron consultar tus mensajes"
          );
        }
      })
      .finally(() => {
        if (activo) {
          setCargando(false);
        }
      });

    return () => {
      activo = false;
    };
  },[correo,actualizacion]);

  function actualizarMensajes() {
    setActualizacion((anterior) => anterior + 1);
  }

  if (!sesion) {
    return null;
  }

  if (sesion.rol !== "cliente") {
    return (
      <main className="contenedor-principal">
        <h1>Acceso restringido</h1>

        <p>
          Esta seccion esta disponible solamente para los clientes de la veterinaria
        </p>
      </main>
    );
  }

  return (
    <main className="contenedor-formulario">
      <section>
        <h1>Envianos tu consulta</h1>

        <FormularioContacto
          key={sesion.correo}
          sesion={sesion}
          onMensajeEnviado={actualizarMensajes}
        />
      </section>

      <section className="seccion-separada contacto-consultas">
        <h2>Mis consultas y respuestas</h2>

        <p>
          Consulta los mensajes enviados desde tu cuenta y las respuestas de la veterinaria
        </p>

        <button
          type="button"
          className="btn-principal"
          disabled={cargando}
          onClick={actualizarMensajes}
        >
          {cargando ? "Consultando mensajes" : "Actualizar mensajes"}
        </button>

        {error && (
          <p
            className="mensaje-formulario mensaje-error"
            role="alert"
          >
            {error}
          </p>
        )}

        {!cargando && !error && mensajes.length === 0 && (
          <p>No tienes mensajes registrados</p>
        )}

        {mensajes.map((mensaje) => (
          <article
            className="cita-item"
            key={mensaje.id}
          >
            <p>
              <strong>Fecha de envio:</strong>{" "}
              {new Date(mensaje.fechaEnvio).toLocaleString("es-CL")}
            </p>

            <p>
              <strong>Consulta:</strong> {mensaje.comentario}
            </p>

            <p>
              <strong>Estado:</strong> {mensaje.estado}
            </p>

            {mensaje.respuesta ? (
              <>
                <p>
                  <strong>Respuesta de la veterinaria:</strong>{" "}
                  {mensaje.respuesta}
                </p>

                {mensaje.fechaRespuesta && (
                  <p>
                    <strong>Fecha de respuesta:</strong>{" "}
                    {new Date(mensaje.fechaRespuesta).toLocaleString("es-CL")}
                  </p>
                )}
              </>
            ) : (
              <p>Aun no hay una respuesta registrada</p>
            )}
          </article>
        ))}
      </section>
    </main>
  );
}

export default Contacto;