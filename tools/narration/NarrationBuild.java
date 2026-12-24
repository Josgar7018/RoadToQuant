package roadToQuant;

import java.io.File;
import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Build tool: packs the narration made by synth.py into src/narration/. Clips used by two or more lessons go in
 * common.rtqa; the rest go in one small file per lesson. Clips already in the old packs are kept, so only new or
 * changed text has to be recorded.
 * Usage: NarrationBuild items.jsonl cacheDir outDir
 *        NarrationBuild todo items.jsonl outDir todo.jsonl   (writes just the lines that have no recording yet)
 */
public class NarrationBuild {
	static final Pattern LESSON = Pattern.compile("\"lesson\":\"((?:[^\"\\\\]|\\\\.)*)\"");
	static final Pattern KEY = Pattern.compile("\"key\":\"([0-9a-f]+)\"");
	static final Pattern ARR = Pattern.compile("\"(start|end)\":\\s*\\[([^\\]]*)\\]");

	static short[] npy(File f) throws Exception {
		byte[] b = Files.readAllBytes(f.toPath());
		int hl = (b[8] & 0xff) | ((b[9] & 0xff) << 8);
		int off = 10 + hl;
		String head = new String(b, 10, hl, StandardCharsets.US_ASCII);
		if (!head.contains("<i2")) throw new IllegalStateException("not int16: " + f);
		ByteBuffer bb = ByteBuffer.wrap(b, off, b.length - off).order(ByteOrder.LITTLE_ENDIAN);
		short[] s = new short[(b.length - off) / 2];
		bb.asShortBuffer().get(s);
		return s;
	}

	static int[] ints(String s) {
		if (s.trim().isEmpty()) return new int[0];
		String[] p = s.split(",");
		int[] r = new int[p.length];
		for (int i = 0; i < p.length; i++) r[i] = Integer.parseInt(p[i].trim());
		return r;
	}

	/** Every clip in the packs already in outDir, by key. */
	static Map<String, NarrationPack.Clip> existing(File out) throws Exception {
		Map<String, NarrationPack.Clip> have = new HashMap<>();
		File[] files = out.listFiles((d, n) -> n.endsWith(".rtqa"));
		if (files != null) for (File f : files) for (NarrationPack.Clip c : NarrationPack.readFile(f).all()) have.put(c.key, c);
		return have;
	}

	public static void main(String[] a) throws Exception {
		if (a[0].equals("todo")) {
			Map<String, NarrationPack.Clip> have = existing(new File(a[2]));
			int n = 0;
			java.util.Set<String> done = new java.util.HashSet<>();
			StringBuilder b = new StringBuilder();
			for (String line : Files.readAllLines(new File(a[1]).toPath(), StandardCharsets.UTF_8)) {
				Matcher k = KEY.matcher(line);
				if (k.find() && !have.containsKey(k.group(1)) && done.add(k.group(1))) { b.append(line).append('\n'); n++; }
			}
			Files.writeString(new File(a[3]).toPath(), b.toString(), StandardCharsets.UTF_8);
			System.out.println("NARRATION TODO: " + n + " lines to record");
			return;
		}
		File cache = new File(a[1]);
		File out = new File(a[2]);
		out.mkdirs();
		Map<String, NarrationPack.Clip> kept = existing(out);
		for (File old : out.listFiles((d, n) -> n.endsWith(".rtqa"))) old.delete();
		Map<String, List<String>> byLesson = new LinkedHashMap<>();
		Map<String, Integer> uses = new HashMap<>();
		for (String line : Files.readAllLines(new File(a[0]).toPath(), StandardCharsets.UTF_8)) {
			Matcher l = LESSON.matcher(line), k = KEY.matcher(line);
			if (!l.find() || !k.find()) continue;
			String lesson = l.group(1), key = k.group(1);
			List<String> ks = byLesson.computeIfAbsent(lesson, x -> new ArrayList<>());
			if (!ks.contains(key)) { ks.add(key); uses.merge(key, 1, Integer::sum); }
		}
		Map<String, NarrationPack.Entry> entries = new HashMap<>();
		int missing = 0;
		for (String key : uses.keySet()) {
			File j = new File(cache, key + ".json"), n = new File(cache, key + ".npy");
			if (!j.exists() || !n.exists()) {
				NarrationPack.Clip c = kept.get(key);
				if (c == null) { missing++; continue; }
				entries.put(key, new NarrationPack.Entry(c));
				continue;
			}
			String js = Files.readString(j.toPath());
			int[] st = null, en = null;
			Matcher m = ARR.matcher(js);
			while (m.find()) { if (m.group(1).equals("start")) st = ints(m.group(2)); else en = ints(m.group(2)); }
			entries.put(key, new NarrationPack.Entry(key, npy(n), st, en));
		}
		List<NarrationPack.Entry> common = new ArrayList<>();
		for (Map.Entry<String, Integer> e : uses.entrySet())
			if (e.getValue() > 1 && entries.containsKey(e.getKey())) common.add(entries.get(e.getKey()));
		common.sort((x, y) -> x.key.compareTo(y.key));
		long total = 0;
		byte[] cb = NarrationPack.write(common);
		Files.write(new File(out, "common.rtqa").toPath(), cb);
		total += cb.length;
		int packs = 0;
		for (Map.Entry<String, List<String>> e : byLesson.entrySet()) {
			List<NarrationPack.Entry> mine = new ArrayList<>();
			for (String key : e.getValue()) if (uses.get(key) == 1 && entries.containsKey(key)) mine.add(entries.get(key));
			if (mine.isEmpty()) continue;
			byte[] b = NarrationPack.write(mine);
			Files.write(new File(out, new File(NarrationPack.resource(e.getKey())).getName()).toPath(), b);
			total += b.length;
			packs++;
		}
		long secs = 0;
		for (NarrationPack.Entry en : entries.values()) secs += en.count / NarrationPack.RATE;
		System.out.printf("NARRATION BUILD: %d clips (%d shared), %d lesson packs, %.1f MB, %.1f min of audio, %d not made yet%n",
				entries.size(), common.size(), packs, total / 1e6, secs / 60.0, missing);
	}
}
