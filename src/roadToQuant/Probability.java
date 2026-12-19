package roadToQuant;

import static roadToQuant.Stats.nCr;
import static roadToQuant.Stats.pick;
import static roadToQuant.Stats.ri;

import java.awt.Color;
import java.util.Random;

import roadToQuant.Course.Section;
import roadToQuant.Quiz.Task;
import roadToQuant.Stats.Q;

/** Probability and statistics: the most-tested topic in every quant interview. */
final class Probability {

	private Probability()
	{
	}

	static Section build()
	{
		Section s = new Section("prob", "Probability & Stats", "Counting, conditional probability, expected value, distributions, inference.", new Color(74, 222, 128),
				false);
		s.topic("count", "Counting", 0.5, 0)
				.skill("perm", "Arrangements", Probability::perm)
				.skill("comb", "Choosing groups", Probability::comb)
				.skill("letters", "Words with repeats", Probability::letters)
				.skill("stars", "Stars and bars", Probability::stars)
				.formulas("Order matters: $nPr = \\frac{n!}{(n-r)!}$\nOrder doesn't: $\\binom{n}{r} = \\frac{n!}{r!(n-r)!}$\nRepeats: $\\frac{n!}{a! \\, b! \\ldots}$\nn identical items into k boxes: $\\binom{n+k-1}{k-1}$ (each box ≥ 1: $\\binom{n-1}{k-1}$)\nTyped answers can use ! like 10!/(3!7!).");
		s.topic("basic", "Dice, Cards, Coins", 0.5, 1, "count")
				.skill("dice", "Dice", Probability::dice)
				.skill("cards", "Cards", Probability::cards)
				.skill("coins", "Coins", Probability::coins)
				.skill("atleast", "At least one", Probability::atLeast)
				.code("dice-sum-probability")
				.formulas("P(at least one) = 1 − P(none)\nTwo dice: 36 equally likely outcomes; sum 7 is the most likely (6/36).\nA deck: 52 cards, 4 suits of 13, 4 of each rank.\nAnswers can be fractions (5/36) or decimals (0.139).");
		s.topic("cond", "Conditional & Bayes", 0.2, 2, "basic")
				.skill("bayes", "Bayes' rule", Probability::bayes)
				.skill("given", "Given that...", Probability::given)
				.skill("indep", "Independence", Probability::independent)
				.formulas("$P(A | B) = \\frac{P(A \\cap B)}{P(B)}$\nBayes: $P(A | B) = \\frac{P(B | A) P(A)}{P(B)}$\n$P(B) = P(B | A)P(A) + P(B | \\neg A)P(\\neg A)$\nIndependent: $P(A \\cap B) = P(A)P(B)$");
		s.topic("ev", "Expected Value", 0.8, 2, "basic")
				.skill("game", "Games and bets", Probability::game)
				.skill("linear", "Linearity of expectation", Probability::linearity)
				.skill("wait", "Waiting times", Probability::waiting)
				.skill("var", "Variance", Probability::variance)
				.formulas("$E[X] = \\sum x \\, P(X = x)$\n$E[X + Y] = E[X] + E[Y]$ always (even if they're dependent)\nWaiting for something with chance p each try: $E = \\frac{1}{p}$\n$Var(X) = E[X^2] - E[X]^2$, $Var(aX + b) = a^2 Var(X)$\nA fair die: mean 3.5, variance 35/12.");
		s.topic("dist", "Distributions", 0.5, 3, "cond", "ev")
				.skill("binom", "Binomial", Probability::binomial)
				.skill("poisson", "Poisson", Probability::poisson)
				.skill("geom", "Geometric", Probability::geometricDist)
				.skill("cont", "Uniform & exponential", Probability::continuous)
				.code("binomial-pmf")
				.formulas("Binomial: $P(X = k) = \\binom{n}{k} p^k (1-p)^{n-k}$, mean $np$, variance $np(1-p)$\nPoisson: $P(X = k) = \\frac{e^{-\\lambda} \\lambda^k}{k!}$, mean = variance = $\\lambda$\nGeometric: $P(\\text{first success on try } k) = (1-p)^{k-1} p$\nExponential: $P(T > t) = e^{-\\lambda t}$, mean $\\frac{1}{\\lambda}$\nTyped answers can use e^, ! and C-free forms like 10!/(3!7!)*0.5^10.");
		s.topic("normal", "Normal & CLT", 0.25, 4, "dist")
				.skill("z", "z-scores", Probability::zScore)
				.skill("se", "Standard error & CIs", Probability::standardError)
				.skill("clt", "Central limit theorem", Probability::clt)
				.formulas("$z = \\frac{x - \\mu}{\\sigma}$, then $P(X < x) = \\Phi(z)$ (type Phi(1.2) if you like)\n$\\Phi(1) \\approx 0.841$, $\\Phi(1.645) \\approx 0.95$, $\\Phi(1.96) \\approx 0.975$, $\\Phi(2) \\approx 0.977$\nMean of n samples: SD $= \\frac{\\sigma}{\\sqrt{n}}$ (the standard error)\n95% CI: $\\bar{x} \\pm 1.96 \\frac{\\sigma}{\\sqrt{n}}$\nSum of n independent: mean $n\\mu$, SD $\\sigma\\sqrt{n}$");
		s.topic("infer", "Hypothesis Tests", 0.25, 5, "normal")
				.skill("ztest", "z-tests", Probability::zTest)
				.skill("pval", "p-values", Probability::pValue)
				.skill("prop", "Proportions", Probability::proportion)
				.formulas("$z = \\frac{\\bar{x} - \\mu_0}{\\sigma / \\sqrt{n}}$\nTwo-sided p-value: $2(1 - \\Phi(|z|))$\nReject at 5% when $|z| > 1.96$ (two-sided).\nProportion: $SE = \\sqrt{\\frac{\\hat{p}(1-\\hat{p})}{n}}$");
		s.topic("reg", "Regression", 0.75, 4, "dist")
				.skill("fit", "Fitting a line", Probability::fitLine)
				.skill("corr", "Covariance & correlation", Probability::correlation)
				.code("sample-variance", "linear-regression")
				.formulas("$\\text{slope} = \\frac{\\sum (x - \\bar{x})(y - \\bar{y})}{\\sum (x - \\bar{x})^2}$, $\\text{intercept} = \\bar{y} - \\text{slope} \\cdot \\bar{x}$\nSample covariance: divide by $n - 1$\n$r = \\frac{Cov(x, y)}{s_x s_y}$, between −1 and 1");
		s.topic("markov", "Random Walks & Markov", 0.75, 5, "reg", "cond")
				.skill("ruin", "Gambler's ruin", Probability::ruin)
				.skill("stationary", "Long-run behavior", Probability::stationary)
				.skill("steps", "Expected steps", Probability::steps)
				.skill("walk", "Where the walk ends up", Probability::walkPosition)
				.skill("chain", "Transition matrices", Probability::chainSteps)
				.formulas("Fair walk from i, stop at 0 or N: $P(\\text{reach } N) = \\frac{i}{N}$, expected steps $i(N - i)$\nUnfair (win p, lose q): $P = \\frac{1 - (q/p)^i}{1 - (q/p)^N}$\nn fair ±1 steps: $P(\\text{at } k) = \\binom{n}{(n+k)/2} / 2^n$, $E[X_n^2] = n$\nDrift: mean $n(p - q)$, variance $4npq$\nTwo states, A → B with chance a, B → A with chance b: long-run $P(A) = \\frac{b}{a + b}$\nk steps ahead: the matrix power $P^k$. Time to leave a state: $\\frac{1}{\\text{chance of leaving}}$");
		s.topic("mart", "Martingales & Patterns", 0.75, 6, "markov")
				.skill("pattern", "Waiting for a pattern", Probability::patternWait)
				.skill("penney", "Which pattern first?", Probability::penney)
				.skill("wald", "Wald & drift", Probability::wald)
				.formulas("Fair coin, wait for pattern A: add $2^k$ for every k where A's first k letters equal its last k.\nHH: 2 + 4 = 6.  HT: 4.  HHH: 14.  HTH: 10.  A die face twice in a row: 6 + 36 = 42.\nWhich comes first (Conway): $P(A \\text{ first}) = \\frac{BB - BA}{(AA - AB) + (BB - BA)}$, where XY adds $2^{k-1}$ when X's last k letters equal Y's first k.\nWald: $E[X_1 + \\ldots + X_N] = E[N] \\, E[X]$ for a stopping time N.\nWalk with p > q, expected steps to go up a: $\\frac{a}{p - q}$");
		return s;
	}

