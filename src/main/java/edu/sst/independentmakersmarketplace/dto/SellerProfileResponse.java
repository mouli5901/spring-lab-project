package edu.sst.independentmakersmarketplace.dto;

import java.util.HashSet;
import java.util.Set;

public class SellerProfileResponse {

    private Long id;
    private String shopName;
    private String email;
    private String description;
    private Set<String> tags = new HashSet<>();

    public SellerProfileResponse() {
    }

    public SellerProfileResponse(Long id, String shopName, String email, String description, Set<String> tags) {
        this.id = id;
        this.shopName = shopName;
        this.email = email;
        this.description = description;
        this.tags = tags != null ? tags : new HashSet<>();
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getShopName() {
        return shopName;
    }

    public void setShopName(String shopName) {
        this.shopName = shopName;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public Set<String> getTags() {
        return tags;
    }

    public void setTags(Set<String> tags) {
        this.tags = tags != null ? tags : new HashSet<>();
    }
}
