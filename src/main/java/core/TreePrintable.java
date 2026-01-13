package core;

/**
 * Interface optionnelle pour les structures arborescentes
 * permettant l'affichage (debug / pédagogie).
 */
public interface TreePrintable {

    /**
     * Affichage infixe (ordre croissant).
     */
    void printInOrder();

    /**
     * Affichage arborescent (structure).
     */
    void printTree();
}
