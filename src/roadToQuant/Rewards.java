package roadToQuant;

import java.awt.Color;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.nio.file.Files;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Properties;
import java.util.Random;
import java.util.Set;
import java.util.TreeMap;
import java.util.function.Predicate;

/**
 * The game layer: XP, levels, ranks, combos, surprise drops, daily goal + streak, badges, records, themes.
 *
 * The rule behind every number: rewards come from learning (first-try answers, solving, clean recalls,
 * spaced reviews), never from time spent clicking. Big payouts are unpredictable (variable rewards are the
 * strongest motivator there is), but the base is always earned.
 * Saved in ~/.roadtoquant/rewards.properties.
 */
public final class Rewards {

	public static final int DAILY_GOAL = 250;
	public static final String[] RANKS = { "Applicant", "Intern", "Analyst", "Junior Quant", "Quant", "Senior Quant", "Portfolio Manager", "Partner" };
	private static final int[] RANK_START = { 1, 4, 8, 12, 16, 21, 26, 32 };
	private static final Color[] RANK_COLORS = { new Color(150, 160, 175), new Color(205, 127, 70), new Color(200, 210, 225), new Color(250, 204, 21),
			new Color(94, 234, 212), new Color(125, 180, 255), new Color(192, 132, 252), new Color(251, 113, 133) };

	/** Reel outcomes and their odds (percent). */
	static final double[] REEL = { 1, 1.5, 2, 3, 5 };
	static final int[] REEL_ODDS = { 40, 30, 18, 9, 3 };

	public static final String[] THEMES = { "Midnight", "Nebula", "Ocean", "Synthwave", "Aurora", "Gold Rush" };
	static final int[] THEME_LEVEL = { 1, 5, 10, 15, 20, 25 };

	// ------------------------------------------------------------------ saved state
	long xp;
	final TreeMap<String, Integer> dayXp = new TreeMap<>();
	final TreeMap<String, Long> dayActive = new TreeMap<>();
	int streak;
	String lastGoalDay = "";
	int bestStreak;
	int freezes;
	boolean lucky;
	final LinkedHashMap<String, String> badges = new LinkedHashMap<>();   // id -> date earned
	int bestDrillStreak;
	private boolean drillRecordShown;
	int bestCombo;
	int bestDayXp;
	final Map<String, Long> fastest = new HashMap<>();
	int accepts;
	int cleanRecalls;
	int noHintAccepts;
	int firstTryAccepts;
	int jackpots;
	int drillCorrect;
	int predictRight;
	final Map<String, Integer> blitzBest = new HashMap<>();
	int blitzGames;
	/** Speedrun personal bests per problem: {first Run, examples pass, Accepted} in active ms (-1 = not hit). */
	final Map<String, long[]> splits = new HashMap<>();
	int ghostWins;
	final java.util.Set<String> bosses = new java.util.TreeSet<>();
	final java.util.Set<String> watched = new java.util.TreeSet<>();
	int hardAccepts;
	int mathFirst;
	boolean speedDemon;
	final Set<String> themes = new LinkedHashSet<>();
	String theme = "Midnight";
	/** The math side's skill scores and bosses (set by App). */
	Mastery mastery;
	String finaleDay = "";

	// ------------------------------------------------------------------ session state
	int combo;
	int drillStreak;
	long sessionActive;
	long sinceBreak;

	private final File file;
	private final Progress progress;
	private final Random rng;

	public Rewards(File dir, Progress progress, Random rng)
	{
		this.file = new File(dir, "rewards.properties");
		this.progress = progress;
		this.rng = rng;
		themes.add("Midnight");
		load();
	}

	// ------------------------------------------------------------------ levels and ranks

	/** XP needed to go from level L to L + 1. */
	static long span(int level)
	{
		return 200 + 40L * (level - 1);
	}

	/** Total XP at the start of a level. */
	static long startOf(int level)
	{
		long t = 0;
		for (int k = 1; k < level; k++)
		{
			t += span(k);
		}
		return t;
	}

	static int levelFor(long xp)
	{
		int L = 1;
		long need = span(1);
		long left = xp;
		while (left >= need)
		{
			left -= need;
			L++;
			need = span(L);
		}
		return L;
	}

	public int level()
	{
		return levelFor(xp);
	}

	public long xpInto()
	{
		return xp - startOf(level());
	}

	public long xpSpan()
	{
		return span(level());
	}

	static int rankFor(int level)
	{
		int r = 0;
		for (int i = 0; i < RANK_START.length; i++)
		{
			if (level >= RANK_START[i])
			{
				r = i;
			}
		}
		return r;
	}

	public int rank()
	{
		return rankFor(level());
	}

	public String rankName()
	{
		return RANKS[rank()];
	}

