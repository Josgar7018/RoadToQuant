package roadToQuant;

import static roadToQuant.Tracers.c;
import static roadToQuant.Tracers.yesNo;
import static roadToQuant.Viz.ALT;
import static roadToQuant.Viz.BAD;
import static roadToQuant.Viz.CUR;
import static roadToQuant.Viz.DIM;
import static roadToQuant.Viz.OK;
import static roadToQuant.Viz.SEEN;
import static roadToQuant.Viz.WIN;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Deque;
import java.util.List;
import java.util.Map;

import roadToQuant.Trace.Args;
import roadToQuant.Viz.ArrayViz;
import roadToQuant.Viz.BarsViz;
import roadToQuant.Viz.MapViz;
import roadToQuant.Viz.StackViz;
import roadToQuant.Viz.TextViz;

/** Two pointers, sliding window, stack and binary search walkthroughs. */
final class TracersPointers {

	private TracersPointers()
	{
	}

	static void reg(Map<String, Tracer> m)
	{
		m.put("valid-palindrome", TracersPointers::palindrome);
		m.put("3sum", TracersPointers::threeSum);
		m.put("container-with-most-water", TracersPointers::container);
		m.put("best-time-to-buy-and-sell-stock", TracersPointers::stock);
		m.put("longest-substring-without-repeating-characters", TracersPointers::longestSubstring);
		m.put("longest-repeating-character-replacement", TracersPointers::replacement);
		m.put("minimum-window-substring", TracersPointers::minWindow);
		m.put("valid-parentheses", TracersPointers::parentheses);
		m.put("find-minimum-in-rotated-sorted-array", TracersPointers::findMin);
		m.put("search-in-rotated-sorted-array", TracersPointers::searchRotated);
	}

	static Object palindrome(Trace t, Args a)
	{
		String s = a.str(0);
		ArrayViz arr = t.chars("s", s);
		arr.maxCell = 44;
		int i = 0;
		int j = s.length() - 1;
		arr.ptr("i", i).ptr("j", Math.max(j, 0));
		t.step("int j = s.length() - 1;", "Compare from both ends toward the middle, skipping anything that isn't a letter or digit.");
		while (i < j)
		{
			while (i < j && !Character.isLetterOrDigit(s.charAt(i)))
			{
				arr.color(i, DIM);
				i++;
				arr.ptr("i", i);
				t.step("i++;", "Not a letter or digit: skip it from the left.");
			}
			while (i < j && !Character.isLetterOrDigit(s.charAt(j)))
			{
				arr.color(j, DIM);
				j--;
				arr.ptr("j", j);
				t.step("j--;", "Not a letter or digit: skip it from the right.");
			}
			char x = Character.toLowerCase(s.charAt(i));
			char y = Character.toLowerCase(s.charAt(j));
			t.var("s[i]", s.charAt(i));
			t.var("s[j]", s.charAt(j));
			yesNo(t, "Do " + c(s.charAt(i)) + " and " + c(s.charAt(j)) + " match (ignoring case)?", x == y, x == y ? "Same letter once lowercased." : "They're different letters.");
			if (x != y)
			{
				arr.color(i, BAD).color(j, BAD);
				t.step("if (Character.toLowerCase", c(s.charAt(i)) + " vs " + c(s.charAt(j)) + ": different. Not a palindrome, return `false`.");
				return false;
			}
			arr.color(i, OK).color(j, OK);
			t.step("if (Character.toLowerCase", c(s.charAt(i)) + " matches " + c(s.charAt(j)) + ". Move both pointers inward.");
			i++;
			j--;
			arr.ptr("i", i).ptr("j", Math.max(j, 0));
			t.var("i", i);
			t.var("j", j);
		}
		t.step("return true;", "The pointers met without a mismatch: it's a palindrome. O(n) time, O(1) space.");
		return true;
	}

