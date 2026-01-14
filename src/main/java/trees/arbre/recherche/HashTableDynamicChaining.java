package trees.arbre.recherche;

import core.SearchStructure;
import java.util.LinkedList;

/**
 * Table de hachage dynamique avec chaînage séparé.
 *
 * - Redimensionnement automatique si alpha >= 0.8
 * - Taille doublée + rehash complet
 *
 * Complexité amortie : Θ(1)
 */
public class HashTableDynamicChaining implements SearchStructure {

    private static final double LOAD_FACTOR = 0.8;

    private int size;           // nombre d'éléments
    private int capacity;       // nombre de buckets
    private LinkedList<Integer>[] table;

    /* =====================
       CONSTRUCTEUR
       ===================== */

    @SuppressWarnings("unchecked")
    public HashTableDynamicChaining() {
        this.capacity = 4096;
        this.size = 0;
        table = new LinkedList[capacity];
        for (int i = 0; i < capacity; i++)
            table[i] = new LinkedList<>();
    }

    /* =====================
       FONCTION DE HACHAGE
       ===================== */

    private int hash(int key) {
        return Math.abs(key) % capacity;
    }

    private double loadFactor() {
        return (double) size / capacity;
    }

    /* =====================
       INSERTION
       ===================== */

    @Override
    public void insert(int key) {

        if (contains(key))
            return;

        if (loadFactor() >= LOAD_FACTOR)
            resize();

        int index = hash(key);
        table[index].add(key);
        size++;
    }

    /* =====================
       RECHERCHE
       ===================== */

    @Override
    public boolean contains(int key) {
        return table[hash(key)].contains(key);
    }

    /* =====================
       SUPPRESSION
       ===================== */

    @Override
    public void delete(int key) {
        int index = hash(key);
        if (table[index].remove((Integer) key))
            size--;
    }

    /* =====================
       REDIMENSIONNEMENT
       ===================== */

    @SuppressWarnings("unchecked")
    private void resize() {

        int newCapacity = capacity * 2;
        LinkedList<Integer>[] newTable = new LinkedList[newCapacity];
        for (int i = 0; i < newCapacity; i++)
            newTable[i] = new LinkedList<>();

        // rehash complet
        for (LinkedList<Integer> bucket : table) {
            for (int key : bucket) {
                int index = Math.abs(key) % newCapacity;
                newTable[index].add(key);
            }
        }

        table = newTable;
        capacity = newCapacity;
    }

    /* =====================
       DEBUG / AFFICHAGE
       ===================== */

    @Override
    public String toString() {
        return "HashTableDynamicChaining { size="
                + size + ", capacity=" + capacity
                + ", alpha=" + String.format("%.2f", loadFactor()) + " }";
    }
}
