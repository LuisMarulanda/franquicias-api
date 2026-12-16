# Cadena de conexion del cluster, para armar la variable MONGODB_URI de la aplicacion
output "connection_string" {
  value = mongodbatlas_cluster.cluster.connection_strings[0].standard_srv
}