	static Object threeSum(Trace t, Args a)
	{
		int[] nums = a.ints(0);
		int[] sorted = nums.clone();
		Arrays.sort(sorted);
		ArrayViz arr = t.array("nums", nums);
		StackViz out = t.row("triplets found");
		List<List<Integer>> res = new ArrayList<>();
		t.step("public List<List<Integer>> threeSum", "Find every triplet that sums to 0, with no repeats.");
		for (int k = 0; k < sorted.length; k++)
		{
			arr.set(k, sorted[k]);
		}
		t.step("Arrays.sort(nums);", "Sort first. Now for each first number, the other two can be found with two pointers, and equal values sit next to each other (easy to skip).");
		nums = sorted;
		for (int i = 0; i < nums.length - 2; i++)
		{
			arr.clear().colors(0, i - 1, DIM).ptr("i", i).color(i, CUR).noPtr("lo").noPtr("hi");
			t.var("i", i);
			if (i > 0 && nums[i] == nums[i - 1])
			{
				t.step("continue;", c(nums[i]) + " was already the first number last round. Skip it, or we'd find the same triplets again.");
				continue;
			}
			int lo = i + 1;
			int hi = nums.length - 1;
			arr.ptr("lo", lo).ptr("hi", hi);
			t.step("int hi = nums.length - 1;", "First number " + c(nums[i]) + ". Now find two more that sum to " + c(-nums[i]) + " with `lo` and `hi`.");
			while (lo < hi)
			{
				int sum = nums[i] + nums[lo] + nums[hi];
				arr.clear().colors(0, i - 1, DIM).color(i, CUR).color(lo, ALT).color(hi, ALT);
				t.var("lo", lo);
				t.var("hi", hi);
				t.var("sum", sum);
				t.ask("sum = " + c(nums[i] + " + " + nums[lo] + " + " + nums[hi] + " = " + sum) + ". What happens next?", sum < 0 ? 0 : sum > 0 ? 1 : 2,
						sum < 0 ? "Too small: moving `lo` right picks a bigger number." : sum > 0 ? "Too big: moving `hi` left picks a smaller number." : "It's exactly 0: a triplet!",
						"`lo` moves right", "`hi` moves left", "Record the triplet");
				if (sum < 0)
				{
					t.step("lo++;", "sum = " + c(sum) + " is below 0. The array is sorted, so move `lo` right to get bigger.");
					lo++;
				}
				else if (sum > 0)
				{
					t.step("hi--;", "sum = " + c(sum) + " is above 0. Move `hi` left to get smaller.");
					hi--;
				}
				else
				{
					res.add(Arrays.asList(nums[i], nums[lo], nums[hi]));
					out.push(Arrays.asList(nums[i], nums[lo], nums[hi])).color(out.size() - 1, OK);
					arr.color(i, OK).color(lo, OK).color(hi, OK);
					t.step("out.add(Arrays.asList(nums[i], nums[lo], nums[hi]));", "sum is 0: record " + c(Arrays.asList(nums[i], nums[lo], nums[hi])) + ".");
					out.clear();
					while (lo < hi && nums[lo] == nums[lo + 1])
					{
						lo++;
					}
					while (lo < hi && nums[hi] == nums[hi - 1])
					{
						hi--;
					}
					lo++;
					hi--;
					t.step("lo++;@3", "Move both pointers past any copies of these values so the same triplet isn't found twice.");
				}
				arr.ptr("lo", Math.min(lo, nums.length - 1)).ptr("hi", Math.max(hi, 0));
			}
		}
		arr.clear().noPtr("i").noPtr("lo").noPtr("hi");
		t.step("return out;", res.size() + (res.size() == 1 ? " triplet" : " triplets") + ". Sorting is O(n log n) and the two-pointer scans are O(n²) in total.");
		return res;
	}

