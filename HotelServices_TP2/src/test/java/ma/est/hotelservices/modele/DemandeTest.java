package ma.est.hotelservices.modele;

import static org.junit.jupiter.api.Assertions.assertFalse;

import java.time.LocalDate;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

class DemandeTest {

    @Test
    @DisplayName("Date d'arrivée null retourne false")
    void arriveeNullRetourneFalse() {
        Demande demande = new Demande(null, LocalDate.of(2027, 6, 10), 2);

        assertFalse(demande.datesValides());
    }

    @Test
    @DisplayName("Date de départ null retourne false")
    void departNullRetourneFalse() {
        Demande demande = new Demande(LocalDate.of(2027, 6, 8), null, 2);

        assertFalse(demande.datesValides());
    }

    @Test
    @DisplayName("Arrivée égale au départ (0 nuit) retourne false")
    void arriveeEgaleDepartRetourneFalse() {
        Demande demande = demande(10, 10, 2);

        assertFalse(demande.datesValides());
    }

    @Test
    @DisplayName("Arrivée après le départ (dates inversées) retourne false")
    void arriveeSuperieureDepartRetourneFalse() {
        Demande demande = demande(12, 10, 2);

        assertFalse(demande.datesValides());
    }

    private Demande demande(int jourArrivee, int jourDepart, int personnes) {
        return new Demande(
                LocalDate.of(2027, 6, jourArrivee),
                LocalDate.of(2027, 6, jourDepart),
                personnes);
    }
}