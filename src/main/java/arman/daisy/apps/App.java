package arman.daisy.apps;

import java.util.ArrayList;
import java.util.Arrays;

/**
 * Hello world!
 *
 */
public class App {
    public static void main(String[] args) {
        System.out.println();
        System.out.println("Hello Daisy!");
        System.out.println("    /\\_/\\  ");
        System.out.println("   ( o.o ) ");
        System.out.println("    > ^ <  ");
        System.out.println("  /|     |\\");

        System.out.println("═════════════════════════════════════════");
        System.out.println("✨ Welcome to the darman sudoku solver! ✨");
        System.out.println("═════════════════════════════════════════");

        System.out.println("╔════════════════════════════════════╗");
        System.out.println("║     🚀 Program Starting...         ║");
        System.out.println("╚════════════════════════════════════╝");

        int[][] matrix;
        
        if (args.length > 0) {
            // Single-line puzzle string passed as argument
            String puzzleString = args[0];
            System.out.println("Reading puzzle from command line argument");
            System.out.println("Input: " + puzzleString);
            matrix = CSVMatrixReader.parseSingleLine(puzzleString);
            System.out.println("Puzzle string processed");
        } else {
            // Fall back to CSV file
            System.out.println("Reading input file");
            matrix = CSVMatrixReader.readCSVToIntMatrix("input.csv");
            System.out.println("Input file processed");
        }
        
        System.out.println("Integer Matrix:");
        System.out.println("transforming input to node matrix");
        
        Node[][] nodes = matrixToNode(matrix);
        System.out.println("node matrix initialised, initiating node processing");

        System.out.println("setting possible values for all nodes");
        setPossibleValues(nodes);

        System.out.println("setting all possible sibling values");
        setPossibleSiblingValues(nodes);
        processPossibleValueWithPossibleSiblingValue(nodes);

        System.out.println("╔════════════════════════════════════╗");
        System.out.println("║    Initial Processing Complete     ║");
        System.out.println("╚════════════════════════════════════╝");

        System.out.println();
        System.out.println("initiating looping process");
        System.out.println();

        System.out.println("looping until solution is found");
        int loopCount = 1;
        while(!isNodeMatrixComplete(nodes)) {
            setPossibleValues(nodes);
            setPossibleSiblingValues(nodes);
            processPossibleValueWithPossibleSiblingValue(nodes);
            System.out.println("Loop Counter: " + loopCount);
            loopCount++;
        }
        printIntMatrix(nodes);
        System.out.println("\n╔══════════════════════════════════════════════════════════════════════════╗");
        System.out.println("║                                                                          ║");
        System.out.println("║        ███████╗██╗   ██╗ ██████╗ ██████╗███████╗███████╗███████╗         ║");
        System.out.println("║        ██╔════╝██║   ██║██╔════╝██╔════╝██╔════╝██╔════╝██╔════╝         ║");
        System.out.println("║        ███████╗██║   ██║██║     ██║     █████╗  ███████╗███████╗         ║");
        System.out.println("║        ╚════██║██║   ██║██║     ██║     ██╔══╝  ╚════██║╚════██║         ║");
        System.out.println("║        ███████║╚██████╔╝╚██████╗╚██████╗███████╗███████║███████║         ║");
        System.out.println("║        ╚══════╝ ╚═════╝  ╚═════╝ ╚═════╝╚══════╝╚══════╝╚══════╝         ║");
        System.out.println("║                                                                          ║");
        System.out.println("║              ✓ All operations completed successfully!                    ║");
        System.out.println("║                                                                          ║");
        System.out.println("╚══════════════════════════════════════════════════════════════════════════╝\n");
        
    }

    public static Node[][] matrixToNode(int[][] matrix) {
        Node[][] nodes = new Node[9][9];

        for (int row = 0; row < 9; row++) {
            for (int column = 0; column < 9; column++) {
                int parentSquare = (row / 3) * 3 + (column / 3);
                nodes[row][column] = new Node(matrix[row][column], parentSquare);
            }
        }
        return nodes;
    }

    public static ArrayList<Integer> getColumnValues(Node[][] nodes, int row, int column) {
        ArrayList<Integer> columnValues = new ArrayList<Integer>();

        for(int i=column; i<9; i++) {
            if(i != column && nodes[row][i].value != 0) 
                columnValues.add(nodes[row][i].value);
        }
        for(int i=column; i>=0; i--) {
            if(i != column && nodes[row][i].value != 0) 
            columnValues.add(nodes[row][i].value);
        }

        return columnValues;
    }

    public static ArrayList<Integer> getRowValues(Node[][] nodes, int row, int column) {
        ArrayList<Integer> rowValues = new ArrayList<Integer>();

        for(int i=row; i<9; i++) {
            if(i != row && nodes[i][column].value != 0) 
                rowValues.add(nodes[i][column].value);
        }
        for(int i=row; i>=0; i--) {
            if(i != row && nodes[i][column].value != 0) 
                rowValues.add(nodes[i][column].value);
        }
        return rowValues;
    }

