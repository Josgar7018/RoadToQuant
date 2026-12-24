package roadToQuant;

import java.util.function.DoubleUnaryOperator;

import static roadToQuant.Art.*;

/** Calculus pictures. */
final class ArtsCalc {

	private ArtsCalc()
	{
	}

	static Art of(String id)
	{
		switch (id)
		{
		case "calc.riemann.right":
			return riemann("right");
		case "calc.riemann.left":
			return riemann("left");
		case "calc.riemann.mid":
			return riemann("mid");
		case "calc.deriv.point":
			return secant();
		case "calc.limits.factor":
			return hole();
		case "calc.limits.inf":
			return asymptote();
		case "calc.limits.trig":
			return sinOverX();
		case "calc.deriv.power":
			return powerSlopes();
		case "calc.deriv.explog":
			return expSlope();
		case "calc.deriv.trig":
			return sinSlope();
		case "calc.rules.product":
			return productRect();
		case "calc.rules.chain":
			return chainGears();
		case "calc.riemann.sigma":
			return staircase();
		case "calc.apps.tangent":
			return tangentLine();
		case "calc.apps.opt":
			return optimum();
		case "calc.apps.rates":
			return growingCircle();
		case "calc.integrals.anti":
			return plusC();
		case "calc.integrals.ftc":
			return ftc();
		case "calc.integrals.area":
			return between();
		case "calc.volumes.disk":
			return disks();
		case "calc.tech.improper":
			return improper();
		case "calc.series.geo":
			return halves();
		case "calc.series.conv":
			return partialSums();
		case "calc.series.taylor":
			return taylorSin();
		case "calc.series.approx":
			return taylorExp();
		case "calc.partials.partial":
			return slice();
		case "calc.partials.grad":
			return gradient();
		case "calc.partials.dir":
			return directional();
		case "calc.multiopt.crit":
			return critical();
		case "calc.multiopt.lagrange":
			return lagrange();
		case "calc.double.rect":
			return columns();
		default:
			return null;
		}
	}

	/** Strips under a curve, heights taken at the left end, right end or middle. */
	static Art riemann(String mode)
	{
		DoubleUnaryOperator f = x -> 0.35 * x * x + 1;
		Axes ax = new Axes(-0.3, 4.6, -0.4, 7.4, 90, 26, 640, 250);
		String where = mode.equals("mid") ? "**middle**" : "**" + mode + "** end";
		String sum = mode.equals("left") ? "$f(x_0) + f(x_1) + f(x_2) + f(x_3)$" : mode.equals("right") ? "$f(x_1) + f(x_2) + f(x_3) + f(x_4)$"
				: "$f(0.5) + f(1.5) + f(2.5) + f(3.5)$";
		Art a = new Art(310);
		a.beat("Here's $f(x)$ from $x = 0$ to $x = 4$. We want the area under it.");
		a.add((g, p) -> {
			ax.draw(g, "x", "y");
			ax.xTicks(g, 1, 2, 3, 4);
			ax.curve(g, f, -0.2, 4.5, p, TEAL, 3f);
			text(g, "$f(x)$", ax.X(1.0) - 6, ax.Y(f.applyAsDouble(1.0)) - 34, 17, TEAL);
		});
		a.beat("Cut $[0, 4]$ into $n = 4$ strips. Each is $\\Delta x = \\frac{4 - 0}{4} = 1$ wide.");
		a.add((g, p) -> {
			g.setColor(alpha(DIM, 0.8 * p));
			dashed(g, 1.4f);
			for (int i = 0; i <= 4; i++)
			{
				g.draw(new java.awt.geom.Line2D.Double(ax.X(i), ax.Y(0), ax.X(i), ax.Y(f.applyAsDouble(i)) - 6));
			}
			fade(g, p);
			for (int i = 0; i <= 4; i++)
			{
				text(g, "$x_" + i + "$", ax.X(i), ax.Y(0) + 34, 14, DIM);
			}
		});
		a.beat("Each strip's height is $f$ at its " + where + ". Add up those heights: " + sum + ".");
		a.until(3, (g, p) -> ax.rects(g, f, 0, 4, 4, mode, p, alpha(BLUE, 0.35), BLUE));
		a.beat("Multiply the total by $\\Delta x$ at the very end. With more strips ($n = 8$ here) the rectangles hug the curve and the sum gets closer to the true area.");
		a.add((g, p) -> {
			ax.area(g, f, null, 0, 4, 1, alpha(TEAL, 0.12));
			ax.rects(g, f, 0, 4, 8, mode, p, alpha(BLUE, 0.35), BLUE);
			ax.curve(g, f, -0.2, 4.5, 1, TEAL, 3f);
		});
		return a;
	}

	/** A secant line turning into the tangent as h shrinks. */
	static Art secant()
	{
		DoubleUnaryOperator f = x -> 0.3 * x * x + 0.5;
		Axes ax = new Axes(-0.5, 5, -0.5, 8, 100, 24, 600, 256);
		double x0 = 1.5;
		double[] hs = { 2.5, 2.5, 0.4, 0.4 };
		Art a = new Art(310);
		a.beat("Take a point on the curve, at $x = a$.");
		a.add((g, p) -> {
			ax.draw(g, "x", "y");
			ax.curve(g, f, -0.4, 4.9, p, TEAL, 3f);
			fade(g, p);
			ax.point(g, x0, f.applyAsDouble(x0), INK, 6);
			text(g, "$a$", ax.X(x0), ax.Y(0) + 16, 15, DIM);
		});
		a.beat("Pick a second point $h$ further along. The line through both (a **secant**) has slope $\\frac{f(a + h) - f(a)}{h}$: rise over run.");
		a.add((g, p, b, t) -> {
			double h = Art.at(hs, b, t);
			double x1 = x0 + h;
			double y0 = f.applyAsDouble(x0);
			double y1 = f.applyAsDouble(x1);
			double slope = (y1 - y0) / h;
			fade(g, p);
			if (b < 3)
			{
				ax.slopeLine(g, x0, y0, slope, -0.4, 5, 1, ORANGE, 2.4f);
			}
			g.setColor(alpha(DIM, 0.9));
			dashed(g, 1.4f);
			g.draw(new java.awt.geom.Line2D.Double(ax.X(x0), ax.Y(y0), ax.X(x1), ax.Y(y0)));
			g.draw(new java.awt.geom.Line2D.Double(ax.X(x1), ax.Y(y0), ax.X(x1), ax.Y(y1)));
			ax.point(g, x1, y1, ORANGE, 6);
			ax.point(g, x0, y0, INK, 6);
			if (h > 0.8)
			{
				text(g, "$h$", (ax.X(x0) + ax.X(x1)) / 2, ax.Y(y0) + 16, 15, DIM);
				text(g, "rise", ax.X(x1) + 28, (ax.Y(y0) + ax.Y(y1)) / 2, 14, DIM);
			}
		});
		a.beat("Now let $h$ shrink. The second point slides toward the first, and the secant swings around.");
		a.beat("In the limit $h \\to 0$ it becomes the **tangent line**. Its slope is the derivative $f'(a) = \\lim_{h \\to 0} \\frac{f(a + h) - f(a)}{h}$.");
		a.add((g, p) -> {
			double y0 = f.applyAsDouble(x0);
			ax.slopeLine(g, x0, y0, 0.6 * x0, -0.4, 5, p, GOLD, 3f);
			fade(g, p);
			text(g, "tangent", ax.X(4.2), ax.Y(y0 + 0.6 * x0 * (4.2 - x0)) - 16, 15, GOLD);
		});
		return a;
	}

