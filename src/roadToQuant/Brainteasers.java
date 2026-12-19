package roadToQuant;

import static roadToQuant.Stats.ri;

import java.awt.Color;
import java.util.Random;

import roadToQuant.Course.Section;
import roadToQuant.Quiz.Task;
import roadToQuant.Stats.Q;

/**
 * Classic interview puzzles, written fresh. Most have one number for an answer; estimates count if they're within a
 * reasonable factor. The pools repeat once you've seen them all, which is the point: you should be able to answer
 * the classics instantly.
 */
final class Brainteasers {

	private Brainteasers()
	{
	}

	static Section build()
	{
		Section s = new Section("teasers", "Brainteasers", "The classic quant interview puzzles: think, then answer.", new Color(244, 114, 182), false);
		s.topic("warm", "Warm-ups", 0.5, 0)
				.skill("classics", "Quick classics", r -> pick(r, WARM, 0))
				.skill("tricky", "Read it twice", r -> pick(r, TRICKY, 1))
				.formulas("Slow down: most of these have a tempting wrong answer.\nWrite the one equation the story describes.");
		s.topic("ev", "Expected Value Puzzles", 0.22, 1, "warm")
				.skill("ev", "EV puzzles", r -> pick(r, EV, 2))
				.formulas("Linearity: break the count into indicator variables and add their chances.\nStopping problems: compare 'stop now' with the value of continuing.\nFor uniform [0, 1]: E[min of 2] = 1/3, E[max of 2] = 2/3.");
		s.topic("prob", "Probability Puzzles", 0.78, 1, "warm")
				.skill("prob", "Probability puzzles", r -> pick(r, PROB, 3))
				.formulas("Symmetry first: if two outcomes look alike, they're equally likely.\nBayes for 'given that' twists.\nComplement for 'at least one'.");
		s.topic("games", "Games & Strategy", 0.22, 2, "ev")
				.skill("nim", "Take-away games", Brainteasers::nim)
				.skill("games", "Game puzzles", r -> pick(r, GAMES, 4))
				.formulas("Work backwards from the end of the game.\nTake-away (1 to k per turn, last one wins): leave your opponent a multiple of k + 1.\nIn 'first to succeed' games, set up an equation: P = p + (1 − p)(1 − q)P.");
		s.topic("logic", "Logic", 0.78, 2, "prob")
				.skill("logic", "Logic puzzles", r -> pick(r, LOGIC, 5))
				.formulas("Look for a clever invariant or a symmetry.\nEach yes/no test is a bit: n tests tell apart 2^n cases.\nA weighing has 3 outcomes: n weighings tell apart 3^n cases.");
		s.topic("fermi", "Estimation", 0.5, 3, "games", "logic")
				.skill("fermi", "Fermi estimates", r -> pick(r, FERMI, 6))
				.formulas("Break it into factors you can guess, and round to powers of 10.\nUS ≈ 330 million people, ≈ 130 million households.\nA year ≈ 3.15 × 10^7 seconds. Any answer within about 3× counts.");
		return s;
	}

	// ------------------------------------------------------------------ the pools

	/** {prompt, answer, solution} (answer: a number, or "ratio:N:value" for estimates, or "choice:k:A|B|C"). */
	private static final String[][] WARM = {
			{ "A bat and a ball cost \\$1.10 together. The bat costs \\$1.00 more than the ball. How much is the ball, in dollars?", "0.05",
					"Ball = x, bat = x + 1, so 2x + 1 = 1.10 and x = 0.05. (Not 0.10: then the bat would be 1.10 and the total 1.20.)" },
			{ "Algae on a pond doubles in area every day and covers the whole pond on day 48. On what day did it cover half?", "47", "It doubles each day, so it was half the day before: day 47." },
			{ "5 machines make 5 widgets in 5 minutes. How many minutes do 100 machines take to make 100 widgets?", "5", "Each machine makes one widget in 5 minutes, whatever the count." },
			{ "What's the angle between the hour and minute hands at 3:15, in degrees?", "7.5", "The minute hand is at 90°. The hour hand moved a quarter of the way from 3 to 4: 90 + 30/4 = 97.5°. Difference 7.5°." },
			{ "Add up every whole number from 1 to 100.", "5050", "Pair them: 1 + 100, 2 + 99, ..., 50 pairs of 101 = 5050." },
			{ "How many zeros does 100! end with?", "24", "Each zero needs a 5 (2s are plentiful): 100/5 = 20 multiples of 5, plus 100/25 = 4 more for the extra 5s. Total 24." },
			{ "10 people at a party each shake hands with everyone else once. How many handshakes?", "45", "$\\binom{10}{2} = 45$." },
			{ "A snail climbs 3 ft up a 10 ft wall each day and slips 2 ft each night. On which day does it reach the top?", "8",
					"After 7 days and nights it's at 7 ft. On day 8 it climbs 3 ft to 10 ft and is out before slipping." } };

