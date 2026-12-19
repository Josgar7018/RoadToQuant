package roadToQuant;

import java.util.ArrayList;
import java.util.List;
import java.util.regex.Pattern;

/** Quick Java cleanup notes shown after an accepted Submit (things a reviewer would mention). */
final class Lint {

	private Lint()
	{
	}

	static List<String> notes(Problem p, String code)
	{
		String c = stripCommentsAndStrings(code);
		List<String> out = new ArrayList<>();
		if (c.contains("System.out.print") || c.contains("System.err.print"))
		{
			out.add("Remove the debug prints before submitting. They slow things down and clutter the output.");
		}
		if (Pattern.compile("\\bnew\\s+Stack\\s*<").matcher(c).find() || Pattern.compile("\\bStack\\s*<").matcher(c).find())
		{
			out.add("java.util.Stack is an old synchronized class. ArrayDeque has the same push / pop / peek and is the modern choice.");
		}
		if (Pattern.compile("\\b(Vector|Hashtable)\\s*<").matcher(c).find())
		{
			out.add("Vector and Hashtable are legacy classes. Use ArrayList and HashMap.");
		}
		if (Pattern.compile("\\w\\s*==\\s*\"|\"\\s*==\\s*\\w").matcher(code).find())
		{
			out.add("Compare Strings with .equals(), not ==. The == operator checks whether they're the same object.");
		}
		if (Pattern.compile("\\.get\\([^()]*\\)\\s*[!=]=\\s*\\w+\\.get\\(").matcher(c).find())
		{
			out.add("Comparing two Integer objects with == only works for small values (-128 to 127). Use .equals() or compare ints.");
		}
		if ("sum-of-two-integers".equals(p.key) && Pattern.compile("[^+]\\+[^+]|[^-]-[^-]").matcher(c.replaceAll("\\d+", "0")
				.replaceAll("--|\\+\\+", "")).find())
		{
			out.add("This problem asks you not to use + or -. Can you do it with ^, & and << only?");
		}
		int longLines = 0;
		for (String l : code.split("\n"))
		{
			if (l.length() > 110)
			{
				longLines++;
			}
		}
		if (longLines > 0)
		{
			out.add(longLines + (longLines == 1 ? " line is" : " lines are") + " over 110 characters. Splitting long lines makes code easier to read.");
		}
		if (Pattern.compile("\\b(if|for|while)\\s*\\([^)]*\\)\\s*[^{\\s;][^;\\n]*;").matcher(c).find())
		{
			out.add("Some if / for / while bodies have no braces. Adding { } prevents bugs when you add a second line later.");
		}
		if (Pattern.compile("catch\\s*\\([^)]*\\)\\s*\\{\\s*\\}").matcher(c).find())
		{
			out.add("An empty catch block hides errors. Handle the exception or let it propagate.");
		}
		return out;
	}

	static int lines(String code)
	{
		int n = 0;
		for (String l : code.split("\n"))
		{
			String t = l.trim();
			if (!t.isEmpty() && !t.startsWith("//") && !t.startsWith("*") && !t.startsWith("/*"))
			{
				n++;
			}
		}
		return n;
	}

	/** Blanks out comments and string contents so the checks only see code. */
	static String stripCommentsAndStrings(String s)
	{
		StringBuilder b = new StringBuilder();
		int i = 0;
		int n = s.length();
		while (i < n)
		{
			char c = s.charAt(i);
			if (c == '/' && i + 1 < n && s.charAt(i + 1) == '/')
			{
				while (i < n && s.charAt(i) != '\n')
				{
					i++;
				}
			}
			else if (c == '/' && i + 1 < n && s.charAt(i + 1) == '*')
			{
				int e = s.indexOf("*/", i + 2);
				i = e < 0 ? n : e + 2;
			}
			else if (c == '"' || c == '\'')
			{
				b.append(c);
				i++;
				while (i < n && s.charAt(i) != c && s.charAt(i) != '\n')
				{
					i += s.charAt(i) == '\\' ? 2 : 1;
				}
				b.append(c);
				i++;
			}
			else
			{
				b.append(c);
				i++;
			}
		}
		return b.toString();
	}
}
