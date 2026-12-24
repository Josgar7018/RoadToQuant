package roadToQuant;

import static roadToQuant.Art.*;

/** Probability and statistics pictures. */
final class ArtsProb {

	private ArtsProb()
	{
	}

	static Art of(String id)
	{
		switch (id)
		{
		case "prob.basic.dice":
			return dice();
		case "prob.count.perm":
			return slots();
		case "prob.count.comb":
			return groups();
		case "prob.count.stars":
			return starsBars();
		case "prob.basic.coins":
			return coinTree();
		case "prob.basic.atleast":
			return complement();
		case "prob.basic.cards":
			return deck();
		case "prob.cond.bayes":
			return bayesGrid();
		case "prob.cond.given":
			return given();
		case "prob.cond.indep":
			return independence();
		case "prob.ev.game":
			return balance();
		case "prob.ev.wait":
		case "prob.dist.geom":
			return waiting();
		case "prob.ev.var":
			return spread();
		case "prob.dist.binom":
			return binomial();
		case "prob.dist.poisson":
			return poisson();
		case "prob.dist.cont":
			return continuous();
		case "prob.normal.z":
			return zScore();
		case "prob.normal.se":
			return standardError();
		case "prob.normal.clt":
			return clt();
		case "prob.infer.ztest":
		case "prob.infer.pval":
			return pValue();
		case "prob.reg.fit":
			return regression();
		case "prob.reg.corr":
			return correlation();
		case "prob.markov.ruin":
			return ruin();
		case "prob.markov.chain":
			return chain();
		case "prob.markov.stationary":
			return stationary();
		default:
			return null;
		}
	}

	/** The 6 by 6 grid of outcomes for two dice. */
	static void diceGrid(java.awt.Graphics2D g, double x, double y, double c, java.util.function.BiPredicate<Integer, Integer> lit, double p, java.awt.Color hi)
	{
		for (int i = 1; i <= 6; i++)
		{
			label(g, String.valueOf(i), x + (i - 0.5) * c, y - 14, 14, BLUE, true, 0);
			label(g, String.valueOf(i), x - 14, y + (i - 0.5) * c, 14, ORANGE, true, 0);
			for (int j = 1; j <= 6; j++)
			{
				boolean on = lit != null && lit.test(i, j);
				java.awt.Color fill = on ? alpha(hi, 0.25 + 0.55 * p) : PANEL;
				cell(g, x + (i - 1) * c + 2, y + (j - 1) * c + 2, c - 4, c - 4, String.valueOf(i + j), fill, on ? hi : FAINT, on ? INK : DIM, 13);
			}
		}
	}

	static Art dice()
	{
		Art a = new Art(330);
		double x = 300;
		double y = 44;
		double c = 44;
		a.beat("Two dice give $6 \\times 6 = 36$ ordered outcomes, all equally likely. Each square shows the total.");
		a.add((g, p) -> {
			fade(g, p);
			diceGrid(g, x, y, c, null, p, TEAL);
			label(g, "die 1", x + 3 * c, y - 34, 13, BLUE, false, 0);
			text(g, "die 2", x - 64, y + 3 * c, 13, ORANGE);
		});
		a.beat("A total of 7 happens in 6 squares (a diagonal), so $P(7) = \\frac{6}{36} = \\frac{1}{6}$.");
		a.only((g, p) -> {
			diceGrid(g, x, y, c, (i, j) -> i + j == 7, p, TEAL);
			fade(g, p);
			text(g, "$\\frac{6}{36}$", 660, 170, 28, TEAL);
		});
		a.beat("A total of 10 or more: count the corner, 6 squares again, so $P = \\frac{6}{36}$.");
		a.only((g, p) -> {
			diceGrid(g, x, y, c, (i, j) -> i + j >= 10, p, ORANGE);
			fade(g, p);
			text(g, "$\\frac{6}{36}$", 660, 170, 28, ORANGE);
		});
		return a;
	}

	static double normal(double x)
	{
		return Math.exp(-x * x / 2) / Math.sqrt(2 * Math.PI);
	}

	static double choose(int n, int k)
	{
		double r = 1;
		for (int i = 1; i <= k; i++)
		{
			r = r * (n - k + i) / i;
		}
		return r;
	}

	static Art slots()
	{
		String[] people = { "A", "B", "C", "D", "E" };
		double x0 = 250;
		double w = 110;
		Art a = new Art(260);
		a.beat("Line up 3 of 5 people in order. Fill the spots one at a time.");
		a.add((g, p) -> {
			fade(g, p);
			for (int i = 0; i < 3; i++)
			{
				box(g, x0 + i * w, 110, w - 20, 70, PANEL, DIM);
				label(g, (i + 1) + (i == 0 ? "st" : i == 1 ? "nd" : "rd"), x0 + i * w + (w - 20) / 2, 200, 13, DIM, false, 0);
			}
			for (int k = 0; k < 5; k++)
			{
				node(g, 230 + k * 70, 50, 20, people[k], alpha(BLUE, 0.3), BLUE, INK);
			}
		});
		a.beat("5 choices for the first spot, then 4 left for the second, then 3 for the third.");
		a.add((g, p) -> {
			String[] n = { "5", "4", "3" };
			for (int i = 0; i < 3; i++)
			{
				fade(g, Math.max(0, Math.min(1, p * 3 - i)));
				text(g, n[i], x0 + i * w + (w - 20) / 2, 145, 30, GOLD);
				if (i < 2)
				{
					text(g, "$\\times$", x0 + i * w + w - 10, 145, 20, DIM);
				}
			}
		});
		a.beat("Multiply: $5 \\times 4 \\times 3 = 60$ orders. That's $\\frac{5!}{(5 - 3)!}$.");
		a.add((g, p) -> {
			fade(g, p);
			text(g, "$= 60$", x0 + 3 * w + 30, 145, 28, GOLD);
		});
		return a;
	}

