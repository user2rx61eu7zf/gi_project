package projet_gi.src;

import gridsim.*;
import gridsim.net.*;

import java.util.*;

public class NetEx02 {
    private static GridletList glList;

    private static ArrayList<MyGridRessource> ressources = new ArrayList<>();

    public static ArrayList<MyGridRessource> getRessources() {
        return ressources;
    }

    public static void main(String[] args) {

        Scanner scanner = new Scanner(System.in);
        glList = new GridletList();
        int[] dims = getMatriceDim(scanner);

        int[][] mat1 = genrateRandMatrice(dims[0], dims[1]);
        int[][] mat2 = genrateRandMatrice(dims[1], dims[2]);

        System.out.println("\nMatrice 1 :\n");
        printMatrice(mat1);

        System.out.println("\nMatrice 2 :\n");
        printMatrice(mat2);

        scanner.close();

        try {
           
            int num_user = 1; // number of grid users
            Calendar calendar = Calendar.getInstance();

           
            boolean trace_flag = false;

           
            GridSim.init(num_user, calendar, trace_flag);

        

            double baud_rate = 1000; 
            double propDelay = 10; 
            int mtu = 1500; 
            int i = 0;

        
            int totalResource = 2;
            ArrayList<MyGridRessource> resList = new ArrayList<>(totalResource);

            for (i = 0; i < totalResource; i++) {
                MyGridRessource res = createGridResource("Res_" + i, baud_rate, propDelay, mtu);

                if (res != null) {
                    resList.add(res);
                    ressources.add(res);
                    System.err.println(" création de Res_" + i + " : " + res.get_id());

                } else {
                    System.err.println("Échec de la création de Res_" + i);
                }
            }

            
            int totalGridlet = mat1.length * mat2[0].length;

          
            ArrayList<NetUser> userList = new ArrayList<>(num_user);
            for (i = 0; i < num_user; i++) {
                
                NetUser user = new NetUser("User_" + i, mat1, mat2, totalGridlet, baud_rate,
                        propDelay, mtu, trace_flag);

                
                userList.add(user);
            }

          
            Router r1 = new RIPRouter("router1", trace_flag); // router 1
            Router r2 = new RIPRouter("router2", trace_flag); // router 2

           
            NetUser obj = null;
            for (i = 0; i < userList.size(); i++) {
                /rSched_" + i);
                obj = (NetUser) userList.get(i);
                r1.attachHost(obj, userSched);
            }

           
            GridResource resObj = null;
            for (i = 0; i < resList.size(); i++) {
                FIFOScheduler resSched = new FIFOScheduler("GridResSched_" + i);
                resObj = (GridResource) resList.get(i);
                r2.attachHost(resObj, resSched);
            }

           
            baud_rate = 10000;
            Link link = new SimpleLink("r1_r2_link", baud_rate, propDelay, mtu);
            FIFOScheduler r1Sched = new FIFOScheduler("r1_Sched");
            FIFOScheduler r2Sched = new FIFOScheduler("r2_Sched");

            // attach r2 to r1
            r1.attachRouter(r2, link, r1Sched, r2Sched);

           
            GridSim.startGridSimulation();


            for (i = 0; i < userList.size(); i++) {
                obj = (NetUser) userList.get(i);
                glList = obj.getGridletList();
                printGridletList(glList, obj.get_name(), false);
                // System.out.println(glList);
                // System.out.println("ICI");// m3amra avec les bon gridlet

            }

            System.out.println("\nFinish network example ...");
        } catch (Exception e) {
            e.printStackTrace();
            System.out.println("Unwanted errors happen");
        }
    }

 
    private static MyGridRessource createGridResource(String name,
            double baud_rate, double delay, int MTU) {
        System.out.println();
        
        MachineList mList = new MachineList();

   
        mList.add(new Machine(0, 4, mipsRating)); // First Machine

      
        mList.add(new Machine(1, 4, mipsRating)); // Second Machine
        mList.add(new Machine(2, 2, mipsRating)); // Third Machine

        String arch = "Sun Ultra"; 
        String os = "Solaris"; 
        double time_zone = 9.0;
        double cost = 3.0;

        ResourceCharacteristics resConfig = new ResourceCharacteristics(
                arch, os, mList, ResourceCharacteristics.TIME_SHARED,
                time_zone, cost);

  
        long seed = 11L * 13 * 17 * 19 * 23 + 1;
        double peakLoad = 0.0; 
        double offPeakLoad = 0.0; 
        double holidayLoad = 0.0; 

      
        LinkedList Weekends = new LinkedList();
        Weekends.add(new Integer(Calendar.SATURDAY));
        Weekends.add(new Integer(Calendar.SUNDAY));

    
        LinkedList Holidays = new LinkedList();
        MyGridRessource gridRes = null;
        try {
           
            gridRes = new MyGridRessource(name,
                    new SimpleLink(name + "_link", baud_rate, delay, MTU),
                    seed, resConfig, peakLoad, offPeakLoad, holidayLoad,
                    Weekends, Holidays);

        } catch (Exception e) {
            e.printStackTrace();

        }

        // System.out.println(" Une Ressource Cree (name: " + name +
        // " - id: " + gridRes.get_id() + ")");
        // System.out.println(gridRes);
        // gridRes.hallo();

        return gridRes;
    }

 
    private static void printGridletList(GridletList list, String name,
            boolean detail) {
        int size = list.size();
        Gridlet gridlet = null;

        // String indent = " ";
        // System.out.println();
        // System.out.println("============= OUTPUT for " + name + " ==========");
        // System.out.println("Gridlet ID" + indent + "STATUS" + indent +
        // "Resource ID" + indent + "Cost");

    
        int i = 0;
        for (i = 0; i < size; i++) {
            gridlet = (Gridlet) list.get(i);
            // System.out.print(indent + gridlet.getGridletID() + indent
            // + indent);

            // System.out.print(gridlet.getGridletStatusString());

            // System.out.println(indent + indent + gridlet.getResourceID() +
            // indent + indent + gridlet.getProcessingCost());
        }

        if (detail == true) {
            // a loop to print each Gridlet's history
            for (i = 0; i < size; i++) {
                // gridlet = (Gridlet) list.get(i);
                System.out.println(gridlet.getGridletHistory());

                // System.out.print("Gridlet #" + gridlet.getGridletID());
                // System.out.println(", length = " + gridlet.getGridletLength()
                // + ", finished so far = " +
                // gridlet.getGridletFinishedSoFar());
                System.out.println("======================================\n");
            }
        }
    }

    public static void printMatrice(int[][] matrix) {
        for (int[] row : matrix) {
            for (int val : row)
                System.out.print(val + "\t");
            System.out.println();
        }
    }

    private static int[][] genrateRandMatrice(int rows, int cols) {
        int[][] matrix = new int[rows][cols];
        Random rand = new Random();

        for (int i = 0; i < rows; i++) {
            for (int j = 0; j < cols; j++) {
                matrix[i][j] = rand.nextInt(10); // Valeurs de 0 à 99
            }
        }
        return matrix;
    }

    private static int[] getMatriceDim(Scanner scanner) {
        System.out.print("Entrez le nombre de lignes de la première matrice : ");
        int rows1 = scanner.nextInt();

        System.out.print("Entrez le nombre de colonnes de la première matrice (et lignes de la 2e) : ");
        int cols1 = scanner.nextInt();

        System.out.print("Entrez le nombre de colonnes de la deuxième matrice : ");
        int cols2 = scanner.nextInt();

        return new int[] { rows1, cols1, cols2 };
    }

}
