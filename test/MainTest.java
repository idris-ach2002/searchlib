package test;

import core.SearchStructure;
import core.TreePrintable;
import trees.arbre.recherche.CuckooHashTable;
import trees.arbre.recherche.AVLTree;
import trees.arbre.recherche.BPlusTree;
import trees.arbre.recherche.BTree;
import trees.arbre.recherche.BinarySearchTree;
import trees.arbre.recherche.BinaryTrie;
import trees.arbre.recherche.DichotomicSearchArray;
import trees.arbre.recherche.RedBlackTree;
import trees.arbre.recherche.SkipList;
import trees.arbre.recherche.SplayTree;
import trees.arbre.recherche.Treap;
import trees.arbre.recherche.TwoThreeFourTree;
import trees.arbre.recherche.HashTableDynamicChaining;

public class MainTest {

    public static void main(String[] args) {

        test("ABR", new BinarySearchTree());
        test("ARN", new RedBlackTree());
        test("AVL", new AVLTree());
        test("ARBRE 2-3-4", new TwoThreeFourTree());
        test("B-TREE (m = 2)", new BTree(2)); // B-arbre plus large
        test("B+TREE (m = 2)", new BPlusTree(2));
        test("SKIP LIST", new SkipList());
        test("TREAP", new Treap());
        test("SPLAY TREE", new SplayTree());
        test("TRIE BINAIRE (La représentation Binaire des entier)", new BinaryTrie());
        test("HASH TABLE DYNAMIQUE (4096)", new HashTableDynamicChaining());
        test("CUCKOO HASHING", new CuckooHashTable());
        test("TABLEAU TRIÉ (RECHERCHE DICHOTOMIQUE)", new DichotomicSearchArray());
    }

    private static void test(String name, SearchStructure structure) {

        System.out.println("\n===== TEST " + name + " =====");

        int[] values = {20, 15, 25, 10, 18, 22, 30, 5, 12};

        for (int v : values) {
            System.out.println("Insertion de " + v);
            structure.insert(v);
            printState(structure);
        }

        System.out.println("\nRecherche 18 : " + structure.contains(18));

        System.out.println("\nSuppression de 18");
        structure.delete(18);
        printState(structure);

        System.out.println("Recherche 18 après suppression : "
                + structure.contains(18));
    }

    private static void printState(SearchStructure structure) {

        if (structure instanceof TreePrintable printable) {
            System.out.println("InOrder :");
            printable.printInOrder();
            System.out.println("Structure :");
            printable.printTree();
        } else {
            System.out.println(structure.toString());
        }

        System.out.println("----------------------------------");
    }
}
