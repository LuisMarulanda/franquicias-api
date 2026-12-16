package com.franquicias.api.service;

import com.franquicias.api.model.Franquicia;
import com.franquicias.api.model.Sucursal;
import com.franquicias.api.repository.FranquiciaRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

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

    public Mono<Sucursal> agregarSucursal(String franquiciaId, String nombre) {
        return buscarFranquicia(franquiciaId)
                .flatMap(franquicia -> {
                    Sucursal sucursal = new Sucursal(nombre);
                    franquicia.getSucursales().add(sucursal);
                    return repository.save(franquicia).thenReturn(sucursal);
                });
    }

    private Mono<Franquicia> buscarFranquicia(String franquiciaId) {
        return repository.findById(franquiciaId)
                .switchIfEmpty(Mono.error(
                        new ResponseStatusException(HttpStatus.NOT_FOUND, "Franquicia no encontrada")));
    }
}
