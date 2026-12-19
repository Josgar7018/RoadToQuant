package roadToQuant;

import static roadToQuant.Stats.nz;
import static roadToQuant.Stats.pick;
import static roadToQuant.Stats.ri;

import java.awt.Color;
import java.util.Random;

import roadToQuant.Course.Section;
import roadToQuant.Quiz.Task;
import roadToQuant.Stats.Q;

/** Calculus I to III. Every problem is generated fresh; answers are checked by value, so any equivalent form counts. */
final class Calculus {

	private Calculus()
	{
	}

	static Section build()
	{
		Section s = new Section("calc", "Calculus", "Limits to multivariable: derivatives, integrals, series, optimization.", new Color(167, 139, 250), false);
		s.topic("limits", "Limits", 0.5, 0)
				.skill("factor", "Factor and cancel", Calculus::limitFactor)
				.skill("inf", "Limits at infinity", Calculus::limitInfinity)
				.skill("trig", "sin x / x and friends", Calculus::limitTrig)
				.formulas("$\\lim_{x \\to 0} \\frac{\\sin x}{x} = 1$\n$\\lim_{x \\to 0} \\frac{1 - \\cos x}{x^2} = \\frac{1}{2}$\n$\\lim_{x \\to 0} \\frac{e^x - 1}{x} = 1$\nAt infinity, compare the highest powers.\nL'Hôpital: for 0/0 or ∞/∞, $\\lim \\frac{f}{g} = \\lim \\frac{f'}{g'}$");
		s.topic("deriv", "Derivatives", 0.28, 1, "limits")
				.skill("power", "Power rule", Calculus::power)
				.skill("point", "Slope at a point", Calculus::atPoint)
				.skill("explog", "e^x, a^x and ln", Calculus::expLog)
				.skill("trig", "Trig derivatives", Calculus::trigDeriv)
				.formulas("$\\frac{d}{dx} x^n = n x^{n-1}$\n$\\frac{d}{dt} e^{kt} = k e^{kt}$  (the exponent stays; k comes out front)\n$\\frac{d}{dx} a^x = a^x \\ln a$\n$\\frac{d}{dx} \\ln x = \\frac{1}{x}$\n$\\frac{d}{dx} \\sin x = \\cos x$,  $\\frac{d}{dx} \\cos x = -\\sin x$,  $\\frac{d}{dx} \\tan x = \\sec^2 x$\nVariable in the base: power rule. Variable in the exponent: $a^x \\ln a$.");
		s.topic("rules", "Product, Quotient, Chain", 0.28, 2, "deriv")
				.skill("product", "Product rule", Calculus::product)
				.skill("quotient", "Quotient rule", Calculus::quotient)
				.skill("chain", "Chain rule", Calculus::chain)
				.formulas("$(fg)' = f'g + fg'$\n$\\left(\\frac{f}{g}\\right)' = \\frac{f'g - fg'}{g^2}$\n$\\frac{d}{dx} f(g(x)) = f'(g(x)) \\cdot g'(x)$");
		s.topic("riemann", "Riemann Sums", 0.74, 2, "deriv")
				.skill("right", "Right sums", r -> riemann(r, "right"))
				.skill("left", "Left sums", r -> riemann(r, "left"))
				.skill("mid", "Midpoint sums", r -> riemann(r, "mid"))
				.skill("sigma", "Sum formulas", Calculus::sigma)
				.code("riemann-sum")
				.formulas("$\\Delta x = \\frac{b - a}{n}$\nRight: $x_i = a + i \\Delta x$, $i = 1 \\ldots n$\nLeft: $x_i = a + i \\Delta x$, $i = 0 \\ldots n-1$\nMidpoint: $x_i = a + (i - \\frac{1}{2}) \\Delta x$, $i = 1 \\ldots n$\nAdd up $\\sum f(x_i)$ first, then multiply by $\\Delta x$ at the end.\n$\\sum_{i=1}^{n} i = \\frac{n(n+1)}{2}$,  $\\sum_{i=1}^{n} i^2 = \\frac{n(n+1)(2n+1)}{6}$");
		s.topic("apps", "Using Derivatives", 0.12, 3, "rules")
				.skill("tangent", "Tangent lines", Calculus::tangent)
				.skill("opt", "Optimization", Calculus::optimize)
				.skill("rates", "Related rates", Calculus::rates)
				.code("newton-sqrt")
				.formulas("Tangent at $x = c$: $y = f(c) + f'(c)(x - c)$\nMax / min: set $f'(x) = 0$; $f'' < 0$ is a max, $f'' > 0$ a min.\nRelated rates: differentiate both sides with respect to t.");
		s.topic("integrals", "Integrals", 0.55, 3, "rules", "riemann")
				.skill("anti", "Antiderivatives", Calculus::anti)
				.skill("antiexp", "e^x, 1/x, trig", Calculus::antiExp)
				.skill("ftc", "Definite integrals", Calculus::ftc)
				.skill("usub", "u-substitution", Calculus::usub)
				.skill("area", "Area between curves", Calculus::areaBetween)
				.formulas("$\\int x^n dx = \\frac{x^{n+1}}{n+1} + C$  (n ≠ −1)\n$\\int \\frac{1}{x} dx = \\ln|x| + C$\n$\\int e^{kx} dx = \\frac{1}{k} e^{kx} + C$\n$\\int_a^b f(x) dx = F(b) - F(a)$\nType antiderivatives without +C (it's optional).");
		s.topic("volumes", "Volumes", 0.88, 4, "integrals")
				.skill("disk", "Disk method", Calculus::disk)
				.formulas("Rotate $y = f(x)$ around the x-axis: $V = \\pi \\int_a^b f(x)^2 dx$\nAnswers with π can be typed like 8pi/3.");
		s.topic("tech", "Integration Techniques", 0.45, 4, "integrals")
				.skill("parts", "Integration by parts", Calculus::parts)
				.skill("partial", "Partial fractions", Calculus::partialFractions)
				.skill("improper", "Improper integrals", Calculus::improper)
				.formulas("$\\int u \\, dv = uv - \\int v \\, du$  (pick u to get simpler when differentiated)\n$\\frac{1}{(x-a)(x-b)} = \\frac{1}{a-b} \\left( \\frac{1}{x-a} - \\frac{1}{x-b} \\right)$\n$\\int_1^\\infty \\frac{1}{x^p} dx = \\frac{1}{p-1}$ for $p > 1$");
		s.topic("series", "Sequences & Series", 0.18, 5, "apps", "tech")
				.skill("geo", "Geometric series", Calculus::geometric)
				.skill("conv", "Converge or diverge?", Calculus::converge)
				.skill("taylor", "Taylor coefficients", Calculus::taylor)
				.skill("approx", "Taylor approximations", Calculus::taylorApprox)
				.formulas("$\\sum_{i=0}^{\\infty} a r^i = \\frac{a}{1 - r}$ when $|r| < 1$\n$\\sum \\frac{1}{i^p}$ converges only when $p > 1$\n$e^x = \\sum \\frac{x^n}{n!}$,  $\\sin x = x - \\frac{x^3}{3!} + \\ldots$,  $\\cos x = 1 - \\frac{x^2}{2!} + \\ldots$\n$\\frac{1}{1 - x} = 1 + x + x^2 + \\ldots$");
		s.topic("partials", "Partial Derivatives", 0.7, 5, "apps", "integrals")
				.skill("partial", "Partial derivatives", Calculus::partialDeriv)
				.skill("grad", "Gradients", Calculus::gradient)
				.skill("dir", "Directional derivatives", Calculus::directional)
				.formulas("$f_x$: treat y as a constant. $f_y$: treat x as a constant.\n$\\nabla f = (f_x, f_y)$ points uphill fastest.\n$D_u f = \\nabla f \\cdot u$ for a unit vector u.");
		s.topic("multiopt", "Multivariable Optimization", 0.45, 6, "partials", "series")
				.skill("crit", "Critical points", Calculus::critical)
				.skill("lagrange", "Lagrange multipliers", Calculus::lagrange)
				.formulas("Critical point: $f_x = 0$ and $f_y = 0$.\n$D = f_{xx} f_{yy} - f_{xy}^2$: D > 0 and $f_{xx}$ > 0 → min; D > 0 and $f_{xx}$ < 0 → max; D < 0 → saddle.\nLagrange: $\\nabla f = \\lambda \\nabla g$ on the constraint $g = c$.");
		s.topic("double", "Double Integrals", 0.85, 6, "partials", "volumes")
				.skill("rect", "Over rectangles", Calculus::doubleRect)
				.formulas("$\\int_0^a \\int_0^b f(x, y) \\, dy \\, dx$: do the inside integral first, holding x fixed.");
		return s;
	}

