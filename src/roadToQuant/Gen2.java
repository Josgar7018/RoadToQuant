package roadToQuant;

import static roadToQuant.Gen.a;
import static roadToQuant.Gen.a2;
import static roadToQuant.Gen.args;
import static roadToQuant.Gen.board;
import static roadToQuant.Gen.distinct;
import static roadToQuant.Gen.grow;
import static roadToQuant.Gen.ints;
import static roadToQuant.Gen.level;
import static roadToQuant.Gen.q;
import static roadToQuant.Gen.ri;
import static roadToQuant.Gen.shuffle;
import static roadToQuant.Gen.strs;
import static roadToQuant.Gen.tree;
import static roadToQuant.Gen.word;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashSet;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Random;
import java.util.Set;

/** Random tests for the rest of the problems (see Gen). */
final class Gen2 {

	private static final String LOWER = "abcdefghijklmnopqrstuvwxyz";
	private static final String LETTERS = LOWER + "ABCDEFGHIJKLMNOPQRSTUVWXYZ";

	private Gen2()
	{
	}

	static String small(String key, Random r, int k)
	{
		int n;
		switch (key)
		{
		// ---------------- Arrays & Hashing
		case "contains-duplicate":
			n = grow(r, k, 1, 20);
			return a(ints(r, n, -(r.nextBoolean() ? n : 1000), r.nextBoolean() ? n : 1000));
		case "valid-anagram":
			return anagramPair(r, grow(r, k, 1, 14), r.nextBoolean() ? "abc" : LOWER);
		case "group-anagrams":
		{
			n = grow(r, k, 1, 16);
			List<String> w = new ArrayList<>();
			for (int i = 0; i < n; i++)
			{
				w.add(word(r, ri(r, 0, 3), "abc"));
			}
			return strs(w);
		}
		case "top-k-frequent-elements":
			return topK(r, ri(r, 1, Math.min(8, 1 + k / 3)));
		case "product-of-array-except-self":
			return a(ints(r, grow(r, k, 2, 12), -3, 3));
		case "encode-and-decode-strings":
		{
			n = grow(r, k, 0, 10);
			List<String> w = new ArrayList<>();
			for (int i = 0; i < n; i++)
			{
				w.add(word(r, ri(r, 0, 8), "ab#,3 7x\"\\:"));
			}
			return strs(w);
		}
		case "longest-consecutive-sequence":
			return a(ints(r, grow(r, k, 0, 20), -10, 10));
		// ---------------- Two Pointers
		case "valid-palindrome":
			return q(palindromeish(r, grow(r, k, 1, 16)));
		case "3sum":
			return a(ints(r, grow(r, k, 3, 20), -6, 6));
		case "container-with-most-water":
			return a(ints(r, grow(r, k, 2, 20), 0, 20));
		// ---------------- Sliding Window
		case "best-time-to-buy-and-sell-stock":
			return a(ints(r, grow(r, k, 1, 20), 0, 30));
		case "longest-substring-without-repeating-characters":
			return q(word(r, grow(r, k, 0, 25), r.nextBoolean() ? "abcd" : "ab c1!"));
		case "longest-repeating-character-replacement":
		{
			String s = word(r, grow(r, k, 1, 20), r.nextBoolean() ? "AB" : "ABC");
			return args(q(s), String.valueOf(ri(r, 0, Math.min(4, s.length()))));
		}
		case "minimum-window-substring":
			return args(q(word(r, grow(r, k, 1, 20), "abc")), q(word(r, ri(r, 1, 4), r.nextInt(5) == 0 ? "abcd" : "abc")));
		// ---------------- Stack
		case "valid-parentheses":
			return q(r.nextBoolean() ? balanced(r, ri(r, 1, 1 + k / 3)) : word(r, grow(r, k, 1, 12), "()[]{}"));
		// ---------------- Binary Search
		case "find-minimum-in-rotated-sorted-array":
			return a(rotated(r, grow(r, k, 1, 20)));
		case "search-in-rotated-sorted-array":
		{
			int[] x = rotated(r, grow(r, k, 1, 20));
			int target = r.nextBoolean() ? x[r.nextInt(x.length)] : ri(r, -60, 60);
			return args(a(x), String.valueOf(target));
		}
		// ---------------- Linked List
		case "merge-two-sorted-lists":
			return args(a(sorted(r, ri(r, 0, 10), -20, 20)), a(sorted(r, ri(r, 0, 10), -20, 20)));
		case "linked-list-cycle":
		{
			n = grow(r, k, 0, 20);
			int pos = n == 0 || r.nextBoolean() ? -1 : r.nextInt(n);
			return args(a(ints(r, n, -50, 50)), String.valueOf(pos));
		}
		case "remove-nth-node-from-end-of-list":
			n = grow(r, k, 1, 30);
			return args(a(ints(r, n, 0, 100)), String.valueOf(ri(r, 1, n)));
		case "reorder-list":
			return a(ints(r, grow(r, k, 1, 20), 1, 1000));
		case "merge-k-sorted-lists":
		{
			n = grow(r, k, 0, 8);
			int[][] lists = new int[n][];
			for (int i = 0; i < n; i++)
			{
				lists[i] = sorted(r, ri(r, 0, 6), -30, 30);
			}
			return a2(lists);
		}
		// ---------------- Trees
		case "invert-binary-tree":
		case "maximum-depth-of-binary-tree":
		case "binary-tree-level-order-traversal":
			return tree(r, grow(r, k, 0, 20), -100, 100);
		case "binary-tree-maximum-path-sum":
			return tree(r, grow(r, k, 1, 20), -10, 10);
		case "same-tree":
			return sameTree(r, grow(r, k, 0, 12));
		case "subtree-of-another-tree":
			return subtree(r, grow(r, k, 1, 18));
		case "lowest-common-ancestor-of-a-binary-search-tree":
		{
			n = grow(r, k, 2, 20);
			int[] vals = distinct(r, n, 0, 60);
			int i = r.nextInt(n);
			int j = r.nextInt(n - 1);
			if (j >= i)
			{
				j++;
			}
			return args(bstFrom(vals), String.valueOf(vals[i]), String.valueOf(vals[j]));
		}
		case "validate-binary-search-tree":
			return validateCase(r, grow(r, k, 1, 15));
		case "kth-smallest-element-in-a-bst":
			n = grow(r, k, 1, 20);
			return args(bstFrom(distinct(r, n, 0, 100)), String.valueOf(ri(r, 1, n)));
		case "construct-binary-tree-from-preorder-and-inorder-traversal":
			return preIn(r, grow(r, k, 1, 18));
		// ---------------- Tries
		case "design-add-and-search-words-data-structure":
			return wordOps(r, grow(r, k, 2, 30), "ab", 4);
		case "word-search-ii":
			return wordSearch2(r);
		// ---------------- Heap
		case "find-median-from-data-stream":
			return medianOps(r, grow(r, k, 1, 30), 100);
		// ---------------- Backtracking
		case "combination-sum":
		{
			int[] c = distinct(r, ri(r, 1, 5), 2, 15);
			return args(a(c), String.valueOf(ri(r, 1, 25)));
		}
		case "word-search":
		{
			char[][] b = randomBoard(r, ri(r, 1, 4), ri(r, 1, 4), r.nextBoolean() ? "ab" : "abc");
			String w = r.nextBoolean() ? tracePath(r, b, ri(r, 1, 6)) : word(r, ri(r, 1, 6), "abc");
			return args(board(b), q(w));
		}
		// ---------------- Graphs
		case "number-of-islands":
			return board(islands(r, ri(r, 1, 8), ri(r, 1, 8), 0.45));
		case "clone-graph":
			return cloneGraph(r, grow(r, k, 0, 12));
		case "pacific-atlantic-water-flow":
			return a2(grid(r, ri(r, 1, 6), ri(r, 1, 6), 0, 5));
		case "course-schedule":
		{
			n = ri(r, 1, 8);
			return args(String.valueOf(n), a2(randomPairs(r, n, ri(r, 0, 10), true)));
		}
		case "graph-valid-tree":
			return validTree(r, ri(r, 1, 10));
		case "number-of-connected-components-in-an-undirected-graph":
		{
			n = ri(r, 1, 12);
			return args(String.valueOf(n), a2(randomPairs(r, n, ri(r, 0, n), false)));
		}
		case "alien-dictionary":
			return alien(r);
		// ---------------- 1-D Dynamic Programming
		case "climbing-stairs":
			return String.valueOf(ri(r, 1, Math.min(45, 2 + k)));
		case "house-robber":
			return a(ints(r, grow(r, k, 1, 15), 0, 400));
		case "house-robber-ii":
			return a(ints(r, grow(r, k, 1, 15), 0, 1000));
		case "longest-palindromic-substring":
		case "palindromic-substrings":
			return q(word(r, grow(r, k, 1, 20), r.nextBoolean() ? "ab" : "abc"));
		case "decode-ways":
			return q(word(r, grow(r, k, 1, 20), r.nextBoolean() ? "12" : "0126789"));
		case "coin-change":
			return args(a(distinct(r, ri(r, 1, 4), 1, 12)), String.valueOf(ri(r, 0, 60)));
		case "maximum-product-subarray":
			return a(ints(r, grow(r, k, 1, 25), -2, 2));
		case "word-break":
			return wordBreak(r);
		case "longest-increasing-subsequence":
			return a(ints(r, grow(r, k, 1, 20), -10, 10));
		// ---------------- 2-D Dynamic Programming
		case "unique-paths":
			return args(String.valueOf(ri(r, 1, 15)), String.valueOf(ri(r, 1, 15)));
		case "longest-common-subsequence":
			return args(q(word(r, ri(r, 1, 12), "abc")), q(word(r, ri(r, 1, 12), "abc")));
		// ---------------- Greedy
		case "maximum-subarray":
			return a(ints(r, grow(r, k, 1, 20), -10, 10));
		case "jump-game":
			return a(ints(r, grow(r, k, 1, 15), 0, 3));
		// ---------------- Intervals
		case "insert-interval":
			return insertCase(r, ri(r, 0, 6));
		case "merge-intervals":
			return a2(intervals(r, grow(r, k, 1, 12), 0, 20, 0, 5));
		case "non-overlapping-intervals":
			return a2(intervals(r, grow(r, k, 1, 12), -10, 10, 1, 6));
		case "meeting-rooms":
			return a2(intervals(r, grow(r, k, 0, 10), 0, 30, 1, 8));
		case "meeting-rooms-ii":
			return a2(intervals(r, grow(r, k, 1, 12), 0, 30, 1, 8));
		// ---------------- Math & Geometry
		case "rotate-image":
			n = ri(r, 1, 6);
			return a2(grid(r, n, n, -20, 20));
		case "spiral-matrix":
			return a2(grid(r, ri(r, 1, 6), ri(r, 1, 6), -20, 20));
		case "set-matrix-zeroes":
			return a2(grid(r, ri(r, 1, 6), ri(r, 1, 6), 0, 3));
		// ---------------- Bit Manipulation
		case "number-of-1-bits":
		case "reverse-bits":
			return String.valueOf(r.nextInt(4) == 0 ? ri(r, 0, 300) : r.nextInt());
		case "counting-bits":
			return String.valueOf(grow(r, k, 0, 200));
		case "missing-number":
			return a(missing(r, grow(r, k, 1, 20)));
		case "sum-of-two-integers":
			return args(String.valueOf(ri(r, -1000, 1000)), String.valueOf(ri(r, -1000, 1000)));
		default:
			return null;
		}
	}

