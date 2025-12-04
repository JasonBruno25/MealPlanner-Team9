/*
 * Created by Jason Bruno Terceros on 2025.12.3
 * Copyright © 2025 Jason Bruno Terceros. All rights reserved.
 */
package edu.vt.controllers;

import edu.vt.EntityBeans.KrogerIngredient;
import edu.vt.FacadeBeans.KrogerIngredientFacade;
import edu.vt.globals.Methods;

import java.io.Serializable;
import java.util.Comparator;
import java.util.List;

import jakarta.ejb.EJB;
import jakarta.inject.Named;
import jakarta.enterprise.context.SessionScoped;

@Named("krogerIngredientController")
@SessionScoped
public class KrogerIngredientController implements Serializable {

    // For Search Type 1: Category search
    private String searchCategory;
    private String searchString;
    private Double priceSearch; // For price category search

    // For Search Type 2: Manufacturer AND name
    private String manufacturerQ;
    private String ingredientNameQ;

    // For Search Type 3: Name AND price >=
    private String nameQ;
    private Double priceQ;

    // For Search Type 4: Manufacturer AND price >=
    private String manufacturerPriceQ;
    private Double minPriceQ;

    // Search type (1, 2, 3, or 4)
    private Integer searchType;

    @EJB
    private KrogerIngredientFacade krogerIngredientFacade;

    private List<KrogerIngredient> listOfKrogerIngredients = null;
    private List<KrogerIngredient> searchItems = null;
    private KrogerIngredient selected;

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

    public Double getPriceSearch() {
        return priceSearch;
    }

    public void setPriceSearch(Double priceSearch) {
        this.priceSearch = priceSearch;
    }

    public String getManufacturerQ() {
        return manufacturerQ;
    }

    public void setManufacturerQ(String manufacturerQ) {
        this.manufacturerQ = manufacturerQ;
    }

    public String getIngredientNameQ() {
        return ingredientNameQ;
    }

    public void setIngredientNameQ(String ingredientNameQ) {
        this.ingredientNameQ = ingredientNameQ;
    }

    public String getNameQ() {
        return nameQ;
    }

    public void setNameQ(String nameQ) {
        this.nameQ = nameQ;
    }

    public Double getPriceQ() {
        return priceQ;
    }

    public void setPriceQ(Double priceQ) {
        this.priceQ = priceQ;
    }

    public String getManufacturerPriceQ() {
        return manufacturerPriceQ;
    }

    public void setManufacturerPriceQ(String manufacturerPriceQ) {
        this.manufacturerPriceQ = manufacturerPriceQ;
    }

    public Double getMinPriceQ() {
        return minPriceQ;
    }

    public void setMinPriceQ(Double minPriceQ) {
        this.minPriceQ = minPriceQ;
    }

    public KrogerIngredient getSelected() {
        return selected;
    }

    public void setSelected(KrogerIngredient selected) {
        this.selected = selected;
    }

    // Basic methods
    public void unselect() {
        selected = null;
    }

    public List<KrogerIngredient> getListOfKrogerIngredients() {
        if (listOfKrogerIngredients == null) {
            listOfKrogerIngredients = krogerIngredientFacade.findAllIngredients();
            if (listOfKrogerIngredients != null) {
                listOfKrogerIngredients.sort(Comparator.comparing(KrogerIngredient::getName));
            }
        }
        return listOfKrogerIngredients;
    }

    // Search methods
    public String search(Integer type) {
        searchType = type;
        selected = null;
        searchItems = null;
        return "/databaseSearch/SearchKrogerResults?faces-redirect=true";
    }

    public List<KrogerIngredient> getSearchItems() {
        if (searchItems == null) {
            switch (searchType) {
                case 1 -> { // Search Type 1: Category search
                    switch (searchCategory) {
                        case "Manufacturer" -> searchItems = krogerIngredientFacade.manufacturerQuery(searchString);
                        case "Name" -> searchItems = krogerIngredientFacade.nameQuery(searchString);
                        case "Price" -> {
                            // For price search, we need exact match or we can do a range
                            try {
                                Double price = Double.valueOf(searchString.trim());
                                searchItems = krogerIngredientFacade.priceQuery(price);
                            } catch (NumberFormatException e) {
                                Methods.showMessage("Search Error",
                                        "Price must be a number.", "");
                            }
                        }
                        default -> {
                        }
                    }
                }
                case 2 -> // Search Type 2: Manufacturer AND name
                        searchItems = krogerIngredientFacade.type2SearchQuery(manufacturerQ, ingredientNameQ);
                case 3 -> // Search Type 3: Name AND price >=
                        searchItems = krogerIngredientFacade.type3SearchQuery(nameQ, priceQ);
                case 4 -> // Search Type 4: Manufacturer AND price >=
                        searchItems = krogerIngredientFacade.type4SearchQuery(manufacturerPriceQ, minPriceQ);
                default -> Methods.showMessage("Fatal Error", "Search Type is Out of Range!", "");
            }

            if (searchItems != null) {
                searchItems.sort(Comparator.comparing(KrogerIngredient::getName));
            }
        }
        return searchItems;
    }
}