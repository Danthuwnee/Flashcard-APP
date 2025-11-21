package com.example.englishfalshcard.Model;


public class Achievement {
    private String id; // ID of the achievement, cannot be null
    private String name; // Name of the achievement
    private String imageUrl; // URL of the achievement image

    // Constructor
    public Achievement( String id, String name, String imageUrl) {
        this.id = id;
        this.name = name;
        this.imageUrl = imageUrl;
    }
    // Getters and Setters
    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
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
}

