package com.knitqueue.dto;

import com.knitqueue.entity.Project;

public record ShoppingItemResponse(
        int shoppingItemId,
        Integer projectId,
        String description,
        String purchaseUrl,
        boolean isPurchased
) {}
