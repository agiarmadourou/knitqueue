package com.knitqueue.service;

import com.knitqueue.entity.Project;
import com.knitqueue.repository.ProjectRepository;
import com.knitqueue.repository.ShoppingItemRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import java.util.*;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class ProjectServiceImplTest {

    @Test
    void updateChangesOnlyProvidedFields() {
        // Arrange: mock Repos, real Service, Real Project
        ProjectRepository mockProjRepo = mock(ProjectRepository.class);
        ShoppingItemRepository mockItemRepo = mock(ShoppingItemRepository.class);
        ProjectService service = new ProjectServiceImpl(mockProjRepo, mockItemRepo);
        Project project1 = new Project(
                null,
                "Cashmere beanie hat",
                "Inspired by ARKET",
                null,
                null,
                "IDEA");

        when(mockProjRepo.findByProjectIdAndAppUser_UserId(1,2))
                .thenReturn(Optional.of(project1));
        when(mockProjRepo.save(project1)).thenReturn(project1);

        // Act: Change only a field (projectState)
        Map<String, String> changes = new HashMap<>();
        changes.put("projectState","WIP");
        Project result = service.update(1,2,changes);

        // Assert: Verify that only the provided field changed
        assertEquals("WIP",result.getProjectState());
        assertEquals("Inspired by ARKET",result.getNotes());
        assertEquals("Cashmere beanie hat",result.getProjectName());
        verify(mockProjRepo).save(project1);
    }

    @Test
    void updateRejectsInvalidFields() {
        // Arrange
        ProjectRepository mockProjRepo = mock(ProjectRepository.class);
        ShoppingItemRepository mockItemRepo = mock(ShoppingItemRepository.class);
        ProjectService service = new ProjectServiceImpl(mockProjRepo, mockItemRepo);
        Project project1 = new Project(
                null,
                "Cashmere beanie hat",
                "Inspired by ARKET",
                null,
                null,
                "IDEA");

        when(mockProjRepo.findByProjectIdAndAppUser_UserId(1,2))
                .thenReturn(Optional.of(project1));

        // Act
        Map<String, String> changes = new HashMap<>();
        changes.put("appUser","John");

        // Assert
        assertThrows(IllegalArgumentException.class,
                () -> service.update(1,2, changes));
        verify(mockProjRepo, never()).save(any(Project.class));
    }

    @Test
    void updateRejectsProjectNotOwnedByUser() {
        // Arrange
        ProjectRepository mockProjRepo = mock(ProjectRepository.class);
        ShoppingItemRepository mockItemRepo = mock(ShoppingItemRepository.class);
        ProjectService service = new ProjectServiceImpl(mockProjRepo, mockItemRepo);
        when(mockProjRepo.findByProjectIdAndAppUser_UserId(1,3))
                .thenReturn(Optional.empty());

        // Act
        Map<String, String> changes = new HashMap<>();
        changes.put("projectState","IDEA");

        // Assert
        assertThrows(NoSuchElementException.class,
                () -> service.update(1,3, changes));
        verify(mockProjRepo).findByProjectIdAndAppUser_UserId(1, 3);
        verify(mockProjRepo, never()).save(any(Project.class));
    }

    @ParameterizedTest
    @CsvSource({"0, false",
                "0, true",
                "3, true"

    })
    void deleteProjectWhenAllowed(long itemCount, boolean confirm) {
        // Arrange
        ProjectRepository mockProjRepo = mock(ProjectRepository.class);
        ShoppingItemRepository mockItemRepo = mock(ShoppingItemRepository.class);
        ProjectService service = new ProjectServiceImpl(mockProjRepo, mockItemRepo);
        Project project1 = new Project(
                null,
                "Cashmere beanie hat",
                "Inspired by ARKET",
                null,
                null,
                "IDEA");
        when(mockProjRepo.findByProjectIdAndAppUser_UserId(1,2)).
                thenReturn(Optional.of(project1));

        when(mockItemRepo.countByProject_ProjectId(1))
                .thenReturn(itemCount);

        // Act
        service.delete(1,2,confirm);

        // Assert
        verify(mockProjRepo).findByProjectIdAndAppUser_UserId(1, 2);
        verify(mockItemRepo).countByProject_ProjectId(1);
        verify(mockProjRepo).delete(project1);
    }


    @ParameterizedTest
    @CsvSource(value = {
            "NULL, NULL, ALL",
            "WIP, NULL, STATE",
            "NULL, sweater, NAME",
            "WIP, sweater, BOTH"
    }, nullValues = "NULL")
    void retrieveUserProjectsWithOptionalFilters(
            String projectState, String projectName, String scenario) {

        // Arrange
        ProjectRepository mockProjRepo = mock(ProjectRepository.class);
        ShoppingItemRepository mockItemRepo = mock(ShoppingItemRepository.class);
        ProjectService service = new ProjectServiceImpl(mockProjRepo, mockItemRepo);

        int userId = 2;
        List<Project> expected = List.of(new Project());

        switch (scenario) {
            case "ALL" ->
                    when(mockProjRepo.findByAppUser_UserId(userId))
                            .thenReturn(expected);

            case "STATE" ->
                    when(mockProjRepo.findByAppUser_UserIdAndProjectState(
                            userId, projectState))
                            .thenReturn(expected);

            case "NAME" ->
                    when(mockProjRepo.findByAppUser_UserIdAndProjectNameContainingIgnoreCase(
                            userId, projectName))
                            .thenReturn(expected);

            case "BOTH" ->
                    when(mockProjRepo.findByAppUser_UserIdAndProjectStateAndProjectNameContainingIgnoreCase(
                            userId, projectState, projectName))
                            .thenReturn(expected);
        }

        // Act
        List<Project> result = service.retrieveUserProjects(
                userId, projectState, projectName);

        // Assert
        assertSame(expected, result);
    }

}