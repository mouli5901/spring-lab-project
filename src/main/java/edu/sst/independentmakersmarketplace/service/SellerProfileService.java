package edu.sst.independentmakersmarketplace.service;

import edu.sst.independentmakersmarketplace.dto.SellerProfileCreateRequest;
import edu.sst.independentmakersmarketplace.dto.SellerProfilePageResponse;
import edu.sst.independentmakersmarketplace.dto.SellerProfilePatchRequest;
import edu.sst.independentmakersmarketplace.dto.SellerProfileReplaceRequest;
import edu.sst.independentmakersmarketplace.dto.SellerProfileResponse;
import edu.sst.independentmakersmarketplace.entity.SellerProfile;
import edu.sst.independentmakersmarketplace.exception.DuplicateSellerProfileEmailException;
import edu.sst.independentmakersmarketplace.exception.InvalidRequestException;
import edu.sst.independentmakersmarketplace.exception.SellerProfileNotFoundException;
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
public class SellerProfileService {

    private final SellerProfileRepository sellerProfileRepository;

    public SellerProfileService(SellerProfileRepository sellerProfileRepository) {
        this.sellerProfileRepository = sellerProfileRepository;
    }

    @Transactional
    public SellerProfileResponse create(SellerProfileCreateRequest request) {
        if (request == null) {
            throw new InvalidRequestException("Seller profile request must not be null");
        }

        if (sellerProfileRepository.findByEmailIgnoreCase(request.getEmail()).isPresent()) {
            throw new DuplicateSellerProfileEmailException(
                    "A seller profile with email '" + request.getEmail() + "' already exists"
            );
        }

        SellerProfile seller = new SellerProfile();
        seller.setShopName(request.getShopName());
        seller.setEmail(request.getEmail());
        seller.setDescription(request.getDescription());
        seller.setTags(new HashSet<>(request.getTags()));

        SellerProfile savedSeller = sellerProfileRepository.save(seller);
        return toResponse(savedSeller);
    }

    @Transactional(readOnly = true)
    public SellerProfilePageResponse findAll(int page, int size) {
        Pageable pageable = PageRequest.of(page, size, Sort.by(Sort.Direction.ASC, "id"));
        Page<SellerProfile> result = sellerProfileRepository.findAll(pageable);
        return toPageResponse(result);
    }

    @Transactional(readOnly = true)
    public SellerProfileResponse findById(Long id) {
        SellerProfile seller = findSellerOrThrow(id);
        return toResponse(seller);
    }

    @Transactional
    public SellerProfileResponse replace(Long id, SellerProfileReplaceRequest request) {
        if (request == null) {
            throw new InvalidRequestException("Seller profile request must not be null");
        }

        SellerProfile existingSeller = findSellerOrThrow(id);
        ensureEmailAvailableForSeller(request.getEmail(), id);

        existingSeller.setShopName(request.getShopName());
        existingSeller.setEmail(request.getEmail());
        existingSeller.setDescription(request.getDescription());
        existingSeller.setTags(new HashSet<>(request.getTags()));

        SellerProfile updatedSeller = sellerProfileRepository.save(existingSeller);
        return toResponse(updatedSeller);
    }

    @Transactional
    public SellerProfileResponse patch(Long id, SellerProfilePatchRequest request) {
        if (request == null) {
            throw new InvalidRequestException("Seller profile patch request must not be null");
        }

        SellerProfile existingSeller = findSellerOrThrow(id);

        if (request.isShopNameProvided()) {
            if (request.getShopName() == null || request.getShopName().isBlank()) {
                throw new InvalidRequestException("Shop name must not be null or blank when provided");
            }
        }

        if (request.isEmailProvided()) {
            if (request.getEmail() == null || request.getEmail().isBlank()) {
                throw new InvalidRequestException("Email must not be null or blank when provided");
            }
            ensureEmailAvailableForSeller(request.getEmail(), id);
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

        if (request.isShopNameProvided()) {
            existingSeller.setShopName(request.getShopName());
        }
        if (request.isEmailProvided()) {
            existingSeller.setEmail(request.getEmail());
        }
        if (request.isDescriptionProvided()) {
            existingSeller.setDescription(request.getDescription());
        }
        if (request.isTagsProvided()) {
            existingSeller.setTags(new HashSet<>(request.getTags()));
        }

        SellerProfile updatedSeller = sellerProfileRepository.save(existingSeller);
        return toResponse(updatedSeller);
    }

    @Transactional(readOnly = true)
    public SellerProfilePageResponse searchByTag(String tag, int page, int size) {
        if (tag == null || tag.isBlank()) {
            return new SellerProfilePageResponse(List.of(), page, size, 0L, 0, true, true);
        }
        Pageable pageable = PageRequest.of(page, size, Sort.by(Sort.Direction.ASC, "id"));
        Page<SellerProfile> result = sellerProfileRepository.findDistinctByTag(tag.trim(), pageable);
        return toPageResponse(result);
    }

    private SellerProfile findSellerOrThrow(Long id) {
        return sellerProfileRepository.findById(id)
                .orElseThrow(() -> new SellerProfileNotFoundException(
                        "Seller profile not found with id: " + id
                ));
    }

    private void ensureEmailAvailableForSeller(String email, Long currentSellerId) {
        sellerProfileRepository.findByEmailIgnoreCase(email)
                .ifPresent(otherSeller -> {
                    if (!otherSeller.getId().equals(currentSellerId)) {
                        throw new DuplicateSellerProfileEmailException(
                                "A seller profile with email '" + email + "' already exists"
                        );
                    }
                });
    }

    private SellerProfileResponse toResponse(SellerProfile seller) {
        return new SellerProfileResponse(
                seller.getId(),
                seller.getShopName(),
                seller.getEmail(),
                seller.getDescription(),
                new HashSet<>(seller.getTags())
        );
    }

    private SellerProfilePageResponse toPageResponse(Page<SellerProfile> result) {
        List<SellerProfileResponse> content = result.getContent()
                .stream()
                .map(this::toResponse)
                .toList();
        return new SellerProfilePageResponse(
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
