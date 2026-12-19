package roadToQuant;

import static roadToQuant.Stats.pick;
import static roadToQuant.Stats.ri;

import java.awt.Color;
import java.util.Random;

import roadToQuant.Course.Section;
import roadToQuant.Quiz.Task;
import roadToQuant.Stats.Q;

/** How trading works: returns, bets and sizing, making markets, options, parity, pricing and risk. */
final class Markets {

	private Markets()
	{
	}

	static Section build()
	{
		Section s = new Section("markets", "Markets & Options", "Returns, betting, market making, options, pricing and risk.", new Color(251, 146, 60), false);
		s.topic("returns", "Returns & Compounding", 0.25, 0)
				.skill("ret", "Simple & log returns", Markets::returns)
				.skill("comp", "Compounding", Markets::compounding)
				.skill("pv", "Present value", Markets::presentValue)
				.formulas("Simple return: $\\frac{P_1 - P_0}{P_0}$; log return: $\\ln\\frac{P_1}{P_0}$\nCompounded n times a year: $P(1 + \\frac{r}{n})^{nt}$; continuously: $Pe^{rt}$\nPresent value: $\\frac{C}{(1 + r)^t}$ or $Ce^{-rt}$\nRule of 72: doubling time ≈ 72 / (rate in %).");
		s.topic("bets", "Bets & Sizing", 0.75, 0)
				.skill("ev", "Fair prices", Markets::fairPrice)
				.skill("kelly", "Kelly sizing", Markets::kelly)
				.skill("seq", "Win/loss sequences", Markets::sequence)
				.formulas("Fair price of a bet = its expected payout.\nKelly: bet the fraction $f^* = p - \\frac{q}{b}$ of your bankroll ($b$ = net odds, $q = 1 - p$)\nUp x% then down x% leaves you down: $(1 + x)(1 - x) = 1 - x^2$.");
		s.topic("mm", "Market Making", 0.5, 1, "returns", "bets")
				.skill("quote", "Quoting a market", Markets::quote)
				.skill("book", "Bid, ask, mid, spread", Markets::book)
				.skill("pnl", "Trade P&L", Markets::pnl)
				.formulas("You quote a bid (you buy there) and an ask (you sell there).\nMid = (bid + ask) / 2; spread = ask − bid.\nEdge per trade = how far your price is from fair value, in your favor.\nP&L = cash + position × current price.");
		s.topic("opt", "Option Payoffs", 0.3, 2, "mm")
				.skill("payoff", "Payoffs at expiry", Markets::payoff)
				.skill("profit", "Profit & breakeven", Markets::profit)
				.skill("value", "Intrinsic & time value", Markets::intrinsic)
				.formulas("Call payoff: $\\max(S - K, 0)$. Put payoff: $\\max(K - S, 0)$\nProfit = payoff − premium paid (reversed if you sold it)\nCall breakeven: $K + \\text{premium}$; put breakeven: $K - \\text{premium}$\nIntrinsic value = payoff if exercised now; time value = price − intrinsic.");
		s.topic("risk", "Risk & Performance", 0.78, 2, "mm")
				.skill("sharpe", "Sharpe ratio", Markets::sharpe)
				.skill("var", "Value at risk", Markets::valueAtRisk)
				.skill("dd", "Drawdowns", Markets::drawdown)
				.code("sharpe-ratio", "max-drawdown")
				.formulas("Sharpe = $\\frac{\\text{mean return} - r_f}{\\text{volatility}}$; annualize daily Sharpe by $\\times\\sqrt{252}$\nNormal VaR at 95%: $1.645\\sigma$ (99%: $2.326\\sigma$) below the mean\nMax drawdown: the biggest fall from a running peak, as a fraction of that peak.");
		s.topic("parity", "Put-Call Parity", 0.3, 3, "opt")
				.skill("solve", "Missing prices", Markets::parity)
				.skill("arb", "Spot the arbitrage", Markets::arbitrage)
				.formulas("$C - P = S - Ke^{-rT}$ (European options, no dividends)\nIf the two sides differ, buy the cheap side and sell the rich side.");
		s.topic("pricing", "Option Pricing", 0.55, 4, "parity", "risk")
				.skill("binom", "One-step binomial", Markets::binomialTree)
				.skill("bs", "Black-Scholes", Markets::blackScholes)
				.skill("greeks", "Greeks intuition", Markets::greeks)
				.code("binomial-option-price", "black-scholes-call")
				.formulas("Risk-neutral up chance: $q = \\frac{e^{rT} - d}{u - d}$; price $= e^{-rT}[q V_u + (1 - q)V_d]$\nBlack-Scholes call: $S\\Phi(d_1) - Ke^{-rT}\\Phi(d_2)$\n$d_1 = \\frac{\\ln(S/K) + (r + \\sigma^2/2)T}{\\sigma\\sqrt{T}}$, $d_2 = d_1 - \\sigma\\sqrt{T}$\nDelta: call between 0 and 1 (≈ 0.5 at the money). Gamma highest at the money near expiry.");
		return s;
	}

