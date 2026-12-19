package roadToQuant;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Random;
import java.util.Set;

/**
 * Random tests for Submit. small() makes the k-th random test (bigger as k grows);
 * big() makes the timing test that catches brute force (null = no timing test for that problem).
 * Everything is written in LeetCode's input format, the same as the examples.
 */
public final class Gen {

	private Gen()
	{
	}

	// ------------------------------------------------------------------ helpers

	static int ri(Random r, int lo, int hi)
	{
		return lo + r.nextInt(hi - lo + 1);
	}

	static int[] ints(Random r, int n, int lo, int hi)
	{
		int[] a = new int[n];
		for (int k = 0; k < n; k++)
		{
			a[k] = ri(r, lo, hi);
		}
		return a;
	}

	static int[] distinct(Random r, int n, int lo, int hi)
	{
		Set<Integer> s = new HashSet<>();
		int[] a = new int[n];
		int k = 0;
		while (k < n)
		{
			int v = ri(r, lo, hi);
			if (s.add(v))
			{
				a[k++] = v;
			}
		}
		return a;
	}

	static void shuffle(Random r, int[] a)
	{
		for (int k = a.length - 1; k > 0; k--)
		{
			int j = r.nextInt(k + 1);
			int t = a[k];
			a[k] = a[j];
			a[j] = t;
		}
	}

	static String a(int[] x)
	{
		StringBuilder b = new StringBuilder(x.length * 4 + 2).append('[');
		for (int k = 0; k < x.length; k++)
		{
			if (k > 0)
			{
				b.append(',');
			}
			b.append(x[k]);
		}
		return b.append(']').toString();
	}

	static String a2(int[][] x)
	{
		StringBuilder b = new StringBuilder().append('[');
		for (int k = 0; k < x.length; k++)
		{
			if (k > 0)
			{
				b.append(',');
			}
			b.append(a(x[k]));
		}
		return b.append(']').toString();
	}

	static String q(String s)
	{
		return Values.format(s);
	}

	static String strs(List<String> l)
	{
		StringBuilder b = new StringBuilder().append('[');
		for (int k = 0; k < l.size(); k++)
		{
			if (k > 0)
			{
				b.append(',');
			}
			b.append(q(l.get(k)));
		}
		return b.append(']').toString();
	}

	static String strs(String[] l)
	{
		return strs(Arrays.asList(l));
	}

	static String board(char[][] g)
	{
		StringBuilder b = new StringBuilder().append('[');
		for (int i = 0; i < g.length; i++)
		{
			if (i > 0)
			{
				b.append(',');
			}
			b.append('[');
			for (int j = 0; j < g[i].length; j++)
			{
				if (j > 0)
				{
					b.append(',');
				}
				b.append('"').append(g[i][j]).append('"');
			}
			b.append(']');
		}
		return b.append(']').toString();
	}

	static String word(Random r, int len, String alphabet)
	{
		StringBuilder b = new StringBuilder();
		for (int k = 0; k < len; k++)
		{
			b.append(alphabet.charAt(r.nextInt(alphabet.length())));
		}
		return b.toString();
	}

	static String args(String... parts)
	{
		return String.join(", ", parts);
	}

	/** Size that grows with the test number: tiny first, then up to max. */
	static int grow(Random r, int k, int min, int max)
	{
		int cap = Math.min(max, min + 1 + k * Math.max(1, (max - min) / 20));
		return ri(r, min, Math.max(min, cap));
	}

	/** A random binary tree with n nodes, in level order with nulls. */
	static String tree(Random r, int n, int lo, int hi)
	{
		if (n == 0)
		{
			return "[]";
		}
		int[] left = new int[n];
		int[] right = new int[n];
		Arrays.fill(left, -1);
		Arrays.fill(right, -1);
		for (int k = 1; k < n; k++)
		{
			int at = 0;
			while (true)
			{
				boolean goLeft = r.nextBoolean();
				int[] side = goLeft ? left : right;
				if (side[at] < 0)
				{
					side[at] = k;
					break;
				}
				at = side[at];
			}
		}
		int[] vals = ints(r, n, lo, hi);
		return level(left, right, vals);
	}

	/** A binary search tree from distinct values inserted in random order. */
	static String bst(Random r, int n, int lo, int hi)
	{
		if (n == 0)
		{
			return "[]";
		}
		int[] vals = distinct(r, n, lo, hi);
		int[] left = new int[n];
		int[] right = new int[n];
		Arrays.fill(left, -1);
		Arrays.fill(right, -1);
		for (int k = 1; k < n; k++)
		{
			int at = 0;
			while (true)
			{
				if (vals[k] < vals[at])
				{
					if (left[at] < 0)
					{
						left[at] = k;
						break;
					}
					at = left[at];
				}
				else
				{
					if (right[at] < 0)
					{
						right[at] = k;
						break;
					}
					at = right[at];
				}
			}
		}
		return level(left, right, vals);
	}

	/** A balanced BST holding sorted values (for big tests that recursion can handle). */
	static String balancedBst(int[] sorted)
	{
		int n = sorted.length;
		int[] left = new int[n];
		int[] right = new int[n];
		int[] vals = new int[n];
		Arrays.fill(left, -1);
		Arrays.fill(right, -1);
		int[] next = { 0 };
		buildBalanced(sorted, 0, n - 1, left, right, vals, next);
		return n == 0 ? "[]" : level(left, right, vals);
	}

