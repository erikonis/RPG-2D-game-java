package rpg.browser;

import org.teavm.extension.spi.substitution.SimpleSubstitutionPolicy;
import org.teavm.extension.spi.substitution.SubstitutionSink;

/**
 * Tells the compiler which classes take the place of others in the browser. The game draws with java.awt, which a
 * browser does not have. The package rpg.browser.awt contains the small part of it that the game uses.
 * Main and Resources replace the classes of the same name.
 */
public final class JavaClasses extends SimpleSubstitutionPolicy {
    @Override
    public void contribute(SubstitutionSink sink) {
        sink.substitutePackage("java.awt", "rpg.browser.awt");
        sink.substitutePackage("rpg", "rpg.browser");
    }
}
