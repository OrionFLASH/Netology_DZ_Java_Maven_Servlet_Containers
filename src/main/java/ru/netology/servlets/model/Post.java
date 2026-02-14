package ru.netology.servlets.model;

import java.util.Objects;

/**
 * Модель поста для In-Memory CRUD.
 * Содержит идентификатор и текстовое содержимое.
 */
public final class Post {

    /** Идентификатор поста; 0 означает «новый пост» при создании. */
    private long id;
    /** Текстовое содержимое поста. */
    private String content;

    public Post() {
        this(0L, "");
    }

    public Post(long id, String content) {
        this.id = id;
        this.content = content == null ? "" : content;
    }

    public long getId() {
        return id;
    }

    public void setId(long id) {
        this.id = id;
    }

    public String getContent() {
        return content;
    }

    public void setContent(String content) {
        this.content = content == null ? "" : content;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        Post post = (Post) o;
        return id == post.id && Objects.equals(content, post.content);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id, content);
    }
}
