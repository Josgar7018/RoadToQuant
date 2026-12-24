package roadToQuant;

import static roadToQuant.Art.*;

/** Quick maths, brainteaser and markets pictures. */
final class ArtsMisc {

	private ArtsMisc()
	{
	}

	static Art of(String id)
	{
		switch (id)
		{
		case "quick.add.2d":
			return jumpsAdd();
		case "quick.sub.2d":
			return countUp();
		case "quick.tables.sq":
			return squares();
		case "quick.mul2.2d2d":
			return areaModel();
		case "quick.mul2.near":
			return near100();
		case "quick.frac.add":
			return fractionBars();
		case "quick.frac.of":
			return fractionOf();
		case "quick.frac.dec":
			return eighths();
		case "quick.pct.of":
			return hundredGrid();
		case "quick.pct.chg":
			return upDown();
		case "teasers.games.nim":
			return nim();
		case "markets.returns.comp":
			return compounding();
		case "markets.returns.pv":
			return presentValue();
		case "markets.bets.kelly":
			return kelly();
		case "markets.bets.seq":
			return volatilityDrag();
		case "markets.mm.book":
			return orderBook();
		case "markets.mm.quote":
			return quote();
		case "markets.opt.payoff":
			return payoffs();
		case "markets.opt.profit":
			return profit();
		case "markets.opt.value":
			return timeValue();
		case "markets.risk.sharpe":
			return sharpe();
		case "markets.risk.var":
			return valueAtRisk();
		case "markets.risk.dd":
			return drawdown();
		case "markets.parity.solve":
			return parity();
		case "markets.pricing.binom":
			return binomialTree();
		case "markets.pricing.greeks":
			return delta();
		default:
			return null;
		}
	}

	/** A number line from lo to hi across [x0, x1] at height y, with ticks every step. */
	static double nx(double v, double lo, double hi, double x0, double x1)
	{
		return x0 + (v - lo) / (hi - lo) * (x1 - x0);
	}

	static void numberLine(java.awt.Graphics2D g, double lo, double hi, double step, double x0, double x1, double y, double p)
	{
		grow(g, x0, y, x1, y, p, DIM, 2f);
		fade(g, p);
		for (double v = lo; v <= hi + 1e-9; v += step)
		{
			double x = nx(v, lo, hi, x0, x1);
			line(g, x, y - 5, x, y + 5, DIM, 1.4f);
			label(g, Art.fmt(v), x, y + 18, 12, DIM, false, 0);
		}
	}

	/** A hop from a to b on a number line, as an arc with a label. */
	static void hop(java.awt.Graphics2D g, double a, double b, double lo, double hi, double x0, double x1, double y, double p, java.awt.Color c, String lab)
	{
		double xa = nx(a, lo, hi, x0, x1);
		double xb = nx(b, lo, hi, x0, x1);
		double h = Math.min(90, Math.abs(xb - xa) * 0.5 + 20);
		java.awt.geom.Path2D.Double path = new java.awt.geom.Path2D.Double();
		int n = 40;
		for (int k = 0; k <= n * p; k++)
		{
			double t = k / (double) n;
			double x = xa + (xb - xa) * t;
			double yy = y - h * 4 * t * (1 - t);
			if (k == 0)
			{
				path.moveTo(x, yy);
			}
			else
			{
				path.lineTo(x, yy);
			}
		}
		g.setColor(c);
		stroke(g, 2.6f);
		g.draw(path);
		if (p >= 1)
		{
			dot(g, xb, y, 5, c);
		}
		fade(g, p);
		text(g, lab, (xa + xb) / 2, y - h - 14, 17, c);
	}

	static Art jumpsAdd()
	{
		double lo = 40;
		double hi = 90;
		double x0 = 100;
		double x1 = 740;
		double y = 200;
		Art a = new Art(260);
		a.beat("$47 + 38$, left to right. Start at 47.");
		a.add((g, p) -> {
			numberLine(g, lo, hi, 10, x0, x1, y, p);
			fade(g, p);
			dot(g, nx(47, lo, hi, x0, x1), y, 6, INK);
			text(g, "47", nx(47, lo, hi, x0, x1), y + 40, 16, INK);
		});
		a.beat("Add the tens first: $+30$ lands on 77.");
		a.add((g, p) -> hop(g, 47, 77, lo, hi, x0, x1, y, p, BLUE, "$+30$"));
		a.beat("Then the ones: $+8$ lands on 85. Keep a running total in your head: 47, 77, 85.");
		a.add((g, p) -> {
			hop(g, 77, 85, lo, hi, x0, x1, y, p, ORANGE, "$+8$");
			fade(g, p);
			text(g, "85", nx(85, lo, hi, x0, x1), y + 40, 16, GOLD);
		});
		return a;
	}

	static Art countUp()
	{
		double lo = 40;
		double hi = 90;
		double x0 = 100;
		double x1 = 740;
		double y = 200;
		Art a = new Art(260);
		a.beat("$83 - 47$: instead of borrowing, count up from the smaller number.");
		a.add((g, p) -> {
			numberLine(g, lo, hi, 10, x0, x1, y, p);
			fade(g, p);
			dot(g, nx(47, lo, hi, x0, x1), y, 6, INK);
			text(g, "47", nx(47, lo, hi, x0, x1), y + 40, 15, INK);
		});
		a.beat("Hop to the next round number: $+3$ gets to 50. Then $+33$ gets to 83.");
		a.add((g, p) -> {
			hop(g, 47, 50, lo, hi, x0, x1, y, Math.min(1, p * 2), BLUE, "$+3$");
			hop(g, 50, 83, lo, hi, x0, x1, y, Math.max(0, p * 2 - 1), ORANGE, "$+33$");
		});
		a.beat("Add the hops: $3 + 33 = 36$. That's the difference.");
		a.add((g, p) -> {
			fade(g, p);
			text(g, "$3 + 33 = 36$", 420, 40, 22, GOLD);
		});
		return a;
	}

