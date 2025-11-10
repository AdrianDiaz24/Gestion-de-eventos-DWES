package daw2a.gestioneventos.repo;

import daw2a.gestioneventos.dominio.Evento;
import org.springframework.data.jpa.repository.JpaRepository;

public interface EventoRepo extends JpaRepository<Evento,Long> {
    public Evento findByNombre(String nombre);
}
