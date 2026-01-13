package trees.arbre.recherche;

import core.TreePrintable;
import core.SearchStructure;
import trees.arbre.noeud.Node;

/**
 * Arbre Binaire de Recherche (ABR).
 */
public class BinarySearchTree implements SearchStructure , TreePrintable {

    protected Node root;

    public BinarySearchTree() {
        root = null;
    }

    @Override
    public void printInOrder() {
        printInOrder(root);
        System.out.println();
    }

    private void printInOrder(Node node) {
        if (node != null) {
            printInOrder(node.getLeft());
            System.out.print(node.getKey() + " ");
            printInOrder(node.getRight());
        }
    }

    @Override
    public void printTree() {
        printTree(root, "", true);
    }

    private void printTree(Node node, String prefix, boolean isLeft) {
        if (node != null) {
            System.out.print(prefix + (isLeft ? "├── " : "└── ") + node.getKey() + "\n");
            printTree(node.getLeft(), prefix + (isLeft ? "│   " : "    "), true);
            printTree(node.getRight(), prefix + (isLeft ? "│   " : "    "), false);
        }
    }


    /**
     * Recherche interne.
     */
    protected Node searchNode(int key) {
        Node x = root;
        while (x != null && x.getKey() != key) {
            x = key < x.getKey() ? x.getLeft() : x.getRight();
        }
        return x;
    }

    @Override
    public void insert(int key) {
        Node z = new Node(key);
        Node y = null;
        Node x = root;

        while (x != null) {
            y = x;
            if (key == x.getKey()) return; // pas de doublon
            x = key < x.getKey() ? x.getLeft() : x.getRight();
        }

        z.setParent(y);
        if (y == null) {
            root = z;
        } else if (key < y.getKey()) {
            y.setLeft(z);
        } else {
            y.setRight(z);
        }
    }

    @Override
    public boolean contains(int key) {
        return searchNode(key) != null;
    }

    @Override
    public void delete(int key) {
        Node z = searchNode(key);
        if (z == null) return;

        Node y = (z.getLeft() == null || z.getRight() == null)
                ? z
                : successor(z);

        Node x = (y.getLeft() != null) ? y.getLeft() : y.getRight();

        if (x != null)
            x.setParent(y.getParent());

        if (y.getParent() == null) {
            root = x;
        } else if (y == y.getParent().getLeft()) {
            y.getParent().setLeft(x);
        } else {
            y.getParent().setRight(x);
        }

        if (y != z)
            z.setKey(y.getKey());
    }

    protected Node successor(Node x) {
        if (x.getRight() != null)
            return minimum(x.getRight());

        Node y = x.getParent();
        while (y != null && x == y.getRight()) {
            x = y;
            y = y.getParent();
        }
        return y;
    }

    protected Node minimum(Node x) {
        while (x.getLeft() != null)
            x = x.getLeft();
        return x;
    }
}
