package edu.sst.independentmakersmarketplace.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.util.LinkedHashSet;
import java.util.Set;

public class SellerProfileReplaceRequest {

    @NotBlank(message = "Shop name is required")
    @Size(min = 2, max = 100, message = "Shop name must be between 2 and 100 characters")
    private String shopName;

    @NotBlank(message = "Email is required")
    @Email(message = "Email must be a valid email address")
    @Size(max = 254, message = "Email must not exceed 254 characters")
    private String email;

    @NotBlank(message = "Description is required")
    @Size(min = 5, max = 1000, message = "Description must be between 5 and 1000 characters")
    private String description;

    @NotNull(message = "Tags collection is required")
    @Size(max = 10, message = "At most 10 tags are allowed")
    private Set<
            @NotBlank(message = "Tag must not be blank")
            @Size(min = 1, max = 40, message = "Tag must be between 1 and 40 characters")
            String> tags;

    public SellerProfileReplaceRequest() {
    }

    public SellerProfileReplaceRequest(String shopName, String email, String description, Set<String> tags) {
        setShopName(shopName);
        setEmail(email);
        setDescription(description);
        setTags(tags);
    }

    public String getShopName() {
        return shopName;
    }

    public void setShopName(String shopName) {
        this.shopName = shopName != null ? shopName.trim() : null;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email != null ? email.trim() : null;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description != null ? description.trim() : null;
    }

    public Set<String> getTags() {
        return tags;
    }

    public void setTags(Set<String> tags) {
        if (tags == null) {
            this.tags = null;
            return;
        }
        Set<String> trimmed = new LinkedHashSet<>();
        for (String tag : tags) {
            trimmed.add(tag != null ? tag.trim() : null);
        }
        this.tags = trimmed;
    }
}
