package observer;

import java.io.IOException;
import java.util.function.Consumer;

import model.Commande;
import persistence.PersistanceFichier;

public class JournalObserver implements Observateur {
    private final PersistanceFichier persistance;
    private final Consumer<String> messages;

    public JournalObserver(PersistanceFichier persistance, Consumer<String> messages) {
        this.persistance = persistance;
        this.messages = messages;
    }

    @Override
    public void actualiser(Commande c) {
        try {
            persistance.sauvegarderHistorique(c);
        } catch (IOException | IllegalArgumentException ex) {
            messages.accept("Ecriture de l'historique impossible : " + ex.getMessage());
        }
    }
}
