package pl.beerclub.beer_club.ui;

import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.html.Anchor;
import com.vaadin.flow.component.html.H2;
import com.vaadin.flow.component.html.Paragraph;
import com.vaadin.flow.component.notification.Notification;
import com.vaadin.flow.component.notification.NotificationVariant;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.component.textfield.EmailField;
import com.vaadin.flow.component.textfield.PasswordField;
import com.vaadin.flow.component.textfield.TextField;
import com.vaadin.flow.router.BeforeEnterEvent;
import com.vaadin.flow.router.BeforeEnterObserver;
import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.router.Route;
import pl.beerclub.beer_club.dto.AuthResponse;
import pl.beerclub.beer_club.service.CartService;

@Route(value = "register", layout = MainLayout.class)
@PageTitle("Rejestracja | Beer Club")
public class RegisterView extends VerticalLayout implements BeforeEnterObserver {
    private final CartService cartService;

    public RegisterView(ApiClient api, CartService cartService) {
        this.cartService = cartService;

        addClassName("form-view");
        setWidth("360px");
        setPadding(true);

        TextField name = new TextField("Imię i nazwisko");
        TextField username = new TextField("Nazwa użytkownika");
        EmailField email = new EmailField("Adres e-mail");
        PasswordField password = new PasswordField("Hasło");

        Button register = new Button("Zarejestruj się", event -> {
            try {
                api.register(username.getValue(), email.getValue(), password.getValue(), name.getValue());
                try {
                    AuthResponse auth = api.login(username.getValue(), password.getValue());
                    UiSession.signIn(auth.getToken(), auth.getUsername(), auth.getEmail(), auth.getRoles());
                    if (cartService != null && !cartService.isEmpty()) {
                        Notification.show("Konto zostało utworzone! Produkty w Twoim koszyku zostały zachowane.", 4000, Notification.Position.TOP_CENTER)
                                .addThemeVariants(NotificationVariant.LUMO_SUCCESS);
                        getUI().ifPresent(ui -> ui.navigate("cart"));
                        return;
                    }
                    Notification.show("Konto zostało pomyślnie utworzone!", 3000, Notification.Position.TOP_CENTER)
                            .addThemeVariants(NotificationVariant.LUMO_SUCCESS);
                    getUI().ifPresent(ui -> ui.navigate("profile"));
                } catch (Exception loginEx) {
                    Notification.show("Konto zostało utworzone. Zaloguj się.");
                    getUI().ifPresent(ui -> ui.navigate("login"));
                }
            } catch (Exception e) {
                Notification.show("Rejestracja nie powiodła się. Sprawdź wprowadzone dane.");
            }
        });

        H2 title = new H2("Utwórz konto");
        title.addClassName("page-title");
        add(title, new Paragraph("Nowe konto otrzymuje rolę klienta."), name, username, email, password,
                register, new Anchor("login", "Masz już konto? Zaloguj się"));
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