	static Art squares()
	{
		double c = 26;
		double x0 = 250;
		double y0 = 40;
		Art a = new Art(290);
		a.beat("$7^2 = 49$: a 7 by 7 square of dots.");
		a.add((g, p) -> {
			for (int i = 0; i < 49; i++)
			{
				fade(g, Math.max(0, Math.min(1, p * 49 / 7 - i / 7)));
				box(g, x0 + (i % 7) * c, y0 + (i / 7) * c, c - 3, c - 3, alpha(BLUE, 0.6), null);
			}
		});
		a.beat("To get $8^2$, add a row and a column of 7 and one corner: $49 + 7 + 7 + 1 = 64$.");
		a.add((g, p) -> {
			fade(g, p);
			for (int i = 0; i < 7; i++)
			{
				box(g, x0 + 7 * c, y0 + i * c, c - 3, c - 3, alpha(ORANGE, 0.6), null);
				box(g, x0 + i * c, y0 + 7 * c, c - 3, c - 3, alpha(ORANGE, 0.6), null);
			}
			box(g, x0 + 7 * c, y0 + 7 * c, c - 3, c - 3, alpha(GOLD, 0.8), null);
			text(g, "$(n + 1)^2 = n^2 + 2n + 1$", 680, 140, 20, GOLD);
		});
		return a;
	}

	static Art areaModel()
	{
		double x0 = 220;
		double y0 = 40;
		double sx = 9;
		double sy = 7;
		Art a = new Art(290);
		a.beat("$47 \\times 23$ as the area of a 47 by 23 rectangle.");
		a.add((g, p) -> {
			fade(g, p);
			box(g, x0, y0, 47 * sx, 23 * sy, null, DIM);
			text(g, "47", x0 + 47 * sx / 2, y0 - 14, 16, DIM);
			text(g, "23", x0 - 20, y0 + 23 * sy / 2, 16, DIM);
		});
		a.beat("Split each side into tens and ones: $40 + 7$ and $20 + 3$. That makes 4 easy pieces.");
		a.add((g, p) -> {
			fade(g, p);
			box(g, x0, y0, 40 * sx, 20 * sy, alpha(BLUE, 0.35), BLUE);
			box(g, x0 + 40 * sx, y0, 7 * sx, 20 * sy, alpha(ORANGE, 0.35), ORANGE);
			box(g, x0, y0 + 20 * sy, 40 * sx, 3 * sy, alpha(GREEN, 0.35), GREEN);
			box(g, x0 + 40 * sx, y0 + 20 * sy, 7 * sx, 3 * sy, alpha(PINK, 0.35), PINK);
		});
		a.beat("$800 + 140 + 120 + 21 = 1081$.");
		a.add((g, p) -> {
			fade(g, p);
			text(g, "800", x0 + 20 * sx, y0 + 10 * sy, 20, INK);
			text(g, "140", x0 + 43.5 * sx, y0 + 10 * sy, 16, INK);
			text(g, "120", x0 + 20 * sx, y0 + 21.5 * sy + 18, 15, GREEN);
			text(g, "21", x0 + 43.5 * sx + 22, y0 + 21.5 * sy + 18, 15, PINK);
			text(g, "$= 1081$", 760, 120, 22, GOLD);
		});
		return a;
	}

	static Art near100()
	{
		double x0 = 240;
		double y0 = 30;
		double S = 230;
		double da = 40;
		double db = 52;
		Art a = new Art(290);
		a.beat("$97 \\times 96$: both are just under 100. Start from a 100 by 100 square (shortfalls drawn bigger than they are).");
		a.add((g, p) -> {
			fade(g, p);
			box(g, x0, y0, S, S, null, DIM);
			text(g, "100", x0 + S / 2, y0 + S + 14, 14, DIM);
			text(g, "100", x0 - 22, y0 + S / 2, 14, DIM);
		});
		a.beat("$97 \\times 96$ is the square minus a strip 3 wide and a strip 4 tall.");
		a.add((g, p) -> {
			fade(g, p);
			box(g, x0, y0, S - da, S - db, alpha(BLUE, 0.35), BLUE);
			box(g, x0 + S - da, y0, da, S - db, alpha(ORANGE, 0.35), ORANGE);
			box(g, x0, y0 + S - db, S - da, db, alpha(GREEN, 0.35), GREEN);
			box(g, x0 + S - da, y0 + S - db, da, db, alpha(GOLD, 0.6), GOLD);
			text(g, "$97 \\times 96$", x0 + (S - da) / 2, y0 + (S - db) / 2, 18, INK);
			text(g, "3", x0 + S - da / 2, y0 - 12, 14, ORANGE);
			text(g, "4", x0 + S + 14, y0 + S - db / 2, 14, GREEN);
		});
		a.beat("Taking both strips (100 by 3 and 100 by 4) off 10000 leaves 9300, but the 3 by 4 corner got removed twice, so add it back: $9300 + 12 = 9312$.");
		a.add((g, p) -> {
			fade(g, p);
			text(g, "$10000 - 300 - 400 = 9300$", 670, 90, 17, INK);
			text(g, "$+ 3 \\times 4 = 12$", 670, 130, 17, GOLD);
			text(g, "$9312$", 670, 180, 26, INK);
		});
		a.beat("Shortcut: $97 - 4 = 93$ gives the first two digits, $3 \\times 4 = 12$ the last two.");
		return a;
	}

	static void bar(java.awt.Graphics2D g, double x, double y, double w, double h, int parts, int filled, java.awt.Color c, double p)
	{
		for (int k = 0; k < parts; k++)
		{
			boolean on = k < filled;
			box(g, x + k * w / parts, y, w / parts - 3, h, on ? alpha(c, 0.25 + 0.45 * p) : PANEL, on ? c : FAINT);
		}
	}

