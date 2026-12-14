package ma.est.hotelservices.service;

import java.util.List;
import ma.est.hotelservices.modele.Chambre;
import ma.est.hotelservices.modele.Demande;
import ma.est.hotelservices.modele.Reservation;

/** Vérifie si une chambre peut accepter une demande. */
public class DisponibiliteService {

    /** Indique si la chambre peut accepter la demande. */
    public boolean disponible(Chambre chambre, Demande demande,
                              List<Reservation> reservations) {
        if (chambre == null || demande == null || !demande.datesValides()) {
            return false;
        }
        if (!capaciteValide(chambre, demande)) {
            return false;
        }
        return !aConflit(chambre, demande, reservations);
    }

    private boolean capaciteValide(Chambre chambre, Demande demande) {
        int personnes = demande.getNombrePersonnes();
        return personnes > 0 && personnes <= chambre.getCapacite();
    }

    private boolean aConflit(Chambre chambre, Demande demande,
                            List<Reservation> reservations) {
        if (reservations == null) {
            return false;
        }
        for (Reservation reservation : reservations) {
            if (reservation.estEnConflit(chambre, demande)) {
                return true;
            }
        }
        return false;
    }
}
