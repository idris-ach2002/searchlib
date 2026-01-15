package test;

import trees.arbre.recherche.PerfectHashTable;

public class MainPerfectHashTest {

    public static void main(String[] args) {

        System.out.println("===== TEST HACHAGE PARFAIT =====");

        int[] keys = {20, 15, 25, 10, 18, 22, 30, 5, 12};

        PerfectHashTable pht = new PerfectHashTable(keys);

        System.out.println("Recherche 18 : " + pht.contains(18));
        System.out.println("Recherche 99 : " + pht.contains(99));
        System.out.println("Recherche 5  : " + pht.contains(5));
    }
}