	static String big(String key, Random r)
	{
		switch (key)
		{
		case "contains-duplicate":
			return a(distinct(r, 200_000, -1_000_000_000, 1_000_000_000));
		case "valid-anagram":
			return anagramPair(r, 100_000, LOWER);
		case "group-anagrams":
		{
			List<String> w = new ArrayList<>();
			for (int i = 0; i < 20_000; i++)
			{
				w.add(word(r, 6, "abcdef"));
			}
			return strs(w);
		}
		case "product-of-array-except-self":
		{
			int[] x = new int[100_000];
			for (int i = 0; i < x.length; i++)
			{
				x[i] = r.nextBoolean() ? 1 : -1;
			}
			for (int i = 0; i < 20; i++)
			{
				x[r.nextInt(x.length)] = 2;
			}
			return a(x);
		}
		case "encode-and-decode-strings":
		{
			List<String> w = new ArrayList<>();
			for (int i = 0; i < 20_000; i++)
			{
				w.add(word(r, ri(r, 0, 30), "abc#,9 "));
			}
			return strs(w);
		}
		case "longest-consecutive-sequence":
		{
			int[] x = new int[200_000];
			for (int i = 0; i < x.length; i++)
			{
				x[i] = i - 100_000;
			}
			shuffle(r, x);
			return a(x);
		}
		case "3sum":
			return a(distinct(r, 3000, -100_000, 100_000));
		case "container-with-most-water":
			return a(ints(r, 200_000, 0, 10_000));
		case "best-time-to-buy-and-sell-stock":
			return a(ints(r, 200_000, 0, 10_000));
		case "longest-substring-without-repeating-characters":
			return q(word(r, 100_000, LETTERS + "0123456789 !?.,"));
		case "longest-repeating-character-replacement":
			return args(q(word(r, 100_000, "ABCDE")), "500");
		case "minimum-window-substring":
			return args(q(word(r, 100_000, LETTERS)), q(word(r, 30, LETTERS)));
		case "valid-parentheses":
		{
			StringBuilder b = new StringBuilder();
			String open = "([{";
			String close = ")]}";
			int[] kinds = new int[30_000];
			for (int i = 0; i < kinds.length; i++)
			{
				kinds[i] = r.nextInt(3);
				b.append(open.charAt(kinds[i]));
			}
			for (int i = kinds.length - 1; i >= 0; i--)
			{
				b.append(close.charAt(kinds[i]));
			}
			return q(b.toString());
		}
		case "reorder-list":
			return a(ints(r, 200_000, 1, 1000));
		case "merge-k-sorted-lists":
		{
			int[][] lists = new int[10_000][];
			for (int i = 0; i < lists.length; i++)
			{
				lists[i] = sorted(r, 10, -10_000, 10_000);
			}
			return a2(lists);
		}
		case "design-add-and-search-words-data-structure":
			return wordOps(r, 40_000, LOWER, 10);
		case "find-median-from-data-stream":
			return medianOps(r, 100_000, 100_000);
		case "number-of-islands":
			return board(islands(r, 300, 300, 0.6));
		case "pacific-atlantic-water-flow":
		{
			int[][] g = grid(r, 200, 200, 7, 7);   // nearly flat: water spreads almost everywhere
			for (int i = 0; i < 40; i++)
			{
				g[r.nextInt(200)][r.nextInt(200)] = ri(r, 0, 9);
			}
			return a2(g);
		}
		case "course-schedule":
		{
			int layers = 30;
			int width = 40;
			List<int[]> e = new ArrayList<>();
			for (int L = 0; L + 1 < layers; L++)
			{
				for (int i = 0; i < width; i++)
				{
					for (int j = 0; j < width; j++)
					{
						e.add(new int[] { (L + 1) * width + j, L * width + i });
					}
				}
			}
			return args(String.valueOf(layers * width), a2(e.toArray(new int[0][])));
		}
		case "climbing-stairs":
			return "45";
		case "house-robber":
			return a(ints(r, 100, 0, 400));
		case "house-robber-ii":
			return a(ints(r, 100, 0, 1000));
		case "longest-palindromic-substring":
		case "palindromic-substrings":
			return q(word(r, 3000, "ab"));
		case "decode-ways":
		{
			StringBuilder b = new StringBuilder();
			for (int i = 0; i < 45; i++)
			{
				b.append('1');
			}
			return q(b.toString());
		}
		case "coin-change":
			return args("[3,7,405,436]", "8839");
		case "maximum-product-subarray":
		{
			int[] x = new int[100_000];
			for (int i = 0; i < x.length; i++)
			{
				x[i] = r.nextBoolean() ? 1 : -1;
			}
			for (int i = 0; i < 25; i++)
			{
				x[r.nextInt(x.length)] = 2;
			}
			return a(x);
		}
		case "word-break":
		{
			StringBuilder b = new StringBuilder();
			for (int i = 0; i < 150; i++)
			{
				b.append('a');
			}
			b.append('b');
			List<String> dict = new ArrayList<>();
			for (int len = 1; len <= 10; len++)
			{
				dict.add("aaaaaaaaaa".substring(0, len));
			}
			return args(q(b.toString()), strs(dict));
		}
		case "longest-increasing-subsequence":
			return a(ints(r, 2500, -10_000, 10_000));
		case "unique-paths":
			return args("16", "19");
		case "longest-common-subsequence":
			return args(q(word(r, 1000, LOWER)), q(word(r, 1000, LOWER)));
		case "maximum-subarray":
			return a(ints(r, 200_000, -10_000, 10_000));
		case "jump-game":
		{
			int n = 100_000;
			int[] x = new int[n];
			for (int i = 0; i < n; i++)
			{
				x[i] = i < n / 2 ? n / 2 - i : 1;   // everything before the middle reaches exactly the middle
			}
			x[n / 2] = 0;                           // ... and the middle is a dead end
			return a(x);
		}
		case "merge-intervals":
			return a2(intervals(r, 100_000, 0, 10_000_000, 0, 50));
		case "non-overlapping-intervals":
			return a2(intervals(r, 100_000, -50_000, 50_000, 1, 3));
		case "meeting-rooms":
		{
			int n = 100_000;
			int[][] iv = new int[n][];
			for (int i = 0; i < n; i++)
			{
				iv[i] = new int[] { i * 10, i * 10 + 5 };
			}
			Collections.shuffle(Arrays.asList(iv), r);
			return a2(iv);
		}
		case "meeting-rooms-ii":
			return a2(intervals(r, 100_000, 0, 1_000_000, 1, 1000));
		case "missing-number":
			return a(missing(r, 200_000));
		default:
			return null;
		}
	}

