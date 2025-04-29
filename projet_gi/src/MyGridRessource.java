package projet_gi.src;

import gridsim.GridResource;
import gridsim.GridSim;
import gridsim.GridSimTags;
import gridsim.Gridlet;
import gridsim.ResourceCharacteristics;
import gridsim.net.Link;

import java.util.LinkedList;
import eduni.simjava.Sim_event;

public class MyGridRessource extends GridResource {
    public static final int MY_GRIDLET_SUBMIT = 100001;

    public MyGridRessource(String name, Link link, long seed,
            ResourceCharacteristics characteristics,
            double peakLoad, double offPeakLoad, double holidayLoad,
            LinkedList weekends, LinkedList holidays) throws Exception {
        super(name, link, seed, characteristics, peakLoad, offPeakLoad, holidayLoad, weekends, holidays);

    }

    @Override
    public void body() {

        super.send(super.get_id(), GridSimTags.SCHEDULE_NOW,
                GridSimTags.RESOURCE_CHARACTERISTICS,
                this.getResourceCharacteristics());

        // Boucle infinie pour traiter les événements
        while (true) {
            Sim_event ev = new Sim_event();

            sim_get_next(ev);

            if (ev.get_tag() == GridSimTags.END_OF_SIMULATION) {
                break;
            }

            super.body();

        }
    }

    public LinkedList<Integer> avoirRessource() {
        return GridSim.getGridResourceList();
    }

    @Override
    protected void processOtherEvent(Sim_event ev) {
        if (ev.get_tag() == MY_GRIDLET_SUBMIT) {
            MyGridlet gridlet = (MyGridlet) ev.get_data();
            calculGridlet(gridlet);
            System.out.println(
                    " produit matricille de gridlet " + "#" + gridlet.getGridletID() + " = " + gridlet.getResult());
        } else {
            super.processOtherEvent(ev);
        }

    }

    private void calculGridlet(MyGridlet gridlet) {

        if (gridlet instanceof MyGridlet) {
            MyGridlet myGridlet = (MyGridlet) gridlet;
            int[] ligne = myGridlet.getLigneA();
            int[] colonne = myGridlet.getColonneB();
            int produitScalaire = 0;

            for (int i = 0; i < ligne.length; i++) {
                produitScalaire += ligne[i] * colonne[i];
            }

            myGridlet.setResult(produitScalaire);

            try {
                myGridlet.setGridletStatus(Gridlet.SUCCESS);
            } catch (Exception e) {
                System.err.println("Erreur lors de la mise à jour du statut du Gridlet #" + gridlet.getGridletID()
                        + ": " + e.getMessage());
                return;
            }

            super.send(myGridlet.getUserID(), GridSimTags.SCHEDULE_NOW, GridSimTags.GRIDLET_RETURN, myGridlet);
        }
    }

}
