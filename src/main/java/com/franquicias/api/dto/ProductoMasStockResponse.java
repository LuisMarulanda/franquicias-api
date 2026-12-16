package com.franquicias.api.dto;

public record ProductoMasStockResponse(String sucursalId,
                                       String sucursalNombre,
                                       String productoId,
                                       String productoNombre,
                                       int stock) {
}
