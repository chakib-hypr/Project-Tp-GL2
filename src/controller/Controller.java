package controller;

import model.CatalogueManager;
import model.Panier;
import model.Commande;
import view.View;

/**
 * Relie les actions de la vue au modele.
 */
public class Controller {
    private final View view;
    private final CatalogueManager catalogue;
    private final Panier panier;
    private final Commande commande;

    public Controller(View view, Panier panier, Commande commande) {
        this.view = view;
        this.catalogue = CatalogueManager.getInstance();
        this.panier = panier;
        this.commande = commande;
    }

    public void demarrer() {
        int choix;
        do {
            view.afficherMenu();
            choix = view.lireEntier();
            try {
                switch (choix) {
                    case 1:
                        view.afficherMessage(catalogue.afficherCatalogue());
                        break;
                    case 2:
                        view.afficherMessage("Code produit :");
                        String code = view.lireTexte();
                        view.afficherMessage("Quantite :");
                        int quantite = view.lireEntier();
                        panier.ajouter(code, quantite);
                        view.afficherMessage("Produit ajoute.");
                        break;
                    case 3:
                        view.afficherMessage(panier.toString());
                        break;
                    case 4:
                        view.afficherMessage("Code produit :");
                        code = view.lireTexte();
                        view.afficherMessage("Nouvelle quantite :");
                        quantite = view.lireEntier();
                        panier.modifierQuantite(code, quantite);
                        view.afficherMessage("Quantite modifiee.");
                        break;
                    case 5:
                        view.afficherMessage("Code produit :");
                        panier.supprimer(view.lireTexte());
                        view.afficherMessage("Produit supprime.");
                        break;
                    case 6:
                        view.afficherMessage("Livraison : standard, express ou relais");
                        commande.setLivraison(view.lireTexte());
                        view.afficherMessage("Livraison modifiee.");
                        break;
                    case 7:
                        commande.valider();
                        view.afficherMessage("Commande validee.");
                        break;
                    case 0:
                        view.afficherMessage("Au revoir.");
                        break;
                    default:
                        view.afficherMessage("Choix invalide.");
                }
            } catch (RuntimeException e) {
                view.afficherMessage("Erreur : " + e.getMessage());
            }
        } while (choix != 0);
    }
}
