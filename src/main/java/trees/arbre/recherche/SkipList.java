package trees.arbre.recherche;

import core.SearchStructure;
import core.TreePrintable;
import trees.arbre.noeud.SkipListNode;

import java.util.Random;

/**
 * Skip List – structure probabiliste de recherche.
 */
public class SkipList implements SearchStructure, TreePrintable {

    private static final int MAX_LEVEL = 16;
    private static final double P = 0.5;

    private final SkipListNode head;
    private int level;
    private final Random random;

    public SkipList() {
        this.level = 0;
        this.head = new SkipListNode(Integer.MIN_VALUE, MAX_LEVEL);
        this.random = new Random();
    }

    /* =====================
       NIVEAU ALÉATOIRE
       ===================== */

    private int randomLevel() {
        int lvl = 0;
        while (random.nextDouble() < P && lvl < MAX_LEVEL) {
            lvl++;
        }
        return lvl;
    }

    /* =====================
       RECHERCHE
       ===================== */

    @Override
    public boolean contains(int key) {
        SkipListNode current = head;

        for (int i = level; i >= 0; i--) {
            while (current.forward[i] != null &&
                   current.forward[i].key < key) {
                current = current.forward[i];
            }
        }

        current = current.forward[0];
        return current != null && current.key == key;
    }

    /* =====================
       INSERTION
       ===================== */

    @Override
    public void insert(int key) {

        SkipListNode[] update = new SkipListNode[MAX_LEVEL + 1];
        SkipListNode current = head;

        for (int i = level; i >= 0; i--) {
            while (current.forward[i] != null &&
                   current.forward[i].key < key) {
                current = current.forward[i];
            }
            update[i] = current;
        }

        current = current.forward[0];
        if (current != null && current.key == key) return;

        int newLevel = randomLevel();
        if (newLevel > level) {
            for (int i = level + 1; i <= newLevel; i++) {
                update[i] = head;
            }
            level = newLevel;
        }

        SkipListNode newNode = new SkipListNode(key, newLevel);
        for (int i = 0; i <= newLevel; i++) {
            newNode.forward[i] = update[i].forward[i];
            update[i].forward[i] = newNode;
        }
    }

    /* =====================
       SUPPRESSION
       ===================== */

    @Override
    public void delete(int key) {

        SkipListNode[] update = new SkipListNode[MAX_LEVEL + 1];
        SkipListNode current = head;

        for (int i = level; i >= 0; i--) {
            while (current.forward[i] != null &&
                   current.forward[i].key < key) {
                current = current.forward[i];
            }
            update[i] = current;
        }

        current = current.forward[0];
        if (current == null || current.key != key) return;

        for (int i = 0; i <= level; i++) {
            if (update[i].forward[i] != current) break;
            update[i].forward[i] = current.forward[i];
        }

        while (level > 0 && head.forward[level] == null) {
            level--;
        }
    }

    /* =====================
       AFFICHAGE
       ===================== */

    @Override
    public void printInOrder() {
        SkipListNode node = head.forward[0];
        while (node != null) {
            System.out.print(node.key + " ");
            node = node.forward[0];
        }
        System.out.println();
    }

    @Override
    public void printTree() {
        for (int i = level; i >= 0; i--) {
            System.out.print("Niveau " + i + " : ");
            SkipListNode node = head.forward[i];
            while (node != null) {
                System.out.print(node.key + " ");
                node = node.forward[i];
            }
            System.out.println();
        }
    }
}
