package it.ghidini.locali.service;

import io.quarkus.elytron.security.common.BcryptUtil;
import it.ghidini.locali.entity.Role;
import it.ghidini.locali.entity.User;
import it.ghidini.locali.exception.InvalidInputException;
import it.ghidini.locali.exception.NotFoundException;
import it.ghidini.locali.repository.UserRepository;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.transaction.Transactional;

import java.util.List;
import java.util.regex.Pattern;

@ApplicationScoped
public class UserService {

    private static final Pattern USERNAME = Pattern.compile("[A-Za-z0-9._-]{3,30}");
    private static final int MIN_PASSWORD = 8;

    private final UserRepository users;

    public UserService(UserRepository users) {
        this.users = users;
    }

    @Transactional
    public User register(String username, String password) {
        String name = username == null ? "" : username.trim();
        if (!USERNAME.matcher(name).matches()) {
            throw new InvalidInputException("Lo username deve avere da 3 a 30 caratteri tra lettere, numeri, punto, trattino e underscore.");
        }
        if (password == null || password.length() < MIN_PASSWORD) {
            throw new InvalidInputException("La password deve avere almeno " + MIN_PASSWORD + " caratteri.");
        }
        if (users.findByUsername(name).isPresent()) {
            throw new InvalidInputException("Questo username è già in uso.");
        }
        User user = new User();
        user.username = name;
        user.password = BcryptUtil.bcryptHash(password);
        user.role = Role.USER;
        users.persist(user);
        return user;
    }

    public List<User> listAll() {
        return users.listByUsername();
    }

    /** Chi può chiamarlo è controllato dalla resource con {@code @RolesAllowed}. */
    @Transactional
    public void promoteToModerator(Long userId) {
        User user = users.findByIdOptional(userId)
                .orElseThrow(() -> new NotFoundException("Utente non trovato."));
        user.role = Role.MODERATOR;
    }
}
