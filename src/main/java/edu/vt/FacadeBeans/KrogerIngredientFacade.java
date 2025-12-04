/*
 * Created by Jason Bruno Terceros on 2025.12.3
 * Copyright © 2025 Jason Bruno Terceros. All rights reserved.
 */

package edu.vt.FacadeBeans;
import edu.vt.EntityBeans.KrogerIngredient;

import java.util.List;
import jakarta.ejb.Stateless;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;

@Stateless
public class KrogerIngredientFacade extends AbstractFacade<KrogerIngredient> {

    @PersistenceContext(unitName = "Meal-Team9PU")
    private EntityManager entityManager;

    @Override
    protected EntityManager getEntityManager() {
        return entityManager;
    }

    public KrogerIngredientFacade() {
        super(KrogerIngredient.class);
    }

    /*
     ***************************
     *   Search Query Type 1   *
     ***************************
     * Search by category (manufacturer, name, or price) with search criteria
     */

    /*
    -----------------------------------
    Search Category: MANUFACTURER
    -----------------------------------
     */
    public List<KrogerIngredient> manufacturerQuery(String searchString) {
        searchString = "%" + searchString + "%";
        return getEntityManager().createQuery(
                        "SELECT k FROM KrogerIngredient k WHERE k.manufacturer LIKE :searchString")
                .setParameter("searchString", searchString)
                .getResultList();
    }

    /*
    -----------------------------------
    Search Category: NAME
    -----------------------------------
     */
    public List<KrogerIngredient> nameQuery(String searchString) {
        searchString = "%" + searchString + "%";
        return getEntityManager().createQuery(
                        "SELECT k FROM KrogerIngredient k WHERE k.name LIKE :searchString")
                .setParameter("searchString", searchString)
                .getResultList();
    }

    /*
    -----------------------------------
    Search Category: PRICE
    -----------------------------------
     */
    public List<KrogerIngredient> priceQuery(Double price) {
        // Search for ingredients with price exactly equal to (for exact price search)
        return getEntityManager().createQuery(
                        "SELECT k FROM KrogerIngredient k WHERE k.price = :price")
                .setParameter("price", price)
                .getResultList();
    }

    /*
    -----------------------------------
    Search Category: PRICE RANGE
    -----------------------------------
     */
    public List<KrogerIngredient> priceRangeQuery(Double minPrice, Double maxPrice) {
        return getEntityManager().createQuery(
                        "SELECT k FROM KrogerIngredient k WHERE k.price >= :minPrice AND k.price <= :maxPrice")
                .setParameter("minPrice", minPrice)
                .setParameter("maxPrice", maxPrice)
                .getResultList();
    }

    /*
     ***************************
     *   Search Query Type 2   *
     ***************************
     * Manufacturer contains manufacturerQ AND name contains nameQ
     */
    public List<KrogerIngredient> type2SearchQuery(String manufacturerQ, String nameQ) {
        manufacturerQ = "%" + manufacturerQ + "%";
        nameQ = "%" + nameQ + "%";

        return getEntityManager().createQuery(
                        "SELECT k FROM KrogerIngredient k WHERE k.manufacturer LIKE :manufacturerQ AND k.name LIKE :nameQ")
                .setParameter("manufacturerQ", manufacturerQ)
                .setParameter("nameQ", nameQ)
                .getResultList();
    }

    /*
     ***************************
     *   Search Query Type 3   *
     ***************************
     * Name contains nameQ AND price >= priceQ
     */
    public List<KrogerIngredient> type3SearchQuery(String nameQ, Double priceQ) {
        nameQ = "%" + nameQ + "%";

        return getEntityManager().createQuery(
                        "SELECT k FROM KrogerIngredient k WHERE k.name LIKE :nameQ AND k.price >= :priceQ")
                .setParameter("nameQ", nameQ)
                .setParameter("priceQ", priceQ)
                .getResultList();
    }

    /*
     ***************************
     *   Search Query Type 4   *
     ***************************
     * Manufacturer contains manufacturerQ AND price >= priceQ
     */
    public List<KrogerIngredient> type4SearchQuery(String manufacturerQ, Double priceQ) {
        manufacturerQ = "%" + manufacturerQ + "%";

        return getEntityManager().createQuery(
                        "SELECT k FROM KrogerIngredient k WHERE k.manufacturer LIKE :manufacturerQ AND k.price >= :priceQ")
                .setParameter("manufacturerQ", manufacturerQ)
                .setParameter("priceQ", priceQ)
                .getResultList();
    }

    /*
     ***************************
     *   Helper Methods        *
     ***************************
     */

    // Find ingredients by meal ID
    public List<KrogerIngredient> findByMealId(Integer mealId) {
        return getEntityManager().createQuery(
                        "SELECT k FROM KrogerIngredient k WHERE k.mealId = :mealId ORDER BY k.name")
                .setParameter("mealId", mealId)
                .getResultList();
    }

    // Get all ingredients
    public List<KrogerIngredient> findAllIngredients() {
        return getEntityManager().createQuery(
                        "SELECT k FROM KrogerIngredient k ORDER BY k.name")
                .getResultList();
    }

    // Get ingredients by manufacturer
    public List<KrogerIngredient> findByManufacturer(String manufacturer) {
        return getEntityManager().createQuery(
                        "SELECT k FROM KrogerIngredient k WHERE k.manufacturer = :manufacturer ORDER BY k.name")
                .setParameter("manufacturer", manufacturer)
                .getResultList();
    }
}