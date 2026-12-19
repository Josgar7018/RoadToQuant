package roadToQuant;

import java.awt.Graphics2D;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

/** One generated problem (a Task) made of answer blanks, and how each kind of blank checks what you type. */
final class Quiz {

	private Quiz()
	{
	}

	/** A picture drawn above the blanks (a graph, a normal curve, a payoff diagram...). */
	interface Figure {
		void paint(Graphics2D g, int x, int y, int w, int h);

		default int height()
		{
			return 230;
		}
	}

	/** What a check found. error = couldn't read the input (doesn't count as a wrong try). */
	static final class Result {
		final boolean ok;
		final String error;

		Result(boolean ok, String error)
		{
			this.ok = ok;
			this.error = error;
		}

		static final Result RIGHT = new Result(true, null);
		static final Result WRONG = new Result(false, null);

		static Result error(String why)
		{
			return new Result(false, why);
		}
	}

	static final int NUM = 0;
	static final int EXPR = 1;
	static final int ANTI = 2;
	static final int VEC = 3;
	static final int SET = 4;
	static final int CHOICE = 5;

	/** One answer box. */
	static final class Blank {
		final int kind;
		String label = "";
		/** NUM: the answer; tol = allowed absolute error (0 = exact, decimals rounded to 3+ significant figures are fine). */
		double value;
		double tol;
		/** NUM: for estimates, accept anything within this factor of the answer (0 = off). */
		double ratio;
		String unit = "";
		/** EXPR / ANTI: the answer as typed math, its variables and the range to test them in. */
		String truth;
		String[] vars = { "x" };
		double lo = 0.3;
		double hi = 2.7;
		/** VEC / SET: the numbers (rows for a matrix). */
		double[][] mat;
		/** CHOICE: the options and the right one. */
		String[] options;
		int answer;
		/** How the answer is shown once solved or revealed (MathText). */
		String shown;
		/** Optional nudge, shown only if you ask for help. */
		String help;

		Blank(int kind)
		{
			this.kind = kind;
		}

		String placeholder()
		{
			switch (kind)
			{
			case EXPR:
				return "in terms of " + String.join(", ", vars);
			case ANTI:
				return "antiderivative (+C optional)";
			case VEC:
				return mat.length == 1 ? "e.g. 1, 2, 3" : "rows split by ;   e.g. 1, 2; 3, 4";
			case SET:
				return "all of them, split by commas";
			case CHOICE:
				return "";
			default:
				return unit.equals("%") ? "percent" : "number, fraction or expression";
			}
		}

		Result check(String input)
		{
			String in = input == null ? "" : input.trim();
			if (in.isEmpty())
			{
				return Result.error("Type an answer first");
			}
			try
			{
				switch (kind)
				{
				case CHOICE:
					return Integer.parseInt(in) == answer ? Result.RIGHT : Result.WRONG;
				case EXPR:
				case ANTI:
				{
					String t = in.replaceAll("^[a-zA-Z]'?\\s*\\(?[a-z]?\\)?\\s*=", "").replaceAll("^[yf]\\s*=", "").trim();
					t = t.replaceAll("\\+\\s*[cC]\\s*$", "");
					Expr u = Expr.parse(t);
					List<String> stray = Expr.strayVars(u, vars);
					if (!stray.isEmpty())
					{
						return Result.error("Use " + String.join(", ", vars) + " (I see " + String.join(", ", stray) + ")");
					}
					Expr tr = Expr.parse(truth);
					return Expr.equivalent(u, tr, vars, lo, hi, kind == ANTI) ? Result.RIGHT : Result.WRONG;
				}
				case VEC:
				{
					double[][] m = Expr.matrix(in);
					String[][] raw = Expr.cells(in);
					double[][] want = mat;
					if (want.length == 1 && m.length > 1 && allOneWide(m))
					{
						m = new double[][] { column(m) };
						String[] col = new String[raw.length];
						for (int i = 0; i < raw.length; i++)
						{
							col[i] = raw[i][0];
						}
						raw = new String[][] { col };
					}
					if (m.length != want.length)
					{
						return Result.error("Expected " + want.length + (want.length == 1 ? " row" : " rows") + ", got " + m.length);
					}
					for (int i = 0; i < m.length; i++)
					{
						if (m[i].length != want[i].length)
						{
							return Result.error("Expected " + want[i].length + " entries in each row");
						}
						for (int j = 0; j < m[i].length; j++)
						{
							if (!near(m[i][j], want[i][j], tol, decimal(raw[i][j])))
							{
								return Result.WRONG;
							}
						}
					}
					return Result.RIGHT;
				}
				case SET:
				{
					double[] got = flat(Expr.matrix(in));
					boolean decimals = in.contains(".");
					double[] want = flat(mat);
					if (got.length != want.length)
					{
						return want.length > got.length ? Result.error("There " + (want.length == 1 ? "is 1" : "are " + want.length) + ". You gave " + got.length)
								: Result.WRONG;
					}
					Arrays.sort(got);
					Arrays.sort(want);
					for (int k = 0; k < got.length; k++)
					{
						if (!near(got[k], want[k], decimals ? Math.max(tol, 0.0005) : tol, null))
						{
							return Result.WRONG;
						}
					}
					return Result.RIGHT;
				}
				default:
				{
					String t = in.replace("$", "").trim();
					boolean pct = t.endsWith("%");
					if (unit.equals("%") && pct)
					{
						t = t.substring(0, t.length() - 1);
					}
					Expr e = Expr.parse(t);
					if (!e.vars.isEmpty())
					{
						return Result.error("The answer is a number (no letters)");
					}
					double v = e.value();
					if (ratio > 0)
					{
						return v > 0 && v / value <= ratio && value / v <= ratio ? Result.RIGHT : Result.WRONG;
					}
					String plain = t.replace(",", "");
					if (!near(v, value, tol, plain.matches("-?\\d*\\.\\d+|-?\\d+") ? plain : null))
					{
						return Result.WRONG;
					}
					return Result.RIGHT;
				}
				}
			}
			catch (IllegalArgumentException e)
			{
				return Result.error("Couldn't read that: " + e.getMessage());
			}
		}

