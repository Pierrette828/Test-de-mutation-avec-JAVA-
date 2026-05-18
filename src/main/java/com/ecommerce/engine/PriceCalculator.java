package com.ecommerce.engine;

import com.ecommerce.model.Cart;
import com.ecommerce.model.Customer;
import com.ecommerce.model.PromoCode;

/**
 * ╔══════════════════════════════════════════════════════════════════════╗
 * ║  CLASSE : PriceCalculator (Calculateur de Prix Final)                ║
 * ║                                                                      ║
 * ║  Orchestre le calcul complet du prix final d'une commande.           ║
 * ║  C'est le point d'entrée principal du moteur de tarification.        ║
 * ║                                                                      ║
 * ║  Pipeline de calcul (dans l'ordre) :                                 ║
 * ║    1. Prix de base    : somme brute du panier                        ║
 * ║    2. Remise totale   : calculée par DiscountEngine                  ║
 * ║    3. Prix après remise = Prix de base × (1 - remiseTotale)          ║
 * ║    4. TVA             : appliquée sur le prix après remise            ║
 * ║    5. Prix final      : prix après remise + TVA                      ║
 * ║                                                                      ║
 * ║  Taux de TVA utilisé : 18% (taux standard en Afrique de l'Ouest)    ║
 * ╚══════════════════════════════════════════════════════════════════════╝
 */
public class PriceCalculator {

    // ── Constantes ─────────────────────────────────────────────────────────
    /**
     * Taux de TVA : 18%.
     *
     * En Afrique de l'Ouest (UEMOA), le taux standard de TVA est 18%.
     * On stocke 0.18 (et non 18) car on l'utilise directement
     * dans des calculs multiplicatifs.
     *
     * Importance pour Pitest :
     * Le calcul "prix * TAUX_TVA" génère des mutants MATH
     * (* → /) qui seraient très visibles dans les résultats.
     */
    public static final double TAUX_TVA = 0.18;  // 18%

    // ── Dépendance vers le moteur de remises ──────────────────────────────
    private final DiscountEngine discountEngine;

    // ── Constructeur ───────────────────────────────────────────────────────
    /**
     * Injection de dépendance : on fournit le DiscountEngine de l'extérieur.
     *
     * Pourquoi l'injection de dépendance ?
     * Cela permet de remplacer le DiscountEngine par un "mock" (faux objet)
     * lors des tests, pour tester PriceCalculator de façon isolée.
     * C'est un principe fondamental du code testable.
     */
    public PriceCalculator(DiscountEngine discountEngine) {
        if (discountEngine == null) {
            throw new IllegalArgumentException("Le DiscountEngine ne peut pas être null.");
        }
        this.discountEngine = discountEngine;
    }

    /**
     * Constructeur par défaut : crée un DiscountEngine interne.
     * Pratique pour les usages simples sans injection.
     */
    public PriceCalculator() {
        this(new DiscountEngine());
    }

