package edu.sst.independentmakersmarketplace.dto;

import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

import java.util.Set;

public class ProductPatchRequest {

    @Pattern(regexp = ".*\\S.*", message = "Product name must not be blank")
    @Size(max = 150, message = "Product name must not exceed 150 characters")
    private String name;

    @Pattern(regexp = ".*\\S.*", message = "Description must not be blank")
    @Size(max = 1000, message = "Description must not exceed 1000 characters")
    private String description;

    private Set<String> tags;

    private Long ownerId;

    public ProductPatchRequest() {
    }

    public ProductPatchRequest(String name, String description, Set<String> tags, Long ownerId) {
        this.name = name;
        this.description = description;
        this.tags = tags;
        this.ownerId = ownerId;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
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

    public Long getOwnerId() {
        return ownerId;
    }

    public void setOwnerId(Long ownerId) {
        this.ownerId = ownerId;
    }
}
