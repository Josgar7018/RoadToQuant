package roadToQuant;

import static roadToQuant.Stats.nCr;
import static roadToQuant.Stats.nz;
import static roadToQuant.Stats.pick;
import static roadToQuant.Stats.ri;

import java.awt.Color;
import java.math.BigInteger;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import java.util.TreeSet;

import roadToQuant.Course.Section;
import roadToQuant.Quiz.Task;

/**
 * Discrete math the way CS and quant interviews use it: logic, sets, induction, number theory, recurrences,
 * counting, graphs, relations and running times. Ties to Blind 75 problems are pointed out where they show up.
 */
final class Discrete {

	private Discrete()
	{
	}

	static Section build()
	{
		Section s = new Section("discrete", "Discrete Math", "Logic, proofs, number theory, recurrences, counting, graphs.", new Color(34, 211, 238), false);
		s.topic("logic", "Logic", 0.5, 0)
				.skill("eval", "Truth values", Discrete::truthValue)
				.skill("count", "Truth tables", Discrete::truthTable)
				.skill("equiv", "Equivalences", Discrete::equivalence)
				.skill("quant", "Quantifiers", Discrete::quantifiers)
				.formulas("$p \\to q$ is false only when p is true and q is false.\nDe Morgan: $\\lnot(p \\land q) \\equiv \\lnot p \\lor \\lnot q$, $\\lnot(p \\lor q) \\equiv \\lnot p \\land \\lnot q$\n$p \\to q \\equiv \\lnot p \\lor q \\equiv \\lnot q \\to \\lnot p$ (contrapositive)\n$\\lnot \\forall x \\, P(x) \\equiv \\exists x \\, \\lnot P(x)$\nn variables: $2^n$ rows.");
		s.topic("sets", "Sets & Functions", 0.22, 1, "logic")
				.skill("ops", "Set operations", Discrete::setOps)
				.skill("ie", "Inclusion-exclusion", Discrete::inclusionExclusion)
				.skill("power", "Subsets", Discrete::subsets)
				.skill("func", "Counting functions", Discrete::functions)
				.formulas("$|A \\cup B| = |A| + |B| - |A \\cap B|$\n$|A \\cup B \\cup C| = \\sum|A| - \\sum|A \\cap B| + |A \\cap B \\cap C|$\n$|P(A)| = 2^{|A|}$\nFunctions from an m-set to an n-set: $n^m$; one-to-one: $\\frac{n!}{(n-m)!}$\nOnto: $\\sum_{k=0}^{n} (-1)^k \\binom{n}{k}(n-k)^m$\nType sets as 1, 3, 5.");
		s.topic("proofs", "Proofs & Induction", 0.78, 1, "logic")
				.skill("closed", "Closed forms", Discrete::closedForm)
				.skill("step", "The inductive step", Discrete::inductiveStep)
				.skill("method", "Which proof method?", Discrete::proofMethod)
				.formulas("Induction: prove P(1), then P(n) ⇒ P(n + 1).\nContrapositive: to show p → q, show ¬q → ¬p.\nContradiction: assume it's false and reach something impossible.\nOne counterexample disproves a 'for all'.\n$\\sum_{i=1}^{n} i = \\frac{n(n+1)}{2}$,  $\\sum_{i=1}^{n} i^3 = \\left(\\frac{n(n+1)}{2}\\right)^2$");
		s.topic("nt", "Number Theory", 0.22, 2, "sets")
				.skill("gcd", "GCD & LCM", Discrete::gcdLcm)
				.skill("mod", "Modular arithmetic", Discrete::modular)
				.skill("inv", "Modular inverses", Discrete::inverse)
				.skill("div", "Divisors & primes", Discrete::divisors)
				.skill("base", "Binary & bases", Discrete::bases)
				.code("gcd-euclid", "mod-pow", "count-primes")
				.formulas("Euclid: $\\gcd(a, b) = \\gcd(b, a \\bmod b)$; $\\text{lcm} = \\frac{ab}{\\gcd}$\n$a \\equiv b \\pmod m$ means m divides a − b.\nFermat: $a^{p-1} \\equiv 1 \\pmod p$ for prime p not dividing a.\n$n = p_1^{e_1} \\cdots p_k^{e_k}$ has $(e_1 + 1) \\cdots (e_k + 1)$ divisors.\nBinary $1011 = 8 + 2 + 1 = 11$.");
		s.topic("rec", "Recurrences", 0.78, 2, "proofs")
				.skill("linear", "Linear recurrences", Discrete::linearRecurrence)
				.skill("count", "Counting with recurrences", Discrete::countingRecurrence)
				.skill("master", "Divide and conquer", Discrete::masterTheorem)
				.formulas("$a_n = c_1 a_{n-1} + c_2 a_{n-2}$: roots of $r^2 = c_1 r + c_2$ give $a_n = A r_1^n + B r_2^n$\nTowers of Hanoi: $2^n - 1$ moves.\nStairs with 1 or 2 steps / bit strings with no 11: Fibonacci.\nMaster theorem $T(n) = aT(n/b) + n^d$: compare $a$ with $b^d$.");
		s.topic("comb", "Combinatorics", 0.5, 3, "nt", "rec")
				.skill("pigeon", "Pigeonhole", Discrete::pigeonhole)
				.skill("ie", "Counting with exclusions", Discrete::divisibleCount)
				.skill("derange", "Derangements", Discrete::derangements)
				.skill("catalan", "Catalan numbers", Discrete::catalan)
				.skill("binom", "Binomial theorem", Discrete::binomialTheorem)
				.code("catalan-number")
				.formulas("Pigeonhole: n + 1 objects in n boxes ⇒ some box has 2.\nDerangements: $D_n = (n-1)(D_{n-1} + D_{n-2})$, $D_1 = 0$, $D_2 = 1$; $D_n \\approx n!/e$\nCatalan: $C_n = \\frac{1}{n+1}\\binom{2n}{n}$: 1, 1, 2, 5, 14, 42, 132 …\n$(x + y)^n = \\sum_{k} \\binom{n}{k} x^k y^{n-k}$");
		s.topic("graphs", "Graphs & Trees", 0.25, 4, "comb")
				.skill("degree", "Degrees & edges", Discrete::degrees)
				.skill("trees", "Trees", Discrete::trees)
				.skill("euler", "Euler paths & coloring", Discrete::euler)
				.skill("paths", "Lattice paths", Discrete::latticePaths)
				.formulas("Handshake: $\\sum \\text{deg}(v) = 2|E|$\n$K_n$ has $\\binom{n}{2}$ edges. A tree on n vertices has n − 1 edges.\nLabeled trees on n vertices: $n^{n-2}$ (Cayley)\nEuler circuit: every degree even. Euler path: 0 or 2 odd degrees.\nGrid paths right/down, m × n moves: $\\binom{m+n}{n}$");
		s.topic("rel", "Relations", 0.75, 4, "comb")
				.skill("props", "Properties", Discrete::relationProperties)
				.skill("count", "Counting relations", Discrete::countRelations)
				.formulas("Reflexive: (a, a) for every a. Symmetric: (a, b) ⇒ (b, a).\nTransitive: (a, b) and (b, c) ⇒ (a, c).\nEquivalence = reflexive + symmetric + transitive.\nOn an n-set: $2^{n^2}$ relations, $2^{n^2 - n}$ reflexive, $2^{n(n+1)/2}$ symmetric.");
		s.topic("algo", "Algorithms & Complexity", 0.5, 5, "graphs", "rel")
				.skill("loops", "Big-O of loops", Discrete::loops)
				.skill("growth", "Growth rates", Discrete::growth)
				.skill("bits", "Logs & bits", Discrete::logs)
				.formulas("Nested loops multiply; loops in a row add.\nHalving each time: $O(\\log n)$ steps.\n$1 < \\log n < \\sqrt{n} < n < n\\log n < n^2 < 2^n < n!$\nBits in n: $\\lfloor \\log_2 n \\rfloor + 1$. Binary search: at most $\\lfloor \\log_2 n \\rfloor + 1$ checks.");
		return s;
	}

