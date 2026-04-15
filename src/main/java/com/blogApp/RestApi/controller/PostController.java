package com.blogApp.RestApi.controller;

import com.blogApp.RestApi.dto.PostDto;
import com.blogApp.RestApi.dto.PostDtoV2;
import com.blogApp.RestApi.dto.PostResponse;
import com.blogApp.RestApi.service.PostService;
import com.blogApp.RestApi.utils.AppConstants;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.ArrayList;
import java.util.List;

@RestController
@RequestMapping("/api")
//added as part of the Customizing Swagger Rest API documentation
@Tag(
        name = "CRUD Rest APIs for POST Resource"
)
public class PostController {

    private PostService postService;

    public PostController(PostService postService) {
        this.postService = postService;
    }

    //added as part of the Customizing Swagger Rest API documentation
    @Operation(
            summary = "Create Post REST API",
            description = "Create Post REST API is used to save post to Database"
    )
    @ApiResponse(
            responseCode = "201",
            description = "Http Status 201 Created"
    )
    //added as part of the Swagger Rest API documentation (to enable the bearer token)
    @SecurityRequirement(
            name = "Bearer Authentication"
    )
    //create blog post
    @PreAuthorize("hasRole('ADMIN')")
    @PostMapping("/posts")
    public ResponseEntity<PostDto> createPost(@Valid @RequestBody PostDto postDto){
     return new ResponseEntity<>(postService.createPost(postDto), HttpStatus.CREATED);
    }


    //added as part of the Customizing Swagger Rest API documentation
    @Operation(
            summary = "get all posts REST API",
            description = "Get all Posts REST API is used to fetch all posts from Database"
    )
    @ApiResponse(
            responseCode = "200",
            description = "Http Status 200 Success"
    )
    //get all posts RestApi
    @GetMapping("/getPosts")
    public List<PostDto> getAllPosts(){
        return postService.getAllPosts();
    }


    @GetMapping("/getPostsWithPagination")
    public PostResponse getAllPostsWithPaginationAndSorting(@RequestParam(value = "pageNo",defaultValue = AppConstants.DEFAULT_PAGE_NUMBER,required = false) int pageNo,
                                                            @RequestParam(value = "pageSize",defaultValue = AppConstants.DEFAULT_PAGE_SIZE,required = false) int pageSize,
                                                            @RequestParam(value = "sortBy", defaultValue = AppConstants.DEFAULT_SORT_BY , required = false) String sortBy,
                                                            @RequestParam(value = "sortDir",defaultValue = AppConstants.DEFAULT_SORT_DIRECTION, required = false) String sortDir
    ){
        return postService.getAllPostsWithPaginationAndSorting(pageNo,pageSize,sortBy,sortDir);
    }


    //added as part of the Customizing Swagger Rest API documentation
    @Operation(
            summary = "get Post by  ID REST API",
            description = "Get POST by ID REST API is used to get a single post from Database"
    )
    @ApiResponse(
            responseCode = "200",
            description = "Http Status 200 Success"
    )

    //get post by Id RestApi
    @GetMapping("/getPosts/{id}")
    public ResponseEntity<PostDto> getPostById(@PathVariable(name = "id") long id){
        return ResponseEntity.ok(postService.getPostById(id));
    }


    //-------- Rest API Versioning through Content Negotiation
/*   @GetMapping(value = "/getPosts/{id}" ,produces = "application/vnd.company.v1+json")
    public ResponseEntity<PostDto> getPostById(@PathVariable(name = "id") long id){
        return ResponseEntity.ok(postService.getPostById(id));
    }

    @GetMapping(value = "/getPosts/{id}" ,produces = "application/vnd.company.v2+json")
    public ResponseEntity<PostDtoV2> getPostByIdV2(@PathVariable(name = "id") long id){
        PostDto postDto= postService.getPostById(id);
        PostDtoV2 postDtoV2 = new PostDtoV2();
        postDtoV2.setId(postDto.getId());
        postDtoV2.setTitle(postDto.getTitle());
        postDtoV2.setDescription(postDto.getDescription());
        postDtoV2.setContent(postDto.getContent());

        List<String> tags = new ArrayList<>();
        tags.add("Java");
        tags.add("Spring Boot");
        tags.add("AWS");
        postDtoV2.setTags(tags);
        return ResponseEntity.ok(postDtoV2);
    }*/

