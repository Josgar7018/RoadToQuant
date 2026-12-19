package roadToQuant;

import static roadToQuant.Stats.pick;
import static roadToQuant.Stats.ri;

import java.awt.Color;
import java.util.Random;

import roadToQuant.Course.Section;
import roadToQuant.Quiz.Task;

/**
 * Mental arithmetic, the way trading firms test it: a 60-second round per skill, typed answers that move on by
 * themselves the moment they're right. Each skill has a target to hit (that's 100% mastery).
 */
final class QuickMaths {

	private QuickMaths()
	{
	}

	static Section build()
	{
		Section s = new Section("quick", "Quick Maths", "Mental math under a clock, like the trading-firm tests.", new Color(250, 204, 21), false);
		s.topic("add", "Adding", 0.5, 0)
				.speed("2d", "2-digit + 2-digit", 25, r -> add(r, 10, 99, 10, 99))
				.speed("3d2d", "3-digit + 2-digit", 18, r -> add(r, 100, 999, 10, 99))
				.speed("3d3d", "3-digit + 3-digit", 14, r -> add(r, 100, 999, 100, 999))
				.formulas("Add left to right: 47 + 38 = 77 + 8 = 85.\nRound and fix: 296 + 148 = 300 + 148 − 4 = 444.");
		s.topic("sub", "Subtracting", 0.22, 1, "add")
				.speed("2d", "2-digit − 2-digit", 22, r -> sub(r, 10, 99, 10, 99))
				.speed("3d2d", "3-digit − 2-digit", 16, r -> sub(r, 100, 999, 10, 99))
				.speed("3d3d", "3-digit − 3-digit", 12, r -> sub(r, 100, 999, 100, 999))
				.formulas("Count up: 503 − 278: 278 → 300 is 22, 300 → 503 is 203, total 225.\nRound: 412 − 199 = 412 − 200 + 1.");
		s.topic("tables", "Times Tables", 0.78, 1, "add")
				.speed("12", "Tables to 12 × 12", 30, r -> mul(r, 2, 12, 2, 12))
				.speed("sq", "Squares 1 to 25", 20, r -> {
					int a = ri(r, 2, 25);
					return Quiz.quick(a + "²", a * a);
				})
				.speed("2d1d", "2-digit × 1-digit", 16, r -> mul(r, 12, 99, 3, 9))
				.formulas("Split: 47 × 6 = 40 × 6 + 7 × 6 = 282.\n(a + b)² = a² + 2ab + b²: 23² = 400 + 120 + 9 = 529.");
		s.topic("div", "Dividing", 0.5, 2, "sub", "tables")
				.speed("1d", "÷ by 1 digit", 20, r -> {
					int b = ri(r, 2, 9);
					int q = ri(r, 2, 40);
					return Quiz.quick(b * q + " ÷ " + b, q);
				})
				.speed("2d", "÷ by 2 digits", 12, r -> {
					int b = ri(r, 11, 25);
					int q = ri(r, 3, 30);
					return Quiz.quick(b * q + " ÷ " + b, q);
				})
				.speed("half", "Halving & quartering", 20, r -> {
					int d = pick(r, 2, 4, 8);
					int q = ri(r, 11, 99);
					return Quiz.quick(q * d + " ÷ " + d, q);
				})
				.formulas("÷ 4 = halve twice. ÷ 8 = halve three times.\nCheck: 432 ÷ 18 = 24 because 24 × 18 = 432.");
		s.topic("mul2", "Big Multiplying", 0.82, 3, "div")
				.speed("2d2d", "2-digit × 2-digit", 8, r -> mul(r, 11, 99, 11, 99))
				.speed("tricks", "× 5, 11, 25, 99", 16, r -> {
					int m = pick(r, 5, 11, 25, 99);
					int a = ri(r, 12, 98);
					return Quiz.quick(a + " × " + m, a * m);
				})
				.speed("near", "Near 100", 10, r -> {
					int a = ri(r, 91, 109);
					int b = ri(r, 91, 109);
					return Quiz.quick(a + " × " + b, a * b);
				})
				.formulas("× 5 = × 10 ÷ 2.  × 25 = × 100 ÷ 4.  × 99 = × 100 − itself.\n× 11 for ab: a, a+b, b (carry if 10+).\nNear 100: 97 × 94 = (97 − 6) | 3 × 6 → 9118.");
		s.topic("frac", "Fractions", 0.18, 3, "div")
				.speed("dec", "Fraction → decimal", 16, r -> {
					int[][] f = { { 1, 2 }, { 1, 4 }, { 3, 4 }, { 1, 5 }, { 2, 5 }, { 3, 5 }, { 4, 5 }, { 1, 8 }, { 3, 8 }, { 5, 8 }, { 7, 8 }, { 1, 16 },
							{ 3, 16 }, { 1, 20 }, { 3, 20 }, { 1, 25 }, { 1, 40 }, { 1, 3 }, { 2, 3 }, { 1, 6 }, { 5, 6 }, { 1, 9 }, { 1, 12 } };
					int[] p = f[r.nextInt(f.length)];
					Task t = Quiz.quick(p[0] + "/" + p[1] + " as a decimal", p[0] / (double) p[1]);
					t.blanks.get(0).tol = p[1] % 3 == 0 ? 0.0006 : 0;
					return t;
				})
				.speed("add", "Add fractions", 10, r -> {
					int b = pick(r, 2, 3, 4, 5, 6, 8);
					int d = pick(r, 2, 3, 4, 6, 8, 12);
					int a = ri(r, 1, b - 1);
					int c = ri(r, 1, d - 1);
					Stats.Q q = new Stats.Q(a, b).plus(new Stats.Q(c, d));
					return Quiz.quick(a + "/" + b + " + " + c + "/" + d, q.v());
				})
				.speed("of", "Fraction of a number", 15, r -> {
					int b = pick(r, 3, 4, 5, 6, 8);
					int a = ri(r, 1, b - 1);
					int n = b * ri(r, 3, 30);
					return Quiz.quick(a + "/" + b + " of " + n, a * n / b);
				})
				.formulas("Know these cold: 1/8 = 0.125, 3/8 = 0.375, 5/8 = 0.625, 7/8 = 0.875, 1/16 = 0.0625, 1/3 ≈ 0.333, 1/6 ≈ 0.167.\nType answers as decimals or fractions: 7/12 and 0.5833 both count.");
		s.topic("dec", "Decimals", 0.5, 4, "frac", "mul2")
				.speed("mul", "Decimal × whole", 12, r -> {
					double a = pick(r, 0.5, 0.25, 0.75, 1.5, 2.5, 0.2, 0.4, 0.6, 1.2, 0.05);
					int n = 4 * ri(r, 2, 40);
					return Quiz.quick(Stats.num(a) + " × " + n, a * n);
				})
				.speed("add", "Decimal + and −", 14, r -> {
					double a = ri(r, 10, 999) / 10.0;
					double b = ri(r, 10, 999) / 100.0;
					boolean plus = r.nextBoolean();
					return Quiz.quick(Stats.num(a) + (plus ? " + " : " − ") + Stats.num(b), Math.round((plus ? a + b : a - b) * 100) / 100.0);
				})
				.speed("div", "Decimal ÷", 10, r -> {
					double q = ri(r, 2, 60) / 10.0;
					int b = pick(r, 2, 4, 5, 8);
					return Quiz.quick(Stats.num(q * b) + " ÷ " + b, q);
				})
				.formulas("Move the point: 0.6 × 45 = 6 × 45 ÷ 10 = 27.\nLine the points up for + and −.");
		s.topic("pct", "Percents & Powers", 0.5, 5, "dec")
				.speed("of", "Percent of a number", 15, r -> {
					int p = pick(r, 5, 10, 12, 15, 20, 25, 30, 40, 60, 75, 120, 150);
					int n = 20 * ri(r, 1, 30);
					return Quiz.quick(p + "% of " + n, p * n / 100.0);
				})
				.speed("chg", "Percent change", 10, r -> {
					int a = 10 * ri(r, 2, 40);
					int p = pick(r, -50, -40, -25, -20, -10, -5, 5, 10, 20, 25, 50, 100);
					int b = a + a * p / 100;
					Task t = Quiz.quick(a + " → " + b + "   % change?", p);
					t.blanks.get(0).unit = "%";
					return t;
				})
				.speed("pow", "Powers", 14, r -> {
					int b = pick(r, 2, 2, 2, 3, 5, 10);
					int e = b == 2 ? ri(r, 3, 16) : b == 3 ? ri(r, 2, 7) : b == 5 ? ri(r, 2, 5) : ri(r, 2, 6);
					return Quiz.quick(b + "^" + e, Math.pow(b, e));
				})
				.formulas("x% of y = y% of x: 16% of 25 = 25% of 16 = 4.\n% change = (new − old) / old × 100.\n2^10 = 1024 ≈ 1000.");
		return s;
	}

