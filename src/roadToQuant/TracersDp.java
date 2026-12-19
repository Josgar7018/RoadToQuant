package roadToQuant;

import static roadToQuant.Tracers.c;
import static roadToQuant.Tracers.number;
import static roadToQuant.Tracers.yesNo;
import static roadToQuant.Viz.ALT;
import static roadToQuant.Viz.BAD;
import static roadToQuant.Viz.CUR;
import static roadToQuant.Viz.DIM;
import static roadToQuant.Viz.OK;
import static roadToQuant.Viz.SEEN;
import static roadToQuant.Viz.WIN;

import java.util.Arrays;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;

import roadToQuant.Trace.Args;
import roadToQuant.Viz.ArrayViz;
import roadToQuant.Viz.GridViz;
import roadToQuant.Viz.TextViz;

/** Dynamic programming walkthroughs. */
final class TracersDp {

	private TracersDp()
	{
	}

	static void reg(Map<String, Tracer> m)
	{
		m.put("climbing-stairs", TracersDp::climb);
		m.put("house-robber", TracersDp::rob);
		m.put("house-robber-ii", TracersDp::rob2);
		m.put("longest-palindromic-substring", TracersDp::longestPal);
		m.put("palindromic-substrings", TracersDp::countPal);
		m.put("decode-ways", TracersDp::decode);
		m.put("coin-change", TracersDp::coins);
		m.put("maximum-product-subarray", TracersDp::maxProduct);
		m.put("word-break", TracersDp::wordBreak);
		m.put("longest-increasing-subsequence", TracersDp::lis);
		m.put("unique-paths", TracersDp::uniquePaths);
		m.put("longest-common-subsequence", TracersDp::lcs);
	}

	// ------------------------------------------------------------------ climbing stairs

	static Object climb(Trace t, Args a)
	{
		int n = a.num(0);
		if (n >= 2 && n <= 6)
		{
			t.step("public int climbStairs(int n)", "To stand on step n, your last move was 1 step (from n-1) or 2 steps (from n-2). So ways(n) = ways(n-1) + ways(n-2). First, watch plain recursion do that.");
			Map<Integer, Integer> memo = new HashMap<>();
			ways(t, n, memo);
			t.step("public int climbStairs(int n)", "The purple calls were answered from memory instead of recomputed. Without remembering, the tree doubles at each level: O(2^n). Remembering makes it O(n). Better still: build up from the bottom.");
			t.dropCalls();
		}
		int[] dp = new int[Math.max(2, n + 1)];
		String[] cells = new String[n + 1];
		Arrays.fill(cells, "");
		ArrayViz ways = t.array("ways to reach each step", cells);
		ways.heads = new String[n + 1];
		for (int i = 0; i <= n; i++)
		{
			ways.heads[i] = "step " + i;
		}
		ways.maxCell = 64;
		int x = 1;
		int y = 1;
		dp[0] = 1;
		dp[1] = 1;
		ways.set(0, 1).set(1, 1).color(0, SEEN).color(1, SEEN);
		t.var("a", x);
		t.var("b", y);
		t.step("int b = 1;", "Bottom-up: 1 way to be on step 0 (do nothing) and 1 way to reach step 1. The code keeps only the last two values: `a` and `b`.");
		for (int i = 2; i <= n; i++)
		{
			ways.clear().noArcs().color(i - 2, ALT).color(i - 1, ALT);
			number(t, "ways(" + i + ") = ways(" + (i - 1) + ") + ways(" + (i - 2) + ") = ?", x + y, c(y + " + " + x) + ".", y, x * y == x + y ? x + y + 1 : x * y);
			int z = x + y;
			dp[i] = z;
			ways.set(i, z).color(i, CUR).arc(i - 1, i).arc(i - 2, i);
			t.var("i", i);
			t.var("c", z);
			t.step("int c = a + b;", "ways(" + i + ") = " + c(y + " + " + x + " = " + z) + ": arrive from step " + (i - 1) + " with a 1-step, or from step " + (i - 2) + " with a 2-step.");
			x = y;
			y = z;
			t.var("a", x);
			t.var("b", y);
			t.step("b = c;", "Slide the window: `a` = " + x + ", `b` = " + y + ".");
		}
		ways.clear().noArcs().color(n, OK);
		t.step("return b;", "ways(" + n + ") = " + c(y) + ". O(n) time, O(1) space.");
		return y;
	}