	// ------------------------------------------------------------------ counting

	static Task perm(Random r)
	{
		int n = ri(r, 5, 12);
		int k = ri(r, 2, Math.min(4, n - 1));
		if (r.nextBoolean())
		{
			Task t = new Task(n + " traders enter a contest. In how many ways can 1st, 2nd" + (k > 2 ? ", 3rd" : "") + (k > 3 ? " and 4th" : "") + " place be awarded?");
			t.add(Quiz.num("Ways =", Stats.nPr(n, k)));
			return t.solution("Order matters: $" + n + " \\cdot " + (n - 1) + (k > 2 ? " \\cdot " + (n - 2) : "") + (k > 3 ? " \\cdot " + (n - 3) : "") + " = " + Stats.nPr(n, k) + "$.");
		}
		int m = ri(r, 4, 8);
		Task t = new Task("In how many ways can " + m + " different books be put in a row on a shelf?");
		t.add(Quiz.num("Ways =", Stats.fact(m)));
		return t.solution("$" + m + "! = " + Stats.fact(m) + "$.");
	}

	static Task comb(Random r)
	{
		if (r.nextBoolean())
		{
			int n = ri(r, 6, 15);
			int k = ri(r, 2, 5);
			Task t = new Task("A desk has " + n + " traders. How many ways are there to pick a team of " + k + "?");
			t.add(Quiz.num("Ways =", nCr(n, k)));
			return t.solution("Order doesn't matter: $\\binom{" + n + "}{" + k + "} = " + nCr(n, k) + "$.");
		}
		int a = ri(r, 4, 8);
		int b = ri(r, 3, 7);
		int k = ri(r, 3, 5);
		int j = ri(r, 1, Math.min(b, k - 1));
		long v = nCr(b, j) * nCr(a, k - j);
		Task t = new Task("A team of " + k + " is picked from " + a + " analysts and " + b + " developers. How many teams have exactly " + j + " developer" + (j == 1 ? "" : "s") + "?");
		t.add(Quiz.num("Teams =", v));
		return t.solution("$\\binom{" + b + "}{" + j + "} \\binom{" + a + "}{" + (k - j) + "} = " + nCr(b, j) + " \\cdot " + nCr(a, k - j) + " = " + v + "$.");
	}

	static Task letters(Random r)
	{
		String w = pick(r, "LEVEL", "BANANA", "COFFEE", "PEPPER", "STATS", "LETTER", "SUCCESS", "BOOKKEEPER", "MISSISSIPPI", "TOMATO", "ALPHA");
		int[] cnt = new int[26];
		for (char c : w.toCharArray())
		{
			cnt[c - 'A']++;
		}
		long v = Stats.fact(Math.min(20, w.length()));
		StringBuilder den = new StringBuilder();
		for (int c : cnt)
		{
			if (c > 1)
			{
				v /= Stats.fact(c);
				den.append(c).append("! \\, ");
			}
		}
		Task t = new Task("How many different arrangements of the letters in **" + w + "** are there?");
		t.add(Quiz.num("Arrangements =", v));
		return t.solution("$\\frac{" + w.length() + "!}{" + den.toString().trim() + "} = " + v + "$ (divide out the swaps of identical letters).");
	}

	static Task stars(Random r)
	{
		int n = ri(r, 4, 12);
		int k = ri(r, 2, 5);
		if (r.nextBoolean())
		{
			Task t = new Task("In how many ways can " + n + " identical bonus shares be split among " + k + " traders (some may get none)?");
			t.add(Quiz.num("Ways =", nCr(n + k - 1, k - 1)));
			return t.solution("Stars and bars: $\\binom{n + k - 1}{k - 1} = \\binom{" + (n + k - 1) + "}{" + (k - 1) + "} = " + nCr(n + k - 1, k - 1) + "$.");
		}
		Task t = new Task("How many solutions does $x_1 + \\ldots + x_{" + k + "} = " + n + "$ have in positive whole numbers (each $x_i \\ge 1$)?");
		t.add(Quiz.num("Solutions =", nCr(n - 1, k - 1)));
		return t.solution("Put " + n + " stars in a row and choose $" + (k - 1) + "$ of the $" + (n - 1) + "$ gaps for bars: $\\binom{" + (n - 1) + "}{" + (k - 1) + "} = " + nCr(n - 1, k - 1) + "$.");
	}

	// ------------------------------------------------------------------ basic probability

	static Task dice(Random r)
	{
		int s = ri(r, 3, 11);
		int ways = 6 - Math.abs(7 - s);
		if (r.nextBoolean())
		{
			Task t = new Task("Roll two fair dice. What's the probability the sum is " + s + "?");
			t.add(Quiz.frac("P =", new Q(ways, 36)));
			return t.solution(ways + " of the 36 outcomes add to " + s + ", so $" + new Q(ways, 36).tex() + "$.");
		}
		int count = 0;
		for (int a = 1; a <= 6; a++)
		{
			for (int b = 1; b <= 6; b++)
			{
				count += a + b >= s ? 1 : 0;
			}
		}
		Task t = new Task("Roll two fair dice. What's the probability the sum is at least " + s + "?");
		t.add(Quiz.frac("P =", new Q(count, 36)));
		return t.solution("Count the pairs with sum ≥ " + s + ": " + count + " of 36, so $" + new Q(count, 36).tex() + "$.");
	}

