/*
 * Created by Jayden Stanfield, Jason Bruno Terceros, and Osman Balci on 2025.12.02
 * Copyright © 2025 Jayden Stanfield, Jason Bruno Terceros, and Osman Balci. All rights reserved.
 */
package edu.vt.FacadeBeans;

import edu.vt.EntityBeans.Meal;

import java.util.List;

import edu.vt.EntityBeans.User;
import jakarta.ejb.EJBTransactionRolledbackException;
import jakarta.ejb.Stateless;
import jakarta.persistence.EntityManager;
import jakarta.persistence.NoResultException;
import jakarta.persistence.PersistenceContext;
import jakarta.transaction.TransactionalException;
import jakarta.validation.constraints.Null;

@Stateless
public class MealFacade extends AbstractFacade<Meal> {

    @PersistenceContext(unitName = "Meal-Team9PU")
    private EntityManager entityManager;

    public MealFacade() {
        super(Meal.class);
    }

    @Override
    protected EntityManager getEntityManager() {
        return entityManager;
    }

    // Optional: convenience method similar to BusinessFacade.findByName()
    public Meal findByName(String name) {
        try {
            return (Meal) getEntityManager()
                    .createNamedQuery("Meal.findByName")
                    .setParameter("name", name)
                    .getSingleResult();
        } catch (Exception e) {
            // No result or non-unique result => return null for "not found"
            return null;
        }
    }

    /*
     ***************************
     *   Search Query Type 1   *
     ***************************
     * Search by category (name or ingredients) with search string
     */

    /*
    -------------------------
    Search Category: MEAL NAME
    -------------------------
     */
    public List<Meal> nameQuery(String searchString) {
        searchString = "%" + searchString + "%";
        return getEntityManager().createQuery(
                        "SELECT m FROM Meal m WHERE m.name LIKE :searchString")
                .setParameter("searchString", searchString)
                .getResultList();
    }

    /*
    ------------------------------
    Search Category: INGREDIENTS
    ------------------------------
     */
    public List<Meal> ingredientsQuery(String searchString) {
        searchString = "%" + searchString + "%";
        return getEntityManager().createQuery(
                        "SELECT m FROM Meal m WHERE m.ingredients LIKE :searchString")
                .setParameter("searchString", searchString)
                .getResultList();
    }

    /*
    ------------------------------
    Search Category: CATEGORY
    ------------------------------
    */
    public List<Meal> categoryQuery(String searchString) {
        searchString = "%" + searchString + "%";
        return getEntityManager().createQuery(
                        "SELECT m FROM Meal m WHERE m.category LIKE :searchString")
                .setParameter("searchString", searchString)
                .getResultList();
    }

    /*
    ------------------------------
    Search Category: AREA
    ------------------------------
    */
    public List<Meal> areaQuery(String searchString) {
        searchString = "%" + searchString + "%";
        return getEntityManager().createQuery(
                        "SELECT m FROM Meal m WHERE m.area LIKE :searchString")
                .setParameter("searchString", searchString)
                .getResultList();
    }

    /*
     ***************************
     *   Search Query Type 2   *
     ***************************
     * Meal name contains mealNameQ AND ingredients contain ingredientsQ
     */
    public List<Meal> type2SearchQuery(String mealNameQ, String ingredientsQ) {
        mealNameQ = "%" + mealNameQ + "%";
        ingredientsQ = "%" + ingredientsQ + "%";

        return getEntityManager().createQuery(
                        "SELECT m FROM Meal m WHERE m.name LIKE :mealNameQ AND m.ingredients LIKE :ingredientsQ")
                .setParameter("mealNameQ", mealNameQ)
                .setParameter("ingredientsQ", ingredientsQ)
                .getResultList();
    }

    /*
     ***************************
     *   Search Query Type 3   *
     ***************************
     * Ingredient type contains ingredientQ AND measures >= measuresQ
     * Note: This assumes measures is stored as a string, so we need to parse it
     * You might need to adjust this based on how measures are stored
     */
    public List<Meal> type3SearchQuery(String ingredientQ, String measuresQ) {
        ingredientQ = "%" + ingredientQ + "%";

        // For simplicity, searching for meals where measures contains the measuresQ
        // You might need a more complex query if measures are structured differently
        measuresQ = "%" + measuresQ + "%";

        return getEntityManager().createQuery(
                        "SELECT m FROM Meal m WHERE m.ingredients LIKE :ingredientQ AND m.measures LIKE :measuresQ")
                .setParameter("ingredientQ", ingredientQ)
                .setParameter("measuresQ", measuresQ)
                .getResultList();
    }

    /*
     ***************************
     *   Search Query Type 4   *
     ***************************
     * Meal name contains mealName AND area contains areaQ
     */
    public List<Meal> type4SearchQuery(String mealNameQ, String areaQ) {
        mealNameQ = "%" + mealNameQ + "%";
        areaQ = "%" + areaQ + "%";

        return getEntityManager().createQuery(
                        "SELECT m FROM Meal m WHERE m.name LIKE :mealNameQ AND m.area LIKE :areaQ")
                .setParameter("mealNameQ", mealNameQ)
                .setParameter("areaQ", areaQ)
                .getResultList();
    }

    /*
     ***************************
     *   Search Query Type 5   *
     ***************************
     * Meal name contains mealName AND category contains categoryQ
     */
    public List<Meal> type5SearchQuery(String mealNameQ, String categoryQ) {
        mealNameQ = "%" + mealNameQ + "%";
        categoryQ = "%" + categoryQ + "%";

        return getEntityManager().createQuery(
                        "SELECT m FROM Meal m WHERE m.name LIKE :mealNameQ AND m.category LIKE :categoryQ")
                .setParameter("mealNameQ", mealNameQ)
                .setParameter("categoryQ", categoryQ)
                .getResultList();
    }



    /*
     ***************************
     *   Helper Methods        *
     ***************************
     */

    // Find meals by user ID
    public List<Meal> findByUserId(Integer userId) {
        return getEntityManager().createQuery(
                        "SELECT m FROM Meal m WHERE m.userId = :userId")
                .setParameter("userId", userId)
                .getResultList();
    }

    // Get all meals
    public List<Meal> findAllMeals() {
        return getEntityManager().createQuery(
                        "SELECT m FROM Meal m ORDER BY m.name")
                .getResultList();
    }

    public Meal getRandomByUser(Integer userId) {
        try {
            return (Meal) getEntityManager().createNamedQuery("Meal.getRandomByUserId")
                    .setParameter("userId", userId)
                    .setMaxResults(1)
                    .getSingleResult();
        } catch (NoResultException e) {
            // Not found
            return null;
        }
    }

    public Meal getRandomPublic() {
        try {
            return (Meal) getEntityManager().createNamedQuery("Meal.getRandomPublic")
                    .setMaxResults(1)
                    .getSingleResult();
        } catch (NoResultException e) {
            // Not found
            return null;
        }
    }
}