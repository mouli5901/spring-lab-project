package edu.sst.independentmakersmarketplace.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

import java.util.LinkedHashSet;
import java.util.Set;

public class ProductReplaceRequest {

    @NotBlank(message = "Product name is required")
    @Size(min = 2, max = 100, message = "Product name must be between 2 and 100 characters")
    private String name;

    @NotBlank(message = "Description is required")
    @Size(min = 5, max = 1000, message = "Description must be between 5 and 1000 characters")
    private String description;

    @NotNull(message = "Tags collection is required")
    @Size(max = 10, message = "At most 10 tags are allowed")
    private Set<
            @NotBlank(message = "Tag must not be blank")
            @Size(min = 1, max = 40, message = "Tag must be between 1 and 40 characters")
            String> tags;

    @NotNull(message = "Owner ID is required")
    @Positive(message = "Owner ID must be positive")
    private Long ownerId;

    public ProductReplaceRequest() {
    }

    public ProductReplaceRequest(String name, String description, Set<String> tags, Long ownerId) {
        setName(name);
        setDescription(description);
        setTags(tags);
        this.ownerId = ownerId;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name != null ? name.trim() : null;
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

    public Long getOwnerId() {
        return ownerId;
    }

    public void setOwnerId(Long ownerId) {
        this.ownerId = ownerId;
    }
}
