package com.asia.forum.boardgames.dao.impl.hibernate;

import com.asia.forum.boardgames.dao.ITopicDAO;
import com.asia.forum.boardgames.model.Topic;
import lombok.RequiredArgsConstructor;
import org.hibernate.Session;
import org.hibernate.SessionFactory;
import org.springframework.context.annotation.Primary;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
@RequiredArgsConstructor
@Primary
public class TopicDAO implements ITopicDAO {
    private final SessionFactory sessionFactory;

    private final String GET_BY_ID_HQL = "FROM com.asia.forum.boardgames.model.Topic WHERE id = :id";
    private final String GET_ALL_HQL = "FROM com.asia.forum.boardgames.model.Topic ORDER BY date DESC";
    private final String GET_BY_AUTHOR_HQL = "FROM com.asia.forum.boardgames.model.Topic WHERE author.login = :author ORDER BY date DESC";
    private final String FIND_BY_TITLE_CONTAINING_HQL = "FROM com.asia.forum.boardgames.model.Topic WHERE LOWER(title) LIKE LOWER(:query) ORDER BY date DESC";

    @Override
    public Optional<Topic> mergeTopic(Topic topic) {
        Session session = this.sessionFactory.openSession();
        try {
            session.beginTransaction();
            if (topic.getPosts() != null) {
                topic.getPosts().forEach(post -> post.setTopic(topic));
            }

            if (topic.getPosts() != null) {
                topic.getPosts().forEach(post -> post.setTopic(topic));
            }

            Topic mergedTopic = session.merge(topic);
            session.getTransaction().commit();
            return Optional.of(mergedTopic);
        } catch (Exception e) {
            session.getTransaction().rollback();
        } finally {
            session.close();
        }
        return Optional.empty();
    }

    @Override
    public Optional<Topic> getById(int id) {
        try (Session session = sessionFactory.openSession()) {
            Topic topic = session.createQuery(GET_BY_ID_HQL, Topic.class)
                    .setParameter("id", id)
                    .uniqueResult();
            return Optional.ofNullable(topic);
        }
    }

    @Override
    public List<Topic> getAll() {
        try (Session session = sessionFactory.openSession()) {
            return session.createQuery(GET_ALL_HQL, Topic.class).list();
        }
    }

    @Override
    public List<Topic> getTopicsByAuthor(String author) {
        try (Session session = sessionFactory.openSession()) {
            return session.createQuery(GET_BY_AUTHOR_HQL, Topic.class)
                    .setParameter("author", author)
                    .list();
        }
    }

    @Override
    public List<Topic> findTopicsByTitleContaining(String query) {
        try (Session session = sessionFactory.openSession()) {
            return session.createQuery(FIND_BY_TITLE_CONTAINING_HQL, Topic.class)
                    .setParameter("query", "%" + query + "%")
                    .list();
        }
    }
}