	static Art fractionBars()
	{
		double x0 = 200;
		double w = 440;
		Art a = new Art(290);
		a.beat("$\\frac{1}{3} + \\frac{1}{4}$: the pieces are different sizes, so you can't just add the tops.");
		a.add((g, p) -> {
			fade(g, p);
			bar(g, x0, 40, w, 44, 3, 1, BLUE, 1);
			bar(g, x0, 110, w, 44, 4, 1, ORANGE, 1);
			text(g, "$\\frac{1}{3}$", x0 - 34, 62, 18, BLUE);
			text(g, "$\\frac{1}{4}$", x0 - 34, 132, 18, ORANGE);
		});
		a.beat("Cut both into twelfths: $\\frac{1}{3} = \\frac{4}{12}$ and $\\frac{1}{4} = \\frac{3}{12}$.");
		a.add((g, p) -> {
			g.setColor(alpha(INK, 0.5 * p));
			stroke(g, 1f);
			for (int k = 1; k < 12; k++)
			{
				double x = x0 + k * w / 12;
				g.draw(new java.awt.geom.Line2D.Double(x, 40, x, 84));
				g.draw(new java.awt.geom.Line2D.Double(x, 110, x, 154));
			}
		});
		a.beat("Now they add: $\\frac{4}{12} + \\frac{3}{12} = \\frac{7}{12}$.");
		a.add((g, p) -> {
			for (int k = 0; k < 12; k++)
			{
				java.awt.Color c = k < 4 ? BLUE : k < 7 ? ORANGE : null;
				box(g, x0 + k * w / 12, 190, w / 12 - 3, 44, c == null ? PANEL : alpha(c, 0.3 + 0.4 * p), c == null ? FAINT : c);
			}
			fade(g, p);
			text(g, "$\\frac{7}{12}$", x0 + w + 40, 212, 20, GOLD);
		});
		return a;
	}

	static Art fractionOf()
	{
		double x0 = 160;
		double w = 520;
		Art a = new Art(240);
		a.beat("$\\frac{3}{8}$ of 96: cut 96 into 8 equal pieces.");
		a.add((g, p) -> {
			fade(g, p);
			bar(g, x0, 80, w, 56, 8, 0, TEAL, 1);
			for (int k = 0; k < 8; k++)
			{
				label(g, "12", x0 + (k + 0.5) * w / 8, 108, 15, DIM, false, 0);
			}
			text(g, "96", x0 + w / 2, 50, 18, DIM);
		});
		a.beat("Each piece is $96 \\div 8 = 12$. Take 3 of them: $3 \\times 12 = 36$.");
		a.add((g, p) -> {
			bar(g, x0, 80, w, 56, 8, 3, TEAL, p);
			for (int k = 0; k < 8; k++)
			{
				label(g, "12", x0 + (k + 0.5) * w / 8, 108, 15, k < 3 ? INK : DIM, k < 3, 0);
			}
			fade(g, p);
			text(g, "$= 36$", x0 + 1.5 * w / 8, 170, 20, GOLD);
		});
		return a;
	}

	static Art eighths()
	{
		double x0 = 120;
		double x1 = 720;
		double y = 140;
		Art a = new Art(250);
		a.beat("Eighths between 0 and 1. Each eighth is $0.125$.");
		a.add((g, p) -> {
			grow(g, x0, y, x1, y, p, DIM, 2f);
			fade(g, p);
			for (int k = 0; k <= 8; k++)
			{
				double x = x0 + k * (x1 - x0) / 8;
				line(g, x, y - 6, x, y + 6, DIM, 1.4f);
				text(g, k == 0 ? "$0$" : k == 8 ? "$1$" : "$\\frac{" + k + "}{8}$", x, y - 30, 14, DIM);
				label(g, k == 0 || k == 8 ? Art.fmt(k / 8.0) : String.valueOf(k * 125 / 1000.0).replaceAll("0+$", ""), x, y + 22, 12, DIM, false, 0);
			}
		});
		a.beat("$\\frac{3}{8} = 3 \\times 0.125 = 0.375$. Learn $\\frac{1}{8} = 0.125$ and the rest are multiples.");
		a.add((g, p) -> {
			double x = x0 + 3 * (x1 - x0) / 8;
			line(g, x0, y, x0 + (x - x0) * Art.ease(p), y, GOLD, 5f);
			fade(g, p);
			dot(g, x, y, 7, GOLD);
			text(g, "$0.375$", x, y + 50, 18, GOLD);
		});
		return a;
	}

	static Art hundredGrid()
	{
		double c = 22;
		double x0 = 300;
		double y0 = 30;
		Art a = new Art(260);
		a.beat("Percent means \"per hundred\". 35% is 35 squares out of 100.");
		a.add((g, p) -> {
			int show = (int) Math.round(35 * p);
			for (int i = 0; i < 100; i++)
			{
				int col = i / 10;
				int row = i % 10;
				box(g, x0 + col * c, y0 + row * c, c - 3, c - 3, i < show ? alpha(TEAL, 0.7) : PANEL, null);
			}
		});
		a.beat("35% of 80: 10% is 8, so 30% is 24, and 5% is half of 10%, which is 4. $24 + 4 = 28$.");
		a.add((g, p) -> {
			fade(g, p);
			text(g, "$10\\% = 8$", 690, 80, 18, INK);
			text(g, "$30\\% = 24$", 690, 120, 18, INK);
			text(g, "$5\\% = 4$", 690, 160, 18, INK);
			text(g, "$35\\% = 28$", 690, 210, 20, GOLD);
		});
		return a;
	}

