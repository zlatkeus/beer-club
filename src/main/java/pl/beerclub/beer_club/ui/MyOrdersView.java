package pl.beerclub.beer_club.ui;

import com.vaadin.flow.component.UI;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.button.ButtonVariant;
import com.vaadin.flow.component.dialog.Dialog;
import com.vaadin.flow.component.grid.Grid;
import com.vaadin.flow.component.html.H2;
import com.vaadin.flow.component.html.H4;
import com.vaadin.flow.component.html.Paragraph;
import com.vaadin.flow.component.html.Span;
import com.vaadin.flow.component.icon.VaadinIcon;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.router.Route;
import pl.beerclub.beer_club.dto.OrderItemDto;
import pl.beerclub.beer_club.dto.OrderResponseDto;
import pl.beerclub.beer_club.model.OrderStatus;
import pl.beerclub.beer_club.service.OrderService;
import pl.beerclub.beer_club.service.UserService;

import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Optional;

@Route(value = "orders", layout = MainLayout.class)
@PageTitle("Moje Zamówienia | Beer Club")
public class MyOrdersView extends VerticalLayout {

    private final OrderService orderService;
    private final UserService userService;
    private final Grid<OrderResponseDto> grid = new Grid<>();

    public MyOrdersView(OrderService orderService, UserService userService) {
        this.orderService = orderService;
        this.userService = userService;

        setSizeFull();
        setPadding(true);
        setSpacing(true);

        add(new H2("📋 Historia Twoich Zamówień"));

        Optional<String> userEmailOpt = UiSession.resolveEmail(userService);
        if (userEmailOpt.isEmpty()) {
            VerticalLayout notLoggedIn = new VerticalLayout();
            notLoggedIn.setPadding(false);
            notLoggedIn.add(new Paragraph("Zaloguj się, aby zobaczyć historię swoich zamówień."));
            Button loginBtn = new Button("Zaloguj się", e -> UI.getCurrent().navigate("login"));
            loginBtn.addThemeVariants(ButtonVariant.LUMO_PRIMARY);
            notLoggedIn.add(loginBtn);
            add(notLoggedIn);
            return;
        }

        String email = userEmailOpt.get();

        Button refreshBtn = new Button("Odśwież", VaadinIcon.REFRESH.create(), e -> loadOrders(email));

        configureGrid();
        add(refreshBtn, grid);

        loadOrders(email);
    }

    private void configureGrid() {
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");

        grid.addColumn(OrderResponseDto::id).setHeader("Numer zamówienia").setWidth("220px");
        grid.addColumn(order -> order.createdAt() != null ? order.createdAt().format(formatter) : "-")
                .setHeader("Data złożenia");
        grid.addColumn(order -> String.format("%.2f zł", order.totalPrice())).setHeader("Kwota");

        grid.addComponentColumn(this::createStatusBadge).setHeader("Status");

        grid.addComponentColumn(order -> {
            Button detailsBtn = new Button("Pozycje", VaadinIcon.LIST.create(), e -> showOrderDetails(order));
            detailsBtn.addThemeVariants(ButtonVariant.LUMO_SMALL);
            return detailsBtn;
        }).setHeader("Szczegóły");
    }

    private Span createStatusBadge(OrderResponseDto order) {
        Span badge = new Span(order.status().name());
        badge.getElement().getThemeList().add("badge");

        if (order.status() == OrderStatus.COMPLETED) {
            badge.getElement().getThemeList().add("success");
        } else if (order.status() == OrderStatus.CANCELLED) {
            badge.getElement().getThemeList().add("error");
        } else if (order.status() == OrderStatus.READY) {
            badge.getElement().getThemeList().add("primary");
        }
        return badge;
    }

    private void showOrderDetails(OrderResponseDto order) {
        Dialog dialog = new Dialog();
        dialog.setHeaderTitle("Szczegóły zamówienia #" + order.id());
        dialog.setWidth("500px");

        VerticalLayout content = new VerticalLayout();
        content.setPadding(false);

        Grid<OrderItemDto> itemsGrid = new Grid<>();
        itemsGrid.setItems(order.items());
        itemsGrid.addColumn(OrderItemDto::beerName).setHeader("Piwo");
        itemsGrid.addColumn(it -> it.quantity() + " szt.").setHeader("Ilość");
        itemsGrid.addColumn(it -> String.format("%.2f zł", it.unitPrice())).setHeader("Cena");
        itemsGrid.addColumn(it -> String.format("%.2f zł", it.subtotal())).setHeader("Wartość");

        H4 total = new H4(String.format("Łączna kwota: %.2f zł", order.totalPrice()));

        content.add(itemsGrid, total);

        Button closeBtn = new Button("Zamknij", e -> dialog.close());
        dialog.getFooter().add(closeBtn);
        dialog.add(content);
        dialog.open();
    }

    private void loadOrders(String email) {
        List<OrderResponseDto> orders = orderService.getAllOrders().stream()
                .filter(o -> o.userEmail() != null && o.userEmail().equalsIgnoreCase(email))
                .toList();
        grid.setItems(orders);
    }
}
