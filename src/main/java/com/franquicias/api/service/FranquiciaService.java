package com.franquicias.api.service;

import com.franquicias.api.dto.ProductoMasStockResponse;
import com.franquicias.api.model.Franquicia;
import com.franquicias.api.model.Producto;
import com.franquicias.api.model.Sucursal;
import com.franquicias.api.repository.FranquiciaRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import java.util.Comparator;

@Service
public class FranquiciaService {

    private final FranquiciaRepository repository;

    public FranquiciaService(FranquiciaRepository repository) {
        this.repository = repository;
    }

    public Mono<Franquicia> crearFranquicia(String nombre) {
        return repository.save(new Franquicia(nombre));
    }

    public Flux<Franquicia> listarFranquicias() {
        return repository.findAll();
    }

    public Mono<Franquicia> actualizarNombreFranquicia(String franquiciaId, String nombre) {
        return buscarFranquicia(franquiciaId)
                .flatMap(franquicia -> {
                    franquicia.setNombre(nombre);
                    return repository.save(franquicia);
                });
    }

    public Mono<Sucursal> agregarSucursal(String franquiciaId, String nombre) {
        return buscarFranquicia(franquiciaId)
                .flatMap(franquicia -> {
                    Sucursal sucursal = new Sucursal(nombre);
                    franquicia.getSucursales().add(sucursal);
                    return repository.save(franquicia).thenReturn(sucursal);
                });
    }

    public Mono<Sucursal> actualizarNombreSucursal(String franquiciaId, String sucursalId, String nombre) {
        return buscarFranquicia(franquiciaId)
                .flatMap(franquicia -> buscarSucursal(franquicia, sucursalId)
                        .flatMap(sucursal -> {
                            sucursal.setNombre(nombre);
                            return repository.save(franquicia).thenReturn(sucursal);
                        }));
    }

    public Mono<Producto> agregarProducto(String franquiciaId, String sucursalId, String nombre, int stock) {
        return buscarFranquicia(franquiciaId)
                .flatMap(franquicia -> buscarSucursal(franquicia, sucursalId)
                        .flatMap(sucursal -> {
                            Producto producto = new Producto(nombre, stock);
                            sucursal.getProductos().add(producto);
                            return repository.save(franquicia).thenReturn(producto);
                        }));
    }

    public Mono<Void> eliminarProducto(String franquiciaId, String sucursalId, String productoId) {
        return buscarFranquicia(franquiciaId)
                .flatMap(franquicia -> buscarSucursal(franquicia, sucursalId)
                        .flatMap(sucursal -> buscarProducto(sucursal, productoId)
                                .flatMap(producto -> {
                                    sucursal.getProductos().remove(producto);
                                    return repository.save(franquicia);
                                })))
                .then();
    }

    public Mono<Producto> modificarStock(String franquiciaId, String sucursalId, String productoId, int stock) {
        return buscarFranquicia(franquiciaId)
                .flatMap(franquicia -> buscarSucursal(franquicia, sucursalId)
                        .flatMap(sucursal -> buscarProducto(sucursal, productoId))
                        .flatMap(producto -> {
                            producto.setStock(stock);
                            return repository.save(franquicia).thenReturn(producto);
                        }));
    }

    public Mono<Producto> actualizarNombreProducto(String franquiciaId, String sucursalId, String productoId, String nombre) {
        return buscarFranquicia(franquiciaId)
                .flatMap(franquicia -> buscarSucursal(franquicia, sucursalId)
                        .flatMap(sucursal -> buscarProducto(sucursal, productoId))
                        .flatMap(producto -> {
                            producto.setNombre(nombre);
                            return repository.save(franquicia).thenReturn(producto);
                        }));
    }

    public Flux<ProductoMasStockResponse> productoConMasStockPorSucursal(String franquiciaId) {
        return buscarFranquicia(franquiciaId)
                .flatMapMany(franquicia -> Flux.fromIterable(franquicia.getSucursales()))
                .filter(sucursal -> !sucursal.getProductos().isEmpty())
                .map(sucursal -> {
                    Producto producto = sucursal.getProductos().stream()
                            .max(Comparator.comparingInt(Producto::getStock))
                            .get();
                    return new ProductoMasStockResponse(sucursal.getId(), sucursal.getNombre(),
                            producto.getId(), producto.getNombre(), producto.getStock());
                });
    }

    private Mono<Franquicia> buscarFranquicia(String franquiciaId) {
        return repository.findById(franquiciaId)
                .switchIfEmpty(Mono.error(
                        new ResponseStatusException(HttpStatus.NOT_FOUND, "Franquicia no encontrada")));
    }

    private Mono<Sucursal> buscarSucursal(Franquicia franquicia, String sucursalId) {
        return Mono.justOrEmpty(franquicia.getSucursales().stream()
                        .filter(sucursal -> sucursal.getId().equals(sucursalId))
                        .findFirst())
                .switchIfEmpty(Mono.error(
                        new ResponseStatusException(HttpStatus.NOT_FOUND, "Sucursal no encontrada")));
    }

    private Mono<Producto> buscarProducto(Sucursal sucursal, String productoId) {
        return Mono.justOrEmpty(sucursal.getProductos().stream()
                        .filter(producto -> producto.getId().equals(productoId))
                        .findFirst())
                .switchIfEmpty(Mono.error(
                        new ResponseStatusException(HttpStatus.NOT_FOUND, "Producto no encontrado")));
    }
}
