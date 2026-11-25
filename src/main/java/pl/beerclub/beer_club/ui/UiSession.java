package pl.beerclub.beer_club.ui;

import com.vaadin.flow.server.VaadinSession;

public final class UiSession {
    private static final String TOKEN = "beerClubToken";
    private static final String USERNAME = "beerClubUsername";

    private UiSession() { }

    public static void signIn(String token, String username) {
        VaadinSession.getCurrent().setAttribute(TOKEN, token);
        VaadinSession.getCurrent().setAttribute(USERNAME, username);
    }

    public static String token() {
        return VaadinSession.getCurrent() == null ? null : (String) VaadinSession.getCurrent().getAttribute(TOKEN);
    }

    public static String username() {
        return VaadinSession.getCurrent() == null ? null : (String) VaadinSession.getCurrent().getAttribute(USERNAME);
    }

    public static void signOut() {
        if (VaadinSession.getCurrent() != null) {
            VaadinSession.getCurrent().setAttribute(TOKEN, null);
            VaadinSession.getCurrent().setAttribute(USERNAME, null);
        }
    }
}