	static Art groups()
	{
		String[] orders = { "ABC", "ACB", "BAC", "BCA", "CAB", "CBA" };
		Art a = new Art(270);
		a.beat("Picking a group of 3 from 5 is like lining them up ($5 \\times 4 \\times 3 = 60$ ways), except order doesn't matter.");
		a.add((g, p) -> {
			for (int k = 0; k < 6; k++)
			{
				fade(g, Math.max(0, Math.min(1, p * 6 - k)));
				cell(g, 130 + k * 100, 60, 84, 46, orders[k], PANEL, DIM, INK, 17);
			}
		});
		a.beat("These 6 orders are all the same group $\\{A, B, C\\}$: 3 people can be ordered $3! = 6$ ways.");
		a.add((g, p) -> {
			for (int k = 0; k < 6; k++)
			{
				double sx = 130 + k * 100 + 42;
				double e = Art.ease(p);
				double x = sx + (420 - sx) * e;
				g.setColor(alpha(TEAL, 0.6 * p));
				stroke(g, 1.6f);
				g.draw(new java.awt.geom.Line2D.Double(sx, 110, 420, 160));
			}
			fade(g, p);
			cell(g, 340, 160, 160, 54, "$\\{A, B, C\\}$", alpha(TEAL, 0.3), TEAL, INK, 19);
		});
		a.beat("So divide out the orders: $\\binom{5}{3} = \\frac{60}{3!} = 10$ groups.");
		a.add((g, p) -> {
			fade(g, p);
			text(g, "$\\frac{60}{6} = 10$", 680, 188, 24, GOLD);
		});
		return a;
	}

	static Art starsBars()
	{
		Art a = new Art(250);
		String[] seq = { "*", "*", "*", "|", "*", "|", "*", "*", "*" };
		a.beat("Give 7 identical candies to 3 kids. Write the candies as stars.");
		a.until(1, (g, p) -> {
			for (int k = 0; k < 7; k++)
			{
				fade(g, Math.max(0, Math.min(1, p * 7 - k)));
				text(g, "★", 230 + k * 56, 110, 30, GOLD);
			}
		});
		a.beat("Two bars split them into 3 piles: here kid 1 gets 3, kid 2 gets 1, kid 3 gets 3.");
		a.only((g, p) -> {
			double x = 180;
			for (String c : seq)
			{
				if (c.equals("|"))
				{
					fade(g, p);
					line(g, x, 80, x, 140, ORANGE, 4f);
					fade(g, 1);
				}
				else
				{
					text(g, "★", x, 110, 30, GOLD);
				}
				x += 56;
			}
			fade(g, p);
			text(g, "3", 236, 170, 18, DIM);
			text(g, "1", 404, 170, 18, DIM);
			text(g, "3", 572, 170, 18, DIM);
		});
		a.beat("Every arrangement of 7 stars and 2 bars is one way to share. Choose where the 2 bars go among 9 spots: $\\binom{9}{2} = 36$.");
		a.add((g, p) -> {
			double x = 180;
			for (String c : seq)
			{
				if (c.equals("|"))
				{
					line(g, x, 80, x, 140, ORANGE, 4f);
				}
				else
				{
					text(g, "★", x, 110, 30, GOLD);
				}
				x += 56;
			}
			fade(g, p);
			text(g, "$\\binom{9}{2} = 36$", 420, 210, 24, TEAL);
		});
		return a;
	}

	static Art coinTree()
	{
		Art a = new Art(320);
		double top = 34;
		double gap = 80;
		a.beat("Flip a coin 3 times. Each flip splits every branch in two.");
		for (int lv = 0; lv < 3; lv++)
		{
			final int L = lv;
			if (lv > 0)
			{
				a.beat(lv == 1 ? "After 2 flips: 4 outcomes, HH, HT, TH, TT." : "After 3 flips: $2^3 = 8$ equally likely outcomes.");
			}
			a.add((g, p) -> {
				int nodes = 1 << L;
				for (int k = 0; k < nodes; k++)
				{
					double x = 420 + (k - (nodes - 1) / 2.0) * (760.0 / nodes);
					double y = top + L * gap;
					for (int c = 0; c < 2; c++)
					{
						int idx = 2 * k + c;
						double cx = 420 + (idx - (2 * nodes - 1) / 2.0) * (760.0 / (2 * nodes));
						double cy = top + (L + 1) * gap;
						grow(g, x, y, cx, cy, p, c == 0 ? BLUE : ORANGE, 2f);
						fade(g, p);
						label(g, c == 0 ? "H" : "T", (x + cx) / 2 + (c == 0 ? -10 : 10), (y + cy) / 2 - 6, 13, c == 0 ? BLUE : ORANGE, true, 0);
						fade(g, 1);
					}
					dot(g, x, y, 4, INK);
				}
			});
		}
		a.beat("Exactly 2 heads happens in 3 of them (HHT, HTH, THH): $P = \\frac{3}{8}$. In general $\\binom{n}{k}$ out of $2^n$.");
		a.add((g, p) -> {
			String[] leaves = { "HHH", "HHT", "HTH", "HTT", "THH", "THT", "TTH", "TTT" };
			for (int k = 0; k < 8; k++)
			{
				double cx = 420 + (k - 3.5) * 95;
				boolean two = leaves[k].chars().filter(ch -> ch == 'H').count() == 2;
				cell(g, cx - 34, top + 3 * gap + 6, 68, 30, leaves[k], two ? alpha(GREEN, 0.25 + 0.4 * p) : PANEL, two ? GREEN : FAINT, INK, 13);
			}
		});
		return a;
	}