	static Task cards(Random r)
	{
		switch (r.nextInt(4))
		{
		case 0:
		{
			Task t = new Task("Draw 2 cards from a shuffled deck. What's the probability both are hearts?");
			t.add(Quiz.frac("P =", new Q(13 * 12, 52 * 51)));
			return t.solution("$\\frac{13}{52} \\cdot \\frac{12}{51} = " + new Q(13 * 12, 52 * 51).tex() + "$.");
		}
		case 1:
		{
			Task t = new Task("Draw 2 cards. What's the probability they're a pair (same rank)?");
			t.add(Quiz.frac("P =", new Q(3, 51)));
			return t.solution("Whatever the first card is, 3 of the remaining 51 match it: $\\frac{3}{51} = \\frac{1}{17}$.");
		}
		case 2:
		{
			Q q = Q.of(1).minus(new Q(48 * 47, 52 * 51));
			Task t = new Task("Draw 2 cards. What's the probability at least one is an ace?");
			t.add(Quiz.frac("P =", q));
			return t.solution("$1 - P(\\text{no aces}) = 1 - \\frac{48}{52} \\cdot \\frac{47}{51} = " + q.tex() + "$.");
		}
		default:
		{
			int k = ri(r, 2, 4);
			Q q = Q.of(1);
			for (int i = 0; i < k; i++)
			{
				q = q.times(new Q(4 - i, 52 - i));
			}
			Task t = new Task("Draw " + k + " cards. What's the probability they're all aces?");
			t.add(Quiz.frac("P =", q));
			return t.solution("$\\frac{4}{52} \\cdot \\frac{3}{51}" + (k > 2 ? " \\cdot \\frac{2}{50}" : "") + (k > 3 ? " \\cdot \\frac{1}{49}" : "") + " = " + q.tex() + "$.");
		}
		}
	}

	static Task coins(Random r)
	{
		int n = ri(r, 3, 10);
		int k = ri(r, 0, n);
		Task t = new Task("Flip a fair coin " + n + " times. What's the probability of exactly " + k + " heads?");
		t.add(Quiz.frac("P =", new Q(nCr(n, k), 1L << n)));
		return t.solution("$\\binom{" + n + "}{" + k + "} / 2^{" + n + "} = \\frac{" + nCr(n, k) + "}{" + (1L << n) + "}$" + (Stats.gcd(nCr(n, k), 1L << n) > 1 ? " $= " + new Q(nCr(n, k), 1L << n).tex() + "$" : "") + ".");
	}

	static Task atLeast(Random r)
	{
		int n = ri(r, 2, 6);
		if (r.nextBoolean())
		{
			long six = (long) Math.pow(6, n);
			long five = (long) Math.pow(5, n);
			Task t = new Task("Roll a die " + n + " times. What's the probability of at least one 6?");
			t.add(Quiz.frac("P =", new Q(six - five, six)));
			return t.solution("$1 - \\left(\\frac{5}{6}\\right)^{" + n + "} = " + new Q(six - five, six).tex() + "$.");
		}
		int pct = pick(r, 10, 20, 25, 30, 40, 50);
		double p = pct / 100.0;
		Task t = new Task("Each trade wins with probability " + Stats.num(p) + ", independently. Over " + n + " trades, what's the probability of at least one win?");
		t.add(Quiz.num("P =", 1 - Math.pow(1 - p, n)));
		return t.solution("$1 - (1 - " + Stats.num(p) + ")^{" + n + "} = " + Stats.num(1 - Math.pow(1 - p, n)) + "$.");
	}

	// ------------------------------------------------------------------ conditional

	static Task bayes(Random r)
	{
		double prev = pick(r, 0.01, 0.02, 0.05, 0.1);
		double sens = pick(r, 0.9, 0.95, 0.99);
		double fp = pick(r, 0.02, 0.05, 0.1);
		double num = prev * sens;
		double den = num + (1 - prev) * fp;
		Task t = new Task("A test for a rare condition: " + Stats.num(prev * 100) + "% of people have it. The test catches " + Stats.num(sens * 100) + "% of them, and gives a false positive for "
				+ Stats.num(fp * 100) + "% of healthy people. Someone tests positive. What's the chance they have it?");
		t.add(Quiz.num("$P(\\text{positive}) =$", den));
		t.add(Quiz.num("$P(\\text{has it} | \\text{positive}) =$", num / den));
		return t.solution("$P(+) = " + Stats.num(prev) + " \\cdot " + Stats.num(sens) + " + " + Stats.num(1 - prev) + " \\cdot " + Stats.num(fp) + " = " + Stats.num(den) + "$.\n$P(\\text{has it} | +) = \\frac{" + Stats.num(num) + "}{"
				+ Stats.num(den) + "} \\approx " + Stats.num(num / den) + "$. Low prevalence makes most positives false.");
	}

	static Task given(Random r)
	{
		int s = ri(r, 7, 10);
		String[] what = { "doubles", "at least one 6", "the first die is even" };
		int w = r.nextInt(3);
		int a = 0;
		int both = 0;
		for (int x = 1; x <= 6; x++)
		{
			for (int y = 1; y <= 6; y++)
			{
				if (x + y >= s)
				{
					a++;
					boolean b = w == 0 ? x == y : w == 1 ? x == 6 || y == 6 : x % 2 == 0;
					both += b ? 1 : 0;
				}
			}
		}
		if (r.nextInt(4) == 0)
		{
			Task t = new Task("A family has two children. At least one is a girl. What's the probability both are girls? (Each child is a girl with chance 1/2.)");
			t.add(Quiz.frac("P =", new Q(1, 3)));
			return t.solution("Equally likely: GG, GB, BG, BB. 'At least one girl' leaves GG, GB, BG, and only one of those three is GG: $\\frac{1}{3}$.");
		}
		Task t = new Task("Roll two dice. Given the sum is at least " + s + ", what's the probability of " + what[w] + "?");
		t.add(Quiz.frac("P =", new Q(both, a)));
		return t.solution("Only the " + a + " outcomes with sum ≥ " + s + " are possible now. " + both + " of them have " + what[w] + ": $" + new Q(both, a).tex() + "$.");
	}

