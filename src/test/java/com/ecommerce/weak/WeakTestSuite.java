package com.ecommerce.weak;

import com.ecommerce.engine.CartValidator;
import com.ecommerce.engine.DiscountEngine;
import com.ecommerce.engine.PriceCalculator;
import com.ecommerce.model.*;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.*;

/**
 * ╔══════════════════════════════════════════════════════════════════════╗
 * ║  SUITE DE TESTS FAIBLES — WeakTestSuite                              ║
 * ║                                                                      ║
 * ║  ⚠️  ATTENTION : Ces tests sont VOLONTAIREMENT mal écrits !           ║
 * ║                                                                      ║
 * ║  Objectif pédagogique :                                              ║
 * ║  Montrer qu'une suite de tests peut avoir une très bonne             ║
 * ║  COUVERTURE DE CODE (toutes les lignes sont exécutées)              ║
 * ║  mais un très mauvais SCORE DE MUTATION (les mutants survivent).    ║
 * ║                                                                      ║
 * ║  Résultats attendus avec Pitest :                                    ║
 * ║    Line Coverage   : ~85%  (les lignes sont exécutées)               ║
 * ║    Mutation Score  : ~30%  (seulement 30% des mutants sont tués)     ║
 * ║                                                                      ║
 * ║  Pourquoi ces tests sont mauvais ?                                   ║
 * ║    1. Assertions trop vagues (assertTrue(x > 0) au lieu de          ║
 * ║       assertEquals(valeur_exacte, x, delta))                         ║
 * ║    2. Aucun test de valeurs limites (on ne teste pas exactement      ║
 * ║       les bornes comme 5, 10, 1000, 50000)                           ║
 * ║    3. Certains tests n'ont AUCUNE assertion (inutiles !)              ║
 * ║    4. Assertions sur des propriétés triviales (assertNotNull)        ║
 * ╚══════════════════════════════════════════════════════════════════════╝
 */
@DisplayName("Suite FAIBLE (score ~30%) — Tests trop vagues")
class WeakTestSuite {

    // ── Objets partagés entre les tests ───────────────────────────────────
    private PriceCalculator calculator;
    private DiscountEngine discountEngine;
    private CartValidator validator;
    private Customer clientStandard;
    private Customer clientGold;
    private Product telephone;
    private Product laptop;

    /**
     * @BeforeEach = exécuté AVANT chaque test.
     * Initialise les objets dans un état propre pour chaque test.
     */
    @BeforeEach
    void setUp() {
        discountEngine = new DiscountEngine();
        calculator     = new PriceCalculator(discountEngine);
        validator      = new CartValidator();

        // Clients de test
        clientStandard = new Customer("Alice Dupont", "alice@email.com",
                Customer.LoyaltyLevel.STANDARD, "TG");
        clientGold = new Customer("Bob Martin", "bob@email.com",
                Customer.LoyaltyLevel.GOLD, "SN");

        // Produits de test
        telephone = new Product("Samsung A54", 185000.0, 100);
        laptop    = new Product("Laptop HP", 450000.0, 20);
    }

    // ════════════════════════════════════════════════════════════════════════
    // SECTION 1 : Tests du PriceCalculator — TROP VAGUES
    // ════════════════════════════════════════════════════════════════════════

    @Test
    @DisplayName("[FAIBLE] Le prix final doit être positif")
    void testPrixFinalPositif() {
        Cart panier = new Cart();
        panier.ajouterProduit(telephone, 1);

        double prixFinal = calculator.calculerPrixFinal(panier, null, clientStandard);

        // ❌ PROBLÈME : Cette assertion est TROP VAGUE.
        // Elle dit juste "le prix est > 0", ce qui est trivial.
        // Même si Pitest mute (1 + TVA) en (1 - TVA), le prix serait
        // encore positif (185000 × 0.82 = 151700 > 0) → MUTANT SURVIT !
        assertTrue(prixFinal > 0,
            "Le prix doit être positif");
    }

    @Test
    @DisplayName("[FAIBLE] Le prix ne doit pas être null")
    void testPrixNonNull() {
        Cart panier = new Cart();
        panier.ajouterProduit(laptop, 1);

        double prixFinal = calculator.calculerPrixFinal(panier, null, clientStandard);

        // ❌ PROBLÈME : Un double primitif en Java NE PEUT PAS être null.
        // Cette assertion est complètement inutile !
        // Elle exécute le code (→ couverture) mais ne vérifie rien d'utile.
        assertNotNull(prixFinal, "Le prix ne doit pas être null");
    }

    @Test
    @DisplayName("[FAIBLE] Avec code promo, le prix est inférieur au prix de base")
    void testPrixAvecCodePromoInferieur() {
        Cart panier = new Cart();
        panier.ajouterProduit(telephone, 1);

        PromoCode code = new PromoCode("PROMO10", 0.10,
                LocalDate.now().plusDays(30));

        double prixSansCode = calculator.calculerPrixFinal(panier, null, clientStandard);
        double prixAvecCode = calculator.calculerPrixFinal(panier, code, clientStandard);

        // ❌ PROBLÈME : Cette assertion vérifie juste "avec promo < sans promo".
        // C'est mieux qu'avant, mais elle ne vérifie pas les VALEURS EXACTES.
        //
        // Mutants qui survivent :
        //   - Changer 0.10 en 0.05 dans le calcul → prix toujours inférieur ✓
        //   - Changer (1 - remise) en (0.99 - remise) → prix toujours inférieur ✓
        //   - Supprimer la TVA → prix inférieur ✓ (faux !)
        assertTrue(prixAvecCode < prixSansCode,
            "Le prix avec code promo doit être inférieur au prix normal");
    }