	static Art upDown()
	{
		Axes ax = new Axes(0, 4, 0, 140, 220, 20, 400, 220);
		Art a = new Art(280);
		a.beat("A \\$100 stock rises 20%: it's now \\$120.");
		a.add((g, p) -> {
			line(g, ax.px, ax.Y(0), ax.px + ax.pw, ax.Y(0), FAINT, 1.6f);
			ax.bars(g, new double[] { 100, 120 }, 1, 0.6, p, alpha(BLUE, 0.7));
			fade(g, p);
			label(g, "$100", ax.X(1), ax.Y(100) - 12, 14, INK, true, 0);
			label(g, "$120", ax.X(2), ax.Y(120) - 12, 14, INK, true, 0);
		});
		a.beat("Then it falls 20%. But 20% of \\$120 is \\$24, so it ends at \\$96, not \\$100.");
		a.add((g, p) -> {
			double h = 96 * Art.ease(p);
			box(g, ax.X(3) - ax.pw * 0.6 / 8, ax.Y(h), ax.pw * 0.6 / 4, ax.Y(0) - ax.Y(h), alpha(ORANGE, 0.7), null);
			fade(g, p);
			label(g, "$96", ax.X(3), ax.Y(96) - 12, 14, INK, true, 0);
		});
		a.beat("A percent change is always of the starting value: $1.2 \\times 0.8 = 0.96$, a 4% loss overall.");
		return a;
	}

	static Art nim()
	{
		Art a = new Art(250);
		double x0 = 110;
		double x1 = 730;
		double y = 140;
		a.beat("A pile of counters; you may take 1, 2 or 3; whoever takes the last one wins. Which pile sizes lose for the player to move?");
		a.add((g, p) -> {
			fade(g, p);
			for (int k = 0; k <= 12; k++)
			{
				double x = x0 + k * (x1 - x0) / 12;
				node(g, x, y, 20, String.valueOf(k), PANEL, FAINT, INK);
			}
		});
		a.beat("0 loses (nothing to take). 1, 2 and 3 win: take them all. 4 loses: whatever you take, the other player can finish.");
		a.add((g, p) -> {
			for (int k = 0; k <= 4; k++)
			{
				double x = x0 + k * (x1 - x0) / 12;
				boolean lose = k % 4 == 0;
				fade(g, Math.max(0, Math.min(1, p * 5 - k)));
				node(g, x, y, 20, String.valueOf(k), alpha(lose ? RED : GREEN, 0.45), lose ? RED : GREEN, INK);
			}
		});
		a.beat("The pattern repeats: multiples of 4 lose. From any other pile, take enough to leave a multiple of 4, and keep doing it.");
		a.add((g, p) -> {
			for (int k = 5; k <= 12; k++)
			{
				double x = x0 + k * (x1 - x0) / 12;
				boolean lose = k % 4 == 0;
				fade(g, Math.max(0, Math.min(1, p * 8 - (k - 5))));
				node(g, x, y, 20, String.valueOf(k), alpha(lose ? RED : GREEN, 0.45), lose ? RED : GREEN, INK);
			}
			fade(g, p);
			label(g, "red = lose for the player to move", 420, 200, 14, DIM, false, 0);
		});
		return a;
	}

	static Art compounding()
	{
		Axes ax = new Axes(0, 30, 0, 18, 150, 20, 560, 250);
		Art a = new Art(300);
		a.beat("\\$1 at 10% a year. **Simple** interest adds the same 10 cents every year: a straight line.");
		a.add((g, p) -> {
			ax.draw(g, "years", "\\$");
			ax.xTicks(g, 10, 20, 30);
			ax.yTicks(g, 5, 10, 15);
			ax.curve(g, t -> 1 + 0.1 * t, 0, 30, p, BLUE, 3f);
			fade(g, p);
			text(g, "simple: \\$4", ax.X(30), ax.Y(4) - 16, 14, BLUE, 1);
		});
		a.beat("**Compound** interest earns interest on the interest: $(1.1)^t$ curves upward and pulls away.");
		a.add((g, p) -> {
			ax.curve(g, t -> Math.pow(1.1, t), 0, 30, p, GOLD, 3f);
			fade(g, p);
			text(g, "compound: \\$17.45", ax.X(26), ax.Y(17.45) - 4, 14, GOLD, 1);
		});
		a.beat("Rule of 72: money doubles in about $\\frac{72}{\\text{rate}}$ years: $\\frac{72}{10} \\approx 7$. Continuous compounding is $e^{rt}$.");
		a.add((g, p) -> {
			fade(g, p);
			ax.guide(g, 7.27, 2, GOLD);
			ax.point(g, 7.27, 2, GOLD, 5);
		});
		return a;
	}

	static Art presentValue()
	{
		double x0 = 140;
		double w = 600;
		double y = 190;
		double r = 0.08;
		Art a = new Art(270);
		a.beat("\\$100 paid at the end of each of the next 3 years. What is that worth today, at 8%?");
		a.add((g, p) -> {
			grow(g, x0, y, x0 + w, y, p, DIM, 2f);
			fade(g, p);
			for (int k = 0; k <= 3; k++)
			{
				double x = x0 + k * w / 3;
				line(g, x, y - 6, x, y + 6, DIM, 1.6f);
				label(g, k == 0 ? "today" : "year " + k, x, y + 20, 13, DIM, false, 0);
				if (k > 0)
				{
					box(g, x - 34, y - 60, 68, 32, alpha(GREEN, 0.3), GREEN);
					label(g, "$100", x, y - 44, 14, INK, true, 0);
				}
			}
		});
		a.beat("Each payment is shrunk by $1.08$ for every year you wait: $\\frac{100}{1.08^k}$.");
		a.add((g, p) -> {
			for (int k = 1; k <= 3; k++)
			{
				double x = x0 + k * w / 3;
				double v = 100 / Math.pow(1 + r, k);
				double vis = Math.max(0, Math.min(1, p * 3 - (k - 1)));
				g.setColor(alpha(GOLD, 0.8 * vis));
				stroke(g, 2f);
				java.awt.geom.QuadCurve2D.Double c = new java.awt.geom.QuadCurve2D.Double(x, y - 64, (x + x0) / 2, y - 120 - k * 12, x0 + 8, y - 70 - k * 22);
				g.draw(c);
				fade(g, vis);
				label(g, String.format("$%.2f", v), x0 - 60, y - 70 - k * 22, 13, GOLD, true, 0);
				fade(g, 1);
			}
		});
		a.beat("Add them up: $92.59 + 85.73 + 79.38 = 257.70$. A dollar later is worth less than a dollar now.");
		a.add((g, p) -> {
			fade(g, p);
			text(g, "$257.70$", 640, 50, 22, GOLD);
		});
		return a;
	}