	private static int buildBalanced(int[] s, int lo, int hi, int[] left, int[] right, int[] vals, int[] next)
	{
		if (lo > hi)
		{
			return -1;
		}
		int mid = (lo + hi) >>> 1;
		int id = next[0]++;
		vals[id] = s[mid];
		left[id] = buildBalanced(s, lo, mid - 1, left, right, vals, next);
		right[id] = buildBalanced(s, mid + 1, hi, left, right, vals, next);
		return id;
	}

	static String level(int[] left, int[] right, int[] vals)
	{
		List<String> out = new ArrayList<>();
		ArrayDeque<Integer> qd = new ArrayDeque<>();
		List<Integer> order = new ArrayList<>();
		order.add(0);
		int i = 0;
		out.add(String.valueOf(vals[0]));
		qd.add(0);
		while (!qd.isEmpty())
		{
			int n = qd.poll();
			for (int c : new int[] { left[n], right[n] })
			{
				if (c < 0)
				{
					out.add("null");
				}
				else
				{
					out.add(String.valueOf(vals[c]));
					qd.add(c);
				}
			}
		}
		int z = out.size();
		while (z > 0 && out.get(z - 1).equals("null"))
		{
			z--;
		}
		i = z;
		return "[" + String.join(",", out.subList(0, i)) + "]";
	}

	// ------------------------------------------------------------------ per problem

	public static String small(String key, Random r, int k)
	{
		switch (key)
		{
		case "two-sum":
			return twoSum(r, grow(r, k, 2, 14), 30);
		case "reverse-linked-list":
			return a(ints(r, grow(r, k, 0, 20), -50, 50));
		case "implement-trie":
			return trieOps(r, grow(r, k, 2, 30), "abc", 4, new String[] { "insert", "search", "startsWith" }, "Trie");
		case "serialize-and-deserialize-binary-tree":
			return tree(r, grow(r, k, 0, 25), -1000, 1000);
		default:
			return Gen2.small(key, r, k);
		}
	}

	public static String big(String key, Random r)
	{
		switch (key)
		{
		case "two-sum":
			return twoSumBig(r, 200_000);
		case "implement-trie":
			return trieOps(r, 120_000, "abcdefghijklmnopqrstuvwxyz", 12, new String[] { "insert", "search", "startsWith" }, "Trie");
		case "serialize-and-deserialize-binary-tree":
			return tree(r, 10_000, -1000, 1000);
		case "reverse-linked-list":
			return null;
		default:
			return Gen2.big(key, r);
		}
	}

	static String twoSum(Random r, int n, int range)
	{
		while (true)
		{
			int[] a = range < 100 ? ints(r, n, -range, range) : distinct(r, n, -range, range);
			int i = r.nextInt(n);
			int j = r.nextInt(n - 1);
			if (j >= i)
			{
				j++;
			}
			long target = (long) a[i] + a[j];
			if (target > Integer.MAX_VALUE || target < Integer.MIN_VALUE)
			{
				continue;
			}
			// exactly one pair must work
			Map<Long, Integer> count = new HashMap<>();
			long pairs = 0;
			for (int v : a)
			{
				pairs += count.getOrDefault(target - v, 0);
				if (pairs > 1)
				{
					break;
				}
				count.merge((long) v, 1, Integer::sum);
			}
			if (pairs == 1)
			{
				return args(a(a), String.valueOf(target));
			}
		}
	}

	/** The pair sits at the very end, so a double loop has to check almost every pair first. */
	static String twoSumBig(Random r, int n)
	{
		int[] a = distinct(r, n, 0, 400_000_000);
		int x = a[n - 2];
		int y = a[n - 1];
		// every other value is negative, so only the last two can reach the target
		for (int k = 0; k < n - 2; k++)
		{
			a[k] = -1_000_000_000 + a[k];   // all negative and below -600 million
		}
		a[n - 2] = 600_000_000 + (x % 100_000_000);
		a[n - 1] = 700_000_000 + (y % 100_000_000);
		long target = (long) a[n - 2] + a[n - 1];
		return args(a(a), String.valueOf(target));
	}

	/** Operations for a word structure (Trie / WordDictionary), with LeetCode's two-list format. */
	static String trieOps(Random r, int n, String alphabet, int maxLen, String[] names, String cls)
	{
		List<String> ops = new ArrayList<>();
		List<String> argz = new ArrayList<>();
		List<String> words = new ArrayList<>();
		ops.add(q(cls));
		argz.add("[]");
		for (int k = 0; k < n; k++)
		{
			String op = k < 2 ? names[0] : names[r.nextInt(names.length)];
			String w;
			if (!words.isEmpty() && r.nextInt(3) > 0 && !op.equals(names[0]))
			{
				String base = words.get(r.nextInt(words.size()));
				w = r.nextBoolean() ? base : base.substring(0, ri(r, 1, base.length()));
			}
			else
			{
				w = word(r, ri(r, 1, maxLen), alphabet);
			}
			if (op.equals(names[0]))
			{
				words.add(w);
			}
			ops.add(q(op));
			argz.add("[" + q(w) + "]");
		}
		return "[" + String.join(",", ops) + "], [" + String.join(",", argz) + "]";
	}
}
