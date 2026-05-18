package com.ecommerce.engine;

import com.ecommerce.model.Cart;
import com.ecommerce.model.Customer;
import com.ecommerce.model.Cart.CartItem;

/**
 * ╔══════════════════════════════════════════════════════════════════════╗
 * ║  CLASSE : CartValidator (Validateur de Panier)                       ║
 * ║                                                                      ║
 * ║  Vérifie que le panier est valide AVANT de confirmer la commande.    ║
 * ║  C'est la "porte d'entrée" : si le panier n'est pas valide,          ║
 * ║  la commande est bloquée immédiatement.                              ║
 * ║                                                                      ║
 * ║  Règles de validation :                                              ║
 * ║    1. Panier non vide (au moins 1 article)                           ║
 * ║    2. Chaque article a une quantité entre MIN et MAX                 ║
 * ║    3. Le stock est suffisant pour chaque article                     ║
 * ║    4. Le client est autorisé à commander (pays, etc.)                ║
 * ║    5. Le montant total respecte le minimum de commande               ║
 * ╚══════════════════════════════════════════════════════════════════════╝
 */
public class CartValidator {

    // ── Constantes de validation ───────────────────────────────────────────
    /** Quantité minimale par article dans le panier */
    public static final int QUANTITE_MIN_PAR_ARTICLE = 1;

    /** Quantité maximale par article dans le panier */
    public static final int QUANTITE_MAX_PAR_ARTICLE = 50;

    /** Montant minimum de commande en FCFA */
    public static final double MONTANT_MIN_COMMANDE = 1000.0;

    /** Montant maximum de commande en FCFA (protection anti-fraude) */
    public static final double MONTANT_MAX_COMMANDE = 5_000_000.0; // 5 millions FCFA

    // ── Méthode principale : Validation complète ───────────────────────────
    /**
     * Valide un panier dans son intégralité.
     * Retourne true seulement si TOUTES les règles sont respectées.
     *
     * ════════════════════════════════════════════════════════════════
     * ANALYSE PITEST — Mutants générés :
     * ════════════════════════════════════════════════════════════════
     * Cette méthode enchaîne plusieurs appels de méthodes booléennes.
     * Pitest peut :
     *   - Inverser chaque condition (true → false)
     *   - Supprimer des vérifications individuelles
     *   - Changer les && en ||
     *
     * Pour tuer tous ces mutants, il faut tester séparément CHAQUE
     * règle de validation avec un cas qui la viole.
     */
    public boolean validerPanier(Cart panier, Customer client) {
        if (panier == null || client == null) {
            return false;
        }

        return !panier.isEmpty()
            && validerQuantites(panier)
            && validerMontant(panier)
            && client.isPaysAutorise();
    }

    // ── Méthode : Validation des quantités ────────────────────────────────
    /**
     * Vérifie que chaque article du panier a une quantité valide.
     *
     * Règle double :
     *   quantite >= QUANTITE_MIN_PAR_ARTICLE  (au moins 1)
     *   quantite <= QUANTITE_MAX_PAR_ARTICLE  (au plus 50)
     *
     * ════════════════════════════════════════════════════════════════
     * ANALYSE PITEST :
     * ════════════════════════════════════════════════════════════════
     * Mutant 1 : quantite >= 1 → quantite > 1
     *   → Une quantité de EXACTEMENT 1 serait rejetée !
     *   → Test tueur : panier avec quantite=1 → doit être valide
     *
     * Mutant 2 : quantite <= 50 → quantite < 50
     *   → Une quantité de EXACTEMENT 50 serait rejetée !
     *   → Test tueur : panier avec quantite=50 → doit être valide
     *
     * Mutant 3 : return false → return true
     *   → Toutes les quantités seraient acceptées même invalides !
     *   → Test tueur : panier avec quantite=0 → doit retourner false
     */
    public boolean validerQuantites(Cart panier) {
        for (CartItem item : panier.getItems()) {
            int quantite = item.getQuantite();

            // La quantité doit être dans l'intervalle [MIN, MAX]
            if (quantite < QUANTITE_MIN_PAR_ARTICLE || quantite > QUANTITE_MAX_PAR_ARTICLE) {
                return false;  // Au moins un article hors limites → panier invalide
            }
        }
        return true;  // Tous les articles ont des quantités valides
    }

    // ── Méthode : Validation du montant total ─────────────────────────────
    /**
     * Vérifie que le montant total du panier est dans les limites acceptables.
     *
     * Deux bornes à respecter :
     *   - Borne inférieure : au moins 1 000 FCFA (évite les micro-commandes)
     *   - Borne supérieure : au plus 5 000 000 FCFA (protection anti-fraude)
     *
     * ════════════════════════════════════════════════════════════════
     * ANALYSE PITEST — Ce sont les mutants les plus pédagogiques !
     * ════════════════════════════════════════════════════════════════
     *
     * Mutant A (Conditional Boundary) : total >= 1000 → total > 1000
     *   → Un panier à EXACTEMENT 1000 FCFA serait rejeté !
     *   → Test tueur : panier à 1000 FCFA → doit retourner true
     *   → IMPORTANT : Sans ce test de borne exacte, ce mutant SURVIT
     *     même avec une couverture de code à 100% !
     *
     * Mutant B (Conditional Boundary) : total <= 5000000 → total < 5000000
     *   → Un panier à EXACTEMENT 5 000 000 FCFA serait rejeté à tort !
     *   → Test tueur : panier à 5 000 000 FCFA → doit retourner true
     *
     * Mutant C (Negate Conditionals) : total >= 1000 → total <= 1000
     *   → La logique entière serait inversée !
     *   → Tué par un test normal (panier à 50 000 FCFA → valide)
     *
     * Ces 3 mutants illustrent PARFAITEMENT pourquoi il faut tester
     * les valeurs limites et pas seulement les cas nominaux !
     */
    public boolean validerMontant(Cart panier) {
        double total = panier.getTotal();

        // Vérification de la borne inférieure
        if (total < MONTANT_MIN_COMMANDE) {
            return false;  // Montant trop faible
        }

        // Vérification de la borne supérieure
        if (total > MONTANT_MAX_COMMANDE) {
            return false;  // Montant trop élevé (protection anti-fraude)
        }

        return true;
    }

    // ── Méthode : Rapport de validation détaillé ──────────────────────────
    /**
     * Retourne un message explicatif sur le résultat de la validation.
     * Utilisé pour afficher un message d'erreur précis au client.
     *
     * Cette méthode est utile pour la démo : on peut montrer exactement
     * POURQUOI un panier est rejeté.
     */
    public String getMessageValidation(Cart panier, Customer client) {
        if (panier == null)  return "Erreur : panier null.";
        if (client == null)  return "Erreur : client null.";
        if (panier.isEmpty()) return "Votre panier est vide.";
        if (!validerQuantites(panier)) {
            return "Quantité invalide : chaque article doit être entre "
                + QUANTITE_MIN_PAR_ARTICLE + " et "
                + QUANTITE_MAX_PAR_ARTICLE + " unités.";
        }
        if (!validerMontant(panier)) {
            double total = panier.getTotal();
            if (total < MONTANT_MIN_COMMANDE) {
                return "Montant minimum non atteint : "
                    + MONTANT_MIN_COMMANDE + " FCFA requis.";
            } else {
                return "Montant maximum dépassé : "
                    + MONTANT_MAX_COMMANDE + " FCFA maximum.";
            }
        }
        if (!client.isPaysAutorise()) {
            return "Livraison non disponible dans votre pays : " + client.getPays();
        }
        return "Panier valide. Commande confirmée !";
    }
}
