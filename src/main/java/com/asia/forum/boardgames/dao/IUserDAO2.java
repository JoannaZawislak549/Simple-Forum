package com.asia.forum.boardgames.dao;

import com.asia.forum.boardgames.model.User;

import java.util.List;
import java.util.Optional;

public interface IUserDAO2 {
    Optional<User> mergeUser(User user);
    Optional<User> getById(int id);
    Optional<User> getByLogin(String login);
    List<User> getAll();
}
