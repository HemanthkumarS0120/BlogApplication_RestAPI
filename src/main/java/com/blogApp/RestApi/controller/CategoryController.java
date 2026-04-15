package com.blogApp.RestApi.controller;

import com.blogApp.RestApi.dto.CategoryDto;
import com.blogApp.RestApi.service.CategoryService;
import jakarta.validation.Valid;
import lombok.Getter;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/categories")
public class CategoryController {

    private CategoryService categoryService;

    public CategoryController(CategoryService categoryService) {
        this.categoryService = categoryService;
    }

    //Build AddCategory Rest API

    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<CategoryDto> addCategory(@RequestBody CategoryDto categoryDto){
        CategoryDto savedCategory = categoryService.addCategory(categoryDto);
        return new ResponseEntity<>(savedCategory, HttpStatus.CREATED);
    }

    //Build Get Category rest API

    @GetMapping("{id}")
    public ResponseEntity<CategoryDto> getCategory(@PathVariable("id") Long categoryId){
        CategoryDto categoryDto= categoryService.getCategory(categoryId);
        return ResponseEntity.ok(categoryDto);
    }

    //Build Get All categories Rest API
    @GetMapping
    public ResponseEntity<List<CategoryDto>> getAllCategories(){
        //List<CategoryDto> categories = categoryService.getAllCategories();
        return ResponseEntity.ok(categoryService.getAllCategories());
    }


    //Build Update Category Rest API
    @PreAuthorize("hasRole('ADMIN')")
    @PutMapping("/updateCategory/{id}")
    public ResponseEntity<CategoryDto> updateCategoryByID(@RequestBody CategoryDto categoryDto, @PathVariable(name = "id") Long id){
        return ResponseEntity.ok(categoryService.updateCategory(categoryDto,id));
    }

    //Build Delete category by id Rest API
    @PreAuthorize("hasRole('ADMIN')")
    @DeleteMapping("/deleteCategory/{id}")
    public ResponseEntity<String> deleteCategory(@PathVariable(name = "id") long id){
        categoryService.deleteCategory(id);
        return new ResponseEntity<>("Category has been deleted successfully",HttpStatus.OK);
    }
}
