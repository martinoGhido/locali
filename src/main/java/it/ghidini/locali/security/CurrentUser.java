package it.ghidini.locali.security;

import io.quarkus.security.identity.SecurityIdentity;
import it.ghidini.locali.entity.Role;
import it.ghidini.locali.entity.User;
import it.ghidini.locali.repository.UserRepository;
import jakarta.enterprise.context.RequestScoped;
import jakarta.inject.Named;

/**
 * L'utente della richiesta corrente, letto dalla sessione di login e mai da un parametro
 * mandato dal client. Nei template è disponibile come {@code inject:currentUser}.
 */
@RequestScoped
@Named("currentUser")
public class CurrentUser {

    private final SecurityIdentity identity;
    private final UserRepository users;
    private User user;

    public CurrentUser(SecurityIdentity identity, UserRepository users) {
        this.identity = identity;
        this.users = users;
    }

    public boolean isLoggedIn() {
        return !identity.isAnonymous();
    }

    public String getUsername() {
        return isLoggedIn() ? identity.getPrincipal().getName() : null;
    }

    public boolean isModerator() {
        return identity.hasRole(Role.MODERATOR);
    }

    /** L'entity dell'utente loggato, oppure {@code null} se la richiesta è anonima. */
    public User get() {
        if (user == null && isLoggedIn()) {
            user = users.findByUsername(getUsername()).orElse(null);
        }
        return user;
    }
}
