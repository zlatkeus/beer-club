package pl.beerclub.beer_club.ui;

import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.button.ButtonVariant;
import com.vaadin.flow.component.html.H2;
import com.vaadin.flow.component.html.H4;
import com.vaadin.flow.component.html.Image;
import com.vaadin.flow.component.html.Paragraph;
import com.vaadin.flow.component.html.Span;
import com.vaadin.flow.component.icon.VaadinIcon;
import com.vaadin.flow.component.notification.Notification;
import com.vaadin.flow.component.notification.NotificationVariant;
import com.vaadin.flow.component.orderedlayout.FlexLayout;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.router.Route;
import com.vaadin.flow.router.RouteAlias;
import pl.beerclub.beer_club.model.Beer;
import pl.beerclub.beer_club.service.BeerService;
import pl.beerclub.beer_club.service.CartService;

import java.util.List;

@Route(value = "", layout = MainLayout.class)
@RouteAlias(value = "beers", layout = MainLayout.class)
@PageTitle("Katalog Piw | Beer Club")
public class BeersView extends VerticalLayout {

    private final BeerService beerService;
    private final CartService cartService;

    public BeersView(BeerService beerService, CartService cartService) {
        this.beerService = beerService;
        this.cartService = cartService;

        setSizeFull();
        setPadding(true);
        setSpacing(true);

        add(new H2("🍻 Oferta Piw w Beer Club"));

        FlexLayout cardLayout = new FlexLayout();
        cardLayout.setFlexWrap(FlexLayout.FlexWrap.WRAP);
        cardLayout.getStyle().set("gap", "var(--lumo-space-m)");

        List<Beer> beers = beerService.getAvailableBeers();
        for (Beer beer : beers) {
            cardLayout.add(createBeerCard(beer));
        }

        add(cardLayout);
    }

    private VerticalLayout createBeerCard(Beer beer) {
        VerticalLayout card = new VerticalLayout();
        card.setWidth("320px");
        card.getStyle()
                .set("border", "1px solid var(--lumo-contrast-20pct)")
                .set("border-radius", "var(--lumo-border-radius-l)")
                .set("background", "var(--lumo-base-color)")
                .set("box-shadow", "var(--lumo-box-shadow-xs)");
        card.setPadding(true);

        Image beerImage = new Image(imageFor(beer), beer.getName());
        beerImage.setWidthFull();
        beerImage.setHeight("190px");
        beerImage.getStyle().set("object-fit", "cover").set("object-position", "center 10%")
                .set("border-radius", "var(--lumo-border-radius-m)");

        H4 title = new H4(beer.getName());
        title.getStyle().set("margin", "0");

        Span typeBadge = new Span(beer.getType());
        typeBadge.getElement().getThemeList().add("badge");

        Span alcSpan = new Span(beer.getAlcohol() + "% alk. | " + beer.getVolumeMl() + " ml");
        alcSpan.getStyle().set("color", "var(--lumo-secondary-text-color)").set("font-size", "var(--lumo-font-size-s)");

        Paragraph desc = new Paragraph(beer.getDescription());
        desc.getStyle().set("font-size", "var(--lumo-font-size-s)").set("min-height", "45px");

        Span priceTag = new Span(String.format("%.2f zł", beer.getPrice()));
        priceTag.getStyle()
                .set("font-size", "var(--lumo-font-size-xl)")
                .set("font-weight", "bold")
                .set("color", "var(--lumo-primary-color)");

        Button addToCartBtn = new Button("Do koszyka", VaadinIcon.CART.create());
        addToCartBtn.addThemeVariants(ButtonVariant.LUMO_PRIMARY);
        addToCartBtn.setWidthFull();
        addToCartBtn.addClickListener(e -> {
            cartService.addItem(beer, 1);
            Notification notification = Notification.show("Dodano do koszyka: " + beer.getName(), 2500, Notification.Position.BOTTOM_END);
            notification.addThemeVariants(NotificationVariant.LUMO_SUCCESS);
        });

        HorizontalLayout priceRow = new HorizontalLayout(priceTag);
        priceRow.setWidthFull();

        card.add(beerImage, title, typeBadge, alcSpan, desc, priceRow, addToCartBtn);
        return card;
    }

    private String imageFor(Beer beer) {
        if (beer.getImageUrl() != null && !beer.getImageUrl().isBlank()) {
            return beer.getImageUrl();
        }
        String type = beer.getType() == null ? "" : beer.getType().toLowerCase();
        if (type.contains("stout")) return "/images/beers/stout.png";
        if (type.contains("wheat") || type.contains("pszen")) return "/images/beers/wheat.png";
        if (type.contains("ipa")) return "/images/beers/ipa.png";
        if (type.contains("pils")) return "/images/beers/pilsner.png";
        return "/images/beers/lager.png";
    }
}
