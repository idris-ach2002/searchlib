package trees.arbre.recherche;

import core.TreePrintable;
import trees.arbre.noeud.AVLNode;
import core.SearchStructure;


/**
 * Implémentation d'un Arbre AVL.
 *
 * Propriétés :
 * - arbre binaire de recherche
 * - équilibré en hauteur
 *
 * Complexité :
 * - Recherche : O(log n)
 * - Insertion : O(log n)
 * - Suppression : O(log n)
 */
public class AVLTree implements SearchStructure, TreePrintable {

    private AVLNode root;

    /* =========================
       OUTILS INTERNES
       ========================= */

    private int height(AVLNode node) {
        return node == null ? 0 : node.height;
    }

    private int getBalance(AVLNode node) {
        return node == null ? 0 : height(node.left) - height(node.right);
    }

    /* =========================
       ROTATIONS
       ========================= */

    private AVLNode rotateRight(AVLNode y) {
        AVLNode x = y.left;
        AVLNode T2 = x.right;

        x.right = y;
        y.left = T2;

        y.height = Math.max(height(y.left), height(y.right)) + 1;
        x.height = Math.max(height(x.left), height(x.right)) + 1;

        return x;
    }

    private AVLNode rotateLeft(AVLNode x) {
        AVLNode y = x.right;
        AVLNode T2 = y.left;

        y.left = x;
        x.right = T2;

        x.height = Math.max(height(x.left), height(x.right)) + 1;
        y.height = Math.max(height(y.left), height(y.right)) + 1;

        return y;
    }

    /* =========================
       INSERTION
       ========================= */

    private AVLNode insertNode(AVLNode node, int key) {
        if (node == null)
            return new AVLNode(key);

        if (key < node.key)
            node.left = insertNode(node.left, key);
        else if (key > node.key)
            node.right = insertNode(node.right, key);
        else
            return node; // pas de doublon

        node.height = 1 + Math.max(height(node.left), height(node.right));

        int balance = getBalance(node);

        // Gauche-Gauche
        if (balance > 1 && key < node.left.key)
            return rotateRight(node);

        // Droite-Droite
        if (balance < -1 && key > node.right.key)
            return rotateLeft(node);

        // Gauche-Droite
        if (balance > 1 && key > node.left.key) {
            node.left = rotateLeft(node.left);
            return rotateRight(node);
        }

        // Droite-Gauche
        if (balance < -1 && key < node.right.key) {
            node.right = rotateRight(node.right);
            return rotateLeft(node);
        }

        return node;
    }

    @Override
    public void insert(int key) {
        root = insertNode(root, key);
    }

    /* =========================
       RECHERCHE
       ========================= */

    @Override
    public boolean contains(int key) {
        AVLNode current = root;
        while (current != null) {
            if (key == current.key)
                return true;
            current = key < current.key ? current.left : current.right;
        }
        return false;
    }

    /* =========================
       SUPPRESSION
       ========================= */

    private AVLNode minValueNode(AVLNode node) {
        AVLNode current = node;
        while (current.left != null)
            current = current.left;
        return current;
    }

    private AVLNode deleteNode(AVLNode node, int key) {
        if (node == null)
            return null;

        if (key < node.key)
            node.left = deleteNode(node.left, key);
        else if (key > node.key)
            node.right = deleteNode(node.right, key);
        else {
            // 0 ou 1 fils
            if (node.left == null || node.right == null) {
                AVLNode temp = (node.left != null) ? node.left : node.right;
                return temp;
            } else {
                // 2 fils
                AVLNode temp = minValueNode(node.right);
                node.key = temp.key;
                node.right = deleteNode(node.right, temp.key);
            }
        }

        node.height = Math.max(height(node.left), height(node.right)) + 1;

        int balance = getBalance(node);

        // Gauche-Gauche
        if (balance > 1 && getBalance(node.left) >= 0)
            return rotateRight(node);

        // Gauche-Droite
        if (balance > 1 && getBalance(node.left) < 0) {
            node.left = rotateLeft(node.left);
            return rotateRight(node);
        }

        // Droite-Droite
        if (balance < -1 && getBalance(node.right) <= 0)
            return rotateLeft(node);

        // Droite-Gauche
        if (balance < -1 && getBalance(node.right) > 0) {
            node.right = rotateRight(node.right);
            return rotateLeft(node);
        }

        return node;
    }

    @Override
    public void delete(int key) {
        root = deleteNode(root, key);
    }


    @Override
    public void printTree() {
        printTree(root, "", true);
    }

    private void printTree(AVLNode node, String prefix, boolean isTail) {
        if (node != null) {
            System.out.println(prefix + (isTail ? "└── " : "├── ") + node.key);
            printTree(node.left, prefix + (isTail ? "    " : "│   "), false);
            printTree(node.right, prefix + (isTail ? "    " : "│   "), true);
        }
    }

    @Override
    public void printInOrder() {
        printInOrder(root);
        System.out.println();
    }

    private void printInOrder(AVLNode node) {
        if (node != null) {
            printInOrder(node.left);
            System.out.print(node.key + " ");
            printInOrder(node.right);
        }
    }
}