	// ------------------------------------------------------------------ helpers

	/** "3x^{2} - x + 4" for display. */
	static String tex(long[] c, String x)
	{
		StringBuilder b = new StringBuilder();
		for (int k = c.length - 1; k >= 0; k--)
		{
			if (c[k] == 0)
			{
				continue;
			}
			String v = k == 0 ? "" : k == 1 ? x : x + "^{" + k + "}";
			b.append(b.length() == 0 ? Stats.lead(c[k], v) : Stats.term(c[k], v));
		}
		return b.length() == 0 ? "0" : b.toString();
	}

	static double evalPoly(long[] c, double x)
	{
		double v = 0;
		for (int k = c.length - 1; k >= 0; k--)
		{
			v = v * x + c[k];
		}
		return v;
	}

	static long[] derivPoly(long[] c)
	{
		long[] d = new long[Math.max(1, c.length - 1)];
		for (int k = 1; k < c.length; k++)
		{
			d[k - 1] = c[k] * k;
		}
		return d;
	}

	static long[] randPoly(Random r, int deg, int range)
	{
		long[] c = new long[deg + 1];
		for (int k = 0; k <= deg; k++)
		{
			c[k] = ri(r, -range, range);
		}
		c[deg] = nz(r, -range, range);
		return c;
	}

	// ------------------------------------------------------------------ limits

	static Task limitFactor(Random r)
	{
		int a = nz(r, -6, 6);
		int b = nz(r, -6, 6);
		while (b == -a)
		{
			b = nz(r, -6, 6);
		}
		long[] num = { -(long) a * b, b - a, 1 };
		Task t = new Task("Find $\\lim_{x \\to " + a + "} \\frac{" + tex(num, "x") + "}{x " + (a > 0 ? "- " + a : "+ " + (-a)) + "}$");
		t.add(Quiz.num("Limit =", a + b));
		t.solution("Plugging in $x = " + a + "$ gives 0/0, so factor: $" + tex(num, "x") + " = (x " + (a > 0 ? "- " + a : "+ " + (-a)) + ")(x "
				+ (b > 0 ? "+ " + b : "- " + (-b)) + ")$. Cancel the common factor, then plug in: $" + a + Stats.signed(b) + " = " + (a + b) + "$.");
		return t;
	}

	static Task limitInfinity(Random r)
	{
		int m = ri(r, 1, 3);
		int n = r.nextInt(3) == 0 ? m + ri(r, 1, 2) : m;
		long p = nz(r, -9, 9);
		long q = ri(r, 1, 9);
		long[] top = new long[m + 1];
		long[] bot = new long[n + 1];
		top[m] = p;
		bot[n] = q;
		for (int k = 0; k < m; k++)
		{
			top[k] = ri(r, -9, 9);
		}
		for (int k = 0; k < n; k++)
		{
			bot[k] = ri(r, -9, 9);
		}
		Task t = new Task("Find $\\lim_{x \\to \\infty} \\frac{" + tex(top, "x") + "}{" + tex(bot, "x") + "}$");
		if (n > m)
		{
			t.add(Quiz.num("Limit =", 0));
			t.solution("The bottom has the higher power ($x^{" + n + "}$ vs $x^{" + m + "}$), so it grows faster and the fraction goes to 0.");
		}
		else
		{
			Q ans = new Q(p, q);
			t.add(Quiz.frac("Limit =", ans));
			t.solution("Same highest power on top and bottom, so the limit is the ratio of their coefficients: $" + ans.tex() + "$. Divide every term by $x^{" + m
					+ "}$ to see why: the other terms go to 0.");
		}
		return t;
	}

	static Task limitTrig(Random r)
	{
		int a = ri(r, 2, 9);
		int b = ri(r, 2, 9);
		switch (r.nextInt(4))
		{
		case 0:
		{
			Task t = new Task("Find $\\lim_{x \\to 0} \\frac{\\sin(" + a + "x)}{" + b + "x}$");
			t.add(Quiz.frac("Limit =", new Q(a, b)));
			return t.solution("Write it as $\\frac{" + a + "}{" + b + "} \\cdot \\frac{\\sin(" + a + "x)}{" + a + "x}$. The second part goes to 1, so the limit is $"
					+ new Q(a, b).tex() + "$.");
		}
		case 1:
		{
			Task t = new Task("Find $\\lim_{x \\to 0} \\frac{1 - \\cos(" + a + "x)}{x^2}$");
			t.add(Quiz.frac("Limit =", new Q((long) a * a, 2)));
			return t.solution("$\\frac{1 - \\cos(u)}{u^2} \\to \\frac{1}{2}$ with $u = " + a + "x$, so the limit is $\\frac{" + a + "^2}{2} = " + new Q((long) a * a, 2).tex()
					+ "$. (L'Hôpital twice gives the same.)");
		}
		case 2:
		{
			Task t = new Task("Find $\\lim_{x \\to 0} \\frac{e^{" + a + "x} - 1}{" + b + "x}$");
			t.add(Quiz.frac("Limit =", new Q(a, b)));
			return t.solution("0/0, so use L'Hôpital: the derivative of the top is $" + a + "e^{" + a + "x}$ and of the bottom is $" + b + "$. At $x = 0$: $"
					+ new Q(a, b).tex() + "$.");
		}
		default:
		{
			Task t = new Task("Find $\\lim_{x \\to 0} \\frac{\\ln(1 + " + a + "x)}{" + b + "x}$");
			t.add(Quiz.frac("Limit =", new Q(a, b)));
			return t.solution("L'Hôpital: top becomes $\\frac{" + a + "}{1 + " + a + "x}$, bottom becomes $" + b + "$. At $x = 0$: $" + new Q(a, b).tex() + "$.");
		}
		}
	}

	// ------------------------------------------------------------------ derivatives

	static Task power(Random r)
	{
		long[] c = randPoly(r, ri(r, 2, 4), 9);
		long[] d = derivPoly(c);
		Task t = new Task("Differentiate $f(x) = " + tex(c, "x") + "$");
		t.add(Quiz.expr("$f'(x) =$", Stats.poly(d, "x")));
		return t.solution("Bring each power down and lower it by one: $f'(x) = " + tex(d, "x") + "$.");
	}

