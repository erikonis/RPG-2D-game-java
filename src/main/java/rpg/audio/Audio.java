package rpg.audio;

/** What the game needs to be heard. Tests use {@link #SILENT}. */
public interface Audio {
    void play(String sound);

    /** Repeats a piece of music until another one is chosen. */
    void music(String name);

    /** Volumes from 0 to 10. */
    void setVolume(int sounds, int music);

    Audio SILENT = new Audio() {
        @Override
        public void play(String sound) {
        }

        @Override
        public void music(String name) {
        }

        @Override
        public void setVolume(int sounds, int music) {
        }
    };
}
