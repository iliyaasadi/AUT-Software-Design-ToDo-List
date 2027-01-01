package ir.aut.todo.service;

import ir.aut.todo.domain.model.PasswordHash;

/** Turns plain passwords into stored hashes and checks them. */
public interface PasswordHasher {
    PasswordHash hash(String plainPassword);

    boolean matches(String plainPassword, PasswordHash hash);
}
