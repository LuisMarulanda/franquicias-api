package com.franquicias.api.controller;

import com.franquicias.api.dto.NombreRequest;
import com.franquicias.api.dto.ProductoMasStockResponse;
import com.franquicias.api.dto.ProductoRequest;
import com.franquicias.api.dto.StockRequest;
import com.franquicias.api.model.Franquicia;
import com.franquicias.api.model.Producto;
import com.franquicias.api.model.Sucursal;
import com.franquicias.api.service.FranquiciaService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

@RestController
@RequestMapping("/api/franquicias")
public class FranquiciaController {

    private final FranquiciaService service;

    public FranquiciaController(FranquiciaService service) {
        this.service = service;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Mono<Franquicia> crearFranquicia(@Valid @RequestBody NombreRequest request) {
        return service.crearFranquicia(request.nombre());
    }

    @GetMapping
    public Flux<Franquicia> listarFranquicias() {
        return service.listarFranquicias();
    }

    @PatchMapping("/{franquiciaId}")
    public Mono<Franquicia> actualizarNombreFranquicia(@PathVariable String franquiciaId,
                                                       @Valid @RequestBody NombreRequest request) {
        return service.actualizarNombreFranquicia(franquiciaId, request.nombre());
    }

    @PostMapping("/{franquiciaId}/sucursales")
    @ResponseStatus(HttpStatus.CREATED)
    public Mono<Sucursal> agregarSucursal(@PathVariable String franquiciaId,
                                          @Valid @RequestBody NombreRequest request) {
        return service.agregarSucursal(franquiciaId, request.nombre());
    }

    @PatchMapping("/{franquiciaId}/sucursales/{sucursalId}")
    public Mono<Sucursal> actualizarNombreSucursal(@PathVariable String franquiciaId,
                                                   @PathVariable String sucursalId,
                                                   @Valid @RequestBody NombreRequest request) {
        return service.actualizarNombreSucursal(franquiciaId, sucursalId, request.nombre());
    }

    @PostMapping("/{franquiciaId}/sucursales/{sucursalId}/productos")
    @ResponseStatus(HttpStatus.CREATED)
    public Mono<Producto> agregarProducto(@PathVariable String franquiciaId,
                                          @PathVariable String sucursalId,
                                          @Valid @RequestBody ProductoRequest request) {
        return service.agregarProducto(franquiciaId, sucursalId, request.nombre(), request.stock());
    }

    @DeleteMapping("/{franquiciaId}/sucursales/{sucursalId}/productos/{productoId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public Mono<Void> eliminarProducto(@PathVariable String franquiciaId,
                                       @PathVariable String sucursalId,
                                       @PathVariable String productoId) {
        return service.eliminarProducto(franquiciaId, sucursalId, productoId);
    }

    @PatchMapping("/{franquiciaId}/sucursales/{sucursalId}/productos/{productoId}/stock")
    public Mono<Producto> modificarStock(@PathVariable String franquiciaId,
                                         @PathVariable String sucursalId,
                                         @PathVariable String productoId,
                                         @Valid @RequestBody StockRequest request) {
        return service.modificarStock(franquiciaId, sucursalId, productoId, request.stock());
    }

    @PatchMapping("/{franquiciaId}/sucursales/{sucursalId}/productos/{productoId}")
    public Mono<Producto> actualizarNombreProducto(@PathVariable String franquiciaId,
                                                   @PathVariable String sucursalId,
                                                   @PathVariable String productoId,
                                                   @Valid @RequestBody NombreRequest request) {
        return service.actualizarNombreProducto(franquiciaId, sucursalId, productoId, request.nombre());
    }

    @GetMapping("/{franquiciaId}/productos-mas-stock")
    public Flux<ProductoMasStockResponse> productoConMasStockPorSucursal(@PathVariable String franquiciaId) {
        return service.productoConMasStockPorSucursal(franquiciaId);
    }
}
