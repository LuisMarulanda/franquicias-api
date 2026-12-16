# franquicias-api

API para manejar franquicias, sucursales y productos. Spring Boot + WebFlux + MongoDB.

## Correr en local

Con Docker:

```
docker compose up --build
```

Sin Docker (Java 21+ y un Mongo en localhost:27017):

```
./mvnw spring-boot:run
```

La API queda en http://localhost:8080. Para usar otro Mongo se pasa la variable `MONGODB_URI`.

Tests: `./mvnw test`

## Endpoints

```
POST   /api/franquicias                                        {"nombre"}
GET    /api/franquicias
PATCH  /api/franquicias/{id}                                   {"nombre"}
POST   /api/franquicias/{id}/sucursales                        {"nombre"}
PATCH  /api/franquicias/{id}/sucursales/{id}                   {"nombre"}
POST   /api/franquicias/{id}/sucursales/{id}/productos         {"nombre", "stock"}
DELETE /api/franquicias/{id}/sucursales/{id}/productos/{id}
PATCH  /api/franquicias/{id}/sucursales/{id}/productos/{id}/stock   {"stock"}
PATCH  /api/franquicias/{id}/sucursales/{id}/productos/{id}         {"nombre"}
GET    /api/franquicias/{id}/productos-mas-stock
```

## Mongo en Atlas (Terraform)

En `terraform/` está la config para crear un cluster gratis en MongoDB Atlas. Se copia `terraform.tfvars.example` a `terraform.tfvars` con las llaves de Atlas y se corre:

```
terraform init
terraform apply
```
