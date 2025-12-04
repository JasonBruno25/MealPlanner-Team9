/*
 * Created by Jason Bruno Terceros on 2025.12.3
 * Copyright © 2025 Jason Bruno Terceros. All rights reserved.
 */
package edu.vt.EntityBeans;

import java.io.Serial;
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
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

/*
The @Entity annotation designates this class as a JPA Entity POJO class
representing the KrogerIngredient table in the MealDB database.
 */
@Entity

// Name of the database table represented
@Table(name = "KrogerIngredient")

@NamedQueries({
        @NamedQuery(name = "KrogerIngredient.findAll", query = "SELECT k FROM KrogerIngredient k")
        , @NamedQuery(name = "KrogerIngredient.findById", query = "SELECT k FROM KrogerIngredient k WHERE k.id = :id")
        , @NamedQuery(name = "KrogerIngredient.findByManufacturer", query = "SELECT k FROM KrogerIngredient k WHERE k.manufacturer = :manufacturer")
        , @NamedQuery(name = "KrogerIngredient.findByName", query = "SELECT k FROM KrogerIngredient k WHERE k.name = :name")
        , @NamedQuery(name = "KrogerIngredient.findByImageUrl", query = "SELECT k FROM KrogerIngredient k WHERE k.imageUrl = :imageUrl")
        , @NamedQuery(name = "KrogerIngredient.findByProductUrl", query = "SELECT k FROM KrogerIngredient k WHERE k.productUrl = :productUrl")
        , @NamedQuery(name = "KrogerIngredient.findByPrice", query = "SELECT k FROM KrogerIngredient k WHERE k.price = :price")
        , @NamedQuery(name = "KrogerIngredient.findByMealId", query = "SELECT k FROM KrogerIngredient k WHERE k.mealId = :mealId")
})

public class KrogerIngredient implements Serializable {

    /*
     *********************************************************************
     *   Instance variables representing the attributes (columns)        *
     *   of the KrogerIngredient table in the MealDB database.          *
     *********************************************************************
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
    @Size(min = 1, max = 64)
    @Column(name = "manufacturer")
    private String manufacturer;

    @Basic(optional = false)
    @NotNull
    @Size(min = 1, max = 64)
    @Column(name = "name")
    private String name;

    @Basic(optional = false)
    @NotNull
    @Size(min = 1, max = 512)
    @Column(name = "image_url")
    private String imageUrl;

    @Basic(optional = false)
    @NotNull
    @Size(min = 1, max = 512)
    @Column(name = "product_url")
    private String productUrl;

    @Basic(optional = false)
    @NotNull
    @Column(name = "price")
    private Double price;

    @Basic(optional = false)
    @NotNull
    @Column(name = "meal_id")
    private Integer mealId;

    //==================================================================
    // Class constructors for instantiating a KrogerIngredient entity object to
    // represent a row in the KrogerIngredient table in the MealDB database.
    //==================================================================
    // A constructor method is invoked to instantiate an object from the KrogerIngredient class
    public KrogerIngredient() {
    }

    public KrogerIngredient(Integer id) {
        this.id = id;
    }

    public KrogerIngredient(Integer id, String manufacturer, String name, String imageUrl, String productUrl, Double price, Integer mealId) {
        this.id = id;
        this.manufacturer = manufacturer;
        this.name = name;
        this.imageUrl = imageUrl;
        this.productUrl = productUrl;
        this.price = price;
        this.mealId = mealId;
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

    public String getManufacturer() {
        return manufacturer;
    }

    public void setManufacturer(String manufacturer) {
        this.manufacturer = manufacturer;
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

    public String getProductUrl() {
        return productUrl;
    }

    public void setProductUrl(String productUrl) {
        this.productUrl = productUrl;
    }

    public Double getPrice() {
        return price;
    }

    public void setPrice(Double price) {
        this.price = price;
    }

    public Integer getMealId() {
        return mealId;
    }

    public void setMealId(Integer mealId) {
        this.mealId = mealId;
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
     Checks if the KrogerIngredient object identified by 'object' is the same as the KrogerIngredient object identified by 'id'
     Parameter object = KrogerIngredient object identified by 'object'
     Returns True if the KrogerIngredient 'object' and 'id' are the same; otherwise, return False
     */
    @Override
    public boolean equals(Object object) {
        if (!(object instanceof KrogerIngredient other)) {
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