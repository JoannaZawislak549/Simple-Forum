package com.asia.forum.boardgames.dao;

import com.asia.forum.boardgames.model.Post;

import java.util.List;
import java.util.Optional;

public interface IPostDAO2 {
    Optional<Post> mergePost(Post post);
    Optional<Post> getById(int id);
    List<Post> getAll();
    List<Post> getAllPostsForTopicId(int topicId);
    Optional<Post> getLatestPostForTopicId(int topicId);
    Optional<Post> updatePost(int topicId, int postId, String newContent);
    Optional<Post> deletePost(int topicId, int postId);
    Optional<Post> getPost(int topicId, int postId);
    List<Post> getPostsByAuthor(String author);
    boolean hasPostsContaining(int topicId, String query);
}