	private static final String[][] TRICKY = {
			{ "You're in a race and pass the person in 2nd place. What place are you in now?", "2", "You took their spot: 2nd." },
			{ "A farmer has 17 sheep. All but 9 run away. How many are left?", "9", "'All but 9' ran away, so 9 stayed." },
			{ "How many times can you subtract 10 from 100?", "1", "Once. After that you're subtracting from 90." },
			{ "If 3 cats catch 3 mice in 3 minutes, how many cats catch 100 mice in 100 minutes?", "3", "Each cat catches a mouse every 3 minutes: 3 cats catch 100 mice in 100 minutes." },
			{ "A clock strikes 6 times at 6 o'clock in 5 seconds. How many seconds to strike 12 times at noon?", "11", "6 strikes have 5 gaps of 1 second. 12 strikes have 11 gaps: 11 seconds." },
			{ "Half of a number is 25% of 80. What's the number?", "40", "25% of 80 = 20 = half the number, so 40." } };

	private static final String[][] EV = {
			{ "Roll two dice. What's the expected value of the larger one?", "161/36", "$P(\\max \\le m) = (m/6)^2$, so $P(\\max = m) = \\frac{2m - 1}{36}$. $\\sum m \\frac{2m-1}{36} = \\frac{161}{36} \\approx 4.47$." },
			{ "Flip a fair coin until you see heads then tails (HT) in a row. How many flips on average?", "4",
					"Wait for the first H (2 flips on average), then wait for the first T after it (2 more): 4. (HH takes 6, because a miss sends you back to the start.)" },
			{ "Pick two points at random on a stick of length 1. What's the expected distance between them?", "1/3", "$E|X - Y| = \\int_0^1 \\int_0^1 |x - y| \\, dx \\, dy = \\frac{1}{3}$." },
			{ "Deal cards from a shuffled deck until the first ace. How many cards on average, counting the ace?", "53/5",
					"The 4 aces split the 48 other cards into 5 gaps of 48/5 on average. So the first ace comes after 48/5 cards: position 1 + 48/5 = 53/5 = 10.6." },
			{ "X and Y are independent and uniform on [0, 1]. What's E[min(X, Y)]?", "1/3", "$P(\\min > t) = (1 - t)^2$, so $E = \\int_0^1 (1 - t)^2 dt = \\frac{1}{3}$." },
			{ "You may roll a die up to 3 times and keep the last roll (you choose when to stop). What's the game worth with the best strategy?", "14/3",
					"With 1 roll left: 3.5. With 2 left: keep 4, 5, 6, so $\\frac{1}{2} \\cdot 5 + \\frac{1}{2} \\cdot 3.5 = 4.25$. With 3 left: keep 5 or 6 (beats 4.25): $\\frac{1}{3} \\cdot 5.5 + \\frac{2}{3} \\cdot 4.25 = \\frac{14}{3} \\approx 4.67$." },
			{ "Roll a die 6 times. On average, how many different faces do you see? (3 decimals are fine)", "6*(1-(5/6)^6)",
					"Each face is missing with chance $(5/6)^6$. By linearity, $6(1 - (5/6)^6) \\approx 3.991$." } };

