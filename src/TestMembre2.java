import model.Commande;
import model.ElementPanier;
import model.Panier;
import strategy.ExpressStrategy;
import strategy.RelaisStrategy;

public class TestMembre2 {
	public static void main(String[] args) {
		ElementPanier clavier = new ElementPanier() {
			@Override
			public String getNom() {
				return "Clavier mécanique";
			}

			@Override
			public double getPrix() {
				return 2500.0;
			}

			@Override
			public boolean estDisponible(int quantite) {
				return true;
			}

			@Override
			public void retirerStock(int quantite) {
			}
		};

		ElementPanier packSourisTapis = new ElementPanier() {
			@Override
			public String getNom() {
				return "Pack Souris + Tapis";
			}

			@Override
			public double getPrix() {
				return 1800.0;
			}

			@Override
			public boolean estDisponible(int quantite) {
				return true;
			}

			@Override
			public void retirerStock(int quantite) {
			}
		};

		Panier panier = new Panier();
		panier.ajouterElement(clavier);
		panier.ajouterElement(packSourisTapis);

		System.out.println("Standard -> Total : " + panier.getTotalGeneral());

		panier.setStrategieLivraison(new RelaisStrategy());
		System.out.println("Relais   -> Total : " + panier.getTotalGeneral());

		panier.setStrategieLivraison(new ExpressStrategy());
		Commande commande = new Commande("CMD-001", panier);
		System.out.println(commande);
	}
}