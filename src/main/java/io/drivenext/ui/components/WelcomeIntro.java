package io.drivenext.ui.components;

import com.vaadin.flow.component.HasComponents;
import io.drivenext.ui.Node;
import static io.drivenext.ui.Node.*;

/** Original cinematic intro, rendered by Java Flow; CSS owns the three-second timeline. */
public final class WelcomeIntro extends Node {
    public static final String TITLE = "Welcome to MOSIP Experience Center";

    public WelcomeIntro() {
        super("div", "race-intro");
        Node skip = button("intro-skip", "Skip intro", this::dismiss);
        Node words = n("div", "").attr("aria-hidden", "true");
        String[] titleWords = TITLE.split(" ");
        for (int i = 0; i < titleWords.length; i++) {
            Node word = txt("span", "intro-word", titleWords[i] + " ");
            word.getStyle().set("animation-delay", (250 + i * 120) + "ms");
            words.add(word);
        }
        Node title = n("div", "intro-title",
            txt("span", "intro-kicker", "A NEW WORLD OF MOBILITY"), words)
            .attr("role", "status").attr("aria-label", TITLE);
        add(skip, decorative("intro-fire"), title,
            txt("span", "intro-bottom", "MOSIP EXPERIENCE CENTER / DRIVENEXT"));

        // Ignore child animation events. Only the final overlay fade removes the component.
        getElement().addEventListener("animationend", event -> {
            if ("intro-out".equals(event.getEventData().getString("event.animationName"))) {
                dismiss();
            }
        }).addEventData("event.animationName");
    }

    private void dismiss() {
        getParent().ifPresent(parent -> {
            if (parent instanceof HasComponents container) container.remove(this);
        });
    }
}
