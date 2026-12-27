package rpg.audio;

import java.io.BufferedInputStream;
import java.io.IOException;
import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

import javax.sound.sampled.AudioFormat;
import javax.sound.sampled.AudioInputStream;
import javax.sound.sampled.AudioSystem;
import javax.sound.sampled.Clip;
import javax.sound.sampled.FloatControl;
import javax.sound.sampled.LineUnavailableException;
import javax.sound.sampled.UnsupportedAudioFileException;

import rpg.Resources;

/**
 * Plays sounds with the means of Java. Everything happens on a thread of its own, so the game never waits for a file.
 * On a computer without sound the game stays silent.
 */
public final class Speakers implements Audio {
    private final ExecutorService thread = Executors.newSingleThreadExecutor(task -> {
        Thread worker = new Thread(task, "audio");
        worker.setDaemon(true);
        return worker;
    });
    private final Map<String, Clip> sounds = new HashMap<>();
    private Clip music;
    private String playing;
    private int soundVolume = 7;
    private int musicVolume = 5;
    private boolean broken;

    @Override
    public void play(String sound) {
        run(() -> {
            if (soundVolume == 0) return;
            Clip clip = sounds.get(sound);
            if (clip == null) {
                clip = open("/sounds/" + sound + ".wav");
                sounds.put(sound, clip);
            }
            clip.stop();
            clip.setFramePosition(0);
            volume(clip, soundVolume);
            clip.start();
        });
    }

    @Override
    public void music(String name) {
        run(() -> {
            if (name.equals(playing)) return;
            playing = name;
            if (music != null) music.close();
            music = open("/music/" + name + ".wav");
            volume(music, musicVolume);
            if (musicVolume > 0) music.loop(Clip.LOOP_CONTINUOUSLY);
        });
    }

    @Override
    public void setVolume(int forSounds, int forMusic) {
        run(() -> {
            soundVolume = forSounds;
            musicVolume = forMusic;
            if (music == null) return;
            volume(music, musicVolume);
            if (musicVolume == 0) music.stop();
            else if (!music.isRunning()) music.loop(Clip.LOOP_CONTINUOUSLY);
        });
    }

    private interface Task {
        void run() throws IOException, LineUnavailableException, UnsupportedAudioFileException;
    }

    private void run(Task task) {
        thread.execute(() -> {
            if (broken) return;
            try {
                task.run();
            } catch (IOException | LineUnavailableException | UnsupportedAudioFileException | IllegalArgumentException e) {
                broken = true;
                System.err.println("Playing without sound: " + e.getMessage());
            }
        });
    }

    private static Clip open(String path) throws IOException, LineUnavailableException, UnsupportedAudioFileException {
        try (AudioInputStream file = AudioSystem.getAudioInputStream(new BufferedInputStream(Resources.open(path)))) {
            AudioFormat source = file.getFormat();
            AudioFormat plain = new AudioFormat(source.getSampleRate(), 16, source.getChannels(), true, false);
            Clip clip = AudioSystem.getClip();
            clip.open(AudioSystem.getAudioInputStream(plain, file));
            return clip;
        }
    }

    private static void volume(Clip clip, int level) {
        if (!clip.isControlSupported(FloatControl.Type.MASTER_GAIN)) return;
        FloatControl gain = (FloatControl) clip.getControl(FloatControl.Type.MASTER_GAIN);
        float decibels = level == 0 ? gain.getMinimum() : (float) (20 * Math.log10(level / 10.0));
        gain.setValue(Math.max(gain.getMinimum(), Math.min(gain.getMaximum(), decibels)));
    }
}
