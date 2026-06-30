package ma.projet.beans;

import javax.persistence.*;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "projet")
public class Projet {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id")
    private int id;

    @Column(name = "titre", nullable = false, length = 150)
    private String titre;

    @Column(name = "client", length = 100)
    private String client;

    @Column(name = "statut", length = 50)
    private String statut;

    @Column(name = "budget")
    private double budget;

    // Un projet possède plusieurs tâches. mappedBy = champ "projet" dans Tache.
    @OneToMany(mappedBy = "projet", cascade = CascadeType.ALL, orphanRemoval = true, fetch = FetchType.LAZY)
    private List<Tache> taches = new ArrayList<>();

    // Relation ManyToMany : table d'association "projet_membre" créée automatiquement
    @ManyToMany(fetch = FetchType.LAZY)
    @JoinTable(
            name = "projet_membre",
            joinColumns = @JoinColumn(name = "projet_id"),
            inverseJoinColumns = @JoinColumn(name = "membre_id")
    )
    private List<Membre> membres = new ArrayList<>();

    // ----------- Constructeurs -----------

    public Projet() {
    }

    public Projet(String titre, String client, String statut, double budget) {
        this.titre = titre;
        this.client = client;
        this.statut = statut;
        this.budget = budget;
    }

    // ----------- Getters / Setters -----------

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getTitre() {
        return titre;
    }

    public void setTitre(String titre) {
        this.titre = titre;
    }

    public String getClient() {
        return client;
    }

    public void setClient(String client) {
        this.client = client;
    }

    public String getStatut() {
        return statut;
    }

    public void setStatut(String statut) {
        this.statut = statut;
    }

    public double getBudget() {
        return budget;
    }

    public void setBudget(double budget) {
        this.budget = budget;
    }

    public List<Tache> getTaches() {
        return taches;
    }

    public void setTaches(List<Tache> taches) {
        this.taches = taches;
    }

    public List<Membre> getMembres() {
        return membres;
    }

    public void setMembres(List<Membre> membres) {
        this.membres = membres;
    }

    // ----------- Méthodes utilitaires de gestion de relation -----------

    /**
     * Ajoute une tâche au projet et met à jour le côté inverse de la relation.
     */
    public void ajouterTache(Tache tache) {
        taches.add(tache);
        tache.setProjet(this);
    }

    /**
     * Associe un membre au projet (et met à jour le côté inverse).
     */
    public void ajouterMembre(Membre membre) {
        if (!membres.contains(membre)) {
            membres.add(membre);
        }
        if (!membre.getProjets().contains(this)) {
            membre.getProjets().add(this);
        }
    }

    // ----------- toString -----------

    @Override
    public String toString() {
        return "Projet{" +
                "id=" + id +
                ", titre='" + titre + '\'' +
                ", client='" + client + '\'' +
                ", statut='" + statut + '\'' +
                ", budget=" + budget +
                '}';
    }
}
