package com.exampleresttest;

import com.exampleresttest.model.Post;
import com.exampleresttest.repository.PostRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Profile;

@SpringBootApplication
public class ResttestApplication {

	public static void main(String[] args) {
		SpringApplication.run(ResttestApplication.class, args);
	}

	@Bean
	@Profile("!test")
	CommandLineRunner initData(PostRepository postRepository) {
		return args -> {
			postRepository.save(Post.builder()
					.title("First Post")
					.content("First Post content")
					.author("Admin")
					.build());

			postRepository.save(Post.builder()
					.title("Spring Boot")
					.content("Bla blabla")
					.author("Alice")
					.build());
		};
	}
}