	// ------------------------------------------------------------------ builders

	static int[] sorted(Random r, int n, int lo, int hi)
	{
		int[] x = ints(r, n, lo, hi);
		Arrays.sort(x);
		return x;
	}

	static int[] rotated(Random r, int n)
	{
		int[] x = distinct(r, n, -50, 50);
		Arrays.sort(x);
		int s = r.nextInt(n);
		int[] out = new int[n];
		for (int i = 0; i < n; i++)
		{
			out[i] = x[(i + s) % n];
		}
		return out;
	}

	static String anagramPair(Random r, int n, String alphabet)
	{
		String s = word(r, n, alphabet);
		char[] c = s.toCharArray();
		for (int i = c.length - 1; i > 0; i--)
		{
			int j = r.nextInt(i + 1);
			char t = c[i];
			c[i] = c[j];
			c[j] = t;
		}
		int mode = r.nextInt(4);
		if (mode == 1)
		{
			c[r.nextInt(c.length)] = alphabet.charAt(r.nextInt(alphabet.length()));
		}
		String t = new String(c);
		if (mode == 2)
		{
			t = word(r, ri(r, 1, n), alphabet);
		}
		return args(q(s), q(t));
	}

	static String topK(Random r, int m)
	{
		int[] vals = distinct(r, m, -50, 50);
		int[] freq = new int[m];
		for (int i = 0; i < m; i++)
		{
			freq[i] = i + 1;
		}
		shuffle(r, freq);
		List<Integer> nums = new ArrayList<>();
		for (int i = 0; i < m; i++)
		{
			for (int f = 0; f < freq[i]; f++)
			{
				nums.add(vals[i]);
			}
		}
		Collections.shuffle(nums, r);
		int[] x = new int[nums.size()];
		for (int i = 0; i < x.length; i++)
		{
			x[i] = nums.get(i);
		}
		return args(a(x), String.valueOf(ri(r, 1, m)));
	}

