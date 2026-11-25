package pl.beerclub.beer_club.ui;

import com.vaadin.flow.component.UI;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.button.ButtonVariant;
import com.vaadin.flow.component.dialog.Dialog;
import com.vaadin.flow.component.html.H2;
import com.vaadin.flow.component.html.H3;
import com.vaadin.flow.component.html.H4;
import com.vaadin.flow.component.html.Paragraph;
import com.vaadin.flow.component.html.Span;
import com.vaadin.flow.component.icon.VaadinIcon;
import com.vaadin.flow.component.notification.Notification;
import com.vaadin.flow.component.notification.NotificationVariant;
import com.vaadin.flow.component.orderedlayout.FlexLayout;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.component.textfield.TextField;
import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.router.Route;
import pl.beerclub.beer_club.dto.CouponResponseDto;
import pl.beerclub.beer_club.dto.CouponTemplateResponseDto;
import pl.beerclub.beer_club.dto.RedeemCouponRequest;
import pl.beerclub.beer_club.service.CouponService;

import java.util.List;

@Route(value = "coupons", layout = MainLayout.class)
@PageTitle("Katalog Kuponów | Beer Club")
public class CouponsView extends VerticalLayout {

    private final CouponService couponService;
    private final TextField emailInput = new TextField("Twoje konto (e-mail)");
    private final FlexLayout cardsLayout = new FlexLayout();

    public CouponsView(CouponService couponService) {
        this.couponService = couponService;

        setSizeFull();
        setPadding(true);
        setSpacing(true);

        add(new H2("🎁 Wymieniaj punkty na kupony i nagrody"));

        emailInput.setValue("anna@gmail.com");
        emailInput.setWidth("280px");

        cardsLayout.setFlexWrap(FlexLayout.FlexWrap.WRAP);
        cardsLayout.getStyle().set("gap", "var(--lumo-space-m)");

        add(emailInput, cardsLayout);

        loadCoupons();
    }

    private void loadCoupons() {
        cardsLayout.removeAll();
        List<CouponTemplateResponseDto> templates = couponService.getAvailableTemplates();

        for (CouponTemplateResponseDto template : templates) {
            cardsLayout.add(createCouponCard(template));
        }
    }

    private VerticalLayout createCouponCard(CouponTemplateResponseDto template) {
        VerticalLayout card = new VerticalLayout();
        card.setWidth("320px");
        card.getStyle()
                .set("border", "2px solid #e2e8f0")
                .set("border-radius", "var(--lumo-border-radius-l)")
                .set("background", "var(--lumo-base-color)")
                .set("box-shadow", "var(--lumo-box-shadow-s)");
        card.setPadding(true);

        H3 name = new H3(template.name());
        name.getStyle().set("margin", "0");

        Span costBadge = new Span(template.pointsCost() + " punktów ⭐");
        costBadge.getElement().getThemeList().add("badge");
        costBadge.getStyle()
                .set("font-size", "var(--lumo-font-size-m)")
                .set("font-weight", "bold")
                .set("color", "#92400e")
                .set("background", "#fef3c7");

        Paragraph desc = new Paragraph(template.description());
        desc.getStyle().set("min-height", "45px").set("font-size", "var(--lumo-font-size-s)");

        Button redeemBtn = new Button("Wymień punkty", VaadinIcon.GIFT.create(), e -> redeemCoupon(template));
        redeemBtn.addThemeVariants(ButtonVariant.LUMO_PRIMARY);
        redeemBtn.setWidthFull();

        card.add(name, costBadge, desc, redeemBtn);
        return card;
    }

    private void redeemCoupon(CouponTemplateResponseDto template) {
        String email = emailInput.getValue();
        if (email == null || email.isBlank()) {
            Notification.show("Wprowadź adres e-mail!", 3000, Notification.Position.MIDDLE)
                    .addThemeVariants(NotificationVariant.LUMO_ERROR);
            return;
        }

        try {
            CouponResponseDto coupon = couponService.redeemCoupon(new RedeemCouponRequest(email, template.id()));
            showRedemptionSuccessDialog(coupon);
        } catch (Exception ex) {
            Notification.show("Błąd wymiany: " + ex.getMessage(), 4000, Notification.Position.MIDDLE)
                    .addThemeVariants(NotificationVariant.LUMO_ERROR);
        }
    }

    private void showRedemptionSuccessDialog(CouponResponseDto coupon) {
        Dialog dialog = new Dialog();
        dialog.setHeaderTitle("🎉 Kupon został pomyślnie odebrany!");
        dialog.setWidth("450px");

        VerticalLayout content = new VerticalLayout();
        content.setAlignItems(Alignment.CENTER);

        H4 codeTitle = new H4("Twój unikalny kod kuponu:");
        H2 codeValue = new H2(coupon.code());
        codeValue.getStyle()
                .set("color", "var(--lumo-primary-color)")
                .set("border", "2px dashed var(--lumo-primary-color)")
                .set("padding", "var(--lumo-space-s) var(--lumo-space-m)")
                .set("border-radius", "var(--lumo-border-radius-m)")
                .set("letter-spacing", "2px");

        Button copyBtn = new Button("Skopiuj kod kuponu", VaadinIcon.COPY.create(), e -> {
            UI.getCurrent().getPage().executeJs("navigator.clipboard.writeText($0)", coupon.code());
            Notification.show("Skopiowano kod " + coupon.code() + " do schowka!", 2500, Notification.Position.TOP_CENTER)
                    .addThemeVariants(NotificationVariant.LUMO_SUCCESS);
        });
        copyBtn.addThemeVariants(ButtonVariant.LUMO_SUCCESS, ButtonVariant.LUMO_PRIMARY);

        Paragraph info = new Paragraph("Kod został zapisany na Twoim koncie. Możesz go użyć podczas składania zamówienia w koszyku.");
        info.getStyle().set("text-align", "center");

        content.add(codeTitle, codeValue, copyBtn, info);

        Button goToMyCouponsBtn = new Button("Zobacz Moje Kupony", e -> {
            dialog.close();
            UI.getCurrent().navigate(MyCouponsView.class);
        });
        goToMyCouponsBtn.addThemeVariants(ButtonVariant.LUMO_PRIMARY);

        Button closeBtn = new Button("Zamknij", e -> dialog.close());

        dialog.getFooter().add(goToMyCouponsBtn, closeBtn);
        dialog.add(content);
        dialog.open();
    }
}