	// ------------------------------------------------------------------ returns

	static Task returns(Random r)
	{
		int p0 = 10 * ri(r, 5, 40);
		int pct = pick(r, -40, -25, -20, -10, 10, 20, 25, 50, 100);
		double p1 = p0 * (1 + pct / 100.0);
		Task t = new Task("A stock goes from \\$" + p0 + " to \\$" + Stats.num(p1) + ". Find the simple return and the log return.");
		t.add(Quiz.num("simple return =", pct / 100.0));
		t.add(Quiz.num("log return =", Math.log(p1 / p0)));
		return t.solution("Simple: $\\frac{" + Stats.num(p1) + " - " + p0 + "}{" + p0 + "} = " + Stats.num(pct / 100.0) + "$. Log: $\\ln\\frac{" + Stats.num(p1) + "}{" + p0 + "} \\approx " + Stats.num(Math.log(p1 / p0))
				+ "$. Log returns add over time; simple returns don't.");
	}

	static Task compounding(Random r)
	{
		int p = 1000 * ri(r, 1, 10);
		int rate = pick(r, 4, 5, 6, 8, 10);
		int years = ri(r, 2, 10);
		if (r.nextBoolean())
		{
			double v = p * Math.exp(rate / 100.0 * years);
			Task t = new Task("\\$" + p + " grows at " + rate + "% a year, compounded continuously, for " + years + " years. What's it worth?");
			t.add(Quiz.num("Value (\\$) =", v, 0.01));
			return t.solution("$" + p + "e^{" + Stats.num(rate / 100.0) + " \\cdot " + years + "} \\approx " + Stats.money(v) + "$.");
		}
		double v = p * Math.pow(1 + rate / 100.0 / 12, 12 * years);
		Task t = new Task("\\$" + p + " earns " + rate + "% a year compounded monthly for " + years + " years. What's it worth?");
		t.add(Quiz.num("Value (\\$) =", v, 0.01));
		return t.solution("$" + p + "(1 + \\frac{" + Stats.num(rate / 100.0) + "}{12})^{" + 12 * years + "} \\approx " + Stats.money(v) + "$.");
	}

	static Task presentValue(Random r)
	{
		int c = 100 * ri(r, 5, 50);
		int rate = pick(r, 3, 4, 5, 8, 10);
		int years = ri(r, 1, 5);
		double v = c / Math.pow(1 + rate / 100.0, years);
		Task t = new Task("You'll get \\$" + c + " in " + years + " year" + (years == 1 ? "" : "s") + ". With a " + rate + "% annual rate (yearly compounding), what's it worth today?");
		t.add(Quiz.num("Present value (\\$) =", v, 0.01));
		return t.solution("$\\frac{" + c + "}{(1 + " + Stats.num(rate / 100.0) + ")^{" + years + "}} \\approx " + Stats.money(v) + "$.");
	}

	// ------------------------------------------------------------------ bets