	static String palindromeish(Random r, int n)
	{
		String core = "abAB01xyZ";
		StringBuilder half = new StringBuilder();
		for (int i = 0; i < n; i++)
		{
			half.append(core.charAt(r.nextInt(core.length())));
		}
		String s;
		if (r.nextBoolean())
		{
			String rev = new StringBuilder(half).reverse().toString();
			s = half + (r.nextBoolean() ? "" : "q") + rev;
			StringBuilder b = new StringBuilder();
			for (char c : s.toCharArray())
			{
				b.append(r.nextInt(3) == 0 ? Character.toUpperCase(c) : Character.toLowerCase(c));
				if (r.nextInt(4) == 0)
				{
					b.append(" ,.:'!".charAt(r.nextInt(6)));
				}
			}
			s = b.toString();
		}
		else
		{
			s = half.toString() + (r.nextBoolean() ? " " : "") + word(r, ri(r, 0, 3), "ab ,");
		}
		return s;
	}

	static String balanced(Random r, int pairs)
	{
		StringBuilder b = new StringBuilder();
		ArrayDeque<Character> st = new ArrayDeque<>();
		int opened = 0;
		while (opened < pairs || !st.isEmpty())
		{
			if (opened < pairs && (st.isEmpty() || r.nextBoolean()))
			{
				int t = r.nextInt(3);
				b.append("([{".charAt(t));
				st.push(")]}".charAt(t));
				opened++;
			}
			else
			{
				b.append(st.pop());
			}
		}
		if (r.nextInt(4) == 0 && b.length() > 1)
		{
			int i = r.nextInt(b.length());
			b.setCharAt(i, "()[]{}".charAt(r.nextInt(6)));   // maybe break it
		}
		return b.toString();
	}

