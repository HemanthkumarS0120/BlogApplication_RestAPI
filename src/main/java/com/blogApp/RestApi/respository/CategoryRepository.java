package com.blogApp.RestApi.respository;

import com.blogApp.RestApi.entity.Category;
import org.springframework.data.jpa.repository.JpaRepository;

public interface CategoryRepository extends JpaRepository<Category,Long> {
}
