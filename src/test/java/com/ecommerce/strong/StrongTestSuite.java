package com.ecommerce.strong;

import com.ecommerce.engine.CartValidator;
import com.ecommerce.engine.DiscountEngine;
import com.ecommerce.engine.PriceCalculator;
import com.ecommerce.model.*;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.*;

/**
 * ╔══════════════════════════════════════════════════════════════════════╗
 * ║  SUITE DE TESTS FORTS — StrongTestSuite                              ║
 * ║                                                                      ║
 * ║  ✅  Ces tests sont correctement écrits pour tuer les mutants.        ║
 * ║                                                                      ║
 * ║  Résultats attendus avec Pitest :                                    ║
 * ║    Line Coverage   : ~92%                                            ║
 * ║    Mutation Score  : ~87%                                            ║
 * ║                                                                      ║
 * ║  Principes appliqués :                                               ║
 * ║    1. assertEquals avec valeur EXACTE et delta précis                ║
 * ║    2. Tests des BORNES EXACTES (5, 10, 1000, 50000...)               ║
 * ║    3. Tests des cas juste AVANT et APRÈS les bornes (4, 9, 11...)    ║
 * ║    4. Chaque méthode testée en mode positif ET négatif               ║
 * ║    5. Tests du comportement de SUPPRESSION de code (void calls)      ║
 * ║    6. Vérification de l'EFFET des opérations, pas juste du retour    ║
 * ╚══════════════════════════════════════════════════════════════════════╝
 */
@DisplayName("Suite FORTE (score ~87%) — Tests précis et complets")
class StrongTestSuite {

    private PriceCalculator calculator;
    private DiscountEngine discountEngine;
    private CartValidator validator;
    private Customer clientStandard;
    private Customer clientBronze;
    private Customer clientSilver;
    private Customer clientGold;
    private Product telephone;
    private Product laptop;
    private Product casque;

    @BeforeEach
    void setUp() {
        discountEngine = new DiscountEngine();
        calculator     = new PriceCalculator(discountEngine);
        validator      = new CartValidator();

        clientStandard = new Customer("Alice", "alice@mail.com",
                Customer.LoyaltyLevel.STANDARD, "TG");
        clientBronze   = new Customer("Bob",   "bob@mail.com",
                Customer.LoyaltyLevel.BRONZE,   "SN");
        clientSilver   = new Customer("Carol", "carol@mail.com",
                Customer.LoyaltyLevel.SILVER,   "CI");
        clientGold     = new Customer("David", "david@mail.com",
                Customer.LoyaltyLevel.GOLD,     "GH");

        telephone = new Product("Samsung A54", 10000.0, 100);
        laptop    = new Product("Laptop HP",   50000.0, 20);
        casque    = new Product("Casque Sony",  5000.0, 200);
    }

    // ════════════════════════════════════════════════════════════════════════
    //  BLOC 1 : DiscountEngine — Remise Quantité
    //  Objectif : Tuer les mutants CONDITIONALS_BOUNDARY sur les seuils 5 et 10
    // ════════════════════════════════════════════════════════════════════════
    @Nested
    @DisplayName("Remise Quantité — Tests des bornes exactes")
    class RemiseQuantiteTests {

        @Test
        @DisplayName("4 articles → 0% (juste SOUS le seuil de 5)")
        void test4ArticlesPasDeRemise() {
            // Cas limite inférieur : 4 est juste en-dessous du seuil de 5
            // Tue le mutant : >= 5 → > 5 (car avec > 5, 5 ne serait pas remisé,
            // mais ici on teste 4 qui ne doit PAS avoir de remise dans les deux cas)
            assertEquals(0.0,
                discountEngine.calculerRemiseQuantite(4), 0.001,
                "4 articles : aucune remise quantité attendue");
        }

        @Test
        @DisplayName("5 articles → 5% EXACTEMENT (borne inférieure)")
        void test5ArticlesRemise5Pourcent() {
            // ★ TEST CLÉ qui tue le mutant >= 5 → > 5 ★
            // Avec le mutant (> 5), un panier de 5 articles n'aurait pas de remise.
            // Ce test vérifie que 5 articles DONNENT BIEN 5%.
            assertEquals(0.05,
                discountEngine.calculerRemiseQuantite(5), 0.001,
                "5 articles EXACTEMENT → remise de 5% attendue");
        }

