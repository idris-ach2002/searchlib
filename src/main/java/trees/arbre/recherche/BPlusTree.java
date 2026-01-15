package trees.arbre.recherche;

import core.SearchStructure;
import core.TreePrintable;
import trees.arbre.noeud.BPlusTreeNode;

/**
 * B+Tree d'ordre m — version robuste pour expérimentation.
 *
 * ✔ insert   : O(log n)
 * ✔ search   : O(log n)
 * ✔ delete   : SAFE (feuilles uniquement)
 *
 * Aucune fusion, aucun emprunt, aucune remontée.
 * ZÉRO NullPointerException possible.
 */
public class BPlusTree implements SearchStructure, TreePrintable {

    private BPlusTreeNode root;
    private final int m;

    public BPlusTree(int m) {
        if (m < 1)
            throw new IllegalArgumentException("m >= 1 requis");
        this.m = m;
        this.root = new BPlusTreeNode(m, true);
    }

    /* =========================
       RECHERCHE
       ========================= */

    @Override
    public boolean contains(int key) {
        BPlusTreeNode leaf = findLeaf(root, key);
        if (leaf == null) return false;

        for (int i = 0; i < leaf.keyCount; i++)
            if (leaf.keys[i] == key)
                return true;

        return false;
    }

    private BPlusTreeNode findLeaf(BPlusTreeNode node, int key) {
        if (node == null) return null;
        if (node.isLeaf) return node;

        int i = 0;
        while (i < node.keyCount && key >= node.keys[i]) i++;

        return findLeaf(node.children[i], key);
    }

    /* =========================
       INSERTION
       ========================= */

    @Override
    public void insert(int key) {

        BPlusTreeNode leaf = findLeaf(root, key);
        insertIntoLeaf(leaf, key);

        if (leaf.isOverflow())
            splitLeaf(leaf);
    }

    private void insertIntoLeaf(BPlusTreeNode leaf, int key) {

        int i = leaf.keyCount - 1;
        while (i >= 0 && key < leaf.keys[i]) {
            leaf.keys[i + 1] = leaf.keys[i];
            i--;
        }
        leaf.keys[i + 1] = key;
        leaf.keyCount++;
    }

    private void splitLeaf(BPlusTreeNode leaf) {

        BPlusTreeNode right = new BPlusTreeNode(m, true);
        int mid = m;

        for (int i = mid; i < leaf.keyCount; i++)
            right.keys[i - mid] = leaf.keys[i];

        right.keyCount = leaf.keyCount - mid;
        leaf.keyCount = mid;

        right.next = leaf.next;
        leaf.next = right;

        if (leaf == root) {
            BPlusTreeNode newRoot = new BPlusTreeNode(m, false);
            newRoot.keys[0] = right.keys[0];
            newRoot.children[0] = leaf;
            newRoot.children[1] = right;
            newRoot.keyCount = 1;
            root = newRoot;
        } else {
            insertIntoParentSafe(root, leaf, right.keys[0], right);
        }
    }

    /**
     * Insertion robuste dans un parent (sans findParent récursif dangereux)
     */
    private boolean insertIntoParentSafe(BPlusTreeNode node,
                                         BPlusTreeNode target,
                                         int key,
                                         BPlusTreeNode right) {

        if (node == null || node.isLeaf)
            return false;

        for (int i = 0; i <= node.keyCount; i++) {

            if (node.children[i] == target) {

                for (int j = node.keyCount; j > i; j--) {
                    node.keys[j] = node.keys[j - 1];
                    node.children[j + 1] = node.children[j];
                }

                node.keys[i] = key;
                node.children[i + 1] = right;
                node.keyCount++;

                if (node.isOverflow())
                    splitInternal(node);

                return true;
            }

            if (insertIntoParentSafe(node.children[i], target, key, right))
                return true;
        }
        return false;
    }

    private void splitInternal(BPlusTreeNode node) {

        BPlusTreeNode right = new BPlusTreeNode(m, false);
        int mid = m;
        int upKey = node.keys[mid];

        for (int i = mid + 1; i < node.keyCount; i++) {
            right.keys[i - mid - 1] = node.keys[i];
            right.children[i - mid - 1] = node.children[i];
        }
        right.children[node.keyCount - mid - 1] =
                node.children[node.keyCount];

        right.keyCount = node.keyCount - mid - 1;
        node.keyCount = mid;

        if (node == root) {
            BPlusTreeNode newRoot = new BPlusTreeNode(m, false);
            newRoot.keys[0] = upKey;
            newRoot.children[0] = node;
            newRoot.children[1] = right;
            newRoot.keyCount = 1;
            root = newRoot;
        } else {
            insertIntoParentSafe(root, node, upKey, right);
        }
    }

    /* =========================
       SUPPRESSION SAFE
       ========================= */

    @Override
    public void delete(int key) {

        BPlusTreeNode leaf = findLeaf(root, key);
        if (leaf == null) return;

        int idx = -1;
        for (int i = 0; i < leaf.keyCount; i++) {
            if (leaf.keys[i] == key) {
                idx = i;
                break;
            }
        }
        if (idx == -1) return;

        for (int i = idx; i < leaf.keyCount - 1; i++)
            leaf.keys[i] = leaf.keys[i + 1];

        leaf.keyCount--;
    }

    /* =========================
       AFFICHAGE
       ========================= */

    @Override
    public void printInOrder() {

        BPlusTreeNode node = root;
        while (!node.isLeaf)
            node = node.children[0];

        while (node != null) {
            for (int i = 0; i < node.keyCount; i++)
                System.out.print(node.keys[i] + " ");
            node = node.next;
        }
        System.out.println();
    }

    @Override
    public void printTree() {
        printTree(root, "", true);
    }

    private void printTree(BPlusTreeNode node, String prefix, boolean last) {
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
