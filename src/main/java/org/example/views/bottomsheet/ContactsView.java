package org.example.views.bottomsheet;

import com.vaadin.flow.component.Component;
import com.vaadin.flow.component.button.ButtonVariant;
import com.vaadin.flow.component.formlayout.FormLayout;
import com.vaadin.flow.component.grid.Grid;
import com.vaadin.flow.component.grid.GridVariant;
import com.vaadin.flow.component.icon.VaadinIcon;
import com.vaadin.flow.router.Route;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Past;
import org.vaadin.addons.bottomsheet.ResponsiveDetailLayout;
import org.example.Addon;
import org.example.DefaultLayout;
import org.vaadin.firitin.appframework.MenuItem;
import org.vaadin.firitin.components.datepicker.VDatePicker;
import org.vaadin.firitin.components.textfield.VEmailField;
import org.vaadin.firitin.components.textfield.VTextField;
import org.vaadin.firitin.form.BeanValidationForm;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.IntStream;

/**
 * A Grid and the details of the selected row: next to the grid on a wide
 * screen, in a bottom sheet on a phone. On a phone, the Grid also hides
 * some columns. The detail header has the Cancel and Save buttons of Viritin's
 * BeanValidationForm instead of the default close button: Save is enabled only
 * when there are valid changes, and it writes them to the list and refreshes
 * the Grid.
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
        // no X button or swipe to dismiss: leave the form with Cancel or Save
        setDetailDismissible(false);
        form.setSavedHandler(edited -> {
            grid.replace(grid.asSingleSelect().getValue(), edited);
            grid.deselectAll();
        });
        form.setResetHandler(contact -> grid.deselectAll());
        setDetailHeaderComponents(form.getResetButton(), form.getSaveButton());
        closeDetail();

        grid.asSingleSelect().addValueChangeListener(e -> {
            Contact contact = e.getValue();
            if (contact == null) {
                closeDetail();
            } else {
                form.setEntity(contact);
                setDetailTitle(contact.name());
                setDetailSubtitle(contact.role() + " · " + contact.country());
                openDetail();
            }
        });
        // fewer columns on a phone
        addModeChangeListener(e -> grid.setCompact(e.getMode() == Mode.BOTTOM_SHEET));
    }

    static class ContactGrid extends Grid<Contact> {
        // in-memory "database" of this demo
        private final List<Contact> contacts = new ArrayList<>(Contact.generate(200));
        private final Column<Contact> email;
        private final Column<Contact> country;

        ContactGrid() {
            setSizeFull();
            addThemeVariants(GridVariant.NO_BORDER);
            addColumn(Contact::name).setHeader("Name");
            email = addColumn(Contact::email).setHeader("Email");
            country = addColumn(Contact::country).setHeader("Country");
            setItems(contacts);
        }

        void replace(Contact original, Contact edited) {
            contacts.set(contacts.indexOf(original), edited);
            getDataProvider().refreshAll();
        }

        void setCompact(boolean compact) {
            email.setVisible(!compact);
            country.setVisible(!compact);
        }
    }

    static class ContactForm extends BeanValidationForm<Contact> {
        // bound to the record components by name; Viritin fields send their
        // values eagerly, so the Save button follows the state of the form
        private final VTextField name = new VTextField("Name");
        private final VEmailField email = new VEmailField("Email");
        private final VTextField country = new VTextField("Country");
        private final VTextField role = new VTextField("Role");
        private final VDatePicker birthDate = new VDatePicker("Birth date");

        ContactForm() {
            super(Contact.class);
            asSection();
            getResetButton().addThemeVariants(ButtonVariant.TERTIARY);
        }

        @Override
        protected Component createContent() {
            // no toolbar: its buttons are in the header of the detail
            return new FormLayout(name, email, country, role, birthDate);
        }
    }

    // public: the form reads and creates the record by reflection
    public record Contact(@NotBlank String name, @NotBlank @Email String email, String country, String role,
                          @Past LocalDate birthDate) {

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
