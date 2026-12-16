package com.franquicias.api.service;

import com.franquicias.api.model.Franquicia;
import com.franquicias.api.model.Producto;
import com.franquicias.api.model.Sucursal;
import com.franquicias.api.repository.FranquiciaRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.web.server.ResponseStatusException;
import reactor.core.publisher.Mono;
import reactor.test.StepVerifier;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class FranquiciaServiceTest {

    @Mock
    private FranquiciaRepository repository;

    @InjectMocks
    private FranquiciaService service;

    private Franquicia franquicia;

    // Datos de prueba: una franquicia con una sucursal "Centro" (2 productos) y una sucursal "Sur" vacia
    @BeforeEach
    void setUp() {
        Producto papas = new Producto("Papas", 10);
        papas.setId("p1");
        Producto gaseosa = new Producto("Gaseosa", 30);
        gaseosa.setId("p2");

        Sucursal centro = new Sucursal("Centro");
        centro.setId("s1");
        centro.getProductos().add(papas);
        centro.getProductos().add(gaseosa);

        Sucursal sur = new Sucursal("Sur");
        sur.setId("s2");

        franquicia = new Franquicia("Burger");
        franquicia.setId("f1");
        franquicia.getSucursales().add(centro);
        franquicia.getSucursales().add(sur);
    }

    // Simula que el repositorio guarda y devuelve lo mismo que recibe
    private void simularGuardado() {
        when(repository.save(any(Franquicia.class))).thenAnswer(invocacion -> Mono.just(invocacion.getArgument(0)));
    }

    @Test
    void crearFranquicia_debeGuardarLaFranquicia() {
        simularGuardado();

        StepVerifier.create(service.crearFranquicia("Pizza"))
                .assertNext(nueva -> assertEquals("Pizza", nueva.getNombre()))
                .verifyComplete();
    }

    @Test
    void agregarSucursal_debeAgregarlaALaFranquicia() {
        when(repository.findById("f1")).thenReturn(Mono.just(franquicia));
        simularGuardado();

        StepVerifier.create(service.agregarSucursal("f1", "Norte"))
                .assertNext(sucursal -> assertEquals("Norte", sucursal.getNombre()))
                .verifyComplete();

        assertEquals(3, franquicia.getSucursales().size());
    }

    @Test
    void agregarSucursal_franquiciaNoExiste_debeRetornarError() {
        when(repository.findById("noexiste")).thenReturn(Mono.empty());

        StepVerifier.create(service.agregarSucursal("noexiste", "Norte"))
                .expectError(ResponseStatusException.class)
                .verify();
    }

    @Test
    void agregarProducto_debeAgregarloALaSucursal() {
        when(repository.findById("f1")).thenReturn(Mono.just(franquicia));
        simularGuardado();

        StepVerifier.create(service.agregarProducto("f1", "s2", "Helado", 5))
                .assertNext(producto -> {
                    assertEquals("Helado", producto.getNombre());
                    assertEquals(5, producto.getStock());
                })
                .verifyComplete();
    }

    @Test
    void agregarProducto_sucursalNoExiste_debeRetornarError() {
        when(repository.findById("f1")).thenReturn(Mono.just(franquicia));

        StepVerifier.create(service.agregarProducto("f1", "noexiste", "Helado", 5))
                .expectError(ResponseStatusException.class)
                .verify();
    }

    @Test
    void eliminarProducto_debeQuitarloDeLaSucursal() {
        when(repository.findById("f1")).thenReturn(Mono.just(franquicia));
        simularGuardado();

        StepVerifier.create(service.eliminarProducto("f1", "s1", "p1"))
                .verifyComplete();

        Sucursal centro = franquicia.getSucursales().get(0);
        assertEquals(1, centro.getProductos().size());
        assertTrue(centro.getProductos().stream().noneMatch(p -> p.getId().equals("p1")));
    }

    @Test
    void eliminarProducto_productoNoExiste_debeRetornarError() {
        when(repository.findById("f1")).thenReturn(Mono.just(franquicia));

        StepVerifier.create(service.eliminarProducto("f1", "s1", "noexiste"))
                .expectError(ResponseStatusException.class)
                .verify();
    }

    @Test
    void modificarStock_debeActualizarElStock() {
        when(repository.findById("f1")).thenReturn(Mono.just(franquicia));
        simularGuardado();

        StepVerifier.create(service.modificarStock("f1", "s1", "p1", 99))
                .assertNext(producto -> assertEquals(99, producto.getStock()))
                .verifyComplete();
    }

    @Test
    void productoConMasStock_debeRetornarElMayorPorSucursalYOmitirLasVacias() {
        when(repository.findById("f1")).thenReturn(Mono.just(franquicia));

        StepVerifier.create(service.productoConMasStockPorSucursal("f1"))
                .assertNext(resultado -> {
                    assertEquals("Centro", resultado.sucursalNombre());
                    assertEquals("Gaseosa", resultado.productoNombre());
                    assertEquals(30, resultado.stock());
                })
                .verifyComplete(); // la sucursal "Sur" no tiene productos, por eso no aparece
    }

    @Test
    void actualizarNombres_debeCambiarFranquiciaSucursalYProducto() {
        when(repository.findById("f1")).thenReturn(Mono.just(franquicia));
        simularGuardado();

        StepVerifier.create(service.actualizarNombreFranquicia("f1", "Burger House"))
                .assertNext(f -> assertEquals("Burger House", f.getNombre()))
                .verifyComplete();

        StepVerifier.create(service.actualizarNombreSucursal("f1", "s1", "Centro Medellin"))
                .assertNext(s -> assertEquals("Centro Medellin", s.getNombre()))
                .verifyComplete();

        StepVerifier.create(service.actualizarNombreProducto("f1", "s1", "p1", "Papas Francesas"))
                .assertNext(p -> assertEquals("Papas Francesas", p.getNombre()))
                .verifyComplete();
    }
}
