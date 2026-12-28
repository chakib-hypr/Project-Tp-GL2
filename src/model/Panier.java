package model;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import strategy.LivraisonStrategy;
import strategy.StandardStrategy;

public class Panier {
	private final List<ElementPanier> elements = new ArrayList<>();
	private LivraisonStrategy strategieLivraison;

	public Panier() {
		this.strategieLivraison = new StandardStrategy();
	}

	public Panier(LivraisonStrategy strategieLivraison) {
		this();
		setStrategieLivraison(strategieLivraison);
	}

	public void ajouterElement(ElementPanier element) {
		if (element != null) {
			elements.add(element);
		}
	}

	public boolean retirerElement(ElementPanier element) {
		return elements.remove(element);
	}

	public void vider() {
		elements.clear();
	}

	public List<ElementPanier> getElements() {
		return Collections.unmodifiableList(elements);
	}

	public int getNombreArticles() {
		return elements.size();
	}

	public void setStrategieLivraison(LivraisonStrategy strategieLivraison) {
		if (strategieLivraison != null) {
			this.strategieLivraison = strategieLivraison;
		}
	}

	public LivraisonStrategy getStrategieLivraison() {
		return strategieLivraison;
	}

	public double getSousTotal() {
		double total = 0.0;
		for (ElementPanier element : elements) {
			total += element.getPrix();
		}
		return total;
	}

	public double getFraisLivraison() {
		return strategieLivraison.calculerFrais(getSousTotal(), getNombreArticles());
	}

	public double getTotalGeneral() {
		return getSousTotal() + getFraisLivraison();
	}
}