	public static Color rankColor(int r)
	{
		return RANK_COLORS[Math.max(0, Math.min(RANK_COLORS.length - 1, r))];
	}

	/** Level where the next rank starts (or -1 at the top). */
	public int nextRankLevel()
	{
		int r = rank();
		return r + 1 < RANK_START.length ? RANK_START[r + 1] : -1;
	}

	// ------------------------------------------------------------------ daily goal and streak

	private String today()
	{
		return progress.today().toString();
	}

	public int todayXp()
	{
		return dayXp.getOrDefault(today(), 0);
	}

	public boolean goalMet()
	{
		return todayXp() >= DAILY_GOAL;
	}

	/** The streak as it stands now (days with the daily goal met in a row). */
	public int streakNow()
	{
		if (lastGoalDay.isEmpty() || streak == 0)
		{
			return 0;
		}
		long gap = ChronoUnit.DAYS.between(LocalDate.parse(lastGoalDay), progress.today());
		if (gap <= 1)
		{
			return streak;
		}
		return gap - 1 <= freezes ? streak : 0;   // missed days get covered by freezes when you next hit the goal
	}

	/** True when a streak is alive but today's goal isn't met yet. */
	public boolean streakAtRisk()
	{
		return streakNow() > 0 && !goalMet();
	}

	public int freezes()
	{
		return freezes;
	}

	public long todayActive()
	{
		return dayActive.getOrDefault(today(), 0L);
	}

	// ------------------------------------------------------------------ combos

	public static double comboMult(int combo)
	{
		if (combo >= 10)
		{
			return 3;
		}
		if (combo >= 6)
		{
			return 2;
		}
		if (combo >= 3)
		{
			return 1.5;
		}
		return 1;
	}

	/** combo1..combo5: the sound climbs as the combo grows. */
	public static String comboSound(int combo)
	{
		if (combo >= 15)
		{
			return "combo5";
		}
		if (combo >= 10)
		{
			return "combo4";
		}
		if (combo >= 6)
		{
			return "combo3";
		}
		if (combo >= 3)
		{
			return "combo2";
		}
		return "combo1";
	}

	public int combo()
	{
		return combo;
	}

	void breakCombo()
	{
		combo = 0;
		drillStreak = 0;
		drillRecordShown = false;
	}

	// ------------------------------------------------------------------ awards

	/** Everything one event earned, for the screens to show and play. */
	public static final class Award {
		public final List<String[]> lines = new ArrayList<>();   // {label, "+N"}
		public int base;
		public double mult = 1;
		public boolean reel;
		public int total;
		public int levelBefore;
		public int levelAfter;
		public int rankBefore;
		public int rankAfter;
		public final List<Badge> badges = new ArrayList<>();
		public String loot;
		public final List<String> records = new ArrayList<>();
		public boolean goalJustMet;
		public int streakAfter;
		public boolean usedFreeze;
		public int combo;
		public int bonusDrop;
		public String themeUnlocked;

		public boolean leveledUp()
		{
			return levelAfter > levelBefore;
		}

		public boolean rankedUp()
		{
			return rankAfter > rankBefore;
		}
	}

	private Award start()
	{
		Award a = new Award();
		a.levelBefore = level();
		a.rankBefore = rank();
		return a;
	}

	private void add(int amount)
	{
		xp += amount;
		dayXp.merge(today(), amount, Integer::sum);
	}

	/** Badges, the daily goal, theme unlocks and level / rank changes after any award. */
	private Award finish(Award a)
	{
		int goalBefore = todayXp() - a.total;
		for (Badge b : BADGES)
		{
			if (!badges.containsKey(b.id) && b.test.test(this))
			{
				badges.put(b.id, today());
				a.badges.add(b);
				add(50);
				a.total += 50;
			}
		}
		if (goalBefore < DAILY_GOAL && todayXp() >= DAILY_GOAL)
		{
			a.goalJustMet = true;
			LocalDate t = progress.today();
			long gap = lastGoalDay.isEmpty() ? 99 : ChronoUnit.DAYS.between(LocalDate.parse(lastGoalDay), t);
			if (gap == 1)
			{
				streak++;
			}
			else if (gap >= 2 && gap - 1 <= freezes && streak > 0)
			{
				freezes -= (int) (gap - 1);
				a.usedFreeze = true;
				streak++;
			}
			else if (gap != 0)
			{
				streak = 1;
			}
			lastGoalDay = t.toString();
			bestStreak = Math.max(bestStreak, streak);
			add(100);
			a.total += 100;
			a.lines.add(new String[] { "Daily goal", "+100" });
			for (Badge b : BADGES)   // streak badges can unlock right now
			{
				if (!badges.containsKey(b.id) && b.test.test(this))
				{
					badges.put(b.id, today());
					a.badges.add(b);
					add(50);
					a.total += 50;
				}
			}
		}
		a.streakAfter = streakNow();
		bestDayXp = Math.max(bestDayXp, todayXp());
		a.levelAfter = level();
		a.rankAfter = rank();
		for (int i = 0; i < THEMES.length; i++)
		{
			if (a.levelAfter >= THEME_LEVEL[i] && themes.add(THEMES[i]))
			{
				a.themeUnlocked = THEMES[i];
			}
		}
		a.combo = combo;
		return a;
	}