	static Art kelly()
	{
		double pw = 0.6;
		Axes ax = new Axes(0, 0.8, -0.12, 0.05, 160, 20, 540, 250);
		java.util.function.DoubleUnaryOperator gr = f -> pw * Math.log(1 + f) + (1 - pw) * Math.log(1 - f);
		Art a = new Art(300);
		a.beat("An even-money bet you win 60% of the time. What fraction $f$ of your money should you bet each time?");
		a.add((g, p) -> {
			ax.draw(g, "fraction bet $f$", "growth");
			ax.xTicks(g, 0.2, 0.4, 0.6);
		});
		a.beat("Long-run growth per bet is $0.6 \\ln(1 + f) + 0.4 \\ln(1 - f)$. It rises, peaks, then falls below zero.");
		a.add((g, p) -> ax.curve(g, gr, 0, 0.78, p, TEAL, 3f));
		a.beat("The peak is the Kelly fraction: $f = p - q = 0.6 - 0.4 = 0.2$. Betting much more than that shrinks your money in the long run, even with an edge.");
		a.add((g, p) -> {
			fade(g, p);
			ax.guide(g, 0.2, gr.applyAsDouble(0.2), GOLD);
			ax.point(g, 0.2, gr.applyAsDouble(0.2), GOLD, 6);
			text(g, "Kelly", ax.X(0.2), ax.Y(gr.applyAsDouble(0.2)) - 18, 15, GOLD);
			text(g, "losing ground", ax.X(0.3), ax.Y(-0.085), 14, RED);
		});
		return a;
	}

	static Art volatilityDrag()
	{
		double[] v = { 100, 150, 75, 112.5, 56.25 };
		Axes ax = new Axes(-0.5, 4.5, 0, 170, 200, 20, 460, 230);
		Art a = new Art(290);
		a.beat("Win 50%, then lose 50%. Back to even? Start at \\$100.");
		a.add((g, p) -> {
			line(g, ax.px, ax.Y(0), ax.px + ax.pw, ax.Y(0), FAINT, 1.6f);
			fade(g, p);
			ax.point(g, 0, 100, INK, 6);
			label(g, "$100", ax.X(0), ax.Y(100) - 16, 14, INK, true, 0);
		});
		a.beat("Up 50% makes \\$150. Down 50% of \\$150 makes \\$75. Again: \\$112.50, then \\$56.25.");
		a.add((g, p) -> {
			for (int k = 1; k < v.length; k++)
			{
				double vis = Math.max(0, Math.min(1, p * 4 - (k - 1)));
				grow(g, ax.X(k - 1), ax.Y(v[k - 1]), ax.X(k), ax.Y(v[k]), vis, k % 2 == 1 ? GREEN : RED, 3f);
				fade(g, vis);
				ax.point(g, k, v[k], INK, 5);
				label(g, "$" + Art.fmt(v[k]), ax.X(k), ax.Y(v[k]) - 16, 13, INK, true, 0);
				fade(g, 1);
			}
		});
		a.beat("Returns multiply: $1.5 \\times 0.5 = 0.75$ per round. The order doesn't matter, and the average (0%) is misleading.");
		return a;
	}

	static Art orderBook()
	{
		double[][] asks = { { 100.30, 300 }, { 100.20, 500 }, { 100.10, 200 } };
		double[][] bids = { { 100.00, 400 }, { 99.90, 600 }, { 99.80, 250 } };
		double cx = 420;
		double row = 34;
		Art a = new Art(300);
		a.beat("An order book: sellers' asking prices above, buyers' bids below, with sizes.");
		a.add((g, p) -> {
			for (int i = 0; i < 3; i++)
			{
				double vis = Math.max(0, Math.min(1, p * 3 - i));
				fade(g, vis);
				double ya = 24 + i * row;
				box(g, cx - 4 - asks[i][1] / 3, ya, asks[i][1] / 3, row - 6, alpha(RED, 0.45), null);
				label(g, String.format("%.2f", asks[i][0]), cx + 40, ya + row / 2 - 3, 15, RED, true, 0);
				label(g, String.valueOf((int) asks[i][1]), cx - 20 - asks[i][1] / 3, ya + row / 2 - 3, 12, DIM, false, 1);
				double yb = 24 + (i + 3) * row + 20;
				box(g, cx - 4 - bids[i][1] / 3, yb, bids[i][1] / 3, row - 6, alpha(GREEN, 0.45), null);
				label(g, String.format("%.2f", bids[i][0]), cx + 40, yb + row / 2 - 3, 15, GREEN, true, 0);
				label(g, String.valueOf((int) bids[i][1]), cx - 20 - bids[i][1] / 3, yb + row / 2 - 3, 12, DIM, false, 1);
				fade(g, 1);
			}
		});
		a.beat("Best ask 100.10, best bid 100.00. The gap is the **spread** (0.10); halfway is the **mid** (100.05).");
		a.add((g, p) -> {
			fade(g, p);
			double y = 24 + 3 * row + 7;
			line(g, cx - 220, y, cx + 160, y, GOLD, 1.6f);
			text(g, "spread 0.10", cx + 200, y - 12, 15, GOLD, -1);
			text(g, "mid 100.05", cx + 200, y + 12, 15, GOLD, -1);
		});
		a.beat("Buy now and you pay the ask; sell now and you get the bid. A market maker earns the spread by quoting both sides.");
		return a;
	}

