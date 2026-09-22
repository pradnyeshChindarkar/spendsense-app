package com.pradnyeshchindarkar.spendsense.service;

import java.util.List;

import org.springframework.stereotype.Service;

import com.pradnyeshchindarkar.spendsense.dto.CategoryDTO;
import com.pradnyeshchindarkar.spendsense.entity.CategoryEntity;
import com.pradnyeshchindarkar.spendsense.entity.UserProfileEntity;
import com.pradnyeshchindarkar.spendsense.repository.CategoryRepository;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class CategoryService {
    private final UserProfileService userProfileService;
    private final CategoryRepository categoryRepository;

    public CategoryDTO saveCategory(CategoryDTO categoryDTO) {
        UserProfileEntity userProfile = getCurrentUser();
        if (categoryRepository.existsByNameAndProfileId(categoryDTO.getName(), userProfile.getId())) {
            throw new RuntimeException("Category Already Exists with this name");
        }
        CategoryEntity newCategoryEntity = parseToEntity(categoryDTO, userProfile);
        newCategoryEntity = categoryRepository.save(newCategoryEntity);
        return parseToDTO(newCategoryEntity);
    }

    public List<CategoryDTO> getCategoriesForCurrentUser() {
        UserProfileEntity currentUser = getCurrentUser();
        List<CategoryEntity> categoryList = categoryRepository.findByProfileId(currentUser.getId());
        return categoryList.stream().map(t -> parseToDTO(t)).toList();
    }

    public List<CategoryDTO> getCategoriesByTypeForCurrentUser(String categoryType) {
        UserProfileEntity currentUser = getCurrentUser();
        List<CategoryEntity> categories = categoryRepository.findByTypeAndProfileId(categoryType, currentUser.getId());
        return categories.stream().map(t -> parseToDTO(t)).toList();

    }

    public CategoryDTO updateCategory(Long id, CategoryDTO categoryDTO) {
        UserProfileEntity currentUser = getCurrentUser();
        CategoryEntity category = categoryRepository.findByIdAndProfileId(id, currentUser.getId())
                .orElseThrow(() -> new RuntimeException("Category not found."));
        category.setName(categoryDTO.getName());
        category.setIcon(categoryDTO.getIcon());
        category.setType(categoryDTO.getType());
        category = categoryRepository.save(category);
        return parseToDTO(category);
    }

    // Helper methods
    private UserProfileEntity getCurrentUser() {
        UserProfileEntity currentUser = userProfileService.getCurrentUserProfileEntity();
        return currentUser;
    }

    private CategoryEntity parseToEntity(CategoryDTO categoryDTO, UserProfileEntity userProfile) {
        return CategoryEntity.builder()
                .id(categoryDTO.getId())
                .name(categoryDTO.getName())
                .type(categoryDTO.getType())
                .icon(categoryDTO.getIcon())
                .createdAt(categoryDTO.getCreatedAt())
                .updatedAt(categoryDTO.getUpdatedAt())
                .profile(userProfile)
                .build();
    }

    private CategoryDTO parseToDTO(CategoryEntity categoryEntity) {
        return CategoryDTO.builder()
                .id(categoryEntity.getId())
                .name(categoryEntity.getName())
                .type(categoryEntity.getType())
                .icon(categoryEntity.getIcon())
                .createdAt(categoryEntity.getCreatedAt())
                .updatedAt(categoryEntity.getUpdatedAt())
                .profileId(categoryEntity.getProfile() != null ? categoryEntity.getProfile().getId() : null)
                .build();
    }
}