	private static int ways(Trace t, int k, Map<Integer, Integer> memo)
	{
		if (k <= 1)
		{
			t.leaf("ways(" + k + ")", 1);
			return 1;
		}
		if (memo.containsKey(k))
		{
			t.memo("ways(" + k + ")", memo.get(k));
			t.step("", "ways(" + k + ") was already worked out: reuse " + memo.get(k) + " (purple).");
			return memo.get(k);
		}
		t.call("ways(" + k + ")");
		t.step("", "ways(" + k + ") needs ways(" + (k - 1) + ") and ways(" + (k - 2) + ").");
		int v = ways(t, k - 1, memo) + ways(t, k - 2, memo);
		memo.put(k, v);
		t.ret(v);
		t.step("", "ways(" + k + ") = " + v + ".");
		return v;
	}

	// ------------------------------------------------------------------ house robber

	static Object rob(Trace t, Args a)
	{
		int[] nums = a.ints(0);
		ArrayViz houses = t.array("houses", nums);
		ArrayViz best = t.empty("best total up to here", nums.length);
		int p2 = 0;
		int p1 = 0;
		t.var("prev2", 0);
		t.var("prev1", 0);
		t.step("int prev2 = 0;", "At each house: rob it (plus the best from two houses back) or skip it (keep the best from the house before). Neighbors can't both be robbed.");
		for (int i = 0; i < nums.length; i++)
		{
			int x = nums[i];
			houses.clear().ptr("i", i).color(i, CUR);
			best.clear().noArcs();
			int take = p2 + x;
			boolean robIt = take > p1;
			t.ask("House " + i + " has " + c(x) + ". Rob it (" + p2 + " + " + x + " = " + take + ") or skip it (keep " + p1 + ")?", robIt ? 0 : 1, robIt ? take + " beats " + p1 + "." : p1 + " is at least " + take + ".", "Rob it", "Skip it");
			int cur = Math.max(p1, take);
			best.set(i, cur).color(i, robIt ? OK : SEEN);
			if (i >= 2 && robIt)
			{
				best.arc(i - 2, i);
			}
			else if (i >= 1 && !robIt)
			{
				best.arc(i - 1, i);
			}
			if (robIt)
			{
				houses.color(i, OK);
			}
			t.var("cur", cur);
			t.step("int cur = Math.max(prev1, prev2 + x);", robIt ? "Rob it: " + c(p2 + " + " + x + " = " + take) + " beats skipping (" + p1 + ")." : "Skip it: keeping " + c(p1) + " is at least as good as " + c(take) + ".");
			p2 = p1;
			p1 = cur;
			t.var("prev2", p2);
			t.var("prev1", p1);
		}
		houses.clear().noPtr("i");
		best.noArcs();
		t.step("return prev1;", "Best haul: " + c(p1) + ". O(n) time, O(1) space.");
		return p1;
	}

	static Object rob2(Trace t, Args a)
	{
		int[] nums = a.ints(0);
		int n = nums.length;
		ArrayViz houses = t.array("houses  (in a circle: first and last are neighbors)", nums);
		if (n == 1)
		{
			houses.color(0, OK);
			t.step("return nums[0];", "Only one house: take it. " + c(nums[0]) + ".");
			return nums[0];
		}
		t.step("return Math.max(robRange(nums, 0, n - 2)", "The first and last houses touch, so you can't rob both. Run the straight-line robber twice: once without the last house, once without the first. Take the better.");
		TextViz res = t.text("results", "");
		int r1 = range(t, houses, nums, 0, n - 2, "without the last house");
		res.set("skip last: " + r1);
		int r2 = range(t, houses, nums, 1, n - 1, "without the first house");
		res.set("skip last: " + r1 + "   ·   skip first: " + r2);
		houses.clear().noPtr("i");
		int best = Math.max(r1, r2);
		t.step("return Math.max(robRange(nums, 0, n - 2)", "max(" + r1 + ", " + r2 + ") = " + c(best) + ".");
		return best;
	}

