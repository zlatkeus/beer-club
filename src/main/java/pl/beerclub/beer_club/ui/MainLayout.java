package pl.beerclub.beer_club.ui;

import com.vaadin.flow.component.applayout.AppLayout;
import com.vaadin.flow.component.applayout.DrawerToggle;
import com.vaadin.flow.component.html.H1;
import com.vaadin.flow.component.html.H3;
import com.vaadin.flow.component.html.Span;
import com.vaadin.flow.component.icon.VaadinIcon;
import com.vaadin.flow.component.orderedlayout.FlexComponent;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.router.RouterLink;

public class MainLayout extends AppLayout {

    public MainLayout() {
        createHeader();
        createDrawer();
    }

    private void createHeader() {
        H1 logo = new H1("🍺 Beer Club");
        logo.getStyle()
                .set("font-size", "var(--lumo-font-size-l)")
                .set("margin", "0")
                .set("color", "var(--lumo-primary-color)");

        String username = UiSession.username();
        Span userBadge = new Span(username == null ? "👤 Gość" : "👤 " + username);
        userBadge.getElement().getThemeList().add("badge");
        userBadge.getStyle().set("margin-left", "auto");

        HorizontalLayout header = new HorizontalLayout(new DrawerToggle(), logo, userBadge);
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

        RouterLink profileLink = new RouterLink("Mój profil", ProfileView.class);
        RouterLink loginLink = new RouterLink("Zaloguj się", LoginView.class);
        RouterLink registerLink = new RouterLink("Utwórz konto", RegisterView.class);

        H3 staffSection = new H3("Strefa Pracownika");
        staffSection.getStyle()
                .set("font-size", "var(--lumo-font-size-xs)")
                .set("color", "var(--lumo-secondary-text-color)")
                .set("text-transform", "uppercase")
                .set("margin", "var(--lumo-space-l) var(--lumo-space-m) var(--lumo-space-xs)");

        RouterLink employeeOrdersLink = new RouterLink();
        employeeOrdersLink.add(VaadinIcon.SPECIALIST.create(), new Span(" Zamówienia Baru"));
        employeeOrdersLink.setRoute(EmployeeOrdersView.class);

        RouterLink employeeCouponsLink = new RouterLink();
        employeeCouponsLink.add(VaadinIcon.BARCODE.create(), new Span(" Weryfikacja Kuponów"));
        employeeCouponsLink.setRoute(EmployeeCouponVerifyView.class);

        VerticalLayout navLayout = new VerticalLayout(
                clientSection,
                beersLink,
                cartLink,
                ordersLink,
                loyaltyLink,
                couponsLink,
                myCouponsLink,
                profileLink,
                loginLink,
                registerLink,
                staffSection,
                employeeOrdersLink,
                employeeCouponsLink
        );
        navLayout.setPadding(true);
        navLayout.setSpacing(true);

        addToDrawer(navLayout);
    }
}
