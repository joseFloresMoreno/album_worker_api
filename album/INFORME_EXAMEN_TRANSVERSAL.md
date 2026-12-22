# Informe Técnico — Examen Transversal
## Sistema de Gestión de Coleccionistas de Láminas de Álbumes (API REST)

---

### Portada *(ajustar con logo IPSS al pasar a Word/PDF)*

- **Institución:** Instituto Profesional San Sebastián (IPSS)
- **Asignatura:** IF205IINF — Desarrollo de Software Web II
- **Profesor:** Vicente Alfonso Zapata Concha
- **Integrantes:** José Flores – Jonathan Galvez
- **Fecha de entrega:** Diciembre de 2026

> *[INSERTAR LOGO IPSS AQUÍ]*

---

## Índice

1. Introducción
2. Desarrollo
   2.1. Arquitectura y Tecnologías Utilizadas
   2.2. Comparativa SQL vs. NoSQL y Justificación de MySQL
   2.3. Modelo de Datos y Auditoría
   2.4. Explicación de Componentes Clave del Código
   2.5. Documentación de Endpoints REST y Pruebas
3. Conclusión
4. Bibliografía

---

## 1. Introducción

El presente informe detalla el diseño, implementación y validación de una API REST orientada a la gestión de colecciones de láminas de álbumes (con temática *Saint Seiya*), desarrollada en **Java 17** con **Spring Boot 4.2.1** y **Maven**. El sistema permite administrar álbumes y sus láminas asociadas mediante operaciones CRUD completas, carga masiva transaccional, almacenamiento opcional de fotografías por lámina, y cálculo automático de láminas faltantes, repetidas y porcentaje de avance.

Asimismo, incorpora validaciones avanzadas con Bean Validation (`@Valid`), manejo centralizado de errores (`@RestControllerAdvice`), documentación interactiva con Swagger/OpenAPI y un módulo de auditoría en tiempo real que registra cada operación relevante sin borrado físico.

---

## 2. Desarrollo

### 2.1. Arquitectura y Tecnologías Utilizadas

El proyecto sigue una arquitectura en capas con separación estricta de responsabilidades (`Controller → Service → Repository → Model`), evitando exponer entidades JPA directamente mediante el uso de DTOs implementados con Java `record`.

- **Framework:** Spring Boot 4.2.1 (`spring-boot-starter-webmvc`, `spring-boot-starter-data-jpa`, `spring-boot-starter-validation`, `spring-boot-starter-security`).
- **Base de datos:** MySQL (`com.mysql:mysql-connector-j`) con pool de conexiones **HikariCP** y perfil **H2** para pruebas locales automatizadas.
- **Documentación:** `springdoc-openapi-starter-webmvc-ui` (Swagger UI).

> **[INSERTAR CAPTURA 1: Estructura de carpetas del proyecto en el IDE (`controller/`, `service/`, `repository/`, `model/`, `dto/`, `exception/`, `config/`, `pom.xml`)]**

> **[INSERTAR CAPTURA 2: Consola de arranque con perfil MySQL (`AlbumHikariPool - Start completed` y `Started AlbumApplication`)]**

---

### 2.2. Comparativa SQL vs. NoSQL y Justificación de MySQL

| Criterio | Base de Datos Relacional (SQL — MySQL) | Base de Datos No Relacional (NoSQL — MongoDB) |
| :--- | :--- | :--- |
| **Modelo de datos** | Tablas con esquema definido y claves foráneas (`album_id`). | Documentos JSON flexibles sin esquema estricto. |
| **Integridad referencial** | Garantizada por el motor (ej. índice único `(album_id, numero)` y cascada `Album → Lamina`). | Debe gestionarse mayormente desde la lógica de aplicación. |
| **Transacciones (ACID)** | Nativas y robustas para operaciones críticas como la carga masiva (`/batch`) y auditoría. | Soportadas en versiones recientes, pero menos naturales para relaciones `1:N` normalizadas. |
| **Consultas analíticas** | Óptimas para agregaciones, conteos y filtros (`COUNT`, `GROUP BY`, `cantidad > 1`). | Requieren pipelines de agregación más verbosos. |

**Justificación:** Se eligió **MySQL** porque el dominio del problema es altamente estructurado y relacional: un álbum contiene múltiples láminas (`1:N`) con restricciones de unicidad por número dentro del álbum, y cada operación debe quedar trazada de forma transaccional y consistente en la tabla `auditoria_log`.

> **[INSERTAR CAPTURA 3: Tablas `albumes`, `laminas` y `auditoria_log` en MySQL Workbench / phpMyAdmin]**

---

### 2.3. Modelo de Datos y Auditoría

