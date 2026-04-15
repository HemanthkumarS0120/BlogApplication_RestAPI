package com.blogApp.RestApi.service;

import com.blogApp.RestApi.dto.PostDto;
import com.blogApp.RestApi.dto.PostResponse;

import java.util.List;

public interface PostService {
    PostDto createPost(PostDto postDto);
    List<PostDto> getAllPosts();
    PostResponse getAllPostsWithPaginationAndSorting(int pageNo, int pageSize, String sortBy,String sortDir);
    PostDto getPostById(long id);
    PostDto updatePost(PostDto postDto, long id);
    void deletePostById(long id);

    List<PostDto> getPostsByCategory(Long categoryId);
}