	static Task fairPrice(Random r)
	{
		switch (r.nextInt(3))
		{
		case 0:
		{
			int k = ri(r, 2, 4);
			Task t = new Task("A contract pays the highest of " + k + " dice rolls, in dollars. What's a fair price?");
			double ev = 0;
			for (int m = 1; m <= 6; m++)
			{
				ev += m * (Math.pow(m / 6.0, k) - Math.pow((m - 1) / 6.0, k));
			}
			t.add(Quiz.num("Fair price (\\$) =", ev));
			return t.solution("$P(\\max = m) = (\\frac{m}{6})^{" + k + "} - (\\frac{m-1}{6})^{" + k + "}$. Sum $m \\cdot P(\\max = m)$: $\\approx " + Stats.num(ev) + "$.");
		}
		case 1:
		{
			int pay = 10 * ri(r, 2, 20);
			int pct = pick(r, 10, 20, 25, 40, 60);
			Task t = new Task("A contract pays \\$" + pay + " if an event happens (chance " + pct + "%) and nothing otherwise. Fair price?");
			t.add(Quiz.num("Fair price (\\$) =", pay * pct / 100.0));
			return t.solution("$" + pay + " \\cdot " + Stats.num(pct / 100.0) + " = " + Stats.num(pay * pct / 100.0) + "$.");
		}
		default:
		{
			Task t = new Task("A contract pays the square of one die roll, in dollars. Fair price?");
			t.add(Quiz.frac("Fair price (\\$) =", new Q(91, 6)));
			return t.solution("$\\frac{1 + 4 + 9 + 16 + 25 + 36}{6} = \\frac{91}{6} \\approx 15.17$. (Not $3.5^2 = 12.25$: $E[X^2] \\ne E[X]^2$.)");
		}
		}
	}

	static Task kelly(Random r)
	{
		double p = pick(r, 0.55, 0.6, 0.52, 0.65, 0.4);
		double b = pick(r, 1.0, 2.0, 1.5, 3.0);
		double f = p - (1 - p) / b;
		Task t = new Task("A bet wins with probability " + Stats.num(p) + " and pays " + Stats.num(b) + " to 1 (win \\$" + Stats.num(b) + " per \\$1 risked). What fraction of your bankroll does Kelly say to bet? (0 if you shouldn't bet.)");
		t.add(Quiz.num("$f^* =$", Math.max(0, f)));
		return t.solution("$f^* = p - \\frac{q}{b} = " + Stats.num(p) + " - \\frac{" + Stats.num(1 - p) + "}{" + Stats.num(b) + "} = " + Stats.num(f) + "$" + (f <= 0 ? ", which is ≤ 0: the bet has no edge, so don't bet." : "."));
	}

	static Task sequence(Random r)
	{
		int x = pick(r, 10, 20, 25, 50);
		int n = ri(r, 1, 3);
		double v = Math.pow((1 + x / 100.0) * (1 - x / 100.0), n);
		Task t = new Task("Your account goes up " + x + "% then down " + x + "%" + (n > 1 ? ", and that happens " + n + " times" : "") + ". What fraction of your money is left?");
		t.add(Quiz.num("Fraction left =", v));
		return t.solution("$(1 + " + Stats.num(x / 100.0) + ")(1 - " + Stats.num(x / 100.0) + ") = 1 - " + Stats.num(x * x / 10000.0) + "$" + (n > 1 ? ", to the power " + n : "") + ": $" + Stats.num(v) + "$. Losses hurt more than equal gains help.");
	}

	// ------------------------------------------------------------------ market making

	static Task quote(Random r)
	{
		int w = pick(r, 2, 4, 6);
		switch (r.nextInt(3))
		{
		case 0:
		{
			int k = ri(r, 2, 4);
			double fair = 3.5 * k;
			Task t = new Task("Make a market on the sum of " + k + " dice, " + w + " wide, centered on fair value.");
			t.add(Quiz.num("bid =", fair - w / 2.0));
			t.add(Quiz.num("ask =", fair + w / 2.0));
			return t.solution("Fair value $= " + k + " \\cdot 3.5 = " + Stats.num(fair) + "$. A " + w + "-wide market: bid $" + Stats.num(fair - w / 2.0) + "$, ask $" + Stats.num(fair + w / 2.0) + "$.");
		}
		case 1:
		{
			Task t = new Task("Make a market on the number of aces in a 5-card hand, " + Stats.num(w / 10.0) + " wide, centered on fair value.");
			double fair = 5 * 4 / 52.0;
			t.add(Quiz.num("bid =", fair - w / 20.0, 0.002));
			t.add(Quiz.num("ask =", fair + w / 20.0, 0.002));
			return t.solution("Each card is an ace with chance $\\frac{4}{52}$; by linearity, $5 \\cdot \\frac{4}{52} \\approx " + Stats.num(fair, 3) + "$. Bid/ask $\\pm " + Stats.num(w / 20.0) + "$ around it.");
		}
		default:
		{
			int n = ri(r, 2, 4);
			double fair = n / 2.0;
			Task t = new Task("Make a market on the number of heads in " + n + " coin flips, " + Stats.num(w / 4.0) + " wide, centered on fair value.");
			t.add(Quiz.num("bid =", fair - w / 8.0));
			t.add(Quiz.num("ask =", fair + w / 8.0));
			return t.solution("Fair value $" + n + " \\cdot \\frac{1}{2} = " + Stats.num(fair) + "$; half the width on each side.");
		}
		}
	}

