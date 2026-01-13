package trees.arbre.noeud;

/**
 * Nœud d'un arbre 2-3-4.
 *
 * Un nœud peut contenir :
 * - 1 clé (2-nœud)
 * - 2 clés (3-nœud)
 * - 3 clés (4-nœud)
 *
 * Et respectivement :
 * - 2, 3 ou 4 sous-arbres.
 */
public class Node234 {

    public int keyCount;                 // nombre de clés (1 à 3)
    public int[] keys = new int[3];      // clés triées
    public Node234[] children = new Node234[4]; // sous-arbres
    public boolean isLeaf;

    public Node234() {
        keyCount = 0;
        isLeaf = true;
    }

    public boolean isFull() {
        return keyCount == 3;
    }

    public boolean isEmpty() {
        return keyCount == 0;
    }


    public boolean isTwoNode() {
        return keyCount == 1;
    }

    public boolean isThreeNode() {
        return keyCount == 2;
    }

    public boolean isFourNode() {
        return keyCount == 3;
    }
}
