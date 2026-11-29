package com.example.visionlensai;

public class User {
    public int id;
    public String name;
    public String email;
    public String password;
    public String country;
    public String accountType;
    public String profileImageUri;
    public boolean newsletter;
    public boolean keepLoggedIn;

    public User() {
    }

    public User(String name, String email, String country, String accountType, String profileImageUri, boolean newsletter, boolean keepLoggedIn) {
        this.name = name;
        this.email = email;
        this.country = country;
        this.accountType = accountType;
        this.profileImageUri = profileImageUri;
        this.newsletter = newsletter;
        this.keepLoggedIn = keepLoggedIn;
    }

    public User(int id, String name, String email, String password, String country, String accountType, String profileImageUri, boolean newsletter, boolean keepLoggedIn) {
        this.id = id;
        this.name = name;
        this.email = email;
        this.password = password;
        this.country = country;
        this.accountType = accountType;
        this.profileImageUri = profileImageUri;
        this.newsletter = newsletter;
        this.keepLoggedIn = keepLoggedIn;
    }
}
