# TechMarket — Backend

API REST de la tienda en línea **TechMarket**, desarrollada como caso
transversal de la asignatura **DSY1104 Desarrollo Fullstack II**, Escuela de
Informática y Telecomunicaciones, Duoc UC.

Construida con Spring Boot y Java 21, con persistencia en MySQL, migraciones
versionadas con Flyway, documentación interactiva con Swagger y
autenticación mediante tokens JWT.

El sitio web que consume esta API vive en un repositorio aparte:
<https://github.com/MartinMeliman/techmarket-frontend>

> **¿Problemas para ejecutarlo?** En `documentacion/TechMarket_Demostracion.mp4`
> hay una grabación de 37 segundos con el sistema funcionando de principio a
> fin: catálogo, filtros, detalle, inicio de sesión y panel de administración.
> Los pasos de ejecución están en `COMO-EJECUTAR.pdf`.

## Integrantes

- Martín Meliman
- Ignacio Lapierre
- Simón Ramírez

## Tecnologías

Spring Boot 3.4.1 · Java 21 · Maven · Spring Data JPA · Hibernate ·
Spring Security 6 · JWT (jjwt 0.12.6) · BCrypt · Flyway ·
springdoc-openapi 2.7.0 · MySQL 8 · Lombok · Bean Validation

## Cómo ejecutarlo

### 1. Base de datos

Basta con tener MySQL corriendo, por ejemplo abriendo Laragon y pulsando
**Start All**. No hay que crear nada a mano: la aplicación crea la base
`techmarket` si no existe, y Flyway crea las tablas y carga los datos
iniciales al arrancar.

### 2. Arrancar la API

```bash
mvn spring-boot:run
```

Queda escuchando en <http://localhost:8082>.
La documentación interactiva está en
<http://localhost:8082/swagger-ui.html>.

### Configuración

Los datos de conexión traen los valores por defecto de Laragon: `localhost`,
puerto `3306`, usuario `root` sin contraseña. Si en otro computador son
distintos, **no hay que editar el código**: se definen por variable de
entorno antes de arrancar.

| Variable | Para qué sirve | Valor por defecto |
|---|---|---|
| `DB_CLAVE` | Contraseña del usuario de MySQL | *(vacía)* |
| `DB_USUARIO` | Usuario de MySQL | `root` |
| `DB_HOST` | Servidor de MySQL | `localhost` |
| `DB_PUERTO` | Puerto de MySQL | `3306` |
| `DB_NOMBRE` | Nombre de la base de datos | `techmarket` |
| `PORT` | Puerto en que escucha la API | `8082` |

Por ejemplo, si el usuario root de MySQL tiene contraseña:

```bash
set DB_CLAVE=laclave          # Windows
export DB_CLAVE=laclave       # Linux o macOS
mvn spring-boot:run
```

Si se cambia `PORT`, hay que ajustar también el archivo `.env` del
frontend para que apunte al puerto nuevo.

## Estructura del proyecto

```
src/main/java/cl/tienda/techmarket/
├── controller/     Reciben las peticiones HTTP y devuelven las respuestas
├── service/        Reglas de negocio
├── repository/     Acceso a la base de datos (Spring Data JPA)
├── model/          Entidades y enumeraciones
├── dto/            Objetos de entrada y salida de la API
├── security/       JWT, filtro de autenticación y reglas de acceso
├── config/         Configuración de Swagger
└── exception/      Manejo centralizado de errores

src/main/resources/
├── application.properties
└── db/migracion/   Migraciones de Flyway, versionadas
```

## Base de datos

Las tablas no se escriben a mano ni las genera Hibernate. Las crea **Flyway**
a partir de los archivos versionados de `src/main/resources/db/migracion`:

| Migración | Qué hace |
|---|---|
| `V1__crear_tabla_producto.sql` | Tablas `producto` y `producto_spec` |
| `V2__crear_tabla_usuario.sql` | Tabla `usuario` |
| `V3__crear_tabla_contacto.sql` | Tabla `contacto` |
| `V4__insertar_datos_iniciales.sql` | 2 usuarios y 8 productos |

La propiedad `spring.jpa.hibernate.ddl-auto=validate` hace que Hibernate
nunca modifique la estructura: solo comprueba al arrancar que las tablas
coincidan con las entidades, y la aplicación se niega a partir si encuentra
una diferencia. Así, cualquier integrante del equipo levanta exactamente la
misma base de datos.

## Endpoints

| Método | Ruta | Acceso |
|---|---|---|
| `POST` | `/api/auth/registro` | Público |
| `POST` | `/api/auth/login` | Público |
| `GET` | `/api/auth/perfil` | Autenticado |
| `GET` | `/api/productos` | Público |
| `GET` | `/api/productos/{id}` | Público |
| `POST` | `/api/productos` | Solo ADMIN |
| `PUT` | `/api/productos/{id}` | Solo ADMIN |
| `DELETE` | `/api/productos/{id}` | Solo ADMIN |
| `POST` | `/api/contactos` | Público |
| `GET` | `/api/contactos` | Solo ADMIN |
| `GET` | `/api/contactos/{id}` | Solo ADMIN |
| `PUT` | `/api/contactos/{id}/atender` | Solo ADMIN |
| `DELETE` | `/api/contactos/{id}` | Solo ADMIN |

El detalle completo de cada operación, con sus parámetros, cuerpos de
petición, respuestas y códigos de estado, está en el documento
**Documentación de APIs** entregado con el proyecto.

## Seguridad

Las contraseñas se guardan cifradas con **BCrypt**; nunca en texto plano.

Al iniciar sesión, la API devuelve un **token JWT** firmado que vence a las
ocho horas. Ese token viaja en la cabecera `Authorization: Bearer <token>`
de cada petición protegida, y un filtro propio lo verifica antes de que la
petición llegue al controlador.

El control de permisos vive en el servidor, no en el navegador. Una petición
sin token recibe `401`, y una petición con token pero sin el rol necesario
recibe `403`, aunque quien la envíe modifique el sitio web o llame a la
dirección directamente desde otro programa.

## Reglas de negocio

El **estado del producto** no se recibe desde el formulario: lo calcula el
servidor a partir del stock, de modo que nunca puede contradecirlo.

| Stock | Estado |
|---|---|
| más de 3 | `DISPONIBLE` |
| 1, 2 o 3 | `ULTIMAS_UNIDADES` |
| 0 | `AGOTADO` |

## Si el backend no arranca

**`Communications link failure` o `Connection refused`.** MySQL no está
corriendo. Abrir Laragon y pulsar **Start All**.

**`Access denied for user 'root'`.** Ese MySQL tiene contraseña en root. Se
indica con `DB_CLAVE`, sin tocar el código.

**El puerto 8082 ya está en uso.** Hay otra instancia abierta en otra
terminal. Se cierra esa ventana, o se arranca con otro `PORT`.

**`Schema-validation: missing table`.** La base quedó a medio crear de un
intento anterior. Se borra con `DROP DATABASE techmarket;` y se vuelve a
arrancar.

**La terminal no reconoce `mvn` o `java`.** Falta Maven o Java 21, o no
quedaron en el PATH. Después de instalarlos hay que abrir una terminal
nueva.
