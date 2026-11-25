package pl.beerclub.beer_club.ui;

import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.button.ButtonVariant;
import com.vaadin.flow.component.combobox.ComboBox;
import com.vaadin.flow.component.grid.Grid;
import com.vaadin.flow.component.html.H2;
import com.vaadin.flow.component.html.Span;
import com.vaadin.flow.component.icon.VaadinIcon;
import com.vaadin.flow.component.notification.Notification;
import com.vaadin.flow.component.notification.NotificationVariant;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.router.Route;
import pl.beerclub.beer_club.dto.OrderResponseDto;
import pl.beerclub.beer_club.model.OrderStatus;
import pl.beerclub.beer_club.service.OrderService;

import java.time.format.DateTimeFormatter;
import java.util.List;

@Route(value = "employee/orders", layout = MainLayout.class)
@PageTitle("Panel Zamówień Baru | Beer Club")
public class EmployeeOrdersView extends VerticalLayout {

    private final OrderService orderService;
    private final Grid<OrderResponseDto> grid = new Grid<>();
    private final ComboBox<OrderStatus> statusFilter = new ComboBox<>("Filtruj wg statusu");

    public EmployeeOrdersView(OrderService orderService) {
        this.orderService = orderService;

        setSizeFull();
        setPadding(true);
        setSpacing(true);

        add(new H2("👨‍🍳 Realizacja Zamówień w Barze"));

        statusFilter.setItems(OrderStatus.values());
        statusFilter.setItemLabelGenerator(OrderStatus::name);
        statusFilter.setClearButtonVisible(true);
        statusFilter.addValueChangeListener(e -> loadOrders());

        Button refreshBtn = new Button("Odśwież listę", VaadinIcon.REFRESH.create(), e -> loadOrders());
        HorizontalLayout topBar = new HorizontalLayout(statusFilter, refreshBtn);
        topBar.setAlignItems(Alignment.BASELINE);

        configureGrid();
        add(topBar, grid);

        loadOrders();
    }

    private void configureGrid() {
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");

        grid.addColumn(OrderResponseDto::id).setHeader("ID").setWidth("160px");
        grid.addColumn(OrderResponseDto::userEmail).setHeader("Klient").setFlexGrow(1);
        grid.addColumn(order -> order.createdAt() != null ? order.createdAt().format(formatter) : "-")
                .setHeader("Czas złożenia");
        grid.addColumn(order -> String.format("%.2f zł", order.totalPrice())).setHeader("Wartość");

        grid.addComponentColumn(this::createStatusBadge).setHeader("Aktualny status");

        grid.addComponentColumn(this::createActionButtons).setHeader("Zmień status").setWidth("320px");
    }

    private Span createStatusBadge(OrderResponseDto order) {
        Span badge = new Span(order.status().name());
        badge.getElement().getThemeList().add("badge");
        if (order.status() == OrderStatus.COMPLETED) {
            badge.getElement().getThemeList().add("success");
        } else if (order.status() == OrderStatus.READY) {
            badge.getElement().getThemeList().add("primary");
        } else if (order.status() == OrderStatus.CANCELLED) {
            badge.getElement().getThemeList().add("error");
        }
        return badge;
    }

    private HorizontalLayout createActionButtons(OrderResponseDto order) {
        HorizontalLayout actions = new HorizontalLayout();

        if (order.status() == OrderStatus.SUBMITTED) {
            Button inProgressBtn = new Button("Do realizacji", e -> updateStatus(order.id(), OrderStatus.IN_PROGRESS));
            inProgressBtn.addThemeVariants(ButtonVariant.LUMO_SMALL, ButtonVariant.LUMO_PRIMARY);
            actions.add(inProgressBtn);
        }

        if (order.status() == OrderStatus.IN_PROGRESS) {
            Button readyBtn = new Button("Gotowe", e -> updateStatus(order.id(), OrderStatus.READY));
            readyBtn.addThemeVariants(ButtonVariant.LUMO_SMALL, ButtonVariant.LUMO_PRIMARY);
            actions.add(readyBtn);
        }

        if (order.status() == OrderStatus.READY) {
            Button completeBtn = new Button("Wydaj i opłać", e -> updateStatus(order.id(), OrderStatus.COMPLETED));
            completeBtn.addThemeVariants(ButtonVariant.LUMO_SMALL, ButtonVariant.LUMO_SUCCESS, ButtonVariant.LUMO_PRIMARY);
            actions.add(completeBtn);
        }

        if (order.status() != OrderStatus.COMPLETED && order.status() != OrderStatus.CANCELLED) {
            Button cancelBtn = new Button("Anuluj", e -> updateStatus(order.id(), OrderStatus.CANCELLED));
            cancelBtn.addThemeVariants(ButtonVariant.LUMO_SMALL, ButtonVariant.LUMO_ERROR);
            actions.add(cancelBtn);
        }

        return actions;
    }

    private void updateStatus(String orderId, OrderStatus newStatus) {
        try {
            orderService.updateOrderStatus(orderId, newStatus);
            String msg = "Zaktualizowano status zamówienia na: " + newStatus.name();
            if (newStatus == OrderStatus.COMPLETED) {
                msg += " (Punkty lojalnościowe zostały naliczone!)";
            }
            Notification notification = Notification.show(msg, 3000, Notification.Position.TOP_CENTER);
            notification.addThemeVariants(NotificationVariant.LUMO_SUCCESS);
            loadOrders();
        } catch (Exception ex) {
            Notification.show("Błąd aktualizacji: " + ex.getMessage(), 3000, Notification.Position.MIDDLE)
                    .addThemeVariants(NotificationVariant.LUMO_ERROR);
        }
    }

    private void loadOrders() {
        List<OrderResponseDto> orders;
        if (statusFilter.getValue() != null) {
            orders = orderService.getOrdersByStatus(statusFilter.getValue());
        } else {
            orders = orderService.getAllOrders();
        }
        grid.setItems(orders);
    }
}
