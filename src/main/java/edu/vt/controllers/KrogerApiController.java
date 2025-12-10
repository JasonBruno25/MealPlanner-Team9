/*
 * Created by Osman Balci & David Villon on 2025.12.07
 * Copyright © 2025 Osman Balci & David Villon. All rights reserved.
 */

package edu.vt.controllers;

import edu.vt.globals.Constants;
import edu.vt.globals.Methods;
import edu.vt.pojo.KrogerApi;
import jakarta.enterprise.context.SessionScoped;
import jakarta.inject.Named;
import org.primefaces.shaded.json.JSONArray;
import org.primefaces.shaded.json.JSONObject;

import java.io.Serializable;
import java.io.IOException;
import java.net.HttpURLConnection;
import java.net.URL;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Base64;
import java.util.Comparator;
import java.util.List;

import jakarta.faces.context.FacesContext;
import jakarta.servlet.http.HttpServletRequest;

@SessionScoped
@Named("krogerApiController")

public class KrogerApiController implements Serializable {

    /*
     ***************************************
     *   Instance Variables (Properties)   *
     ***************************************
     */
    // Ingredient/search term
    private String ingredientQuery = "";

    // Kroger store location
    private String locationQuery;

    private KrogerApi selected;
    private List<KrogerApi> listOfProductsFound = null;

    // User-selected Kroger location
    private String userLocationId;

    // Browser geolocation
    private Double latitude;
    private Double longitude;

    private String selectedStoreName;
    private String selectedStoreAddress;

    /*
     *********************************
     *   Getter and Setter Methods   *
     *********************************
     */
    public String getIngredientQuery() {
        return ingredientQuery;
    }

    public void setIngredientQuery(String ingredientQuery) {
        this.ingredientQuery = ingredientQuery;
    }

    public String getLocationQuery() {
        return locationQuery;
    }

    public void setLocationQuery(String locationQuery) {
        this.locationQuery = locationQuery;
    }

    public KrogerApi getSelected() {
        return selected;
    }

    public void setSelected(KrogerApi selected) {
        this.selected = selected;
    }

    public String getUserLocationId() {
        return userLocationId;
    }

    public void setUserLocationId(String userLocationId) {
        this.userLocationId = userLocationId;
    }

    public Double getLatitude() {
        return latitude;
    }

    public void setLatitude(Double latitude) {
        this.latitude = latitude;
    }

    public Double getLongitude() {
        return longitude;
    }

    public void setLongitude(Double longitude) {
        this.longitude = longitude;
    }

    public String getSelectedStoreName() {
        return selectedStoreName;
    }

    public String getSelectedStoreAddress() {
        return selectedStoreAddress;
    }

    public List<KrogerApi> getListOfProductsFound() {
        return listOfProductsFound;
    }

    public void setListOfProductsFound(List<KrogerApi> listOfProductsFound) {
        this.listOfProductsFound = listOfProductsFound;
    }

    /*
     ************************
     *   Instance Methods   *
     ************************
     */
    public void unselect() {
        selected = null;
    }

    /*
     * Helper method to obtain the OAuth2 access token using Basic auth.
     */
    public String getKrogerAccessToken() throws Exception {

        URL url = new URL(Constants.KROGER_TOKEN_URL);
        HttpURLConnection conn = (HttpURLConnection) url.openConnection();

        conn.setRequestMethod("POST");
        conn.setRequestProperty("Content-Type", "application/x-www-form-urlencoded");

        String clientPair = Constants.KROGER_CLIENT_ID + ":" + Constants.KROGER_CLIENT_SECRET;
        String basicBase64 = Base64.getEncoder().encodeToString(clientPair.getBytes(StandardCharsets.UTF_8));
        conn.setRequestProperty("Authorization", "Basic " + basicBase64);

        conn.setDoOutput(true);
        String body = "grant_type=client_credentials" + "&scope=" + URLEncoder.encode(Constants.KROGER_SCOPE, StandardCharsets.UTF_8);

        conn.getOutputStream().write(body.getBytes(StandardCharsets.UTF_8));

        int responseCode = conn.getResponseCode();
        if (responseCode != 200) {
            throw new IOException("Failed to get Kroger access token. HTTP code: " + responseCode);
        }

        String json = Methods.getUrlContent(conn);
        JSONObject tokenObj = new JSONObject(json);

        return tokenObj.getString("access_token");
    }

