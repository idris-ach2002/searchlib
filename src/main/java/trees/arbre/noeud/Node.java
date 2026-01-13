package trees.arbre.noeud;

/**
 * Représente un nœud générique pour les arbres de recherche.
 * Utilisé par l'ABR et l'Arbre Rouge-Noir.
 */
public class Node {

    public enum Color {
        RED, BLACK
    }

    private int key;
    private Node left;
    private Node right;
    private Node parent;
    private Color color;

    /**
     * Constructeur pour un nœud standard.
     */
    public Node(int key) {
        this.key = key;
        this.color = Color.BLACK; // par défaut (utile pour ABR)
    }

    /**
     * Constructeur complet.
     */
    public Node(int key, Color color) {
        this.key = key;
        this.color = color;
    }

    // Getters & setters

    public int getKey() { return key; }
    public void setKey(int key) { this.key = key; }

    public Node getLeft() { return left; }
    public void setLeft(Node left) { this.left = left; }

    public Node getRight() { return right; }
    public void setRight(Node right) { this.right = right; }

    public Node getParent() { return parent; }
    public void setParent(Node parent) { this.parent = parent; }

    public Color getColor() { return color; }
    public void setColor(Color color) { this.color = color; }
}
