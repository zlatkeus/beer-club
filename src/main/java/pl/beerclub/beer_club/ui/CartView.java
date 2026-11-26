package pl.beerclub.beer_club.ui;

import com.vaadin.flow.component.UI;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.button.ButtonVariant;
import com.vaadin.flow.component.combobox.ComboBox;
import com.vaadin.flow.component.dialog.Dialog;
import com.vaadin.flow.component.grid.Grid;
import com.vaadin.flow.component.html.H2;
import com.vaadin.flow.component.html.H3;
import com.vaadin.flow.component.html.H4;
import com.vaadin.flow.component.html.Paragraph;
import com.vaadin.flow.component.html.Span;
import com.vaadin.flow.component.icon.VaadinIcon;
import com.vaadin.flow.component.notification.Notification;
import com.vaadin.flow.component.notification.NotificationVariant;
import com.vaadin.flow.component.orderedlayout.FlexComponent;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.component.textfield.TextField;
import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.router.Route;
import pl.beerclub.beer_club.dto.CouponResponseDto;
import pl.beerclub.beer_club.dto.CouponValidationResponseDto;
import pl.beerclub.beer_club.dto.CreateOrderItemRequest;
import pl.beerclub.beer_club.dto.CreateOrderRequest;
import pl.beerclub.beer_club.dto.OrderResponseDto;
import pl.beerclub.beer_club.service.CartService;
import pl.beerclub.beer_club.service.CouponService;
import pl.beerclub.beer_club.service.OrderService;
import pl.beerclub.beer_club.service.UserService;

import java.util.List;
import java.util.Optional;

@Route(value = "cart", layout = MainLayout.class)
@PageTitle("Koszyk | Beer Club")
public class CartView extends VerticalLayout {

    private final CartService cartService;
    private final OrderService orderService;
    private final CouponService couponService;
    private final UserService userService;

    private final Grid<CartService.CartItem> grid = new Grid<>();
    private final Paragraph subtotalLabel = new Paragraph();
    private final Paragraph discountLabel = new Paragraph();
    private final H3 finalTotalLabel = new H3();

    private final TextField inlineCouponInput = new TextField("Czy posiadasz kupon?");
    private final Button inlineApplyBtn = new Button("Zastosuj kod", VaadinIcon.TICKET.create());
    private final Button inlineRemoveBtn = new Button("Usuń kod", VaadinIcon.CLOSE_CIRCLE.create());
    private final Span inlineCouponMsg = new Span();

    private final Button checkoutBtn = new Button("Przejdź do kasy i opłać", VaadinIcon.ARROW_RIGHT.create());

    private CouponValidationResponseDto appliedCoupon = null;
    private double calculatedDiscount = 0.0;

    public CartView(CartService cartService, OrderService orderService, CouponService couponService, UserService userService) {
        this.cartService = cartService;
        this.orderService = orderService;
        this.couponService = couponService;
        this.userService = userService;

        setSizeFull();
        setPadding(true);
        setSpacing(true);

        add(new H2("🛒 Twój Koszyk"));

        if (cartService.isEmpty()) {
            add(new Paragraph("Twój koszyk jest obecnie pusty."));
            Button backToCatalogBtn = new Button("Przejdź do oferty piw", VaadinIcon.ARROW_LEFT.create(),
                    e -> UI.getCurrent().navigate(BeersView.class));
            backToCatalogBtn.addThemeVariants(ButtonVariant.LUMO_PRIMARY);
            add(backToCatalogBtn);
            return;
        }

        configureGrid();

        VerticalLayout summaryCard = createSummaryCard();
        VerticalLayout inlineCouponSection = createInlineCouponSection();

        checkoutBtn.addThemeVariants(ButtonVariant.LUMO_PRIMARY, ButtonVariant.LUMO_SUCCESS);
        checkoutBtn.addClickListener(e -> startCheckoutFlow());

        Button clearCartBtn = new Button("Wyczyść koszyk", VaadinIcon.TRASH.create(), e -> {
            cartService.clear();
            appliedCoupon = null;
            UI.getCurrent().getPage().reload();
        });
        clearCartBtn.addThemeVariants(ButtonVariant.LUMO_ERROR);

        HorizontalLayout actions = new HorizontalLayout(checkoutBtn, clearCartBtn);
        actions.setAlignItems(Alignment.CENTER);

        refresh();

        Optional<String> userEmailOpt = UiSession.resolveEmail(userService);
        if (userEmailOpt.isPresent()) {
            add(grid, summaryCard, inlineCouponSection, actions);
        } else {
            Span loginNotice = new Span("ℹ️ Do finalizacji zamówienia wymagane jest logowanie. Produkty w koszyku zostaną zachowane.");
            loginNotice.getStyle().set("color", "var(--lumo-secondary-text-color)").set("font-size", "var(--lumo-font-size-s)");
            add(grid, summaryCard, inlineCouponSection, loginNotice, actions);
        }
    }

