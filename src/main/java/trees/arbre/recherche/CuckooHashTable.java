package trees.arbre.recherche;

import core.SearchStructure;
import java.util.Random;

/**
 * Cuckoo Hashing (2 tables, 2 fonctions de hachage).
 *
 * Recherche : O(1) pire cas
 * Insertion : O(1) amorti
 */
public class CuckooHashTable implements SearchStructure {

    private static final int MAX_KICKS = 32;

    private Integer[] table1;
    private Integer[] table2;
    private int capacity;
    private int size;

    private int a1, b1, a2, b2;
    private final Random rand = new Random();

    /* =====================
       CONSTRUCTEUR
       ===================== */

    public CuckooHashTable() {
        capacity = 4096;
        table1 = new Integer[capacity];
        table2 = new Integer[capacity];
        size = 0;
        generateHashFunctions();
    }

    /* =====================
       FONCTIONS DE HACHAGE
       ===================== */

    private void generateHashFunctions() {
        a1 = rand.nextInt(capacity - 1) + 1;
        b1 = rand.nextInt(capacity);
        a2 = rand.nextInt(capacity - 1) + 1;
        b2 = rand.nextInt(capacity);
    }

    private int h1(int key) {
        return Math.abs(a1 * key + b1) % capacity;
    }

    private int h2(int key) {
        return Math.abs(a2 * key + b2) % capacity;
    }

    /* =====================
       INSERTION
       ===================== */

    @Override
    public void insert(int key) {

        if (contains(key))
            return;

        Integer curr = key;
        int tableIndex = 1;

        for (int i = 0; i < MAX_KICKS; i++) {

            if (tableIndex == 1) {
                int pos = h1(curr);
                if (table1[pos] == null) {
                    table1[pos] = curr;
                    size++;
                    return;
                }
                Integer tmp = table1[pos];
                table1[pos] = curr;
                curr = tmp;
                tableIndex = 2;

            } else {
                int pos = h2(curr);
                if (table2[pos] == null) {
                    table2[pos] = curr;
                    size++;
                    return;
                }
                Integer tmp = table2[pos];
                table2[pos] = curr;
                curr = tmp;
                tableIndex = 1;
            }
        }

        // trop d'éjections → rehash
        rehash();
        insert(curr);
    }

    /* =====================
       RECHERCHE
       ===================== */

    @Override
    public boolean contains(int key) {
        return table1[h1(key)] != null && table1[h1(key)] == key
            || table2[h2(key)] != null && table2[h2(key)] == key;
    }

    /* =====================
       SUPPRESSION
       ===================== */

    @Override
    public void delete(int key) {

        int p1 = h1(key);
        if (table1[p1] != null && table1[p1] == key) {
            table1[p1] = null;
            size--;
            return;
        }

        int p2 = h2(key);
        if (table2[p2] != null && table2[p2] == key) {
            table2[p2] = null;
            size--;
        }
    }

    /* =====================
       REHASH GLOBAL
       ===================== */

    private void rehash() {

        Integer[] old1 = table1;
        Integer[] old2 = table2;

        capacity *= 2;
        table1 = new Integer[capacity];
        table2 = new Integer[capacity];
        size = 0;

        generateHashFunctions();

        for (Integer x : old1)
            if (x != null) insert(x);

        for (Integer x : old2)
            if (x != null) insert(x);
    }

    /* =====================
       DEBUG
       ===================== */

    @Override
    public String toString() {
        return "CuckooHashTable { size=" + size
             + ", capacity=" + capacity
             + ", load=" + String.format("%.2f", (double) size / (2 * capacity))
             + " }";
    }
}
