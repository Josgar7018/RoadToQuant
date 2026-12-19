package roadToQuant;

import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Small, believable bugs for one line of code: flipped comparisons, off-by-ones, swapped pointers, min/max,
 * &&/||. The game ships only the ones that were checked to fail the tests (problems/mutants.txt).
 */
final class Mutate {

	private Mutate()
	{
	}

	private static final String[][] OPS = { { " < ", " <= " }, { " <= ", " < " }, { " > ", " >= " }, { " >= ", " > " }, { " == ", " != " }, { " != ", " == " },
			{ " + 1", " - 1" }, { " - 1", " + 1" }, { " + 1", "" }, { " - 1", "" }, { "++", "--" }, { "--", "++" }, { " && ", " || " }, { " || ", " && " },
			{ "Math.max", "Math.min" }, { "Math.min", "Math.max" }, { "[0]", "[1]" }, { "[1]", "[0]" }, { " = 0;", " = 1;" }, { " = 1;", " = 0;" },
			{ "true", "false" }, { "false", "true" }, { " * ", " + " }, { " ^ ", " & " }, { " & ", " | " }, { " << 1", " >> 1" }, { ">>> 1", "<< 1" },
			{ " - ", " + " }, { " + ", " - " }, { ".left", ".right" }, { ".right", ".left" }, { ".poll()", ".peek()" }, { ".pop()", ".peek()" },
			{ "return true;", "return false;" }, { "return false;", "return true;" }, { ".next.next", ".next" }, { " = null;", " = head;" },
			{ ".length - 1", ".length" }, { ".length()", ".length() - 1" }, { "(0)", "(1)" }, { " / 2", " / 3" }, { "1;", "0;" } };

	private static final String[][] WORDS = { { "left", "right" }, { "lo", "hi" }, { "i", "j" }, { "slow", "fast" }, { "start", "end" }, { "r", "c" },
			{ "low", "high" }, { "first", "second" }, { "prev1", "prev2" }, { "a", "b" }, { "x", "y" }, { "top", "bottom" }, { "row", "col" },
			{ "prev", "curr" }, { "head", "tail" }, { "key", "w" }, { "need", "target" }, { "minSoFar", "best" }, { "count", "best" }, { "k", "i" } };

	/** Is this line worth asking about (not a brace, a declaration header or a comment)? */
	static boolean keyLine(String line)
	{
		String s = code(line).trim();
		if (s.length() < 8)
		{
			return false;
		}
		if (s.startsWith("class ") || s.startsWith("public class") || s.startsWith("private static class") || s.startsWith("import ") || s.startsWith("//")
				|| s.startsWith("public ") && s.endsWith("{") || s.startsWith("private ") && s.endsWith("{") || s.equals("} else {"))
		{
			return false;
		}
		return true;
	}

	/** The line without a trailing // comment. */
	static String code(String line)
	{
		int k = line.indexOf("//");
		return k < 0 ? line : line.substring(0, k).replaceAll("\\s+$", "");
	}

	/** Every single-change variant of a line (the comment, if any, is dropped). */
	static List<String> variants(String line)
	{
		String base = code(line);
		Set<String> out = new LinkedHashSet<>();
		for (String[] op : OPS)
		{
			int at = base.indexOf(op[0]);
			while (at >= 0)
			{
				out.add(base.substring(0, at) + op[1] + base.substring(at + op[0].length()));
				at = base.indexOf(op[0], at + 1);
			}
		}
		for (String[] w : WORDS)
		{
			for (int d = 0; d < 2; d++)
			{
				String from = w[d];
				String to = w[1 - d];
				Matcher m = Pattern.compile("(?<![\\w.])" + Pattern.quote(from) + "(?!\\w)").matcher(base);
				while (m.find())
				{
					out.add(base.substring(0, m.start()) + to + base.substring(m.end()));
				}
			}
		}
		out.remove(base);
		List<String> l = new ArrayList<>();
		for (String s : out)
		{
			if (!s.trim().isEmpty())
			{
				l.add(s);
			}
		}
		return l;
	}
}