	/** A math problem finished: Mastery.FIRST (right first try, no help), HELPED, or MISSED (gave up). */
	public Award task(int outcome, int blanks)
	{
		Award a = start();
		if (outcome == Mastery.FIRST)
		{
			combo++;
			bestCombo = Math.max(bestCombo, combo);
			int x = (int) Math.round((8 + 4 * Math.min(3, blanks)) * comboMult(combo));
			a.lines.add(new String[] { combo >= 3 ? "Solved  (combo x" + fmt(comboMult(combo)) + ")" : "Solved", "+" + x });
			a.total = x;
			mathFirst++;
		}
		else if (outcome == Mastery.HELPED)
		{
			combo = 0;
			a.total = 4;
			a.lines.add(new String[] { "Solved", "+4" });
		}
		else
		{
			combo = 0;
			a.total = 1;
			a.lines.add(new String[] { "Reviewed", "+1" });
		}
		add(a.total);
		return finish(a);
	}

	/** A finished speed round (Quick Maths): XP from the score, and a high score per board. */
	public Award speedRound(String board, int score)
	{
		Award a = start();
		int x = Math.max(3, score);
		a.lines.add(new String[] { score + " right", "+" + x });
		a.total = x;
		add(x);
		if (board != null && mastery != null)
		{
			Integer best = mastery.quickBest.get(board);
			if (best == null || score > best)
			{
				if (best != null && best > 0)
				{
					a.records.add("New high score: " + score + " (was " + best + ")");
				}
				mastery.quickBest.put(board, score);
			}
		}
		return finish(a);
	}

	/** A topic boss exam passed. */
	public Award bossExam(String topic, boolean first)
	{
		Award a = start();
		int x = first ? 200 : 40;
		a.lines.add(new String[] { (first ? "Boss beaten: " : "Boss rematch: ") + topic, "+" + x });
		a.total = x;
		add(x);
		return finish(a);
	}

	/** A lesson finished for the first time. */
	public Award lesson()
	{
		Award a = start();
		a.lines.add(new String[] { "Lesson done", "+10" });
		a.total = 10;
		add(10);
		return finish(a);
	}

	/** A finished mock interview: XP per right answer, plus a bonus for passing (70%+). */
	public Award mockInterview(int right, int n, boolean pass)
	{
		Award a = start();
		int x = 10 * right;
		a.lines.add(new String[] { "Mock interview: " + right + " / " + n, "+" + x });
		if (pass)
		{
			a.lines.add(new String[] { "Passed", "+150" });
			x += 150;
		}
		a.total = x;
		add(x);
		return finish(a);
	}

	/** A guided step answered right (firstTry = no wrong pick on it). */
	public Award step(boolean firstTry)
	{
		Award a = start();
		if (firstTry)
		{
			combo++;
			bestCombo = Math.max(bestCombo, combo);
			int x = (int) Math.round(10 * comboMult(combo));
			a.lines.add(new String[] { combo >= 3 ? "Step  (combo x" + fmt(comboMult(combo)) + ")" : "Step", "+" + x });
			a.total = x;
		}
		else
		{
			a.total = 3;
			a.lines.add(new String[] { "Step", "+3" });
		}
		add(a.total);
		return finish(a);
	}

	public Award flawlessSteps()
	{
		Award a = start();
		a.total = 20;
		a.lines.add(new String[] { "Flawless steps", "+20" });
		add(20);
		return finish(a);
	}

	/** All examples passed on Run (once per problem per sitting). */
	public Award examples()
	{
		Award a = start();
		a.total = 10;
		a.lines.add(new String[] { "Examples pass", "+10" });
		add(10);
		return finish(a);
	}

	/** A finished Blitz round. board names the high-score table (mode and pace); null for Practice, which keeps none. */
	public Award blitz(String board, int score, int right, int answered)
	{
		Award a = start();
		blitzGames++;
		int x = board == null ? Math.max(5, Math.min(40, score / 60)) : Math.max(5, score / 25);
		a.lines.add(new String[] { (board == null ? "Blitz practice: " : "Blitz: ") + right + " / " + answered + " right", "+" + x });
		a.total = x;
		if (board == null)
		{
			add(x);
			return finish(a);
		}
		String mode = board;
		Integer best = blitzBest.get(mode);
		if (best == null || score > best)
		{
			if (best != null && best > 0)
			{
				a.records.add("New " + mode + " Blitz high score: " + String.format("%,d", score) + " (was " + String.format("%,d", best) + ")");
			}
			blitzBest.put(mode, score);
		}
		add(x);
		return finish(a);
	}