	/** y = x + 2 with a hole at x = -5. */
	static Art hole()
	{
		DoubleUnaryOperator f = x -> x + 2;
		Axes ax = new Axes(-9, 1.5, -7.5, 3.5, 110, 20, 620, 270);
		double[] gap = { 3.5, 3.5, 0.25 };
		Art a = new Art(320);
		a.beat("$\\frac{(x + 5)(x + 2)}{x + 5}$ is the line $y = x + 2$, except at $x = -5$, where it's $\\frac{0}{0}$: a hole.");
		a.add((g, p) -> {
			ax.draw(g, "x", "y");
			ax.xTicks(g, -5);
			ax.curve(g, f, -9, 1.5, p, TEAL, 3f);
			fade(g, p);
			dot(g, ax.X(-5), ax.Y(-3), 7, new java.awt.Color(19, 29, 46));
			ring(g, ax.X(-5), ax.Y(-3), 7, TEAL, 2.4f);
		});
		a.beat("Slide in from both sides. On the left and on the right, the outputs creep toward the same height.");
		a.add((g, p, b, t) -> {
			double d = Art.at(gap, b, t);
			fade(g, p);
			for (int s = -1; s <= 1; s += 2)
			{
				double x = -5 + s * d;
				ax.guide(g, x, f.applyAsDouble(x), s < 0 ? BLUE : ORANGE);
				ax.point(g, x, f.applyAsDouble(x), s < 0 ? BLUE : ORANGE, 6);
			}
		});
		a.beat("Both sides head to $-3$, so the limit is $-3$, even though the function itself has no value at $-5$.");
		a.add((g, p) -> {
			fade(g, p);
			text(g, "$\\lim = -3$", ax.X(-5) + 80, ax.Y(-3) + 30, 20, GOLD);
			g.setColor(alpha(GOLD, 0.8));
			dashed(g, 1.6f);
			g.draw(new java.awt.geom.Line2D.Double(ax.X(-9), ax.Y(-3), ax.X(1.5), ax.Y(-3)));
		});
		return a;
	}

	static Art asymptote()
	{
		DoubleUnaryOperator f = x -> (2 * x * x + 1) / (x * x + 3 * x + 3);
		Axes ax = new Axes(-1, 60, -0.3, 2.6, 90, 26, 650, 250);
		Art a = new Art(310);
		a.beat("$f(x) = \\frac{2x^2 + 1}{x^2 + 3x + 3}$. Watch what happens as $x$ grows.");
		a.add((g, p) -> {
			ax.draw(g, "x", "y");
			ax.xTicks(g, 20, 40, 60);
			ax.yTicks(g, 1, 2);
			ax.curve(g, f, 0, 60, p, TEAL, 3f);
		});
		a.beat("For huge $x$, only the biggest powers matter: $f(x)$ acts like $\\frac{2x^2}{x^2} = 2$.");
		a.add((g, p) -> {
			g.setColor(alpha(GOLD, 0.9 * p));
			dashed(g, 1.8f);
			g.draw(new java.awt.geom.Line2D.Double(ax.X(0), ax.Y(2), ax.X(60), ax.Y(2)));
			fade(g, p);
			text(g, "$y = 2$", ax.X(54), ax.Y(2) - 18, 17, GOLD);
		});
		a.beat("So the curve flattens out toward $y = 2$: the limit as $x \\to \\infty$ is the ratio of the leading coefficients.");
		a.add((g, p) -> {
			fade(g, p);
			for (double x : new double[] { 5, 15, 45 })
			{
				ax.point(g, x, f.applyAsDouble(x), ORANGE, 5);
				text(g, "$" + Art.fmt(Math.round(f.applyAsDouble(x) * 1000) / 1000.0) + "$", ax.X(x), ax.Y(f.applyAsDouble(x)) + 22, 14, ORANGE);
			}
		});
		return a;
	}

	static Art sinOverX()
	{
		Axes ax = new Axes(-2.2, 2.2, -1.4, 1.6, 120, 18, 600, 280);
		DoubleUnaryOperator r = x -> Math.abs(x) < 1e-9 ? Double.NaN : Math.sin(x) / x;
		Art a = new Art(320);
		a.beat("Near 0, the curve $y = \\sin x$ hugs the line $y = x$ (its tangent line).");
		a.add((g, p) -> {
			ax.draw(g, "x", "y");
			ax.curve(g, x -> x, -2.2, 2.2, p, FAINT, 2f);
			ax.curve(g, Math::sin, -2.2, 2.2, p, TEAL, 3f);
			fade(g, p);
			text(g, "$y = x$", ax.X(1.45), ax.Y(1.45) - 4, 15, DIM);
			text(g, "$\\sin x$", ax.X(1.9), ax.Y(Math.sin(1.9)) + 20, 15, TEAL);
		});
		a.beat("So $\\frac{\\sin x}{x}$ is about $\\frac{x}{x} = 1$ for small $x$. Here it is, with a hole at 0.");
		a.add((g, p) -> {
			ax.curve(g, r, -2.2, 2.2, p, ORANGE, 3f);
			fade(g, p);
			dot(g, ax.X(0), ax.Y(1), 6, new java.awt.Color(19, 29, 46));
			ring(g, ax.X(0), ax.Y(1), 6, ORANGE, 2.2f);
			text(g, "$\\frac{\\sin x}{x}$", ax.X(-1.6), ax.Y(r.applyAsDouble(-1.6)) - 24, 15, ORANGE);
		});
		a.beat("The hole is at height 1: $\\lim_{x \\to 0} \\frac{\\sin x}{x} = 1$. L'Hôpital agrees: $\\frac{\\cos 0}{1} = 1$.");
		a.add((g, p) -> {
			fade(g, p);
			text(g, "$1$", ax.X(0) + 18, ax.Y(1) - 16, 18, GOLD);
		});
		return a;
	}

	static Art powerSlopes()
	{
		DoubleUnaryOperator f = x -> x * x;
		Axes ax = new Axes(-2.6, 2.6, -0.8, 6.2, 150, 20, 540, 270);
		double[] xs = { -1.5, 0, 1, 2 };
		Art a = new Art(320);
		a.beat("$f(x) = x^2$. Its slope changes from point to point.");
		a.add((g, p) -> {
			ax.draw(g, "x", "y");
			ax.curve(g, f, -2.5, 2.5, p, TEAL, 3f);
		});
		a.beat("Tangent lines at a few points: the slope at $x$ is always $2x$.");
		a.add((g, p) -> {
			for (int k = 0; k < xs.length; k++)
			{
				double vis = Math.max(0, Math.min(1, p * xs.length - k));
				double x = xs[k];
				ax.slopeLine(g, x, x * x, 2 * x, x - 0.9, x + 0.9, vis, GOLD, 2.2f);
				fade(g, vis);
				ax.point(g, x, x * x, INK, 5);
				text(g, "slope $" + Art.fmt(2 * x) + "$", ax.X(x) + (x < 0 ? -50 : 52), ax.Y(x * x) + (x == 0 ? 22 : 0), 14, GOLD);
				fade(g, 1);
			}
		});
		a.beat("That's the power rule: bring the power down, lower it by one. $x^2 \\to 2x^1$, and in general $x^n \\to n x^{n-1}$.");
		return a;
	}

