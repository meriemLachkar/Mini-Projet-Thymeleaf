package ma.projet.beans;

import javax.persistence.*;
import java.util.Date;

@Entity
@Table(name = "tache")
public class Tache {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id")
    private int id;

    @Column(name = "libelle", nullable = false, length = 200)
    private String libelle;

    @Column(name = "priorite", length = 50)
    private String priorite;

    @Column(name = "statut", length = 50)
    private String statut;

    @Temporal(TemporalType.DATE)
    @Column(name = "echeance")
    private Date echeance;

    // Une tâche appartient à un seul projet
    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "projet_id", nullable = false)
    private Projet projet;

    // ----------- Constructeurs -----------

    public Tache() {
    }

    public Tache(String libelle, String priorite, String statut, Date echeance) {
        this.libelle = libelle;
        this.priorite = priorite;
        this.statut = statut;
        this.echeance = echeance;
    }

    public Tache(String libelle, String priorite, String statut, Date echeance, Projet projet) {
        this.libelle = libelle;
        this.priorite = priorite;
        this.statut = statut;
        this.echeance = echeance;
        this.projet = projet;
    }

    // ----------- Getters / Setters -----------

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getLibelle() {
        return libelle;
    }

    public void setLibelle(String libelle) {
        this.libelle = libelle;
    }

    public String getPriorite() {
        return priorite;
    }

    public void setPriorite(String priorite) {
        this.priorite = priorite;
    }

    public String getStatut() {
        return statut;
    }

    public void setStatut(String statut) {
        this.statut = statut;
    }

    public Date getEcheance() {
        return echeance;
    }

    public void setEcheance(Date echeance) {
        this.echeance = echeance;
    }

    public Projet getProjet() {
        return projet;
    }

    public void setProjet(Projet projet) {
        this.projet = projet;
    }

    // ----------- toString -----------

    @Override
    public String toString() {
        return "Tache{" +
                "id=" + id +
                ", libelle='" + libelle + '\'' +
                ", priorite='" + priorite + '\'' +
                ", statut='" + statut + '\'' +
                ", echeance=" + echeance +
                ", projet=" + (projet != null ? projet.getTitre() : "Aucun") +
                '}';
    }
}