	static Task atPoint(Random r)
	{
		long[] c = randPoly(r, ri(r, 2, 3), 6);
		int x0 = ri(r, -3, 3);
		long[] d = derivPoly(c);
		Task t = new Task("For $f(x) = " + tex(c, "x") + "$, find $f'(" + x0 + ")$.");
		t.add(Quiz.num("$f'(" + x0 + ") =$", evalPoly(d, x0)));
		return t.solution("$f'(x) = " + tex(d, "x") + "$, so $f'(" + x0 + ") = " + Stats.num(evalPoly(d, x0)) + "$.");
	}

	static Task expLog(Random r)
	{
		int k = nz(r, -7, 7);
		int c = ri(r, 2, 9);
		switch (r.nextInt(5))
		{
		case 0:
		{
			Task t = new Task("Differentiate $y = e^{" + k + "t}$ with respect to t.");
			t.add(Quiz.expr("$\\frac{dy}{dt} =$", k + "e^(" + k + "t)", "t"));
			return t.solution("$\\frac{d}{dt} e^{kt} = k e^{kt}$: the exponent stays the same and $" + k + "$ comes out front. (Not the power rule: the variable is in the exponent.) So $\\frac{dy}{dt} = "
					+ k + "e^{" + k + "t}$.");
		}
		case 1:
		{
			Task t = new Task("Differentiate $f(x) = " + c + "^x$");
			t.add(Quiz.expr("$f'(x) =$", c + "^x ln(" + c + ")"));
			return t.solution("Variable in the exponent: $\\frac{d}{dx} a^x = a^x \\ln a$. So $f'(x) = " + c + "^x \\ln " + c + "$.");
		}
		case 2:
		{
			Task t = new Task("Differentiate $f(x) = \\ln(" + c + "x)$");
			t.add(Quiz.expr("$f'(x) =$", "1/x"));
			return t.solution("Chain rule: $\\frac{1}{" + c + "x} \\cdot " + c + " = \\frac{1}{x}$. (Or: $\\ln(" + c + "x) = \\ln " + c + " + \\ln x$, and $\\ln " + c + "$ is a constant.)");
		}
		case 3:
		{
			Task t = new Task("Differentiate $f(x) = " + c + "e^{" + k + "x} + x^{" + c + "}$");
			t.add(Quiz.expr("$f'(x) =$", c * k + "e^(" + k + "x) + " + c + "x^" + (c - 1)));
			return t.solution("$" + c + "e^{" + k + "x}$ gives $" + c * k + "e^{" + k + "x}$ (exponent unchanged), and $x^{" + c + "}$ gives $" + c + "x^{" + (c - 1)
					+ "}$ (power rule: variable in the base).");
		}
		default:
		{
			Task t = new Task("Differentiate $f(x) = x \\ln x$");
			t.add(Quiz.expr("$f'(x) =$", "ln(x) + 1"));
			return t.solution("Product rule: $1 \\cdot \\ln x + x \\cdot \\frac{1}{x} = \\ln x + 1$.");
		}
		}
	}

	static Task trigDeriv(Random r)
	{
		int a = ri(r, 2, 9);
		int b = ri(r, 2, 9);
		switch (r.nextInt(3))
		{
		case 0:
		{
			Task t = new Task("Differentiate $f(x) = \\sin(" + a + "x) + " + b + "\\cos x$");
			t.add(Quiz.expr("$f'(x) =$", a + "cos(" + a + "x) - " + b + "sin(x)"));
			return t.solution("$\\frac{d}{dx}\\sin(" + a + "x) = " + a + "\\cos(" + a + "x)$ and $\\frac{d}{dx}\\cos x = -\\sin x$.");
		}
		case 1:
		{
			Task t = new Task("Differentiate $f(x) = \\tan(" + a + "x)$");
			t.add(Quiz.expr("$f'(x) =$", a + "/cos(" + a + "x)^2"));
			t.blanks.get(0).lo = 0.01;
			t.blanks.get(0).hi = 0.15;
			return t.solution("$\\frac{d}{dx} \\tan u = \\sec^2 u \\cdot u'$, so $f'(x) = " + a + "\\sec^2(" + a + "x)$. (Typed: " + a + "sec(" + a + "x)^2.)");
		}
		default:
		{
			Task t = new Task("Differentiate $f(x) = " + a + "\\cos(" + b + "x)$");
			t.add(Quiz.expr("$f'(x) =$", "-" + (a * b) + "sin(" + b + "x)"));
			return t.solution("$\\frac{d}{dx} \\cos(" + b + "x) = -" + b + "\\sin(" + b + "x)$, times " + a + ": $-" + a * b + "\\sin(" + b + "x)$.");
		}
		}
	}

	static Task product(Random r)
	{
		int m = ri(r, 2, 4);
		int k = nz(r, -4, 4);
		if (r.nextBoolean())
		{
			Task t = new Task("Differentiate $f(x) = x^{" + m + "} e^{" + k + "x}$");
			t.add(Quiz.expr("$f'(x) =$", m + "x^" + (m - 1) + "e^(" + k + "x) + " + k + "x^" + m + "e^(" + k + "x)"));
			return t.solution("$(fg)' = f'g + fg'$ with $f = x^{" + m + "}$, $g = e^{" + k + "x}$: $" + m + "x^{" + (m - 1) + "} e^{" + k + "x} + " + k + "x^{" + m + "} e^{" + k
					+ "x}$.");
		}
		Task t = new Task("Differentiate $f(x) = x^{" + m + "} \\sin x$");
		t.add(Quiz.expr("$f'(x) =$", m + "x^" + (m - 1) + "sin(x) + x^" + m + "cos(x)"));
		return t.solution("$f'g + fg'$: $" + m + "x^{" + (m - 1) + "} \\sin x + x^{" + m + "} \\cos x$.");
	}

	static Task quotient(Random r)
	{
		int a = nz(r, -6, 6);
		int b = ri(r, -6, 6);
		int c = ri(r, 1, 5);
		int d = ri(r, 1, 6);
		while ((long) a * d - (long) b * c == 0)
		{
			b = ri(r, -6, 6);
		}
		long top = (long) a * d - (long) b * c;
		String den = c + "x + " + d;
		Task t = new Task("Differentiate $f(x) = \\frac{" + Stats.lead(a, "x") + Stats.signed(b).replace(" + 0", "").replace(" - 0", "") + "}{" + c + "x + " + d + "}$");
		t.add(Quiz.expr("$f'(x) =$", top + "/(" + den + ")^2"));
		return t.solution("$\\frac{f'g - fg'}{g^2} = \\frac{" + a + "(" + den + ") - " + c + "(" + Stats.lead(a, "x") + Stats.signed(b) + ")}{(" + den + ")^2} = \\frac{" + top
				+ "}{(" + den + ")^2}$. The x terms cancel.");
	}

