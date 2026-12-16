package com.franquicias.api.service;

import com.franquicias.api.model.Franquicia;
import com.franquicias.api.repository.FranquiciaRepository;
import org.springframework.stereotype.Service;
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
}
