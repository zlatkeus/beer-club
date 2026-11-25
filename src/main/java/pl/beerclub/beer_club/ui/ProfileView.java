package pl.beerclub.beer_club.ui;

import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.html.Anchor;
import com.vaadin.flow.component.html.H2;
import com.vaadin.flow.component.html.Paragraph;
import com.vaadin.flow.component.notification.Notification;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.router.Route;
import com.vaadin.flow.router.PageTitle;

@Route(value = "profile", layout = MainLayout.class)
@PageTitle("Mój profil | Beer Club")
public class ProfileView extends VerticalLayout {
    public ProfileView(ApiClient api) {
        addClassName("profile-view");
        H2 title = new H2("Mój profil");
        title.addClassName("page-title");
        add(title);
        String token = UiSession.token();
        if (token == null) {
            add(new Paragraph("Zaloguj się, aby zobaczyć swój profil."), new Anchor("login", "Zaloguj się"));
            return;
        }
        try {
            var profile = api.profile(token);
            add(new Paragraph("Nazwa użytkownika: " + profile.get("username")),
                    new Paragraph("Imię i nazwisko: " + profile.get("name")),
                    new Paragraph("Adres e-mail: " + profile.get("email")),
                    new Paragraph("Punkty: " + profile.get("points")));
        } catch (Exception e) {
            Notification.show("Nie udało się wczytać profilu.");
        }
        add(new Anchor("beers", "Katalog piw"), new Button("Wyloguj się", event -> {
            UiSession.signOut();
            getUI().ifPresent(ui -> ui.navigate("login"));
        }));
    }
}
