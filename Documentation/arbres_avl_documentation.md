# Arbres AVL

Les **arbres AVL** sont des **arbres binaires de recherche équilibrés en hauteur**. Ils constituent l’une des premières structures garantissant une hauteur logarithmique après chaque insertion ou suppression.

Un arbre AVL est plus strictement équilibré qu’un arbre rouge-noir : pour chaque nœud, la différence de hauteur entre ses deux sous-arbres est **au plus 1**.

---

## Définitions et propriétés

On considère des arbres binaires de recherche (ABR) où chaque nœud contient :
- une clé `cle`
- un fils gauche `gauche`
- un fils droit `droit`
- une information supplémentaire `hauteur`

---

**Définition** Un *arbre AVL* est un ABR tel que, pour tout nœud `x` :

\[
|h(x.gauche) - h(x.droit)| \le 1
\]

Cette contrainte est appelée **facteur d’équilibre**.

---

**Définition** Le **facteur d’équilibre** d’un nœud `x` est défini par :

\[
balance(x) = h(x.gauche) - h(x.droit)
\]

Dans un arbre AVL valide :
- `balance(x) ∈ { -1, 0, +1 }`

---

## Exemple d’arbre AVL

```mermaid
graph TD
  30((30)) --- 20 & 40
  20((20)) --- 10 & 25
  40((40)) --- 35 & 50

  classDef n fill:#e6f3ff,stroke:#333;
  class 30,20,40,10,25,35,50 n;
```

Chaque nœud respecte la contrainte de hauteur.

---

## Hauteur et complexité

**Proposition** Un arbre AVL contenant `n` nœuds a une hauteur `h = O(log n)`.

Cette propriété garantit que :
- `rechercher()`
- `ajouter()`
- `supprimer()`

s’exécutent toutes en **temps logarithmique**.

---

## Rotations

Lorsqu’une insertion ou une suppression viole la contrainte AVL, on restaure l’équilibre à l’aide de **rotations**.

---

### Rotation droite

```mermaid
graph TD
  subgraph Avant
    y((y)) --- x((x)) & T3
    x --- T1 & T2
  end

  subgraph Apres
    x2((x)) --- T1 & y2((y))
    y2 --- T2 & T3
  end
```

---

### Rotation gauche

```mermaid
graph TD
  subgraph Avant
    x((x)) --- T1 & y((y))
    y --- T2 & T3
  end

  subgraph Apres
    y2((y)) --- x2((x)) & T3
    x2 --- T1 & T2
  end
```

---

**Proposition** Les rotations préservent la propriété d’arbre binaire de recherche.

**Complexité** : `O(1)`

---

## Insertion

L’insertion dans un arbre AVL se fait en **deux phases** :
1. insertion ABR classique
2. remontée et rééquilibrage

---

### Insertion ABR

```java
insert(node, key) {
  if (node == null)
    return new Node(key);

  if (key < node.key)
    node.left = insert(node.left, key);
  else if (key > node.key)
    node.right = insert(node.right, key);
  else
    return node;
}
```

---

### Mise à jour de la hauteur

Après chaque insertion :

```java
node.height = 1 + max(height(node.left), height(node.right));
```

---

## Déséquilibres et cas de rotation

Un déséquilibre apparaît lorsque `|balance(node)| > 1`.

Il existe **4 cas fondamentaux**.

---

### Cas 1 — Gauche-Gauche (LL)

Insertion dans le sous-arbre gauche du fils gauche.

```mermaid
graph TD
  z((z)) --- y((y))
  y --- x((x))
```

**Correction** : rotation droite sur `z`.

---

### Cas 2 — Droite-Droite (RR)

Insertion dans le sous-arbre droit du fils droit.

```mermaid
graph TD
  z((z)) --- y((y))
  y --- x((x))
```

**Correction** : rotation gauche sur `z`.

---

### Cas 3 — Gauche-Droite (LR)

Insertion dans le sous-arbre droit du fils gauche.

```mermaid
graph TD
  z((z)) --- y((y))
  y --- T & x((x))
```

**Correction** :
1. rotation gauche sur `y`
2. rotation droite sur `z`

---

### Cas 4 — Droite-Gauche (RL)

Insertion dans le sous-arbre gauche du fils droit.

```mermaid
graph TD
  z((z)) --- y((y))
  y --- x((x)) & T
```

**Correction** :
1. rotation droite sur `y`
2. rotation gauche sur `z`

---

## Suppression

La suppression se fait également en deux étapes :
1. suppression ABR classique
2. remontée et rééquilibrage

---

### Suppression ABR

```java
if (node.left == null || node.right == null)
  return child;
else {
  succ = minimum(node.right);
  node.key = succ.key;
  node.right = delete(node.right, succ.key);
}
```

---

### Rééquilibrage après suppression

Après suppression, on met à jour la hauteur puis on vérifie le facteur d’équilibre.

Les **mêmes 4 cas** (LL, LR, RR, RL) apparaissent, mais les conditions portent sur les **facteurs d’équilibre** des fils.

---

### Exemple — Cas Gauche-Gauche après suppression

```java
if (balance > 1 && balance(node.left) >= 0)
  rotateRight(node);
```

---

## Complexité

| Opération | Complexité |
|----------|------------|
| Recherche | O(log n) |
| Insertion | O(log n) |
| Suppression | O(log n) |

---

## Comparaison AVL / Rouge-Noir

| Critère | AVL | Rouge-Noir |
|-------|-----|-----------|
| Équilibrage | Très strict | Plus souple |
| Hauteur | Plus petite | Légèrement plus grande |
| Insertion | Plus de rotations | Moins de rotations |
| Suppression | Plus coûteuse | Plus efficace |

---

## Conclusion

Les arbres AVL garantissent un équilibrage strict et une excellente performance en recherche. Leur rigidité implique davantage de rotations, ce qui explique pourquoi ils sont parfois remplacés par les arbres rouge-noir dans les bibliothèques standard.

---

**Fin du document**

