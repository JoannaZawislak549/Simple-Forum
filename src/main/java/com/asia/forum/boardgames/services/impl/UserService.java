package com.asia.forum.boardgames.services.impl;

import com.asia.forum.boardgames.dao.IUserDAO2;
import com.asia.forum.boardgames.model.User;
import com.asia.forum.boardgames.services.IUserService;
import com.asia.forum.boardgames.exceptions.LoginTakenException;
import com.asia.forum.boardgames.validators.UserValidator;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.util.DigestUtils;

import java.util.Optional;

@Service
@RequiredArgsConstructor
public class UserService implements IUserService {
    private final IUserDAO2 userDAO;

    @Override
    public void updateLogin(User user, String newLogin) throws LoginTakenException {
        UserValidator.validateLogin(newLogin);

        // Sprawdź czy login nie jest już zajęty
        Optional<User> existingUser = this.userDAO.getByLogin(newLogin);
        if (existingUser.isPresent() && existingUser.get().getId() != user.getId()) {
            throw new LoginTakenException("Login jest już zajęty: " + newLogin);
        }

        user.setLogin(newLogin);
        this.userDAO.mergeUser(user);
    }

    @Override
    public void updateEmail(User user, String newEmail) {
        user.setEmail(newEmail);
        this.userDAO.mergeUser(user);
    }

    @Override
    public void updatePassword(User user, String newPassword, String confirmPassword) {
        UserValidator.checkIfPasswordsMatch(newPassword, confirmPassword);
        String hashedPassword = DigestUtils.md5DigestAsHex(newPassword.getBytes());
        user.setPassword(hashedPassword);
        this.userDAO.mergeUser(user);
    }

}