	static Task add(Random r, int a0, int a1, int b0, int b1)
	{
		int a = ri(r, a0, a1);
		int b = ri(r, b0, b1);
		return Quiz.quick(a + " + " + b, a + b);
	}

	static Task sub(Random r, int a0, int a1, int b0, int b1)
	{
		int a = ri(r, a0, a1);
		int b = ri(r, b0, b1);
		if (b > a)
		{
			int t = a;
			a = b;
			b = t;
		}
		return Quiz.quick(a + " − " + b, a - b);
	}

	static Task mul(Random r, int a0, int a1, int b0, int b1)
	{
		int a = ri(r, a0, a1);
		int b = ri(r, b0, b1);
		return Quiz.quick(a + " × " + b, a * b);
	}

	// ------------------------------------------------------------------ arcade modes

	/** Zetamac's default settings: + and − with 2-100, × and ÷ with 2-12 by 2-100. */
	static Task zetamac(Random r)
	{
		switch (r.nextInt(4))
		{
		case 0:
			return add(r, 2, 100, 2, 100);
		case 1:
		{
			int a = ri(r, 2, 100);
			int b = ri(r, 2, 100);
			return Quiz.quick((a + b) + " − " + a, b);
		}
		case 2:
			return mul(r, 2, 12, 2, 100);
		default:
		{
			int a = ri(r, 2, 12);
			int b = ri(r, 2, 100);
			return Quiz.quick((a * b) + " ÷ " + a, b);
		}
		}
	}