El modelo se compone de:
- **`AuditoriaBase` (`@MappedSuperclass`):** Centraliza `createdAt`, `updatedAt`, `createdBy` y `updatedBy` mediante `@EnableJpaAuditing` y `AuditConfig` (resolviendo el usuario desde la cabecera `X-Usuario` o `"SISTEMA"` por defecto).
- **`Album`:** Representa el álbum (`nombre`, `editorial`, `fechaLanzamiento`, `totalLaminas`, `descripcion`, `imagen`).
- **`Lamina`:** Pertenece a un `Album` (`@ManyToOne`), con índice único `(album_id, numero)`, `tipo` (`TipoLamina`), `saga` (`SagaSaintSeiya`), `cantidad` (`>= 0`) e `imagen`.
- **`AuditoriaLog`:** Tabla de solo inserción que registra `entidad`, `entidadId`, `accion` (`AccionAuditoria`), `usuario`, `detalle` y `fechaHora`.

---

### 2.4. Explicación de Componentes Clave del Código

- **Controladores (`AlbumController`, `LaminaController`, `AuditoriaController`):** Exponen los endpoints REST bajo `/api`, validan entradas con `@Valid` y retornan códigos HTTP semánticos (`200`, `201`, `204`, `400`, `404`).
- **Servicios (`AlbumService`, `LaminaService`, `AuditoriaService`, `FileStorageService`):**
  - Usan `@Transactional(readOnly = true)` a nivel de clase y `@Transactional(rollbackFor = Exception.class)` en escritura.
  - **Cálculo de faltantes:** Recorre el rango `1..album.totalLaminas` e identifica los números ausentes o con `cantidad == 0`.
  - **Cálculo de repetidas:** Filtra las láminas con `cantidad > 1` y calcula `cantidadRepetidas = cantidad - 1`.
  - **Carga masiva (`/batch`):** Procesa un listado de láminas en una sola transacción; si el número ya existe en el álbum, acumula la cantidad.
- **Manejo global de errores (`GlobalExceptionHandler`):** Captura `MethodArgumentNotValidException` (`400`), `ResourceNotFoundException` (`404`) y `BusinessException` (`400`), devolviendo un JSON uniforme (`ErrorResponse`).

---

### 2.5. Documentación de Endpoints REST y Pruebas

> **[INSERTAR CAPTURA 4: Vista general de Swagger UI (`http://localhost:8080/swagger-ui.html`) mostrando Álbumes, Láminas y Auditoría]**

#### Pruebas en Postman / Swagger UI
> **[INSERTAR CAPTURA 5: CRUD de Álbumes (`POST /api/albumes` 201, `GET /api/albumes` 200, `PUT` 200 y `GET /resumen` 200)]**

> **[INSERTAR CAPTURA 6: CRUD de Láminas, carga masiva (`POST /laminas/batch`) y subida de foto (`POST /laminas/{id}/foto`)]**

> **[INSERTAR CAPTURA 7: Listado de láminas faltantes (`GET /faltantes`) y repetidas (`GET /repetidas`)]**

> **[INSERTAR CAPTURA 8: Error de validación `400 Bad Request` (con `fieldErrors`) y `404 Not Found`]**

> **[INSERTAR CAPTURA 9: Consulta de auditoría (`GET /api/auditoria`) y tabla `auditoria_log` en MySQL]**

#### Pruebas Automatizadas (JUnit 5 / MockMvc)
Se implementó `AlbumApiIntegrationTest` verificando el flujo completo de creación, carga masiva, faltantes, repetidas, resumen, auditoría, validaciones `400` y `404`, obteniendo `Tests run: 3, Failures: 0, Errors: 0, Skipped: 0`.

> **[INSERTAR CAPTURA 10: Terminal ejecutando `.\mvnw.cmd test` con `BUILD SUCCESS`]**

---

## 3. Conclusión

El desarrollo de la API REST para la gestión de coleccionistas de láminas permitió aplicar de forma integrada los principios de arquitectura en capas con Spring Boot, persistencia relacional en MySQL, validación de datos, manejo global de excepciones y auditoría en tiempo real. Las pruebas automatizadas y funcionales confirman el correcto funcionamiento de los cálculos de láminas faltantes, repetidas y carga masiva transaccional, cumpliendo con todos los requerimientos técnicos y de calidad establecidos.

---

## 4. Bibliografía

- Pivotal Software / VMware. (2025). *Spring Boot Reference Documentation*. https://docs.spring.io/spring-boot/docs/current/reference/html/
- Spring Data JPA. (2025). *Spring Data JPA - Reference Documentation*. https://docs.spring.io/spring-data/jpa/reference/
- Oracle Corporation. (2025). *MySQL 8.0 Reference Manual*. https://dev.mysql.com/doc/refman/8.0/en/
- OpenAPI Initiative / SpringDoc. (2025). *SpringDoc OpenAPI 3 Documentation*. https://springdoc.org/
