# Sistema de Gestión de Citas y Cupos

Plataforma web para que **prestadores de servicios** publiquen citas con cupos limitados y **solicitantes** reserven dichos cupos, previa suscripción al prestador.

---

## Reglas de Negocio

| # | Regla |
|---|-------|
| 1 | Todo usuario se registra con `usuario` y `Clave`. |
| 2 | Tras el registro, el usuario puede asumir el perfil de **Solicitante**, **Prestador**, o ambos simultáneamente. |
| 3 | Un **Prestador** puede crear citas con una cantidad de cupos. La fecha de la cita no puede ser la del mismo día. |
| 4 | Un **Solicitante** debe suscribirse a un Prestador antes de reservar cupos en sus citas. |
| 5 | Solo los Solicitantes suscritos pueden apartar cupos de las citas de ese Prestador. |
| 6 | Un Solicitante **no puede** reservar más de un cupo para la misma cita. |
| 7 | Cada reserva de cupo descuenta el contador de `cupos_disponibles` de la cita. |

---

## Arquitectura

```
prueba-tecnica-gigante-del-hogar/
├── prueba-tecnica-backend/    # API REST (Spring Boot + MySQL)
└── prueba-tecnica-frontent/   # SPA (React + TypeScript + TailwindCSS)
```

### Backend

| Tecnología | Versión | Propósito |
|------------|---------|-----------|
| Java | 21 | Lenguaje de programación |
| Spring Boot | 4.0.6 | Framework backend |
| Spring Security | 4.x | Autenticación y autorización |
| Spring Data JPA | 4.x | ORM / acceso a datos |
| JJWT | 0.12.6 | Generación y validación de JWT |
| MySQL | 8.4 | Base de datos relacional |
| Maven | wrapper | Gestión de dependencias y build |
| Docker | — | Containerización (app + MySQL) |

**Autenticación:** JWT almacenado en cookie `auth_token` (HttpOnly, SameSite=Lax).

**Autorización:** Roles `LENDER` (Prestador) y `APPLICANT` (Solicitante). Cada endpoint restringe acceso según el rol requerido.

### Frontend

| Tecnología | Versión | Propósito |
|------------|---------|-----------|
| React | 19 | Librería UI |
| TypeScript | 6 | Tipado estático |
| Vite | 8 | Bundler y dev server |
| TailwindCSS | 4 | Utilidades CSS |
| React Router | 7 | Enrutamiento SPA |
| Radix UI | 1.x | Primitivos accesibles |
| Lucide React | 1.x | Iconografía |

El dev server de Vite proxyfica `/api` → `http://localhost:8080`.

---

## Estructura de la Base de Datos

### Diagrama Entidad-Relación

```
┌──────────────┐       ┌───────────────────┐       ┌──────────┐
│   usuarios   │       │  usuarios_roles   │       │  roles   │
│──────────────│       │───────────────────│       │──────────│
│ cod (PK)     │──1:N──│ cod_usuario (PK,FK)│──N:1──│ cod (PK) │
│ usuario      │       │ cod_rol (PK,FK)   │       │ descripcion
│ Clave        │       └───────────────────┘       └──────────┘
│ razon_social │
└──────────────┘
       │
      1│1
       │ (opcional)
┌──────┴──────────┐        ┌──────────────┐
│  prestadores    │        │ solicitantes │
│─────────────────│        │──────────────│
│ cod_usuario(PK,FK)      │ cod_usuario(PK,FK)
└────────────────┘        └──────────────┘
       │                           │
       │1                          │1
       │                           │
       │N                          │N
┌──────┴──────┐    ┌───────────────┴──────────────┐
│    citas    │    │ solicitantes_prestadores     │
│─────────────│    │──────────────────────────────│
│ cod (PK)    │    │ cod_usuario_solicitante(PK,FK)
│ descripcion │    │ cod_usuario_prestador(PK,FK) │
│ cupos_totales│   └──────────────────────────────┘
│ cupos_disponibles     │
│ fecha       │         │
│ cod_usuario_│        N│ (un solicitante se suscribe
│ prestador(FK)         │  a este prestador)
└──────┬──────┘         │
       │
       │1
       │
       │N
┌──────┴──────┐
│   cupos     │
│─────────────│
│ cod_cita (PK,FK)
│ cod_usuario_solicitante(PK,FK)
└─────────────┘
```

### Tablas