	static Task book(Random r)
	{
		double bid = ri(r, 9500, 10500) / 100.0;
		double ask = bid + pick(r, 0.02, 0.05, 0.1, 0.2);
		int size = 100 * ri(r, 1, 10);
		Task t = new Task("The best bid is " + Stats.num(bid, 2) + " and the best ask is " + Stats.num(ask, 2) + ". Find the mid and the spread. If you buy " + size + " shares at the ask and the mid doesn't move, what's your P&L marked at mid?");
		t.add(Quiz.num("mid =", (bid + ask) / 2, 0.0001));
		t.add(Quiz.num("spread =", ask - bid, 0.0001));
		t.add(Quiz.num("P&L (\\$) =", -(ask - bid) / 2 * size, 0.001));
		return t.solution("Mid $= \\frac{" + Stats.num(bid, 2) + " + " + Stats.num(ask, 2) + "}{2}$, spread $= " + Stats.num(ask - bid, 2) + "$. Crossing the spread costs half of it per share: $-" + Stats.num((ask - bid) / 2, 3) + " \\times " + size + " = "
				+ Stats.num(-(ask - bid) / 2 * size, 2) + "$.");
	}

	static Task pnl(Random r)
	{
		int b1 = ri(r, 95, 105);
		int s1 = b1 + ri(r, -3, 4);
		int q1 = 100 * ri(r, 1, 5);
		int q2 = 100 * ri(r, 1, Math.max(1, q1 / 100));
		int mark = s1 + ri(r, -3, 3);
		double cash = -b1 * q1 + s1 * q2;
		int pos = q1 - q2;
		double pl = cash + pos * mark;
		Task t = new Task("You buy " + q1 + " shares at \\$" + b1 + ", then sell " + q2 + " at \\$" + s1 + ". The price is now \\$" + mark + ". What's your position and total P&L?");
		t.add(Quiz.num("position (shares) =", pos));
		t.add(Quiz.num("P&L (\\$) =", pl));
		return t.solution("Cash: $-" + b1 + " \\cdot " + q1 + " + " + s1 + " \\cdot " + q2 + " = " + Stats.num(cash) + "$. Still holding " + pos + " shares worth $" + pos + " \\cdot " + mark + " = " + pos * mark + "$. Total: $" + Stats.num(pl) + "$.");
	}

	// ------------------------------------------------------------------ options

	static Task payoff(Random r)
	{
		int k = 5 * ri(r, 10, 30);
		int s = k + 5 * ri(r, -4, 4);
		boolean call = r.nextBoolean();
		boolean longPos = r.nextInt(3) > 0;
		double pay = call ? Math.max(s - k, 0) : Math.max(k - s, 0);
		if (!longPos)
		{
			pay = -pay;
		}
		Task t = new Task("You are " + (longPos ? "long" : "short") + " a " + (call ? "call" : "put") + " with strike " + k + ". At expiry the stock is at " + s + ". What's the payoff (ignore the premium)?");
		t.add(Quiz.num("Payoff =", pay));
		final boolean c = call;
		final boolean lp = longPos;
		t.figure(Plot.payoff(x -> (lp ? 1 : -1) * (c ? Math.max(x - k, 0) : Math.max(k - x, 0)), k - 30, k + 30, k).point(s, pay, null));
		return t.solution((call ? "Call: $\\max(S - K, 0) = \\max(" + s + " - " + k + ", 0)$" : "Put: $\\max(K - S, 0) = \\max(" + k + " - " + s + ", 0)$") + " = " + Stats.num(Math.abs(pay)) + (longPos ? "." : ", and short flips the sign."));
	}

