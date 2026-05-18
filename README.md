# 🛒 Moteur E-commerce — Démonstration Tests de Mutation avec Pitest
## Projet Master — Exposé sur les Tests de Mutation

---

## 📋 Table des matières
1. [Présentation du projet](#présentation)
2. [Structure du projet](#structure)
3. [Prérequis et installation](#installation)
4. [Comment lancer Pitest](#lancer-pitest)
5. [Comprendre les résultats](#résultats)
6. [La démonstration en 3 actes](#démonstration)
7. [Tableau comparatif final](#comparatif)

---

## 🎯 Présentation du projet <a name="présentation"></a>

Ce projet démontre concrètement la différence entre :
- Une **couverture de code classique** (line coverage) — qui peut atteindre 100% mais laisser des failles
- Un **score de mutation** (mutation score) — qui mesure la qualité RÉELLE des tests

### Le scénario

On implémente un moteur de règles e-commerce avec 3 classes métier :
- `PriceCalculator` → Calcule le prix final TTC
- `DiscountEngine`  → Gère toutes les remises (quantité, promo, fidélité)
- `CartValidator`   → Valide le panier avant commande

On compare ensuite **deux suites de tests** :

| Suite          | Line Coverage | Mutation Score | Verdict         |
|----------------|--------------|----------------|-----------------|
| `WeakTestSuite`  | ~85%         | ~30%           | ❌ Dangereuse   |
| `StrongTestSuite`| ~92%         | ~87%           | ✅ Fiable       |

---

## 🏗️ Structure du projet <a name="structure"></a>

```
ecommerce-mutation-demo/
│
├── pom.xml                          ← Config Maven + Plugin Pitest
│
├── src/main/java/com/ecommerce/
│   ├── model/
│   │   ├── Product.java             ← Produit (nom, prix, stock, solde)
│   │   ├── Customer.java            ← Client (fidélité, pays)
│   │   ├── PromoCode.java           ← Code promo (taux, expiration, usages)
│   │   └── Cart.java                ← Panier (liste de produits + quantités)
│   │
│   └── engine/
│       ├── DiscountEngine.java      ← ★ CLASSE PRINCIPALE — Calcul des remises
│       ├── PriceCalculator.java     ← ★ CLASSE PRINCIPALE — Prix final TTC
│       └── CartValidator.java       ← ★ CLASSE PRINCIPALE — Validation panier
│
└── src/test/java/com/ecommerce/
    ├── weak/
    │   └── WeakTestSuite.java       ← Tests FAIBLES (score ~30%)
    └── strong/
        └── StrongTestSuite.java     ← Tests FORTS  (score ~87%)
```

---

## ⚙️ Prérequis et installation <a name="installation"></a>

### Ce dont vous avez besoin
- **Java JDK 11** minimum (vérifier : `java -version`)
- **Apache Maven 3.6+** (vérifier : `mvn -version`)
- **IDE** : IntelliJ IDEA recommandé (ou VS Code avec extension Java)

### Installation en 3 étapes

```bash
# Étape 1 : Cloner / télécharger le projet
# (ou copier le dossier depuis votre clé USB)

# Étape 2 : Se placer dans le dossier
cd ecommerce-mutation-demo

# Étape 3 : Compiler et vérifier que tout fonctionne
mvn clean compile
```

Si vous voyez `BUILD SUCCESS` → tout est prêt !

---

## 🚀 Comment lancer Pitest <a name="lancer-pitest"></a>

### Commande principale

```bash
mvn clean test org.pitest:pitest-maven:mutationCoverage
```

### Où trouver le rapport ?

```
target/pit-reports/index.html
```

Ouvrir ce fichier dans un navigateur (Chrome, Firefox...).

### Pour lancer UNIQUEMENT les tests faibles

Modifier temporairement `pom.xml` — changer `targetTests` :
```xml
<targetTests>
    <param>com.ecommerce.weak.*</param>
</targetTests>
```

Puis lancer Pitest → Score ~30% visible.

### Pour lancer UNIQUEMENT les tests forts

```xml
<targetTests>
    <param>com.ecommerce.strong.*</param>
</targetTests>
```

Puis lancer Pitest → Score ~87% visible.

### Pour lancer les DEUX suites ensemble

```xml
<targetTests>
    <param>com.ecommerce.*</param>
</targetTests>
```

---

## 📊 Comprendre les résultats <a name="résultats"></a>

### Légende des couleurs dans le rapport HTML

| Couleur      | Signification                                      |
|--------------|----------------------------------------------------|
| 🟢 Vert foncé | Mutation TUÉEⅱ — votre test l'a détectée ✅        |
| 🔴 Rouge foncé| Mutation SURVIVANTE — votre test a échoué ❌       |
| 🟢 Vert clair | Ligne couverte par au moins un test                |
| 🔴 Rouge clair| Ligne non atteinte par les tests                  |

### Métriques importantes

```
Line Coverage   = Lignes exécutées / Total lignes × 100
Mutation Score  = Mutants tués / Total mutants × 100
Test Strength   = Mutants tués / Mutants dans code couvert × 100
```

### Interpréter le score

```
< 50%   → Tests très insuffisants — à revoir entièrement
50–70%  → Tests corrects mais améliorables
70–85%  → Bonne qualité — niveau recommandé en production
> 85%   → Excellent — idéal pour du code critique
```

---

## 🎭 La démonstration en 3 actes <a name="démonstration"></a>

### Acte 1 — Montrer les tests FAIBLES (5 minutes)

1. Modifier `pom.xml` → `targetTests = com.ecommerce.weak.*`
2. Lancer `mvn clean test pitest:mutationCoverage`
3. Ouvrir `target/pit-reports/index.html`
4. Montrer le score ~30% et les nombreux mutants rouges
5. Pointer sur un mutant survivant et expliquer POURQUOI il survit

**Message clé :** *"Ces tests ont 85% de couverture de code, mais 70% des
règles métier ne sont pas vraiment vérifiées."*

---

### Acte 2 — Analyser un mutant survivant (5 minutes)

Exemple de mutant survivant typique dans `DiscountEngine` :

```
SURVIVED — DiscountEngine.java line 87
Mutator : CONDITIONALS_BOUNDARY
Original : if (nbArticles >= 10)
Mutated  : if (nbArticles > 10)
```

**Explication :**
- Le code original donne 10% de remise pour EXACTEMENT 10 articles
- Le mutant ne donne 10% qu'à partir de 11 articles
- La suite faible ne teste JAMAIS exactement 10 articles
- Résultat : un bug de ce type passerait en production sans être détecté !

**Test qui tuerait ce mutant :**
```java
assertEquals(0.10, discountEngine.calculerRemiseQuantite(10), 0.001);
```

---

### Acte 3 — Montrer les tests FORTS (5 minutes)

1. Modifier `pom.xml` → `targetTests = com.ecommerce.strong.*`
2. Relancer `mvn clean test pitest:mutationCoverage`
3. Comparer le nouveau rapport avec le précédent
4. Score passe de ~30% à ~87% → progression visible en live !

**Message clé :** *"En ajoutant des assertions précises et des tests
de valeurs limites, on est passé de 30% à 87% de score de mutation.
C'est ça, la vraie qualité des tests."*

---

## 📈 Tableau comparatif final <a name="comparatif"></a>

| Métrique            | Suite FAIBLE | Suite FORTE | Gain      |
|---------------------|-------------|-------------|-----------|
| Line Coverage        | ~85%        | ~92%        | +7%       |
| Branch Coverage      | ~70%        | ~90%        | +20%      |
| **Mutation Score**   | **~30%**    | **~87%**    | **+57%**  |
| Mutants générés      | ~120        | ~120        | =         |
| Mutants tués         | ~36         | ~104        | +68       |
| Mutants survivants   | ~84         | ~16         | -68       |
| Tests sans assertion | 3           | 0           | -3        |
| Tests de bornes      | 0           | 14          | +14       |

### Conclusion académique

> La couverture de code est une condition **nécessaire** mais **insuffisante**
> pour garantir la qualité des tests. Deux suites de tests peuvent avoir
> des couvertures de lignes similaires (~85% vs ~92%) mais des capacités
> de détection de bugs radicalement différentes (30% vs 87%).
>
> Les tests de mutation, via Pitest, permettent de mesurer ce que la
> couverture classique ne peut pas voir : **la précision des assertions**
> et **la couverture des valeurs limites**.

---

## 🔬 Les mutants équivalents (point avancé)

Dans `PriceCalculator`, les deux formules suivantes sont mathématiquement identiques :

```java
// Formule 1 (code original)
double prixHT = prixBase * (1.0 - remise);

// Formule 2 (mutant équivalent possible)
double prixHT = prixBase - prixBase * remise;
```

Ces deux expressions produisent **toujours le même résultat** pour toute
valeur de `prixBase` et `remise`. Pitest générera un mutant pour l'une ou
l'autre, mais **aucun test ne peut le tuer** — c'est un mutant équivalent.

C'est pourquoi un score de 100% est pratiquement impossible à atteindre
dans tout projet réel. **80-87% est considéré comme excellent** dans la
littérature académique sur les tests de mutation.

---

## 📚 Ressources pour aller plus loin

- Documentation Pitest : https://pitest.org
- Plugin JUnit 5 : https://github.com/pitest/pitest-junit5-plugin
- Livre recommandé : *"Effective Software Testing"* — Maurício Aniche
- Article : *"An Analysis and Survey of the Development of Mutation Testing"*
  — Jia & Harman, IEEE Transactions on Software Engineering, 2011
