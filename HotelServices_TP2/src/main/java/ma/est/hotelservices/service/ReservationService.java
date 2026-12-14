package ma.est.hotelservices.service;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Objects;
import ma.est.hotelservices.modele.Chambre;
import ma.est.hotelservices.modele.Demande;
import ma.est.hotelservices.modele.Reservation;
import ma.est.hotelservices.modele.StatutReservation;

/** Gère les réservations dans une liste locale et isolée. */
public class ReservationService {
    private final List<Reservation> reservations = new ArrayList<>();
    private final DisponibiliteService disponibiliteService;
    private final NotificationService notificationService;
    private int prochainNumero = 1;

    /** Initialise le service avec ses dépendances. */
    public ReservationService(DisponibiliteService disponibiliteService,
                              NotificationService notificationService) {
        this.disponibiliteService = disponibiliteService;
        this.notificationService = notificationService;
    }

    /** Crée une réservation si la chambre est disponible. */
    public Reservation reserver(Chambre chambre, Demande demande, String idClient) {
        validerParametres(chambre, demande, idClient);
        if (!disponibiliteService.disponible(chambre, demande, reservations)) {
            return null;
        }

        String id = String.format("R%02d", prochainNumero);
        prochainNumero++;
        Reservation reservation = new Reservation(id, idClient, chambre.getNumero(),
                demande.getArrivee(), demande.getDepart());
        reservations.add(reservation);
        notificationService.simuler(idClient, "Réservation confirmée : " + id);
        return reservation;
    }

    private void validerParametres(Chambre chambre, Demande demande, String idClient) {
        if (idClient == null || idClient.isBlank()) {
            throw new IllegalArgumentException("Le client générique est obligatoire.");
        }
        if (chambre == null || demande == null) {
            throw new IllegalArgumentException("La chambre et la demande sont obligatoires.");
        }
    }

    /** Consulte une réservation selon les droits de l'acteur. */
    public Reservation consulter(String idReservation, String idActeur,
                                 boolean reception) {
        Reservation reservation = trouver(idReservation);
        if (reservation == null) {
            return null;
        }
        if (!reception && !reservation.appartientA(idActeur)) {
            return null;
        }
        return reservation;
    }

    /** Annule une réservation si elle existe et n'est pas déjà annulée. */
    public boolean annuler(String idReservation, String idActeur, boolean reception) {
        Reservation reservation = trouver(idReservation);
        if (reservation == null) {
            return false;
        }
        if (!reception && !reservation.appartientA(idActeur)) {
            return false;
        }
        if (reservation.getStatut() == StatutReservation.ANNULEE) {
            return false;
        }

        reservation.annuler();
        notificationService.simuler(idActeur, "Réservation annulée : " + idReservation);
        return true;
    }

    /** Retourne une vue non modifiable des réservations. */
    public List<Reservation> getReservations() {
        return Collections.unmodifiableList(reservations);
    }

    private Reservation trouver(String idReservation) {
        if (reservations.isEmpty() || idReservation == null) {
            return null;
        }
        for (Reservation reservation : reservations) {
            if (Objects.equals(reservation.getId(), idReservation)) {
                return reservation;
            }
        }
        return null;
    }
}