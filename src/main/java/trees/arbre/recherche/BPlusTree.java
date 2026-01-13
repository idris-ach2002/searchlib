package trees.arbre.recherche;

import core.SearchStructure;
import core.TreePrintable;
import trees.arbre.noeud.BPlusTreeNode;

/**
 * B+Tree d'ordre m.
 *
 * Données stockées uniquement dans les feuilles.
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

    /*  =========================================================================================================================
                                                RECHERCHE
     ========================================================================================================================= */

    @Override
    public boolean contains(int key) {
        BPlusTreeNode leaf = findLeaf(root, key);
        for (int i = 0; i < leaf.keyCount; i++) {
            if (leaf.keys[i] == key)
                return true;
        }
        return false;
    }

    private BPlusTreeNode findLeaf(BPlusTreeNode node, int key) {
        if (node.isLeaf) return node;

        int i = 0;
        while (i < node.keyCount && key >= node.keys[i]) i++;
        return findLeaf(node.children[i], key);
    }

       /* =========================================================================================================================
                                                 INSERTION
       ========================================================================================================================= */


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

        for (int i = mid; i < leaf.keyCount; i++) {
            right.keys[i - mid] = leaf.keys[i];
        }
        right.keyCount = leaf.keyCount - mid;
        leaf.keyCount = mid;

        // chaînage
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
            insertIntoParent(leaf, right.keys[0], right);
        }
    }

    private void insertIntoParent(BPlusTreeNode left, int key, BPlusTreeNode right) {

        BPlusTreeNode parent = findParent(root, left);

        int i = parent.keyCount - 1;
        while (i >= 0 && key < parent.keys[i]) {
            parent.keys[i + 1] = parent.keys[i];
            parent.children[i + 2] = parent.children[i + 1];
            i--;
        }

        parent.keys[i + 1] = key;
        parent.children[i + 2] = right;
        parent.keyCount++;

        if (parent.isOverflow())
            splitInternal(parent);
    }

    private void splitInternal(BPlusTreeNode node) {

        BPlusTreeNode right = new BPlusTreeNode(m, false);
        int mid = m;

        for (int i = mid + 1; i < node.keyCount; i++) {
            right.keys[i - mid - 1] = node.keys[i];
            right.children[i - mid - 1] = node.children[i];
        }
        right.children[node.keyCount - mid - 1] = node.children[node.keyCount];

        right.keyCount = node.keyCount - mid - 1;
        int upKey = node.keys[mid];

        node.keyCount = mid;

        if (node == root) {
            BPlusTreeNode newRoot = new BPlusTreeNode(m, false);
            newRoot.keys[0] = upKey;
            newRoot.children[0] = node;
            newRoot.children[1] = right;
            newRoot.keyCount = 1;
            root = newRoot;
        } else {
            insertIntoParent(node, upKey, right);
        }
    }

    private BPlusTreeNode findParent(BPlusTreeNode current, BPlusTreeNode child) {
        if (current.isLeaf) return null;

        for (int i = 0; i <= current.keyCount; i++) {
            if (current.children[i] == child)
                return current;

            BPlusTreeNode res = findParent(current.children[i], child);
            if (res != null)
                return res;
        }
        return null;
    }


       /* =========================================================================================================================
                                        BEGIN       SUPPRESSION
       ========================================================================================================================= */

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

        removeFromLeaf(leaf, idx);

        if (leaf != root && leaf.keyCount < m) {
            fixLeafUnderflow(leaf);
        }

        // racine vide
        if (!root.isLeaf && root.keyCount == 0) {
            root = root.children[0];
        }
    }


    private void removeFromLeaf(BPlusTreeNode leaf, int idx) {
        for (int i = idx; i < leaf.keyCount - 1; i++) {
            leaf.keys[i] = leaf.keys[i + 1];
        }
        leaf.keyCount--;
    }

    private void fixLeafUnderflow(BPlusTreeNode leaf) {

        BPlusTreeNode parent = findParent(root, leaf);
        int index = getChildIndex(parent, leaf);

        // essayer emprunt à gauche
        if (index > 0) {
            BPlusTreeNode left = parent.children[index - 1];
            if (left.keyCount > m) {
                borrowFromLeftLeaf(parent, leaf, left, index);
                return;
            }
        }

        // essayer emprunt à droite
        if (index < parent.keyCount) {
            BPlusTreeNode right = parent.children[index + 1];
            if (right.keyCount > m) {
                borrowFromRightLeaf(parent, leaf, right, index);
                return;
            }
        }

        // fusion
        if (index > 0) {
            mergeLeaves(parent, index - 1);
        } else {
            mergeLeaves(parent, index);
        }
    }


    private void borrowFromLeftLeaf(BPlusTreeNode parent,
                                    BPlusTreeNode leaf,
                                    BPlusTreeNode left,
                                    int index) {

        // décalage
        for (int i = leaf.keyCount; i > 0; i--) {
            leaf.keys[i] = leaf.keys[i - 1];
        }

        leaf.keys[0] = left.keys[left.keyCount - 1];
        leaf.keyCount++;
        left.keyCount--;

        // mise à jour de l’index
        parent.keys[index - 1] = leaf.keys[0];
    }



    private void borrowFromRightLeaf(BPlusTreeNode parent,
                                    BPlusTreeNode leaf,
                                    BPlusTreeNode right,
                                    int index) {

        leaf.keys[leaf.keyCount] = right.keys[0];
        leaf.keyCount++;

        for (int i = 0; i < right.keyCount - 1; i++) {
            right.keys[i] = right.keys[i + 1];
        }
        right.keyCount--;

        // mise à jour de l’index
        parent.keys[index] = right.keys[0];
    }


    private void mergeLeaves(BPlusTreeNode parent, int index) {

        BPlusTreeNode left = parent.children[index];
        BPlusTreeNode right = parent.children[index + 1];

        for (int i = 0; i < right.keyCount; i++) {
            left.keys[left.keyCount + i] = right.keys[i];
        }
        left.keyCount += right.keyCount;

        left.next = right.next;

        // suppression de la clé d’index
        for (int i = index; i < parent.keyCount - 1; i++) {
            parent.keys[i] = parent.keys[i + 1];
            parent.children[i + 1] = parent.children[i + 2];
        }
        parent.keyCount--;

        if (parent != root && parent.keyCount < m) {
            fixInternalUnderflow(parent);
        }
    }


    private void fixInternalUnderflow(BPlusTreeNode node) {

        BPlusTreeNode parent = findParent(root, node);
        if (parent == null) return;

        int index = getChildIndex(parent, node);

        // emprunt gauche
        if (index > 0) {
            BPlusTreeNode left = parent.children[index - 1];
            if (left.keyCount > m) {
                borrowFromLeftInternal(parent, node, left, index);
                return;
            }
        }

        // emprunt droite
        if (index < parent.keyCount) {
            BPlusTreeNode right = parent.children[index + 1];
            if (right.keyCount > m) {
                borrowFromRightInternal(parent, node, right, index);
                return;
            }
        }

        // fusion
        if (index > 0)
            mergeInternal(parent, index - 1);
        else
            mergeInternal(parent, index);
    }


    private void borrowFromLeftInternal(BPlusTreeNode parent,
                                    BPlusTreeNode node,
                                    BPlusTreeNode left,
                                    int index) {

    for (int i = node.keyCount; i > 0; i--) {
        node.keys[i] = node.keys[i - 1];
        node.children[i + 1] = node.children[i];
    }
    node.children[1] = node.children[0];

    node.keys[0] = parent.keys[index - 1];
    parent.keys[index - 1] = left.keys[left.keyCount - 1];

    node.children[0] = left.children[left.keyCount];
    node.keyCount++;
    left.keyCount--;
}

    private void borrowFromRightInternal(BPlusTreeNode parent,
                                        BPlusTreeNode node,
                                        BPlusTreeNode right,
                                        int index) {

        node.keys[node.keyCount] = parent.keys[index];
        parent.keys[index] = right.keys[0];

        node.children[node.keyCount + 1] = right.children[0];
        node.keyCount++;

        for (int i = 0; i < right.keyCount - 1; i++) {
            right.keys[i] = right.keys[i + 1];
            right.children[i] = right.children[i + 1];
        }
        right.children[right.keyCount - 1] = right.children[right.keyCount];
        right.keyCount--;
    }

    private void mergeInternal(BPlusTreeNode parent, int index) {

        BPlusTreeNode left = parent.children[index];
        BPlusTreeNode right = parent.children[index + 1];

        left.keys[left.keyCount] = parent.keys[index];

        for (int i = 0; i < right.keyCount; i++) {
            left.keys[left.keyCount + 1 + i] = right.keys[i];
            left.children[left.keyCount + 1 + i] = right.children[i];
        }
        left.children[left.keyCount + 1 + right.keyCount] =
                right.children[right.keyCount];

        left.keyCount += right.keyCount + 1;

        for (int i = index; i < parent.keyCount - 1; i++) {
            parent.keys[i] = parent.keys[i + 1];
            parent.children[i + 1] = parent.children[i + 2];
        }
        parent.keyCount--;
    }

    private int getChildIndex(BPlusTreeNode parent, BPlusTreeNode child) {
        for (int i = 0; i <= parent.keyCount; i++) {
            if (parent.children[i] == child)
                return i;
        }
        return -1;
    }


       /* =========================================================================================================================
                                                END   SUPPRESSION
       ========================================================================================================================= */




       /* =========================================================================================================================
                                                     AFFICHAGE
        =========================================================================================================================*/

    @Override
    public void printInOrder() {

        // aller à la feuille la plus à gauche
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
