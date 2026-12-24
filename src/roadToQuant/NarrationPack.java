package roadToQuant;

import java.io.ByteArrayOutputStream;
import java.io.DataInputStream;
import java.io.DataOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * The recorded narration for one lesson: a small file in src/narration/ holding one clip per block of text, each with
 * the time every chunk (word or formula) is spoken, so the screen can highlight along.
 *
 * Clips are found by {@link Speech#key}: if a lesson's text changes, its old clip simply stops matching and that block
 * is read silently (no wrong audio). Sound is stored as 4-bit IMA ADPCM at 12 kHz (a quarter the size of plain 16-bit
 * audio, and easy to decode here, since Java can't play MP3 or AAC on its own).
 *
 * File layout (big-endian): "RTQA", version, sample rate, clip count; then per clip: key (8 bytes), data offset, sample
 * count, chunk count, and per chunk its start and end in ms (-1 for chunks that say nothing); then the audio data. Each
 * clip's data starts with the decoder state (predictor as a short, step index as a byte), then two samples per byte.
 */
final class NarrationPack {

	static final int VERSION = 1;
	static final int RATE = 12000;

	/** One recorded block: its sound (decoded on demand) and when each chunk is spoken. */
	static final class Clip {
		final String key;
		final int[] start;
		final int[] end;
		final int samples;
		final byte[] adpcm;

		Clip(String key, int[] start, int[] end, int samples, byte[] adpcm)
		{
			this.key = key;
			this.start = start;
			this.end = end;
			this.samples = samples;
			this.adpcm = adpcm;
		}

		long millis()
		{
			return samples * 1000L / RATE;
		}

		/** 16-bit little-endian mono PCM at {@link #RATE}. */
		byte[] pcm()
		{
			short[] s = decode(adpcm, samples);
			byte[] out = new byte[s.length * 2];
			for (int i = 0; i < s.length; i++)
			{
				out[2 * i] = (byte) s[i];
				out[2 * i + 1] = (byte) (s[i] >> 8);
			}
			return out;
		}

		/** The chunk being spoken at time t (ms): the last one that has started (so the highlight holds through pauses). */
		int chunkAt(long t)
		{
			int best = -1;
			int bestStart = -1;
			for (int k = 0; k < start.length; k++)
			{
				if (start[k] >= 0 && start[k] <= t && start[k] >= bestStart)
				{
					best = k;
					bestStart = start[k];
				}
			}
			return best;
		}
	}

	private final Map<String, Clip> clips = new LinkedHashMap<>();

	Clip get(String key)
	{
		return clips.get(key);
	}

	int size()
	{
		return clips.size();
	}

	Iterable<Clip> all()
	{
		return clips.values();
	}

	// ------------------------------------------------------------------ loading

	private static final Map<String, NarrationPack> CACHE = new HashMap<>();

	/** The resource name for a lesson's pack: narration/calc.limits.factor.rtqa, narration/coding_Two_Pointers.rtqa. */
	static String resource(String lessonId)
	{
		return "narration/" + lessonId.replace(':', '_').replace(' ', '_').replace('&', 'n').replace('/', '_') + ".rtqa";
	}

	/** Lines that many lessons share ("Press Enter to see it worked one step at a time.") are stored once, here. */
	static final String COMMON = "narration/common.rtqa";

	/** The clips for a lesson, plus the shared ones (empty when there's none, e.g. a lesson added after the audio was made). */
	static synchronized NarrationPack forLesson(String lessonId)
	{
		NarrationPack p = CACHE.get(lessonId);
		if (p == null)
		{
			p = load(resource(lessonId));
			for (Clip c : common().all())
			{
				p.clips.putIfAbsent(c.key, c);
			}
			CACHE.put(lessonId, p);
		}
		return p;
	}

	private static NarrationPack common;

	private static NarrationPack common()
	{
		if (common == null)
		{
			common = load(COMMON);
		}
		return common;
	}

	private static NarrationPack load(String res)
	{
		NarrationPack p = new NarrationPack();
		try (InputStream in = NarrationPack.class.getClassLoader().getResourceAsStream(res))
		{
			if (in != null)
			{
				p.read(in);
			}
		}
		catch (IOException e)
		{
			// no narration here; the lesson still works, just quietly
		}
		return p;
	}

	/** Reads a pack file directly (the build tool uses this to keep clips whose text hasn't changed). */
	static NarrationPack readFile(java.io.File f) throws IOException
	{
		NarrationPack p = new NarrationPack();
		try (InputStream in = new java.io.FileInputStream(f))
		{
			p.read(in);
		}
		return p;
	}

	private void read(InputStream raw) throws IOException
	{
		DataInputStream in = new DataInputStream(new java.io.BufferedInputStream(raw));
		byte[] magic = new byte[4];
		in.readFully(magic);
		if (!new String(magic, java.nio.charset.StandardCharsets.US_ASCII).equals("RTQA") || in.readInt() != VERSION || in.readInt() != RATE)
		{
			return;
		}
		int n = in.readInt();
		String[] keys = new String[n];
		int[] offs = new int[n];
		int[] lens = new int[n];
		int[][] starts = new int[n][];
		int[][] ends = new int[n][];
		for (int i = 0; i < n; i++)
		{
			keys[i] = String.format("%016x", in.readLong());
			offs[i] = in.readInt();
			lens[i] = in.readInt();
			int c = in.readUnsignedShort();
			starts[i] = new int[c];
			ends[i] = new int[c];
			for (int k = 0; k < c; k++)
			{
				starts[i][k] = in.readInt();
				ends[i][k] = in.readInt();
			}
		}
		byte[] data = in.readAllBytes();
		for (int i = 0; i < n; i++)
		{
			int bytes = 3 + (lens[i] + 1) / 2;
			byte[] a = java.util.Arrays.copyOfRange(data, offs[i], Math.min(data.length, offs[i] + bytes));
			clips.put(keys[i], new Clip(keys[i], starts[i], ends[i], lens[i], a));
		}
	}

	// ------------------------------------------------------------------ writing (used by the build tool)

	/** One clip to write: key, samples at {@link #RATE}, and chunk times. */
	static final class Entry {
		final String key;
		final short[] samples;
		final int[] start;
		final int[] end;
		/** Already encoded (a clip kept from an old pack), written as it is so it doesn't lose quality each rebuild. */
		final byte[] adpcm;
		final int count;

		Entry(String key, short[] samples, int[] start, int[] end)
		{
			this.key = key;
			this.samples = samples;
			this.start = start;
			this.end = end;
			this.adpcm = null;
			this.count = samples.length;
		}

		Entry(Clip kept)
		{
			this.key = kept.key;
			this.samples = null;
			this.start = kept.start;
			this.end = kept.end;
			this.adpcm = kept.adpcm;
			this.count = kept.samples;
		}
	}

	static byte[] write(java.util.List<Entry> entries) throws IOException
	{
		ByteArrayOutputStream data = new ByteArrayOutputStream();
		ByteArrayOutputStream head = new ByteArrayOutputStream();
		DataOutputStream h = new DataOutputStream(head);
		h.writeBytes("RTQA");
		h.writeInt(VERSION);
		h.writeInt(RATE);
		h.writeInt(entries.size());
		for (Entry e : entries)
		{
			h.writeLong(Long.parseUnsignedLong(e.key, 16));
			h.writeInt(data.size());
			h.writeInt(e.count);
			h.writeShort(e.start.length);
			for (int k = 0; k < e.start.length; k++)
			{
				h.writeInt(e.start[k]);
				h.writeInt(e.end[k]);
			}
			data.write(e.adpcm != null ? e.adpcm : encode(e.samples));
		}
		h.flush();
		head.write(data.toByteArray());
		return head.toByteArray();
	}

	// ------------------------------------------------------------------ IMA ADPCM

	private static final int[] STEP = { 7, 8, 9, 10, 11, 12, 13, 14, 16, 17, 19, 21, 23, 25, 28, 31, 34, 37, 41, 45, 50, 55, 60, 66, 73, 80, 88, 97, 107,
			118, 130, 143, 157, 173, 190, 209, 230, 253, 279, 307, 337, 371, 408, 449, 494, 544, 598, 658, 724, 796, 876, 963, 1060, 1166, 1282, 1411, 1552,
			1707, 1878, 2066, 2272, 2499, 2749, 3024, 3327, 3660, 4026, 4428, 4871, 5358, 5894, 6484, 7132, 7845, 8630, 9493, 10442, 11487, 12635, 13899,
			15289, 16818, 18500, 20350, 22385, 24623, 27086, 29794, 32767 };
	private static final int[] INDEX = { -1, -1, -1, -1, 2, 4, 6, 8, -1, -1, -1, -1, 2, 4, 6, 8 };

	static byte[] encode(short[] pcm)
	{
		byte[] out = new byte[3 + (pcm.length + 1) / 2];
		int pred = pcm.length > 0 ? pcm[0] : 0;
		int index = 20;
		out[0] = (byte) (pred >> 8);
		out[1] = (byte) pred;
		out[2] = (byte) index;
		for (int i = 0; i < pcm.length; i++)
		{
			int step = STEP[index];
			int diff = pcm[i] - pred;
			int code = 0;
			if (diff < 0)
			{
				code = 8;
				diff = -diff;
			}
			int delta = step >> 3;
			if (diff >= step)
			{
				code |= 4;
				diff -= step;
				delta += step;
			}
			step >>= 1;
			if (diff >= step)
			{
				code |= 2;
				diff -= step;
				delta += step;
			}
			step >>= 1;
			if (diff >= step)
			{
				code |= 1;
				delta += step;
			}
			pred += (code & 8) != 0 ? -delta : delta;
			pred = Math.max(-32768, Math.min(32767, pred));
			index = Math.max(0, Math.min(88, index + INDEX[code]));
			int b = 3 + i / 2;
			out[b] |= (byte) ((i & 1) == 0 ? code : code << 4);
		}
		return out;
	}

	static short[] decode(byte[] a, int n)
	{
		short[] out = new short[n];
		if (a.length < 3)
		{
			return out;
		}
		int pred = (short) (((a[0] & 0xff) << 8) | (a[1] & 0xff));
		int index = a[2] & 0xff;
		for (int i = 0; i < n; i++)
		{
			int b = 3 + i / 2;
			if (b >= a.length)
			{
				break;
			}
			int code = (i & 1) == 0 ? a[b] & 0x0f : (a[b] >> 4) & 0x0f;
			int step = STEP[index];
			int delta = step >> 3;
			if ((code & 4) != 0)
			{
				delta += step;
			}
			if ((code & 2) != 0)
			{
				delta += step >> 1;
			}
			if ((code & 1) != 0)
			{
				delta += step >> 2;
			}
			pred += (code & 8) != 0 ? -delta : delta;
			pred = Math.max(-32768, Math.min(32767, pred));
			index = Math.max(0, Math.min(88, index + INDEX[code]));
			out[i] = (short) pred;
		}
		return out;
	}
}
