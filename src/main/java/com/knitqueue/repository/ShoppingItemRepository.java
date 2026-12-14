package com.knitqueue.repository;

import com.knitqueue.entity.ShoppingItem;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface ShoppingItemRepository extends JpaRepository<ShoppingItem, Integer> {
    Optional<ShoppingItem> findByShoppingItemIdAndAppUser_UserId(Integer id, int userId);
    List<ShoppingItem> findByAppUser_UserId(int userId);
    List<ShoppingItem> findByProject_ProjectIdAndAppUser_UserId(int projectId, int userId);
    long countByProject_ProjectId(int projectId);

}
