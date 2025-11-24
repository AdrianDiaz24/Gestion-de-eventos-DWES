package daw2a.gestioneventos.repo;

import daw2a.gestioneventos.dominio.Evento;
import daw2a.gestioneventos.dominio.Participante;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.boot.test.autoconfigure.orm.jpa.TestEntityManager;

import java.time.LocalDateTime;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

@DataJpaTest
class ParticipanteRepoTest {

    @Autowired
    private ParticipanteRepo participanteRepo;

    @Autowired
    private TestEntityManager entityManager;

    @Test
    void findByNombreContainingIgnoreCaseShouldReturnResults() {
        // Crear evento necesario para los participantes
        Evento evento = Evento.builder()
                .nombre("Evento Test")
                .descripcion("Descripción")
                .fechaInicio(LocalDateTime.now().plusDays(1))
                .fechaFin(LocalDateTime.now().plusDays(2))
                .build();
        entityManager.persist(evento);
        entityManager.flush();

        Participante p1 = Participante.builder()
                .nombre("Alice")
                .usuario("alice001") // 8 caracteres (6-15)
                .contrasenia("secret")
                .evento(evento)
                .build();
        Participante p2 = Participante.builder()
                .nombre("Bob")
                .usuario("bob0002") // 7 caracteres (6-15)
                .contrasenia("secret")
                .evento(evento)
                .build();
        participanteRepo.save(p1);
        participanteRepo.save(p2);

        List<Participante> found = participanteRepo.findByNombreContainingIgnoreCase("ali");
        assertThat(found).isNotEmpty();
        assertThat(found.get(0).getNombre()).containsIgnoringCase("ali");
    }
}