    public KrogerApi findBestProductForIngredient(String ingredientName, String accessToken, String locationId) throws Exception {
        String rawTerm = ingredientName.trim();
        String encodedTerm = URLEncoder.encode(rawTerm, StandardCharsets.UTF_8);

        if (locationId == null || locationId.isBlank()) {
            if (userLocationId != null && !userLocationId.isBlank()) {
                locationId = userLocationId;
            } else {
                locationId = Constants.KROGER_DEFAULT_LOCATION_ID;
            }
        }

        String searchApiUrl = Constants.KROGER_API_BASE +
                "/products?filter.term=" + encodedTerm +
                "&filter.locationId=" + locationId +
                "&filter.limit=5";

        URL url = new URL(searchApiUrl);
        HttpURLConnection connection = (HttpURLConnection) url.openConnection();
        connection.setRequestProperty("content-type", "application/json");
        connection.setRequestProperty("authorization", "Bearer " + accessToken);
        connection.setRequestMethod("GET");
        connection.setDoInput(true);
        connection.connect();

        int responseCode = connection.getResponseCode();
        if (responseCode != 200) {
            return null;
        }

        String searchResultsJsonData = Methods.getUrlContent(connection);
        JSONObject searchResultsJsonObject = new JSONObject(searchResultsJsonData);
        if (searchResultsJsonObject.isEmpty()) {
            return null;
        }

        JSONArray productsJsonArray = searchResultsJsonObject.optJSONArray("data");
        if (productsJsonArray == null || productsJsonArray.length() == 0) {
            return null;
        }

        JSONObject productJsonObject = productsJsonArray.getJSONObject(0);
        return parseProduct(productJsonObject, ingredientName);
    }


    private KrogerApi parseProduct(JSONObject productJsonObject, String fallbackQuery) {
        String id = productJsonObject.optString("productId", "");
        String brand = productJsonObject.optString("brand", "");
        String name = productJsonObject.optString("description", "");

        String imageUrl = extractImage(productJsonObject);
        Double price = extractPrice(productJsonObject);

        Boolean instore = null;
        Boolean shipToHome = null;
        Boolean delivery = null;
        Boolean curbside = null;
        String stockLevel = null;

        String upc = productJsonObject.optString("upc", null);

        JSONArray items = productJsonObject.optJSONArray("items");
        if (items != null && items.length() > 0) {
            JSONObject firstItem = items.getJSONObject(0);

            if (upc == null || upc.isBlank()) {
                upc = firstItem.optString("upc", null);
            }

            // fulfillment object
            JSONObject fulfillment = firstItem.optJSONObject("fulfillment");
            if (fulfillment != null) {
                if (fulfillment.has("instore")) {
                    instore = fulfillment.optBoolean("instore", false);
                } else {
                    instore = fulfillment.optBoolean("inStore", false);
                }

                if (fulfillment.has("shiptohome")) {
                    shipToHome = fulfillment.optBoolean("shiptohome", false);
                } else {
                    shipToHome = fulfillment.optBoolean("shipToHome", false);
                }

                delivery = fulfillment.optBoolean("delivery", false);
                curbside = fulfillment.optBoolean("curbside", false);
            }


            // inventory object
            JSONObject inventory = firstItem.optJSONObject("inventory");
            if (inventory != null) {
                stockLevel = inventory.optString("stockLevel", null);
            }
        }

        // Product URL: send user to Kroger search page for the product name
        String productUrl;

        // use productPageURI directly
        String productPageUri = productJsonObject.optString("productPageURI", null);
        if (productPageUri != null && !productPageUri.isBlank()) {
            productUrl = "https://www.kroger.com" + productPageUri;
        } else {
            String queryForUrl = (name != null && !name.isBlank()) ? name : fallbackQuery;
            String encodedForUrl = URLEncoder.encode(queryForUrl != null ? queryForUrl : "", StandardCharsets.UTF_8
            );
            productUrl = "https://www.kroger.com/search?query=" + encodedForUrl;
        }

        KrogerApi product = new KrogerApi(id, brand, name, imageUrl, productUrl, price);
        product.setInstore(instore);
        product.setShipToHome(shipToHome);
        product.setDelivery(delivery);
        product.setCurbside(curbside);
        product.setStockLevel(stockLevel);
        product.setUpc(upc);

        return product;
    }