	// ------------------------------------------------------------------ logic

	/** A small formula over p, q, r: tex for display and an evaluator. */
	private static final class F {
		final String tex;
		final java.util.function.Predicate<boolean[]> eval;
		final boolean compound;

		F(String tex, java.util.function.Predicate<boolean[]> eval, boolean compound)
		{
			this.tex = tex;
			this.eval = eval;
			this.compound = compound;
		}

		String wrapped()
		{
			return compound ? "(" + tex + ")" : tex;
		}
	}

	private static F formula(Random r, int depth, int vars)
	{
		if (depth == 0 || r.nextInt(4) == 0 && depth < 2)
		{
			int v = r.nextInt(vars);
			String name = String.valueOf((char) ('p' + v));
			if (r.nextInt(4) == 0)
			{
				return new F("\\lnot " + name, a -> !a[v], false);
			}
			return new F(name, a -> a[v], false);
		}
		F x = formula(r, depth - 1, vars);
		F y = formula(r, depth - 1, vars);
		switch (r.nextInt(5))
		{
		case 0:
			return new F(x.wrapped() + " \\land " + y.wrapped(), a -> x.eval.test(a) && y.eval.test(a), true);
		case 1:
			return new F(x.wrapped() + " \\lor " + y.wrapped(), a -> x.eval.test(a) || y.eval.test(a), true);
		case 2:
			return new F(x.wrapped() + " \\to " + y.wrapped(), a -> !x.eval.test(a) || y.eval.test(a), true);
		case 3:
			return new F(x.wrapped() + " \\leftrightarrow " + y.wrapped(), a -> x.eval.test(a) == y.eval.test(a), true);
		default:
			return new F("\\lnot " + x.wrapped(), a -> !x.eval.test(a), false);
		}
	}

	static Task truthValue(Random r)
	{
		F f = formula(r, 2, 3);
		boolean[] a = { r.nextBoolean(), r.nextBoolean(), r.nextBoolean() };
		boolean v = f.eval.test(a);
		String as = "p = " + tf(a[0]) + ", q = " + tf(a[1]) + ", r = " + tf(a[2]);
		Task t = new Task("With " + as + ", is $" + f.tex + "$ true or false?");
		t.add(Quiz.choice("", v ? 0 : 1, "True", "False"));
		return t.solution("Work from the inside out with " + as + ". Remember $x \\to y$ is false only when x is true and y is false. The formula is **" + (v ? "true" : "false") + "**.");
	}

	private static String tf(boolean b)
	{
		return b ? "T" : "F";
	}

	static Task truthTable(Random r)
	{
		F f = formula(r, 2, 3);
		int count = 0;
		for (int m = 0; m < 8; m++)
		{
			boolean[] a = { (m & 4) != 0, (m & 2) != 0, (m & 1) != 0 };
			count += f.eval.test(a) ? 1 : 0;
		}
		Task t = new Task("In the truth table of $" + f.tex + "$ (variables p, q, r), how many of the 8 rows are true? And what kind of formula is it?");
		t.add(Quiz.num("true rows =", count));
		t.add(Quiz.choice("It's a", count == 8 ? 0 : count == 0 ? 1 : 2, "Tautology (always true)", "Contradiction (never true)", "Neither"));
		return t.solution(count + " of 8 rows are true, so it's " + (count == 8 ? "a tautology." : count == 0 ? "a contradiction." : "neither: it depends on the values (a contingency)."));
	}

	static Task equivalence(Random r)
	{
		String[][] qs = { { "\\lnot(p \\land q)", "\\lnot p \\lor \\lnot q", "\\lnot p \\land \\lnot q", "p \\lor q", "\\lnot p \\to q", "De Morgan: flip ∧ to ∨ and negate both." },
				{ "\\lnot(p \\lor q)", "\\lnot p \\land \\lnot q", "\\lnot p \\lor \\lnot q", "p \\land q", "p \\to \\lnot q", "De Morgan: flip ∨ to ∧ and negate both." },
				{ "p \\to q", "\\lnot p \\lor q", "p \\lor \\lnot q", "q \\to p", "\\lnot p \\to \\lnot q", "$p \\to q$ fails only when p is true and q false, which is exactly when $\\lnot p \\lor q$ fails." },
				{ "p \\to q", "\\lnot q \\to \\lnot p", "q \\to p", "\\lnot p \\to \\lnot q", "p \\land \\lnot q", "The contrapositive is equivalent. The converse ($q \\to p$) and inverse aren't." },
				{ "\\lnot(p \\to q)", "p \\land \\lnot q", "\\lnot p \\land q", "\\lnot p \\to \\lnot q", "\\lnot p \\lor q", "$p \\to q \\equiv \\lnot p \\lor q$; negate with De Morgan: $p \\land \\lnot q$." },
				{ "p \\leftrightarrow q", "(p \\to q) \\land (q \\to p)", "(p \\to q) \\lor (q \\to p)", "p \\land q", "\\lnot p \\leftrightarrow q", "If and only if means both directions." },
				{ "p \\land (q \\lor r)", "(p \\land q) \\lor (p \\land r)", "(p \\lor q) \\land r", "(p \\land q) \\lor r", "p \\lor (q \\land r)", "∧ distributes over ∨, like multiplication over addition." } };
		String[] q = qs[r.nextInt(qs.length)];
		Task t = Quiz.mc(r, "Which is equivalent to $" + q[0] + "$?", "$" + q[1] + "$", "$" + q[2] + "$", "$" + q[3] + "$", "$" + q[4] + "$");
		return t.solution(q[5]);
	}

	static Task quantifiers(Random r)
	{
		String[][] qs = { { "\\forall x \\, P(x)", "\\exists x \\, \\lnot P(x)", "\\forall x \\, \\lnot P(x)", "\\lnot \\exists x \\, P(x)" },
				{ "\\exists x \\, P(x)", "\\forall x \\, \\lnot P(x)", "\\exists x \\, \\lnot P(x)", "\\lnot \\forall x \\, P(x)" },
				{ "\\forall x \\, \\exists y \\, P(x, y)", "\\exists x \\, \\forall y \\, \\lnot P(x, y)", "\\forall x \\, \\exists y \\, \\lnot P(x, y)", "\\exists y \\, \\forall x \\, \\lnot P(x, y)" },
				{ "\\exists x \\, \\forall y \\, P(x, y)", "\\forall x \\, \\exists y \\, \\lnot P(x, y)", "\\exists x \\, \\exists y \\, \\lnot P(x, y)", "\\forall x \\, \\forall y \\, \\lnot P(x, y)" },
				{ "\\forall x \\, (P(x) \\to Q(x))", "\\exists x \\, (P(x) \\land \\lnot Q(x))", "\\forall x \\, (P(x) \\land \\lnot Q(x))", "\\exists x \\, (\\lnot P(x) \\to Q(x))" } };
		String[] q = qs[r.nextInt(qs.length)];
		Task t = Quiz.mc(r, "What's the negation of $" + q[0] + "$?", "$" + q[1] + "$", "$" + q[2] + "$", "$" + q[3] + "$");
		return t.solution("Push the ¬ inward: every ∀ becomes ∃, every ∃ becomes ∀, and the statement at the end gets negated. Answer: $" + q[1] + "$.");
	}