	int blitzBest(String mode)
	{
		return blitzBest.getOrDefault(mode, 0);
	}

	long[] splits(String key)
	{
		return splits.get(key);
	}

	/** A recall-mode solve with its splits: a new personal best earns XP and a record. Null if it wasn't a PB. */
	public Award speedrun(String key, String title, long[] run)
	{
		long[] pb = splits.get(key);
		if (pb != null && run[2] >= pb[2])
		{
			return null;
		}
		Award a = start();
		int x;
		if (pb == null)
		{
			x = 20;
			a.lines.add(new String[] { "First speedrun PB", "+20" });
		}
		else
		{
			x = 50;
			ghostWins++;
			a.lines.add(new String[] { "Beat your ghost", "+50" });
			a.records.add("New PB on " + title + ": " + Stopwatch.clock(run[2]) + " (was " + Stopwatch.clock(pb[2]) + ")");
		}
		splits.put(key, run.clone());
		a.total = x;
		add(x);
		return finish(a);
	}

	boolean bossDefeated(String topic)
	{
		return bosses.contains(topic);
	}

	/** A pause-and-predict question in a walkthrough. */
	public Award predict(boolean right)
	{
		Award a = start();
		if (right)
		{
			combo++;
			bestCombo = Math.max(bestCombo, combo);
			predictRight++;
			int x = (int) Math.round(8 * comboMult(combo));
			a.lines.add(new String[] { "Prediction", "+" + x });
			a.total = x;
		}
		else
		{
			combo = 0;
			a.total = 2;
			a.lines.add(new String[] { "Prediction", "+2" });
		}
		add(a.total);
		return finish(a);
	}

	/** Finished watching a walkthrough: +15 XP the first time for each problem, null after that. */
	public Award watched(String key)
	{
		if (!watched.add(key))
		{
			return null;
		}
		Award a = start();
		a.total = 15;
		a.lines.add(new String[] { "Walkthrough watched", "+15" });
		add(15);
		return finish(a);
	}

	/** A drill question answered (firstTry = no wrong pick); ms = time to answer. */
	public Award drill(boolean firstTry, long ms)
	{
		Award a = start();
		if (!firstTry)
		{
			a.total = 1;
			add(1);
			return finish(a);
		}
		combo++;
		drillStreak++;
		drillCorrect++;
		bestCombo = Math.max(bestCombo, combo);
		double speed = ms < 6000 ? 1.5 : ms < 12_000 ? 1.2 : 1;
		int x = (int) Math.round(8 * comboMult(combo) * speed);
		a.total = x;
		a.lines.add(new String[] { speed > 1 ? (speed >= 1.5 ? "Lightning!" : "Quick!") : "Correct", "+" + x });
		if (drillStreak > bestDrillStreak)
		{
			if (!drillRecordShown && bestDrillStreak >= 3 && drillStreak == bestDrillStreak + 1)
			{
				a.records.add("New best drill streak: " + drillStreak + " and counting");
				drillRecordShown = true;   // once per run, then it just keeps climbing quietly
			}
			bestDrillStreak = drillStreak;
		}
		if (drillStreak % 10 == 0)
		{
			int[] drops = { 20, 40, 60, 100, 250 };
			int[] odds = { 40, 30, 18, 9, 3 };
			a.bonusDrop = drops[pick(odds)];
			a.total += a.bonusDrop;
			a.lines.add(new String[] { "Streak bonus drop", "+" + a.bonusDrop });
		}
		add(a.total);
		return finish(a);
	}

	/** What happened when a Submit was accepted. */
	public static final class Solve {
		public String difficulty = "Easy";
		public boolean firstTry;
		public boolean noHints;
		public long activeMs;
		public boolean recallLevelUp;
		public int problemLevel;
		public boolean resolve;   // already solved before and not a level-up
		public String key = "";
		public String title = "";
		/** The topic whose boss this problem is (null if it isn't a boss). */
		public String bossTopic;
	}