	static Task independent(Random r)
	{
		int pa = pick(r, 2, 3, 4, 5, 6) ;
		int pb = pick(r, 2, 3, 4, 5, 6);
		boolean ind = r.nextBoolean();
		Q a = new Q(pa, 10);
		Q b = new Q(pb, 10);
		Q ab = ind ? a.times(b) : a.times(b).plus(new Q(pick(r, 1, 2, -1), 100));
		Task t = new Task("$P(A) = " + Stats.num(a.v()) + "$, $P(B) = " + Stats.num(b.v()) + "$, $P(A \\cap B) = " + Stats.num(ab.v()) + "$.");
		t.add(Quiz.choice("Are A and B independent?", ind ? 0 : 1, "Yes", "No"));
		t.add(Quiz.num("$P(A | B) =$", ab.v() / b.v()));
		return t.solution("Independent means $P(A \\cap B) = P(A)P(B) = " + Stats.num(a.times(b).v()) + "$" + (ind ? ", and it is." : ", but it's " + Stats.num(ab.v()) + ", so no.") + "\n$P(A | B) = \\frac{"
				+ Stats.num(ab.v()) + "}{" + Stats.num(b.v()) + "} = " + Stats.num(ab.v() / b.v()) + "$.");
	}

	// ------------------------------------------------------------------ expected value

	static Task game(Random r)
	{
		if (r.nextBoolean())
		{
			int lose = ri(r, 1, 6);
			Task t = new Task("Roll a die. If it's even you win that many dollars; if it's odd you pay \\$" + lose + ". What's the game worth to you (expected value)?");
			Q ev = new Q(2 + 4 + 6 - 3L * lose, 6);
			t.add(Quiz.frac("EV (\\$) =", ev));
			return t.solution("$\\frac{1}{6}(2 + 4 + 6) - \\frac{3}{6} \\cdot " + lose + " = " + ev.tex() + "$.");
		}
		Task t = new Task("Roll a die and get paid the number showing. You may roll once more if you want (then you must take the second roll). Best strategy: reroll on what? And what's the game worth? (Answer with the highest number you'd reroll.)");
		t.add(Quiz.num("Reroll if you rolled ≤", 3));
		t.add(Quiz.num("Game value =", 4.25));
		return t.solution("A reroll is worth 3.5, so keep 4, 5, 6 and reroll 1 to 3. Value: $\\frac{1}{2} \\cdot 5 + \\frac{1}{2} \\cdot 3.5 = 4.25$.");
	}

	static Task linearity(Random r)
	{
		switch (r.nextInt(3))
		{
		case 0:
		{
			int n = ri(r, 2, 20);
			Task t = new Task("Roll " + n + " dice. What's the expected total?");
			t.add(Quiz.num("E[sum] =", 3.5 * n));
			return t.solution("Each die averages 3.5, and expectations add: $" + n + " \\cdot 3.5 = " + Stats.num(3.5 * n) + "$.");
		}
		case 1:
		{
			int n = ri(r, 5, 40);
			int m = ri(r, 3, 12);
			Task t = new Task(n + " people each pick a whole number from 1 to " + m + " at random. On average, how many pick the number 1?");
			t.add(Quiz.frac("Expected count =", new Q(n, m)));
			return t.solution("Each person picks 1 with chance $\\frac{1}{" + m + "}$; add over people: $\\frac{" + n + "}{" + m + "}$.");
		}
		default:
		{
			int n = ri(r, 3, 30);
			Task t = new Task(n + " traders throw their badges in a box and each takes one back at random. How many expect to get their own badge?");
			t.add(Quiz.num("Expected matches =", 1));
			return t.solution("Each trader matches with chance $\\frac{1}{" + n + "}$, and there are " + n + " of them: $" + n + " \\cdot \\frac{1}{" + n + "} = 1$, whatever n is.");
		}
		}
	}

	static Task waiting(Random r)
	{
		switch (r.nextInt(4))
		{
		case 0:
		{
			int f = ri(r, 4, 20);
			Task t = new Task("Roll a " + f + "-sided die until you see a " + f + ". How many rolls on average?");
			t.add(Quiz.num("E[rolls] =", f));
			return t.solution("Each roll works with chance $\\frac{1}{" + f + "}$, so on average $" + f + "$ rolls.");
		}
		case 1:
		{
			Task t = new Task("Roll two dice at a time until the sum is 7. How many throws on average?");
			t.add(Quiz.num("E[throws] =", 6));
			return t.solution("P(sum = 7) = 6/36 = 1/6, so 6 throws on average.");
		}
		case 2:
		{
			Task t = new Task("Flip a fair coin until you get two heads in a row. How many flips on average?");
			t.add(Quiz.num("E[flips] =", 6));
			return t.solution("Let $E_0$ = expected flips from scratch, $E_1$ = after one head. $E_1 = 1 + \\frac{1}{2} \\cdot 0 + \\frac{1}{2} E_0$ and $E_0 = 1 + \\frac{1}{2} E_1 + \\frac{1}{2} E_0$. Solving gives $E_0 = 6$.");
		}
		default:
		{
			int n = pick(r, 3, 4, 6);
			double h = 0;
			for (int k = 1; k <= n; k++)
			{
				h += 1.0 / k;
			}
			Task t = new Task("Roll a " + n + "-sided die until you've seen every face. How many rolls on average?");
			t.add(Quiz.num("E[rolls] =", n * h));
			return t.solution("After seeing k faces, a new one comes with chance $\\frac{" + n + " - k}{" + n + "}$, which takes $\\frac{" + n + "}{" + n + " - k}$ rolls on average. Add them: $" + n + "(1 + \\frac{1}{2} + \\ldots + \\frac{1}{" + n
					+ "}) = " + Stats.num(n * h) + "$.");
		}
		}
	}

	static Task variance(Random r)
	{
		switch (r.nextInt(3))
		{
		case 0:
		{
			int a = ri(r, 2, 5);
			int b = ri(r, -5, 9);
			Task t = new Task("X is one roll of a fair die. What's $Var(" + a + "X" + Stats.signed(b) + ")$?");
			t.add(Quiz.frac("Variance =", new Q(35L * a * a, 12)));
			return t.solution("$Var(X) = \\frac{35}{12}$ and $Var(aX + b) = a^2 Var(X)$: $" + a * a + " \\cdot \\frac{35}{12} = " + new Q(35L * a * a, 12).tex() + "$. Adding a constant doesn't change spread.");
		}
		case 1:
		{
			int n = ri(r, 10, 100);
			int pct = pick(r, 10, 20, 30, 50);
			double p = pct / 100.0;
			Task t = new Task("X counts wins in " + n + " independent trades, each winning with probability " + Stats.num(p) + ". Find the mean and variance of X.");
			t.add(Quiz.num("mean =", n * p));
			t.add(Quiz.num("variance =", n * p * (1 - p)));
			return t.solution("Binomial: mean $np = " + Stats.num(n * p) + "$, variance $np(1-p) = " + Stats.num(n * p * (1 - p)) + "$.");
		}
		default:
		{
			int a = ri(r, 1, 5);
			int b = a + ri(r, 1, 6);
			Task t = new Task("X is $" + a + "$ or $" + b + "$ with equal chance. Find $E[X]$, $E[X^2]$ and $Var(X)$.");
			t.add(Quiz.frac("$E[X] =$", new Q(a + b, 2)));
			t.add(Quiz.frac("$E[X^2] =$", new Q((long) a * a + (long) b * b, 2)));
			t.add(Quiz.frac("$Var(X) =$", new Q((long) (b - a) * (b - a), 4)));
			return t.solution("$Var = E[X^2] - E[X]^2 = " + new Q((long) a * a + (long) b * b, 2).tex() + " - \\left(" + new Q(a + b, 2).tex() + "\\right)^2 = " + new Q((long) (b - a) * (b - a), 4).tex() + "$.");
		}
		}
	}

