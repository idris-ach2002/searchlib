package test;

import core.StringSearchStructure;
import core.TriePrintable;
import trees.arbre.recherche.Trie;
//import trees.arbre.recherche.BinaryTrie;
//import trees.arbre.recherche.PatriciaTrie;
//import trees.arbre.recherche.BriandaisTree;

public class MainTrieTest {

    public static void main(String[] args) {

        test("TRIE CLASSIQUE", new Trie());
        //test("TRIE BINAIRE", new BinaryTrie());
        //test("PATRICIA TRIE", new PatriciaTrie());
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
