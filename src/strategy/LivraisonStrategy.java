package strategy;

public interface LivraisonStrategy {

	double calculerFrais(double sousTotal, int nombreArticles);

	String getNomStrategie();
}