package com.knitqueue.service;

import com.knitqueue.entity.Project;
import com.knitqueue.repository.ProjectRepository;
import com.knitqueue.repository.ShoppingItemRepository;
import java.util.List;
import java.util.Map;
import java.util.NoSuchElementException;
import java.util.Set;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

@Service
public class ProjectServiceImpl implements ProjectService {
    private final ProjectRepository projectRepository;
    private final ShoppingItemRepository shoppingItemRepository;

    @Autowired
    public ProjectServiceImpl(ProjectRepository theProjectRepository, ShoppingItemRepository theShoppingItemRepository) {
        projectRepository = theProjectRepository;
        shoppingItemRepository = theShoppingItemRepository;
    }


    @Override
    @Transactional
    public Project save(Project project) {
        return projectRepository.save(project);
    }

    // Update only the fields the user is allowed to edit
    @Override
    @Transactional
    public Project update(int projectId, int userId, Map<String, String> changes) {
        Project theProject = retrieveUserProject(projectId,userId);

        // allowed keys
        Set<String> allowedFields = Set.of(
                "projectName",
                "notes",
                "imageUrl",
                "referenceUrl",
                "projectState"
        );

        if (!allowedFields.containsAll(changes.keySet())) {
            throw new IllegalArgumentException("Invalid field in update request.");
        }

        if (changes.containsKey("projectName")) {
            theProject.setProjectName(changes.get("projectName"));
        }
        if (changes.containsKey("notes")) {
            theProject.setNotes(changes.get("notes"));
        }
        if (changes.containsKey("imageUrl")) {
            theProject.setImageUrl(changes.get("imageUrl"));
        }
        if (changes.containsKey("referenceUrl")) {
            theProject.setReferenceUrl(changes.get("referenceUrl"));
        }
        if (changes.containsKey("projectState")) {
            theProject.setProjectState(changes.get("projectState"));
        }

        return projectRepository.save(theProject);

    }


    @Override
    @Transactional
    public void delete(int projectId, int userId, boolean confirm) {
        Project theProject = retrieveUserProject(projectId,userId);
        long numberOfShoppingItems = shoppingItemRepository.countByProject_ProjectId(projectId);
        if (numberOfShoppingItems > 0 && !confirm) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Deleting this project will also delete "
                            + numberOfShoppingItems
                            + " shopping items. Confirmation required."
            );
        }
        projectRepository.delete(theProject);

    }

    @Override
    public Project findById(int id) {
        return projectRepository.findById(id).orElseThrow(
                () -> new NoSuchElementException("Project with id " + id + " not found.")
        );
    }

    @Override
    public List<Project> findAll() {
        return projectRepository.findAll();
    }


    // Retrieve the user's projects with optional state and partial name filters
    @Override
    public List<Project> retrieveUserProjects(
            int userId, String projectState, String projectName) {

        if (projectState != null && projectName != null) {
            return projectRepository
                    .findByAppUser_UserIdAndProjectStateAndProjectNameContainingIgnoreCase(
                            userId, projectState, projectName);

        } else if (projectState != null) {
            return projectRepository
                    .findByAppUser_UserIdAndProjectState(userId, projectState);

        } else if (projectName != null) {
            return projectRepository
                    .findByAppUser_UserIdAndProjectNameContainingIgnoreCase(
                            userId, projectName);

        } else {
            return projectRepository.findByAppUser_UserId(userId);
        }
    }


    // Retrieve a project of a user
    @Override
    public Project retrieveUserProject(int projectId, int userId) {
        return projectRepository
                .findByProjectIdAndAppUser_UserId(projectId,userId)
                .orElseThrow(() -> new NoSuchElementException("Project not found."));
    }

}