	// ------------------------------------------------------------------ sets

	private static TreeSet<Integer> randSet(Random r, int n, int max)
	{
		TreeSet<Integer> s = new TreeSet<>();
		while (s.size() < n)
		{
			s.add(ri(r, 1, max));
		}
		return s;
	}

	private static String setTex(java.util.Set<Integer> s)
	{
		StringBuilder b = new StringBuilder("\\{");
		int k = 0;
		for (int v : s)
		{
			b.append(k++ == 0 ? "" : ", ").append(v);
		}
		return b.append("\\}").toString();
	}

	private static double[] arr(java.util.Set<Integer> s)
	{
		double[] o = new double[s.size()];
		int k = 0;
		for (int v : s)
		{
			o[k++] = v;
		}
		return o;
	}

	static Task setOps(Random r)
	{
		TreeSet<Integer> a;
		TreeSet<Integer> b;
		TreeSet<Integer> inter;
		TreeSet<Integer> diff;
		do
		{
			a = randSet(r, ri(r, 4, 6), 12);
			b = randSet(r, ri(r, 4, 6), 12);
			inter = new TreeSet<>(a);
			inter.retainAll(b);
			diff = new TreeSet<>(a);
			diff.removeAll(b);
		}
		while (inter.isEmpty() || diff.isEmpty());
		TreeSet<Integer> union = new TreeSet<>(a);
		union.addAll(b);
		Task t = new Task("$A = " + setTex(a) + "$ and $B = " + setTex(b) + "$.");
		t.add(Quiz.set("$A \\cap B =$", arr(inter)));
		t.add(Quiz.set("$A \\setminus B =$", arr(diff)));
		t.add(Quiz.num("$|A \\cup B| =$", union.size()));
		return t.solution("$A \\cap B$: in both. $A \\setminus B$: in A but not B. $|A \\cup B| = |A| + |B| - |A \\cap B| = " + a.size() + " + " + b.size() + " - " + inter.size() + " = " + union.size() + "$.");
	}

	static Task inclusionExclusion(Random r)
	{
		if (r.nextBoolean())
		{
			int n = 10 * ri(r, 5, 20);
			int both = ri(r, 3, 15);
			int a = both + ri(r, 5, 30);
			int b = both + ri(r, 5, 30);
			if (a + b - both > n)
			{
				n = a + b - both + ri(r, 0, 20);
			}
			Task t = new Task("Of " + n + " candidates, " + a + " know Python, " + b + " know C++, and " + both + " know both. How many know neither?");
			t.add(Quiz.num("Neither =", n - (a + b - both)));
			return t.solution("At least one: $" + a + " + " + b + " - " + both + " = " + (a + b - both) + "$. Neither: $" + n + " - " + (a + b - both) + " = " + (n - (a + b - both)) + "$.");
		}
		int abc = ri(r, 1, 5);
		int ab = abc + ri(r, 1, 6);
		int ac = abc + ri(r, 1, 6);
		int bc = abc + ri(r, 1, 6);
		int a = ab + ac - abc + ri(r, 2, 10);
		int b = ab + bc - abc + ri(r, 2, 10);
		int c = ac + bc - abc + ri(r, 2, 10);
		int u = a + b + c - ab - ac - bc + abc;
		Task t = new Task("$|A| = " + a + "$, $|B| = " + b + "$, $|C| = " + c + "$, $|A \\cap B| = " + ab + "$, $|A \\cap C| = " + ac + "$, $|B \\cap C| = " + bc + "$, $|A \\cap B \\cap C| = " + abc + "$. Find $|A \\cup B \\cup C|$.");
		t.add(Quiz.num("$|A \\cup B \\cup C| =$", u));
		return t.solution("Add the singles, subtract the pairs, add back the triple: $" + (a + b + c) + " - " + (ab + ac + bc) + " + " + abc + " = " + u + "$.");
	}

	static Task subsets(Random r)
	{
		int n = ri(r, 3, 10);
		int k = ri(r, 1, n - 1);
		Task t = new Task("A set has " + n + " elements. How many subsets does it have in all, and how many have exactly " + k + " elements?");
		t.add(Quiz.num("all subsets =", Math.pow(2, n)));
		t.add(Quiz.num("size " + k + " =", nCr(n, k)));
		return t.solution("Each element is in or out: $2^{" + n + "} = " + (1L << n) + "$. Choosing " + k + " of them: $\\binom{" + n + "}{" + k + "} = " + nCr(n, k) + "$.");
	}

	static Task functions(Random r)
	{
		int m = ri(r, 2, 5);
		int n = ri(r, m, 6);
		if (r.nextBoolean())
		{
			Task t = new Task("How many functions are there from a " + m + "-element set to a " + n + "-element set? How many are one-to-one?");
			t.add(Quiz.num("functions =", Math.pow(n, m)));
			t.add(Quiz.num("one-to-one =", Stats.nPr(n, m)));
			return t.solution("Each of the " + m + " inputs picks any of " + n + " outputs: $" + n + "^{" + m + "}$. One-to-one: $" + n + " \\cdot " + (n - 1) + " \\cdots$ (" + m + " factors) $= " + Stats.nPr(n, m) + "$.");
		}
		int mm = ri(r, 3, 5);
		int nn = ri(r, 2, mm);
		long on = 0;
		for (int k = 0; k <= nn; k++)
		{
			on += (k % 2 == 0 ? 1 : -1) * nCr(nn, k) * (long) Math.pow(nn - k, mm);
		}
		Task t = new Task("How many functions from a " + mm + "-element set onto a " + nn + "-element set (every output used) are there?");
		t.add(Quiz.num("onto =", on));
		return t.solution("Inclusion-exclusion over the outputs that get missed: $\\sum_{k=0}^{" + nn + "} (-1)^k \\binom{" + nn + "}{k} (" + nn + " - k)^{" + mm + "} = " + on + "$.");
	}

	// ------------------------------------------------------------------ proofs

	/** {sum tex, closed form typed, closed form tex, the (n+1)-th term typed}. */
	private static final String[][] SUMS = { { "\\sum_{i=1}^{n} (2i - 1)", "n^2", "n^2", "2n+1" }, { "\\sum_{i=1}^{n} i", "n(n+1)/2", "\\frac{n(n+1)}{2}", "n+1" },
			{ "\\sum_{i=0}^{n-1} 2^i", "2^n - 1", "2^n - 1", "2^n" }, { "\\sum_{i=1}^{n} i(i+1)", "n(n+1)(n+2)/3", "\\frac{n(n+1)(n+2)}{3}", "(n+1)(n+2)" },
			{ "\\sum_{i=1}^{n} \\frac{1}{i(i+1)}", "n/(n+1)", "\\frac{n}{n+1}", "1/((n+1)(n+2))" }, { "\\sum_{i=1}^{n} i^3", "(n(n+1)/2)^2", "\\left(\\frac{n(n+1)}{2}\\right)^2", "(n+1)^3" },
			{ "\\sum_{i=1}^{n} 2i", "n(n+1)", "n(n+1)", "2(n+1)" }, { "\\sum_{i=0}^{n-1} 3^i", "(3^n - 1)/2", "\\frac{3^n - 1}{2}", "3^n" } };

