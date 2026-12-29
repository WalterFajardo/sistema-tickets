# Sistema de Tickets de Soporte TI

Aplicación web donde los usuarios reportan incidencias y el equipo de TI las gestiona. El acceso se protege con un código de verificación enviado por correo, tanto al registrarse como en cada inicio de sesión.

## Tecnologías

- **Backend:** Java 21, Spring Boot 4, Spring Security, JPA, JWT
- **Frontend:** Angular 21
- **Base de datos:** MySQL 8

## Requisitos

- Java 21
- Node.js compatible con Angular 21
- MySQL 8 en el puerto 3306
- Una cuenta de Gmail con [contraseña de aplicación](https://myaccount.google.com/apppasswords)

## Cómo ejecutarlo

### 1. Base de datos

```sql
CREATE DATABASE tickets_db;
```

Las tablas se crean solas al iniciar el backend.

### 2. Variables de entorno

| Variable | Descripción |
|---|---|
| `DB_USER`, `DB_PASSWORD` | Acceso a MySQL. Opcionales, por defecto `root` / `root` |
| `MAIL_USERNAME` | Gmail que envía los códigos |
| `MAIL_PASSWORD` | Contraseña de aplicación de ese Gmail |
| `JWT_SECRET` | Texto aleatorio de 32 caracteres o más |
| `ADMIN_EMAIL` | Correo del primer administrador |
| `ADMIN_PASSWORD` | Contraseña del primer administrador |

El administrador se crea automáticamente la primera vez que arranca la aplicación.

### 3. Backend

Con las variables definidas:

```bash
cd backend
./mvnw spring-boot:run
```

En Windows: `.\mvnw.cmd spring-boot:run`. Queda disponible en `http://localhost:8080`.

### 4. Frontend

```bash
cd frontend
npm install
npm start
```

Abrir `http://localhost:4200`.

## API

| Método | Ruta | Acceso | Descripción |
|---|---|---|---|
| POST | `/api/auth/registro` | Público | Crea la cuenta y envía un código |
| POST | `/api/auth/verificar` | Público | Activa la cuenta |
| POST | `/api/auth/login` | Público | Valida la contraseña y envía un código |
| POST | `/api/auth/login/verificar` | Público | Valida el código y entrega el JWT |
| GET | `/api/tickets` | Con sesión | Lista los tickets propios |
| POST | `/api/tickets` | Con sesión | Crea un ticket |
| GET | `/api/admin/tickets` | Admin | Lista todos los tickets |
| PATCH | `/api/admin/tickets/{id}` | Admin | Cambia el estado |

## Decisiones de seguridad

- Contraseñas guardadas con BCrypt.
- Códigos de 6 dígitos de un solo uso, con 10 minutos de validez y 5 intentos como máximo.
- Tokens JWT firmados, con 2 horas de duración.
- El rol nunca se recibe desde el cliente: nadie puede registrarse como administrador.
- Credenciales en variables de entorno, fuera del repositorio.