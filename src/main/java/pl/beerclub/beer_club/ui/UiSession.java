package pl.beerclub.beer_club.ui;

import com.vaadin.flow.server.VaadinSession;
import pl.beerclub.beer_club.model.User;
import pl.beerclub.beer_club.service.UserService;

import java.util.List;
import java.util.Optional;

public final class UiSession {
    private static final String TOKEN = "beerClubToken";
    private static final String USERNAME = "beerClubUsername";
    private static final String EMAIL = "beerClubEmail";
    private static final String ROLES = "beerClubRoles";

    private UiSession() { }

    public static void signIn(String token, String username, String email, List<String> roles) {
        if (VaadinSession.getCurrent() != null) {
            VaadinSession.getCurrent().setAttribute(TOKEN, token);
            VaadinSession.getCurrent().setAttribute(USERNAME, username);
            VaadinSession.getCurrent().setAttribute(EMAIL, email);
            VaadinSession.getCurrent().setAttribute(ROLES, roles);
        }
    }

    public static void signIn(String token, String username, List<String> roles) {
        signIn(token, username, null, roles);
    }

    public static String token() {
        return VaadinSession.getCurrent() == null ? null : (String) VaadinSession.getCurrent().getAttribute(TOKEN);
    }

    public static String username() {
        return VaadinSession.getCurrent() == null ? null : (String) VaadinSession.getCurrent().getAttribute(USERNAME);
    }

    public static String email() {
        return VaadinSession.getCurrent() == null ? null : (String) VaadinSession.getCurrent().getAttribute(EMAIL);
    }

    public static boolean isSignedIn() {
        return token() != null;
    }

    public static Optional<String> resolveEmail(UserService userService) {
        String cachedEmail = email();
        if (cachedEmail != null && !cachedEmail.isBlank()) {
            return Optional.of(cachedEmail);
        }
        String uname = username();
        if (uname != null && !uname.isBlank() && userService != null) {
            Optional<String> resolved = userService.getUserByUsername(uname).map(User::getEmail);
            resolved.ifPresent(e -> {
                if (VaadinSession.getCurrent() != null) {
                    VaadinSession.getCurrent().setAttribute(EMAIL, e);
                }
            });
            return resolved;
        }
        return Optional.empty();
    }

    public static boolean isAdmin() {
        return VaadinSession.getCurrent() != null
                && ((List<?>) Optional.ofNullable(VaadinSession.getCurrent().getAttribute(ROLES))
                .orElse(List.of())).contains("ROLE_ADMIN");
    }

    public static void signOut() {
        if (VaadinSession.getCurrent() != null) {
            VaadinSession.getCurrent().setAttribute(TOKEN, null);
            VaadinSession.getCurrent().setAttribute(USERNAME, null);
            VaadinSession.getCurrent().setAttribute(EMAIL, null);
            VaadinSession.getCurrent().setAttribute(ROLES, null);
        }
    }
}
