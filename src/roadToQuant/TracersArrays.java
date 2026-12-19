package roadToQuant;

import static roadToQuant.Tracers.c;
import static roadToQuant.Tracers.number;
import static roadToQuant.Tracers.yesNo;
import static roadToQuant.Viz.CUR;
import static roadToQuant.Viz.DIM;
import static roadToQuant.Viz.OK;
import static roadToQuant.Viz.BAD;
import static roadToQuant.Viz.SEEN;
import static roadToQuant.Viz.ALT;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

import roadToQuant.Trace.Args;
import roadToQuant.Viz.ArrayViz;
import roadToQuant.Viz.MapViz;
import roadToQuant.Viz.StackViz;
import roadToQuant.Viz.TextViz;

/** Arrays & Hashing walkthroughs. */
final class TracersArrays {

	private TracersArrays()
	{
	}

	static void reg(Map<String, Tracer> m)
	{
		m.put("contains-duplicate", TracersArrays::containsDuplicate);
		m.put("valid-anagram", TracersArrays::validAnagram);
		m.put("two-sum", TracersArrays::twoSum);
		m.put("group-anagrams", TracersArrays::groupAnagrams);
		m.put("top-k-frequent-elements", TracersArrays::topK);
		m.put("product-of-array-except-self", TracersArrays::product);
		m.put("encode-and-decode-strings", TracersArrays::codec);
		m.put("longest-consecutive-sequence", TracersArrays::longestConsecutive);
	}

	static Object containsDuplicate(Trace t, Args a)
	{
		int[] nums = a.ints(0);
		ArrayViz arr = t.array("nums", nums);
		MapViz seen = t.set("seen  (HashSet)");
		Map<Integer, Integer> where = new HashMap<>();
		t.step("Set<Integer> seen", "Walk the array once and keep every value in a hash set. A value that's already there is a duplicate.");
		for (int i = 0; i < nums.length; i++)
		{
			int x = nums[i];
			arr.clear().ptr("x", i).color(i, CUR);
			seen.clear();
			t.var("x", x);
			yesNo(t, "Next value is " + c(x) + ". Is it already in `seen`?", where.containsKey(x),
					where.containsKey(x) ? c(x) + " was added at index " + where.get(x) + "." : "We haven't passed a " + c(x) + " yet.");
			if (where.containsKey(x))
			{
				int j = where.get(x);
				arr.color(j, BAD).color(i, BAD);
				seen.color(x, BAD);
				t.step("if (!seen.add(x))", "`seen.add(" + x + ")` returns false: " + c(x) + " is already in the set (index " + j + ").");
				t.step("return true;", "Duplicate found, return `true`. We never had to look at the rest.");
				return true;
			}
			where.put(x, i);
			seen.add(x).color(x, SEEN);
			arr.color(i, SEEN);
			t.step("if (!seen.add(x))", "`seen.add(" + x + ")` returns true: " + c(x) + " is new, so it goes in the set. O(1) per check.");
		}
		arr.clear().noPtr("x");
		seen.clear();
		t.step("return false;", "Every value was new. No duplicates: return `false`. One pass, O(n) time, O(n) space.");
		return false;
	}