	static Art complement()
	{
		double x0 = 160;
		double w = 520;
		double p6 = Math.pow(5.0 / 6, 4);
		Art a = new Art(250);
		a.beat("$P$(at least one six in 4 rolls). Counting every way to get one or more sixes is messy.");
		a.add((g, p) -> {
			fade(g, p);
			box(g, x0, 90, w, 60, PANEL, DIM);
			label(g, "all outcomes = 1", x0 + w / 2, 170, 14, DIM, false, 0);
		});
		a.beat("Its opposite is simple: **no** sixes at all. Each roll avoids six with chance $\\frac{5}{6}$, so $(\\frac{5}{6})^4 \\approx 0.48$.");
		a.add((g, p) -> {
			box(g, x0, 90, w * p6 * Art.ease(p), 60, alpha(ORANGE, 0.5), ORANGE);
			fade(g, p);
			label(g, "no six: 0.48", x0 + w * p6 / 2, 120, 15, INK, true, 0);
		});
		a.beat("Everything else is \"at least one\": $1 - 0.48 = 0.52$. When you see \"at least one\", subtract the \"none\" case from 1.");
		a.add((g, p) -> {
			box(g, x0 + w * p6, 90, w * (1 - p6) * Art.ease(p), 60, alpha(GREEN, 0.5), GREEN);
			fade(g, p);
			label(g, "at least one: 0.52", x0 + w * p6 + w * (1 - p6) / 2, 120, 15, INK, true, 0);
		});
		return a;
	}

	static Art deck()
	{
		String[] ranks = { "A", "2", "3", "4", "5", "6", "7", "8", "9", "10", "J", "Q", "K" };
		String[] suits = { "♥", "♦", "♣", "♠" };
		double x0 = 130;
		double y0 = 50;
		double cw = 45;
		double ch = 50;
		Art a = new Art(290);
		a.beat("A deck: 4 suits $\\times$ 13 ranks $= 52$ cards.");
		a.add((g, p) -> deckGrid(g, x0, y0, cw, ch, ranks, suits, -1, -1, p));
		a.beat("Hearts: one row, 13 cards. $P(\\text{heart}) = \\frac{13}{52} = \\frac{1}{4}$.");
		a.only((g, p) -> deckGrid(g, x0, y0, cw, ch, ranks, suits, 0, -1, p));
		a.beat("Heart **or** king: the heart row plus the king column, but the king of hearts is in both. $\\frac{13 + 4 - 1}{52} = \\frac{16}{52}$.");
		a.only((g, p) -> deckGrid(g, x0, y0, cw, ch, ranks, suits, 0, 12, p));
		return a;
	}

	private static void deckGrid(java.awt.Graphics2D g, double x0, double y0, double cw, double ch, String[] ranks, String[] suits, int row, int col, double p)
	{
		for (int s = 0; s < 4; s++)
		{
			for (int r = 0; r < 13; r++)
			{
				boolean on = s == row || r == col;
				boolean both = s == row && r == col;
				java.awt.Color ink = s < 2 ? RED : INK;
				cell(g, x0 + r * cw, y0 + s * ch, cw - 4, ch - 4, ranks[r] + suits[s], both ? alpha(GOLD, 0.6 * p) : on ? alpha(TEAL, 0.4 * p) : PANEL, on ? TEAL : FAINT, ink, 12);
			}
		}
	}

	static Art bayesGrid()
	{
		int cols = 40;
		int rows = 25;
		double c = 12;
		double x0 = 80;
		double y0 = 10;
		Art a = new Art(320);
		a.beat("1,000 people. 1% have the disease: 10 people (red).");
		a.add((g, p) -> people(g, x0, y0, c, cols, rows, 0, p));
		a.beat("The test catches 90% of the sick: 9 test positive (red, outlined).");
		a.add((g, p) -> people(g, x0, y0, c, cols, rows, 1, p));
		a.beat("It also flags 5% of the 990 healthy people: about 50 false positives (outlined in gold).");
		a.add((g, p) -> people(g, x0, y0, c, cols, rows, 2, p));
		a.beat("Of the 59 positives only 9 are sick: $P(\\text{sick} \\mid +) = \\frac{9}{59} \\approx 15\\%$. A rare condition makes most positives false.");
		a.add((g, p) -> {
			fade(g, p);
			text(g, "$\\frac{9}{9 + 50} \\approx 15\\%$", 700, 160, 22, GOLD);
		});
		return a;
	}

	/** Who is sick (10), who of them tests positive (9), and the healthy false positives (50), fixed by a seed. */
	private static final int[] STATUS = new int[1000];
	static
	{
		java.util.Random r = new java.util.Random(42);
		int placed = 0;
		while (placed < 10)
		{
			int i = r.nextInt(1000);
			if (STATUS[i] == 0)
			{
				STATUS[i] = placed < 9 ? 2 : 1;   // 2 = sick and caught, 1 = sick and missed
				placed++;
			}
		}
		placed = 0;
		while (placed < 50)
		{
			int i = r.nextInt(1000);
			if (STATUS[i] == 0)
			{
				STATUS[i] = 3;   // healthy, tests positive
				placed++;
			}
		}
	}

	private static void people(java.awt.Graphics2D g, double x0, double y0, double c, int cols, int rows, int stage, double p)
	{
		for (int i = 0; i < cols * rows; i++)
		{
			int r = i / cols;
			int col = i % cols;
			double x = x0 + col * c + c / 2;
			double y = y0 + r * c + c / 2;
			boolean sick = STATUS[i] == 1 || STATUS[i] == 2;
			boolean caught = STATUS[i] == 2;
			boolean falsePos = STATUS[i] == 3;
			if (stage == 0)
			{
				dot(g, x, y, 3.4, sick ? alpha(RED, 0.4 + 0.6 * p) : alpha(DIM, 0.55 * Math.min(1, p * 3)));
			}
			else if (stage == 1 && caught)
			{
				ring(g, x, y, 5.6, alpha(RED, p), 1.8f);
			}
			else if (stage == 2 && falsePos)
			{
				ring(g, x, y, 5.6, alpha(GOLD, p), 1.6f);
			}
		}
	}