	static Art expSlope()
	{
		Axes ax = new Axes(-3, 2.2, -0.6, 8.5, 150, 20, 540, 270);
		Art a = new Art(320);
		a.beat("$y = e^x$. It's the one curve whose slope at every point equals its height.");
		a.add((g, p) -> {
			ax.draw(g, "x", "y");
			ax.curve(g, Math::exp, -3, 2.15, p, TEAL, 3f);
		});
		a.beat("At $x = 0$ the height is 1 and the slope is 1. At $x = 2$ the height is $e^2 \\approx 7.4$ and so is the slope.");
		a.add((g, p) -> {
			for (double x : new double[] { 0, 2 })
			{
				double y = Math.exp(x);
				ax.slopeLine(g, x, y, y, x - 1.2, x + 0.5, p, GOLD, 2.2f);
				fade(g, p);
				ax.point(g, x, y, INK, 5);
				ax.guide(g, x, y, DIM);
				text(g, x == 0 ? "slope 1" : "slope 7.4", ax.X(x) - 58, ax.Y(y) - 4, 14, GOLD);
				fade(g, 1);
			}
		});
		a.beat("So $\\frac{d}{dx} e^x = e^x$. Other bases need a factor: $\\frac{d}{dx} a^x = a^x \\ln a$, and $\\frac{d}{dx} \\ln x = \\frac{1}{x}$.");
		return a;
	}

	static Art sinSlope()
	{
		Axes top = new Axes(-0.3, 6.6, -1.4, 1.4, 110, 14, 620, 130);
		Axes bot = new Axes(-0.3, 6.6, -1.4, 1.4, 110, 176, 620, 130);
		double[] xs = { 0, Math.PI / 2, Math.PI, 3 * Math.PI / 2 };
		Art a = new Art(320);
		a.beat("Top: $y = \\sin x$. Read off its slope at a few points.");
		a.add((g, p) -> {
			top.draw(g, "x", null);
			top.curve(g, Math::sin, 0, 6.5, p, TEAL, 3f);
			fade(g, p);
			text(g, "$\\sin x$", 76, top.Y(0), 15, TEAL);
		});
		a.beat("Slope 1 at 0, slope 0 at the top, slope $-1$ at $\\pi$, slope 0 at the bottom.");
		a.add((g, p) -> {
			for (int k = 0; k < xs.length; k++)
			{
				double vis = Math.max(0, Math.min(1, p * 4 - k));
				double x = xs[k];
				top.slopeLine(g, x, Math.sin(x), Math.cos(x), x - 0.6, x + 0.6, vis, GOLD, 2.2f);
				fade(g, vis);
				bot.point(g, x, Math.cos(x), GOLD, 5);
				fade(g, 1);
			}
		});
		a.beat("Plot those slopes underneath and you get $\\cos x$. So $\\frac{d}{dx} \\sin x = \\cos x$ (and $\\frac{d}{dx} \\cos x = -\\sin x$).");
		a.add((g, p) -> {
			bot.draw(g, "x", null);
			bot.curve(g, Math::cos, 0, 6.5, p, ORANGE, 3f);
			fade(g, p);
			text(g, "$\\cos x$", 76, bot.Y(0), 15, ORANGE);
		});
		return a;
	}

	static Art productRect()
	{
		double x = 220;
		double y = 84;
		double fw = 300;
		double gh = 166;
		Art a = new Art(300);
		a.beat("Think of $f \\cdot g$ as the area of a rectangle with sides $f$ and $g$.");
		a.add((g, p) -> {
			fade(g, p);
			box(g, x, y, fw, gh, alpha(BLUE, 0.3), BLUE);
			text(g, "$f$", x + fw / 2, y + gh + 18, 18, BLUE);
			text(g, "$g$", x - 18, y + gh / 2, 18, BLUE);
			text(g, "$f g$", x + fw / 2, y + gh / 2, 22, INK);
		});
		a.beat("Nudge $x$: $f$ grows by $df$ and $g$ grows by $dg$. The new area is the old one plus two strips (and a tiny corner).");
		a.add((g, p) -> {
			double df = 60 * Art.ease(p);
			double dg = 44 * Art.ease(p);
			box(g, x + fw, y, df, gh, alpha(ORANGE, 0.35), ORANGE);
			box(g, x, y - dg, fw, dg, alpha(GREEN, 0.35), GREEN);
			box(g, x + fw, y - dg, df, dg, alpha(DIM, 0.3), DIM);
			fade(g, p);
			text(g, "$g \\, df$", x + fw + df / 2, y + gh / 2, 17, ORANGE);
			text(g, "$f \\, dg$", x + fw / 2, y - dg / 2, 17, GREEN);
			text(g, "$df$", x + fw + df / 2, y + gh + 18, 15, ORANGE);
			text(g, "$dg$", x - 22, y - dg / 2, 15, GREEN);
		});
		a.beat("The corner is too small to matter, so the area changes by $f \\, dg + g \\, df$: $(fg)' = f'g + fg'$.");
		return a;
	}

	static Art chainGears()
	{
		Art a = new Art(260);
		double y = 110;
		String[] names = { "$x$", "$u = g(x)$", "$y = f(u)$" };
		double[] xs = { 140, 420, 700 };
		a.beat("A chain: $x$ goes into $g$, which makes $u$; $u$ goes into $f$, which makes $y$.");
		a.add((g, p) -> {
			fade(g, p);
			for (int i = 0; i < 3; i++)
			{
				box(g, xs[i] - 85, y - 30, 170, 60, PANEL, i == 0 ? DIM : i == 1 ? BLUE : ORANGE);
				text(g, names[i], xs[i], y, 19, INK);
			}
			arrow(g, xs[0] + 90, y, xs[1] - 92, y, DIM, 2.4f);
			arrow(g, xs[1] + 90, y, xs[2] - 92, y, DIM, 2.4f);
		});
		a.beat("Say $u$ changes 3 times as fast as $x$ ($g' = 3$), and $y$ changes 2 times as fast as $u$ ($f' = 2$).");
		a.add((g, p) -> {
			fade(g, p);
			text(g, "$\\times 3$", (xs[0] + xs[1]) / 2, y - 26, 20, BLUE);
			text(g, "$\\times 2$", (xs[1] + xs[2]) / 2, y - 26, 20, ORANGE);
		});
		a.beat("Then $y$ changes $3 \\times 2 = 6$ times as fast as $x$. Rates multiply: $\\frac{dy}{dx} = f'(g(x)) \\cdot g'(x)$.");
		a.add((g, p) -> {
			fade(g, p);
			g.setColor(GOLD);
			stroke(g, 2.4f);
			java.awt.geom.QuadCurve2D.Double c = new java.awt.geom.QuadCurve2D.Double(xs[0], y + 34, (xs[0] + xs[2]) / 2, y + 120, xs[2], y + 34);
			g.draw(c);
			text(g, "$\\times 6$", (xs[0] + xs[2]) / 2, y + 88, 22, GOLD);
		});
		return a;
	}

