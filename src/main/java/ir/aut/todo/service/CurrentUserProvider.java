package ir.aut.todo.service;

import ir.aut.todo.domain.model.UserId;

import java.util.Optional;

/** Read-only view of who is logged in; used by the list and task services. */
public interface CurrentUserProvider {
    Optional<UserId> currentUserId();

    /**
     * @return the id of the logged in user
     * @throws AuthenticationException if nobody is logged in
     */
    default UserId requireUserId() {
        return currentUserId().orElseThrow(() -> new AuthenticationException("You must log in first."));
    }
}
