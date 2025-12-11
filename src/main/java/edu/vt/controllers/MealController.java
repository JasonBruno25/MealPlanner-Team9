/*
 * Created by Jayden Stanfield, Jason Bruno Terceros, and Osman Balci on 2025.12.02
 * Copyright © 2025 Jayden Stanfield, Jason Bruno Terceros, and Osman Balci. All rights reserved.
 */
package edu.vt.controllers;

import edu.vt.EntityBeans.Meal;
import edu.vt.FacadeBeans.MealFacade;
import edu.vt.controllers.util.JsfUtil;
import edu.vt.controllers.util.JsfUtil.PersistAction;
import edu.vt.globals.Constants;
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
    /*
    ===============================
    Instance Variables (Properties)
    ===============================
     */
    private List<Meal> listOfPublicMeals = null;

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

    // For Search Type 4: Category Only
    private String categoryQ;

    // For Search Type 5: Area only
    private String areaQ;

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

    public String getCategoryQ() {
        return categoryQ;
    }

    public void setCategoryQ(String categoryQ) {
        this.categoryQ = categoryQ;
    }

    public String getAreaQ() {
        return areaQ;
    }

    public void setAreaQ(String areaQ) {
        this.areaQ = areaQ;
    }


    public List<Meal> getListOfPublicMeals() {

        listOfPublicMeals = mealFacade.findByUserId(Constants.PUBLIC_USER_ID);
        if (listOfPublicMeals != null) {
            listOfPublicMeals.sort(Comparator.comparing(Meal::getName));
        }

        return listOfPublicMeals;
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
        listOfKrogerIngredients = null;
    }

    public void create() {
        Integer uid;

        if (userController != null && userController.getSignedInUser() != null) {
            // Real user signed in
            uid = userController.getSignedInUser().getId();
        } else {
            // No user signed in → use public
            uid = Constants.PUBLIC_USER_ID;
        }

        selected.setUserId(uid);

        Methods.preserveMessages();
        persist(PersistAction.CREATE, "New meal is successfully created!");
        if (!JsfUtil.isValidationFailed()) {
            selected = null;
            listOfPublicMeals = null;
            listOfKrogerIngredients = null;
        }
    }

    public void addToKroger(){

    }

    public void createPublic() {
        selected.setUserId(Constants.PUBLIC_USER_ID);

        Methods.preserveMessages();
        persist(PersistAction.CREATE, "New meal is successfully created!");
        if (!JsfUtil.isValidationFailed()) {
            selected = null;
            listOfPublicMeals = null;
            listOfKrogerIngredients = null;
        }
    }

    public void update() {
        Methods.preserveMessages();
        persist(PersistAction.UPDATE, "Meal was Successfully Updated!");
        if (!JsfUtil.isValidationFailed()) {
            selected = null;
            listOfPublicMeals = null;
            listOfKrogerIngredients = null;
        }
    }

    public void destroy() {
        Methods.preserveMessages();
        persist(PersistAction.DELETE, "Meal was Successfully Deleted!");
        if (!JsfUtil.isValidationFailed()) {
            selected = null;
            listOfPublicMeals = null;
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
                        case "Category" -> searchItems = mealFacade.categoryQuery(searchString);
                        case "Area" -> searchItems = mealFacade.areaQuery(searchString);
                        default -> {
                        }
                    }
                }
                case 2 -> // Search Type 2: Name AND ingredients
                        searchItems = mealFacade.type2SearchQuery(mealNameQ, ingredientsQ);
                case 3 -> // Search Type 3: Ingredient type AND measures
                        searchItems = mealFacade.type3SearchQuery(ingredientTypeQ, measuresQ);
                case 4 -> // Search Type 4: Meal Name AND Area
                    searchItems = mealFacade.type4SearchQuery(mealNameQ, areaQ);
                case 5 -> // Search Type 5: Meal Name AND Category
                    searchItems = mealFacade.type5SearchQuery(mealNameQ, categoryQ);
                default -> Methods.showMessage("Fatal Error", "Search Type is Out of Range!", "");
            }

            if (searchItems != null) {
                searchItems.sort(Comparator.comparing(Meal::getName));
            }
        }
        return searchItems;
    }

    public String getIngredientsAndMeasures(Meal meal) {
        if (meal == null) {
            return "";
        }

        if (meal.getIngredients().isEmpty() || meal.getMeasures().isEmpty()) {
            return "";
        }

        String[] ingredients = meal.getIngredients().split(", ");
        String[] measures = meal.getMeasures().split(", ");

        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < ingredients.length && i < measures.length; i++) {
            sb.append(ingredients[i]);
            sb.append(" (");
            sb.append(measures[i]);
            sb.append("), ");
        }
        sb.delete(sb.length() - 2, sb.length());

        return sb.toString();
    }

    public String[] getInstructionStepsSimple() {
        if (selected == null || selected.getInstructions() == null) {
            return new String[0];
        }

        return selected.getInstructions().split("\\.");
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
                selected.getCategory(),
                selected.getArea(),
                selected.getInstructions(),
                selected.getImageUrl(),
                selected.getVideoUrl(),
                selected.getIngredients(),
                selected.getMeasures()
        );

        mealApiController.setPreviousPage("/userFavorites/List");
        mealApiController.setSelected(favoriteMeal);

        return mealApiController.buildGroceryListForSelectedMeal();
    }

    public void addToUserFavorites() {
        Methods.preserveMessages();

        if (selected == null) {
            Methods.showMessage("Information", "No Meal Selected!",
                    "Please select a meal from the list first.");
            return;
        }

        // User not signed in
        if (userController == null || userController.getSignedInUser() == null) {
            Methods.showMessage("Information", "Unable to Add!",
                    "To add a meal to your favorites, a user must have signed in!");
            return;
        }

        Integer userId;
        if (userController != null && userController.getSignedInUser() != null) {
            userId = userController.getSignedInUser().getId();
        } else {
            userId = Constants.PUBLIC_USER_ID;
        }

        Meal favorite = new Meal();
        favorite.setName(selected.getName());
        favorite.setImageUrl(selected.getImageUrl());
        favorite.setVideoUrl(selected.getVideoUrl());
        favorite.setInstructions(selected.getInstructions());
        favorite.setIngredients(selected.getIngredients());
        favorite.setMeasures(selected.getMeasures());
        favorite.setCategory(selected.getCategory());
        favorite.setArea(selected.getArea());
        favorite.setUserId(userId);

        try {
            mealFacade.create(favorite);
            Methods.showMessage("Information", "Added to My Favorites!",
                    selected.getName() + " was added to your favorites.");
        } catch (Exception e) {
            Methods.showMessage("Fatal Error", "Unable to Save Favorite!",
                    "An error occurred while saving your favorite meal.");
        }
    }

    public void addToPublicFavorites() {
        Methods.preserveMessages();

        if (selected == null) {
            Methods.showMessage("Information", "No Meal Selected!",
                    "Please select a meal from the list first.");
            return;
        }

        Meal favorite = new Meal();
        favorite.setName(selected.getName());
        favorite.setImageUrl(selected.getImageUrl());
        favorite.setVideoUrl(selected.getVideoUrl());
        favorite.setInstructions(selected.getInstructions());
        favorite.setIngredients(selected.getIngredients());
        favorite.setMeasures(selected.getMeasures());
        favorite.setCategory(selected.getCategory());
        favorite.setArea(selected.getArea());
        favorite.setUserId(Constants.PUBLIC_USER_ID);

        try {
            mealFacade.create(favorite);
            Methods.showMessage("Information", "Added to Public Favorites!",
                    selected.getName() + " was added to the public favorites list.");
        } catch (Exception e) {
            Methods.showMessage("Fatal Error", "Unable to Save Public Favorite!",
                    "An error occurred while saving the public favorite meal.");
        }
    }
}
