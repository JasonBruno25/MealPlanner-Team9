/*
 * Created by Jayden Stanfield, Jason Bruno Terceros, and Osman Balci on 2025.12.02
 * Copyright © 2025 Jayden Stanfield, Jason Bruno Terceros, and Osman Balci. All rights reserved.
 */
package edu.vt.EntityBeans;

import java.io.Serial;
import java.io.Serializable;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

/*
The @Entity annotation designates this class as a JPA Entity POJO class
representing the Meal table in the MealDB database.
 */
@Entity

// Name of the database table represented
@Table(name = "Meal")

@NamedQueries({
        @NamedQuery(name = "Meal.findAll", query = "SELECT m FROM Meal m")
        , @NamedQuery(name = "Meal.findById", query = "SELECT m FROM Meal m WHERE m.id = :id")
        , @NamedQuery(name = "Meal.findByName", query = "SELECT m FROM Meal m WHERE m.name = :name")
        , @NamedQuery(name = "Meal.findByImageUrl", query = "SELECT m FROM Meal m WHERE m.imageUrl = :imageUrl")
        , @NamedQuery(name = "Meal.findByVideoUrl", query = "SELECT m FROM Meal m WHERE m.videoUrl = :videoUrl")
        , @NamedQuery(name = "Meal.findByInstructions", query = "SELECT m FROM Meal m WHERE m.instructions = :instrutions")
        , @NamedQuery(name = "Meal.findByIngredients", query = "SELECT m FROM Meal m WHERE m.ingredients = :ingredients")
        , @NamedQuery(name = "Meal.findByMeasures", query = "SELECT m FROM Meal m WHERE m.measures = :measures")
        , @NamedQuery(name = "Meal.findByCategory", query = "SELECT m FROM Meal m WHERE m.category = :category")
        , @NamedQuery(name = "Meal.findByArea", query = "SELECT m FROM Meal m WHERE m.area = :area")
        , @NamedQuery(name = "Meal.findByUserId", query = "SELECT m FROM Meal m WHERE m.userId = :userId")
        , @NamedQuery(name = "Meal.getRandomByUserId", query = "SELECT m FROM Meal m WHERE m.userId = :userId ORDER BY FUNCTION('RAND')")
        , @NamedQuery(name = "Meal.getRandomPublic", query = "SELECT m FROM Meal m WHERE m.userId = 0 ORDER BY FUNCTION('RAND')")
})
public class Meal implements Serializable {

    /*
     **************************************************************
     *   Instance variables representing the attributes (columns) *
     *   of the Meal table in the MealDB database.                *
     **************************************************************
     */
    @Serial
    private static final long serialVersionUID = 1L;

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Basic(optional = false)
    @Column(name = "id")
    private Integer id;

    @Basic(optional = false)
    @NotNull
    @Size(min = 1, max = 128)
    @Column(name = "name")
    private String name;

    @Basic(optional = false)
    @Size(max = 2048)
    @Column(name = "image_url")
    private String imageUrl;

    @Basic(optional = false)
    @Size(max = 2048)
    @Column(name = "video_url")
    private String videoUrl;

    @Basic(optional = false)
    @NotNull
    @Size(min = 1, max = 4096)
    @Column(name = "instructions")
    private String instructions;

    @Basic(optional = false)
    @NotNull
    @Size(min = 1, max = 1024)
    @Column(name = "ingredients")
    private String ingredients;

    @Basic(optional = false)
    @NotNull
    @Size(min = 1, max = 1024)
    @Column(name = "measures")
    private String measures;

    @Basic(optional = false)
    @NotNull
    @Size(min = 1, max = 128)
    @Column(name = "category")
    private String category;

    @Basic(optional = false)
    @NotNull
    @Size(min = 1, max = 128)
    @Column(name = "area")
    private String area;

    @Basic(optional = false)
    @NotNull
    @Column(name = "user_id")
    private Integer userId;

    public Meal() {
    }

    public Meal(Integer id) {
        this.id = id;
    }

    public Meal(Integer id, String name, String imageUrl, String videoUrl,
                String ingredients, String measures, String category, String area, Integer userId) {
        this.id = id;
        this.name = name;
        this.imageUrl = imageUrl;
        this.videoUrl = videoUrl;
        this.ingredients = ingredients;
        this.measures = measures;
        this.category = category;
        this.area = area;
        this.userId = userId;
    }

    /*
     *********************************
     *   Getter and Setter Methods   *
     *********************************
     */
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

    public String getImageUrl() {
        return imageUrl;
    }

    public void setImageUrl(String imageUrl) {
        this.imageUrl = imageUrl;
    }

    public String getVideoUrl() {
        return videoUrl;
    }

    public void setVideoUrl(String videoUrl) {
        this.videoUrl = videoUrl;
    }

    public String getInstructions() {
        return instructions;
    }

    public void setInstructions(String instructions) {
        this.instructions = instructions;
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

    public String getCategory() {
        return category;
    }

    public void setCategory(String category) {
        this.category = category;
    }

    public String getArea() {
        return area;
    }

    public void setArea(String area) {
        this.area = area;
    }

    public Integer getUserId() {
        return userId;
    }

    public void setUserId(Integer userId) {
        this.userId = userId;
    }

    /*
     ****************************************
     *   Instance Methods Used Internally   *
     ****************************************
     */

    // Generate and return a hash code value for the object with database primary key id
    @Override
    public int hashCode() {
        int hash = 0;
        hash += (id != null ? id.hashCode() : 0);
        return hash;
    }

    /*
     Checks if the Meal object identified by 'object' is the same as the Meal object identified by 'id'
     Parameter object = Meal object identified by 'object'
     Returns True if the Meal 'object' and 'id' are the same; otherwise, return False
     */
    @Override
    public boolean equals(Object object) {
        if (!(object instanceof Meal other)) {
            return false;
        }
        return (this.id != null || other.id == null) && (this.id == null || this.id.equals(other.id));
    }

    // Return String representation of database primary key id
    @Override
    public String toString() {
        return id.toString();
    }
}