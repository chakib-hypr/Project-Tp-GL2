package view;

import java.util.Scanner;

/**
 * Interface utilisateur en mode console.
 */
public class ConsoleView implements View {
    private final Scanner scanner = new Scanner(System.in);

    @Override
    public void afficherMenu() {
        System.out.println("\n===== E-COMMERCE =====");
        System.out.println("1. Consulter le catalogue");
        System.out.println("2. Ajouter au panier");
        System.out.println("3. Afficher le panier");
        System.out.println("4. Modifier la quantite");
        System.out.println("5. Supprimer du panier");
        System.out.println("6. Choisir la livraison");
        System.out.println("7. Valider la commande");
        System.out.println("0. Quitter");
    }

    @Override
    public void afficherMessage(String message) {
        System.out.println(message);
    }

    @Override
    public String lireTexte() {
        return scanner.nextLine();
    }

    @Override
    public int lireEntier() {
        try {
            return Integer.parseInt(scanner.nextLine());
        } catch (NumberFormatException e) {
            return -1;
        }
    }
}
