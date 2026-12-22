package edu.sst.independentmakersmarketplace.service;

import edu.sst.independentmakersmarketplace.dto.ProductCreateRequest;
import edu.sst.independentmakersmarketplace.dto.ProductPatchRequest;
import edu.sst.independentmakersmarketplace.dto.ProductReplaceRequest;
import edu.sst.independentmakersmarketplace.dto.ProductResponse;
import edu.sst.independentmakersmarketplace.entity.Product;
import edu.sst.independentmakersmarketplace.entity.SellerProfile;
import edu.sst.independentmakersmarketplace.repository.ProductRepository;
import edu.sst.independentmakersmarketplace.repository.SellerProfileRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.HashSet;
import java.util.List;

@Service
public class ProductService {

    private final ProductRepository productRepository;
    private final SellerProfileRepository sellerProfileRepository;

    public ProductService(ProductRepository productRepository, SellerProfileRepository sellerProfileRepository) {
        this.productRepository = productRepository;
        this.sellerProfileRepository = sellerProfileRepository;
    }

    @Transactional
    public ProductResponse create(ProductCreateRequest request) {
        if (request == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Product request must not be null");
        }

        SellerProfile owner = findOwnerOrThrow(request.getOwnerId());

        Product product = new Product();
        product.setName(request.getName());
        product.setDescription(request.getDescription());
        product.setTags(new HashSet<>(request.getTags()));
        product.setOwner(owner);

        Product savedProduct = productRepository.save(product);
        return toResponse(savedProduct);
    }

    @Transactional(readOnly = true)
    public List<ProductResponse> findAll() {
        return productRepository.findAll()
                .stream()
                .map(this::toResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public ProductResponse findById(Long id) {
        Product product = findProductOrThrow(id);
        return toResponse(product);
    }

    @Transactional
    public ProductResponse replace(Long id, ProductReplaceRequest request) {
        if (request == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Product request must not be null");
        }

        Product existingProduct = findProductOrThrow(id);
        SellerProfile owner = findOwnerOrThrow(request.getOwnerId());

        existingProduct.setName(request.getName());
        existingProduct.setDescription(request.getDescription());
        existingProduct.setTags(new HashSet<>(request.getTags()));
        existingProduct.setOwner(owner);

        Product updatedProduct = productRepository.save(existingProduct);
        return toResponse(updatedProduct);
    }

    @Transactional
    public ProductResponse patch(Long id, ProductPatchRequest request) {
        if (request == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Product patch request must not be null");
        }

        Product existingProduct = findProductOrThrow(id);

        if (request.getName() != null) {
            if (request.getName().isBlank()) {
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Product name must not be blank");
            }
            existingProduct.setName(request.getName());
        }

        if (request.getDescription() != null) {
            if (request.getDescription().isBlank()) {
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Description must not be blank");
            }
            existingProduct.setDescription(request.getDescription());
        }

        if (request.getTags() != null) {
            if (request.getTags().isEmpty()) {
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Tags must not be empty when provided");
            }
            existingProduct.setTags(new HashSet<>(request.getTags()));
        }

        if (request.getOwnerId() != null) {
            SellerProfile newOwner = findOwnerOrThrow(request.getOwnerId());
            existingProduct.setOwner(newOwner);
        }

        Product updatedProduct = productRepository.save(existingProduct);
        return toResponse(updatedProduct);
    }

    @Transactional(readOnly = true)
    public List<ProductResponse> searchByTag(String tag) {
        if (tag == null || tag.isBlank()) {
            return List.of();
        }
        return productRepository.findDistinctByTag(tag.trim())
                .stream()
                .map(this::toResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public List<ProductResponse> findByOwnerId(Long ownerId) {
        findOwnerOrThrow(ownerId);
        return productRepository.findByOwner_Id(ownerId)
                .stream()
                .map(this::toResponse)
                .toList();
    }

    private Product findProductOrThrow(Long id) {
        return productRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Product not found with id: " + id
                ));
    }

    private SellerProfile findOwnerOrThrow(Long ownerId) {
        return sellerProfileRepository.findById(ownerId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Seller profile not found with id: " + ownerId
                ));
    }

    private ProductResponse toResponse(Product product) {
        return new ProductResponse(
                product.getId(),
                product.getName(),
                product.getDescription(),
                new HashSet<>(product.getTags()),
                product.getOwner().getId()
        );
    }
}
