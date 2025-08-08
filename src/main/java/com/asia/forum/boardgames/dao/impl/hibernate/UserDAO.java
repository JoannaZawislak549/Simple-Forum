package com.asia.forum.boardgames.dao.impl.hibernate;

import com.asia.forum.boardgames.dao.IUserDAO2;
import com.asia.forum.boardgames.model.User;
import lombok.RequiredArgsConstructor;
import org.hibernate.Session;
import org.hibernate.SessionFactory;
import org.springframework.context.annotation.Primary;
import org.springframework.stereotype.Repository;

import jakarta.annotation.PostConstruct;
import java.util.List;
import java.util.Optional;

@Repository
@RequiredArgsConstructor
@Primary
public class UserDAO implements IUserDAO2 {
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


    @PostConstruct
    private void initializeDefaultUsers() {
        // Sprawdź czy użytkownicy już istnieją, jeśli nie - dodaj domyślnych
        if (getByLogin("admin").isEmpty()) {
            User admin = new User();
            admin.setLogin("admin");
            admin.setEmail("admin@admin.com");
            admin.setPassword("21232f297a57a5a743894a0e4a801fc3");
            admin.setRole(User.Role.ADMIN);
            mergeUser(admin);
        }

        if (getByLogin("asia123").isEmpty()) {
            User user = new User();
            user.setLogin("asia123");
            user.setEmail("asia@testmail.com");
            user.setPassword("ef9455e7352fc6711fd9452f30802349");
            user.setRole(User.Role.USER);
            mergeUser(user);
        }

        if (getByLogin("PierwszyModerator").isEmpty()) {
            User moderator = new User();
            moderator.setLogin("PierwszyModerator");
            moderator.setEmail("moderator@testmail.com");
            moderator.setPassword("0408f3c997f309c03b08bf3a4bc7b730");
            moderator.setRole(User.Role.MODERATOR);
            mergeUser(moderator);
        }

        if (getByLogin("janusz1").isEmpty()) {
            User janusz = new User();
            janusz.setLogin("janusz1");
            janusz.setEmail("janusz1@testmail.com");
            janusz.setPassword("1e6f2ac43951a6721d3d26a379cc7f8b");
            janusz.setRole(User.Role.USER);
            mergeUser(janusz);
        }
    }
}
