package ma.projet.util;

import org.hibernate.SessionFactory;
import org.hibernate.cfg.Configuration;

public class HibernateUtil {

    private static SessionFactory sessionFactory;

    // Constructeur privé : empêche l'instanciation de cette classe utilitaire
    private HibernateUtil() {
    }

    /**
     * Retourne l'instance unique de SessionFactory.
     * Créée une seule fois (pattern Singleton).
     */
    public static SessionFactory getSessionFactory() {
        if (sessionFactory == null) {
            try {
                Configuration configuration = new Configuration();
                configuration.configure("hibernate.cfg.xml");
                sessionFactory = configuration.buildSessionFactory();
            } catch (Exception e) {
                System.err.println("Erreur lors de la création de la SessionFactory : " + e.getMessage());
                throw new ExceptionInInitializerError(e);
            }
        }
        return sessionFactory;
    }

    /**
     * Ferme proprement la SessionFactory (à appeler à la fin de l'application).
     */
    public static void shutdown() {
        if (sessionFactory != null && !sessionFactory.isClosed()) {
            sessionFactory.close();
        }
    }
}
