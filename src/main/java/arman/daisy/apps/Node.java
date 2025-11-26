package arman.daisy.apps;
import java.util.*;

public class Node {
    public int value = 0;
    public int parentSqaure;
    public ArrayList<Integer> siblingNodeValues;
    public ArrayList<Integer> possibleValues;
    public ArrayList<ArrayList<Integer>> possibleSiblingValues;

    public Node(int value, int parentSqaure) {
        this.value = value;
        this.parentSqaure = parentSqaure;
    }
    public void printAllData() {
        System.out.println(value);
        System.out.println(parentSqaure);
        System.out.println(siblingNodeValues);
        System.out.println(possibleValues);
        System.out.println(possibleSiblingValues);
    }
}

// 0,0 0,1 0,2     0,3 0,4 0,5
// 1,0 1,1 1,2     1,3 1,4 1,5
// 2,0 2,1 2,2     2,3 2,4 2,5

// 3,0 3,1 3,2
// 4,0 4,1 4,2
// 5,0 5,1 5,2


// if col 0-2      col 3-5      col 6-8
// if row 0-2      row 0-2      row 0-2