	static Art quote()
	{
		double lo = 95;
		double hi = 105;
		double x0 = 120;
		double x1 = 720;
		double y = 150;
		Art a = new Art(260);
		a.beat("You think a stock is worth 100. A market maker quotes two prices around that fair value.");
		a.add((g, p) -> {
			grow(g, x0, y, x1, y, p, DIM, 2f);
			fade(g, p);
			for (int v = 95; v <= 105; v++)
			{
				double x = nx(v, lo, hi, x0, x1);
				line(g, x, y - 5, x, y + 5, DIM, 1.2f);
				if (v % 5 == 0)
				{
					label(g, String.valueOf(v), x, y + 20, 13, DIM, false, 0);
				}
			}
			dot(g, nx(100, lo, hi, x0, x1), y, 7, GOLD);
			text(g, "fair 100", nx(100, lo, hi, x0, x1), y - 30, 15, GOLD);
		});
		a.beat("Bid 98 (you'd buy there), ask 102 (you'd sell there): \"98 at 102\".");
		a.add((g, p) -> {
			fade(g, p);
			dot(g, nx(98, lo, hi, x0, x1), y, 7, GREEN);
			dot(g, nx(102, lo, hi, x0, x1), y, 7, RED);
			text(g, "bid 98", nx(98, lo, hi, x0, x1), y + 46, 15, GREEN);
			text(g, "ask 102", nx(102, lo, hi, x0, x1), y + 46, 15, RED);
		});
		a.beat("Wider means safer but fewer trades. Unsure about the value? Widen. Holding too much stock? Shift both prices down to sell more.");
		a.add((g, p) -> {
			double sh = -1 * Art.ease(p);
			g.setColor(alpha(PURPLE, 0.9 * p));
			stroke(g, 2.4f);
			g.draw(new java.awt.geom.Line2D.Double(nx(98 + sh, lo, hi, x0, x1), y - 50, nx(102 + sh, lo, hi, x0, x1), y - 50));
			fade(g, p);
			text(g, "skewed: 97 at 101", nx(100 + sh, lo, hi, x0, x1), y - 70, 14, PURPLE);
		});
		return a;
	}

	static Art payoffs()
	{
		Axes l = new Axes(60, 140, -10, 40, 60, 30, 320, 210);
		Axes r = new Axes(60, 140, -10, 40, 460, 30, 320, 210);
		Art a = new Art(290);
		a.beat("A **call** with strike 100 pays $\\max(S - 100, 0)$ at expiry: nothing below 100, then a dollar for every dollar above.");
		a.add((g, p) -> {
			l.draw(g, "S", "payoff");
			l.curve(g, s0 -> Math.max(s0 - 100, 0), 60, 140, p, GREEN, 3.4f);
			fade(g, p);
			label(g, "100", l.X(100), l.Y(0) + 14, 12, DIM, false, 0);
			text(g, "call", l.X(70), l.Y(32), 17, GREEN);
		});
		a.beat("A **put** pays $\\max(100 - S, 0)$: it pays when the price falls. Both are hockey sticks bending at the strike.");
		a.add((g, p) -> {
			r.draw(g, "S", "payoff");
			r.curve(g, s0 -> Math.max(100 - s0, 0), 60, 140, p, RED, 3.4f);
			fade(g, p);
			label(g, "100", r.X(100), r.Y(0) + 14, 12, DIM, false, 0);
			text(g, "put", r.X(130), r.Y(32), 17, RED);
		});
		return a;
	}

	static Art profit()
	{
		Axes ax = new Axes(70, 140, -12, 30, 150, 20, 560, 250);
		Art a = new Art(300);
		a.beat("A call with strike 100 that cost \\$5. Its payoff is the hockey stick.");
		a.add((g, p) -> {
			ax.draw(g, "S", null);
			ax.curve(g, s0 -> Math.max(s0 - 100, 0), 70, 140, p, alpha(GREEN, 0.6), 2.4f);
			fade(g, p);
			label(g, "100", ax.X(100), ax.Y(0) + 14, 12, DIM, false, 0);
		});
		a.beat("Profit is payoff minus the \\$5 you paid: the whole stick slides down by 5. The most you can lose is the premium.");
		a.add((g, p) -> {
			double d = 5 * Art.ease(p);
			ax.curve(g, s0 -> Math.max(s0 - 100, 0) - d, 70, 140, 1, GOLD, 3.4f);
			fade(g, p);
			text(g, "$-5$", ax.X(78), ax.Y(-5) + 16, 15, GOLD);
		});
		a.beat("Breakeven is where profit crosses zero: strike + premium $= 105$.");
		a.add((g, p) -> {
			fade(g, p);
			ax.point(g, 105, 0, GOLD, 7);
			text(g, "breakeven 105", ax.X(105) + 70, ax.Y(0) + 18, 15, GOLD);
		});
		return a;
	}

	/** A call's value with this much spread left (a stand-in for time to expiry), strike 100. */
	static double callValue(double s0, double sig)
	{
		double d = (s0 - 100) / sig;
		return (s0 - 100) * cdf(d) + sig * Math.exp(-d * d / 2) / Math.sqrt(2 * Math.PI);
	}

