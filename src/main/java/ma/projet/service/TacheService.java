package ma.projet.service;

import ma.projet.beans.Projet;
import ma.projet.beans.Tache;
import ma.projet.dao.IDao;
import ma.projet.util.HibernateUtil;
import org.hibernate.Session;
import org.hibernate.Transaction;
import org.hibernate.query.Query;

import java.util.Date;
import java.util.List;

public class TacheService implements IDao<Tache> {

    @Override
    public void create(Tache tache) {
        Transaction tx = null;
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            tx = session.beginTransaction();
            session.persist(tache);
            tx.commit();
        } catch (Exception e) {
            if (tx != null) tx.rollback();
            e.printStackTrace();
        }
    }

    @Override
    public void update(Tache tache) {
        Transaction tx = null;
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            tx = session.beginTransaction();
            session.merge(tache);
            tx.commit();
        } catch (Exception e) {
            if (tx != null) tx.rollback();
            e.printStackTrace();
        }
    }

    @Override
    public void delete(Tache tache) {
        Transaction tx = null;
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            tx = session.beginTransaction();
            Tache t = session.get(Tache.class, tache.getId());
            if (t != null) {
                session.remove(t);
            }
            tx.commit();
        } catch (Exception e) {
            if (tx != null) tx.rollback();
            e.printStackTrace();
        }
    }

    @Override
    public Tache findById(int id) {
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            return session.get(Tache.class, id);
        }
    }

    @Override
    public List<Tache> findAll() {
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            Query<Tache> query = session.createQuery("FROM Tache", Tache.class);
            return query.getResultList();
        }
    }

    /**
     * Recherche des tâches par statut (HQL).
     */
    public List<Tache> findByStatut(String statut) {
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            Query<Tache> query = session.createQuery(
                    "FROM Tache t WHERE t.statut = :statut", Tache.class);
            query.setParameter("statut", statut);
            return query.getResultList();
        }
    }

    /**
     * Recherche des tâches par priorité (HQL).
     */
    public List<Tache> findByPriorite(String priorite) {
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            Query<Tache> query = session.createQuery(
                    "FROM Tache t WHERE t.priorite = :priorite", Tache.class);
            query.setParameter("priorite", priorite);
            return query.getResultList();
        }
    }

    /**
     * Recherche des tâches par date d'échéance (HQL).
     */
    public List<Tache> findByEcheance(Date date) {
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            Query<Tache> query = session.createQuery(
                    "FROM Tache t WHERE t.echeance = :echeance", Tache.class);
            query.setParameter("echeance", date);
            return query.getResultList();
        }
    }

    /**
     * Affecte une tâche existante à un projet existant.
     */
    public void affecterTacheAProjet(int tacheId, int projetId) {
        Transaction tx = null;
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            tx = session.beginTransaction();
            Tache tache = session.get(Tache.class, tacheId);
            Projet projet = session.get(Projet.class, projetId);
            if (tache != null && projet != null) {
                tache.setProjet(projet);
                session.merge(tache);
            }
            tx.commit();
        } catch (Exception e) {
            if (tx != null) tx.rollback();
            e.printStackTrace();
        }
    }

    /**
     * Calcule la vélocité : nombre de tâches terminées entre deux dates (sprint).
     *
     * @param debut date de début de la période
     * @param fin   date de fin de la période
     * @return nombre de tâches terminées dans la période
     */
    public long getVelocite(Date debut, Date fin) {
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            Long count = session.createQuery(
                            "SELECT COUNT(t) FROM Tache t " +
                                    "WHERE t.statut = :statut AND t.echeance BETWEEN :debut AND :fin",
                            Long.class)
                    .setParameter("statut", "Terminée")
                    .setParameter("debut", debut)
                    .setParameter("fin", fin)
                    .getSingleResult();
            return count != null ? count : 0L;
        }
    }
}
