package rpg.save;

import java.io.IOException;

/** A place for one text that outlasts the program: a file on a computer, the storage of the page in a browser. */
public interface TextFile {
    boolean exists();

    String read() throws IOException;

    /** Replaces the whole text. */
    void write(String text) throws IOException;
}
