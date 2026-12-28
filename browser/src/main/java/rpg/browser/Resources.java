package rpg.browser;

import java.util.List;

import org.teavm.jso.JSBody;
import org.teavm.jso.JSFunctor;
import org.teavm.jso.JSObject;
import org.teavm.jso.canvas.CanvasImageSource;

import rpg.browser.awt.image.BufferedImage;

/** Takes the place of rpg.Resources. The game expects its files at once, so all of them are loaded before it starts. */
public final class Resources {
    private static JSObject files;

    private Resources() {
    }

    @JSFunctor
    interface Result extends JSObject {
        void accept(JSObject files);
    }

    @JSFunctor
    interface Failure extends JSObject {
        void accept(String reason);
    }

    static void load(Runnable done, Failure failed) {
        load(loaded -> {
            files = loaded;
            done.run();
        }, failed);
    }

    /** The list in files.txt is written by the build. The colours of a picture are taken as they are in the file. */
    @JSBody(params = {"done", "failed"}, script = """
            function get(name) {
                return fetch(name).then(function(answer) {
                    if (!answer.ok) throw new Error(name + ': ' + answer.status);
                    return answer;
                });
            }
            var files = {};
            get('files.txt').then(function(answer) { return answer.text(); }).then(function(list) {
                return Promise.all(list.trim().split(/\\s+/).map(function(name) {
                    return get(name).then(function(answer) {
                        if (/txt$/.test(name)) return answer.text();
                        if (/ogg$/.test(name)) return answer.arrayBuffer();
                        return answer.blob().then(function(data) {
                            return createImageBitmap(data, {colorSpaceConversion: 'none'});
                        });
                    }).then(function(file) { files['/' + name] = file; });
                }));
            }).then(function() { return files; }).then(done, function(reason) { failed(String(reason)); });
            """)
    private static native void load(Result done, Failure failed);

    @JSBody(params = {"files", "path"}, script = "return files[path] || null;")
    private static native JSObject file(JSObject files, String path);

    @JSBody(params = {"files", "folder"}, script = """
            return Object.keys(files).filter(function(path) { return path.indexOf(folder) === 0; }).join(' ');""")
    private static native String names(JSObject files, String folder);

    @JSBody(params = "text", script = "return text;")
    private static native String string(JSObject text);

    static JSObject file(String path) {
        JSObject file = file(files, path);
        if (file == null) throw new IllegalArgumentException("Missing file: " + path);
        return file;
    }

    static String[] names(String folder) {
        return names(files, folder).split(" ");
    }

    public static List<String> lines(String path) {
        return string(file(path)).lines().toList();
    }

    public static boolean has(String path) {
        return file(files, path) != null;
    }

    public static BufferedImage image(String path) {
        return new BufferedImage((CanvasImageSource) file(path));
    }
}
