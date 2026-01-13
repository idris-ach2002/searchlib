package trees.arbre.recherche;

import core.SearchStructure;
import core.TreePrintable;
import trees.arbre.noeud.Node234;

/**
 * Arbre 2-3-4 (B-arbre d'ordre 4).
 *
 * - Recherche : O(log n)
 * - Insertion : O(log n)
 * - Suppression : O(log n)
 */
public class TwoThreeFourTree implements SearchStructure, TreePrintable {

    private Node234 root;

    /* =====================
       RECHERCHE
       ===================== */

    @Override
    public boolean contains(int key) {
        return search(root, key);
    }

    private boolean search(Node234 node, int key) {
        if (node == null) return false;

        int i = 0;
        while (i < node.keyCount && key > node.keys[i]) i++;

        if (i < node.keyCount && key == node.keys[i]) return true;

        if (node.isLeaf) return false;

        return search(node.children[i], key);
    }

    /* =====================
       INSERTION (ÉCLATEMENT EN DESCENTE)
       ===================== */

    @Override
    public void insert(int key) {

        if (root == null) {
            root = new Node234();
            root.keys[0] = key;
            root.keyCount = 1;
            return;
        }

        // Éclatement de la racine si nécessaire
        if (root.isFull()) {
            Node234 newRoot = new Node234();
            newRoot.isLeaf = false;
            newRoot.children[0] = root;
            splitChild(newRoot, 0);
            root = newRoot;
        }

        insertNonFull(root, key);
    }

    private void insertNonFull(Node234 node, int key) {

        int i = node.keyCount - 1;

        if (node.isLeaf) {
            while (i >= 0 && key < node.keys[i]) {
                node.keys[i + 1] = node.keys[i];
                i--;
            }
            node.keys[i + 1] = key;
            node.keyCount++;
        } else {
            while (i >= 0 && key < node.keys[i]) i--;
            i++;

            if (node.children[i].isFull()) {
                splitChild(node, i);
                if (key > node.keys[i]) i++;
            }

            insertNonFull(node.children[i], key);
        }
    }

    private void splitChild(Node234 parent, int index) {

        Node234 full = parent.children[index];
        Node234 right = new Node234();
        right.isLeaf = full.isLeaf;

        // clé médiane
        int midKey = full.keys[1];

        // droite récupère la clé 2
        right.keys[0] = full.keys[2];
        right.keyCount = 1;

        if (!full.isLeaf) {
            right.children[0] = full.children[2];
            right.children[1] = full.children[3];
        }

        full.keyCount = 1;

        // Décalage chez le parent
        for (int j = parent.keyCount; j > index; j--) {
            parent.keys[j] = parent.keys[j - 1];
            parent.children[j + 1] = parent.children[j];
        }

        parent.keys[index] = midKey;
        parent.children[index + 1] = right;
        parent.keyCount++;
    }

    /* =====================
       SUPPRESSION (COMPLÈTE)
       ===================== */

    @Override
    public void delete(int key) {
        if (root == null) return;

        delete(root, key);

        if (root.keyCount == 0 && !root.isLeaf)
            root = root.children[0];
    }

    private void delete(Node234 node, int key) {

        int idx = findKey(node, key);

        if (idx < node.keyCount && node.keys[idx] == key) {

            if (node.isLeaf) {
                removeFromLeaf(node, idx);
            } else {
                removeFromInternal(node, idx);
            }

        } else {
            if (node.isLeaf) return;

            boolean last = (idx == node.keyCount);

            if (node.children[idx].keyCount == 1)
                fixChild(node, idx);

            if (last && idx > node.keyCount)
                delete(node.children[idx - 1], key);
            else
                delete(node.children[idx], key);
        }
    }

    private int findKey(Node234 node, int key) {
        int idx = 0;
        while (idx < node.keyCount && node.keys[idx] < key) idx++;
        return idx;
    }

    private void removeFromLeaf(Node234 node, int idx) {
        for (int i = idx; i < node.keyCount - 1; i++)
            node.keys[i] = node.keys[i + 1];
        node.keyCount--;
    }

