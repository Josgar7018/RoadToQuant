package roadToQuant;

import java.util.ArrayList;
import java.util.List;

import javax.sound.sampled.AudioFormat;
import javax.sound.sampled.AudioSystem;
import javax.sound.sampled.Clip;
import javax.swing.Timer;

/**
 * Reads lesson text aloud: plays the recorded clip for each block of text in turn and highlights the word (or formula)
 * being spoken. Blocks with no recording are skipped. The music dips while it talks.
 *
 * With no sound device (or in tests) it runs on a silent clock instead, so the highlight still moves at speaking pace.
 */
final class Narrator {

	/** Something on screen to read: a text block and its recording. */
	static final class Item {
		final MathView view;
		final NarrationPack.Clip clip;

		Item(MathView view, NarrationPack.Clip clip)
		{
			this.view = view;
			this.clip = clip;
		}
	}

	private final List<Item> queue = new ArrayList<>();
	private int at = -1;
	private Clip line;
	private long silentStart;
	private boolean silent;
	private final Timer tick = new Timer(30, e -> step());
	private Runnable onState = () -> {
	};
	/** Volume in decibels relative to full (the voice is mixed a little under the sound effects). */
	private static final float GAIN_DB = -1.5f;

	/** Called whenever reading starts or stops (to update the button). */
	void onState(Runnable r)
	{
		onState = r == null ? () -> {
		} : r;
	}

	/** Reads these blocks in order, after stopping whatever was being read. */
	void read(List<Item> items)
	{
		stop();
		queue.addAll(items);
		if (!queue.isEmpty())
		{
			at = -1;
			next();
		}
	}

	/** Reads more blocks after the current ones (a newly revealed step). */
	void append(List<Item> items)
	{
		if (!reading())
		{
			read(items);
			return;
		}
		queue.addAll(items);
	}

	boolean reading()
	{
		return at >= 0 && at < queue.size();
	}

	/** The block being read now, or null. */
	MathView current()
	{
		return reading() ? queue.get(at).view : null;
	}

	/** Index of the chunk highlighted now in the current block (-1 if none). */
	int currentChunk()
	{
		MathView v = current();
		return v == null ? -1 : v.highlighted();
	}

	void stop()
	{
		tick.stop();
		closeLine();
		for (Item it : queue)
		{
			it.view.highlight(-1);
		}
		queue.clear();
		at = -1;
		Music.duckVoice(false);
		onState.run();
	}

	private void closeLine()
	{
		if (line != null)
		{
			Clip l = line;
			line = null;
			l.stop();
			l.close();
		}
	}

	private void next()
	{
		if (at >= 0 && at < queue.size())
		{
			queue.get(at).view.highlight(-1);
		}
		closeLine();
		at++;
		if (at >= queue.size())
		{
			queue.clear();
			at = -1;
			tick.stop();
			Music.duckVoice(false);
			onState.run();
			return;
		}
		Item it = queue.get(at);
		silent = !Sound.isEnabled() || Sound.isMuted();
		if (!silent)
		{
			try
			{
				Clip c = open(it.clip.pcm());
				if (c.isControlSupported(javax.sound.sampled.FloatControl.Type.MASTER_GAIN))
				{
					javax.sound.sampled.FloatControl g = (javax.sound.sampled.FloatControl) c.getControl(javax.sound.sampled.FloatControl.Type.MASTER_GAIN);
					g.setValue(Math.max(g.getMinimum(), Math.min(g.getMaximum(), GAIN_DB)));
				}
				line = c;
				c.start();
			}
			catch (Exception | LinkageError e)
			{
				silent = true;   // no usable audio line: keep the highlight moving anyway
			}
		}
		silentStart = System.currentTimeMillis();
		Music.duckVoice(!silent);
		tick.start();
		onState.run();
		step();
	}

	/** Opens the clip at its own 12 kHz, or at 24 or 48 kHz on sound cards that won't take that rate. */
	private static Clip open(byte[] pcm) throws Exception
	{
		Exception last = null;
		for (int times : new int[] { 1, 2, 4 })
		{
			Clip c = AudioSystem.getClip();
			try
			{
				byte[] data = times == 1 ? pcm : upsample(pcm, times);
				c.open(new AudioFormat(NarrationPack.RATE * times, 16, 1, true, false), data, 0, data.length);
				return c;
			}
			catch (Exception e)
			{
				c.close();
				last = e;
			}
		}
		throw last;
	}

	/** Straight-line steps between samples: 16-bit little-endian mono, n times as many samples. */
	static byte[] upsample(byte[] pcm, int n)
	{
		int count = pcm.length / 2;
		byte[] out = new byte[count * n * 2];
		for (int i = 0; i < count; i++)
		{
			int a = (short) ((pcm[2 * i] & 0xff) | (pcm[2 * i + 1] << 8));
			int b = i + 1 < count ? (short) ((pcm[2 * i + 2] & 0xff) | (pcm[2 * i + 3] << 8)) : a;
			for (int k = 0; k < n; k++)
			{
				int v = a + (b - a) * k / n;
				int o = 2 * (i * n + k);
				out[o] = (byte) v;
				out[o + 1] = (byte) (v >> 8);
			}
		}
		return out;
	}

	/** Milliseconds into the current clip. */
	long position()
	{
		if (!reading())
		{
			return 0;
		}
		if (!silent && line != null)
		{
			return line.getMicrosecondPosition() / 1000;
		}
		return System.currentTimeMillis() - silentStart;
	}

	private void step()
	{
		if (!reading())
		{
			tick.stop();
			return;
		}
		Item it = queue.get(at);
		long t = position();
		boolean done = t >= it.clip.millis() + 120 || (!silent && line != null && !line.isRunning() && t > 200);
		if (done)
		{
			next();
			return;
		}
		it.view.highlight(it.clip.chunkAt(t));
	}
}