        @Test
        @DisplayName("6 articles → 5% (entre les deux seuils)")
        void test6ArticlesRemise5Pourcent() {
            assertEquals(0.05,
                discountEngine.calculerRemiseQuantite(6), 0.001,
                "6 articles → remise de 5%");
        }

        @Test
        @DisplayName("9 articles → 5% (juste SOUS le seuil de 10)")
        void test9ArticlesRemise5Pourcent() {
            // Cas limite : 9 est juste en-dessous du seuil de 10
            assertEquals(0.05,
                discountEngine.calculerRemiseQuantite(9), 0.001,
                "9 articles : remise de 5%, pas encore 10%");
        }

        @Test
        @DisplayName("10 articles → 10% EXACTEMENT (borne supérieure)")
        void test10ArticlesRemise10Pourcent() {
            // ★ TEST CLÉ qui tue le mutant >= 10 → > 10 ★
            // Avec le mutant (> 10), un panier de 10 articles n'aurait que 5%.
            // Ce test vérifie que 10 articles DONNENT BIEN 10%.
            assertEquals(0.10,
                discountEngine.calculerRemiseQuantite(10), 0.001,
                "10 articles EXACTEMENT → remise de 10% attendue");
        }

        @Test
        @DisplayName("15 articles → 10% (au-delà du seuil supérieur)")
        void test15ArticlesRemise10Pourcent() {
            assertEquals(0.10,
                discountEngine.calculerRemiseQuantite(15), 0.001,
                "15 articles → remise de 10%");
        }

        @Test
        @DisplayName("0 articles → 0% (cas limite zéro)")
        void test0ArticlesPasDeRemise() {
            assertEquals(0.0,
                discountEngine.calculerRemiseQuantite(0), 0.001,
                "0 articles → aucune remise");
        }
    }

    // ════════════════════════════════════════════════════════════════════════
    //  BLOC 2 : DiscountEngine — Plafond de remise à 30%
    //  Objectif : Tuer les mutants sur la condition > PLAFOND
    // ════════════════════════════════════════════════════════════════════════
    @Nested
    @DisplayName("Plafond de remise — 30% maximum")
    class PlafondRemiseTests {

        @Test
        @DisplayName("Remise 29% → reste à 29% (juste SOUS le plafond)")
        void testRemise29PasPlafonnee() {
            // 29% est sous le plafond → doit être retourné tel quel
            assertEquals(0.29,
                discountEngine.appliquerPlafond(0.29), 0.001,
                "Une remise de 29% ne doit pas être plafonnée");
        }

        @Test
        @DisplayName("Remise 30% → reste à 30% EXACTEMENT (borne du plafond)")
        void testRemise30PasPlafonneeNonPlus() {
            // ★ TEST CLÉ qui tue le mutant > 0.30 → >= 0.30 ★
            // Avec >= 0.30, une remise EXACTEMENT à 30% serait ramenée à 30%
            // inutilement. Ce n'est pas un bug visible, MAIS ce test confirme
            // que le comportement est correct à la borne.
            assertEquals(0.30,
                discountEngine.appliquerPlafond(0.30), 0.001,
                "Une remise de 30% EXACTEMENT doit être retournée telle quelle");
        }

        @Test
        @DisplayName("Remise 45% → plafonnée à 30% (au-dessus du plafond)")
        void testRemise45PlafonneeA30() {
            // ★ TEST ESSENTIEL qui tue le mutant return 0.0 ★
            // Si le return retournait 0.0 au lieu de PLAFOND_REMISE,
            // une remise de 45% deviendrait 0% → erreur grave !
            assertEquals(0.30,
                discountEngine.appliquerPlafond(0.45), 0.001,
                "Une remise de 45% doit être plafonnée à 30%");
        }

        @Test
        @DisplayName("Remise 100% → plafonnée à 30% (cas extrême)")
        void testRemise100PlafonneeA30() {
            assertEquals(0.30,
                discountEngine.appliquerPlafond(1.0), 0.001,
                "Même 100% de remise doit être plafonnée à 30%");
        }
    }

    // ════════════════════════════════════════════════════════════════════════
    //  BLOC 3 : DiscountEngine — Code Promo
    //  Objectif : Tuer les mutants sur isValide() et l'application du taux
    // ════════════════════════════════════════════════════════════════════════
    @Nested
    @DisplayName("Code Promo — Validité et application")
    class CodePromoTests {

