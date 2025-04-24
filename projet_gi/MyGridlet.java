package projet_gi;

import gridsim.Gridlet;
import java.util.Arrays;

public class MyGridlet extends Gridlet {
    private final int[] ligneA;
    private final int[] colonneB;
    private int resultat;
    private final int row;
    private final int col;

    public MyGridlet(int id, long length, long fileSize, long outputSize,
            int[] ligneA, int[] colonneB, int row, int col) {
        super(id, length, fileSize, outputSize);
        this.ligneA = ligneA;
        this.colonneB = colonneB;
        this.row = row;
        this.col = col;
    }

    public void setResult(int result) {
        this.resultat = result;
    }

    // Accesseurs
    public int[] getLigneA() {
        return ligneA;
    }

    public int[] getColonneB() {
        return colonneB;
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
                Arrays.toString(getLigneA()),
                Arrays.toString(getColonneB()));
    }
}