	static Art given()
	{
		double cx = 380;
		double cy = 150;
		double r = 100;
		Art a = new Art(300);
		a.beat("$P(A \\mid B)$: the chance of $A$ once you know $B$ happened.");
		a.add((g, p) -> {
			fade(g, p);
			LessonArt.universe(g, 130, 30, 520, 250, "all outcomes");
			LessonArt.venn(g, cx, cy, r, "none", 1, "$A$", "$B$");
		});
		a.beat("Knowing $B$ shrinks the world to $B$. Everything outside it is gone.");
		a.add((g, p) -> {
			java.awt.geom.Area out = new java.awt.geom.Area(new java.awt.geom.Rectangle2D.Double(130, 30, 520, 250));
			out.subtract(new java.awt.geom.Area(new java.awt.geom.Ellipse2D.Double(cx + r * 0.62 - r, cy - r, 2 * r, 2 * r)));
			g.setColor(alpha(new java.awt.Color(10, 14, 24), 0.7 * p));
			g.fill(out);
		});
		a.beat("Inside the new world, $A$ is just the overlap. So $P(A \\mid B) = \\frac{P(A \\cap B)}{P(B)}$: overlap as a share of $B$.");
		a.add((g, p) -> LessonArt.venn(g, cx, cy, r, "AB", p, "$A$", "$B$"));
		return a;
	}

	static Art independence()
	{
		double x0 = 260;
		double y0 = 40;
		double s = 220;
		double pa = 0.6;
		double pb = 0.3;
		Art a = new Art(300);
		a.beat("Picture all outcomes as a square of area 1. $A$ takes the left 60%.");
		a.add((g, p) -> {
			fade(g, p);
			box(g, x0, y0, s, s, null, DIM);
			box(g, x0, y0, s * pa, s, alpha(BLUE, 0.3), BLUE);
			text(g, "$A$", x0 + s * pa / 2, y0 + s + 18, 17, BLUE);
		});
		a.beat("$B$ takes the bottom 30%, the same share inside $A$ as outside it. That's what independent means: knowing $A$ doesn't change the chance of $B$.");
		a.add((g, p) -> {
			fade(g, p);
			box(g, x0, y0 + s * (1 - pb), s, s * pb, alpha(ORANGE, 0.3), ORANGE);
			text(g, "$B$", x0 + s + 20, y0 + s * (1 - pb / 2), 17, ORANGE);
		});
		a.beat("Then the overlap is a rectangle: $P(A \\cap B) = P(A) P(B) = 0.6 \\times 0.3 = 0.18$.");
		a.add((g, p) -> {
			fade(g, p);
			box(g, x0, y0 + s * (1 - pb), s * pa, s * pb, alpha(GREEN, 0.55), GREEN);
			text(g, "$0.18$", x0 + s * pa / 2, y0 + s * (1 - pb / 2), 17, INK);
		});
		return a;
	}

	static Art balance()
	{
		double[] x = { 0, 10, 50 };
		double[] pr = { 0.5, 0.4, 0.1 };
		Axes ax = new Axes(-5, 58, 0, 0.6, 120, 30, 620, 200);
		Art a = new Art(290);
		a.beat("A game pays \\$0 half the time, \\$10 with chance 0.4, and \\$50 with chance 0.1.");
		a.add((g, p) -> {
			line(g, ax.px, ax.Y(0), ax.px + ax.pw, ax.Y(0), FAINT, 1.6f);
			text(g, "payout", ax.px + ax.pw + 4, ax.Y(0), 15, DIM, -1);
			for (int i = 0; i < 3; i++)
			{
				double vis = Math.max(0, Math.min(1, p * 3 - i));
				double h = pr[i] * Art.ease(vis);
				box(g, ax.X(x[i]) - 16, ax.Y(h), 32, ax.Y(0) - ax.Y(h), alpha(BLUE, 0.6), BLUE);
				fade(g, vis);
				label(g, "$" + (int) x[i], ax.X(x[i]), ax.Y(0) + 16, 13, DIM, false, 0);
				fade(g, 1);
			}
		});
		a.beat("The expected value is the balance point: $0 \\times 0.5 + 10 \\times 0.4 + 50 \\times 0.1 = 9$.");
		a.add((g, p) -> {
			double ev = 9;
			java.awt.geom.Path2D.Double tri = new java.awt.geom.Path2D.Double();
			tri.moveTo(ax.X(ev), ax.Y(0) + 26);
			tri.lineTo(ax.X(ev) - 14, ax.Y(0) + 50);
			tri.lineTo(ax.X(ev) + 14, ax.Y(0) + 50);
			tri.closePath();
			g.setColor(alpha(GOLD, p));
			g.fill(tri);
			fade(g, p);
			text(g, "EV $= 9$", ax.X(ev) + 60, ax.Y(0) + 40, 16, GOLD);
		});
		a.beat("If it costs more than \\$9 to play, you lose on average. A fair price is the EV.");
		return a;
	}

	static Art waiting()
	{
		double pp = 1.0 / 3;
		double[] v = new double[10];
		for (int k = 1; k <= 10; k++)
		{
			v[k - 1] = Math.pow(1 - pp, k - 1) * pp;
		}
		Axes ax = new Axes(0, 11, 0, 0.4, 150, 30, 540, 220);
		Art a = new Art(300);
		a.beat("Keep trying something that works with chance $p = \\frac{1}{3}$. How long until the first success?");
		a.add((g, p) -> ax.draw(g, "try number", "chance"));
		a.beat("First try: $\\frac{1}{3}$. Second: fail then succeed, $\\frac{2}{3} \\cdot \\frac{1}{3}$. Each bar is $\\frac{2}{3}$ of the one before.");
		a.add((g, p) -> {
			ax.bars(g, v, 1, 0.6, p, alpha(BLUE, 0.7));
			fade(g, p);
			for (int k = 1; k <= 5; k++)
			{
				label(g, String.valueOf(k), ax.X(k), ax.Y(0) + 14, 12, DIM, false, 0);
			}
		});
		a.beat("On average it takes $\\frac{1}{p} = 3$ tries (the geometric distribution).");
		a.add((g, p) -> {
			fade(g, p);
			line(g, ax.X(3), ax.Y(0), ax.X(3), ax.Y(0.38), GOLD, 2.4f);
			text(g, "mean $= 3$", ax.X(3) + 52, ax.Y(0.36), 16, GOLD);
		});
		return a;
	}

