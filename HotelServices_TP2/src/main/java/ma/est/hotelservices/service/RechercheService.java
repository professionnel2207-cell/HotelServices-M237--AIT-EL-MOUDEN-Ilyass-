package ma.est.hotelservices.service;

import java.util.ArrayList;
import java.util.List;
import ma.est.hotelservices.modele.Chambre;
import ma.est.hotelservices.modele.Demande;
import ma.est.hotelservices.modele.Reservation;

/** Recherche les chambres qui satisfont une demande. */
public class RechercheService {

    /** Retourne les chambres disponibles pour la demande. */
    public List<Chambre> rechercher(List<Chambre> chambres, Demande demande,
                                    List<Reservation> reservations,
                                    DisponibiliteService disponibiliteService) {
        List<Chambre> resultat = new ArrayList<>();
        if (!entreesValides(chambres, demande, disponibiliteService)) {
            return resultat;
        }
        for (Chambre chambre : chambres) {
            if (disponibiliteService.disponible(chambre, demande, reservations)) {
                resultat.add(chambre);
            }
        }
        return resultat;
    }

    private boolean entreesValides(List<Chambre> chambres, Demande demande,
                                   DisponibiliteService disponibiliteService) {
        return chambres != null
                && demande != null
                && disponibiliteService != null
                && demande.datesValides();
    }

    /** Convertit une capacité textuelle en entier ou 0 si invalide. */
    public int convertirCapacite(String texte) {
        if (texte == null || texte.isBlank()) {
            return 0;
        }
        try {
            return Integer.parseInt(texte.trim());
        } catch (NumberFormatException e) {
            return 0;
        }
    }
}
