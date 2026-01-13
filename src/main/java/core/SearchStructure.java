package core;

/**
 * Interface commune à toutes les structures de recherche.
 * 
 * Elle permet :
 * - une utilisation uniforme côté client
 * - une expérimentation équitable (benchmark)
 */
public interface SearchStructure {

    /**
     * Insère une clé dans la structure.
     *
     * @param key clé à insérer
     */
    void insert(int key);

    /**
     * Vérifie la présence d'une clé.
     *
     * @param key clé recherchée
     * @return true si la clé est présente, false sinon
     */
    boolean contains(int key);

    /**
     * Supprime une clé de la structure.
     *
     * @param key clé à supprimer
     */
    void delete(int key);
}