	static Task closedForm(Random r)
	{
		String[] s = SUMS[r.nextInt(SUMS.length)];
		Task t = new Task("Find a closed form for $" + s[0] + "$ in terms of n. (Try small n, guess the pattern; induction would prove it.)");
		Quiz.Blank b = Quiz.expr("$" + s[0] + " =$", s[1], "n");
		b.lo = 1;
		b.hi = 12;
		b.shown = "$" + s[2] + "$";
		t.add(b);
		return t.solution("Small cases fit $" + s[2] + "$. Induction: true for n = 1, and adding the next term to the formula for n gives the formula for n + 1.");
	}

	static Task inductiveStep(Random r)
	{
		String[] s = SUMS[r.nextInt(SUMS.length)];
		Task t = new Task("You're proving $" + s[0] + " = " + s[2] + "$ by induction. In the inductive step you go from n to n + 1 by adding one more term. What is that term, in terms of n?");
		Quiz.Blank b = Quiz.expr("term added =", s[3], "n");
		b.lo = 1;
		b.hi = 12;
		t.add(b);
		return t.solution("It's the summand at the new top index. Then you show $" + s[2] + "$ plus that term simplifies to the same formula with n + 1 in place of n.");
	}

	static Task proofMethod(Random r)
	{
		String[][] qs = { { "√2 is irrational.", "Contradiction" }, { "If n² is even, then n is even.", "Contrapositive" }, { "$1 + 2 + \\ldots + n = \\frac{n(n+1)}{2}$ for every n ≥ 1.", "Induction" },
				{ "Not every odd number is prime.", "Counterexample" }, { "There's a prime between 100 and 110.", "Construction (show an example)" }, { "There are infinitely many primes.", "Contradiction" },
				{ "If $3n + 2$ is odd, then n is odd.", "Contrapositive" }, { "Every whole number ≥ 2 is a product of primes.", "Induction" } };
		String[] q = qs[r.nextInt(qs.length)];
		List<String> all = new ArrayList<>(List.of("Contradiction", "Contrapositive", "Induction", "Counterexample", "Construction (show an example)"));
		all.remove(q[1]);
		java.util.Collections.shuffle(all, r);
		Task t = Quiz.mc(r, "What's the natural way to prove this?\n" + q[0], q[1], all.get(0), all.get(1), all.get(2));
		return t.solution("**" + q[1] + "**. " + (q[1].equals("Contradiction") ? "Assume the opposite and derive something impossible." : q[1].equals("Contrapositive") ? "Show 'not the conclusion' implies 'not the hypothesis' (here: n odd makes it odd)."
				: q[1].equals("Induction") ? "A statement for every n ≥ 1: base case, then n ⇒ n + 1." : q[1].equals("Counterexample") ? "One example (like 9) is enough to break a 'for all'." : "Just exhibit one: 101 is prime."));
	}

	// ------------------------------------------------------------------ number theory

	static Task gcdLcm(Random r)
	{
		int g = ri(r, 2, 24);
		int a = g * ri(r, 2, 30);
		int b = g * ri(r, 2, 30);
		long gg = Stats.gcd(a, b);
		long l = (long) a / gg * b;
		Task t = new Task("Find $\\gcd(" + a + ", " + b + ")$ and $\\text{lcm}(" + a + ", " + b + ")$.");
		t.add(Quiz.num("gcd =", gg));
		t.add(Quiz.num("lcm =", l));
		StringBuilder steps = new StringBuilder();
		long x = Math.max(a, b);
		long y = Math.min(a, b);
		while (y != 0)
		{
			steps.append("$\\gcd(" + x + ", " + y + ")$ → ");
			long t2 = x % y;
			x = y;
			y = t2;
		}
		return t.solution("Euclid: " + steps + gg + ". Then $\\text{lcm} = \\frac{" + a + " \\cdot " + b + "}{" + gg + "} = " + l + "$.");
	}

	static Task modular(Random r)
	{
		int m = pick(r, 5, 7, 9, 10, 11, 13, 17);
		int a = ri(r, 2, 30);
		while (a % m == 0)
		{
			a = ri(r, 2, 30);
		}
		int e = ri(r, 10, 200);
		long v = BigInteger.valueOf(a).modPow(BigInteger.valueOf(e), BigInteger.valueOf(m)).longValue();
		if (r.nextBoolean())
		{
			Task t = new Task("Find $" + a + "^{" + e + "} \\bmod " + m + "$.");
			t.add(Quiz.num("Remainder =", v));
			return t.solution("Reduce the base mod " + m + " first ($" + a + " \\equiv " + a % m + "$), then look for a power that's 1" + (isPrime(m) ? " (Fermat: $x^{" + (m - 1) + "} \\equiv 1$)" : "") + " and split the exponent. The answer is " + v + ".");
		}
		int x = ri(r, 100, 9999);
		int y = ri(r, 100, 9999);
		Task t = new Task("Find $(" + x + " \\cdot " + y + ") \\bmod " + m + "$ without multiplying it out.");
		t.add(Quiz.num("Remainder =", ((long) x * y) % m));
		return t.solution("$" + x + " \\equiv " + x % m + "$ and $" + y + " \\equiv " + y % m + "$, so the product is $" + x % m + " \\cdot " + y % m + " = " + (x % m) * (y % m) + " \\equiv " + ((long) x * y) % m + " \\pmod{" + m + "}$.");
	}

	static boolean isPrime(int n)
	{
		if (n < 2)
		{
			return false;
		}
		for (int d = 2; d * d <= n; d++)
		{
			if (n % d == 0)
			{
				return false;
			}
		}
		return true;
	}

	static Task inverse(Random r)
	{
		int m = pick(r, 7, 11, 13, 17, 19, 23, 26);
		int a;
		do
		{
			a = ri(r, 2, m - 1);
		}
		while (Stats.gcd(a, m) != 1);
		int inv = BigInteger.valueOf(a).modInverse(BigInteger.valueOf(m)).intValue();
		Task t = new Task("Find the inverse of " + a + " mod " + m + ": the number x in 1 … " + (m - 1) + " with $" + a + "x \\equiv 1 \\pmod{" + m + "}$.");
		t.add(Quiz.num("$x =$", inv));
		return t.solution("$" + a + " \\cdot " + inv + " = " + a * inv + " = " + (a * inv / m) + " \\cdot " + m + " + 1$. (Extended Euclid finds it in general.)");
	}