	static Art spread()
	{
		Axes ax = new Axes(-6, 6, 0, 0.85, 120, 26, 620, 230);
		Art a = new Art(300);
		a.beat("Two distributions with the same mean, 0.");
		a.add((g, p) -> {
			ax.draw(g, null, null);
			ax.curve(g, x -> normal(x / 0.5) / 0.5, -6, 6, p, BLUE, 3f);
			fade(g, p);
			text(g, "narrow", ax.X(0.9) + 30, ax.Y(0.7), 15, BLUE);
		});
		a.beat("The second spreads out more: outcomes land farther from the mean.");
		a.add((g, p) -> {
			ax.curve(g, x -> normal(x / 2) / 2, -6, 6, p, ORANGE, 3f);
			fade(g, p);
			text(g, "wide", ax.X(-3.4), ax.Y(0.12) - 18, 15, ORANGE);
		});
		a.beat("Variance measures that: the average squared distance from the mean, $E[(X - \\mu)^2] = E[X^2] - \\mu^2$. Its square root is the standard deviation.");
		a.add((g, p) -> {
			fade(g, p);
			for (int s = -1; s <= 1; s += 2)
			{
				line(g, ax.X(0.5 * s), ax.Y(0), ax.X(0.5 * s), ax.Y(0.5), alpha(BLUE, 0.8), 1.6f);
				line(g, ax.X(2 * s), ax.Y(0), ax.X(2 * s), ax.Y(0.13), alpha(ORANGE, 0.8), 1.6f);
			}
			text(g, "$\\sigma = 0.5$", ax.X(0), ax.Y(0.82), 15, BLUE);
			text(g, "$\\sigma = 2$", ax.X(2.6) + 40, ax.Y(0.2), 15, ORANGE);
		});
		return a;
	}

	static Art binomial()
	{
		int n = 10;
		double pp = 0.3;
		double[] v = new double[n + 1];
		for (int k = 0; k <= n; k++)
		{
			v[k] = choose(n, k) * Math.pow(pp, k) * Math.pow(1 - pp, n - k);
		}
		Axes ax = new Axes(-1, 11, 0, 0.3, 150, 30, 540, 220);
		Art a = new Art(300);
		a.beat("10 independent tries, each succeeding with chance 0.3. How many successes?");
		a.add((g, p) -> {
			ax.draw(g, "successes", null);
			fade(g, p);
			for (int k = 0; k <= n; k += 2)
			{
				label(g, String.valueOf(k), ax.X(k), ax.Y(0) + 14, 12, DIM, false, 0);
			}
		});
		a.beat("$P(k) = \\binom{10}{k} (0.3)^k (0.7)^{10 - k}$: which tries succeed, times the chance of that exact pattern.");
		a.add((g, p) -> ax.bars(g, v, 0, 0.7, p, alpha(BLUE, 0.7)));
		a.beat("It peaks near the mean $np = 3$. Variance is $np(1 - p) = 2.1$.");
		a.add((g, p) -> {
			fade(g, p);
			line(g, ax.X(3), ax.Y(0), ax.X(3), ax.Y(0.29), GOLD, 2.2f);
			text(g, "$np = 3$", ax.X(3) + 42, ax.Y(0.285), 16, GOLD);
		});
		return a;
	}

	static Art poisson()
	{
		double lam = 3;
		double[] v = new double[11];
		double f = 1;
		for (int k = 0; k <= 10; k++)
		{
			if (k > 0)
			{
				f *= k;
			}
			v[k] = Math.exp(-lam) * Math.pow(lam, k) / f;
		}
		Axes ax = new Axes(-1, 11, 0, 0.27, 150, 30, 540, 220);
		Art a = new Art(300);
		a.beat("Events that happen at random at an average rate: here 3 per hour (calls, arrivals, typos).");
		a.add((g, p) -> {
			ax.draw(g, "events in an hour", null);
			fade(g, p);
			for (int k = 0; k <= 10; k += 2)
			{
				label(g, String.valueOf(k), ax.X(k), ax.Y(0) + 14, 12, DIM, false, 0);
			}
		});
		a.beat("$P(k) = \\frac{e^{-\\lambda} \\lambda^k}{k!}$ with $\\lambda = 3$. Mean and variance are both $\\lambda$.");
		a.add((g, p) -> ax.bars(g, v, 0, 0.7, p, alpha(PURPLE, 0.75)));
		a.beat("$P(0) = e^{-3} \\approx 0.05$: a quiet hour is unusual but not rare.");
		a.add((g, p) -> {
			fade(g, p);
			text(g, "$e^{-3}$", ax.X(0), ax.Y(v[0]) - 18, 15, GOLD);
		});
		return a;
	}