	static Task profit(Random r)
	{
		int k = 5 * ri(r, 10, 30);
		int prem = ri(r, 1, 8);
		boolean call = r.nextBoolean();
		int s = k + 5 * ri(r, -3, 4);
		double pay = call ? Math.max(s - k, 0) : Math.max(k - s, 0);
		Task t = new Task("You buy a " + (call ? "call" : "put") + " (strike " + k + ") for " + prem + ". Where's breakeven at expiry, and what's your profit if the stock ends at " + s + "?");
		t.add(Quiz.num("breakeven price =", call ? k + prem : k - prem));
		t.add(Quiz.num("profit =", pay - prem));
		final boolean c = call;
		t.figure(Plot.payoff(x -> (c ? Math.max(x - k, 0) : Math.max(k - x, 0)) - prem, k - 30, k + 30, k));
		return t.solution("Breakeven is where the payoff covers the premium: $" + (call ? k + " + " + prem : k + " - " + prem) + "$. At " + s + ": payoff $" + Stats.num(pay) + " - " + prem + " = " + Stats.num(pay - prem) + "$.");
	}

	static Task intrinsic(Random r)
	{
		int k = 5 * ri(r, 10, 30);
		int s = k + 5 * ri(r, -3, 3);
		boolean call = r.nextBoolean();
		double intr = call ? Math.max(s - k, 0) : Math.max(k - s, 0);
		double price = intr + ri(r, 1, 6) + ri(r, 0, 9) / 10.0;
		Task t = new Task("A " + (call ? "call" : "put") + " with strike " + k + " trades at " + Stats.num(price) + " with the stock at " + s + ". Split the price into intrinsic and time value.");
		t.add(Quiz.num("intrinsic =", intr));
		t.add(Quiz.num("time value =", price - intr));
		return t.solution("Intrinsic = what you'd get exercising now: $" + Stats.num(intr) + "$. The rest, $" + Stats.num(price - intr) + "$, is time value (the chance it gets better before expiry).");
	}

	static Task parity(Random r)
	{
		int s = 5 * ri(r, 10, 30);
		int k = s + 5 * ri(r, -2, 2);
		double rate = pick(r, 0.0, 0.02, 0.05);
		double tt = pick(r, 0.5, 1.0);
		double c = Math.max(s - k, 0) + ri(r, 2, 8);
		double disc = k * Math.exp(-rate * tt);
		double p = c - s + disc;
		if (p < 0.2)
		{
			c += 1 - p;
			p = 1;
		}
		Task t = new Task("Stock " + s + ", strike " + k + ", rate " + Stats.num(rate * 100) + "% (continuous), " + Stats.num(tt) + " year" + (tt == 1 ? "" : "s") + " to expiry. The call is " + Stats.num(c) + ". What should the European put cost?");
		t.add(Quiz.num("put =", p, 0.01));
		return t.solution("$P = C - S + Ke^{-rT} = " + Stats.num(c) + " - " + s + " + " + Stats.num(disc, 3) + " \\approx " + Stats.num(p, 2) + "$.");
	}

	static Task arbitrage(Random r)
	{
		int s = 100;
		int k = 100;
		double c = ri(r, 6, 12);
		double fairP = c - s + k;   // r = 0
		double off = pick(r, -2.0, -1.5, 1.5, 2.0);
		double p = fairP + off;
		Task t = new Task("No interest rates. Stock 100, strike 100. Call " + Stats.num(c) + ", put " + Stats.num(p) + ". Is there an arbitrage? If so, how much do you lock in per share?");
		t.add(Quiz.choice("Trade:", off > 0 ? 0 : 1, "Sell the put, buy the call, short the stock", "Buy the put, sell the call, buy the stock", "No arbitrage"));
		t.add(Quiz.num("locked-in profit =", Math.abs(off)));
		return t.solution("Parity says $C - P = S - K = 0$, so they should cost the same, but $C - P = " + Stats.num(c - p) + "$. " + (off > 0 ? "The put is rich: sell it, and hedge with a synthetic long put (buy the call, short the stock)." : "The call is rich: sell it, and buy the put and the stock (a synthetic call).")
				+ " Profit: $" + Stats.num(Math.abs(off)) + "$.");
	}

