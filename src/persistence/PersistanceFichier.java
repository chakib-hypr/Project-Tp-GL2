package persistence;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.AtomicMoveNotSupportedException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.nio.file.StandardOpenOption;
import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.function.Consumer;

import model.CatalogueManager;
import model.Commande;
import model.ElementPanier;
import model.PackProduit;
import model.ProduitSimple;

public class PersistanceFichier {
    private final Path fichierCatalogue;
    private final Path fichierHistorique;
    private final Consumer<String> messages;

    public PersistanceFichier(Path fichierCatalogue, Path fichierHistorique,
                              Consumer<String> messages) {
        this.fichierCatalogue = fichierCatalogue;
        this.fichierHistorique = fichierHistorique;
        this.messages = messages;
    }

    public void sauvegarderCatalogue(CatalogueManager c) throws IOException {
        Map<String, ElementPanier> ecrits = new LinkedHashMap<>();
        List<String> lignes = new ArrayList<>();
        for (ElementPanier e : c.getTous()) {
            ecrire(e, ecrits, new LinkedHashSet<>(), lignes);
        }

        Path temporaire = fichierCatalogue.resolveSibling(fichierCatalogue.getFileName() + ".tmp");
        Files.write(temporaire, lignes, StandardCharsets.UTF_8);
        try {
            Files.move(temporaire, fichierCatalogue,
                    StandardCopyOption.REPLACE_EXISTING, StandardCopyOption.ATOMIC_MOVE);
        } catch (AtomicMoveNotSupportedException ex) {
            Files.move(temporaire, fichierCatalogue, StandardCopyOption.REPLACE_EXISTING);
        }
    }

    private void ecrire(ElementPanier e, Map<String, ElementPanier> ecrits,
                        Set<ElementPanier> enCours, List<String> lignes) {
        String nom = verifierNom(e.getNom());
        String cle = nom.toLowerCase();
        ElementPanier deja = ecrits.get(cle);
        if (deja != null) {
            if (deja != e) {
                throw new IllegalArgumentException("Deux elements portent le nom " + nom);
            }
            return;
        }
        if (!enCours.add(e)) {
            throw new IllegalArgumentException("Pack circulaire : " + nom);
        }
        if (e instanceof ProduitSimple) {
            ProduitSimple p = (ProduitSimple) e;
            lignes.add("S|" + nom + "|" + p.getPrix() + "|" + p.getStock());
        } else if (e instanceof PackProduit) {
            List<String> noms = new ArrayList<>();
            for (ElementPanier enfant : ((PackProduit) e).getElements()) {
                ecrire(enfant, ecrits, enCours, lignes);
                noms.add(enfant.getNom());
            }
            lignes.add("P|" + nom + "|" + String.join(";", noms));
        } else {
            throw new IllegalArgumentException("Type non pris en charge : " + nom);
        }
        enCours.remove(e);
        ecrits.put(cle, e);
    }

    public boolean chargerCatalogue(CatalogueManager c) throws IOException {
        if (Files.notExists(fichierCatalogue)) {
            return false;
        }
        List<String> lignes = Files.readAllLines(fichierCatalogue, StandardCharsets.UTF_8);
        Map<String, ElementPanier> lus = new LinkedHashMap<>();
        for (int i = 0; i < lignes.size(); i++) {
            String ligne = lignes.get(i).replace("\uFEFF", "");
            if (ligne.trim().isEmpty()) {
                continue;
            }
            try {
                ElementPanier e = lireLigne(ligne, lus);
                if (lus.putIfAbsent(e.getNom().toLowerCase(), e) != null) {
                    throw new IllegalArgumentException("nom en double");
                }
            } catch (IllegalArgumentException ex) {
                messages.accept("Ligne " + (i + 1) + " ignoree : " + ex.getMessage());
            }
        }
        c.vider();
        for (ElementPanier e : lus.values()) {
            c.ajouter(e);
        }
        return true;
    }

    private ElementPanier lireLigne(String ligne, Map<String, ElementPanier> lus) {
        String[] champs = ligne.split("\\|", -1);
        if (champs.length == 4 && champs[0].equals("S")) {
            double prix = Double.parseDouble(champs[2]);
            if (!Double.isFinite(prix)) {
                throw new IllegalArgumentException("prix invalide");
            }
            return new ProduitSimple(verifierNom(champs[1]), prix, Integer.parseInt(champs[3]));
        }
        if (champs.length == 3 && champs[0].equals("P")) {
            PackProduit pack = new PackProduit(verifierNom(champs[1]));
            if (!champs[2].isEmpty()) {
                for (String nom : champs[2].split(";", -1)) {
                    ElementPanier enfant = lus.get(nom.toLowerCase());
                    if (enfant == null) {
                        throw new IllegalArgumentException("element inconnu : " + nom);
                    }
                    pack.ajouter(enfant);
                }
            }
            return pack;
        }
        throw new IllegalArgumentException("format inconnu");
    }

    public void sauvegarderHistorique(Commande c) throws IOException {
        List<String> articles = new ArrayList<>();
        Map<ElementPanier, Integer> quantites = new LinkedHashMap<>();
        for (ElementPanier article : c.getArticles()) {
            quantites.merge(article, 1, Integer::sum);
        }
        for (Map.Entry<ElementPanier, Integer> l : quantites.entrySet()) {
            articles.add(verifierNom(l.getKey().getNom()) + " x" + l.getValue());
        }
        String ligne = LocalDateTime.now().truncatedTo(ChronoUnit.SECONDS)
                + "|" + c.getMontantTotal()
                + "|" + c.getModeLivraison()
                + "|" + String.join(";", articles);
        Files.write(fichierHistorique, Collections.singletonList(ligne), StandardCharsets.UTF_8,
                StandardOpenOption.CREATE, StandardOpenOption.APPEND);
    }

    public List<String> lireHistorique() throws IOException {
        if (Files.notExists(fichierHistorique)) {
            return new ArrayList<>();
        }
        return Files.readAllLines(fichierHistorique, StandardCharsets.UTF_8);
    }

    private static String verifierNom(String nom) {
        if (nom == null || nom.trim().isEmpty() || nom.contains("|") || nom.contains(";")
                || nom.contains("\n") || nom.contains("\r")) {
            throw new IllegalArgumentException("Nom invalide : " + nom);
        }
        return nom;
    }
}
