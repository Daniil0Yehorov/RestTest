package com.exampleresttest.demo.service;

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

//Junit test without bd and controller *only logic*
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
    @Test
    void updatePost_ShouldUpdateWhenExists() {
        Post existing = Post.builder().id(1L).title("Old").content("Old").author("Author").build();
        PostDto dto = new PostDto("New", "New Content", "Author");

        when(postRepository.findById(1L)).thenReturn(Optional.of(existing));
        when(postRepository.save(existing)).thenReturn(existing);

        Post result = postService.updatePost(1L, dto);

        assertThat(result.getTitle()).isEqualTo("New");
        assertThat(result.getContent()).isEqualTo("New Content");
        verify(postRepository, times(1)).save(existing);
    }

    @Test
    void updatePost_ShouldReturnNullWhenNotExists() {
        PostDto dto = new PostDto("New", "Content", "Author");

        when(postRepository.findById(99L)).thenReturn(Optional.empty());

        Post result = postService.updatePost(99L, dto);

        assertThat(result).isNull();
        verify(postRepository, never()).save(any());
    }

    @Test
    void deletePost_ShouldReturnTrueWhenExists() {
        when(postRepository.existsById(1L)).thenReturn(true);

        boolean result = postService.deletePost(1L);

        assertThat(result).isTrue();
        verify(postRepository, times(1)).deleteById(1L);
    }

    @Test
    void deletePost_ShouldReturnFalseWhenNotExists() {
        when(postRepository.existsById(99L)).thenReturn(false);

        boolean result = postService.deletePost(99L);

        assertThat(result).isFalse();
        verify(postRepository, never()).deleteById(any());
    }
}