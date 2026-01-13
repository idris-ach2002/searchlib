package test;

import trees.arbre.recherche.PatriciaTrie;

public class MainPatriciaBinaryTest {

    public static void main(String[] args) {

        PatriciaTrie pt = new PatriciaTrie();

        int[] values = {20, 15, 25, 10, 18, 22, 30, 5, 12};

        for (int v : values)
            pt.insert(v);

        System.out.println("Recherche 18 : " + pt.contains(18));
        System.out.println("Recherche 25 : " + pt.contains(25));
        System.out.println("Recherche 7  : " + pt.contains(7));
    }
}
