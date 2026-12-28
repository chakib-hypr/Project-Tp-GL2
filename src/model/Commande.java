package model;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;


public class Commande {
	private final String reference;
	private final LocalDateTime dateCreation;
	private final List<ElementPanier> articles;
	private final double sousTotal;
	private final double fraisLivraison;
	private final double montantTotal;
	private final String modeLivraison;
	private String statut;

	
	public Commande(String reference, Panier panier) {
		if (panier == null || panier.getElements().isEmpty()) {
			throw new IllegalArgumentException("Impossible de créer une commande à partir d'un panier vide.");
		}
		this.reference = reference;
		this.dateCreation = LocalDateTime.now();
		this.articles = new ArrayList<>(panier.getElements());
		this.sousTotal = panier.getSousTotal();
		this.fraisLivraison = panier.getFraisLivraison();
		this.montantTotal = panier.getTotalGeneral();
		this.modeLivraison = panier.getStrategieLivraison().getNomStrategie();
		this.statut = "VALIDEE";
	}

	public String getReference() {
		return reference;
	}

	public LocalDateTime getDateCreation() {
		return dateCreation;
	}

	public List<ElementPanier> getArticles() {
		return Collections.unmodifiableList(articles);
	}

	public double getSousTotal() {
		return sousTotal;
	}

	public double getFraisLivraison() {
		return fraisLivraison;
	}

	public double getMontantTotal() {
		return montantTotal;
	}

	public String getModeLivraison() {
		return modeLivraison;
	}

	public String getStatut() {
		return statut;
	}

	public void setStatut(String statut) {
		if (statut != null && !statut.isBlank()) {
			this.statut = statut;
		}
	}

	@Override
	public String toString() {
		return "Commande [" + reference + "] | Statut: " + statut + " | Livraison: " + modeLivraison + " | Sous-total: "
				+ sousTotal + " | Frais: " + fraisLivraison + " | Total: " + montantTotal;
	}
}