	static Art continuous()
	{
		Axes l = new Axes(-0.5, 5.5, 0, 0.6, 60, 40, 330, 200);
		Axes r = new Axes(-0.3, 6, 0, 1.1, 470, 40, 330, 200);
		Art a = new Art(300);
		a.beat("For a continuous variable, probability is **area** under the density. Uniform on $[1, 4]$: a flat block of height $\\frac{1}{3}$.");
		a.add((g, p) -> {
			l.draw(g, null, null);
			fade(g, p);
			box(g, l.X(1), l.Y(1.0 / 3), l.X(4) - l.X(1), l.Y(0) - l.Y(1.0 / 3), alpha(BLUE, 0.25), BLUE);
			label(g, "1", l.X(1), l.Y(0) + 14, 12, DIM, false, 0);
			label(g, "4", l.X(4), l.Y(0) + 14, 12, DIM, false, 0);
		});
		a.beat("$P(2 < X < 3)$ is the slice from 2 to 3: width 1 times height $\\frac{1}{3}$.");
		a.add((g, p) -> {
			fade(g, p);
			box(g, l.X(2), l.Y(1.0 / 3), l.X(3) - l.X(2), l.Y(0) - l.Y(1.0 / 3), alpha(GOLD, 0.6), GOLD);
		});
		a.beat("Exponential with rate $\\lambda = 1$: $P(X > t) = e^{-\\lambda t}$, the area to the right of $t$. The mean wait is $\\frac{1}{\\lambda}$.");
		a.add((g, p) -> {
			r.draw(g, null, null);
			r.curve(g, x -> Math.exp(-x), 0, 6, p, ORANGE, 3f);
			r.area(g, x -> Math.exp(-x), null, 2, 6, p, alpha(ORANGE, 0.35));
			fade(g, p);
			label(g, "t = 2", r.X(2), r.Y(0) + 14, 12, DIM, false, 0);
			text(g, "$e^{-2} \\approx 0.14$", r.X(3.6), r.Y(0.45), 15, ORANGE);
		});
		return a;
	}

	static Art zScore()
	{
		Axes ax = new Axes(-3.6, 3.6, 0, 0.45, 120, 30, 620, 220);
		Art a = new Art(300);
		a.beat("Test scores are normal with mean 70 and SD 10.");
		a.add((g, p) -> {
			ax.draw(g, null, null);
			ax.curve(g, ArtsProb::normal, -3.6, 3.6, p, TEAL, 3f);
			fade(g, p);
			for (int k = -2; k <= 2; k++)
			{
				label(g, String.valueOf(70 + 10 * k), ax.X(k), ax.Y(0) + 14, 12, DIM, false, 0);
			}
		});
		a.beat("A score of 85 is $z = \\frac{85 - 70}{10} = 1.5$ standard deviations above the mean.");
		a.add((g, p) -> {
			fade(g, p);
			line(g, ax.X(1.5), ax.Y(0), ax.X(1.5), ax.Y(normal(1.5)) - 40, GOLD, 2.4f);
			text(g, "$z = 1.5$", ax.X(1.5) + 40, ax.Y(normal(1.5)) - 40, 16, GOLD);
		});
		a.beat("The area to its left, $\\Phi(1.5) \\approx 0.93$, is the share of people scoring below 85.");
		a.add((g, p) -> ax.area(g, ArtsProb::normal, null, -3.6, 1.5, p, alpha(TEAL, 0.35)));
		return a;
	}

	static Art standardError()
	{
		Axes ax = new Axes(-4, 4, 0, 1.7, 120, 26, 620, 230);
		double[] ns = { 1, 4, 16 };
		java.awt.Color[] cs = { DIM, BLUE, GOLD };
		Art a = new Art(300);
		a.beat("One observation varies with SD $\\sigma$ (gray).");
		a.add((g, p) -> {
			ax.draw(g, null, null);
			ax.curve(g, x -> normal(x), -4, 4, p, DIM, 2.6f);
		});
		a.beat("The average of 4 varies half as much: $\\frac{\\sigma}{\\sqrt{4}}$ (blue).");
		a.add((g, p) -> ax.curve(g, x -> normal(x * 2) * 2, -4, 4, p, BLUE, 2.6f));
		a.beat("The average of 16: a quarter as much (gold). The standard error $\\frac{\\sigma}{\\sqrt{n}}$ shrinks with the square root of $n$, so a 95% interval is $\\bar{x} \\pm 1.96 \\frac{\\sigma}{\\sqrt{n}}$.");
		a.add((g, p) -> ax.curve(g, x -> normal(x * 4) * 4, -4, 4, p, GOLD, 2.6f));
		return a;
	}

	static Art clt()
	{
		java.util.Random rnd = new java.util.Random(3);
		int[] ns = { 1, 2, 5, 30 };
		int bins = 48;
		double[][] hist = new double[4][bins];
		for (int k = 0; k < 4; k++)
		{
			for (int s = 0; s < 20000; s++)
			{
				double sum = 0;
				for (int i = 0; i < ns[k]; i++)
				{
					sum += -Math.log(1 - rnd.nextDouble());
				}
				double m = sum / ns[k];
				int b = (int) (m / 3.0 * bins);
				if (b < bins)
				{
					hist[k][b]++;
				}
			}
			double mx = 0;
			for (double h : hist[k])
			{
				mx = Math.max(mx, h);
			}
			for (int b = 0; b < bins; b++)
			{
				hist[k][b] /= mx;
			}
		}
		Art a = new Art(300);
		String[] cap = { "Start with a lopsided distribution (waiting times). This is one draw.", "The average of 2 draws: already less lopsided.",
				"The average of 5: looking like a hill.", "The average of 30: a bell curve, centered on the mean. That's the central limit theorem: averages of many draws are about normal, whatever you started with." };
		for (int k = 0; k < 4; k++)
		{
			final int kk = k;
			a.beat(cap[k]);
			a.only((g, p) -> {
				Axes ax = new Axes(0, 3, 0, 1.1, 170, 30, 500, 220);
				ax.draw(g, "average", null);
				double[] v = hist[kk];
				for (int b = 0; b < bins; b++)
				{
					double vis = Math.max(0, Math.min(1, p * 1.5));
					double h = v[b] * Art.ease(vis);
					double x = (b + 0.5) / bins * 3;
					box(g, ax.X(x - 1.5 / bins) + 1, ax.Y(h), ax.X(3.0 / bins) - ax.X(0) - 2, ax.Y(0) - ax.Y(h), alpha(kk == 3 ? GOLD : BLUE, 0.7), null);
				}
				fade(g, p);
				text(g, "$n = " + ns[kk] + "$", 720, 60, 20, kk == 3 ? GOLD : INK);
			});
		}
		return a;
	}