	static Art staircase()
	{
		int n = 6;
		double c = 30;
		double x0 = 260;
		double y0 = 250;
		Art a = new Art(290);
		a.beat("$1 + 2 + 3 + \\cdots + n$ as a staircase of blocks (here $n = 6$).");
		a.add((g, p) -> {
			for (int i = 1; i <= n; i++)
			{
				double vis = Math.max(0, Math.min(1, p * n - (i - 1)));
				fade(g, vis);
				for (int j = 0; j < i; j++)
				{
					box(g, x0 + (i - 1) * c, y0 - (j + 1) * c, c - 2, c - 2, alpha(BLUE, 0.5), BLUE);
				}
			}
		});
		a.beat("A second copy, turned upside down, fits on top exactly.");
		a.add((g, p) -> {
			double drop = (1 - Art.ease(p)) * -60;
			for (int i = 1; i <= n; i++)
			{
				for (int j = 0; j < n + 1 - i; j++)
				{
					fade(g, p);
					box(g, x0 + (i - 1) * c, y0 - (n + 1) * c + j * c + drop, c - 2, c - 2, alpha(ORANGE, 0.5), ORANGE);
				}
			}
		});
		a.beat("Together they make an $n$ by $n + 1$ rectangle, so one staircase is half of it: $\\sum_{i=1}^{n} i = \\frac{n(n+1)}{2}$.");
		a.add((g, p) -> {
			fade(g, p);
			text(g, "$n = 6$", x0 + n * c / 2, y0 + 18, 16, DIM);
			text(g, "$n + 1 = 7$", x0 + n * c + 60, y0 - (n + 1) * c / 2, 16, DIM);
			text(g, "$\\frac{6 \\cdot 7}{2} = 21$", 640, 90, 22, GOLD);
		});
		return a;
	}

	static Art tangentLine()
	{
		DoubleUnaryOperator f = x -> 0.25 * x * x * x - x + 2;
		DoubleUnaryOperator df = x -> 0.75 * x * x - 1;
		Axes ax = new Axes(-2.6, 3, -1, 6, 130, 20, 580, 270);
		double a0 = 1.8;
		Art a = new Art(320);
		a.beat("To write the tangent line at $x = a$ you need two things. First the point: $(a, f(a))$.");
		a.add((g, p) -> {
			ax.draw(g, "x", "y");
			ax.curve(g, f, -2.5, 2.9, p, TEAL, 3f);
			fade(g, p);
			ax.guide(g, a0, f.applyAsDouble(a0), DIM);
			ax.point(g, a0, f.applyAsDouble(a0), INK, 6);
			text(g, "$(a, f(a))$", ax.X(a0) - 64, ax.Y(f.applyAsDouble(a0)) - 14, 15, INK);
		});
		a.beat("Then the slope: $m = f'(a)$.");
		a.add((g, p) -> ax.slopeLine(g, a0, f.applyAsDouble(a0), df.applyAsDouble(a0), a0 - 1.6, a0 + 1, p, GOLD, 2.6f));
		a.beat("Point-slope form: $y = f(a) + f'(a)(x - a)$. Near $a$ the line and the curve are nearly the same.");
		a.add((g, p) -> {
			fade(g, p);
			double x1 = a0 + 0.6;
			double y0 = f.applyAsDouble(a0);
			double y1 = y0 + df.applyAsDouble(a0) * 0.6;
			g.setColor(alpha(GOLD, 0.9));
			dashed(g, 1.4f);
			g.draw(new java.awt.geom.Line2D.Double(ax.X(a0), ax.Y(y0), ax.X(x1), ax.Y(y0)));
			g.draw(new java.awt.geom.Line2D.Double(ax.X(x1), ax.Y(y0), ax.X(x1), ax.Y(y1)));
			text(g, "run", (ax.X(a0) + ax.X(x1)) / 2, ax.Y(y0) + 14, 13, GOLD);
			text(g, "rise", ax.X(x1) + 24, (ax.Y(y0) + ax.Y(y1)) / 2, 13, GOLD);
		});
		return a;
	}

	static Art optimum()
	{
		DoubleUnaryOperator f = x -> -0.5 * (x - 2) * (x - 2) + 4;
		Axes ax = new Axes(-0.4, 4.6, -0.4, 5, 140, 20, 560, 260);
		Art a = new Art(310);
		a.beat("Where is this curve highest?");
		a.add((g, p) -> {
			ax.draw(g, "x", "y");
			ax.curve(g, f, -0.3, 4.4, p, TEAL, 3f);
		});
		a.beat("Going up, the slope is positive. Going down, it's negative. At the very top it's exactly 0: the tangent is flat.");
		a.add((g, p) -> {
			double[][] pts = { { 0.9, 1.1 }, { 3.1, -1.1 } };
			for (double[] q : pts)
			{
				ax.slopeLine(g, q[0], f.applyAsDouble(q[0]), q[1], q[0] - 0.6, q[0] + 0.6, p, ORANGE, 2.2f);
			}
			ax.slopeLine(g, 2, 4, 0, 1.3, 2.7, p, GOLD, 2.6f);
			fade(g, p);
			text(g, "$f' > 0$", ax.X(0.6), ax.Y(f.applyAsDouble(0.9)) - 26, 15, ORANGE);
			text(g, "$f' < 0$", ax.X(3.5), ax.Y(f.applyAsDouble(3.1)) - 26, 15, ORANGE);
			text(g, "$f' = 0$", ax.X(2), ax.Y(4) - 20, 15, GOLD);
		});
		a.beat("So solve $f'(x) = 0$ for the candidates, then check them (and the ends of the range) to find the max or min.");
		a.add((g, p) -> {
			fade(g, p);
			ax.guide(g, 2, 4, GOLD);
			ax.point(g, 2, 4, GOLD, 6);
		});
		return a;
	}

	static Art growingCircle()
	{
		double cx = 300;
		double cy = 150;
		double[] r = { 50, 80, 110 };
		Art a = new Art(300);
		a.beat("A circle's radius grows at a steady rate, say $\\frac{dr}{dt} = 2$ cm/s.");
		a.add((g, p, b, t) -> {
			double rr = Art.at(r, b, t);
			fade(g, p);
			dot(g, cx, cy, rr, alpha(BLUE, 0.25));
			ring(g, cx, cy, rr, BLUE, 2.4f);
			line(g, cx, cy, cx + rr, cy, INK, 2f);
			text(g, "$r$", cx + rr / 2, cy - 14, 17, INK);
		});
		a.beat("The area grows faster and faster: each new ring of width $dr$ has area about (circumference) $\\times$ $dr$ $= 2\\pi r \\, dr$.");
		a.add((g, p, b, t) -> {
			double rr = Art.at(r, b, t);
			fade(g, p);
			java.awt.geom.Area band = new java.awt.geom.Area(new java.awt.geom.Ellipse2D.Double(cx - rr - 12, cy - rr - 12, 2 * rr + 24, 2 * rr + 24));
			band.subtract(new java.awt.geom.Area(new java.awt.geom.Ellipse2D.Double(cx - rr, cy - rr, 2 * rr, 2 * rr)));
			g.setColor(alpha(ORANGE, 0.55));
			g.fill(band);
			text(g, "$dr$", cx + rr + 24, cy + 18, 15, ORANGE);
			text(g, "$A = \\pi r^2$", 600, 110, 22, INK);
		});
		a.beat("Differentiate both sides in time: $\\frac{dA}{dt} = 2\\pi r \\frac{dr}{dt}$. Then plug in the moment you care about.");
		a.add((g, p) -> {
			fade(g, p);
			text(g, "$\\frac{dA}{dt} = 2\\pi r \\frac{dr}{dt}$", 600, 180, 22, GOLD);
		});
		return a;
	}