	public Award accepted(Solve s)
	{
		Award a = start();
		accepts++;
		int base = "Hard".equals(s.difficulty) ? 150 : "Medium".equals(s.difficulty) ? 100 : 60;
		if (s.resolve)
		{
			base /= 2;
			a.lines.add(new String[] { s.difficulty + " re-solve", "+" + base });
		}
		else
		{
			a.lines.add(new String[] { s.difficulty + " solved", "+" + base });
		}
		int sum = base;
		if (s.firstTry)
		{
			firstTryAccepts++;
			int b = base / 2;
			sum += b;
			a.lines.add(new String[] { "First try", "+" + b });
		}
		if (s.noHints)
		{
			noHintAccepts++;
			int b = base / 4;
			sum += b;
			a.lines.add(new String[] { "No hints", "+" + b });
		}
		long par = "Hard".equals(s.difficulty) ? 25 * 60_000L : "Medium".equals(s.difficulty) ? 15 * 60_000L : 8 * 60_000L;
		if (s.activeMs > 0 && s.activeMs < par)
		{
			int b = (int) Math.round(base * 0.3);
			sum += b;
			a.lines.add(new String[] { "Speed bonus", "+" + b });
		}
		if (s.activeMs > 0 && s.activeMs < 5 * 60_000L)
		{
			speedDemon = true;
		}
		if ("Hard".equals(s.difficulty))
		{
			hardAccepts++;
		}
		if (s.recallLevelUp)
		{
			cleanRecalls++;
			int b = s.problemLevel >= 3 ? 250 : 100;
			sum += b;
			a.lines.add(new String[] { s.problemLevel >= 3 ? "Mastered!" : "Clean recall", "+" + b });
		}
		if (s.bossTopic != null && bosses.add(s.bossTopic))
		{
			sum += 200;
			a.lines.add(new String[] { "Boss defeated!", "+200" });
		}
		if (s.activeMs > 0 && !s.key.isEmpty())
		{
			Long best = fastest.get(s.key);
			if (best != null && s.activeMs < best)
			{
				a.records.add("Fastest " + s.title + ": " + Stopwatch.clock(s.activeMs) + " (was " + Stopwatch.clock(best) + ")");
			}
			if (best == null || s.activeMs < best)
			{
				fastest.put(s.key, s.activeMs);
			}
		}
		a.base = sum;
		// the reel: a surprise multiplier on everything earned above
		a.reel = true;
		int idx = pick(REEL_ODDS);
		if (lucky && idx < 2)
		{
			idx = 2 + rng.nextInt(2);
		}
		lucky = false;
		a.mult = REEL[idx];
		if (idx == REEL.length - 1)
		{
			jackpots++;
		}
		a.total = (int) Math.round(sum * a.mult);
		add(a.total);
		// sometimes loot
		if (rng.nextInt(100) < 25)
		{
			List<String> pool = new ArrayList<>();
			if (freezes < 2)
			{
				pool.add("freeze");
				pool.add("freeze");
			}
			List<String> locked = new ArrayList<>();
			for (String t : THEMES)
			{
				if (!themes.contains(t))
				{
					locked.add(t);
				}
			}
			if (!locked.isEmpty())
			{
				pool.add("theme");
			}
			if (!lucky)
			{
				pool.add("lucky");
			}
			if (!pool.isEmpty())
			{
				String l = pool.get(rng.nextInt(pool.size()));
				if (l.equals("freeze"))
				{
					freezes++;
					a.loot = "Streak Freeze";
				}
				else if (l.equals("theme"))
				{
					String t = locked.get(rng.nextInt(locked.size()));
					themes.add(t);
					a.loot = "Editor theme: " + t;
				}
				else
				{
					lucky = true;
					a.loot = "Lucky Charm (next reel lands x2 or better)";
				}
			}
		}
		return finish(a);
	}

	int pick(int[] odds)
	{
		int total = 0;
		for (int o : odds)
		{
			total += o;
		}
		int r = rng.nextInt(total);
		for (int i = 0; i < odds.length; i++)
		{
			r -= odds[i];
			if (r < 0)
			{
				return i;
			}
		}
		return 0;
	}

	static String fmt(double d)
	{
		return d == Math.floor(d) ? String.valueOf((int) d) : String.valueOf(d);
	}

	// ------------------------------------------------------------------ breaks (study science)

	public static final long BREAK_EVERY = 50 * 60_000L;
	public static final long RESET_AFTER_IDLE = 10 * 60_000L;
	public static final long FINALE_AFTER = 3 * 60 * 60_000L;

	/**
	 * Called every tick with the time since the last tick that counted as active.
	 *
	 * @return "break" for a micro-break nudge, "finale" at 3 hours today, or null
	 */
	String activeTick(long dt, long idleMs)
	{
		if (idleMs >= RESET_AFTER_IDLE)
		{
			sinceBreak = 0;   // a real break happened
			return null;
		}
		if (dt <= 0)
		{
			return null;
		}
		sessionActive += dt;
		sinceBreak += dt;
		dayActive.merge(today(), dt, Long::sum);
		if (todayActive() >= FINALE_AFTER && !finaleDay.equals(today()))
		{
			finaleDay = today();
			sinceBreak = 0;
			return "finale";
		}
		if (sinceBreak >= BREAK_EVERY)
		{
			sinceBreak = 0;
			return "break";
		}
		return null;
	}

