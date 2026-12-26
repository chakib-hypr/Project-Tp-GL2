import model.*;

public class Main {
    public static void main(String[] args) {
        CatalogueManager cat = CatalogueManager.getInstance();

        ProduitSimple souris = new ProduitSimple("Souris", 1500, 10);
        ProduitSimple clavier = new ProduitSimple("Clavier", 3000, 5);
        PackProduit gamer = new PackProduit("Pack Gamer");
        gamer.ajouter(souris);
        gamer.ajouter(clavier);

        cat.ajouter(souris);
        cat.ajouter(clavier);
        cat.ajouter(gamer);

        System.out.println("Prix pack : " + gamer.getPrix());
        gamer.retirerStock(2);
        System.out.println("Souris : " + souris.getStock());
        System.out.println("Clavier : " + clavier.getStock());
        System.out.println("Pack x4 ? " + gamer.estDisponible(4));
        System.out.println("Meme catalogue ? "
                + (CatalogueManager.getInstance() == cat));
    }
}