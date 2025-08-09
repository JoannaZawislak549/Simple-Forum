package com.asia.forum.boardgames.dao.impl.hibernate;

import com.asia.forum.boardgames.dao.IPostDAO;
import com.asia.forum.boardgames.model.Post;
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
public class PostDAO implements IPostDAO {
    private final SessionFactory sessionFactory;

    private final String GET_BY_ID_HQL = "FROM com.asia.forum.boardgames.model.Post WHERE id = :id";
    private final String GET_ALL_HQL = "FROM com.asia.forum.boardgames.model.Post ORDER BY date DESC";
    private final String GET_ALL_FOR_TOPIC_HQL = "FROM com.asia.forum.boardgames.model.Post WHERE topic.id = :topicId ORDER BY date ASC";
    private final String GET_LATEST_FOR_TOPIC_HQL = "FROM com.asia.forum.boardgames.model.Post WHERE topic.id = :topicId ORDER BY date DESC";
    private final String GET_BY_AUTHOR_HQL = "FROM com.asia.forum.boardgames.model.Post WHERE author.login = :author ORDER BY date DESC";
    private final String HAS_POSTS_CONTAINING_HQL = "SELECT COUNT(p) FROM com.asia.forum.boardgames.model.Post p WHERE p.topic.id = :topicId AND LOWER(p.content) LIKE LOWER(:query)";

    @Override
    public Optional<Post> mergePost(Post post) {
        Session session = this.sessionFactory.openSession();
        try {
            session.beginTransaction();
            Post mergedPost = session.merge(post);
            session.getTransaction().commit();
            return Optional.of(mergedPost);
        } catch (Exception e) {
            session.getTransaction().rollback();
        } finally {
            session.close();
        }
        return Optional.empty();
    }

    @Override
    public Optional<Post> getById(int id) {
        try (Session session = sessionFactory.openSession()) {
            Post post = session.createQuery(GET_BY_ID_HQL, Post.class)
                    .setParameter("id", id)
                    .uniqueResult();
            return Optional.ofNullable(post);
        }
    }

    @Override
    public List<Post> getAll() {
        try (Session session = sessionFactory.openSession()) {
            return session.createQuery(GET_ALL_HQL, Post.class).list();
        }
    }

    @Override
    public List<Post> getAllPostsForTopicId(int topicId) {
        try (Session session = sessionFactory.openSession()) {
            return session.createQuery(GET_ALL_FOR_TOPIC_HQL, Post.class)
                    .setParameter("topicId", topicId)
                    .list();
        }
    }

    @Override
    public Optional<Post> getLatestPostForTopicId(int topicId) {
        try (Session session = sessionFactory.openSession()) {
            Post post = session.createQuery(GET_LATEST_FOR_TOPIC_HQL, Post.class)
                    .setParameter("topicId", topicId)
                    .setMaxResults(1)
                    .uniqueResult();
            return Optional.ofNullable(post);
        }
    }

    @Override
    public Optional<Post> updatePost(int topicId, int postId, String newContent) {
        Session session = this.sessionFactory.openSession();
        try {
            session.beginTransaction();
            
            Post post = session.createQuery("FROM com.asia.forum.boardgames.model.Post WHERE id = :postId AND topic.id = :topicId", Post.class)
                    .setParameter("postId", postId)
                    .setParameter("topicId", topicId)
                    .uniqueResult();
            
            if (post != null) {
                post.setContent(newContent);
                Post updatedPost = session.merge(post);
                session.getTransaction().commit();
                return Optional.of(updatedPost);
            }
            
            session.getTransaction().rollback();
            return Optional.empty();
        } catch (Exception e) {
            session.getTransaction().rollback();
        } finally {
            session.close();
        }
        return Optional.empty();
    }

    @Override
    public Optional<Post> deletePost(int topicId, int postId) {
        Session session = this.sessionFactory.openSession();
        try {
            session.beginTransaction();
            
            Post post = session.createQuery("FROM com.asia.forum.boardgames.model.Post WHERE id = :postId AND topic.id = :topicId", Post.class)
                    .setParameter("postId", postId)
                    .setParameter("topicId", topicId)
                    .uniqueResult();
            
            if (post != null) {
                session.remove(post);
                session.getTransaction().commit();
                return Optional.of(post);
            }
            
            session.getTransaction().rollback();
            return Optional.empty();
        } catch (Exception e) {
            session.getTransaction().rollback();
        } finally {
            session.close();
        }
        return Optional.empty();
    }

    @Override
    public Optional<Post> getPost(int topicId, int postId) {
        try (Session session = sessionFactory.openSession()) {
            Post post = session.createQuery("FROM com.asia.forum.boardgames.model.Post WHERE id = :postId AND topic.id = :topicId", Post.class)
                    .setParameter("postId", postId)
                    .setParameter("topicId", topicId)
                    .uniqueResult();
            return Optional.ofNullable(post);
        }
    }

    @Override
    public List<Post> getPostsByAuthor(String author) {
        try (Session session = sessionFactory.openSession()) {
            return session.createQuery(GET_BY_AUTHOR_HQL, Post.class)
                    .setParameter("author", author)
                    .list();
        }
    }

    @Override
    public boolean hasPostsContaining(int topicId, String query) {
        try (Session session = sessionFactory.openSession()) {
            Long count = session.createQuery(HAS_POSTS_CONTAINING_HQL, Long.class)
                    .setParameter("topicId", topicId)
                    .setParameter("query", "%" + query + "%")
                    .uniqueResult();
            return count != null && count > 0;
        }
    }
}