	// ------------------------------------------------------------------ badges

	/** A badge: an achievement with a name, a line about it, and a check. */
	public static final class Badge {
		public final String id;
		public final String name;
		public final String desc;
		final Predicate<Rewards> test;

		Badge(String id, String name, String desc, Predicate<Rewards> test)
		{
			this.id = id;
			this.name = name;
			this.desc = desc;
			this.test = test;
		}
	}

	public static final List<Badge> BADGES = new ArrayList<>();

	static
	{
		b("first", "First Blood", "Solve your first problem", r -> r.accepts >= 1);
		b("ten", "Double Digits", "Solve 10 different problems", r -> r.progress.solvedCount() >= 10);
		b("quarter", "Quarter Way", "Solve 25 different problems", r -> r.progress.solvedCount() >= 25);
		b("half", "Halfway There", "Solve 38 different problems", r -> r.progress.solvedCount() >= 38);
		b("all", "Blind 75 Complete", "Solve all 75", r -> r.progress.solvedCount() >= 75);
		b("hard", "Hard Mode", "Solve a Hard problem", r -> r.hardAccepts >= 1);
		b("sniper", "Sniper", "10 Accepted on the first Submit", r -> r.firstTryAccepts >= 10);
		b("nohints", "No Training Wheels", "10 Accepted with no hints", r -> r.noHintAccepts >= 10);
		b("speed", "Speed Demon", "Accepted in under 5 minutes", r -> r.speedDemon);
		b("recall1", "Memory Lane", "Your first clean recall", r -> r.cleanRecalls >= 1);
		b("recall10", "Recall Machine", "10 clean recalls", r -> r.cleanRecalls >= 10);
		b("master1", "Locked In", "Master a problem", r -> r.progress.masteredCount() >= 1);
		b("master10", "Ten Locked", "Master 10 problems", r -> r.progress.masteredCount() >= 10);
		b("master75", "Blind 75 Grandmaster", "Master all 75", r -> r.progress.masteredCount() >= 75);
		b("combo10", "On Fire", "Reach a 10 combo", r -> r.bestCombo >= 10);
		b("drill25", "Pattern Spotter", "25 drill answers in a row", r -> r.bestDrillStreak >= 25);
		b("drill100", "Pattern Machine", "100 drill answers right", r -> r.drillCorrect >= 100);
		b("predict25", "Mind Reader", "25 predictions right in walkthroughs", r -> r.predictRight >= 25);
		b("watch10", "Film Study", "Watch 10 walkthroughs to the end", r -> r.watched.size() >= 10);
		b("blitz2500", "Blitz 2,500", "Score 2,500 in one Blitz round", r -> r.maxBlitz() >= 2500);
		b("blitz6000", "Blitz 6,000", "Score 6,000 in one Blitz round", r -> r.maxBlitz() >= 6000);
		b("ghost1", "Ghostbuster", "Beat your own speedrun ghost", r -> r.ghostWins >= 1);
		b("ghost10", "Speedrunner", "Beat your ghost 10 times", r -> r.ghostWins >= 10);
		b("boss1", "Boss Slayer", "Defeat a topic boss", r -> r.bosses.size() >= 1);
		b("boss17", "Final Boss", "Defeat all 17 topic bosses", r -> r.bosses.size() >= 17);
		b("goal", "Daily Done", "Hit your daily goal", r -> !r.lastGoalDay.isEmpty());
		b("math1", "Mathlete", "Solve a math problem first try", r -> r.mathFirst >= 1);
		b("math100", "Problem Set", "100 math problems first try", r -> r.mathFirst >= 100);
		b("math500", "Quant Brain", "500 math problems first try", r -> r.mathFirst >= 500);
		b("mboss1", "Topic Slayer", "Beat a math topic boss", r -> r.mastery != null && r.mastery.bossesTotal >= 1);
		b("mboss10", "Ten Down", "Beat 10 math topic bosses", r -> r.mastery != null && r.mastery.bossesTotal >= 10);
		b("skill1", "Nailed It", "Master a skill (100%)", r -> r.mastery != null && r.mastery.masteredCount() >= 1);
		b("skill25", "Toolbox", "Master 25 skills", r -> r.mastery != null && r.mastery.masteredCount() >= 25);
		b("lesson25", "Studious", "Finish 25 lessons", r -> r.mastery != null && r.mastery.lessonsSeen.size() >= 25);
		b("lesson100", "Professor", "Finish 100 lessons", r -> r.mastery != null && r.mastery.lessonsSeen.size() >= 100);
		b("review50", "Still Sharp", "Remember 50 due reviews first try", r -> r.mastery != null && r.mastery.reviewsDone >= 50);
		b("mock1", "Callback", "Pass a mock interview (70%+)", r -> r.mastery != null && r.mastery.mocksPassed >= 1);
		b("mock90", "Offer Letter", "Score 90%+ in a mock interview", r -> r.mastery != null && r.mastery.mockBest >= 90);
		b("zeta40", "Quick Hands", "Score 40 in the 2-minute arcade", r -> r.mastery != null && r.mastery.quickBest.getOrDefault("zetamac", 0) >= 40);
		b("zeta60", "Human Calculator", "Score 60 in the 2-minute arcade", r -> r.mastery != null && r.mastery.quickBest.getOrDefault("zetamac", 0) >= 60);
		b("trader50", "Floor Ready", "Get 50 right in the 8-minute trader test", r -> r.mastery != null && r.mastery.quickBest.getOrDefault("trader", 0) >= 50);
		b("streak3", "Flame On", "3-day streak", r -> r.bestStreak >= 3);
		b("streak7", "Week Warrior", "7-day streak", r -> r.bestStreak >= 7);
		b("streak14", "Unstoppable", "14-day streak", r -> r.bestStreak >= 14);
		b("jackpot", "Jackpot!", "Hit the x5 reel", r -> r.jackpots >= 1);
		b("level10", "Double-Digit Level", "Reach level 10", r -> r.level() >= 10);
		for (String cat : ProblemBank.CATEGORIES)
		{
			b("cat:" + cat, cat + " Cleared", "Solve every " + cat + " problem", r -> {
				List<Problem> ps = ProblemBank.inCategory(cat);
				if (ps.isEmpty())
				{
					return false;
				}
				for (Problem p : ps)
				{
					if (r.progress.rec(p.key).level == 0)
					{
						return false;
					}
				}
				return true;
			});
		}
	}

