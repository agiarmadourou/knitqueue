package com.knitqueue.controller;

import com.knitqueue.dto.CreateProjectRequest;
import com.knitqueue.dto.ProjectResponse;
import com.knitqueue.entity.AppUser;
import com.knitqueue.entity.Project;
import com.knitqueue.service.AppUserService;
import com.knitqueue.service.ProjectService;
import java.net.URI;
import java.util.List;
import java.util.Map;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api")
public class ProjectController {
    private final ProjectService projectService;
    private final AppUserService appUserService;

    public ProjectController(ProjectService projectService, AppUserService appUserService) {
        this.projectService = projectService;
        this.appUserService = appUserService;
    }

    @PostMapping("/projects")
    public ResponseEntity<ProjectResponse> addProject(@RequestBody CreateProjectRequest createProjectRequest,
                                                      Authentication authentication) {
        String email = authentication.getName();
        AppUser appUser = appUserService.findByEmail(email);
        Project newProject = new Project(
                appUser,
                createProjectRequest.projectName(),
                createProjectRequest.notes(),
                createProjectRequest.referenceUrl(),
                createProjectRequest.imageUrl(),
                createProjectRequest.projectState());

        Project savedProject = projectService.save(newProject);

        ProjectResponse response = toProjectResponse(savedProject);

        URI location = URI.create("/api/projects/" + savedProject.getProjectId());

        return ResponseEntity.created(location).body(response);
    }

    @GetMapping("/projects/{projectId}")
    public ProjectResponse getProject(@PathVariable int projectId, Authentication authentication) {
        String email = authentication.getName();
        AppUser appUser = appUserService.findByEmail(email);
        Project theProject = projectService.retrieveUserProject(projectId,appUser.getUserId());

        return toProjectResponse(theProject);
    }

    // expose all user's projects filtered optionally by state and/or partial name
    @GetMapping("/projects")
    public List<ProjectResponse> getAllProjects(Authentication authentication,
                                                @RequestParam(required = false) String state,
                                                @RequestParam(required = false) String name) {
        String email = authentication.getName();
        AppUser appUser = appUserService.findByEmail(email);
        List<Project> theProjects = projectService.retrieveUserProjects(
                appUser.getUserId(), state, name);

        return  theProjects.stream()
                .map(this::toProjectResponse)
                .toList();
    }


    @PatchMapping("/projects/{projectId}")
    public ProjectResponse updateProject(
            @RequestBody Map<String, String> changes,
            @PathVariable int projectId,
            Authentication authentication) {
        String email = authentication.getName();
        AppUser appUser = appUserService.findByEmail(email);

        Project updatedProject = projectService.update(projectId, appUser.getUserId(),changes);
        return toProjectResponse(updatedProject);
    }

    @DeleteMapping("/projects/{projectId}")
    public ResponseEntity<Void> deleteProject(@PathVariable int projectId,
                                                         Authentication authentication,
                                                         @RequestParam(defaultValue = "false") boolean confirm) {
        String email = authentication.getName();
        AppUser appUser = appUserService.findByEmail(email);

        projectService.delete(projectId,appUser.getUserId(),confirm);

        return ResponseEntity.noContent().build();
    }


    // helper method to extract the mapping logic
    private ProjectResponse toProjectResponse(Project project) {
        return new ProjectResponse(
                project.getProjectId(),
                project.getProjectName(),
                project.getNotes(),
                project.getReferenceUrl(),
                project.getImageUrl(),
                project.getProjectState()
        );
    }

}
