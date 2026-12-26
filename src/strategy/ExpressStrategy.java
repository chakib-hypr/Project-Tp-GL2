package strategy;

public class ExpressStrategy implements LivraisonStrategy {
	@Override
	public double calculerFrais(double sousTotal, int nombreArticles) {
		if (nombreArticles <= 0) {
			return 0;
		}
		return 1200 + (nombreArticles * 100);
	}

	@Override
	public String getNomStrategie() {
		return "Livraison Express";
	}
}