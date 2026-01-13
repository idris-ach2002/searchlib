package trees.arbre.noeud;


/**
 * Nœud d'un B-arbre d'ordre m (définition du cours).
 */
public class BTreeNode {

    public int m;                      // ordre
    public int keyCount;               // m à 2m (sauf racine)
    public int[] keys;                 // taille 2m
    public BTreeNode[] children;       // taille 2m + 1
    public boolean isLeaf;

    public BTreeNode(int m, boolean isLeaf) {
        this.m = m;
        this.isLeaf = isLeaf;
        this.keys = new int[2 * m + 1]; 
        this.children = new BTreeNode[2 * m + 2];
        this.keyCount = 0;
    }

    public boolean isOverflow() {
        return keyCount == 2 * m + 1;
    }

    public boolean isUnderflow() {
        return keyCount < m;
    }

    public boolean isFull() {
        return keyCount == 2 * m;
    }
}