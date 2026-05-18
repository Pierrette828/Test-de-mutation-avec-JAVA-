package com.ecommerce.model;

/**
 * ╔══════════════════════════════════════════════════════════════════════╗
 * ║  CLASSE : Product (Produit)                                          ║
 * ║                                                                      ║
 * ║  Représente un article vendu sur la plateforme e-commerce.           ║
 * ║  C'est le modèle de base — il contient les données d'un produit      ║
 * ║  mais PAS de logique métier complexe (pas de calculs ici).           ║
 * ║                                                                      ║
 * ║  Attributs :                                                         ║
 * ║    - nom      : le nom affiché du produit                            ║
 * ║    - prix     : le prix unitaire en FCFA (doit être > 0)             ║
 * ║    - stock    : quantité disponible en entrepôt (doit être >= 0)     ║
 * ║    - enSolde  : true si le produit est en promotion spéciale         ║
 * ║                 (certains codes promo ne s'appliquent pas aux soldes) ║
 * ╚══════════════════════════════════════════════════════════════════════╝
 */
public class Product {

    // ── Attributs ──────────────────────────────────────────────────────────
    private final String nom;       // Nom du produit (ex: "Samsung Galaxy A54")
    private final double prix;      // Prix unitaire en FCFA (ex: 185000.0)
    private int stock;              // Quantité en stock (peut changer après vente)
    private boolean enSolde;        // true = produit en promotion spéciale

    // ── Constructeur principal ─────────────────────────────────────────────
    /**
     * Crée un produit standard (pas en solde, stock défini).
     *
     * Exemple d'utilisation :
     *   Product telephone = new Product("Samsung A54", 185000.0, 50);
     *
     * @param nom   Le nom du produit (ne doit pas être null)
     * @param prix  Le prix en FCFA (doit être strictement positif > 0)
     * @param stock La quantité disponible (doit être >= 0)
     *
     * Pourquoi valider ici ?
     * Si on laisse entrer un prix négatif ou nul, le PriceCalculator
     * va produire des résultats absurdes. Mieux vaut bloquer à la source.
     */
    public Product(String nom, double prix, int stock) {
        // Validation : le nom ne peut pas être null ou vide
        if (nom == null || nom.trim().isEmpty()) {
            throw new IllegalArgumentException(
                "Le nom du produit ne peut pas être vide."
            );
        }

        // Validation : le prix doit être strictement positif
        // Un prix à 0 FCFA ou négatif n'a aucun sens commercial
        if (prix <= 0) {
            throw new IllegalArgumentException(
                "Le prix doit être strictement positif. Reçu : " + prix
            );
        }

        // Validation : le stock ne peut pas être négatif
        // On peut avoir 0 article en stock (rupture), mais pas -5
        if (stock < 0) {
            throw new IllegalArgumentException(
                "Le stock ne peut pas être négatif. Reçu : " + stock
            );
        }

        this.nom = nom;
        this.prix = prix;
        this.stock = stock;
        this.enSolde = false; // Par défaut, un nouveau produit n'est pas en solde
    }

    // ── Constructeur avec statut solde ─────────────────────────────────────
    /**
     * Crée un produit en spécifiant si il est en solde ou non.
     *
     * Exemple :
     *   Product solde = new Product("Vieux modèle", 50000.0, 10, true);
     */
    public Product(String nom, double prix, int stock, boolean enSolde) {
        this(nom, prix, stock); // Appelle le constructeur principal pour les validations
        this.enSolde = enSolde;
    }

    // ── Getters ────────────────────────────────────────────────────────────
    public String getNom()     { return nom; }
    public double getPrix()    { return prix; }
    public int getStock()      { return stock; }
    public boolean isEnSolde() { return enSolde; }

    // ── Méthodes de modification du stock ──────────────────────────────────
    /**
     * Réduit le stock après une vente.
     *
     * Pourquoi ne pas juste faire stock -= quantite ?
     * Parce qu'on veut garantir qu'on ne tombe pas en négatif.
     * Si quelqu'un demande 10 articles mais qu'il n'en reste que 3,
     * on doit lever une exception plutôt que d'avoir stock = -7.
     *
     * Cette méthode génère des mutants intéressants pour Pitest :
     * - quantite > stock pourrait devenir quantite >= stock
     * - stock -= quantite pourrait devenir stock += quantite
     */
    public void reduireStock(int quantite) {
        if (quantite <= 0) {
            throw new IllegalArgumentException(
                "La quantité à réduire doit être positive. Reçu : " + quantite
            );
        }
        if (quantite > stock) {
            throw new IllegalStateException(
                "Stock insuffisant pour '" + nom + "'. " +
                "Demandé : " + quantite + ", Disponible : " + stock
            );
        }
        stock -= quantite;
    }

    public void setEnSolde(boolean enSolde) {
        this.enSolde = enSolde;
    }

    // ── toString pour le débogage ──────────────────────────────────────────
    @Override
    public String toString() {
        return String.format("Product{nom='%s', prix=%.2f FCFA, stock=%d, solde=%b}",
                nom, prix, stock, enSolde);
    }
}
