
# Payroll-MS

**Payroll-MS** es un sistema de gestión de nómina automatizado desarrollado en Java con Spring Boot. Permite administrar empleados, calcular nóminas, gestionar deducciones e impuestos, y generar recibos de pago de manera eficiente y segura.

## 🚀 Características principales

- **Gestión de empleados:** CRUD completo con validaciones
- **Generación automática de nómina:** Cálculo de salarios, deducciones (10% + 5% + fijos + 2%), impuestos (15%) y bonificaciones
- **Recibos de pago:** Generación de recibos individuales por empleado con generación de PDFs
- **Autenticación JWT:** Autenticación stateless con tokens JWT (sin sesiones)
- **Control de acceso basado en roles (RBAC):** ADMIN, USER
- **API RESTful:** Endpoints documentados con OpenAPI 3.0 / Swagger
- **Testing completo:** 43+ tests (unitarios, integración, controllers) con 35%+ cobertura
- **Manejo de errores:** Respuestas estructuradas con `@ControllerAdvice`

## 🛠️ Stack Tecnológico

- **Backend:** Java 25 (LTS), Spring Boot 3.5.0
- **Seguridad:** Spring Security + JWT (JJWT 0.12.6)
- **Base de datos:** MySQL 8.0 (desarrollo) / H2 (tests)
- **ORM:** Spring Data JPA / Hibernate
- **Testing:** JUnit 5, Mockito, MockMvc, AssertJ
- **Cobertura:** JaCoCo
- **Documentación:** SpringDoc OpenAPI 3 (Swagger UI)
- **Gestión de dependencias:** Maven
- **Variables de entorno:** spring-dotenv

## 📊 Arquitectura

### Patrón: Arquitectura en Capas (Layered Architecture)

```
┌─────────────────────────────────────────┐
│      PRESENTATION LAYER (Controllers)   │ ← REST API + Swagger
├─────────────────────────────────────────┤
│      SECURITY LAYER (JWT Filter)        │ ← Autenticación JWT
├─────────────────────────────────────────┤
│      SERVICE LAYER (Business Logic)     │ ← Lógica de negocio
├─────────────────────────────────────────┤
│      PERSISTENCE LAYER (Repositories)   │ ← Spring Data JPA
├─────────────────────────────────────────┤
│      DATABASE (MySQL / H2)              │ ← Almacenamiento
└─────────────────────────────────────────┘
```

**Ventajas:**
- ✅ Separación de responsabilidades (SRP - SOLID)
- ✅ Fácil de testear en aislamiento
- ✅ Mantenible y escalable

## 🔌 API Endpoints

### 🔐 Autenticación (`/auth`)
- `POST /auth/register` - Registrar nuevo usuario
- `POST /auth/login` - Login (retorna JWT token)

### 👥 Empleados (`/empleados`)
- `POST /empleados/crear` - Crear empleado
- `GET /empleados/{id}` - Obtener empleado por ID
- `GET /empleados/apellido?apellido=...` - Buscar por apellido
- `GET /empleados/username?username=...` - Buscar por username
- `GET /empleados` - Listar todos los empleados
- `PUT /empleados/{id}` - Actualizar empleado
- `DELETE /empleados/{id}` - Eliminar empleado

### 💰 Nómina (`/nominas`)
- `POST /nominas/generar/{empleadoId}` - Generar nómina para un empleado
- `GET /nominas/{id}` - Obtener nómina por ID
- `GET /nominas` - Listar todas las nóminas

### 📄 Recibos (`/recibos`)
- `GET /recibos/{id}` - Obtener recibo por ID
- `GET /recibos` - Listar todos los recibos
- `GET /recibos/{id}/pdf` - Descargar recibo en PDF

### 📚 Documentación
- **Swagger UI:** `http://localhost:8080/swagger-ui/index.html`
- **OpenAPI JSON:** `http://localhost:8080/v3/api-docs`

## ⚙️ Configuración

### 1. Variables de Entorno

Crea un archivo `.env` en la raíz del proyecto (puedes copiar `.env.example`):

