package com.asia.forum.boardgames.dao;

import com.asia.forum.boardgames.model.Topic;

import java.util.List;
import java.util.Optional;

public interface ITopicDAO2 {
    Optional<Topic> mergeTopic(Topic topic);
    Optional<Topic> getById(int id);
    List<Topic> getAll();
    List<Topic> getTopicsByAuthor(String author);
    List<Topic> findTopicsByTitleContaining(String query);
}