    //-------- Rest API Versioning through Custom headers
/*    @GetMapping(value = "/getPosts/{id}" ,headers = "X-API-VERSION=1")
    public ResponseEntity<PostDto> getPostById(@PathVariable(name = "id") long id){
        return ResponseEntity.ok(postService.getPostById(id));
    }

    @GetMapping(value = "/getPosts/{id}" , headers = "X-API-VERSION=2")
    public ResponseEntity<PostDtoV2> getPostByIdV2(@PathVariable(name = "id") long id){
        PostDto postDto= postService.getPostById(id);
        PostDtoV2 postDtoV2 = new PostDtoV2();
        postDtoV2.setId(postDto.getId());
        postDtoV2.setTitle(postDto.getTitle());
        postDtoV2.setDescription(postDto.getDescription());
        postDtoV2.setContent(postDto.getContent());

        List<String> tags = new ArrayList<>();
        tags.add("Java");
        tags.add("Spring Boot");
        tags.add("AWS");
        postDtoV2.setTags(tags);
        return ResponseEntity.ok(postDtoV2);
    }*/


    // -------------- Rest API Versioning through Query Params
/*    @GetMapping(value = "/getPosts/{id}" ,params = "version=1")
    public ResponseEntity<PostDto> getPostById(@PathVariable(name = "id") long id){
        return ResponseEntity.ok(postService.getPostById(id));
    }

    @GetMapping(value = "/getPosts/{id}" , params = "version=2")
    public ResponseEntity<PostDtoV2> getPostByIdV2(@PathVariable(name = "id") long id){
        PostDto postDto= postService.getPostById(id);
        PostDtoV2 postDtoV2 = new PostDtoV2();
        postDtoV2.setId(postDto.getId());
        postDtoV2.setTitle(postDto.getTitle());
        postDtoV2.setDescription(postDto.getDescription());
        postDtoV2.setContent(postDto.getContent());

        List<String> tags = new ArrayList<>();
        tags.add("Java");
        tags.add("Spring Boot");
        tags.add("AWS");
        postDtoV2.setTags(tags);
        return ResponseEntity.ok(postDtoV2);
    }*/



    // -------------------  Rest API Versioning through Uri Path
  /*  @GetMapping("/v2/getPosts/{id}")
    public ResponseEntity<PostDtoV2> getPostByIdV2(@PathVariable(name = "id") long id){
        PostDto postDto= postService.getPostById(id);
        PostDtoV2 postDtoV2 = new PostDtoV2();
        postDtoV2.setId(postDto.getId());
        postDtoV2.setTitle(postDto.getTitle());
        postDtoV2.setDescription(postDto.getDescription());
        postDtoV2.setContent(postDto.getContent());

        List<String> tags = new ArrayList<>();
        tags.add("Java");
        tags.add("Spring Boot");
        tags.add("AWS");
        postDtoV2.setTags(tags);
        return ResponseEntity.ok(postDtoV2);
    }

    //get post by Id RestApi
    //Add v1 in the URL starting to version the existing API and then create another version(v2) of the API
    // After (/api/) add the version for the versioning of the REST API through API path
    @GetMapping("/v1/getPosts/{id}")
    public ResponseEntity<PostDto> getPostById(@PathVariable(name = "id") long id){
        return ResponseEntity.ok(postService.getPostById(id));
    }*/


    //added as part of the Customizing Swagger Rest API documentation
    @Operation(
            summary = "Update Post REST API",
            description = "Update POST REST API is used to update particular post in the Database"
    )
    @ApiResponse(
            responseCode = "200",
            description = "Http Status 200 Success"
    )
    @SecurityRequirement(name = "Bearer Authentication")
    //update post by id RestApi
    @PreAuthorize("hasRole('ADMIN')")
    @PutMapping("/updatePost/{id}")
    public ResponseEntity<PostDto> updatePost(@Valid @RequestBody PostDto postDto, @PathVariable(name = "id") long id){

        PostDto postResponse = postService.updatePost(postDto,id);
        return new ResponseEntity<>(postResponse,HttpStatus.OK);
    }


    //added as part of the Customizing Swagger Rest API documentation
    @Operation(
            summary = "Delete POST Rest API",
            description = "Delete POST REST API is used to get a Delete particular post from Database"
    )
    @ApiResponse(
            responseCode = "200",
            description = "Http Status 200 Success"
    )
    @SecurityRequirement(name = "Bearer Authentication")
    @PreAuthorize("hasRole('ADMIN')")
    @DeleteMapping("/deletePost/{id}")
    public ResponseEntity<String> deletePost(@PathVariable(name = "id") long id){
        postService.deletePostById(id);

        return new  ResponseEntity<>("Post entity deleted successfully",HttpStatus.OK);
    }

    // Build Gets Posts by Category REST API
    @GetMapping("getPosts/category/{categoryId}")
    public ResponseEntity<List<PostDto>> getPostsByCategory(@PathVariable(name = "categoryId") Long categoryId){
        List<PostDto> postDtos = postService.getPostsByCategory(categoryId);
        return ResponseEntity.ok(postDtos);
    }
}
