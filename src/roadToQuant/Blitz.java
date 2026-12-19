package roadToQuant;

import java.io.BufferedReader;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Random;
import java.util.Set;

/**
 * Blitz questions: which pattern, which Big-O, fill in the missing line, spot the bug. Code questions use the
 * bugs in problems/mutants.txt, each one checked to compile and fail the judge.
 */
final class Blitz {

	static final String MIXED = "Mixed";
	static final String CODE = "Code";
	static final String CONCEPTS = "Concepts";
	static final String[] MODES = { MIXED, CODE, CONCEPTS };

	/** One question. code = the lines shown (null for none); blank = index in code to draw as a blank (-1 none). */
	static final class Q {
		String kind = "";
		Problem p;
		String prompt = "";
		String[] code;
		int firstLine;
		int blank = -1;
		String[] options;
		int right;
		String why = "";
	}

	/** key -> line index -> verified wrong versions of that line. */
	private static Map<String, Map<Integer, List<String>>> mutants;

	static synchronized Map<String, Map<Integer, List<String>>> mutants()
	{
		if (mutants == null)
		{
			mutants = new HashMap<>();
			try (InputStream in = Blitz.class.getResourceAsStream("/problems/mutants.txt"))
			{
				if (in != null)
				{
					BufferedReader r = new BufferedReader(new InputStreamReader(in, StandardCharsets.UTF_8));
					String line;
					while ((line = r.readLine()) != null)
					{
						String[] parts = line.split("\t", 3);
						if (parts.length == 3)
						{
							mutants.computeIfAbsent(parts[0], k -> new LinkedHashMap<>()).computeIfAbsent(Integer.parseInt(parts[1]), k -> new ArrayList<>()).add(parts[2]);
						}
					}
				}
			}
			catch (Exception e)
			{
				// no code questions then
			}
		}
		return mutants;
	}

	static boolean hasCode(Problem p)
	{
		Map<Integer, List<String>> m = mutants().get(p.key);
		return m != null && !m.isEmpty();
	}

	/** Blitz and the Drill open once you've learned this many problems. */
	static final int MIN_LEARNED = 3;

	/** Problems you've learned (solved, or revealed the solution). Every Blitz and Drill question is about one of these. */
	static List<Problem> learned(Progress progress)
	{
		List<Problem> out = new ArrayList<>();
		for (Problem p : ProblemBank.all())
		{
			Progress.Rec r = progress.rec(p.key);
			if (r.level > 0 || r.revealed)
			{
				out.add(p);
			}
		}
		return out;
	}

	/** Problems whose code you've earned (solved or revealed): code questions only use these. */
	static List<Problem> codePool(Progress progress)
	{
		List<Problem> out = new ArrayList<>();
		for (Problem p : ProblemBank.all())
		{
			Progress.Rec r = progress.rec(p.key);
			if ((r.level > 0 || r.revealed) && hasCode(p))
			{
				out.add(p);
			}
		}
		return out;
	}

	static Q next(String mode, Progress progress, Random rng, String avoidKey)
	{
		List<Problem> known = learned(progress);
		if (known.isEmpty())
		{
			return null;
		}
		List<Problem> code = codePool(progress);
		boolean useCode;
		if (CONCEPTS.equals(mode) || code.isEmpty())
		{
			useCode = false;
		}
		else if (CODE.equals(mode))
		{
			useCode = true;
		}
		else
		{
			useCode = rng.nextInt(100) < 55;
		}
		for (int tries = 0; tries < 20; tries++)
		{
			Q q;
			if (useCode)
			{
				Problem p = code.get(rng.nextInt(code.size()));
				if (p.key.equals(avoidKey) && code.size() > 1)
				{
					continue;
				}
				q = rng.nextBoolean() ? missingLine(p, rng) : spotBug(p, rng);
			}
			else
			{
				Problem p = known.get(rng.nextInt(known.size()));
				if (p.key.equals(avoidKey) && known.size() > 1)
				{
					continue;
				}
				q = rng.nextBoolean() ? pattern(p, rng) : bigO(p, rng);
			}
			if (q != null)
			{
				return q;
			}
		}
		return pattern(known.get(rng.nextInt(known.size())), rng);
	}

