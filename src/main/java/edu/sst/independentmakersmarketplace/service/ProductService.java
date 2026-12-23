package edu.sst.independentmakersmarketplace.service;

import edu.sst.independentmakersmarketplace.dto.ProductCreateRequest;
import edu.sst.independentmakersmarketplace.dto.ProductPageResponse;
import edu.sst.independentmakersmarketplace.dto.ProductPatchRequest;
import edu.sst.independentmakersmarketplace.dto.ProductReplaceRequest;
import edu.sst.independentmakersmarketplace.dto.ProductResponse;
import edu.sst.independentmakersmarketplace.entity.Product;
import edu.sst.independentmakersmarketplace.entity.SellerProfile;
import edu.sst.independentmakersmarketplace.exception.InvalidRequestException;
import edu.sst.independentmakersmarketplace.exception.ProductNotFoundException;
import edu.sst.independentmakersmarketplace.exception.SellerProfileNotFoundException;
import edu.sst.independentmakersmarketplace.repository.ProductRepository;
import edu.sst.independentmakersmarketplace.repository.SellerProfileRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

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
            throw new InvalidRequestException("Product request must not be null");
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
    public ProductPageResponse findAll(int page, int size) {
        Pageable pageable = PageRequest.of(page, size, Sort.by(Sort.Direction.ASC, "id"));
        Page<Product> result = productRepository.findAll(pageable);
        return toPageResponse(result);
    }

    @Transactional(readOnly = true)
    public ProductResponse findById(Long id) {
        Product product = findProductOrThrow(id);
        return toResponse(product);
    }

    @Transactional
    public ProductResponse replace(Long id, ProductReplaceRequest request) {
        if (request == null) {
            throw new InvalidRequestException("Product request must not be null");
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
            throw new InvalidRequestException("Product patch request must not be null");
        }

        Product existingProduct = findProductOrThrow(id);

        if (request.isNameProvided()) {
            if (request.getName() == null || request.getName().isBlank()) {
                throw new InvalidRequestException("Product name must not be null or blank when provided");
            }
        }

        if (request.isDescriptionProvided()) {
            if (request.getDescription() == null || request.getDescription().isBlank()) {
                throw new InvalidRequestException("Description must not be null or blank when provided");
            }
        }

        if (request.isTagsProvided()) {
            if (request.getTags() == null) {
                throw new InvalidRequestException("Tags must not be null when provided");
            }
            for (String tag : request.getTags()) {
                if (tag == null || tag.isBlank()) {
                    throw new InvalidRequestException("Tags must not contain null or blank elements");
                }
            }
        }

        SellerProfile newOwner = null;
        if (request.isOwnerIdProvided()) {
            if (request.getOwnerId() == null || request.getOwnerId() <= 0) {
                throw new InvalidRequestException("Owner ID must be positive when provided");
            }
            newOwner = findOwnerOrThrow(request.getOwnerId());
        }

        if (request.isNameProvided()) {
            existingProduct.setName(request.getName());
        }
        if (request.isDescriptionProvided()) {
            existingProduct.setDescription(request.getDescription());
        }
        if (request.isTagsProvided()) {
            existingProduct.setTags(new HashSet<>(request.getTags()));
        }
        if (request.isOwnerIdProvided()) {
            existingProduct.setOwner(newOwner);
        }

        Product updatedProduct = productRepository.save(existingProduct);
        return toResponse(updatedProduct);
    }

    @Transactional(readOnly = true)
    public ProductPageResponse searchByTag(String tag, int page, int size) {
        if (tag == null || tag.isBlank()) {
            return new ProductPageResponse(List.of(), page, size, 0L, 0, true, true);
        }
        Pageable pageable = PageRequest.of(page, size, Sort.by(Sort.Direction.ASC, "id"));
        Page<Product> result = productRepository.findDistinctByTag(tag.trim(), pageable);
        return toPageResponse(result);
    }

    @Transactional(readOnly = true)
    public ProductPageResponse findByOwnerId(Long ownerId, int page, int size) {
        findOwnerOrThrow(ownerId);
        Pageable pageable = PageRequest.of(page, size, Sort.by(Sort.Direction.ASC, "id"));
        Page<Product> result = productRepository.findByOwner_Id(ownerId, pageable);
        return toPageResponse(result);
    }

    private Product findProductOrThrow(Long id) {
        return productRepository.findById(id)
                .orElseThrow(() -> new ProductNotFoundException(
                        "Product not found with id: " + id
                ));
    }

    private SellerProfile findOwnerOrThrow(Long ownerId) {
        return sellerProfileRepository.findById(ownerId)
                .orElseThrow(() -> new SellerProfileNotFoundException(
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

    private ProductPageResponse toPageResponse(Page<Product> result) {
        List<ProductResponse> content = result.getContent()
                .stream()
                .map(this::toResponse)
                .toList();
        return new ProductPageResponse(
                content,
                result.getNumber(),
                result.getSize(),
                result.getTotalElements(),
                result.getTotalPages(),
                result.isFirst(),
                result.isLast()
        );
    }
}
