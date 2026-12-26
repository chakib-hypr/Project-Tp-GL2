import model.*;

public class TestPartie1 {
    static void verifier(String test, Object obtenu, Object attendu) {
        boolean ok = obtenu.equals(attendu);
        System.out.println((ok ? "OK   " : "ECHEC") + " | " + test
                + " -> " + obtenu + (ok ? "" : " (attendu " + attendu + ")"));
    }

    public static void main(String[] args) {
        ProduitSimple souris = new ProduitSimple("Souris", 1500, 10);
        ProduitSimple clavier = new ProduitSimple("Clavier", 3000, 5);
        PackProduit gamer = new PackProduit("Pack Gamer");
        gamer.ajouter(souris);
        gamer.ajouter(clavier);

        verifier("estDisponible(10)", souris.estDisponible(10), true);
        verifier("estDisponible(11)", souris.estDisponible(11), false);
        souris.retirerStock(3);
        verifier("stock souris apres retrait 3", souris.getStock(), 7);

        try {
            souris.retirerStock(50);
            System.out.println("ECHEC | exception attendue");
        } catch (IllegalStateException e) {
            verifier("stock apres exception", souris.getStock(), 7);
        }

        verifier("prix pack", gamer.getPrix(), 4500.0);
        gamer.retirerStock(2);
        verifier("souris apres pack", souris.getStock(), 5);
        verifier("clavier apres pack", clavier.getStock(), 3);
        verifier("pack disponible x4", gamer.estDisponible(4), false);

        ProduitSimple casque = new ProduitSimple("Casque", 2500, 4);
        PackProduit complet = new PackProduit("Pack Complet");
        complet.ajouter(gamer);
        complet.ajouter(casque);
        verifier("prix pack imbrique", complet.getPrix(), 7000.0);
        complet.retirerStock(1);
        verifier("clavier apres imbrique", clavier.getStock(), 2);
        verifier("casque apres imbrique", casque.getStock(), 3);

        CatalogueManager cat = CatalogueManager.getInstance();
        cat.ajouter(souris);
        cat.ajouter(gamer);
        verifier("singleton", CatalogueManager.getInstance() == cat, true);
        verifier("recherche casse", cat.rechercher("SOURIS") == souris, true);
        verifier("recherche inconnu", cat.rechercher("xyz") == null, true);
        verifier("nombre elements", cat.getTous().size(), 2);
    }
}