	/** The harder mixed test (80 questions in 8 minutes): decimals, fractions, percents, bigger products. */
	static Task trader(Random r)
	{
		switch (r.nextInt(8))
		{
		case 0:
			return mul(r, 11, 99, 11, 99);
		case 1:
		{
			double a = ri(r, 11, 99) / 10.0;
			int b = ri(r, 3, 9);
			return Quiz.quick(Stats.num(a) + " × " + b, Math.round(a * b * 10) / 10.0);
		}
		case 2:
		{
			int p = pick(r, 5, 15, 35, 45, 12, 18, 65);
			int n = 20 * ri(r, 2, 40);
			return Quiz.quick(p + "% of " + n, p * n / 100.0);
		}
		case 3:
		{
			int b = pick(r, 4, 8, 5, 6, 3);
			int d = pick(r, 4, 8, 5, 6, 3, 2);
			int a = ri(r, 1, b - 1);
			int c = ri(r, 1, d - 1);
			Stats.Q q = new Stats.Q(a, b).plus(new Stats.Q(c, d));
			Task t = Quiz.quick(a + "/" + b + " + " + c + "/" + d, q.v());
			return t;
		}
		case 4:
		{
			int a = ri(r, 101, 999);
			int b = ri(r, 101, 999);
			return Quiz.quick(Math.max(a, b) + " − " + Math.min(a, b), Math.abs(a - b));
		}
		case 5:
		{
			int b = ri(r, 12, 19);
			int q = ri(r, 12, 60);
			return Quiz.quick(b * q + " ÷ " + b, q);
		}
		case 6:
		{
			double a = ri(r, 101, 999) / 100.0;
			double b = ri(r, 101, 999) / 100.0;
			return Quiz.quick(Stats.num(a) + " + " + Stats.num(b), Math.round((a + b) * 100) / 100.0);
		}
		default:
		{
			int a = ri(r, 13, 40);
			return Quiz.quick(a + "²", a * a);
		}
		}
	}
}
