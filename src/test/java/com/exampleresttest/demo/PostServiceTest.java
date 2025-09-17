package com.exampleresttest.demo;

import com.exampleresttest.model.DTO.PostDto;
import com.exampleresttest.model.Post;
import com.exampleresttest.repository.PostRepository;
import com.exampleresttest.service.PostService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.*;

//Junit test without bd and controller *onlu logic*
@ExtendWith(MockitoExtension.class)
class PostServiceTest {

    @Mock
    private PostRepository postRepository;

    @InjectMocks
    private PostService postService;

    @Test
    void createPost_ShouldSaveAndReturnPost() {
        PostDto dto = new PostDto("Title", "Content", "Author");
        Post saved = Post.builder().id(1L).title("Title").content("Content").author("Author").build();

        when(postRepository.save(any(Post.class))).thenReturn(saved);

        Post result = postService.createPost(dto);

        assertThat(result.getId()).isEqualTo(1L);
        assertThat(result.getTitle()).isEqualTo("Title");
        verify(postRepository, times(1)).save(any(Post.class));
    }

    @Test
    void getPostById_ShouldReturnPostIfExists() {
        Post post = Post.builder().id(2L).title("Test").build();
        when(postRepository.findById(2L)).thenReturn(Optional.of(post));

        Post result = postService.getPostById(2L);

        assertThat(result).isNotNull();
        assertThat(result.getTitle()).isEqualTo("Test");
    }
}