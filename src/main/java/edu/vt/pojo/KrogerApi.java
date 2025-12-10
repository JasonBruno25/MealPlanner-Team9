/*
 * Created by Osman Balci & David Villon on 2025.12.07
 * Copyright © 2025 Osman Balci & David Villon. All rights reserved.
 */
package edu.vt.pojo;

import java.io.Serializable;

public class KrogerApi implements Serializable {

    private String id;
    private String brand;
    private String name;
    private String imageUrl;
    private String productUrl;
    private String upc;
    private Double price;

    private Boolean instore;
    private Boolean shipToHome;
    private Boolean delivery;
    private Boolean curbside;

    private String stockLevel;

    public KrogerApi() {
    }

    public KrogerApi(String id, String brand, String name, String imageUrl, String productUrl, Double price) {
        this.id = id;
        this.brand = brand;
        this.name = name;
        this.imageUrl = imageUrl;
        this.productUrl = productUrl;
        this.price = price;
    }

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getBrand() {
        return brand;
    }

    public void setBrand(String brand) {
        this.brand = brand;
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

    public String getUpc() {
        return upc;
    }

    public void setUpc(String upc) {
        this.upc = upc;
    }

    public Double getPrice() {
        return price;
    }

    public void setPrice(Double price) {
        this.price = price;
    }

    public Boolean getInstore() {
        return instore;
    }

    public void setInstore(Boolean instore) {
        this.instore = instore;
    }

    public Boolean getShipToHome() {
        return shipToHome;
    }

    public void setShipToHome(Boolean shipToHome) {
        this.shipToHome = shipToHome;
    }

    public Boolean getDelivery() {
        return delivery;
    }

    public void setDelivery(Boolean delivery) {
        this.delivery = delivery;
    }

    public Boolean getCurbside() {
        return curbside;
    }

    public void setCurbside(Boolean curbside) {
        this.curbside = curbside;
    }

    public String getStockLevel() {
        return stockLevel;
    }

    public void setStockLevel(String stockLevel) {
        this.stockLevel = stockLevel;
    }
}
