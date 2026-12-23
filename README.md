<div align="center">

# La Cafetalera - API REST

**Backend del e-commerce La Cafetalera: catalogo de cafe colombiano de origen, autenticacion JWT, gestion de inventario y pedidos.**

![Java](https://img.shields.io/badge/Java-17-ED8B00?logo=openjdk&logoColor=white)
![Spring Boot](https://img.shields.io/badge/Spring%20Boot-3.3.5-6DB33F?logo=springboot&logoColor=white)
![Spring Security](https://img.shields.io/badge/Spring%20Security-JWT-6DB33F?logo=springsecurity&logoColor=white)
![MySQL](https://img.shields.io/badge/MySQL%20%7C%20PostgreSQL%20%7C%20H2-4479A1?logo=mysql&logoColor=white)
![Docker](https://img.shields.io/badge/Docker-multi--stage-2496ED?logo=docker&logoColor=white)
![CI](https://github.com/SebastianHernandezDev/LaCafetaleraBackend/actions/workflows/ci.yml/badge.svg)

[Demo](https://lacafetalera.vercel.app) | [Swagger](https://lacafetalera-api.onrender.com/swagger-ui.html) | [Frontend](https://github.com/SebastianHernandezDev/LaCafetalera) | [API](#referencia-de-la-api) | [Ejecucion local](#ejecucion-local) | [Despliegue](#despliegue-gratuito)

</div>

---

## Tabla de contenido

1. [Contexto](#contexto)
2. [Demo](#demo)
3. [Funcionalidades](#funcionalidades)
4. [Stack tecnologico](#stack-tecnologico)
5. [Arquitectura](#arquitectura)
6. [Modelo de datos](#modelo-de-datos)
7. [Seguridad](#seguridad)
8. [Referencia de la API](#referencia-de-la-api)
9. [Configuracion](#configuracion)
10. [Ejecucion local](#ejecucion-local)
11. [Pruebas](#pruebas)
12. [Despliegue gratuito](#despliegue-gratuito)
13. [Estructura del proyecto](#estructura-del-proyecto)
14. [Decisiones tecnicas](#decisiones-tecnicas)
15. [Trabajo futuro](#trabajo-futuro)
16. [Equipo y metodologia](#equipo-y-metodologia)

---

## Contexto

La Cafetalera es un e-commerce pensado para productores colombianos de cafe que buscan construir una marca de origen propia y vender directamente al consumidor, sin intermediarios que reduzcan el valor del grano.

El sistema esta dividido en dos repositorios:

| Repositorio | Contenido |
|---|---|
| [LaCafetaleraBackend](https://github.com/SebastianHernandezDev/LaCafetaleraBackend) | API REST (este repositorio) |
| [LaCafetalera](https://github.com/SebastianHernandezDev/LaCafetalera) | Cliente web estatico (HTML, CSS, JavaScript, Bootstrap) |

---

## Demo

| Recurso | URL |
|---|---|
| Aplicacion web | [https://lacafetalera.vercel.app](https://lacafetalera.vercel.app) |
| API | [https://lacafetalera-api.onrender.com](https://lacafetalera-api.onrender.com) |
| Documentacion interactiva (Swagger UI) | [https://lacafetalera-api.onrender.com/swagger-ui.html](https://lacafetalera-api.onrender.com/swagger-ui.html) |
| Health check | [https://lacafetalera-api.onrender.com/actuator/health](https://lacafetalera-api.onrender.com/actuator/health) |


**Cuentas de demostracion** (se crean automaticamente al iniciar la API):

| Rol | Correo | Contrasena |
|---|---|---|
| Administrador | `admin@lacafetalera.com` | `Admin123*` |
| Cliente | `cliente@lacafetalera.com` | `Cliente123*` |

La pantalla de inicio de sesion incluye botones para ingresar con cada cuenta sin escribir credenciales.

> El backend corre en un plan gratuito que se suspende tras 15 minutos sin trafico. La primera peticion despues de una pausa puede tardar entre 30 y 60 segundos.

**Recorrido sugerido para quien revisa el proyecto**

1. Abrir el catalogo sin iniciar sesion: los productos se cargan desde la API.
2. Ingresar como cliente, agregar productos al carrito y confirmar el pedido.
3. Revisar la factura generada a partir del pedido almacenado y descargarla en PDF.
4. Ingresar como administrador: crear una categoria y un producto, revisar el inventario y ver el pedido recien creado en la seccion de pedidos.
5. Explorar la API en Swagger UI usando el boton *Authorize* con el token obtenido en `POST /auth/login`.

---

## Funcionalidades

**Clientes**
- Registro con validacion de datos y contrasena robusta.
- Inicio de sesion con JWT.
- Consulta publica del catalogo y categorias.
- Creacion de pedidos con multiples productos en una sola transaccion.
- Consulta de pedidos propios y factura.

**Administradores**
- CRUD de productos y categorias.
- Consulta de todos los pedidos y cancelacion con devolucion de stock.
- Administracion de usuarios: listado, habilitar o deshabilitar y eliminar clientes.

**Reglas de negocio**
- El total y los subtotales se calculan en el servidor con el precio vigente; el precio unitario queda congelado en cada linea del pedido.
- Se valida y descuenta stock con bloqueo pesimista para evitar sobreventa en compras simultaneas.
- Un producto con ventas no se elimina fisicamente: se aplica borrado logico para conservar el historial.
- Una categoria con productos activos no puede eliminarse.

**Operacion**
- Documentacion OpenAPI con Swagger UI.
- Health check con Spring Boot Actuator.
- Respuestas de error JSON uniformes.
- Datos iniciales (usuarios, categorias y diez productos) para que la aplicacion sea usable desde el primer arranque.
- Imagen Docker multi-etapa, usuario sin privilegios y limites de memoria para planes gratuitos.
- Integracion continua con GitHub Actions (compilacion, pruebas y construccion de la imagen).

---

## Stack tecnologico

| Capa | Tecnologia |
|---|---|
| Lenguaje | Java 17 |
| Framework | Spring Boot 3.3.5 (Web, Data JPA, Security, Validation, Actuator) |
| Persistencia | Hibernate 6 / JPA |
| Bases de datos | MySQL 8, PostgreSQL o H2 en memoria (seleccion automatica segun `DB_URL`) |
| Seguridad | Spring Security 6, JWT (jjwt 0.12, HMAC-SHA), BCrypt |
| Documentacion | springdoc-openapi 2.6 (Swagger UI) |
| Pruebas | JUnit 5, Spring Boot Test, MockMvc |
| Build | Maven (wrapper incluido) |
| Contenedores | Docker, Docker Compose |
| CI | GitHub Actions |
| Hosting sugerido | Render (API), Vercel o Netlify (frontend), Neon o Aiven (base de datos) |

---

## Arquitectura

Arquitectura en capas con separacion entre el contrato HTTP (DTO) y el modelo de persistencia (entidades).

```mermaid
flowchart LR
    U[Navegador] -->|HTTPS| FE[Frontend estatico<br/>Vercel / Netlify]
    FE -->|fetch + Bearer JWT| SEC
    subgraph API [API Spring Boot - Render]
        SEC[SecurityFilterChain<br/>CORS + JwtAuthenticationFilter] --> CT[Controllers]
        CT --> SV[Services<br/>reglas de negocio y transacciones]
        SV --> RP[Repositories<br/>Spring Data JPA]
        CT -. DTO .- SV
        EH[GlobalExceptionHandler] -.-> CT
    end
    RP --> DB[(MySQL / PostgreSQL / H2)]
```

| Paquete | Responsabilidad |
|---|---|
| `controllers` | Endpoints REST. Reciben DTO validados y devuelven DTO de respuesta. |
| `services` | Logica de negocio, transacciones, calculo de totales, control de stock y reglas de autorizacion por propietario. |
| `repositories` | Interfaces Spring Data JPA con consultas derivadas, `@EntityGraph` y bloqueo pesimista. |
| `models` | Entidades JPA y enumeracion `Rol`. |
| `DTO` | Records de entrada (con Bean Validation) y de salida. Nunca se serializan entidades. |
| `security` | Configuracion de Spring Security, emision y validacion de JWT, filtro de autenticacion, `UserDetailsService`. |
| `exceptions` | Excepciones de dominio y manejador global de errores. |
| `config` | OpenAPI y carga de datos iniciales. |

### Flujo de compra

```mermaid
sequenceDiagram
    participant C as Cliente
    participant F as Frontend
    participant A as API
    participant D as Base de datos
    C->>F: Confirmar carrito
    F->>A: POST /pedidos {items} + Bearer JWT
    A->>A: Validar token y DTO
    A->>D: SELECT producto FOR UPDATE (por item)
    A->>A: Verificar stock, descontar, calcular subtotales
    A->>D: INSERT pedido + detalle (una transaccion)
    A-->>F: 201 PedidoResponse
    F->>A: GET /pedidos/{id}
    A-->>F: Pedido con lineas y total
    F-->>C: Factura (descarga PDF)
```

---

## Modelo de datos

```mermaid
erDiagram
    USUARIO ||--o{ PEDIDO : realiza
    PEDIDO ||--|{ DETALLE_PEDIDO : contiene
    PRODUCTO ||--o{ DETALLE_PEDIDO : aparece_en
    CATEGORIA ||--o{ PRODUCTO : agrupa

    USUARIO {
        bigint id_usuario PK
        varchar nombre
        varchar apellido
        varchar telefono
        varchar email UK
        varchar contrasena "hash BCrypt"
        boolean habilitado
        varchar rol "ADMIN | CLIENTE"
    }
    PEDIDO {
        bigint id_pedido PK
        bigint id_usuario FK
        timestamp fecha_pedido
        bigint total
    }
    DETALLE_PEDIDO {
        bigint id_detalle_pedido PK
        bigint id_pedido FK
        bigint id_producto FK
        int cantidad
        bigint precio_unitario "precio al momento de la compra"
        bigint subtotal
    }
    PRODUCTO {
        bigint id_producto PK
        bigint id_categoria FK
        varchar nombre
        bigint precio_unitario
        int stock
        text descripcion
        text imagen "URL o data URL"
        boolean eliminado "borrado logico"
    }
    CATEGORIA {
        bigint id_categoria PK
        varchar nombre
    }
```

Los importes se almacenan como enteros en pesos colombianos (COP). El esquema lo administra Hibernate (`ddl-auto=update`); las columnas nuevas son compatibles con bases de datos existentes.

---

## Seguridad

| Aspecto | Implementacion |
|---|---|
| Autenticacion | JWT firmado con HMAC-SHA. Clave tomada de `JWT_SECRET` (minimo 32 caracteres); si falta, se genera una clave aleatoria en memoria. |
| Expiracion | Configurable con `JWT_EXPIRATION_MINUTES` (120 por defecto). El frontend descarta tokens vencidos y redirige al login ante un 401. |
| Contrasenas | BCrypt. Politica en el registro: 8 a 72 caracteres con mayuscula, minuscula, numero y caracter especial. |
| Autorizacion | Roles `ADMIN` y `CLIENTE` almacenados en base de datos y aplicados por ruta y por metodo (`@PreAuthorize`). |
| Propiedad de recursos | Un cliente solo puede consultar sus propios pedidos; para pedidos ajenos la API responde 404 y no revela su existencia. |
| Exposicion de datos | Respuestas basadas en DTO: el hash de la contrasena nunca sale de la API. |
| Validacion | Bean Validation en todos los cuerpos de entrada; errores 400 con detalle por campo. |
| Sesion | Stateless. Sin cookies, sin CSRF aplicable, sin estado en servidor. |
| CORS | Origenes permitidos configurables con `CORS_ALLOWED_ORIGINS` (admite patrones). |
| Errores | Respuestas JSON uniformes; nunca se exponen trazas ni mensajes internos. |
| Cuentas protegidas | Un administrador no puede eliminarse ni deshabilitarse a si mismo ni a otro administrador desde la API. |
| Contenedor | La imagen se ejecuta con un usuario sin privilegios. |

### Matriz de acceso

| Recurso | Anonimo | Cliente | Administrador |
|---|---|---|---|
| `POST /auth/register`, `POST /auth/login` | Si | Si | Si |
| `GET /productos`, `GET /categorias` | Si | Si | Si |
| `GET /auth/me` | No | Si | Si |
| `POST /pedidos`, `GET /pedidos/mis-pedidos` | No | Si | Si |
| `GET /pedidos/{id}` | No | Solo propios | Todos |
| Escritura de productos y categorias | No | No | Si |
| `GET /pedidos`, `DELETE /pedidos/{id}` | No | No | Si |
| `/usuarios/**` | No | No | Si |

---

## Referencia de la API

La referencia completa y ejecutable esta disponible en `/swagger-ui.html`. La especificacion OpenAPI se publica en `/v3/api-docs`.

### Autenticacion

| Metodo | Ruta | Acceso | Descripcion |
|---|---|---|---|
| POST | `/auth/register` | Publico | Registra un cliente. Responde 201, o 409 si el correo ya existe. |
| POST | `/auth/login` | Publico | Devuelve el token JWT y los datos basicos del usuario. |
| GET | `/auth/me` | Autenticado | Datos del usuario del token. |

### Productos y categorias

| Metodo | Ruta | Acceso | Descripcion |
|---|---|---|---|
| GET | `/productos` | Publico | Productos activos con su categoria. |
| GET | `/productos/{id}` | Publico | Detalle de un producto. |
| POST | `/productos` | ADMIN | Crea un producto. |
| PUT | `/productos/{id}` | ADMIN | Actualiza un producto. |
| DELETE | `/productos/{id}` | ADMIN | Elimina (o da de baja si tiene ventas). |
| GET | `/categorias` | Publico | Lista de categorias. |
| GET | `/categorias/{id}` | Publico | Detalle de una categoria. |
| POST | `/categorias` | ADMIN | Crea una categoria (nombre unico). |
| PUT | `/categorias/{id}` | ADMIN | Renombra una categoria. |
| DELETE | `/categorias/{id}` | ADMIN | Elimina una categoria sin productos activos. |

### Pedidos

| Metodo | Ruta | Acceso | Descripcion |
|---|---|---|---|
| POST | `/pedidos` | Autenticado | Crea un pedido completo con sus lineas. |
| GET | `/pedidos/mis-pedidos` | Autenticado | Pedidos del usuario autenticado. |
| GET | `/pedidos/{id}` | Propietario o ADMIN | Detalle de un pedido. |
| GET | `/pedidos` | ADMIN | Todos los pedidos, del mas reciente al mas antiguo. |
| DELETE | `/pedidos/{id}` | ADMIN | Cancela el pedido y devuelve el stock. |

### Usuarios

| Metodo | Ruta | Acceso | Descripcion |
|---|---|---|---|
| GET | `/usuarios` | ADMIN | Lista de usuarios (sin contrasenas). |
| GET | `/usuarios/{id}` | ADMIN | Detalle de un usuario. |
| PATCH | `/usuarios/{id}/estado?habilitado=false` | ADMIN | Habilita o deshabilita un cliente. |
| DELETE | `/usuarios/{id}` | ADMIN | Elimina un cliente y sus pedidos. |

### Ejemplos

**Iniciar sesion**

```bash
curl -X POST http://localhost:8080/auth/login \
  -H "Content-Type: application/json" \
  -d '{"email": "cliente@lacafetalera.com", "contrasena": "Cliente123*"}'
```

```json
{
  "token": "eyJhbGciOiJIUzI1NiJ9...",
  "tipo": "Bearer",
  "expiraEnSegundos": 7200,
  "rol": "cliente",
  "correo": "cliente@lacafetalera.com",
  "nombre": "Cliente",
  "apellido": "Demo",
  "telefono": "3000000000"
}
```

**Crear un pedido**

```bash
curl -X POST http://localhost:8080/pedidos \
  -H "Authorization: Bearer <TOKEN>" \
  -H "Content-Type: application/json" \
  -d '{"items": [{"idProducto": 1, "cantidad": 2}, {"idProducto": 4, "cantidad": 1}]}'
```

```json
{
  "id": 1,
  "fechaPedido": "2026-12-19T15:30:00.000-05:00",
  "total": 71980,
  "cliente": "Cliente Demo",
  "email": "cliente@lacafetalera.com",
  "telefono": "3000000000",
  "items": [
    { "idProducto": 1, "nombreProducto": "Cafe Premium Arboleda", "cantidad": 2, "precioUnitario": 24990, "subtotal": 49980 },
    { "idProducto": 4, "nombreProducto": "Prensa Francesa", "cantidad": 1, "precioUnitario": 22000, "subtotal": 22000 }
  ]
}
```

**Formato de error**

```json
{
  "timestamp": "2026-12-19T20:30:00Z",
  "status": 400,
  "error": "Bad Request",
  "mensaje": "La solicitud contiene datos invalidos",
  "path": "/auth/register",
  "detalles": {
    "email": "El correo no es valido",
    "contrasena": "La contrasena debe incluir mayuscula, minuscula, numero y caracter especial"
  }
}
```

| Codigo | Significado |
|---|---|
| 400 | Datos invalidos o cuerpo mal formado. |
| 401 | Falta el token, es invalido o expiro; o credenciales incorrectas. |
| 403 | El usuario no tiene el rol requerido. |
| 404 | Recurso inexistente o perteneciente a otro usuario. |
| 409 | Conflicto de negocio: correo duplicado, stock insuficiente, categoria con productos. |

---

## Configuracion

Todas las variables son opcionales: sin ninguna, la API arranca con H2 en memoria, una clave JWT aleatoria y CORS abierto solo para `localhost`.

| Variable | Valor por defecto | Descripcion |
|---|---|---|
| `PORT` | `8080` | Puerto HTTP (las plataformas PaaS lo inyectan). |
| `DB_URL` | H2 en memoria | URL JDBC de MySQL (`jdbc:mysql://...`) o PostgreSQL (`jdbc:postgresql://...`). |
| `DB_USERNAME` | `sa` | Usuario de la base de datos. |
| `DB_PASSWORD` | vacio | Contrasena de la base de datos. |
| `JWT_SECRET` | aleatoria | Clave de firma, minimo 32 caracteres. Obligatoria en produccion. |
| `JWT_EXPIRATION_MINUTES` | `120` | Vigencia del token. |
| `CORS_ALLOWED_ORIGINS` | `http://localhost:*,http://127.0.0.1:*` | Origenes permitidos separados por coma. |
| `SEED_ENABLED` | `true` | Crea cuentas demo, categorias y productos si no existen. |
| `ADMIN_EMAIL` / `ADMIN_PASSWORD` | `admin@lacafetalera.com` / `Admin123*` | Cuenta administradora inicial. |
| `DEMO_USER_EMAIL` / `DEMO_USER_PASSWORD` | `cliente@lacafetalera.com` / `Cliente123*` | Cuenta cliente de demostracion. |
| `DDL_AUTO` | `update` | Estrategia de Hibernate para el esquema. |
| `SHOW_SQL` | `false` | Registra las sentencias SQL. |

El archivo [`.env.example`](.env.example) documenta todas las variables. Genere una clave segura con `openssl rand -base64 48`.

---

## Ejecucion local

### Opcion 1: sin dependencias externas (H2 en memoria)

Requisito: JDK 17.

```bash
git clone https://github.com/SebastianHernandezDev/LaCafetaleraBackend.git
cd LaCafetaleraBackend
./mvnw spring-boot:run          # Windows: .\mvnw.cmd spring-boot:run
```

- API: http://localhost:8080
- Swagger UI: http://localhost:8080/swagger-ui.html

Los datos se reinician en cada arranque.

### Opcion 2: entorno completo con Docker Compose

Requisito: Docker. Clone ambos repositorios en la misma carpeta:

```
proyectos/
  LaCafetalera/            (frontend)
  LaCafetaleraBackend/     (este repositorio)
```

```bash
cd LaCafetaleraBackend
docker compose up --build
```

| Servicio | URL |
|---|---|
| Frontend | http://localhost:5500 |
| API | http://localhost:8080 |
| MySQL | `localhost:3306`, base `lacafetalera`, usuario `cafetalera` |

Si el frontend esta en otra ruta, defina `FRONTEND_PATH` antes de ejecutar Compose.

### Opcion 3: MySQL local existente

```bash
export DB_URL="jdbc:mysql://localhost:3306/lacafetalera?useSSL=false&serverTimezone=UTC&createDatabaseIfNotExist=true"
export DB_USERNAME="root"
export DB_PASSWORD="su_contrasena"
export JWT_SECRET="$(openssl rand -base64 48)"
./mvnw spring-boot:run
```

En PowerShell use `$env:DB_URL="..."` para cada variable.

### Frontend local sin Docker

Sirva la raiz del repositorio del frontend con cualquier servidor estatico, por ejemplo la extension Live Server de VS Code (puerto 5500) o `npx serve .`. En `localhost` el frontend apunta automaticamente a `http://localhost:8080`.

---

## Pruebas

```bash
./mvnw verify
```

Las pruebas de integracion (`ApiRestApplicationTests`) levantan el contexto completo sobre H2 y verifican:

- Acceso publico al catalogo y al health check.
- Respuesta 401 sin token o con token invalido, y 403 para clientes en rutas de administracion.
- Rechazo de credenciales invalidas.
- Que el listado de usuarios no expone contrasenas.
- Validacion del registro y deteccion de correos duplicados.
- Flujo de compra completo: total calculado en servidor, descuento de stock, consulta del pedido y rechazo por stock insuficiente.

El workflow [`ci.yml`](.github/workflows/ci.yml) ejecuta las pruebas y construye la imagen Docker en cada push y pull request a `main`.

---

## Despliegue gratuito

Arquitectura recomendada, sin costo:

| Componente | Servicio | Notas |
|---|---|---|
| API | [Render](https://render.com) - Web Service gratuito con Docker | Se suspende tras 15 minutos de inactividad. |
| Frontend | [Vercel](https://vercel.com) o [Netlify](https://netlify.com) | Sitio estatico servido desde la raiz del dominio. |
| Base de datos (opcional) | [Neon](https://neon.tech) (PostgreSQL) o [Aiven](https://aiven.io) (MySQL) | Sin ella, la API usa H2 en memoria. |

### 1. Base de datos (opcional, para persistencia)

**Neon (PostgreSQL):** cree un proyecto, copie los datos de conexion y construya la URL JDBC:

```
DB_URL=jdbc:postgresql://<host>.neon.tech/<base>?sslmode=require
DB_USERNAME=<usuario>
DB_PASSWORD=<contrasena>
```

**Aiven (MySQL):** cree un servicio MySQL gratuito y use:

```
DB_URL=jdbc:mysql://<host>:<puerto>/defaultdb?sslMode=REQUIRED
```

Sin base de datos externa la demo funciona igual; los datos vuelven al estado inicial cada vez que el servicio se reinicia, lo cual mantiene limpia una demo publica.

### 2. API en Render

1. Suba este repositorio a GitHub.
2. En Render: **New > Blueprint** y seleccione el repositorio. El archivo [`render.yaml`](render.yaml) crea el servicio con plan gratuito, genera `JWT_SECRET` y configura el health check.
   Alternativa manual: **New > Web Service**, runtime *Docker*, plan *Free*, health check `/actuator/health`.
3. En **Environment**, agregue las variables de base de datos si las usa. No defina variables vacias.
4. Cuando el frontend tenga dominio, ajuste `CORS_ALLOWED_ORIGINS` al dominio exacto, por ejemplo `https://lacafetalera.vercel.app`.
5. Verifique `https://<servicio>.onrender.com/actuator/health` y `https://<servicio>.onrender.com/swagger-ui.html`.

### 3. Frontend en Vercel

1. En el repositorio del frontend edite `frontend/js/config.js` y asigne a `PROD_API_URL` la URL de Render.
2. En Vercel: **Add New > Project**, importe el repositorio, framework *Other*, sin comando de build y con la raiz del repositorio como directorio de salida.
3. Copie el dominio asignado en `CORS_ALLOWED_ORIGINS` de Render.

El frontend usa rutas absolutas (`/frontend/...`), por lo que debe publicarse en la raiz de un dominio. GitHub Pages en modo proyecto (`usuario.github.io/repositorio`) no es compatible sin un dominio propio.

### Lista de verificacion de produccion

- [ ] `JWT_SECRET` definido (Render lo genera con el blueprint).
- [ ] `CORS_ALLOWED_ORIGINS` limitado al dominio del frontend.
- [ ] `PROD_API_URL` del frontend apuntando a la API.
- [ ] Health check respondiendo `{"status":"UP"}`.
- [ ] Credenciales de demo cambiadas si la base de datos es persistente y no se desea acceso publico de administrador.

---

## Estructura del proyecto

```
LaCafetaleraBackend/
  .github/workflows/ci.yml          Compilacion, pruebas e imagen Docker
  Dockerfile                        Build multi-etapa, JRE 17 Alpine, usuario sin privilegios
  docker-compose.yml                MySQL + API + frontend (nginx) para desarrollo
  render.yaml                       Blueprint de despliegue en Render
  .env.example                      Variables de entorno documentadas
  pom.xml
  src/
    main/
      java/com/LaCafetalera/API_REST/
        ApiRestApplication.java
        config/
          DataLoader.java           Usuarios demo, categorias y catalogo inicial
          OpenApiConfig.java        Metadatos de Swagger y esquema Bearer
        controllers/                Auth, Producto, Categoria, Pedido, Usuario, Home
        DTO/                        Records de request y response
        exceptions/                 BusinessException, ResourceNotFoundException, GlobalExceptionHandler
        models/                     Usuario, Rol, Categoria, Producto, Pedido, DetallePedido
        repositories/               Spring Data JPA
        security/                   SecurityConfig, JwtService, JwtAuthenticationFilter,
                                    CustomUserDetailsService, PasswordConfig
        services/                   Interfaces e implementaciones de negocio, AuthService
      resources/application.properties
    test/
      java/com/LaCafetalera/API_REST/ApiRestApplicationTests.java
```

---

## Decisiones tecnicas

- **Pedido en una sola peticion.** La version inicial creaba un pedido vacio y luego una peticion por producto; un fallo intermedio dejaba pedidos incompletos. Ahora `POST /pedidos` recibe todas las lineas y se procesa en una transaccion.
- **Precio congelado por linea.** Cambiar el precio de un producto no altera facturas anteriores.
- **Borrado logico de productos vendidos.** Preserva la integridad referencial y el historial de pedidos.
- **H2 como valor por defecto.** Permite clonar y ejecutar sin infraestructura, y ofrece una demo publica que se restablece sola.
- **Seleccion de base por URL.** El mismo artefacto funciona con MySQL, PostgreSQL o H2; el driver y el dialecto se detectan a partir de `DB_URL`.
- **Filtro JWT tolerante.** Un token invalido no produce un error 500: la peticion continua como anonima y la regla de autorizacion responde 401.
- **Tipos portables.** Textos largos declarados con `Length.LONG32` (LONGTEXT en MySQL, TEXT en PostgreSQL) en lugar de definiciones especificas de un motor.

---

## Trabajo futuro

- Migraciones versionadas con Flyway en lugar de `ddl-auto=update`.
- Almacenamiento de imagenes en un servicio de objetos (Cloudinary o S3) en lugar de data URLs.
- Estados de pedido (pendiente, pagado, enviado) e integracion con una pasarela de pagos.
- Paginacion y filtros en el catalogo.
- Limitacion de intentos de inicio de sesion.
- Refresh tokens.
- Perfil de productor con trazabilidad del lote.

---

## Equipo y metodologia

La Cafetalera se construyo en equipo durante el bootcamp Full Stack Java de Generation, con metodologia **Scrum**: trabajo en sprints, tablero de tareas, reuniones de seguimiento y revisiones al cierre de cada iteracion. El codigo se integro con Git y GitHub mediante ramas y fusiones.

| Integrante | GitHub |
|---|---|
| Sebastian Hernandez | [SebastianHernandezDev](https://github.com/SebastianHernandezDev) |
| Miguel Simbaqueba | [Ukpercival](https://github.com/Ukpercival) |
| Paula Ramos | [PaulaRamosof](https://github.com/PaulaRamosof) |
| Natalia Guzman | [NatGuzB](https://github.com/NatGuzB) |
| Juan Gonzalez | [Juan011599](https://github.com/Juan011599) |

Despues del bootcamp, Sebastian Hernandez reestructuro el proyecto para dejarlo listo como demo publica: seguridad JWT con roles, compra transaccional con control de stock, pruebas de integracion, Docker, CI con GitHub Actions y despliegue gratuito en Render y Vercel.
