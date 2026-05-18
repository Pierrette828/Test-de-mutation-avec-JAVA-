package com.ecommerce.model;

/**
 * ╔══════════════════════════════════════════════════════════════════════╗
 * ║  CLASSE : Customer (Client)                                          ║
 * ║                                                                      ║
 * ║  Représente un client de la plateforme e-commerce.                   ║
 * ║  Chaque client a un niveau de fidélité qui lui donne droit à une     ║
 * ║  remise automatique sur chaque commande.                             ║
 * ║                                                                      ║
 * ║  Niveaux de fidélité :                                               ║
 * ║    STANDARD → 0%   de remise (nouveau client)                        ║
 * ║    BRONZE   → 2%   de remise (quelques achats)                       ║
 * ║    SILVER   → 5%   de remise (client régulier)                       ║
 * ║    GOLD     → 10%  de remise (très fidèle)                           ║
 * ║                                                                      ║
 * ║  IMPORTANT POUR PITEST :                                             ║
 * ║  Les méthodes getTauxFidelite() et isPaysAutorise() contiennent      ║
 * ║  des conditions et comparaisons qui génèrent de nombreux mutants.    ║
 * ╚══════════════════════════════════════════════════════════════════════╝
 */
public class Customer {

    /**
     * Énumération des niveaux de fidélité.
     *
     * Une enum est parfaite ici car les niveaux sont fixes et connus
     * à l'avance. Cela évite d'utiliser des chaînes de caractères
     * (erreur de frappe possible) ou des entiers (peu lisibles).
     */
    public enum LoyaltyLevel {
        STANDARD,   // Nouveau client, pas de remise
        BRONZE,     // Client avec quelques achats
        SILVER,     // Client régulier
        GOLD        // Client très fidèle, meilleure remise
    }

    // ── Attributs ──────────────────────────────────────────────────────────
    private final String nom;               // Nom complet du client
    private final String email;             // Email unique (identifiant)
    private final LoyaltyLevel niveau;      // Niveau de fidélité actuel
    private final String pays;             // Pays de livraison (code ISO ex: "TG", "SN")
    private int totalAchats;              // Nombre total de commandes passées

    // ── Constantes pour les pays autorisés ────────────────────────────────
    /**
     * Liste des pays où la livraison est disponible.
     * En production, cette liste viendrait d'une base de données.
     * Ici on la code en dur pour simplifier la démonstration.
     */
    private static final String[] PAYS_AUTORISES = {
        "TG", "SN", "CI", "BJ", "GH", "ML", "BF", "CM", "NG", "FR"
    };

    // ── Constructeur ───────────────────────────────────────────────────────
    public Customer(String nom, String email, LoyaltyLevel niveau, String pays) {
        if (nom == null || nom.trim().isEmpty()) {
            throw new IllegalArgumentException("Le nom du client est obligatoire.");
        }
        if (email == null || !email.contains("@")) {
            throw new IllegalArgumentException("L'email du client est invalide : " + email);
        }
        if (pays == null || pays.trim().isEmpty()) {
            throw new IllegalArgumentException("Le pays du client est obligatoire.");
        }

        this.nom = nom;
        this.email = email;
        this.niveau = niveau != null ? niveau : LoyaltyLevel.STANDARD;
        this.pays = pays.toUpperCase().trim();
        this.totalAchats = 0;
    }

    // ── Méthode clé n°1 : Taux de fidélité ────────────────────────────────
    /**
     * Retourne le taux de remise fidélité du client (entre 0.0 et 0.10).
     *
     * Exemple : un client GOLD obtient 10% → retourne 0.10
     *
     * ════════════════════════════════════════════════════════
     * ANALYSE PITEST — Mutants générés sur cette méthode :
     * ════════════════════════════════════════════════════════
     * Pitest peut supprimer chaque case et retourner une valeur
     * par défaut (0.0). Si tes tests ne vérifient pas chaque
     * niveau EXPLICITEMENT, ces mutants survivront !
     *
     * Test faible (laisse survivre les mutants) :
     *   assertTrue(client.getTauxFidelite() >= 0);
     *
     * Test fort (tue tous les mutants) :
     *   assertEquals(0.10, client.getTauxFidelite(), 0.001);
     */
    public double getTauxFidelite() {
        switch (niveau) {
            case GOLD:     return 0.10;  // 10% de remise
            case SILVER:   return 0.05;  // 5%  de remise
            case BRONZE:   return 0.02;  // 2%  de remise
            case STANDARD:
            default:       return 0.00;  // Pas de remise
        }
    }

    // ── Méthode clé n°2 : Vérification du pays ────────────────────────────
    /**
     * Vérifie si la livraison est possible dans le pays du client.
     *
     * ════════════════════════════════════════════════════════
     * ANALYSE PITEST — Mutants générés sur cette méthode :
     * ════════════════════════════════════════════════════════
     * Mutant 1 : pays.equals(p) → !pays.equals(p)
     *   → La méthode retournerait TOUJOURS false
     *   → Si ton test vérifie seulement qu'un pays valide est autorisé,
     *     il ne détecterait pas ce mutant !
     *   → Il faut aussi tester qu'un pays invalide est REFUSÉ.
     *
     * Mutant 2 : return true → return false
     *   → La méthode refuserait tous les pays
     *   → Tué si tu vérifies qu'un pays valide retourne true
     */
    public boolean isPaysAutorise() {
        for (String p : PAYS_AUTORISES) {
            if (pays.equals(p)) {
                return true;  // Pays trouvé dans la liste → livraison possible
            }
        }
        return false;  // Pays non trouvé → livraison impossible
    }

    // ── Méthode clé n°3 : Enregistrement d'achat ──────────────────────────
    /**
     * Incrémente le compteur d'achats après une commande validée.
     *
     * ════════════════════════════════════════════════════════
     * ANALYSE PITEST — Mutants générés :
     * ════════════════════════════════════════════════════════
     * Mutant : totalAchats++ → totalAchats--
     *   → Le compteur DIMINUERAIT après chaque achat !
     *   → Tué si tu vérifies la valeur exacte après l'appel
     */
    public void enregistrerAchat() {
        totalAchats++;
    }

    // ── Getters ────────────────────────────────────────────────────────────
    public String getNom()              { return nom; }
    public String getEmail()            { return email; }
    public LoyaltyLevel getNiveau()     { return niveau; }
    public String getPays()             { return pays; }
    public int getTotalAchats()         { return totalAchats; }

    @Override
    public String toString() {
        return String.format("Customer{nom='%s', niveau=%s, pays=%s, achats=%d}",
                nom, niveau, pays, totalAchats);
    }
}
