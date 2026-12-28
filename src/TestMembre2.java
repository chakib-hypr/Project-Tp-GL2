import model.*;
import strategy.*;

public class TestMembre2 {
	
	
	static void verifier(String test, Object obtenu, Object attendu) {
		System.out.println((attendu.equals(obtenu) ? "OK    | " : "ECHEC | ") + test + " -> " + obtenu);
	}

	public static void main(String[] args) {
		ProduitSimple clavier = new ProduitSimple("Clavier", 2500, 10);
		PackProduit pack = new PackProduit("Pack Souris + Tapis");
		pack.ajouter(new ProduitSimple("Souris", 1500, 10));
		pack.ajouter(new ProduitSimple("Tapis", 300, 10));

		Panier panier = new Panier();
		panier.ajouterElement(clavier);
		panier.ajouterElement(pack);
		verifier("standard", panier.getTotalGeneral(), 4800.0);

		panier.setStrategieLivraison(new RelaisStrategy());
		verifier("relais", panier.getTotalGeneral(), 4650.0);
		panier.setStrategieLivraison(new ExpressStrategy());
		verifier("express", panier.getTotalGeneral(), 5700.0);
		verifier("montant commande", new Commande("CMD-1", panier).getMontantTotal(), 5700.0);

		panier.setStrategieLivraison(new StandardStrategy());
		panier.ajouterElement(clavier);
		verifier("standard gratuite", panier.getFraisLivraison(), 0.0);

		panier.retirerElement(clavier);
		verifier("apres retrait", panier.getSousTotal(), 4300.0);

		panier.vider();
		verifier("panier vide", panier.getTotalGeneral(), 0.0);
		try {
			new Commande("CMD-2", panier);
			System.out.println("ECHEC | commande vide acceptee");
		} catch (IllegalArgumentException e) {
			System.out.println("OK    | commande vide refusee");
		}
	}
}