        @Test
        @DisplayName("Code valide → remise appliquée (valeur exacte vérifiée)")
        void testCodeValideRemiseAppliquee() {
            Cart panier = new Cart();
            panier.ajouterProduit(telephone, 1); // 10 000 FCFA

            PromoCode code = new PromoCode("PROMO20", 0.20,
                    LocalDate.now().plusDays(7));

            double remise = discountEngine.calculerRemiseTotale(panier, code, clientStandard);

            // ★ Vérifie la valeur EXACTE : 20% de remise ★
            // Le test faible vérifiait juste "remise > 0"
            assertEquals(0.20, remise, 0.001,
                "Un code de 20% valide doit ajouter exactement 20% de remise");
        }

        @Test
        @DisplayName("Code expiré hier → AUCUNE remise (valeur exacte : 0)")
        void testCodeExpireAucuneRemise() {
            Cart panier = new Cart();
            panier.ajouterProduit(telephone, 1);

            // ★ Code expiré depuis hier ★
            PromoCode codeExpire = new PromoCode("ANCIEN", 0.20,
                    LocalDate.now().minusDays(1));

            double remise = discountEngine.calculerRemiseTotale(panier, codeExpire, clientStandard);

            // ★ Vérifie que la remise est EXACTEMENT 0 ★
            // Tue le mutant : !isAfter() → isAfter() (code serait accepté après expiration)
            assertEquals(0.0, remise, 0.001,
                "Un code expiré ne doit ajouter AUCUNE remise (exactement 0.0)");
        }

        @Test
        @DisplayName("Code qui expire AUJOURD'HUI → valide (borne de date)")
        void testCodeExpireAujourdhuiValide() {
            Cart panier = new Cart();
            panier.ajouterProduit(telephone, 1);

            // ★ Expire exactement aujourd'hui ★
            PromoCode codeAujourdhui = new PromoCode("TODAY", 0.10,
                    LocalDate.now()); // expire aujourd'hui

            boolean valide = codeAujourdhui.isValide(panier.getTotal());

            // Un code qui expire aujourd'hui est encore valide aujourd'hui
            assertTrue(valide,
                "Un code expirant aujourd'hui doit encore être valide");
        }

        @Test
        @DisplayName("Code avec montant minimum → refusé si panier insuffisant")
        void testCodeMontantMinimumRefuse() {
            // ★ Panier à 10 000 FCFA, minimum requis 20 000 FCFA ★
            Cart panier = new Cart();
            panier.ajouterProduit(telephone, 1); // 10 000 FCFA

            PromoCode codeMinimum = new PromoCode(
                "MIN20K", 0.15, LocalDate.now().plusDays(7),
                20000.0, false, 10 // minimum = 20 000 FCFA
            );

            // Tue le mutant : >= montantMinimum → > montantMinimum
            assertFalse(codeMinimum.isValide(10000.0),
                "Un code avec montant minimum 20k doit être refusé pour un panier de 10k");
        }

        @Test
        @DisplayName("Code avec montant minimum → accepté si panier atteint EXACTEMENT le minimum")
        void testCodeMontantMinimumAtteintExactement() {
            PromoCode codeMinimum = new PromoCode(
                "MIN20K", 0.15, LocalDate.now().plusDays(7),
                20000.0, false, 10
            );

            // ★ TEST DE BORNE EXACTE : panier = EXACTEMENT le minimum ★
            // Tue le mutant : >= 20000 → > 20000
            assertTrue(codeMinimum.isValide(20000.0),
                "Un code avec minimum 20k doit être accepté pour un panier de EXACTEMENT 20k");
        }

        @Test
        @DisplayName("Code 0 usage restant → refusé")
        void testCodeSansUsageRefuse() {
            PromoCode codeSansUsage = new PromoCode(
                "USED", 0.10, LocalDate.now().plusDays(7),
                0.0, false, 0 // 0 usage restant !
            );

            // Tue le mutant : usagesRestants > 0 → usagesRestants >= 0
            assertFalse(codeSansUsage.isValide(50000.0),
                "Un code avec 0 usage restant doit être refusé");
        }

        @Test
        @DisplayName("consommerUsage() décrémente le compteur (et non l'incrémente)")
        void testConsommerUsageDecrement() {
            PromoCode code = new PromoCode(
                "TEST", 0.10, LocalDate.now().plusDays(7),
                0.0, false, 5
            );

            code.consommerUsage();

            // ★ Vérifie l'EFFET de la méthode, pas juste qu'elle s'exécute ★
            // Tue le mutant : usagesRestants-- → usagesRestants++
            assertEquals(4, code.getUsagesRestants(),
                "Après une utilisation, il doit rester 4 usages (et non 6 !)");
        }