	static Art plusC()
	{
		Axes ax = new Axes(-2.5, 2.5, -2.5, 6.5, 150, 18, 540, 272);
		Art a = new Art(320);
		a.beat("We want a function whose slope is $2x$. $x^2$ works.");
		a.add((g, p) -> {
			ax.draw(g, "x", "y");
			ax.curve(g, x -> x * x, -2.5, 2.5, p, TEAL, 3f);
		});
		a.beat("But so does $x^2 + 1$, $x^2 + 3$, $x^2 - 2$: shifting up or down doesn't change any slope.");
		a.add((g, p) -> {
			double[] cs = { 3, 1, -2 };
			for (int k = 0; k < cs.length; k++)
			{
				double c = cs[k];
				double vis = Math.max(0, Math.min(1, p * 3 - k));
				ax.curve(g, x -> x * x + c, -2.5, 2.5, vis, alpha(TEAL, 0.55), 2f);
			}
		});
		a.beat("At any $x$ the tangents are parallel. So the answer is a whole family: $\\int 2x \\, dx = x^2 + C$.");
		a.add((g, p) -> {
			for (double c : new double[] { 3, 1, 0, -2 })
			{
				ax.slopeLine(g, 1.2, 1.44 + c, 2.4, 0.6, 1.8, p, GOLD, 2f);
			}
		});
		return a;
	}

	static Art ftc()
	{
		DoubleUnaryOperator f = x -> 0.5 * Math.sin(x) + 1.2;
		Axes ax = new Axes(-0.3, 6.4, -0.3, 2.2, 110, 22, 620, 250);
		double lo = 1;
		double hi = 5;
		Art a = new Art(300);
		a.beat("The definite integral $\\int_a^b f(x) \\, dx$ is the area under $f$ from $a$ to $b$.");
		a.add((g, p) -> {
			ax.draw(g, "x", "y");
			ax.curve(g, f, 0, 6.3, 1, TEAL, 3f);
			ax.area(g, f, null, lo, hi, p, alpha(TEAL, 0.3));
			text(g, "$a$", ax.X(lo), ax.Y(0) + 16, 16, DIM);
			text(g, "$b$", ax.X(hi), ax.Y(0) + 16, 16, DIM);
		});
		a.beat("Let $F$ be any antiderivative ($F' = f$). $F(x)$ is the area piling up as you sweep to the right.");
		a.add((g, p) -> {
			double sweep = lo + (hi - lo) * Art.ease(p);
			ax.area(g, f, null, lo, sweep, 1, alpha(GOLD, 0.35));
			line(g, ax.X(sweep), ax.Y(0), ax.X(sweep), ax.Y(f.applyAsDouble(sweep)), GOLD, 2.4f);
		});
		a.beat("So the area is just a difference: $\\int_a^b f(x) \\, dx = F(b) - F(a)$. No rectangles needed.");
		a.add((g, p) -> {
			fade(g, p);
			text(g, "$F(b) - F(a)$", ax.X(3), ax.Y(0.6), 22, INK);
		});
		return a;
	}

	static Art between()
	{
		DoubleUnaryOperator top = x -> 2 * x;
		DoubleUnaryOperator bot = x -> x * x;
		Axes ax = new Axes(-0.4, 2.6, -0.4, 5.4, 170, 20, 500, 270);
		Art a = new Art(320);
		a.beat("Two curves: $y = 2x$ and $y = x^2$. They cross where $2x = x^2$: at $x = 0$ and $x = 2$.");
		a.add((g, p) -> {
			ax.draw(g, "x", "y");
			ax.curve(g, top, -0.3, 2.5, p, BLUE, 3f);
			ax.curve(g, bot, -0.3, 2.3, p, ORANGE, 3f);
			fade(g, p);
			ax.point(g, 0, 0, INK, 5);
			ax.point(g, 2, 4, INK, 5);
			text(g, "$y = 2x$", ax.X(0.75) - 34, ax.Y(1.5) - 16, 16, BLUE);
			text(g, "$y = x^2$", ax.X(1.5) + 40, ax.Y(2.25) + 14, 16, ORANGE);
		});
		a.beat("Between them, $2x$ is on top. Each thin strip has height (top $-$ bottom).");
		a.add((g, p) -> {
			ax.area(g, top, bot, 0, 2, p, alpha(PURPLE, 0.35));
			fade(g, p);
			double x = 1.1;
			line(g, ax.X(x), ax.Y(bot.applyAsDouble(x)), ax.X(x), ax.Y(top.applyAsDouble(x)), GOLD, 3f);
		});
		a.beat("Add up the strips: area $= \\int_0^2 (2x - x^2) \\, dx = \\frac{4}{3}$.");
		return a;
	}

	static Art disks()
	{
		DoubleUnaryOperator f = x -> Math.sqrt(x);
		Axes ax = new Axes(-0.3, 4.6, -2.6, 2.6, 130, 14, 600, 280);
		Art a = new Art(310);
		a.beat("Take the region under $y = \\sqrt{x}$ from 0 to 4 and spin it around the $x$-axis.");
		a.add((g, p) -> {
			ax.draw(g, "x", "y");
			ax.curve(g, f, 0, 4, p, TEAL, 3f);
			ax.area(g, f, null, 0, 4, p, alpha(TEAL, 0.25));
		});
		a.beat("It sweeps out a solid. Its mirror image shows the bottom half.");
		a.add((g, p) -> {
			ax.curve(g, x -> -Math.sqrt(x), 0, 4, p, alpha(TEAL, 0.6), 2f);
			fade(g, p);
			g.setColor(alpha(TEAL, 0.6));
			stroke(g, 2f);
			g.draw(new java.awt.geom.Ellipse2D.Double(ax.X(4) - 18, ax.Y(2), 36, ax.Y(-2) - ax.Y(2)));
		});
		a.beat("Slice it into thin disks. A disk at $x$ has radius $f(x)$, so its volume is $\\pi f(x)^2 \\, dx$.");
		a.add((g, p) -> {
			for (int k = 1; k <= 7; k++)
			{
				double vis = Math.max(0, Math.min(1, p * 7 - (k - 1)));
				double x = k * 0.5;
				double r = f.applyAsDouble(x);
				fade(g, vis);
				g.setColor(alpha(GOLD, 0.25));
				java.awt.geom.Ellipse2D.Double e = new java.awt.geom.Ellipse2D.Double(ax.X(x) - 6, ax.Y(r), 12, ax.Y(-r) - ax.Y(r));
				g.fill(e);
				g.setColor(GOLD);
				stroke(g, 1.6f);
				g.draw(e);
			}
		});
		a.beat("Add the disks up: $V = \\int_0^4 \\pi (\\sqrt{x})^2 \\, dx = \\pi \\int_0^4 x \\, dx = 8\\pi$.");
		return a;
	}

