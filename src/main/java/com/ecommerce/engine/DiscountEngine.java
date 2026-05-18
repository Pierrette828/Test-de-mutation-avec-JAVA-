package com.ecommerce.engine;

import com.ecommerce.model.Cart;
import com.ecommerce.model.Customer;
import com.ecommerce.model.PromoCode;

/**
 * ╔══════════════════════════════════════════════════════════════════════╗
 * ║  CLASSE : DiscountEngine (Moteur de Réductions)                      ║
 * ║                                                                      ║
 * ║  C'est le cerveau du système de promotions.                          ║
 * ║  Elle calcule le taux de remise total applicable à une commande      ║
 * ║  en combinant toutes les sources de réduction possibles.             ║
 * ║                                                                      ║
 * ║  Sources de réduction gérées :                                       ║
 * ║    1. Remise quantité  (volume d'articles)                           ║
 * ║    2. Code promotionnel (saisi par le client)                        ║
 * ║    3. Fidélité client  (niveau Bronze/Silver/Gold)                   ║
 * ║                                                                      ║
 * ║  Règle absolue : La remise totale NE PEUT PAS dépasser 30%           ║
 * ║  (plafond de remise pour protéger la marge commerciale)              ║
 * ║                                                                      ║
 * ║  RICHESSE POUR PITEST :                                              ║
 * ║  Cette classe est LA plus riche en mutants du projet.                ║
 * ║  Elle contient ~15 conditions qui génèrent ~40 mutants.              ║
 * ╚══════════════════════════════════════════════════════════════════════╝
 */
public class DiscountEngine {

    // ── Constantes métier ──────────────────────────────────────────────────
    /**
     * Plafond de remise totale : 30% maximum.
     *
     * Pourquoi 30% ?
     * En dessous de 70% du prix d'origine, on perd de l'argent sur la
     * majorité des produits (marges typiques en e-commerce : 20-40%).
     *
     * Importance pour Pitest :
     * La comparaison "remise > PLAFOND_REMISE" génère un mutant
     * CONDITIONALS_BOUNDARY qui change > en >=. Si tu n'as pas de test
     * qui vérifie EXACTEMENT le cas à 30% de remise, ce mutant survit !
     */
    public static final double PLAFOND_REMISE = 0.30;  // 30%

    /**
     * Seuil de remise quantité "petite" : 5 articles → 5%.
     * La comparaison >= 5 génère un mutant si tu ne testes pas exactement 5.
     */
    public static final int SEUIL_QUANTITE_PETITE = 5;

    /**
     * Seuil de remise quantité "grande" : 10 articles → 10%.
     * La comparaison >= 10 génère un mutant si tu ne testes pas exactement 10.
     */
    public static final int SEUIL_QUANTITE_GRANDE = 10;

    public static final double TAUX_REMISE_PETITE_QTE = 0.05;  // 5%
    public static final double TAUX_REMISE_GRANDE_QTE = 0.10;  // 10%

