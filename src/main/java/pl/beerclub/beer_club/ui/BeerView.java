package pl.beerclub.beer_club.ui;

import com.vaadin.flow.component.grid.Grid;
import com.vaadin.flow.component.html.H2;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.router.Route;
import pl.beerclub.beer_club.model.Beer;

@Route("beers")
public class BeerView extends VerticalLayout {
    public BeerView(ApiClient api) {
        addClassName("beer-view");
        H2 title = new H2("Katalog piw");
        title.addClassName("page-title");
        add(title);
        Grid<Beer> grid = new Grid<>(Beer.class, false);
        grid.addColumn(Beer::getName).setHeader("Nazwa");
        grid.addColumn(Beer::getType).setHeader("Rodzaj");
        grid.addColumn(Beer::getPrice).setHeader("Cena (zł)");
        grid.addColumn(Beer::getAlcohol).setHeader("Alkohol (%)");
        grid.setItems(api.beers());
        add(grid);
    }
}
