package trees.arbre.recherche;
import core.TreePrintable;
import core.SearchStructure;
import trees.arbre.noeud.BTreeNode;


/**
 * B-arbre d'ordre m (conforme au cours).
 *
 * Recherche, insertion, suppression : O(log n)
 */
public class BTree implements SearchStructure, TreePrintable {

    private BTreeNode root;
    private final int m;

    public BTree(int m) {
        if (m < 1)
            throw new IllegalArgumentException("m doit être >= 1");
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
        int i = 0;
        while (i < node.keyCount && key > node.keys[i]) i++;

        if (i < node.keyCount && node.keys[i] == key)
            return true;

        if (node.isLeaf)
            return false;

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

    private void splitChild(BTreeNode parent, int index) {

        BTreeNode full = parent.children[index];
        BTreeNode right = new BTreeNode(m, full.isLeaf);

        // clé médiane
        int medianKey = full.keys[m];

        // right reçoit les m clés de droite
        for (int j = 0; j < m; j++) {
            right.keys[j] = full.keys[j + m + 1];
        }
        right.keyCount = m;

        // enfants
        if (!full.isLeaf) {
            for (int j = 0; j <= m; j++) {
                right.children[j] = full.children[j + m + 1];
            }
        }

        // full garde les m clés de gauche
        full.keyCount = m;

        // décalage dans le parent
        for (int j = parent.keyCount; j > index; j--) {
            parent.keys[j] = parent.keys[j - 1];
            parent.children[j + 1] = parent.children[j];
        }

        parent.keys[index] = medianKey;
        parent.children[index + 1] = right;
        parent.keyCount++;
    }


    /* =========================
       SUPPRESSION
       ========================= */

    @Override
    public void delete(int key) {
        if (root == null) return;

        delete(root, key);

        if (root.keyCount == 0 && !root.isLeaf)
            root = root.children[0];
    }

    private void delete(BTreeNode node, int key) {

        int idx = findKey(node, key);

        if (idx < node.keyCount && node.keys[idx] == key) {

            if (node.isLeaf) {
                removeFromLeaf(node, idx);
            } else {
                removeFromInternal(node, idx);
            }

        } else {
            if (node.isLeaf) return;

            if (node.children[idx].keyCount == m)
                fixChild(node, idx);

            delete(node.children[idx], key);
        }
    }

    private int findKey(BTreeNode node, int key) {
        int idx = 0;
        while (idx < node.keyCount && node.keys[idx] < key) idx++;
        return idx;
    }

    private void removeFromLeaf(BTreeNode node, int idx) {
        for (int i = idx; i < node.keyCount - 1; i++)
            node.keys[i] = node.keys[i + 1];
        node.keyCount--;
    }

    private void removeFromInternal(BTreeNode node, int idx) {

        BTreeNode left = node.children[idx];
        BTreeNode right = node.children[idx + 1];

        if (left.keyCount > m) {
            int pred = getPredecessor(left);
            node.keys[idx] = pred;
            delete(left, pred);
        } else if (right.keyCount > m) {
            int succ = getSuccessor(right);
            node.keys[idx] = succ;
            delete(right, succ);
        } else {
            merge(node, idx);
            delete(left, node.keys[idx]);
        }
    }

    private int getPredecessor(BTreeNode node) {
        while (!node.isLeaf)
            node = node.children[node.keyCount];
        return node.keys[node.keyCount - 1];
    }

    private int getSuccessor(BTreeNode node) {
        while (!node.isLeaf)
            node = node.children[0];
        return node.keys[0];
    }

    private void fixChild(BTreeNode parent, int idx) {

        if (idx > 0 && parent.children[idx - 1].keyCount > m) {
            borrowFromLeft(parent, idx);
        } else if (idx < parent.keyCount && parent.children[idx + 1].keyCount > m) {
            borrowFromRight(parent, idx);
        } else {
            if (idx < parent.keyCount)
                merge(parent, idx);
            else
                merge(parent, idx - 1);
        }
    }

    private void borrowFromLeft(BTreeNode parent, int idx) {

        BTreeNode child = parent.children[idx];
        BTreeNode left = parent.children[idx - 1];

        for (int i = child.keyCount - 1; i >= 0; i--)
            child.keys[i + 1] = child.keys[i];

        child.keys[0] = parent.keys[idx - 1];
        parent.keys[idx - 1] = left.keys[left.keyCount - 1];

        child.keyCount++;
        left.keyCount--;
    }

    private void borrowFromRight(BTreeNode parent, int idx) {

        BTreeNode child = parent.children[idx];
        BTreeNode right = parent.children[idx + 1];

        child.keys[child.keyCount] = parent.keys[idx];
        parent.keys[idx] = right.keys[0];

        for (int i = 1; i < right.keyCount; i++)
            right.keys[i - 1] = right.keys[i];

        child.keyCount++;
        right.keyCount--;
    }

    private void merge(BTreeNode parent, int idx) {

        BTreeNode child = parent.children[idx];
        BTreeNode right = parent.children[idx + 1];

        child.keys[m] = parent.keys[idx];

        for (int i = 0; i < right.keyCount; i++)
            child.keys[i + m + 1] = right.keys[i];

        if (!child.isLeaf) {
            for (int i = 0; i <= right.keyCount; i++)
                child.children[i + m + 1] = right.children[i];
        }

        child.keyCount += right.keyCount + 1;

        for (int i = idx + 1; i < parent.keyCount; i++) {
            parent.keys[i - 1] = parent.keys[i];
            parent.children[i] = parent.children[i + 1];
        }

        parent.keyCount--;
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