```bash
cp .env.example .env
```

Edita `.env` con tus configuraciones:

```properties
# Base de datos
DB_URL=jdbc:mysql://localhost:3306/payrollms
DB_USERNAME=tu_usuario
DB_PASSWORD=tu_contraseña

# JWT
JWT_SECRET_KEY=tuClaveSecretaDe32CaracteresOMas
```

### 2. Application Properties

El archivo `application.properties` ya está configurado para leer del `.env`:

```properties
spring.datasource.url=${DB_URL:jdbc:h2:mem:testdb}
spring.datasource.username=${DB_USERNAME:sa}
spring.datasource.password=${DB_PASSWORD:}
jwt.secret-key=${JWT_SECRET_KEY:defaultSecretKeyForDevelopment}
```

**Nota:** Los valores después de `:` son valores por defecto si no existe `.env`

## 🚀 Instalación y Ejecución

### Prerrequisitos
- Java 25 (LTS)
- Maven 3.8+
- MySQL 8.0+ (o usa H2 en memoria)

### Pasos

1. **Clonar el repositorio:**
   ```bash
   git clone https://github.com/juanc-Baez/Payroll-MS.git
   cd Payroll-MS
   ```

2. **Configurar variables de entorno:**
   ```bash
   cp .env.example .env
   # Editar .env con tus credenciales de MySQL
   ```

3. **Crear la base de datos (MySQL):**
   ```sql
   CREATE DATABASE payrollms;
   ```

4. **Compilar el proyecto:**
   ```bash
   ./mvnw clean install
   ```

5. **Ejecutar la aplicación:**
   ```bash
   ./mvnw spring-boot:run
   ```

6. **Acceder a la aplicación:**
   - API: `http://localhost:8080`
   - Swagger UI: `http://localhost:8080/swagger-ui/index.html`

### Usando Docker (opcional)

```bash
# TODO: Agregar Dockerfile
```

## 🧪 Testing

El proyecto incluye tests unitarios, de integración y de controllers con **43+ tests**.

### Ejecutar todos los tests

```bash
./mvnw test
```

### Ejecutar tests + generar reporte de cobertura JaCoCo

```bash
./mvnw clean test jacoco:report
```

Ver reporte HTML en: `target/site/jacoco/index.html`

### Ejecutar tests específicos

```bash
# Solo tests unitarios
./mvnw test -Dtest=*UnitTest

# Solo tests de integración
./mvnw test -Dtest=*IntegrationTest

# Un test específico
./mvnw test -Dtest=EmpleadoServiceUnitTest
```

### Cobertura actual
- **Total:** 35%+
- **Services:** 37%
- **Controllers:** 24%
- **Security:** 91%

### Tipos de tests implementados

- ✅ **Unit Tests** (13 tests) - Mockito para lógica aislada
- ✅ **Integration Tests** (14 tests) - Spring Boot Test con H2
- ✅ **Business Logic Tests** (13 tests) - Cálculos de nómina
- ✅ **Controller Tests** - MockMvc para endpoints HTTP

## 📦 Dependencias Principales

