package roadToQuant;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;

/**
 * One Blind 75 problem, read from src/problems/<key>.txt.
 *
 * File format (sections start with # at the beginning of a line):
 *   #key two-sum        #num 1       #title Two Sum      #cat Arrays & Hashing   #diff Easy
 *   #pattern Hash map lookup         #method twoSum      #class Solution (or Trie, Codec, ...)
 *   #compare exact | sorted | sortedDeep | float | ops | roundtrip | nodeval | alien | clone
 *   #prelude ListNode,TreeNode,Node  #complexity O(n) time, O(n) space    #random 30
 *   #desc ... #constraints ... #examples (one test per line, optional "=> expected")
 *   #cases (hidden hand tests) #starter ... #solution ... #explain ...
 *   #step Title  (then the question, then "+ right option :: why" and "- wrong option :: nudge")
 *   #hint ... (one per section)
 */
public final class Problem {

	/** One guided question with four options. */
	public static final class Step {
		public final String title;
		public final String question;
		public final List<String> options = new ArrayList<>();
		public final List<String> feedback = new ArrayList<>();
		public int correct = -1;

		Step(String title, String question)
		{
			this.title = title;
			this.question = question;
		}

		/** Options and feedback in an order that depends on the seed (so the answer isn't always in the same spot). */
		public int[] order(long seed)
		{
			int n = options.size();
			int[] idx = new int[n];
			for (int k = 0; k < n; k++)
			{
				idx[k] = k;
			}
			java.util.Random r = new java.util.Random(seed * 31 + title.hashCode());
			for (int k = n - 1; k > 0; k--)
			{
				int j = r.nextInt(k + 1);
				int t = idx[k];
				idx[k] = idx[j];
				idx[j] = t;
			}
			return idx;
		}
	}

	/** One test line: the arguments in LeetCode format, and (for self-checks) the expected output. */
	public static final class Case {
		public final String args;
		public final String expected;   // may be null

		Case(String args, String expected)
		{
			this.args = args;
			this.expected = expected;
		}
	}

	public String key = "";
	public int num;
	public String title = "";
	public String category = "";
	public String difficulty = "Easy";
	public String pattern = "";
	public String method = "";
	public String className = "Solution";
	public String compare = "exact";
	public final List<String> preludes = new ArrayList<>();
	public String complexity = "";
	public int randomCount = 30;
	public String desc = "";
	public String constraints = "";
	public final List<Case> examples = new ArrayList<>();
	public final List<Case> cases = new ArrayList<>();
	public String starter = "";
	public String solution = "";
	public String explain = "";
	public final List<Step> steps = new ArrayList<>();
	public final List<String> hints = new ArrayList<>();
	/** Input for the walkthrough preview (different from the examples). */
	public String preview = "";
	/** Speed race: what n means, then "label :: cost" for brute force and for the optimal solution. */
	public String raceN = "";
	public String[] raceBrute = { "", "" };
	public String[] raceBest = { "", "" };
	/** Optional input sizes for the race (else picked from the costs). */
	public double[] raceSizes;

	/** Order in the roadmap (set by the bank). */
	public int order;

	public boolean isDesign()
	{
		return "ops".equals(compare);
	}

	public boolean isRoundtrip()
	{
		return "roundtrip".equals(compare);
	}

	public String sourceFileName()
	{
		return className + ".java";
	}

	public String header()
	{
		return num > 0 ? num + ". " + title : title;
	}

	// ------------------------------------------------------------------ loading

	public static Problem load(String key) throws IOException
	{
		try (InputStream in = Problem.class.getResourceAsStream("/problems/" + key + ".txt"))
		{
			if (in == null)
			{
				throw new IOException("Missing problem file: problems/" + key + ".txt");
			}
			return parse(new String(in.readAllBytes(), StandardCharsets.UTF_8));
		}
	}

	public static Problem parse(String text) throws IOException
	{
		Problem p = new Problem();
		BufferedReader r = new BufferedReader(new java.io.StringReader(text.replace("\r\n", "\n")));
		String section = null;
		String arg = null;
		StringBuilder body = new StringBuilder();
		String line;
		while ((line = r.readLine()) != null)
		{
			if (line.startsWith("#") && line.length() > 1 && Character.isLetter(line.charAt(1)))
			{
				if (section != null)
				{
					p.put(section, arg, body.toString());
				}
				int sp = line.indexOf(' ');
				section = sp < 0 ? line.substring(1) : line.substring(1, sp);
				arg = sp < 0 ? "" : line.substring(sp + 1).trim();
				body.setLength(0);
			}
			else
			{
				body.append(line).append('\n');
			}
		}
		if (section != null)
		{
			p.put(section, arg, body.toString());
		}
		return p;
	}