		/** The text if it's a plain decimal number (for the rounding allowance), else null. */
		static String decimal(String t)
		{
			String p = t.replace(",", "").trim();
			return p.matches("-?\\d*\\.\\d+|-?\\d+") ? p : null;
		}

		/** Exact (relative 1e-6), within tol, or a decimal rounded to 3+ significant figures. */
		static boolean near(double got, double want, double tol, String decimal)
		{
			if (Expr.close(got, want, 1e-6))
			{
				return true;
			}
			if (tol > 0 && Math.abs(got - want) <= tol + 1e-9)
			{
				return true;
			}
			if (decimal != null && decimal.contains("."))
			{
				int dec = decimal.length() - decimal.indexOf('.') - 1;
				String digits = decimal.replace("-", "").replace(".", "").replaceFirst("^0+", "");
				if (digits.length() >= 3 || dec >= 3)
				{
					return Math.abs(got - want) <= 0.5 * Math.pow(10, -dec) + 1e-12;
				}
			}
			// also a 3-significant-figure rounding of a long decimal, like 0.333 for 1/3
			return false;
		}

		private static boolean allOneWide(double[][] m)
		{
			for (double[] r : m)
			{
				if (r.length != 1)
				{
					return false;
				}
			}
			return true;
		}

		private static double[] column(double[][] m)
		{
			double[] out = new double[m.length];
			for (int i = 0; i < m.length; i++)
			{
				out[i] = m[i][0];
			}
			return out;
		}

		private static double[] flat(double[][] m)
		{
			int n = 0;
			for (double[] r : m)
			{
				n += r.length;
			}
			double[] out = new double[n];
			int k = 0;
			for (double[] r : m)
			{
				for (double v : r)
				{
					out[k++] = v;
				}
			}
			return out;
		}

		/** The answer as MathText (for the reveal). */
		String answerText()
		{
			if (shown != null)
			{
				return shown;
			}
			switch (kind)
			{
			case CHOICE:
				return options[answer];
			case EXPR:
			case ANTI:
				return "$" + toTex(truth) + (kind == ANTI ? " + C" : "") + "$";
			case VEC:
			case SET:
			{
				StringBuilder b = new StringBuilder("$");
				if (mat.length == 1)
				{
					for (int j = 0; j < mat[0].length; j++)
					{
						b.append(j == 0 ? "" : ", ").append(Stats.num(mat[0][j]));
					}
				}
				else
				{
					b.append("\\mat{");
					for (int i = 0; i < mat.length; i++)
					{
						for (int j = 0; j < mat[i].length; j++)
						{
							b.append(j == 0 ? (i == 0 ? "" : ";") : ",").append(Stats.num(mat[i][j]));
						}
					}
					b.append("}");
				}
				return b.append("$").toString();
			}
			default:
				return unit.equals("$") ? "$\\$" + Stats.money(value) + "$" : "$" + Stats.num(value) + "$" + (unit.isEmpty() || unit.equals("$") ? "" : " " + unit);
			}
		}
	}

	// ------------------------------------------------------------------ building blanks

	static Blank num(String label, double v)
	{
		Blank b = new Blank(NUM);
		b.label = label;
		b.value = v;
		return b;
	}

	static Blank num(String label, double v, double tol)
	{
		Blank b = num(label, v);
		b.tol = tol;
		return b;
	}

	/** An exact fraction answer: shown as \frac. */
	static Blank frac(String label, Stats.Q q)
	{
		Blank b = num(label, q.v());
		b.shown = "$" + q.tex() + "$" + (q.d == 1 ? "" : "  (≈ " + Stats.num(q.v()) + ")");
		return b;
	}