    private String extractImage(JSONObject product) {
        JSONArray images = product.optJSONArray("images");
        if (images == null || images.length() == 0) return "";

        JSONArray sizes = images.getJSONObject(0).optJSONArray("sizes");
        if (sizes == null || sizes.length() == 0) return "";

        return sizes.getJSONObject(sizes.length() - 1).optString("url", "");
    }

    private Double extractPrice(JSONObject product) {
        JSONArray items = product.optJSONArray("items");
        if (items == null || items.length() == 0) {
            return null;
        }

        JSONObject firstItem = items.getJSONObject(0);

        JSONObject priceObj = firstItem.optJSONObject("price");
        if (priceObj == null) {
            priceObj = firstItem.optJSONObject("nationalPrice");
        }
        if (priceObj == null) {
            return null;
        }

        double promo = priceObj.optDouble("promo", Double.NaN);
        if (!Double.isNaN(promo)) {
            return promo;
        }

        double regular = priceObj.optDouble("regular", Double.NaN);
        if (!Double.isNaN(regular)) {
            return regular;
        }

        return null;
    }

    private void populateSelectedStoreInfo(JSONObject location) {

        selectedStoreName = location.getString("name");

        JSONObject address = location.getJSONObject("address");

        String line1 = address.optString("addressLine1");
        String city = address.optString("city");
        String state = address.optString("state");
        String zip = address.optString("zipCode");

        selectedStoreAddress = line1 + ", " + city + ", " + state + " " + zip;

    }


    private String findNearestLocationId(double lat, double lon) throws Exception {
        String accessToken = getKrogerAccessToken();

        String latLong = URLEncoder.encode(lat + "," + lon, StandardCharsets.UTF_8);

        String apiUrl = Constants.KROGER_API_BASE +
                "/locations?filter.latLong.near=" + latLong +
                "&filter.radiusInMiles=25&filter.limit=10";

        URL url = new URL(apiUrl);
        HttpURLConnection connection = (HttpURLConnection) url.openConnection();

        connection.setRequestProperty("content-type", "application/json");
        connection.setRequestProperty("authorization", "Bearer " + accessToken);
        connection.setUseCaches(false);
        connection.setDoInput(true);
        connection.setDoOutput(false);
        connection.setRequestMethod("GET");
        connection.connect();

        int responseCode = connection.getResponseCode();
        if (responseCode != 200) {
            return null;
        }

        String json = Methods.getUrlContent(connection);
        JSONObject obj = new JSONObject(json);

        JSONArray data = obj.optJSONArray("data");
        if (data == null || data.length() == 0) {
            return null;
        }

        // Take the first store as nearest
        JSONObject firstLocation = data.getJSONObject(0);
        populateSelectedStoreInfo(firstLocation);

        String locationId = firstLocation.optString("locationId", null);

        return locationId;
    }


    public void updateUserStoreFromCoordinates() {
        if (latitude == null || longitude == null) {
            Methods.showMessage("Information", "Location Not Available!",
                    "Please allow location access in your browser and try again.");
            return;
        }

        try {
            String nearestId = findNearestLocationId(latitude, longitude);
            if (nearestId != null) {
                userLocationId = nearestId;
                Methods.showMessage("Information", "Store Updated",
                        "Your nearest Kroger store has been selected.");
            } else {
                Methods.showMessage("Information", "No Store Found!",
                        "We could not find a Kroger near your location.");
            }
        } catch (Exception ex) {
            Methods.showMessage("Fatal Error", "Kroger Locations API Error!",
                    "See: " + ex.getMessage());
        }
    }

    public int getTotalIngredients() {
        if (listOfProductsFound == null) {
            return 0;
        }
        return listOfProductsFound.size();
    }

    public double getEstimatedTotal() {
        double total = 0.0;

        if (listOfProductsFound != null) {
            for (KrogerApi product : listOfProductsFound) {
                if (product != null && product.getPrice() != null) {
                    total += product.getPrice();
                }
            }
        }

        return total;
    }
}
