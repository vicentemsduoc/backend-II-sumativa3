package com.petsalud.backendpetsalud.controller;

import com.petsalud.backendpetsalud.entity.ExpedienteMedico;
import com.petsalud.backendpetsalud.service.ExpedienteMedicoService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.hateoas.CollectionModel;
import org.springframework.hateoas.EntityModel;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.stream.Collectors;

import static org.springframework.hateoas.server.mvc.WebMvcLinkBuilder.linkTo;
import static org.springframework.hateoas.server.mvc.WebMvcLinkBuilder.methodOn;

@RestController
@RequestMapping("/api/expedientes")
public class ExpedienteMedicoController {

        @Autowired
        private ExpedienteMedicoService expedienteMedicoService;

        @Operation(summary = "Agregar un registro médico", description = "Crea un nuevo registro en el expediente de una mascota")
        @ApiResponses(value = {
                        @ApiResponse(responseCode = "200", description = "Registro agregado correctamente"),
                        @ApiResponse(responseCode = "400", description = "Datos inválidos o mascota/veterinario no encontrado")
        })
        @PostMapping
        public ResponseEntity<EntityModel<ExpedienteMedico>> agregarRegistro(
                        @Parameter(description = "ID de la mascota") @RequestParam Long mascotaId,
                        @Parameter(description = "ID del veterinario") @RequestParam Long veterinarioId,
                        @RequestBody ExpedienteMedico registro) {
                ExpedienteMedico nuevoRegistro = expedienteMedicoService.agregarRegistro(mascotaId, veterinarioId,
                                registro);
                EntityModel<ExpedienteMedico> recurso = EntityModel.of(nuevoRegistro);
                recurso.add(linkTo(
                                methodOn(ExpedienteMedicoController.class).obtenerRegistroPorId(nuevoRegistro.getId()))
                                .withSelfRel());
                recurso.add(linkTo(methodOn(ExpedienteMedicoController.class).listarRegistrosPorMascota(mascotaId))
                                .withRel("registros-de-la-mascota"));
                return ResponseEntity.ok(recurso);
        }

        @Operation(summary = "Obtener un registro médico por ID", description = "Retorna los detalles de un registro del expediente")
        @ApiResponses(value = {
                        @ApiResponse(responseCode = "200", description = "Registro encontrado"),
                        @ApiResponse(responseCode = "404", description = "Registro no encontrado", content = @Content)
        })
        @GetMapping("/{id}")
        public ResponseEntity<EntityModel<ExpedienteMedico>> obtenerRegistroPorId(
                        @Parameter(description = "ID del registro médico") @PathVariable Long id) {
                return expedienteMedicoService.obtenerRegistroPorId(id)
                                .map(registro -> {
                                        EntityModel<ExpedienteMedico> recurso = EntityModel.of(registro);
                                        recurso.add(
                                                        linkTo(methodOn(ExpedienteMedicoController.class)
                                                                        .obtenerRegistroPorId(id)).withSelfRel());

                                        if (registro.getMascota() != null) {
                                                recurso.add(linkTo(methodOn(MascotaController.class)
                                                                .obtenerMascotaPorId(registro.getMascota().getId()))
                                                                .withRel("mascota"));
                                                recurso.add(linkTo(methodOn(ExpedienteMedicoController.class)
                                                                .listarRegistrosPorMascota(
                                                                                registro.getMascota().getId()))
                                                                .withRel("registros-de-la-mascota"));
                                        }

                                        if (registro.getVeterinario() != null) {
                                                recurso.add(linkTo(methodOn(UsuarioController.class)
                                                                .obtenerUsuarioPorId(registro.getVeterinario().getId()))
                                                                .withRel("veterinario"));
                                        }

                                        return ResponseEntity.ok(recurso);
                                })
                                .orElse(ResponseEntity.notFound().build());
        }

        @Operation(summary = "Listar registros médicos por mascota", description = "Retorna el historial médico de una mascota")
        @ApiResponses(value = {
                        @ApiResponse(responseCode = "200", description = "Listado obtenido correctamente")
        })
        @GetMapping("/mascota/{mascotaId}")
        public CollectionModel<EntityModel<ExpedienteMedico>> listarRegistrosPorMascota(
                        @Parameter(description = "ID de la mascota") @PathVariable Long mascotaId) {
                List<EntityModel<ExpedienteMedico>> registros = expedienteMedicoService
                                .listarRegistrosPorMascota(mascotaId)
                                .stream()
                                .map(registro -> {
                                        EntityModel<ExpedienteMedico> recurso = EntityModel.of(registro);
                                        recurso.add(
                                                        linkTo(methodOn(ExpedienteMedicoController.class)
                                                                        .obtenerRegistroPorId(registro.getId()))
                                                                        .withSelfRel());
                                        return recurso;
                                })
                                .collect(Collectors.toList());
                return CollectionModel.of(registros,
                                linkTo(methodOn(ExpedienteMedicoController.class).listarRegistrosPorMascota(mascotaId))
                                                .withSelfRel());
        }

        @Operation(summary = "Eliminar un registro médico", description = "Elimina un registro del expediente de una mascota")
        @ApiResponses(value = {
                        @ApiResponse(responseCode = "204", description = "Registro eliminado correctamente"),
                        @ApiResponse(responseCode = "404", description = "Registro no encontrado", content = @Content)
        })
        @DeleteMapping("/{id}")
        public ResponseEntity<Void> eliminarRegistro(
                        @Parameter(description = "ID del registro a eliminar") @PathVariable Long id) {
                expedienteMedicoService.eliminarRegistro(id);
                return ResponseEntity.noContent().build();
        }

        @Operation(summary = "Listar todos los expedientes médicos", description = "Retorna el listado completo de expedientes")
        @ApiResponses(value = {
                        @ApiResponse(responseCode = "200", description = "Listado obtenido correctamente")
        })
        @GetMapping
        public CollectionModel<EntityModel<ExpedienteMedico>> listarTodosLosExpedientes() {
                List<EntityModel<ExpedienteMedico>> expedientes = expedienteMedicoService.listarTodos().stream()
                                .map(exp -> {
                                        EntityModel<ExpedienteMedico> recurso = EntityModel.of(exp);
                                        recurso.add(linkTo(methodOn(ExpedienteMedicoController.class)
                                                        .obtenerRegistroPorId(exp.getId())).withSelfRel());
                                        return recurso;
                                })
                                .collect(Collectors.toList());

                return CollectionModel.of(expedientes,
                                linkTo(methodOn(ExpedienteMedicoController.class).listarTodosLosExpedientes())
                                                .withSelfRel());
        }
}