	private static int range(Trace t, ArrayViz houses, int[] nums, int from, int to, String label)
	{
		houses.clear();
		for (int k = 0; k < nums.length; k++)
		{
			if (k < from || k > to)
			{
				houses.color(k, DIM);
			}
		}
		int p2 = 0;
		int p1 = 0;
		t.var("prev2", 0);
		t.var("prev1", 0);
		t.step("private int robRange(int[] nums, int from, int to)", "Run " + label + " (gray house is left out).");
		for (int i = from; i <= to; i++)
		{
			houses.ptr("i", i);
			int take = p2 + nums[i];
			boolean robIt = take > p1;
			int cur = Math.max(p1, take);
			houses.color(i, robIt ? OK : SEEN);
			t.var("cur", cur);
			t.step("int cur = Math.max(prev1, prev2 + nums[i]);", "House " + i + ": " + (robIt ? "rob it, " + c(p2 + " + " + nums[i] + " = " + take) : "skip it, keep " + c(p1)) + ".");
			p2 = p1;
			p1 = cur;
			t.var("prev2", p2);
			t.var("prev1", p1);
		}
		t.step("return prev1;", "Best " + label + ": " + c(p1) + ".");
		return p1;
	}

	// ------------------------------------------------------------------ palindromes

	static Object longestPal(Trace t, Args a)
	{
		String s = a.str(0);
		ArrayViz arr = t.chars("s", s);
		arr.maxCell = 48;
		int bestLo = 0;
		int bestLen = 1;
		TextViz bv = t.text("best", s.isEmpty() ? "" : "\"" + s.charAt(0) + "\"");
		t.step("int bestLen = 1;", "Every palindrome mirrors around a center: one letter (odd length) or the gap between two letters (even length). Grow outward from each center while the ends match.");
		for (int c = 0; c < s.length(); c++)
		{
			for (int[] st : new int[][] { { c, c }, { c, c + 1 } })
			{
				int lo = st[0];
				int hi = st[1];
				arr.clear().noRange("grow").ptr("lo", lo).ptr("hi", Math.min(hi, s.length() - 1));
				if (bestLen > 0)
				{
					arr.range("best", bestLo, bestLo + bestLen - 1, OK);
				}
				boolean grew = false;
				while (lo >= 0 && hi < s.length() && s.charAt(lo) == s.charAt(hi))
				{
					arr.range("grow", lo, hi, CUR).ptr("lo", lo).ptr("hi", hi);
					t.step("while (lo >= 0 && hi < s.length() && s.charAt(lo) == s.charAt(hi))", c(s.substring(lo, hi + 1)) + " is a palindrome. Try one more on each side.");
					grew = true;
					lo--;
					hi++;
				}
				int len = hi - lo - 1;
				if (!grew && st[0] != st[1])
				{
					continue;
				}
				if (len > bestLen)
				{
					bestLen = len;
					bestLo = lo + 1;
					bv.set(s.substring(bestLo, bestLo + bestLen));
					arr.noRange("grow").range("best", bestLo, bestLo + bestLen - 1, OK);
					t.step("bestLo = lo + 1;", "New longest: " + c(s.substring(bestLo, bestLo + bestLen)) + " (length " + bestLen + ").");
				}
			}
		}
		arr.clear().noPtr("lo").noPtr("hi").noRange("grow");
		String res = s.substring(bestLo, bestLo + bestLen);
		t.step("return s.substring(bestLo, bestLo + bestLen);", "Longest palindrome: " + c(res) + ". 2n centers, each grows up to n: O(n²) time, O(1) space.");
		return res;
	}

