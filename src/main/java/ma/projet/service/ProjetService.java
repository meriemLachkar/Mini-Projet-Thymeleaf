package ma.projet.service;

import ma.projet.beans.Membre;
import ma.projet.beans.Projet;
import ma.projet.dao.IDao;
import ma.projet.util.HibernateUtil;
import org.hibernate.Session;
import org.hibernate.Transaction;
import org.hibernate.query.Query;

import java.util.List;

public class ProjetService implements IDao<Projet> {

    @Override
    public void create(Projet projet) {
        Transaction tx = null;
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            tx = session.beginTransaction();
            session.persist(projet);
            tx.commit();
        } catch (Exception e) {
            if (tx != null) tx.rollback();
            e.printStackTrace();
        }
    }

    @Override
    public void update(Projet projet) {
        Transaction tx = null;
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            tx = session.beginTransaction();
            session.merge(projet);
            tx.commit();
        } catch (Exception e) {
            if (tx != null) tx.rollback();
            e.printStackTrace();
        }
    }

    @Override
    public void delete(Projet projet) {
        Transaction tx = null;
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            tx = session.beginTransaction();
            Projet p = session.get(Projet.class, projet.getId());
            if (p != null) {
                session.remove(p);
            }
            tx.commit();
        } catch (Exception e) {
            if (tx != null) tx.rollback();
            e.printStackTrace();
        }
    }

    @Override
    public Projet findById(int id) {
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            return session.get(Projet.class, id);
        }
    }

    @Override
    public List<Projet> findAll() {
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            Query<Projet> query = session.createQuery("FROM Projet", Projet.class);
            return query.getResultList();
        }
    }

    /**
     * Recherche des projets par client (HQL).
     */
    public List<Projet> findByClient(String client) {
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            Query<Projet> query = session.createQuery(
                    "FROM Projet p WHERE p.client = :client", Projet.class);
            query.setParameter("client", client);
            return query.getResultList();
        }
    }

    /**
     * Recherche des projets par statut (HQL).
     */
    public List<Projet> findByStatut(String statut) {
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            Query<Projet> query = session.createQuery(
                    "FROM Projet p WHERE p.statut = :statut", Projet.class);
            query.setParameter("statut", statut);
            return query.getResultList();
        }
    }

    /**
     * Associe un membre existant à un projet existant (relation ManyToMany).
     */
    public void associerMembre(int projetId, int membreId) {
        Transaction tx = null;
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            tx = session.beginTransaction();
            Projet projet = session.get(Projet.class, projetId);
            Membre membre = session.get(Membre.class, membreId);
            if (projet != null && membre != null) {
                projet.ajouterMembre(membre);
                session.merge(projet);
            }
            tx.commit();
        } catch (Exception e) {
            if (tx != null) tx.rollback();
            e.printStackTrace();
        }
    }

    /**
     * Calcule l'avancement global d'un projet :
     * (nombre de tâches terminées / nombre total de tâches) * 100
     *
     * @param projetId identifiant du projet
     * @return pourcentage d'avancement (0.0 si aucune tâche)
     */
    public double calculerAvancement(int projetId) {
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {

            Long total = session.createQuery(
                            "SELECT COUNT(t) FROM Tache t WHERE t.projet.id = :pid", Long.class)
                    .setParameter("pid", projetId)
                    .getSingleResult();

            if (total == null || total == 0) {
                return 0.0;
            }

            Long terminees = session.createQuery(
                            "SELECT COUNT(t) FROM Tache t WHERE t.projet.id = :pid AND t.statut = :statut",
                            Long.class)
                    .setParameter("pid", projetId)
                    .setParameter("statut", "Terminée")
                    .getSingleResult();

            return (terminees.doubleValue() / total.doubleValue()) * 100.0;
        }
    }
}