	static Task divisors(Random r)
	{
		if (r.nextBoolean())
		{
			int n = pick(r, 12, 18, 24, 36, 48, 60, 72, 90, 96, 100, 120, 144, 180, 210, 240, 360, 720);
			int d = 0;
			for (int k = 1; k <= n; k++)
			{
				d += n % k == 0 ? 1 : 0;
			}
			Task t = new Task("How many positive divisors does " + n + " have?");
			t.add(Quiz.num("Divisors =", d));
			return t.solution("Factor " + n + " into primes, add 1 to each exponent and multiply: " + factorTex(n) + ", so " + d + " divisors.");
		}
		int n = pick(r, 20, 30, 50, 100, 60, 40);
		int c = 0;
		for (int k = 2; k <= n; k++)
		{
			c += isPrime(k) ? 1 : 0;
		}
		Task t = new Task("How many primes are there up to " + n + "?");
		t.add(Quiz.num("Primes =", c));
		return t.solution("Sieve: cross out multiples of 2, 3, 5, 7 (you only need primes up to √" + n + "). " + c + " numbers are left.");
	}

	private static String factorTex(int n)
	{
		StringBuilder b = new StringBuilder("$" + n + " = ");
		StringBuilder cnt = new StringBuilder();
		int x = n;
		boolean first = true;
		for (int p = 2; p <= x; p++)
		{
			int e = 0;
			while (x % p == 0)
			{
				x /= p;
				e++;
			}
			if (e > 0)
			{
				b.append(first ? "" : " \\cdot ").append(p).append(e > 1 ? "^{" + e + "}" : "");
				cnt.append(first ? "" : " \\cdot ").append("(" + e + " + 1)");
				first = false;
			}
		}
		return b.append("$ and $").append(cnt).append("$").toString();
	}

	static Task bases(Random r)
	{
		switch (r.nextInt(3))
		{
		case 0:
		{
			int v = ri(r, 9, 255);
			String bin = Integer.toBinaryString(v);
			Task t = new Task("What's binary $" + bin + "$ in decimal?");
			t.add(Quiz.num("Decimal =", v));
			return t.solution("Add the powers of 2 where there's a 1: " + v + ".");
		}
		case 1:
		{
			int v = ri(r, 9, 200);
			String bin = Integer.toBinaryString(v);
			Task t = new Task("Write " + v + " in binary. (Type just the 0s and 1s.)");
			Quiz.Blank b = Quiz.num("Binary =", Double.parseDouble(bin));
			b.shown = "`" + bin + "`";
			t.add(b);
			t.add(Quiz.num("How many 1 bits?", Integer.bitCount(v)));
			return t.solution("Take out the biggest powers of 2: " + v + " = " + powers(v) + ", so `" + bin + "`. It has " + Integer.bitCount(v) + " ones (Number of 1 Bits, from the Blind 75).");
		}
		default:
		{
			int v = ri(r, 16, 4095);
			String hex = Integer.toHexString(v).toUpperCase();
			Task t = new Task("What's hexadecimal `" + hex + "` in decimal?");
			t.add(Quiz.num("Decimal =", v));
			return t.solution("Each hex digit is a power of 16 (A = 10 … F = 15): " + v + ".");
		}
		}
	}

	private static String powers(int v)
	{
		StringBuilder b = new StringBuilder();
		for (int k = 30; k >= 0; k--)
		{
			if ((v >> k & 1) == 1)
			{
				b.append(b.length() == 0 ? "" : " + ").append(1 << k);
			}
		}
		return b.toString();
	}

	// ------------------------------------------------------------------ recurrences

	static Task linearRecurrence(Random r)
	{
		int r1 = nz(r, -3, 4);
		int r2 = nz(r, -3, 4);
		while (r2 == r1)
		{
			r2 = nz(r, -3, 4);
		}
		long c1 = r1 + r2;
		long c2 = -(long) r1 * r2;
		long a0 = ri(r, 0, 5);
		long a1 = ri(r, 0, 6);
		int n = ri(r, 4, 7);
		long[] a = new long[n + 1];
		a[0] = a0;
		a[1] = a1;
		for (int k = 2; k <= n; k++)
		{
			a[k] = c1 * a[k - 1] + c2 * a[k - 2];
		}
		String rhs = c1 == 0 ? Stats.lead(c2, "a_{n-2}") : Stats.lead(c1, "a_{n-1}") + Stats.term(c2, "a_{n-2}");
		String chr = c1 == 0 ? Stats.lead(c2, "") : Stats.lead(c1, "r") + Stats.term(c2, "");
		Task t = new Task("$a_n = " + rhs + "$ with $a_0 = " + a0 + "$, $a_1 = " + a1 + "$. Find the roots of the characteristic equation, and $a_{" + n + "}$.");
		t.add(Quiz.set("roots $r =$", r1, r2));
		t.add(Quiz.num("$a_{" + n + "} =$", a[n]));
		StringBuilder seq = new StringBuilder();
		for (int k = 0; k <= n; k++)
		{
			seq.append(k == 0 ? "" : ", ").append(a[k]);
		}
		return t.solution("Characteristic equation $r^2 = " + chr + "$ has roots " + r1 + " and " + r2 + ", so $a_n = A(" + r1 + ")^n + B(" + r2 + ")^n$. Just iterating works too: " + seq + ".");
	}

	static Task countingRecurrence(Random r)
	{
		int n = ri(r, 4, 12);
		long[] fib = new long[n + 3];
		fib[1] = 1;
		fib[2] = 1;
		for (int k = 3; k < fib.length; k++)
		{
			fib[k] = fib[k - 1] + fib[k - 2];
		}
		switch (r.nextInt(3))
		{
		case 0:
		{
			Task t = new Task("How many bit strings of length " + n + " have no two 1s next to each other?");
			t.add(Quiz.num("Count =", fib[n + 2]));
			return t.solution("Let $b_n$ be the count. A string ends in 0 (any good string of length n − 1 before it) or in 01 (any good string of length n − 2): $b_n = b_{n-1} + b_{n-2}$ with $b_1 = 2$, $b_2 = 3$. So $b_{" + n + "} = " + fib[n + 2] + "$, a Fibonacci number.");
		}
		case 1:
		{
			Task t = new Task("You can climb 1 or 2 steps at a time. How many ways are there to climb " + n + " steps? (Climbing Stairs, from the Blind 75.)");
			t.add(Quiz.num("Ways =", fib[n + 1]));
			return t.solution("The last move is 1 or 2 steps, so $w_n = w_{n-1} + w_{n-2}$ with $w_1 = 1$, $w_2 = 2$: $w_{" + n + "} = " + fib[n + 1] + "$.");
		}
		default:
		{
			int d = ri(r, 3, 12);
			Task t = new Task("Towers of Hanoi with " + d + " disks: the fewest moves?");
			t.add(Quiz.num("Moves =", Math.pow(2, d) - 1));
			return t.solution("$H_n = 2H_{n-1} + 1$ (move n − 1 off, the big one, n − 1 back on), so $H_n = 2^n - 1 = " + ((1L << d) - 1) + "$.");
		}
		}
	}