	static Object container(Trace t, Args a)
	{
		int[] h = a.ints(0);
		BarsViz bars = t.bars("height", h);
		int i = 0;
		int j = h.length - 1;
		int best = 0;
		TextViz bestV = t.text("best", 0);
		bars.ptr("i", i).ptr("j", j);
		t.step("int j = height.length - 1;", "Start with the widest container: walls at both ends. Water = shorter wall × width.");
		while (i < j)
		{
			int water = Math.min(h[i], h[j]) * (j - i);
			bars.clear().color(i, CUR).color(j, CUR).water(i, j, Math.min(h[i], h[j]), water > best ? OK : SEEN);
			t.var("i", i);
			t.var("j", j);
			t.var("water", water);
			t.step("int water = Math.min(height[i], height[j]) * (j - i);", "Walls " + h[i] + " and " + h[j] + ", width " + (j - i) + ": water = " + c(Math.min(h[i], h[j]) + " × " + (j - i) + " = " + water) + ".");
			if (water > best)
			{
				best = water;
				bestV.set(best);
				t.var("best", best);
				t.step("best = Math.max(best, water);", "New best: " + c(best) + ".");
			}
			t.ask("Which wall moves inward?", h[i] < h[j] ? 0 : 1, h[i] < h[j] ? "The left wall (" + h[i] + ") is shorter. It caps the water, so keeping it can't help." : "The right wall (" + h[j] + ") is not taller than the left, so it moves.",
					"Left wall (i)", "Right wall (j)");
			if (h[i] < h[j])
			{
				bars.color(i, DIM);
				i++;
				bars.ptr("i", i);
				t.step("i++;", "The left wall is shorter, so it limits every narrower container that keeps it. Drop it: move `i` right.");
			}
			else
			{
				bars.color(j, DIM);
				j--;
				bars.ptr("j", j);
				t.step("j--;", "The right wall is shorter (or equal). Drop it: move `j` left.");
			}
		}
		bars.clear().noPtr("i").noPtr("j").water = null;
		t.step("return best;", "Pointers met. Most water: " + c(best) + ". One pass, O(n).");
		return best;
	}

	static Object stock(Trace t, Args a)
	{
		int[] prices = a.ints(0);
		BarsViz bars = t.bars("prices", prices);
		int min = Integer.MAX_VALUE;
		int best = 0;
		int buyDay = -1;
		TextViz bestV = t.text("best profit", 0);
		t.step("int minSoFar = Integer.MAX_VALUE;", "Sell on some day, having bought on the cheapest day before it. Track the lowest price so far.");
		for (int d = 0; d < prices.length; d++)
		{
			int p = prices[d];
			bars.clear().ptr("day", d).color(d, CUR);
			if (buyDay >= 0)
			{
				bars.color(buyDay, ALT);
			}
			t.var("p", p);
			yesNo(t, "Price today is " + c(p) + ". Is this a new cheapest day?", p < min, p < min ? "It's lower than " + (min == Integer.MAX_VALUE ? "anything so far" : c(min)) + "." : c(min) + " is still cheaper.");
			if (p < min)
			{
				min = p;
				buyDay = d;
				bars.color(d, ALT).line(min, "cheapest so far");
				t.var("minSoFar", min);
				t.step("minSoFar = Math.min(minSoFar, p);", "New cheapest price: " + c(min) + ". Buying here is the best plan for any later sale.");
			}
			int profit = p - min;
			t.var("profit today", profit);
			if (profit > best)
			{
				best = profit;
				bestV.set(best);
				bars.color(d, OK);
				t.var("best", best);
				t.step("best = Math.max(best, p - minSoFar);", "Selling today earns " + c(p + " - " + min + " = " + profit) + ". New best!");
			}
			else
			{
				t.step("best = Math.max(best, p - minSoFar);", "Selling today would earn " + c(profit) + ", not better than " + c(best) + ".");
			}
		}
		bars.clear().noPtr("day");
		t.step("return best;", "Best profit: " + c(best) + ". One pass, O(n) time, O(1) space.");
		return best;
	}

