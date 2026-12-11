# Veterinaria San Marcos - Evaluación Parcial 3

Aplicación web para la gestión de una clínica veterinaria mediante React, TypeScript, Spring Boot y MySQL

## 1. Tecnologías utilizadas

| Tecnología | Función |
|---|---|
| React, TypeScript y Vite | Desarrollo del frontend |
| Java 17 y Spring Boot 4 | Desarrollo de microservicios |
| Spring Security | Autenticación y permisos |
| Spring Data JPA | Persistencia de datos |
| MySQL 8 | Bases de datos |
| Flyway | Migraciones SQL |
| Swagger / OpenAPI | Documentación de API REST |
| Vitest y JUnit | Pruebas automatizadas |

## 2. Arquitectura

El proyecto contiene seis microservicios independientes, un frontend React y un servidor MySQL

| Componente | Puerto | Función |
|---|---|---|
| Frontend | 5173 | Interfaz web |
| Usuarios | 8081 | Cuentas, autenticación y roles |
| Reservas | 8082 | Gestión de citas veterinarias |
| Profesionales | 8083 | Veterinarios, técnicos y horarios |
| Contacto | 8084 | Mensajes de clientes |
| Servicios | 8085 | Catálogo y servicios destacados |
| Farmacia | 8086 | Productos, inventario y pedidos |
| MySQL | 3306 | Seis bases de datos |

Los roles del sistema son cliente, recepcionista y administrador

Cada microservicio utiliza su propia base de datos MySQL y sus tablas se administran mediante Flyway

## 3. Estructura del proyecto

```text
Veterinaria-San-Marcos-evaluacion-3-microservicios/
├── backend/
│   ├── usuarios/
│   ├── reservas/
│   ├── profesionales/
│   ├── contacto/
│   ├── servicios/
│   └── farmacia/
├── frontend/
│   ├── src/
│   └── public/
├── .gitignore
└── README.md
```

## 4. Instalación desde cero en otro computador

Estas instrucciones permiten descargar el proyecto directamente desde GitHub y ejecutarlo de forma local con Laragon

### Paso 1 - Instalar los requisitos

Se necesita lo siguiente

- Java 17 con JAVA_HOME configurado
- Node.js y npm compatibles con la versión de Vite del proyecto
- Laragon con MySQL 8
- Git para descargar el repositorio o descargar el ZIP desde GitHub
- Conexión a Internet durante la primera instalación de dependencias

No es necesario instalar Maven de forma independiente, ya que cada microservicio incluye Maven Wrapper

Enlaces de descarga

- Java: https://adoptium.net/
- Node.js: https://nodejs.org/
- Laragon: https://laragon.org/
- Git: https://git-scm.com/downloads

En PowerShell comprobar

```powershell
java -version
node -v
npm -v
git --version
```

### Paso 2 - Descargar el proyecto

Abrir PowerShell y ejecutar

```powershell
cd "$HOME\Downloads"
```

Descargar directamente la rama de Evaluación 3

```powershell
git clone --branch evaluacion-3-microservicios --single-branch https://github.com/P4NXO14/Veterinaria-San-Marcos.git Veterinaria-San-Marcos-evaluacion-3-microservicios
```

Entrar a la carpeta descargada

```powershell
cd Veterinaria-San-Marcos-evaluacion-3-microservicios
```

**Importante:** no clonar el repositorio dentro de otra copia del proyecto

Si se utiliza Download ZIP desde GitHub, extraerlo en una carpeta independiente y abrir PowerShell en la carpeta principal del proyecto

### Paso 3 - Iniciar MySQL en Laragon

Abrir Laragon, iniciar MySQL e ingresar a HeidiSQL

La configuración local de los seis microservicios utiliza localhost, puerto 3306, usuario root y contraseña vacía

Si la configuración de MySQL es diferente, ajustar las credenciales correspondientes en los archivos application.properties de cada microservicio

### Paso 4 - Crear las bases de datos

Ejecutar las siguientes instrucciones SQL desde HeidiSQL