	// ------------------------------------------------------------------ concepts

	private static String firstSentence(String desc)
	{
		String s = desc.replace("\n", " ").trim();
		int k = s.indexOf(". ");
		return k > 0 && k < 180 ? s.substring(0, k + 1) : Viz.clip(s, 180);
	}

	static Q pattern(Problem p, Random rng)
	{
		Q q = new Q();
		q.kind = "PATTERN";
		q.p = p;
		q.prompt = p.title + ": " + firstSentence(p.desc) + "\nWhich approach solves it best?";
		Set<String> opts = new LinkedHashSet<>();
		opts.add(p.pattern);
		List<Problem> all = new ArrayList<>(ProblemBank.all());
		Collections.shuffle(all, rng);
		for (Problem o : all)
		{
			if (opts.size() >= 4)
			{
				break;
			}
			if (!o.category.equals(p.category))
			{
				opts.add(o.pattern);
			}
		}
		fill(q, new ArrayList<>(opts), 0, rng);
		q.why = p.title + ": " + p.pattern + ".";
		return q;
	}

	static Q bigO(Problem p, Random rng)
	{
		if (p.complexity.isEmpty())
		{
			return null;
		}
		Q q = new Q();
		q.kind = "BIG-O";
		q.p = p;
		q.prompt = p.title + " solved with: " + p.pattern + ".\nTime and space?";
		Set<String> opts = new LinkedHashSet<>();
		Set<String> keys = new java.util.HashSet<>();
		opts.add(p.complexity);
		keys.add(bigKey(p.complexity));
		List<Problem> all = new ArrayList<>(ProblemBank.all());
		Collections.shuffle(all, rng);
		for (Problem o : all)
		{
			if (opts.size() >= 4)
			{
				break;
			}
			if (!o.complexity.isEmpty() && keys.add(bigKey(o.complexity)))
			{
				opts.add(o.complexity);
			}
		}
		if (opts.size() < 3)
		{
			return null;
		}
		fill(q, new ArrayList<>(opts), 0, rng);
		q.why = p.complexity + ".";
		return q;
	}

	private static final java.util.regex.Pattern BIG = java.util.regex.Pattern.compile("o\\(([^()]*(?:\\([^()]*\\)[^()]*)*)\\)");

	/** What a Big-O answer means, ignoring wording: "time|space" with h treated as n (h is at most n). */
	static String bigKey(String c)
	{
		String t = c.toLowerCase(java.util.Locale.ROOT);
		java.util.regex.Matcher m = BIG.matcher(t);
		List<String[]> found = new ArrayList<>();
		while (m.find())
		{
			found.add(new String[] { m.group(1).replace(" ", "").replaceAll("\\bh\\b", "n"), t.substring(m.end()) });
		}
		if (found.isEmpty())
		{
			return t;
		}
		String time = found.get(0)[0];
		String space = "?";
		for (String[] f : found)
		{
			String after = f[1].trim();
			if (after.startsWith("space") || after.startsWith("extra space"))
			{
				space = f[0];
			}
		}
		if (space.equals("?") && t.contains("time and space"))
		{
			space = time;
		}
		return time + "|" + space;
	}

	// ------------------------------------------------------------------ code

	private static int[] window(String[] code, int line)
	{
		int lo = Math.max(0, line - 5);
		int hi = Math.min(code.length - 1, line + 5);
		while (hi > lo && code[hi].trim().isEmpty())
		{
			hi--;
		}
		return new int[] { lo, hi };
	}

