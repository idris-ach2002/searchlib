# Arbres AVL

Les **arbres AVL** sont des **arbres binaires de recherche strictement équilibrés en hauteur**. Ils garantissent, après chaque insertion ou suppression, que la différence de hauteur entre les sous-arbres gauche et droit de tout nœud est **au plus 1**.

Ce document est conçu comme un **poly de cours** : toutes les définitions, invariants, cas d’insertion, cas de suppression, pseudo-codes et schémas sont fournis..

---

## 1. Définitions et notations

On considère des **arbres binaires de recherche (ABR)**.

Chaque nœud `x` contient :
- une clé `x.cle`
- un pointeur vers son fils gauche `x.gauche`
- un pointeur vers son fils droit `x.droit`
- une valeur entière `x.hauteur`

La hauteur d’un nœud est définie par :
- `h(null) = 0`
- `h(x) = 1 + max(h(x.gauche), h(x.droit))`

---

**Définition (facteur d’équilibre)**

Pour tout nœud `x`, on définit :

\[
balance(x) = h(x.gauche) - h(x.droit)
\]

Un arbre est **AVL** si, pour tout nœud `x` :

\[
balance(x) \in \{-1, 0, +1\}
\]

---

## 2. Propriétés fondamentales

**Propriété 1** — Un arbre AVL est un ABR.

**Propriété 2** — Pour tout nœud, la hauteur est maintenue explicitement.

**Propriété 3** — L’arbre est équilibré localement en chaque nœud.

---

**Proposition** Un arbre AVL contenant `n` nœuds possède une hauteur :

\[
h = O(\log n)
\]

Cette borne garantit que les opérations `rechercher`, `ajouter` et `supprimer` s’exécutent en temps logarithmique.

---

## 3. Recherche dans un arbre AVL

La recherche dans un arbre AVL est **strictement identique** à la recherche dans un ABR classique. L’équilibrage garantit simplement que le chemin suivi est de longueur logarithmique.

### Pseudo-code

```java
rechercher(x, cle) {
  while (x != null && x.cle != cle) {
    if (cle < x.cle)
      x = x.gauche;
    else
      x = x.droit;
  }
  return x;
}
```

### Exemple

Recherche de `25` dans l’arbre suivant :

```mermaid
graph TD
  30((30)) --- 20 & 40
  20((20)) --- 10 & 25
  40((40)) --- 35 & 50
```

Chemin suivi : `30 → 20 → 25`

---

## 4. Rotations

Les rotations sont des transformations locales qui :
- préservent la propriété ABR
- restaurent l’équilibre AVL
- s’exécutent en temps constant

---

### 4.1 Rotation droite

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

### 4.2 Rotation gauche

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

## 5. Insertion dans un arbre AVL

L’insertion se déroule en **trois phases** :
1. insertion ABR classique
2. mise à jour des hauteurs
3. rééquilibrage éventuel

---

### 5.1 Insertion ABR

```java
inserer(x, cle) {
  if (x == null)
    return new Noeud(cle);

  if (cle < x.cle)
    x.gauche = inserer(x.gauche, cle);
  else if (cle > x.cle)
    x.droit = inserer(x.droit, cle);
  else
    return x;

  x.hauteur = 1 + max(h(x.gauche), h(x.droit));
  return equilibrer(x);
}
```

---

## 6. Déséquilibres après insertion

Un déséquilibre apparaît lorsque `|balance(x)| = 2`.

Il existe **quatre cas exhaustifs**.

---

### Cas LL — Gauche-Gauche

Insertion dans le sous-arbre gauche du fils gauche.

```mermaid
graph TD
  z((z)) --- y((y))
  y --- x((x))
```

Correction : rotation droite sur `z`.

---

### Cas RR — Droite-Droite

Insertion dans le sous-arbre droit du fils droit.

```mermaid
graph TD
  z((z)) --- y((y))
  y --- x((x))
```

Correction : rotation gauche sur `z`.

---

### Cas LR — Gauche-Droite

```mermaid
graph TD
  z((z)) --- y((y))
  y --- T & x((x))
```

Correction :
1. rotation gauche sur `y`
2. rotation droite sur `z`

---

### Cas RL — Droite-Gauche

```mermaid
graph TD
  z((z)) --- y((y))
  y --- x((x)) & T
```

Correction :
1. rotation droite sur `y`
2. rotation gauche sur `z`

---

## 7. Suppression dans un arbre AVL

La suppression comporte également trois phases :
1. suppression ABR classique
2. mise à jour des hauteurs
3. rééquilibrage

---

### 7.1 Suppression ABR

```java
supprimer(x, cle) {
  if (x == null)
    return null;

  if (cle < x.cle)
    x.gauche = supprimer(x.gauche, cle);
  else if (cle > x.cle)
    x.droit = supprimer(x.droit, cle);
  else {
    if (x.gauche == null || x.droit == null)
      return (x.gauche != null) ? x.gauche : x.droit;
    else {
      y = minimum(x.droit);
      x.cle = y.cle;
      x.droit = supprimer(x.droit, y.cle);
    }
  }

  x.hauteur = 1 + max(h(x.gauche), h(x.droit));
  return equilibrer(x);
}
```

---

## 8. Déséquilibres après suppression

Contrairement à l’insertion, **plusieurs rééquilibrages peuvent être nécessaires** lors de la remontée.

Les mêmes quatre cas apparaissent, mais les conditions portent sur les facteurs d’équilibre des fils.

---

### Cas LL après suppression

```mermaid
graph TD
  z((z)) --- y((y))
  y --- x((x)) & T
```

Condition : `balance(z) = +2` et `balance(y) >= 0`

Correction : rotation droite sur `z`.

---

### Cas LR après suppression

Condition : `balance(z) = +2` et `balance(y) < 0`

Correction : rotation gauche sur `y`, puis rotation droite sur `z`.

---

### Cas RR après suppression

Condition : `balance(z) = -2` et `balance(y) <= 0`

Correction : rotation gauche sur `z`.

---

### Cas RL après suppression

Condition : `balance(z) = -2` et `balance(y) > 0`

Correction : rotation droite sur `y`, puis rotation gauche sur `z`.

---

## 9. Diagramme de déroulement du rééquilibrage

```mermaid
graph TD
  start[Noeud modifié] --> check{balance ?}
  check -->|OK| stop[Fin]
  check -->|LL| ll[Rotation droite]
  check -->|RR| rr[Rotation gauche]
  check -->|LR| lr[Double rotation]
  check -->|RL| rl[Double rotation]
  ll --> stop
  rr --> stop
  lr --> stop
  rl --> stop
```

---

## 10. Complexité

| Opération | Complexité |
|----------|------------|
| Recherche | O(log n) |
| Insertion | O(log n) |
| Suppression | O(log n) |

---

## 11. Conclusion

Les arbres AVL offrent un **équilibrage strict**, garantissant des temps de recherche optimaux. Ce choix implique davantage de rotations, en particulier lors des suppressions, mais fournit une structure particulièrement adaptée aux applications nécessitant de très nombreuses recherches.

---