```xml
<!-- Spring Boot Starters -->
<dependency>
    <groupId>org.springframework.boot</groupId>
    <artifactId>spring-boot-starter-data-jpa</artifactId>
</dependency>
<dependency>
    <groupId>org.springframework.boot</groupId>
    <artifactId>spring-boot-starter-security</artifactId>
</dependency>
<dependency>
    <groupId>org.springframework.boot</groupId>
    <artifactId>spring-boot-starter-web</artifactId>
</dependency>

<!-- JWT -->
<dependency>
    <groupId>io.jsonwebtoken</groupId>
    <artifactId>jjwt-api</artifactId>
    <version>0.12.6</version>
</dependency>

<!-- Base de datos -->
<dependency>
    <groupId>com.mysql</groupId>
    <artifactId>mysql-connector-j</artifactId>
</dependency>

<!-- Documentación -->
<dependency>
    <groupId>org.springdoc</groupId>
    <artifactId>springdoc-openapi-starter-webmvc-ui</artifactId>
    <version>2.2.0</version>
</dependency>

<!-- Variables de entorno -->
<dependency>
    <groupId>me.paulschwarz</groupId>
    <artifactId>spring-dotenv</artifactId>
    <version>4.0.0</version>
</dependency>

<!-- Testing -->
<dependency>
    <groupId>org.springframework.boot</groupId>
    <artifactId>spring-boot-starter-test</artifactId>
    <scope>test</scope>
</dependency>
<dependency>
    <groupId>com.h2database</groupId>
    <artifactId>h2</artifactId>
    <scope>test</scope>
</dependency>

<!-- Cobertura -->
<plugin>
    <groupId>org.jacoco</groupId>
    <artifactId>jacoco-maven-plugin</artifactId>
    <version>0.8.11</version>
</plugin>
```

## 🔐 Seguridad

### Autenticación JWT

El sistema usa JWT (JSON Web Tokens) para autenticación stateless:

1. **Login:** `POST /auth/login` con `username` y `password`
2. **Respuesta:** Token JWT firmado con HS256
3. **Uso:** Incluir token en header `Authorization: Bearer <token>`

```bash
# Ejemplo de login
curl -X POST http://localhost:8080/auth/login \
  -H "Content-Type: application/json" \
  -d '{"username":"admin","password":"admin123"}'

# Respuesta
{
  "token": "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9...",
  "userDetails": {...}
}

# Usar el token en requests
curl -X GET http://localhost:8080/empleados \
  -H "Authorization: Bearer eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9..."
```

### Control de Acceso (RBAC)

- **ADMIN:** Acceso completo (crear, editar, eliminar)
- **USER:** Acceso de lectura

### Características de Seguridad

- ✅ Contraseñas hasheadas con BCrypt
- ✅ Tokens JWT firmados con HS256
- ✅ Tokens con expiración configurable
- ✅ CORS configurado
- ✅ Protección contra SQL Injection (JPA)

## 📁 Estructura del Proyecto

```
src/
├── main/
│   ├── java/com/juanapi/payrollms/
│   │   ├── config/           # Configuración (Security, CORS, Swagger)
│   │   ├── controller/       # REST Controllers
│   │   ├── dto/              # Data Transfer Objects
│   │   ├── exception/        # Manejo global de excepciones
│   │   ├── model/            # Entidades JPA
│   │   ├── repository/       # Repositorios Spring Data JPA
│   │   ├── security/         # JWT Filter
│   │   └── service/          # Lógica de negocio
│   └── resources/
│       └── application.properties
└── test/
    └── java/com/juanapi/payrollms/
        ├── controller/       # Tests de controllers
        └── service/          # Tests unitarios e integración
            └── examples/     # Tests de ejemplo educativos
```

## 🚧 Roadmap / Mejoras Futuras

- [ ] Refresh tokens con rotación
- [ ] Paginación en listados de empleados
- [ ] Filtros y búsqueda avanzada
- [ ] Migración a PostgreSQL en producción
- [ ] Caché con Redis
- [ ] Notificaciones por email
- [ ] Dockerización completa
- [ ] CI/CD con GitHub Actions
- [ ] Observabilidad (Prometheus + Grafana)

## 📝 Notas

- El frontend no está incluido en este repositorio
- El sistema está preparado para integrarse con cualquier frontend (React, Angular, Vue)
- Configurado para desarrollo con H2 y producción con MySQL
- Variables sensibles protegidas con `.env` (no versionado)

## 📄 Licencia

Este proyecto es de código abierto bajo la licencia MIT.

---

**Desarrollado por Juan Baez** | 2024-2025

🔗 [GitHub](https://github.com/juanc-Baez) | 📧 [Email](juanbaezc8@gmail.com)

---

### 🌟 ¿Te gusta el proyecto?

Si este proyecto te fue útil, considera darle una ⭐ en GitHub!

Las contribuciones son bienvenidas.
