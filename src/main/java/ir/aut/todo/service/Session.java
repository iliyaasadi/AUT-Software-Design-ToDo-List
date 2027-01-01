package ir.aut.todo.service;

import ir.aut.todo.domain.model.User;
import ir.aut.todo.domain.model.UserId;

import java.util.Optional;

/** Holds the logged in user of this running application (one user at a time). */
public class Session implements CurrentUserProvider {
    private User user;

    public void open(User loggedInUser) {
        this.user = loggedInUser;
    }

    public void close() {
        this.user = null;
    }

    public Optional<User> currentUser() {
        return Optional.ofNullable(user);
    }

    @Override
    public Optional<UserId> currentUserId() {
        return currentUser().map(User::getId);
    }
}
