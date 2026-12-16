package com.uep.sors.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;

/** The author is always the signed-in user (from the JWT), never taken from the request. */
@JsonIgnoreProperties(ignoreUnknown = true)
public record ArticleRequest(@NotBlank(message = "Title is required") String title,
                             String content,
                             @NotBlank(message = "Choose a category")
                             @Pattern(regexp = "News|Event|Achievement|Announcement", message = "Choose a category")
                             String category, String imageUrl, Long organizationId,
                             @Pattern(regexp = "^https?://\\S+$", message = "Enter the full link, starting with https://")
                             String sourceUrl) { }