    public static void upsertSibilingValues(Node[][] nodes, int row, int column) {
        
        int parentSqaure = nodes[row][column].parentSqaure;
        ArrayList<Integer> siblingValues;
        if(nodes[row][column].siblingNodeValues == null || nodes[row][column].siblingNodeValues.isEmpty()) {
            siblingValues = new ArrayList<Integer>();
        } else {
            siblingValues = nodes[row][column].siblingNodeValues;
        }

        for(int currentRow=0; currentRow<9; currentRow++) {
            for(int currentColumn=0; currentColumn<9; currentColumn++) {
                if(nodes[currentRow][currentColumn].value != 0 && nodes[currentRow][currentColumn].parentSqaure == parentSqaure) {
                    if(!siblingValues.contains(nodes[currentRow][currentColumn].value)) {
                        siblingValues.add(nodes[currentRow][currentColumn].value);
                    }
                }
            }
        }

        nodes[row][column].siblingNodeValues = siblingValues;
    }

    public static void upsertPossibleValues(Node[][] nodes, int row, int column) {
        ArrayList<Integer> possibleValues;
        if(nodes[row][column].possibleValues == null || nodes[row][column].possibleValues.isEmpty()) {
            possibleValues = new ArrayList<Integer>(Arrays.asList(1,2,3,4,5,6,7,8,9));
        } else {
            possibleValues = nodes[row][column].possibleValues;
        }
        
        possibleValues.removeAll(getColumnValues(nodes, row, column));
        possibleValues.removeAll(getRowValues(nodes, row, column));
        upsertSibilingValues(nodes, row, column);
        possibleValues.removeAll(nodes[row][column].siblingNodeValues);

       nodes[row][column].possibleValues = possibleValues;
    }

    public static void upsertPossibleSiblingValues(Node[][] nodes, int row, int column) {
        ArrayList<ArrayList<Integer>> possibleSiblingValues;
        if(nodes[row][column].possibleSiblingValues == null || isNestedArrayEmpty(nodes[row][column].possibleSiblingValues)) {
            possibleSiblingValues = new ArrayList<ArrayList<Integer>>();
        } else {
            possibleSiblingValues = nodes[row][column].possibleSiblingValues;
        }
        int parentSqaure = nodes[row][column].parentSqaure;

        for(int currentRow=0; currentRow<9; currentRow++) {
            for(int currentColumn=0; currentColumn<9; currentColumn++) {
                if(nodes[currentRow][currentColumn].value == 0 && nodes[currentRow][currentColumn].parentSqaure == parentSqaure) {
                    upsertPossibleValues(nodes, currentRow, currentColumn);
                    possibleSiblingValues.add(nodes[currentRow][currentColumn].possibleValues);
                }
            }
        }
        nodes[row][column].possibleSiblingValues = possibleSiblingValues;
    }

    public static void setPossibleValues(Node[][] nodes) {
        for(int currentRow=0; currentRow<9; currentRow++) {
            for(int currentColumn=0; currentColumn<9; currentColumn++) {
                if(nodes[currentRow][currentColumn].value == 0) {
                    upsertPossibleValues(nodes, currentRow, currentColumn);
                    ArrayList<Integer> tempPossibleValues = nodes[currentRow][currentColumn].possibleValues;
                    nodes[currentRow][currentColumn].possibleValues = tempPossibleValues;
                    if(tempPossibleValues.size() == 1) {
                        nodes[currentRow][currentColumn].value = tempPossibleValues.get(0);
                    } 
                } 
                
            }
        }
    }

    public static void setPossibleSiblingValues(Node[][] nodes) {
        for(int currentRow=0; currentRow<9; currentRow++) {
            for(int currentColumn=0; currentColumn<9; currentColumn++) {
                if(nodes[currentRow][currentColumn].value == 0) {
                    upsertPossibleSiblingValues(nodes, currentRow, currentColumn);
                }
            }
        }
    }

    public static void processPossibleValueWithPossibleSiblingValue(Node[][] nodes) {
        for(int currentRow=0; currentRow<9; currentRow++) {
            for(int currentColumn=0; currentColumn<9; currentColumn++) {
                if(nodes[currentRow][currentColumn].value == 0) {
                    if(nodes[currentRow][currentColumn].possibleValues.size() == 1) {
                        nodes[currentRow][currentColumn].value = nodes[currentRow][currentColumn].possibleValues.get(0);
                    } else {
                        
                        for(ArrayList<Integer> currentList: nodes[currentRow][currentColumn].possibleSiblingValues) {
                            nodes[currentRow][currentColumn].possibleValues.removeAll(currentList);
                        }
                        if(nodes[currentRow][currentColumn].possibleValues.size() == 1) {
                            nodes[currentRow][currentColumn].value = nodes[currentRow][currentColumn].possibleValues.get(0);
                        }
                    }
                }
            }
        }
    }

    public static void printIntMatrix(Node[][] nodes) {
        for (Node[] row : nodes) {
            for (Node value : row) {
                System.out.print(value.value + " ");
            }
            System.out.println();
        }
    }

    public static Boolean isNodeMatrixComplete(Node[][] nodes) {
        Boolean isComplete = true;
        int counter = 0;
        for (Node[] row : nodes) {
            for (Node value : row) {
                if(value.value == 0) {
                    counter++;
                    isComplete = false;
                }
            }
        }
        if(!isComplete) {
            System.out.println("node matrix is not complete");
            System.out.println("current unsolved nodes: " + counter);
            System.out.println("ಥ_ಥ");
        }
        return isComplete;
    }

    public static Boolean isNestedArrayEmpty(ArrayList<ArrayList<Integer>>  input) {
        boolean isEmpty = true;
        for(int i=0; i<input.size(); i++) {
            if(!input.get(i).isEmpty()) {
                isEmpty = false;
            }
        }
        return isEmpty;
    }
}