	private static final String[][] PROB = {
			{ "Three doors, one car. You pick a door; the host, who knows where the car is, opens another door with a goat and offers a switch. What's your chance of winning if you switch?", "2/3",
					"Your first pick is right 1/3 of the time. Switching wins whenever it was wrong: 2/3." },
			{ "23 people are in a room. What's the chance at least two share a birthday (365 equally likely days)? 3 decimals.", "1-365!/(342!*365^23)|0.5073",
					"$1 - \\frac{365}{365} \\cdot \\frac{364}{365} \\cdots \\frac{343}{365} \\approx 0.507$." },
			{ "Break a stick at two random points. What's the chance the three pieces can form a triangle?", "1/4", "Every piece must be shorter than 1/2. That's 1/4 of the possible break pairs." },
			{ "One coin has two heads; two others are fair. You pick a coin at random and flip heads. What's the chance it's the two-headed coin?", "1/2",
					"$\\frac{\\frac{1}{3} \\cdot 1}{\\frac{1}{3} \\cdot 1 + \\frac{2}{3} \\cdot \\frac{1}{2}} = \\frac{1}{2}$." },
			{ "Flip 10 fair coins. What's the chance the number of heads is even?", "1/2", "Flip the first 9 any way you like; the last coin decides the parity with a 50/50 chance." },
			{ "100 passengers board a 100-seat plane in order. The first loses their ticket and sits at random; everyone after takes their own seat if it's free, otherwise a random free seat. What's the chance the last passenger gets their own seat?",
					"1/2", "The process ends when someone takes seat 1 or seat 100, and those are equally likely at every step. So 1/2." },
			{ "Pick 3 random points on a circle. What's the chance the triangle they make contains the center?", "1/4",
					"It misses the center exactly when all three points fit in a half circle, which happens with chance 3/4. So 1/4." } };

	private static final String[][] GAMES = {
			{ "A revolver has 6 chambers with 2 bullets in adjacent chambers. The cylinder was spun once; your opponent pulled the trigger and survived. Now it's you. What's your chance of surviving if you pull again without spinning?", "3/4",
					"4 empty chambers; after an empty one, the next is a bullet only for 1 of the 4 (the one just before the pair). So 3/4, better than spinning (4/6 = 2/3)." },
			{ "You and a friend take turns flipping a fair coin; you go first. First to flip heads wins. What's your chance of winning?", "2/3",
					"$P = \\frac{1}{2} + \\frac{1}{4}P$, so $P = \\frac{2}{3}$." },
			{ "A deck has 2 red and 2 black cards, shuffled. You turn them over one at a time: red pays you \\$1, black costs you \\$1, and you can stop whenever you like. What's the game worth with the best play?", "2/3",
					"Work backwards. With 1 red and 1 black left you're worth 1/2 more; with 2 red and 1 black, 4/3; with 1 red and 2 black, stop (0). From the start: $\\frac{1}{2}(1 + 0) + \\frac{1}{2}(-1 + \\frac{4}{3}) = \\frac{2}{3}$." },
			{ "A team wins each game with chance 0.6. What's its chance of winning a best-of-7 series? 3 decimals.", "0.710208",
					"Sum over winning in 4, 5, 6 or 7 games: $\\sum_{k=0}^{3} \\binom{3+k}{k} 0.6^4 0.4^k \\approx 0.710$." },
			{ "Two players take turns rolling a die; you go first. The first to roll a 6 wins. What's your chance?", "6/11", "$P = \\frac{1}{6} + \\frac{25}{36}P$, so $P = \\frac{6}{11}$." } };

	private static final String[][] LOGIC = {
			{ "100 lockers start closed. Person k toggles every k-th locker, for k = 1 to 100. How many are open at the end?", "10",
					"A locker is toggled once per divisor; only perfect squares have an odd number of divisors. There are 10 squares up to 100." },
			{ "100 ants are placed on a 1 m stick, facing random directions, moving at 1 m/min. When two meet, both turn around. What's the longest it can take for all to fall off, in minutes?", "1",
					"Turning around is the same as walking through each other (just swap labels). Each ant walks at most 1 m: 1 minute." },
			{ "12 coins, one fake that's heavier or lighter. With a balance scale, what's the fewest weighings that always finds it and tells heavier or lighter?", "3",
					"Each weighing has 3 outcomes; 24 possibilities need $3^n \\ge 24$, so 3, and a careful plan achieves it." },
			{ "1000 bottles, one poisoned. A taster dies within a day of any taste. You have one day. Fewest tasters to find the bottle?", "10",
					"Number the bottles in binary; taster k drinks from every bottle with bit k set. Who dies spells out the number: $2^{10} = 1024 \\ge 1000$." },
			{ "How many times do a clock's hour and minute hands overlap in 12 hours?", "11", "The minute hand laps the hour hand 11 times in 12 hours (every 12/11 hours)." },
			{ "You have 2 eggs and a 100-floor building. Fewest drops that always find the highest safe floor?", "14",
					"With d drops you can cover $d + (d - 1) + \\ldots + 1 = \\frac{d(d+1)}{2}$ floors. 14 is the first with ≥ 100 (105)." },
			{ "100 prisoners stand in a line, each seeing everyone in front. Each gets a red or blue hat and, from the back, guesses their own color out loud. With the best plan, how many are always saved?", "99",
					"The back prisoner says the parity of red hats they see (they might die). Everyone else can then work out their own hat." } };