    // ── Méthode principale ─────────────────────────────────────────────────
    /**
     * Calcule le taux de remise total pour une commande.
     *
     * Algorithme en 4 étapes :
     *   Étape 1 : Calculer la remise quantité selon le nombre d'articles
     *   Étape 2 : Ajouter la remise du code promo (si valide)
     *   Étape 3 : Ajouter la remise fidélité du client
     *   Étape 4 : Appliquer le plafond de 30% si nécessaire
     *
     * @param panier   Le panier du client (pour le total et le nombre d'articles)
     * @param code     Le code promo saisi (peut être null si pas de code)
     * @param client   Le client qui passe la commande
     * @return         Le taux de remise final entre 0.0 et 0.30 (0% à 30%)
     */
    public double calculerRemiseTotale(Cart panier, PromoCode code, Customer client) {

        // Sécurité : si le panier est null ou vide, pas de remise
        if (panier == null || panier.isEmpty()) {
            return 0.0;
        }

        double remiseTotale = 0.0;

        // ── Étape 1 : Remise quantité ──────────────────────────────────────
        /*
         * On regarde COMBIEN d'articles sont dans le panier.
         * Plus il y en a, plus la remise est grande.
         *
         * On vérifie d'abord le seuil le plus élevé (>= 10) pour éviter
         * qu'un panier de 12 articles reçoive à la fois 5% et 10%.
         * L'ordre des if/else if garantit qu'un seul taux est appliqué.
         *
         * ═══════════════════════════════════════════════════
         * MUTANTS GÉNÉRÉS ICI (les plus importants) :
         * ═══════════════════════════════════════════════════
         * Mutant A : >= 10 devient > 10
         *   → Un panier de EXACTEMENT 10 articles n'aurait que 5% au lieu de 10%
         *   → Test tueur : panier de 10 articles → vérifier remise = 10%
         *
         * Mutant B : >= 5 devient > 5
         *   → Un panier de EXACTEMENT 5 articles n'aurait aucune remise quantité
         *   → Test tueur : panier de 5 articles → vérifier remise = 5%
         *
         * Mutant C : else if devient if (perd le else)
         *   → Un panier de 10 articles recevrait 5% + 10% = 15% !
         *   → Test tueur : vérifier que 10 articles → exactement 10%, pas 15%
         */
        int nbArticles = panier.getNombreArticles();

        if (nbArticles >= SEUIL_QUANTITE_GRANDE) {
            remiseTotale += TAUX_REMISE_GRANDE_QTE;   // 10%
        } else if (nbArticles >= SEUIL_QUANTITE_PETITE) {
            remiseTotale += TAUX_REMISE_PETITE_QTE;   // 5%
        }
        // Moins de 5 articles → pas de remise quantité

        // ── Étape 2 : Remise code promo ───────────────────────────────────
        /*
         * On applique le code promo seulement si :
         *   1. Un code a été fourni (code != null)
         *   2. Le code est valide pour ce montant de panier
         *   3. Si le code exclut les soldes, le panier ne doit pas en contenir
         *
         * ═══════════════════════════════════════════════════
         * MUTANTS GÉNÉRÉS ICI :
         * ═══════════════════════════════════════════════════
         * Mutant D : code != null → code == null
         *   → Le code ne serait JAMAIS appliqué !
         *   → Test tueur : vérifier que la remise augmente avec un code valide
         *
         * Mutant E : !code.isExclusSoldes() → code.isExclusSoldes()
         *   → Un code "exclut soldes" s'appliquerait aux soldes et vice-versa !
         *   → Test tueur : code exclus-soldes + panier avec solde → pas de remise
         *
         * Mutant F : l'appel remiseTotale += supprimé (Void method call)
         *   → La remise du code ne serait jamais ajoutée !
         *   → Test tueur : vérifier la valeur exacte de la remise avec code
         */
        if (code != null && code.isValide(panier.getTotal())) {
            // Vérification supplémentaire : code excluant les articles soldés
            boolean paniertContientSoldes = panier.contientDesArticlesSoldes();
            boolean codeAccepteSoldes = !code.isExclusSoldes();

            if (codeAccepteSoldes || !paniertContientSoldes) {
                remiseTotale += code.getTauxReduction();
                code.consommerUsage(); // Décrémenter le compteur d'usages
            }
        }

        // ── Étape 3 : Remise fidélité ──────────────────────────────────────
        /*
         * On ajoute la remise fidélité du client.
         * Cette remise est TOUJOURS appliquée (si le client a un niveau > STANDARD).
         *
         * ═══════════════════════════════════════════════════
         * MUTANT GÉNÉRÉ ICI :
         * ═══════════════════════════════════════════════════
         * Mutant G : remiseTotale += ... → remiseTotale -= ...
         *   → La fidélité AUGMENTERAIT le prix au lieu de le réduire !
         *   → Test tueur : client GOLD → vérifier remise > remise sans fidélité
         */
        if (client != null) {
            remiseTotale += client.getTauxFidelite();
        }

        // ── Étape 4 : Application du plafond ──────────────────────────────
        /*
         * La remise cumulée ne peut JAMAIS dépasser 30%.
         *
         * Exemple :
         *   Remise quantité : 10% (10 articles)
         *   + Code promo    : 25%
         *   + Fidélité GOLD : 10%
         *   = Total brut    : 45% → PLAFONNÉ à 30%
         *
         * ═══════════════════════════════════════════════════
         * MUTANTS GÉNÉRÉS ICI (les plus subtils) :
         * ═══════════════════════════════════════════════════
         * Mutant H : remiseTotale > PLAFOND_REMISE devient remiseTotale >= PLAFOND_REMISE
         *   → Une remise EXACTEMENT à 30% serait ramenée à 30% inutilement
         *   → Test tueur : remise = 30% exactement → retourner 30% (pas de changement)
         *
         * Mutant I : return PLAFOND_REMISE → return 0.0
         *   → Quand le plafond est atteint, la remise serait nulle !
         *   → Test tueur : forcer une remise > 30% → vérifier qu'on reçoit 30%
         *
         * Ce cas illustre parfaitement pourquoi les VALEURS LIMITES sont cruciales.
         */
        if (remiseTotale > PLAFOND_REMISE) {
            return PLAFOND_REMISE;  // Plafonné à 30%
        }

        return remiseTotale;
    }

    // ── Méthode utilitaire : Remise quantité seule ────────────────────────
    /**
     * Calcule uniquement la remise quantité (sans code ni fidélité).
     * Méthode utilitaire exposée pour faciliter les tests unitaires.
     *
     * Cette méthode permet de tester la logique de remise quantité
     * de façon ISOLÉE, sans interférence des autres facteurs.
     */
    public double calculerRemiseQuantite(int nombreArticles) {
        if (nombreArticles >= SEUIL_QUANTITE_GRANDE) {
            return TAUX_REMISE_GRANDE_QTE;   // 10%
        } else if (nombreArticles >= SEUIL_QUANTITE_PETITE) {
            return TAUX_REMISE_PETITE_QTE;   // 5%
        }
        return 0.0;
    }

    // ── Méthode utilitaire : Vérification plafond ─────────────────────────
    /**
     * Applique le plafond de 30% à un taux donné.
     * Exposée pour les tests unitaires ciblés sur la règle du plafond.
     */
    public double appliquerPlafond(double taux) {
        if (taux > PLAFOND_REMISE) {
            return PLAFOND_REMISE;
        }
        return taux;
    }
}
