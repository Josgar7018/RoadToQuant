package roadToQuant;

import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Turns lesson text (with $math$, `code` and **bold**) into the words the narrator says, one string per chunk, using the
 * same chunks MathText lays out. That way each spoken word can be traced back to the chunk on screen to highlight.
 *
 * Math is read the way a tutor would say it: "$\frac{x^2 + 1}{x - 3}$" is "x squared plus 1, over x minus 3".
 */
final class Speech {

	/** Bump this when the wording rules change: clips made by an older version then stop matching (and are not used). */
	static final int VERSION = 1;

	private Speech()
	{
	}

	/** The spoken words for each chunk of a text (some chunks say nothing, like "•"). */
	static List<String> chunks(String src)
	{
		List<String> out = new ArrayList<>();
		for (String c : MathText.chunkTexts(src))
		{
			out.add(chunk(c));
		}
		return out;
	}

	/** Everything said, in one line. */
	static String line(List<String> chunks)
	{
		StringBuilder b = new StringBuilder();
		for (String c : chunks)
		{
			if (!c.isEmpty())
			{
				b.append(b.length() == 0 ? "" : " ").append(c);
			}
		}
		return b.toString();
	}

	/** True when there is something to say. */
	static boolean speaks(List<String> chunks)
	{
		for (String c : chunks)
		{
			if (!c.isEmpty())
			{
				return true;
			}
		}
		return false;
	}

	/** A stable id for a clip: the wording version plus every chunk's words (so chunk boundaries count too). */
	static String key(List<String> chunks)
	{
		StringBuilder b = new StringBuilder("v").append(VERSION);
		for (String c : chunks)
		{
			b.append('\u0001').append(c);
		}
		try
		{
			byte[] d = java.security.MessageDigest.getInstance("SHA-1").digest(b.toString().getBytes(StandardCharsets.UTF_8));
			StringBuilder h = new StringBuilder();
			for (int i = 0; i < 8; i++)
			{
				h.append(String.format("%02x", d[i] & 0xff));
			}
			return h.toString();
		}
		catch (java.security.NoSuchAlgorithmException e)
		{
			return Integer.toHexString(b.toString().hashCode());
		}
	}

	// ------------------------------------------------------------------ one chunk

	/** One chunk: plain text, math and code mixed, as spoken words. */
	static String chunk(String c)
	{
		StringBuilder out = new StringBuilder();
		StringBuilder text = new StringBuilder();
		String s = c.replace("**", "");
		int i = 0;
		while (i < s.length())
		{
			char ch = s.charAt(i);
			if (ch == '\\' && i + 1 < s.length() && s.charAt(i + 1) == '$')
			{
				text.append("\u0002");   // a literal dollar sign
				i += 2;
				continue;
			}
			if (ch == '$' || ch == '`')
			{
				int end = s.indexOf(ch, i + 1);
				while (ch == '$' && end > 0 && s.charAt(end - 1) == '\\')
				{
					end = s.indexOf(ch, end + 1);
				}
				if (end < 0)
				{
					end = s.length();
				}
				add(out, text(text.toString()));
				text.setLength(0);
				String inner = s.substring(i + 1, end);
				add(out, ch == '$' ? math(inner) : code(inner));
				i = end + 1;
				continue;
			}
			text.append(ch);
			i++;
		}
		add(out, text(text.toString()));
		return tidyOut(out.toString());
	}

	private static void add(StringBuilder out, String words)
	{
		if (words == null || words.trim().isEmpty())
		{
			return;
		}
		String w = words.trim();
		// punctuation attaches to the word before it
		if (out.length() > 0 && !w.isEmpty() && ",.;:!?)'".indexOf(w.charAt(0)) < 0)
		{
			out.append(' ');
		}
		out.append(w);
	}

	private static String tidyOut(String s)
	{
		s = s.replaceAll("\\s+", " ").trim();
		s = s.replaceAll("\\s+([,.;:!?])", "$1");
		s = s.replaceAll(",{2,}", ",");
		s = s.replaceAll(",\\.", ".");
		s = s.replaceAll("^[,.;: ]+", "");
		if (s.matches("[,.;:!?\\-–— ]*"))
		{
			return "";
		}
		return s;
	}

	// ------------------------------------------------------------------ plain text