	static Task masterTheorem(Random r)
	{
		String[][] qs = { { "T(n) = 2T(n/2) + n", "O(n \\log n)", "Merge sort: a = 2 equals $b^d = 2^1$, so $n^d \\log n$." }, { "T(n) = T(n/2) + 1", "O(\\log n)", "Binary search: a = 1 equals $b^0 = 1$: $\\log n$." },
				{ "T(n) = 4T(n/2) + n", "O(n^2)", "a = 4 > $b^d = 2$: $n^{\\log_2 4} = n^2$." }, { "T(n) = 2T(n/2) + n^2", "O(n^2)", "a = 2 < $b^d = 4$: the top level wins, $n^2$." },
				{ "T(n) = 8T(n/2) + n^2", "O(n^3)", "a = 8 > 4: $n^{\\log_2 8} = n^3$." }, { "T(n) = 3T(n/2) + n", "O(n^{\\log_2 3})", "Karatsuba: a = 3 > 2: $n^{\\log_2 3} \\approx n^{1.585}$." },
				{ "T(n) = T(n - 1) + n", "O(n^2)", "Not divide-and-conquer: unroll it, $n + (n - 1) + \\ldots = O(n^2)$." }, { "T(n) = 2T(n - 1) + 1", "O(2^n)", "Each level doubles: $2^n$ (like Towers of Hanoi)." } };
		String[] q = qs[r.nextInt(qs.length)];
		List<String> opts = new ArrayList<>(List.of("O(\\log n)", "O(n)", "O(n \\log n)", "O(n^2)", "O(n^3)", "O(2^n)", "O(n^{\\log_2 3})"));
		opts.remove(q[1]);
		java.util.Collections.shuffle(opts, r);
		Task t = Quiz.mc(r, "Solve $" + q[0] + "$.", "$" + q[1] + "$", "$" + opts.get(0) + "$", "$" + opts.get(1) + "$", "$" + opts.get(2) + "$");
		return t.solution(q[2]);
	}

	// ------------------------------------------------------------------ combinatorics

	static Task pigeonhole(Random r)
	{
		switch (r.nextInt(3))
		{
		case 0:
		{
			int k = ri(r, 2, 9);
			int want = ri(r, 2, 4);
			Task t = new Task("A drawer has socks in " + k + " colors. How many must you pull out (in the dark) to be sure of " + want + " of the same color?");
			t.add(Quiz.num("Socks =", k * (want - 1) + 1));
			return t.solution("You could get " + (want - 1) + " of each color without success: $" + k + " \\cdot " + (want - 1) + " = " + k * (want - 1) + "$. One more forces it: " + (k * (want - 1) + 1) + ".");
		}
		case 1:
		{
			int n = ri(r, 5, 30);
			Task t = new Task("You pick numbers from 1 to " + 2 * n + ". How many must you pick to be sure two of them add up to " + (2 * n + 1) + "?");
			t.add(Quiz.num("Picks =", n + 1));
			return t.solution("Pair them up: (1, " + 2 * n + "), (2, " + (2 * n - 1) + "), … , " + n + " pairs. With " + (n + 1) + " picks two land in the same pair.");
		}
		default:
		{
			int m = ri(r, 2, 6);
			int people = ri(r, 30, 400);
			Task t = new Task(people + " traders are split into " + m + " teams. At least how many people must be on the biggest team?");
			t.add(Quiz.num("At least", Math.ceil(people / (double) m)));
			return t.solution("Generalized pigeonhole: $\\lceil " + people + " / " + m + " \\rceil = " + (int) Math.ceil(people / (double) m) + "$.");
		}
		}
	}

	static Task divisibleCount(Random r)
	{
		int n = 10 * ri(r, 10, 100);
		int a = pick(r, 2, 3, 4, 5, 6);
		int b = pick(r, 3, 5, 7, 9, 10);
		while (b == a)
		{
			b = pick(r, 3, 5, 7, 9, 10);
		}
		long l = (long) a / Stats.gcd(a, b) * b;
		long v = n / a + n / b - n / l;
		Task t = new Task("How many whole numbers from 1 to " + n + " are divisible by " + a + " or by " + b + "?");
		t.add(Quiz.num("Count =", v));
		return t.solution("$\\lfloor " + n + "/" + a + " \\rfloor + \\lfloor " + n + "/" + b + " \\rfloor - \\lfloor " + n + "/" + l + " \\rfloor = " + n / a + " + " + n / b + " - " + n / l + " = " + v + "$ (subtract the ones counted twice: multiples of lcm = " + l + ").");
	}

	static Task derangements(Random r)
	{
		int n = ri(r, 3, 8);
		long[] d = new long[n + 1];
		d[0] = 1;
		d[1] = 0;
		for (int k = 2; k <= n; k++)
		{
			d[k] = (k - 1) * (d[k - 1] + d[k - 2]);
		}
		Task t = new Task(n + " people each grab a coat at random. In how many ways does nobody get their own coat? And what's the probability of that?");
		t.add(Quiz.num("$D_{" + n + "} =$", d[n]));
		t.add(Quiz.num("P(no one) =", d[n] / (double) Stats.fact(n)));
		return t.solution("$D_n = (n - 1)(D_{n-1} + D_{n-2})$ gives $D_{" + n + "} = " + d[n] + "$. Probability $\\frac{" + d[n] + "}{" + n + "!} \\approx " + Stats.num(d[n] / (double) Stats.fact(n), 4) + "$, close to $\\frac{1}{e} \\approx 0.3679$.");
	}

	static Task catalan(Random r)
	{
		int n = ri(r, 2, 8);
		long c = nCr(2 * n, n) / (n + 1);
		String[] what = { "valid strings of " + n + " pairs of parentheses", "binary search trees with " + n + " distinct keys", "ways to triangulate a convex polygon with " + (n + 2) + " sides" };
		int w = r.nextInt(3);
		Task t = new Task("How many " + what[w] + " are there?");
		t.add(Quiz.num("Count =", c));
		return t.solution("Catalan number $C_{" + n + "} = \\frac{1}{" + (n + 1) + "}\\binom{" + 2 * n + "}{" + n + "} = " + c + "$." + (w == 0 ? " (Generate Parentheses on LeetCode lists them.)" : w == 1 ? " (Unique Binary Search Trees on LeetCode.)" : ""));
	}

	static Task binomialTheorem(Random r)
	{
		int n = ri(r, 3, 8);
		int k = ri(r, 1, n - 1);
		int a = nz(r, -3, 3);
		int b = nz(r, -3, 3);
		long v = nCr(n, k) * (long) Math.pow(a, k) * (long) Math.pow(b, n - k);
		Task t = new Task("What's the coefficient of $x" + (k == 1 ? "" : "^{" + k + "}") + "$ in $(" + Stats.coef(a) + "x " + (b < 0 ? "- " + (-b) : "+ " + b) + ")^{" + n + "}$?");
		t.add(Quiz.num("Coefficient =", v));
		return t.solution("$\\binom{" + n + "}{" + k + "} (" + a + ")^{" + k + "} (" + b + ")^{" + (n - k) + "} = " + nCr(n, k) + " \\cdot " + (long) Math.pow(a, k) + " \\cdot " + (long) Math.pow(b, n - k) + " = " + v + "$.");
	}

	// ------------------------------------------------------------------ graphs

