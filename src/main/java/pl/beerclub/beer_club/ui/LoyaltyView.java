package pl.beerclub.beer_club.ui;

import com.vaadin.flow.component.UI;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.button.ButtonVariant;
import com.vaadin.flow.component.grid.Grid;
import com.vaadin.flow.component.html.H1;
import com.vaadin.flow.component.html.H2;
import com.vaadin.flow.component.html.H3;
import com.vaadin.flow.component.html.Paragraph;
import com.vaadin.flow.component.html.Span;
import com.vaadin.flow.component.icon.VaadinIcon;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.router.Route;
import pl.beerclub.beer_club.dto.PointBalanceDto;
import pl.beerclub.beer_club.dto.PointTransactionDto;
import pl.beerclub.beer_club.model.PointTransactionType;
import pl.beerclub.beer_club.service.LoyaltyService;
import pl.beerclub.beer_club.service.UserService;

import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Optional;

@Route(value = "loyalty", layout = MainLayout.class)
@PageTitle("Punkty Lojalnościowe | Beer Club")
public class LoyaltyView extends VerticalLayout {

    private final LoyaltyService loyaltyService;
    private final UserService userService;
    private final H1 balanceCounter = new H1("0");
    private final Grid<PointTransactionDto> historyGrid = new Grid<>();

    public LoyaltyView(LoyaltyService loyaltyService, UserService userService) {
        this.loyaltyService = loyaltyService;
        this.userService = userService;

        setSizeFull();
        setPadding(true);
        setSpacing(true);

        add(new H2("⭐ Program Lojalnościowy Beer Club"));

        Optional<String> userEmailOpt = UiSession.resolveEmail(userService);
        if (userEmailOpt.isEmpty()) {
            VerticalLayout notLoggedIn = new VerticalLayout();
            notLoggedIn.setPadding(false);
            notLoggedIn.add(new Paragraph("Zaloguj się, aby sprawdzić stan swoich punktów lojalnościowych i historię operacji."));
            Button loginBtn = new Button("Zaloguj się", e -> UI.getCurrent().navigate("login"));
            loginBtn.addThemeVariants(ButtonVariant.LUMO_PRIMARY);
            notLoggedIn.add(loginBtn);
            add(notLoggedIn);
            return;
        }

        String email = userEmailOpt.get();

        Button refreshBtn = new Button("Odśwież", VaadinIcon.REFRESH.create(), e -> loadData(email));

        VerticalLayout balanceCard = createBalanceCard();
        configureHistoryGrid();

        add(refreshBtn, balanceCard, new H3("📜 Historia punktów"), historyGrid);

        loadData(email);
    }

    private VerticalLayout createBalanceCard() {
        VerticalLayout card = new VerticalLayout();
        card.setWidth("400px");
        card.getStyle()
                .set("background", "linear-gradient(135deg, #fef3c7 0%, #fde68a 100%)")
                .set("border-radius", "var(--lumo-border-radius-l)")
                .set("padding", "var(--lumo-space-l)")
                .set("box-shadow", "var(--lumo-box-shadow-s)");

        Span title = new Span("AKTUALNY STAN TWOICH PUNKTÓW");
        title.getStyle()
                .set("font-size", "var(--lumo-font-size-xs)")
                .set("font-weight", "bold")
                .set("color", "#92400e")
                .set("letter-spacing", "1px");

        balanceCounter.getStyle()
                .set("color", "#78350f")
                .set("margin", "0")
                .set("font-size", "3rem");

        Paragraph rule = new Paragraph("Otrzymujesz 1 punkt za każde wydane 10 zł przy opłaceniu zamówienia. Wymieniaj punkty na darmowe piwo i zniżki w katalogu nagród!");
        rule.getStyle()
                .set("font-size", "var(--lumo-font-size-s)")
                .set("color", "#92400e");

        card.add(title, balanceCounter, rule);
        return card;
    }

    private void configureHistoryGrid() {
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");

        historyGrid.addColumn(tx -> tx.createdAt() != null ? tx.createdAt().format(formatter) : "-")
                .setHeader("Data i czas").setWidth("170px");

        historyGrid.addComponentColumn(tx -> {
            Span badge = new Span(tx.type().name());
            badge.getElement().getThemeList().add("badge");
            if (tx.type() == PointTransactionType.EARNED) {
                badge.getElement().getThemeList().add("success");
            } else if (tx.type() == PointTransactionType.SPENT) {
                badge.getElement().getThemeList().add("error");
            } else {
                badge.getElement().getThemeList().add("contrast");
            }
            return badge;
        }).setHeader("Operacja");

        historyGrid.addComponentColumn(tx -> {
            Span pointsSpan = new Span();
            if (tx.type() == PointTransactionType.SPENT) {
                pointsSpan.setText("-" + tx.points() + " pkt");
                pointsSpan.getStyle().set("color", "var(--lumo-error-text-color)").set("font-weight", "bold");
            } else {
                pointsSpan.setText("+" + tx.points() + " pkt");
                pointsSpan.getStyle().set("color", "var(--lumo-success-text-color)").set("font-weight", "bold");
            }
            return pointsSpan;
        }).setHeader("Punkty");

        historyGrid.addColumn(PointTransactionDto::description).setHeader("Opis operacji").setFlexGrow(2);
    }

    private void loadData(String email) {
        if (email == null || email.isBlank()) return;

        try {
            PointBalanceDto balance = loyaltyService.getBalance(email);
            balanceCounter.setText(balance.points() + " ⭐");
            List<PointTransactionDto> history = loyaltyService.getHistory(email);
            historyGrid.setItems(history);
        } catch (Exception ex) {
            balanceCounter.setText("0 ⭐");
            historyGrid.setItems(List.of());
        }
    }
}