    private void configureGrid() {
        grid.addColumn(CartService.CartItem::getBeerName).setHeader("Piwo").setFlexGrow(2);
        grid.addColumn(item -> String.format("%.2f zł", item.getUnitPrice())).setHeader("Cena jedn.");

        grid.addComponentColumn(item -> {
            Button minusBtn = new Button("-", e -> {
                cartService.updateQuantity(item.getBeerId(), item.getQuantity() - 1);
                recalculateDiscount();
                refresh();
            });
            minusBtn.addThemeVariants(ButtonVariant.LUMO_SMALL);

            Button plusBtn = new Button("+", e -> {
                cartService.updateQuantity(item.getBeerId(), item.getQuantity() + 1);
                recalculateDiscount();
                refresh();
            });
            plusBtn.addThemeVariants(ButtonVariant.LUMO_SMALL);

            Paragraph qty = new Paragraph(String.valueOf(item.getQuantity()));
            qty.getStyle().set("margin", "0 var(--lumo-space-s)");

            HorizontalLayout qtyLayout = new HorizontalLayout(minusBtn, qty, plusBtn);
            qtyLayout.setAlignItems(Alignment.CENTER);
            return qtyLayout;
        }).setHeader("Ilość");

        grid.addColumn(item -> String.format("%.2f zł", item.getSubtotal())).setHeader("Wartość");

        grid.addComponentColumn(item -> {
            Button removeBtn = new Button(VaadinIcon.TRASH.create(), e -> {
                cartService.removeItem(item.getBeerId());
                recalculateDiscount();
                refresh();
            });
            removeBtn.addThemeVariants(ButtonVariant.LUMO_ERROR, ButtonVariant.LUMO_SMALL);
            return removeBtn;
        }).setHeader("Usuń");
    }

    private VerticalLayout createSummaryCard() {
        VerticalLayout card = new VerticalLayout();
        card.setWidth("380px");
        card.getStyle()
                .set("background-color", "var(--lumo-contrast-5pct)")
                .set("border-radius", "var(--lumo-border-radius-m)")
                .set("padding", "var(--lumo-space-m)")
                .set("margin-top", "var(--lumo-space-s)");

        subtotalLabel.getStyle().set("margin", "0").set("color", "var(--lumo-secondary-text-color)");
        discountLabel.getStyle().set("margin", "0").set("color", "var(--lumo-success-text-color)")
                .set("font-weight", "bold");
        discountLabel.setVisible(false);

        finalTotalLabel.getStyle().set("margin-top", "var(--lumo-space-xs)").set("color", "var(--lumo-primary-color)");

        card.add(subtotalLabel, discountLabel, finalTotalLabel);
        return card;
    }

    private VerticalLayout createInlineCouponSection() {
        VerticalLayout section = new VerticalLayout();
        section.setPadding(false);
        section.setSpacing(true);
        section.setWidth("520px");

        inlineCouponInput.setPlaceholder("Wpisz kod kuponu (np. BEER-XXXX)");
        inlineCouponInput.setClearButtonVisible(true);
        inlineCouponInput.setWidth("280px");

        inlineApplyBtn.addThemeVariants(ButtonVariant.LUMO_PRIMARY);
        inlineApplyBtn.addClickListener(e -> applyCouponCode(inlineCouponInput.getValue()));

        inlineRemoveBtn.addThemeVariants(ButtonVariant.LUMO_TERTIARY, ButtonVariant.LUMO_ERROR);
        inlineRemoveBtn.setVisible(false);
        inlineRemoveBtn.addClickListener(e -> removeCoupon());

        HorizontalLayout inputRow = new HorizontalLayout(inlineCouponInput, inlineApplyBtn, inlineRemoveBtn);
        inputRow.setAlignItems(Alignment.BASELINE);

        inlineCouponMsg.getStyle().set("font-size", "var(--lumo-font-size-s)");

        section.add(inputRow, inlineCouponMsg);
        return section;
    }

