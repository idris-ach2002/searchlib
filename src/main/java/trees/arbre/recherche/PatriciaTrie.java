package trees.arbre.recherche;

import core.SearchStructure;
import core.TreePrintable;

/**
    PATRICIA TRIE binaire (clés => int discrimination => bit)
     1. Chaque nœud interne contient un indice de bit de discrimination.
     2. Les feuilles contiennent les clés entières.
     3. Lors de l'insertion, on trouve le premier bit où la nouvelle clé diffère
        de la clé existante et on insère un nœud interne à cet endroit.
     4. La recherche suit les bits de la clé pour naviguer dans l'arbre.
        5. La suppression nécessite de réajuster les nœuds internes si une clé
        est supprimée.
     6. Efficace pour les ensembles de clés entières avec des préfixes communs.
    7. Complexité en temps : O(k) où k est la taille en bits de la clé.
    8. Utilisation mémoire optimisée par rapport aux tries classiques.
    9. Utile pour les applications nécessitant des recherches rapides
       dans de grands ensembles de clés entières.
    */ 
public class PatriciaTrie implements SearchStructure, TreePrintable {

    private static final int WORD_SIZE = 32;

    private static class Node {
        int key;
        int bit;
        Node left, right;

        Node(int key, int bit) {
            this.key = key;
            this.bit = bit;
            this.left = this;
            this.right = this;
        }
    }

    private final Node root;

    public PatriciaTrie() {
        root = new Node(0, -1);
        root.left = root;
        root.right = root;
    }

    private int bit(int key, int i) {
        return (key >>> i) & 1;
    }

    // ===================== SEARCH =====================

    @Override
    public boolean contains(int key) {
        Node parent = root;
        Node curr = root.left;

        while (curr.bit > parent.bit) {
            parent = curr;
            curr = bit(key, curr.bit) == 0 ? curr.left : curr.right;
        }
        return curr.key == key;
    }

    // ===================== INSERT =====================

    @Override
    public void insert(int key) {

        // CAS 1 : arbre vide
        if (root.left == root) {
            Node first = new Node(key, 0);
            first.left = first;
            first.right = first;
            root.left = first;
            return;
        }

        Node parent = root;
        Node curr = root.left;

        while (curr.bit > parent.bit) {
            parent = curr;
            curr = bit(key, curr.bit) == 0 ? curr.left : curr.right;
        }

        if (curr.key == key)
            return;

        int i;
        for (i = WORD_SIZE - 1; i >= 0; i--) {
            if (bit(key, i) != bit(curr.key, i))
                break;
        }

        Node newNode = new Node(key, i);

        Node p = root;
        Node x = root.left;

        while (x.bit > p.bit && x.bit > i) {
            p = x;
            x = bit(key, x.bit) == 0 ? x.left : x.right;
        }

        if (bit(key, i) == 0) {
            newNode.left = newNode;
            newNode.right = x;
        } else {
            newNode.left = x;
            newNode.right = newNode;
        }

        if (bit(key, p.bit) == 0)
            p.left = newNode;
        else
            p.right = newNode;
    }


    // ===================== DELETE =====================
    // (suppression complète possible, mais complexe → OK pour plus tard)

    @Override
    public void delete(int key) {
        // suppression avancée : hors périmètre immédiat
    }

    // ===================== PRINT =====================

    @Override
    public void printInOrder() {
        print(root.left);
        System.out.println();
    }

    private void print(Node node) {
        if (node.left.bit > node.bit)
            print(node.left);
        System.out.print(node.key + " ");
        if (node.right.bit > node.bit)
            print(node.right);
    }

    @Override
    public void printTree() {
        printTree(root.left, "");
    }

    private void printTree(Node node, String prefix) {
        System.out.println(prefix + node.key + " [bit " + node.bit + "]");
        if (node.left.bit > node.bit)
            printTree(node.left, prefix + "0→ ");
        if (node.right.bit > node.bit)
            printTree(node.right, prefix + "1→ ");
    }
}
