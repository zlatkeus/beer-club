package pl.beerclub.beer_club.ui;

import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.html.Anchor;
import com.vaadin.flow.component.html.H2;
import com.vaadin.flow.component.html.Paragraph;
import com.vaadin.flow.component.notification.Notification;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.component.textfield.EmailField;
import com.vaadin.flow.component.textfield.PasswordField;
import com.vaadin.flow.component.textfield.TextField;
import com.vaadin.flow.router.Route;
import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.router.BeforeEnterEvent;
import com.vaadin.flow.router.BeforeEnterObserver;

@Route(value = "register", layout = MainLayout.class)
@PageTitle("Rejestracja | Beer Club")
public class RegisterView extends VerticalLayout implements BeforeEnterObserver {
    public RegisterView(ApiClient api) {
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
                Notification.show("Konto zostało utworzone. Zaloguj się.");
                getUI().ifPresent(ui -> ui.navigate("login"));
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
            event.forwardTo(UiSession.isAdmin() ? "admin" : "profile");
        }
    }
}
