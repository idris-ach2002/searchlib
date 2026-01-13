package trees.arbre.noeud;

/**
 * Nœud de B+Tree d'ordre m.
 */
public class BPlusTreeNode {

    public int m;
    public int keyCount;
    public int[] keys;
    public BPlusTreeNode[] children;
    public boolean isLeaf;

    // Chaînage des feuilles
    public BPlusTreeNode next;

    public BPlusTreeNode(int m, boolean isLeaf) {
        this.m = m;
        this.isLeaf = isLeaf;
        this.keys = new int[2 * m + 1];      // overflow autorisé
        this.children = new BPlusTreeNode[2 * m + 2];
        this.keyCount = 0;
        this.next = null;
    }

    public boolean isOverflow() {
        return keyCount > 2 * m;
    }
}
