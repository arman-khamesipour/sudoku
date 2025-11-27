package arman.daisy.apps;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.io.InputStream;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

public class CSVMatrixReader {
    
    /**
     * Parse a single line difficulty (An example: qqwing.com/generate.html)
     * Uses digits 1-9 for values, and '.' or '0' for empty cells.
     * Example: 
     * mvn exec:java -Dexec.args="........5........8...6.9.4.74.8..2..2.1.6....89.7.5..1...41..8...........57....62"
     */
    public static int[][] parseSingleLine(String puzzleString) {
        if (puzzleString != null) {
            puzzleString = puzzleString.replaceAll("\\s+", ""); // Strip all whitespace
        }
        
        if (puzzleString == null || puzzleString.length() != 81) {
            throw new IllegalArgumentException(
                "Puzzle string must be exactly 81 characters. Got: " + 
                (puzzleString == null ? "null" : puzzleString.length())
            );
        }
        
        int[][] matrix = new int[9][9];
        
        for (int i = 0; i < 81; i++) {
            char c = puzzleString.charAt(i);
            int row = i / 9;
            int col = i % 9;
            
            if (c == '.' || c == '0') {
                matrix[row][col] = 0;
            } else if (c >= '1' && c <= '9') {
                matrix[row][col] = c - '0';
            } else {
                throw new IllegalArgumentException(
                    "Invalid character '" + c + "' at position " + i + 
                    ". Use digits 1-9 or '.' for empty cells."
                );
            }
        }
        
        return matrix;
    }
    
    public static String[][] readCSVToMatrix(String fileName) {
        List<String[]> rows = new ArrayList<>();
        
        try (InputStream inputStream = CSVMatrixReader.class
                .getClassLoader()
                .getResourceAsStream(fileName);
             InputStreamReader streamReader = new InputStreamReader(inputStream);
             BufferedReader reader = new BufferedReader(streamReader)) {
            
            String line;
            while ((line = reader.readLine()) != null) {
                // Split by comma, handling potential spaces
                String[] values = line.split(",");
                // Trim whitespace from each value
                for (int i = 0; i < values.length; i++) {
                    values[i] = values[i].trim();
                }
                rows.add(values);
            }
            
        } catch (IOException e) {
            e.printStackTrace();
            return new String[0][0];
        }
        
        // Convert List to 2D array
        String[][] matrix = new String[rows.size()][];
        for (int i = 0; i < rows.size(); i++) {
            matrix[i] = rows.get(i);
        }
        
        return matrix;
    }
    
    // Alternative: Read CSV into integer matrix
    public static int[][] readCSVToIntMatrix(String fileName) {
        List<int[]> rows = new ArrayList<>();
        
        try (InputStream inputStream = CSVMatrixReader.class
                .getClassLoader()
                .getResourceAsStream(fileName);
             InputStreamReader streamReader = new InputStreamReader(inputStream);
             BufferedReader reader = new BufferedReader(streamReader)) {
            
            String line;
            while ((line = reader.readLine()) != null) {
                String[] values = line.split(",");
                int[] intRow = new int[values.length];
                for (int i = 0; i < values.length; i++) {
                    intRow[i] = Integer.parseInt(values[i].trim());
                }
                rows.add(intRow);
            }
            
        } catch (IOException | NumberFormatException e) {
            e.printStackTrace();
            return new int[0][0];
        }
        
        // Convert List to 2D array
        int[][] matrix = new int[rows.size()][];
        for (int i = 0; i < rows.size(); i++) {
            matrix[i] = rows.get(i);
        }
        
        return matrix;
    }
    
    // Helper method to print matrix
    public static void printMatrix(String[][] matrix) {
        for (String[] row : matrix) {
            for (String value : row) {
                System.out.print(value + "\t");
            }
            System.out.println();
        }
    }
    
    public static void printIntMatrix(int[][] matrix) {
        for (int[] row : matrix) {
            for (int value : row) {
                System.out.print(value + " ");
            }
            System.out.println();
        }
    }
    
    public static void main(String[] args) {
        // Example usage for String matrix
        int[][] matrix = readCSVToIntMatrix("input.csv");
        System.out.println("String Matrix:");
        printIntMatrix(matrix);
        
        System.out.println("\nMatrix dimensions: " + matrix.length + " x " + 
                          (matrix.length > 0 ? matrix[0].length : 0));
        
    }
}