	static Task chain(Random r)
	{
		int a = ri(r, 2, 6);
		int b = nz(r, -7, 7);
		int n = ri(r, 2, 6);
		switch (r.nextInt(4))
		{
		case 0:
		{
			Task t = new Task("Differentiate $f(x) = (" + a + "x^2" + Stats.signed(b) + ")^{" + n + "}$");
			t.add(Quiz.expr("$f'(x) =$", n * 2 * a + "x(" + a + "x^2" + Stats.signed(b) + ")^" + (n - 1)));
			return t.solution("Outside: $" + n + "(\\ldots)^{" + (n - 1) + "}$. Inside derivative: $" + 2 * a + "x$. Multiply: $" + n * 2 * a + "x(" + a + "x^2" + Stats.signed(b)
					+ ")^{" + (n - 1) + "}$.");
		}
		case 1:
		{
			Task t = new Task("Differentiate $f(x) = \\sin(" + a + "x^2)$");
			t.add(Quiz.expr("$f'(x) =$", 2 * a + "x cos(" + a + "x^2)"));
			return t.solution("$\\cos(" + a + "x^2) \\cdot " + 2 * a + "x$.");
		}
		case 2:
		{
			Task t = new Task("Differentiate $f(x) = e^{" + a + "x^2" + Stats.signed(b) + "x}$");
			t.add(Quiz.expr("$f'(x) =$", "(" + 2 * a + "x" + Stats.signed(b) + ")e^(" + a + "x^2" + Stats.signed(b) + "x)"));
			return t.solution("$e^{u}$ differentiates to $e^{u} \\cdot u'$: $(" + 2 * a + "x" + Stats.signed(b) + ") e^{" + a + "x^2" + Stats.signed(b) + "x}$.");
		}
		default:
		{
			int c = ri(r, 1, 9);
			Task t = new Task("Differentiate $f(x) = \\sqrt{" + a + "x + " + c + "}$");
			t.add(Quiz.expr("$f'(x) =$", a + "/(2sqrt(" + a + "x+" + c + "))"));
			return t.solution("$\\sqrt{u} = u^{1/2}$, so $f' = \\frac{1}{2} u^{-1/2} \\cdot u' = \\frac{" + a + "}{2\\sqrt{" + a + "x + " + c + "}}$.");
		}
		}
	}

	// ------------------------------------------------------------------ applications

	static Task tangent(Random r)
	{
		long[] c = randPoly(r, 2, 5);
		int x0 = ri(r, -3, 3);
		double y0 = evalPoly(c, x0);
		double m = evalPoly(derivPoly(c), x0);
		double b = y0 - m * x0;
		Task t = new Task("Find the tangent line to $f(x) = " + tex(c, "x") + "$ at $x = " + x0 + "$. Write it as $y = mx + b$.");
		t.add(Quiz.num("slope $m =$", m));
		t.add(Quiz.num("intercept $b =$", b));
		double fx0 = x0;
		t.figure(new Plot(x0 - 4, x0 + 4).fn(x -> evalPoly(c, x)).fn(x -> m * x + b, new Color(251, 146, 60), null).point(fx0, y0, null));
		return t.solution("$f(" + x0 + ") = " + Stats.num(y0) + "$ and $f'(" + x0 + ") = " + Stats.num(m) + "$. So $y = " + Stats.num(y0) + " + " + Stats.num(m) + "(x - " + x0
				+ ")$, which is $y = " + Stats.num(m) + "x" + (b < 0 ? " - " + Stats.num(-b) : " + " + Stats.num(b)) + "$.");
	}

	static Task optimize(Random r)
	{
		if (r.nextBoolean())
		{
			int p = 4 * ri(r, 10, 60);
			Task t = new Task("You have " + p + " m of fence to make a rectangle along a river (no fence needed on the river side). What's the biggest area you can enclose?");
			t.add(Quiz.num("width out from the river (m) =", p / 4.0));
			t.add(Quiz.num("max area (m²) =", p * p / 8.0));
			return t.solution("Let x be each side going out from the river; the side along it is $" + p + " - 2x$. Area $A = x(" + p + " - 2x)$, so $A' = " + p
					+ " - 4x = 0$ gives $x = " + Stats.num(p / 4.0) + "$ and $A = " + Stats.num(p * p / 8.0) + "$.");
		}
		int a = ri(r, 1, 5);
		int b = 2 * a * ri(r, 1, 6);
		int c = ri(r, -9, 9);
		double xm = b / (2.0 * a);
		Task t = new Task("A trading strategy's profit is $P(x) = -" + (a == 1 ? "" : a) + "x^2 + " + b + "x" + Stats.signed(c) + "$ (x = position size). Which size maximizes profit, and what's the profit there?");
		t.add(Quiz.num("best $x =$", xm));
		t.add(Quiz.num("max profit =", -a * xm * xm + b * xm + c));
		return t.solution("$P'(x) = -" + 2 * a + "x + " + b + " = 0$ gives $x = " + Stats.num(xm) + "$. $P'' = -" + 2 * a + " < 0$, so it's a max: $P(" + Stats.num(xm) + ") = "
				+ Stats.num(-a * xm * xm + b * xm + c) + "$.");
	}

	static Task rates(Random r)
	{
		int k = ri(r, 2, 6);
		int rad = ri(r, 2, 12);
		if (r.nextBoolean())
		{
			Task t = new Task("A circle's radius grows at " + k + " cm/s. How fast is its area growing when r = " + rad + " cm? (π is fine, like 12pi)");
			t.add(Quiz.num("dA/dt (cm²/s) =", 2 * Math.PI * rad * k));
			t.blanks.get(0).shown = "$" + 2 * rad * k + "\\pi \\approx " + Stats.num(2 * Math.PI * rad * k, 2) + "$";
			return t.solution("$A = \\pi r^2$, so $\\frac{dA}{dt} = 2\\pi r \\frac{dr}{dt} = 2\\pi(" + rad + ")(" + k + ") = " + 2 * rad * k + "\\pi$.");
		}
		Task t = new Task("A cube's side grows at " + k + " cm/s. How fast is its volume growing when the side is " + rad + " cm?");
		t.add(Quiz.num("dV/dt (cm³/s) =", 3.0 * rad * rad * k));
		return t.solution("$V = s^3$, so $\\frac{dV}{dt} = 3s^2 \\frac{ds}{dt} = 3(" + rad + ")^2(" + k + ") = " + 3 * rad * rad * k + "$.");
	}

	// ------------------------------------------------------------------ Riemann sums