	static Art pValue()
	{
		Axes ax = new Axes(-3.6, 3.6, 0, 0.45, 120, 30, 620, 220);
		double z = 2.2;
		Art a = new Art(300);
		a.beat("Assume the null hypothesis is true. Then the test statistic $z$ follows this curve.");
		a.add((g, p) -> {
			ax.draw(g, "z", null);
			ax.curve(g, ArtsProb::normal, -3.6, 3.6, p, TEAL, 3f);
		});
		a.beat("Your data gave $z = 2.2$.");
		a.add((g, p) -> {
			fade(g, p);
			line(g, ax.X(z), ax.Y(0), ax.X(z), ax.Y(0.3), GOLD, 2.4f);
			text(g, "$z = 2.2$", ax.X(z) + 4, ax.Y(0.33), 16, GOLD);
		});
		a.beat("The **p-value** is the area at least that extreme (both tails here): about 0.028. Below 0.05, so reject the null at the 5% level.");
		a.add((g, p) -> {
			ax.area(g, ArtsProb::normal, null, z, 3.6, p, alpha(RED, 0.5));
			ax.area(g, ArtsProb::normal, null, -3.6, -z, p, alpha(RED, 0.5));
			fade(g, p);
			text(g, "0.014", ax.X(3), ax.Y(0.06), 14, RED);
			text(g, "0.014", ax.X(-3), ax.Y(0.06), 14, RED);
		});
		return a;
	}

	static Art regression()
	{
		double[][] pts = { { 1, 2.1 }, { 2, 2.9 }, { 3, 4.2 }, { 4, 4.6 }, { 5, 6.1 }, { 6, 6.4 }, { 7, 7.8 } };
		double mx = 4;
		double sumY = 0;
		for (double[] q : pts)
		{
			sumY += q[1];
		}
		final double my = sumY / pts.length;
		double sxy = 0;
		double sxx = 0;
		for (double[] q : pts)
		{
			sxy += (q[0] - mx) * (q[1] - my);
			sxx += (q[0] - mx) * (q[0] - mx);
		}
		double b = sxy / sxx;
		double a0 = my - b * mx;
		Axes ax = new Axes(0, 8, 0, 9, 180, 20, 480, 250);
		Art a = new Art(300);
		a.beat("Data points $(x, y)$.");
		a.add((g, p) -> {
			ax.draw(g, "x", "y");
			for (int i = 0; i < pts.length; i++)
			{
				fade(g, Math.max(0, Math.min(1, p * pts.length - i)));
				ax.point(g, pts[i][0], pts[i][1], BLUE, 6);
			}
		});
		a.beat("The least-squares line makes the vertical misses (residuals) as small as possible, measured by the sum of their squares.");
		a.add((g, p) -> {
			ax.slopeLine(g, mx, my, b, 0, 8, p, GOLD, 2.6f);
			for (double[] q : pts)
			{
				double fy = a0 + b * q[0];
				g.setColor(alpha(RED, 0.8 * p));
				stroke(g, 2f);
				g.draw(new java.awt.geom.Line2D.Double(ax.X(q[0]), ax.Y(q[1]), ax.X(q[0]), ax.Y(fy)));
			}
		});
		a.beat("Its slope is $\\frac{\\text{Cov}(x, y)}{\\text{Var}(x)}$ (here " + Art.fmt(Math.round(b * 100) / 100.0) + "), and it passes through the point of averages $(\\bar{x}, \\bar{y})$.");
		a.add((g, p) -> {
			fade(g, p);
			ax.point(g, mx, my, GOLD, 7);
			text(g, "$(\\bar{x}, \\bar{y})$", ax.X(mx) - 42, ax.Y(my) - 12, 15, GOLD);
		});
		return a;
	}

	static Art correlation()
	{
		java.util.Random r = new java.util.Random(11);
		int n = 60;
		double[][] z = new double[n][2];
		for (int i = 0; i < n; i++)
		{
			z[i][0] = r.nextGaussian();
			z[i][1] = r.nextGaussian();
		}
		double[] rho = { 0.9, 0.0, -0.7 };
		Axes[] pan = { new Axes(-3, 3, -3, 3, 40, 30, 230, 220), new Axes(-3, 3, -3, 3, 305, 30, 230, 220), new Axes(-3, 3, -3, 3, 570, 30, 230, 220) };
		Art a = new Art(290);
		String[] cap = { "Correlation $r$ is covariance scaled to between $-1$ and 1. $r = 0.9$: a tight upward band.",
				"$r = 0$: no straight-line pattern (there could still be a curved one).", "$r = -0.7$: a looser downward band. $r^2$ is the share of the variation the line explains." };
		for (int k = 0; k < 3; k++)
		{
			final int kk = k;
			a.beat(cap[k]);
			a.add((g, p) -> {
				pan[kk].draw(g, null, null);
				double c = rho[kk];
				for (int i = 0; i < n; i++)
				{
					double x = z[i][0];
					double y = c * x + Math.sqrt(1 - c * c) * z[i][1];
					if (Math.abs(x) > 2.9 || Math.abs(y) > 2.9)
					{
						continue;
					}
					dot(g, pan[kk].X(x), pan[kk].Y(y), 3.4, alpha(kk == 0 ? GREEN : kk == 1 ? DIM : ORANGE, 0.85 * p));
				}
				fade(g, p);
				text(g, "$r = " + rho[kk] + "$", pan[kk].px + pan[kk].pw / 2, 268, 16, INK);
			});
		}
		return a;
	}

