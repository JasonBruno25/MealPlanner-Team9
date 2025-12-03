/*
 * Created by Jayden Stanfield and Osman Balci on 2025.12.02
 * Copyright © 2025 Osman Balci. All rights reserved.
 */
package edu.vt.EntityBeans;

import java.io.Serializable;
import jakarta.persistence.Basic;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.NamedQueries;
import jakarta.persistence.NamedQuery;
import jakarta.persistence.Table;
import jakarta.validation.constraints.Size;

@Entity
@Table(name = "Meal")
@NamedQueries({
        @NamedQuery(name = "Meal.findAll", query = "SELECT m FROM Meal m"),
        @NamedQuery(name = "Meal.findById", query = "SELECT m FROM Meal m WHERE m.id = :id"),
        @NamedQuery(name = "Meal.findByName", query = "SELECT m FROM Meal m WHERE m.name = :name")
})
public class Meal implements Serializable {

    private static final long serialVersionUID = 1L;

    // ==========================
    //   Instance Variables
    // ==========================

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Basic(optional = false)
    @Column(name = "id")
    private Integer id;

    @Size(max = 128)
    @Column(name = "name")
    private String name;

    @Size(max = 512)
    @Column(name = "image_url")
    private String image_url;

    @Size(max = 512)
    @Column(name = "video_url")
    private String video_url;

    @Size(max = 1024)
    @Column(name = "ingredients")
    private String ingredients;

    @Size(max = 1024)
    @Column(name = "measures")
    private String measures;

    @Column(name = "user_id")
    private Integer user_id;

    // ==========================
    //   Constructors
    // ==========================

    public Meal() {
    }

    public Meal(Integer id) {
        this.id = id;
    }

    // ==========================
    //   Getter and Setter Methods
    // ==========================

    public Integer getId() {
        return id;
    }

    public void setId(Integer id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getImage_url() {
        return image_url;
    }

    public void setImage_url(String image_url) {
        this.image_url = image_url;
    }

    public String getVideo_url() {
        return video_url;
    }

    public void setVideo_url(String video_url) {
        this.video_url = video_url;
    }

    public String getIngredients() {
        return ingredients;
    }

    public void setIngredients(String ingredients) {
        this.ingredients = ingredients;
    }

    public String getMeasures() {
        return measures;
    }

    public void setMeasures(String measures) {
        this.measures = measures;
    }

    public Integer getUser_id() {
        return user_id;
    }

    public void setUser_id(Integer user_id) {
        this.user_id = user_id;
    }

    // ==========================
    //   Utility Methods
    // ==========================

    @Override
    public int hashCode() {
        int hash = 0;
        hash += (id != null ? id.hashCode() : 0);
        return hash;
    }

    @Override
    public boolean equals(Object object) {
        if (!(object instanceof Meal)) {
            return false;
        }
        Meal other = (Meal) object;
        if ((this.id == null && other.id != null) ||
                (this.id != null && !this.id.equals(other.id))) {
            return false;
        }
        return true;
    }

    @Override
    public String toString() {
        return "edu.vt.EntityBeans.Meal[ id=" + id + " ]";
    }
}