	static Art improper()
	{
		Axes ax = new Axes(-0.2, 10.5, -0.15, 1.25, 110, 22, 640, 250);
		DoubleUnaryOperator f = x -> 1 / (x * x);
		Art a = new Art(300);
		a.beat("$\\int_1^\\infty \\frac{1}{x^2} \\, dx$: the area under $\\frac{1}{x^2}$ from 1 on, forever to the right.");
		a.add((g, p) -> {
			ax.draw(g, "x", "y");
			ax.xTicks(g, 1, 5, 10);
			ax.curve(g, f, 0.9, 10.5, 1, TEAL, 3f);
		});
		a.beat("Cut it off at $b$ and let $b$ grow. The area up to $b$ is $1 - \\frac{1}{b}$.");
		a.add((g, p) -> {
			double b = 1 + 9.4 * Art.ease(p);
			ax.area(g, f, null, 1, b, 1, alpha(TEAL, 0.3));
			line(g, ax.X(b), ax.Y(0), ax.X(b), ax.Y(f.applyAsDouble(b)), GOLD, 2.4f);
			fade(g, p);
			text(g, "$1 - \\frac{1}{b} = " + Art.fmt(Math.round((1 - 1 / b) * 100) / 100.0) + "$", ax.X(6.5), ax.Y(0.75), 20, GOLD);
		});
		a.beat("As $b \\to \\infty$ that goes to 1: an endless region with finite area. (Under $\\frac{1}{x}$ the area keeps growing forever.)");
		return a;
	}

	static Art halves()
	{
		double x = 250;
		double y = 30;
		double s = 250;
		Art a = new Art(300);
		a.beat("$\\frac{1}{2} + \\frac{1}{4} + \\frac{1}{8} + \\cdots$ Start with a square of area 1.");
		a.add((g, p) -> {
			fade(g, p);
			box(g, x, y, s, s, null, DIM);
			text(g, "$1$", x + s + 24, y + s / 2, 20, DIM);
		});
		a.beat("Shade half of it, then half of what's left, then half of that...");
		a.add((g, p) -> {
			double rx = x;
			double ry = y;
			double w = s;
			double h = s;
			java.awt.Color[] cs = { BLUE, ORANGE, GREEN, PINK, PURPLE, GOLD, TEAL, BLUE };
			for (int k = 0; k < 8; k++)
			{
				double vis = Math.max(0, Math.min(1, p * 8 - k));
				if (vis <= 0)
				{
					break;
				}
				fade(g, vis);
				if (k % 2 == 0)
				{
					box(g, rx, ry, w / 2, h, alpha(cs[k], 0.45), cs[k]);
					if (k < 4)
					{
						text(g, "$\\frac{1}{" + (1 << (k + 1)) + "}$", rx + w / 4, ry + h / 2, 18 - 2 * k, INK);
					}
					rx += w / 2;
					w /= 2;
				}
				else
				{
					box(g, rx, ry, w, h / 2, alpha(cs[k], 0.45), cs[k]);
					if (k < 4)
					{
						text(g, "$\\frac{1}{" + (1 << (k + 1)) + "}$", rx + w / 2, ry + h / 4, 18 - 2 * k, INK);
					}
					ry += h / 2;
					h /= 2;
				}
			}
		});
		a.beat("The pieces fill the whole square, so the sum is 1. In general $a + ar + ar^2 + \\cdots = \\frac{a}{1 - r}$ when $|r| < 1$.");
		a.add((g, p) -> {
			fade(g, p);
			text(g, "$\\frac{1/2}{1 - 1/2} = 1$", 640, 150, 22, GOLD);
		});
		return a;
	}

	static Art partialSums()
	{
		int n = 16;
		double[] harm = new double[n];
		double[] sq = new double[n];
		double h = 0;
		double q = 0;
		for (int k = 1; k <= n; k++)
		{
			h += 1.0 / k;
			q += 1.0 / (k * k);
			harm[k - 1] = h;
			sq[k - 1] = q;
		}
		Axes ax = new Axes(0, n + 1, 0, 3.6, 110, 20, 640, 250);
		Art a = new Art(300);
		a.beat("Add terms one at a time and track the running total (the partial sums).");
		a.add((g, p) -> {
			ax.draw(g, "terms", "total");
			ax.yTicks(g, 1, 2, 3);
		});
		a.beat("$\\sum \\frac{1}{n^2}$: the totals level off (at $\\frac{\\pi^2}{6} \\approx 1.64$). It **converges**.");
		a.add((g, p) -> {
			ax.bars(g, sq, 1, 0.38, p, alpha(GREEN, 0.75));
			fade(g, p);
			g.setColor(alpha(GREEN, 0.8));
			dashed(g, 1.4f);
			g.draw(new java.awt.geom.Line2D.Double(ax.X(0), ax.Y(Math.PI * Math.PI / 6), ax.X(n + 1), ax.Y(Math.PI * Math.PI / 6)));
		});
		a.beat("$\\sum \\frac{1}{n}$ (orange) keeps climbing, slowly but without limit. It **diverges**, even though its terms shrink to 0.");
		a.add((g, p) -> {
			Axes shifted = new Axes(-0.42, n + 0.58, 0, 3.6, 110, 20, 640, 250);
			shifted.bars(g, harm, 1, 0.38, p, alpha(ORANGE, 0.75));
		});
		return a;
	}

	static Art taylorSin()
	{
		Axes ax = new Axes(-4.2, 4.2, -2.2, 2.2, 110, 18, 620, 270);
		Art a = new Art(310);
		a.beat("$\\sin x$ near 0. Match it with polynomials, adding one term at a time.");
		a.add((g, p) -> {
			ax.draw(g, "x", "y");
			ax.curve(g, Math::sin, -4.2, 4.2, p, TEAL, 3.4f);
		});
		a.beat("Degree 1: $x$. Right near 0, not far away.");
		a.only((g, p) -> ax.curve(g, x -> x, -4.2, 4.2, p, ORANGE, 2.4f));
		a.beat("Degree 3: $x - \\frac{x^3}{6}$. Good over a wider stretch.");
		a.only((g, p) -> ax.curve(g, x -> x - x * x * x / 6, -4.2, 4.2, p, ORANGE, 2.4f));
		a.beat("Degree 5: $x - \\frac{x^3}{6} + \\frac{x^5}{120}$. Each coefficient is $\\frac{f^{(n)}(0)}{n!}$, and each term widens the match.");
		a.only((g, p) -> ax.curve(g, x -> x - x * x * x / 6 + Math.pow(x, 5) / 120, -4.2, 4.2, p, ORANGE, 2.4f));
		return a;
	}