	// ------------------------------------------------------------------ distributions

	static Task binomial(Random r)
	{
		int n = ri(r, 4, 10);
		int k = ri(r, 0, n);
		double p = pick(r, 0.1, 0.2, 0.3, 0.5, 0.6);
		double v = nCr(n, k) * Math.pow(p, k) * Math.pow(1 - p, n - k);
		Task t = new Task("X ~ Binomial(n = " + n + ", p = " + Stats.num(p) + "). Find $P(X = " + k + ")$.");
		t.add(Quiz.num("P =", v));
		return t.solution("$\\binom{" + n + "}{" + k + "} (" + Stats.num(p) + ")^{" + k + "} (" + Stats.num(1 - p) + ")^{" + (n - k) + "} = " + nCr(n, k) + " \\cdot \\ldots \\approx " + Stats.num(v) + "$.");
	}

	static Task poisson(Random r)
	{
		int lam = ri(r, 1, 5);
		int k = ri(r, 0, 5);
		double v = Math.exp(-lam) * Math.pow(lam, k) / Stats.fact(k);
		Task t = new Task("Orders arrive at a rate of " + lam + " per minute (Poisson). What's the chance of exactly " + k + " in a minute?");
		t.add(Quiz.num("P =", v));
		return t.solution("$\\frac{e^{-" + lam + "} " + lam + "^{" + k + "}}{" + k + "!} \\approx " + Stats.num(v) + "$.");
	}

	static Task geometricDist(Random r)
	{
		int k = ri(r, 1, 6);
		double p = pick(r, 0.1, 0.2, 0.25, 0.5);
		double v = Math.pow(1 - p, k - 1) * p;
		Task t = new Task("Each call closes a deal with probability " + Stats.num(p) + ". What's the chance the first deal comes on call " + k + "?");
		t.add(Quiz.num("P =", v));
		return t.solution("Miss " + (k - 1) + " times, then hit: $(" + Stats.num(1 - p) + ")^{" + (k - 1) + "} \\cdot " + Stats.num(p) + " \\approx " + Stats.num(v) + "$.");
	}

	static Task continuous(Random r)
	{
		if (r.nextBoolean())
		{
			int a = ri(r, 0, 5);
			int b = a + ri(r, 4, 12);
			int c = ri(r, a + 1, b - 1);
			Task t = new Task("X is uniform on $[" + a + ", " + b + "]$. Find $P(X < " + c + ")$ and $E[X]$.");
			t.add(Quiz.frac("$P(X < " + c + ") =$", new Q(c - a, b - a)));
			t.add(Quiz.frac("$E[X] =$", new Q(a + b, 2)));
			return t.solution("Probability = length fraction: $\\frac{" + c + " - " + a + "}{" + b + " - " + a + "}$. The mean is the midpoint.");
		}
		double lam = pick(r, 0.5, 1.0, 2.0, 0.25);
		double tt = pick(r, 1.0, 2.0, 3.0, 4.0);
		Task t = new Task("A server fails at rate λ = " + Stats.num(lam) + " per year (exponential). What's the chance it lasts more than " + Stats.num(tt) + " years? And its mean lifetime?");
		t.add(Quiz.num("$P(T > " + Stats.num(tt) + ") =$", Math.exp(-lam * tt)));
		t.add(Quiz.num("mean (years) =", 1 / lam));
		return t.solution("$P(T > t) = e^{-\\lambda t} = e^{-" + Stats.num(lam * tt) + "} \\approx " + Stats.num(Math.exp(-lam * tt)) + "$. Mean $= \\frac{1}{\\lambda} = " + Stats.num(1 / lam) + "$.");
	}

	// ------------------------------------------------------------------ normal

	static Task zScore(Random r)
	{
		int mu = 10 * ri(r, 5, 20);
		int sd = pick(r, 5, 10, 15, 20);
		double z = pick(r, -2.0, -1.5, -1.0, -0.5, 0.5, 1.0, 1.5, 2.0, 1.2, -1.2, 0.8);
		double x = mu + z * sd;
		boolean below = r.nextBoolean();
		double p = below ? Stats.phi(z) : 1 - Stats.phi(z);
		Task t = new Task("Daily P&L is normal with mean \\$" + mu + " and SD \\$" + sd + ". What's the chance a day is " + (below ? "below" : "above") + " \\$" + Stats.num(x) + "?");
		t.add(Quiz.num("$z =$", z, 0.005));
		t.add(Quiz.num("P =", p, 0.003));
		t.figure(below ? Plot.normal(Double.NEGATIVE_INFINITY, z) : Plot.normal(z, Double.POSITIVE_INFINITY));
		return t.solution("$z = \\frac{" + Stats.num(x) + " - " + mu + "}{" + sd + "} = " + Stats.num(z) + "$. " + (below ? "$P = \\Phi(" + Stats.num(z) + ")$" : "$P = 1 - \\Phi(" + Stats.num(z) + ")$") + " $\\approx " + Stats.num(p, 4) + "$.");
	}

	static Task standardError(Random r)
	{
		int sd = pick(r, 4, 6, 8, 10, 12, 20);
		int n = pick(r, 16, 25, 36, 64, 100, 144);
		int mean = ri(r, 20, 120);
		double se = sd / Math.sqrt(n);
		Task t = new Task("A sample of " + n + " has mean " + mean + ". The population SD is " + sd + ". Find the standard error and a 95% confidence interval for the mean.");
		t.add(Quiz.num("SE =", se, 0.001));
		t.add(Quiz.num("low end =", mean - 1.96 * se, 0.01));
		t.add(Quiz.num("high end =", mean + 1.96 * se, 0.01));
		return t.solution("$SE = \\frac{" + sd + "}{\\sqrt{" + n + "}} = " + Stats.num(se) + "$. 95% CI: $" + mean + " \\pm 1.96 \\cdot " + Stats.num(se) + " = (" + Stats.num(mean - 1.96 * se, 2) + ", " + Stats.num(mean + 1.96 * se, 2) + ")$.");
	}

