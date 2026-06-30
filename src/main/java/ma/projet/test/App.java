package ma.projet.test;

import ma.projet.beans.Membre;
import ma.projet.beans.Projet;
import ma.projet.beans.Tache;
import ma.projet.service.MembreService;
import ma.projet.service.ProjetService;
import ma.projet.service.TacheService;
import ma.projet.util.HibernateUtil;

import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;

public class App {

    private static final SimpleDateFormat SDF = new SimpleDateFormat("dd/MM/yyyy");

    public static void main(String[] args) {

        ProjetService projetService = new ProjetService();
        TacheService tacheService = new TacheService();
        MembreService membreService = new MembreService();

        try {
            // ============================================================
            // 1. Création de plusieurs projets
            // ============================================================
            System.out.println("\n===== 1. CREATION DES PROJETS =====");
            Projet projet1 = new Projet("Refonte site Web", "Atlas Corp", "En cours", 50000.0);
            Projet projet2 = new Projet("Application Mobile", "BankPlus", "En cours", 80000.0);
            Projet projet3 = new Projet("Migration Cloud", "Atlas Corp", "Planifié", 120000.0);

            projetService.create(projet1);
            projetService.create(projet2);
            projetService.create(projet3);

            System.out.println("Projets créés : " + projet1 + " | " + projet2 + " | " + projet3);

            // ============================================================
            // 2. Création de plusieurs membres
            // ============================================================
            System.out.println("\n===== 2. CREATION DES MEMBRES =====");
            Membre m1 = new Membre("Meriem Lachkar", "Développeuse");
            Membre m2 = new Membre("Ouadie Zyati", "Chef de projet");
            Membre m3 = new Membre("Imane Lahlou", "Designer UI/UX");

            membreService.create(m1);
            membreService.create(m2);
            membreService.create(m3);

            System.out.println("Membres créés : " + m1 + " | " + m2 + " | " + m3);

            // ============================================================
            // 3. Association des membres aux projets
            // ============================================================
            System.out.println("\n===== 3. ASSOCIATION MEMBRES <-> PROJETS =====");
            projetService.associerMembre(projet1.getId(), m1.getId());
            projetService.associerMembre(projet1.getId(), m2.getId());
            projetService.associerMembre(projet2.getId(), m2.getId());
            projetService.associerMembre(projet2.getId(), m3.getId());
            projetService.associerMembre(projet3.getId(), m1.getId());
            System.out.println("Associations effectuées avec succès.");

            // ============================================================
            // 4. Création de plusieurs tâches + 5. Affectation aux projets
            // ============================================================
            System.out.println("\n===== 4 & 5. CREATION DES TACHES ET AFFECTATION AUX PROJETS =====");
            Date echeance1 = parseDate("10/07/2026");
            Date echeance2 = parseDate("15/07/2026");
            Date echeance3 = parseDate("20/07/2026");
            Date echeance4 = parseDate("25/07/2026");
            Date echeance5 = parseDate("05/08/2026");

            Tache t1 = new Tache("Maquette page d'accueil", "Haute", "Terminée", echeance1, projet1);
            Tache t2 = new Tache("Intégration HTML/CSS", "Moyenne", "En cours", echeance2, projet1);
            Tache t3 = new Tache("Développement API REST", "Haute", "Terminée", echeance2, projet2);
            Tache t4 = new Tache("Tests unitaires", "Basse", "À faire", echeance3, projet2);
            Tache t5 = new Tache("Audit infrastructure", "Haute", "Terminée", echeance4, projet3);
            Tache t6 = new Tache("Plan de migration", "Moyenne", "En cours", echeance5, projet3);

            tacheService.create(t1);
            tacheService.create(t2);
            tacheService.create(t3);
            tacheService.create(t4);
            tacheService.create(t5);
            tacheService.create(t6);

            System.out.println("6 tâches créées et affectées à leurs projets respectifs.");

            // Exemple d'affectation explicite via le service (réaffectation)
            tacheService.affecterTacheAProjet(t4.getId(), projet2.getId());

            // ============================================================
            // 6. Affichage de tous les projets
            // ============================================================
            System.out.println("\n===== 6. LISTE DE TOUS LES PROJETS =====");
            List<Projet> projets = projetService.findAll();
            projets.forEach(System.out::println);

            // ============================================================
            // 7. Affichage des tâches par statut
            // ============================================================
            System.out.println("\n===== 7. TACHES PAR STATUT ('Terminée') =====");
            List<Tache> tachesTerminees = tacheService.findByStatut("Terminée");
            tachesTerminees.forEach(System.out::println);

            System.out.println("\n----- TACHES PAR STATUT ('En cours') -----");
            tacheService.findByStatut("En cours").forEach(System.out::println);

            // ============================================================
            // 8. Affichage des tâches par priorité
            // ============================================================
            System.out.println("\n===== 8. TACHES PAR PRIORITE ('Haute') =====");
            List<Tache> tachesHautePriorite = tacheService.findByPriorite("Haute");
            tachesHautePriorite.forEach(System.out::println);

            // ============================================================
            // 9. Affichage des projets par client
            // ============================================================
            System.out.println("\n===== 9. PROJETS DU CLIENT 'Atlas Corp' =====");
            List<Projet> projetsAtlas = projetService.findByClient("Atlas Corp");
            projetsAtlas.forEach(System.out::println);

            // ============================================================
            // 10. Calcul de l'avancement global d'un projet
            // ============================================================
            System.out.println("\n===== 10. AVANCEMENT GLOBAL DES PROJETS =====");
            for (Projet p : projets) {
                double avancement = projetService.calculerAvancement(p.getId());
                System.out.printf("Projet '%s' -> Avancement : %.2f%%%n", p.getTitre(), avancement);
            }

            // ============================================================
            // 11. Calcul de la vélocité (tâches terminées sur une période)
            // ============================================================
            System.out.println("\n===== 11. VELOCITE (PERIODE DU 01/07/2026 AU 31/07/2026) =====");
            Date debutSprint = parseDate("01/07/2026");
            Date finSprint = parseDate("31/07/2026");
            long velocite = tacheService.getVelocite(debutSprint, finSprint);
            System.out.println("Nombre de tâches terminées sur la période : " + velocite);

            // ============================================================
            // 12. Test de toutes les opérations CRUD
            // ============================================================
            System.out.println("\n===== 12. TEST DES OPERATIONS CRUD =====");

            // --- CRUD Projet ---
            System.out.println("\n-- CRUD Projet --");
            Projet nouveauProjet = new Projet("Projet Test CRUD", "Client Test", "Planifié", 10000.0);
            projetService.create(nouveauProjet);
            System.out.println("Créé : " + nouveauProjet);

            Projet projetTrouve = projetService.findById(nouveauProjet.getId());
            System.out.println("Trouvé par ID : " + projetTrouve);

            projetTrouve.setStatut("En cours");
            projetTrouve.setBudget(15000.0);
            projetService.update(projetTrouve);
            System.out.println("Mis à jour : " + projetService.findById(projetTrouve.getId()));

            projetService.delete(projetTrouve);
            System.out.println("Projet supprimé. Vérification : " + projetService.findById(projetTrouve.getId()));

            // --- CRUD Tâche ---
            System.out.println("\n-- CRUD Tache --");
            Tache nouvelleTache = new Tache("Tâche Test CRUD", "Moyenne", "À faire", parseDate("01/09/2026"), projet1);
            tacheService.create(nouvelleTache);
            System.out.println("Créée : " + nouvelleTache);

            Tache tacheTrouvee = tacheService.findById(nouvelleTache.getId());
            System.out.println("Trouvée par ID : " + tacheTrouvee);

            tacheTrouvee.setStatut("Terminée");
            tacheService.update(tacheTrouvee);
            System.out.println("Mise à jour : " + tacheService.findById(tacheTrouvee.getId()));

            tacheService.delete(tacheTrouvee);
            System.out.println("Tâche supprimée. Vérification : " + tacheService.findById(tacheTrouvee.getId()));

            // --- CRUD Membre ---
            System.out.println("\n-- CRUD Membre --");
            Membre nouveauMembre = new Membre("Membre Test CRUD", "Testeur");
            membreService.create(nouveauMembre);
            System.out.println("Créé : " + nouveauMembre);

            Membre membreTrouve = membreService.findById(nouveauMembre.getId());
            System.out.println("Trouvé par ID : " + membreTrouve);

            membreTrouve.setRole("Testeur Senior");
            membreService.update(membreTrouve);
            System.out.println("Mis à jour : " + membreService.findById(membreTrouve.getId()));

            membreService.delete(membreTrouve);
            System.out.println("Membre supprimé. Vérification : " + membreService.findById(membreTrouve.getId()));

            // --- Affichage final ---
            System.out.println("\n===== AFFICHAGE FINAL =====");
            System.out.println("Tous les projets :");
            projetService.findAll().forEach(System.out::println);
            System.out.println("Toutes les tâches :");
            tacheService.findAll().forEach(System.out::println);
            System.out.println("Tous les membres :");
            membreService.findAll().forEach(System.out::println);

            System.out.println("\n===== FIN DES TESTS - SUCCES =====");

        } catch (Exception e) {
            e.printStackTrace();
        } finally {
            // Fermeture propre de la SessionFactory à la fin de l'application
            HibernateUtil.shutdown();
        }
    }

    /**
     * Convertit une chaîne "dd/MM/yyyy" en Date.
     */
    private static Date parseDate(String date) {
        try {
            return SDF.parse(date);
        } catch (ParseException e) {
            throw new RuntimeException("Format de date invalide : " + date, e);
        }
    }
}
