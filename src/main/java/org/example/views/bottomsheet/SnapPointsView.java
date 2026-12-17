package org.example.views.bottomsheet;

import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.html.H2;
import com.vaadin.flow.component.html.H3;
import com.vaadin.flow.component.html.ListItem;
import com.vaadin.flow.component.html.Paragraph;
import com.vaadin.flow.component.html.Pre;
import com.vaadin.flow.component.html.UnorderedList;
import com.vaadin.flow.component.icon.VaadinIcon;
import com.vaadin.flow.component.orderedlayout.FlexComponent;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.component.select.Select;
import com.vaadin.flow.dom.Style;
import com.vaadin.flow.router.Route;
import org.vaadin.addons.bottomsheet.BottomSheet;
import org.vaadin.addons.bottomsheet.BottomSheet.ScrollBehavior;
import org.example.Addon;
import org.example.DefaultLayout;
import org.vaadin.firitin.appframework.MenuItem;

/**
 * An always visible (non-dismissible) BottomSheet with multiple snap points.
 * The sheet is moved from the server with snapToPoint() and the server logs
 * the snap position changes, whether made by dragging or by the buttons.
 */
@Route(layout = DefaultLayout.class)
@MenuItem(title = "Snap points & events", icon = VaadinIcon.ARROWS_LONG_V, parent = BottomSheetMenuGroup.class, order = 4)
@Addon(BottomSheetMenuGroup.ADDON_URL)
public class SnapPointsView extends VerticalLayout {

    // snap indexes: 0 is collapsed, then the snap points from the bottom up, last fully expanded
    private static final String[] POSITIONS = {"collapsed", "25%", "50%", "75%", "fully expanded"};

    private final Sheet sheet = new Sheet();
    private final Select<ScrollBehavior> behavior = new Select<>("Animation", e -> {}, ScrollBehavior.values()) {{
        setValue(ScrollBehavior.SMOOTH);
    }};
    private final EventLog log = new EventLog();

    public SnapPointsView() {
        add(new Paragraph("""
                The panel at the bottom of the window is a BottomSheet that is always there: it \
                can't be dismissed, only dragged by its handle between its snap points at 25%, 50% \
                and 75% of the window height, or expanded fully. The buttons below move it from \
                the server side with snapToPoint(), and every position change, whether made by \
                dragging or by the buttons, is reported to the server."""));
        add(new SnapControls());
        add(new H3("Snap events received by the server"), log);
        add(sheet);
    }

    class SnapControls extends HorizontalLayout {
        SnapControls() {
            for (int i = 0; i < POSITIONS.length; i++) {
                int index = i;
                add(new Button("Snap to " + POSITIONS[i], e -> sheet.snapToPoint(index, behavior.getValue())));
            }
            add(behavior);
            setAlignItems(FlexComponent.Alignment.END);
            getStyle().setFlexWrap(Style.FlexWrap.WRAP);
        }
    }

    class Sheet extends BottomSheet {
        Sheet() {
            setSnapPoints("75%", "50%", "25%"); // top to bottom
            setInitialSnapPoint("25%");
            setHeader(new H2("Drag me") {{
                getStyle().setMargin("0").setTextAlign(Style.TextAlign.CENTER);
            }});
            add(new Paragraph("When fully expanded, the content of the sheet scrolls."));
            add(new UnorderedList() {{
                for (int i = 1; i <= 20; i++) {
                    add(new ListItem("Item " + i));
                }
            }});
            addSnapPositionChangeListener(e -> log.log("Snapped to %s (snap index %d, %s)"
                    .formatted(POSITIONS[e.getSnapIndex()], e.getSnapIndex(), e.getSheetState())));
        }
    }

    static class EventLog extends Pre {
        EventLog() {
            setText("Drag the sheet or use the buttons above.\n");
            setHeight("8rem");
            setWidthFull();
            getStyle().setOverflow(Style.Overflow.AUTO)
                    .setMargin("0")
                    .setBoxSizing(Style.BoxSizing.BORDER_BOX)
                    .setBorder("1px solid var(--vaadin-border-color)")
                    .setBorderRadius("6px")
                    .setPadding("0.5rem")
                    .setFontSize("0.8rem");
        }

        void log(String message) {
            setText(getText() + message + "\n");
            getElement().executeJs("this.scrollTop = this.scrollHeight");
        }
    }
}