	private static final Pattern MONEY = Pattern.compile("\u0002\\s*(\\d[\\d,]*(?:\\.\\d+)?)(\\s*(?:million|billion|thousand|k))?");
	private static final Pattern BIG_O = Pattern.compile("\\bO\\(([^)]*)\\)");
	private static final Pattern NUM_SLASH = Pattern.compile("(\\d)\\s*/\\s*(\\d)");
	private static final Pattern RANGE = Pattern.compile("(\\d)\\s*[–-]\\s*(\\d)");

	static String text(String t)
	{
		if (t.isEmpty())
		{
			return "";
		}
		Matcher m = MONEY.matcher(t);
		StringBuffer sb = new StringBuffer();
		while (m.find())
		{
			m.appendReplacement(sb, Matcher.quoteReplacement(m.group(1) + (m.group(2) == null ? "" : m.group(2)) + " dollars"));
		}
		m.appendTail(sb);
		t = sb.toString().replace("\u0002", " dollars ");
		t = BIG_O.matcher(t).replaceAll("O of $1");
		t = t.replaceAll("\\bO\\((?=\\w)", "O of ");
		t = t.replace("e.g.", "for example").replace("i.e.", "that is").replace("etc.", "and so on.");
		t = t.replaceAll("\\bvs\\.?(?=\\s|$)", "versus");
		t = t.replace("→", " to ").replace("->", " to ").replace("=>", " to ").replace("⇒", " so ");
		t = t.replace("×", " times ").replace("÷", " divided by ").replace("≈", " about ").replace("≤", " at most ").replace("≥", " at least ")
				.replace("≠", " is not ").replace("±", " plus or minus ").replace("∞", " infinity ").replace("√", " square root of ").replace("π", " pi ")
				.replace("∧", " and ").replace("∨", " or ").replace("¬", " not ").replace("∀", " for all ").replace("∃", " there exists ")
				.replace("∈", " in ").replace("∉", " not in ").replace("∪", " union ").replace("∩", " intersect ").replace("⊆", " subset of ")
				.replace("∅", " the empty set ").replace("⇔", " if and only if ").replace("↔", " if and only if ").replace("σ", " sigma ").replace("μ", " mu ").replace("λ", " lambda ").replace("Δ", " delta ").replace("…", "...").replace("·", ",");
		t = t.replace("—", ", ").replace("✗", "").replace("•", "").replace("▶", "").replace("◀", "").replace("✓", "").replace("★", "");
		t = t.replaceAll("\\bd([A-Za-z])/d([A-Za-z])\\b", "d $1 by d $2");
		t = t.replaceAll("\\|([\\w.]+)\\|", "the absolute value of $1");
		t = t.replaceAll("(?<=[a-z0-9])\\.(?=[a-zA-Z])", " dot ");
		t = CAMEL.matcher(t).replaceAll(" ");
		t = t.replace(">=", " at least ").replace("<=", " at most ")
				.replace(">", " is greater than ").replace("<", " is less than ").replace("~", " follows ").replace("{", " ").replace("}", " ");
		t = RANGE.matcher(t).replaceAll("$1 to $2");
		t = t.replace("–", ", ");
		t = NUM_SLASH.matcher(t).replaceAll("$1 over $2");
		t = t.replace("%", " percent").replace("&", " and ").replace("#", " number ").replace("+", " plus ").replace("=", " equals ");
		t = t.replace("/", " or ").replace("|", ", ").replace("*", "").replace("_", " ").replace("(", " ").replace(")", " ").replace("[", " ").replace("]", " ")
				.replace("\"", "").replace("“", "").replace("”", "");
		return t.replaceAll("\\s+", " ").trim();
	}

	// ------------------------------------------------------------------ code

	private static final Pattern CAMEL = Pattern.compile("(?<=[a-z0-9])(?=[A-Z])");

	static String code(String c)
	{
		String t = c;
		t = t.replace("[]", " array ").replace("<=", " at most ").replace(">=", " at least ").replace("==", " equals ").replace("!=", " not equal to ")
				.replace("&&", " and ").replace("||", " or ").replace("++", " plus plus ").replace("--", " minus minus ").replace("->", " arrow ")
				.replace(">>>", " shift right ").replace(">>", " shift right ").replace("<<", " shift left ").replace("+=", " plus equals ")
				.replace("-=", " minus equals ");
		t = t.replaceAll("(\\w)<", "$1 of ").replace(">", " ").replace("<", " less than ");
		t = t.replace("[", " at ").replace("]", " ").replace("(", " ").replace(")", " ").replace("{", " ").replace("}", " ").replace(";", ",")
				.replace(".", " dot ").replace("=", " equals ").replace("+", " plus ").replace("*", " times ").replace("/", " divided by ").replace("%", " mod ")
				.replace("!", " not ").replace("&", " and ").replace("|", " or ").replace("^", " x or ").replace("_", " ").replace("\"", " ").replace("'", " ");
		t = t.replaceAll("(?<=\\s|^)-(?=\\w)", " minus ").replace("-", " minus ");
		t = CAMEL.matcher(t).replaceAll(" ");
		return t.replaceAll("\\s+", " ").trim();
	}

