package daw2a.gestioneventos.web;

import daw2a.gestioneventos.dto.EventoRequestDTO;
import daw2a.gestioneventos.dto.EventoResponseDTO;
import daw2a.gestioneventos.repo.EventoRepo;
import daw2a.gestioneventos.repo.OrganizadorRepo;
import daw2a.gestioneventos.servicio.EventoServicio;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.time.LocalDateTime;
import java.util.List;

import static org.mockito.Mockito.when;
import static org.mockito.ArgumentMatchers.any;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(EventoControlador.class)
class EventoControladorTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private EventoRepo eventoRepo; // se mantiene en caso de que otros beans lo necesiten

    @MockBean
    private OrganizadorRepo organizadorRepo;

    @MockBean
    private EventoServicio eventoServicio; // mock del servicio usado por el controlador

    @Autowired
    private ObjectMapper objectMapper;

    @Test
    void listShouldReturnEvents() throws Exception {
        EventoResponseDTO dto = new EventoResponseDTO(
                1L,
                "Prueba",
                LocalDateTime.now().plusDays(1).toString(),
                LocalDateTime.now().plusDays(2).toString(),
                1L
        );
        Page<EventoResponseDTO> page = new PageImpl<>(List.of(dto));
        when(eventoServicio.listarEventos(any(Pageable.class))).thenReturn(page);

        mockMvc.perform(get("/api/v1/eventos").accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content[0].id").value(1))
                .andExpect(jsonPath("$.content[0].nombre").value("Prueba"));
    }

    @Test
    void createShouldReturnCreated() throws Exception {
        // Datos de entrada
        EventoRequestDTO requestDTO = new EventoRequestDTO(
                "Nuevo",
                "Descripción X",
                LocalDateTime.now().plusDays(1),
                LocalDateTime.now().plusDays(2),
                1L
        );
        // Datos de salida
        EventoResponseDTO responseDTO = new EventoResponseDTO(
                10L,
                "Nuevo",
                requestDTO.getFechaInicio().toString(),
                requestDTO.getFechaFin().toString(),
                1L
        );
        // Configurar el mock del servicio
        when(eventoServicio.crearEvento(any(EventoRequestDTO.class))).thenReturn(responseDTO);

        mockMvc.perform(post("/api/v1/eventos")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(requestDTO)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(10))
                .andExpect(jsonPath("$.nombre").value("Nuevo"));
    }
}
