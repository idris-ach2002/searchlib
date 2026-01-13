package trees.arbre.recherche;

import core.TreePrintable;
import core.SearchStructure;
import trees.arbre.noeud.Node;
import trees.arbre.noeud.Node.Color;

/**
 * Implémentation d'un Arbre Rouge-Noir (ARN).
 *
 * Garantit une hauteur O(log n).
 */
public class RedBlackTree implements SearchStructure, TreePrintable {

    private final Node NIL;
    private Node root;

    public RedBlackTree() {
        NIL = new Node(0, Color.BLACK);
        NIL.setLeft(NIL);
        NIL.setRight(NIL);
        NIL.setParent(NIL);
        root = NIL;
    }

    public Node getNIL() {
        return NIL;
    }

    @Override
    public void printInOrder() {
        printInOrder(root);
        System.out.println();
    }

    private void printInOrder(Node node) {
        if (node != NIL) {
            printInOrder(node.getLeft());
            System.out.print(node.getKey() + "(" + node.getColor() + ") ");
            printInOrder(node.getRight());
        }
    }
    @Override
    public void printTree() {
        printTree(root, "", true);
    }

    private void printTree(Node node, String prefix, boolean isLeft) {
        if (node != NIL) {
            System.out.print(prefix + (isLeft ? "├── " : "└── ") + node.getKey()
                    + "(" + node.getColor() + ")\n");
            printTree(node.getLeft(), prefix + (isLeft ? "│   " : "    "), true);
            printTree(node.getRight(), prefix + (isLeft ? "│   " : "    "), false);
        }
    }

    /**
     * Rotation gauche autour du nœud x.
     */
    private void leftRotate(Node x) {
        Node y = x.getRight();
        x.setRight(y.getLeft());

        if (y.getLeft() != NIL)
            y.getLeft().setParent(x);

        y.setParent(x.getParent());

        if (x.getParent() == NIL) {
            root = y;
        } else if (x == x.getParent().getLeft()) {
            x.getParent().setLeft(y);
        } else {
            x.getParent().setRight(y);
        }

        y.setLeft(x);
        x.setParent(y);
    }

    /**
     * Rotation droite autour du nœud x.
     */
    private void rightRotate(Node x) {
        Node y = x.getLeft();
        x.setLeft(y.getRight());

        if (y.getRight() != NIL)
            y.getRight().setParent(x);

        y.setParent(x.getParent());

        if (x.getParent() == NIL) {
            root = y;
        } else if (x == x.getParent().getRight()) {
            x.getParent().setRight(y);
        } else {
            x.getParent().setLeft(y);
        }

        y.setRight(x);
        x.setParent(y);
    }


    @Override
    public void insert(int key) {
        Node z = new Node(key, Color.RED);
        z.setLeft(NIL);
        z.setRight(NIL);

        Node y = NIL;
        Node x = root;

        while (x != NIL) {
            y = x;
            x = key < x.getKey() ? x.getLeft() : x.getRight();
        }

        z.setParent(y);

        if (y == NIL) {
            root = z;
        } else if (key < y.getKey()) {
            y.setLeft(z);
        } else {
            y.setRight(z);
        }

        insertFixup(z);
    }


    @Override
    public void delete(int key) {
        Node z = search(key);
        if (z == NIL) return;
        delete(z);
    }


    @Override
    public boolean contains(int key) {
        return search(key) != NIL;
    }



    /**
     * Correction après insertion.
     */
    private void insertFixup(Node z) {
        while (z.getParent().getColor() == Color.RED) {
            if (z.getParent() == z.getParent().getParent().getLeft()) {
                Node y = z.getParent().getParent().getRight();
                if (y.getColor() == Color.RED) {
                    z.getParent().setColor(Color.BLACK);
                    y.setColor(Color.BLACK);
                    z.getParent().getParent().setColor(Color.RED);
                    z = z.getParent().getParent();
                } else {
                    if (z == z.getParent().getRight()) {
                        z = z.getParent();
                        leftRotate(z);
                    }
                    z.getParent().setColor(Color.BLACK);
                    z.getParent().getParent().setColor(Color.RED);
                    rightRotate(z.getParent().getParent());
                }
            } else {
                // miroir
                Node y = z.getParent().getParent().getLeft();
                if (y.getColor() == Color.RED) {
                    z.getParent().setColor(Color.BLACK);
                    y.setColor(Color.BLACK);
                    z.getParent().getParent().setColor(Color.RED);
                    z = z.getParent().getParent();
                } else {
                    if (z == z.getParent().getLeft()) {
                        z = z.getParent();
                        rightRotate(z);
                    }
                    z.getParent().setColor(Color.BLACK);
                    z.getParent().getParent().setColor(Color.RED);
                    leftRotate(z.getParent().getParent());
                }
            }
        }
        root.setColor(Color.BLACK);
    }


