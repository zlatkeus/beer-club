package pl.beerclub.beer_club.ui;

import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.html.H1;
import com.vaadin.flow.component.html.H3;
import com.vaadin.flow.component.html.Paragraph;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.router.Route;

@Route("")
@PageTitle("Beer Club")
public class HomeView extends VerticalLayout {
    public HomeView() {
        addClassName("home-view");
        setDefaultHorizontalComponentAlignment(Alignment.CENTER);

        HorizontalLayout nav = new HorizontalLayout();
        nav.addClassName("top-nav");
        nav.setWidthFull();
        nav.setAlignItems(Alignment.CENTER);
        nav.add(new H3("🍺 Beer Club"));
        Button beers = new Button("Katalog piw", e -> getUI().ifPresent(ui -> ui.navigate("beers")));
        Button login = new Button("Zaloguj się", e -> getUI().ifPresent(ui -> ui.navigate("login")));
        Button profile = new Button("Mój profil", e -> getUI().ifPresent(ui -> ui.navigate("profile")));
        nav.add(beers, profile, login);

        VerticalLayout hero = new VerticalLayout();
        hero.addClassName("hero-card");
        hero.setDefaultHorizontalComponentAlignment(Alignment.CENTER);
        hero.add(new Paragraph("DOBRY SMAK ZACZYNA SIĘ TUTAJ"),
                new H1("Znajdź swoje\nulubione piwo."),
                new Paragraph("Poznaj nasz katalog i odkryj nowe smaki."));
        Button explore = new Button("Odkryj katalog", e -> getUI().ifPresent(ui -> ui.navigate("beers")));
        explore.addClassName("primary-action");
        hero.add(explore);
        add(nav, hero);
    }
}