```sql
CREATE DATABASE IF NOT EXISTS sanmarcos_usuarios;
CREATE DATABASE IF NOT EXISTS sanmarcos_reservas;
CREATE DATABASE IF NOT EXISTS sanmarcos_profesionales;
CREATE DATABASE IF NOT EXISTS sanmarcos_contacto;
CREATE DATABASE IF NOT EXISTS sanmarcos_servicios;
CREATE DATABASE IF NOT EXISTS sanmarcos_farmacia;
```

Flyway se encarga de crear las tablas, aplicar las migraciones e insertar los datos iniciales al iniciar cada microservicio

Si las bases de datos ya existen, no es necesario eliminarlas ni volver a crearlas

### Paso 5 - Iniciar los microservicios

Abrir una terminal PowerShell independiente para cada microservicio, comenzando desde la carpeta principal del proyecto

**Usuarios**

```powershell
cd backend\usuarios
.\mvnw.cmd spring-boot:run
```

**Reservas**

```powershell
cd backend\reservas
.\mvnw.cmd spring-boot:run
```

**Profesionales**

```powershell
cd backend\profesionales
.\mvnw.cmd spring-boot:run
```

**Contacto**

```powershell
cd backend\contacto
.\mvnw.cmd spring-boot:run
```

**Servicios**

```powershell
cd backend\servicios
.\mvnw.cmd spring-boot:run
```

**Farmacia**

```powershell
cd backend\farmacia
.\mvnw.cmd spring-boot:run
```

Mantener abiertas las seis terminales mientras se utiliza la aplicación

Los microservicios Spring Boot pueden necesitar unos segundos adicionales para completar su inicialización

### Paso 6 - Instalar e iniciar el frontend

Abrir una nueva terminal PowerShell desde la carpeta principal del proyecto

```powershell
cd frontend
npm ci
npm run dev
```

La primera instalación puede tardar varios minutos dependiendo del computador y la conexión a Internet

### Paso 7 - Abrir la aplicación

Ingresar en el navegador

http://localhost:5173

Mantener MySQL, los seis microservicios y el frontend en ejecución mientras se utiliza la aplicación

## 5. Cuentas de demostración

| Rol | Correo | Contraseña |
|---|---|---|
| Administrador | admin@sanmarcos.com | Admin123 |
| Recepcionista | personal@sanmarcos.com | Pers1234 |

Estas credenciales corresponden a la configuración académica de demostración

Las cuentas se generan automáticamente al iniciar el microservicio de Usuarios si todavía no existen

Los clientes pueden registrarse directamente desde la aplicación

Las contraseñas de demostración no deben utilizarse en producción

## 6. Swagger / OpenAPI

Los seis microservicios incorporan Springdoc OpenAPI para documentar sus operaciones REST mediante Swagger UI

### Direcciones de Swagger

| Microservicio | Swagger UI |
|---|---|
| Usuarios | http://localhost:8081/swagger-ui/index.html |
| Reservas | http://localhost:8082/swagger-ui/index.html |
| Profesionales | http://localhost:8083/swagger-ui/index.html |
| Contacto | http://localhost:8084/swagger-ui/index.html |
| Servicios | http://localhost:8085/swagger-ui/index.html |
| Farmacia | http://localhost:8086/swagger-ui/index.html |

Cada microservicio también permite consultar su documentación OpenAPI en formato JSON mediante

```text
http://localhost:PUERTO/v3/api-docs
```

Reemplazar `PUERTO` por el puerto correspondiente al microservicio

### Cómo utilizar Swagger

1. Abrir Swagger desde el navegador
2. Seleccionar el endpoint que se desea probar
3. Presionar `Try it out`
4. Completar los parámetros o el JSON solicitado
5. Presionar `Execute`
6. Revisar `Response code` y `Response body`

### Métodos HTTP utilizados

| Método | Función |
|---|---|
| GET | Consultar información |
| POST | Crear registros o ejecutar operaciones |
| PUT | Actualizar información |
| PATCH | Modificar parcialmente un registro |
| DELETE | Eliminar registros |

Las operaciones protegidas mantienen los permisos definidos mediante Spring Security

Los endpoints protegidos requieren un JWT mediante `Authorization: Bearer TOKEN`

