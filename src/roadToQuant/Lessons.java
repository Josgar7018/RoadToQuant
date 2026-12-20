package roadToQuant;

import java.io.BufferedReader;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * The lessons: one per math skill and one per coding pattern, read from src/lessons/*.txt.
 * <p>
 * File format (lines starting with # are comments):
 *
 * <pre>
 * &#64;&#64; calc.limits.factor          the skill id, or coding:Two Pointers, or coding:java
 * title: Optional title
 * idea:                          what it is and what to do, in a few lines ($math$ allowed)
 * why:                           why it works
 * steps:                         the method, one "- " bullet per step
 * example:                       optional hand-written worked example: the first bullet is the problem,
 *                                each next bullet is one step. Without it, the skill's own problem
 *                                generator makes the example, so the numbers are always right.
 * check: 47 * 11 = 517           arithmetic in a hand-written example, verified by the tests
 * mistakes:                      the common traps, "- " bullets
 * signals:                       coding: when to reach for the pattern
 * complexity:                    coding: time and space
 * template:                      coding: Java code until a line with just ```
 * walk:                          coding: "- 3-5: text" explains template lines 3 to 5
 * </pre>
 */
final class Lessons {

	static final String[] FILES = { "quick", "calc", "linalg", "discrete", "prob", "teasers", "markets", "coding" };
	static final String JAVA = "coding:java";

	static final class Lesson {
		final String id;
		String title = "";
		String idea = "";
		String why = "";
		String complexity = "";
		String template = "";
		final List<String> steps = new ArrayList<>();
		final List<String> example = new ArrayList<>();
		final List<String> checks = new ArrayList<>();
		final List<String> mistakes = new ArrayList<>();
		final List<String> signals = new ArrayList<>();
		final List<int[]> walkLines = new ArrayList<>();
		final List<String> walkText = new ArrayList<>();

		Lesson(String id)
		{
			this.id = id;
		}

		boolean coding()
		{
			return id.startsWith("coding:");
		}
	}

	private static Map<String, Lesson> all;
	static final List<String> errors = new ArrayList<>();

	static synchronized Map<String, Lesson> all()
	{
		if (all == null)
		{
			all = new LinkedHashMap<>();
			for (String f : FILES)
			{
				load(f);
			}
		}
		return all;
	}

	static Lesson of(String id)
	{
		return id == null ? null : all().get(id);
	}

	static Lesson forSkill(Course.Skill s)
	{
		return s == null ? null : of(s.id);
	}

	static Lesson forCategory(String category)
	{
		return of("coding:" + category);
	}

	private static void load(String name)
	{
		InputStream in = Lessons.class.getResourceAsStream("/lessons/" + name + ".txt");
		if (in == null)
		{
			errors.add("missing /lessons/" + name + ".txt");
			return;
		}
		try (BufferedReader r = new BufferedReader(new InputStreamReader(in, StandardCharsets.UTF_8)))
		{
			Lesson cur = null;
			String field = null;
			StringBuilder text = new StringBuilder();
			String line;
			int no = 0;
			boolean inCode = false;
			boolean opened = false;
			while ((line = r.readLine()) != null)
			{
				no++;
				if (inCode)
				{
					if (line.trim().equals("```") && !opened)
					{
						opened = true;   // the opening fence
						continue;
					}
					if (line.trim().equals("```"))
					{
						inCode = false;
						opened = false;
						cur.template = text.toString().replaceAll("\\n+$", "");
						text.setLength(0);
						field = null;
					}
					else
					{
						text.append(line).append('\n');
					}
					continue;
				}
				if (line.startsWith("#") || (line.trim().isEmpty() && field == null))
				{
					continue;
				}
				if (line.startsWith("@@"))
				{
					flush(cur, field, text);
					field = null;
					String id = line.substring(2).trim();
					if (all.containsKey(id))
					{
						errors.add(name + ":" + no + " duplicate lesson " + id);
					}
					cur = new Lesson(id);
					all.put(id, cur);
					continue;
				}
				if (cur == null)
				{
					errors.add(name + ":" + no + " text before the first @@");
					continue;
				}
				String key = keyOf(line);
				if (key != null)
				{
					flush(cur, field, text);
					String rest = line.substring(key.length() + 1).trim();
					switch (key)
					{
					case "title":
						cur.title = rest;
						field = null;
						break;
					case "check":
						cur.checks.add(rest);
						field = null;
						break;
					case "template":
						inCode = true;
						text.setLength(0);
						field = null;
						break;
					default:
						field = key;
						if (!rest.isEmpty())
						{
							text.append(rest).append('\n');
						}
					}
					continue;
				}
				if (field == null)
				{
					if (!line.trim().isEmpty())
					{
						errors.add(name + ":" + no + " text outside a field in " + cur.id + ": " + line);
					}
					continue;
				}
				text.append(line).append('\n');
			}
			flush(cur, field, text);
			if (inCode)
			{
				errors.add(name + " unclosed template in " + (cur == null ? "?" : cur.id));
			}
		}
		catch (Exception e)
		{
			errors.add(name + ": " + e);
		}
	}

