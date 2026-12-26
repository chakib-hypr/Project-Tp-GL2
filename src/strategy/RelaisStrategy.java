package strategy;

public class RelaisStrategy implements LivraisonStrategy {
	@Override
	public double calculerFrais(double sousTotal, int nombreArticles) {
		if (nombreArticles <= 0) {
			return 0.0;
		}
		return 350.0;
	}

	@Override
	public String getNomStrategie() {
		return "Point Relais";
	}
}