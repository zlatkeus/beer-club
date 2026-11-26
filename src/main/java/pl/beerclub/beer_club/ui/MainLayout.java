package pl.beerclub.beer_club.ui;

import com.vaadin.flow.component.applayout.AppLayout;
import com.vaadin.flow.component.applayout.DrawerToggle;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.button.ButtonVariant;
import com.vaadin.flow.component.contextmenu.ContextMenu;
import com.vaadin.flow.component.contextmenu.MenuItem;
import com.vaadin.flow.component.html.H1;
import com.vaadin.flow.component.html.H3;
import com.vaadin.flow.component.html.Span;
import com.vaadin.flow.component.icon.VaadinIcon;
import com.vaadin.flow.component.orderedlayout.FlexComponent;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.component.UI;
import com.vaadin.flow.router.RouterLink;

public class MainLayout extends AppLayout {
    private Button accountButton;
    private MenuItem loginItem;
    private MenuItem registerItem;
    private MenuItem profileItem;
    private MenuItem logoutItem;
    private RouterLink adminLink;

    public MainLayout() {
        createHeader();
        createDrawer();
        refreshAccountMenu();
    }

    private void createHeader() {
        H1 logo = new H1("🍺 Beer Club");
        logo.getStyle()
                .set("font-size", "var(--lumo-font-size-l)")
                .set("margin", "0")
                .set("color", "var(--lumo-primary-color)");

        accountButton = new Button("Konto", VaadinIcon.USER.create());
        accountButton.addThemeVariants(ButtonVariant.LUMO_TERTIARY);
        accountButton.getElement().setAttribute("aria-label", "Menu użytkownika");
        ContextMenu accountMenu = new ContextMenu(accountButton);
        accountMenu.setOpenOnClick(true);
        loginItem = accountMenu.addItem("Zaloguj się", event -> UI.getCurrent().navigate("login"));
        registerItem = accountMenu.addItem("Utwórz konto", event -> UI.getCurrent().navigate("register"));
        profileItem = accountMenu.addItem("Mój profil", event -> UI.getCurrent().navigate("profile"));
        logoutItem = accountMenu.addItem("Wyloguj się", event -> {
            UiSession.signOut();
            refreshAccountMenu();
            if (adminLink != null) {
                adminLink.setVisible(false);
            }
            UI.getCurrent().navigate("beers");
        });

        HorizontalLayout header = new HorizontalLayout(new DrawerToggle(), logo, accountButton);
        header.setDefaultVerticalComponentAlignment(FlexComponent.Alignment.CENTER);
        header.setWidthFull();
        header.addClassNames("py-0", "px-m");

        addToNavbar(header);
    }

    private void createDrawer() {
        H3 clientSection = new H3("Strefa Klienta");
        clientSection.getStyle()
                .set("font-size", "var(--lumo-font-size-xs)")
                .set("color", "var(--lumo-secondary-text-color)")
                .set("text-transform", "uppercase")
                .set("margin", "var(--lumo-space-m) var(--lumo-space-m) var(--lumo-space-xs)");

        RouterLink beersLink = new RouterLink();
        beersLink.add(VaadinIcon.GRID.create(), new Span(" Katalog Piw"));
        beersLink.setRoute(BeersView.class);

        RouterLink cartLink = new RouterLink();
        cartLink.add(VaadinIcon.CART.create(), new Span(" Koszyk"));
        cartLink.setRoute(CartView.class);

        RouterLink ordersLink = new RouterLink();
        ordersLink.add(VaadinIcon.CLIPBOARD_CHECK.create(), new Span(" Moje Zamówienia"));
        ordersLink.setRoute(MyOrdersView.class);

        RouterLink loyaltyLink = new RouterLink();
        loyaltyLink.add(VaadinIcon.STAR.create(), new Span(" Punkty Lojalnościowe"));
        loyaltyLink.setRoute(LoyaltyView.class);

        RouterLink couponsLink = new RouterLink();
        couponsLink.add(VaadinIcon.GIFT.create(), new Span(" Katalog Kuponów"));
        couponsLink.setRoute(CouponsView.class);

        RouterLink myCouponsLink = new RouterLink();
        myCouponsLink.add(VaadinIcon.TICKET.create(), new Span(" Moje Kupony"));
        myCouponsLink.setRoute(MyCouponsView.class);

        VerticalLayout navLayout = new VerticalLayout(
                clientSection,
                beersLink,
                cartLink,
                ordersLink,
                loyaltyLink,
                couponsLink,
                myCouponsLink
        );
        if (UiSession.isAdmin()) {
            adminLink = new RouterLink("Zarządzaj katalogiem", AdminView.class);
            navLayout.add(new H3("Administracja"), adminLink);
        }
        navLayout.setPadding(true);
        navLayout.setSpacing(true);

        addToDrawer(navLayout);
    }

    private void refreshAccountMenu() {
        boolean signedIn = UiSession.token() != null;
        accountButton.setText(signedIn ? UiSession.username() : "Konto");
        loginItem.setVisible(!signedIn);
        registerItem.setVisible(!signedIn);
        profileItem.setVisible(signedIn);
        logoutItem.setVisible(signedIn);
    }
}