        @Test
        @DisplayName("Code exclus soldes + panier avec solde → PAS de remise")
        void testCodeExclusSoldesAvecPanierSolde() {
            Product produitSolde = new Product("Vieux modèle", 8000.0, 10, true);
            Cart panier = new Cart();
            panier.ajouterProduit(produitSolde, 1);

            PromoCode codeExclusSoldes = new PromoCode(
                "NOSOLDE", 0.20, LocalDate.now().plusDays(7),
                0.0, true, 10 // exclusSoldes = true
            );

            double remise = discountEngine.calculerRemiseTotale(panier, codeExclusSoldes, clientStandard);

            // ★ Tue le mutant : !code.isExclusSoldes() → code.isExclusSoldes() ★
            assertEquals(0.0, remise, 0.001,
                "Un code exclus-soldes ne doit pas s'appliquer à un panier avec articles soldés");
        }
    }

    // ════════════════════════════════════════════════════════════════════════
    //  BLOC 4 : DiscountEngine — Fidélité client
    //  Objectif : Tuer les mutants sur getTauxFidelite()
    // ════════════════════════════════════════════════════════════════════════
    @Nested
    @DisplayName("Remise Fidélité — Chaque niveau testé individuellement")
    class FideliteTests {

        @Test
        @DisplayName("Client STANDARD → taux fidélité EXACTEMENT 0%")
        void testFideliteStandard() {
            assertEquals(0.0, clientStandard.getTauxFidelite(), 0.001,
                "Client STANDARD : taux fidélité = 0%");
        }

        @Test
        @DisplayName("Client BRONZE → taux fidélité EXACTEMENT 2%")
        void testFideliteBronze() {
            // ★ Tue le mutant : case BRONZE return 0.02 → return 0.0 ★
            assertEquals(0.02, clientBronze.getTauxFidelite(), 0.001,
                "Client BRONZE : taux fidélité = 2% exactement");
        }

        @Test
        @DisplayName("Client SILVER → taux fidélité EXACTEMENT 5%")
        void testFideliteSilver() {
            // ★ Tue le mutant : case SILVER return 0.05 → return 0.0 ★
            assertEquals(0.05, clientSilver.getTauxFidelite(), 0.001,
                "Client SILVER : taux fidélité = 5% exactement");
        }

        @Test
        @DisplayName("Client GOLD → taux fidélité EXACTEMENT 10%")
        void testFideliteGold() {
            // ★ Tue le mutant : case GOLD return 0.10 → return 0.0 ★
            assertEquals(0.10, clientGold.getTauxFidelite(), 0.001,
                "Client GOLD : taux fidélité = 10% exactement");
        }

        @Test
        @DisplayName("Remise totale avec fidélité GOLD seule → 10% exact")
        void testRemiseTotaleAvecFideliteGold() {
            Cart panier = new Cart();
            panier.ajouterProduit(telephone, 1); // 1 article, pas de remise quantité

            double remise = discountEngine.calculerRemiseTotale(panier, null, clientGold);

            // 0% quantité + 0% code + 10% Gold = 10% total
            assertEquals(0.10, remise, 0.001,
                "Remise totale Gold sans code ni remise quantité = 10%");
        }
    }

    // ════════════════════════════════════════════════════════════════════════
    //  BLOC 5 : PriceCalculator — Calcul du prix final
    //  Objectif : Tuer les mutants sur les opérations arithmétiques
    // ════════════════════════════════════════════════════════════════════════
    @Nested
    @DisplayName("PriceCalculator — Prix final avec valeurs exactes")
    class PriceCalculatorTests {

        @Test
        @DisplayName("Prix HT : 10000 FCFA, aucune remise, TVA 18% → 11800 FCFA")
        void testPrixFinalSansRemise() {
            Cart panier = new Cart();
            panier.ajouterProduit(telephone, 1); // 10 000 FCFA

            double prix = calculator.calculerPrixFinal(panier, null, clientStandard);

            // Calcul attendu :
            //   Base         = 10 000
            //   Remise       = 0%
            //   Prix HT      = 10 000
            //   TVA 18%      = 1 800
            //   Prix FINAL   = 11 800 FCFA
            //
            // ★ Tue les mutants : * (1+TVA) → * (1-TVA), ou return 0 ★
            assertEquals(11800.0, prix, 0.01,
                "Prix final = 10000 × 1.18 = 11 800 FCFA");
        }

