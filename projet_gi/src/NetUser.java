package projet_gi.src;

import java.util.*;
import eduni.simjava.Sim_event;
import gridsim.*;
import gridsim.net.*;
import gridsim.util.SimReport;

/**
 * This class creates Gridlets for matrix multiplication and submits them to
 * GridResources
 */
class NetUser extends GridSim {
    private int myId_;
    private String name_;
    private GridletList list_;
    private GridletList receiveList_;
    private SimReport report_;
    private int[][] matA;
    private int[][] matB;
    private int[][] matC;

    /**
     * Creates a new NetUser object with matrices
     */
    NetUser(String name, int[][] matA, int[][] matB, int totalGridlet,
            double baud_rate, double delay, int MTU, boolean trace_flag) throws Exception {
        super(name, new SimpleLink(name + "_link", baud_rate, delay, MTU));
        this.matA = matA;
        this.matB = matB;
        this.matC = new int[matA.length][matB[0].length]; // dimensions compatibles
        this.name_ = name;
        this.receiveList_ = new GridletList();
        this.list_ = new GridletList();

        if (trace_flag) {
            report_ = new SimReport(name);
        }

        this.myId_ = super.getEntityId(name);
        write("Creating grid user: " + name + ", ID: " + this.myId_);
        write("===============================================");
        write(name + ": Creating " + totalGridlet + " Gridlets");
        this.createGridlets(this.getEntityId(name));
        write("===============================================");
    }

    public void body() {
        super.gridSimHold(10.0);
        LinkedList resList = super.getGridResourceList();
        // System.out.println(resList);
        int totalResource = resList.size();
        int[] resourceID = new int[totalResource];
        String[] resourceName = new String[totalResource];

        for (int i = 0; i < totalResource; i++) {
            resourceID[i] = ((Integer) resList.get(i)).intValue();
            resourceName[i] = GridSim.getEntityName(resourceID[i]);
        }

        // Submit Gridlets
        write("===============================================");
        MyGridlet gl;

        for (int i = 0; i < list_.size(); i++) {
            if (totalResource == 0) {
                write(name_ + ": Aucune ressource disponible !");
                break;
            }

            // Sélectionne la ressource cible via round-robin
            int targetResourceIndex = i % totalResource;
            gl = (MyGridlet) list_.get(i);

            write(name_ + " sending Gridlet #" + gl.getGridletID() + " to " + resourceName[targetResourceIndex]
                    + " : " + Arrays.toString(gl.getLigneA()) + " " + Arrays.toString(gl.getColonneB()));

            // Envoi à UNE seule ressource (celle sélectionnée par round-robin)
            super.send(
                    resourceID[targetResourceIndex], // ID de la ressource cible
                    GridSimTags.SCHEDULE_NOW,
                    MyGridRessource.MY_GRIDLET_SUBMIT,
                    gl);

        }
        write("===============================================");
        // Receive results
        super.gridSimHold(5);
        write("===============================================");
        for (int i = 0; i < list_.size(); i++) {
            Sim_event ev = new Sim_event();
            sim_get_next(ev);
            if (ev.get_tag() == GridSimTags.GRIDLET_RETURN) {
                gl = (MyGridlet) ev.get_data();
                receiveList_.add(gl);
                int ligneIndex = gl.getRow();
                int colonneIndex = gl.getCol();
                int valeur = gl.getResult();
                matC[ligneIndex][colonneIndex] = valeur;

                write(name_ + " received Gridlet #" + gl.getGridletID() + " at " + GridSim.clock() + " : "
                        + gl.getResult());

            } else {
                write(name_ + " : Événement inattendu avec tag = " + ev.get_tag());
            }

        }
        write("===============================================");
        /*
         * Ping
         * for (int i = 0; i < resourceID.length; i++) {
         * InfoPacket pkt = super.pingBlockingCall(resourceID[i], 500);
         * write("\n--- " + name_ + " ---");
         * write(pkt.toString());
         * write("--- " + name_ + " ---\n");
         * }
         */
        shutdownUserEntity();
        terminateIOEntities();

        if (report_ != null) {
            report_.finalWrite();
        }
        write("Matrice C = ");
        NetEx02.printMatrice(matC);
        write("===============================================");
        // write(name_ + ": Completed at " + GridSim.clock());

    }

    public GridletList getGridletList() {
        return receiveList_;
    }

    private void createGridlets(int userID) {

        for (int i = 0; i < matA.length; i++) {
            for (int j = 0; j < matB[0].length; j++) {
                int[] ligne = matA[i];
                int[] colonne = new int[matB.length];
                for (int k = 0; k < matB.length; k++) {
                    colonne[k] = matB[k][j];
                }

                int id = Integer.parseInt(Integer.toString(i + 1) + Integer.toString(j + 1));
                long length = 2 * ligne.length - 1; // 2 * nombre de colonnes de matA - 1
                long dataInput = (ligne.length + colonne.length) * Integer.BYTES;
                long dataOutput = 1;

                MyGridlet gl = new MyGridlet(id, length, dataInput, dataOutput, ligne, colonne, i, j);
                gl.setUserID(userID);
                /*
                 * System.out.println("hello");
                 * System.out.println("hello");
                 * System.out.println(gl.getGridletID());
                 */

                list_.add(gl);

                write("Created Gridlet " + gl.getGridletID() +
                        " for C[" + (i + 1) + "][" + (j + 1) + "]" +
                        " et contient ligneA " + Arrays.toString(ligne) +
                        " et la colonneB " + Arrays.toString(colonne));

                // System.out.println(Arrays.toString(matA[i]));

                // for (int k = 0; k < matB.length; k++) {
                // System.out.println(matB[k][i]);
                // }

                // write("==============");
                // System.out.println("malist est " + list_);
            }
        }

    }

    private void write(String msg) {
        System.out.println(msg);
        if (report_ != null) {
            report_.write(msg);
        }
    }

}