	static Art taylorExp()
	{
		Axes ax = new Axes(-2.2, 2.2, -0.8, 7, 140, 18, 560, 270);
		Art a = new Art(310);
		a.beat("Approximate $e^{0.5}$ using what we know at 0.");
		a.add((g, p) -> {
			ax.draw(g, "x", "y");
			ax.curve(g, Math::exp, -2.2, 2.05, p, TEAL, 3.4f);
			fade(g, p);
			ax.guide(g, 0.5, Math.exp(0.5), DIM);
		});
		a.beat("Tangent line $1 + x$ gives 1.5. Close, a bit low.");
		a.add((g, p) -> {
			ax.curve(g, x -> 1 + x, -2.2, 2.2, p, ORANGE, 2.2f);
			fade(g, p);
			ax.point(g, 0.5, 1.5, ORANGE, 5);
		});
		a.beat("Add $\\frac{x^2}{2}$: $1 + x + \\frac{x^2}{2}$ gives 1.625, very close to $e^{0.5} \\approx 1.6487$. The error shrinks like the first term you left out.");
		a.add((g, p) -> {
			ax.curve(g, x -> 1 + x + x * x / 2, -2.2, 2.2, p, GOLD, 2.2f);
			fade(g, p);
			ax.point(g, 0.5, 1.625, GOLD, 5);
			ax.point(g, 0.5, Math.exp(0.5), TEAL, 5);
		});
		return a;
	}

	/** Contour circles of x^2 + y^2 on the left; on the right, the slice y = 1 as a curve. */
	static Art slice()
	{
		Axes map = new Axes(-2.4, 2.4, -2.4, 2.4, 60, 20, 270, 270);
		Axes cut = new Axes(-2.4, 2.4, -0.5, 7, 440, 20, 360, 270);
		Art a = new Art(320);
		a.beat("$f(x, y) = x^2 + y^2$ as a map: each ring is a height (a contour line).");
		a.add((g, p) -> {
			map.draw(g, "x", "y");
			for (int k = 1; k <= 5; k++)
			{
				double r = Math.sqrt(k);
				fade(g, Math.max(0, Math.min(1, p * 5 - (k - 1))));
				g.setColor(alpha(TEAL, 0.75));
				stroke(g, 1.6f);
				g.draw(new java.awt.geom.Ellipse2D.Double(map.X(-r), map.Y(r), map.X(r) - map.X(-r), map.Y(-r) - map.Y(r)));
			}
		});
		a.beat("A partial derivative freezes one variable. Hold $y = 1$ and walk in the $x$ direction.");
		a.add((g, p) -> {
			grow(g, map.X(-2.4), map.Y(1), map.X(2.4), map.Y(1), p, ORANGE, 3f);
			fade(g, p);
			text(g, "$y = 1$", map.X(1.9), map.Y(1) - 14, 14, ORANGE);
		});
		a.beat("Along that line $f = x^2 + 1$, an ordinary curve. Its slope is $\\frac{\\partial f}{\\partial x} = 2x$ (treat $y$ as a constant).");
		a.add((g, p) -> {
			cut.draw(g, "x", "f");
			cut.curve(g, x -> x * x + 1, -2.4, 2.4, p, ORANGE, 3f);
			cut.slopeLine(g, 1.2, 2.44, 2.4, 0.4, 2, p, GOLD, 2.4f);
			fade(g, p);
			text(g, "slope $2x$", cut.X(1.9), cut.Y(2.6), 14, GOLD);
		});
		return a;
	}

	static Art gradient()
	{
		Axes m = new Axes(-3, 3, -2.2, 2.2, 140, 16, 560, 290);
		Art a = new Art(320);
		a.beat("A hill seen from above: each oval is a contour (constant height). The top is in the middle.");
		a.add((g, p) -> {
			for (int k = 1; k <= 5; k++)
			{
				double r = k * 0.42;
				fade(g, Math.max(0, Math.min(1, p * 5 - (k - 1))));
				g.setColor(alpha(TEAL, 0.8 - k * 0.1));
				stroke(g, 1.8f);
				g.draw(new java.awt.geom.Ellipse2D.Double(m.X(-r * 1.5), m.Y(r), m.X(r * 1.5) - m.X(-r * 1.5), m.Y(-r) - m.Y(r)));
			}
		});
		a.beat("The **gradient** $\\nabla f = (f_x, f_y)$ points straight uphill, at right angles to the contours.");
		a.add((g, p) -> {
			double[][] pts = { { 1.8, 0.7 }, { -1.6, -1 }, { 0.5, -1.6 }, { -2.2, 0.9 } };
			for (double[] q : pts)
			{
				double gx = -q[0] / 2.25 * 0.9;
				double gy = -q[1] * 0.9;
				double len = Math.hypot(gx, gy);
				double sc = 0.7 / len;
				arrowGrow(g, m.X(q[0]), m.Y(q[1]), m.X(q[0] + gx * sc), m.Y(q[1] + gy * sc), p, GOLD, 2.6f);
				dot(g, m.X(q[0]), m.Y(q[1]), 4, INK);
			}
		});
		a.beat("Its length is how steep the climb is. Walking along a contour (perpendicular to it), the height doesn't change at all.");
		return a;
	}

	static Art directional()
	{
		double ox = 330;
		double oy = 190;
		double sc = 110;
		double[] gr = { 1.6, 0.9 };
		double ang = Math.toRadians(-20);
		Art a = new Art(300);
		a.beat("At a point, the gradient $\\nabla f$ (gold) points uphill.");
		a.add((g, p) -> arrowGrow(g, ox, oy, ox + gr[0] * sc, oy - gr[1] * sc, p, GOLD, 3f));
		a.beat("Pick a direction to walk: a **unit** vector $u$ (length 1).");
		a.add((g, p) -> {
			arrowGrow(g, ox, oy, ox + Math.cos(ang) * sc, oy - Math.sin(ang) * sc, p, BLUE, 3f);
			fade(g, p);
			text(g, "$u$", ox + Math.cos(ang) * sc + 18, oy - Math.sin(ang) * sc, 18, BLUE);
			text(g, "$\\nabla f$", ox + gr[0] * sc + 28, oy - gr[1] * sc, 18, GOLD);
		});
		a.beat("The rate of climb in that direction is the shadow of $\\nabla f$ on $u$: $D_u f = \\nabla f \\cdot u$. Largest when $u$ points along $\\nabla f$.");
		a.add((g, p) -> {
			double ux = Math.cos(ang);
			double uy = Math.sin(ang);
			double dot = gr[0] * ux + gr[1] * uy;
			double px = ox + dot * ux * sc;
			double py = oy - dot * uy * sc;
			g.setColor(alpha(DIM, 0.9 * p));
			dashed(g, 1.6f);
			g.draw(new java.awt.geom.Line2D.Double(ox + gr[0] * sc, oy - gr[1] * sc, px, py));
			line(g, ox, oy, ox + (px - ox) * p, oy + (py - oy) * p, ORANGE, 5f);
			fade(g, p);
			text(g, "$\\nabla f \\cdot u$", (ox + px) / 2, (oy + py) / 2 + 34, 17, ORANGE);
		});
		return a;
	}