	// ------------------------------------------------------------------ pricing

	static Task binomialTree(Random r)
	{
		int s = 100;
		int up = pick(r, 110, 120, 125);
		int down = pick(r, 80, 90);
		int k = pick(r, 100, 105, 95);
		double vu = Math.max(up - k, 0);
		double vd = Math.max(down - k, 0);
		Q q = new Q(s - down, up - down);
		double price = q.v() * vu + (1 - q.v()) * vd;
		Task t = new Task("A stock at 100 will be " + up + " or " + down + " in one step (no interest). Price a call with strike " + k + ".");
		t.add(Quiz.frac("risk-neutral up chance $q =$", q));
		t.add(Quiz.num("call price =", price));
		return t.solution("$q = \\frac{S - d}{u - d} = \\frac{100 - " + down + "}{" + up + " - " + down + "} = " + q.tex() + "$ (with no interest). Payoffs: " + Stats.num(vu) + " up, " + Stats.num(vd) + " down. Price $= q \\cdot " + Stats.num(vu) + " + (1 - q) \\cdot " + Stats.num(vd) + " = " + Stats.num(price) + "$.");
	}

	static Task blackScholes(Random r)
	{
		int s = 100;
		int k = pick(r, 90, 95, 100, 105, 110);
		double sigma = pick(r, 0.2, 0.25, 0.3);
		double rate = pick(r, 0.0, 0.02, 0.05);
		double tt = 1;
		double d1 = (Math.log((double) s / k) + (rate + sigma * sigma / 2) * tt) / (sigma * Math.sqrt(tt));
		double d2 = d1 - sigma * Math.sqrt(tt);
		double call = s * Stats.phi(d1) - k * Math.exp(-rate * tt) * Stats.phi(d2);
		Task t = new Task("S = 100, K = " + k + ", σ = " + Stats.num(sigma) + ", r = " + Stats.num(rate) + ", T = 1 year. Find $d_1$, $d_2$ and the Black-Scholes call price. (You can type Phi(0.35) for $\\Phi(0.35)$.)");
		t.add(Quiz.num("$d_1 =$", d1, 0.002));
		t.add(Quiz.num("$d_2 =$", d2, 0.002));
		t.add(Quiz.num("call =", call, 0.02));
		return t.solution("$d_1 = \\frac{\\ln(100/" + k + ") + (" + Stats.num(rate) + " + " + Stats.num(sigma * sigma / 2) + ")}{" + Stats.num(sigma) + "} \\approx " + Stats.num(d1, 4) + "$, $d_2 = d_1 - " + Stats.num(sigma) + " \\approx " + Stats.num(d2, 4)
				+ "$.\nCall $= 100\\Phi(d_1) - " + k + "e^{-" + Stats.num(rate) + "}\\Phi(d_2) \\approx " + Stats.num(call, 3) + "$.");
	}

	static Task greeks(Random r)
	{
		String[][] qs = { { "Roughly what's the delta of an at-the-money call?", "0.5", "0", "1", "−0.5" }, { "A deep in-the-money call has a delta close to:", "1", "0", "0.5", "−1" },
				{ "Where is gamma highest?", "At the money, close to expiry", "Deep in the money, far from expiry", "Deep out of the money", "Gamma is the same everywhere" },
				{ "Volatility goes up. What happens to the price of a call and of a put?", "Both go up", "Call up, put down", "Call down, put up", "Both go down" },
				{ "What's the delta of a put that's deep in the money?", "Close to −1", "Close to 1", "Close to 0", "Exactly 0.5" },
				{ "Time passes and nothing else changes. A long option position usually:", "Loses value (theta is negative)", "Gains value", "Doesn't change", "Doubles in delta" } };
		String[] q = qs[r.nextInt(qs.length)];
		Task t = Quiz.mc(r, q[0], q[1], q[2], q[3], q[4]);
		return t.solution("**" + q[1] + "**. " + (q[0].contains("gamma") ? "Delta changes fastest near the strike, and fastest of all when there's little time left." : q[0].contains("Volatility") ? "More volatility means more chance of a big payoff for either option, and the downside stays capped."
				: q[0].contains("Time") ? "Less time means less chance to end up deep in the money." : "Delta is about how likely the option is to end up in the money, with the sign of the option."));
	}