	static Blank expr(String label, String truth, String... vars)
	{
		Blank b = new Blank(EXPR);
		b.label = label;
		b.truth = truth;
		if (vars.length > 0)
		{
			b.vars = vars;
		}
		return b;
	}

	static Blank anti(String label, String truth, String var)
	{
		Blank b = new Blank(ANTI);
		b.label = label;
		b.truth = truth;
		b.vars = new String[] { var };
		return b;
	}

	static Blank vec(String label, double... v)
	{
		Blank b = new Blank(VEC);
		b.label = label;
		b.mat = new double[][] { v };
		return b;
	}

	static Blank matrix(String label, double[][] m)
	{
		Blank b = new Blank(VEC);
		b.label = label;
		b.mat = m;
		return b;
	}

	static Blank set(String label, double... v)
	{
		Blank b = new Blank(SET);
		b.label = label;
		b.mat = new double[][] { v };
		return b;
	}

	/** Options in the order given; the right one is answer. Callers shuffle with Task.shuffle if they want. */
	static Blank choice(String label, int answer, String... options)
	{
		Blank b = new Blank(CHOICE);
		b.label = label;
		b.options = options;
		b.answer = answer;
		return b;
	}

	// ------------------------------------------------------------------ a task

	static final class Task {
		String prompt;
		final List<Blank> blanks = new ArrayList<>();
		String solution = "";
		Figure figure;
		/** For speed rounds: the text shown big ("37 × 8"). */
		String quick;
		/** Code that goes with it (shown in a code box under the prompt). */
		String code;

		Task(String prompt)
		{
			this.prompt = prompt;
		}

		Task add(Blank b)
		{
			blanks.add(b);
			return this;
		}

		Task solution(String s)
		{
			solution = s;
			return this;
		}

		Task figure(Figure f)
		{
			figure = f;
			return this;
		}
	}

	/** A speed-round question: big text, one number. */
	static Task quick(String text, double answer)
	{
		Task t = new Task(text);
		t.quick = text;
		t.add(num("", answer));
		return t;
	}

	/** A multiple-choice question with the options shuffled. */
	static Task mc(java.util.Random r, String prompt, String right, String... wrong)
	{
		List<String> opts = new ArrayList<>();
		opts.add(right);
		for (String w : wrong)
		{
			if (!opts.contains(w))
			{
				opts.add(w);
			}
		}
		java.util.Collections.shuffle(opts, r);
		Task t = new Task(prompt);
		t.add(choice("", opts.indexOf(right), opts.toArray(new String[0])));
		return t;
	}

	// ------------------------------------------------------------------ showing typed math

	/** Typed math to MathText, for the "you typed" preview: x^(2n) -> x^{2n}, sqrt(x) -> \sqrt{x}, pi -> \pi. */
	static String toTex(String typed)
	{
		String s = typed.replace("**", "^").replace("pi", "\\pi ").replace("theta", "\\theta ").replace("sigma", "\\sigma ").replace("mu", "\\mu ")
				.replace("lambda", "\\lambda ").replace("inf", "\\infty ").replace("<=", "\\le ").replace(">=", "\\ge ");
		StringBuilder b = new StringBuilder();
		int i = 0;
		while (i < s.length())
		{
			char c = s.charAt(i);
			if (c == '^' && i + 1 < s.length() && s.charAt(i + 1) == '(')
			{
				int close = matchParen(s, i + 1);
				b.append("^{").append(toTex(s.substring(i + 2, close < 0 ? s.length() : close))).append("}");
				i = close < 0 ? s.length() : close + 1;
				continue;
			}
			if (c == '^' && i + 1 < s.length() && (Character.isDigit(s.charAt(i + 1)) || s.charAt(i + 1) == '-'))
			{
				int j = i + 1;
				if (s.charAt(j) == '-')
				{
					j++;
				}
				while (j < s.length() && (Character.isDigit(s.charAt(j)) || s.charAt(j) == '.'))
				{
					j++;
				}
				b.append("^{").append(s, i + 1, j).append("}");
				i = j;
				continue;
			}
			if (s.startsWith("sqrt(", i))
			{
				int close = matchParen(s, i + 4);
				b.append("\\sqrt{").append(toTex(s.substring(i + 5, close < 0 ? s.length() : close))).append("}");
				i = close < 0 ? s.length() : close + 1;
				continue;
			}
			b.append(c);
			i++;
		}
		return b.toString();
	}

	static int matchParen(String s, int open)
	{
		int d = 0;
		for (int k = open; k < s.length(); k++)
		{
			if (s.charAt(k) == '(')
			{
				d++;
			}
			else if (s.charAt(k) == ')')
			{
				d--;
				if (d == 0)
				{
					return k;
				}
			}
		}
		return -1;
	}
}
