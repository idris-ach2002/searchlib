package trees.arbre.recherche;

import core.SearchStructure;
import core.TreePrintable;
import trees.arbre.noeud.SplayNode;

/**
 * Splay Tree – arbre binaire auto-adaptatif.
 *
 * Coût amorti : O(log n)
 */
public class SplayTree implements SearchStructure, TreePrintable {

    private SplayNode root;

    /* =====================
       ROTATIONS
       ===================== */

    private void rotateLeft(SplayNode x) {
        SplayNode y = x.right;
        if (y == null) return;

        x.right = y.left;
        if (y.left != null)
            y.left.parent = x;

        y.parent = x.parent;

        if (x.parent == null) {
            root = y;
        } else if (x == x.parent.left) {
            x.parent.left = y;
        } else {
            x.parent.right = y;
        }

        y.left = x;
        x.parent = y;
    }

    private void rotateRight(SplayNode x) {
        SplayNode y = x.left;
        if (y == null) return;

        x.left = y.right;
        if (y.right != null)
            y.right.parent = x;

        y.parent = x.parent;

        if (x.parent == null) {
            root = y;
        } else if (x == x.parent.left) {
            x.parent.left = y;
        } else {
            x.parent.right = y;
        }

        y.right = x;
        x.parent = y;
    }

    /* =====================
       SPLAY
       ===================== */

    private void splay(SplayNode x) {

        while (x.parent != null) {

            // Zig
            if (x.parent.parent == null) {
                if (x == x.parent.left)
                    rotateRight(x.parent);
                else
                    rotateLeft(x.parent);
            }
            // Zig-Zig
            else if (x == x.parent.left && x.parent == x.parent.parent.left) {
                rotateRight(x.parent.parent);
                rotateRight(x.parent);
            }
            else if (x == x.parent.right && x.parent == x.parent.parent.right) {
                rotateLeft(x.parent.parent);
                rotateLeft(x.parent);
            }
            // Zig-Zag
            else if (x == x.parent.right && x.parent == x.parent.parent.left) {
                rotateLeft(x.parent);
                rotateRight(x.parent);
            }
            else {
                rotateRight(x.parent);
                rotateLeft(x.parent);
            }
        }
    }

    /* =====================
       INSERTION
       ===================== */

    @Override
    public void insert(int key) {

        SplayNode z = root;
        SplayNode p = null;

        while (z != null) {
            p = z;
            if (key < z.key)
                z = z.left;
            else if (key > z.key)
                z = z.right;
            else {
                splay(z);
                return; // pas de doublon
            }
        }

        SplayNode node = new SplayNode(key);
        node.parent = p;

        if (p == null) {
            root = node;
        } else if (key < p.key) {
            p.left = node;
        } else {
            p.right = node;
        }

        splay(node);
    }

    /* =====================
       RECHERCHE
       ===================== */

    @Override
    public boolean contains(int key) {

        SplayNode z = root;
        SplayNode last = null;

        while (z != null) {
            last = z;
            if (key == z.key) {
                splay(z);
                return true;
            }
            z = key < z.key ? z.left : z.right;
        }

        if (last != null)
            splay(last);

        return false;
    }

    /* =====================
       SUPPRESSION
       ===================== */

    @Override
    public void delete(int key) {

        if (!contains(key)) return;

        // maintenant la clé est à la racine
        SplayNode left = root.left;
        SplayNode right = root.right;

        if (left != null)
            left.parent = null;
        if (right != null)
            right.parent = null;

        if (left == null) {
            root = right;
        } else {
            // max du sous-arbre gauche
            SplayNode max = left;
            while (max.right != null)
                max = max.right;

            splay(max);
            max.right = right;
            if (right != null)
                right.parent = max;

            root = max;
        }
    }

    /* =====================
       AFFICHAGE
       ===================== */

    @Override
    public void printInOrder() {
        printInOrder(root);
        System.out.println();
    }

    private void printInOrder(SplayNode node) {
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

    private void printTree(SplayNode node, String prefix, boolean isTail) {
        if (node != null) {
            System.out.println(prefix + (isTail ? "└── " : "├── ") + node.key);
            printTree(node.left, prefix + (isTail ? "    " : "│   "), false);
            printTree(node.right, prefix + (isTail ? "    " : "│   "), true);
        }
    }
}

