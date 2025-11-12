package daw2a.gestioneventos.web;

import daw2a.gestioneventos.dominio.Evento;
import daw2a.gestioneventos.dominio.Organizador;
import daw2a.gestioneventos.repo.EventoRepo;
import daw2a.gestioneventos.repo.OrganizadorRepo;
import daw2a.gestioneventos.servicio.EventoServicio;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Optional;

@RestController
@RequestMapping("/api/v1/eventos")
public class EventoControlador {

    private final EventoRepo eventoRepo;
    private final OrganizadorRepo organizadorRepo;

    private final EventoServicio eventoServicio;

    public EventoControlador(EventoRepo eventoRepo, OrganizadorRepo organizadorRepo, EventoServicio eventoServicio) {
        this.eventoRepo = eventoRepo;
        this.organizadorRepo = organizadorRepo;
        this.eventoServicio = eventoServicio;
    }

    @GetMapping
    public ResponseEntity<List<Evento>> getEventos() {
        List<Evento> eventos = eventoServicio.listarEventos();
        if (eventos.isEmpty())
        {
            return ResponseEntity.notFound().build();
        }
        return ResponseEntity.ok(eventos);
    }
    //Para distinguir dos endpoints que sólo se diferencian por el tipo de parámetro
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

    @GetMapping("/{id}")
    public ResponseEntity<Evento> obtenEventoPorId(@PathVariable Long id) {
        Evento evento = eventoServicio.obtenEventoPorId(id);

        return (evento != null) ?
                ResponseEntity.ok(evento) :
                ResponseEntity.notFound().build();

    }
    //Para distinguir dos endpopints que sólo se diferencian por el tipo de parámetro
    //Hay varias posibilidades una es usar una expresión regular
    @GetMapping("/nombre/{nombre}")
    public ResponseEntity<Evento> obtenEventoPorNombre(@PathVariable String nombre) {
        Evento evento = eventoServicio.obtenEventoPorNombre(nombre);
        if (evento==null)
        {
            return ResponseEntity.notFound().build();
        }
        return ResponseEntity.ok(evento);
    }
    @PostMapping
    public ResponseEntity<Evento> creaEvento(@RequestBody Evento evento) {
        Evento eventoGuardado = eventoServicio.crearEvento(evento);
        if (eventoGuardado == null) {
            return ResponseEntity.status(HttpStatus.CONFLICT).build(); // 409 Conflict
        }
        return ResponseEntity.status(HttpStatus.CREATED).body(eventoGuardado);
    }

    @PutMapping("/{id}")
    public ResponseEntity<Evento> editEvento(@PathVariable Long id, @RequestBody Evento evento) {
        Evento eventoActualizado = eventoServicio.actualizarEvento(id, evento);

        if (eventoActualizado == null) {
            return ResponseEntity.notFound().build();
        }

        return ResponseEntity.ok(eventoActualizado);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> eliminarEvento(@PathVariable Long id) {
        boolean eliminado = eventoServicio.eliminarEvento(id);
        if (!eliminado) {
            return ResponseEntity.notFound().build();
        }
        return ResponseEntity.noContent().build();
    }
}

