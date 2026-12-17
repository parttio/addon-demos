package org.example.views.bottomsheet;

import com.vaadin.flow.component.datepicker.DatePicker;
import com.vaadin.flow.component.formlayout.FormLayout;
import com.vaadin.flow.component.grid.Grid;
import com.vaadin.flow.component.grid.GridVariant;
import com.vaadin.flow.component.icon.VaadinIcon;
import com.vaadin.flow.component.textfield.EmailField;
import com.vaadin.flow.component.textfield.TextField;
import com.vaadin.flow.router.Route;
import org.vaadin.addons.bottomsheet.ResponsiveDetailLayout;
import org.example.Addon;
import org.example.DefaultLayout;
import org.vaadin.firitin.appframework.MenuItem;

import java.time.LocalDate;
import java.util.List;
import java.util.stream.IntStream;

/**
 * A Grid and the details of the selected row: next to the grid on a wide
 * screen, in a bottom sheet on a phone. On a phone, the Grid also hides
 * some columns.
 */
@Route(layout = DefaultLayout.class)
@MenuItem(title = "Grid with details", icon = VaadinIcon.GRID, parent = BottomSheetMenuGroup.class, order = 2)
@Addon(BottomSheetMenuGroup.ADDON_URL)
public class ContactsView extends ResponsiveDetailLayout {

    private final ContactGrid grid = new ContactGrid();
    private final ContactForm form = new ContactForm();

    public ContactsView() {
        setSizeFull();
        setMain(grid);
        setDetail(form);
        setDetailWidth("360px");
        closeDetail();

        grid.asSingleSelect().addValueChangeListener(e -> {
            Contact contact = e.getValue();
            if (contact == null) {
                closeDetail();
            } else {
                form.setContact(contact);
                setDetailTitle(contact.name());
                setDetailSubtitle(contact.role() + " · " + contact.country());
                openDetail();
            }
        });
        // closed with the X button, or swiped away on a phone
        addDetailDismissListener(e -> grid.deselectAll());
        // fewer columns on a phone
        addModeChangeListener(e -> grid.setCompact(e.getMode() == Mode.BOTTOM_SHEET));
    }

    static class ContactGrid extends Grid<Contact> {
        private final Column<Contact> email;
        private final Column<Contact> country;

        ContactGrid() {
            setSizeFull();
            addThemeVariants(GridVariant.NO_BORDER);
            addColumn(Contact::name).setHeader("Name");
            email = addColumn(Contact::email).setHeader("Email");
            country = addColumn(Contact::country).setHeader("Country");
            setItems(Contact.generate(200));
        }

        void setCompact(boolean compact) {
            email.setVisible(!compact);
            country.setVisible(!compact);
        }
    }

    static class ContactForm extends FormLayout {
        private final TextField name = new TextField("Name");
        private final EmailField email = new EmailField("Email");
        private final TextField country = new TextField("Country");
        private final TextField role = new TextField("Role");
        private final DatePicker birthDate = new DatePicker("Birth date");

        ContactForm() {
            add(name, email, country, role, birthDate);
        }

        void setContact(Contact contact) {
            name.setValue(contact.name());
            email.setValue(contact.email());
            country.setValue(contact.country());
            role.setValue(contact.role());
            birthDate.setValue(contact.birthDate());
        }
    }

    record Contact(String name, String email, String country, String role, LocalDate birthDate) {

        private static final String[] FIRST = {"Aino", "Eero", "Helmi", "Juhani", "Lea", "Mikko", "Noora", "Pekka", "Sanna", "Ville"};
        private static final String[] LAST = {"Korhonen", "Virtanen", "Mäkinen", "Nieminen", "Hämäläinen", "Laine"};
        private static final String[] COUNTRIES = {"Finland", "Germany", "Sweden", "United States"};
        private static final String[] ROLES = {"Developer", "Designer", "Manager"};

        static List<Contact> generate(int count) {
            return IntStream.range(0, count).mapToObj(i -> {
                String first = FIRST[i % FIRST.length];
                String last = LAST[(i / FIRST.length) % LAST.length];
                return new Contact(first + " " + last,
                        (first + "." + last + i + "@example.com").toLowerCase(),
                        COUNTRIES[i % COUNTRIES.length],
                        ROLES[i % ROLES.length],
                        LocalDate.of(1960 + i % 40, 1 + i % 12, 1 + i % 28));
            }).toList();
        }
    }
}