	// ------------------------------------------------------------------ risk

	static Task sharpe(Random r)
	{
		int ret = pick(r, 8, 10, 12, 15, 20);
		int rf = pick(r, 2, 3, 4, 5);
		int vol = pick(r, 10, 15, 20, 25);
		if (r.nextBoolean())
		{
			Task t = new Task("A strategy returns " + ret + "% a year with " + vol + "% volatility; the risk-free rate is " + rf + "%. What's its Sharpe ratio?");
			t.add(Quiz.frac("Sharpe =", new Q(ret - rf, vol)));
			return t.solution("$\\frac{" + ret + " - " + rf + "}{" + vol + "} = " + Stats.num((ret - rf) / (double) vol, 3) + "$.");
		}
		double daily = pick(r, 0.05, 0.08, 0.1, 0.12);
		Task t = new Task("A daily strategy has a Sharpe ratio of " + Stats.num(daily) + " (per day). Annualize it with 252 trading days.");
		t.add(Quiz.num("annual Sharpe =", daily * Math.sqrt(252), 0.01));
		return t.solution("Mean scales by 252 and volatility by $\\sqrt{252}$, so Sharpe scales by $\\sqrt{252} \\approx 15.87$: $" + Stats.num(daily) + " \\cdot 15.87 \\approx " + Stats.num(daily * Math.sqrt(252), 2) + "$.");
	}

	static Task valueAtRisk(Random r)
	{
		int pos = 1_000_000 * ri(r, 1, 10);
		double vol = pick(r, 0.01, 0.015, 0.02);
		boolean ninetyNine = r.nextBoolean();
		double z = ninetyNine ? 2.326 : 1.645;
		Task t = new Task("A \\$" + String.format("%,d", pos) + " position has daily volatility " + Stats.num(vol * 100) + "% (normal, mean 0). What's the one-day " + (ninetyNine ? "99" : "95") + "% VaR?");
		t.add(Quiz.num("VaR (\\$) =", z * vol * pos, z * vol * pos * 0.002));
		return t.solution("$" + z + " \\times " + Stats.num(vol) + " \\times " + String.format("%,d", pos) + " \\approx \\$" + Stats.money(z * vol * pos) + "$: on 1 day in " + (ninetyNine ? "100" : "20") + " you'd expect to lose at least this much.");
	}

	static Task drawdown(Random r)
	{
		int n = 6;
		int[] p = new int[n];
		p[0] = 100;
		for (int i = 1; i < n; i++)
		{
			p[i] = Math.max(40, p[i - 1] + 5 * ri(r, -5, 5));
		}
		double peak = p[0];
		double worst = 0;
		for (int v : p)
		{
			peak = Math.max(peak, v);
			worst = Math.max(worst, (peak - v) / peak);
		}
		StringBuilder b = new StringBuilder();
		for (int i = 0; i < n; i++)
		{
			b.append(i == 0 ? "" : ", ").append(p[i]);
		}
		Task t = new Task("Account values over 6 days: " + b + ". What's the maximum drawdown (as a fraction of the peak)?");
		t.add(Quiz.num("max drawdown =", worst));
		Plot pl = new Plot(0.5, n + 0.5).labels("day", "$");
		final int[] pp = p;
		pl.fn(x -> {
			int i = Math.max(0, Math.min(n - 1, (int) Math.floor(x - 1)));
			int j = Math.min(n - 1, i + 1);
			double f = x - 1 - i;
			return pp[i] + (pp[j] - pp[i]) * Math.max(0, Math.min(1, f));
		});
		for (int i = 0; i < n; i++)
		{
			pl.point(i + 1, p[i], null);
		}
		t.figure(pl);
		return t.solution("Track the running peak and the worst fall below it: $" + Stats.num(worst) + "$.");
	}
}
