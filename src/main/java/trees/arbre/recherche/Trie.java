package trees.arbre.recherche;

import core.StringSearchStructure;
import core.TriePrintable;
import trees.arbre.noeud.TrieNode;

/**
 * Trie classique (digital) pour chaînes de caractères.
 */
public class Trie implements StringSearchStructure, TriePrintable {

    private final TrieNode root;

    public Trie() {
        root = new TrieNode();
    }

    /* =====================
       INSERTION
       ===================== */

    @Override
    public void insert(String key) {

        TrieNode current = root;

        for (char c : key.toCharArray()) {
            current = current.children.computeIfAbsent(c, k -> new TrieNode());
        }
        current.isEndOfWord = true;
    }

    /* =====================
       RECHERCHE
       ===================== */

    @Override
    public boolean contains(String key) {

        TrieNode current = root;

        for (char c : key.toCharArray()) {
            current = current.children.get(c);
            if (current == null)
                return false;
        }
        return current.isEndOfWord;
    }

    /* =====================
       SUPPRESSION
       ===================== */

    @Override
    public void delete(String key) {
        delete(root, key, 0);
    }

    private boolean delete(TrieNode node, String key, int depth) {

        if (depth == key.length()) {
            if (!node.isEndOfWord)
                return false;
            node.isEndOfWord = false;
            return node.children.isEmpty();
        }

        char c = key.charAt(depth);
        TrieNode child = node.children.get(c);
        if (child == null)
            return false;

        boolean shouldDeleteChild = delete(child, key, depth + 1);

        if (shouldDeleteChild) {
            node.children.remove(c);
            return node.children.isEmpty() && !node.isEndOfWord;
        }
        return false;
    }

    /* =====================
       AFFICHAGE
       ===================== */

    @Override
    public void print() {
        print(root, "");
    }

    private void print(TrieNode node, String prefix) {
        if (node.isEndOfWord)
            System.out.println(prefix);

        for (var entry : node.children.entrySet()) {
            print(entry.getValue(), prefix + entry.getKey());
        }
    }
}

