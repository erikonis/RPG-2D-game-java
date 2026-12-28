package rpg.browser;

import org.teavm.jso.dom.html.HTMLDocument;
import org.teavm.jso.dom.html.HTMLElement;

/** Starts the game in a web page, as soon as all files are there. */
public final class Main {
    private Main() {
    }

    public static void main(String[] arguments) {
        HTMLElement label = HTMLDocument.current().querySelector("#cover span");
        Resources.load(Page::new, reason -> label.setInnerText("The game could not be loaded. " + reason));
    }
}
