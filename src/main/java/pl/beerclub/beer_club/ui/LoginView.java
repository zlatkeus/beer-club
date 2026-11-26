package pl.beerclub.beer_club.ui;

import com.vaadin.flow.component.UI;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.html.Anchor;
import com.vaadin.flow.component.html.H2;
import com.vaadin.flow.component.notification.Notification;
import com.vaadin.flow.component.notification.NotificationVariant;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.component.textfield.PasswordField;
import com.vaadin.flow.component.textfield.TextField;
import com.vaadin.flow.router.BeforeEnterEvent;
import com.vaadin.flow.router.BeforeEnterObserver;
import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.router.Route;
import pl.beerclub.beer_club.dto.AuthResponse;
import pl.beerclub.beer_club.service.CartService;

@Route("login")
@PageTitle("Logowanie | Beer Club")
public class LoginView extends VerticalLayout implements BeforeEnterObserver {
    private final CartService cartService;

    public LoginView(ApiClient api, CartService cartService) {
        this.cartService = cartService;

        addClassName("form-view");
        setWidth("360px");
        setPadding(true);
        setSpacing(true);

        TextField username = new TextField("Nazwa użytkownika");
        PasswordField password = new PasswordField("Hasło");

        Button login = new Button("Zaloguj się", event -> {
            try {
                AuthResponse response = api.login(username.getValue(), password.getValue());
                UiSession.signIn(response.getToken(), response.getUsername(), response.getEmail(), response.getRoles());
                if (cartService != null && !cartService.isEmpty()) {
                    Notification.show("Zalogowano pomyślnie! Twoje produkty w koszyku zostały zachowane.", 3500, Notification.Position.TOP_CENTER)
                            .addThemeVariants(NotificationVariant.LUMO_SUCCESS);
                    UI.getCurrent().navigate("cart");
                } else {
                    UI.getCurrent().navigate(UiSession.isAdmin() ? "admin" : "profile");
                }
            } catch (Exception e) {
                Notification.show("Logowanie nie powiodło się. Sprawdź nazwę użytkownika i hasło.");
            }
        });

        H2 title = new H2("Witaj ponownie");
        title.addClassName("page-title");
        add(title, username, password, login, new Anchor("register", "Utwórz konto"), new Anchor("beers", "Katalog piw"));
    }

    @Override
    public void beforeEnter(BeforeEnterEvent event) {
        if (UiSession.token() != null) {
            if (cartService != null && !cartService.isEmpty()) {
                event.forwardTo("cart");
            } else {
                event.forwardTo(UiSession.isAdmin() ? "admin" : "profile");
            }
        }
    }
}
