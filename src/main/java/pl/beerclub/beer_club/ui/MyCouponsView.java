package pl.beerclub.beer_club.ui;

import com.vaadin.flow.component.UI;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.button.ButtonVariant;
import com.vaadin.flow.component.checkbox.Checkbox;
import com.vaadin.flow.component.grid.Grid;
import com.vaadin.flow.component.html.H2;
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
import pl.beerclub.beer_club.model.CouponStatus;
import pl.beerclub.beer_club.service.CouponService;

import java.time.format.DateTimeFormatter;
import java.util.List;

@Route(value = "my-coupons", layout = MainLayout.class)
@PageTitle("Moje Kupony | Beer Club")
public class MyCouponsView extends VerticalLayout {

    private final CouponService couponService;
    private final Grid<CouponResponseDto> grid = new Grid<>();
    private final TextField emailFilter = new TextField("Adres e-mail");
    private final Checkbox activeOnlyCheck = new Checkbox("Tylko aktywne kupony", true);

    public MyCouponsView(CouponService couponService) {
        this.couponService = couponService;

        setSizeFull();
        setPadding(true);
        setSpacing(true);

        add(new H2("🎫 Twoje Kody Kuponów"));

        emailFilter.setValue("anna@gmail.com");
        emailFilter.setWidth("280px");

        Button refreshBtn = new Button("Odśwież", VaadinIcon.REFRESH.create(), e -> loadCoupons());
        activeOnlyCheck.addValueChangeListener(e -> loadCoupons());

        HorizontalLayout topBar = new HorizontalLayout(emailFilter, activeOnlyCheck, refreshBtn);
        topBar.setAlignItems(Alignment.BASELINE);

        configureGrid();
        add(topBar, grid);

        loadCoupons();
    }

    private void configureGrid() {
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");

        grid.addComponentColumn(coupon -> {
            Span codeSpan = new Span(coupon.code());
            codeSpan.getStyle()
                    .set("font-family", "monospace")
                    .set("font-weight", "bold")
                    .set("font-size", "var(--lumo-font-size-m)")
                    .set("color", "var(--lumo-primary-color)");
            return codeSpan;
        }).setHeader("Kod promocyjny").setWidth("190px");

        grid.addColumn(CouponResponseDto::name).setHeader("Nazwa nagrody").setFlexGrow(1);

        grid.addComponentColumn(coupon -> {
            Span badge = new Span(coupon.status().name());
            badge.getElement().getThemeList().add("badge");
            if (coupon.status() == CouponStatus.ACTIVE) {
                badge.getElement().getThemeList().add("success");
            } else if (coupon.status() == CouponStatus.USED) {
                badge.getElement().getThemeList().add("contrast");
            } else {
                badge.getElement().getThemeList().add("error");
            }
            return badge;
        }).setHeader("Status");

        grid.addColumn(c -> c.createdAt() != null ? c.createdAt().format(formatter) : "-")
                .setHeader("Data wydania");

        grid.addColumn(c -> c.expiresAt() != null ? c.expiresAt().format(formatter) : "-")
                .setHeader("Ważny do");

        grid.addComponentColumn(coupon -> {
            Button copyBtn = new Button("Kopiuj", VaadinIcon.COPY.create(), e -> {
                UI.getCurrent().getPage().executeJs("navigator.clipboard.writeText($0)", coupon.code());
                Notification.show("Skopiowano kod: " + coupon.code(), 2000, Notification.Position.TOP_CENTER)
                        .addThemeVariants(NotificationVariant.LUMO_SUCCESS);
            });
            copyBtn.addThemeVariants(ButtonVariant.LUMO_SMALL, ButtonVariant.LUMO_TERTIARY);
            return copyBtn;
        }).setHeader("Akcja").setWidth("120px");
    }

    private void loadCoupons() {
        String email = emailFilter.getValue();
        if (email == null || email.isBlank()) return;

        List<CouponResponseDto> coupons = couponService.getUserCoupons(email, activeOnlyCheck.getValue());
        grid.setItems(coupons);
    }
}
