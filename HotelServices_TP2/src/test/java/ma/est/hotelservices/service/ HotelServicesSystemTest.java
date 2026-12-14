package ma.est.hotelservices.service;

import ma.est.hotelservices.modele.Chambre;
import ma.est.hotelservices.modele.Demande;
import ma.est.hotelservices.modele.Reservation;

import static org.junit.jupiter.api.Assertions.assertAll;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTimeout;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.time.Duration;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import org.junit.jupiter.api.Test;

class HotelServicesSystemTest {

    @Test
    void parcoursCompletClientEtReception() {
        // Arrange
        DisponibiliteService dispo = new DisponibiliteService();
        NotificationService notif = new NotificationService();
        RechercheService recherche = new RechercheService();
        ReservationService reservationService = new ReservationService(dispo, notif);

        List<Chambre> catalogue = List.of(
                new Chambre("CH101", 2),
                new Chambre("CH102", 4)
        );
        Demande sejour = new Demande(
                LocalDate.of(2027, 8, 10),
                LocalDate.of(2027, 8, 15),
                2
        );

        // Act
        // 1. Recherche initiale
        List<Chambre> dispoAvant = recherche.rechercher(
                catalogue,
                sejour,
                reservationService.getReservations(),
                dispo
        );
        // 2. Reservation par C01 sur CH101
        Reservation r1 = reservationService.reserver(dispoAvant.get(0), sejour, "C01");
        // 3. Tentative concurrente de C02 sur CH101 -> refusee
        Reservation r2 = reservationService.reserver(catalogue.get(0), sejour, "C02");
        // 4. Annulation par la reception
        boolean annulee = reservationService.annuler(r1.getId(), "C01", false);
        // 5. Nouvelle recherche apres annulation
        List<Chambre> dispoApres = recherche.rechercher(
                catalogue,
                sejour,
                reservationService.getReservations(),
                dispo
        );

        // Assert
        assertAll(
                () -> assertEquals(2, dispoAvant.size()),
                () -> assertNotNull(r1),
                () -> assertNull(r2),
                () -> assertTrue(annulee),
                () -> assertEquals(2, dispoApres.size()),
                () -> assertEquals(2, notif.getNotifications().size())
        );
    }

    @Test
    void parcoursClientAvecErreursMetier_puisReservationAlternative() {
        // Arrange
        DisponibiliteService dispo = new DisponibiliteService();
        NotificationService notif = new NotificationService();
        RechercheService recherche = new RechercheService();
        ReservationService reservationService = new ReservationService(dispo, notif);

        Chambre ch101 = new Chambre("CH101", 2);
        Chambre ch102 = new Chambre("CH102", 4);
        List<Chambre> catalogue = List.of(ch101, ch102);

        Demande demandeDatesInvalides = new Demande(
                LocalDate.of(2027, 9, 15),
                LocalDate.of(2027, 9, 10),
                2
        );
        Demande demandeCorrigee4Pers = new Demande(
                LocalDate.of(2027, 9, 10),
                LocalDate.of(2027, 9, 14),
                4
        );

        // Act
        List<Chambre> resultatDatesInvalides = recherche.rechercher(
                catalogue,
                demandeDatesInvalides,
                reservationService.getReservations(),
                dispo
        );
        List<Chambre> resultatCorrigee4Pers = recherche.rechercher(
                catalogue,
                demandeCorrigee4Pers,
                reservationService.getReservations(),
                dispo
        );
        Reservation reservationCh101Echec = reservationService.reserver(
                ch101,
                demandeCorrigee4Pers,
                "C03"
        );
        Reservation reservationCh102Succes = reservationService.reserver(
                ch102,
                demandeCorrigee4Pers,
                "C03"
        );

        // Assert
        assertAll(
                () -> assertTrue(resultatDatesInvalides.isEmpty()),
                () -> assertEquals(1, resultatCorrigee4Pers.size()),
                () -> assertEquals("CH102", resultatCorrigee4Pers.get(0).getNumero()),
                () -> assertNull(reservationCh101Echec),
                () -> assertNotNull(reservationCh102Succes),
                () -> assertEquals(1, notif.getNotifications().size())
        );
    }

    @Test
    void performanceRechercheCatalogueVolumineux_moinsDe100ms() {
        // Arrange
        DisponibiliteService dispo = new DisponibiliteService();
        NotificationService notif = new NotificationService();
        RechercheService recherche = new RechercheService();
        ReservationService reservationService = new ReservationService(dispo, notif);

        List<Chambre> catalogue = new ArrayList<>();
        for (int i = 1; i <= 500; i++) {
            String numero = String.format("CH%03d", i);
            catalogue.add(new Chambre(numero, 2));
        }

        Demande periodeReservation = new Demande(
                LocalDate.of(2027, 10, 1),
                LocalDate.of(2027, 10, 5),
                2
        );
        for (int i = 0; i < 200; i++) {
            reservationService.reserver(catalogue.get(i), periodeReservation, "C01");
        }

        Demande demandeRecherche = new Demande(
                LocalDate.of(2027, 10, 1),
                LocalDate.of(2027, 10, 5),
                2
        );

        // Act & Assert
        List<Chambre> chambresDisponibles = assertTimeout(
                Duration.ofMillis(100),
                () -> recherche.rechercher(
                        catalogue,
                        demandeRecherche,
                        reservationService.getReservations(),
                        dispo
                )
        );

        assertEquals(300, chambresDisponibles.size());
    }
}