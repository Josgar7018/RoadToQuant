package roadToQuant;

import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * All 75 problems, in roadmap order (problems/index.txt), grouped by topic.
 * "Next up" starts at Linked List and wraps around.
 */
public final class ProblemBank {

	public static final String[] CATEGORIES = { "Arrays & Hashing", "Two Pointers", "Sliding Window", "Stack", "Binary Search", "Linked List",
			"Trees", "Tries", "Heap", "Backtracking", "Graphs", "1-D Dynamic Programming", "2-D Dynamic Programming", "Greedy", "Intervals",
			"Math & Geometry", "Bit Manipulation" };

	/** Where "Next up" starts (your roadmap's next topic). */
	public static final String START_CATEGORY = "Linked List";

	private static List<Problem> all;
	private static Map<String, Problem> byKey;

	private ProblemBank()
	{
	}

	public static synchronized List<Problem> all()
	{
		if (all == null)
		{
			load();
		}
		return all;
	}

	public static Problem get(String key)
	{
		all();
		return byKey.get(key);
	}

	private static List<Problem> tasks;

	/** The math sections' Java code tasks (problems/tasks.txt), separate from the Blind 75. */
	public static synchronized List<Problem> tasks()
	{
		all();
		return tasks;
	}

	private static void load()
	{
		List<Problem> list = new ArrayList<>();
		Map<String, Problem> map = new LinkedHashMap<>();
		try (InputStream in = ProblemBank.class.getResourceAsStream("/problems/index.txt"))
		{
			if (in == null)
			{
				throw new IOException("problems/index.txt is missing");
			}
			String text = new String(in.readAllBytes(), StandardCharsets.UTF_8);
			for (String l : text.split("\n"))
			{
				String key = l.trim();
				if (key.isEmpty() || key.startsWith("//"))
				{
					continue;
				}
				Problem p = Problem.load(key);
				p.order = list.size();
				list.add(p);
				map.put(key, p);
			}
		}
		catch (IOException e)
		{
			throw new IllegalStateException(e.getMessage(), e);
		}
		all = Collections.unmodifiableList(list);
		List<Problem> extra = new ArrayList<>();
		try (InputStream in = ProblemBank.class.getResourceAsStream("/problems/tasks.txt"))
		{
			if (in != null)
			{
				for (String l : new String(in.readAllBytes(), StandardCharsets.UTF_8).split("\n"))
				{
					String key = l.trim();
					if (key.isEmpty() || key.startsWith("//"))
					{
						continue;
					}
					Problem p = Problem.load(key);
					p.order = 1000 + extra.size();
					extra.add(p);
					map.put(key, p);
				}
			}
		}
		catch (IOException e)
		{
			throw new IllegalStateException(e.getMessage(), e);
		}
		tasks = Collections.unmodifiableList(extra);
		byKey = map;
	}

	public static List<Problem> inCategory(String cat)
	{
		List<Problem> out = new ArrayList<>();
		for (Problem p : all())
		{
			if (p.category.equals(cat))
			{
				out.add(p);
			}
		}
		return out;
	}

	/** Roadmap order starting at START_CATEGORY, wrapping to the earlier topics at the end. */
	public static List<Problem> roadmap()
	{
		List<Problem> list = all();
		int start = 0;
		for (int k = 0; k < list.size(); k++)
		{
			if (list.get(k).category.equals(START_CATEGORY))
			{
				start = k;
				break;
			}
		}
		List<Problem> out = new ArrayList<>(list.subList(start, list.size()));
		out.addAll(list.subList(0, start));
		// each topic's boss comes last in its topic
		List<Problem> ordered = new ArrayList<>();
		List<Problem> bosses = new ArrayList<>();
		String cat = null;
		for (Problem p : out)
		{
			if (!p.category.equals(cat))
			{
				ordered.addAll(bosses);
				bosses.clear();
				cat = p.category;
			}
			if (SkillTree.isBoss(p))
			{
				bosses.add(p);
			}
			else
			{
				ordered.add(p);
			}
		}
		ordered.addAll(bosses);
		return ordered;
	}

	public static int categoryIndex(String cat)
	{
		for (int k = 0; k < CATEGORIES.length; k++)
		{
			if (CATEGORIES[k].equals(cat))
			{
				return k;
			}
		}
		return CATEGORIES.length;
	}
}
