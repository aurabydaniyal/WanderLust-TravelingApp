package com.example.visionlensai;

public class Product {
    private int id;
    private String title;
    private String country;
    private String continent;
    private String duration;
    private String price;
    private String description;
    private int imageResId;
    private String imageResName;
    private String imageUri;
    private String mapUrl;
    private int totalSeats;

    public Product(String title, String country, String continent, String duration, String price, String description, int imageResId, String mapUrl) {
        this(0, title, country, continent, duration, price, description, imageResId, "", "", mapUrl, 50);
    }

    public Product(int id, String title, String country, String continent, String duration, String price,
                   String description, int imageResId, String imageResName, String imageUri, String mapUrl, int totalSeats) {
        this.id = id;
        this.title = title;
        this.country = country;
        this.continent = continent;
        this.duration = duration;
        this.price = price;
        this.description = description;
        this.imageResId = imageResId;
        this.imageResName = imageResName != null ? imageResName : "";
        this.imageUri = imageUri != null ? imageUri : "";
        this.mapUrl = mapUrl != null ? mapUrl : "https://maps.google.com";
        this.totalSeats = totalSeats > 0 ? totalSeats : 50;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getCountry() {
        return country;
    }

    public void setCountry(String country) {
        this.country = country;
    }

    public String getContinent() {
        return continent;
    }

    public void setContinent(String continent) {
        this.continent = continent;
    }

    public String getDuration() {
        return duration;
    }

    public void setDuration(String duration) {
        this.duration = duration;
    }

    public String getPrice() {
        return price;
    }

    public void setPrice(String price) {
        this.price = price;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public int getImageResId() {
        return imageResId;
    }

    public void setImageResId(int imageResId) {
        this.imageResId = imageResId;
    }

    public String getImageResName() {
        return imageResName;
    }

    public void setImageResName(String imageResName) {
        this.imageResName = imageResName;
    }

    public String getImageUri() {
        return imageUri;
    }

    public void setImageUri(String imageUri) {
        this.imageUri = imageUri;
    }

    public String getMapUrl() {
        return mapUrl;
    }

    public void setMapUrl(String mapUrl) {
        this.mapUrl = mapUrl;
    }

    public int getTotalSeats() {
        return totalSeats;
    }

    public void setTotalSeats(int totalSeats) {
        this.totalSeats = totalSeats;
    }
}
