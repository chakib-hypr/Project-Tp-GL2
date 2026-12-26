package model;

public class ProduitSimple implements ElementPanier {
    private final String nom;
    private final double prix;
    private int stock;

    public ProduitSimple(String nom, double prix, int stock) {
        if (prix < 0 || stock < 0) {
            throw new IllegalArgumentException("Prix ou stock negatif");
        }
        this.nom = nom;
        this.prix = prix;
        this.stock = stock;
    }

    @Override
    public String getNom() { return nom; }

    @Override
    public double getPrix() { return prix; }

    public int getStock() { return stock; }

    @Override
    public boolean estDisponible(int quantite) {
        return quantite > 0 && stock >= quantite;
    }

    @Override
    public void retirerStock(int quantite) {
        if (!estDisponible(quantite)) {
            throw new IllegalStateException("Stock insuffisant pour " + nom);
        }
        stock -= quantite;
    }

    public void ajouterStock(int quantite) {
        if (quantite <= 0) {
            throw new IllegalArgumentException("Quantite invalide");
        }
        stock += quantite;
    }
}