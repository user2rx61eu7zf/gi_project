package projet_gi;

import gridsim.Gridlet;
import java.util.Arrays;

public class MyGridlet extends Gridlet {
    private final int[] ligneA;
    private final int[] colonneB;
    private int resultat;
    private final int row;
    private final int col;

    public MyGridlet(int[] ligneA, int[] colonneB, int row, int col) {
        super(
                row * 1000 + col, // ID unique
                ligneA.length + (ligneA.length - 1), // nombre d'operations
                ligneA.length + colonneB.length, // input size 4 pour un vecteur 2 * 2
                1 // output size 1
        );
        this.ligneA = ligneA;
        this.colonneB = colonneB;
        this.row = row;
        this.col = col;
    }

    public int getResult() {
        return resultat;
    }

    public int getRow() {
        return row;
    }

    public int getCol() {
        return col;
    }

    @Override
    public String toString() {
        return String.format(
                "C[%d][%d] = %d (ligneA=%s, colonneB=%s)",
                row, col, resultat,
                Arrays.toString(ligneA),
                Arrays.toString(colonneB));
    }
}