/*
 * Created by Jayden Stanfield, Jason Bruno Terceros, and Osman Balci on 2025.12.02
 * Copyright © 2025 Jayden Stanfield, Jason Bruno Terceros, and Osman Balci. All rights reserved.
 */
package edu.vt.controllers;

import edu.vt.EntityBeans.Meal;
import edu.vt.FacadeBeans.MealFacade;
import edu.vt.controllers.util.JsfUtil;
import edu.vt.controllers.util.JsfUtil.PersistAction;
import edu.vt.globals.Methods;
import edu.vt.pojo.MealApi;
import jakarta.enterprise.context.SessionScoped;
import jakarta.inject.Inject;
import jakarta.inject.Named;

import edu.vt.EntityBeans.KrogerIngredient;
import edu.vt.FacadeBeans.KrogerIngredientFacade;

import java.io.Serializable;
import java.util.Comparator;
import java.util.List;
import java.util.logging.Level;
import java.util.logging.Logger;

import jakarta.ejb.EJB;
import jakarta.ejb.EJBException;

import java.util.ArrayList;

@Named("mealController")
@SessionScoped
public class MealController implements Serializable {

    private static final int GUEST_USER_ID = 2; //user: Guest123 password: Guest123!
    /*
    ===============================
    Instance Variables (Properties)
    ===============================
     */
    private List<Meal> listOfMeals = null;
    private List<KrogerIngredient> listOfKrogerIngredients = null;
    private List<Meal> searchItems = null;
    private Meal selected;

    // For Search Type 1: Category search
    private String searchCategory;
    private String searchString;

    // For Search Type 2: Name AND ingredients
    private String mealNameQ;
    private String ingredientsQ;

    // For Search Type 3: Ingredient AND measures
    private String ingredientTypeQ;
    private String measuresQ;

    // Search type (1, 2, or 3)
    private Integer searchType;

    @EJB
    private MealFacade mealFacade;

    @EJB
    private KrogerIngredientFacade krogerIngredientFacade;

    @Inject
    private UserController userController;

    @Inject
    private MealApiController mealApiController;

    /*
    =========================
    Getter and Setter Methods
    =========================
     */
    public MealController() {
        selected = new Meal();
    }

    // Getters and Setters
    public String getSearchCategory() {
        return searchCategory;
    }

    public void setSearchCategory(String searchCategory) {
        this.searchCategory = searchCategory;
    }

    public String getSearchString() {
        return searchString;
    }

    public void setSearchString(String searchString) {
        this.searchString = searchString;
    }

    public String getMealNameQ() {
        return mealNameQ;
    }

    public void setMealNameQ(String mealNameQ) {
        this.mealNameQ = mealNameQ;
    }

    public String getIngredientsQ() {
        return ingredientsQ;
    }

    public void setIngredientsQ(String ingredientsQ) {
        this.ingredientsQ = ingredientsQ;
    }

    public String getIngredientTypeQ() {
        return ingredientTypeQ;
    }

    public void setIngredientTypeQ(String ingredientTypeQ) {
        this.ingredientTypeQ = ingredientTypeQ;
    }

    public String getMeasuresQ() {
        return measuresQ;
    }

    public void setMeasuresQ(String measuresQ) {
        this.measuresQ = measuresQ;
    }

    public Meal getSelected() {
        return selected;
    }

    public void setSelected(Meal selected) {
        this.selected = selected;
        listOfKrogerIngredients = null;
    }

    public List<Meal> getListOfMeals() {
        if (listOfMeals == null) {
            listOfMeals = mealFacade.findAllMeals();
            if (listOfMeals != null) {
                listOfMeals.sort(Comparator.comparing(Meal::getName));
            }
        }
        return listOfMeals;
    }

    public List<KrogerIngredient> getListOfKrogerIngredients() {
        if (selected != null && listOfKrogerIngredients == null) {
            listOfKrogerIngredients = krogerIngredientFacade.findByMealId(selected.getId());
            if (listOfKrogerIngredients != null) {
                listOfKrogerIngredients.sort(Comparator.comparing(KrogerIngredient::getName));
            }
        }
        return listOfKrogerIngredients;
    }

    //List of meals favorited by the signed-in user
    public List<Meal> getListOfFavoriteMealsForCurrentUser() {
        // No signed-in user, return empty list
        if (userController == null || userController.getSignedInUser() == null) {
            return new ArrayList<>();
        }

        Integer uid = userController.getSignedInUser().getId();
        List<Meal> favorites = mealFacade.findByUserId(uid);

        if (favorites != null) {
            favorites.sort(Comparator.comparing(Meal::getName));
        }

        return favorites;
    }

