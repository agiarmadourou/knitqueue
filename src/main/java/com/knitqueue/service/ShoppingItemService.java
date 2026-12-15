package com.knitqueue.service;

import com.knitqueue.entity.AppUser;
import com.knitqueue.entity.ShoppingItem;

import java.util.List;
import java.util.Map;


public interface ShoppingItemService {
    ShoppingItem save(Integer projectId, AppUser appUser,
                      String description, String purchaseUrl,
                      boolean isPurchased);

    ShoppingItem update(int shoppingItemId,int userId, Map<String, String> changes);

    void delete(int shoppingItemId,int userId);

    ShoppingItem retrieveUserShoppingItem(int shoppingItemId, int userId);

    List<ShoppingItem> findAll();

    List<ShoppingItem> retrieveUserShoppingList(int userId);

    List<ShoppingItem> retrieveProjectShoppingItems(int projectId,int userId);

}
