package com.petsalud.backendpetsalud.service;

import com.petsalud.backendpetsalud.entity.Recompensa;
import com.petsalud.backendpetsalud.entity.Usuario;
import com.petsalud.backendpetsalud.repository.RecompensaRepository;
import com.petsalud.backendpetsalud.repository.UsuarioRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class RecompensaServiceImplTest {

    @Mock
    private RecompensaRepository recompensaRepository;

    @Mock
    private UsuarioRepository usuarioRepository;

    @InjectMocks
    private RecompensaServiceImpl recompensaService;

    private Usuario usuario;
    private Recompensa recompensa;

    @BeforeEach
    void setUp() {
        usuario = new Usuario();
        usuario.setId(1L);
        usuario.setNombre("Juan");

        recompensa = new Recompensa();
        recompensa.setDescripcion("Descuento del 10%");
        recompensa.setPuntos(100);
    }

    @Test
    void agregarRecompensa_true() {
        // Arrange
        Long usuarioId = 1L;
        when(usuarioRepository.findById(usuarioId)).thenReturn(Optional.of(usuario));
        when(recompensaRepository.save(any(Recompensa.class))).thenAnswer(invocation -> invocation.getArgument(0));

        // Act
        Recompensa resultado = recompensaService.agregarRecompensa(usuarioId, recompensa);

        // Assert
        assertNotNull(resultado);
        assertEquals(usuario, resultado.getUsuario());
        assertNotNull(resultado.getFecha());
        verify(recompensaRepository).save(recompensa);
    }

    @Test
    void agregarRecompensa_false() {
        // Arrange
        Long usuarioId = 99L;
        when(usuarioRepository.findById(usuarioId)).thenReturn(Optional.empty());

        // Act & Assert
        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> recompensaService.agregarRecompensa(usuarioId, recompensa));

        assertEquals("Usuario no encontrado", exception.getMessage());
        verify(recompensaRepository, never()).save(any());
    }
}