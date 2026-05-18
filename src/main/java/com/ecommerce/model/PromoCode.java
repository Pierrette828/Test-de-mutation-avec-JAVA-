package com.ecommerce.model;

import java.time.LocalDate;

/**
 * ╔══════════════════════════════════════════════════════════════════════╗
 * ║  CLASSE : PromoCode (Code Promotionnel)                              ║
 * ║                                                                      ║
 * ║  Représente un code promo que le client peut saisir lors             ║
 * ║  de son achat pour obtenir une réduction supplémentaire.             ║
 * ║                                                                      ║
 * ║  Exemples de codes promo :                                           ║
 * ║    "BIENVENUE10" → 10% de remise, sans montant minimum               ║
 * ║    "ETE25"       → 25% de remise, expire le 31 août                  ║
 * ║    "VIP50K"      → 15% de remise, panier minimum 50 000 FCFA         ║
 * ║                                                                      ║
 * ║  RICHESSE POUR PITEST :                                              ║
 * ║  La méthode isValide() est une mine d'or pour les tests de           ║
 * ║  mutation — elle combine 4 conditions différentes !                  ║
 * ╚══════════════════════════════════════════════════════════════════════╝
 */
public class PromoCode {

    // ── Attributs ──────────────────────────────────────────────────────────
    private final String code;              // Identifiant textuel (ex: "PROMO10")
    private final double tauxReduction;     // Taux entre 0.01 et 0.50 (1% à 50%)
    private final LocalDate dateExpiration; // Date après laquelle le code ne marche plus
    private final double montantMinimum;    // Panier minimum requis (0 = pas de minimum)
    private final boolean exclusSoldes;     // true = ne s'applique pas aux produits soldés
    private int usagesRestants;             // Nombre d'utilisations encore possibles

    // ── Constructeur simple (pour les démos) ──────────────────────────────
    /**
     * Crée un code promo basique : sans montant minimum, usage illimité,
     * applicable aux soldes.
     *
     * Exemple :
     *   PromoCode c = new PromoCode("PROMO10", 0.10, LocalDate.of(2025,12,31));
     *   → Code "PROMO10", 10% de remise, expire fin 2025
     */
    public PromoCode(String code, double tauxReduction, LocalDate dateExpiration) {
        this(code, tauxReduction, dateExpiration, 0.0, false, Integer.MAX_VALUE);
    }

    // ── Constructeur complet ───────────────────────────────────────────────
    /**
     * Crée un code promo avec toutes les options.
     *
     * @param code            Le code à saisir (ex: "ETE25")
     * @param tauxReduction   Taux de remise entre 0.01 (1%) et 0.50 (50%)
     * @param dateExpiration  Date limite d'utilisation
     * @param montantMinimum  Montant minimum du panier (0 = pas de minimum)
     * @param exclusSoldes    Si true, ne s'applique pas aux articles en solde
     * @param usagesRestants  Nombre max d'utilisations (-1 = illimité)
     */
    public PromoCode(String code, double tauxReduction, LocalDate dateExpiration,
                     double montantMinimum, boolean exclusSoldes, int usagesRestants) {

        // Validation du code
        if (code == null || code.trim().isEmpty()) {
            throw new IllegalArgumentException("Le code promo ne peut pas être vide.");
        }

        // Validation du taux : doit être entre 1% et 50%
        // Un taux à 0% n'est pas une promo. Un taux > 50% serait une perte sèche.
        if (tauxReduction <= 0 || tauxReduction > 0.50) {
            throw new IllegalArgumentException(
                "Le taux de réduction doit être entre 0.01 et 0.50. Reçu : " + tauxReduction
            );
        }

        // Validation de la date : la date d'expiration doit être fournie
        if (dateExpiration == null) {
            throw new IllegalArgumentException("La date d'expiration est obligatoire.");
        }

        // Validation du montant minimum
        if (montantMinimum < 0) {
            throw new IllegalArgumentException(
                "Le montant minimum ne peut pas être négatif. Reçu : " + montantMinimum
            );
        }

        this.code = code.toUpperCase().trim();
        this.tauxReduction = tauxReduction;
        this.dateExpiration = dateExpiration;
        this.montantMinimum = montantMinimum;
        this.exclusSoldes = exclusSoldes;
        this.usagesRestants = usagesRestants;
    }

