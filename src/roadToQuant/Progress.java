package roadToQuant;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Properties;
import java.util.TreeMap;

/**
 * Everything you've done, saved in ~/.roadtoquant/ (progress.properties plus one draft file per problem).
 * The file names never change between versions, so updates keep your progress.
 *
 * Levels (spaced review):
 *   0 = not solved yet
 *   1 = solved once                      -> review (recall) in 1 day
 *   2 = solved again from a blank editor on a later day, no hints   -> review in 3 days
 *   3 = mastered: a third clean recall, 3+ days after level 2       -> review in 14 days
 */
public final class Progress {

	/** One problem's record. */
	public static final class Rec {
		public boolean stepsDone;
		public int stepMisses;
		public int hintsUsed;
		public int runs;
		public int submits;
		public int fails;
		public int level;
		public String lastSolved = "";
		public String due = "";
		public long timeMs;
		public boolean flagged;
		public boolean revealed;
		public long bestBigMs = -1;
		public boolean opened;
	}

	public static final String[] STATUS = { "New", "Watched", "Trying", "Solved", "Recalled", "Mastered" };

	private final File dir;
	private final Map<String, Rec> recs = new HashMap<>();
	private final TreeMap<String, Long> daily = new TreeMap<>();
	/** Math study time per day (lessons, practice, arcade, mock interviews). Coding time is in daily. */
	private final TreeMap<String, Long> mathDaily = new TreeMap<>();
	/** Set once the math time before 2.4 has been estimated from the active-time log. */
	private boolean mathBackfilled;
	/** Screen layout the player chose (divider positions and such), by name. */
	private final Map<String, Integer> layout = new HashMap<>();
	private String lastKey = "";
	private int fontSize = 15;
	private boolean muted;
	private boolean musicOn = true;
	private LocalDate fakeToday;   // for tests

	public Progress(File dir)
	{
		this.dir = dir;
		load();
	}

	/** ~/.roadtoquant. The first time, a save from the older Code Reps version (~/.codereps), if there is one, is copied over. */
	public static File defaultDir()
	{
		File home = new File(System.getProperty("user.home"));
		File dir = new File(home, ".roadtoquant");
		File old = new File(home, ".codereps");
		if (!dir.exists() && old.isDirectory())
		{
			try
			{
				dir.mkdirs();
				copyTree(old.toPath(), dir.toPath());
			}
			catch (Exception e)
			{
				// start fresh if the copy fails; the old folder is untouched
			}
		}
		return dir;
	}

	private static void copyTree(java.nio.file.Path from, java.nio.file.Path to) throws java.io.IOException
	{
		try (java.util.stream.Stream<java.nio.file.Path> s = java.nio.file.Files.walk(from))
		{
			for (java.nio.file.Path p : (Iterable<java.nio.file.Path>) s::iterator)
			{
				java.nio.file.Path t = to.resolve(from.relativize(p).toString());
				if (java.nio.file.Files.isDirectory(p))
				{
					java.nio.file.Files.createDirectories(t);
				}
				else
				{
					java.nio.file.Files.copy(p, t, java.nio.file.StandardCopyOption.REPLACE_EXISTING);
				}
			}
		}
	}

	public Rec rec(String key)
	{
		return recs.computeIfAbsent(key, k -> new Rec());
	}

	public boolean has(String key)
	{
		return recs.containsKey(key);
	}

	// ------------------------------------------------------------------ dates

	public LocalDate today()
	{
		return fakeToday != null ? fakeToday : LocalDate.now();
	}

	void setToday(LocalDate d)
	{
		fakeToday = d;
	}

	public boolean isDue(String key)
	{
		Rec r = recs.get(key);
		return r != null && r.level > 0 && !r.due.isEmpty() && !LocalDate.parse(r.due).isAfter(today());
	}