	// ------------------------------------------------------------------ math

	/** A parsed piece of math: a command with arguments, a group, a number, a letter, or a symbol. */
	private static final class Node {
		String kind;   // cmd, group, num, letter, word, sym
		String text;
		List<List<Node>> args = new ArrayList<>();
		String raw;    // \text{...} and \mat{...} bodies
		List<Node> sup;
		List<Node> sub;
		List<Node> opt;   // \sqrt[3]{...}
	}

	private static final Set<String> TWO_ARGS = Set.of("frac", "dfrac", "tfrac", "binom");
	private static final Set<String> ONE_ARG = Set.of("sqrt", "bar", "overline", "hat", "widehat", "vec", "tilde", "pmod", "mathbf", "boldsymbol", "mathit");
	private static final Set<String> RAW_ARG = Set.of("text", "mathrm", "textbf", "operatorname", "mat", "vmat", "textit");
	private static final Set<String> SILENT = Set.of("left", "right", "displaystyle", ",", ";", "!", ":", "quad", "qquad", " ", "big", "Big", "bigg", "limits");
	private static final Set<String> WORDS = Set.of("Var", "Cov", "Corr", "SD", "SE", "std", "max", "min", "log", "ln", "sin", "cos", "tan", "exp", "mod",
			"gcd", "lcm", "det", "tr", "rank", "Pr", "sign", "abs", "argmax", "argmin", "Bin", "Poisson", "Geom", "Exp", "Unif", "Bernoulli", "Normal",
			"VaR", "EV", "PV", "FV", "pdf", "cdf", "and", "or", "if", "else", "otherwise", "for", "all", "dx", "dy", "dt", "du", "dz", "dA",
			"left", "right", "rows", "cols");
	private static final Set<String> FUNC_LETTERS = Set.of("f", "g", "h", "F", "G", "H", "P", "E", "L", "N", "C", "Phi", "phi", "Var", "Cov", "Corr", "SD",
			"SE", "Pr", "Bin", "Poisson", "Geom", "Exp", "Unif", "Normal", "VaR", "PV", "gcd", "lcm", "max", "min", "log", "ln", "sin", "cos", "tan", "exp",
			"det", "tr", "rank");
	private static final Map<String, String> CMD = new HashMap<>();
	private static final Map<String, String> SYM = new HashMap<>();
	static
	{
		String[] greek = { "alpha", "beta", "gamma", "delta", "epsilon", "varepsilon", "zeta", "eta", "theta", "vartheta", "iota", "kappa", "lambda", "mu", "nu",
				"xi", "pi", "rho", "sigma", "tau", "upsilon", "phi", "varphi", "chi", "psi", "omega" };
		for (String gk : greek)
		{
			CMD.put(gk, gk.replace("var", ""));
			CMD.put(Character.toUpperCase(gk.charAt(0)) + gk.substring(1), gk.replace("var", ""));
		}
		String[][] c = { { "times", "times" }, { "cdot", "times" }, { "div", "divided by" }, { "pm", "plus or minus" }, { "mp", "minus or plus" },
				{ "to", "goes to" }, { "rightarrow", "goes to" }, { "infty", "infinity" }, { "approx", "is about" }, { "sim", "follows" },
				{ "propto", "is proportional to" }, { "le", "is less than or equal to" }, { "leq", "is less than or equal to" },
				{ "ge", "is greater than or equal to" }, { "geq", "is greater than or equal to" }, { "ne", "is not equal to" }, { "neq", "is not equal to" },
				{ "lt", "is less than" }, { "gt", "is greater than" }, { "equiv", "is equivalent to" }, { "ldots", "and so on" }, { "cdots", "and so on" },
				{ "dots", "and so on" }, { "land", "and" }, { "wedge", "and" }, { "lor", "or" }, { "vee", "or" }, { "lnot", "not" }, { "neg", "not" },
				{ "oplus", "ex or" }, { "Rightarrow", "implies" }, { "implies", "implies" }, { "Leftrightarrow", "if and only if" },
				{ "leftrightarrow", "if and only if" }, { "iff", "if and only if" }, { "forall", "for all" }, { "exists", "there exists" },
				{ "in", "in" }, { "notin", "is not in" }, { "subseteq", "is a subset of" }, { "subset", "is a subset of" }, { "cup", "union" },
				{ "cap", "intersect" }, { "setminus", "minus" }, { "emptyset", "the empty set" }, { "varnothing", "the empty set" }, { "mid", "given" },
				{ "vert", "given" }, { "partial", "partial" }, { "nabla", "the gradient of" }, { "prime", "prime" }, { "circ", "degrees" },
				{ "star", "star" }, { "%", "percent" }, { "$", "dollars" }, { "{", "" }, { "}", "" }, { "#", "number" }, { "&", "and" },
				{ "sin", "sine" }, { "cos", "cosine" }, { "tan", "tangent" }, { "sec", "secant" }, { "csc", "cosecant" }, { "cot", "cotangent" },
				{ "ln", "natural log" }, { "log", "log" }, { "exp", "exp" }, { "max", "the max" }, { "min", "the min" }, { "gcd", "the GCD" },
				{ "lcm", "the LCM" }, { "det", "the determinant" }, { "Pr", "the probability" }, { "bmod", "mod" }, { "lfloor", "the floor of" },
				{ "rfloor", "," }, { "lceil", "the ceiling of" }, { "rceil", "," }, { "langle", "" }, { "rangle", "" }, { "uparrow", "up" },
				{ "downarrow", "down" }, { "checkmark", "" }, { "cdotp", "times" }, { "ast", "times" }, { "perp", "is perpendicular to" },
				{ "parallel", "is parallel to" }, { "angle", "angle" }, { "triangle", "triangle" }, { "deg", "degrees" } };
		for (String[] p : c)
		{
			CMD.put(p[0], p[1]);
		}
		String[][] s = { { "+", "plus" }, { "-", "minus" }, { "=", "equals" }, { "<", "is less than" }, { ">", "is greater than" }, { "*", "times" },
				{ "/", "over" }, { ",", "," }, { ";", ";" }, { ":", "," }, { "!", "factorial" }, { "'", "prime" }, { "%", "percent" }, { "~", "" },
				{ "≤", "is less than or equal to" }, { "≥", "is greater than or equal to" }, { "≠", "is not equal to" }, { "≈", "is about" },
				{ "×", "times" }, { "·", "times" }, { "→", "goes to" }, { "∞", "infinity" }, { "−", "minus" }, { "…", "and so on" }, { "?", "what" } };
		for (String[] p : s)
		{
			SYM.put(p[0], p[1]);
		}
	}