        @Test
        @DisplayName("Prix avec code 20% → 10000 × 0.80 × 1.18 = 9440 FCFA")
        void testPrixFinalAvecCode20Pourcent() {
            Cart panier = new Cart();
            panier.ajouterProduit(telephone, 1); // 10 000 FCFA

            PromoCode code20 = new PromoCode("CODE20", 0.20,
                    LocalDate.now().plusDays(7));

            double prix = calculator.calculerPrixFinal(panier, code20, clientStandard);

            // Calcul attendu :
            //   Base         = 10 000
            //   Remise       = 20%
            //   Prix HT      = 10 000 × (1 - 0.20) = 8 000
            //   TVA 18%      = 8 000 × 0.18 = 1 440
            //   Prix FINAL   = 8 000 + 1 440 = 9 440 FCFA
            //
            // ★ Tue le mutant : (1 - remise) → (1 + remise) ★
            assertEquals(9440.0, prix, 0.01,
                "Prix avec 20% de remise = 10000 × 0.80 × 1.18 = 9 440 FCFA");
        }

        @Test
        @DisplayName("Remise plafonnée : Gold(10%) + code(25%) = 35% → 30% max")
        void testPrixFinalRemisePlafonneeA30Pourcent() {
            Cart panier = new Cart();
            panier.ajouterProduit(telephone, 1); // 10 000 FCFA

            PromoCode codeGros = new PromoCode("MEGA25", 0.25,
                    LocalDate.now().plusDays(7));

            double prix = calculator.calculerPrixFinal(panier, codeGros, clientGold);

            // Calcul attendu :
            //   Gold fidélité  = 10%
            //   Code promo     = 25%
            //   Total brut     = 35% → PLAFONNÉ à 30%
            //   Prix HT        = 10 000 × (1 - 0.30) = 7 000
            //   TVA 18%        = 7 000 × 0.18 = 1 260
            //   Prix FINAL     = 7 000 + 1 260 = 8 260 FCFA
            //
            // ★ Tue les mutants sur le plafond ET sur le calcul final ★
            assertEquals(8260.0, prix, 0.01,
                "Remise plafonnée à 30% : 10000 × 0.70 × 1.18 = 8 260 FCFA");
        }

        @Test
        @DisplayName("Montant économisé = prix de base - prix HT après remise")
        void testEconomieCalculeeCorrectement() {
            Cart panier = new Cart();
            panier.ajouterProduit(telephone, 1); // 10 000 FCFA

            PromoCode code = new PromoCode("SAVE20", 0.20,
                    LocalDate.now().plusDays(7));

            double economie = calculator.calculerEconomie(panier, code, clientStandard);

            // Calcul attendu :
            //   Prix de base  = 10 000
            //   Prix HT 80%  = 8 000
            //   Économie      = 10 000 - 8 000 = 2 000 FCFA
            //
            // ★ Tue le mutant : prixBase - prixHT → prixBase + prixHT ★
            assertEquals(2000.0, economie, 0.01,
                "L'économie avec 20% de remise = 10000 - 8000 = 2 000 FCFA");
        }

        @Test
        @DisplayName("Panier null → IllegalArgumentException")
        void testPanierNullLanceException() {
            // ★ Tue le mutant : if (panier == null) supprimé ★
            assertThrows(IllegalArgumentException.class,
                () -> calculator.calculerPrixFinal(null, null, clientStandard),
                "Un panier null doit lever une IllegalArgumentException");
        }

        @Test
        @DisplayName("10 articles → remise 10% quantité incluse dans le prix final")
        void testPrixFinal10ArticlesRemiseQuantite() {
            Cart panier = new Cart();
            panier.ajouterProduit(telephone, 10); // 10 × 10 000 = 100 000 FCFA

            double prix = calculator.calculerPrixFinal(panier, null, clientStandard);

            // Calcul attendu :
            //   Base         = 100 000
            //   Remise qte   = 10% (seuil exact de 10 articles)
            //   Prix HT      = 100 000 × 0.90 = 90 000
            //   TVA 18%      = 90 000 × 0.18 = 16 200
            //   Prix FINAL   = 90 000 + 16 200 = 106 200 FCFA
            assertEquals(106200.0, prix, 0.01,
                "10 articles : remise 10% → 100000 × 0.90 × 1.18 = 106 200 FCFA");
        }
    }

    // ════════════════════════════════════════════════════════════════════════
    //  BLOC 6 : CartValidator — Validation des bornes
    // ════════════════════════════════════════════════════════════════════════
    @Nested
    @DisplayName("CartValidator — Bornes de montant et quantité")
    class CartValidatorTests {

