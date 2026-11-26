package pl.beerclub.beer_club.ui;

import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.html.H2;
import com.vaadin.flow.component.notification.Notification;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.component.textfield.NumberField;
import com.vaadin.flow.component.textfield.TextArea;
import com.vaadin.flow.component.textfield.TextField;
import com.vaadin.flow.router.BeforeEnterEvent;
import com.vaadin.flow.router.BeforeEnterObserver;
import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.router.Route;
import pl.beerclub.beer_club.dto.CreateCouponTemplateRequest;
import pl.beerclub.beer_club.model.Beer;

@Route(value = "admin", layout = MainLayout.class)
@PageTitle("Administracja | Beer Club")
public class AdminView extends VerticalLayout implements BeforeEnterObserver {
    private final ApiClient api;

    public AdminView(ApiClient api) {
        this.api = api;
        addClassName("page-view");
        setMaxWidth("760px");
        setWidthFull();

        add(new H2("Panel administratora"), new H2("Dodaj piwo"));
        TextField beerName = new TextField("Nazwa piwa");
        TextArea beerDescription = new TextArea("Opis");
        TextField beerType = new TextField("Styl piwa");
        TextField beerImage = new TextField("Link do zdjęcia");
        beerImage.setPlaceholder("np. /images/beers/ipa.png albo adres https://...");
        beerImage.setWidthFull();
        NumberField beerPrice = number("Cena (zł)");
        NumberField beerAlcohol = number("Alkohol (%)");
        NumberField beerVolume = number("Pojemność (ml)");
        Button addBeer = new Button("Dodaj piwo", event -> {
            if (beerName.isEmpty() || beerType.isEmpty() || beerPrice.isEmpty()
                    || beerAlcohol.isEmpty() || beerVolume.isEmpty()) {
                Notification.show("Uzupełnij nazwę, styl, cenę, alkohol i pojemność.");
                return;
            }
            try {
                api.createBeer(UiSession.token(), new Beer(beerName.getValue(), beerDescription.getValue(),
                        beerPrice.getValue(), beerType.getValue(), beerAlcohol.getValue(),
                        beerVolume.getValue().intValue(), true, beerImage.getValue()));
                Notification.show("Piwo dodane do katalogu.");
                beerName.clear(); beerDescription.clear(); beerType.clear(); beerPrice.clear();
                beerAlcohol.clear(); beerVolume.clear(); beerImage.clear();
            } catch (Exception e) {
                Notification.show("Nie udało się dodać piwa.");
            }
        });
        add(beerName, beerDescription, beerType, beerImage, beerPrice, beerAlcohol, beerVolume, addBeer,
                new H2("Dodaj kupon"));

        TextField couponName = new TextField("Nazwa kuponu");
        TextArea couponDescription = new TextArea("Opis kuponu");
        NumberField pointsCost = number("Koszt w punktach");
        TextField discountType = new TextField("Rodzaj zniżki (np. PERCENTAGE)");
        NumberField discountValue = number("Wartość zniżki");
        Button addCoupon = new Button("Dodaj kupon", event -> {
            if (couponName.isEmpty() || pointsCost.isEmpty() || discountType.isEmpty()) {
                Notification.show("Uzupełnij nazwę, koszt punktowy i rodzaj zniżki.");
                return;
            }
            try {
                api.createCoupon(UiSession.token(), new CreateCouponTemplateRequest(couponName.getValue(),
                        couponDescription.getValue(), pointsCost.getValue().intValue(), discountType.getValue(),
                        discountValue.isEmpty() ? 0.0 : discountValue.getValue()));
                Notification.show("Kupon dodany do katalogu.");
                couponName.clear(); couponDescription.clear(); pointsCost.clear();
                discountType.clear(); discountValue.clear();
            } catch (Exception e) {
                Notification.show("Nie udało się dodać kuponu.");
            }
        });
        add(couponName, couponDescription, pointsCost, discountType, discountValue, addCoupon);
    }

    private NumberField number(String label) {
        NumberField field = new NumberField(label);
        field.setMin(0);
        return field;
    }

    @Override
    public void beforeEnter(BeforeEnterEvent event) {
        if (!UiSession.isAdmin()) {
            event.forwardTo(UiSession.token() == null ? "login" : "profile");
        }
    }
}
