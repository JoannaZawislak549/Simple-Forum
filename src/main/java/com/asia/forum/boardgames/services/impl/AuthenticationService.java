package com.asia.forum.boardgames.services.impl;

import com.asia.forum.boardgames.dao.IUserDAO2;
import com.asia.forum.boardgames.exceptions.LoginTakenException;
import com.asia.forum.boardgames.model.User;
import com.asia.forum.boardgames.services.IAuthenticationService;
import jakarta.servlet.http.HttpSession;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.util.DigestUtils;

import java.util.Optional;

@Service
@RequiredArgsConstructor
public class AuthenticationService implements IAuthenticationService {
    private final IUserDAO2 userDAO;

    @Autowired
    private HttpSession session;

    @Override
    public void register(User user) {
        if (this.userDAO.getByLogin(user.getLogin()).isPresent()) {
            throw new LoginTakenException("Ten login jest już zajęty: " + user.getLogin());
        }

        user.setPassword(DigestUtils.md5DigestAsHex(user.getPassword().getBytes()));
        user.setRole(User.Role.USER);
        this.userDAO.mergeUser(user);
    }

    @Override
    public void registerAndLogin(User user) {
        register(user);
        Optional<User> registeredUser = this.userDAO.getByLogin(user.getLogin());
        registeredUser.ifPresent(u -> session.setAttribute("user", u));
    }

    @Override
    public void authenticate(String login, String password) {

        Optional<User> userBox = this.userDAO.getByLogin(login);
        if (userBox.isPresent() && DigestUtils.md5DigestAsHex(password.getBytes())
                .equals(userBox.get().getPassword())) {
            session.setAttribute("user", userBox.get());
        }
    }

    @Override
    public void logout() {
        session.removeAttribute("user");
    }
}