        @Test
        @DisplayName("Montant EXACTEMENT 1000 FCFA → valide (borne inférieure)")
        void testMontantExactement1000Valide() {
            // Produit à exactement 1000 FCFA
            Product produit1000 = new Product("Produit 1000", 1000.0, 10);
            Cart panier = new Cart();
            panier.ajouterProduit(produit1000, 1);

            // ★ Tue le mutant : total >= 1000 → total > 1000 ★
            assertTrue(validator.validerMontant(panier),
                "Un panier à EXACTEMENT 1000 FCFA doit être valide");
        }

        @Test
        @DisplayName("Montant 999 FCFA → invalide (juste sous la borne)")
        void testMontant999Invalide() {
            Product produit999 = new Product("Produit 999", 999.0, 10);
            Cart panier = new Cart();
            panier.ajouterProduit(produit999, 1);

            // ★ Tue le mutant : return false → return true dans la branche invalide ★
            assertFalse(validator.validerMontant(panier),
                "Un panier à 999 FCFA doit être invalide (< minimum de 1000)");
        }

        @Test
        @DisplayName("Montant EXACTEMENT 5 000 000 FCFA → valide (borne supérieure)")
        void testMontantExactement5MillionsValide() {
            Product produitCher = new Product("Produit Cher", 5_000_000.0, 1);
            Cart panier = new Cart();
            panier.ajouterProduit(produitCher, 1);

            // ★ Tue le mutant : total <= 5000000 → total < 5000000 ★
            assertTrue(validator.validerMontant(panier),
                "Un panier à EXACTEMENT 5 000 000 FCFA doit être valide");
        }

        @Test
        @DisplayName("Montant 5 000 001 FCFA → invalide (dépasse la borne max)")
        void testMontantDepasse5MillionsInvalide() {
            Product produitTropCher = new Product("Ultra Cher", 5_000_001.0, 1);
            Cart panier = new Cart();
            panier.ajouterProduit(produitTropCher, 1);

            assertFalse(validator.validerMontant(panier),
                "Un panier dépassant 5 000 000 FCFA doit être invalide");
        }

        @Test
        @DisplayName("Quantité EXACTEMENT 1 → valide (borne min de quantité)")
        void testQuantite1Valide() {
            Cart panier = new Cart();
            panier.ajouterProduit(laptop, 1); // quantite = 1

            // ★ Tue le mutant : quantite >= 1 → quantite > 1 ★
            assertTrue(validator.validerQuantites(panier),
                "Quantité = 1 (minimum) doit être valide");
        }

        @Test
        @DisplayName("Quantité EXACTEMENT 50 → valide (borne max de quantité)")
        void testQuantite50Valide() {
            Cart panier = new Cart();
            panier.ajouterProduit(casque, 50); // maximum autorisé

            // ★ Tue le mutant : quantite <= 50 → quantite < 50 ★
            assertTrue(validator.validerQuantites(panier),
                "Quantité = 50 (maximum) doit être valide");
        }

        @Test
        @DisplayName("Pays NON autorisé → validation échoue")
        void testPaysNonAutorise() {
            Customer clientEtranger = new Customer(
                "Étranger", "etr@mail.com",
                Customer.LoyaltyLevel.STANDARD, "US" // USA non autorisé
            );
            Cart panier = new Cart();
            panier.ajouterProduit(telephone, 1);

            // ★ Tue le mutant : isPaysAutorise() → !isPaysAutorise() ★
            assertFalse(validator.validerPanier(panier, clientEtranger),
                "Un client d'un pays non autorisé doit avoir un panier invalide");
        }

        @Test
        @DisplayName("Panier vide → invalide")
        void testPanierVideInvalide() {
            Cart panierVide = new Cart();

            assertFalse(validator.validerPanier(panierVide, clientStandard),
                "Un panier vide doit être invalide");
        }

        @Test
        @DisplayName("enregistrerAchat() incrémente le compteur (pas décrémente)")
        void testEnregistrerAchatIncremente() {
            assertEquals(0, clientStandard.getTotalAchats(),
                "Avant tout achat, le compteur doit être à 0");

            clientStandard.enregistrerAchat();

            // ★ Tue le mutant : totalAchats++ → totalAchats-- ★
            assertEquals(1, clientStandard.getTotalAchats(),
                "Après 1 achat, le compteur doit être à 1 (pas à -1 !)");
        }
    }
}
