package test;

import core.StringSearchStructure;
import core.TriePrintable;
import trees.arbre.recherche.Trie;
import trees.arbre.recherche.PatriciaTrie;
import trees.arbre.recherche.PatriciaTrieString;
//import trees.arbre.recherche.BriandaisTree;

public class MainTrieTest {

    public static void main(String[] args) {

        test("TRIE CLASSIQUE", new Trie());
        test("PATRICIA STRING TRIE", new PatriciaTrieString());
        //test("ARBRE BRIANDAIS", new BriandaisTree());
    }

    private static void test(String name, StringSearchStructure structure) {

        System.out.println("\n===== TEST " + name + " =====");

        String[] words = {
            "algo", "algorithme", "algèbre",
            "arbre", "arbuste", "arc",
            "base", "binaire", "briandais"
        };

        for (String w : words) {
            System.out.println("Insertion : " + w);
            structure.insert(w);
        }

        if (structure instanceof PatriciaTrieString) {
            System.out.println("\nRecherche 'alg' : "
                    + ((PatriciaTrieString)structure).containsPrefix("alg"));  // true

            System.out.println("\nRecherche 'o' : "
                    + ((PatriciaTrieString)structure).containsPrefix("o")); // false

            System.out.println("\nRecherche 'ar' : "
                    + ((PatriciaTrieString)structure).containsPrefix("ar"));    // true

            System.out.println("\nRecherche 'bri' : "
                    + ((PatriciaTrieString)structure).containsPrefix("bri"));   // true
        }

        System.out.println("\nRecherche 'arbre' : "
                + structure.contains("arbre"));

        System.out.println("Suppression 'arbre'");
        structure.delete("arbre");

        System.out.println("Recherche 'arbre' après suppression : "
                + structure.contains("arbre"));

        if (structure instanceof TriePrintable printable) {
            System.out.println("\nContenu :");
            printable.print();
        }

        System.out.println("----------------------------------");
    }
}