	static String math(String tex)
	{
		String t = MathText.tidy(tex);
		Parser p = new Parser(t);
		List<Node> seq = p.seq('\0');
		boolean modular = t.contains("\\pmod") || t.contains("\\bmod") || t.contains("mod ");
		String out = new Speaker(modular).seq(seq);
		return out.replaceAll("\\s+", " ").replaceAll("\\s+([,;.])", "$1").replaceAll(",{2,}", ",").replaceAll("^[, ]+|[, ]+$", "").trim();
	}

	private static final class Parser {
		final String s;
		int i;

		Parser(String s)
		{
			this.s = s;
		}

		List<Node> seq(char stop)
		{
			List<Node> out = new ArrayList<>();
			while (i < s.length())
			{
				char c = s.charAt(i);
				if (c == stop)
				{
					i++;
					return out;
				}
				if (c == ' ')
				{
					i++;
					continue;
				}
				if ((c == '^' || c == '_') && !out.isEmpty())
				{
					i++;
					List<Node> a = atom();
					Node last = out.get(out.size() - 1);
					if (c == '^')
					{
						if (last.sup != null)
						{
							Node wrap = group(List.of(last));
							out.set(out.size() - 1, wrap);
							last = wrap;
						}
						last.sup = a;
					}
					else
					{
						last.sub = a;
					}
					continue;
				}
				Node n = node();
				if (n != null)
				{
					out.add(n);
				}
			}
			return out;
		}

		private static Node group(List<Node> items)
		{
			Node g = new Node();
			g.kind = "group";
			g.args.add(items);
			return g;
		}

