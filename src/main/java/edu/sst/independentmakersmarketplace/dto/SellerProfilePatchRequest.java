package edu.sst.independentmakersmarketplace.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

import java.util.Set;

public class SellerProfilePatchRequest {

    @Pattern(regexp = ".*\\S.*", message = "Shop name must not be blank")
    @Size(max = 100, message = "Shop name must not exceed 100 characters")
    private String shopName;

    @Email(message = "Email must be valid")
    @Pattern(regexp = ".*\\S.*", message = "Email must not be blank")
    private String email;

    @Pattern(regexp = ".*\\S.*", message = "Description must not be blank")
    @Size(max = 1000, message = "Description must not exceed 1000 characters")
    private String description;

    private Set<String> tags;

    public SellerProfilePatchRequest() {
    }

    public SellerProfilePatchRequest(String shopName, String email, String description, Set<String> tags) {
        this.shopName = shopName;
        this.email = email;
        this.description = description;
        this.tags = tags;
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
        this.tags = tags;
    }
}