	static Object validAnagram(Trace t, Args a)
	{
		String s = a.str(0);
		String u = a.str(1);
		ArrayViz sa = t.chars("s", s);
		ArrayViz ta = t.chars("t", u);
		String[] heads = new String[26];
		for (int i = 0; i < 26; i++)
		{
			heads[i] = String.valueOf((char) ('a' + i));
		}
		int[] count = new int[26];
		ArrayViz ca = t.array("count  (one slot per letter)", count);
		ca.heads = heads;
		ca.maxCell = 34;
		t.step("public boolean isAnagram", "An anagram uses exactly the same letters. Count letters up for `s` and down for `t`; every count should end at 0.");
		if (s.length() != u.length())
		{
			sa.colors(0, s.length() - 1, BAD);
			ta.colors(0, u.length() - 1, BAD);
			t.step("if (s.length() != t.length())", "Different lengths (" + s.length() + " vs " + u.length() + "): can't be anagrams. Return `false`.");
			return false;
		}
		for (int i = 0; i < s.length(); i++)
		{
			int x = s.charAt(i) - 'a';
			int y = u.charAt(i) - 'a';
			sa.clear().ptr("i", i).color(i, OK);
			ta.clear().ptr("i", i).color(i, BAD);
			ca.clear();
			int after = count[x] + 1 - (x == y ? 1 : 0);
			number(t, "After this step, what will count['" + s.charAt(i) + "'] be?", after,
					x == y ? "Both strings have '" + s.charAt(i) + "' here: +1 then -1 cancels out." : "Only `s` adds a '" + s.charAt(i) + "' here, so it goes up by 1.",
					after - 1, after + 1);
			count[x]++;
			count[y]--;
			ca.set(x, count[x]).set(y, count[y]).color(x, OK).color(y, x == y ? OK : BAD);
			t.var("i", i);
			t.step("count[t.charAt(i) - 'a']--;", "'" + s.charAt(i) + "' from `s` adds 1, '" + u.charAt(i) + "' from `t` takes 1 away.");
		}
		sa.clear().noPtr("i");
		ta.clear().noPtr("i");
		ca.clear();
		for (int k = 0; k < 26; k++)
		{
			if (count[k] != 0)
			{
				ca.color(k, BAD);
				t.step("if (c != 0)", "count['" + heads[k] + "'] is " + count[k] + ", not 0: the letters don't match. Return `false`.");
				return false;
			}
		}
		ca.colors(0, 25, OK);
		t.step("return true;", "Every count is back to 0, so `t` uses exactly the letters of `s`. Return `true`. O(n) time, O(1) space (26 slots).");
		return true;
	}

	static Object twoSum(Trace t, Args a)
	{
		int[] nums = a.ints(0);
		int target = a.num(1);
		ArrayViz arr = t.array("nums", nums);
		MapViz seen = t.map("seen  (value → index)");
		Map<Integer, Integer> m = new HashMap<>();
		t.var("target", target);
		t.step("Map<Integer, Integer> seen", "Find two numbers that add to " + c(target) + ". As we walk, we remember each number's index in a hash map.");
		for (int i = 0; i < nums.length; i++)
		{
			int need = target - nums[i];
			arr.clear().ptr("i", i).color(i, CUR);
			for (int j : m.values())
			{
				arr.color(j, SEEN);
			}
			seen.clear();
			t.var("i", i);
			t.var("nums[i]", nums[i]);
			t.var("need", need);
			t.step("int need = target - nums[i];", "At index " + i + ": to reach " + c(target) + " we need " + c(target + " - " + nums[i] + " = " + need) + ".");
			yesNo(t, "Is " + c(need) + " already in `seen`?", m.containsKey(need),
					m.containsKey(need) ? c(need) + " was stored at index " + m.get(need) + "." : "No earlier number was " + c(need) + ".");
			if (m.containsKey(need))
			{
				int j = m.get(need);
				arr.color(j, OK).color(i, OK).ptr("partner", j);
				seen.color(need, OK);
				t.step("if (seen.containsKey(need))", c(need) + " is in the map at index " + j + ". " + c(nums[j] + " + " + nums[i] + " = " + target) + ".");
				t.step("return new int[] { seen.get(need), i };", "Return " + c(new int[] { j, i }) + ". One pass with O(1) lookups: O(n) time.");
				return new int[] { j, i };
			}
			seen.color(need, null);
			t.step("if (seen.containsKey(need))", c(need) + " isn't in the map yet, so no pair ends here.");
			m.put(nums[i], i);
			seen.put(nums[i], i).color(nums[i], SEEN);
			t.step("seen.put(nums[i], i);", "Store " + c(nums[i] + " → " + i) + " so a later number can find it.");
		}
		return new int[0];
	}