	/** Days until due (negative = overdue), or Integer.MAX_VALUE if not solved. */
	public int daysUntilDue(String key)
	{
		Rec r = recs.get(key);
		if (r == null || r.level == 0 || r.due.isEmpty())
		{
			return Integer.MAX_VALUE;
		}
		return (int) ChronoUnit.DAYS.between(today(), LocalDate.parse(r.due));
	}

	// ------------------------------------------------------------------ events

	public void opened(String key)
	{
		rec(key).opened = true;
		lastKey = key;
	}

	/** Watched a walkthrough to the end (shares the old "steps done" flag, so old saves keep their status). */
	public void watchedWalkthrough(String key)
	{
		rec(key).stepsDone = true;
	}

	public void stepsFinished(String key, int misses)
	{
		Rec r = rec(key);
		if (!r.stepsDone)
		{
			r.stepMisses = misses;
		}
		r.stepsDone = true;
	}

	/**
	 * Records an accepted Submit and returns a one-line note about the new level.
	 *
	 * @param recall true if it was solved from a blank editor with no hints (recall mode)
	 */
	public String accepted(String key, boolean recall, long bigMs)
	{
		Rec r = rec(key);
		r.submits++;
		if (bigMs >= 0 && (r.bestBigMs < 0 || bigMs < r.bestBigMs))
		{
			r.bestBigMs = bigMs;
		}
		LocalDate t = today();
		LocalDate last = r.lastSolved.isEmpty() ? null : LocalDate.parse(r.lastSolved);
		String note;
		if (r.level == 0)
		{
			r.level = 1;
			r.due = t.plusDays(1).toString();
			note = "Solved! Recall it from a blank editor tomorrow to level up.";
		}
		else if (!recall)
		{
			r.due = t.plusDays(1).toString();
			note = "Solved again with help. Recall it with no hints tomorrow to level up.";
		}
		else if (last != null && !last.isBefore(t))
		{
			note = "Solved again today. Level-ups need a new day, so come back tomorrow.";
		}
		else if (r.level == 1)
		{
			r.level = 2;
			r.due = t.plusDays(3).toString();
			note = "Recalled cleanly: level 2. Next recall in 3 days.";
		}
		else if (r.level == 2 && last != null && ChronoUnit.DAYS.between(last, t) >= 3)
		{
			r.level = 3;
			r.due = t.plusDays(14).toString();
			note = "Mastered! It comes back for a check in 14 days.";
		}
		else if (r.level == 2)
		{
			r.due = t.plusDays(3).toString();
			note = "Recalled again. Mastery needs a recall 3+ days after the last one.";
		}
		else
		{
			r.due = t.plusDays(30).toString();
			note = "Still mastered. Next check in 30 days.";
		}
		r.lastSolved = t.toString();
		return note;
	}

	public void failedSubmit(String key)
	{
		Rec r = rec(key);
		r.submits++;
		r.fails++;
	}

	public void ran(String key)
	{
		rec(key).runs++;
	}

	public void hint(String key)
	{
		rec(key).hintsUsed++;
	}

	public void revealed(String key)
	{
		rec(key).revealed = true;
	}

	public void toggleFlag(String key)
	{
		Rec r = rec(key);
		r.flagged = !r.flagged;
	}

	public void addTime(String key, long ms)
	{
		if (ms == 0)
		{
			return;
		}
		if (key != null)
		{
			Rec r = rec(key);
			r.timeMs = Math.max(0, r.timeMs + ms);
		}
		daily.merge(today().toString(), ms, Long::sum);
		if (daily.get(today().toString()) < 0)
		{
			daily.put(today().toString(), 0L);
		}
	}

	// ------------------------------------------------------------------ status

	/** 0 New, 1 Watched (the walkthrough; old saves: finished the guided steps), 2 Trying, 3 Solved, 4 Solved twice, 5 Mastered. */
	public int status(String key)
	{
		Rec r = recs.get(key);
		if (r == null)
		{
			return 0;
		}
		if (r.level >= 3)
		{
			return 5;
		}
		if (r.level == 2)
		{
			return 4;
		}
		if (r.level == 1)
		{
			return 3;
		}
		if (r.submits > 0 || r.runs > 0)
		{
			return 2;
		}
		return r.stepsDone ? 1 : 0;
	}

