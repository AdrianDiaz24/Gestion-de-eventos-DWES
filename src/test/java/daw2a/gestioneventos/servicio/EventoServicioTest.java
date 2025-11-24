package daw2a.gestioneventos.servicio;

import daw2a.gestioneventos.dominio.Evento;
import daw2a.gestioneventos.dominio.Organizador;
import daw2a.gestioneventos.dominio.TipoEvento;
import daw2a.gestioneventos.dto.EventoRequestDTO;
import daw2a.gestioneventos.dto.EventoResponseDTO;
import daw2a.gestioneventos.exception.EventoDuplicadoException;
import daw2a.gestioneventos.exception.EventoNoEncontradoException;
import daw2a.gestioneventos.repo.EventoRepo;
import daw2a.gestioneventos.repo.OrganizadorRepo;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.time.LocalDateTime;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatExceptionOfType;
import static org.mockito.Mockito.*;

class EventoServicioTest {

    @Mock
    private EventoRepo eventoRepo;

    @Mock
    private OrganizadorRepo organizadorRepo;

    @InjectMocks
    private EventoServicio eventoServicio;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
    }

    @Test
    void listarEventosShouldDelegateToRepo() {
        // El método listarEventos ahora usa Pageable y retorna Page<EventoResponseDTO>
        // Este test necesita ser adaptado o eliminado según la implementación actual
        Organizador org = Organizador.builder().id(1L).nombre("Org").build();
        Evento e = Evento.builder()
                .id(1L)
                .nombre("Test")
                .descripcion("Desc")
                .fechaInicio(LocalDateTime.now())
                .fechaFin(LocalDateTime.now().plusDays(1))
                .organizador(org)
                .build();

        Page<Evento> pageEvento = mock(Page.class);
        when(pageEvento.map(any())).thenReturn(mock(Page.class));
        when(eventoRepo.findAll(any(Pageable.class))).thenReturn(pageEvento);

        Page<EventoResponseDTO> result = eventoServicio.listarEventos(Pageable.unpaged());

        assertThat(result).isNotNull();
        verify(eventoRepo).findAll(any(Pageable.class));
        verifyNoInteractions(organizadorRepo);
    }

    @Test
    void obtenEventoPorIdShouldReturnEventoWhenExists() {
        Organizador org = Organizador.builder().id(1L).nombre("Org").build();
        Evento e = Evento.builder()
                .id(1L)
                .nombre("Test")
                .descripcion("Desc")
                .fechaInicio(LocalDateTime.now())
                .fechaFin(LocalDateTime.now().plusDays(1))
                .organizador(org)
                .build();
        when(eventoRepo.findById(1L)).thenReturn(Optional.of(e));

        EventoResponseDTO found = eventoServicio.obtenEventoPorId(1L);

        assertThat(found).isNotNull();
        assertThat(found.getId()).isEqualTo(1L);
        assertThat(found.getNombre()).isEqualTo("Test");
        verify(eventoRepo).findById(1L);
        verifyNoInteractions(organizadorRepo);
    }

    @Test
    void obtenEventoPorIdShouldThrowWhenNotExists() {
        when(eventoRepo.findById(99L)).thenReturn(Optional.empty());

        assertThatExceptionOfType(EventoNoEncontradoException.class)
                .isThrownBy(() -> eventoServicio.obtenEventoPorId(99L));

        verify(eventoRepo).findById(99L);
        verifyNoInteractions(organizadorRepo);
    }

    @Test
    void crearEventoShouldThrowWhenNombreYaExiste() {
        EventoRequestDTO nuevoDto = new EventoRequestDTO(
                "Duplicado",
                "Descripción",
                LocalDateTime.now().plusDays(1),
                LocalDateTime.now().plusDays(2),
                1L
        );
        when(eventoRepo.existsByNombre("Duplicado")).thenReturn(true);

        assertThatExceptionOfType(EventoDuplicadoException.class)
                .isThrownBy(() -> eventoServicio.crearEvento(nuevoDto));

        verify(eventoRepo).existsByNombre("Duplicado");
        verify(eventoRepo, never()).save(any(Evento.class));
        verifyNoInteractions(organizadorRepo);
    }

    @Test
    void crearEventoShouldSaveWhenNombreNoExiste() {
        Organizador organizador = Organizador.builder().id(1L).nombre("Organizador").build();
        EventoRequestDTO nuevoDto = new EventoRequestDTO(
                "Nuevo",
                "Descripción X",
                LocalDateTime.now().plusDays(1),
                LocalDateTime.now().plusDays(2),
                1L
        );
        Evento guardado = Evento.builder()
                .id(10L)
                .nombre("Nuevo")
                .descripcion("Descripción X")
                .fechaInicio(nuevoDto.getFechaInicio())
                .fechaFin(nuevoDto.getFechaFin())
                .organizador(organizador)
                .build();

        when(eventoRepo.existsByNombre("Nuevo")).thenReturn(false);
        when(organizadorRepo.findById(1L)).thenReturn(Optional.of(organizador));
        when(eventoRepo.save(any(Evento.class))).thenReturn(guardado);

        EventoResponseDTO creado = eventoServicio.crearEvento(nuevoDto);

        assertThat(creado).isNotNull();
        assertThat(creado.getId()).isEqualTo(10L);
        assertThat(creado.getNombre()).isEqualTo("Nuevo");
        verify(eventoRepo).existsByNombre("Nuevo");
        verify(organizadorRepo).findById(1L);
        verify(eventoRepo).save(any(Evento.class));
    }

    @Test
    void actualizarEventoShouldThrowWhenEventoNoExiste() {
        EventoRequestDTO dto = new EventoRequestDTO(
                "Nombre",
                "Descripción",
                LocalDateTime.now().plusDays(1),
                LocalDateTime.now().plusDays(2),
                1L
        );
        when(eventoRepo.findById(1L)).thenReturn(Optional.empty());

        assertThatExceptionOfType(EventoNoEncontradoException.class)
                .isThrownBy(() -> eventoServicio.actualizarEvento(1L, dto));

        verify(eventoRepo).findById(1L);
        verify(eventoRepo, never()).save(any(Evento.class));
        verifyNoInteractions(organizadorRepo);
    }

    @Test
    void actualizarEventoShouldActualizarCamposBasicosYOrganizadorYParticipantes() {
        // Arrange - Evento existente en la BD
        Organizador organizadorAntiguo = Organizador.builder()
                .id(1L)
                .nombre("Organizador Antiguo")
                .build();

        Evento existente = Evento.builder()
                .id(1L)
                .nombre("Evento Original")
                .descripcion("Descripción Original")
                .tipo(TipoEvento.CONGRESO)
                .fechaInicio(LocalDateTime.of(2025, 12, 1, 10, 0))
                .fechaFin(LocalDateTime.of(2025, 12, 2, 18, 0))
                .organizador(organizadorAntiguo)
                .build();

        // Arrange - Nuevo organizador para actualizar
        Organizador nuevoOrganizador = Organizador.builder()
                .id(2L)
                .nombre("Nuevo Organizador")
                .build();

        // Arrange - DTO con los cambios a aplicar
        EventoRequestDTO cambios = new EventoRequestDTO(
                "Evento Actualizado",
                "Descripción Actualizada",
                LocalDateTime.of(2025, 12, 10, 9, 0),
                LocalDateTime.of(2025, 12, 12, 20, 0),
                2L // ID del nuevo organizador
        );

        // Arrange - Configurar mocks
        when(eventoRepo.findById(1L)).thenReturn(Optional.of(existente));
        when(organizadorRepo.findById(2L)).thenReturn(Optional.of(nuevoOrganizador));
        when(eventoRepo.save(any(Evento.class))).thenAnswer(invocation -> invocation.getArgument(0));

        // Act
        EventoResponseDTO resultado = eventoServicio.actualizarEvento(1L, cambios);

        // Assert - Verificar que se llamaron los métodos correctos
        verify(eventoRepo).findById(1L);
        verify(organizadorRepo).findById(2L);
        verify(eventoRepo).save(any(Evento.class));

        // Assert - Verificar que el evento existente fue modificado correctamente
        assertThat(existente.getNombre()).isEqualTo("Evento Actualizado");
        assertThat(existente.getDescripcion()).isEqualTo("Descripción Actualizada");
        assertThat(existente.getFechaInicio()).isEqualTo(LocalDateTime.of(2025, 12, 10, 9, 0));
        assertThat(existente.getFechaFin()).isEqualTo(LocalDateTime.of(2025, 12, 12, 20, 0));
        assertThat(existente.getOrganizador()).isEqualTo(nuevoOrganizador);
        assertThat(existente.getOrganizador().getId()).isEqualTo(2L);
        assertThat(existente.getOrganizador().getNombre()).isEqualTo("Nuevo Organizador");

        // Assert - Verificar el DTO de respuesta
        assertThat(resultado).isNotNull();
        assertThat(resultado.getId()).isEqualTo(1L);
        assertThat(resultado.getNombre()).isEqualTo("Evento Actualizado");
        assertThat(resultado.getOrganizadorId()).isEqualTo(2L);
    }

    @Test
    void eliminarEventoShouldThrowWhenNoExiste() {
        when(eventoRepo.findById(1L)).thenReturn(Optional.empty());

        assertThatExceptionOfType(EventoNoEncontradoException.class)
                .isThrownBy(() -> eventoServicio.eliminarEvento(1L));

        verify(eventoRepo).findById(1L);
        verify(eventoRepo, never()).delete(any(Evento.class));
        verifyNoInteractions(organizadorRepo);
    }

    @Test
    void eliminarEventoShouldDeleteWhenExiste() {
        Evento existente = Evento.builder().id(1L).nombre("Test").descripcion("Desc").build();
        when(eventoRepo.findById(1L)).thenReturn(Optional.of(existente));

        eventoServicio.eliminarEvento(1L);

        verify(eventoRepo).findById(1L);
        verify(eventoRepo).delete(existente);
        verifyNoInteractions(organizadorRepo);
    }
}
