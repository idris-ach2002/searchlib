package trees.arbre.noeud;


/**
 * Nœud interne d'un arbre AVL.
 */
public class AVLNode {
    public int key;
    public int height;
    public AVLNode left;
    public AVLNode right;

    public AVLNode(int key) {
        this.key = key;
        this.height = 1;
    }
}