	static Object longestSubstring(Trace t, Args a)
	{
		String s = a.str(0);
		ArrayViz arr = t.chars("s", s);
		arr.maxCell = 46;
		MapViz lastV = t.map("last  (char → index + 1)");
		int[] last = new int[128];
		int left = 0;
		int best = 0;
		TextViz bestV = t.text("best", 0);
		t.step("int[] last = new int[128];", "Grow a window to the right. If the new character is already inside the window, jump `left` past its last copy.");
		for (int right = 0; right < s.length(); right++)
		{
			char ch = s.charAt(right);
			arr.clear().ptr("right", right).color(right, CUR);
			lastV.clear();
			t.var("right", right);
			t.var("c", ch);
			boolean jump = last[ch] > left;
			yesNo(t, "The window is " + c(s.substring(left, right)) + " and the next char is " + c(ch) + ". Does `left` jump?", jump,
					jump ? c(ch) + " is already in the window, so `left` moves past its last copy." : c(ch) + " isn't in the window.");
			if (jump)
			{
				lastV.color(String.valueOf(ch), BAD);
				arr.color(last[ch] - 1, BAD);
			}
			left = Math.max(left, last[ch]);
			arr.ptr("left", left).range("window", left, right, WIN);
			t.var("left", left);
			t.step("left = Math.max(left, last[c]);", jump ? c(ch) + " was at index " + (last[ch] - 1) + ", inside the window. Jump `left` to " + left + "." : c(ch) + " isn't in the window, so `left` stays at " + left + ".");
			last[ch] = right + 1;
			lastV.put(String.valueOf(ch), right + 1).color(String.valueOf(ch), CUR);
			int len = right - left + 1;
			if (len > best)
			{
				best = len;
				bestV.set(best);
			}
			t.var("best", best);
			t.step("best = Math.max(best, right - left + 1);", "Window " + c(s.substring(left, right + 1)) + " has length " + len + ". Best: " + best + ".");
		}
		arr.clear().noPtr("right").noPtr("left").noRange("window");
		lastV.clear();
		t.step("return best;", "Longest substring without repeats: " + best + ". `left` only moves forward, so O(n).");
		return best;
	}

	static Object replacement(Trace t, Args a)
	{
		String s = a.str(0);
		int k = a.num(1);
		ArrayViz arr = t.chars("s", s);
		arr.maxCell = 46;
		MapViz countV = t.map("count in window");
		int[] count = new int[26];
		int left = 0;
		int top = 0;
		int best = 0;
		TextViz bestV = t.text("best", 0);
		t.var("k", k);
		t.step("int[] count = new int[26];", "A window is fine if (length - count of its most common letter) ≤ k: that's how many letters we'd change.");
		for (int right = 0; right < s.length(); right++)
		{
			char ch = s.charAt(right);
			count[ch - 'A']++;
			top = Math.max(top, count[ch - 'A']);
			arr.clear().ptr("right", right).ptr("left", left).range("window", left, right, WIN).color(right, CUR);
			countV.clear().put(String.valueOf(ch), count[ch - 'A']).color(String.valueOf(ch), CUR);
			t.var("right", right);
			t.var("top", top);
			int change = right - left + 1 - top;
			t.var("to change", change);
			yesNo(t, "Window " + c(s.substring(left, right + 1)) + ": length " + (right - left + 1) + ", most common letter count " + top + ". Is it still OK with k = " + k + "?", change <= k,
					change + " letters would need changing, and k is " + k + ".");
			t.step("top = Math.max(top, ++count[s.charAt(right) - 'A']);", "Add " + c(ch) + ". Its count is " + count[ch - 'A'] + "; the top count is " + top + ". Letters to change: " + change + ".");
			if (change > k)
			{
				char lc = s.charAt(left);
				count[lc - 'A']--;
				countV.put(String.valueOf(lc), count[lc - 'A']).color(String.valueOf(lc), BAD);
				arr.color(left, BAD);
				left++;
				arr.ptr("left", left).range("window", left, right, WIN);
				t.var("left", left);
				t.step("left++;", "That's more than k = " + k + ". Slide the window: drop " + c(lc) + " from the left. (The window never shrinks, it just shifts.)");
			}
			int len = right - left + 1;
			if (len > best)
			{
				best = len;
				bestV.set(best);
			}
			t.var("best", best);
			t.step("best = Math.max(best, right - left + 1);", "Window length " + len + ". Best: " + best + ".");
		}
		arr.clear().noPtr("left").noPtr("right").noRange("window");
		countV.clear();
		t.step("return best;", "Longest fixable window: " + best + ". O(n) time, 26 counters.");
		return best;
	}