    private void applyCouponCode(String code) {
        if (code == null || code.isBlank()) {
            Notification.show("Wpisz kod kuponu", 2500, Notification.Position.MIDDLE)
                    .addThemeVariants(NotificationVariant.LUMO_WARNING);
            return;
        }

        CouponValidationResponseDto validation = couponService.verifyCoupon(code);
        if (!validation.valid()) {
            appliedCoupon = null;
            calculatedDiscount = 0.0;
            inlineCouponMsg.setText("❌ " + validation.message());
            inlineCouponMsg.getStyle().set("color", "var(--lumo-error-color)");
            inlineRemoveBtn.setVisible(false);
            refresh();
            return;
        }

        appliedCoupon = validation;
        recalculateDiscount();

        inlineCouponInput.setValue(validation.code());
        inlineCouponMsg.setText(String.format("✅ Zastosowano kupon: %s (-%.2f zł)", validation.name(), calculatedDiscount));
        inlineCouponMsg.getStyle().set("color", "var(--lumo-success-color)");
        inlineRemoveBtn.setVisible(true);

        Notification notification = Notification.show("Kupon naliczony! Cena obniżona o " + String.format("%.2f zł", calculatedDiscount), 3000, Notification.Position.TOP_CENTER);
        notification.addThemeVariants(NotificationVariant.LUMO_SUCCESS);

        refresh();
    }

    private void removeCoupon() {
        appliedCoupon = null;
        calculatedDiscount = 0.0;
        inlineCouponInput.clear();
        inlineCouponMsg.setText("");
        inlineRemoveBtn.setVisible(false);
        refresh();
    }

    private void recalculateDiscount() {
        if (appliedCoupon == null || cartService.isEmpty()) {
            calculatedDiscount = 0.0;
            return;
        }

        double subtotal = cartService.getTotalPrice();
        String type = appliedCoupon.discountType() != null ? appliedCoupon.discountType().toUpperCase() : "";
        double val = appliedCoupon.discountValue();

        switch (type) {
            case "FIXED_AMOUNT":
                calculatedDiscount = Math.min(subtotal, Math.max(0.0, val));
                break;
            case "PERCENTAGE":
                double pct = Math.max(0.0, Math.min(100.0, val));
                calculatedDiscount = subtotal * (pct / 100.0);
                break;
            case "FREE_BEER":
                calculatedDiscount = cartService.getItems().stream()
                        .mapToDouble(CartService.CartItem::getUnitPrice)
                        .min()
                        .orElse(val > 0 ? val : 0.0);
                break;
            case "TWO_FOR_ONE":
                int totalCount = cartService.getItems().stream().mapToInt(CartService.CartItem::getQuantity).sum();
                if (totalCount >= 2) {
                    calculatedDiscount = cartService.getItems().stream()
                            .mapToDouble(CartService.CartItem::getUnitPrice)
                            .min()
                            .orElse(0.0);
                } else {
                    calculatedDiscount = 0.0;
                }
                break;
            default:
                calculatedDiscount = val > 0 ? Math.min(subtotal, val) : 0.0;
                break;
        }
    }

    private void refresh() {
        if (cartService.isEmpty()) {
            UI.getCurrent().getPage().reload();
            return;
        }

        grid.setItems(cartService.getItems());
        double subtotal = cartService.getTotalPrice();
        double finalPrice = Math.max(0.0, subtotal - calculatedDiscount);

        subtotalLabel.setText(String.format("Wartość produktów: %.2f zł", subtotal));

        if (calculatedDiscount > 0.0) {
            discountLabel.setVisible(true);
            discountLabel.setText(String.format("Zniżka z kuponu: -%.2f zł", calculatedDiscount));
            finalTotalLabel.setText(String.format("Do zapłaty: %.2f zł", finalPrice));
            checkoutBtn.setText(String.format("Przejdź do kasy i opłać (%.2f zł)", finalPrice));
        } else {
            discountLabel.setVisible(false);
            finalTotalLabel.setText(String.format("Do zapłaty: %.2f zł", subtotal));
            checkoutBtn.setText(String.format("Przejdź do kasy i opłać (%.2f zł)", subtotal));
        }
    }

    private void startCheckoutFlow() {
        Optional<String> userEmailOpt = UiSession.resolveEmail(userService);
        if (userEmailOpt.isEmpty()) {
            Notification notification = Notification.show(
                    "Nie jesteś zalogowany! Aby złożyć zamówienie i dokonać płatności, zaloguj się lub zarejestruj konto.",
                    4000,
                    Notification.Position.MIDDLE
            );
            notification.addThemeVariants(NotificationVariant.LUMO_ERROR);
            UI.getCurrent().navigate("login");
            return;
        }

        String email = userEmailOpt.get();
        if (appliedCoupon != null) {
            // Already applied directly
            executeOrder(email, appliedCoupon.code());
        } else {
            // Open Window 1: Ask "Czy posiadasz kupon?"
            openWindow1_Question(email);
        }
    }