	static Object groupAnagrams(Trace t, Args a)
	{
		String[] strs = a.strs(0);
		StackViz words = t.row("strs");
		for (String w : strs)
		{
			words.push(w);
		}
		TextViz key = t.text("sorted letters (the key)", "");
		MapViz groups = t.map("groups  (key → words)");
		Map<String, List<String>> g = new LinkedHashMap<>();
		t.step("Map<String, List<String>> groups", "Anagrams have the same letters, so sorting each word's letters gives a shared key. Words with the same key go in the same group.");
		for (int i = 0; i < strs.length; i++)
		{
			String w = strs[i];
			char[] cs = w.toCharArray();
			Arrays.sort(cs);
			String k = new String(cs);
			words.clear().color(i, CUR);
			groups.clear();
			key.set("\"" + w + "\"  →  \"" + k + "\"");
			t.var("w", w);
			t.var("key", k);
			t.step("String key = new String(c);", "Sort the letters of " + c(w) + ": the key is " + c(k) + ".");
			if (g.size() >= 1)
			{
				List<String> keys = new ArrayList<>(g.keySet());
				int right = keys.indexOf(k);
				List<String> opts = new ArrayList<>();
				for (String kk : keys)
				{
					if (opts.size() < 3)
					{
						opts.add("The " + c(kk) + " group");
					}
				}
				if (right >= 3)
				{
					opts.set(2, "The " + c(k) + " group");
					right = 2;
				}
				opts.add("A new group");
				t.ask("Where does " + c(w) + " go?", right < 0 ? opts.size() - 1 : right, "Its key is " + c(k) + ".", opts.toArray(new String[0]));
			}
			boolean fresh = !g.containsKey(k);
			g.computeIfAbsent(k, z -> new ArrayList<>()).add(w);
			groups.put(k, g.get(k)).color(k, fresh ? CUR : OK);
			words.color(i, SEEN);
			t.step("groups.computeIfAbsent(key, k -> new ArrayList<>()).add(w);",
					fresh ? "No group has key " + c(k) + " yet, so start one with " + c(w) + "." : c(w) + " joins the " + c(k) + " group.");
		}
		groups.clear();
		words.clear();
		key.set("");
		t.step("return new ArrayList<>(groups.values());", "Return the groups. Sorting each word costs O(L log L), so O(n · L log L) in total.");
		return new ArrayList<>(g.values());
	}

	static Object topK(Trace t, Args a)
	{
		int[] nums = a.ints(0);
		int k = a.num(1);
		ArrayViz arr = t.array("nums", nums);
		MapViz count = t.map("count  (value → how often)");
		Map<Integer, Integer> cnt = new LinkedHashMap<>();
		t.var("k", k);
		t.step("Map<Integer, Integer> count", "First count how often each value appears.");
		for (int i = 0; i < nums.length; i++)
		{
			int x = nums[i];
			arr.clear().ptr("x", i).color(i, CUR);
			count.clear();
			cnt.merge(x, 1, Integer::sum);
			count.put(x, cnt.get(x)).color(x, CUR);
			t.step("count.merge(x, 1, Integer::sum);", c(x) + " has now been seen " + cnt.get(x) + (cnt.get(x) == 1 ? " time." : " times."));
		}
		arr.clear().noPtr("x");
		count.clear();
		String[] b = new String[nums.length + 1];
		Arrays.fill(b, "");
		ArrayViz buckets = t.array("buckets  (index = how often)", b);
		List<List<Integer>> bk = new ArrayList<>();
		for (int i = 0; i <= nums.length; i++)
		{
			bk.add(new ArrayList<>());
		}
		t.step("List<List<Integer>> buckets", "Sorting by count would cost O(n log n). Instead: a bucket for every possible count, 0 to n. A value seen c times goes in bucket c.");
		for (Map.Entry<Integer, Integer> e : cnt.entrySet())
		{
			int v = e.getKey();
			int c = e.getValue();
			count.clear().color(v, CUR);
			buckets.clear();
			number(t, "Which bucket does " + c(v) + " go into?", c, c(v) + " appears " + c + " times, and the bucket index is the count.", Math.max(0, c - 1), c + 1);
			bk.get(c).add(v);
			buckets.set(c, join(bk.get(c))).color(c, CUR);
			t.step("buckets.get(e.getValue()).add(e.getKey());", c(v) + " appears " + c + " times: bucket " + c + ".");
		}
		count.clear();
		buckets.clear();
		int[] out = new int[k];
		ArrayViz outA = t.empty("out", k);
		int j = 0;
		for (int c = nums.length; c >= 1 && j < k; c--)
		{
			buckets.clear().ptr("c", c).color(c, CUR);
			t.var("c", c);
			if (bk.get(c).isEmpty())
			{
				t.step("for (int c = nums.length; c >= 1 && j < k; c--)", "Bucket " + c + " is empty. Keep walking down from the highest count.");
				continue;
			}
			for (int v : bk.get(c))
			{
				if (j < k)
				{
					out[j] = v;
					outA.set(j, v).color(j, OK);
					j++;
					t.var("j", j);
					t.step("out[j++] = v;", "Take " + c(v) + " (count " + c + "). That's " + j + " of " + k + ".");
				}
			}
		}
		buckets.clear().noPtr("c");
		t.step("return out;", "The top " + k + " are " + c(out) + ". Counting and bucketing are both O(n).");
		return out;
	}

