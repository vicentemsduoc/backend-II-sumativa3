package com.petsalud.backendpetsalud.service;

import com.petsalud.backendpetsalud.entity.Notificacion;
import com.petsalud.backendpetsalud.entity.Usuario;
import com.petsalud.backendpetsalud.repository.NotificacionRepository;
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
class NotificacionServiceImplTest {

    @Mock
    private NotificacionRepository notificacionRepository;

    @Mock
    private UsuarioRepository usuarioRepository;

    @InjectMocks
    private NotificacionServiceImpl notificacionService;

    private Usuario usuario;
    private Notificacion notificacion;

    @BeforeEach
    void setUp() {
        usuario = new Usuario();
        usuario.setId(1L);
        usuario.setNombre("Juan");

        notificacion = new Notificacion();
        notificacion.setMensaje("Recordatorio de vacuna");
        notificacion.setTipo("Recordatorio");
    }

    @Test
    void enviarNotificacion_true() {
        // Arrange
        Long usuarioId = 1L;
        when(usuarioRepository.findById(usuarioId)).thenReturn(Optional.of(usuario));
        when(notificacionRepository.save(any(Notificacion.class))).thenAnswer(invocation -> invocation.getArgument(0));

        // Act
        Notificacion resultado = notificacionService.enviarNotificacion(usuarioId, notificacion);

        // Assert
        assertNotNull(resultado);
        assertEquals(usuario, resultado.getUsuario());
        assertEquals(false, resultado.getLeida());
        assertNotNull(resultado.getFecha());
        verify(notificacionRepository).save(notificacion);
    }

    @Test
    void enviarNotificacion_false() {
        // Arrange
        Long usuarioId = 99L;
        when(usuarioRepository.findById(usuarioId)).thenReturn(Optional.empty());

        // Act & Assert
        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> notificacionService.enviarNotificacion(usuarioId, notificacion));

        assertEquals("Usuario no encontrado", exception.getMessage());
        verify(notificacionRepository, never()).save(any());
    }

    @Test
    void marcarComoLeida_true() {
        // Arrange
        Long id = 1L;
        Notificacion existente = new Notificacion();
        existente.setId(id);
        existente.setLeida(false);

        when(notificacionRepository.findById(id)).thenReturn(Optional.of(existente));
        when(notificacionRepository.save(any(Notificacion.class))).thenAnswer(invocation -> invocation.getArgument(0));

        // Act
        notificacionService.marcarComoLeida(id);

        // Assert
        assertEquals(true, existente.getLeida());
        verify(notificacionRepository).save(existente);
    }

    @Test
    void marcarComoLeida_false() {
        // Arrange
        Long id = 99L;
        when(notificacionRepository.findById(id)).thenReturn(Optional.empty());

        // Act
        notificacionService.marcarComoLeida(id);

        // Assert
        verify(notificacionRepository, never()).save(any());
    }
}