package com.blogApp.RestApi;

import com.blogApp.RestApi.entity.Role;
import com.blogApp.RestApi.respository.RoleRepository;
import io.swagger.v3.oas.annotations.ExternalDocumentation;
import io.swagger.v3.oas.annotations.OpenAPIDefinition;
import io.swagger.v3.oas.annotations.info.Contact;
import io.swagger.v3.oas.annotations.info.Info;
import io.swagger.v3.oas.annotations.info.License;
import org.modelmapper.ModelMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;

@SpringBootApplication
//Added as part of the Swagger Rest API documentation (General API Information)
@OpenAPIDefinition(info = @Info(title = "Spring Boot Blog APP REST APIs",
		description = "Spring Boot Blog App REST APIs Documentation",
		version = "v1.0",
		contact = @Contact(name = "Hemanth",
				email = "hemanth@gmail.com",
				url = "https://www.javaguides.net"
		),
		license = @License(
				name = "Apache 2.0",
				url = "https://www.javaguides.net/license"
		)
),
	externalDocs = @ExternalDocumentation(
			description = "Spring Boot Blog App Documentation",
			url = "https://github.com"

	)
)
public class RestApiApplication implements CommandLineRunner {

	@Bean
	public ModelMapper modelMapper(){
		return new ModelMapper();
	}
	public static void main(String[] args) {

		SpringApplication.run(RestApiApplication.class, args);
	}

	@Autowired
	private RoleRepository roleRepository;

	@Override
	public void run(String... args) throws Exception {
		Role adminRole = new Role();
		adminRole.setName("ROLE_ADMIN");
		roleRepository.save(adminRole);

		Role userRole = new Role();
		userRole.setName("ROLE_USER");
		roleRepository.save(userRole);

	}
}