1. Ejecutar `POST /api/usuarios/login-jwt` en Swagger de Usuarios con el correo y la contraseña de la cuenta correspondiente
2. Copiar el atributo `token` devuelto y pegarlo en `Authorize` (`bearerAuth`) del Swagger del microservicio que se desea utilizar, sin escribir el prefijo `Bearer`
3. Ejecutar la operación respetando los permisos del rol autenticado

El JWT vence en una hora. React conserva el token y su fecha de vencimiento en localStorage para mantener la sesión al recargar la página y no almacena la contraseña. Al cerrar sesión o vencer el token se debe volver a iniciar sesión. El token es accesible desde JavaScript, por lo que se debe prevenir XSS

Usuarios genera una clave de firma aleatoria al arrancar si no se configura `SANMARCOS_JWT_SECRET`. Para mantener la clave entre reinicios se puede configurar esa variable con una clave Base64 de al menos 32 bytes, sin subirla al repositorio. El resto de los microservicios valida el token consultando Usuarios. En producción se debe utilizar HTTPS

Las respuestas HTTP 401 o 403 pueden ser esperadas cuando no se proporcionan credenciales válidas o el usuario no dispone de los permisos necesarios

## 7. Comprobación rápida de las API

Con los microservicios funcionando ejecutar los siguientes comandos desde PowerShell

### Reservas

```powershell
curl.exe -i http://localhost:8082/api/citas/ocupaciones
```

### Profesionales

```powershell
curl.exe -i http://localhost:8083/api/profesionales
```

### Servicios destacados

```powershell
curl.exe -i http://localhost:8085/api/servicios/destacados
```

Los tres endpoints deben responder con HTTP 200

Si Reservas devuelve `[]`, significa que todavía no existen ocupaciones registradas

## 8. Errores frecuentes

| Error | Posible causa |
|---|---|
| Puerto en uso | Otro programa utiliza el puerto |
| MySQL no disponible | Laragon no ha iniciado MySQL o la conexión es incorrecta |
| MySQL 1044 | Faltan permisos sobre alguna base de datos |
| MySQL 1045 | Contraseña incorrecta |
| Empty reply from server | Spring Boot todavía está iniciando o se detuvo |
| HTTP 401 | Falta autenticación |
| HTTP 403 | El usuario no tiene permisos |
| HTTP 404 | Dirección o recurso inexistente |
| Vite no reconocido | Faltan dependencias locales, ejecutar npm ci en frontend |

Para revisar MySQL comprobar su estado en Laragon y la conexión desde HeidiSQL

Para revisar un microservicio específico consultar los registros de su terminal de PowerShell

## 9. Pruebas realizadas

Durante el desarrollo se realizaron las siguientes comprobaciones

- Compilación del frontend React
- 21 pruebas automatizadas del frontend aprobadas
- Pruebas de los seis microservicios
- Autenticación y permisos según rol
- Gestión de reservas veterinarias
- Consulta de profesionales
- Gestión de mensajes de contacto
- Catálogo de servicios
- Inventario y pedidos de farmacia
- Consultas HTTP de las API REST
- Migraciones Flyway
- Persistencia de datos en MySQL
- Integración de Swagger/OpenAPI en los seis microservicios

Las compras de farmacia son simuladas y no procesan pagos reales

### 9.1. Pruebas automatizadas del frontend

Para ejecutar estas pruebas se necesita Node.js y npm. Abrir PowerShell en la carpeta principal del proyecto y utilizar

```powershell
cd frontend
npm ci
npm run test:run
npm run test:coverage
npm run lint
npm run build
cd ..
```

- `npm run test:run`: ejecuta las 21 pruebas Vitest de los seis archivos de prueba
- `npm run test:coverage`: vuelve a ejecutar las pruebas y genera el reporte de cobertura
- `npm run lint`: comprueba el código mediante ESLint
- `npm run build`: comprueba TypeScript y genera la compilación de producción con Vite

El reporte HTML de cobertura se genera en `frontend/coverage/index.html`

### 9.2. Pruebas automatizadas de los seis microservicios

Para ejecutar las pruebas JUnit desde Windows se requiere Java 17 y Laragon con MySQL iniciado. Cada microservicio dispone de su propio Maven Wrapper (`mvnw.cmd`) y de sus clases de prueba en `src/test/java`

Todos los comandos se ejecutan desde PowerShell, comenzando en la carpeta principal del proyecto

