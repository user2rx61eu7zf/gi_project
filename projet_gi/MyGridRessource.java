package projet_gi;

import gridsim.*;

import eduni.simjava.*;

public class MyGridRessource extends GridResource {

    public MyGridRessource(
            String name,
            double mipsRating,
            ResourceCharacteristics characteristics,
            ResourceCalendar resCalendar,
            LinkedList<PE> peList) throws Exception {
        super(name, mipsRating, characteristics, resCalendar, peList);
    }

    @Override
    protected void gridletFinished(Gridlet gridlet) {
        if (gridlet instanceof MyGridlet) {
            MyGridlet myGridlet = (MyGridlet) gridlet;

            // Effectuer un calcul sur le Gridlet
            myGridlet.computeResult(); // Supposons que tu as une méthode qui calcule le résultat

            // Logguer le résultat ou effectuer d'autres actions
            System.out.println("Gridlet terminé: " + myGridlet);
        }

        // Envoie le Gridlet terminé
        sendFinishGridlet(gridlet);
    }

    // Cette méthode peut être utilisée pour envoyer le Gridlet terminé
    private void sendFinishGridlet(Gridlet gridlet) {
        // Implémenter l'envoi de fin de Gridlet ici
        System.out.println("Envoi du Gridlet terminé: " + gridlet.getGridletID());
        super.send(super.output, 0.0, 20, new IO_data(gridlet, gridlet.getGridletOutputSize(), gridlet.getUserID()));
    }
}