	public static java.awt.Color statusColor(int s)
	{
		switch (s)
		{
		case 1:
			return Theme.BLUE;
		case 2:
			return Theme.WARN;
		case 3:
			return Theme.GOOD;
		case 4:
			return new java.awt.Color(52, 211, 153);
		case 5:
			return Theme.ACCENT;
		default:
			return Theme.GRAY;
		}
	}

	public int solvedCount()
	{
		int n = 0;
		for (Rec r : recs.values())
		{
			if (r.level > 0)
			{
				n++;
			}
		}
		return n;
	}

	public int masteredCount()
	{
		int n = 0;
		for (Rec r : recs.values())
		{
			if (r.level >= 3)
			{
				n++;
			}
		}
		return n;
	}

	public int dueCount()
	{
		int n = 0;
		for (String k : recs.keySet())
		{
			if (isDue(k))
			{
				n++;
			}
		}
		return n;
	}

	public long todayMs()
	{
		return daily.getOrDefault(today().toString(), 0L);
	}

	public long totalMs()
	{
		long t = 0;
		for (long v : daily.values())
		{
			t += v;
		}
		return t;
	}

	public long msOn(LocalDate d)
	{
		return daily.getOrDefault(d.toString(), 0L);
	}

	// ------------------------------------------------------------------ math time + layout

	/** Time on math screens (lessons, practice, the arcade, mock interviews). */
	public void addMath(long ms)
	{
		if (ms > 0)
		{
			mathDaily.merge(today().toString(), ms, Long::sum);
		}
	}

	public long todayMathMs()
	{
		return mathDaily.getOrDefault(today().toString(), 0L);
	}

	public long totalMathMs()
	{
		long t = 0;
		for (long v : mathDaily.values())
		{
			t += v;
		}
		return t;
	}

	public long todayStudyMs()
	{
		return todayMs() + todayMathMs();
	}

	public long totalStudyMs()
	{
		return totalMs() + totalMathMs();
	}

	/**
	 * Math time wasn't logged before 2.4. Once, estimate it for past days as active time (any screen) minus coding time.
	 * activeByDay uses the same yyyy-mm-dd keys as the coding log.
	 */
	public void backfillMath(Map<String, Long> activeByDay)
	{
		if (mathBackfilled)
		{
			return;
		}
		mathBackfilled = true;
		String now = today().toString();
		for (Map.Entry<String, Long> e : activeByDay.entrySet())
		{
			if (e.getKey().compareTo(now) > 0 || mathDaily.containsKey(e.getKey()))
			{
				continue;
			}
			long est = e.getValue() - daily.getOrDefault(e.getKey(), 0L);
			if (est > 60_000L)
			{
				mathDaily.put(e.getKey(), est);
			}
		}
	}

	public int layout(String name, int fallback)
	{
		return layout.getOrDefault(name, fallback);
	}

	public void setLayout(String name, int value)
	{
		layout.put(name, value);
	}

	/** Days in a row (ending today or yesterday) with at least 10 minutes of practice. */
	public int streak()
	{
		LocalDate d = today();
		if (msOn(d) < 10 * 60_000L)
		{
			d = d.minusDays(1);
		}
		int n = 0;
		while (msOn(d) >= 10 * 60_000L)
		{
			n++;
			d = d.minusDays(1);
		}
		return n;
	}

	public String lastKey()
	{
		return lastKey;
	}

	public int fontSize()
	{
		return fontSize;
	}

	public void setFontSize(int s)
	{
		fontSize = Math.max(11, Math.min(26, s));
	}

	public boolean muted()
	{
		return muted;
	}

	public void setMuted(boolean m)
	{
		muted = m;
	}

	public boolean musicOn()
	{
		return musicOn;
	}

