import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import model.*;
import observer.*;
import persistence.PersistanceFichier;
import strategy.ExpressStrategy;
import strategy.StandardStrategy;

public class TestPartie3 {
    static int echecs = 0;

    static void verifier(String test, Object obtenu, Object attendu) {
        boolean ok = attendu.equals(obtenu);
        if (!ok) echecs++;
        System.out.println((ok ? "OK    | " : "ECHEC | ") + test + " -> " + obtenu
                + (ok ? "" : " (attendu " + attendu + ")"));
    }

    static int stock(CatalogueManager cat, String nom) {
        return ((ProduitSimple) cat.rechercher(nom)).getStock();
    }

    public static void main(String[] args) throws IOException {
        Path dossier = Files.createTempDirectory("gl2");
        Path fCat = dossier.resolve("catalogue.txt");
        Path fHist = dossier.resolve("historique.txt");
        List<String> messages = new ArrayList<>();
        PersistanceFichier pf = new PersistanceFichier(fCat, fHist, messages::add);
        CatalogueManager cat = CatalogueManager.getInstance();
        cat.vider();

        verifier("fichier absent", pf.chargerCatalogue(cat), false);
        verifier("historique absent", pf.lireHistorique().size(), 0);

        ProduitSimple souris = new ProduitSimple("Souris", 1500, 10);
        ProduitSimple clavier = new ProduitSimple("Clavier", 3000, 4);
        PackProduit gamer = new PackProduit("Pack Gamer");
        gamer.ajouter(souris);
        gamer.ajouter(clavier);
        PackProduit complet = new PackProduit("Pack Complet");
        complet.ajouter(gamer);
        complet.ajouter(new ProduitSimple("Casque", 2500, 8));

        cat.ajouter(complet);
        cat.ajouter(clavier);

        pf.sauvegarderCatalogue(cat);
        verifier("elements avant les packs", Files.readAllLines(fCat),
                Arrays.asList("S|Souris|1500.0|10", "S|Clavier|3000.0|4",
                        "P|Pack Gamer|Souris;Clavier", "S|Casque|2500.0|8",
                        "P|Pack Complet|Pack Gamer;Casque"));

        cat.vider();
        verifier("rechargement", pf.chargerCatalogue(cat), true);
        verifier("nombre recharge", cat.getTous().size(), 5);
        verifier("prix pack imbrique recharge", cat.rechercher("Pack Complet").getPrix(), 7000.0);
        cat.rechercher("Pack Gamer").retirerStock(1);
        verifier("pack lie au meme produit", stock(cat, "Souris"), 9);
        pf.chargerCatalogue(cat);

        messages.clear();
        Panier panier = new Panier();
        panier.ajouterElement(cat.rechercher("Pack Gamer"));
        panier.ajouterElement(cat.rechercher("Pack Gamer"));
        panier.setStrategieLivraison(new ExpressStrategy());
        Commande commande = new Commande("CMD-1", panier);
        ValidationCommande validation = new ValidationCommande();
        validation.ajouterObservateur(new StockObserver(pf, cat, 3, messages::add));
        validation.ajouterObservateur(new JournalObserver(pf, messages::add));
        validation.valider(commande);
        verifier("alerte apres commande", messages,
                Arrays.asList("Alerte stock : Clavier (reste 2)"));
        verifier("une ligne d'historique", pf.lireHistorique().size(), 1);
        verifier("contenu historique",
                pf.lireHistorique().get(0).matches(".*\\|10400\\.0\\|.*\\|Pack Gamer x2"), true);
        cat.vider();
        pf.chargerCatalogue(cat);
        verifier("stock souris persiste", stock(cat, "Souris"), 8);
        verifier("stock clavier persiste", stock(cat, "Clavier"), 2);

        messages.clear();
        Panier trop = new Panier();
        for (int i = 0; i < 50; i++) trop.ajouterElement(cat.rechercher("Clavier"));
        Commande refusee = new Commande("CMD-2", trop);
        ValidationCommande controle = new ValidationCommande();
        controle.ajouterObservateur(new JournalObserver(pf, messages::add));
        try {
            controle.valider(refusee);
            verifier("commande refusee", "aucune exception", "exception");
        } catch (IllegalStateException e) {
            verifier("refus sans historique", pf.lireHistorique().size(), 1);
        }

        Panier mixte = new Panier(new StandardStrategy());
        mixte.ajouterElement(cat.rechercher("Pack Gamer"));
        mixte.ajouterElement(cat.rechercher("Clavier"));
        mixte.ajouterElement(cat.rechercher("Clavier"));
        try {
            new ValidationCommande().valider(new Commande("CMD-3", mixte));
            verifier("stock partage", "aucune exception", "exception");
        } catch (IllegalStateException e) {
            verifier("stock partage : souris intacte", stock(cat, "Souris"), 8);
            verifier("stock partage : clavier intact", stock(cat, "Clavier"), 2);
        }

        pf.sauvegarderHistorique(commande);
        verifier("historique en ajout", pf.lireHistorique().size(), 2);

        Files.write(fCat, Arrays.asList("\uFEFFS|Ecran|20000.0|2", "n'importe quoi",
                "S|Bad|abc|1", "S|Neg|10.0|-1", "S|Nan|NaN|1", "S|ecran|1.0|1",
                "P|Pack X|Inconnu", ""), StandardCharsets.UTF_8);
        messages.clear();
        pf.chargerCatalogue(cat);
        verifier("seule la ligne valide reste", cat.getTous().size(), 1);
        verifier("lignes signalees", messages.size(), 6);

        List<String> avant = Files.readAllLines(fCat);
        cat.ajouter(new ProduitSimple("A|B", 1, 1));
        try {
            pf.sauvegarderCatalogue(cat);
            verifier("nom interdit", "aucune exception", "exception");
        } catch (IllegalArgumentException e) {
            verifier("ancien fichier intact", Files.readAllLines(fCat), avant);
        }

        cat.vider();
        PackProduit a = new PackProduit("A");
        PackProduit b = new PackProduit("B");
        a.ajouter(b);
        b.ajouter(a);
        cat.ajouter(a);
        try {
            pf.sauvegarderCatalogue(cat);
            verifier("cycle", "aucune exception", "exception");
        } catch (IllegalArgumentException e) {
            verifier("cycle detecte", e.getMessage(), "Pack circulaire : A");
        }

        System.out.println(echecs == 0 ? "TOUS LES TESTS PASSENT" : echecs + " ECHEC(S)");
    }
}