		/** The argument of ^, _ or a command: a {group}, or one token. */
		List<Node> atom()
		{
			while (i < s.length() && s.charAt(i) == ' ')
			{
				i++;
			}
			if (i < s.length() && s.charAt(i) == '{')
			{
				i++;
				return seq('}');
			}
			if (i < s.length() && Character.isDigit(s.charAt(i)))
			{
				// a single digit after ^ or _ (x^23 is rare; x^2 is common)
				Node n = new Node();
				n.kind = "num";
				n.text = String.valueOf(s.charAt(i++));
				return List.of(n);
			}
			Node n = node();
			return n == null ? new ArrayList<>() : new ArrayList<>(List.of(n));
		}

		String rawBraces()
		{
			while (i < s.length() && s.charAt(i) == ' ')
			{
				i++;
			}
			if (i >= s.length() || s.charAt(i) != '{')
			{
				return "";
			}
			int depth = 0;
			int start = i + 1;
			for (; i < s.length(); i++)
			{
				char c = s.charAt(i);
				if (c == '{')
				{
					depth++;
				}
				else if (c == '}' && --depth == 0)
				{
					return s.substring(start, i++);
				}
			}
			return s.substring(start);
		}

		Node node()
		{
			if (i >= s.length())
			{
				return null;
			}
			char c = s.charAt(i);
			Node n = new Node();
			if (c == '\\')
			{
				i++;
				if (i >= s.length())
				{
					return null;
				}
				int st = i;
				if (Character.isLetter(s.charAt(i)))
				{
					while (i < s.length() && Character.isLetter(s.charAt(i)))
					{
						i++;
					}
				}
				else
				{
					i++;
				}
				String name = s.substring(st, i);
				n.kind = "cmd";
				n.text = name;
				if (name.equals("\\"))
				{
					n.kind = "sym";
					n.text = ";";
					return n;
				}
				if (TWO_ARGS.contains(name))
				{
					n.args.add(atom());
					n.args.add(atom());
				}
				else if (name.equals("sqrt"))
				{
					if (i < s.length() && s.charAt(i) == '[')
					{
						i++;
						n.opt = seq(']');
					}
					n.args.add(atom());
				}
				else if (ONE_ARG.contains(name))
				{
					n.args.add(atom());
				}
				else if (RAW_ARG.contains(name))
				{
					n.raw = rawBraces();
					if (!name.contains("mat") && WORDS.contains(n.raw.trim()))
					{
						n.kind = "word";
						n.text = n.raw.trim();
					}
				}
				return n;
			}
			if (c == '{')
			{
				i++;
				n.kind = "group";
				n.args.add(seq('}'));
				return n;
			}
			if (Character.isDigit(c) || (c == '.' && i + 1 < s.length() && Character.isDigit(s.charAt(i + 1))))
			{
				int st = i;
				while (i < s.length() && (Character.isDigit(s.charAt(i)) || (s.charAt(i) == '.' && i + 1 < s.length() && Character.isDigit(s.charAt(i + 1)))
						|| (s.charAt(i) == ',' && i + 3 < s.length() && Character.isDigit(s.charAt(i + 1)) && Character.isDigit(s.charAt(i + 2))
								&& Character.isDigit(s.charAt(i + 3)) && (i + 4 >= s.length() || !Character.isDigit(s.charAt(i + 4))))))
				{
					i++;
				}
				n.kind = "num";
				n.text = s.substring(st, i);
				return n;
			}
			if (Character.isLetter(c))
			{
				int st = i;
				while (i < s.length() && Character.isLetter(s.charAt(i)))
				{
					i++;
				}
				String w = s.substring(st, i);
				if (w.length() > 1 && WORDS.contains(w))
				{
					n.kind = "word";
					n.text = w;
					return n;
				}
				// letters next to each other are separate variables: xy is x times y
				i = st + 1;
				n.kind = "letter";
				n.text = String.valueOf(c);
				return n;
			}
			i++;
			n.kind = "sym";
			n.text = String.valueOf(c);
			return n;
		}
	}

	private static final class Speaker {
		final boolean modular;

		Speaker(boolean modular)
		{
			this.modular = modular;
		}

