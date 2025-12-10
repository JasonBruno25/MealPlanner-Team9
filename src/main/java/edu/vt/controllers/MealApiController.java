package edu.vt.controllers;

import edu.vt.globals.Constants;
import edu.vt.globals.Methods;
import edu.vt.pojo.MealApi;
import jakarta.enterprise.context.SessionScoped;
import jakarta.inject.Named;
import org.primefaces.shaded.json.JSONArray;
import org.primefaces.shaded.json.JSONObject;

import java.io.IOException;
import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;

import jakarta.inject.Inject;
import edu.vt.pojo.KrogerApi;
import edu.vt.EntityBeans.Meal;
import edu.vt.FacadeBeans.MealFacade;
import jakarta.ejb.EJB;

@SessionScoped
@Named("mealApiController")
public class MealApiController implements Serializable {
    private final String[] listOfCategories = Constants.MEAL_CATEGORIES;
    private final String[] listOfAreas = Constants.MEAL_AREAS;
    @Inject
    private KrogerApiController krogerApiController;
    private List<MealApi> listOfMealsFound;
    private MealApi selected;
    private String searchName;
    private String searchCategory;
    private String searchArea;

    private String previousPage = "";

    @EJB
    private MealFacade mealFacade;

    @Inject
    private UserController userController;

    public String[] getListOfCategories() {
        return listOfCategories;
    }

    public String[] getListOfAreas() {
        return listOfAreas;
    }

    public List<MealApi> getListOfMealsFound() {
        return listOfMealsFound;
    }

    public void setListOfMealsFound(List<MealApi> listOfMealsFound) {
        this.listOfMealsFound = listOfMealsFound;
    }

    public MealApi getSelected() {
        return selected;
    }

    public void setSelected(MealApi selected) {
        this.selected = selected;
    }

    public String getSearchName() {
        return searchName;
    }

    public void setSearchName(String searchName) {
        this.searchName = searchName;
    }

    public String getSearchCategory() {
        return searchCategory;
    }

    public void setSearchCategory(String searchCategory) {
        this.searchCategory = searchCategory;
    }

    public String getSearchArea() {
        return searchArea;
    }

    public void setSearchArea(String searchArea) {
        this.searchArea = searchArea;
    }

    public String getPreviousPage() {
        return previousPage;
    }

    public void setPreviousPage(String previousPage) {
        this.previousPage = previousPage;
    }

    public void unselect() {
        selected = null;
    }

