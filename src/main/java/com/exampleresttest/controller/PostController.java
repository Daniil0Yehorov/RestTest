package com.exampleresttest.controller;

import com.exampleresttest.service.PostService;
import com.exampleresttest.model.DTO.PostDto;
import com.exampleresttest.model.Post;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/posts")
public class PostController {

    private final PostService postService;

    public PostController(PostService postService) {
        this.postService = postService;
    }

    @GetMapping
    public List<Post> getAllPosts() {
        return postService.getAllPosts();
    }

    @PostMapping
    public Post createPost(@RequestBody PostDto dto) {
        return postService.createPost(dto);
    }

    @GetMapping("/{id}")
    public Post getPostById(@PathVariable Long id) {
        return postService.getPostById(id);
    }

    @PutMapping("/{id}")
    public Post updatePost(@PathVariable Long id, @RequestBody PostDto dto) {
        return postService.updatePost(id, dto);
    }

    @DeleteMapping("/{id}")
    public String deletePost(@PathVariable Long id) {
        return postService.deletePost(id)
                ? "Post " + id + " deleted."
                : "Post not found.";
    }
}
