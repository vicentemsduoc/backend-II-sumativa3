package com.petsalud.backendpetsalud.service;

import com.petsalud.backendpetsalud.entity.Producto;
import com.petsalud.backendpetsalud.repository.ProductoRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ProductoServiceImplTest {

    @Mock
    private ProductoRepository productoRepository;

    @InjectMocks
    private ProductoServiceImpl productoService;

    private Producto producto;

    @BeforeEach
    void setUp() {
        producto = new Producto();
        producto.setNombre("Alimento Premium");
        producto.setDescripcion("Alimento para perros");
        producto.setPrecio(new BigDecimal("15000"));
        producto.setStock(50);
        producto.setCategoria("Alimentos");
    }

    @Test
    void agregarProducto_true() {
        // Arrange
        when(productoRepository.findByNombre(producto.getNombre())).thenReturn(Optional.empty());
        when(productoRepository.save(any(Producto.class))).thenReturn(producto);

        // Act
        Producto resultado = productoService.agregarProducto(producto);

        // Assert
        assertNotNull(resultado);
        assertEquals("Alimento Premium", resultado.getNombre());
        verify(productoRepository).save(producto);
    }

    @Test
    void agregarProducto_false() {
        // Arrange
        when(productoRepository.findByNombre(producto.getNombre())).thenReturn(Optional.of(producto));

        // Act & Assert
        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> productoService.agregarProducto(producto));

        assertEquals("El producto ya existe", exception.getMessage());
        verify(productoRepository, never()).save(any());
    }

    @Test
    void actualizarProducto_true() {
        // Arrange
        Long id = 1L;
        Producto existente = new Producto();
        existente.setId(id);
        existente.setNombre("Nombre Antiguo");
        existente.setPrecio(new BigDecimal("10000"));

        Producto datosNuevos = new Producto();
        datosNuevos.setNombre("Alimento Actualizado");
        datosNuevos.setDescripcion("Nueva descripción");
        datosNuevos.setPrecio(new BigDecimal("18000"));
        datosNuevos.setStock(30);
        datosNuevos.setCategoria("Alimentos");

        when(productoRepository.findById(id)).thenReturn(Optional.of(existente));
        when(productoRepository.save(any(Producto.class))).thenAnswer(invocation -> invocation.getArgument(0));

        // Act
        Producto resultado = productoService.actualizarProducto(id, datosNuevos);

        // Assert
        assertEquals("Alimento Actualizado", resultado.getNombre());
        assertEquals(new BigDecimal("18000"), resultado.getPrecio());
        assertEquals(30, resultado.getStock());
        verify(productoRepository).save(existente);
    }

    @Test
    void actualizarProducto_false() {
        // Arrange
        Long id = 99L;
        when(productoRepository.findById(id)).thenReturn(Optional.empty());

        // Act & Assert
        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> productoService.actualizarProducto(id, new Producto()));

        assertEquals("Producto no encontrado", exception.getMessage());
        verify(productoRepository, never()).save(any());
    }
}