	static Task riemann(Random r, String mode)
	{
		int a = ri(r, 0, 3);
		int n = pick(r, 4, 4, 5, 6);
		int span = n % 2 == 0 ? pick(r, n / 2, n, n, 2 * n) : pick(r, n, 2 * n);
		int b = a + span;
		int c = ri(r, 0, 5);
		boolean quad = r.nextBoolean();
		Q dx = new Q(b - a, n);
		java.util.function.DoubleUnaryOperator f = quad ? x -> x * x + c : x -> 2 * x + c;
		String fTex = quad ? "x^2" + (c == 0 ? "" : " + " + c) : "2x" + (c == 0 ? "" : " + " + c);
		int i0 = mode.equals("left") ? 0 : 1;
		int i1 = mode.equals("left") ? n - 1 : n;
		double sum = 0;
		for (int i = i0; i <= i1; i++)
		{
			double xi = mode.equals("mid") ? a + (i - 0.5) * dx.v() : a + i * dx.v();
			sum += f.applyAsDouble(xi);
		}
		String xiTyped = mode.equals("mid") ? a + " + (i - 1/2)*" + dx : a + " + i*" + dx;
		String step = dx.d == 1 ? (dx.n == 1 ? "" : dx.n + "") : dx.tex() + " \\cdot ";
		String xiTex = mode.equals("mid") ? (a == 0 ? "" : a + " + ") + (dx.d == 1 && dx.n == 1 ? "" : step) + "(i - \\frac{1}{2})" : (a == 0 ? "" : a + " + ") + step + "i";
		String kind = mode.equals("mid") ? "midpoint" : mode;
		Task t = new Task("Estimate $\\int_{" + a + "}^{" + b + "} (" + fTex + ") \\, dx$ with a " + kind + " Riemann sum, $n = " + n + "$. Index the rectangles with $i = " + i0
				+ ", \\ldots, " + i1 + "$.");
		t.add(Quiz.frac("$\\Delta x =$", dx));
		Quiz.Blank xb = Quiz.expr("$x_i =$", xiTyped, "i");
		xb.lo = i0;
		xb.hi = i1;
		xb.shown = "$x_i = " + xiTex + "$";
		t.add(xb);
		t.add(Quiz.num("$\\sum_{i=" + i0 + "}^{" + i1 + "} f(x_i) =$", sum));
		t.add(Quiz.num("Estimate $= \\Delta x \\cdot \\sum f(x_i) =$", sum * dx.v()));
		t.figure(new Plot(a - 0.5, b + 0.5).fn(f).riemann(f, a, b, n, mode));
		StringBuilder sol = new StringBuilder("$\\Delta x = \\frac{" + b + " - " + a + "}{" + n + "} = " + dx.tex() + "$ and $x_i = " + xiTex + "$.\n");
		sol.append("Add up the heights first: ");
		for (int i = i0; i <= i1; i++)
		{
			double xi = mode.equals("mid") ? a + (i - 0.5) * dx.v() : a + i * dx.v();
			sol.append(i == i0 ? "$" : " + ").append("f(" + Stats.num(xi) + ")");
		}
		sol.append(" = " + Stats.num(sum) + "$.\nThen multiply by $\\Delta x$ at the end: $" + Stats.num(sum) + " \\cdot " + dx.tex() + " = " + Stats.num(sum * dx.v()) + "$.");
		return t.solution(sol.toString());
	}

	static Task sigma(Random r)
	{
		int n = ri(r, 5, 30);
		int a = nz(r, -5, 6);
		int b = ri(r, -9, 9);
		if (r.nextBoolean())
		{
			Task t = new Task("Evaluate $\\sum_{i=1}^{" + n + "} (" + Stats.lead(a, "i") + Stats.signed(b) + ")$");
			long v = (long) a * n * (n + 1) / 2 + (long) b * n;
			t.add(Quiz.num("Sum =", v));
			return t.solution("$" + a + " \\sum i + " + b + " \\cdot " + n + " = " + a + " \\cdot \\frac{" + n + " \\cdot " + (n + 1) + "}{2}" + Stats.signed((long) b * n) + " = " + v + "$.");
		}
		Task t = new Task("Evaluate $\\sum_{i=1}^{" + n + "} i^2$");
		long v = (long) n * (n + 1) * (2 * n + 1) / 6;
		t.add(Quiz.num("Sum =", v));
		return t.solution("$\\frac{n(n+1)(2n+1)}{6} = \\frac{" + n + " \\cdot " + (n + 1) + " \\cdot " + (2 * n + 1) + "}{6} = " + v + "$.");
	}

	// ------------------------------------------------------------------ integrals

	static Task anti(Random r)
	{
		long[] c = randPoly(r, ri(r, 1, 3), 9);
		for (int k = 0; k < c.length; k++)
		{
			c[k] = c[k] * (k + 1);   // keeps the answer's coefficients whole
		}
		StringBuilder ans = new StringBuilder();
		StringBuilder ansTex = new StringBuilder();
		for (int k = c.length - 1; k >= 0; k--)
		{
			long co = c[k] / (k + 1);
			if (co == 0)
			{
				continue;
			}
			String v = k + 1 == 1 ? "x" : "x^" + (k + 1);
			ans.append(ans.length() == 0 ? Stats.lead(co, v) : Stats.term(co, v));
			String vt = k + 1 == 1 ? "x" : "x^{" + (k + 1) + "}";
			ansTex.append(ansTex.length() == 0 ? Stats.lead(co, vt) : Stats.term(co, vt));
		}
		Task t = new Task("Find $\\int (" + tex(c, "x") + ") \\, dx$");
		t.add(Quiz.anti("$F(x) =$", ans.toString(), "x"));
		return t.solution("Raise each power by one and divide by the new power: $" + ansTex + " + C$.");
	}

	static Task antiExp(Random r)
	{
		int k = nz(r, -5, 5);
		int a = ri(r, 1, 9) * Math.abs(k);
		int b = ri(r, 1, 9);
		int m = ri(r, 1, 4);
		int c = ri(r, 1, 4) * m;
		Task t = new Task("Find $\\int \\left(" + a + "e^{" + k + "x} + \\frac{" + b + "}{x} + " + c + "\\cos(" + m + "x)\\right) dx$  (take x > 0)");
		String ans = (a / k) + "e^(" + k + "x) + " + b + "ln(x) + " + (c / m) + "sin(" + m + "x)";
		t.add(Quiz.anti("$F(x) =$", ans, "x"));
		return t.solution("$\\int e^{kx} dx = \\frac{1}{k} e^{kx}$, $\\int \\frac{1}{x} dx = \\ln x$ (x > 0), $\\int \\cos(mx) dx = \\frac{1}{m}\\sin(mx)$. So $" + (a / k) + "e^{" + k
				+ "x} + " + b + "\\ln x + " + (c / m) + "\\sin(" + m + "x) + C$.");
	}

	static Task ftc(Random r)
	{
		long[] c = randPoly(r, ri(r, 1, 3), 6);
		int a = ri(r, -2, 2);
		int b = a + ri(r, 1, 3);
		Q sum = Q.of(0);
		for (int k = 0; k < c.length; k++)
		{
			Q pb = new Q((long) Math.pow(b, k + 1), k + 1);
			Q pa = new Q((long) Math.pow(a, k + 1), k + 1);
			sum = sum.plus(pb.minus(pa).times(Q.of(c[k])));
		}
		Task t = new Task("Evaluate $\\int_{" + a + "}^{" + b + "} (" + tex(c, "x") + ") \\, dx$");
		t.add(Quiz.frac("Value =", sum));
		long[] fc = c;
		int fa = a;
		int fb = b;
		t.figure(new Plot(a - 1, b + 1).fn(x -> evalPoly(fc, x)).shade(x -> evalPoly(fc, x), fa, fb));
		return t.solution("Antiderivative F, then $F(" + b + ") - F(" + a + ") = " + sum.tex() + "$. (Area below the axis counts as negative.)");
	}

	static Task usub(Random r)
	{
		int a = ri(r, 1, 5);
		int b = ri(r, 1, 9);
		int n = ri(r, 2, 5);
		if (r.nextBoolean())
		{
			Task t = new Task("Find $\\int " + 2 * a * (n + 1) + "x(" + a + "x^2 + " + b + ")^{" + n + "} \\, dx$");
			t.add(Quiz.anti("$F(x) =$", "(" + a + "x^2+" + b + ")^" + (n + 1), "x"));
			return t.solution("Let $u = " + a + "x^2 + " + b + "$, $du = " + 2 * a + "x \\, dx$. The integral becomes $\\int " + (n + 1) + "u^{" + n + "} du = u^{" + (n + 1)
					+ "}$, so $(" + a + "x^2 + " + b + ")^{" + (n + 1) + "} + C$.");
		}
		Task t = new Task("Find $\\int " + 2 * a + "x e^{" + a + "x^2} \\, dx$");
		t.add(Quiz.anti("$F(x) =$", "e^(" + a + "x^2)", "x"));
		t.blanks.get(0).lo = 0.1;
		t.blanks.get(0).hi = 1.2;
		return t.solution("$u = " + a + "x^2$, $du = " + 2 * a + "x \\, dx$: $\\int e^u du = e^u$, so $e^{" + a + "x^2} + C$.");
	}

