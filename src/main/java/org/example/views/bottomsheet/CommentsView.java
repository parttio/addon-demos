package org.example.views.bottomsheet;

import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.button.ButtonVariant;
import com.vaadin.flow.component.html.H2;
import com.vaadin.flow.component.html.Image;
import com.vaadin.flow.component.html.Paragraph;
import com.vaadin.flow.component.icon.VaadinIcon;
import com.vaadin.flow.component.messages.MessageInput;
import com.vaadin.flow.component.messages.MessageList;
import com.vaadin.flow.component.messages.MessageListItem;
import com.vaadin.flow.component.orderedlayout.FlexComponent;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.router.Route;
import org.vaadin.addons.bottomsheet.BottomSheetDialog;
import org.example.Addon;
import org.example.DefaultLayout;
import org.vaadin.firitin.appframework.MenuItem;

import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.List;

/**
 * A comment thread in a modal BottomSheetDialog, built with MessageList and
 * MessageInput. The input is in the footer of the sheet, which stays above
 * the on-screen keyboard on mobile.
 */
@Route(layout = DefaultLayout.class)
@MenuItem(title = "Comments", icon = VaadinIcon.COMMENTS, parent = BottomSheetMenuGroup.class, order = 3)
@Addon(BottomSheetMenuGroup.ADDON_URL)
public class CommentsView extends VerticalLayout {

    // comments are kept across sheet openings
    private final List<MessageListItem> comments = new ArrayList<>(List.of(
            new MessageListItem("Looks great!", Instant.now().minus(3, ChronoUnit.HOURS), "Alice"),
            new MessageListItem("Where was this taken?", Instant.now().minus(2, ChronoUnit.HOURS), "Bob"),
            new MessageListItem("Turku archipelago, last summer.", Instant.now().minus(1, ChronoUnit.HOURS), "Carol")
    ));

    // a child of the view, not auto-attached to the UI, so that the non-modal
    // sheet stays in the content area of the AppLayout
    private final CommentsSheet commentsSheet = new CommentsSheet();

    public CommentsView() {
        add(new Image("view.jpeg", "A view") {{
            setMaxWidth("100%");
            // small enough to show the buttons below without scrolling
            setMaxHeight("40vh");
            getStyle().setBorderRadius("10px");
        }});
        add(new Paragraph("Swipe the sheet down, click the backdrop or press Escape to close it."));
        add(new HorizontalLayout(
                new Button("Comments", VaadinIcon.COMMENTS.create(), e -> commentsSheet.open()) {{
                    addThemeVariants(ButtonVariant.PRIMARY);
                }},
                new Button("Comments (non-modal)", e -> commentsSheet.openNonModal())
        ));
        add(commentsSheet);
    }

    class CommentsSheet extends BottomSheetDialog {
        private final MessageList messageList = new MessageList(comments);

        CommentsSheet() {
            getSheet().setNestedScroll(true);
            // 50% of the large viewport height, so the sheet stays tall enough with the keyboard open
            setSnapPoints("50lvh");
            setInitialSnapPoint("50lvh");
            setHeader(new CommentsHeader());
            setFooter(new CommentInput());
            add(messageList);
        }

        class CommentsHeader extends HorizontalLayout {
            CommentsHeader() {
                add(new Button(VaadinIcon.ANGLE_DOWN.create(), e -> close()) {{
                    addThemeVariants(ButtonVariant.TERTIARY);
                    setAriaLabel("Close");
                }}, new H2("Comments"));
                setAlignItems(FlexComponent.Alignment.CENTER);
            }
        }

        class CommentInput extends MessageInput {
            CommentInput() {
                setWidthFull();
                addSubmitListener(e -> {
                    comments.add(new MessageListItem(e.getValue(), Instant.now(), "You"));
                    messageList.setItems(comments);
                });
            }
        }
    }
}
