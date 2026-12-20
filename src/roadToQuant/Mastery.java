package roadToQuant;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Properties;
import java.util.Set;
import java.util.TreeSet;

/**
 * How well you know each math skill (0 to 100), which topic bosses you've beaten, and your Quick Maths high scores.
 * Saved in ~/.roadtoquant/mastery.properties.
 * <p>
 * A first-try answer with no help moves a skill up the most (+20 early, +10 near the top); a right answer after a
 * miss or help moves it up a little; giving up moves it down a bit. 60+ is solid (the topic boss needs every skill
 * there), 100 is mastered. Speed skills are measured by your best 60-second round against the target.
 * <p>
 * Spaced review: each skill has a review interval (1, 3, 7, 15, 33 … days). Once that many days pass without
 * practice the skill is due, and after that its strength (what the map shows) fades, down to half its score.
 * Answering a due skill right first try restores it and stretches the interval; a miss shortens it and keeps the
 * fade. Quick Maths speed skills don't fade (the arcade keeps them sharp). Bosses stay beaten.
 */
final class Mastery {

	static final int SOLID = 60;
	static final int FIRST = 0;
	static final int HELPED = 1;
	static final int MISSED = 2;

	private final File file;
	/** skill id -> {score, answered, firstTry, best round, last practiced (epoch day), review interval (days)} */
	final Map<String, int[]> skills = new HashMap<>();
	static final int FIELDS = 6;
	/** Days added to the real date (tests move the clock with this). */
	static long clockOffset;
	int reviewsDone;
	/** Lessons finished: skill ids and coding:&lt;pattern&gt; ids. */
	final java.util.Set<String> lessonsSeen = new java.util.LinkedHashSet<>();
	int mocks;
	int mocksPassed;
	int mockBest;
	final Set<String> bosses = new TreeSet<>();
	final Map<String, Integer> quickBest = new HashMap<>();
	int bossesTotal;
	String lastSection = "";

	Mastery(File dir)
	{
		file = new File(dir, "mastery.properties");
		load();
	}

	int[] rec(String skill)
	{
		return skills.computeIfAbsent(skill, k -> new int[FIELDS]);
	}

	static int today()
	{
		return (int) (LocalDate.now().toEpochDay() + clockOffset);
	}

	int score(String skill)
	{
		int[] r = skills.get(skill);
		return r == null ? 0 : r[0];
	}

	/** Records an answer; returns the change in score. */
	int record(Course.Skill s, int outcome)
	{
		boolean wasDue = due(s);
		int faded = strength(s);
		int[] r = rec(s.id);
		if (wasDue && outcome != FIRST)
		{
			r[0] = faded;   // you didn't remember it, so the fade becomes real
		}
		int before = r[0];
		r[1]++;
		if (outcome == FIRST)
		{
			r[2]++;
			r[0] = Math.min(100, r[0] + (r[0] < 40 ? 20 : r[0] < 70 ? 15 : 10));
		}
		else if (outcome == HELPED)
		{
			r[0] = Math.min(100, r[0] + 4);
		}
		else
		{
			r[0] = Math.max(0, r[0] - 8);
		}
		schedule(r, outcome);
		lastSection = s.topic.section.id;
		return r[0] - before;
	}

	/** Moves the review date: a first-try answer on a due (or brand-new) skill stretches the interval, misses shrink it. */
	private static void schedule(int[] r, int outcome)
	{
		int t = today();
		if (outcome == FIRST)
		{
			if (r[4] == 0 || t - r[4] >= Math.max(1, r[5]))
			{
				r[5] = nextInterval(r[5]);
			}
		}
		else
		{
			r[5] = Math.max(1, r[5] / (outcome == HELPED ? 2 : 3));
		}
		r[4] = t;
	}

	static int nextInterval(int iv)
	{
		if (iv < 1)
		{
			return 1;
		}
		if (iv < 3)
		{
			return 3;
		}
		return Math.min(180, (int) Math.round(iv * 2.2));
	}

	// ------------------------------------------------------------------ spaced review

	private static boolean fades(Course.Skill s)
	{
		return s != null && !s.speed();
	}

	/** 1 until the skill is overdue, then down to 0.5 over about two more intervals. */
	double retention(Course.Skill s)
	{
		int[] r = skills.get(s.id);
		if (r == null || r[1] == 0 || r[4] == 0 || !fades(s))
		{
			return 1;
		}
		int iv = Math.max(1, r[5]);
		int over = today() - r[4] - iv;
		if (over <= 0)
		{
			return 1;
		}
		return Math.max(0.5, 1 - 0.5 * over / (2.0 * iv + 2));
	}

	/** The score after fading: what the map shows. */
	int strength(Course.Skill s)
	{
		return (int) Math.round(score(s.id) * retention(s));
	}

	/** Practiced before, has something to lose, and its interval has passed. */
	boolean due(Course.Skill s)
	{
		int[] r = skills.get(s.id);
		return r != null && fades(s) && r[0] > 0 && r[1] > 0 && r[4] > 0 && today() - r[4] >= Math.max(1, r[5]);
	}