	static Task clt(Random r)
	{
		int n = pick(r, 36, 100, 144);
		int over = pick(r, 10, 15, 20);
		double mean = 3.5 * n;
		double sd = Math.sqrt(n * 35.0 / 12);
		double z = over / sd;
		Task t = new Task("Roll " + n + " dice. Using the normal approximation, what's the chance the total is more than " + Stats.num(mean + over) + "?");
		t.add(Quiz.num("mean of the total =", mean));
		t.add(Quiz.num("SD of the total =", sd, 0.01));
		t.add(Quiz.num("P =", 1 - Stats.phi(z), 0.005));
		return t.solution("Mean $" + n + " \\cdot 3.5 = " + Stats.num(mean) + "$; SD $\\sqrt{" + n + " \\cdot \\frac{35}{12}} \\approx " + Stats.num(sd, 2) + "$. $z \\approx " + Stats.num(z, 2) + "$, so $P \\approx " + Stats.num(1 - Stats.phi(z), 3) + "$.");
	}

	// ------------------------------------------------------------------ inference

	static Task zTest(Random r)
	{
		int mu0 = 10 * ri(r, 5, 15);
		int sd = pick(r, 10, 12, 15, 20);
		int n = pick(r, 25, 36, 49, 64, 100);
		double z = pick(r, 0.8, 1.2, 1.5, 1.8, 2.1, 2.5, 3.0, -1.0, -2.2, -2.8);
		double xbar = mu0 + z * sd / Math.sqrt(n);
		Task t = new Task("A strategy claims an average return of " + mu0 + " bps. Over " + n + " trades you see an average of " + Stats.num(xbar, 2) + " bps; the SD per trade is " + sd + " bps. Test at the 5% level (two-sided).");
		t.add(Quiz.num("$z =$", z, 0.01));
		t.add(Quiz.choice("Decision:", Math.abs(z) > 1.96 ? 0 : 1, "Reject the claim", "Don't reject"));
		return t.solution("$z = \\frac{" + Stats.num(xbar, 2) + " - " + mu0 + "}{" + sd + " / \\sqrt{" + n + "}} = " + Stats.num(z, 2) + "$. " + (Math.abs(z) > 1.96 ? "|z| > 1.96, so reject." : "|z| ≤ 1.96, so the data is consistent with the claim."));
	}

	static Task pValue(Random r)
	{
		double z = pick(r, 1.0, 1.5, 1.96, 2.0, 2.5, 3.0, 0.5);
		Task t = new Task("A test statistic comes out at $z = " + Stats.num(z) + "$. What's the two-sided p-value?");
		t.add(Quiz.num("p-value =", 2 * (1 - Stats.phi(z)), 0.003));
		t.figure(Plot.normal(z, Double.POSITIVE_INFINITY).shade(v -> Math.exp(-v * v / 2) / Math.sqrt(2 * Math.PI), -3.6, -z));
		return t.solution("$2(1 - \\Phi(" + Stats.num(z) + ")) \\approx " + Stats.num(2 * (1 - Stats.phi(z)), 4) + "$: the chance of something at least this extreme, either way, if nothing's going on.");
	}

	static Task proportion(Random r)
	{
		int n = pick(r, 100, 200, 400, 500);
		int pct = pick(r, 40, 52, 55, 60, 30);
		double ph = pct / 100.0;
		double se = Math.sqrt(ph * (1 - ph) / n);
		Task t = new Task("Out of " + n + " trades, " + (int) Math.round(ph * n) + " were winners. Give a 95% confidence interval for the true win rate.");
		t.add(Quiz.num("$\\hat{p} =$", ph));
		t.add(Quiz.num("SE =", se, 0.0005));
		t.add(Quiz.num("low end =", ph - 1.96 * se, 0.002));
		t.add(Quiz.num("high end =", ph + 1.96 * se, 0.002));
		return t.solution("$SE = \\sqrt{\\frac{" + Stats.num(ph) + "(1 - " + Stats.num(ph) + ")}{" + n + "}} \\approx " + Stats.num(se) + "$. CI: $" + Stats.num(ph) + " \\pm 1.96 \\cdot " + Stats.num(se) + "$.");
	}

	// ------------------------------------------------------------------ regression

	static Task fitLine(Random r)
	{
		int n = ri(r, 4, 5);
		int[] x = new int[n];
		int[] y = new int[n];
		int m = nzSmall(r);
		int b = ri(r, -3, 5);
		for (int i = 0; i < n; i++)
		{
			x[i] = i + 1;
			y[i] = m * x[i] + b + ri(r, -1, 1);
		}
		Q xb = new Q(sum(x), n);
		Q yb = new Q(sum(y), n);
		Q sxy = Q.of(0);
		Q sxx = Q.of(0);
		for (int i = 0; i < n; i++)
		{
			Q dx = Q.of(x[i]).minus(xb);
			sxy = sxy.plus(dx.times(Q.of(y[i]).minus(yb)));
			sxx = sxx.plus(dx.times(dx));
		}
		Q slope = sxy.div(sxx);
		Q icpt = yb.minus(slope.times(xb));
		Task t = new Task("Fit a least-squares line $y = a + bx$ to the data:\n" + table(x, y));
		t.add(Quiz.frac("$\\bar{x} =$", xb));
		t.add(Quiz.frac("$\\bar{y} =$", yb));
		t.add(Quiz.frac("slope $b =$", slope));
		t.add(Quiz.frac("intercept $a =$", icpt));
		Plot p = new Plot(0, n + 1).fn(v -> icpt.v() + slope.v() * v, new Color(251, 146, 60), null);
		for (int i = 0; i < n; i++)
		{
			p.point(x[i], y[i], null);
		}
		t.figure(p);
		return t.solution("$\\sum (x - \\bar{x})(y - \\bar{y}) = " + sxy.tex() + "$ and $\\sum (x - \\bar{x})^2 = " + sxx.tex() + "$, so $b = " + slope.tex() + "$ and $a = \\bar{y} - b\\bar{x} = " + icpt.tex() + "$.");
	}

	static Task correlation(Random r)
	{
		int n = 4;
		int[] x = new int[n];
		int[] y = new int[n];
		for (int i = 0; i < n; i++)
		{
			x[i] = ri(r, 1, 9);
			y[i] = ri(r, 1, 9);
		}
		if (x[0] == x[1] && x[1] == x[2] && x[2] == x[3])
		{
			x[0]++;
		}
		if (y[0] == y[1] && y[1] == y[2] && y[2] == y[3])
		{
			y[0]++;
		}
		double mx = sum(x) / (double) n;
		double my = sum(y) / (double) n;
		double sxy = 0;
		double sxx = 0;
		double syy = 0;
		for (int i = 0; i < n; i++)
		{
			sxy += (x[i] - mx) * (y[i] - my);
			sxx += (x[i] - mx) * (x[i] - mx);
			syy += (y[i] - my) * (y[i] - my);
		}
		Task t = new Task("Find the sample covariance and the correlation of:\n" + table(x, y));
		t.add(Quiz.num("$Cov(x, y) =$", sxy / (n - 1)));
		t.add(Quiz.num("$r =$", sxy / Math.sqrt(sxx * syy), 0.002));
		return t.solution("$\\bar{x} = " + Stats.num(mx) + "$, $\\bar{y} = " + Stats.num(my) + "$. $\\sum (x - \\bar{x})(y - \\bar{y}) = " + Stats.num(sxy) + "$, so $Cov = \\frac{" + Stats.num(sxy) + "}{3} = " + Stats.num(sxy / 3)
				+ "$.\n$r = \\frac{" + Stats.num(sxy) + "}{\\sqrt{" + Stats.num(sxx) + " \\cdot " + Stats.num(syy) + "}} \\approx " + Stats.num(sxy / Math.sqrt(sxx * syy), 3) + "$.");
	}