	static Object countPal(Trace t, Args a)
	{
		String s = a.str(0);
		ArrayViz arr = t.chars("s", s);
		arr.maxCell = 48;
		int count = 0;
		TextViz cv = t.text("count", 0);
		t.step("int count = 0;", "Grow outward from every center (each letter, and each gap between letters). Every step that still matches is one more palindrome.");
		for (int c = 0; c < s.length(); c++)
		{
			for (int[] st : new int[][] { { c, c }, { c, c + 1 } })
			{
				int lo = st[0];
				int hi = st[1];
				int found = 0;
				while (lo >= 0 && hi < s.length() && s.charAt(lo) == s.charAt(hi))
				{
					found++;
					count++;
					cv.set(count);
					arr.clear().range("palindrome", lo, hi, OK).ptr("lo", lo).ptr("hi", hi);
					t.var("count", count);
					t.step("found++;", c(s.substring(lo, hi + 1)) + " is a palindrome. Count: " + count + ".");
					lo--;
					hi++;
				}
			}
		}
		arr.clear().noRange("palindrome").noPtr("lo").noPtr("hi");
		t.step("return count;", "Palindromic substrings: " + c(count) + ". O(n²) time, O(1) space.");
		return count;
	}

	// ------------------------------------------------------------------ decode ways

	static Object decode(Trace t, Args a)
	{
		String s = a.str(0);
		int n = s.length();
		ArrayViz digits = t.chars("s", s);
		String[] w = new String[n + 1];
		Arrays.fill(w, "");
		ArrayViz ways = t.array("ways to decode the first i digits", w);
		int p2 = 1;
		int p1 = s.charAt(0) == '0' ? 0 : 1;
		ways.set(0, 1).set(1, p1).color(0, SEEN).color(1, SEEN);
		t.step("int prev1 = s.charAt(0) == '0' ? 0 : 1;", "ways[0] = 1 (the empty start). ways[1] = 1 unless the first digit is 0 (no letter is 0).");
		for (int i = 2; i <= n; i++)
		{
			int cur = 0;
			char one = s.charAt(i - 1);
			int two = Integer.parseInt(s.substring(i - 2, i));
			digits.clear().colors(0, i - 1, SEEN).color(i - 1, CUR);
			ways.clear().noArcs();
			boolean oneOk = one != '0';
			boolean twoOk = two >= 10 && two <= 26;
			int want = (oneOk ? p1 : 0) + (twoOk ? p2 : 0);
			number(t, "Last digit " + c(one) + " (" + (oneOk ? "a letter" : "not a letter") + "), last two " + c(two) + " (" + (twoOk ? "a letter" : "not a letter") + "). ways[" + i + "]?", want,
					(oneOk ? "one digit adds ways[" + (i - 1) + "] = " + p1 : "one digit adds nothing") + "; " + (twoOk ? "two digits add ways[" + (i - 2) + "] = " + p2 : "two digits add nothing") + ".", p1 + p2 == want ? want + 1 : p1 + p2, Math.max(p1, p2) == want ? want + 2 : Math.max(p1, p2));
			if (oneOk)
			{
				cur += p1;
				ways.arc(i - 1, i);
			}
			if (twoOk)
			{
				cur += p2;
				ways.arc(i - 2, i);
				digits.color(i - 2, CUR);
			}
			ways.set(i, cur).color(i, cur == 0 ? BAD : CUR);
			t.var("cur", cur);
			t.step("if (two >= 10 && two <= 26)", "ways[" + i + "] = " + (oneOk ? p1 + " (" + c(one) + " alone)" : "0") + " + " + (twoOk ? p2 + " (" + c(two) + " as one letter)" : "0") + " = " + c(cur) + ".");
			p2 = p1;
			p1 = cur;
			t.var("prev2", p2);
			t.var("prev1", p1);
		}
		ways.clear().noArcs().color(n, OK);
		digits.clear();
		t.step("return prev1;", "Ways to decode " + c(s) + ": " + c(p1) + ". O(n).");
		return p1;
	}

