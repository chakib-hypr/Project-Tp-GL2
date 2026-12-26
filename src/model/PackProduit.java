package model;

import java.util.ArrayList;
import java.util.List;

public class PackProduit implements ElementPanier {
    private final String nom;
    private final List<ElementPanier> elements = new ArrayList<>();

    public PackProduit(String nom) {
        this.nom = nom;
    }

    public void ajouter(ElementPanier e) {
        if (e == this || elements.contains(e)) {
            throw new IllegalArgumentException("Element invalide ou deja dans le pack");
        }
        elements.add(e);
    }

    public void retirer(ElementPanier e) {
        elements.remove(e);
    }

    public List<ElementPanier> getElements() {
        return new ArrayList<>(elements);
    }

    @Override
    public String getNom() { return nom; }

    @Override
    public double getPrix() {
        double total = 0;
        for (ElementPanier e : elements) {
            total += e.getPrix();
        }
        return total;
    }

    @Override
    public boolean estDisponible(int quantite) {
        if (elements.isEmpty()) return false;
        for (ElementPanier e : elements) {
            if (!e.estDisponible(quantite)) return false;
        }
        return true;
    }

    @Override
    public void retirerStock(int quantite) {
        if (!estDisponible(quantite)) {
            throw new IllegalStateException("Stock insuffisant pour " + nom);
        }
        for (ElementPanier e : elements) {
            e.retirerStock(quantite);
        }
    }
}