	public void setMusicOn(boolean m)
	{
		musicOn = m;
	}

	// ------------------------------------------------------------------ "next up"

	/** What the Continue button opens. */
	public static final class Next {
		public final Problem problem;
		public final boolean recall;
		public final String reason;

		Next(Problem p, boolean recall, String reason)
		{
			this.problem = p;
			this.recall = recall;
			this.reason = reason;
		}
	}

	public Next next(List<Problem> roadmap)
	{
		Problem last = ProblemBank.get(lastKey);
		if (last != null && rec(last.key).level == 0)
		{
			return new Next(last, false, "Pick up where you left off.");
		}
		Problem due = null;
		int best = Integer.MAX_VALUE;
		for (Problem p : roadmap)
		{
			int d = daysUntilDue(p.key);
			if (d <= 0 && d < best)
			{
				best = d;
				due = p;
			}
		}
		if (due != null)
		{
			return new Next(due, true, best < 0 ? "Review: overdue by " + (-best) + (best == -1 ? " day" : " days") + ". Recall it from a blank editor."
					: "Review due today. Recall it from a blank editor, no hints.");
		}
		for (Problem p : roadmap)
		{
			if (rec(p.key).level == 0)
			{
				return new Next(p, false, p.category.equals(roadmap.get(0).category) && !has(p.key)
						? "Next on your roadmap." : "Next unsolved problem on your roadmap.");
			}
		}
		Problem soonest = roadmap.get(0);
		int s = Integer.MAX_VALUE;
		for (Problem p : roadmap)
		{
			int d = daysUntilDue(p.key);
			if (d < s)
			{
				s = d;
				soonest = p;
			}
		}
		return new Next(soonest, true, "Everything is solved! Early review: due in " + s + (s == 1 ? " day." : " days."));
	}

	// ------------------------------------------------------------------ drafts

	public String draft(String key)
	{
		File f = new File(new File(dir, "drafts"), key + ".java");
		try
		{
			return f.exists() ? new String(Files.readAllBytes(f.toPath()), StandardCharsets.UTF_8) : null;
		}
		catch (IOException e)
		{
			return null;
		}
	}

	public void saveDraft(String key, String code)
	{
		File d = new File(dir, "drafts");
		try
		{
			Files.createDirectories(d.toPath());
			Files.write(new File(d, key + ".java").toPath(), code.getBytes(StandardCharsets.UTF_8));
		}
		catch (IOException e)
		{
			System.err.println("Couldn't save your draft: " + e.getMessage());
		}
	}

	// ------------------------------------------------------------------ saving

	private File file()
	{
		return new File(dir, "progress.properties");
	}