	// ------------------------------------------------------------------ coin change

	static Object coins(Trace t, Args a)
	{
		int[] coins = a.ints(0);
		int amount = a.num(1);
		int[] dp = new int[amount + 1];
		Arrays.fill(dp, amount + 1);
		dp[0] = 0;
		String[] cells = new String[amount + 1];
		Arrays.fill(cells, "∞");
		cells[0] = "0";
		ArrayViz dv = t.array("fewest coins for each amount", cells);
		dv.maxCell = 48;
		Viz.StackViz coinRow = t.row("coins");
		for (int c : coins)
		{
			coinRow.push(c);
		}
		t.step("dp[0] = 0;", "dp[a] = fewest coins that add up to a. Amount 0 needs 0 coins; everything else starts as impossible (∞).");
		for (int x = 1; x <= amount; x++)
		{
			dv.clear().noArcs().ptr("a", x).color(x, CUR);
			coinRow.clear();
			int bestCoin = -1;
			StringBuilder cand = new StringBuilder();
			for (int k = 0; k < coins.length; k++)
			{
				int c = coins[k];
				if (c <= x)
				{
					dv.arc(x - c, x);
					if (dp[x - c] + 1 < dp[x])
					{
						dp[x] = dp[x - c] + 1;
						bestCoin = c;
					}
					if (cand.length() > 0)
					{
						cand.append(", ");
					}
					cand.append("coin ").append(c).append(": dp[").append(x - c).append("] + 1 = ").append(dp[x - c] > amount ? "∞" : String.valueOf(dp[x - c] + 1));
				}
			}
			if (bestCoin > 0)
			{
				coinRow.color(indexOf(coins, bestCoin), OK);
			}
			dv.set(x, dp[x] > amount ? "∞" : String.valueOf(dp[x])).color(x, dp[x] > amount ? BAD : CUR);
			t.var("a", x);
			t.step("dp[a] = Math.min(dp[a], dp[a - c] + 1);", cand.length() == 0 ? "No coin is small enough for " + x + ": still impossible." : "Amount " + x + ": try each coin as the last one (" + cand + "). Best: " + (dp[x] > amount ? "impossible" : c(dp[x])) + ".");
		}
		dv.clear().noArcs().noPtr("a").color(amount, dp[amount] > amount ? BAD : OK);
		coinRow.clear();
		int res = dp[amount] > amount ? -1 : dp[amount];
		t.step("return dp[amount] > amount ? -1 : dp[amount];", res < 0 ? "Amount " + amount + " can't be made: " + c(-1) + "." : "Fewest coins for " + amount + ": " + c(res) + ". O(amount × coins).");
		return res;
	}

	private static int indexOf(int[] a, int v)
	{
		for (int i = 0; i < a.length; i++)
		{
			if (a[i] == v)
			{
				return i;
			}
		}
		return -1;
	}

	// ------------------------------------------------------------------ max product subarray

