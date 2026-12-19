package roadToQuant;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Random;
import java.util.Set;

/**
 * Typed math, the way you'd write it on a calculator: 3x^2 cos(x^3), e^(2t), sqrt(x)/2, ln|x| as ln(abs(x)), 5!, 3/8,
 * 40%, 2pi. Multiplication can be left out (2x, 3sin(x), (x+1)(x-1), xy). Answers are checked by value: two
 * expressions are the same answer if they agree at a handful of random points, so any equivalent form counts.
 */
final class Expr {

	/** A parsed expression. */
	interface Node {
		double eval(Map<String, Double> env);
	}

	private final Node root;
	final String source;
	final Set<String> vars = new LinkedHashSet<>();

	private Expr(String source, Node root)
	{
		this.source = source;
		this.root = root;
	}

	double eval(Map<String, Double> env)
	{
		return root.eval(env);
	}

	double value()
	{
		return root.eval(new HashMap<>());
	}

	double at(String var, double v)
	{
		Map<String, Double> env = new HashMap<>();
		env.put(var, v);
		return root.eval(env);
	}

	/** Parses, or throws IllegalArgumentException with a short reason a person can act on. */
	static Expr parse(String s)
	{
		Parser p = new Parser(s);
		Node n = p.expr();
		p.skip();
		if (p.i < p.s.length())
		{
			throw new IllegalArgumentException("Didn't expect \"" + p.s.charAt(p.i) + "\" there");
		}
		Expr e = new Expr(s, n);
		e.vars.addAll(p.vars);
		return e;
	}

	/** Parses, or null. */
	static Expr tryParse(String s)
	{
		try
		{
			return parse(s);
		}
		catch (RuntimeException e)
		{
			return null;
		}
	}

	// ------------------------------------------------------------------ comparing

	static boolean close(double a, double b, double rel)
	{
		if (Double.isNaN(a) || Double.isNaN(b) || Double.isInfinite(a) || Double.isInfinite(b))
		{
			return false;
		}
		return Math.abs(a - b) <= rel * Math.max(1, Math.max(Math.abs(a), Math.abs(b))) + 1e-12;
	}

	/**
	 * Same function of the given variables: agrees at random points in [lo, hi] for each variable. With
	 * upToConstant, the difference only has to be the same everywhere (for antiderivatives, +C optional).
	 */
	static boolean equivalent(Expr user, Expr truth, String[] varNames, double lo, double hi, boolean upToConstant)
	{
		Random r = new Random(1234567L);
		int good = 0;
		double offset = Double.NaN;
		for (int tries = 0; tries < 60 && good < 9; tries++)
		{
			Map<String, Double> env = new HashMap<>();
			for (String v : varNames)
			{
				env.put(v, lo + (hi - lo) * r.nextDouble());
			}
			env.put("C", 0.0);
			double t = truth.eval(env);
			if (Double.isNaN(t) || Double.isInfinite(t) || Math.abs(t) > 1e9)
			{
				continue;
			}
			double u = user.eval(env);
			if (upToConstant)
			{
				double d = u - t;
				if (Double.isNaN(offset))
				{
					offset = d;
				}
				if (Double.isNaN(d) || Math.abs(d - offset) > 1e-7 * Math.max(1, Math.max(Math.abs(t), Math.abs(u))))
				{
					return false;
				}
			}
			else if (!close(u, t, 1e-7))
			{
				return false;
			}
			good++;
		}
		return good >= 4;
	}

	/** Variables used that aren't allowed (C is always fine). */
	static List<String> strayVars(Expr e, String[] allowed)
	{
		List<String> out = new ArrayList<>();
		for (String v : e.vars)
		{
			boolean ok = v.equals("C");
			for (String a : allowed)
			{
				ok |= a.equals(v);
			}
			if (!ok)
			{
				out.add(v);
			}
		}
		return out;
	}

	/** "[1, 2; 3, 4]", "(1, 2)", "1, 2" -> rows of numbers. Each entry can be an expression. */
	static double[][] matrix(String s)
	{
		String[][] cells = cells(s);
		double[][] out = new double[cells.length][];
		for (int i = 0; i < cells.length; i++)
		{
			out[i] = new double[cells[i].length];
			for (int j = 0; j < cells[i].length; j++)
			{
				Expr e = parse(cells[i][j]);
				if (!e.vars.isEmpty())
				{
					throw new IllegalArgumentException("Entries should be numbers");
				}
				out[i][j] = e.value();
			}
		}
		return out;
	}

