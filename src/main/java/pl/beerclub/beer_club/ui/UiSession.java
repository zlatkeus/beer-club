package pl.beerclub.beer_club.ui;

import com.vaadin.flow.server.VaadinSession;

public final class UiSession {
    private static final String TOKEN = "beerClubToken";
    private static final String USERNAME = "beerClubUsername";
    private static final String ROLES = "beerClubRoles";

    private UiSession() { }

    public static void signIn(String token, String username, java.util.List<String> roles) {
        VaadinSession.getCurrent().setAttribute(TOKEN, token);
        VaadinSession.getCurrent().setAttribute(USERNAME, username);
        VaadinSession.getCurrent().setAttribute(ROLES, roles);
    }

    public static String token() {
        return VaadinSession.getCurrent() == null ? null : (String) VaadinSession.getCurrent().getAttribute(TOKEN);
    }

    public static String username() {
        return VaadinSession.getCurrent() == null ? null : (String) VaadinSession.getCurrent().getAttribute(USERNAME);
    }

    public static boolean isAdmin() {
        return VaadinSession.getCurrent() != null
                && ((java.util.List<?>) java.util.Optional.ofNullable(VaadinSession.getCurrent().getAttribute(ROLES))
                .orElse(java.util.List.of())).contains("ROLE_ADMIN");
    }

    public static void signOut() {
        if (VaadinSession.getCurrent() != null) {
            VaadinSession.getCurrent().setAttribute(TOKEN, null);
            VaadinSession.getCurrent().setAttribute(USERNAME, null);
            VaadinSession.getCurrent().setAttribute(ROLES, null);
        }
    }
}
