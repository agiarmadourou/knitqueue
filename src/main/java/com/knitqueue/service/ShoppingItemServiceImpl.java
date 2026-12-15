package com.knitqueue.service;

import com.knitqueue.entity.AppUser;
import com.knitqueue.entity.Project;
import com.knitqueue.entity.ShoppingItem;
import com.knitqueue.repository.ProjectRepository;
import com.knitqueue.repository.ShoppingItemRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;

@Service
public class ShoppingItemServiceImpl implements ShoppingItemService {
    private final ShoppingItemRepository shoppingItemRepository;
    private final ProjectRepository projectRepository;


    @Autowired
    public ShoppingItemServiceImpl(ShoppingItemRepository theShoppingItemRepository, ProjectRepository theProjectRepository) {
        shoppingItemRepository = theShoppingItemRepository;
        projectRepository = theProjectRepository;
    }


    @Override
    @Transactional
    public ShoppingItem save(Integer projectId, AppUser appUser,
                             String description, String purchaseUrl,
                             boolean isPurchased) {
        Project project = null;
        if (projectId != null) {
            project = projectRepository
                    .findByProjectIdAndAppUser_UserId(projectId,appUser.getUserId())
                    .orElseThrow(()->
                    new NoSuchElementException("Project not found."));
        }
        ShoppingItem newItem = new ShoppingItem(
                project,
                appUser,
                description,
                purchaseUrl,
                isPurchased);

        return shoppingItemRepository.save(newItem);
    }

    @Override
    @Transactional
    public ShoppingItem update(int shoppingItemId,int userId, Map<String, String> changes) {
        // Retrieve the existing shopping item
        ShoppingItem theItem = retrieveUserShoppingItem(shoppingItemId, userId);

        // Allowed fields
        Set<String> allowedFields = Set.of(
                "projectId",
                "description",
                "purchaseUrl",
                "isPurchased"
        );

        if (!allowedFields.containsAll(changes.keySet())) {
            throw new IllegalArgumentException("Invalid field in update request.");
        }

        // Update project association
        if (changes.containsKey("projectId")) {
            String newProjectId = changes.get("projectId");

            if (newProjectId == null) {
                // Remove project association
                theItem.setProject(null);
            } else {
                // Find the project only if it belongs to the item's owner
                int projectId = Integer.parseInt(newProjectId);
                Project theProject = projectRepository.findByProjectIdAndAppUser_UserId(projectId, userId)
                                    .orElseThrow(() -> new IllegalArgumentException(
                                        "Project not found or does not belong to this user."));
                theItem.setProject(theProject);
            }
        }

        // Update other editable fields
        if (changes.containsKey("description")) {
            theItem.setDescription(changes.get("description"));
        }

        if (changes.containsKey("purchaseUrl")) {
            theItem.setPurchaseUrl(changes.get("purchaseUrl"));
        }

        if (changes.containsKey("isPurchased")) {
            String value = changes.get("isPurchased");
            if (!"true".equalsIgnoreCase(value) &&! "false".equalsIgnoreCase(value)){
                throw new IllegalArgumentException("isPurchased must be true or false.");
            }
        theItem.setPurchased(Boolean.parseBoolean(value));
        }

        return shoppingItemRepository.save(theItem);
    }

    @Override
    @Transactional
    public void delete(int shoppingItemId,int userId) {
        ShoppingItem theItem = retrieveUserShoppingItem(shoppingItemId, userId);
        shoppingItemRepository.delete(theItem);
    }


    @Override
    public ShoppingItem retrieveUserShoppingItem(int shoppingItemId, int userId) {
        return shoppingItemRepository.findByShoppingItemIdAndAppUser_UserId(shoppingItemId,userId)
                .orElseThrow(() -> new NoSuchElementException("Shopping item not found."));
    }

    @Override
    public List<ShoppingItem> findAll() {
        return shoppingItemRepository.findAll();
    }

    @Override
    public List<ShoppingItem> retrieveUserShoppingList(int userId) {
        return shoppingItemRepository.findByAppUser_UserId(userId);
    }

    @Override
    public List<ShoppingItem> retrieveProjectShoppingItems(int projectId,int userId) {
        projectRepository.findByProjectIdAndAppUser_UserId(projectId,userId)
                .orElseThrow(() -> new NoSuchElementException("Project not found."));

        return shoppingItemRepository.findByProject_ProjectIdAndAppUser_UserId(projectId,userId);
    }


}
