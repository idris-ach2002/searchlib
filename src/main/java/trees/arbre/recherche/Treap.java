package trees.arbre.recherche;

import core.SearchStructure;
import core.TreePrintable;
import trees.arbre.noeud.TreapNode;

import java.util.Random;

/**
 * Treap : ABR + Heap probabiliste.
 */
public class Treap implements SearchStructure, TreePrintable {

    private TreapNode root;
    private final Random random = new Random();

    /* =====================
       ROTATIONS
       ===================== */

    private TreapNode rotateRight(TreapNode y) {
        TreapNode x = y.left;
        TreapNode T = x.right;

        x.right = y;
        y.left = T;

        return x;
    }

    private TreapNode rotateLeft(TreapNode x) {
        TreapNode y = x.right;
        TreapNode T = y.left;

        y.left = x;
        x.right = T;

        return y;
    }

    /* =====================
       INSERTION
       ===================== */

    @Override
    public void insert(int key) {
        root = insert(root, key);
    }

    private TreapNode insert(TreapNode node, int key) {

        if (node == null)
            return new TreapNode(key, random.nextInt());

        if (key < node.key) {
            node.left = insert(node.left, key);
            if (node.left.priority < node.priority)
                node = rotateRight(node);
        } else if (key > node.key) {
            node.right = insert(node.right, key);
            if (node.right.priority < node.priority)
                node = rotateLeft(node);
        }
        // pas de doublons
        return node;
    }

    /* =====================
       RECHERCHE
       ===================== */

    @Override
    public boolean contains(int key) {
        TreapNode current = root;
        while (current != null) {
            if (key == current.key)
                return true;
            current = key < current.key ? current.left : current.right;
        }
        return false;
    }

    /* =====================
       SUPPRESSION
       ===================== */

    @Override
    public void delete(int key) {
        root = delete(root, key);
    }

    private TreapNode delete(TreapNode node, int key) {

        if (node == null) return null;

        if (key < node.key) {
            node.left = delete(node.left, key);
        } else if (key > node.key) {
            node.right = delete(node.right, key);
        } else {
            // nœud trouvé
            if (node.left == null)
                return node.right;
            if (node.right == null)
                return node.left;

            // faire descendre le nœud
            if (node.left.priority < node.right.priority) {
                node = rotateRight(node);
                node.right = delete(node.right, key);
            } else {
                node = rotateLeft(node);
                node.left = delete(node.left, key);
            }
        }
        return node;
    }

    /* =====================
       AFFICHAGE
       ===================== */

    @Override
    public void printInOrder() {
        printInOrder(root);
        System.out.println();
    }

    private void printInOrder(TreapNode node) {
        if (node != null) {
            printInOrder(node.left);
            System.out.print(node.key + " ");
            printInOrder(node.right);
        }
    }

    @Override
    public void printTree() {
        printTree(root, "", true);
    }

    private void printTree(TreapNode node, String prefix, boolean isTail) {
        if (node != null) {
            System.out.println(prefix + (isTail ? "└── " : "├── ")
                    + node.key + " (p=" + node.priority + ")");
            printTree(node.left, prefix + (isTail ? "    " : "│   "), false);
            printTree(node.right, prefix + (isTail ? "    " : "│   "), true);
        }
    }
}