    public String toEmbedUrl(String url) {
        if (url == null) {
            return "";
        }

        int startIndex = url.indexOf("v=");
        if (startIndex == -1) {
            return "";
        }
        startIndex += 2;

        return "https://www.youtube.com/embed/" + url.substring(startIndex);
    }


    /*
    ================
    Instance Methods
    ================
     */
    public void unselect() {
        selected = null;
        listOfKrogerIngredients = null;
    }

    public String cancel() {
        // Unselect previously selected meal object if any
        unselect();
        return "/mealDataTable/List?faces-redirect=true";
    }

    public void prepareCreate() {
        selected = new Meal();
        selected.setInstructions("lorem ipsum");
        selected.setCategory("afdgdhgfjghkhjk");
        selected.setArea("Earth");
        listOfKrogerIngredients = null;
    }

    public void create() {
        Integer uid;

        if (userController != null && userController.getSignedInUser() != null) {
            // Real user signed in
            uid = userController.getSignedInUser().getId();
        } else {
            // No user signed in → use Guest (id = 2)
            uid = GUEST_USER_ID;
        }

        selected.setUserId(uid);

        Methods.preserveMessages();
        persist(PersistAction.CREATE, "New meal is successfully created!");
        if (!JsfUtil.isValidationFailed()) {
            selected = null;
            listOfMeals = null;
            listOfKrogerIngredients = null;
        }
    }

    public void update() {
        Methods.preserveMessages();
        persist(PersistAction.UPDATE, "Meal was Successfully Updated!");
        if (!JsfUtil.isValidationFailed()) {
            selected = null;
            listOfMeals = null;
            listOfKrogerIngredients = null;
        }
    }

    public void destroy() {
        Methods.preserveMessages();
        persist(PersistAction.DELETE, "Meal was Successfully Deleted!");
        if (!JsfUtil.isValidationFailed()) {
            selected = null;
            listOfMeals = null;
            listOfKrogerIngredients = null;
        }
    }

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
                    JsfUtil.addErrorMessage(ex, "A Persistence Error Occurred!");
                }
            } catch (Exception ex) {
                Logger.getLogger(this.getClass().getName()).log(Level.SEVERE, null, ex);
                JsfUtil.addErrorMessage(ex, "A Persistence Error Occurred!");
            }
        }
    }

    // Search methods
    public String search(Integer type) {
        searchType = type;
        selected = null;
        listOfKrogerIngredients = null;
        searchItems = null;
        return "/databaseSearch/SearchMealResults?faces-redirect=true";
    }

    public List<Meal> getSearchItems() {
        if (searchItems == null) {
            switch (searchType) {
                case 1 -> { // Search Type 1: Category search
                    switch (searchCategory) {
                        case "Meal Name" -> searchItems = mealFacade.nameQuery(searchString);
                        case "Ingredients" -> searchItems = mealFacade.ingredientsQuery(searchString);
                        default -> {
                        }
                    }
                }
                case 2 -> // Search Type 2: Name AND ingredients
                        searchItems = mealFacade.type2SearchQuery(mealNameQ, ingredientsQ);
                case 3 -> // Search Type 3: Ingredient type AND measures
                        searchItems = mealFacade.type3SearchQuery(ingredientTypeQ, measuresQ);
                default -> Methods.showMessage("Fatal Error", "Search Type is Out of Range!", "");
            }

            if (searchItems != null) {
                searchItems.sort(Comparator.comparing(Meal::getName));
            }
        }
        return searchItems;
    }

    // Helper method for total price calculation
    public Double getTotalIngredientPrice() {
        if (selected != null && listOfKrogerIngredients != null) {
            return listOfKrogerIngredients.stream()
                    .mapToDouble(KrogerIngredient::getPrice)
                    .sum();
        }
        return 0.0;
    }

    public String buildGroceryListForFavoriteMeal() {
        Methods.preserveMessages();

        if (selected == null) {
            Methods.showMessage("Information", "No Favorite Selected!",
                    "Please select a meal from your favorites first.");
            return "";
        }

        MealApi favoriteMeal = new MealApi(
                null,
                selected.getName(),
                null,                         // category (not stored for favorites)
                null,                          // area
                null,                          // instructions
                selected.getImageUrl(),
                selected.getVideoUrl(),
                selected.getIngredients(),
                selected.getMeasures()
        );

        mealApiController.setSelected(favoriteMeal);

        return mealApiController.buildGroceryListForSelectedMeal();
    }

}