	private static void b(String id, String name, String desc, Predicate<Rewards> t)
	{
		BADGES.add(new Badge(id, name, desc, t));
	}

	int maxBlitz()
	{
		int m = 0;
		for (int v : blitzBest.values())
		{
			m = Math.max(m, v);
		}
		return m;
	}

	public boolean has(String badgeId)
	{
		return badges.containsKey(badgeId);
	}

	// ------------------------------------------------------------------ themes

	public boolean themeUnlocked(String t)
	{
		return themes.contains(t);
	}

	public String theme()
	{
		return theme;
	}

	public void setTheme(String t)
	{
		if (themes.contains(t))
		{
			theme = t;
			Theme.applyCosmetic(t);
		}
	}

	// ------------------------------------------------------------------ saving

	private void load()
	{
		if (!file.exists())
		{
			return;
		}
		Properties p = new Properties();
		try (InputStream in = new FileInputStream(file))
		{
			p.load(in);
		}
		catch (IOException e)
		{
			System.err.println("Couldn't read rewards: " + e.getMessage());
			return;
		}
		xp = Long.parseLong(p.getProperty("xp", "0"));
		streak = Integer.parseInt(p.getProperty("streak", "0"));
		lastGoalDay = p.getProperty("lastGoalDay", "");
		bestStreak = Integer.parseInt(p.getProperty("bestStreak", "0"));
		freezes = Integer.parseInt(p.getProperty("freezes", "0"));
		lucky = Boolean.parseBoolean(p.getProperty("lucky", "false"));
		bestDrillStreak = Integer.parseInt(p.getProperty("bestDrillStreak", "0"));
		bestCombo = Integer.parseInt(p.getProperty("bestCombo", "0"));
		bestDayXp = Integer.parseInt(p.getProperty("bestDayXp", "0"));
		accepts = Integer.parseInt(p.getProperty("accepts", "0"));
		cleanRecalls = Integer.parseInt(p.getProperty("cleanRecalls", "0"));
		noHintAccepts = Integer.parseInt(p.getProperty("noHintAccepts", "0"));
		firstTryAccepts = Integer.parseInt(p.getProperty("firstTryAccepts", "0"));
		jackpots = Integer.parseInt(p.getProperty("jackpots", "0"));
		drillCorrect = Integer.parseInt(p.getProperty("drillCorrect", "0"));
		predictRight = Integer.parseInt(p.getProperty("predictRight", "0"));
		blitzGames = Integer.parseInt(p.getProperty("blitzGames", "0"));
		ghostWins = Integer.parseInt(p.getProperty("ghostWins", "0"));
		mathFirst = Integer.parseInt(p.getProperty("mathFirst", "0"));
		bosses.clear();
		for (String b : p.getProperty("bosses", "").split(","))
		{
			if (!b.isBlank())
			{
				bosses.add(b.trim());
			}
		}
		watched.clear();
		for (String w : p.getProperty("watched", "").split(","))
		{
			if (!w.isBlank())
			{
				watched.add(w.trim());
			}
		}
		hardAccepts = Integer.parseInt(p.getProperty("hardAccepts", "0"));
		speedDemon = Boolean.parseBoolean(p.getProperty("speedDemon", "false"));
		theme = p.getProperty("theme", "Midnight");
		finaleDay = p.getProperty("finaleDay", "");
		for (String t : p.getProperty("themes", "Midnight").split(","))
		{
			if (!t.isBlank())
			{
				themes.add(t.trim());
			}
		}
		for (String name : p.stringPropertyNames())
		{
			if (name.startsWith("dayXp."))
			{
				dayXp.put(name.substring(6), Integer.parseInt(p.getProperty(name)));
			}
			else if (name.startsWith("dayActive."))
			{
				dayActive.put(name.substring(10), Long.parseLong(p.getProperty(name)));
			}
			else if (name.startsWith("badge."))
			{
				badges.put(name.substring(6), p.getProperty(name));
			}
			else if (name.startsWith("fastest."))
			{
				fastest.put(name.substring(8), Long.parseLong(p.getProperty(name)));
			}
			else if (name.startsWith("blitzBest."))
			{
				blitzBest.put(name.substring(10), Integer.parseInt(p.getProperty(name)));
			}
			else if (name.startsWith("split."))
			{
				String[] v = p.getProperty(name).split(",");
				if (v.length == 3)
				{
					splits.put(name.substring(6), new long[] { Long.parseLong(v[0]), Long.parseLong(v[1]), Long.parseLong(v[2]) });
				}
			}
		}
	}

