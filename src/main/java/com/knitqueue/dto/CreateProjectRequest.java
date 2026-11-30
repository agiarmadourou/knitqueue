package com.knitqueue.dto;

public record CreateProjectRequest(
        String projectName,
        String notes,
        String referenceUrl,
        String imageUrl,
        String projectState
) {}
