package com.exampleresttest.demo.repository;

import com.exampleresttest.model.Post;
import com.exampleresttest.repository.PostRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.jdbc.AutoConfigureTestDatabase;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

//Jpa repository test
@DataJpaTest
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.ANY)
class PostRepositoryTest {

    @Autowired
    private PostRepository postRepository;

    @Test
    void shouldSaveAndFindPost() {
        Post post = Post.builder().title("RepoTest").content("Content").author("Tester").build();
        postRepository.save(post);

        List<Post> posts = postRepository.findAll();
        assertThat(posts).extracting(Post::getTitle).contains("RepoTest");
    }
}