	static Task areaBetween(Random r)
	{
		int k = ri(r, 1, 6);
		Task t = new Task("Find the area between $y = " + k + "x$ and $y = x^2$.");
		t.add(Quiz.num("They cross at $x = 0$ and $x =$", k));
		t.add(Quiz.frac("Area =", new Q((long) k * k * k, 6)));
		t.figure(new Plot(-0.5, k + 0.8).fn(x -> k * x).fn(x -> x * x, new Color(251, 146, 60), null).between(x -> k * x, x -> x * x, 0, k));
		return t.solution("$" + k + "x = x^2$ at $x = 0$ and $x = " + k + "$. Top minus bottom: $\\int_0^{" + k + "} (" + k + "x - x^2) dx = \\frac{" + k + "^3}{2} - \\frac{" + k
				+ "^3}{3} = " + new Q((long) k * k * k, 6).tex() + "$.");
	}

	static Task disk(Random r)
	{
		int h = ri(r, 1, 5);
		if (r.nextBoolean())
		{
			Task t = new Task("Rotate $y = \\sqrt{x}$ for $0 \\le x \\le " + h + "$ around the x-axis. Find the volume.");
			t.add(Quiz.num("Volume =", Math.PI * h * h / 2.0));
			t.blanks.get(0).shown = "$" + new Q((long) h * h, 2).tex() + "\\pi$";
			t.figure(new Plot(-0.3, h + 0.5).fn(Math::sqrt).fn(x -> -Math.sqrt(x), new Color(167, 139, 250, 150), null).between(Math::sqrt, x -> -Math.sqrt(x), 0, h));
			return t.solution("$V = \\pi \\int_0^{" + h + "} (\\sqrt{x})^2 dx = \\pi \\int_0^{" + h + "} x \\, dx = \\pi \\frac{" + h + "^2}{2} = " + new Q((long) h * h, 2).tex() + "\\pi$.");
		}
		int m = ri(r, 1, 3);
		Task t = new Task("Rotate $y = " + Stats.coef(m) + "x$ for $0 \\le x \\le " + h + "$ around the x-axis (a cone). Find the volume.");
		t.add(Quiz.num("Volume =", Math.PI * m * m * h * h * h / 3.0));
		t.blanks.get(0).shown = "$" + new Q((long) m * m * h * h * h, 3).tex() + "\\pi$";
		return t.solution("$V = \\pi \\int_0^{" + h + "} " + m * m + "x^2 dx = \\pi \\frac{" + m * m + " \\cdot " + h + "^3}{3} = " + new Q((long) m * m * h * h * h, 3).tex() + "\\pi$.");
	}

	// ------------------------------------------------------------------ Calc II

	static Task parts(Random r)
	{
		int a = ri(r, 1, 4);
		switch (r.nextInt(3))
		{
		case 0:
		{
			Task t = new Task("Find $\\int x e^{" + a + "x} \\, dx$");
			t.add(Quiz.anti("$F(x) =$", "e^(" + a + "x)(x/" + a + " - 1/" + a * a + ")", "x"));
			return t.solution("$u = x$, $dv = e^{" + a + "x}dx$, so $du = dx$, $v = \\frac{1}{" + a + "}e^{" + a + "x}$. Then $\\frac{x}{" + a + "}e^{" + a + "x} - \\int \\frac{1}{" + a
					+ "}e^{" + a + "x} dx = \\frac{x}{" + a + "}e^{" + a + "x} - \\frac{1}{" + a * a + "}e^{" + a + "x} + C$.");
		}
		case 1:
		{
			Task t = new Task("Find $\\int x \\cos(" + a + "x) \\, dx$");
			t.add(Quiz.anti("$F(x) =$", "x sin(" + a + "x)/" + a + " + cos(" + a + "x)/" + a * a, "x"));
			return t.solution("$u = x$, $dv = \\cos(" + a + "x)dx$: $\\frac{x \\sin(" + a + "x)}{" + a + "} - \\int \\frac{\\sin(" + a + "x)}{" + a + "} dx = \\frac{x \\sin(" + a + "x)}{" + a
					+ "} + \\frac{\\cos(" + a + "x)}{" + a * a + "} + C$.");
		}
		default:
		{
			Task t = new Task("Find $\\int \\ln x \\, dx$");
			t.add(Quiz.anti("$F(x) =$", "x ln(x) - x", "x"));
			return t.solution("$u = \\ln x$, $dv = dx$: $x \\ln x - \\int x \\cdot \\frac{1}{x} dx = x \\ln x - x + C$.");
		}
		}
	}

	static Task partialFractions(Random r)
	{
		int a = ri(r, -4, 4);
		int b = a + ri(r, 1, 5);
		Task t = new Task("Find $\\int \\frac{1}{(x " + (a < 0 ? "+ " + (-a) : "- " + a) + ")(x - " + b + ")} \\, dx$  (take x > " + b + ")");
		Q k = new Q(1, b - a);
		Quiz.Blank bl = Quiz.anti("$F(x) =$", "(1/" + (b - a) + ")(ln(x-" + b + ") - ln(x-(" + a + ")))", "x");
		bl.lo = b + 0.5;
		bl.hi = b + 6;
		t.add(bl);
		return t.solution("$\\frac{1}{(x - " + a + ")(x - " + b + ")} = " + k.tex() + "\\left(\\frac{1}{x - " + b + "} - \\frac{1}{x - " + a + "}\\right)$, so the integral is $" + k.tex()
				+ "\\left(\\ln|x - " + b + "| - \\ln|x - " + a + "|\\right) + C$.");
	}

	static Task improper(Random r)
	{
		switch (r.nextInt(3))
		{
		case 0:
		{
			int p = ri(r, 2, 5);
			Task t = new Task("Evaluate $\\int_1^{\\infty} \\frac{1}{x^{" + p + "}} \\, dx$");
			t.add(Quiz.frac("Value =", new Q(1, p - 1)));
			return t.solution("$\\int_1^{b} x^{-" + p + "} dx = \\frac{1 - b^{-" + (p - 1) + "}}{" + (p - 1) + "} \\to \\frac{1}{" + (p - 1) + "}$ as $b \\to \\infty$.");
		}
		case 1:
		{
			int k = ri(r, 2, 9);
			Task t = new Task("Evaluate $\\int_0^{\\infty} e^{-" + k + "x} \\, dx$");
			t.add(Quiz.frac("Value =", new Q(1, k)));
			return t.solution("$\\left[-\\frac{1}{" + k + "}e^{-" + k + "x}\\right]_0^{\\infty} = 0 - (-\\frac{1}{" + k + "}) = \\frac{1}{" + k + "}$.");
		}
		default:
		{
			int k = ri(r, 1, 4);
			Task t = new Task("Evaluate $\\int_0^{\\infty} x e^{-" + (k == 1 ? "" : k) + "x} \\, dx$  (the mean of an exponential distribution, times its rate)");
			t.add(Quiz.frac("Value =", new Q(1, (long) k * k)));
			return t.solution("By parts, $\\int_0^\\infty x e^{-kx} dx = \\frac{1}{k^2} = " + new Q(1, (long) k * k).tex() + "$.");
		}
		}
	}

