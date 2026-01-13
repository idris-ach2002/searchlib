package trees.arbre.recherche;

import core.SearchStructure;
import core.TreePrintable;
import trees.arbre.noeud.BinaryTrieNode;

/**
 * Trie binaire (arbre lexicographique binaire).
 * Clés entières, parcourues bit par bit.
 */
public class BinaryTrie implements SearchStructure, TreePrintable {

    private static final int WORD_SIZE = 32;
    private final BinaryTrieNode root = new BinaryTrieNode();

    /* =====================
       INSERTION
       ===================== */

    @Override
    public void insert(int key) {

        BinaryTrieNode current = root;

        for (int i = WORD_SIZE - 1; i >= 0; i--) {
            int bit = (key >>> i) & 1;

            if (bit == 0) {
                if (current.zero == null)
                    current.zero = new BinaryTrieNode();
                current = current.zero;
            } else {
                if (current.one == null)
                    current.one = new BinaryTrieNode();
                current = current.one;
            }
        }
        current.isEnd = true;
    }

    /* =====================
       RECHERCHE
       ===================== */

    @Override
    public boolean contains(int key) {

        BinaryTrieNode current = root;

        for (int i = WORD_SIZE - 1; i >= 0; i--) {
            int bit = (key >>> i) & 1;
            current = (bit == 0) ? current.zero : current.one;
            if (current == null)
                return false;
        }
        return current.isEnd;
    }

    /* =====================
       SUPPRESSION
       ===================== */

    @Override
    public void delete(int key) {
        delete(root, key, WORD_SIZE - 1);
    }

    private boolean delete(BinaryTrieNode node, int key, int bitIndex) {

        if (node == null)
            return false;

        if (bitIndex < 0) {
            if (!node.isEnd)
                return false;
            node.isEnd = false;
            return node.zero == null && node.one == null;
        }

        int bit = (key >>> bitIndex) & 1;
        BinaryTrieNode child = (bit == 0) ? node.zero : node.one;

        boolean shouldDeleteChild =
                delete(child, key, bitIndex - 1);

        if (shouldDeleteChild) {
            if (bit == 0)
                node.zero = null;
            else
                node.one = null;

            return !node.isEnd && node.zero == null && node.one == null;
        }
        return false;
    }

    /* =====================
       AFFICHAGE
       ===================== */

    @Override
    public void printInOrder() {
        print(root, 0, 0);
        System.out.println();
    }

    private void print(BinaryTrieNode node, int value, int depth) {

        if (node == null)
            return;

        if (depth == WORD_SIZE && node.isEnd) {
            System.out.print(value + " ");
        }

        if (node.zero != null)
            print(node.zero, value << 1, depth + 1);

        if (node.one != null)
            print(node.one, (value << 1) | 1, depth + 1);
    }

    @Override
    public void printTree() {
        printTree(root, "");
    }

    private void printTree(BinaryTrieNode node, String prefix) {

        if (node == null)
            return;

        if (node.isEnd)
            System.out.println(prefix + "•");

        if (node.zero != null)
            printTree(node.zero, prefix + "0");

        if (node.one != null)
            printTree(node.one, prefix + "1");
    }
}