    /**
     * Remplace le sous-arbre enraciné en u par celui enraciné en v.
     */
    private void transplant(Node u, Node v) {
        if (u.getParent() == NIL) {
            root = v;
        } else if (u == u.getParent().getLeft()) {
            u.getParent().setLeft(v);
        } else {
            u.getParent().setRight(v);
        }
        v.setParent(u.getParent());
    }


    /**
     * Renvoie le nœud de clé minimale du sous-arbre enraciné en x.
     */
    private Node minimum(Node x) {
        while (x.getLeft() != NIL) {
            x = x.getLeft();
        }
        return x;
    }



    /**
     * Supprime un nœud de l'arbre rouge-noir.
     */
    private void delete(Node z) {
        Node y = z;
        Node.Color yOriginalColor = y.getColor();
        Node x;

        if (z.getLeft() == NIL) {
            x = z.getRight();
            transplant(z, z.getRight());
        } else if (z.getRight() == NIL) {
            x = z.getLeft();
            transplant(z, z.getLeft());
        } else {
            y = minimum(z.getRight());
            yOriginalColor = y.getColor();
            x = y.getRight();

            if (y.getParent() == z) {
                x.setParent(y);
            } else {
                transplant(y, y.getRight());
                y.setRight(z.getRight());
                y.getRight().setParent(y);
            }

            transplant(z, y);
            y.setLeft(z.getLeft());
            y.getLeft().setParent(y);
            y.setColor(z.getColor());
        }

        if (yOriginalColor == Node.Color.BLACK) {
            deleteFixup(x);
        }
    }


    /**
     * Correction des propriétés rouge-noir après suppression.
     */
    private void deleteFixup(Node x) {
        while (x != root && x.getColor() == Node.Color.BLACK) {

            if (x == x.getParent().getLeft()) {
                Node w = x.getParent().getRight();

                // Cas 1 : frère rouge
                if (w.getColor() == Node.Color.RED) {
                    w.setColor(Node.Color.BLACK);
                    x.getParent().setColor(Node.Color.RED);
                    leftRotate(x.getParent());
                    w = x.getParent().getRight();
                }

                // Cas 2 : frère noir, enfants noirs
                if (w.getLeft().getColor() == Node.Color.BLACK &&
                    w.getRight().getColor() == Node.Color.BLACK) {
                    w.setColor(Node.Color.RED);
                    x = x.getParent();
                } else {

                    // Cas 3 : frère noir, enfant proche rouge
                    if (w.getRight().getColor() == Node.Color.BLACK) {
                        w.getLeft().setColor(Node.Color.BLACK);
                        w.setColor(Node.Color.RED);
                        rightRotate(w);
                        w = x.getParent().getRight();
                    }

                    // Cas 4 : frère noir, enfant éloigné rouge
                    w.setColor(x.getParent().getColor());
                    x.getParent().setColor(Node.Color.BLACK);
                    w.getRight().setColor(Node.Color.BLACK);
                    leftRotate(x.getParent());
                    x = root;
                }

            } else { // miroir gauche <-> droite
                Node w = x.getParent().getLeft();

                if (w.getColor() == Node.Color.RED) {
                    w.setColor(Node.Color.BLACK);
                    x.getParent().setColor(Node.Color.RED);
                    rightRotate(x.getParent());
                    w = x.getParent().getLeft();
                }

                if (w.getRight().getColor() == Node.Color.BLACK &&
                    w.getLeft().getColor() == Node.Color.BLACK) {
                    w.setColor(Node.Color.RED);
                    x = x.getParent();
                } else {

                    if (w.getLeft().getColor() == Node.Color.BLACK) {
                        w.getRight().setColor(Node.Color.BLACK);
                        w.setColor(Node.Color.RED);
                        leftRotate(w);
                        w = x.getParent().getLeft();
                    }

                    w.setColor(x.getParent().getColor());
                    x.getParent().setColor(Node.Color.BLACK);
                    w.getLeft().setColor(Node.Color.BLACK);
                    rightRotate(x.getParent());
                    x = root;
                }
            }
        }

        x.setColor(Node.Color.BLACK);
    }


    /**
     * Recherche un nœud contenant la clé donnée.
     *
     * @param key clé à rechercher
     * @return le nœud correspondant ou NIL si absent
     *
     * Complexité : O(log n)
     */
    public Node search(int key) {
        Node x = root;

        while (x != NIL && x.getKey() != key) {
            x = (key < x.getKey()) ? x.getLeft() : x.getRight();
        }

        return x;
    }



}
