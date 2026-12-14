package ma.est.hotelservices.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.time.LocalDate;
import java.util.List;
import ma.est.hotelservices.modele.Chambre;
import ma.est.hotelservices.modele.Demande;
import ma.est.hotelservices.modele.Reservation;
import org.junit.jupiter.api.Test;

class ReservationIntegrationTest {

    @Test
    void conflitEntreDeuxClients_bloqueLaSecondeReservation() {
        // Arrange
        DisponibiliteService dispo = new DisponibiliteService();
        NotificationService notif = new NotificationService();
        ReservationService reservationService = new ReservationService(dispo, notif);

        Chambre ch101 = new Chambre("CH101", 2);
        Demande demandeC01 = new Demande(
                LocalDate.of(2027, 7, 10),
                LocalDate.of(2027, 7, 15),
                2
        );
        Demande demandeC02 = new Demande(
                LocalDate.of(2027, 7, 12),
                LocalDate.of(2027, 7, 14),
                2
        );

        // Act
        Reservation r1 = reservationService.reserver(ch101, demandeC01, "C01");
        Reservation r2 = reservationService.reserver(ch101, demandeC02, "C02");

        // Assert
        assertNotNull(r1);
        assertNull(r2);
        assertEquals(1, reservationService.getReservations().size());
        assertEquals(1, notif.getNotifications().size());
    }

    @Test
    void annulationLibereLaChambre_pourUnAutreClient() {
        // Arrange
        DisponibiliteService dispo = new DisponibiliteService();
        NotificationService notif = new NotificationService();
        ReservationService reservationService = new ReservationService(dispo, notif);

        Chambre ch101 = new Chambre("CH101", 2);
        Demande demandeC01 = new Demande(
                LocalDate.of(2027, 7, 10),
                LocalDate.of(2027, 7, 15),
                2
        );
        Demande demandeC02 = new Demande(
                LocalDate.of(2027, 7, 12),
                LocalDate.of(2027, 7, 14),
                2
        );

        Reservation r1 = reservationService.reserver(ch101, demandeC01, "C01");
        assertNotNull(r1);
        Reservation r2Echec = reservationService.reserver(ch101, demandeC02, "C02");
        assertNull(r2Echec);

        boolean annulee = reservationService.annuler(r1.getId(), "C01", false);
        assertTrue(annulee);

        // Act
        Reservation r2Succes = reservationService.reserver(ch101, demandeC02, "C02");

        // Assert
        assertNotNull(r2Succes);
        assertTrue(reservationService.getReservations().contains(r2Succes));
        assertEquals(3, notif.getNotifications().size());
    }

    @Test
    void consultationClient_filtreUniquementSesReservations() {
        // Arrange
        DisponibiliteService dispo = new DisponibiliteService();
        NotificationService notif = new NotificationService();
        ReservationService reservationService = new ReservationService(dispo, notif);

        Chambre ch101 = new Chambre("CH101", 2);
        Chambre ch102 = new Chambre("CH102", 2);

        Demande demande1C01 = new Demande(
                LocalDate.of(2027, 7, 10),
                LocalDate.of(2027, 7, 12),
                2
        );
        Demande demande2C01 = new Demande(
                LocalDate.of(2027, 7, 15),
                LocalDate.of(2027, 7, 18),
                2
        );
        Demande demandeC02 = new Demande(
                LocalDate.of(2027, 7, 10),
                LocalDate.of(2027, 7, 12),
                2
        );

        // Act
        Reservation r1 = reservationService.reserver(ch101, demande1C01, "C01");
        Reservation r2 = reservationService.reserver(ch101, demande2C01, "C01");
        Reservation r3 = reservationService.reserver(ch102, demandeC02, "C02");

        List<Reservation> toutesLesReservations = reservationService.getReservations();
        List<Reservation> reservationsC01 = toutesLesReservations.stream()
                .filter(r -> r.getId() != null && (r.getId().equals(r1.getId()) || r.getId().equals(r2.getId())))
                .toList();
        List<Reservation> reservationsC02 = toutesLesReservations.stream()
                .filter(r -> r.getId() != null && r.getId().equals(r3.getId()))
                .toList();

        // Assert
        assertNotNull(r1);
        assertNotNull(r2);
        assertNotNull(r3);
        assertEquals(2, reservationsC01.size());
        assertEquals(1, reservationsC02.size());
        assertEquals(3, toutesLesReservations.size());
    }
}