package rpg.browser;

import java.io.IOException;

import org.teavm.jso.JSBody;

import rpg.save.TextFile;

/** A text in the storage of the browser. The browser may refuse it, for example in a frame of another site. */
final class StoredText implements TextFile {
    private final String name;

    StoredText(String name) {
        this.name = name;
    }

    @Override
    public boolean exists() {
        return get(name) != null;
    }

    @Override
    public String read() throws IOException {
        String text = get(name);
        if (text == null) throw new IOException("Nothing is stored as " + name);
        return text;
    }

    @Override
    public void write(String text) throws IOException {
        if (!set(name, text)) throw new IOException("The browser does not store anything for this page");
    }

    @JSBody(params = "name", script = "try { return localStorage.getItem(name); } catch (e) { return null; }")
    private static native String get(String name);

    @JSBody(params = {"name", "text"}, script = "try { localStorage.setItem(name, text); return true; } catch (e) { return false; }")
    private static native boolean set(String name, String text);
}