| Tabla | Descripción |
|-------|-------------|
| `usuarios` | Cuentas de acceso al sistema (`cod`, `usuario`, `Clave`, `razon_social`). |
| `roles` | Catálogo de perfiles: `LENDER`, `APPLICANT`. |
| `usuarios_roles` | Asociación muchos-a-muchos entre usuarios y roles. |
| `prestadores` | Usuarios que actúan como prestadores de servicios. |
| `solicitantes` | Usuarios que actúan como clientes/solicitantes. |
| `solicitantes_prestadores` | Relación de suscripción: un solicitante se suscribe a un prestador. |
| `citas` | Citas creadas por prestadores, con cupos totales y disponibles. |
| `cupos` | Reservas concretas: un solicitante ocupa un cupo en una cita. PK compuesta garantiza no duplicidad. |

---

## Endpoints de la API

> **Base URL:** `http://localhost:8080`  
> **Auth:** Cookie `auth_token` (JWT HttpOnly)

### Autenticación

| Método | Ruta | Auth | Descripción |
|--------|------|------|-------------|
| `POST` | `/auth/register` | Público | Registra un nuevo usuario con uno o más roles (`LENDER`, `APPLICANT`). Retorna sesión. |
| `POST` | `/auth/login` | Público | Inicia sesión. Retorna sesión con userId, username y roles. |
| `GET` | `/auth/me` | Autenticado | Devuelve los datos del usuario en sesión. |
| `POST` | `/auth/logout` | Autenticado | Cierra sesión (limpia la cookie). |

### Prestadores (Lenders)

| Método | Ruta | Auth | Descripción |
|--------|------|------|-------------|
| `GET` | `/lenders` | `APPLICANT` | Lista todos los prestadores registrados en el sistema. |
| `GET` | `/lenders/{lenderId}/appointments` | `APPLICANT` | Lista las citas con cupos disponibles de un prestador específico. |

### Citas (Appointments)

| Método | Ruta | Auth | Descripción |
|--------|------|------|-------------|
| `POST` | `/appointments` | `LENDER` | Crea una nueva cita especificando descripción y cupos totales. |

### Cupos (Quotas)

| Método | Ruta | Auth | Descripción |
|--------|------|------|-------------|
| `POST` | `/quotas/{appointmentId}` | `APPLICANT` | Reserva un cupo en una cita. Valida disponibilidad y no duplicidad. |

### Suscripciones (Subscriptions)

| Método | Ruta | Auth | Descripción |
|--------|------|------|-------------|
| `POST` | `/subscribe` | Autenticado | Suscribe al solicitante autenticado a un prestador. |
| `GET` | `/subscribe/list` | Autenticado | Lista los prestadores a los que el solicitante está suscrito. |

### Formato de Error

```json
{
  "path": "/appointments",
  "message": "Prestador no encontrado para el usuario autenticado",
  "code": 400,
  "error": "RuntimeException"
}
```

| Código HTTP | Causa |
|-------------|-------|
| `400` | Error de validación o regla de negocio (`RuntimeException`) |
| `403` | Rol insuficiente para acceder al recurso (`AccessDeniedException`) |
| `500` | Error interno del servidor |

---

## Ejecución con Docker

```bash
# Desde raíz del proyecto
cd prueba-tecnica-backend
docker compose up --build
```

Esto levanta:
- **MySQL 8.4** en `localhost:3306`
- **Spring Boot** en `localhost:8080`

La base de datos se inicializa automáticamente con Hibernate (`ddl-auto: update`).

### Levantar el Frontend

```bash
cd prueba-tecnica-frontent
pnpm install
pnpm dev
```

El frontend estará disponible en `http://localhost:5173`. Las peticiones a `/api` se redirigen al backend mediante el proxy de Vite.

---

## Flujo de Uso Típico

1. **Registro:** El usuario se registra en `/register` seleccionando los roles deseados (Prestador, Solicitante, o ambos).
2. **Login:** Inicia sesión en `/login`.
3. **Prestador crea cita:** Desde el dashboard, navega a Citas y crea una nueva con descripción y cupos.
4. **Solicitante se suscribe:** En Suscripciones, busca prestadores disponibles y se suscribe.
5. **Solicitante reserva cupo:** En Cupos, selecciona una cita de un prestador al que está suscrito y reserva.
6. **Consultas:** Ambos roles pueden ver sus citas y cupos desde las vistas correspondientes del dashboard.