	private void load()
	{
		File f = file();
		if (!f.exists())
		{
			return;
		}
		Properties p = new Properties();
		try (InputStream in = new FileInputStream(f))
		{
			p.load(in);
		}
		catch (IOException e)
		{
			System.err.println("Couldn't read progress: " + e.getMessage());
			return;
		}
		lastKey = p.getProperty("lastKey", "");
		fontSize = Integer.parseInt(p.getProperty("fontSize", "15"));
		muted = Boolean.parseBoolean(p.getProperty("muted", "false"));
		musicOn = Boolean.parseBoolean(p.getProperty("musicOn", "true"));
		mathBackfilled = Boolean.parseBoolean(p.getProperty("mathBackfilled", "false"));
		for (String name : p.stringPropertyNames())
		{
			if (name.startsWith("day."))
			{
				daily.put(name.substring(4), Long.parseLong(p.getProperty(name)));
			}
			else if (name.startsWith("mday."))
			{
				mathDaily.put(name.substring(5), Long.parseLong(p.getProperty(name)));
			}
			else if (name.startsWith("ui."))
			{
				try
				{
					layout.put(name.substring(3), Integer.parseInt(p.getProperty(name).trim()));
				}
				catch (NumberFormatException e)
				{
					// skip a bad line
				}
			}
			else if (name.startsWith("p.") && name.endsWith(".level"))
			{
				String key = name.substring(2, name.length() - 6);
				Rec r = rec(key);
				String b = "p." + key + ".";
				r.level = Integer.parseInt(p.getProperty(b + "level", "0"));
				r.stepsDone = Boolean.parseBoolean(p.getProperty(b + "steps", "false"));
				r.stepMisses = Integer.parseInt(p.getProperty(b + "stepMisses", "0"));
				r.hintsUsed = Integer.parseInt(p.getProperty(b + "hints", "0"));
				r.runs = Integer.parseInt(p.getProperty(b + "runs", "0"));
				r.submits = Integer.parseInt(p.getProperty(b + "submits", "0"));
				r.fails = Integer.parseInt(p.getProperty(b + "fails", "0"));
				r.lastSolved = p.getProperty(b + "lastSolved", "");
				r.due = p.getProperty(b + "due", "");
				r.timeMs = Long.parseLong(p.getProperty(b + "time", "0"));
				r.flagged = Boolean.parseBoolean(p.getProperty(b + "flag", "false"));
				r.revealed = Boolean.parseBoolean(p.getProperty(b + "revealed", "false"));
				r.bestBigMs = Long.parseLong(p.getProperty(b + "bestBig", "-1"));
				r.opened = Boolean.parseBoolean(p.getProperty(b + "opened", "false"));
			}
		}
	}

	public synchronized void save()
	{
		Properties p = new Properties();
		p.setProperty("lastKey", lastKey == null ? "" : lastKey);
		p.setProperty("fontSize", String.valueOf(fontSize));
		p.setProperty("muted", String.valueOf(muted));
		p.setProperty("musicOn", String.valueOf(musicOn));
		for (Map.Entry<String, Long> e : daily.entrySet())
		{
			p.setProperty("day." + e.getKey(), String.valueOf(e.getValue()));
		}
		for (Map.Entry<String, Long> e : mathDaily.entrySet())
		{
			p.setProperty("mday." + e.getKey(), String.valueOf(e.getValue()));
		}
		p.setProperty("mathBackfilled", String.valueOf(mathBackfilled));
		for (Map.Entry<String, Integer> e : layout.entrySet())
		{
			p.setProperty("ui." + e.getKey(), String.valueOf(e.getValue()));
		}
		for (Map.Entry<String, Rec> e : recs.entrySet())
		{
			Rec r = e.getValue();
			String b = "p." + e.getKey() + ".";
			p.setProperty(b + "level", String.valueOf(r.level));
			p.setProperty(b + "steps", String.valueOf(r.stepsDone));
			p.setProperty(b + "stepMisses", String.valueOf(r.stepMisses));
			p.setProperty(b + "hints", String.valueOf(r.hintsUsed));
			p.setProperty(b + "runs", String.valueOf(r.runs));
			p.setProperty(b + "submits", String.valueOf(r.submits));
			p.setProperty(b + "fails", String.valueOf(r.fails));
			p.setProperty(b + "lastSolved", r.lastSolved);
			p.setProperty(b + "due", r.due);
			p.setProperty(b + "time", String.valueOf(r.timeMs));
			p.setProperty(b + "flag", String.valueOf(r.flagged));
			p.setProperty(b + "revealed", String.valueOf(r.revealed));
			p.setProperty(b + "bestBig", String.valueOf(r.bestBigMs));
			p.setProperty(b + "opened", String.valueOf(r.opened));
		}
		try
		{
			Files.createDirectories(dir.toPath());
			File tmp = new File(dir, "progress.tmp");
			try (OutputStream out = new FileOutputStream(tmp))
			{
				p.store(out, "Road to Quant progress");
			}
			Files.move(tmp.toPath(), file().toPath(), java.nio.file.StandardCopyOption.REPLACE_EXISTING);
		}
		catch (IOException e)
		{
			System.err.println("Couldn't save progress: " + e.getMessage());
		}
	}
}
