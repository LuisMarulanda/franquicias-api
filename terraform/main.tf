terraform {
  required_providers {
    mongodbatlas = {
      source  = "mongodb/mongodbatlas"
      version = "~> 1.21"
    }
  }
}

# Conexion con la cuenta de MongoDB Atlas
provider "mongodbatlas" {
  public_key  = var.atlas_public_key
  private_key = var.atlas_private_key
}

# 1. Proyecto dentro de Atlas
resource "mongodbatlas_project" "proyecto" {
  name   = "franquicias-api"
  org_id = var.atlas_org_id
}

# 2. Cluster gratuito (M0) alojado en AWS
resource "mongodbatlas_cluster" "cluster" {
  project_id                  = mongodbatlas_project.proyecto.id
  name                        = "franquicias-cluster"
  provider_name               = "TENANT"
  backing_provider_name       = "AWS"
  provider_region_name        = "US_EAST_1"
  provider_instance_size_name = "M0"
}

# 3. Usuario de base de datos para la aplicacion
resource "mongodbatlas_database_user" "usuario" {
  project_id         = mongodbatlas_project.proyecto.id
  auth_database_name = "admin"
  username           = var.db_usuario
  password           = var.db_password

  roles {
    role_name     = "readWrite"
    database_name = "franquicias"
  }
}

# 4. IPs que pueden conectarse al cluster (0.0.0.0/0 = cualquiera, solo para pruebas)
resource "mongodbatlas_project_ip_access_list" "acceso" {
  project_id = mongodbatlas_project.proyecto.id
  cidr_block = "0.0.0.0/0"
}
