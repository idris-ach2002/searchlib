package trees.arbre.recherche;


import core.SearchStructure;
import java.util.ArrayList;

/**
 * Structure de recherche basée sur un tableau trié
 * utilisant la recherche dichotomique.
 *
 * Complexité :
 * - Recherche : O(log n)
 * - Insertion : O(n)
 * - Suppression : O(n)
 *
 * Implémentation 100 % manuelle (sans API externe).
 */
public class DichotomicSearchArray implements SearchStructure {

    private final ArrayList<Integer> data;

    public DichotomicSearchArray() {
        data = new ArrayList<>();
    }

    /* =========================
       RECHERCHE DICHOTOMIQUE
       ========================= */

    /**
     * Recherche dichotomique classique.
     *
     * @return indice de la clé ou -1 si absente
     */
    private int dichotomicSearch(int key) {
        int left = 0;
        int right = data.size() - 1;

        while (left <= right) {
            int mid = left + (right - left) / 2;
            int midValue = data.get(mid);

            if (midValue == key)
                return mid;
            else if (key < midValue)
                right = mid - 1;
            else
                left = mid + 1;
        }

        return -1;
    }

    @Override
    public boolean contains(int key) {
        return dichotomicSearch(key) != -1;
    }

    /* =========================
       INSERTION (O(n))
       ========================= */

    /**
     * Trouve la position d'insertion par dichotomie.
     */
    private int findInsertionIndexDichotomic(int key) {
        int left = 0;
        int right = data.size() - 1;
        int pos = 0;

        while (left <= right) {
            int mid = left + (right - left) / 2;

            if (data.get(mid) == key)
                return -1; // doublon

            if (key < data.get(mid)) {
                right = mid - 1;
                pos = mid;
            } else {
                left = mid + 1;
                pos = left;
            }
        }
        return pos;
    }

    @Override
    public void insert(int key) {

        if (data.isEmpty()) {
            data.add(key);
            return;
        }

        int index = findInsertionIndexDichotomic(key);
        if (index != -1)
            data.add(index, key);
    }

    /* =========================
       SUPPRESSION (O(n))
       ========================= */

    @Override
    public void delete(int key) {
        int index = dichotomicSearch(key);
        if (index != -1)
            data.remove(index);
    }

    /* =========================
       DEBUG / BENCH
       ========================= */

    public int size() {
        return data.size();
    }

    @Override
    public String toString() {
        return data.toString();
    }
}