	// ---- trees

	/** Node arrays for a random shape; vals filled by the caller. */
	static int[][] shape(Random r, int n)
	{
		int[] left = new int[n];
		int[] right = new int[n];
		Arrays.fill(left, -1);
		Arrays.fill(right, -1);
		for (int k = 1; k < n; k++)
		{
			int at = 0;
			while (true)
			{
				int[] side = r.nextBoolean() ? left : right;
				if (side[at] < 0)
				{
					side[at] = k;
					break;
				}
				at = side[at];
			}
		}
		return new int[][] { left, right };
	}

	static String bstFrom(int[] vals)
	{
		int n = vals.length;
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

	static String sameTree(Random r, int n)
	{
		int[][] sh = shape(r, Math.max(n, 1));
		int[] vals = ints(r, Math.max(n, 1), -5, 5);
		String p = n == 0 ? "[]" : level(sh[0], sh[1], vals);
		int mode = r.nextInt(4);
		if (mode <= 1)
		{
			return args(p, p);
		}
		if (mode == 2 && n > 0)
		{
			int[] v2 = vals.clone();
			v2[r.nextInt(v2.length)] += 1;
			return args(p, level(sh[0], sh[1], v2));
		}
		return args(p, n == 0 ? tree(r, ri(r, 0, 2), -5, 5) : tree(r, n, -5, 5));
	}

	static String subtree(Random r, int n)
	{
		int[][] sh = shape(r, n);
		int[] vals = ints(r, n, 0, 3);
		String root = level(sh[0], sh[1], vals);
		if (r.nextBoolean())
		{
			int pick = r.nextInt(n);
			String sub = levelFrom(sh[0], sh[1], vals, pick);
			if (r.nextInt(3) == 0)
			{
				sub = sub.replaceFirst("\\d", String.valueOf(r.nextInt(4)));   // a near miss
			}
			return args(root, sub);
		}
		return args(root, tree(r, ri(r, 1, 4), 0, 3));
	}

	/** Level order of the subtree rooted at node `start`. */
	static String levelFrom(int[] left, int[] right, int[] vals, int start)
	{
		List<Integer> ids = new ArrayList<>();
		ArrayDeque<Integer> qd = new ArrayDeque<>();
		qd.add(start);
		while (!qd.isEmpty())
		{
			int x = qd.poll();
			ids.add(x);
			if (left[x] >= 0)
			{
				qd.add(left[x]);
			}
			if (right[x] >= 0)
			{
				qd.add(right[x]);
			}
		}
		int m = ids.size();
		int[] l2 = new int[m];
		int[] r2 = new int[m];
		int[] v2 = new int[m];
		int[] map = new int[vals.length];
		for (int i = 0; i < m; i++)
		{
			map[ids.get(i)] = i;
		}
		for (int i = 0; i < m; i++)
		{
			int x = ids.get(i);
			v2[i] = vals[x];
			l2[i] = left[x] < 0 ? -1 : map[left[x]];
			r2[i] = right[x] < 0 ? -1 : map[right[x]];
		}
		return level(l2, r2, v2);
	}

	static String validateCase(Random r, int n)
	{
		int mode = r.nextInt(4);
		int[] vals = distinct(r, n, -20, 20);
		if (mode <= 1)
		{
			return bstFrom(vals);
		}
		if (mode == 2)
		{
			String t = bstFrom(vals);
			String[] parts = t.substring(1, t.length() - 1).split(",");
			int i = r.nextInt(parts.length);
			if (!parts[i].equals("null"))
			{
				parts[i] = String.valueOf(ri(r, -25, 25));   // maybe breaks the order
			}
			return "[" + String.join(",", parts) + "]";
		}
		return tree(r, n, -20, 20);
	}

	static String preIn(Random r, int n)
	{
		int[][] sh = shape(r, n);
		int[] vals = distinct(r, n, -50, 50);
		List<Integer> pre = new ArrayList<>();
		List<Integer> in = new ArrayList<>();
		walk(0, sh[0], sh[1], vals, pre, in);
		return args(list(pre), list(in));
	}

	private static void walk(int x, int[] left, int[] right, int[] vals, List<Integer> pre, List<Integer> in)
	{
		if (x < 0)
		{
			return;
		}
		pre.add(vals[x]);
		walk(left[x], left, right, vals, pre, in);
		in.add(vals[x]);
		walk(right[x], left, right, vals, pre, in);
	}

	static String list(List<Integer> l)
	{
		int[] x = new int[l.size()];
		for (int i = 0; i < x.length; i++)
		{
			x[i] = l.get(i);
		}
		return a(x);
	}

	// ---- design / ops

	static String wordOps(Random r, int n, String alphabet, int maxLen)
	{
		List<String> ops = new ArrayList<>();
		List<String> argz = new ArrayList<>();
		List<String> words = new ArrayList<>();
		ops.add(q("WordDictionary"));
		argz.add("[]");
		for (int k = 0; k < n; k++)
		{
			boolean add = k < 2 || r.nextInt(5) < 2;
			String w;
			if (!add && !words.isEmpty() && r.nextBoolean())
			{
				w = words.get(r.nextInt(words.size()));
			}
			else
			{
				w = word(r, ri(r, 1, maxLen), alphabet);
			}
			if (add)
			{
				words.add(w);
			}
			else
			{
				char[] c = w.toCharArray();
				int dots = r.nextInt(3);
				for (int d = 0; d < dots; d++)
				{
					c[r.nextInt(c.length)] = '.';
				}
				w = new String(c);
			}
			ops.add(q(add ? "addWord" : "search"));
			argz.add("[" + q(w) + "]");
		}
		return "[" + String.join(",", ops) + "], [" + String.join(",", argz) + "]";
	}

	static String medianOps(Random r, int n, int range)
	{
		List<String> ops = new ArrayList<>();
		List<String> argz = new ArrayList<>();
		ops.add(q("MedianFinder"));
		argz.add("[]");
		int added = 0;
		for (int k = 0; k < n; k++)
		{
			if (added == 0 || r.nextInt(10) < 6)
			{
				ops.add(q("addNum"));
				argz.add("[" + ri(r, -range, range) + "]");
				added++;
			}
			else
			{
				ops.add(q("findMedian"));
				argz.add("[]");
			}
		}
		return "[" + String.join(",", ops) + "], [" + String.join(",", argz) + "]";
	}

	// ---- boards and grids

	static char[][] randomBoard(Random r, int m, int n, String alphabet)
	{
		char[][] b = new char[m][n];
		for (int i = 0; i < m; i++)
		{
			for (int j = 0; j < n; j++)
			{
				b[i][j] = alphabet.charAt(r.nextInt(alphabet.length()));
			}
		}
		return b;
	}

	/** A word spelled along a random path on the board (no cell used twice). */
	static String tracePath(Random r, char[][] b, int len)
	{
		int m = b.length;
		int n = b[0].length;
		int x = r.nextInt(m);
		int y = r.nextInt(n);
		boolean[][] used = new boolean[m][n];
		StringBuilder s = new StringBuilder();
		s.append(b[x][y]);
		used[x][y] = true;
		int[][] dirs = { { 1, 0 }, { -1, 0 }, { 0, 1 }, { 0, -1 } };
		while (s.length() < len)
		{
			List<int[]> opts = new ArrayList<>();
			for (int[] d : dirs)
			{
				int nx = x + d[0];
				int ny = y + d[1];
				if (nx >= 0 && ny >= 0 && nx < m && ny < n && !used[nx][ny])
				{
					opts.add(new int[] { nx, ny });
				}
			}
			if (opts.isEmpty())
			{
				break;
			}
			int[] p = opts.get(r.nextInt(opts.size()));
			x = p[0];
			y = p[1];
			used[x][y] = true;
			s.append(b[x][y]);
		}
		return s.toString();
	}

	static String wordSearch2(Random r)
	{
		char[][] b = randomBoard(r, ri(r, 1, 4), ri(r, 1, 4), "abc");
		Set<String> words = new LinkedHashSet<>();
		int count = ri(r, 1, 8);
		while (words.size() < count)
		{
			words.add(r.nextBoolean() ? tracePath(r, b, ri(r, 1, 5)) : word(r, ri(r, 1, 5), "abc"));
		}
		return args(board(b), strs(new ArrayList<>(words)));
	}

	static char[][] islands(Random r, int m, int n, double p)
	{
		char[][] g = new char[m][n];
		for (int i = 0; i < m; i++)
		{
			for (int j = 0; j < n; j++)
			{
				g[i][j] = r.nextDouble() < p ? '1' : '0';
			}
		}
		return g;
	}

	static int[][] grid(Random r, int m, int n, int lo, int hi)
	{
		int[][] g = new int[m][];
		for (int i = 0; i < m; i++)
		{
			g[i] = ints(r, n, lo, hi);
		}
		return g;
	}

	// ---- graphs

	static String cloneGraph(Random r, int n)
	{
		if (n == 0)
		{
			return "[]";
		}
		List<Set<Integer>> adj = new ArrayList<>();
		for (int i = 0; i <= n; i++)
		{
			adj.add(new LinkedHashSet<>());
		}
		for (int v = 2; v <= n; v++)
		{
			int u = ri(r, 1, v - 1);   // a random spanning tree keeps it connected
			adj.get(u).add(v);
			adj.get(v).add(u);
		}
		int extra = ri(r, 0, n);
		for (int e = 0; e < extra; e++)
		{
			int u = ri(r, 1, n);
			int v = ri(r, 1, n);
			if (u != v)
			{
				adj.get(u).add(v);
				adj.get(v).add(u);
			}
		}
		int[][] out = new int[n][];
		for (int v = 1; v <= n; v++)
		{
			List<Integer> l = new ArrayList<>(adj.get(v));
			Collections.sort(l);
			out[v - 1] = l.stream().mapToInt(Integer::intValue).toArray();
		}
		return a2(out);
	}

	/** Random distinct pairs (no self-loops). directed = [a, b] and [b, a] are different. */
	static int[][] randomPairs(Random r, int n, int count, boolean directed)
	{
		Set<String> seen = new HashSet<>();
		List<int[]> out = new ArrayList<>();
		int tries = 0;
		while (out.size() < count && tries++ < 200 && n > 1)
		{
			int u = r.nextInt(n);
			int v = r.nextInt(n);
			if (u == v)
			{
				continue;
			}
			String key = directed ? u + ">" + v : Math.min(u, v) + "-" + Math.max(u, v);
			if (seen.add(key))
			{
				out.add(new int[] { u, v });
			}
		}
		return out.toArray(new int[0][]);
	}

	static String validTree(Random r, int n)
	{
		List<int[]> e = new ArrayList<>();
		int[] perm = new int[n];
		for (int i = 0; i < n; i++)
		{
			perm[i] = i;
		}
		shuffle(r, perm);
		for (int i = 1; i < n; i++)
		{
			e.add(new int[] { perm[ri(r, 0, i - 1)], perm[i] });
		}
		int mode = r.nextInt(4);
		if (mode == 1 && n > 2)
		{
			e.remove(r.nextInt(e.size()));   // disconnected
		}
		else if (mode == 2 && n > 2)
		{
			Set<String> have = new HashSet<>();
			for (int[] x : e)
			{
				have.add(Math.min(x[0], x[1]) + "-" + Math.max(x[0], x[1]));
			}
			for (int t = 0; t < 30; t++)
			{
				int u = r.nextInt(n);
				int v = r.nextInt(n);
				if (u != v && have.add(Math.min(u, v) + "-" + Math.max(u, v)))
				{
					e.add(new int[] { u, v });   // a cycle
					break;
				}
			}
		}
		else if (mode == 3 && n > 3)
		{
			e.remove(r.nextInt(e.size()));
			Set<String> have = new HashSet<>();
			for (int[] x : e)
			{
				have.add(Math.min(x[0], x[1]) + "-" + Math.max(x[0], x[1]));
			}
			for (int t = 0; t < 30; t++)
			{
				int u = r.nextInt(n);
				int v = r.nextInt(n);
				if (u != v && have.add(Math.min(u, v) + "-" + Math.max(u, v)))
				{
					e.add(new int[] { u, v });   // right edge count, but maybe a cycle
					break;
				}
			}
		}
		Collections.shuffle(e, r);
		return args(String.valueOf(n), a2(e.toArray(new int[0][])));
	}

	static String alien(Random r)
	{
		int k = ri(r, 2, 6);
		List<Character> letters = new ArrayList<>();
		for (char c : LOWER.substring(0, 8).toCharArray())
		{
			letters.add(c);
		}
		Collections.shuffle(letters, r);
		String order = "";
		for (int i = 0; i < k; i++)
		{
			order += letters.get(i);
		}
		final String ord = order;
		int n = ri(r, 1, 8);
		List<String> words = new ArrayList<>();
		for (int i = 0; i < n; i++)
		{
			words.add(word(r, ri(r, 1, 4), ord));
		}
		words.sort((x, y) -> {
			for (int i = 0; i < Math.min(x.length(), y.length()); i++)
			{
				if (x.charAt(i) != y.charAt(i))
				{
					return ord.indexOf(x.charAt(i)) - ord.indexOf(y.charAt(i));
				}
			}
			return x.length() - y.length();
		});
		int mode = r.nextInt(5);
		if (mode == 0)
		{
			String w = word(r, ri(r, 2, 4), ord);
			words.add(w);
			words.add(w.substring(0, 1));             // a word right before its own prefix
		}
		else if (mode == 1 && words.size() >= 2)
		{
			Collections.reverse(words);                // may contradict (or just another order)
		}
		return strs(words);
	}

	// ---- dynamic programming

	static String wordBreak(Random r)
	{
		Set<String> dict = new LinkedHashSet<>();
		int count = ri(r, 1, 5);
		while (dict.size() < count)
		{
			dict.add(word(r, ri(r, 1, 3), "ab"));
		}
		List<String> d = new ArrayList<>(dict);
		String s;
		if (r.nextBoolean())
		{
			StringBuilder b = new StringBuilder();
			int parts = ri(r, 1, 5);
			for (int i = 0; i < parts; i++)
			{
				b.append(d.get(r.nextInt(d.size())));
			}
			s = b.toString();
		}
		else
		{
			s = word(r, ri(r, 1, 12), "ab");
		}
		return args(q(s), strs(d));
	}

	// ---- intervals

	static int[][] intervals(Random r, int n, int lo, int hi, int minLen, int maxLen)
	{
		int[][] out = new int[n][];
		for (int i = 0; i < n; i++)
		{
			int s = ri(r, lo, hi);
			out[i] = new int[] { s, s + ri(r, minLen, maxLen) };
		}
		return out;
	}

	static String insertCase(Random r, int n)
	{
		int[][] iv = new int[n][];
		int at = ri(r, 0, 3);
		for (int i = 0; i < n; i++)
		{
			int s = at + ri(r, 0, 3);
			int e = s + ri(r, 0, 3);
			iv[i] = new int[] { s, e };
			at = e + 1 + ri(r, 0, 2);
		}
		int s = ri(r, 0, at + 2);
		return args(a2(iv), a(new int[] { s, s + ri(r, 0, 6) }));
	}

	// ---- bits

	static int[] missing(Random r, int n)
	{
		int gone = r.nextInt(n + 1);
		int[] x = new int[n];
		int j = 0;
		for (int v = 0; v <= n; v++)
		{
			if (v != gone)
			{
				x[j++] = v;
			}
		}
		shuffle(r, x);
		return x;
	}
}