    public String getIngredientsAndMeasures(MealApi meal) {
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

    public String[] getInstructionStepsSimple() {
        if (selected == null || selected.getInstructions() == null) {
            return new String[0];
        }

        return selected.getInstructions().split("\\.");
    }

    public String performSearch(Integer searchType) {
        selected = null;
        listOfMealsFound = new ArrayList<>();

        String searchApiUrl = "https://themealdb.com/api/json/v1/1/";

        switch (searchType) {
            case 1:
                searchName = searchName.replaceAll(" ", "%20");
                searchName = searchName.toLowerCase();
                searchApiUrl += "search.php?s=" + searchName;
                break;
            case 2:
                searchCategory = searchCategory.replaceAll(" ", "%20");
                searchCategory = searchCategory.toLowerCase();
                searchApiUrl += "filter.php?c=" + searchCategory;
                break;
            case 3:
                searchArea = searchArea.replaceAll(" ", "%20");
                searchArea = searchArea.toLowerCase();
                searchApiUrl += "filter.php?a=" + searchArea;
        }

        String id;
        String name;
        String category;
        String area;
        String instructions;
        String imageUrl;
        String videoUrl;
        String ingredients;
        String measures;

        Methods.preserveMessages();

        try {
            String searchResultsJsonData = "";

            try {
                searchResultsJsonData = Methods.readUrlContent(searchApiUrl);
            } catch (Exception e) {
                Methods.showMessage("Information", "Api Unreachable!",
                        "Unable to obtain data from API URL " + searchApiUrl);
            }

            JSONObject searchResultsJsonObject = new JSONObject(searchResultsJsonData);
            JSONArray jsonArray = searchResultsJsonObject.getJSONArray("meals");

            if (jsonArray.isEmpty()) throw new IOException("IOException Occured");

            int index = 0;
            while (jsonArray.length() > index) {
                JSONObject mealJsonObject = jsonArray.getJSONObject(index);

                id = mealJsonObject.optString("idMeal", "");

                if (searchType != 1) {
                    if (id.isEmpty()) {
                        index++;
                        continue;
                    }

                    String idApiUrl = "https://themealdb.com/api/json/v1/1/lookup.php?i=" + id;
                    String idResultJsonData = "";

                    try {
                        idResultJsonData = Methods.readUrlContent(idApiUrl);
                    } catch (Exception e) {
                        Methods.showMessage("Information", "API Unreachable!",
                                "Unable to obtain data from API URL " + idApiUrl);
                    }

                    JSONObject idResultJsonObject = new JSONObject(idResultJsonData);
                    JSONArray idJsonArray = idResultJsonObject.getJSONArray("meals");

                    if (idJsonArray.isEmpty()) {
                        index++;
                        continue;
                    }

                    mealJsonObject = idJsonArray.getJSONObject(0);
                }

                name = mealJsonObject.optString("strMeal", "");
                category = mealJsonObject.optString("strCategory", "");
                area = mealJsonObject.optString("strArea", "");
                imageUrl = mealJsonObject.optString("strMealThumb", "");
                videoUrl = mealJsonObject.optString("strYoutube", "");
                instructions = mealJsonObject.optString("strInstructions", "");

                ingredients = "";
                measures = "";

                for (int i = 0; i < 16; i++) {
                    String ingredient = mealJsonObject.optString("strIngredient" + i, "");
                    if (!ingredient.trim().isEmpty()) {
                        ingredients += ingredient.trim() + ", ";
                    }
                    String measure = mealJsonObject.optString("strMeasure" + i, "");
                    if (!measure.trim().isEmpty()) {
                        measures += measure.trim() + ", ";
                    }
                }

                // Drop the last two characters ", "
                String lastTwo = ingredients.substring(ingredients.length() - 2);
                if (lastTwo.equals(", ")) {
                    ingredients = ingredients.substring(0, ingredients.length() - 2);
                }

                // Drop the last two characters ", "
                lastTwo = measures.substring(measures.length() - 2);
                if (lastTwo.equals(", ")) {
                    measures = measures.substring(0, measures.length() - 2);
                }

                MealApi mealFound = new MealApi(id, name, category, area, instructions, imageUrl, videoUrl, ingredients, measures);
                listOfMealsFound.add(mealFound);
                index++;
            }
        } catch (IOException e) {
            Methods.showMessage("Information", "Unrecognized Search Query!",
                    "The Meal DB API provides no data for the search query entered!");

            return "/apiSearch/MealApiSearch?faces-redirect=true";
        }

        searchName = null;
        searchCategory = null;
        searchArea = null;

        return "/apiSearch/MealApiSearchResults?faces-redirect=true";
    }

    public void addToUserFavorites() {
        Methods.preserveMessages();

        if (selected == null) {
            Methods.showMessage("Information", "No Meal Selected!",
                    "Please select a meal from the list first.");
            return;
        }

        Integer userId = userController.getSignedInUser().getId();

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

    public String buildGroceryListFromSearch() {
        previousPage = "/apiSearch/MealApiSearchResults";
        return buildGroceryListForSelectedMeal();
    }

    public String buildGroceryListForSelectedMeal() {
        buildGroceryListInternal();

        return "/groceryList/GroceryListResults.xhtml?faces-redirect=true";
    }

    private void buildGroceryListInternal() {
        if (selected == null) {
            return;
        }

        krogerApiController.unselect();
        krogerApiController.setListOfProductsFound(new ArrayList<>());

        String ingredientsStr = selected.getIngredients();
        if (ingredientsStr == null || ingredientsStr.isBlank()) {
            return;
        }

        String[] ingredients = ingredientsStr.split(",\\s*");

        try {
            String accessToken = krogerApiController.getKrogerAccessToken();
            String locationId = krogerApiController.getUserLocationId();
            if (locationId == null || locationId.isBlank()) {
                locationId = Constants.KROGER_DEFAULT_LOCATION_ID;
            }

            for (String ingredientName : ingredients) {
                if (ingredientName == null || ingredientName.isBlank()) {
                    continue;
                }

                try {
                    KrogerApi product =
                            krogerApiController.findBestProductForIngredient(
                                    ingredientName, accessToken, locationId);
                    if (product != null) {
                        krogerApiController.getListOfProductsFound().add(product);
                    }
                } catch (Exception e) {
                    Methods.showMessage("Warning", "Ingredient Skipped",
                            "An error occurred while searching for: " + ingredientName + ". It was skipped in the grocery list.");
                }
            }
        } catch (Exception e) {
            Methods.showMessage("Fatal Error", "Grocery List Error",
                    "An error occurred while building your grocery list. Please try again later.");
        }
    }


    public void updateStoreAndRebuildGroceryList() {
        krogerApiController.updateUserStoreFromCoordinates();
        buildGroceryListInternal();
    }
}