		/** A short thing (one number or letter) can be read without pauses around it. */
		private static boolean simple(List<Node> seq)
		{
			if (seq == null || seq.size() != 1)
			{
				return false;
			}
			Node n = seq.get(0);
			return (n.kind.equals("num") || n.kind.equals("letter") || (n.kind.equals("cmd") && CMD.containsKey(n.text) && n.args.isEmpty()))
					&& n.sup == null && n.sub == null;
		}

		/** Short and without + - = inside: reads fine with no pause, like "sine x" or "2 sigma". */
		private static boolean plain(List<Node> seq)
		{
			if (seq == null || seq.isEmpty() || seq.size() > 3)
			{
				return false;
			}
			for (Node n : seq)
			{
				if (n.kind.equals("sym") && !n.text.equals("'"))
				{
					return false;
				}
				if (n.kind.equals("cmd") && (Set.of("frac", "dfrac", "tfrac", "sum", "int", "prod", "lim", "mat", "vmat", "sqrt").contains(n.text) || isRelation(n.text)))
				{
					return false;
				}
				if (n.sup != null && !simple(n.sup) || n.sub != null && !simple(n.sub))
				{
					return false;
				}
			}
			return true;
		}

		String seq(List<Node> seq)
		{
			StringBuilder b = new StringBuilder();
			int absOpen = 0;
			int funcDepth = 0;
			java.util.ArrayDeque<String> parens = new java.util.ArrayDeque<>();
			for (int k = 0; k < seq.size(); k++)
			{
				Node n = seq.get(k);
				Node prev = k > 0 ? seq.get(k - 1) : null;
				Node next = k + 1 < seq.size() ? seq.get(k + 1) : null;
				if (n.kind.equals("sym"))
				{
					String c = n.text;
					if (c.equals("(") || c.equals("["))
					{
						int back = k - 1;
						while (back >= 0 && seq.get(back).kind.equals("sym") && seq.get(back).text.equals("'"))
						{
							back--;   // f'(x), f''(x)
						}
						if (back >= 0 && back < k - 1)
						{
							prev = seq.get(back);
						}
						if (prev != null && isFunc(prev) && prev.sup == null && !(isCapital(prev) && closesWithPower(seq, k)))
						{
							b.append(" of ");
							parens.push("func");
							funcDepth++;
						}
						else if (prev != null && (prev.kind.equals("num") || prev.kind.equals("letter") || (prev.kind.equals("sym") && (prev.text.equals(")") || prev.text.equals("]")))))
						{
							b.append(", times ");
							parens.push("group");
						}
						else
						{
							parens.push("group");
						}
						continue;
					}
					if (c.equals(")") || c.equals("]"))
					{
						String kind = parens.isEmpty() ? "group" : parens.pop();
						if (kind.equals("func"))
						{
							funcDepth--;
						}
						if (n.sup != null)
						{
							b.append(", ").append(power(n.sup, null));
						}
						else if (next != null && !(next.kind.equals("sym") && ",;=<>".contains(next.text)))
						{
							b.append(",");
						}
						continue;
					}
					if (c.equals("|"))
					{
						if (funcDepth > 0)
						{
							b.append(" given ");
						}
						else if (absOpen == 0)
						{
							b.append(" the absolute value of ");
							absOpen = 1;
						}
						else
						{
							b.append(",");
							absOpen = 0;
						}
						continue;
					}
					if (c.equals("-") && (prev == null || (prev.kind.equals("sym") && "(=<>,[".contains(prev.text)) || (prev.kind.equals("cmd") && isRelation(prev.text))))
					{
						b.append(" negative ");
						continue;
					}
					String w = SYM.get(c);
					b.append(' ').append(w == null ? c : w).append(' ');
					if (n.sup != null)
					{
						b.append(power(n.sup, null));
					}
					continue;
				}
				b.append(' ').append(node(n, next)).append(' ');
			}
			return b.toString();
		}

		private static boolean isRelation(String cmd)
		{
			return Set.of("le", "leq", "ge", "geq", "ne", "neq", "approx", "equiv", "to", "in", "times", "cdot", "div", "pm").contains(cmd);
		}

		/** T(n), O(n), Q(x): a capital letter before a bracket is a function... */
		private static boolean isCapital(Node n)
		{
			return n.kind.equals("letter") && Character.isUpperCase(n.text.charAt(0)) && !FUNC_LETTERS.contains(n.text)
					&& !"ABM".contains(n.text);   // A(1, 1): a matrix times a vector
		}

