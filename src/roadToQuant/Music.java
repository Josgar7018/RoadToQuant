package roadToQuant;

import javax.sound.sampled.Clip;
import javax.sound.sampled.FloatControl;
import javax.swing.Timer;

/**
 * Background music, both tracks original (synthesized for this game):
 *   "space"  deep-space ambient while you're coding: slow, quiet, no beat, for focus
 *   "arcade" upbeat chiptune everywhere else (menus, Blitz, the drill)
 * Tracks crossfade when you move between coding and everything else, and duck under big rewards.
 * F2 mutes everything; F3 turns only the music off or on.
 */
final class Music {

	private static final float SPACE_DB = -9f;
	private static final float ARCADE_DB = -15f;
	private static final float DUCK_DB = -14f;
	private static final float SILENT_DB = -60f;

	private static Clip space;
	private static Clip arcade;
	private static String mood = "none";
	private static boolean on = true;
	private static boolean muted;
	private static boolean ducked;
	/** Lowered while the lesson narrator is talking. */
	private static boolean voice;
	private static final float VOICE_DB = -12f;
	private static float spaceNow = SILENT_DB;
	private static float arcadeNow = SILENT_DB;
	private static Timer fader;
	private static volatile boolean loaded;

	private Music()
	{
	}

	/** Opens both tracks (call off the Swing thread; it takes a moment). */
	static void load()
	{
		if (!Sound.isEnabled())
		{
			return;
		}
		Clip s = Sound.open("music_space.wav", SILENT_DB);
		Clip a = Sound.open("music_arcade.wav", SILENT_DB);
		javax.swing.SwingUtilities.invokeLater(() -> {
			space = s;
			arcade = a;
			loaded = true;
			apply();
		});
	}

	/** "space", "arcade" or "none". */
	static void play(String m)
	{
		mood = m;
		apply();
	}

	static String mood()
	{
		return mood;
	}

	static void duck(boolean d)
	{
		ducked = d;
		apply();
	}

	/** Turn the music down while a lesson is read aloud, and back up after. */
	static void duckVoice(boolean d)
	{
		if (voice != d)
		{
			voice = d;
			apply();
		}
	}

	static void setMuted(boolean m)
	{
		muted = m;
		javax.swing.SwingUtilities.invokeLater(Music::apply);
	}

	static void setOn(boolean o)
	{
		on = o;
		apply();
	}

	static boolean isOn()
	{
		return on;
	}

	private static float target(String track)
	{
		if (!on || muted || !mood.equals(track))
		{
			return SILENT_DB;
		}
		float base = track.equals("space") ? SPACE_DB : ARCADE_DB;
		return base + (ducked ? DUCK_DB : 0f) + (voice ? VOICE_DB : 0f);
	}

	private static void apply()
	{
		if (!loaded)
		{
			return;
		}
		if (fader == null)
		{
			fader = new Timer(40, e -> step());
		}
		if (!fader.isRunning())
		{
			fader.start();
		}
	}

	private static void step()
	{
		spaceNow = toward(space, spaceNow, target("space"));
		arcadeNow = toward(arcade, arcadeNow, target("arcade"));
		if (spaceNow == target("space") && arcadeNow == target("arcade"))
		{
			fader.stop();
		}
	}

	/** One fade step (about 1.2 s for a full fade), starting or stopping the loop as needed. */
	private static float toward(Clip c, float now, float want)
	{
		if (c == null)
		{
			return want;
		}
		float stepDb = 1.6f;
		float next = now < want ? Math.min(want, now + stepDb) : Math.max(want, now - stepDb);
		if (next > SILENT_DB + 0.1f && !c.isRunning())
		{
			c.loop(Clip.LOOP_CONTINUOUSLY);
		}
		if (c.isControlSupported(FloatControl.Type.MASTER_GAIN))
		{
			FloatControl g = (FloatControl) c.getControl(FloatControl.Type.MASTER_GAIN);
			g.setValue(Math.max(g.getMinimum(), Math.min(g.getMaximum(), next)));
		}
		if (next <= SILENT_DB + 0.1f && c.isRunning())
		{
			c.stop();
		}
		return next;
	}
}