	private static int nzSmall(Random r)
	{
		return Stats.nz(r, -3, 4);
	}

	private static int sum(int[] a)
	{
		int s = 0;
		for (int v : a)
		{
			s += v;
		}
		return s;
	}

	/** A little data table as a matrix. */
	static String table(int[] x, int[] y)
	{
		StringBuilder b = new StringBuilder("$\\mat{x");
		for (int v : x)
		{
			b.append(",").append(v);
		}
		b.append(";y");
		for (int v : y)
		{
			b.append(",").append(v);
		}
		return b.append("}$").toString();
	}

	// ------------------------------------------------------------------ random walks

	static Task ruin(Random r)
	{
		int N = ri(r, 4, 12);
		int i = ri(r, 1, N - 1);
		if (r.nextBoolean())
		{
			Task t = new Task("You start with \\$" + i + " and bet \\$1 at a time on fair coin flips. You stop at \\$0 or \\$" + N + ". What's the chance you reach \\$" + N + "?");
			t.add(Quiz.frac("P =", new Q(i, N)));
			return t.solution("A fair game is a martingale: your expected money stays $" + i + "$. So $P \\cdot " + N + " = " + i + "$ and $P = " + new Q(i, N).tex() + "$.");
		}
		Q p = new Q(pick(r, 2, 3), 5);
		Q q = Q.of(1).minus(p);
		double ratio = q.v() / p.v();
		double v = (1 - Math.pow(ratio, i)) / (1 - Math.pow(ratio, N));
		Task t = new Task("Same game, but you win each \\$1 bet with chance " + Stats.num(p.v()) + ". Start at \\$" + i + ", stop at \\$0 or \\$" + N + ". Chance of reaching \\$" + N + "?");
		t.add(Quiz.num("P =", v));
		return t.solution("$\\frac{1 - (q/p)^{" + i + "}}{1 - (q/p)^{" + N + "}}$ with $q/p = " + Stats.num(ratio) + "$: $\\approx " + Stats.num(v) + "$.");
	}

	static Task stationary(Random r)
	{
		Q a = new Q(ri(r, 1, 5), 10);
		Q b = new Q(ri(r, 1, 5), 10);
		Q pa = b.div(a.plus(b));
		Task t = new Task("A market is either calm (A) or volatile (B). Each day: from calm it turns volatile with chance " + Stats.num(a.v()) + "; from volatile it turns calm with chance " + Stats.num(b.v())
				+ ". In the long run, what fraction of days are calm?");
		t.add(Quiz.frac("$P(A) =$", pa));
		return t.solution("In balance, flow out of A equals flow in: $" + Stats.num(a.v()) + " \\pi_A = " + Stats.num(b.v()) + " \\pi_B$ with $\\pi_A + \\pi_B = 1$. So $\\pi_A = \\frac{b}{a + b} = " + pa.tex() + "$.");
	}

	static Task steps(Random r)
	{
		int N = ri(r, 4, 14);
		int i = ri(r, 1, N - 1);
		Task t = new Task("A fair random walk starts at " + i + " and stops when it hits 0 or " + N + ". How many steps does it take on average?");
		t.add(Quiz.num("E[steps] =", (double) i * (N - i)));
		return t.solution("For a fair walk the expected time is $i(N - i) = " + i + " \\cdot " + (N - i) + " = " + i * (N - i) + "$.");
	}

	static Task walkPosition(Random r)
	{
		if (r.nextBoolean())
		{
			int n = 2 * ri(r, 2, 6);
			int k = 2 * ri(r, 0, n / 2 - 1) * (r.nextBoolean() ? 1 : -1);
			long ways = nCr(n, (n + k) / 2);
			Q pr = new Q(ways, 1L << n);
			Task t = new Task("A fair random walk starts at 0 and moves +1 or −1 each step. After " + n + " steps, what's the chance it's at " + k + "? And what's $E[X_{" + n + "}^2]$?");
			t.add(Quiz.frac("P =", pr));
			t.add(Quiz.num("$E[X^2] =$", n));
			return t.solution("To end at " + k + " it needs " + (n + k) / 2 + " up-steps out of " + n + ": $\\binom{" + n + "}{" + (n + k) / 2 + "} / 2^{" + n + "} = " + pr.tex() + "$. Each step adds variance 1, so $E[X_n^2] = n = " + n + "$ (typical distance $\\sqrt{n}$).");
		}
		int n = 10 * ri(r, 1, 20);
		Q p = new Q(pick(r, 11, 12, 13, 14, 15, 16), 20);
		Q q = Q.of(1).minus(p);
		double mean = n * (p.v() - q.v());
		double var = 4.0 * n * p.v() * q.v();
		Task t = new Task("A walk goes up 1 with chance " + Stats.num(p.v()) + " and down 1 otherwise. After " + n + " steps, what are the mean and variance of its position?");
		t.add(Quiz.num("mean =", mean));
		t.add(Quiz.num("variance =", var));
		return t.solution("Each step has mean $p - q = " + Stats.num(p.v() - q.v()) + "$ and variance $1 - (p - q)^2 = 4pq = " + Stats.num(4 * p.v() * q.v()) + "$. Times " + n + ": mean " + Stats.num(mean) + ", variance " + Stats.num(var) + ".");
	}

	static Task chainSteps(Random r)
	{
		Q a = new Q(ri(r, 1, 5), 10);
		Q b = new Q(ri(r, 1, 5), 10);
		Q stay = Q.of(1).minus(a);
		Q two = stay.times(stay).plus(a.times(b));
		if (r.nextBoolean())
		{
			Task t = new Task("A stock's day is up (U) or down (D). After an up day the next is down with chance " + Stats.num(a.v()) + "; after a down day the next is up with chance " + Stats.num(b.v())
					+ ". Today was up. What's the chance the day after tomorrow is up?");
			t.add(Quiz.frac("P =", two));
			return t.solution("Two paths: U → U → U, chance $" + stay.tex() + " \\cdot " + stay.tex() + "$, and U → D → U, chance $" + a.tex() + " \\cdot " + b.tex() + "$. Total $" + two.tex()
					+ "$ (the top-left entry of $P^2$).");
		}
		Task t = new Task("Same chain: from up, it switches to down with chance " + Stats.num(a.v()) + " each day. Starting on an up day, how many days in a row is it up on average (counting today)?");
		t.add(Quiz.frac("E[days] =", Q.of(1).div(a)));
		return t.solution("Each day the run ends with chance " + Stats.num(a.v()) + ", so its length is geometric with mean $\\frac{1}{" + Stats.num(a.v()) + "} = " + Q.of(1).div(a).tex() + "$.");
	}