	static Task degrees(Random r)
	{
		if (r.nextBoolean())
		{
			int n = ri(r, 4, 20);
			Task t = new Task("How many edges does the complete graph $K_{" + n + "}$ have? And the cube graph $Q_{" + Math.min(n, 6) + "}$ (corners of a " + Math.min(n, 6) + "-dimensional cube)?");
			int d = Math.min(n, 6);
			t.add(Quiz.num("$K_{" + n + "}$ edges =", nCr(n, 2)));
			t.add(Quiz.num("$Q_{" + d + "}$ edges =", d * Math.pow(2, d - 1)));
			return t.solution("$K_n$: every pair, $\\binom{" + n + "}{2} = " + nCr(n, 2) + "$. $Q_d$: $2^d$ corners of degree d, so $\\frac{d \\cdot 2^d}{2} = " + (long) (d * Math.pow(2, d - 1)) + "$.");
		}
		int n = ri(r, 5, 9);
		int[] deg = new int[n];
		int sum;
		do
		{
			sum = 0;
			for (int i = 0; i < n; i++)
			{
				deg[i] = ri(r, 1, n - 1);
				sum += deg[i];
			}
		}
		while (sum % 2 != 0);
		StringBuilder ds = new StringBuilder();
		for (int i = 0; i < n; i++)
		{
			ds.append(i == 0 ? "" : ", ").append(deg[i]);
		}
		Task t = new Task("A graph's vertex degrees are " + ds + ". How many edges does it have?");
		t.add(Quiz.num("Edges =", sum / 2));
		return t.solution("Each edge adds 2 to the total degree (handshake lemma): $" + sum + " / 2 = " + sum / 2 + "$.");
	}

	static Task trees(Random r)
	{
		switch (r.nextInt(3))
		{
		case 0:
		{
			int n = ri(r, 5, 100);
			Task t = new Task("A tree has " + n + " vertices. How many edges? And if a connected graph on " + n + " vertices has " + (n + 3) + " edges, how many edges must you remove to make it a tree?");
			t.add(Quiz.num("tree edges =", n - 1));
			t.add(Quiz.num("remove =", 4));
			return t.solution("A tree on n vertices has n − 1 = " + (n - 1) + " edges. " + (n + 3) + " − " + (n - 1) + " = 4 extra edges, one per cycle you break. (Graph Valid Tree, from the Blind 75.)");
		}
		case 1:
		{
			int n = ri(r, 3, 7);
			Task t = new Task("How many different trees can you make on " + n + " labeled vertices?");
			t.add(Quiz.num("Trees =", Math.pow(n, n - 2)));
			return t.solution("Cayley's formula: $n^{n-2} = " + n + "^{" + (n - 2) + "} = " + (long) Math.pow(n, n - 2) + "$.");
		}
		default:
		{
			int l = ri(r, 3, 50);
			Task t = new Task("A full binary tree (every node has 0 or 2 children) has " + l + " leaves. How many internal nodes, and how many nodes in all?");
			t.add(Quiz.num("internal =", l - 1));
			t.add(Quiz.num("total =", 2 * l - 1));
			return t.solution("Every internal node has 2 children: total = 2 · internal + 1, so internal = leaves − 1 = " + (l - 1) + " and total = " + (2 * l - 1) + ".");
		}
		}
	}

	static Task euler(Random r)
	{
		if (r.nextBoolean())
		{
			int n = ri(r, 4, 8);
			int[] deg = new int[n];
			int odd = pick(r, 0, 2, 4);
			for (int i = 0; i < n; i++)
			{
				deg[i] = 2 * ri(r, 1, 3) + (i < odd ? 1 : 0);
			}
			StringBuilder ds = new StringBuilder();
			for (int i = 0; i < n; i++)
			{
				ds.append(i == 0 ? "" : ", ").append(deg[i]);
			}
			Task t = new Task("A connected graph has degrees " + ds + ". What does it have?");
			t.add(Quiz.choice("", odd == 0 ? 0 : odd == 2 ? 1 : 2, "An Euler circuit (and so an Euler path)", "An Euler path but no circuit", "Neither"));
			return t.solution(odd + " vertices have odd degree. " + (odd == 0 ? "All even: an Euler circuit." : odd == 2 ? "Exactly 2 odd: an Euler path from one odd vertex to the other." : "More than 2 odd: neither."));
		}
		int n = ri(r, 3, 12);
		switch (r.nextInt(3))
		{
		case 0:
		{
			Task t = new Task("What's the fewest colors needed to color the cycle $C_{" + n + "}$ so neighbors differ?");
			t.add(Quiz.num("Colors =", n % 2 == 0 ? 2 : 3));
			return t.solution(n % 2 == 0 ? "Even cycle: alternate 2 colors." : "Odd cycle: alternating 2 colors fails when you get back around, so 3.");
		}
		case 1:
		{
			Task t = new Task("What's the fewest colors needed for the complete graph $K_{" + n + "}$?");
			t.add(Quiz.num("Colors =", n));
			return t.solution("Every vertex touches every other, so all " + n + " need different colors.");
		}
		default:
		{
			Task t = new Task("A graph is bipartite exactly when it has no cycle of which kind?");
			t.add(Quiz.choice("", 1, "Even length", "Odd length", "Length 4", "Any cycle at all"));
			return t.solution("Two-color it by BFS layers: that only fails on an odd cycle.");
		}
		}
	}

	static Task latticePaths(Random r)
	{
		int m = ri(r, 2, 8);
		int n = ri(r, 2, 8);
		if (r.nextBoolean())
		{
			Task t = new Task("A robot on a " + m + " × " + n + " grid of squares starts top-left and only moves right or down. How many paths reach the bottom-right square? (Unique Paths, from the Blind 75.)");
			t.add(Quiz.num("Paths =", nCr(m + n - 2, m - 1)));
			return t.solution("It makes " + (m - 1) + " down and " + (n - 1) + " right moves in some order: $\\binom{" + (m + n - 2) + "}{" + (m - 1) + "} = " + nCr(m + n - 2, m - 1) + "$.");
		}
		int a = ri(r, 1, m);
		int b = ri(r, 1, n);
		long v = nCr(a + b, a) * nCr(m - a + n - b, m - a);
		Task t = new Task("Walking on street corners from (0, 0) to (" + m + ", " + n + ") with only right and up steps, how many shortest routes pass through (" + a + ", " + b + ")?");
		t.add(Quiz.num("Routes =", v));
		return t.solution("Paths to (" + a + ", " + b + ") times paths from there: $\\binom{" + (a + b) + "}{" + a + "} \\binom{" + (m - a + n - b) + "}{" + (m - a) + "} = " + nCr(a + b, a) + " \\cdot " + nCr(m - a + n - b, m - a) + " = " + v + "$.");
	}

	// ------------------------------------------------------------------ relations

	static Task relationProperties(Random r)
	{
		boolean[][] rel = new boolean[3][3];
		for (int i = 0; i < 3; i++)
		{
			for (int j = 0; j < 3; j++)
			{
				rel[i][j] = r.nextInt(5) < 2;
			}
		}
		if (r.nextBoolean())
		{
			for (int i = 0; i < 3; i++)
			{
				rel[i][i] = true;
			}
		}
		if (r.nextBoolean())
		{
			for (int i = 0; i < 3; i++)
			{
				for (int j = 0; j < 3; j++)
				{
					rel[j][i] = rel[i][j] = rel[i][j] || rel[j][i];
				}
			}
		}
		boolean refl = rel[0][0] && rel[1][1] && rel[2][2];
		boolean sym = true;
		boolean trans = true;
		for (int i = 0; i < 3; i++)
		{
			for (int j = 0; j < 3; j++)
			{
				sym &= rel[i][j] == rel[j][i];
				for (int k = 0; k < 3; k++)
				{
					trans &= !(rel[i][j] && rel[j][k]) || rel[i][k];
				}
			}
		}
		StringBuilder pairs = new StringBuilder();
		for (int i = 0; i < 3; i++)
		{
			for (int j = 0; j < 3; j++)
			{
				if (rel[i][j])
				{
					pairs.append(pairs.length() == 0 ? "" : ", ").append("(" + (i + 1) + ", " + (j + 1) + ")");
				}
			}
		}
		Task t = new Task("On the set {1, 2, 3}, R = {" + (pairs.length() == 0 ? "" : pairs) + "}. Which properties does R have?");
		t.add(Quiz.choice("Reflexive?", refl ? 0 : 1, "Yes", "No"));
		t.add(Quiz.choice("Symmetric?", sym ? 0 : 1, "Yes", "No"));
		t.add(Quiz.choice("Transitive?", trans ? 0 : 1, "Yes", "No"));
		return t.solution("Reflexive needs (1, 1), (2, 2), (3, 3): " + (refl ? "all there." : "not all there.") + " Symmetric: every (a, b) has its (b, a): " + (sym ? "yes." : "no.") + " Transitive: every (a, b), (b, c) chain has (a, c): " + (trans ? "yes." : "no.")
				+ (refl && sym && trans ? " So it's an equivalence relation." : ""));
	}