	private static final String[] KEYS = { "title", "idea", "why", "steps", "example", "check", "mistakes", "signals", "complexity", "template", "walk" };

	private static String keyOf(String line)
	{
		for (String k : KEYS)
		{
			if (line.startsWith(k + ":"))
			{
				return k;
			}
		}
		return null;
	}

	private static void flush(Lesson l, String field, StringBuilder text)
	{
		if (l == null || field == null)
		{
			text.setLength(0);
			return;
		}
		String t = text.toString().replaceAll("\\s+$", "");
		text.setLength(0);
		switch (field)
		{
		case "idea":
			l.idea = paragraphs(t);
			break;
		case "why":
			l.why = paragraphs(t);
			break;
		case "complexity":
			l.complexity = paragraphs(t);
			break;
		case "steps":
			l.steps.addAll(bullets(t));
			break;
		case "example":
			l.example.addAll(bullets(t));
			break;
		case "mistakes":
			l.mistakes.addAll(bullets(t));
			break;
		case "signals":
			l.signals.addAll(bullets(t));
			break;
		case "walk":
			for (String b : bullets(t))
			{
				int c = b.indexOf(':');
				String range = c < 0 ? "" : b.substring(0, c).trim();
				int a = -1;
				int z = -1;
				try
				{
					String[] p = range.split("-");
					a = Integer.parseInt(p[0].trim());
					z = p.length > 1 ? Integer.parseInt(p[1].trim()) : a;
				}
				catch (Exception e)
				{
					errors.add(l.id + ": walk step needs \"N-M: text\": " + b);
				}
				l.walkLines.add(new int[] { a, z });
				l.walkText.add(c < 0 ? b : b.substring(c + 1).trim());
			}
			break;
		default:
			break;
		}
	}

	/** Lines joined into paragraphs: a single newline continues the paragraph, a blank line starts a new one. */
	static String paragraphs(String t)
	{
		StringBuilder b = new StringBuilder();
		for (String para : t.split("\\n\\s*\\n"))
		{
			String p = para.trim().replaceAll("\\s*\\n\\s*", " ");
			if (!p.isEmpty())
			{
				b.append(b.length() == 0 ? "" : "\n\n").append(p);
			}
		}
		return b.toString();
	}

	/** "- " bullets; a line that doesn't start with "- " continues the bullet above. */
	static List<String> bullets(String t)
	{
		List<String> out = new ArrayList<>();
		for (String line : t.split("\\n"))
		{
			String s = line.trim();
			if (s.isEmpty())
			{
				continue;
			}
			if (s.startsWith("- "))
			{
				out.add(s.substring(2).trim());
			}
			else if (!out.isEmpty())
			{
				out.set(out.size() - 1, out.get(out.size() - 1) + " " + s);
			}
			else
			{
				out.add(s);
			}
		}
		return out;
	}
}
