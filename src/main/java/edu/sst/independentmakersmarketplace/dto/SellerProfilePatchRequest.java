package edu.sst.independentmakersmarketplace.dto;

import jakarta.validation.constraints.AssertTrue;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

import java.util.LinkedHashSet;
import java.util.Set;

public class SellerProfilePatchRequest {

    @Size(min = 2, max = 100, message = "Shop name must be between 2 and 100 characters")
    private String shopName;

    @Email(message = "Email must be a valid email address")
    @Pattern(regexp = ".*\\S.*", message = "Email must not be blank")
    @Size(max = 254, message = "Email must not exceed 254 characters")
    private String email;

    @Size(min = 5, max = 1000, message = "Description must be between 5 and 1000 characters")
    private String description;

    @Size(max = 10, message = "At most 10 tags are allowed")
    private Set<
            @NotBlank(message = "Tag must not be blank")
            @Size(min = 1, max = 40, message = "Tag must be between 1 and 40 characters")
            String> tags;

    private boolean shopNameProvided = false;
    private boolean emailProvided = false;
    private boolean descriptionProvided = false;
    private boolean tagsProvided = false;

    public SellerProfilePatchRequest() {
    }

    public SellerProfilePatchRequest(String shopName, String email, String description, Set<String> tags) {
        setShopName(shopName);
        setEmail(email);
        setDescription(description);
        setTags(tags);
    }

    public String getShopName() {
        return shopName;
    }

    public void setShopName(String shopName) {
        this.shopNameProvided = true;
        this.shopName = shopName != null ? shopName.trim() : null;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.emailProvided = true;
        this.email = email != null ? email.trim() : null;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.descriptionProvided = true;
        this.description = description != null ? description.trim() : null;
    }

    public Set<String> getTags() {
        return tags;
    }

    public void setTags(Set<String> tags) {
        this.tagsProvided = true;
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

    public boolean isShopNameProvided() {
        return shopNameProvided;
    }

    public boolean isEmailProvided() {
        return emailProvided;
    }

    public boolean isDescriptionProvided() {
        return descriptionProvided;
    }

    public boolean isTagsProvided() {
        return tagsProvided;
    }

    @AssertTrue(message = "Shop name must not be null when provided")
    public boolean isShopNameValidWhenProvided() {
        return !shopNameProvided || shopName != null;
    }

    @AssertTrue(message = "Email must not be null when provided")
    public boolean isEmailValidWhenProvided() {
        return !emailProvided || email != null;
    }

    @AssertTrue(message = "Description must not be null when provided")
    public boolean isDescriptionValidWhenProvided() {
        return !descriptionProvided || description != null;
    }

    @AssertTrue(message = "Tags must not be null when provided")
    public boolean isTagsValidWhenProvided() {
        return !tagsProvided || tags != null;
    }
}
