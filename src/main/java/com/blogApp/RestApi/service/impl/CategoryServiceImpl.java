package com.blogApp.RestApi.service.impl;

import com.blogApp.RestApi.dto.CategoryDto;
import com.blogApp.RestApi.entity.Category;
import com.blogApp.RestApi.exception.ResourceNotFoundException;
import com.blogApp.RestApi.respository.CategoryRepository;
import com.blogApp.RestApi.service.CategoryService;
import lombok.Setter;
import org.modelmapper.ModelMapper;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class CategoryServiceImpl implements CategoryService {

    private CategoryRepository categoryRepository;
    private ModelMapper modelMapper;

    public CategoryServiceImpl(CategoryRepository categoryRepository, ModelMapper modelMapper) {
        this.categoryRepository = categoryRepository;
        this.modelMapper = modelMapper;
    }

    @Override
    public CategoryDto addCategory(CategoryDto categoryDto) {
        Category category = modelMapper.map(categoryDto,Category.class);
        Category savedCategory = categoryRepository.save(category);
        return modelMapper.map(savedCategory,CategoryDto.class);
    }

    @Override
    public CategoryDto getCategory(Long categoryId) {
      Category category =   categoryRepository
                .findById(categoryId).orElseThrow(()->new ResourceNotFoundException("Category","id",categoryId));

      return modelMapper.map(category,CategoryDto.class);
    }

    @Override
    public List<CategoryDto> getAllCategories() {
        List<Category> categories = categoryRepository.findAll();
        return categories.stream().map(category -> modelMapper.map(category,CategoryDto.class)).collect(Collectors.toList());
    }

    @Override
    public CategoryDto updateCategory(CategoryDto categoryDto, Long id) {

        System.out.println("Inside Category service :::"+id+"  " +categoryDto.toString());
        //get the category from DB and throw exception if not found
        Category category = categoryRepository.findById(id).
                orElseThrow(()-> new ResourceNotFoundException("Category","id",id));

        category.setDescription(categoryDto.getDescription());
        category.setName(categoryDto.getName());

        Category updatedCategory = categoryRepository.save(category);

        return modelMapper.map(updatedCategory,CategoryDto.class);
    }

    @Override
    public void deleteCategory(Long id) {
        Category category = categoryRepository.findById(id).orElseThrow(()->new ResourceNotFoundException("Category","id",id));
        categoryRepository.delete(category);
    }
}
