package com.exampleresttest.demo.controller;

import com.exampleresttest.model.DTO.PostDto;
import com.exampleresttest.model.Post;
import com.exampleresttest.repository.PostRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.client.TestRestTemplate;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.http.*;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
//integration Test
@SpringBootTest(
        webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT,
        properties = "spring.config.name=application-test"
)
public class PostControllerIntegrationTest {

    @LocalServerPort
    private int port;

    @Autowired
    private TestRestTemplate restTemplate;

    @Autowired
    private PostRepository postRepository;

    private String getBaseUrl() {
        return "http://localhost:" + port + "/api/posts";
    }

    @Test
    void testGetAllPosts() {
        ResponseEntity<Post[]> response = restTemplate.getForEntity(getBaseUrl(), Post[].class);
        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(response.getBody()).isNotEmpty();
    }

    @Test
    void testCreatePost() {
        PostDto dto = new PostDto("Test Title", "Test Content", "Tester");

        ResponseEntity<Post> response = restTemplate.postForEntity(getBaseUrl(), dto, Post.class);

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(response.getBody()).isNotNull();
        assertThat(response.getBody().getId()).isNotNull();
        assertThat(response.getBody().getTitle()).isEqualTo("Test Title");

        List<Post> posts = postRepository.findAll();
        assertThat(posts).extracting(Post::getTitle).contains("Test Title");
    }

    @Test
    void testUpdatePost() {
        Post existing = postRepository.save(Post.builder()
                .title("Old Title")
                .content("Old Content")
                .author("Author")
                .build());

        PostDto dto = new PostDto("Updated Title", "Updated Content", "Author");

        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        HttpEntity<PostDto> requestEntity = new HttpEntity<>(dto, headers);

        ResponseEntity<Post> response = restTemplate.exchange(
                getBaseUrl() + "/" + existing.getId(),
                HttpMethod.PUT,
                requestEntity,
                Post.class
        );

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(response.getBody().getTitle()).isEqualTo("Updated Title");
    }

    @Test
    void testDeletePost() {
        Post existing = postRepository.save(Post.builder()
                .title("To Delete")
                .content("Some content")
                .author("Author")
                .build());

        ResponseEntity<String> response = restTemplate.exchange(
                getBaseUrl() + "/" + existing.getId(),
                HttpMethod.DELETE,
                null,
                String.class
        );

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(response.getBody()).contains("deleted");
        assertThat(postRepository.existsById(existing.getId())).isFalse();
    }
}