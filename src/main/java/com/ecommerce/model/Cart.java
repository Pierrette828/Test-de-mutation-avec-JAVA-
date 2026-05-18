package com.ecommerce.model;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * ╔══════════════════════════════════════════════════════════════════════╗
 * ║  CLASSE : Cart (Panier d'achat)                                      ║
 * ║                                                                      ║
 * ║  Représente le panier d'un client : une collection de produits       ║
 * ║  avec leur quantité respective.                                      ║
 * ║                                                                      ║
 * ║  Structure interne : liste de CartItem                               ║
 * ║  Chaque CartItem associe un Product à une quantité commandée.        ║
 * ║                                                                      ║
 * ║  Exemple d'utilisation :                                             ║
 * ║    Cart panier = new Cart();                                         ║
 * ║    panier.ajouterProduit(telephone, 2);   → 2 téléphones             ║
 * ║    panier.ajouterProduit(coque, 3);       → 3 coques                 ║
 * ║    panier.getTotal();                     → prix total               ║
 * ╚══════════════════════════════════════════════════════════════════════╝
 */
public class Cart {

    /**
     * Classe interne : représente une ligne dans le panier.
     * Un CartItem = un produit + la quantité commandée.
     *
     * On utilise une classe interne statique car CartItem n'a
     * de sens que dans le contexte d'un Cart.
     */
    public static class CartItem {
        private final Product product;   // Le produit concerné
        private final int quantite;      // Quantité commandée de ce produit

        public CartItem(Product product, int quantite) {
            this.product = product;
            this.quantite = quantite;
        }

        public Product getProduct()  { return product; }
        public int getQuantite()     { return quantite; }

        /**
         * Prix total pour cette ligne (prix unitaire × quantité).
         * Ex : 2 téléphones à 185 000 FCFA = 370 000 FCFA
         */
        public double getSousTotal() {
            return product.getPrix() * quantite;
        }
    }

    // ── Attributs du panier ────────────────────────────────────────────────
    private final List<CartItem> items;   // Liste de toutes les lignes du panier

    // ── Constructeur ───────────────────────────────────────────────────────
    public Cart() {
        this.items = new ArrayList<>();
    }

    // ── Méthode : Ajouter un produit ──────────────────────────────────────
    /**
     * Ajoute un produit au panier avec une quantité donnée.
     *
     * Règles de validation :
     *   - Le produit ne doit pas être null
     *   - La quantité doit être >= 1 (on ne commande pas 0 article)
     *   - La quantité ne doit pas dépasser le stock disponible
     *
     * ════════════════════════════════════════════════════
     * ANALYSE PITEST — Mutants sur cette méthode :
     * ════════════════════════════════════════════════════
     * Mutant 1 : quantite < 1 → quantite <= 1
     *   → Permettrait de commander 1 article sans validation
     *
     * Mutant 2 : quantite > product.getStock() → quantite >= product.getStock()
     *   → Bloquerait la commande même quand stock exact = quantite demandée
     *   → Ex : stock = 5, demande = 5 → BLOQUÉ à tort !
     *   → Tué par un test : ajouterProduit(produit_stock5, 5) doit réussir
     */
    public void ajouterProduit(Product product, int quantite) {
        if (product == null) {
            throw new IllegalArgumentException("Le produit ne peut pas être null.");
        }
        if (quantite < 1) {
            throw new IllegalArgumentException(
                "La quantité doit être au moins 1. Reçu : " + quantite
            );
        }
        if (quantite > product.getStock()) {
            throw new IllegalStateException(
                "Stock insuffisant pour '" + product.getNom() + "'. " +
                "Demandé : " + quantite + ", Stock : " + product.getStock()
            );
        }
        items.add(new CartItem(product, quantite));
    }

    // ── Méthode : Total du panier ──────────────────────────────────────────
    /**
     * Calcule le montant total du panier (AVANT toute réduction ou TVA).
     *
     * Formule : somme de (prix_unitaire × quantité) pour chaque article
     *
     * ════════════════════════════════════════════════════
     * ANALYSE PITEST :
     * ════════════════════════════════════════════════════
     * Mutant : total += item.getSousTotal() → total -= item.getSousTotal()
     *   → Le total DIMINUERAIT à chaque article ajouté !
     *   → Tué si tu vérifies la valeur exacte du total
     *
     * Mutant : return total → return 0
     *   → La méthode retournerait toujours 0 !
     *   → Tué par assertEqual(valeur_attendue, panier.getTotal(), 0.01)
     */
    public double getTotal() {
        double total = 0.0;
        for (CartItem item : items) {
            total += item.getSousTotal();
        }
        return total;
    }

    // ── Méthode : Nombre total d'articles ─────────────────────────────────
    /**
     * Retourne le nombre TOTAL d'articles (toutes quantités cumulées).
     *
     * Exemple : 2 téléphones + 3 coques = 5 articles au total.
     *
     * IMPORTANT : Ce nombre est utilisé par PriceCalculator pour
     * déterminer la remise quantité :
     *   >= 10 articles → -10%
     *   >= 5  articles → -5%
     *   < 5   articles → pas de remise quantité
     *
     * Les mutants sur cette méthode affectent donc directement
     * le calcul des remises — très intéressant pour la démo !
     */
    public int getNombreArticles() {
        int total = 0;
        for (CartItem item : items) {
            total += item.getQuantite();
        }
        return total;
    }

    // ── Méthode : Panier contient des soldes ──────────────────────────────
    /**
     * Vérifie si au moins UN article du panier est en solde.
     *
     * Utilisé par DiscountEngine pour appliquer la règle :
     * "certains codes promo ne s'appliquent pas aux articles soldés".
     *
     * ════════════════════════════════════════════════════
     * ANALYSE PITEST :
     * ════════════════════════════════════════════════════
     * Mutant : return true → return false
     *   → Un panier avec des soldes serait traité comme s'il n'en avait pas
     *   → Tué si tu testes avec un panier mixte (solde + normal)
     */
    public boolean contientDesArticlesSoldes() {
        for (CartItem item : items) {
            if (item.getProduct().isEnSolde()) {
                return true;
            }
        }
        return false;
    }

    // ── Méthode : Panier vide ──────────────────────────────────────────────
    /**
     * Indique si le panier est vide (aucun article ajouté).
     */
    public boolean isEmpty() {
        return items.isEmpty();
    }

    // ── Getters ────────────────────────────────────────────────────────────
    /**
     * Retourne une vue non modifiable de la liste des articles.
     * "Non modifiable" = on ne peut pas ajouter/supprimer depuis l'extérieur.
     * Pour modifier le panier, il faut passer par ajouterProduit().
     */
    public List<CartItem> getItems() {
        return Collections.unmodifiableList(items);
    }

    @Override
    public String toString() {
        return String.format("Cart{articles=%d, total=%.2f FCFA}",
                getNombreArticles(), getTotal());
    }
}
