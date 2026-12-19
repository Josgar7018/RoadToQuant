package roadToQuant;

import java.util.Locale;
import java.util.Random;

/** Number helpers for the generators: exact fractions, combinations, the normal curve, and tidy formatting. */
final class Stats {

	private Stats()
	{
	}

	/** Standard normal CDF, accurate to about 1e-7. */
	static double phi(double z)
	{
		return 0.5 * erfc(-z / Math.sqrt(2));
	}

	/** Complementary error function (Numerical Recipes, fractional error under 1.2e-7). */
	static double erfc(double x)
	{
		double z = Math.abs(x);
		double t = 1 / (1 + 0.5 * z);
		double r = t * Math.exp(-z * z - 1.26551223 + t * (1.00002368 + t * (0.37409196 + t * (0.09678418 + t * (-0.18628806 + t * (0.27886807
				+ t * (-1.13520398 + t * (1.48851587 + t * (-0.82215223 + t * 0.17087277)))))))));
		return x >= 0 ? r : 2 - r;
	}

	/** Inverse normal CDF by bisection (plenty for answer keys). */
	static double invPhi(double p)
	{
		double lo = -10;
		double hi = 10;
		for (int k = 0; k < 100; k++)
		{
			double m = (lo + hi) / 2;
			if (phi(m) < p)
			{
				lo = m;
			}
			else
			{
				hi = m;
			}
		}
		return (lo + hi) / 2;
	}

	static long nCr(int n, int r)
	{
		if (r < 0 || r > n)
		{
			return 0;
		}
		r = Math.min(r, n - r);
		long out = 1;
		for (int k = 1; k <= r; k++)
		{
			out = out * (n - r + k) / k;
		}
		return out;
	}

	static long nPr(int n, int r)
	{
		long out = 1;
		for (int k = 0; k < r; k++)
		{
			out *= n - k;
		}
		return out;
	}

	static long fact(int n)
	{
		long out = 1;
		for (int k = 2; k <= n; k++)
		{
			out *= k;
		}
		return out;
	}

	static long gcd(long a, long b)
	{
		a = Math.abs(a);
		b = Math.abs(b);
		while (b != 0)
		{
			long t = a % b;
			a = b;
			b = t;
		}
		return a == 0 ? 1 : a;
	}

	static int ri(Random r, int lo, int hi)
	{
		return lo + r.nextInt(hi - lo + 1);
	}

	/** A non-zero int in [lo, hi]. */
	static int nz(Random r, int lo, int hi)
	{
		int v;
		do
		{
			v = ri(r, lo, hi);
		}
		while (v == 0);
		return v;
	}

	@SafeVarargs
	static <T> T pick(Random r, T... xs)
	{
		return xs[r.nextInt(xs.length)];
	}

	/** 3 -> "3", 2.5 -> "2.5", 1/3 -> "0.3333". */
	static String num(double v)
	{
		if (Math.abs(v - Math.rint(v)) < 1e-9 && Math.abs(v) < 1e15)
		{
			return String.valueOf((long) Math.rint(v));
		}
		String s = String.format(Locale.ROOT, "%.4f", v);
		s = s.replaceAll("0+$", "");
		return s.endsWith(".") ? s.substring(0, s.length() - 1) : s;
	}

	static String num(double v, int decimals)
	{
		return String.format(Locale.ROOT, "%." + decimals + "f", v);
	}

	/** Money: 1234.5 -> "1,234.50". */
	static String money(double v)
	{
		return String.format(Locale.ROOT, "%,.2f", v);
	}

	/** A coefficient in front of something: 1 -> "", -1 -> "-", 3 -> "3". */
	static String coef(long c)
	{
		return c == 1 ? "" : c == -1 ? "-" : String.valueOf(c);
	}

	/** " + 3", " - 3" for the middle of an expression. */
	static String signed(long c)
	{
		return c < 0 ? " - " + (-c) : " + " + c;
	}

	/** A term " + 3x" / " - x" ("" for 0). */
	static String term(long c, String x)
	{
		if (c == 0)
		{
			return "";
		}
		String mag = Math.abs(c) == 1 && !x.isEmpty() ? "" : String.valueOf(Math.abs(c));
		return (c < 0 ? " - " : " + ") + mag + x;
	}

	/** The first term of a polynomial "3x^2" / "-x" (no leading +). */
	static String lead(long c, String x)
	{
		if (c == 0)
		{
			return "0";
		}
		String mag = Math.abs(c) == 1 && !x.isEmpty() ? "" : String.valueOf(Math.abs(c));
		return (c < 0 ? "-" : "") + mag + x;
	}

	/** Polynomial with coefficients c[k] for x^k, as typed math ("3x^2 - x + 4"). */
	static String poly(long[] c, String x)
	{
		StringBuilder b = new StringBuilder();
		for (int k = c.length - 1; k >= 0; k--)
		{
			if (c[k] == 0)
			{
				continue;
			}
			String v = k == 0 ? "" : k == 1 ? x : x + "^" + k;
			b.append(b.length() == 0 ? lead(c[k], v) : term(c[k], v));
		}
		return b.length() == 0 ? "0" : b.toString();
	}

	// ------------------------------------------------------------------ exact fractions

	/** A fraction in lowest terms. */
	static final class Q {
		final long n;
		final long d;

		Q(long n, long d)
		{
			if (d < 0)
			{
				n = -n;
				d = -d;
			}
			long g = gcd(n, d);
			this.n = n / g;
			this.d = d / g;
		}

		static Q of(long n)
		{
			return new Q(n, 1);
		}

		Q plus(Q o)
		{
			return new Q(n * o.d + o.n * d, d * o.d);
		}

		Q minus(Q o)
		{
			return new Q(n * o.d - o.n * d, d * o.d);
		}

		Q times(Q o)
		{
			return new Q(n * o.n, d * o.d);
		}

		Q div(Q o)
		{
			return new Q(n * o.d, d * o.n);
		}

		double v()
		{
			return n / (double) d;
		}

		/** "3/8" (typed form). */
		@Override
		public String toString()
		{
			return d == 1 ? String.valueOf(n) : n + "/" + d;
		}

		/** For math display: \frac{3}{8}. */
		String tex()
		{
			if (d == 1)
			{
				return String.valueOf(n);
			}
			return (n < 0 ? "-" : "") + "\\frac{" + Math.abs(n) + "}{" + d + "}";
		}
	}
}