	static Object maxProduct(Trace t, Args a)
	{
		int[] nums = a.ints(0);
		ArrayViz arr = t.array("nums", nums);
		ArrayViz hiV = t.empty("largest product ending here", nums.length);
		ArrayViz loV = t.empty("smallest product ending here", nums.length);
		int hi = nums[0];
		int lo = nums[0];
		int best = nums[0];
		TextViz bv = t.text("best", best);
		hiV.set(0, hi);
		loV.set(0, lo);
		arr.ptr("i", 0).color(0, CUR);
		t.step("int best = nums[0];", "Track both the largest and the smallest product ending at each spot: a negative number turns the smallest into the largest.");
		for (int i = 1; i < nums.length; i++)
		{
			int x = nums[i];
			int pa = hi * x;
			int pb = lo * x;
			arr.clear().ptr("i", i).color(i, CUR);
			hiV.clear();
			loV.clear();
			int nh = Math.max(x, Math.max(pa, pb));
			t.ask("x = " + c(x) + ". Largest ending here: max(x, hi×x, lo×x) = max(" + x + ", " + pa + ", " + pb + ") = ?", nh == x ? 0 : nh == pa ? 1 : 2, "The biggest of the three.", String.valueOf(x),
					String.valueOf(pa), String.valueOf(pb));
			hi = nh;
			lo = Math.min(x, Math.min(pa, pb));
			hiV.set(i, hi).color(i, CUR);
			loV.set(i, lo).color(i, ALT);
			t.var("hi", hi);
			t.var("lo", lo);
			t.step("lo = Math.min(x, Math.min(a, b));", x < 0 ? c(x) + " is negative: it flips signs, so the old smallest times it is a candidate for the new largest. Largest " + c(hi) + ", smallest " + c(lo) + "." : "Start fresh at " + c(x) + " or extend: largest " + c(hi) + ", smallest " + c(lo) + ".");
			if (hi > best)
			{
				best = hi;
				bv.set(best);
				hiV.color(i, OK);
			}
			t.var("best", best);
			t.step("best = Math.max(best, hi);", "Best so far: " + c(best) + ".");
		}
		arr.clear().noPtr("i");
		t.step("return best;", "Maximum product: " + c(best) + ". One pass, O(1) space.");
		return best;
	}

	// ------------------------------------------------------------------ word break

	static Object wordBreak(Trace t, Args a)
	{
		String s = a.str(0);
		String[] dict = a.strs(1);
		Set<String> words = new HashSet<>(Arrays.asList(dict));
		ArrayViz sv = t.chars("s", s);
		sv.maxCell = 46;
		Viz.StackViz dv = t.row("words");
		for (String w : dict)
		{
			dv.push(w);
		}
		boolean[] can = new boolean[s.length() + 1];
		String[] cells = new String[s.length() + 1];
		Arrays.fill(cells, "F");
		cells[0] = "T";
		ArrayViz cv = t.array("can[i]: can the first i letters be split?", cells);
		cv.maxCell = 46;
		can[0] = true;
		cv.color(0, OK);
		t.step("can[0] = true;", "can[i] is true if the first i letters split into words. The empty prefix splits trivially.");
		for (int i = 1; i <= s.length(); i++)
		{
			cv.clear().noArcs().ptr("i", i).color(i, CUR);
			for (int k = 0; k < i; k++)
			{
				if (can[k])
				{
					cv.color(k, OK);
				}
			}
			int hit = -1;
			for (int j = 0; j < i; j++)
			{
				if (can[j] && words.contains(s.substring(j, i)))
				{
					hit = j;
					break;
				}
			}
			yesNo(t, "Can the first " + i + " letters, " + c(s.substring(0, i)) + ", be split into words?", hit >= 0, hit >= 0 ? c(s.substring(0, hit)) + " splits, and " + c(s.substring(hit, i)) + " is a word." : "No split point j has can[j] true with s[j..i) a word.");
			if (hit >= 0)
			{
				can[i] = true;
				cv.set(i, "T").color(i, OK).arc(hit, i);
				sv.clear().noRange("word").range("word", hit, i - 1, OK);
				dv.clear();
				for (int k = 0; k < dict.length; k++)
				{
					if (dict[k].equals(s.substring(hit, i)))
					{
						dv.color(k, OK);
					}
				}
				t.step("can[i] = true;", "can[" + hit + "] is true and " + c(s.substring(hit, i)) + " is a word, so the first " + i + " letters split.");
			}
			else
			{
				sv.clear().noRange("word");
				dv.clear();
				cv.color(i, BAD);
				t.step("for (int j = 0; j < i; j++)", "No good split for " + c(s.substring(0, i)) + ".");
			}
		}
		cv.clear().noArcs().noPtr("i").color(s.length(), can[s.length()] ? OK : BAD);
		sv.noRange("word");
		t.step("return can[s.length()];", "can[" + s.length() + "] = " + c(can[s.length()]) + ". O(n²) substring checks.");
		return can[s.length()];
	}

