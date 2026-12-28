import controller.Controller;
import model.Panier;
import model.Commande;
import view.ConsoleView;
import view.View;

/**
 * Point d'entree de l'application.
 */
public class Main {
    public static void main(String[] args) {
        View view = new ConsoleView();
        Panier panier = new Panier();
        Commande commande = new Commande(panier);
        Controller controller = new Controller(view, panier, commande);
        controller.demarrer();
    }
}