	/** The entries as typed, row by row. */
	static String[][] cells(String s)
	{
		String t = s.trim();
		while ((t.startsWith("[") && t.endsWith("]")) || (t.startsWith("(") && t.endsWith(")") && !t.substring(1).contains("(")) || (t.startsWith("<") && t.endsWith(">")))
		{
			t = t.substring(1, t.length() - 1).trim();
		}
		// [[1,2],[3,4]] style
		t = t.replace("],[", ";").replace("], [", ";").replace("] [", ";").replace("[", "").replace("]", "");
		String[] rows = t.split("[;\\n]");
		String[][] out = new String[rows.length][];
		for (int i = 0; i < rows.length; i++)
		{
			String[] cells = rows[i].trim().split(rows[i].contains(",") ? "," : "\\s+");
			out[i] = new String[cells.length];
			for (int j = 0; j < cells.length; j++)
			{
				if (cells[j].trim().isEmpty())
				{
					throw new IllegalArgumentException("An entry is empty");
				}
				out[i][j] = cells[j].trim();
			}
		}
		return out;
	}

	// ------------------------------------------------------------------ parser

	private static final String[] FUNCS = { "arcsin", "arccos", "arctan", "sinh", "cosh", "tanh", "asin", "acos", "atan", "sqrt", "cbrt", "sin", "cos",
			"tan", "sec", "csc", "cot", "exp", "abs", "log", "ln", "Phi" };

	private static final class Parser {
		final String s;
		int i;
		final Set<String> vars = new LinkedHashSet<>();

		Parser(String raw)
		{
			String t = raw.replace('−', '-').replace('×', '*').replace('·', '*').replace('÷', '/').replace("²", "^2").replace("³", "^3")
					.replace("π", "pi").replace("√", "sqrt").replace("∞", "inf").replace('[', '(').replace(']', ')').replace('{', '(').replace('}', ')')
					.replace("**", "^");
			if (t.trim().isEmpty())
			{
				throw new IllegalArgumentException("Type an answer first");
			}
			s = t;
		}

		void skip()
		{
			while (i < s.length() && Character.isWhitespace(s.charAt(i)))
			{
				i++;
			}
		}

		boolean eat(char c)
		{
			skip();
			if (i < s.length() && s.charAt(i) == c)
			{
				i++;
				return true;
			}
			return false;
		}

		char peek()
		{
			skip();
			return i < s.length() ? s.charAt(i) : 0;
		}

		Node expr()
		{
			Node n = term();
			while (true)
			{
				char c = peek();
				if (c == '+')
				{
					i++;
					Node a = n;
					Node b = term();
					n = env -> a.eval(env) + b.eval(env);
				}
				else if (c == '-')
				{
					i++;
					Node a = n;
					Node b = term();
					n = env -> a.eval(env) - b.eval(env);
				}
				else
				{
					return n;
				}
			}
		}

		boolean startsFactor()
		{
			char c = peek();
			return Character.isDigit(c) || c == '.' || Character.isLetter(c) || c == '(';
		}

		Node term()
		{
			Node n = unary();
			while (true)
			{
				char c = peek();
				if (c == '*')
				{
					i++;
					Node a = n;
					Node b = unary();
					n = env -> a.eval(env) * b.eval(env);
				}
				else if (c == '/')
				{
					i++;
					Node a = n;
					Node b = unary();
					n = env -> a.eval(env) / b.eval(env);
				}
				else if (startsFactor())
				{
					Node a = n;
					Node b = power();
					n = env -> a.eval(env) * b.eval(env);
				}
				else
				{
					return n;
				}
			}
		}

		Node unary()
		{
			if (eat('-'))
			{
				Node a = unary();
				return env -> -a.eval(env);
			}
			if (eat('+'))
			{
				return unary();
			}
			return power();
		}

		Node power()
		{
			Node base = postfix();
			if (eat('^'))
			{
				Node ex = unary();
				return env -> Math.pow(base.eval(env), ex.eval(env));
			}
			return base;
		}

		Node postfix()
		{
			Node n = primary();
			while (true)
			{
				if (eat('!'))
				{
					Node a = n;
					n = env -> factorial(a.eval(env));
				}
				else if (eat('%'))
				{
					Node a = n;
					n = env -> a.eval(env) / 100;
				}
				else
				{
					return n;
				}
			}
		}

