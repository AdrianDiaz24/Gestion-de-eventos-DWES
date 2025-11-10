package daw2a.gestioneventos.web;

import daw2a.gestioneventos.dominio.Evento;
import daw2a.gestioneventos.dominio.Organizador;
import daw2a.gestioneventos.repo.EventoRepo;
import daw2a.gestioneventos.repo.OrganizadorRepo;
import jdk.jfr.Event;
import lombok.Getter;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@RestController
@RequestMapping("/api/v1/eventos")
public class EventoControlador {

    private final EventoRepo eventoRepo;
    private final OrganizadorRepo organizadorRepo;

    public EventoControlador(EventoRepo eventoRepo, OrganizadorRepo organizadorRepo) {
        this.eventoRepo = eventoRepo;
        this.organizadorRepo = organizadorRepo;
    }

    @GetMapping
    public ResponseEntity<List<Evento>> getEventos() {
        List<Evento> eventos = eventoRepo.findAll();
        if (eventos.isEmpty())
        {
            return ResponseEntity.notFound().build();
        }
        return ResponseEntity.ok(eventos);
    }

    @GetMapping("/{id}")
    public ResponseEntity<Evento> obtenEvento(@PathVariable Long id) {

        return eventoRepo.findById(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @PostMapping
    public ResponseEntity<Evento> creaEvento(@RequestBody Evento evento) {
        Evento evento1 = eventoRepo.findByNombre(evento.getNombre());
        if (evento1 != null)
        {
            return ResponseEntity.status(HttpStatus.CONFLICT).build(); //409 Conflict
        }
        Evento eventoGuardado =  eventoRepo.save(evento);
        return ResponseEntity.status(HttpStatus.CREATED).body(eventoGuardado);
    }

    @PutMapping("/{id}")
    public ResponseEntity<Evento> editEvento(@PathVariable Long id, @RequestBody Evento evento) {
        Optional<Evento> eventoExistente = eventoRepo.findById(id);
        if (eventoExistente.isEmpty())
        {
            return ResponseEntity.notFound().build();
        }

        Evento eventoActualizado = actualizaEvento(evento, eventoExistente);
        if(evento.getOrganizador()!=null){
            Optional<Organizador> organizadorOpt = organizadorRepo.findById(evento.getOrganizador().getId());
            organizadorOpt.ifPresent(eventoActualizado::setOrganizador);
        }

        return ResponseEntity.ok(eventoRepo.save(eventoActualizado));
    }

    private Evento actualizaEvento(Evento evento, Optional<Evento> eventoExistente) {
        Evento eventoActualizado = eventoExistente.get();
        if(evento.getNombre()!=null){
            eventoActualizado.setNombre(evento.getNombre());
        }
        if(evento.getDescripcion()!=null){
            eventoActualizado.setDescripcion(evento.getDescripcion());
        }
        if(evento.getFechaInicio()!=null){
            eventoActualizado.setFechaInicio(evento.getFechaInicio());
        }
        if(evento.getFechaFin()!=null){
            eventoActualizado.setFechaFin(evento.getFechaFin());
        }
        if(evento.getTipo()!=null){
            eventoActualizado.setTipo(evento.getTipo());
        }
        return eventoActualizado;
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> eliminarEvento(@PathVariable Long id) {
        if(!eventoRepo.existsById(id)){
            return ResponseEntity.notFound().build();
        }
        eventoRepo.deleteById(id);
        return ResponseEntity.noContent().build();
    }
}

