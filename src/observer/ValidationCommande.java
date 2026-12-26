package observer;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

import model.Commande;
import model.ElementPanier;
import model.PackProduit;
import model.ProduitSimple;

public class ValidationCommande {
    private final List<Observateur> observateurs = new ArrayList<>();
    private final Set<Commande> validees = new HashSet<>();

    public void ajouterObservateur(Observateur observateur) {
        observateurs.add(observateur);
    }

    public void valider(Commande commande) {
        if (validees.contains(commande)) {
            throw new IllegalStateException("Commande deja validee");
        }
        Map<ElementPanier, Integer> lignes = new LinkedHashMap<>();
        for (ElementPanier article : commande.getArticles()) {
            lignes.merge(article, 1, Integer::sum);
        }
        Map<ProduitSimple, Integer> besoins = new LinkedHashMap<>();
        for (Map.Entry<ElementPanier, Integer> ligne : lignes.entrySet()) {
            if (!ligne.getKey().estDisponible(ligne.getValue())) {
                throw new IllegalStateException("Stock insuffisant pour " + ligne.getKey().getNom());
            }
            cumuler(ligne.getKey(), ligne.getValue(), besoins);
        }
        for (Map.Entry<ProduitSimple, Integer> besoin : besoins.entrySet()) {
            if (!besoin.getKey().estDisponible(besoin.getValue())) {
                throw new IllegalStateException("Stock insuffisant pour " + besoin.getKey().getNom());
            }
        }
        besoins.forEach(ProduitSimple::retirerStock);
        validees.add(commande);
        for (Observateur observateur : observateurs) {
            observateur.actualiser(commande);
        }
    }

    private void cumuler(ElementPanier element, int quantite, Map<ProduitSimple, Integer> besoins) {
        if (element instanceof ProduitSimple) {
            besoins.merge((ProduitSimple) element, quantite, Integer::sum);
        } else if (element instanceof PackProduit) {
            for (ElementPanier enfant : ((PackProduit) element).getElements()) {
                cumuler(enfant, quantite, besoins);
            }
        }
    }
}