	private static String join(List<Integer> l)
	{
		StringBuilder b = new StringBuilder();
		for (int v : l)
		{
			if (b.length() > 0)
			{
				b.append(",");
			}
			b.append(v);
		}
		return b.toString();
	}

	static Object product(Trace t, Args a)
	{
		int[] nums = a.ints(0);
		int n = nums.length;
		ArrayViz arr = t.array("nums", nums);
		int[] ans = new int[n];
		ArrayViz an = t.empty("answer", n);
		t.step("int[] answer = new int[n];", "answer[i] = (product of everything left of i) × (product of everything right of i). No division needed.");
		ans[0] = 1;
		an.set(0, 1).color(0, CUR);
		t.step("answer[0] = 1;", "Nothing is left of index 0, so its left product is 1.");
		for (int i = 1; i < n; i++)
		{
			an.clear().noArcs();
			arr.clear().colors(0, i - 1, SEEN).ptr("i", i);
			number(t, "answer[" + i + "] = answer[" + (i - 1) + "] × nums[" + (i - 1) + "]. What is it?", ans[i - 1] * nums[i - 1],
					c(ans[i - 1] + " × " + nums[i - 1]) + " is the product of everything left of index " + i + ".", ans[i - 1] + nums[i - 1], ans[i - 1]);
			ans[i] = ans[i - 1] * nums[i - 1];
			an.set(i, ans[i]).color(i, CUR).arc(i - 1, i);
			t.var("i", i);
			t.step("answer[i] = answer[i - 1] * nums[i - 1];", "Left product for index " + i + ": " + c(ans[i - 1]) + " (everything before) × " + c(nums[i - 1]) + " = " + c(ans[i]) + ".");
		}
		an.clear().noArcs();
		arr.clear().noPtr("i");
		int right = 1;
		t.var("right", right);
		t.step("int right = 1;", "Now sweep from the right, carrying `right` = product of everything to the right of i.");
		for (int i = n - 1; i >= 0; i--)
		{
			an.clear();
			arr.clear();
			if (i + 1 < n)
			{
				arr.colors(i + 1, n - 1, ALT);
			}
			arr.ptr("i", i);
			an.ptr("i", i);
			ans[i] *= right;
			an.set(i, ans[i]).color(i, OK);
			t.var("i", i);
			t.step("answer[i] *= right;", "answer[" + i + "] = left part × right part (" + c(right) + ") = " + c(ans[i]) + ".");
			right *= nums[i];
			t.var("right", right);
			arr.color(i, ALT);
			t.step("right *= nums[i];", "Fold " + c(nums[i]) + " into `right` for the next index: right = " + c(right) + ".");
		}
		an.clear().noPtr("i").colors(0, n - 1, OK);
		arr.clear().noPtr("i");
		t.step("return answer;", "Done: " + c(ans) + ". Two passes, O(n) time, O(1) extra space besides the output.");
		return ans;
	}