    // ── Méthode principale : Calcul du prix final ─────────────────────────
    /**
     * Calcule le prix final TTC (Toutes Taxes Comprises) d'une commande.
     *
     * Formule complète :
     *   prixBase      = panier.getTotal()
     *   remise        = discountEngine.calculerRemiseTotale(panier, code, client)
     *   prixHT        = prixBase * (1 - remise)
     *   montantTVA    = prixHT * TAUX_TVA
     *   prixFinal     = prixHT + montantTVA
     *                 = prixHT * (1 + TAUX_TVA)
     *
     * Exemple concret :
     *   Panier         = 100 000 FCFA
     *   Remise totale  = 20% (code promo 15% + fidélité Silver 5%)
     *   Prix HT        = 100 000 × (1 - 0.20) = 80 000 FCFA
     *   TVA 18%        = 80 000 × 0.18        = 14 400 FCFA
     *   Prix FINAL     = 80 000 + 14 400      = 94 400 FCFA
     *
     * ════════════════════════════════════════════════════════════════
     * ANALYSE PITEST — Mutants sur cette méthode :
     * ════════════════════════════════════════════════════════════════
     *
     * Mutant 1 (Math) : (1 - remise) → (1 + remise)
     *   → La remise AUGMENTERAIT le prix au lieu de le réduire !
     *   → Tué par tout test qui vérifie que le prix avec remise < sans remise
     *
     * Mutant 2 (Math) : prixHT * (1 + TAUX_TVA) → prixHT / (1 + TAUX_TVA)
     *   → Le prix serait DIVISÉ par 1.18 au lieu d'être multiplié !
     *   → Tué par un test qui vérifie la valeur exacte du prix TTC
     *
     * Mutant 3 (Return Values) : return prixFinal → return 0
     *   → La méthode retournerait toujours 0 !
     *   → Tué par assertEquals(valeurAttendue, calculer(...), 0.01)
     *
     * Mutant 4 (Null check) : if (panier == null) supprimé
     *   → NullPointerException si panier est null !
     *   → Tué par un test qui vérifie la gestion de null
     *
     * @param panier  Le panier du client (obligatoire)
     * @param code    Le code promo (null si pas de code)
     * @param client  Le client (null si client anonyme)
     * @return        Le prix final TTC en FCFA, arrondi à 2 décimales
     */
    public double calculerPrixFinal(Cart panier, PromoCode code, Customer client) {

        // ── Validation des entrées ─────────────────────────────────────────
        if (panier == null) {
            throw new IllegalArgumentException(
                "Le panier ne peut pas être null pour calculer un prix."
            );
        }
        if (panier.isEmpty()) {
            throw new IllegalArgumentException(
                "Impossible de calculer un prix pour un panier vide."
            );
        }

        // ── Étape 1 : Prix de base (avant toute réduction) ────────────────
        double prixBase = panier.getTotal();

        // ── Étape 2 : Calcul de la remise totale ──────────────────────────
        // On délègue tout le calcul de remise au DiscountEngine.
        // PriceCalculator ne connaît pas les détails des règles de remise.
        double remiseTotale = discountEngine.calculerRemiseTotale(panier, code, client);

        // ── Étape 3 : Prix hors taxes après remise ────────────────────────
        // Si remise = 0.20 (20%), on garde 80% du prix de base
        // Formule : prixBase × (1 - 0.20) = prixBase × 0.80
        double prixHT = prixBase * (1.0 - remiseTotale);

        // ── Étape 4 : Application de la TVA ───────────────────────────────
        // La TVA est calculée sur le prix APRÈS remise (et non avant).
        // C'est la règle fiscale standard : la TVA s'applique sur la valeur
        // réellement payée, pas sur le prix catalogue.
        double prixFinal = prixHT * (1.0 + TAUX_TVA);

        // ── Étape 5 : Arrondi à 2 décimales ───────────────────────────────
        // On arrondit pour éviter des résultats comme 94400.000000001 FCFA
        // due aux imprécisions des flottants Java (IEEE 754).
        return Math.round(prixFinal * 100.0) / 100.0;
    }

    // ── Méthode utilitaire : Prix sans TVA ────────────────────────────────
    /**
     * Calcule le prix HT (hors taxes) après remise.
     * Utile pour les affichages intermédiaires ou les tests ciblés.
     *
     * @return Prix HT après remise, sans TVA
     */
    public double calculerPrixHT(Cart panier, PromoCode code, Customer client) {
        if (panier == null || panier.isEmpty()) {
            throw new IllegalArgumentException("Panier invalide.");
        }
        double prixBase = panier.getTotal();
        double remise = discountEngine.calculerRemiseTotale(panier, code, client);
        return Math.round(prixBase * (1.0 - remise) * 100.0) / 100.0;
    }

    // ── Méthode utilitaire : Montant de la TVA seule ──────────────────────
    /**
     * Calcule le montant de TVA appliqué sur une commande.
     * Différence entre le prix TTC et le prix HT.
     */
    public double calculerMontantTVA(Cart panier, PromoCode code, Customer client) {
        double prixHT = calculerPrixHT(panier, code, client);
        return Math.round(prixHT * TAUX_TVA * 100.0) / 100.0;
    }

    // ── Méthode utilitaire : Montant économisé ────────────────────────────
    /**
     * Calcule combien le client économise grâce aux remises.
     * = Prix de base - Prix HT après remise
     *
     * Exemple :
     *   Panier original  : 100 000 FCFA
     *   Prix HT après 20%: 80 000 FCFA
     *   Économie         : 20 000 FCFA
     *
     * ════════════════════════════════════════════════════
     * ANALYSE PITEST :
     * ════════════════════════════════════════════════════
     * Mutant : prixBase - prixHT → prixBase + prixHT
     *   → L'économie serait 180 000 FCFA au lieu de 20 000 !
     *   → Tué par assertEquals(20000.0, calculerEconomie(...), 0.01)
     */
    public double calculerEconomie(Cart panier, PromoCode code, Customer client) {
        if (panier == null || panier.isEmpty()) return 0.0;
        double prixBase = panier.getTotal();
        double prixHT = calculerPrixHT(panier, code, client);
        return Math.round((prixBase - prixHT) * 100.0) / 100.0;
    }

    // ── Getter ─────────────────────────────────────────────────────────────
    public DiscountEngine getDiscountEngine() {
        return discountEngine;
    }
}
