package audio;

import javax.sound.sampled.*;

/**
 * Manages game sounds using synthesized beeps.
 * No external audio files needed.
 */
public class SoundManager {
    private boolean enabled = true;
    private Thread backgroundThread;
    private volatile boolean playingBackground = false;

    public void setEnabled(boolean enabled) {
        this.enabled = enabled;
        if (!enabled) {
            stopBackground();
        }
    }

    public boolean isEnabled() {
        return enabled;
    }

    /**
     * Play a sound effect based on type.
     */
    public void playSound(SoundType type) {
        if (!enabled) return;

        new Thread(() -> {
            try {
                switch (type) {
                    case MOVE:
                        playBeep(523, 80); // C5
                        break;
                    case BACKWARD:
                        playBeep(330, 120); // E4
                        break;
                    case LADDER:
                        playBeep(659, 100); // E5
                        Thread.sleep(50);
                        playBeep(784, 150); // G5
                        break;
                    case SNAKE:
                        playBeep(392, 100); // G4
                        Thread.sleep(50);
                        playBeep(330, 150); // E4
                        break;
                    case STAR:
                        playBeep(880, 100); // A5
                        Thread.sleep(30);
                        playBeep(880, 100);
                        break;
                    case SCORE:
                        playBeep(698, 80);  // F5
                        Thread.sleep(30);
                        playBeep(880, 120); // A5
                        break;
                    case DICE_ROLL:
                        for (int i = 0; i < 3; i++) {
                            playBeep(440 + i * 50, 50);
                            Thread.sleep(30);
                        }
                        break;
                    case WIN:
                        playBeep(523, 100); // C5
                        Thread.sleep(50);
                        playBeep(659, 100); // E5
                        Thread.sleep(50);
                        playBeep(784, 100); // G5
                        Thread.sleep(50);
                        playBeep(1047, 200); // C6
                        break;
                }
            } catch (Exception e) {
                // Silent fail
            }
        }).start();
    }

    /**
     * Start background ambient sound - very subtle.
     */
    public void startBackground() {
        if (!enabled || playingBackground) return;
        
        playingBackground = true;
        backgroundThread = new Thread(() -> {
            while (playingBackground && enabled) {
                try {
                    // Very soft ambient - almost silent, just occasional gentle tone
                    playSoftAmbient();
                    Thread.sleep(8000); // Long gap between sounds
                } catch (Exception e) {
                    break;
                }
            }
        });
        backgroundThread.setDaemon(true);
        backgroundThread.start();
    }

    /**
     * Play a very soft ambient sound.
     */
    private void playSoftAmbient() {
        try {
            float sampleRate = 8000f;
            int durationMs = 300;
            byte[] buf = new byte[(int) (sampleRate * durationMs / 1000)];
            
            // Very low volume (15), low frequency (110 Hz = A2), with fade in/out
            for (int i = 0; i < buf.length; i++) {
                double angle = 2.0 * Math.PI * i * 110 / sampleRate;
                // Fade envelope
                double envelope = Math.sin(Math.PI * i / buf.length);
                buf[i] = (byte) (Math.sin(angle) * 15 * envelope);
            }

            AudioFormat af = new AudioFormat(sampleRate, 8, 1, true, false);
            SourceDataLine sdl = AudioSystem.getSourceDataLine(af);
            sdl.open(af);
            sdl.start();
            sdl.write(buf, 0, buf.length);
            sdl.drain();
            sdl.stop();
            sdl.close();
        } catch (Exception e) {
            // Silent fail
        }
    }

    /**
     * Stop background sound.
     */
    public void stopBackground() {
        playingBackground = false;
        if (backgroundThread != null) {
            backgroundThread.interrupt();
        }
    }

    /**
     * Generate a beep at specified frequency and duration.
     */
    private void playBeep(int frequency, int durationMs) {
        try {
            float sampleRate = 8000f;
            byte[] buf = new byte[(int) (sampleRate * durationMs / 1000)];
            
            for (int i = 0; i < buf.length; i++) {
                double angle = 2.0 * Math.PI * i * frequency / sampleRate;
                buf[i] = (byte) (Math.sin(angle) * 80);
            }

            AudioFormat af = new AudioFormat(sampleRate, 8, 1, true, false);
            SourceDataLine sdl = AudioSystem.getSourceDataLine(af);
            sdl.open(af);
            sdl.start();
            sdl.write(buf, 0, buf.length);
            sdl.drain();
            sdl.stop();
            sdl.close();
        } catch (Exception e) {
            // Silent fail - audio might not be available
        }
    }

    /**
     * Sound effect types.
     */
    public enum SoundType {
        MOVE,
        BACKWARD,
        LADDER,
        SNAKE,
        STAR,
        SCORE,
        DICE_ROLL,
        WIN
    }
}
