/*
 * Created by Jayden Stanfield and Osman Balci on 2025.12.02
 * Copyright © 2025 Osman Balci. All rights reserved.
 */
package edu.vt.FacadeBeans;

import edu.vt.EntityBeans.Meal;
import jakarta.ejb.Stateless;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;

@Stateless
public class MealFacade extends AbstractFacade<Meal> {

    // Replace the PU name with the one used in your project (same as BusinessFacade)
    @PersistenceContext(unitName = "Meal-Team9PU")
    private EntityManager em;

    @Override
    protected EntityManager getEntityManager() {
        return em;
    }

    public MealFacade() {
        super(Meal.class);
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
}
