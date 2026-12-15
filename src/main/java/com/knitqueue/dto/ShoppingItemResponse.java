package com.knitqueue.dto;

public record ShoppingItemResponse(
        int shoppingItemId,
        Integer projectId,
        String description,
        String purchaseUrl,
        boolean isPurchased
) {}
