package ma.projet.beans;

import javax.persistence.*;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "membre")
public class Membre {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id")
    private int id;

    @Column(name = "nom", nullable = false, length = 100)
    private String nom;

    @Column(name = "role", length = 100)
    private String role;

    // Côté inverse de la relation ManyToMany (le propriétaire est Projet)
    @ManyToMany(mappedBy = "membres", fetch = FetchType.LAZY)
    private List<Projet> projets = new ArrayList<>();

    // ----------- Constructeurs -----------

    public Membre() {
    }

    public Membre(String nom, String role) {
        this.nom = nom;
        this.role = role;
    }

    // ----------- Getters / Setters -----------

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getNom() {
        return nom;
    }

    public void setNom(String nom) {
        this.nom = nom;
    }

    public String getRole() {
        return role;
    }

    public void setRole(String role) {
        this.role = role;
    }

    public List<Projet> getProjets() {
        return projets;
    }

    public void setProjets(List<Projet> projets) {
        this.projets = projets;
    }

    // ----------- toString -----------

    @Override
    public String toString() {
        return "Membre{" +
                "id=" + id +
                ", nom='" + nom + '\'' +
                ", role='" + role + '\'' +
                '}';
    }
}
