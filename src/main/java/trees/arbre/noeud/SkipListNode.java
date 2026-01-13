package trees.arbre.noeud;

public class SkipListNode {
    public int key;
    public SkipListNode[] forward;

    public SkipListNode(int key, int level) {
        this.key = key;
        this.forward = new SkipListNode[level + 1];
    }
}

