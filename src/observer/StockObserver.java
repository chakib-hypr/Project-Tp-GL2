package observer;

import java.io.IOException;
import java.util.LinkedHashSet;
import java.util.Set;
import java.util.function.Consumer;

import model.CatalogueManager;
import model.Commande;
import model.ElementPanier;
import model.PackProduit;
import model.ProduitSimple;
import persistence.PersistanceFichier;

public class StockObserver implements Observateur {
    private final PersistanceFichier persistance;
    private final CatalogueManager catalogue;
    private final int seuil;
    private final Consumer<String> messages;

    public StockObserver(PersistanceFichier persistance, CatalogueManager catalogue,
                         int seuil, Consumer<String> messages) {
        this.persistance = persistance;
        this.catalogue = catalogue;
        this.seuil = seuil;
        this.messages = messages;
    }

    @Override
    public void actualiser(Commande c) {
        Set<ProduitSimple> produits = new LinkedHashSet<>();
        for (ElementPanier e : c.getArticles()) {
            collecter(e, produits);
        }
        for (ProduitSimple p : produits) {
            if (p.getStock() < seuil) {
                messages.accept("Alerte stock : " + p.getNom() + " (reste " + p.getStock() + ")");
            }
        }
        try {
            persistance.sauvegarderCatalogue(catalogue);
        } catch (IOException | IllegalArgumentException ex) {
            messages.accept("Sauvegarde du catalogue impossible : " + ex.getMessage());
        }
    }

    private void collecter(ElementPanier e, Set<ProduitSimple> produits) {
        if (e instanceof ProduitSimple) {
            produits.add((ProduitSimple) e);
        } else if (e instanceof PackProduit) {
            for (ElementPanier enfant : ((PackProduit) e).getElements()) {
                collecter(enfant, produits);
            }
        }
    }
}