	/** The expected wait for a pattern over an m-letter alphabet (fair): add m^k for each k where prefix = suffix. */
	static long patternWaitTime(String pat, int m)
	{
		long sum = 0;
		long pw = 1;
		for (int k = 1; k <= pat.length(); k++)
		{
			pw *= m;
			if (pat.substring(0, k).equals(pat.substring(pat.length() - k)))
			{
				sum += pw;
			}
		}
		return sum;
	}

	static Task patternWait(Random r)
	{
		if (r.nextInt(4) == 0)
		{
			int k = ri(r, 2, 3);
			String pat = k == 2 ? "66" : "666";
			long e = patternWaitTime(pat, 6);
			Task t = new Task("You roll a fair die until you get " + (k == 2 ? "two 6s" : "three 6s") + " in a row. How many rolls on average?");
			t.add(Quiz.num("E[rolls] =", e));
			return t.solution("Every prefix of " + pat + " is also a suffix, so $E = " + (k == 2 ? "6 + 36" : "6 + 36 + 216") + " = " + e + "$.");
		}
		String[] pats = { "HH", "HT", "HHH", "HTH", "HHT", "THH", "HTT", "HHHH", "HTHT", "HTHH", "HHTT" };
		String pat = pats[r.nextInt(pats.length)];
		long e = patternWaitTime(pat, 2);
		StringBuilder why = new StringBuilder();
		long pw = 1;
		for (int k = 1; k <= pat.length(); k++)
		{
			pw *= 2;
			if (pat.substring(0, k).equals(pat.substring(pat.length() - k)))
			{
				why.append(why.length() == 0 ? "" : " + ").append(pw);
			}
		}
		Task t = new Task("You flip a fair coin until you see " + pat + " in a row. How many flips on average?");
		t.add(Quiz.num("E[flips] =", e));
		return t.solution("Add $2^k$ for every k where the first k letters of " + pat + " match its last k: " + why + " = " + e + "." + (pat.equals("HT") ? " (HT is faster than HH: after an H, a miss doesn't throw the H away.)" : ""));
	}

	/** Conway's number: adds 2^(k-1) for each k where x's last k letters equal y's first k. */
	static long conway(String x, String y)
	{
		long s = 0;
		for (int k = 1; k <= Math.min(x.length(), y.length()); k++)
		{
			if (x.substring(x.length() - k).equals(y.substring(0, k)))
			{
				s += 1L << (k - 1);
			}
		}
		return s;
	}

	/** P(a appears before b) with a fair coin (neither contains the other). */
	static Q penneyOdds(String a, String b)
	{
		long forA = conway(b, b) - conway(b, a);
		long forB = conway(a, a) - conway(a, b);
		return new Q(forA, forA + forB);
	}

	static Task penney(Random r)
	{
		String[] two = { "HH", "HT", "TH", "TT" };
		String[] three = { "HHH", "HHT", "HTH", "HTT", "THH", "THT", "TTH", "TTT" };
		String a;
		String b;
		if (r.nextBoolean())
		{
			a = two[r.nextInt(4)];
			do
			{
				b = two[r.nextInt(4)];
			}
			while (b.equals(a));
		}
		else
		{
			a = three[r.nextInt(8)];
			do
			{
				b = three[r.nextInt(8)];
			}
			while (b.equals(a));
		}
		Q pa = penneyOdds(a, b);
		Task t = new Task("Flip a fair coin until " + a + " or " + b + " shows up. What's the chance " + a + " comes first?");
		t.add(Quiz.frac("P(" + a + " first) =", pa));
		return t.solution("Conway's numbers: AA = " + conway(a, a) + ", AB = " + conway(a, b) + ", BB = " + conway(b, b) + ", BA = " + conway(b, a) + ". $P(A \\text{ first}) = \\frac{" + (conway(b, b) - conway(b, a)) + "}{"
				+ (conway(a, a) - conway(a, b)) + " + " + (conway(b, b) - conway(b, a)) + "} = " + pa.tex() + "$." + (pa.v() != 0.5 ? "" : " Even odds here."));
	}

	static Task wald(Random r)
	{
		switch (r.nextInt(3))
		{
		case 0:
		{
			int face = ri(r, 1, 6);
			Task t = new Task("You roll a fair die until the first " + face + ". What's the expected sum of all the rolls, including the " + face + "?");
			t.add(Quiz.num("E[sum] =", 21));
			return t.solution("Wald: $E[\\text{sum}] = E[N] \\cdot E[\\text{roll}] = 6 \\cdot 3.5 = 21$. (Conditioning works too: 5 non-" + face + " rolls on average, each averaging $\\frac{21 - " + face + "}{5}$, plus the " + face + ".)");
		}
		case 1:
		{
			Q p = new Q(pick(r, 11, 12, 13, 14, 15, 16, 17, 18), 20);
			Q q = Q.of(1).minus(p);
			int a = ri(r, 2, 20);
			Q e = Q.of(a).div(p.minus(q));
			Task t = new Task("A walk goes up 1 with chance " + Stats.num(p.v()) + " and down 1 otherwise, starting at 0. On average, how many steps until it first reaches +" + a + "?");
			t.add(Quiz.frac("E[steps] =", e));
			return t.solution("$X_n - n(p - q)$ is a martingale, so at the stopping time $" + a + " = E[T](p - q)$ and $E[T] = \\frac{" + a + "}{" + Stats.num(p.v() - q.v()) + "} = " + e.tex() + "$.");
		}
		default:
		{
			int a = ri(r, 1, 9);
			int b = ri(r, 1, 9);
			Task t = new Task("A fair ±1 walk starts at 0 and stops at +" + a + " or −" + b + ". What's the chance it ends at +" + a + ", and how many steps on average?");
			t.add(Quiz.frac("P(+" + a + ") =", new Q(b, a + b)));
			t.add(Quiz.num("E[steps] =", a * b));
			return t.solution("Optional stopping: $E[X_T] = 0$, so $" + a + "P - " + b + "(1 - P) = 0$ and $P = " + new Q(b, a + b).tex() + "$. $X_n^2 - n$ is a martingale too: $E[T] = E[X_T^2] = " + a + " \\cdot " + b + " = " + a * b + "$.");
		}
		}
	}
}
