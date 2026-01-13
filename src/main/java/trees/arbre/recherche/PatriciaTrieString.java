package trees.arbre.recherche;

import core.StringSearchStructure;
import core.TriePrintable;
import java.util.HashMap;
import java.util.Map;

/**
 * Patricia Trie pour chaînes (Radix Tree) — version sûre.
 */
public class PatriciaTrieString implements StringSearchStructure, TriePrintable {

    private static class Node {
        String label;
        boolean isEnd;
        Map<Character, Node> children = new HashMap<>();

        Node(String label) {
            this.label = label;
        }
    }

    private final Node root = new Node("");

    /* =====================
       INSERTION
       ===================== */

    @Override
    public void insert(String key) {
        insert(root, key);
    }

    private void insert(Node node, String key) {

        for (Node child : node.children.values()) {

            String label = child.label;
            int common = commonPrefixLength(key, label);

            if (common == 0)
                continue;

            // cas exact
            if (common == label.length() && common == key.length()) {
                child.isEnd = true;
                return;
            }

            // le label est un préfixe
            if (common == label.length()) {
                insert(child, key.substring(common));
                return;
            }

            // split propre (sans cycle)
            Node split = new Node(label.substring(common));
            split.children = child.children;
            split.isEnd = child.isEnd;

            child.label = label.substring(0, common);
            child.children = new HashMap<>();
            child.children.put(split.label.charAt(0), split);
            child.isEnd = (common == key.length());

            if (common < key.length()) {
                Node newNode = new Node(key.substring(common));
                newNode.isEnd = true;
                child.children.put(newNode.label.charAt(0), newNode);
            }
            return;
        }

        // aucun préfixe commun
        Node newNode = new Node(key);
        newNode.isEnd = true;
        node.children.put(key.charAt(0), newNode);
    }

    /* =====================
       RECHERCHE
       ===================== */

    @Override
    public boolean contains(String key) {
        return contains(root, key);
    }

    private boolean contains(Node node, String key) {

        if (key.isEmpty())
            return node.isEnd;

        Node child = node.children.get(key.charAt(0));
        if (child == null)
            return false;

        if (!key.startsWith(child.label))
            return false;

        return contains(child, key.substring(child.label.length()));
    }


    public boolean containsPrefix(String prefix) {
        return containsPrefix(root, prefix);
    }

    private boolean containsPrefix(Node node, String key) {

        if (key.isEmpty())
            return true;

        Node child = node.children.get(key.charAt(0));
        if (child == null)
            return false;

        if (key.startsWith(child.label))
            return containsPrefix(child, key.substring(child.label.length()));

        if (child.label.startsWith(key))
            return true;

        return false;
    }



    /* =====================
       SUPPRESSION (SANS FUSION)
       ===================== */

    @Override
    public void delete(String key) {
        delete(root, key);
    }

    private boolean delete(Node node, String key) {

        if (key.isEmpty()) {
            node.isEnd = false;
            return node.children.isEmpty();
        }

        Node child = node.children.get(key.charAt(0));
        if (child == null || !key.startsWith(child.label))
            return false;

        boolean removeChild =
                delete(child, key.substring(child.label.length()));

        if (removeChild)
            node.children.remove(child.label.charAt(0));

        return node.children.isEmpty() && !node.isEnd;
    }

    /* =====================
       UTILITAIRE
       ===================== */

    private int commonPrefixLength(String a, String b) {
        int i = 0;
        while (i < a.length() && i < b.length()
                && a.charAt(i) == b.charAt(i))
            i++;
        return i;
    }

    /* =====================
       AFFICHAGE
       ===================== */

    @Override
    public void print() {
        print(root, "");
    }

    private void print(Node node, String prefix) {

        String current = prefix + node.label;
        if (node.isEnd)
            System.out.println(current);

        for (Node child : node.children.values()) {
            print(child, current);
        }
    }
}
