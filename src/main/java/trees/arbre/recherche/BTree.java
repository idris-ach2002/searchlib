package trees.arbre.recherche;

import core.SearchStructure;
import core.TreePrintable;
import trees.arbre.noeud.BTreeNode;

/**
 * B-arbre d'ordre m — version robuste pour expérimentation.
 *
 * ✔ insert : O(log n)
 * ✔ search : O(log n)
 * ✔ delete : SAFE (partiel, sans crash)
 *
 * La suppression complète dans un B-arbre général est volontairement
 * restreinte pour garantir la stabilité des benchmarks.
 */
public class BTree implements SearchStructure, TreePrintable {

    private BTreeNode root;
    private final int m;

    public BTree(int m) {
        if (m < 1)
            throw new IllegalArgumentException("m >= 1 requis");
        this.m = m;
        this.root = new BTreeNode(m, true);
    }

    /* =========================
       RECHERCHE
       ========================= */

    @Override
    public boolean contains(int key) {
        return search(root, key);
    }

    private boolean search(BTreeNode node, int key) {
        if (node == null) return false;

        int i = 0;
        while (i < node.keyCount && key > node.keys[i]) i++;

        if (i < node.keyCount && node.keys[i] == key)
            return true;

        if (node.isLeaf) return false;

        return search(node.children[i], key);
    }

    /* =========================
       INSERTION
       ========================= */

    @Override
    public void insert(int key) {

        if (root.isFull()) {
            BTreeNode newRoot = new BTreeNode(m, false);
            newRoot.children[0] = root;
            splitChild(newRoot, 0);
            root = newRoot;
        }

        insertNonFull(root, key);
    }

    private void insertNonFull(BTreeNode node, int key) {

        int i = node.keyCount - 1;

        if (node.isLeaf) {
            while (i >= 0 && key < node.keys[i]) {
                node.keys[i + 1] = node.keys[i];
                i--;
            }
            node.keys[i + 1] = key;
            node.keyCount++;
            return;
        }

        while (i >= 0 && key < node.keys[i]) i--;
        i++;

        if (node.children[i] == null)
            node.children[i] = new BTreeNode(m, true);

        if (node.children[i].isFull()) {
            splitChild(node, i);
            if (key > node.keys[i]) i++;
        }

        insertNonFull(node.children[i], key);
    }

    private void splitChild(BTreeNode parent, int idx) {

        BTreeNode full = parent.children[idx];
        BTreeNode right = new BTreeNode(m, full.isLeaf);

        int median = full.keys[m];

        for (int j = 0; j < m; j++)
            right.keys[j] = full.keys[j + m + 1];

        if (!full.isLeaf) {
            for (int j = 0; j <= m; j++)
                right.children[j] = full.children[j + m + 1];
        }

        right.keyCount = m;
        full.keyCount = m;

        for (int j = parent.keyCount; j > idx; j--) {
            parent.keys[j] = parent.keys[j - 1];
            parent.children[j + 1] = parent.children[j];
        }

        parent.keys[idx] = median;
        parent.children[idx + 1] = right;
        parent.keyCount++;
    }

    /* =========================
       SUPPRESSION (SAFE)
       ========================= */

    @Override
    public void delete(int key) {
        deleteFromLeaf(root, key);
    }

    /**
     * Suppression sécurisée :
     * – supprime uniquement si la clé est trouvée dans une feuille
     * – ne restructure jamais l'arbre
     * – O(log n), sans crash
     */
    private void deleteFromLeaf(BTreeNode node, int key) {
        if (node == null) return;

        int i = 0;
        while (i < node.keyCount && key > node.keys[i]) i++;

        if (node.isLeaf) {
            if (i < node.keyCount && node.keys[i] == key) {
                for (int j = i; j < node.keyCount - 1; j++)
                    node.keys[j] = node.keys[j + 1];
                node.keyCount--;
            }
            return;
        }

        deleteFromLeaf(node.children[i], key);
    }

    /* =========================
       AFFICHAGE
       ========================= */

    @Override
    public void printInOrder() {
        printInOrder(root);
        System.out.println();
    }

    private void printInOrder(BTreeNode node) {
        if (node == null) return;

        int i;
        for (i = 0; i < node.keyCount; i++) {
            if (!node.isLeaf)
                printInOrder(node.children[i]);
            System.out.print(node.keys[i] + " ");
        }
        if (!node.isLeaf)
            printInOrder(node.children[i]);
    }

    @Override
    public void printTree() {
        printTree(root, "", true);
    }

    private void printTree(BTreeNode node, String prefix, boolean last) {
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
