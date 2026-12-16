package com.knitqueue.service;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

import com.knitqueue.entity.AppUser;
import com.knitqueue.entity.Project;
import com.knitqueue.entity.ShoppingItem;
import com.knitqueue.repository.ProjectRepository;
import com.knitqueue.repository.ShoppingItemRepository;
import java.util.HashMap;
import java.util.Map;
import java.util.NoSuchElementException;
import java.util.Optional;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

public class ShoppingItemServiceImplTest {
    // Arrange - mock Repos, real ShoppingItemService
    ShoppingItemRepository mockItemRepo = mock(ShoppingItemRepository.class);
    ProjectRepository mockProjRepo = mock(ProjectRepository.class);
    ShoppingItemService service = new ShoppingItemServiceImpl(mockItemRepo, mockProjRepo);


    @Test
    void saveCreatesStandaloneShoppingItem() {
        // Arrange: real AppUser
        AppUser user1 = new AppUser();
        when(mockItemRepo.save(any(ShoppingItem.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        // Act: Item creation
        ShoppingItem result = service.save(
                null,
                user1,
                "4 balls of Drops Snow",
                null,
                false
        );

        // Assert
        assertEquals(user1,result.getAppUser());
        assertNull(result.getProject());
        assertEquals("4 balls of Drops Snow",result.getDescription());
        assertNull(result.getPurchaseUrl());
        assertFalse(result.isPurchased());
        verify(mockItemRepo, times(1)).save(any(ShoppingItem.class));
        verifyNoInteractions(mockProjRepo);
    }


    @Test
    void saveCreatesShoppingItemWithProject() {
        // Arrange: real AppUser and Project
        AppUser user1 = new AppUser();
        Project project = new Project(
                user1,
                "Winter sweater",
                null,
                null,
                null,
                "WIP"
        );
        when(mockProjRepo.findByProjectIdAndAppUser_UserId(3,user1.getUserId()))
                .thenReturn(Optional.of(project));
        when(mockItemRepo.save(any(ShoppingItem.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        // Act: Item creation
        ShoppingItem result = service.save(
                3,
                user1,
                "4 balls of Drops Snow",
                null,
                false
        );

        // Assert
        assertSame(user1,result.getAppUser());
        assertSame(project, result.getProject());
        assertEquals("4 balls of Drops Snow", result.getDescription());
        assertNull(result.getPurchaseUrl());
        assertFalse(result.isPurchased());

        verify(mockProjRepo).findByProjectIdAndAppUser_UserId(3, user1.getUserId());
        verify(mockItemRepo).save(any(ShoppingItem.class));
    }


    @Test
    void saveRejectsInvalidProject() {
        // Arrange: real AppUser
        AppUser user1 = new AppUser();

        when(mockProjRepo.findByProjectIdAndAppUser_UserId(3, user1.getUserId()))
                .thenReturn(Optional.empty());

        // Act & Assert
        assertThrows(NoSuchElementException.class,
                () -> service.save(
                        3,
                        user1,
                        "4 balls of Drops Snow",
                        null,
                        false
                ));

        verify(mockProjRepo).findByProjectIdAndAppUser_UserId(3, user1.getUserId());
        verifyNoInteractions(mockItemRepo);
    }


    @Test
    void updateChangesOnlyProvidedFields() {
        // Arrange
        AppUser user1 = new AppUser();

        ShoppingItem theItem = new ShoppingItem(
                null,
                user1,
                "4 balls of Drops Snow",
                "https://example.com/yarn",
                false
        );

        when(mockItemRepo.findByShoppingItemIdAndAppUser_UserId(1, user1.getUserId()))
                .thenReturn(Optional.of(theItem));

        when(mockItemRepo.save(theItem)).thenReturn(theItem);

        // Act
        Map<String, String> changes = new HashMap<>();
        changes.put("isPurchased", "true");

        ShoppingItem result = service.update(1, user1.getUserId(), changes);

        // Assert
        assertTrue(result.isPurchased());
        assertEquals("4 balls of Drops Snow", result.getDescription());
        assertEquals("https://example.com/yarn", result.getPurchaseUrl());
        assertSame(user1, result.getAppUser());
        assertNull(result.getProject());

        verify(mockItemRepo).save(theItem);
        verifyNoInteractions(mockProjRepo);
    }


    @Test
    void updateRejectsItemNotOwnedByUser() {
        // Arrange
        when(mockItemRepo.findByShoppingItemIdAndAppUser_UserId(1, 2))
                .thenReturn(Optional.empty());

        Map<String, String> changes = new HashMap<>();
        changes.put("isPurchased", "true");

        // Act & Assert
        assertThrows(NoSuchElementException.class,
                () -> service.update(1, 2, changes));

        verify(mockItemRepo).findByShoppingItemIdAndAppUser_UserId(1, 2);
        verify(mockItemRepo, never()).save(any(ShoppingItem.class));
        verifyNoInteractions(mockProjRepo);
    }


    @ParameterizedTest
    @CsvSource(value = {"3", "NULL"}, nullValues = "NULL")
    void updateChangesProjectAssociation(String newProjectId) {
        // Arrange
        AppUser user1 = new AppUser();

        Project project = new Project(
                user1,
                "Winter sweater",
                null,
                null,
                null,
                "WIP"
        );

        ShoppingItem theItem = new ShoppingItem(
                newProjectId == null ? project : null,
                user1,
                "4 balls of Drops Snow",
                null,
                false
        );

        when(mockItemRepo.findByShoppingItemIdAndAppUser_UserId(1, user1.getUserId()))
                .thenReturn(Optional.of(theItem));

        when(mockItemRepo.save(theItem)).thenReturn(theItem);

        if (newProjectId != null) {
            when(mockProjRepo.findByProjectIdAndAppUser_UserId(3, user1.getUserId()))
                    .thenReturn(Optional.of(project));
        }

        // Act
        Map<String, String> changes = new HashMap<>();
        changes.put("projectId", newProjectId);

        ShoppingItem result = service.update(1, user1.getUserId(), changes);

        // Assert
        if (newProjectId == null) {
            assertNull(result.getProject());
            verifyNoInteractions(mockProjRepo);
        } else {
            assertSame(project, result.getProject());
            verify(mockProjRepo)
                    .findByProjectIdAndAppUser_UserId(3, user1.getUserId());
        }

        verify(mockItemRepo).save(theItem);
    }


    @Test
    void updateRejectsInvalidProject() {
        // Arrange
        AppUser user1 = new AppUser();

        ShoppingItem theItem = new ShoppingItem(
                null,
                user1,
                "4 balls of Drops Snow",
                null,
                false
        );

        when(mockItemRepo.findByShoppingItemIdAndAppUser_UserId(1, user1.getUserId()))
                .thenReturn(Optional.of(theItem));

        when(mockProjRepo.findByProjectIdAndAppUser_UserId(3, user1.getUserId()))
                .thenReturn(Optional.empty());

        Map<String, String> changes = new HashMap<>();
        changes.put("projectId", "3");

        // Act & Assert
        assertThrows(IllegalArgumentException.class,
                () -> service.update(1, user1.getUserId(), changes));

        assertNull(theItem.getProject());

        verify(mockProjRepo)
                .findByProjectIdAndAppUser_UserId(3, user1.getUserId());

        verify(mockItemRepo, never()).save(any(ShoppingItem.class));
    }

}