		Node primary()
		{
			skip();
			if (i >= s.length())
			{
				throw new IllegalArgumentException("Something's missing at the end");
			}
			char c = s.charAt(i);
			if (c == '(')
			{
				i++;
				Node n = expr();
				if (!eat(')'))
				{
					throw new IllegalArgumentException("A bracket isn't closed");
				}
				return n;
			}
			if (c == '|')
			{
				i++;
				Node n = expr();
				if (!eat('|'))
				{
					throw new IllegalArgumentException("An absolute value bar isn't closed");
				}
				return env -> Math.abs(n.eval(env));
			}
			if (Character.isDigit(c) || c == '.')
			{
				int st = i;
				while (i < s.length() && (Character.isDigit(s.charAt(i)) || s.charAt(i) == '.' || (s.charAt(i) == ',' && thousands(i))))
				{
					i++;
				}
				String num = s.substring(st, i).replace(",", "");
				double v;
				try
				{
					v = Double.parseDouble(num);
				}
				catch (NumberFormatException e)
				{
					throw new IllegalArgumentException("\"" + num + "\" isn't a number");
				}
				return env -> v;
			}
			if (Character.isLetter(c))
			{
				for (String f : FUNCS)
				{
					if (s.startsWith(f, i) && !(f.equals("sec") && s.startsWith("sech", i)))
					{
						i += f.length();
						return function(f);
					}
				}
				if (s.startsWith("pi", i))
				{
					i += 2;
					return env -> Math.PI;
				}
				if (s.startsWith("inf", i))
				{
					i += 3;
					return env -> Double.POSITIVE_INFINITY;
				}
				i++;
				if (c == 'e')
				{
					return env -> Math.E;
				}
				String v = String.valueOf(c);
				vars.add(v);
				return env -> {
					Double d = env.get(v);
					if (d == null)
					{
						throw new IllegalArgumentException("Unknown letter " + v);
					}
					return d;
				};
			}
			throw new IllegalArgumentException("Didn't expect \"" + c + "\"");
		}

		/** A comma inside a number like 1,234 (followed by exactly 3 digits). */
		boolean thousands(int at)
		{
			for (int k = 1; k <= 3; k++)
			{
				if (at + k >= s.length() || !Character.isDigit(s.charAt(at + k)))
				{
					return false;
				}
			}
			return at + 4 >= s.length() || !Character.isDigit(s.charAt(at + 4));
		}

		boolean startsFunction()
		{
			skip();
			for (String f : FUNCS)
			{
				if (s.startsWith(f, i))
				{
					return true;
				}
			}
			return false;
		}

		Node function(String f)
		{
			// sin^2(x) means (sin x)^2
			Node pow = null;
			if (eat('^'))
			{
				pow = postfix();
			}
			Node arg;
			if (peek() == '(')
			{
				arg = postfix();
			}
			else
			{
				// sin 2x  ->  sin(2x): the argument runs to the next + - * / or )
				arg = power();
				while (startsFactor() && peek() != '(' && !startsFunction())
				{
					Node a = arg;
					Node b = power();
					arg = env -> a.eval(env) * b.eval(env);
				}
			}
			Node a = arg;
			Node out;
			switch (f)
			{
			case "sin":
				out = env -> Math.sin(a.eval(env));
				break;
			case "cos":
				out = env -> Math.cos(a.eval(env));
				break;
			case "tan":
				out = env -> Math.tan(a.eval(env));
				break;
			case "sec":
				out = env -> 1 / Math.cos(a.eval(env));
				break;
			case "csc":
				out = env -> 1 / Math.sin(a.eval(env));
				break;
			case "cot":
				out = env -> 1 / Math.tan(a.eval(env));
				break;
			case "arcsin":
			case "asin":
				out = env -> Math.asin(a.eval(env));
				break;
			case "arccos":
			case "acos":
				out = env -> Math.acos(a.eval(env));
				break;
			case "arctan":
			case "atan":
				out = env -> Math.atan(a.eval(env));
				break;
			case "sinh":
				out = env -> Math.sinh(a.eval(env));
				break;
			case "cosh":
				out = env -> Math.cosh(a.eval(env));
				break;
			case "tanh":
				out = env -> Math.tanh(a.eval(env));
				break;
			case "sqrt":
				out = env -> Math.sqrt(a.eval(env));
				break;
			case "cbrt":
				out = env -> Math.cbrt(a.eval(env));
				break;
			case "exp":
				out = env -> Math.exp(a.eval(env));
				break;
			case "abs":
				out = env -> Math.abs(a.eval(env));
				break;
			case "log":
				out = env -> Math.log10(a.eval(env));
				break;
			case "Phi":
				out = env -> Stats.phi(a.eval(env));
				break;
			default:
				out = env -> Math.log(a.eval(env));
			}
			if (pow != null)
			{
				Node o = out;
				Node p = pow;
				return env -> Math.pow(o.eval(env), p.eval(env));
			}
			return out;
		}
	}

	static double factorial(double x)
	{
		if (x < 0 || x != Math.floor(x) || x > 170)
		{
			return Double.NaN;
		}
		double r = 1;
		for (int k = 2; k <= x; k++)
		{
			r *= k;
		}
		return r;
	}
}