		/** ...unless the bracket is raised to a power, as in A(-1)^n, where it's a number times a power. */
		private static boolean closesWithPower(List<Node> seq, int open)
		{
			int depth = 0;
			for (int j = open; j < seq.size(); j++)
			{
				Node n = seq.get(j);
				if (!n.kind.equals("sym"))
				{
					continue;
				}
				if (n.text.equals("(") || n.text.equals("["))
				{
					depth++;
				}
				else if ((n.text.equals(")") || n.text.equals("]")) && --depth == 0)
				{
					return n.sup != null;
				}
			}
			return false;
		}

		private static boolean isFunc(Node n)
		{
			if (n.kind.equals("letter") || n.kind.equals("word"))
			{
				return FUNC_LETTERS.contains(n.text) || isCapital(n);
			}
			if (n.kind.equals("cmd"))
			{
				return FUNC_LETTERS.contains(n.text) || Set.of("sin", "cos", "tan", "ln", "log", "exp", "max", "min", "gcd", "lcm", "det", "Pr", "Phi", "phi").contains(n.text);
			}
			return n.kind.equals("letter") && n.sup != null && n.sup.size() == 1 && "'".equals(n.sup.get(0).text);
		}

		private String letter(String l)
		{
			if (l.equals("a") || l.equals("A"))
			{
				return "eh";   // the voice reads a lone "a" as the article "uh"
			}
			return l;
		}

		private String word(String w)
		{
			switch (w)
			{
			case "Var":
				return "the variance";
			case "Cov":
				return "the covariance";
			case "Corr":
				return "the correlation";
			case "SD":
			case "std":
				return "the standard deviation";
			case "SE":
				return "the standard error";
			case "dx":
			case "dy":
			case "dt":
			case "du":
			case "dz":
			case "dA":
				return "d " + w.substring(1);
			case "ln":
				return "natural log";
			case "sin":
				return "sine";
			case "cos":
				return "cosine";
			case "tan":
				return "tangent";
			case "Pr":
				return "the probability";
			case "mod":
				return "mod";
			case "VaR":
				return "value at risk";
			case "EV":
				return "E V";
			case "PV":
				return "P V";
			case "FV":
				return "F V";
			default:
				return w;
			}
		}

		/** What a superscript says: squared, cubed, transpose, inverse, prime, or "to the ...". */
		private String power(List<Node> sup, Node base)
		{
			if (sup.size() == 1)
			{
				Node e = sup.get(0);
				if (e.kind.equals("num") && e.text.equals("2"))
				{
					return "squared";
				}
				if (e.kind.equals("num") && e.text.equals("3"))
				{
					return "cubed";
				}
				if (e.kind.equals("letter") && e.text.equals("T"))
				{
					return "transpose";
				}
				if (e.kind.equals("sym") && e.text.equals("'"))
				{
					return "prime";
				}
				if (e.kind.equals("cmd") && e.text.equals("prime"))
				{
					return "prime";
				}
				if (e.kind.equals("cmd") && e.text.equals("circ"))
				{
					return "degrees";
				}
				if (e.kind.equals("sym") && e.text.equals("*"))
				{
					return "star";
				}
			}
			if (sup.size() == 2 && sup.get(0).kind.equals("sym") && sup.get(0).text.equals("-") && sup.get(1).kind.equals("num") && sup.get(1).text.equals("1")
					&& base != null && base.kind.equals("letter") && Character.isUpperCase(base.text.charAt(0)))
			{
				return "inverse";
			}
			if (sup.size() == 2 && sup.get(0).kind.equals("sym") && sup.get(0).text.equals("'") && sup.get(1).kind.equals("sym") && sup.get(1).text.equals("'"))
			{
				return "double prime";
			}
			String inner = seq(sup).trim();
			return simple(sup) ? "to the " + inner : "to the power " + inner + ",";
		}

		private String node(Node n, Node next)
		{
			String base = core(n, next);
			StringBuilder b = new StringBuilder(base);
			boolean bigOp = n.kind.equals("cmd") && Set.of("sum", "prod", "int", "lim", "oint", "iint", "max", "min").contains(n.text);
			if (n.sub != null && !bigOp)
			{
				if (n.kind.equals("cmd") && n.text.equals("log"))
				{
					b.append(" base ").append(seq(n.sub).trim());
				}
				else
				{
					b.append(" sub ").append(seq(n.sub).trim());
				}
			}
			if (n.sup != null && !bigOp)
			{
				b.append(' ').append(power(n.sup, n));
			}
			return b.toString();
		}

