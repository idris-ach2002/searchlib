package trees.arbre.recherche;

import core.StringSearchStructure;
import core.TriePrintable;
import trees.arbre.noeud.BriandaisNode;

/**
 * Arbre de Briandais (Trie fils / frères).
 */
public class BriandaisTree implements StringSearchStructure, TriePrintable {

    private BriandaisNode root;

    /* =====================
       INSERTION
       ===================== */

    @Override
    public void insert(String key) {
        root = insert(root, key, 0);
    }

    private BriandaisNode insert(BriandaisNode node, String key, int index) {

        if (index == key.length())
            return node;

        char c = key.charAt(index);

        if (node == null) {
            node = new BriandaisNode(c);
            node.firstChild = insert(node.firstChild, key, index + 1);
            if (index + 1 == key.length())
                node.isEnd = true;
            return node;
        }

        if (node.c == c) {
            node.firstChild = insert(node.firstChild, key, index + 1);
            if (index + 1 == key.length())
                node.isEnd = true;
        } else {
            node.nextSibling = insert(node.nextSibling, key, index);
        }

        return node;
    }

    /* =====================
       RECHERCHE
       ===================== */

    @Override
    public boolean contains(String key) {
        return contains(root, key, 0);
    }

    private boolean contains(BriandaisNode node, String key, int index) {

        if (node == null)
            return false;

        if (index == key.length())
            return false;

        char c = key.charAt(index);

        if (node.c == c) {
            if (index + 1 == key.length())
                return node.isEnd;
            return contains(node.firstChild, key, index + 1);
        }

        return contains(node.nextSibling, key, index);
    }

    /* =====================
       SUPPRESSION
       ===================== */

    @Override
    public void delete(String key) {
        root = delete(root, key, 0);
    }

    private BriandaisNode delete(BriandaisNode node, String key, int index) {

        if (node == null)
            return null;

        char c = key.charAt(index);

        if (node.c == c) {

            if (index + 1 == key.length()) {
                node.isEnd = false;
            } else {
                node.firstChild = delete(node.firstChild, key, index + 1);
            }

            if (!node.isEnd && node.firstChild == null)
                return node.nextSibling;

        } else {
            node.nextSibling = delete(node.nextSibling, key, index);
        }

        return node;
    }

    /* =====================
       AFFICHAGE
       ===================== */

    @Override
    public void print() {
        print(root, "");
    }

    private void print(BriandaisNode node, String prefix) {

        if (node == null)
            return;

        String current = prefix + node.c;

        if (node.isEnd)
            System.out.println(current);

        print(node.firstChild, current);
        print(node.nextSibling, prefix);
    }
}
