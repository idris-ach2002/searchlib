package trees.arbre.recherche;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

/**
 * Hachage parfait (2 niveaux).
 * Ensemble statique de clés.
 *
 * Recherche : O(1) pire cas
 * Mémoire : O(n) en moyenne
 */
public class PerfectHashTable {

    /* =======================
       HACHAGE UNIVERSEL
       ======================= */

    private static class UniversalHash {
        int a, b, p, m;

        UniversalHash(int m, Random rnd) {
            this.m = m;
            this.p = 10000019; // nombre premier
            a = rnd.nextInt(p - 1) + 1;
            b = rnd.nextInt(p);
        }

        int hash(int x) {
            return Math.floorMod(a * x + b, p) % m;
        }
    }

    /* =======================
       NIVEAU 2
       ======================= */

    private static class SecondaryTable {
        Integer[] table;
        UniversalHash h;

        SecondaryTable(List<Integer> keys, Random rnd) {
            int n = keys.size();
            int size = n * n;

            if (n == 0) {
                table = null;
                return;
            }

            while (true) {
                table = new Integer[size];
                h = new UniversalHash(size, rnd);
                boolean collision = false;

                for (int x : keys) {
                    int pos = h.hash(x);
                    if (table[pos] != null) {
                        collision = true;
                        break;
                    }
                    table[pos] = x;
                }

                if (!collision)
                    break;
            }
        }

        boolean contains(int key) {
            if (table == null) return false;
            int pos = h.hash(key);
            return table[pos] != null && table[pos] == key;
        }
    }

    /* =======================
       NIVEAU 1
       ======================= */

    private final int n;
    private final UniversalHash h1;
    private final SecondaryTable[] buckets;

    /* =======================
       CONSTRUCTEUR
       ======================= */

    public PerfectHashTable(int[] keys) {
        this.n = keys.length;
        Random rnd = new Random();

        int m = n;
        h1 = new UniversalHash(m, rnd);

        List<Integer>[] temp = new ArrayList[m];
        for (int i = 0; i < m; i++)
            temp[i] = new ArrayList<>();

        for (int x : keys)
            temp[h1.hash(x)].add(x);

        buckets = new SecondaryTable[m];
        for (int i = 0; i < m; i++)
            buckets[i] = new SecondaryTable(temp[i], rnd);
    }

    /* =======================
       RECHERCHE
       ======================= */

    public boolean contains(int key) {
        int i = h1.hash(key);
        return buckets[i].contains(key);
    }
}
