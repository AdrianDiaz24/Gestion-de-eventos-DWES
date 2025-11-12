package daw2a.gestioneventos.servicio;

import daw2a.gestioneventos.dominio.Evento;
import daw2a.gestioneventos.dominio.Organizador;
import daw2a.gestioneventos.dominio.Participante;
import daw2a.gestioneventos.repo.EventoRepo;
import daw2a.gestioneventos.repo.OrganizadorRepo;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.Optional;

import java.util.List;

@Service
public class EventoServicio {
    private final EventoRepo eventoRepo;
    private final OrganizadorRepo organizadorRepo;
    public EventoServicio(EventoRepo eventoRepo, OrganizadorRepo organizadorRepo) {
        this.eventoRepo = eventoRepo;
        this.organizadorRepo = organizadorRepo;
    }

    public List<Evento> listarEventos(){
        List<Evento> lista = eventoRepo.findAll();
        return lista;
    }

    public Evento obtenEventoPorId(Long id){
        Evento evento = eventoRepo.findById(id).orElse(null);

        return evento;
    }
    public Evento obtenEventoPorNombre(String nombre){
        Evento evento = eventoRepo.findByNombre(nombre);

        return evento;
    }

    public Evento crearEvento(Evento evento){
        // Validar si el evento ya existe por nombre
        Evento eventoExistente = eventoRepo.findByNombre(evento.getNombre());
        if (eventoExistente != null) {
            return null; // Indica que no se pudo crear el evento
        }
        // Guardar y retornar el evento
        return eventoRepo.save(evento);
    }
    public Evento actualizarEvento(Long id, Evento evento) {
        Optional<Evento> eventoExistente = eventoRepo.findById(id);

        if (eventoExistente.isEmpty()) {
            return null;
        }

        Evento eventoActualizado = eventoExistente.get();

        // Actualizar campos básicos
        actualizaCamposBasicos(evento, eventoActualizado);

        // Actualizar organizador
        if (evento.getOrganizador() != null) {
            Optional<Organizador> organizadorOpt = organizadorRepo.findById(evento.getOrganizador().getId());
            organizadorOpt.ifPresent(eventoActualizado::setOrganizador);
        }

        // Actualizar participantes
        // En lugar de reemplazar la lista
        if (evento.getParticipantes() != null && !evento.getParticipantes().isEmpty()) {
            List<Participante> participantesActuales = eventoActualizado.getParticipantes();
            if (participantesActuales == null) {
                participantesActuales = new ArrayList<>();
            }
            // Añadir solo los participantes que no estén ya en la lista
            for (Participante participante : evento.getParticipantes()) {
                if (!participantesActuales.contains(participante)) {
                    participantesActuales.add(participante);
                }
            }
            eventoActualizado.setParticipantes(participantesActuales);
        }

        return eventoRepo.save(eventoActualizado);
    }

    private void actualizaCamposBasicos(Evento evento, Evento eventoActualizado) {
        Optional.ofNullable(evento.getNombre()).ifPresent(eventoActualizado::setNombre);
        Optional.ofNullable(evento.getDescripcion()).ifPresent(eventoActualizado::setDescripcion);
        Optional.ofNullable(evento.getFechaInicio()).ifPresent(eventoActualizado::setFechaInicio);
        Optional.ofNullable(evento.getFechaFin()).ifPresent(eventoActualizado::setFechaFin);
        Optional.ofNullable(evento.getTipo()).ifPresent(eventoActualizado::setTipo);
    }


    public boolean eliminarEvento(Long id) {
        if (!eventoRepo.existsById(id)) {
            return false;
        }
        eventoRepo.deleteById(id);
        return true;
    }
}
