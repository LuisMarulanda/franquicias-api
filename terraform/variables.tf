variable "atlas_public_key" {
  description = "Llave publica de la API de MongoDB Atlas"
  type        = string
}

variable "atlas_private_key" {
  description = "Llave privada de la API de MongoDB Atlas"
  type        = string
  sensitive   = true
}

variable "atlas_org_id" {
  description = "ID de la organizacion en MongoDB Atlas"
  type        = string
}

variable "db_usuario" {
  description = "Usuario de base de datos para la aplicacion"
  type        = string
  default     = "franquicias_app"
}

variable "db_password" {
  description = "Contrasena del usuario de base de datos"
  type        = string
  sensitive   = true
}