	// ------------------------------------------------------------------ LIS

	static Object lis(Trace t, Args a)
	{
		int[] nums = a.ints(0);
		int n = nums.length;
		ArrayViz arr = t.array("nums", nums);
		ArrayViz dv = t.empty("dp[i]: longest increasing run ending at i", n);
		int[] dp = new int[n];
		int best = 0;
		TextViz bv = t.text("best", 0);
		t.step("int[] dp = new int[n];", "dp[i] = length of the longest increasing subsequence that ends with nums[i]. It extends the best earlier one with a smaller value.");
		for (int i = 0; i < n; i++)
		{
			dp[i] = 1;
			int from = -1;
			arr.clear().ptr("i", i).color(i, CUR);
			dv.clear().noArcs();
			for (int j = 0; j < i; j++)
			{
				if (nums[j] < nums[i])
				{
					arr.color(j, SEEN);
					if (dp[j] + 1 > dp[i])
					{
						dp[i] = dp[j] + 1;
						from = j;
					}
				}
				else
				{
					arr.color(j, DIM);
				}
			}
			int want = dp[i];
			if (i > 0)
			{
				number(t, "dp[" + i + "] for " + c(nums[i]) + "?", want, from < 0 ? "Nothing smaller comes before it, so it starts its own run: 1." : "Extend dp[" + from + "] = " + dp[from] + " by one.", want + 1, Math.max(1, want - 1) == want ? want + 2 : Math.max(1, want - 1));
			}
			dv.set(i, dp[i]).color(i, CUR);
			if (from >= 0)
			{
				dv.arc(from, i).color(from, OK);
			}
			t.var("i", i);
			t.var("dp[i]", dp[i]);
			t.step("dp[i] = Math.max(dp[i], dp[j] + 1);", from < 0 ? "Nothing before " + c(nums[i]) + " is smaller (blue = smaller): dp[" + i + "] = 1." : "Best smaller value to extend: " + c(nums[from]) + " at " + from + " (dp " + dp[from] + "). dp[" + i + "] = " + dp[i] + ".");
			best = Math.max(best, dp[i]);
			bv.set(best);
			t.var("best", best);
		}
		arr.clear().noPtr("i");
		dv.clear().noArcs();
		t.step("return best;", "Longest increasing subsequence: " + c(best) + ". O(n²).");
		return best;
	}

	// ------------------------------------------------------------------ unique paths

	static Object uniquePaths(Trace t, Args a)
	{
		int m = a.num(0);
		int n = a.num(1);
		GridViz g = GridViz.of("paths to each cell  (start top-left, only right or down)", m, n, "");
		t.add(g);
		int[] row = new int[n];
		Arrays.fill(row, 1);
		ArrayViz rv = t.array("row  (the only array the code keeps)", row);
		for (int c = 0; c < n; c++)
		{
			g.set(0, c, 1).color(0, c, SEEN);
		}
		for (int r = 1; r < m; r++)
		{
			g.set(r, 0, 1).color(r, 0, SEEN);
		}
		t.step("Arrays.fill(row, 1);", "Top row and left column: only one way to get there (straight line). Every other cell is reached from above or from the left.");
		for (int r = 1; r < m; r++)
		{
			for (int c = 1; c < n; c++)
			{
				g.noArrows().arrow(r - 1, c, r, c).arrow(r, c - 1, r, c);
				int v = row[c] + row[c - 1];
				if (r == 1 && c <= 2 || (r == m - 1 && c == n - 1))
				{
					number(t, "Paths to (" + r + ", " + c + ") = above (" + row[c] + ") + left (" + row[c - 1] + ") = ?", v, "Add the two ways in.", Math.max(row[c], row[c - 1]), v + 1);
				}
				row[c] = v;
				g.set(r, c, v).color(r, c, CUR);
				rv.clear().set(c, v).color(c, CUR).color(c - 1, SEEN);
				t.step("row[c] += row[c - 1];", "(" + r + ", " + c + "): " + v + " paths = from above + from the left. In the code, row[c] still holds the cell above, so it just adds row[c - 1].");
				g.color(r, c, SEEN);
			}
		}
		g.noArrows().color(m - 1, n - 1, OK);
		rv.clear().color(n - 1, OK);
		t.step("return row[n - 1];", "Paths to the bottom-right: " + c(row[n - 1]) + ". O(m × n) time, O(n) space.");
		return row[n - 1];
	}

