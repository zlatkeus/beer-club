package pl.beerclub.beer_club.ui;

import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.button.ButtonVariant;
import com.vaadin.flow.component.html.H2;
import com.vaadin.flow.component.html.H3;
import com.vaadin.flow.component.html.Paragraph;
import com.vaadin.flow.component.html.Span;
import com.vaadin.flow.component.icon.VaadinIcon;
import com.vaadin.flow.component.notification.Notification;
import com.vaadin.flow.component.notification.NotificationVariant;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.component.textfield.TextField;
import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.router.Route;
import pl.beerclub.beer_club.dto.CouponResponseDto;
import pl.beerclub.beer_club.dto.CouponValidationResponseDto;
import pl.beerclub.beer_club.service.CouponService;

@Route(value = "employee/coupons", layout = MainLayout.class)
@PageTitle("Weryfikacja Kuponów | Beer Club")
public class EmployeeCouponVerifyView extends VerticalLayout {

    private final CouponService couponService;
    private final TextField codeInput = new TextField("Wprowadź kod kuponu klienta (np. BEER-XXXX-YYYY)");
    private final VerticalLayout resultContainer = new VerticalLayout();

    public EmployeeCouponVerifyView(CouponService couponService) {
        this.couponService = couponService;

        setSizeFull();
        setPadding(true);
        setSpacing(true);

        add(new H2("🔍 Narzędzie Weryfikacji i Realizacji Kuponów"));

        codeInput.setWidth("380px");
        codeInput.setPlaceholder("np. BEER-A1B2-C3D4");
        codeInput.setClearButtonVisible(true);

        Button verifyBtn = new Button("Sprawdź kod", VaadinIcon.SEARCH.create(), e -> verifyCoupon());
        verifyBtn.addThemeVariants(ButtonVariant.LUMO_PRIMARY);

        HorizontalLayout inputRow = new HorizontalLayout(codeInput, verifyBtn);
        inputRow.setAlignItems(Alignment.BASELINE);

        resultContainer.setPadding(false);
        resultContainer.setSpacing(true);

        add(inputRow, resultContainer);
    }

    private void verifyCoupon() {
        resultContainer.removeAll();
        String code = codeInput.getValue();

        if (code == null || code.isBlank()) {
            Notification.show("Wprowadź kod kuponu!", 2500, Notification.Position.MIDDLE)
                    .addThemeVariants(NotificationVariant.LUMO_ERROR);
            return;
        }

        CouponValidationResponseDto validation = couponService.verifyCoupon(code);

        VerticalLayout card = new VerticalLayout();
        card.setWidth("480px");
        card.setPadding(true);
        card.getStyle().set("border-radius", "var(--lumo-border-radius-l)");

        if (validation.valid()) {
            card.getStyle()
                    .set("background", "#ecfdf5")
                    .set("border", "2px solid #10b981");

            H3 title = new H3("✅ Kupon Prawidłowy i Aktywny");
            title.getStyle().set("color", "#065f46").set("margin", "0");

            Span nameSpan = new Span("Nagroda: " + validation.name());
            nameSpan.getStyle().set("font-weight", "bold").set("font-size", "var(--lumo-font-size-l)");

            Paragraph msg = new Paragraph(validation.message());
            msg.getStyle().set("color", "#047857");

            Button useBtn = new Button("Zrealizuj i pobierz zniżkę", VaadinIcon.CHECK.create(), e -> executeRedemption(validation.code()));
            useBtn.addThemeVariants(ButtonVariant.LUMO_PRIMARY, ButtonVariant.LUMO_SUCCESS);
            useBtn.setWidthFull();

            card.add(title, nameSpan, msg, useBtn);
        } else {
            card.getStyle()
                    .set("background", "#fef2f2")
                    .set("border", "2px solid #ef4444");

            H3 title = new H3("❌ Kupon Nieważny lub Niedostępny");
            title.getStyle().set("color", "#991b1b").set("margin", "0");

            Paragraph msg = new Paragraph(validation.message());
            msg.getStyle().set("color", "#b91c1c").set("font-size", "var(--lumo-font-size-m)");

            card.add(title, msg);
        }

        resultContainer.add(card);
    }

    private void executeRedemption(String code) {
        try {
            CouponResponseDto used = couponService.useCoupon(code);
            Notification notification = Notification.show("Kupon " + used.code() + " został pomyślnie zrealizowany!", 4000, Notification.Position.TOP_CENTER);
            notification.addThemeVariants(NotificationVariant.LUMO_SUCCESS);
            codeInput.clear();
            resultContainer.removeAll();
        } catch (Exception ex) {
            Notification.show("Błąd podczas realizacji kuponu: " + ex.getMessage(), 4000, Notification.Position.MIDDLE)
                    .addThemeVariants(NotificationVariant.LUMO_ERROR);
        }
    }
}
