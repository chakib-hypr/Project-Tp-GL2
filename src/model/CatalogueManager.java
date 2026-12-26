package model;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class CatalogueManager {
    private static CatalogueManager instance;
    private final Map<String, ElementPanier> elements = new LinkedHashMap<>();

    private CatalogueManager() { }

    public static CatalogueManager getInstance() {
        if (instance == null) {
            instance = new CatalogueManager();
        }
        return instance;
    }

    public void ajouter(ElementPanier e) {
        elements.put(e.getNom().toLowerCase(), e);
    }

    public ElementPanier rechercher(String nom) {
        return elements.get(nom.toLowerCase());
    }

    public List<ElementPanier> getTous() {
        return new ArrayList<>(elements.values());
    }

    public void vider() {
        elements.clear();
    }
}