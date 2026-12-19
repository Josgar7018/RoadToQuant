package roadToQuant;

import java.io.BufferedInputStream;
import java.io.File;
import java.io.InputStream;
import java.util.HashMap;
import java.util.Map;

import javax.sound.sampled.AudioInputStream;
import javax.sound.sampled.AudioSystem;
import javax.sound.sampled.Clip;
import javax.sound.sampled.FloatControl;

/**
 * Short sound effects: the arcade / casino set for menus, Blitz and rewards, and a soft set for while you code.
 * Every effect gets 3 copies so the same sound can overlap itself.
 * If the computer has no sound device, the app just runs silently.
 * Press F2 anywhere to mute / unmute.
 */
public final class Sound {

	public static final String[] EFFECTS = { "click", "correct", "combo1", "combo2", "combo3", "combo4", "combo5", "wrong", "xp_tick", "coins",
			"reel_tick", "reel_stop", "levelup", "rankup", "jackpot", "badge", "accepted", "nearmiss", "goal", "loot", "whoosh", "break", "hint",
			"soft_pass", "soft_fail", "soft_tick", "flame" };


	private static final int VOICES = 3;
	private static final java.util.Set<String> BUSY = new java.util.HashSet<>(java.util.Arrays.asList("xp_tick", "reel_tick", "soft_tick", "click"));
	private static final float EFFECT_GAIN_DB = -4f;

	private static final Map<String, Clip[]> CLIPS = new HashMap<>();
	private static final Map<String, Integer> NEXT = new HashMap<>();
	private static volatile boolean enabled = true;
	private static boolean muted;

	private Sound()
	{
	}

	/** Loads everything up front, in the background so the window opens right away. */
	public static void preloadAll()
	{
		for (String e : EFFECTS)
		{
			synchronized (Sound.class)
			{
				clips(e);
			}
		}
	}

	public static synchronized void play(String name)
	{
		if (!enabled || muted)
		{
			return;
		}
		Clip[] pool = clips(name);
		if (pool == null)
		{
			return;
		}
		int i = NEXT.getOrDefault(name, 0);
		NEXT.put(name, (i + 1) % pool.length);
		Clip c = pool[i];
		c.stop();
		c.setFramePosition(0);
		c.start();
	}

	public static synchronized void toggleMute()
	{
		setMuted(!muted);
	}

	public static synchronized void setMuted(boolean m)
	{
		muted = m;
		Music.setMuted(m);
	}

	public static synchronized boolean isMuted()
	{
		return muted;
	}

	/** Used by tests to run without any sound device. */
	public static void setEnabled(boolean on)
	{
		enabled = on;
	}

	public static boolean isEnabled()
	{
		return enabled;
	}

	private static Clip[] clips(String name)
	{
		if (CLIPS.containsKey(name))
		{
			return CLIPS.get(name);
		}
		int voices = BUSY.contains(name) ? 6 : VOICES;
		Clip[] pool = new Clip[voices];
		for (int i = 0; i < voices; i++)
		{
			pool[i] = open("sfx_" + name + ".wav", EFFECT_GAIN_DB);
			if (pool[i] == null)
			{
				pool = null;
				break;
			}
		}
		CLIPS.put(name, pool);
		return pool;
	}

	static Clip open(String file, float gainDb)
	{
		if (!enabled)
		{
			return null;
		}
		try (AudioInputStream in = stream(file))
		{
			if (in == null)
			{
				System.err.println("Missing sound: " + file + "  (copy it into the src folder)");
				return null;
			}
			Clip clip = AudioSystem.getClip();
			clip.open(in);
			if (clip.isControlSupported(FloatControl.Type.MASTER_GAIN))
			{
				FloatControl gain = (FloatControl) clip.getControl(FloatControl.Type.MASTER_GAIN);
				gain.setValue(Math.max(gain.getMinimum(), Math.min(gain.getMaximum(), gainDb)));
			}
			return clip;
		}
		catch (Exception | LinkageError e)
		{
			System.err.println("Sound is off (" + e.getClass().getSimpleName() + "): " + e.getMessage());
			enabled = false;
			return null;
		}
	}

	private static AudioInputStream stream(String file) throws Exception
	{
		InputStream res = Sound.class.getResourceAsStream("/" + file);
		if (res != null)
		{
			return AudioSystem.getAudioInputStream(new BufferedInputStream(res));
		}
		File f = new File("src" + File.separator + file);
		if (f.exists())
		{
			return AudioSystem.getAudioInputStream(f);
		}
		return null;
	}
}