	static Q missingLine(Problem p, Random rng)
	{
		Map<Integer, List<String>> m = mutants().get(p.key);
		if (m == null || m.isEmpty())
		{
			return null;
		}
		List<Integer> lines = new ArrayList<>(m.keySet());
		int line = lines.get(rng.nextInt(lines.size()));
		String[] code = p.solution.split("\n", -1);
		if (line >= code.length)
		{
			return null;
		}
		int[] w = window(code, line);
		Q q = new Q();
		q.kind = "MISSING LINE";
		q.p = p;
		q.prompt = p.title + ": which line goes in the blank?";
		q.code = java.util.Arrays.copyOfRange(code, w[0], w[1] + 1);
		q.firstLine = w[0];
		q.blank = line - w[0];
		String right = Mutate.code(code[line]).trim();
		Set<String> opts = new LinkedHashSet<>();
		opts.add(right);
		List<String> wrong = new ArrayList<>(m.get(line));
		Collections.shuffle(wrong, rng);
		for (String s : wrong)
		{
			if (opts.size() < 4)
			{
				opts.add(s.trim());
			}
		}
		// fill with real lines from the same solution that belong elsewhere
		List<Integer> others = new ArrayList<>();
		for (int i = 0; i < code.length; i++)
		{
			if (i != line && Mutate.keyLine(code[i]))
			{
				others.add(i);
			}
		}
		Collections.shuffle(others, rng);
		for (int i : others)
		{
			if (opts.size() >= 4)
			{
				break;
			}
			opts.add(Mutate.code(code[i]).trim());
		}
		if (opts.size() < 3)
		{
			return null;
		}
		fill(q, new ArrayList<>(opts), 0, rng);
		q.why = "Line " + (line + 1) + ": " + right;
		return q;
	}

	static Q spotBug(Problem p, Random rng)
	{
		Map<Integer, List<String>> m = mutants().get(p.key);
		if (m == null || m.isEmpty())
		{
			return null;
		}
		List<Integer> lines = new ArrayList<>(m.keySet());
		int line = lines.get(rng.nextInt(lines.size()));
		List<String> bugs = m.get(line);
		String bug = bugs.get(rng.nextInt(bugs.size()));
		String[] code = p.solution.split("\n", -1).clone();
		if (line >= code.length)
		{
			return null;
		}
		String original = Mutate.code(code[line]).trim();
		code[line] = bug;
		int[] w = window(code, line);
		List<Integer> cands = new ArrayList<>();
		for (int i = w[0]; i <= w[1]; i++)
		{
			if (i != line && Mutate.keyLine(code[i]))
			{
				cands.add(i);
			}
		}
		if (cands.size() < 2)
		{
			return null;
		}
		Collections.shuffle(cands, rng);
		List<Integer> picks = new ArrayList<>();
		picks.add(line);
		for (int i = 0; i < cands.size() && picks.size() < 4; i++)
		{
			picks.add(cands.get(i));
		}
		Collections.sort(picks);
		Q q = new Q();
		q.kind = "SPOT THE BUG";
		q.p = p;
		q.prompt = p.title + ": one line has a bug. Which one?";
		q.code = java.util.Arrays.copyOfRange(code, w[0], w[1] + 1);
		q.firstLine = w[0];
		q.options = new String[picks.size()];
		for (int i = 0; i < picks.size(); i++)
		{
			int li = picks.get(i);
			q.options[i] = "Line " + (li + 1) + ":  " + Viz.clip(Mutate.code(code[li]).trim(), 150);
			if (li == line)
			{
				q.right = i;
			}
		}
		q.why = "Line " + (line + 1) + " should be: " + original;
		return q;
	}

	private static void fill(Q q, List<String> opts, int rightIdx, Random rng)
	{
		String right = opts.get(rightIdx);
		Collections.shuffle(opts, rng);
		q.options = opts.toArray(new String[0]);
		q.right = opts.indexOf(right);
	}
}
