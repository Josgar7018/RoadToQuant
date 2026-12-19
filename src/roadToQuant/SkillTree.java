package roadToQuant;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * The 17 topics as a skill tree (the NeetCode roadmap). A topic unlocks when the bosses of all the topics above it
 * are beaten. Each topic's boss is its hardest problem, and it opens up once the rest of the topic is solved.
 */
final class SkillTree {

	private SkillTree()
	{
	}

	/** topic -> {x (0..1), row}. */
	static final Map<String, double[]> POS = new LinkedHashMap<>();
	/** topic -> the topics directly above it. */
	static final Map<String, String[]> PARENTS = new LinkedHashMap<>();

	private static void t(String topic, double x, int row, String... parents)
	{
		POS.put(topic, new double[] { x, row });
		PARENTS.put(topic, parents);
	}

	static
	{
		t("Arrays & Hashing", 0.50, 0);
		t("Two Pointers", 0.36, 1, "Arrays & Hashing");
		t("Stack", 0.68, 1, "Arrays & Hashing");
		t("Binary Search", 0.14, 2, "Two Pointers");
		t("Sliding Window", 0.40, 2, "Two Pointers");
		t("Linked List", 0.64, 2, "Two Pointers");
		t("Trees", 0.40, 3, "Binary Search", "Linked List");
		t("Tries", 0.12, 4, "Trees");
		t("Heap", 0.40, 4, "Trees");
		t("Backtracking", 0.70, 4, "Trees");
		t("Intervals", 0.12, 5, "Heap");
		t("Greedy", 0.32, 5, "Heap");
		t("Graphs", 0.58, 5, "Backtracking");
		t("1-D Dynamic Programming", 0.84, 5, "Backtracking");
		t("2-D Dynamic Programming", 0.70, 6, "Graphs", "1-D Dynamic Programming");
		t("Bit Manipulation", 0.92, 6, "1-D Dynamic Programming");
		t("Math & Geometry", 0.58, 7, "Graphs", "Bit Manipulation");
	}

	static int rows()
	{
		return 8;
	}

	static List<String> children(String topic)
	{
		List<String> out = new ArrayList<>();
		for (Map.Entry<String, String[]> e : PARENTS.entrySet())
		{
			for (String p : e.getValue())
			{
				if (p.equals(topic))
				{
					out.add(e.getKey());
				}
			}
		}
		return out;
	}

	private static int rank(String diff)
	{
		return "Hard".equals(diff) ? 3 : "Medium".equals(diff) ? 2 : 1;
	}

	/** The topic's boss: its hardest problem (the last one in roadmap order breaks ties). */
	static Problem boss(String topic)
	{
		Problem best = null;
		for (Problem p : ProblemBank.inCategory(topic))
		{
			if (best == null || rank(p.difficulty) >= rank(best.difficulty))
			{
				best = p;
			}
		}
		return best;
	}

	static boolean isBoss(Problem p)
	{
		Problem b = boss(p.category);
		return b != null && b.key.equals(p.key);
	}

	static boolean bossDefeated(Progress pr, String topic)
	{
		Problem b = boss(topic);
		return b != null && pr.rec(b.key).level > 0;
	}

	/** Every other problem in the topic is solved. */
	static boolean bossReady(Progress pr, String topic)
	{
		Problem b = boss(topic);
		for (Problem p : ProblemBank.inCategory(topic))
		{
			if (p != b && pr.rec(p.key).level == 0)
			{
				return false;
			}
		}
		return true;
	}

	static int solved(Progress pr, String topic)
	{
		int n = 0;
		for (Problem p : ProblemBank.inCategory(topic))
		{
			n += pr.rec(p.key).level > 0 ? 1 : 0;
		}
		return n;
	}

	/** Unlocked when every parent's boss is beaten (or you've already made progress here). */
	static boolean unlocked(Progress pr, String topic)
	{
		if (solved(pr, topic) > 0)
		{
			return true;
		}
		for (String p : PARENTS.getOrDefault(topic, new String[0]))
		{
			if (!bossDefeated(pr, p))
			{
				return false;
			}
		}
		return true;
	}

	static Set<String> unlockedSet(Progress pr)
	{
		Set<String> s = new LinkedHashSet<>();
		for (String t : POS.keySet())
		{
			if (unlocked(pr, t))
			{
				s.add(t);
			}
		}
		return s;
	}

	/** "", "Bronze" (all solved), "Silver" (all recalled), "Gold" (all mastered). */
	static String tier(Progress pr, String topic)
	{
		int min = 9;
		List<Problem> ps = ProblemBank.inCategory(topic);
		if (ps.isEmpty())
		{
			return "";
		}
		for (Problem p : ps)
		{
			min = Math.min(min, pr.rec(p.key).level);
		}
		return min >= 3 ? "Gold" : min >= 2 ? "Silver" : min >= 1 ? "Bronze" : "";
	}

	static int bossesDefeated(Progress pr)
	{
		int n = 0;
		for (String t : POS.keySet())
		{
			n += bossDefeated(pr, t) ? 1 : 0;
		}
		return n;
	}

	/** The next problem to play in a topic: the first unsolved non-boss, then the boss, then the most overdue review. */
	static Problem next(Progress pr, String topic)
	{
		Problem b = boss(topic);
		for (Problem p : ProblemBank.inCategory(topic))
		{
			if (p != b && pr.rec(p.key).level == 0)
			{
				return p;
			}
		}
		if (b != null && pr.rec(b.key).level == 0)
		{
			return b;
		}
		Problem pick = null;
		for (Problem p : ProblemBank.inCategory(topic))
		{
			if (pick == null || pr.rec(p.key).level < pr.rec(pick.key).level)
			{
				pick = p;
			}
		}
		return pick;
	}
}
