package com.exampleresttest.demo.controller;
import com.exampleresttest.controller.PostController;
import com.exampleresttest.model.DTO.PostDto;
import com.exampleresttest.model.Post;
import com.exampleresttest.service.PostService;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;

import static org.mockito.BDDMockito.given;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(controllers = PostController.class)
@ActiveProfiles("test")
class PostControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private PostService postService;

    @Autowired
    private ObjectMapper objectMapper;

    @Test
    void shouldReturnAllPosts() throws Exception {
        given(postService.getAllPosts()).willReturn(
                List.of(Post.builder().id(1L).title("Test").author("Admin").content("Content").build())
        );

        mockMvc.perform(get("/api/posts"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].title").value("Test"));
    }

    @Test
    void shouldCreatePost() throws Exception {
        PostDto dto = new PostDto("New Title", "Content", "Author");
        Post saved = Post.builder().id(10L).title("New Title").content("Content").author("Author").build();

        given(postService.createPost(Mockito.any(PostDto.class))).willReturn(saved);

        mockMvc.perform(post("/api/posts")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(dto)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(10L))
                .andExpect(jsonPath("$.title").value("New Title"));
    }
    @Test
    void shouldReturnPostById() throws Exception {
        Post post = Post.builder().id(1L).title("Test").build();
        given(postService.getPostById(1L)).willReturn(post);

        mockMvc.perform(get("/api/posts/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.title").value("Test"));
    }

    @Test
    void shouldReturnNullForNonExistingPost() throws Exception {
        given(postService.getPostById(99L)).willReturn(null);

        mockMvc.perform(get("/api/posts/99"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").doesNotExist());
    }

    @Test
    void shouldUpdatePost() throws Exception {
        PostDto dto = new PostDto("Updated", "Content", "Author");
        Post updated = Post.builder().id(1L).title("Updated").content("Content").author("Author").build();

        given(postService.updatePost(Mockito.eq(1L), Mockito.any(PostDto.class))).willReturn(updated);

        mockMvc.perform(put("/api/posts/1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(dto)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.title").value("Updated"));
    }

    @Test
    void shouldReturnNullWhenUpdatingNonExistingPost() throws Exception {
        PostDto dto = new PostDto("Updated", "Content", "Author");
        given(postService.updatePost(Mockito.eq(99L), Mockito.any(PostDto.class))).willReturn(null);

        mockMvc.perform(put("/api/posts/99")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(dto)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").doesNotExist());
    }

    @Test
    void shouldDeletePost() throws Exception {
        given(postService.deletePost(1L)).willReturn(true);

        mockMvc.perform(delete("/api/posts/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").value("Post 1 deleted."));
    }

    @Test
    void shouldReturnNotFoundWhenDeletingNonExistingPost() throws Exception {
        given(postService.deletePost(99L)).willReturn(false);

        mockMvc.perform(delete("/api/posts/99"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").value("Post not found."));
    }
}