	static Object minWindow(Trace t, Args a)
	{
		String s = a.str(0);
		String u = a.str(1);
		ArrayViz arr = t.chars("s", s);
		arr.maxCell = 44;
		MapViz needV = t.map("need  (still needed; negative = extra)");
		int[] need = new int[128];
		for (char ch : u.toCharArray())
		{
			need[ch]++;
		}
		for (char ch : u.toCharArray())
		{
			needV.put(String.valueOf(ch), need[ch]);
		}
		int missing = u.length();
		int left = 0;
		int bestStart = 0;
		int bestLen = Integer.MAX_VALUE;
		TextViz bestV = t.text("best window", "none yet");
		t.var("missing", missing);
		t.step("need[c]++;", "Count what `t` needs. `missing` = how many of those characters the window still lacks.");
		for (int right = 0; right < s.length(); right++)
		{
			char ch = s.charAt(right);
			arr.clear().ptr("right", right).ptr("left", left).range("window", left, right, WIN).color(right, CUR);
			needV.clear();
			boolean useful = need[ch] > 0;
			need[ch]--;
			if (u.indexOf(ch) >= 0)
			{
				needV.put(String.valueOf(ch), need[ch]).color(String.valueOf(ch), useful ? OK : CUR);
			}
			if (useful)
			{
				missing--;
			}
			t.var("right", right);
			t.var("missing", missing);
			t.step("if (need[s.charAt(right)]-- > 0)", useful ? "Add " + c(ch) + ": we needed it. Still missing: " + missing + "." : "Add " + c(ch) + ": not needed right now.");
			while (missing == 0)
			{
				arr.clear().ptr("right", right).ptr("left", left).range("window", left, right, OK);
				if (right - left + 1 < bestLen)
				{
					bestLen = right - left + 1;
					bestStart = left;
					bestV.set(s.substring(bestStart, bestStart + bestLen));
					t.step("bestStart = left;", "The window " + c(s.substring(left, right + 1)) + " covers everything. Smallest so far (" + bestLen + "). Now try shrinking it from the left.");
				}
				char lc = s.charAt(left);
				boolean drop = need[lc] + 1 > 0;
				yesNo(t, "Drop " + c(lc) + " from the left. Will the window still cover `t`?", !drop, drop ? c(lc) + " was one we needed, so a character goes missing." : c(lc) + " was extra.");
				need[lc]++;
				if (u.indexOf(lc) >= 0)
				{
					needV.clear().put(String.valueOf(lc), need[lc]).color(String.valueOf(lc), drop ? BAD : CUR);
				}
				if (drop)
				{
					missing++;
				}
				arr.color(left, drop ? BAD : DIM);
				left++;
				t.var("left", left);
				t.var("missing", missing);
				arr.ptr("left", left).range("window", left, right, drop ? WIN : OK);
				t.step("left++;", drop ? "Dropped " + c(lc) + ", which we needed. Missing: " + missing + ". Grow to the right again." : "Dropped extra " + c(lc) + ". Still covered, keep shrinking.");
			}
		}
		arr.clear().noPtr("left").noPtr("right").noRange("window");
		String res = bestLen == Integer.MAX_VALUE ? "" : s.substring(bestStart, bestStart + bestLen);
		if (!res.isEmpty())
		{
			arr.range("best", bestStart, bestStart + bestLen - 1, OK);
		}
		t.step("return bestLen == Integer.MAX_VALUE", res.isEmpty() ? "No window covers `t`: return `\"\"`." : "Smallest window: " + c(res) + ". Each pointer moves at most n times: O(n).");
		return res;
	}