		private String core(Node n, Node next)
		{
			switch (n.kind)
			{
			case "num":
				return n.text;
			case "letter":
				return letter(n.text);
			case "word":
				return word(n.text);
			case "group":
			{
				List<Node> in = n.args.get(0);
				String s = seq(in).trim();
				return simple(in) || n.sup == null ? s : s + ",";
			}
			default:
				break;
			}
			String c = n.text;
			switch (c)
			{
			case "frac":
			case "dfrac":
			case "tfrac":
			{
				List<Node> a = n.args.get(0);
				List<Node> d = n.args.get(1);
				String as = seq(a).trim();
				String ds = seq(d).trim();
				if (as.startsWith("d ") || as.startsWith("partial "))
				{
					return as + " by " + ds;   // d y by d x
				}
				if (as.equals("d") || as.equals("partial"))
				{
					return as + " by " + ds + (next != null ? " of" : "");   // the operator d/dx applied to what follows
				}
				if (simple(a) && simple(d))
				{
					return as + " over " + ds;
				}
				return (plain(a) ? as : "the fraction " + as + ",") + " over " + ds + (plain(d) ? "" : ",");
			}
			case "binom":
				return seq(n.args.get(0)).trim() + " choose " + seq(n.args.get(1)).trim();
			case "sqrt":
			{
				List<Node> a = n.args.get(0);
				String root = "the square root of ";
				if (n.opt != null)
				{
					String o = seq(n.opt).trim();
					root = o.equals("3") ? "the cube root of " : "the " + o + "th root of ";
				}
				return root + seq(a).trim() + (simple(a) ? "" : ",");
			}
			case "bar":
			case "overline":
				return seq(n.args.get(0)).trim() + " bar";
			case "hat":
			case "widehat":
				return seq(n.args.get(0)).trim() + " hat";
			case "tilde":
				return seq(n.args.get(0)).trim() + " tilde";
			case "vec":
				return "vector " + seq(n.args.get(0)).trim();
			case "mathbf":
			case "boldsymbol":
			case "mathit":
				return seq(n.args.get(0)).trim();
			case "pmod":
				return "mod " + seq(n.args.get(0)).trim();
			case "text":
			case "mathrm":
			case "textbf":
			case "textit":
			case "operatorname":
				return text(n.raw == null ? "" : n.raw);
			case "mat":
			case "vmat":
			{
				String[] rows = (n.raw == null ? "" : n.raw).split(";");
				StringBuilder b = new StringBuilder(c.equals("vmat") ? "the determinant of the matrix with rows " : "the matrix with rows ");
				for (int r = 0; r < rows.length; r++)
				{
					if (r > 0)
					{
						b.append(r == rows.length - 1 ? "; and " : "; ");
					}
					String[] cs = rows[r].split(",");
					for (int k = 0; k < cs.length; k++)
					{
						b.append(k == 0 ? "" : ", ").append(math(cs[k].trim()));
					}
				}
				return b.append(",").toString();
			}
			case "sum":
			case "prod":
			case "int":
			case "iint":
			case "oint":
			{
				String w = c.equals("sum") ? "the sum" : c.equals("prod") ? "the product" : c.equals("iint") ? "the double integral" : "the integral";
				StringBuilder b = new StringBuilder(w);
				if (n.sub != null)
				{
					b.append(" from ").append(seq(n.sub).trim());
				}
				if (n.sup != null)
				{
					b.append(" to ").append(seq(n.sup).trim());
				}
				return b.append(" of").toString();
			}
			case "lim":
				return n.sub == null ? "the limit of" : "the limit as " + seq(n.sub).trim() + ", of";
			case "max":
			case "min":
				return "the " + c + (n.sub == null ? "" : " over " + seq(n.sub).trim()) + (next != null && next.kind.equals("sym") && next.text.equals("(") ? "" : " of");
			case "equiv":
				return modular ? "is congruent to" : "is equivalent to";
			case "Phi":
			case "phi":
				return "phi";
			default:
				break;
			}
			String w = CMD.get(c);
			if (w != null)
			{
				if (Set.of("det", "gcd", "lcm", "Pr", "ln").contains(c) && next != null && !(next.kind.equals("sym") && "([".contains(next.text)))
				{
					return w + " of";
				}
				return w;
			}
			if (SILENT.contains(c))
			{
				return "";
			}
			return c;
		}
	}
}