    // ==========================================
    // OKNO 1: Pytanie czy posiadasz kupon (TAK / NIE)
    // ==========================================
    private void openWindow1_Question(String email) {
        Dialog dialog = new Dialog();
        dialog.setHeaderTitle("Kasa: Płatność za zamówienie");
        dialog.setWidth("600px");

        VerticalLayout layout = new VerticalLayout();
        layout.setPadding(true);
        layout.setSpacing(true);

        H3 questionTitle = new H3("Czy posiadasz kupon rabatowy?");
        questionTitle.getStyle().set("margin-top", "0").set("color", "var(--lumo-primary-color)");

        Paragraph desc = new Paragraph("Kupon rabatowy obniża łączną cenę zamówienia. Jeśli posiadasz kod promocyjny lub masz kupony na swoim koncie, wybierz 'Tak'.");
        desc.getStyle().set("color", "var(--lumo-secondary-text-color)");

        Span totalSpan = new Span(String.format("Aktualna kwota zamówienia: %.2f zł", cartService.getTotalPrice()));
        totalSpan.getStyle().set("font-weight", "bold").set("font-size", "var(--lumo-font-size-l)");

        layout.add(questionTitle, desc, totalSpan);
        dialog.add(layout);

        // Rząd 1: Nie, przejdź do opłacenia -> Tak, posiadam kupon
        Button noBtn = new Button("Nie, przejdź do opłacenia", VaadinIcon.ARROW_RIGHT.create(), e -> {
            dialog.close();
            executeOrder(email, null);
        });
        noBtn.addThemeVariants(ButtonVariant.LUMO_PRIMARY);

        Button yesBtn = new Button("Tak, posiadam kupon", VaadinIcon.TICKET.create(), e -> {
            dialog.close();
            openWindow2_ApplyCoupon(email);
        });
        yesBtn.addThemeVariants(ButtonVariant.LUMO_PRIMARY, ButtonVariant.LUMO_SUCCESS);

        HorizontalLayout row1 = new HorizontalLayout(noBtn, yesBtn);
        row1.setWidthFull();
        row1.setJustifyContentMode(FlexComponent.JustifyContentMode.CENTER);
        row1.setAlignItems(FlexComponent.Alignment.CENTER);
        row1.getStyle().set("justify-content", "center").set("flex-wrap", "nowrap").set("gap", "12px");

        // Rząd 2: Wróć do koszyka (dokładnie po środku pod 1 rzędem)
        Button cancelBtn = new Button("Wróć do koszyka", e -> dialog.close());
        cancelBtn.addThemeVariants(ButtonVariant.LUMO_TERTIARY);

        HorizontalLayout row2 = new HorizontalLayout(cancelBtn);
        row2.setWidthFull();
        row2.setJustifyContentMode(FlexComponent.JustifyContentMode.CENTER);
        row2.setAlignItems(FlexComponent.Alignment.CENTER);
        row2.getStyle().set("justify-content", "center");

        VerticalLayout footerContainer = new VerticalLayout(row1, row2);
        footerContainer.setPadding(false);
        footerContainer.setSpacing(true);
        footerContainer.setWidthFull();
        footerContainer.setAlignItems(FlexComponent.Alignment.CENTER);
        footerContainer.getStyle().set("width", "100%").set("align-items", "center");

        dialog.getFooter().add(footerContainer);
        dialog.open();
    }