	static Object parentheses(Trace t, Args a)
	{
		String s = a.str(0);
		ArrayViz arr = t.chars("s", s);
		arr.maxCell = 48;
		StackViz st = t.stack("stack  (closers we expect)");
		st.beside = true;
		Deque<Character> stack = new ArrayDeque<>();
		t.step("Deque<Character> stack", "Every opener promises a matching closer later, and the most recent opener must close first. A stack fits that.");
		for (int i = 0; i < s.length(); i++)
		{
			char ch = s.charAt(i);
			arr.clear().ptr("c", i).color(i, CUR);
			st.clear();
			if (ch == '(' || ch == '[' || ch == '{')
			{
				char close = ch == '(' ? ')' : ch == '[' ? ']' : '}';
				stack.push(close);
				st.push(String.valueOf(close));
				arr.color(i, SEEN);
				t.step(ch == '(' ? "stack.push(')');" : ch == '[' ? "stack.push(']');" : "stack.push('}');", "Opener " + c(ch) + ": push the closer we now expect, " + c(close) + ".");
			}
			else
			{
				boolean ok = !stack.isEmpty() && stack.peek() == ch;
				yesNo(t, "Next is " + c(ch) + ". Does it match the top of the stack?", ok, stack.isEmpty() ? "The stack is empty: nothing is open." : "The top is " + c(stack.peek()) + ".");
				if (!ok)
				{
					arr.color(i, BAD);
					if (!stack.isEmpty())
					{
						st.color(st.size() - 1, BAD);
					}
					t.step("else if (stack.isEmpty() || stack.pop() != c)", stack.isEmpty() ? c(ch) + " closes nothing: return `false`." : "Expected " + c(stack.peek()) + " but got " + c(ch) + ": return `false`.");
					return false;
				}
				stack.pop();
				st.color(st.size() - 1, OK);
				arr.color(i, OK);
				t.step("else if (stack.isEmpty() || stack.pop() != c)", c(ch) + " matches the top. Pop it.");
				st.pop();
			}
		}
		arr.clear().noPtr("c");
		boolean ok = stack.isEmpty();
		t.step("return stack.isEmpty();", ok ? "Everything opened was closed: `true`." : stack.size() + " opener(s) never closed: `false`.");
		return ok;
	}

	static Object findMin(Trace t, Args a)
	{
		int[] nums = a.ints(0);
		BarsViz bars = t.bars("nums", nums);
		int lo = 0;
		int hi = nums.length - 1;
		bars.ptr("lo", lo).ptr("hi", hi);
		t.step("int hi = nums.length - 1;", "A sorted array was rotated, so it climbs, drops once, then climbs again. The minimum is right after the drop. Binary search for the drop.");
		while (lo < hi)
		{
			int mid = lo + (hi - lo) / 2;
			bars.clear().ptr("lo", lo).ptr("hi", hi).ptr("mid", mid).color(mid, CUR);
			for (int k = 0; k < nums.length; k++)
			{
				if (k < lo || k > hi)
				{
					bars.color(k, DIM);
				}
			}
			t.var("lo", lo);
			t.var("mid", mid);
			t.var("hi", hi);
			boolean right = nums[mid] > nums[hi];
			t.ask("nums[mid] = " + c(nums[mid]) + ", nums[hi] = " + c(nums[hi]) + ". Where is the minimum?", right ? 0 : 1,
					right ? "mid is bigger than hi, so the drop happens somewhere after mid." : "mid..hi is sorted, so nothing right of mid is smaller than nums[mid].",
					"Right of mid", "At mid or left of it");
			t.step("int mid = lo + (hi - lo) / 2;", "Look at the middle: " + c(nums[mid]) + " vs the right end " + c(nums[hi]) + ".");
			if (right)
			{
				lo = mid + 1;
				t.step("lo = mid + 1;", c(nums[mid]) + " > " + c(nums[hi]) + ": the drop is right of mid. Throw away the left half.");
			}
			else
			{
				hi = mid;
				t.step("hi = mid;", c(nums[mid]) + " ≤ " + c(nums[hi]) + ": mid..hi climbs, so the minimum is at mid or left. Keep mid.");
			}
		}
		bars.clear().noPtr("mid").ptr("lo", lo).noPtr("hi").color(lo, OK);
		for (int k = 0; k < nums.length; k++)
		{
			if (k != lo)
			{
				bars.color(k, DIM);
			}
		}
		t.step("return nums[lo];", "One element left: the minimum is " + c(nums[lo]) + ". O(log n).");
		return nums[lo];
	}