	int interval(Course.Skill s)
	{
		int[] r = skills.get(s.id);
		return r == null ? 0 : r[5];
	}

	/** Every due skill, most overdue (relative to its interval) first. */
	List<Course.Skill> dueSkills()
	{
		List<Course.Skill> out = new ArrayList<>();
		for (Course.Skill s : Course.allSkills())
		{
			if (due(s))
			{
				out.add(s);
			}
		}
		out.sort((a, b) -> Double.compare(overdue(b), overdue(a)));
		return out;
	}

	private double overdue(Course.Skill s)
	{
		int[] r = skills.get(s.id);
		return (today() - r[4]) / (double) Math.max(1, r[5]);
	}

	/** A finished 60-second round on a speed skill; returns the change in score. */
	int speedRound(Course.Skill s, int correct)
	{
		int[] r = rec(s.id);
		int before = r[0];
		r[1] += correct;
		r[3] = Math.max(r[3], correct);
		r[0] = Math.max(r[0], Math.min(100, (int) Math.round(r[3] * 100.0 / s.speedTarget)));
		lastSection = s.topic.section.id;
		return r[0] - before;
	}

	/**
	 * You've learned it: answered right at least once (a speed skill: a round with at least one right). Mixed practice
	 * (topic review, mock interviews) only uses skills you've learned.
	 */
	boolean learned(Course.Skill s)
	{
		int[] r = skills.get(s.id);
		if (r == null)
		{
			return false;
		}
		return s.speed() ? r[3] > 0 : r[0] > 0 && r[1] > 0;
	}

	int learnedCount(Course.Topic t)
	{
		int n = 0;
		for (Course.Skill s : t.skills)
		{
			n += learned(s) ? 1 : 0;
		}
		return n;
	}

	int answered(String skill)
	{
		int[] r = skills.get(skill);
		return r == null ? 0 : r[1];
	}

	int best(String skill)
	{
		int[] r = skills.get(skill);
		return r == null ? 0 : r[3];
	}

	// ------------------------------------------------------------------ topics

	/** 0..1: the average skill score. */
	double topicProgress(Course.Topic t)
	{
		if (t.skills.isEmpty())
		{
			return 0;
		}
		double sum = 0;
		for (Course.Skill s : t.skills)
		{
			sum += strength(s);
		}
		return sum / (100.0 * t.skills.size());
	}

	boolean started(Course.Topic t)
	{
		for (Course.Skill s : t.skills)
		{
			int[] r = skills.get(s.id);
			if (r != null && (r[0] > 0 || r[1] > 0))
			{
				return true;
			}
		}
		return false;
	}

	boolean bossBeaten(Course.Topic t)
	{
		return bosses.contains(t.id);
	}

	/** Every skill is solid (60+). */
	boolean bossReady(Course.Topic t)
	{
		for (Course.Skill s : t.skills)
		{
			if (score(s.id) < SOLID)
			{
				return false;
			}
		}
		return true;
	}

	/** No parents, every parent's boss beaten, or you've already started it. */
	boolean unlocked(Course.Topic t)
	{
		if (started(t))
		{
			return true;
		}
		for (String p : t.parents)
		{
			if (!bosses.contains(p))
			{
				return false;
			}
		}
		return true;
	}

	/** "", "Bronze" (boss beaten), "Silver" (+ every skill 80+), "Gold" (+ every skill mastered). */
	String tier(Course.Topic t)
	{
		if (!bossBeaten(t))
		{
			return "";
		}
		int min = 100;
		for (Course.Skill s : t.skills)
		{
			min = Math.min(min, score(s.id));
		}
		return min >= 100 ? "Gold" : min >= 80 ? "Silver" : "Bronze";
	}

	void beatBoss(Course.Topic t)
	{
		if (bosses.add(t.id))
		{
			bossesTotal++;
		}
	}

	/** The skill to practice next in a topic: a due one if any, else the weakest (ties: first). */
	Course.Skill next(Course.Topic t)
	{
		for (Course.Skill s : t.skills)
		{
			if (due(s))
			{
				return s;
			}
		}
		Course.Skill pick = null;
		for (Course.Skill s : t.skills)
		{
			if (pick == null || strength(s) < strength(pick))
			{
				pick = s;
			}
		}
		return pick;
	}

	/** The topic to work on next in a section: the first unlocked one whose boss isn't beaten (else the weakest). */
	Course.Topic nextTopic(Course.Section sec)
	{
		for (Course.Topic t : sec.topics)
		{
			if (unlocked(t) && !bossBeaten(t))
			{
				return t;
			}
		}
		Course.Topic weak = null;
		for (Course.Topic t : sec.topics)
		{
			if (weak == null || topicProgress(t) < topicProgress(weak))
			{
				weak = t;
			}
		}
		return weak;
	}

	// ------------------------------------------------------------------ sections and tracks