    @Test
    @DisplayName("[FAIBLE] Client GOLD paie moins que client STANDARD")
    void testClientGoldMoinsQuerStandard() {
        Cart panier = new Cart();
        panier.ajouterProduit(telephone, 2);

        double prixStandard = calculator.calculerPrixFinal(panier, null, clientStandard);
        double prixGold     = calculator.calculerPrixFinal(panier, null, clientGold);

        // ❌ PROBLÈME : Vérifie juste l'ordre, pas les valeurs exactes.
        // Si la remise Gold était de 1% au lieu de 10%, ce test passerait quand même !
        assertTrue(prixGold < prixStandard,
            "Un client Gold doit payer moins qu'un client Standard");
    }

    // ════════════════════════════════════════════════════════════════════════
    // SECTION 2 : Tests du DiscountEngine — TROP VAGUES
    // ════════════════════════════════════════════════════════════════════════

    @Test
    @DisplayName("[FAIBLE] La remise quantité est positive pour 10 articles")
    void testRemiseQuantitePositive() {
        // ❌ PROBLÈME : Vérifie juste "remise > 0", pas la valeur exacte.
        // Mutants qui survivent :
        //   - Retourner 0.05 au lieu de 0.10 → remise > 0 quand même ✓
        //   - Retourner 0.01 → encore positif ✓
        double remise = discountEngine.calculerRemiseQuantite(10);
        assertTrue(remise > 0, "La remise pour 10 articles doit être positive");
    }

    @Test
    @DisplayName("[FAIBLE] Pas de remise pour 1 article")
    void testPasDeRemisePourUnArticle() {
        double remise = discountEngine.calculerRemiseQuantite(1);
        // ✅ Ce test est correct car il vérifie la valeur exacte 0.0
        // MAIS il ne teste pas les cas limites 4 et 5 articles !
        assertEquals(0.0, remise, 0.001,
            "Pas de remise quantité pour 1 seul article");
    }

    @Test
    @DisplayName("[FAIBLE] Code promo valide est accepté")
    void testCodePromoValide() {
        PromoCode code = new PromoCode("TEST20", 0.20,
                LocalDate.now().plusDays(7));

        Cart panier = new Cart();
        panier.ajouterProduit(telephone, 1);

        // ❌ PROBLÈME : On vérifie que isValide retourne true, MAIS
        // on ne vérifie pas que la remise est réellement APPLIQUÉE au prix.
        // Mutant qui survit : isValide retourne true mais getTauxReduction
        //   n'est jamais ajouté à remiseTotale → pas détecté ici !
        assertTrue(code.isValide(panier.getTotal()),
            "Un code non expiré et avec stock doit être valide");
    }

    @Test
    @DisplayName("[FAIBLE] Code promo expiré hier — test sans assertion !")
    void testCodePromoExpireSansAssertion() {
        // ❌ PROBLÈME MAJEUR : Ce test n'a AUCUNE assertion !
        // Il exécute le code → couverture de ligne à 100%
        // Mais il ne vérifie RIEN → aucun mutant ne peut être tué !
        PromoCode codeExpire = new PromoCode("VIEUX", 0.15,
                LocalDate.now().minusDays(1));

        Cart panier = new Cart();
        panier.ajouterProduit(telephone, 1);

        // Le test s'arrête ici sans vérifier le résultat... ❌
        double remise = discountEngine.calculerRemiseTotale(panier, codeExpire, clientStandard);

        // On "utilise" la variable pour éviter un warning du compilateur,
        // mais ce n'est pas une vraie assertion !
        assertNotNull(remise); // ← inutile pour un double primitif !
    }

    // ════════════════════════════════════════════════════════════════════════
    // SECTION 3 : Tests du CartValidator — TROP VAGUES
    // ════════════════════════════════════════════════════════════════════════

    @Test
    @DisplayName("[FAIBLE] Un panier normal est valide")
    void testPanierNormalValide() {
        Cart panier = new Cart();
        panier.ajouterProduit(telephone, 2);

        // ✅ Cette assertion est correcte (vérifie true/false)
        // MAIS elle ne teste PAS les cas invalides → beaucoup de mutants survivent.
        assertTrue(validator.validerPanier(panier, clientStandard),
            "Un panier normal doit être valide");
    }

    @Test
    @DisplayName("[FAIBLE] La validation ne plante pas")
    void testValidationNePasPlanter() {
        Cart panier = new Cart();
        panier.ajouterProduit(laptop, 1);

        // ❌ PROBLÈME : On vérifie juste que ça ne plante pas (pas d'exception).
        // C'est le test le plus inutile possible.
        // TOUS les mutants survivent car aucune valeur n'est vérifiée.
        assertDoesNotThrow(() -> validator.validerPanier(panier, clientStandard));
    }

    @Test
    @DisplayName("[FAIBLE] Le montant du panier est dans une plage raisonnable")
    void testMontantPanierRaisonnable() {
        Cart panier = new Cart();
        panier.ajouterProduit(telephone, 3);

        double total = panier.getTotal();

        // ❌ PROBLÈME : Intervalle beaucoup trop large → trop peu de mutants tués.
        // Si la méthode retournait total × 2, le test passerait encore !
        assertTrue(total > 100 && total < 10_000_000,
            "Le total doit être dans une plage raisonnable");
    }

    @Test
    @DisplayName("[FAIBLE] Pays autorisé — Togo")
    void testTogoAutorise() {
        // ✅ Ce test est acceptable, mais il ne teste PAS
        // qu'un pays NON autorisé est refusé → mutant survit.
        assertTrue(clientStandard.isPaysAutorise(),
            "Le Togo (TG) doit être un pays autorisé");
    }
}