	static Object searchRotated(Trace t, Args a)
	{
		int[] nums = a.ints(0);
		int target = a.num(1);
		ArrayViz arr = t.array("nums", nums);
		int lo = 0;
		int hi = nums.length - 1;
		t.var("target", target);
		arr.range("search space", lo, hi, WIN);
		t.step("int hi = nums.length - 1;", "Binary search for " + c(target) + ". One half around mid is always sorted; check whether the target lies in that sorted half.");
		while (lo <= hi)
		{
			int mid = lo + (hi - lo) / 2;
			arr.clear().ptr("lo", lo).ptr("hi", hi).ptr("mid", mid).range("search space", lo, hi, WIN).color(mid, CUR);
			for (int k = 0; k < nums.length; k++)
			{
				if (k < lo || k > hi)
				{
					arr.color(k, DIM);
				}
			}
			t.var("lo", lo);
			t.var("mid", mid);
			t.var("hi", hi);
			t.step("int mid = lo + (hi - lo) / 2;", "mid = " + mid + ", nums[mid] = " + c(nums[mid]) + ".");
			if (nums[mid] == target)
			{
				arr.color(mid, OK);
				t.step("return mid;", "Found " + c(target) + " at index " + mid + ". O(log n).");
				return mid;
			}
			boolean leftSorted = nums[lo] <= nums[mid];
			t.ask("Which half is sorted?", leftSorted ? 0 : 1, leftSorted ? c(nums[lo] + " ≤ " + nums[mid]) + ", so lo..mid climbs with no drop." : c(nums[lo] + " > " + nums[mid]) + ", so the drop is in the left half; the right half is sorted.",
					"Left half (lo..mid)", "Right half (mid..hi)");
			if (leftSorted)
			{
				arr.colors(lo, mid - 1, SEEN);
				t.step("if (nums[lo] <= nums[mid])", "Left half " + c(nums[lo] + ".." + nums[mid]) + " is sorted.");
				if (nums[lo] <= target && target < nums[mid])
				{
					hi = mid - 1;
					t.step("hi = mid - 1;", c(target) + " is inside " + c("[" + nums[lo] + ", " + nums[mid] + ")") + ": search left.");
				}
				else
				{
					lo = mid + 1;
					t.step("lo = mid + 1;@1", c(target) + " isn't in the sorted left half: search right.");
				}
			}
			else
			{
				arr.colors(mid + 1, hi, SEEN);
				t.step("} else {", "Right half " + c(nums[mid] + ".." + nums[hi]) + " is sorted.");
				if (nums[mid] < target && target <= nums[hi])
				{
					lo = mid + 1;
					t.step("lo = mid + 1;@2", c(target) + " is inside " + c("(" + nums[mid] + ", " + nums[hi] + "]") + ": search right.");
				}
				else
				{
					hi = mid - 1;
					t.step("hi = mid - 1;@2", c(target) + " isn't in the sorted right half: search left.");
				}
			}
		}
		arr.clear().noPtr("mid").noRange("search space");
		t.step("return -1;", "The search space is empty: " + c(target) + " isn't there. Return " + c(-1) + ".");
		return -1;
	}
}