	public synchronized void save()
	{
		Properties p = new Properties();
		p.setProperty("xp", String.valueOf(xp));
		p.setProperty("mathFirst", String.valueOf(mathFirst));
		p.setProperty("streak", String.valueOf(streak));
		p.setProperty("lastGoalDay", lastGoalDay);
		p.setProperty("bestStreak", String.valueOf(bestStreak));
		p.setProperty("freezes", String.valueOf(freezes));
		p.setProperty("lucky", String.valueOf(lucky));
		p.setProperty("bestDrillStreak", String.valueOf(bestDrillStreak));
		p.setProperty("bestCombo", String.valueOf(bestCombo));
		p.setProperty("bestDayXp", String.valueOf(bestDayXp));
		p.setProperty("accepts", String.valueOf(accepts));
		p.setProperty("cleanRecalls", String.valueOf(cleanRecalls));
		p.setProperty("noHintAccepts", String.valueOf(noHintAccepts));
		p.setProperty("firstTryAccepts", String.valueOf(firstTryAccepts));
		p.setProperty("jackpots", String.valueOf(jackpots));
		p.setProperty("drillCorrect", String.valueOf(drillCorrect));
		p.setProperty("predictRight", String.valueOf(predictRight));
		p.setProperty("blitzGames", String.valueOf(blitzGames));
		p.setProperty("ghostWins", String.valueOf(ghostWins));
		p.setProperty("bosses", String.join(",", bosses));
		for (Map.Entry<String, Integer> e : blitzBest.entrySet())
		{
			p.setProperty("blitzBest." + e.getKey(), String.valueOf(e.getValue()));
		}
		for (Map.Entry<String, long[]> e : splits.entrySet())
		{
			long[] v = e.getValue();
			p.setProperty("split." + e.getKey(), v[0] + "," + v[1] + "," + v[2]);
		}
		p.setProperty("watched", String.join(",", watched));
		p.setProperty("hardAccepts", String.valueOf(hardAccepts));
		p.setProperty("speedDemon", String.valueOf(speedDemon));
		p.setProperty("theme", theme);
		p.setProperty("finaleDay", finaleDay);
		p.setProperty("themes", String.join(",", themes));
		for (Map.Entry<String, Integer> e : dayXp.entrySet())
		{
			p.setProperty("dayXp." + e.getKey(), String.valueOf(e.getValue()));
		}
		for (Map.Entry<String, Long> e : dayActive.entrySet())
		{
			p.setProperty("dayActive." + e.getKey(), String.valueOf(e.getValue()));
		}
		for (Map.Entry<String, String> e : badges.entrySet())
		{
			p.setProperty("badge." + e.getKey(), e.getValue());
		}
		for (Map.Entry<String, Long> e : fastest.entrySet())
		{
			p.setProperty("fastest." + e.getKey(), String.valueOf(e.getValue()));
		}
		try
		{
			Files.createDirectories(file.getParentFile().toPath());
			File tmp = new File(file.getParentFile(), "rewards.tmp");
			try (OutputStream out = new FileOutputStream(tmp))
			{
				p.store(out, "Road to Quant rewards");
			}
			Files.move(tmp.toPath(), file.toPath(), java.nio.file.StandardCopyOption.REPLACE_EXISTING);
		}
		catch (IOException e)
		{
			System.err.println("Couldn't save rewards: " + e.getMessage());
		}
	}
}
