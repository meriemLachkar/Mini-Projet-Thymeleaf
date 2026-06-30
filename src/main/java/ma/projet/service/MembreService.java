package ma.projet.service;

import ma.projet.beans.Membre;
import ma.projet.beans.Projet;
import ma.projet.dao.IDao;
import ma.projet.util.HibernateUtil;
import org.hibernate.Session;
import org.hibernate.Transaction;
import org.hibernate.query.Query;

import java.util.List;

public class MembreService implements IDao<Membre> {

    @Override
    public void create(Membre membre) {
        Transaction tx = null;
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            tx = session.beginTransaction();
            session.persist(membre);
            tx.commit();
        } catch (Exception e) {
            if (tx != null) tx.rollback();
            e.printStackTrace();
        }
    }

    @Override
    public void update(Membre membre) {
        Transaction tx = null;
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            tx = session.beginTransaction();
            session.merge(membre);
            tx.commit();
        } catch (Exception e) {
            if (tx != null) tx.rollback();
            e.printStackTrace();
        }
    }

    @Override
    public void delete(Membre membre) {
        Transaction tx = null;
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            tx = session.beginTransaction();
            Membre m = session.get(Membre.class, membre.getId());
            if (m != null) {
                session.remove(m);
            }
            tx.commit();
        } catch (Exception e) {
            if (tx != null) tx.rollback();
            e.printStackTrace();
        }
    }

    @Override
    public Membre findById(int id) {
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            return session.get(Membre.class, id);
        }
    }

    @Override
    public List<Membre> findAll() {
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            Query<Membre> query = session.createQuery("FROM Membre", Membre.class);
            return query.getResultList();
        }
    }

    /**
     * Recherche des membres par rôle (HQL).
     */
    public List<Membre> findByRole(String role) {
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            Query<Membre> query = session.createQuery(
                    "FROM Membre m WHERE m.role = :role", Membre.class);
            query.setParameter("role", role);
            return query.getResultList();
        }
    }

    /**
     * Associe un membre existant à un projet existant (relation ManyToMany).
     */
    public void associerProjet(int membreId, int projetId) {
        Transaction tx = null;
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            tx = session.beginTransaction();
            Membre membre = session.get(Membre.class, membreId);
            Projet projet = session.get(Projet.class, projetId);
            if (membre != null && projet != null) {
                projet.ajouterMembre(membre);
                session.merge(projet);
            }
            tx.commit();
        } catch (Exception e) {
            if (tx != null) tx.rollback();
            e.printStackTrace();
        }
    }
}