	static Art ruin()
	{
		java.util.Random r = new java.util.Random(8);
		int start = 4;
		int goal = 10;
		java.util.List<Integer> path = new java.util.ArrayList<>();
		int x = start;
		path.add(x);
		while (x > 0 && x < goal && path.size() < 200)
		{
			x += r.nextBoolean() ? 1 : -1;
			path.add(x);
		}
		Axes ax = new Axes(0, path.size() + 2, -0.5, goal + 0.8, 120, 20, 620, 250);
		Art a = new Art(300);
		a.beat("Start with \\$4. Each round you win or lose \\$1 on a fair coin. You stop at \\$0 (ruin) or \\$10 (goal).");
		a.add((g, p) -> {
			ax.draw(g, "rounds", "\\$");
			fade(g, p);
			line(g, ax.X(0), ax.Y(goal), ax.X(path.size() + 2), ax.Y(goal), GREEN, 2f);
			line(g, ax.X(0), ax.Y(0), ax.X(path.size() + 2), ax.Y(0), RED, 2f);
			text(g, "goal 10", ax.X(path.size() + 2) - 34, ax.Y(goal) - 12, 13, GREEN);
			text(g, "ruin 0", ax.X(path.size() + 2) - 30, ax.Y(0) + 14, 13, RED);
		});
		a.beat("Your money wanders up and down at random until it hits one of the two lines.");
		a.add((g, p) -> {
			java.awt.geom.Path2D.Double pa = new java.awt.geom.Path2D.Double();
			int show = (int) Math.round(p * (path.size() - 1));
			for (int i = 0; i <= show; i++)
			{
				if (i == 0)
				{
					pa.moveTo(ax.X(i), ax.Y(path.get(i)));
				}
				else
				{
					pa.lineTo(ax.X(i), ax.Y(path.get(i)));
				}
			}
			g.setColor(BLUE);
			stroke(g, 2.2f);
			g.draw(pa);
		});
		a.beat("With a fair coin, your chance of reaching the goal is just $\\frac{\\text{start}}{\\text{goal}} = \\frac{4}{10}$: the game is fair, so your expected money stays \\$4.");
		return a;
	}

	static Art chain()
	{
		double ax = 280;
		double bx = 560;
		double y = 140;
		Art a = new Art(290);
		a.beat("Two states: Sunny and Rainy. Tomorrow depends only on today.");
		a.add((g, p) -> {
			fade(g, p);
			node(g, ax, y, 46, null, alpha(GOLD, 0.3), GOLD, INK);
			node(g, bx, y, 46, null, alpha(BLUE, 0.3), BLUE, INK);
			label(g, "Sunny", ax, y, 17, INK, true, 0);
			label(g, "Rainy", bx, y, 17, INK, true, 0);
		});
		a.beat("Sunny stays sunny with 0.8 and turns rainy with 0.2. Rainy turns sunny with 0.4 and stays rainy with 0.6.");
		a.add((g, p) -> {
			g.setColor(alpha(DIM, p));
			stroke(g, 2.2f);
			java.awt.geom.QuadCurve2D.Double top = new java.awt.geom.QuadCurve2D.Double(ax + 40, y - 26, (ax + bx) / 2, y - 90, bx - 40, y - 26);
			java.awt.geom.QuadCurve2D.Double bot = new java.awt.geom.QuadCurve2D.Double(bx - 40, y + 26, (ax + bx) / 2, y + 90, ax + 40, y + 26);
			g.draw(top);
			g.draw(bot);
			arrow(g, bx - 60, y - 36, bx - 42, y - 27, alpha(DIM, p), 2.2f);
			arrow(g, ax + 60, y + 36, ax + 42, y + 27, alpha(DIM, p), 2.2f);
			g.draw(new java.awt.geom.Arc2D.Double(ax - 100, y - 24, 52, 48, 40, 280, java.awt.geom.Arc2D.OPEN));
			g.draw(new java.awt.geom.Arc2D.Double(bx + 48, y - 24, 52, 48, -140, 280, java.awt.geom.Arc2D.OPEN));
			fade(g, p);
			text(g, "0.2", (ax + bx) / 2, y - 66, 16, INK);
			text(g, "0.4", (ax + bx) / 2, y + 66, 16, INK);
			text(g, "0.8", ax - 120, y, 16, INK);
			text(g, "0.6", bx + 120, y, 16, INK);
		});
		a.beat("Put those in a transition matrix $P = \\mat{0.8,0.2;0.4,0.6}$ (each row adds to 1). Two days ahead is $P^2$.");
		return a;
	}

	static Art stationary()
	{
		double[] sunny = new double[8];
		double s = 0;
		for (int k = 0; k < 8; k++)
		{
			sunny[k] = s;
			s = s * 0.8 + (1 - s) * 0.4;
		}
		Axes ax = new Axes(-0.6, 8, 0, 1.05, 160, 30, 540, 220);
		Art a = new Art(300);
		a.beat("Start on a rainy day (chance of sunny = 0) and step the chain forward a day at a time.");
		a.add((g, p) -> {
			ax.draw(g, "day", "P(sunny)");
			ax.yTicks(g, 0.5, 1);
		});
		a.beat("The chance of sun climbs: 0, 0.4, 0.56, 0.62, ... settling toward $\\frac{2}{3}$.");
		a.add((g, p) -> ax.bars(g, sunny, 0, 0.6, p, alpha(GOLD, 0.75)));
		a.beat("That limit is the **stationary distribution** $\\pi$: it solves $\\pi P = \\pi$. Here $\\pi = (\\frac{2}{3}, \\frac{1}{3})$, wherever you start.");
		a.add((g, p) -> {
			g.setColor(alpha(GOLD, p));
			dashed(g, 1.6f);
			g.draw(new java.awt.geom.Line2D.Double(ax.X(-0.6), ax.Y(2.0 / 3), ax.X(8), ax.Y(2.0 / 3)));
			fade(g, p);
			text(g, "$\\frac{2}{3}$", ax.X(8) + 16, ax.Y(2.0 / 3), 16, GOLD);
		});
		return a;
	}
}