	static Object codec(Trace t, Args a)
	{
		String[] strs = a.strs(0);
		StackViz in = t.row("strs");
		for (String w : strs)
		{
			in.push(w);
		}
		ArrayViz enc = t.array("encoded", new String[0]);
		enc.maxCell = 30;
		t.step("public String encode(List<String> strs)", "Any character can appear inside a word (even `#`), so a plain separator isn't safe. Write each word as length, `#`, then the word.");
		StringBuilder sb = new StringBuilder();
		for (int i = 0; i < strs.length; i++)
		{
			String w = strs[i];
			in.clear().color(i, CUR);
			enc.clear();
			int start = sb.length();
			String headTxt = w.length() + "#";
			sb.append(headTxt).append(w);
			for (int k = start; k < sb.length(); k++)
			{
				char ch = sb.charAt(k);
				enc.push(ch == ' ' ? "␣" : String.valueOf(ch));
				enc.color(k, k < start + headTxt.length() ? CUR : SEEN);
			}
			t.step("sb.append(w.length()).append('#').append(w);", "Write " + c(headTxt) + " then " + c(w) + ". The length says exactly how many characters to read back.");
		}
		in.clear();
		enc.clear();
		String s = sb.toString();
		t.step("return sb.toString();", "Encoded: " + c(s) + ". Now decode it.");
		List<String> out = new ArrayList<>();
		StackViz outV = t.row("decoded");
		int i = 0;
		while (i < s.length())
		{
			enc.clear().ptr("i", i);
			int hash = s.indexOf('#', i);
			enc.ptr("#", hash).colors(i, hash, CUR);
			int len = Integer.parseInt(s.substring(i, hash));
			t.var("i", i);
			t.var("len", len);
			t.step("int len = Integer.parseInt(s.substring(i, hash));", "Read digits up to the first `#` from i: the next word has " + len + " characters.");
			if (len + hash + 1 <= s.length() && len > 0)
			{
				enc.range("word", hash + 1, hash + len, Viz.OK);
			}
			String w = s.substring(hash + 1, hash + 1 + len);
			out.add(w);
			outV.push(w).color(outV.size() - 1, OK);
			t.step("out.add(s.substring(hash + 1, hash + 1 + len));", "Take exactly " + len + " characters: " + c(w) + ". Any `#` inside it is just data.");
			i = hash + 1 + len;
			enc.noRange("word");
			outV.clear();
		}
		enc.clear().noPtr("i").noPtr("#");
		t.step("return out;", "Decoded back to the same list. O(total length) both ways.");
		return out;
	}

	static Object longestConsecutive(Trace t, Args a)
	{
		int[] nums = a.ints(0);
		ArrayViz arr = t.array("nums", nums);
		MapViz set = t.set("set");
		Set<Integer> s = new LinkedHashSet<>();
		for (int x : nums)
		{
			s.add(x);
			set.add(x);
		}
		t.step("set.add(x);", "Put every number in a hash set so \"is v there?\" costs O(1).");
		int best = 0;
		TextViz bestV = t.text("best", 0);
		for (int x : s)
		{
			set.clear().color(x, CUR);
			arr.clear();
			t.var("x", x);
			yesNo(t, "Is " + c(x) + " the start of a run (is " + c(x - 1) + " missing)?", !s.contains(x - 1),
					s.contains(x - 1) ? c(x - 1) + " is in the set, so a run starting lower already covers " + c(x) + "." : "Nothing comes right before " + c(x) + ", so a run starts here.");
			if (s.contains(x - 1))
			{
				set.color(x - 1, DIM).color(x, DIM);
				t.step("if (!set.contains(x - 1))", c(x - 1) + " is in the set, so " + c(x) + " is in the middle of a run. Skip it: the run gets counted from its start.");
				continue;
			}
			t.step("if (!set.contains(x - 1))", c(x - 1) + " isn't there: " + c(x) + " starts a run. Count upward.");
			int y = x;
			while (s.contains(y + 1))
			{
				y++;
				set.color(y, OK);
				t.var("y", y);
				t.step("y++;", c(y) + " is there too. The run is " + c(x + ".." + y) + ".");
			}
			int len = y - x + 1;
			if (len > best)
			{
				best = len;
				bestV.set(best);
			}
			t.var("best", best);
			set.color(x, OK);
			t.step("best = Math.max(best, y - x + 1);", "The run " + c(x + ".." + y) + " has length " + len + ". Best so far: " + best + ".");
		}
		set.clear();
		t.step("return best;", "Longest run: " + best + ". Each number is counted in only one run, so it's O(n).");
		return best;
	}
}