	static Art critical()
	{
		Axes l = new Axes(-2, 2, -2, 2, 70, 30, 300, 240);
		Axes r = new Axes(-2, 2, -2, 2, 470, 30, 300, 240);
		Art a = new Art(320);
		a.beat("At a critical point both partials are 0: $f_x = f_y = 0$. Contours show what kind it is.");
		a.until(1, (g, p) -> {
			fade(g, p);
			l.draw(g, null, null);
			r.draw(g, null, null);
			dot(g, l.X(0), l.Y(0), 5, GOLD);
			dot(g, r.X(0), r.Y(0), 5, GOLD);
			text(g, "?", l.X(0.5), l.Y(0.5), 22, DIM);
			text(g, "?", r.X(0.5), r.Y(0.5), 22, DIM);
		});
		a.beat("**Minimum** ($x^2 + y^2$): rings around the point; every direction goes up. Here $D = f_{xx} f_{yy} - f_{xy}^2 > 0$ and $f_{xx} > 0$.");
		a.add((g, p) -> {
			l.draw(g, null, null);
			for (int k = 1; k <= 4; k++)
			{
				double rr = Math.sqrt(k) * 0.8;
				fade(g, Math.max(0, Math.min(1, p * 4 - (k - 1))));
				g.setColor(alpha(TEAL, 0.85));
				stroke(g, 1.8f);
				g.draw(new java.awt.geom.Ellipse2D.Double(l.X(-rr), l.Y(rr), l.X(rr) - l.X(-rr), l.Y(-rr) - l.Y(rr)));
			}
			fade(g, p);
			dot(g, l.X(0), l.Y(0), 5, GOLD);
			text(g, "minimum", l.X(0), l.Y(-2) + 18, 15, TEAL);
		});
		a.beat("**Saddle** ($x^2 - y^2$): up one way, down the other. The contours cross in an X. Here $D < 0$.");
		a.add((g, p) -> {
			r.draw(g, null, null);
			for (int k = -3; k <= 3; k++)
			{
				if (k == 0)
				{
					continue;
				}
				double c = k * 0.6;
				java.awt.Color col = k > 0 ? ORANGE : BLUE;
				r.curve(g, x -> x * x - c >= 0 ? Math.sqrt(x * x - c) : Double.NaN, -2, 2, p, alpha(col, 0.85), 1.8f);
				r.curve(g, x -> x * x - c >= 0 ? -Math.sqrt(x * x - c) : Double.NaN, -2, 2, p, alpha(col, 0.85), 1.8f);
			}
			fade(g, p);
			dot(g, r.X(0), r.Y(0), 5, GOLD);
			text(g, "saddle", r.X(0), r.Y(-2) + 18, 15, ORANGE);
		});
		return a;
	}

	static Art lagrange()
	{
		Axes m = new Axes(-0.2, 4.2, -0.2, 4.2, 220, 12, 400, 296);
		Art a = new Art(320);
		a.beat("Maximize $f = xy$ (contours are curves $xy = c$) while staying on the line $x + y = 4$.");
		a.add((g, p) -> {
			m.draw(g, "x", "y");
			for (double c : new double[] { 1, 2, 4, 6 })
			{
				m.curve(g, x -> c / x, 0.05, 4.2, p, alpha(TEAL, c == 4 ? 0 : 0.6), 1.8f);
			}
			m.curve(g, x -> 4 - x, 0, 4, p, BLUE, 3f);
			fade(g, p);
			text(g, "$x + y = 4$", m.X(0.45) + 46, m.Y(3.95), 15, BLUE);
		});
		a.beat("Slide along the line: you cross higher and higher contours, until one just touches the line.");
		a.add((g, p) -> m.curve(g, x -> 4 / x, 0.05, 4.2, p, GOLD, 2.6f));
		a.beat("At that touch point the contour and the line are tangent, so their gradients are parallel: $\\nabla f = \\lambda \\nabla g$. Here at $(2, 2)$.");
		a.add((g, p) -> {
			fade(g, p);
			dot(g, m.X(2), m.Y(2), 6, GOLD);
			arrowGrow(g, m.X(2), m.Y(2), m.X(2.9), m.Y(2.9), p, GOLD, 2.6f);
			arrowGrow(g, m.X(2), m.Y(2), m.X(2.55), m.Y(2.55), p, BLUE, 2.6f);
			text(g, "$\\nabla f$", m.X(3.05), m.Y(3.05), 15, GOLD);
		});
		return a;
	}

	static Art columns()
	{
		double ox = 260;
		double oy = 250;
		double cw = 46;
		double sk = 0.5;
		int nx = 4;
		int ny = 3;
		DoubleUnaryOperator h = v -> v;
		Art a = new Art(300);
		a.beat("A double integral over a rectangle $R$ is the volume under the surface $z = f(x, y)$, standing on $R$.");
		a.add((g, p) -> {
			fade(g, p);
			for (int i = 0; i <= nx; i++)
			{
				line(g, ox + i * cw, oy, ox + i * cw + ny * cw * sk, oy - ny * cw * sk, FAINT, 1.4f);
			}
			for (int j = 0; j <= ny; j++)
			{
				line(g, ox + j * cw * sk, oy - j * cw * sk, ox + nx * cw + j * cw * sk, oy - j * cw * sk, FAINT, 1.4f);
			}
			text(g, "$R$", ox - 20, oy - 10, 16, DIM);
		});
		a.beat("Chop $R$ into small squares of area $\\Delta A$ and stand a column on each, as tall as $f$ there.");
		a.add((g, p) -> {
			int k = 0;
			for (int j = ny - 1; j >= 0; j--)
			{
				for (int i = 0; i < nx; i++)
				{
					double vis = Math.max(0, Math.min(1, p * nx * ny - k++));
					double hh = (40 + 18 * i + 12 * j) * Art.ease(vis);
					double x = ox + i * cw + j * cw * sk;
					double y = oy - j * cw * sk;
					java.awt.geom.Path2D.Double front = new java.awt.geom.Path2D.Double();
					front.moveTo(x, y);
					front.lineTo(x + cw, y);
					front.lineTo(x + cw, y - hh);
					front.lineTo(x, y - hh);
					front.closePath();
					java.awt.geom.Path2D.Double top = new java.awt.geom.Path2D.Double();
					top.moveTo(x, y - hh);
					top.lineTo(x + cw, y - hh);
					top.lineTo(x + cw + cw * sk, y - hh - cw * sk);
					top.lineTo(x + cw * sk, y - hh - cw * sk);
					top.closePath();
					java.awt.geom.Path2D.Double side = new java.awt.geom.Path2D.Double();
					side.moveTo(x + cw, y);
					side.lineTo(x + cw + cw * sk, y - cw * sk);
					side.lineTo(x + cw + cw * sk, y - hh - cw * sk);
					side.lineTo(x + cw, y - hh);
					side.closePath();
					g.setColor(alpha(BLUE, 0.55));
					g.fill(front);
					g.setColor(alpha(BLUE, 0.8));
					g.fill(top);
					g.setColor(alpha(BLUE, 0.4));
					g.fill(side);
					g.setColor(BLUE.darker());
					stroke(g, 1f);
					g.draw(front);
					g.draw(top);
					g.draw(side);
				}
			}
		});
		a.beat("Add up $f \\cdot \\Delta A$ over all columns. As the squares shrink it becomes the integral, done one variable at a time: $\\int \\left( \\int f \\, dy \\right) dx$.");
		return a;
	}
}
