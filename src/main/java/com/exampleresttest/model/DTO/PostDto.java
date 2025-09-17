package com.exampleresttest.model.DTO;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class PostDto {
    private String title;
    private String content;
    private String author;

    public PostDto() {}

    public PostDto(String title, String content, String author) {
        this.title = title;
        this.content = content;
        this.author = author;
    }

}