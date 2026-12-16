# API de Franquicias

API REST para manejar franquicias, sus sucursales y los productos de cada sucursal.

## Tecnologías

- Java 21 + Spring Boot 3.5
- Spring WebFlux (programación reactiva con `Mono` y `Flux`)
- MongoDB
- Docker y Docker Compose
- Terraform (MongoDB Atlas en la nube)
- JUnit 5, Mockito y StepVerifier

## Estructura del proyecto

```
src/main/java/com/franquicias/api
├── controller   → recibe las peticiones HTTP (endpoints)
├── service      → lógica de negocio
├── repository   → acceso a MongoDB
├── model        → Franquicia, Sucursal, Producto
├── dto          → objetos de entrada y salida de la API
└── exception    → manejo global de errores
```

Cada franquicia se guarda como un documento en MongoDB, con sus sucursales y productos embebidos:

```json
{
  "id": "...",
  "nombre": "Burger Town",
  "sucursales": [
    { "id": "...", "nombre": "Centro", "productos": [ { "id": "...", "nombre": "Papas", "stock": 30 } ] }
  ]
}
```

## Cómo ejecutar el proyecto en local

### Opción 1: Docker Compose (recomendada)

Solo se necesita tener **Docker** instalado.

```bash
git clone https://github.com/LuisMarulanda/franquicias-api.git
cd franquicias-api
docker compose up --build
```

La API queda disponible en `http://localhost:8080`. Para detenerla: `docker compose down`.

### Opción 2: Maven

Se necesita **Java 21 o superior** y un MongoDB corriendo en `localhost:27017`.

```bash
# Levantar MongoDB con Docker (si no se tiene instalado)
docker run -d --name mongo-franquicias -p 27017:27017 mongo:7

# Ejecutar la aplicación (no hace falta instalar Maven, se usa el wrapper)
./mvnw spring-boot:run          # Linux / Mac / Git Bash
.\mvnw spring-boot:run          # Windows PowerShell
```

Para conectarse a otro MongoDB (por ejemplo, el de Atlas), se define la variable de entorno `MONGODB_URI`.

### Pruebas

```bash
./mvnw test
```

## Endpoints

Ruta base: `http://localhost:8080/api/franquicias`

| Método | Ruta | Descripción | Body |
|--------|------|-------------|------|
| POST | `/api/franquicias` | Crear franquicia | `{"nombre": "Burger Town"}` |
| GET | `/api/franquicias` | Listar franquicias | - |
| PATCH | `/api/franquicias/{franquiciaId}` | Actualizar nombre de la franquicia | `{"nombre": "Nuevo nombre"}` |
| POST | `/api/franquicias/{franquiciaId}/sucursales` | Agregar sucursal | `{"nombre": "Centro"}` |
| PATCH | `/api/franquicias/{franquiciaId}/sucursales/{sucursalId}` | Actualizar nombre de la sucursal | `{"nombre": "Nuevo nombre"}` |
| POST | `/api/franquicias/{franquiciaId}/sucursales/{sucursalId}/productos` | Agregar producto | `{"nombre": "Papas", "stock": 30}` |
| DELETE | `/api/franquicias/{franquiciaId}/sucursales/{sucursalId}/productos/{productoId}` | Eliminar producto | - |
| PATCH | `/api/franquicias/{franquiciaId}/sucursales/{sucursalId}/productos/{productoId}/stock` | Modificar stock | `{"stock": 50}` |
| PATCH | `/api/franquicias/{franquiciaId}/sucursales/{sucursalId}/productos/{productoId}` | Actualizar nombre del producto | `{"nombre": "Nuevo nombre"}` |
| GET | `/api/franquicias/{franquiciaId}/productos-mas-stock` | Producto con más stock de cada sucursal | - |

### Ejemplo de uso

```bash
# 1. Crear una franquicia
curl -X POST http://localhost:8080/api/franquicias -H "Content-Type: application/json" -d '{"nombre":"Burger Town"}'

# 2. Agregar una sucursal (reemplazar {franquiciaId} por el id recibido)
curl -X POST http://localhost:8080/api/franquicias/{franquiciaId}/sucursales -H "Content-Type: application/json" -d '{"nombre":"Centro"}'

# 3. Agregar un producto
curl -X POST http://localhost:8080/api/franquicias/{franquiciaId}/sucursales/{sucursalId}/productos -H "Content-Type: application/json" -d '{"nombre":"Papas","stock":30}'

# 4. Consultar el producto con más stock por sucursal
curl http://localhost:8080/api/franquicias/{franquiciaId}/productos-mas-stock
```

Respuesta del paso 4:

```json
[
  { "sucursalId": "...", "sucursalNombre": "Centro", "productoId": "...", "productoNombre": "Papas", "stock": 30 }
]
```

### Errores

Todos los errores responden con el mismo formato:

```json
{ "status": 404, "mensaje": "Franquicia no encontrada" }
```

- `400`: datos inválidos (nombre vacío, stock negativo o body mal formado)
- `404`: la franquicia, sucursal o producto no existe

## Base de datos en la nube con Terraform (MongoDB Atlas)

La carpeta `terraform/` crea en MongoDB Atlas un cluster gratuito (M0) sobre AWS, un usuario de base de datos y el acceso por IP.

1. Crear una cuenta en [MongoDB Atlas](https://www.mongodb.com/cloud/atlas) y generar una API Key de organización (Organization → Access Manager → API Keys) con el rol *Organization Project Creator*.
2. Copiar el archivo de ejemplo y completarlo con las llaves:
   ```bash
   cd terraform
   cp terraform.tfvars.example terraform.tfvars
   ```
3. Crear la infraestructura:
   ```bash
   terraform init
   terraform apply
   ```
4. Terraform muestra la `connection_string`. Con ella se arma la URI y se ejecuta la aplicación:
   ```bash
   # mongodb+srv://USUARIO:CONTRASEÑA@<host-de-la-connection-string>/franquicias
   export MONGODB_URI="mongodb+srv://franquicias_app:tu-contrasena@franquicias-cluster.xxxxx.mongodb.net/franquicias"
   ./mvnw spring-boot:run
   ```

Para borrar los recursos: `terraform destroy`.

## Flujo de trabajo con Git

- `main`: versión estable entregada.
- `develop`: integración del trabajo.
- `feature/*` y `docs/*`: una rama por funcionalidad, que se integra a `develop` con merge.