	static Art timeValue()
	{
		Axes ax = new Axes(70, 130, -2, 34, 150, 20, 560, 250);
		java.util.function.DoubleUnaryOperator val = s0 -> callValue(s0, 12);
		Art a = new Art(300);
		a.beat("Before expiry a call is worth more than its payoff: the stock still has time to move.");
		a.add((g, p, b, t) -> {
			ax.draw(g, "S", "value");
			ax.curve(g, s0 -> Math.max(s0 - 100, 0), 70, 130, p, alpha(GREEN, 0.8), 2.4f);
			if (b < 2)
			{
				ax.curve(g, val, 70, 130, p, GOLD, 3.4f);
			}
			fade(g, p);
			text(g, "intrinsic", ax.X(121) + 34, ax.Y(15), 14, GREEN);
			text(g, "option value", ax.X(88), ax.Y(val.applyAsDouble(88)) - 22, 14, GOLD);
		});
		a.beat("**Intrinsic value** is what you'd get exercising now. The gap above it is **time value**, largest at the strike.");
		a.until(2, (g, p) -> {
			ax.area(g, val, s0 -> Math.max(s0 - 100, 0), 70, 130, p, alpha(GOLD, 0.25));
			fade(g, p);
			line(g, ax.X(100), ax.Y(0), ax.X(100), ax.Y(val.applyAsDouble(100)), PURPLE, 2.4f);
			text(g, "time value", ax.X(100) + 52, ax.Y(val.applyAsDouble(100) / 2) - 6, 14, PURPLE);
		});
		a.beat("As expiry nears the time value melts away and the curve sinks onto the hockey stick.");
		a.add((g, p) -> {
			double sig = 12 - 10.5 * Art.ease(p);
			ax.area(g, s0 -> callValue(s0, sig), s0 -> Math.max(s0 - 100, 0), 70, 130, 1, alpha(GOLD, 0.25));
			ax.curve(g, s0 -> callValue(s0, sig), 70, 130, 1, GOLD, 3.4f);
		});
		return a;
	}

	static double cdf(double x)
	{
		double t = 1 / (1 + 0.2316419 * Math.abs(x));
		double d = 0.3989423 * Math.exp(-x * x / 2);
		double q = d * t * (0.3193815 + t * (-0.3565638 + t * (1.781478 + t * (-1.821256 + t * 1.330274))));
		return x > 0 ? 1 - q : q;
	}

	static Art sharpe()
	{
		Axes ax = new Axes(0, 30, 0, 16, 170, 20, 500, 250);
		double[][] s = { { 10, 8 }, { 20, 11 }, { 25, 10 } };
		String[] n = { "A", "B", "C" };
		Art a = new Art(300);
		a.beat("Three strategies: yearly volatility across, return up. B returns the most, but it's also wilder.");
		a.add((g, p) -> {
			ax.draw(g, "volatility %", "return %");
			fade(g, p);
			for (int i = 0; i < 3; i++)
			{
				ax.point(g, s[i][0], s[i][1], BLUE, 7);
				text(g, n[i], ax.X(s[i][0]) + 14, ax.Y(s[i][1]) - 10, 16, BLUE);
			}
		});
		a.beat("Sharpe ratio = (return $-$ risk-free) / volatility: the slope of a line from the risk-free rate (2%) to each point.");
		a.add((g, p) -> {
			for (int i = 0; i < 3; i++)
			{
				double slope = (s[i][1] - 2) / s[i][0];
				ax.slopeLine(g, 0, 2, slope, 0, s[i][0] + 4, p, i == 0 ? GOLD : alpha(DIM, 0.8), i == 0 ? 2.6f : 1.6f);
			}
			fade(g, p);
			ax.point(g, 0, 2, INK, 5);
		});
		a.beat("A has the steepest line: $\\frac{8 - 2}{10} = 0.6$ versus B's $0.45$. Per unit of risk, A is better, and you could lever it up.");
		return a;
	}

	static Art valueAtRisk()
	{
		Axes ax = new Axes(-4, 4, 0, 0.45, 120, 30, 620, 220);
		Art a = new Art(300);
		a.beat("Tomorrow's profit and loss, as a distribution: mean 0, SD \\$1 million.");
		a.add((g, p) -> {
			ax.draw(g, "P&L", null);
			ax.curve(g, ArtsProb::normal, -4, 4, p, TEAL, 3f);
		});
		a.beat("95% one-day VaR: the loss that's only exceeded on the worst 5% of days. Cut off the left 5% tail.");
		a.add((g, p) -> {
			ax.area(g, ArtsProb::normal, null, -4, -1.645, p, alpha(RED, 0.55));
			fade(g, p);
			line(g, ax.X(-1.645), ax.Y(0), ax.X(-1.645), ax.Y(0.3), RED, 2.2f);
			text(g, "5%", ax.X(-2.6), ax.Y(0.05) - 10, 14, RED);
		});
		a.beat("That's $1.645 \\sigma \\approx$ \\$1.6 million. It says how bad a normal bad day is, not how bad the worst day can be.");
		a.add((g, p) -> {
			fade(g, p);
			text(g, "VaR $\\approx 1.6$M", ax.X(-1.645), ax.Y(0.34), 16, RED);
		});
		return a;
	}

