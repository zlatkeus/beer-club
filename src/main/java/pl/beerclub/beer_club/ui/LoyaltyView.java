package pl.beerclub.beer_club.ui;

import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.grid.Grid;
import com.vaadin.flow.component.html.H1;
import com.vaadin.flow.component.html.H2;
import com.vaadin.flow.component.html.H3;
import com.vaadin.flow.component.html.Paragraph;
import com.vaadin.flow.component.html.Span;
import com.vaadin.flow.component.icon.VaadinIcon;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.component.textfield.TextField;
import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.router.Route;
import pl.beerclub.beer_club.dto.PointBalanceDto;
import pl.beerclub.beer_club.dto.PointTransactionDto;
import pl.beerclub.beer_club.model.PointTransactionType;
import pl.beerclub.beer_club.service.LoyaltyService;

import java.time.format.DateTimeFormatter;
import java.util.List;

@Route(value = "loyalty", layout = MainLayout.class)
@PageTitle("Punkty Lojalnościowe | Beer Club")
public class LoyaltyView extends VerticalLayout {

    private final LoyaltyService loyaltyService;
    private final H1 balanceCounter = new H1("0");
    private final Grid<PointTransactionDto> historyGrid = new Grid<>();
    private final TextField emailInput = new TextField("Konto klienta (e-mail)");

    public LoyaltyView(LoyaltyService loyaltyService) {
        this.loyaltyService = loyaltyService;

        setSizeFull();
        setPadding(true);
        setSpacing(true);

        add(new H2("⭐ Program Lojalnościowy Beer Club"));

        emailInput.setValue("anna@gmail.com");
        emailInput.setWidth("280px");

        Button refreshBtn = new Button("Sprawdź", VaadinIcon.REFRESH.create(), e -> loadData());
        HorizontalLayout userRow = new HorizontalLayout(emailInput, refreshBtn);
        userRow.setAlignItems(Alignment.BASELINE);

        VerticalLayout balanceCard = createBalanceCard();
        configureHistoryGrid();

        add(userRow, balanceCard, new H3("📜 Historia punktów"), historyGrid);

        loadData();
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

    private void loadData() {
        String email = emailInput.getValue();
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
