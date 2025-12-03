/*
 * Created by Jayden Stanfield and Osman Balci on 2025.12.02
 * Copyright © 2025 Osman Balci. All rights reserved.
 */
package edu.vt.controllers;

import edu.vt.EntityBeans.Meal;
import edu.vt.FacadeBeans.MealFacade;
import edu.vt.controllers.util.JsfUtil;
import edu.vt.controllers.util.JsfUtil.PersistAction;
import jakarta.ejb.EJB;
import jakarta.ejb.EJBException;
import jakarta.enterprise.context.SessionScoped;
import jakarta.inject.Named;

import java.io.Serializable;
import java.util.Comparator;
import java.util.List;
import java.util.logging.Level;
import java.util.logging.Logger;

@Named("mealController")
@SessionScoped
public class MealController implements Serializable {

    /*
    ===============================
    Instance Variables (Properties)
    ===============================
     */
    private List<Meal> listOfMeals = null;
    private Meal selected;

    @EJB
    private MealFacade mealFacade;

    /*
    =========================
    Getter and Setter Methods
    =========================
     */
    public List<Meal> getListOfMeals() {
        if (listOfMeals == null) {
            listOfMeals = mealFacade.findAll();

            // Sort listOfMeals by name in alphabetical order
            listOfMeals.sort(Comparator.comparing(Meal::getName));
        }
        return listOfMeals;
    }

    public Meal getSelected() {
        return selected;
    }

    public void setSelected(Meal selected) {
        this.selected = selected;
    }

    /*
    ================
    Instance Methods
    ================
     */

    /*
     **************************************
     *   Unselect Selected Meal Object    *
     **************************************
     */
    public void unselect() {
        selected = null;
    }

    /*
     *************************************
     *   Cancel and Display List.xhtml   *
     *************************************
     */
    public String cancel() {
        // Unselect previously selected meal object if any
        selected = null;
        return "/meal/List?faces-redirect=true";
    }

    /*
     *****************************
     *   Prepare to Create Meal  *
     *****************************
     */
    public Meal prepareCreate() {
        selected = new Meal();
        return selected;
    }

    public void create() {
        persist(PersistAction.CREATE, "New meal is successfully created!");
        if (!JsfUtil.isValidationFailed()) {
            selected = null;
            listOfMeals = null;   // invalidate to re-query
        }
    }

    public void update() {
        persist(PersistAction.UPDATE, "Meal is successfully updated!");
        if (!JsfUtil.isValidationFailed()) {
            selected = null;
            listOfMeals = null;
        }
    }

    public void destroy() {
        persist(PersistAction.DELETE, "Meal is successfully deleted!");
        if (!JsfUtil.isValidationFailed()) {
            selected = null;
            listOfMeals = null;
        }
    }

    /* ===== Persist dispatcher (CREATE / UPDATE / DELETE) ===== */
    private void persist(PersistAction persistAction, String successMessage) {
        if (selected != null) {
            try {
                if (persistAction != PersistAction.DELETE) {
                    mealFacade.edit(selected);      // CREATE or UPDATE
                } else {
                    mealFacade.remove(selected);    // DELETE
                }
                JsfUtil.addSuccessMessage(successMessage);
            } catch (EJBException ex) {
                String msg = "";
                Throwable cause = ex.getCause();
                if (cause != null) {
                    msg = cause.getLocalizedMessage();
                }
                if (!msg.isEmpty()) {
                    JsfUtil.addErrorMessage(msg);
                } else {
                    JsfUtil.addErrorMessage(ex, "A persistence error occurred.");
                }
            } catch (Exception ex) {
                Logger.getLogger(this.getClass().getName()).log(Level.SEVERE, null, ex);
                JsfUtil.addErrorMessage(ex, "A persistence error occurred.");
            }
        }
    }
}
