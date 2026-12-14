package ma.est.hotelservices.service;

import ma.est.hotelservices.modele.Chambre;
import ma.est.hotelservices.modele.Demande;
import ma.est.hotelservices.modele.Reservation;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.time.LocalDate;
import java.util.List;
import org.junit.jupiter.api.Test;

class RechercheIntegrationTest {

    @Test
    void rechercheExclutChambreReservee_etFiltreParCapacite() {
        // Arrange
        DisponibiliteService dispo = new DisponibiliteService();
        NotificationService notif = new NotificationService();
        ReservationService reservationService = new ReservationService(dispo, notif);
        RechercheService rechercheService = new RechercheService();

        Chambre ch101 = new Chambre("CH101", 2);
        Chambre ch102 = new Chambre("CH102", 4);
        Chambre ch103 = new Chambre("CH103", 2);
        List<Chambre> catalogue = List.of(ch101, ch102, ch103);

        Demande demandeReservation = new Demande(
                LocalDate.of(2027, 8, 1),
                LocalDate.of(2027, 8, 5),
                2
        );
        Reservation r1 = reservationService.reserver(ch101, demandeReservation, "C01");
        assertNotNull(r1);

        Demande demande2Pers = new Demande(
                LocalDate.of(2027, 8, 2),
                LocalDate.of(2027, 8, 4),
                2
        );
        Demande demande3Pers = new Demande(
                LocalDate.of(2027, 8, 2),
                LocalDate.of(2027, 8, 4),
                3
        );

        // Act
        List<Chambre> resultat2Pers = rechercheService.rechercher(
                catalogue,
                demande2Pers,
                reservationService.getReservations(),
                dispo
        );
        List<Chambre> resultat3Pers = rechercheService.rechercher(
                catalogue,
                demande3Pers,
                reservationService.getReservations(),
                dispo
        );

        // Assert
        assertEquals(2, resultat2Pers.size());
        assertEquals("CH102", resultat2Pers.get(0).getNumero());
        assertEquals("CH103", resultat2Pers.get(1).getNumero());

        assertEquals(1, resultat3Pers.size());
        assertEquals("CH102", resultat3Pers.get(0).getNumero());
    }

    @Test
    void annulationReintegreLaChambreDansLaRecherche() {
        // Arrange
        DisponibiliteService dispo = new DisponibiliteService();
        NotificationService notif = new NotificationService();
        ReservationService reservationService = new ReservationService(dispo, notif);
        RechercheService rechercheService = new RechercheService();

        Chambre ch101 = new Chambre("CH101", 2);
        Chambre ch102 = new Chambre("CH102", 4);
        Chambre ch103 = new Chambre("CH103", 2);
        List<Chambre> catalogue = List.of(ch101, ch102, ch103);

        Demande demandeReservation = new Demande(
                LocalDate.of(2027, 8, 1),
                LocalDate.of(2027, 8, 5),
                2
        );
        Reservation r1 = reservationService.reserver(ch101, demandeReservation, "C01");
        assertNotNull(r1);

        Demande demandeRecherche = new Demande(
                LocalDate.of(2027, 8, 2),
                LocalDate.of(2027, 8, 4),
                2
        );

        // Act
        boolean annulee = reservationService.annuler(r1.getId(), "C01", false);
        List<Chambre> resultat = rechercheService.rechercher(
                catalogue,
                demandeRecherche,
                reservationService.getReservations(),
                dispo
        );

        // Assert
        assertTrue(annulee);
        assertEquals(3, resultat.size());
        assertEquals("CH101", resultat.get(0).getNumero());
        assertEquals("CH102", resultat.get(1).getNumero());
        assertEquals("CH103", resultat.get(2).getNumero());
    }
}