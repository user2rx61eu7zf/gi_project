package projet_gi;

public class MatrixUtils {

    /**
     * Multiplie deux matrices et retourne le résultat
     * 
     * @param a Première matrice (n x p)
     * @param b Deuxième matrice (p x m)
     * @return Matrice résultat (n x m)
     */
    public static double[][] multiply(double[][] a, double[][] b) {
        if (a[0].length != b.length) {
            throw new IllegalArgumentException("Dimensions des matrices incompatibles pour la multiplication");
        }

        int n = a.length;
        int m = b[0].length;
        int p = b.length;
        double[][] result = new double[n][m];

        for (int i = 0; i < n; i++) {
            for (int j = 0; j < m; j++) {
                double sum = 0.0;
                for (int k = 0; k < p; k++) {
                    sum += a[i][k] * b[k][j];
                }
                result[i][j] = sum;
            }
        }
        return result;
    }

    /**
     * Extrait un bloc d'une matrice
     * 
     * @param matrix   Matrice source
     * @param startRow Index de ligne de départ
     * @param endRow   Index de ligne de fin (exclusif)
     * @param startCol Index de colonne de départ
     * @param endCol   Index de colonne de fin (exclusif)
     * @return Le bloc extrait
     */
    public static double[][] partitionMatrix(double[][] matrix,
            int startRow, int endRow,
            int startCol, int endCol) {
        int rows = endRow - startRow;
        int cols = endCol - startCol;
        double[][] block = new double[rows][cols];

        for (int i = 0; i < rows; i++) {
            System.arraycopy(matrix[startRow + i], startCol, block[i], 0, cols);
        }
        return block;
    }

    /**
     * Fusionne plusieurs blocs en une matrice complète
     * 
     * @param blocks Matrice 2D de blocs
     * @return Matrice reconstituée
     */
    public static double[][] mergeBlocks(double[][][][] blocks) {
        int totalRows = 0;
        int totalCols = 0;

        // Calcul des dimensions totales
        for (double[][] row : blocks[0]) {
            totalRows += row.length;
        }
        for (int j = 0; j < blocks[0].length; j++) {
            totalCols += blocks[0][j][0].length;
        }

        double[][] result = new double[totalRows][totalCols];
        int currentRow = 0;
        int currentCol = 0;

        for (double[][] blockRow : blocks) {
            int maxRowsInBlock = 0;
            currentCol = 0;

            for (double[][] block : blockRow) {
                for (int i = 0; i < block.length; i++) {
                    System.arraycopy(block[i], 0, result[currentRow + i], currentCol, block[i].length);
                }
                maxRowsInBlock = Math.max(maxRowsInBlock, block.length);
                currentCol += block[0].length;
            }
            currentRow += maxRowsInBlock;
        }

        return result;
    }

    /**
     * Génère une matrice aléatoire
     * 
     * @param rows Nombre de lignes
     * @param cols Nombre de colonnes
     * @return Matrice remplie de valeurs aléatoires
     */
    public static double[][] generateRandomMatrix(int rows, int cols) {
        double[][] matrix = new double[rows][cols];
        Random rand = new Random();

        for (int i = 0; i < rows; i++) {
            for (int j = 0; j < cols; j++) {
                matrix[i][j] = rand.nextDouble() * 10; // Valeurs entre 0 et 10
            }
        }
        return matrix;
    }

    /**
     * Affiche une matrice
     * 
     * @param matrix Matrice à afficher
     */
    public static void printMatrix(double[][] matrix) {
        for (double[] row : matrix) {
            for (double val : row) {
                System.out.printf("%8.2f ", val);
            }
            System.out.println();
        }
    }

    /**
     * Vérifie si deux matrices sont égales
     * 
     * @param a         Première matrice
     * @param b         Deuxième matrice
     * @param tolerance Tolérance pour la comparaison des doubles
     * @return true si les matrices sont égales à la tolérance près
     */
    public static boolean equals(double[][] a, double[][] b, double tolerance) {
        if (a.length != b.length || a[0].length != b[0].length) {
            return false;
        }

        for (int i = 0; i < a.length; i++) {
            for (int j = 0; j < a[0].length; j++) {
                if (Math.abs(a[i][j] - b[i][j]) > tolerance) {
                    return false;
                }
            }
        }
        return true;
    }
}