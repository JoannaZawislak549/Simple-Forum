package com.asia.forum.boardgames.dao.impl.hibernate;

import com.asia.forum.boardgames.dao.IUserDAO;
import com.asia.forum.boardgames.model.User;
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
public class UserDAO implements IUserDAO {
    private final SessionFactory sessionFactory;

    private final String GET_BY_ID_HQL = "FROM com.asia.forum.boardgames.model.User WHERE id = :id";
    private final String GET_BY_LOGIN_HQL = "FROM com.asia.forum.boardgames.model.User WHERE login = :login";
    private final String GET_ALL_HQL = "FROM com.asia.forum.boardgames.model.User";

    @Override
    public Optional<User> mergeUser(User user) {
        Session session = this.sessionFactory.openSession();
        try  {
            session.beginTransaction();
            User mergedUser = session.merge(user);
            session.getTransaction().commit();
            return Optional.of(mergedUser);

        } catch (Exception e) {
            session.getTransaction().rollback();
        } finally {
            session.close();
        }
        return Optional.empty();
    }

    @Override
    public Optional<User> getById(int id) {
        try (Session session = sessionFactory.openSession()) {
            User user = session.createQuery(GET_BY_ID_HQL, User.class)
                    .setParameter("id", id)
                    .uniqueResult();
            return Optional.ofNullable(user);
        }
    }

    @Override
    public Optional<User> getByLogin(String login) {
        try (Session session = sessionFactory.openSession()) {
            User user = session.createQuery(GET_BY_LOGIN_HQL, User.class)
                    .setParameter("login", login)
                    .uniqueResult();
            return Optional.ofNullable(user);
        }
    }

    @Override
    public List<User> getAll() {
        try (Session session = sessionFactory.openSession()) {
            return session.createQuery(GET_ALL_HQL, User.class).list();
        }
    }

}