	/** 0..1 for a section: skills count 80%, bosses 20%. Coding uses your Blind 75 progress. */
	double sectionProgress(Course.Section sec, Progress progress)
	{
		if (sec.coding)
		{
			double sum = 0;
			for (Problem p : ProblemBank.all())
			{
				int lv = progress.rec(p.key).level;
				sum += lv >= 3 ? 1 : lv == 2 ? 0.8 : lv == 1 ? 0.5 : 0;
			}
			return sum / Math.max(1, ProblemBank.all().size());
		}
		if (sec.topics.isEmpty())
		{
			return 0;
		}
		double sum = 0;
		for (Course.Topic t : sec.topics)
		{
			sum += topicProgress(t) * 0.8 + (bossBeaten(t) ? 0.2 : 0);
		}
		return sum / sec.topics.size();
	}

	int bossesBeaten(Course.Section sec)
	{
		int n = 0;
		for (Course.Topic t : sec.topics)
		{
			n += bossBeaten(t) ? 1 : 0;
		}
		return n;
	}

	double trackReadiness(int track, Progress progress)
	{
		double sum = 0;
		for (int k = 0; k < Course.TRACK_SECTIONS[track].length; k++)
		{
			Course.Section s = Course.section(Course.TRACK_SECTIONS[track][k]);
			sum += Course.TRACK_WEIGHTS[track][k] * sectionProgress(s, progress);
		}
		return sum;
	}

	int masteredCount()
	{
		int n = 0;
		for (int[] r : skills.values())
		{
			n += r[0] >= 100 ? 1 : 0;
		}
		return n;
	}

	// ------------------------------------------------------------------ saving

	private void load()
	{
		if (!file.exists())
		{
			return;
		}
		Properties p = new Properties();
		try (FileInputStream in = new FileInputStream(file))
		{
			p.load(in);
		}
		catch (Exception e)
		{
			return;
		}
		for (String k : p.stringPropertyNames())
		{
			String v = p.getProperty(k);
			try
			{
				if (k.startsWith("skill."))
				{
					String[] parts = v.split(",");
					int[] r = new int[FIELDS];
					for (int i = 0; i < Math.min(FIELDS, parts.length); i++)
					{
						r[i] = Integer.parseInt(parts[i].trim());
					}
					if (r[1] > 0 && r[4] == 0)
					{
						// saved before spaced review: start the clock today, with an interval that fits the score
						r[4] = today();
						r[5] = r[0] >= 80 ? 7 : r[0] >= SOLID ? 3 : 1;
					}
					skills.put(k.substring(6), r);
				}
				else if (k.startsWith("quick."))
				{
					quickBest.put(k.substring(6), Integer.parseInt(v.trim()));
				}
			}
			catch (NumberFormatException e)
			{
				// skip a bad line
			}
		}
		for (String b : p.getProperty("bosses", "").split(","))
		{
			if (!b.trim().isEmpty())
			{
				bosses.add(b.trim());
			}
		}
		bossesTotal = bosses.size();
		lastSection = p.getProperty("lastSection", "");
		reviewsDone = num(p, "reviewsDone");
		for (String id : p.getProperty("lessons", "").split("\\|"))
		{
			if (!id.trim().isEmpty())
			{
				lessonsSeen.add(id.trim());
			}
		}
		mocks = num(p, "mocks");
		mocksPassed = num(p, "mocksPassed");
		mockBest = num(p, "mockBest");
	}

	private static int num(Properties p, String k)
	{
		try
		{
			return Integer.parseInt(p.getProperty(k, "0").trim());
		}
		catch (NumberFormatException e)
		{
			return 0;
		}
	}

	void save()
	{
		Properties p = new Properties();
		for (Map.Entry<String, int[]> e : skills.entrySet())
		{
			int[] r = e.getValue();
			if (r[0] == 0 && r[1] == 0 && r[3] == 0)
			{
				continue;   // never touched
			}
			p.setProperty("skill." + e.getKey(), r[0] + "," + r[1] + "," + r[2] + "," + r[3] + "," + r[4] + "," + r[5]);
		}
		for (Map.Entry<String, Integer> e : quickBest.entrySet())
		{
			p.setProperty("quick." + e.getKey(), String.valueOf(e.getValue()));
		}
		p.setProperty("bosses", String.join(",", bosses));
		p.setProperty("lastSection", lastSection);
		p.setProperty("reviewsDone", String.valueOf(reviewsDone));
		p.setProperty("lessons", String.join("|", lessonsSeen));
		p.setProperty("mocks", String.valueOf(mocks));
		p.setProperty("mocksPassed", String.valueOf(mocksPassed));
		p.setProperty("mockBest", String.valueOf(mockBest));
		try
		{
			file.getParentFile().mkdirs();
			try (FileOutputStream out = new FileOutputStream(file))
			{
				p.store(out, "Road to Quant skill mastery");
			}
		}
		catch (Exception e)
		{
			// try again on the next save
		}
	}
}
