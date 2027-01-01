package ir.aut.todo.service;

import ir.aut.todo.model.Password;
import ir.aut.todo.model.PasswordHash;

/**
 * Turns passwords into a form that is safe to store, and checks typed ones against it.
 *
 * <p>An implementation must recognise every password it has hashed, and hashing must not be
 * reversible.
 */
public interface PasswordHasher {

    /**
     * Hashes a password.
     *
     * @param password the chosen password
     * @return its stored form; two calls may give different results for the same password
     */
    PasswordHash hash(Password password);

    /**
     * Reports whether a typed password is the one that was hashed.
     *
     * @param typed the password as typed at login, which may break the rules for new ones
     * @param hash the stored form, made by this hasher
     * @return true when it is the same password
     */
    boolean matches(String typed, PasswordHash hash);
}
