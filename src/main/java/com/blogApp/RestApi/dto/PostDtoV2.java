package com.blogApp.RestApi.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.Size;
import lombok.Data;

import java.util.List;
import java.util.Set;

@Data
public class PostDtoV2 {

    private long id;


    //Title should not be empty or null
    //Title should have atleast 2 characters
    @NotEmpty
    @Size(min = 2 , message="Post title should have atleast 2 characters")
    private String title;


    //Description should not be empty or null
    //Description should have atleast 10 characters
    @NotEmpty
    @Size(min = 10,message = "Post description should have atleast 10 characters")
    private String description;

    //content should not be empty or null
    @NotEmpty
    private String content;

    private Set<CommentDto> comments;

    @Schema(
            description = "Blog Post Category"
    )
    private Long categoryId;

    private List<String> tags;
}