	private static String[] splitRace(String line)
	{
		int k = line.lastIndexOf("::");
		return k < 0 ? new String[] { line.trim(), "n" } : new String[] { line.substring(0, k).trim(), line.substring(k + 2).trim() };
	}

	private void put(String section, String arg, String body)
	{
		String b = trimBlank(body);
		switch (section)
		{
		case "key":
			key = arg;
			break;
		case "preview":
			preview = arg;
			break;
		case "race":
		{
			raceN = arg;
			String[] ls = b.split("\n");
			if (ls.length >= 2)
			{
				raceBrute = splitRace(ls[0]);
				raceBest = splitRace(ls[1]);
			}
			if (ls.length >= 3 && ls[2].trim().startsWith("sizes"))
			{
				String[] parts = ls[2].trim().substring(5).trim().split(",");
				raceSizes = new double[parts.length];
				for (int i = 0; i < parts.length; i++)
				{
					raceSizes[i] = Double.parseDouble(parts[i].trim());
				}
			}
			break;
		}
		case "num":
			num = Integer.parseInt(arg);
			break;
		case "title":
			title = arg;
			break;
		case "cat":
			category = arg;
			break;
		case "diff":
			difficulty = arg;
			break;
		case "pattern":
			pattern = arg;
			break;
		case "method":
			method = arg;
			break;
		case "class":
			className = arg;
			break;
		case "compare":
			compare = arg;
			break;
		case "prelude":
			for (String s : arg.split(","))
			{
				if (!s.isBlank())
				{
					preludes.add(s.trim());
				}
			}
			break;
		case "complexity":
			complexity = arg;
			break;
		case "random":
			randomCount = Integer.parseInt(arg);
			break;
		case "desc":
			desc = b;
			break;
		case "constraints":
			constraints = b;
			break;
		case "examples":
			readCases(b, examples);
			break;
		case "cases":
			readCases(b, cases);
			break;
		case "starter":
			starter = indentBlankBodies(b) + "\n";
			break;
		case "solution":
			solution = b + "\n";
			break;
		case "explain":
			explain = b;
			break;
		case "hint":
			hints.add(b.isEmpty() ? arg : (arg.isEmpty() ? b : arg + " " + b));
			break;
		case "step":
			readStep(arg, b);
			break;
		default:
			throw new IllegalArgumentException("Unknown section #" + section + " in " + key);
		}
	}

	/** An empty line between "{" and "}" gets the indentation of the code inside, so the cursor lands in the right spot. */
	static String indentBlankBodies(String s)
	{
		return s.replaceAll("\\{\\n\\n( *)\\}", "{\n$1    \n$1}");
	}

	private static void readCases(String b, List<Case> into)
	{
		for (String l : b.split("\n"))
		{
			String t = l.trim();
			if (t.isEmpty() || t.startsWith("//"))
			{
				continue;
			}
			int arrow = t.indexOf("=>");
			if (arrow >= 0)
			{
				into.add(new Case(t.substring(0, arrow).trim(), t.substring(arrow + 2).trim()));
			}
			else
			{
				into.add(new Case(t, null));
			}
		}
	}

	private void readStep(String title, String b)
	{
		StringBuilder q = new StringBuilder();
		Step s = null;
		for (String l : b.split("\n"))
		{
			String t = l.trim();
			if (t.startsWith("+ ") || t.startsWith("- "))
			{
				if (s == null)
				{
					s = new Step(title, q.toString().trim());
				}
				String rest = t.substring(2);
				int sep = rest.indexOf(" :: ");
				String opt = sep < 0 ? rest : rest.substring(0, sep);
				String fb = sep < 0 ? "" : rest.substring(sep + 4);
				if (t.startsWith("+"))
				{
					s.correct = s.options.size();
				}
				s.options.add(opt.trim());
				s.feedback.add(fb.trim());
			}
			else if (s == null)
			{
				q.append(t).append(' ');
			}
			else if (!t.isEmpty())
			{
				int k = s.feedback.size() - 1;
				s.feedback.set(k, s.feedback.get(k) + " " + t);   // feedback continued on the next line
			}
		}
		if (s == null || s.correct < 0)
		{
			throw new IllegalArgumentException("Step '" + title + "' in " + key + " needs options with one '+'");
		}
		steps.add(s);
	}

	private static String trimBlank(String s)
	{
		String[] lines = s.split("\n", -1);
		int a = 0;
		int z = lines.length - 1;
		while (a <= z && lines[a].isBlank())
		{
			a++;
		}
		while (z >= a && lines[z].isBlank())
		{
			z--;
		}
		StringBuilder b = new StringBuilder();
		for (int k = a; k <= z; k++)
		{
			if (k > a)
			{
				b.append('\n');
			}
			b.append(lines[k]);
		}
		return b.toString();
	}
}