	static Task countRelations(Random r)
	{
		int n = ri(r, 2, 5);
		switch (r.nextInt(3))
		{
		case 0:
		{
			Task t = new Task("How many relations are there on a " + n + "-element set (any set of ordered pairs)?");
			t.add(Quiz.num("Relations =", Math.pow(2, n * n)));
			return t.solution("There are $" + n + "^2 = " + n * n + "$ possible pairs, each in or out: $2^{" + n * n + "}$.");
		}
		case 1:
		{
			Task t = new Task("How many reflexive relations are there on a " + n + "-element set?");
			t.add(Quiz.num("Relations =", Math.pow(2, n * n - n)));
			return t.solution("The " + n + " pairs (a, a) must be in; the other $" + (n * n - n) + "$ are free: $2^{" + (n * n - n) + "}$.");
		}
		default:
		{
			Task t = new Task("How many symmetric relations are there on a " + n + "-element set?");
			t.add(Quiz.num("Relations =", Math.pow(2, n * (n + 1) / 2)));
			return t.solution("Choose freely for the " + n + " diagonal pairs and the $\\binom{" + n + "}{2}$ unordered pairs {a, b}: $2^{" + n * (n + 1) / 2 + "}$.");
		}
		}
	}

	// ------------------------------------------------------------------ algorithms

	static Task loops(Random r)
	{
		String[][] qs = { { "for (int i = 0; i < n; i++)\n  for (int j = 0; j < n; j++)\n    count++;", "O(n^2)", "n times n." },
				{ "for (int i = 0; i < n; i++)\n  for (int j = i; j < n; j++)\n    count++;", "O(n^2)", "$n + (n - 1) + \\ldots + 1 = \\frac{n(n+1)}{2}$: still quadratic." },
				{ "for (int i = 1; i < n; i *= 2)\n  count++;", "O(\\log n)", "i doubles each time: about $\\log_2 n$ steps." },
				{ "for (int i = 0; i < n; i++)\n  for (int j = 1; j < n; j *= 2)\n    count++;", "O(n \\log n)", "n outer steps, each with a $\\log n$ inner loop." },
				{ "for (int i = 0; i < n; i++)\n  count++;\nfor (int j = 0; j < n; j++)\n  count++;", "O(n)", "Two loops in a row add: 2n is O(n)." },
				{ "for (int i = n; i > 0; i /= 2)\n  for (int j = 0; j < i; j++)\n    count++;", "O(n)", "$n + n/2 + n/4 + \\ldots < 2n$: linear." },
				{ "for (int i = 0; i * i < n; i++)\n  count++;", "O(\\sqrt{n})", "It stops when $i^2$ reaches n: about $\\sqrt{n}$ steps." },
				{ "for (int i = 0; i < n; i++)\n  for (int j = 0; j < n; j++)\n    for (int k = 0; k < n; k++)\n      count++;", "O(n^3)", "Three nested loops of n." } };
		String[] q = qs[r.nextInt(qs.length)];
		StringBuilder code = new StringBuilder();
		for (String line : q[0].split("\n"))
		{
			code.append("\n`").append(line).append("`");
		}
		List<String> opts = new ArrayList<>(List.of("O(\\log n)", "O(\\sqrt{n})", "O(n)", "O(n \\log n)", "O(n^2)", "O(n^3)", "O(2^n)"));
		opts.remove(q[1]);
		java.util.Collections.shuffle(opts, r);
		Task t = Quiz.mc(r, "What's the running time?" + code, "$" + q[1] + "$", "$" + opts.get(0) + "$", "$" + opts.get(1) + "$", "$" + opts.get(2) + "$");
		return t.solution(q[2]);
	}

	static Task growth(Random r)
	{
		String[][] fs = { { "\\log n", "1" }, { "\\sqrt{n}", "2" }, { "n", "3" }, { "n \\log n", "4" }, { "n^{1.5}", "5" }, { "n^2", "6" }, { "n^3", "7" }, { "2^n", "8" }, { "n!", "9" }, { "n^n", "10" } };
		List<String[]> pickd = new ArrayList<>();
		List<Integer> idx = new ArrayList<>();
		for (int i = 0; i < fs.length; i++)
		{
			idx.add(i);
		}
		java.util.Collections.shuffle(idx, r);
		for (int i = 0; i < 4; i++)
		{
			pickd.add(fs[idx.get(i)]);
		}
		boolean fastest = r.nextBoolean();
		String[] best = pickd.get(0);
		for (String[] f : pickd)
		{
			int v = Integer.parseInt(f[1]);
			if (fastest ? v > Integer.parseInt(best[1]) : v < Integer.parseInt(best[1]))
			{
				best = f;
			}
		}
		List<String> wrong = new ArrayList<>();
		for (String[] f : pickd)
		{
			if (f != best)
			{
				wrong.add("$" + f[0] + "$");
			}
		}
		Task t = Quiz.mc(r, "Which grows " + (fastest ? "fastest" : "slowest") + " as n gets large?", "$" + best[0] + "$", wrong.toArray(new String[0]));
		return t.solution("The order is $\\log n < \\sqrt{n} < n < n\\log n < n^{1.5} < n^2 < n^3 < 2^n < n! < n^n$.");
	}

	static Task logs(Random r)
	{
		int e = ri(r, 3, 30);
		long n = (1L << e) + ri(r, 0, (int) Math.min(Integer.MAX_VALUE - 1, (1L << e) - 1));
		int bits = 64 - Long.numberOfLeadingZeros(n);
		if (r.nextBoolean())
		{
			Task t = new Task("How many bits does it take to write " + String.format("%,d", n) + " in binary?");
			t.add(Quiz.num("Bits =", bits));
			return t.solution("$2^{" + (bits - 1) + "} = " + String.format("%,d", 1L << (bits - 1)) + " \\le n < 2^{" + bits + "}$, so $\\lfloor \\log_2 n \\rfloor + 1 = " + bits + "$ bits.");
		}
		Task t = new Task("Binary search on a sorted array of " + String.format("%,d", n) + " items: at most how many comparisons (checks of the middle) are needed?");
		t.add(Quiz.num("Checks =", bits));
		return t.solution("Each check halves what's left: $\\lfloor \\log_2 n \\rfloor + 1 = " + bits + "$. (2^10 ≈ 1,000, 2^20 ≈ 1 million, 2^30 ≈ 1 billion.)");
	}
}
