package model;

public interface ElementPanier {
    String getNom();

    double getPrix();

    boolean estDisponible(int quantite);

    void retirerStock(int quantite);
}