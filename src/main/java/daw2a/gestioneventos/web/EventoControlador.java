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
    //Para distinguir dos endpopints que sólo se diferencian por el tipo de parámetro
    //Hay varias posibilidades una es usar una expresión regular. En estos dos endpoint
    //tipo GetMapping uno recibe un número (id) el otro el nombre (string).
    //Pero, ¿qué pasaría si el id fuera de tipo UUID?
    //Otra solución es tener una única función, un único path y recibir parámetros, uno por cada
    //tipo que vayamos a recibir, en este caso habría que tener dos @RequestParam
    //@GetMapping
    //public ResponseEntity<Evento> obtener(@RequestParam(required = false) Long id,
    //                                      @RequestParam(required = false) String nombre)
    //Le mejor solucíón sería tener nuestros dos endpoints separados, poniendo en el path
    //por qué elemento buscamos
    //@GetMapping("/id/{id}")
    //public ResponseEntity<Evento> obtenerPorId(@PathVariable Long id) { ... }
    //@GetMapping("/nombre/{nombre}")
    //public ResponseEntity<Evento> obtenerPorNombre(@PathVariable String nombre) { ... }

    @GetMapping("/{id:\\d+}")
    public ResponseEntity<Evento> obtenEvento(@PathVariable Long id) {

        return eventoRepo.findById(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }
    //Para distinguir dos endpopints que sólo se diferencian por el tipo de parámetro
    //Hay varias posibilidades una es usar una expresión regular
    @GetMapping("/{nombre:[a-zA-Z0-9_-]+}")
    public ResponseEntity<Evento> obtenEventoPorNombre(@PathVariable String nombre) {
        Evento evento = eventoRepo.findByNombre(nombre);
        if (evento == null)
        {
            return ResponseEntity.notFound().build();
        }
        return ResponseEntity.ok(evento);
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

