package rpg.browser;

import java.util.HashMap;
import java.util.Map;

import org.teavm.jso.JSBody;
import org.teavm.jso.typedarrays.ArrayBuffer;
import org.teavm.jso.webaudio.AudioBuffer;
import org.teavm.jso.webaudio.AudioBufferSourceNode;
import org.teavm.jso.webaudio.AudioContext;
import org.teavm.jso.webaudio.DecodeSuccessCallback;
import org.teavm.jso.webaudio.GainNode;

import rpg.audio.Audio;

/** Plays sounds in the browser. It stays silent until {@link #wake}, which must follow a key or a click. */
final class WebAudio implements Audio {
    private final Map<String, AudioBuffer> sounds = new HashMap<>();
    private final Map<String, AudioBufferSourceNode> playing = new HashMap<>();
    private AudioContext context;
    private GainNode soundGain;
    private GainNode musicGain;
    private AudioBufferSourceNode tune;
    private String wanted;
    private int soundVolume;
    private int musicVolume;

    void wake() {
        if (context != null) {
            if (AudioContext.STATE_SUSPENDED.equals(context.getState())) context.resume();
            return;
        }
        context = new AudioContext();
        soundGain = context.createGain();
        soundGain.connect(context.getDestination());
        musicGain = context.createGain();
        musicGain.connect(context.getDestination());
        setVolume(soundVolume, musicVolume);
        for (String path : Resources.names("/sounds/")) {
            String name = path.substring("/sounds/".length(), path.lastIndexOf('.'));
            context.decodeAudioData((ArrayBuffer) Resources.file(path), sound -> sounds.put(name, sound));
        }
        if (wanted != null) load(wanted);
    }

    void sleep() {
        if (context != null) context.suspend();
    }

    @Override
    public void play(String name) {
        AudioBuffer sound = sounds.get(name);
        if (sound == null) return;
        AudioBufferSourceNode before = playing.get(name);
        if (before != null) before.stop();
        playing.put(name, start(sound, soundGain, false));
    }

    @Override
    public void music(String name) {
        if (name.equals(wanted)) return;
        wanted = name;
        if (tune != null) tune.stop();
        tune = null;
        if (context != null) load(name);
    }

    private void load(String name) {
        fetch(context, "music/" + name + ".ogg", music -> {
            // Meanwhile the player may have gone on to another place.
            if (tune == null && name.equals(wanted)) tune = start(music, musicGain, true);
        });
    }

    private AudioBufferSourceNode start(AudioBuffer sound, GainNode gain, boolean loop) {
        AudioBufferSourceNode source = context.createBufferSource();
        source.setBuffer(sound);
        source.setLoop(loop);
        source.connect(gain);
        source.start();
        return source;
    }

    @Override
    public void setVolume(int forSounds, int forMusic) {
        soundVolume = forSounds;
        musicVolume = forMusic;
        if (context == null) return;
        soundGain.getGain().setValue(soundVolume / 10f);
        musicGain.getGain().setValue(musicVolume / 10f);
    }

    @JSBody(params = {"context", "path", "done"}, script = """
            fetch(path).then(function(answer) { return answer.arrayBuffer(); })
                .then(function(data) { return context.decodeAudioData(data); })
                .then(done, function(reason) { console.warn('Playing without music: ' + reason); });""")
    private static native void fetch(AudioContext context, String path, DecodeSuccessCallback done);
}
