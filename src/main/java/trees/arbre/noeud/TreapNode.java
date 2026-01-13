package trees.arbre.noeud;

public class TreapNode {

    public int key;
    public int priority;
    public TreapNode left;
    public TreapNode right;

    public TreapNode(int key, int priority) {
        this.key = key;
        this.priority = priority;
    }
}
