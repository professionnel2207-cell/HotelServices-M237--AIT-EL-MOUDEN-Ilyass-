package ma.est.hotelservices.service;

import java.util.ArrayList;
import java.util.List;
import ma.est.hotelservices.modele.Chambre;
import ma.est.hotelservices.modele.Demande;
import ma.est.hotelservices.modele.Reservation;

/* Recherche les chambres qui satisfont une demande. */
public class RechercheService {

    public List<Chambre> rechercher(List<Chambre> chambres, Demande demande,
                                    List<Reservation> reservations,
                                    DisponibiliteService disponibiliteService) {
        List<Chambre> resultat = new ArrayList<>();
        if (chambres == null || disponibiliteService == null || demande == null) {
            return resultat;
        }
        if (!demande.datesValides()) {
            return resultat;
        }

        for (Chambre chambre : chambres) {
            if (disponibiliteService.disponible(chambre, demande, reservations)) {
                resultat.add(chambre);
            }
        }
        return resultat;
    }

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