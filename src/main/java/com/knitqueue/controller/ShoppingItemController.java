package com.knitqueue.controller;


import com.knitqueue.dto.CreateShoppingItemRequest;
import com.knitqueue.dto.ShoppingItemResponse;
import com.knitqueue.entity.AppUser;
import com.knitqueue.entity.ShoppingItem;
import com.knitqueue.service.AppUserService;
import com.knitqueue.service.ShoppingItemService;
import java.net.URI;
import java.util.List;
import java.util.Map;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api")
public class ShoppingItemController {
    private final ShoppingItemService shoppingItemService;
    private final AppUserService appUserService;

    public ShoppingItemController(ShoppingItemService shoppingItemService,
                                  AppUserService appUserService) {
        this.shoppingItemService = shoppingItemService;
        this.appUserService = appUserService;
    }

    @PostMapping("/shopping-items")
    public ResponseEntity<ShoppingItemResponse> addShoppingItem(@RequestBody CreateShoppingItemRequest createShoppingItemRequest,
                                                                Authentication authentication) {
        String email = authentication.getName();
        AppUser appUser = appUserService.findByEmail(email);

        ShoppingItem savedItem = shoppingItemService.save(
                createShoppingItemRequest.projectId(),
                appUser,
                createShoppingItemRequest.description(),
                createShoppingItemRequest.purchaseUrl(),
                createShoppingItemRequest.isPurchased()
        );

        ShoppingItemResponse response = toShoppingItemResponse(savedItem);

        URI location = URI.create("/api/shopping-items/" + savedItem.getShoppingItemId());

        return ResponseEntity.created(location).body(response);
    }

    @GetMapping("/shopping-items/{itemId}")
    public ShoppingItemResponse getShoppingItem(@PathVariable("itemId") int itemId,
                                                Authentication authentication) {
        String email = authentication.getName();
        AppUser appUser = appUserService.findByEmail(email);
        ShoppingItem theItem = shoppingItemService.retrieveUserShoppingItem(itemId, appUser.getUserId());

        return toShoppingItemResponse(theItem);
    }

    // expose user's shopping list
    @GetMapping("/shopping-items")
    public List<ShoppingItemResponse> getShoppingItems(Authentication authentication) {
        String email = authentication.getName();
        AppUser appUser = appUserService.findByEmail(email);
        List<ShoppingItem> shoppingList = shoppingItemService.retrieveUserShoppingList(appUser.getUserId());
        return shoppingList.stream()
                .map(this::toShoppingItemResponse)
                .toList();
    }


    // expose project's shopping items
    @GetMapping("/projects/{projectId}/shopping-items")
    public List<ShoppingItemResponse> getProjectShoppingItems(@PathVariable int projectId, Authentication authentication) {
        String email = authentication.getName();
        AppUser appUser = appUserService.findByEmail(email);
        List<ShoppingItem> projectItems = shoppingItemService.retrieveProjectShoppingItems(projectId, appUser.getUserId());
        return projectItems.stream()
                .map(this::toShoppingItemResponse)
                .toList();
    }

    @PatchMapping("/shopping-items/{itemId}")
    public ShoppingItemResponse updateItem(
            @RequestBody Map<String, String> changes,
            @PathVariable int itemId,
            Authentication authentication) {
        String email = authentication.getName();
        AppUser appUser = appUserService.findByEmail(email);

        ShoppingItem updatedItem = shoppingItemService.update(itemId, appUser.getUserId(),changes);
        return toShoppingItemResponse(updatedItem);
    }

    @DeleteMapping("/shopping-items/{itemId}")
    public ResponseEntity<Void> deleteItem(@PathVariable int itemId,
                                              Authentication authentication) {
        String email = authentication.getName();
        AppUser appUser = appUserService.findByEmail(email);

        shoppingItemService.delete(itemId,appUser.getUserId());

        return ResponseEntity.noContent().build();
    }


    // helper method to extract the mapping logic
    private ShoppingItemResponse toShoppingItemResponse(ShoppingItem shoppingItem) {
    return new ShoppingItemResponse(
        shoppingItem.getShoppingItemId(),
        shoppingItem.getProject() != null
                    ? shoppingItem.getProject().getProjectId()
                    : null,
        shoppingItem.getDescription(),
        shoppingItem.getPurchaseUrl(),
        shoppingItem.isPurchased());
    }




}