    // ==========================================
    // OKNO 2: Wybór z listy lub wpisanie ręczne
    // ==========================================
    private void openWindow2_ApplyCoupon(String email) {
        Dialog dialog = new Dialog();
        dialog.setHeaderTitle("🎟️ Zastosuj kupon rabatowy");
        dialog.setWidth("520px");

        VerticalLayout layout = new VerticalLayout();
        layout.setPadding(true);
        layout.setSpacing(true);

        double subtotal = cartService.getTotalPrice();

        // 1. Pobieramy aktywne kupony z konta użytkownika
        List<CouponResponseDto> myCoupons = couponService.getUserCoupons(email, true);

        TextField codeField = new TextField("Wpisz kod kuponu ręcznie:");
        codeField.setPlaceholder("np. BEER-XXXX");
        codeField.setWidthFull();

        ComboBox<CouponResponseDto> myCouponsCombo = new ComboBox<>("Wybierz ze swoich kuponów na koncie:");
        myCouponsCombo.setWidthFull();
        myCouponsCombo.setPlaceholder("Wybierz kupon z listy...");

        if (!myCoupons.isEmpty()) {
            myCouponsCombo.setItems(myCoupons);
            myCouponsCombo.setItemLabelGenerator(c -> String.format("%s - %s (%s)", c.code(), c.name(), c.discountType()));
            myCouponsCombo.addValueChangeListener(ev -> {
                if (ev.getValue() != null) {
                    codeField.setValue(ev.getValue().code());
                }
            });
            layout.add(myCouponsCombo);
        } else {
            Paragraph noCoupons = new Paragraph("Brak aktywnych kuponów przypisanych do Twojego konta. Możesz wpisać kod ręcznie:");
            noCoupons.getStyle().set("color", "var(--lumo-secondary-text-color)").set("font-size", "var(--lumo-font-size-s)");
            layout.add(noCoupons);
        }

        layout.add(codeField);

        // Podsumowanie cenowe w oknie
        Span statusSpan = new Span();
        statusSpan.getStyle().set("font-size", "var(--lumo-font-size-s)");

        H4 priceHeader = new H4(String.format("Do zapłaty: %.2f zł", subtotal));
        priceHeader.getStyle().set("color", "var(--lumo-primary-color)");

        final double[] currentPayable = {subtotal};
        final String[] validCode = {null};

        Button verifyBtn = new Button("Nalicz rabat", VaadinIcon.CHECK.create(), e -> {
            String enteredCode = codeField.getValue();
            if (enteredCode == null || enteredCode.isBlank()) {
                statusSpan.setText("Wpisz lub wybierz kod kuponu!");
                statusSpan.getStyle().set("color", "var(--lumo-error-color)");
                return;
            }

            CouponValidationResponseDto val = couponService.verifyCoupon(enteredCode);
            if (val.valid()) {
                appliedCoupon = val;
                recalculateDiscount();
                validCode[0] = val.code();
                currentPayable[0] = Math.max(0.0, subtotal - calculatedDiscount);

                statusSpan.setText(String.format("✅ Zastosowano: %s (-%.2f zł)", val.name(), calculatedDiscount));
                statusSpan.getStyle().set("color", "var(--lumo-success-color)");

                priceHeader.setText(String.format("Do zapłaty po rabacie: %.2f zł (oszczędzasz %.2f zł)", currentPayable[0], calculatedDiscount));
                refresh();
            } else {
                statusSpan.setText("❌ " + val.message());
                statusSpan.getStyle().set("color", "var(--lumo-error-color)");
            }
        });
        verifyBtn.addThemeVariants(ButtonVariant.LUMO_PRIMARY);

        layout.add(verifyBtn, statusSpan, priceHeader);
        dialog.add(layout);

        // Przycisk "Wróć do Okna 1"
        Button backBtn = new Button("Wróć", VaadinIcon.ARROW_LEFT.create(), e -> {
            dialog.close();
            openWindow1_Question(email);
        });

        // Przycisk "Opłać zamówienie"
        Button payBtn = new Button("Opłać zamówienie", VaadinIcon.CREDIT_CARD.create(), e -> {
            dialog.close();
            executeOrder(email, validCode[0]);
        });
        payBtn.addThemeVariants(ButtonVariant.LUMO_PRIMARY, ButtonVariant.LUMO_SUCCESS);

        dialog.getFooter().add(backBtn, payBtn);
        dialog.open();
    }

    private void executeOrder(String email, String couponCode) {
        List<CreateOrderItemRequest> items = cartService.getItems().stream()
                .map(it -> new CreateOrderItemRequest(it.getBeerId(), it.getQuantity()))
                .toList();

        CreateOrderRequest request = new CreateOrderRequest(email, items, couponCode);
        try {
            OrderResponseDto order = orderService.createOrder(request);
            cartService.clear();
            appliedCoupon = null;
            calculatedDiscount = 0.0;

            String successMsg = couponCode != null
                    ? String.format("Zamówienie #%s zostało pomyślnie opłacone z kuponem rabatowym!", order.id())
                    : String.format("Zamówienie #%s zostało pomyślnie opłacone!", order.id());

            Notification notification = Notification.show(successMsg, 4000, Notification.Position.TOP_CENTER);
            notification.addThemeVariants(NotificationVariant.LUMO_SUCCESS);
            UI.getCurrent().navigate(MyOrdersView.class);
        } catch (Exception ex) {
            Notification.show("Błąd podczas składania zamówienia: " + ex.getMessage(), 4000, Notification.Position.MIDDLE)
                    .addThemeVariants(NotificationVariant.LUMO_ERROR);
        }
    }
}
