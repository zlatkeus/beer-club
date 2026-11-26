package pl.beerclub.beer_club.ui;

import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.html.Anchor;
import com.vaadin.flow.component.html.H2;
import com.vaadin.flow.component.html.H3;
import com.vaadin.flow.component.html.Paragraph;
import com.vaadin.flow.component.notification.Notification;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.component.upload.Upload;
import com.vaadin.flow.component.upload.receivers.MemoryBuffer;
import com.vaadin.flow.component.textfield.NumberField;
import com.vaadin.flow.component.textfield.TextArea;
import com.vaadin.flow.component.textfield.TextField;
import com.vaadin.flow.router.BeforeEnterEvent;
import com.vaadin.flow.router.BeforeEnterObserver;
import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.router.Route;
import com.vaadin.flow.server.StreamResource;
import pl.beerclub.beer_club.dto.CreateCouponTemplateRequest;
import pl.beerclub.beer_club.model.Beer;

import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.function.Consumer;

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

        add(new H2("Import i eksport danych (JSON)"));
        add(new H3("Piwo"));
        Anchor exportBeers = jsonDownload("beers.json", "Eksportuj piwa", () -> api.exportBeers(UiSession.token()));
        Upload importBeers = jsonUpload("Importuj piwa", "Piwo zaimportowane z pliku JSON.",
                json -> api.importBeers(UiSession.token(), json));
        add(exportBeers, importBeers);

        add(new H3("Użytkownicy"));
        Anchor exportUsers = jsonDownload("users.json", "Eksportuj użytkowników", () -> api.exportUsers(UiSession.token()));
        Upload importUsers = jsonUpload("Importuj użytkowników", "Użytkownicy zaimportowani z pliku JSON.",
                json -> api.importUsers(UiSession.token(), json));
        add(exportUsers, importUsers, new Paragraph(
                "Eksport nie zawiera haseł. Przy imporcie nowego użytkownika dodaj pole password (min. 8 znaków). "
                        + "Dla istniejącego użytkownika hasło można pominąć."));

        add(new H3("Zamówienia"));
        Anchor exportOrders = jsonDownload("orders.json", "Eksportuj zamówienia", () -> api.exportOrders(UiSession.token()));
        Upload importOrders = jsonUpload("Importuj zamówienia", "Zamówienia zaimportowane z pliku JSON.",
                json -> api.importOrders(UiSession.token(), json));
        add(exportOrders, importOrders);

        add(new H3("Kupony"));
        Anchor exportCoupons = jsonDownload("coupons.json", "Eksportuj kupony", () -> api.exportCoupons(UiSession.token()));
        Upload importCoupons = jsonUpload("Importuj kupony", "Kupony zaimportowane z pliku JSON.",
                json -> api.importCoupons(UiSession.token(), json));
        add(exportCoupons, importCoupons);

        add(new H3("Historia punktów lojalnościowych"));
        Anchor exportPoints = jsonDownload("points.json", "Eksportuj historię punktów", () -> api.exportPoints(UiSession.token()));
        Upload importPoints = jsonUpload("Importuj historię punktów", "Historia punktów zaimportowana z pliku JSON.",
                json -> api.importPoints(UiSession.token(), json));
        add(exportPoints, importPoints);
    }

    private NumberField number(String label) {
        NumberField field = new NumberField(label);
        field.setMin(0);
        return field;
    }

    private Anchor jsonDownload(String filename, String label, java.util.function.Supplier<String> jsonSupplier) {
        StreamResource resource = new StreamResource(filename, () -> new ByteArrayInputStream(
                jsonSupplier.get().getBytes(StandardCharsets.UTF_8)));
        Anchor download = new Anchor(resource, label);
        download.getElement().setAttribute("download", "");
        return download;
    }

    private Upload jsonUpload(String label, String successMessage, Consumer<String> importer) {
        MemoryBuffer buffer = new MemoryBuffer();
        Upload upload = new Upload(buffer);
        upload.setAcceptedFileTypes("application/json", ".json");
        upload.setMaxFiles(1);
        upload.setMaxFileSize(2_000_000);
        upload.setDropLabel(new com.vaadin.flow.component.html.Span(label));
        upload.addSucceededListener(event -> {
            try (var input = buffer.getInputStream()) {
                importer.accept(new String(input.readAllBytes(), StandardCharsets.UTF_8));
                Notification.show(successMessage);
            } catch (IOException | RuntimeException exception) {
                Notification.show("Nie udało się zaimportować pliku JSON. Sprawdź jego zawartość.");
            }
        });
        return upload;
    }

    @Override
    public void beforeEnter(BeforeEnterEvent event) {
        if (!UiSession.isAdmin()) {
            event.forwardTo(UiSession.token() == null ? "login" : "profile");
        }
    }
}