	static Task geometric(Random r)
	{
		int[][] rs = { { 1, 2 }, { 1, 3 }, { -1, 2 }, { 2, 3 }, { 1, 4 }, { 3, 4 }, { -1, 3 } };
		int[] q = rs[r.nextInt(rs.length)];
		int a = ri(r, 1, 9);
		Q ratio = new Q(q[0], q[1]);
		Q ans = Q.of(a).div(Q.of(1).minus(ratio));
		Task t = new Task("Evaluate $\\sum_{i=0}^{\\infty} " + a + " \\left(" + ratio.tex() + "\\right)^i$");
		t.add(Quiz.frac("Sum =", ans));
		return t.solution("Geometric with first term $" + a + "$ and ratio $" + ratio.tex() + "$ ($|r| < 1$): $\\frac{" + a + "}{1 - " + "(" + ratio.tex() + ")} = " + ans.tex() + "$.");
	}

	static Task converge(Random r)
	{
		String[][] cases = { { "\\sum_{i=1}^{\\infty} \\frac{1}{i^2}", "0", "p-series with p = 2 > 1." }, { "\\sum_{i=1}^{\\infty} \\frac{1}{i}", "1", "The harmonic series diverges (it grows like ln n)." },
				{ "\\sum_{i=1}^{\\infty} \\frac{1}{\\sqrt{i}}", "1", "p-series with p = 1/2 ≤ 1." }, { "\\sum_{i=0}^{\\infty} \\left(\\frac{3}{4}\\right)^i", "0", "Geometric with |r| = 3/4 < 1." },
				{ "\\sum_{i=1}^{\\infty} \\frac{i}{i+1}", "1", "The terms go to 1, not 0, so it can't converge." },
				{ "\\sum_{i=0}^{\\infty} \\frac{1}{i!}", "0", "Ratio test: the ratio is 1/(i+1) → 0 < 1. (It adds up to e.)" },
				{ "\\sum_{i=0}^{\\infty} \\left(\\frac{5}{4}\\right)^i", "1", "Geometric with |r| = 5/4 > 1." }, { "\\sum_{i=1}^{\\infty} \\frac{(-1)^{i+1}}{i}", "0", "Alternating series test: terms shrink to 0. (It adds up to ln 2.)" },
				{ "\\sum_{i=1}^{\\infty} \\frac{2^i}{i!}", "0", "Ratio test: 2/(i+1) → 0." }, { "\\sum_{i=1}^{\\infty} \\frac{1}{i^{1.01}}", "0", "p-series with p = 1.01 > 1 (barely, but it converges)." } };
		String[] c = cases[r.nextInt(cases.length)];
		Task t = new Task("Does $" + c[0] + "$ converge?");
		t.add(Quiz.choice("", Integer.parseInt(c[1]), "Converges", "Diverges"));
		return t.solution(c[2]);
	}

	static Task taylor(Random r)
	{
		int a = ri(r, 1, 3);
		int n = ri(r, 2, 5);
		switch (r.nextInt(3))
		{
		case 0:
		{
			Task t = new Task("What's the coefficient of $x^{" + n + "}$ in the Maclaurin series of $e^{" + (a == 1 ? "" : a) + "x}$?");
			Q ans = new Q((long) Math.pow(a, n), Stats.fact(n));
			t.add(Quiz.frac("Coefficient =", ans));
			return t.solution("$e^{u} = \\sum \\frac{u^n}{n!}$ with $u = " + (a == 1 ? "" : a) + "x$: the $x^{" + n + "}$ term is $\\frac{" + a + "^{" + n + "}}{" + n + "!} = " + ans.tex() + "$.");
		}
		case 1:
		{
			Task t = new Task("What's the coefficient of $x^{" + n + "}$ in the Maclaurin series of $\\frac{1}{1 - " + (a == 1 ? "" : a) + "x}$?");
			t.add(Quiz.num("Coefficient =", Math.pow(a, n)));
			return t.solution("$\\frac{1}{1 - u} = 1 + u + u^2 + \\ldots$ with $u = " + (a == 1 ? "" : a) + "x$, so the coefficient is $" + a + "^{" + n + "} = " + (long) Math.pow(a, n) + "$.");
		}
		default:
		{
			int odd = pick(r, 3, 5);
			Q ans = new Q(odd == 3 ? -1 : 1, Stats.fact(odd));
			Task t = new Task("What's the coefficient of $x^{" + odd + "}$ in the Maclaurin series of $\\sin x$?");
			t.add(Quiz.frac("Coefficient =", ans));
			return t.solution("$\\sin x = x - \\frac{x^3}{3!} + \\frac{x^5}{5!} - \\ldots$, so it's $" + ans.tex() + "$.");
		}
		}
	}

	static Task taylorApprox(Random r)
	{
		int h = ri(r, 1, 3);
		double x = h / 10.0;
		if (r.nextBoolean())
		{
			Task t = new Task("Use the degree-2 Taylor polynomial of $e^x$ at 0 to estimate $e^{" + Stats.num(x) + "}$.");
			t.add(Quiz.num("$1 + x + \\frac{x^2}{2} =$", 1 + x + x * x / 2));
			return t.solution("$1 + " + Stats.num(x) + " + \\frac{" + Stats.num(x) + "^2}{2} = " + Stats.num(1 + x + x * x / 2) + "$ (the real value is " + Stats.num(Math.exp(x), 5) + ").");
		}
		Task t = new Task("Use the degree-2 Taylor polynomial of $\\ln(1 + x)$ at 0 to estimate $\\ln(" + Stats.num(1 + x) + ")$.");
		t.add(Quiz.num("$x - \\frac{x^2}{2} =$", x - x * x / 2));
		return t.solution("$\\ln(1 + x) \\approx x - \\frac{x^2}{2} = " + Stats.num(x - x * x / 2) + "$ (the real value is " + Stats.num(Math.log(1 + x), 5) + ").");
	}

	// ------------------------------------------------------------------ Calc III

	static Task partialDeriv(Random r)
	{
		int a = nz(r, -6, 6);
		int m = ri(r, 1, 3);
		int n = ri(r, 1, 3);
		int b = nz(r, -6, 6);
		int k = ri(r, 2, 3);
		String f = a + "x^" + m + "y^" + n + " + " + b + "y^" + k + " + e^(x y)";
		String fTex = a + "x^{" + m + "}y^{" + n + "} " + (b < 0 ? "- " + (-b) : "+ " + b) + "y^{" + k + "} + e^{xy}";
		Task t = new Task("For $f(x, y) = " + fTex + "$, find both partial derivatives.");
		Quiz.Blank fx = Quiz.expr("$f_x =$", a * m + "x^" + (m - 1) + "y^" + n + " + y e^(x y)", "x", "y");
		Quiz.Blank fy = Quiz.expr("$f_y =$", a * n + "x^" + m + "y^" + (n - 1) + " + " + b * k + "y^" + (k - 1) + " + x e^(x y)", "x", "y");
		fx.lo = fy.lo = 0.2;
		fx.hi = fy.hi = 1.6;
		t.add(fx).add(fy);
		return t.solution("For $f_x$ hold y fixed: $" + a * m + "x^{" + (m - 1) + "}y^{" + n + "} + ye^{xy}$ (the $y^{" + k + "}$ term is a constant). For $f_y$ hold x fixed: $" + a * n + "x^{" + m
				+ "}y^{" + (n - 1) + "} " + (b * k < 0 ? "- " + (-b * k) : "+ " + b * k) + "y^{" + (k - 1) + "} + xe^{xy}$.");
	}