    private void removeFromInternal(Node234 node, int idx) {

        Node234 predChild = node.children[idx];
        Node234 succChild = node.children[idx + 1];

        if (predChild.keyCount >= 2) {
            int pred = getPredecessor(predChild);
            node.keys[idx] = pred;
            delete(predChild, pred);
        } else if (succChild.keyCount >= 2) {
            int succ = getSuccessor(succChild);
            node.keys[idx] = succ;
            delete(succChild, succ);
        } else {
            merge(node, idx);
            delete(predChild, node.keys[idx]);
        }
    }

    private int getPredecessor(Node234 node) {
        while (!node.isLeaf)
            node = node.children[node.keyCount];
        return node.keys[node.keyCount - 1];
    }

    private int getSuccessor(Node234 node) {
        while (!node.isLeaf)
            node = node.children[0];
        return node.keys[0];
    }

    private void fixChild(Node234 parent, int idx) {

        if (idx > 0 && parent.children[idx - 1].keyCount >= 2) {
            borrowFromPrev(parent, idx);
        } else if (idx < parent.keyCount && parent.children[idx + 1].keyCount >= 2) {
            borrowFromNext(parent, idx);
        } else {
            if (idx < parent.keyCount)
                merge(parent, idx);
            else
                merge(parent, idx - 1);
        }
    }

    private void borrowFromPrev(Node234 parent, int idx) {

        Node234 child = parent.children[idx];
        Node234 sibling = parent.children[idx - 1];

        for (int i = child.keyCount - 1; i >= 0; i--)
            child.keys[i + 1] = child.keys[i];

        child.keys[0] = parent.keys[idx - 1];

        if (!child.isLeaf)
            child.children[child.keyCount + 1] = sibling.children[sibling.keyCount];

        parent.keys[idx - 1] = sibling.keys[sibling.keyCount - 1];

        child.keyCount++;
        sibling.keyCount--;
    }

    private void borrowFromNext(Node234 parent, int idx) {

        Node234 child = parent.children[idx];
        Node234 sibling = parent.children[idx + 1];

        child.keys[child.keyCount] = parent.keys[idx];

        if (!child.isLeaf)
            child.children[child.keyCount + 1] = sibling.children[0];

        parent.keys[idx] = sibling.keys[0];

        for (int i = 1; i < sibling.keyCount; i++)
            sibling.keys[i - 1] = sibling.keys[i];

        if (!sibling.isLeaf) {
            for (int i = 1; i <= sibling.keyCount; i++)
                sibling.children[i - 1] = sibling.children[i];
        }

        child.keyCount++;
        sibling.keyCount--;
    }

    private void merge(Node234 parent, int idx) {

        Node234 child = parent.children[idx];
        Node234 sibling = parent.children[idx + 1];

        child.keys[1] = parent.keys[idx];
        child.keys[2] = sibling.keys[0];
        child.keyCount = 3;

        if (!child.isLeaf) {
            child.children[2] = sibling.children[0];
            child.children[3] = sibling.children[1];
        }

        for (int i = idx + 1; i < parent.keyCount; i++) {
            parent.keys[i - 1] = parent.keys[i];
            parent.children[i] = parent.children[i + 1];
        }

        parent.keyCount--;
    }

    /* =====================
       AFFICHAGE
       ===================== */

    @Override
    public void printInOrder() {
        printInOrder(root);
        System.out.println();
    }

    private void printInOrder(Node234 node) {
        if (node == null) return;

        for (int i = 0; i < node.keyCount; i++) {
            if (!node.isLeaf)
                printInOrder(node.children[i]);
            System.out.print(node.keys[i] + " ");
        }
        if (!node.isLeaf)
            printInOrder(node.children[node.keyCount]);
    }

    @Override
    public void printTree() {
        printTree(root, "", true);
    }

    private void printTree(Node234 node, String prefix, boolean last) {
        if (node == null) return;

        System.out.print(prefix + (last ? "└── " : "├── "));
        for (int i = 0; i < node.keyCount; i++) {
            System.out.print(node.keys[i]);
            if (i < node.keyCount - 1) System.out.print(",");
        }
        System.out.println();

        if (!node.isLeaf) {
            for (int i = 0; i <= node.keyCount; i++) {
                printTree(node.children[i],
                        prefix + (last ? "    " : "│   "),
                        i == node.keyCount);
            }
        }
    }
}
