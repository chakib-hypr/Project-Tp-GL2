package strategy;

public class StandardStrategy implements LivraisonStrategy {
	@Override
	public double calculerFrais(double sousTotal, int nombreArticles) {
		if (nombreArticles <= 0) {
			return 0.0;
		}
		return sousTotal >= 5000.0 ? 0.0 : 500.0;
	}

	@Override
	public String getNomStrategie() {
		return "Livraison Standard";
	}
}