	static Art drawdown()
	{
		double[] eq = { 100, 108, 115, 112, 125, 118, 105, 98, 104, 112, 121, 130, 127 };
		Axes ax = new Axes(-0.5, 12.5, 80, 140, 140, 20, 580, 250);
		Art a = new Art(300);
		a.beat("An account's value over time.");
		a.add((g, p) -> {
			ax.draw(g, "time", null);
			java.awt.geom.Path2D.Double path = new java.awt.geom.Path2D.Double();
			int show = (int) Math.round(p * (eq.length - 1));
			for (int k = 0; k <= show; k++)
			{
				if (k == 0)
				{
					path.moveTo(ax.X(k), ax.Y(eq[k]));
				}
				else
				{
					path.lineTo(ax.X(k), ax.Y(eq[k]));
				}
			}
			g.setColor(TEAL);
			stroke(g, 3f);
			g.draw(path);
		});
		a.beat("A **drawdown** is a fall from the highest point so far. The worst: from the peak of 125 down to 98.");
		a.add((g, p) -> {
			fade(g, p);
			ax.point(g, 4, 125, GOLD, 6);
			ax.point(g, 7, 98, RED, 6);
			g.setColor(alpha(RED, 0.8));
			dashed(g, 1.6f);
			g.draw(new java.awt.geom.Line2D.Double(ax.X(4), ax.Y(125), ax.X(7), ax.Y(125)));
			line(g, ax.X(7), ax.Y(125), ax.X(7), ax.Y(98), RED, 2.6f);
		});
		a.beat("Maximum drawdown $= \\frac{125 - 98}{125} = 21.6\\%$. It's the pain an investor actually lives through.");
		a.add((g, p) -> {
			fade(g, p);
			text(g, "$-21.6\\%$", ax.X(7) + 46, ax.Y(111), 18, RED);
		});
		return a;
	}

	static Art parity()
	{
		Axes ax = new Axes(60, 140, -45, 45, 150, 20, 560, 250);
		Art a = new Art(300);
		a.beat("Buy a call and sell a put, both with strike 100.");
		a.add((g, p) -> {
			ax.draw(g, "S", null);
			ax.curve(g, s0 -> Math.max(s0 - 100, 0), 60, 140, p, alpha(GREEN, 0.75), 2.4f);
			ax.curve(g, s0 -> -Math.max(100 - s0, 0), 60, 140, p, alpha(RED, 0.75), 2.4f);
			fade(g, p);
			text(g, "long call", ax.X(130), ax.Y(30) - 16, 14, GREEN);
			text(g, "short put", ax.X(70), ax.Y(-30) + 22, 14, RED);
		});
		a.beat("Add them up: you get $S - 100$ at expiry, a straight line. That's exactly a forward: own the stock, owe 100.");
		a.add((g, p) -> {
			ax.curve(g, s0 -> s0 - 100, 60, 140, p, GOLD, 3.4f);
		});
		a.beat("Same payoff means same price today: $C - P = S - K e^{-rT}$ (put-call parity). If the prices break it, there's a risk-free profit.");
		return a;
	}

	static Art binomialTree()
	{
		double x0 = 240;
		double y0 = 150;
		double x1 = 520;
		Art a = new Art(300);
		a.beat("A stock at 100 will be 120 or 80 next period. A call with strike 100 then pays 20 or 0.");
		a.add((g, p) -> {
			fade(g, p);
			node(g, x0, y0, 34, null, PANEL, DIM, INK);
			label(g, "100", x0, y0, 17, INK, true, 0);
			grow(g, x0 + 34, y0 - 10, x1 - 34, y0 - 80, p, GREEN, 2.4f);
			grow(g, x0 + 34, y0 + 10, x1 - 34, y0 + 80, p, RED, 2.4f);
			node(g, x1, y0 - 90, 34, null, PANEL, GREEN, INK);
			node(g, x1, y0 + 90, 34, null, PANEL, RED, INK);
			label(g, "120", x1, y0 - 90, 17, INK, true, 0);
			label(g, "80", x1, y0 + 90, 17, INK, true, 0);
			text(g, "call pays 20", x1 + 110, y0 - 90, 15, GREEN);
			text(g, "call pays 0", x1 + 110, y0 + 90, 15, RED);
		});
		a.beat("With zero interest, the **risk-neutral** chance $q$ of going up makes the stock fair: $120q + 80(1 - q) = 100$, so $q = \\frac{1}{2}$.");
		a.add((g, p) -> {
			fade(g, p);
			text(g, "$q = \\frac{1}{2}$", (x0 + x1) / 2 - 10, y0 - 70, 17, GOLD);
			text(g, "$1 - q$", (x0 + x1) / 2 - 10, y0 + 70, 17, GOLD);
		});
		a.beat("The option's price is its expected payoff under $q$: $\\frac{1}{2} \\cdot 20 + \\frac{1}{2} \\cdot 0 = 10$. (Equivalently, it's the cost of a stock-and-cash mix that copies it.)");
		a.add((g, p) -> {
			fade(g, p);
			text(g, "call $= 10$", x0, y0 + 60, 18, GOLD);
		});
		return a;
	}

	static Art delta()
	{
		Axes ax = new Axes(70, 130, -2, 34, 150, 20, 560, 250);
		java.util.function.DoubleUnaryOperator val = s0 -> {
			double sig = 8;
			double d = (s0 - 100) / sig;
			return (s0 - 100) * cdf(d) + sig * Math.exp(-d * d / 2) / Math.sqrt(2 * Math.PI);
		};
		Art a = new Art(300);
		a.beat("A call's value as the stock price moves.");
		a.add((g, p) -> {
			ax.draw(g, "S", "call value");
			ax.curve(g, val, 70, 130, p, GOLD, 3.4f);
		});
		a.beat("**Delta** is the slope: how many dollars the option moves per \\$1 in the stock. About 0.5 at the strike, near 0 far below, near 1 far above.");
		a.add((g, p) -> {
			double[] xs = { 84, 100, 116 };
			for (double x : xs)
			{
				double sl = cdf((x - 100) / 8);
				ax.slopeLine(g, x, val.applyAsDouble(x), sl, x - 7, x + 7, p, TEAL, 2.4f);
				fade(g, p);
				ax.point(g, x, val.applyAsDouble(x), INK, 5);
				text(g, "$\\Delta \\approx " + Art.fmt(Math.round(sl * 10) / 10.0) + "$", ax.X(x), ax.Y(val.applyAsDouble(x)) - 24, 14, TEAL);
				fade(g, 1);
			}
		});
		a.beat("**Gamma** is how fast delta changes (how much the curve bends): largest near the strike.");
		return a;
	}
}
