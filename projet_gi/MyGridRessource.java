package projet_gi;

import gridsim.GridResource;
import gridsim.GridSim;
import gridsim.GridSimTags;
import gridsim.Gridlet;
import gridsim.ResourceCharacteristics;
import gridsim.net.Link;

import java.util.LinkedList;

import eduni.simjava.Sim_event;
import eduni.simjava.Sim_system;

public class MyGridRessource extends GridResource {
    public static final int MY_CUSTOM_GRIDLET_TAG = 100001;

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
            sim_get_next(ev); // Récupère le prochain événement

            if (ev.get_tag() == GridSimTags.END_OF_SIMULATION) {
                break; // Si fin de simulation, sortir de la boucle
            }

            if (ev.get_tag() == GridSimTags.GRIDLET_SUBMIT) {
                MyGridlet gridlet = (MyGridlet) ev.get_data();
                System.out.println("[" + super.get_name() + "] Reçu un Gridlet ID: " + gridlet.getGridletID());
                processGridlet(gridlet); // Ton calcul de produit scalaire ici
            } else {
                // Laisser GridSim gérer le reste normalement
                super.body();
            }
        }
    }

    public LinkedList<Integer> avoirRessource() {
        return GridSim.getGridResourceList();
    }

    @Override
    protected void processOtherEvent(Sim_event ev) {
        if (ev.get_tag() == MY_CUSTOM_GRIDLET_TAG) {
            MyGridlet gridlet = (MyGridlet) ev.get_data();
            System.out.println(" produit matricille de gridlet " + gridlet.getGridletID());
            processGridlet(gridlet); // Votre méthode de traitement
        } else {
            super.processOtherEvent(ev); // Gestion normale pour les autres tags
        }
    }

    private void processGridlet(MyGridlet gridlet) {
        if (gridlet instanceof MyGridlet) {
            MyGridlet myGridlet = (MyGridlet) gridlet;
            int[] ligne = myGridlet.getLigneA();
            int[] colonne = myGridlet.getColonneB();
            int produitScalaire = 0;

            for (int i = 0; i < ligne.length; i++) {
                produitScalaire += ligne[i] * colonne[i];
            }

            myGridlet.setResult(produitScalaire);
            System.out.println("Résultat produit scalaire: " + produitScalaire);

            try {
                myGridlet.setGridletStatus(Gridlet.SUCCESS);
            } catch (Exception e) {
                System.err.println("Erreur lors de la mise à jour du statut du Gridlet #" + gridlet.getGridletID()
                        + ": " + e.getMessage());
                return;
            }

            // Très important : on renvoie immédiatement, sans le laisser passer par le
            // scheduling normal
            super.send(myGridlet.getUserID(), GridSimTags.SCHEDULE_NOW, GridSimTags.GRIDLET_RETURN, myGridlet);
        }
    }

}
