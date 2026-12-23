package edu.sst.independentmakersmarketplace.dto;

import jakarta.validation.constraints.AssertTrue;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

import java.util.LinkedHashSet;
import java.util.Set;

public class ProductPatchRequest {

    @Size(min = 2, max = 100, message = "Product name must be between 2 and 100 characters")
    private String name;

    @Size(min = 5, max = 1000, message = "Description must be between 5 and 1000 characters")
    private String description;

    @Size(max = 10, message = "At most 10 tags are allowed")
    private Set<
            @NotBlank(message = "Tag must not be blank")
            @Size(min = 1, max = 40, message = "Tag must be between 1 and 40 characters")
            String> tags;

    @Positive(message = "Owner ID must be positive")
    private Long ownerId;

    private boolean nameProvided = false;
    private boolean descriptionProvided = false;
    private boolean tagsProvided = false;
    private boolean ownerIdProvided = false;

    public ProductPatchRequest() {
    }

    public ProductPatchRequest(String name, String description, Set<String> tags, Long ownerId) {
        setName(name);
        setDescription(description);
        setTags(tags);
        setOwnerId(ownerId);
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.nameProvided = true;
        this.name = name != null ? name.trim() : null;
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

    public Long getOwnerId() {
        return ownerId;
    }

    public void setOwnerId(Long ownerId) {
        this.ownerIdProvided = true;
        this.ownerId = ownerId;
    }

    public boolean isNameProvided() {
        return nameProvided;
    }

    public boolean isDescriptionProvided() {
        return descriptionProvided;
    }

    public boolean isTagsProvided() {
        return tagsProvided;
    }

    public boolean isOwnerIdProvided() {
        return ownerIdProvided;
    }

    @AssertTrue(message = "Product name must not be null when provided")
    public boolean isNameValidWhenProvided() {
        return !nameProvided || name != null;
    }

    @AssertTrue(message = "Description must not be null when provided")
    public boolean isDescriptionValidWhenProvided() {
        return !descriptionProvided || description != null;
    }

    @AssertTrue(message = "Tags must not be null when provided")
    public boolean isTagsValidWhenProvided() {
        return !tagsProvided || tags != null;
    }

    @AssertTrue(message = "Owner ID must not be null when provided")
    public boolean isOwnerIdValidWhenProvided() {
        return !ownerIdProvided || ownerId != null;
    }
}
