package org.example.views.bottomsheet;

import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.button.ButtonVariant;
import com.vaadin.flow.component.html.Div;
import com.vaadin.flow.component.html.H3;
import com.vaadin.flow.component.html.Span;
import com.vaadin.flow.component.icon.VaadinIcon;
import com.vaadin.flow.component.notification.Notification;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.dom.Style;
import com.vaadin.flow.router.Route;
import org.vaadin.addons.bottomsheet.ResponsiveDetailLayout;
import in.virit.color.Color;
import org.example.Addon;
import org.example.DefaultLayout;
import org.locationtech.jts.geom.Coordinate;
import org.locationtech.jts.geom.GeometryFactory;
import org.locationtech.jts.geom.LineString;
import org.vaadin.addons.maplibre.LinePaint;
import org.vaadin.addons.maplibre.MapLibre;
import org.vaadin.addons.maplibre.Marker;
import org.vaadin.firitin.appframework.MenuItem;

/**
 * A map with the details of a planned hike. On a wide screen the details are
 * on the left, on a phone (or a narrow window) in a resizable bottom sheet.
 * Try resizing the browser window!
 */
@Route(layout = DefaultLayout.class)
@MenuItem(title = "Hike map", icon = VaadinIcon.MAP_MARKER, parent = BottomSheetMenuGroup.class, order = 1)
@Addon(BottomSheetMenuGroup.ADDON_URL)
public class HikeMapView extends ResponsiveDetailLayout {

    private static final LineString ROUTE = new GeometryFactory().createLineString(new Coordinate[]{
            new Coordinate(22.2666, 60.4518), // Turku
            new Coordinate(22.2950, 60.4440),
            new Coordinate(22.3400, 60.4330),
            new Coordinate(22.3900, 60.4200),
            new Coordinate(22.4400, 60.4080),
            new Coordinate(22.4800, 60.4010), // Viukkala
    });

    private final ShowDetailsButton showDetailsButton = new ShowDetailsButton();

    public HikeMapView() {
        setSizeFull();
        setMain(new MapArea());
        setDetail(new HikeDetails());
        setDetailTitle("Hike 1");
        setDetailSubtitle("16.0 km · ↑ 173 m · 1 day");
        setDetailPosition(DetailPosition.START);
        setSnapPoints("75%", "40%", "15%");
        setInitialSnapPoint("40%");
        // the details were closed with the X button or swiped away
        addDetailDismissListener(e -> showDetailsButton.setVisible(true));
    }

    class MapArea extends Div {
        MapArea() {
            setSizeFull();
            getStyle().setPosition(Style.Position.RELATIVE);
            add(new HikeMap(), showDetailsButton);
        }
    }

    class HikeMap extends MapLibre {
        HikeMap() {
            setSizeFull();
            setCenter(22.37, 60.43);
            setZoomLevel(10.5);
            addLineLayer(ROUTE, new LinePaint(Color.parseCssColor("#c4562f"), 4.0) {{
                setLineDasharray(1, 2);
            }});
            Marker start = addMarker(ROUTE.getStartPoint());
            start.setColor(Color.parseCssColor("#3d6b46"));
            start.addClickListener(HikeMapView.this::openHikeDetails);
            addMarker(ROUTE.getEndPoint()).setColor(Color.parseCssColor("#8f2b1e"));
        }
    }

    class ShowDetailsButton extends Button {
        ShowDetailsButton() {
            super("Show hike details", VaadinIcon.INFO_CIRCLE.create(), e -> openHikeDetails());
            addThemeVariants(ButtonVariant.PRIMARY);
            getStyle().setPosition(Style.Position.ABSOLUTE).setTop("1rem").setRight("1rem");
            // shown only when the details are closed
            setVisible(false);
        }
    }

    private void openHikeDetails() {
        showDetailsButton.setVisible(false);
        openDetail();
    }

    static class HikeDetails extends VerticalLayout {
        HikeDetails() {
            add(new StatTiles(), new ElevationProfile(), new H3("Day 1 → Viukkala"),
                    new Span("16.0 km   ↑ 173 m   ↓ 167 m   4 h 18 min"),
                    new Button("Reverse the route", VaadinIcon.EXCHANGE.create()) {{
                        addThemeVariants(ButtonVariant.TERTIARY);
                        addClickListener(e -> Notification.show("Not really, this is just a demo 🥾"));
                    }});
        }
    }

    static class StatTiles extends Div {
        StatTiles() {
            add(new StatTile("16.0 km", "Distance"), new StatTile("↑ 173 m", "Ascent"),
                    new StatTile("↓ 167 m", "Descent"), new StatTile("1", "Day"),
                    new StatTile("4 h 18 min", "Planned"), new StatTile("2", "Straight"));
            setWidthFull();
            getStyle().setDisplay(Style.Display.GRID)
                    .set("grid-template-columns", "repeat(auto-fill, minmax(100px, 1fr))")
                    .setGap("0.5rem");
        }
    }

    static class StatTile extends Div {
        StatTile(String value, String label) {
            add(new Div(value) {{
                getStyle().setFontSize("1.25rem").setFontWeight(Style.FontWeight.BOLD);
            }}, new Div(label) {{
                getStyle().setColor("var(--vaadin-text-color-secondary)");
            }});
            getStyle().setBackground("var(--app-tile-color)").setBorderRadius("10px").setPadding("0.75rem");
        }
    }

    static class ElevationProfile extends Div {
        ElevationProfile() {
            setWidthFull();
            setHeight("100px");
            getStyle().setBackground(svgUrl("""
                    <svg xmlns="http://www.w3.org/2000/svg" viewBox="0 0 300 80" preserveAspectRatio="none">
                      <path d="M0 60 L15 40 L40 45 L60 30 L75 42 L100 35 L120 22 L140 38 L170 30 L190 15 L210 40 L230 58 L260 60 L280 48 L300 50 V80 H0Z" fill="#e7e4da"/>
                      <path d="M0 60 L15 40 L40 45 L60 30 L75 42 L100 35 L120 22 L140 38 L170 30 L190 15 L210 40 L230 58 L260 60 L280 48 L300 50" stroke="#3d6b46" stroke-width="2" fill="none" vector-effect="non-scaling-stroke"/>
                    </svg>""") + " center / 100% 100% no-repeat");
        }

        /**
         * @return a CSS url() of the SVG markup, for a background image
         */
        static String svgUrl(String svg) {
            String encoded = svg.replaceAll("\\s*\n\\s*", " ").replace("\"", "'").replace("#", "%23");
            return "url(\"data:image/svg+xml;utf8," + encoded + "\")";
        }
    }
}