	// ------------------------------------------------------------------ LCS

	static Object lcs(Trace t, Args a)
	{
		String x = a.str(0);
		String y = a.str(1);
		int m = x.length();
		int n = y.length();
		int[][] dp = new int[m + 1][n + 1];
		GridViz g = GridViz.of("dp[i][j]: LCS of the first i letters of text1 and the first j of text2", m + 1, n + 1, 0);
		g.rowHead = new String[m + 1];
		g.colHead = new String[n + 1];
		g.rowHead[0] = "";
		g.colHead[0] = "";
		for (int i = 1; i <= m; i++)
		{
			g.rowHead[i] = String.valueOf(x.charAt(i - 1));
		}
		for (int j = 1; j <= n; j++)
		{
			g.colHead[j] = String.valueOf(y.charAt(j - 1));
		}
		for (int i = 0; i <= m; i++)
		{
			g.color(i, 0, DIM);
		}
		for (int j = 0; j <= n; j++)
		{
			g.color(0, j, DIM);
		}
		t.add(g);
		t.step("int[][] dp = new int[m + 1][n + 1];", "Row and column 0 are empty prefixes: LCS 0. Fill the rest row by row.");
		for (int i = 1; i <= m; i++)
		{
			for (int j = 1; j <= n; j++)
			{
				g.noArrows();
				boolean match = x.charAt(i - 1) == y.charAt(j - 1);
				if (match)
				{
					dp[i][j] = dp[i - 1][j - 1] + 1;
					g.arrow(i - 1, j - 1, i, j);
				}
				else
				{
					dp[i][j] = Math.max(dp[i - 1][j], dp[i][j - 1]);
					if (dp[i - 1][j] >= dp[i][j - 1])
					{
						g.arrow(i - 1, j, i, j);
					}
					else
					{
						g.arrow(i, j - 1, i, j);
					}
				}
				g.set(i, j, dp[i][j]).color(i, j, match ? OK : CUR).mark("cell", i, j, CUR);
				if (i == 1 && j <= 2 || i == m && j == n || (i == 2 && j == 1))
				{
					yesNo(t, "Do " + c(x.charAt(i - 1)) + " and " + c(y.charAt(j - 1)) + " match?", match, match ? "Same letter: use it, diagonal + 1." : "Different: take the better of dropping one letter.");
				}
				t.step(match ? "dp[i][j] = dp[i - 1][j - 1] + 1;" : "dp[i][j] = Math.max(dp[i - 1][j], dp[i][j - 1]);",
						match ? c(x.charAt(i - 1)) + " = " + c(y.charAt(j - 1)) + ": use the pair. Diagonal " + dp[i - 1][j - 1] + " + 1 = " + dp[i][j] + "."
								: c(x.charAt(i - 1)) + " ≠ " + c(y.charAt(j - 1)) + ": drop one letter. max(above " + dp[i - 1][j] + ", left " + dp[i][j - 1] + ") = " + dp[i][j] + ".");
				g.color(i, j, match ? WIN : SEEN);
			}
		}
		g.noArrows().noMark("cell").color(m, n, OK);
		t.step("return dp[m][n];", "LCS length: " + c(dp[m][n]) + ". O(m × n).");
		return dp[m][n];
	}
}