#### Paso 1 - Iniciar MySQL

Iniciar MySQL desde Laragon y comprobar la conexión desde HeidiSQL

Las seis bases de datos deben existir antes de ejecutar las pruebas

#### Paso 2 - Configurar las credenciales

La configuración de conexión de cada microservicio se encuentra en su archivo `application.properties`

La configuración local utiliza

| Parámetro | Valor |
|---|---|
| Servidor | localhost |
| Puerto | 3306 |
| Usuario | root |
| Contraseña | Vacía |

Si MySQL utiliza credenciales diferentes, configurar las variables correspondientes o modificar los archivos application.properties

#### Paso 3 - Ejecutar las pruebas de cada microservicio

**Usuarios**

```powershell
cd backend\usuarios
.\mvnw.cmd clean verify
cd ..\..
```

**Reservas**

```powershell
cd backend\reservas
.\mvnw.cmd clean verify
cd ..\..
```

**Profesionales**

```powershell
cd backend\profesionales
.\mvnw.cmd clean verify
cd ..\..
```

**Contacto**

```powershell
cd backend\contacto
.\mvnw.cmd clean verify
cd ..\..
```

**Servicios**

```powershell
cd backend\servicios
.\mvnw.cmd clean verify
cd ..\..
```

**Farmacia**

```powershell
cd backend\farmacia
.\mvnw.cmd clean verify
cd ..\..
```

Cada comando `clean verify` compila el microservicio correspondiente y ejecuta sus pruebas JUnit

Si las pruebas terminan correctamente, Maven mostrará `BUILD SUCCESS` y los resultados de las pruebas ejecutadas

Los resultados detallados pueden consultarse en la carpeta `target/surefire-reports` de cada microservicio

Estas instrucciones permiten comprobar de forma independiente las pruebas automatizadas de Usuarios, Reservas, Profesionales, Contacto, Servicios y Farmacia

### 9.3. Comprobaciones de API REST, autenticación y permisos

Con la aplicación iniciada de forma local se pueden ejecutar las comprobaciones HTTP de la sección 7 y la siguiente consulta pública de Farmacia

```powershell
curl.exe -i http://localhost:8086/api/productos
```

Para comprobar que una operación administrativa está protegida

```powershell
curl.exe -i http://localhost:8081/api/usuarios/admin/usuarios
```

Sin token se espera `401 Unauthorized`. Obtener un token del administrador en Swagger de Usuarios (`POST /api/usuarios/login-jwt`) y reemplazar `TOKEN_JWT` por el token devuelto

```powershell
curl.exe -i -H "Authorization: Bearer TOKEN_JWT" http://localhost:8081/api/usuarios/admin/usuarios
```

Con una cuenta de administrador activa se espera `200 OK`. Un usuario autenticado sin el rol requerido debe obtener `403 Forbidden`. Los demás endpoints y sus JSON de solicitud se pueden comprobar mediante Swagger, usando las direcciones de la sección 6 y los permisos correspondientes

### 9.4. Integración con frontend y comprobación de persistencia

Iniciar MySQL desde Laragon, los seis microservicios y el frontend siguiendo las instrucciones de la sección 4

Abrir `http://localhost:5173` y comprobar manualmente los flujos de registro, inicio de sesión, reservas, contacto, servicios, inventario y farmacia según el rol. Las solicitudes REST se pueden revisar mediante Swagger o las herramientas de red del navegador

Para comprobar la persistencia, crear primero un registro de prueba, verificarlo desde la aplicación y comprobar su existencia en HeidiSQL

Detener el microservicio correspondiente mediante `Ctrl + C` y volver a iniciarlo

```powershell
.\mvnw.cmd spring-boot:run
```

Consultar nuevamente el mismo registro para verificar que se conservó en MySQL

No eliminar las bases de datos durante esta prueba

Las comprobaciones de integración, permisos y persistencia de este apartado son manuales; no corresponden a pruebas automatizadas adicionales de Vitest o JUnit

## 10. Repositorio

**GitHub:** https://github.com/P4NXO14/Veterinaria-San-Marcos

**Rama:** `evaluacion-3-microservicios`

**Autor:** Francisco Osorio