	private static final String[][] FERMI = {
			{ "Roughly how many seconds are in a year?", "ratio:1.15:31536000", "365 × 24 × 3600 ≈ 3.15 × 10^7." },
			{ "Roughly how many golf balls fit in a school bus?", "ratio:3:500000", "Bus about 2.5 × 2 × 10 m = 50 m³. A golf ball takes about 4 × 10⁻⁵ m³ (packed ~65%): roughly 500,000 to 1,000,000." },
			{ "Roughly how many gas stations are in the US?", "ratio:3:145000", "330M people, ~250M cars, each fills up weekly: ~35M fills a day. A station does ~250 a day: ~140,000. (The real count is about 145,000.)" },
			{ "Roughly how many times does a heart beat in a lifetime?", "ratio:2:3000000000", "70 beats/min × 60 × 24 × 365 × 80 years ≈ 3 × 10⁹." },
			{ "Roughly how many kilograms of water are in an Olympic swimming pool (50 m × 25 m × 2 m)?", "ratio:1.5:2500000", "2,500 m³ × 1,000 kg/m³ = 2.5 million kg." },
			{ "Roughly how many piano tuners work in Chicago?", "ratio:3:100",
					"~3M people, ~1M households, maybe 1 in 20 with a piano: 50,000 pianos tuned yearly. A tuner does ~4 a day, ~1,000 a year: about 50 to 100." },
			{ "Roughly how many words are in a typical 300-page novel?", "ratio:2:90000", "~300 words a page × 300 pages ≈ 90,000." } };

	private static final int[] LAST = new int[8];

	/** A puzzle from the pool (not the same one twice in a row). */
	private static Task pick(Random r, String[][] pool, int slot)
	{
		int k = r.nextInt(pool.length);
		if (pool.length > 1 && k == LAST[slot])
		{
			k = (k + 1 + r.nextInt(pool.length - 1)) % pool.length;
		}
		LAST[slot] = k;
		return make(pool[k]);
	}

	static Task make(String[] p)
	{
		Task t = new Task(p[0]);
		String a = p[1];
		if (a.startsWith("ratio:"))
		{
			String[] parts = a.split(":");
			Quiz.Blank b = Quiz.num("Estimate =", Double.parseDouble(parts[2]));
			b.ratio = Double.parseDouble(parts[1]);
			b.shown = "about $" + String.format("%,d", (long) Double.parseDouble(parts[2])) + "$ (anything within " + parts[1] + "× counts)";
			t.add(b);
		}
		else
		{
			String typed = a.contains("|") ? a.substring(a.indexOf('|') + 1) : a;
			String exact = a.contains("|") ? a.substring(0, a.indexOf('|')) : a;
			double v = Expr.parse(typed).value();
			Quiz.Blank b = Quiz.num("Answer =", v);
			if (exact.contains("/") && !exact.contains("!") && !exact.contains("^"))
			{
				String[] f = exact.split("/");
				b.shown = "$" + new Q(Long.parseLong(f[0].trim()), Long.parseLong(f[1].trim())).tex() + "$  (≈ " + Stats.num(v) + ")";
			}
			else
			{
				b.shown = "$" + Stats.num(v) + "$";
			}
			if (a.contains("|"))
			{
				b.tol = 0.001;
			}
			t.add(b);
		}
		return t.solution(p[2]);
	}

	/** Take 1 to k from a pile of n; whoever takes the last one wins. */
	static Task nim(Random r)
	{
		int k = ri(r, 2, 6);
		int n = ri(r, 15, 60);
		int first = n % (k + 1);
		Task t = new Task("A pile has " + n + " coins. Players take turns removing 1 to " + k + " coins; whoever takes the last coin wins. You go first. How many should you take? (0 if every move loses against perfect play.)");
		t.add(Quiz.num("Take =", first));
		return t.solution("Leave your opponent a multiple of " + (k + 1) + ": whatever they take (1 to " + k + "), you take the rest of " + (k + 1) + ". " + n + " = " + (k + 1) + " × " + n / (k + 1) + " + " + first + ", so "
				+ (first == 0 ? "you're already facing a multiple: every move loses against perfect play." : "take " + first + "."));
	}
}