	static Task gradient(Random r)
	{
		int a = nz(r, -5, 5);
		int b = nz(r, -5, 5);
		int c = nz(r, -5, 5);
		int x0 = ri(r, -3, 3);
		int y0 = ri(r, -3, 3);
		Task t = new Task("Find $\\nabla f(" + x0 + ", " + y0 + ")$ for $f(x, y) = " + a + "x^2 " + (b < 0 ? "- " + (-b) : "+ " + b) + "xy " + (c < 0 ? "- " + (-c) : "+ " + c) + "y^2$.");
		double gx = 2 * a * x0 + b * y0;
		double gy = b * x0 + 2 * c * y0;
		t.add(Quiz.vec("$\\nabla f =$", gx, gy));
		return t.solution("$f_x = " + 2 * a + "x + " + b + "y$ and $f_y = " + b + "x + " + 2 * c + "y$. At $(" + x0 + ", " + y0 + ")$: $(" + Stats.num(gx) + ", " + Stats.num(gy) + ")$.");
	}

	static Task directional(Random r)
	{
		int a = nz(r, -5, 5);
		int b = nz(r, -5, 5);
		int x0 = ri(r, -3, 3);
		int y0 = ri(r, -3, 3);
		int[][] dirs = { { 3, 4 }, { 4, 3 }, { -3, 4 }, { 5, 12 }, { 12, 5 }, { 1, 0 }, { 0, 1 } };
		int[] d = dirs[r.nextInt(dirs.length)];
		double len = Math.hypot(d[0], d[1]);
		double gx = 2 * a * x0;
		double gy = 2 * b * y0;
		double ans = (gx * d[0] + gy * d[1]) / len;
		Task t = new Task("For $f(x, y) = " + a + "x^2 " + (b < 0 ? "- " + (-b) : "+ " + b) + "y^2$, find the rate of change at $(" + x0 + ", " + y0 + ")$ in the direction of $(" + d[0] + ", " + d[1]
				+ ")$.");
		t.add(Quiz.num("$D_u f =$", ans));
		return t.solution("$\\nabla f = (" + 2 * a + "x, " + 2 * b + "y) = (" + Stats.num(gx) + ", " + Stats.num(gy) + ")$. Unit vector $u = \\frac{1}{" + Stats.num(len) + "}(" + d[0] + ", " + d[1]
				+ ")$. $D_u f = \\nabla f \\cdot u = " + Stats.num(ans) + "$.");
	}

	static Task critical(Random r)
	{
		int a = nz(r, -4, 4);
		int c = nz(r, -4, 4);
		int b = ri(r, -4, 4);
		while (4L * a * c - (long) b * b == 0)
		{
			b = ri(r, -4, 4);
		}
		int x0 = ri(r, -3, 3);
		int y0 = ri(r, -3, 3);
		// f = a x^2 + b xy + c y^2 + d x + e y with the critical point at (x0, y0)
		long d = -(2L * a * x0 + (long) b * y0);
		long e = -((long) b * x0 + 2L * c * y0);
		long D = 4L * a * c - (long) b * b;
		String fTex = a + "x^2" + Stats.term(b, "xy") + Stats.term(c, "y^2") + Stats.term(d, "x") + Stats.term(e, "y");
		Task t = new Task("Find the critical point of $f(x, y) = " + fTex + "$ and say what kind it is.");
		t.add(Quiz.vec("$(x, y) =$", x0, y0));
		int kind = D < 0 ? 2 : a > 0 ? 0 : 1;
		t.add(Quiz.choice("It's a", kind, "Minimum", "Maximum", "Saddle point"));
		return t.solution("$f_x = " + 2 * a + "x" + Stats.term(b, "y") + Stats.signed(d) + " = 0$ and $f_y = " + b + "x" + Stats.term(2L * c, "y") + Stats.signed(e) + " = 0$ give $(" + x0 + ", " + y0
				+ ")$.\n$D = f_{xx} f_{yy} - f_{xy}^2 = (" + 2 * a + ")(" + 2 * c + ") - (" + b + ")^2 = " + D + "$" + (D < 0 ? " < 0: a saddle." : a > 0 ? " > 0 and $f_{xx} > 0$: a minimum." : " > 0 and $f_{xx} < 0$: a maximum."));
	}

	static Task lagrange(Random r)
	{
		if (r.nextBoolean())
		{
			int s = 2 * ri(r, 2, 20);
			Task t = new Task("Maximize $f(x, y) = xy$ subject to $x + y = " + s + "$.");
			t.add(Quiz.num("max value =", s * s / 4.0));
			return t.solution("$\\nabla f = \\lambda \\nabla g$: $y = \\lambda$, $x = \\lambda$, so $x = y = " + s / 2 + "$ and $f = " + s * s / 4 + "$.");
		}
		int rad = ri(r, 1, 9);
		Task t = new Task("Maximize $f(x, y) = x + y$ on the circle $x^2 + y^2 = " + rad * rad + "$.");
		t.add(Quiz.num("max value =", rad * Math.sqrt(2)));
		t.blanks.get(0).shown = "$" + (rad == 1 ? "" : rad) + "\\sqrt{2} \\approx " + Stats.num(rad * Math.sqrt(2), 4) + "$";
		return t.solution("$(1, 1) = \\lambda (2x, 2y)$ gives $x = y$. Then $2x^2 = " + rad * rad + "$, $x = \\frac{" + rad + "}{\\sqrt{2}}$, and $x + y = " + (rad == 1 ? "" : rad) + "\\sqrt{2}$.");
	}

	static Task doubleRect(Random r)
	{
		int a = ri(r, 1, 4);
		int b = ri(r, 1, 4);
		int p = ri(r, 1, 6);
		int q = ri(r, 1, 6);
		if (r.nextBoolean())
		{
			Task t = new Task("Evaluate $\\int_0^{" + a + "} \\int_0^{" + b + "} (" + p + "x + " + q + "y) \\, dy \\, dx$");
			Q ans = new Q((long) p * a * a * b, 2).plus(new Q((long) q * a * b * b, 2));
			t.add(Quiz.frac("Value =", ans));
			return t.solution("Inside (y): $" + p + "xy + \\frac{" + q + "y^2}{2}$ from 0 to " + b + " gives $" + p * b + "x + " + new Q((long) q * b * b, 2).tex() + "$. Then integrate in x from 0 to " + a
					+ ": $" + ans.tex() + "$.");
		}
		Task t = new Task("Evaluate $\\int_0^{" + a + "} \\int_0^{" + b + "} xy \\, dy \\, dx$");
		Q ans = new Q((long) a * a * b * b, 4);
		t.add(Quiz.frac("Value =", ans));
		return t.solution("It splits: $\\left(\\int_0^{" + a + "} x \\, dx\\right)\\left(\\int_0^{" + b + "} y \\, dy\\right) = \\frac{" + a + "^2}{2} \\cdot \\frac{" + b + "^2}{2} = " + ans.tex() + "$.");
	}
}