    // ── Méthode clé : Validation du code promo ────────────────────────────
    /**
     * Vérifie si ce code promo est utilisable pour un panier donné.
     *
     * Un code est VALIDE si ET SEULEMENT SI toutes ces conditions
     * sont vraies simultanément :
     *   1. Il n'est pas expiré (date d'aujourd'hui <= date d'expiration)
     *   2. Il reste des usages disponibles (usagesRestants > 0)
     *   3. Le montant du panier atteint le minimum requis
     *
     * ════════════════════════════════════════════════════════════════
     * ANALYSE PITEST — Cette méthode génère ~8 mutants différents !
     * ════════════════════════════════════════════════════════════════
     *
     * Mutant 1 (Conditional Boundary) :
     *   !LocalDate.now().isAfter(dateExpiration)
     *   → LocalDate.now().isAfter(dateExpiration) [négation supprimée]
     *   → Le code serait valide UNIQUEMENT après expiration !
     *   → Tué par un test qui vérifie qu'un code aujourd'hui expiré est rejeté
     *
     * Mutant 2 (Conditional Boundary) :
     *   usagesRestants > 0
     *   → usagesRestants >= 0
     *   → Un code avec 0 usage restant serait accepté !
     *   → Tué par un test avec usagesRestants = 0
     *
     * Mutant 3 (Negate Conditionals) :
     *   montantPanier >= montantMinimum
     *   → montantPanier <= montantMinimum
     *   → Le code serait refusé pour les gros paniers !
     *   → Tué par un test avec panier exactement égal au minimum
     *
     * Mutant 4 (Return Values) :
     *   return true → return false
     *   → La méthode refuserait tous les codes valides !
     *   → Tué par n'importe quel test vérifiant qu'un code valide est accepté
     *
     * @param montantPanier Le total du panier AVANT application du code
     * @return true si le code peut être appliqué, false sinon
     */
    public boolean isValide(double montantPanier) {
        // Condition 1 : Le code n'est pas encore expiré
        // isAfter retourne true si "aujourd'hui est APRÈS la date d'expiration"
        // On veut le cas contraire : aujourd'hui est AVANT ou ÉGAL à l'expiration
        boolean pasExpire = !LocalDate.now().isAfter(dateExpiration);

        // Condition 2 : Il reste au moins un usage possible
        boolean aDesUsages = usagesRestants > 0;

        // Condition 3 : Le panier atteint le montant minimum requis
        // Si montantMinimum est 0, cette condition est toujours vraie
        boolean montantSuffisant = montantPanier >= montantMinimum;

        // Le code est valide seulement si LES TROIS conditions sont réunies
        return pasExpire && aDesUsages && montantSuffisant;
    }

    // ── Méthode : Consommer un usage ──────────────────────────────────────
    /**
     * Décrémente le compteur d'usages après application du code.
     * Appelée par DiscountEngine après avoir appliqué la réduction.
     *
     * ════════════════════════════════════════════════════
     * ANALYSE PITEST :
     * ════════════════════════════════════════════════════
     * Mutant : usagesRestants-- → usagesRestants++
     *   → Le nombre d'usages AUGMENTERAIT à chaque utilisation !
     *   → Tué si tu vérifies la valeur exacte après l'appel
     */
    public void consommerUsage() {
        if (usagesRestants > 0) {
            usagesRestants--;
        }
    }

    // ── Getters ────────────────────────────────────────────────────────────
    public String getCode()                { return code; }
    public double getTauxReduction()       { return tauxReduction; }
    public LocalDate getDateExpiration()   { return dateExpiration; }
    public double getMontantMinimum()      { return montantMinimum; }
    public boolean isExclusSoldes()        { return exclusSoldes; }
    public int getUsagesRestants()         { return usagesRestants; }

    @Override
    public String toString() {
        return String.format("PromoCode{code='%s', taux=%.0f%%, expire=%s, usages=%d}",
                code, tauxReduction * 100, dateExpiration, usagesRestants);
    }
}
