package roadToQuant;

import static roadToQuant.Art.*;

/** Coding pattern pictures: the pattern running on a small example. */
final class ArtsCoding {

	private ArtsCoding()
	{
	}

	static Art of(String id)
	{
		switch (id)
		{
		case "coding:Two Pointers":
			return twoPointers();
		case "coding:Arrays & Hashing":
			return hashing();
		case "coding:Sliding Window":
			return window();
		case "coding:Stack":
			return stack();
		case "coding:Binary Search":
			return binarySearch();
		case "coding:Linked List":
			return reverseList();
		case "coding:Trees":
			return dfs();
		case "coding:Tries":
			return trie();
		case "coding:Heap":
			return heap();
		case "coding:Backtracking":
			return backtrack();
		case "coding:Graphs":
			return bfs();
		case "coding:1-D Dynamic Programming":
			return stairs();
		case "coding:2-D Dynamic Programming":
			return gridDp();
		case "coding:Greedy":
			return greedy();
		case "coding:Intervals":
			return intervals();
		case "coding:Math & Geometry":
			return rotate();
		case "coding:Bit Manipulation":
			return bits();
		default:
			return null;
		}
	}

	static final double CW = 70;
	static final double CH = 52;

	static double cx(double x0, int i)
	{
		return x0 + i * (CW + 8) + CW / 2;
	}

	static Art twoPointers()
	{
		int[] v = { 1, 3, 4, 6, 8, 11 };
		String[] s = new String[v.length];
		for (int i = 0; i < v.length; i++)
		{
			s[i] = String.valueOf(v[i]);
		}
		double x0 = 190;
		double y = 110;
		double[] L = { 0, 0, 0, 1, 1, 2 };
		double[] R = { 5, 5, 4, 4, 3, 3 };
		String[] note = { "", "$1 + 11 = 12$: too big", "$1 + 8 = 9$: too small", "$3 + 8 = 11$: too big", "$3 + 6 = 9$: too small", "$4 + 6 = 10$: found it" };
		Art a = new Art(300);
		a.beat("A sorted array and a target of 10. Put **L** at the left end and **R** at the right.");
		a.add((g, p, b, t) -> {
			fade(g, Math.min(1, p * 2));
			int li = (int) Math.round(Art.at(L, b, 1));
			int ri = (int) Math.round(Art.at(R, b, 1));
			for (int i = 0; i < v.length; i++)
			{
				boolean done = b == 5 && (i == 2 || i == 3);
				boolean out = i < li || i > ri;
				cell(g, x0 + i * (CW + 8), y, CW, CH, s[i], done ? alpha(GREEN, 0.35) : out ? alpha(PANEL, 0.5) : PANEL, done ? GREEN : out ? FAINT : DIM,
						out ? FAINT : INK, 20);
			}
			double lx = cx(x0, 0) + Art.at(L, b, t) * (CW + 8);
			double rx = cx(x0, 0) + Art.at(R, b, t) * (CW + 8);
			pointer(g, lx, y + CH + 6, "L", BLUE, true);
			pointer(g, rx, y + CH + 6, "R", ORANGE, true);
			if (b > 0)
			{
				fade(g, t);
				text(g, note[b], 420, 62, 19, b == 5 ? GREEN : INK);
			}
		});
		a.beat("$1 + 11 = 12$ is too big. 1 is the smallest partner 11 could have, so every pair with 11 is too big. Drop it: move **R** left.");
		a.beat("$1 + 8 = 9$ is too small. 8 is the biggest partner 1 has left, so every pair with 1 is too small. Move **L** right.");
		a.beat("$3 + 8 = 11$: too big. Move **R** left.");
		a.beat("$3 + 6 = 9$: too small. Move **L** right.");
		a.beat("$4 + 6 = 10$: found it. Each step ruled out a whole number, so it takes $O(n)$ steps instead of checking all $O(n^2)$ pairs.");
		return a;
	}

	/** A row of array cells; colors per cell from a function. */
	static void array(java.awt.Graphics2D g, double x0, double y, String[] v, java.util.function.IntFunction<java.awt.Color> fill, java.util.function.IntFunction<java.awt.Color> edge)
	{
		for (int i = 0; i < v.length; i++)
		{
			java.awt.Color f = fill == null ? PANEL : fill.apply(i);
			java.awt.Color e = edge == null ? DIM : edge.apply(i);
			cell(g, x0 + i * (CW + 8), y, CW, CH, v[i], f, e, INK, 20);
			label(g, String.valueOf(i), x0 + i * (CW + 8) + CW / 2, y - 12, 11, FAINT, false, 0);
		}
	}

	static Art hashing()
	{
		String[] v = { "3", "7", "1", "7", "4" };
		double x0 = 150;
		double y = 60;
		String[][] seen = { {}, { "3" }, { "3", "7" }, { "3", "7", "1" }, { "3", "7", "1" } };
		Art a = new Art(300);
		a.beat("Find the first number that appears twice. Checking every pair is $O(n^2)$; a hash set remembers what you've seen.");
		a.add((g, p, b, t) -> {
			fade(g, Math.min(1, p * 2));
			int at = Math.min(b, 4);
			array(g, x0, y, v, i -> i == at - 1 && b >= 1 ? alpha(BLUE, 0.35) : b == 4 && i == 3 ? alpha(GREEN, 0.4) : PANEL,
					i -> b == 4 && i == 3 ? GREEN : DIM);
			box(g, 560, 170, 220, 90, alpha(PANEL, 0.8), PURPLE);
			label(g, "seen (hash set)", 670, 155, 13, PURPLE, true, 0);
			String[] s0 = seen[Math.min(b, 4)];
			for (int k = 0; k < s0.length; k++)
			{
				cell(g, 576 + k * 66, 195, 54, 44, s0[k], alpha(PURPLE, 0.25), PURPLE, INK, 18);
			}
		});
		a.beat("Look at 3: not in the set, so add it. Each lookup and insert takes $O(1)$ on average.");
		a.beat("7: not seen yet, add it.");
		a.beat("1: add it.");
		a.beat("7 again: it's already in the set, so that's the answer. One pass, $O(n)$ time, $O(n)$ extra space.");
		a.add((g, p) -> {
			fade(g, p);
			text(g, "7 is in the set!", 300, 220, 20, GREEN);
		});
		return a;
	}

	static Art window()
	{
		String[] v = { "a", "b", "c", "a", "b", "b" };
		double x0 = 170;
		double y = 110;
		double[] L = { 0, 0, 1, 2, 5 };
		double[] R = { 0, 2, 3, 4, 5 };
		String[] note = { "", "abc: all different, length 3", "a repeats: drop from the left", "slide on: cab, abc...", "b repeats: jump L past it" };
		Art a = new Art(300);
		a.beat("Longest stretch with no repeated letter. Keep a window from **L** to **R**.");
		a.add((g, p, b, t) -> {
			fade(g, Math.min(1, p * 2));
			double l = Art.at(L, b, t);
			double r = Art.at(R, b, t);
			array(g, x0, y, v, null, null);
			double xl = x0 + l * (CW + 8) - 6;
			double xr = x0 + r * (CW + 8) + CW + 6;
			g.setColor(alpha(TEAL, 0.18));
			g.fill(new java.awt.geom.RoundRectangle2D.Double(xl, y - 8, xr - xl, CH + 16, 14, 14));
			g.setColor(TEAL);
			stroke(g, 2.6f);
			g.draw(new java.awt.geom.RoundRectangle2D.Double(xl, y - 8, xr - xl, CH + 16, 14, 14));
			pointer(g, x0 + l * (CW + 8) + CW / 2, y + CH + 10, "L", BLUE, true);
			pointer(g, x0 + r * (CW + 8) + CW / 2, y + CH + 10, "R", ORANGE, true);
			if (b > 0)
			{
				fade(g, t);
				text(g, note[b], 420, 56, 18, INK);
			}
		});
		a.beat("Grow the window by moving **R** right while every letter in it is different: \"abc\", length 3.");
		a.beat("**R** reaches a second \"a\". Shrink from the left (move **L**) until the repeat is gone.");
		a.beat("Keep sliding: each letter enters once (with **R**) and leaves once (with **L**).");
		a.beat("So the whole scan is $O(n)$. The best window seen was length 3. A map of last positions lets **L** jump straight past a repeat.");
		return a;
	}

	static Art stack()
	{
		int[] v = { 2, 1, 5, 3, 6 };
		String[] s = { "2", "1", "5", "3", "6" };
		double x0 = 100;
		double y = 70;
		String[][] st = { {}, { "2" }, { "2", "1" }, { "5" }, { "5", "3" }, { "6" } };
		String[] ans = { "?", "?", "?", "?", "?" };
		String[][] answers = { { "?", "?", "?", "?", "?" }, { "?", "?", "?", "?", "?" }, { "?", "?", "?", "?", "?" }, { "5", "5", "?", "?", "?" },
				{ "5", "5", "?", "?", "?" }, { "5", "5", "6", "6", "?" } };
		Art a = new Art(320);
		a.beat("For each number, find the next bigger number to its right. A stack holds the numbers still waiting for an answer.");
		a.add((g, p, b, t) -> {
			fade(g, Math.min(1, p * 2));
			int cur = b - 1;
			array(g, x0, y, s, i -> i == cur ? alpha(BLUE, 0.35) : PANEL, null);
			String[] an = answers[Math.min(b, 5)];
			for (int i = 0; i < 5; i++)
			{
				cell(g, x0 + i * (CW + 8), y + 80, CW, 40, an[i], an[i].equals("?") ? alpha(PANEL, 0.6) : alpha(GREEN, 0.3), an[i].equals("?") ? FAINT : GREEN,
						an[i].equals("?") ? FAINT : INK, 16);
			}
			label(g, "next bigger", x0 - 10, y + 100, 12, DIM, false, 1);
			String[] stack = st[Math.min(b, 5)];
			line(g, 600, 120, 600, 290, DIM, 2f);
			line(g, 700, 120, 700, 290, DIM, 2f);
			line(g, 600, 290, 700, 290, DIM, 2f);
			label(g, "stack", 650, 104, 13, DIM, true, 0);
			for (int k = 0; k < stack.length; k++)
			{
				cell(g, 606, 290 - (k + 1) * 46, 88, 40, stack[k], alpha(PURPLE, 0.3), PURPLE, INK, 18);
			}
		});
		a.beat("2: nothing to compare yet, push it.");
		a.beat("1 is smaller than the top (2), so push it too.");
		a.beat("5 is bigger than the top: pop 1 and 2, and 5 is their answer. Then push 5.");
		a.beat("3: smaller than 5, push.");
		a.beat("6 pops 3 and 5 (their answer is 6). Each number is pushed and popped once: $O(n)$.");
		return a;
	}

	static Art binarySearch()
	{
		String[] v = { "2", "5", "8", "12", "16", "23", "38", "56" };
		double x0 = 110;
		double y = 120;
		double[] lo = { 0, 4, 4, 4 };
		double[] hi = { 7, 7, 4, 4 };
		int[] mid = { 3, 5, 4, 4 };
		Art a = new Art(300);
		a.beat("Find 16 in a sorted array. **lo** and **hi** mark where it could still be. Check the middle: 12.");
		a.add((g, p, b, t) -> {
			fade(g, Math.min(1, p * 2));
			int l = (int) Math.round(Art.at(lo, b, 1));
			int h = (int) Math.round(Art.at(hi, b, 1));
			int m = mid[Math.min(b, 3)];
			boolean found = b == 3;
			array(g, x0, y, v, i -> found && i == m ? alpha(GREEN, 0.4) : i == m ? alpha(GOLD, 0.35) : i < l || i > h ? alpha(PANEL, 0.4) : PANEL,
					i -> found && i == m ? GREEN : i < l || i > h ? FAINT : DIM);
			double xl = x0 + Art.at(lo, b, t) * (CW + 8) + CW / 2;
			double xh = x0 + Art.at(hi, b, t) * (CW + 8) + CW / 2;
			pointer(g, xl - (l == h ? 14 : 0), y + CH + 6, "lo", BLUE, true);
			pointer(g, xh + (l == h ? 14 : 0), y + CH + 6, "hi", ORANGE, true);
			pointer(g, x0 + m * (CW + 8) + CW / 2, y - 6, "mid", GOLD, false);
		});
		a.beat("12 is too small, so 16 must be to its right: **lo** moves to mid + 1. The new middle is 23.");
		a.beat("23 is too big: **hi** moves to mid $-$ 1. Now only one spot is left, and its value is 16.");
		a.beat("Found it. Each check halves the range, so 8 items take at most 3 checks ($\\log_2 8 = 3$): $O(\\log n)$.");
		return a;
	}

	static Art reverseList()
	{
		double y = 130;
		double gap = 140;
		double x0 = 130;
		String[] v = { "1", "2", "3", "4" };
		Art a = new Art(290);
		a.beat("Reverse a linked list: 1 → 2 → 3 → 4. Walk along with three pointers: **prev**, **curr** and **next**.");
		a.beat("Save **next**, point **curr** back at **prev**, then move both pointers one step. Node 1 now points to nothing.");
		a.beat("Same for node 2: it now points back to 1.");
		a.beat("And node 3, then node 4. When **curr** runs off the end, **prev** is the new head: 4 → 3 → 2 → 1. $O(n)$ time, $O(1)$ space.");
		a.els.add(new Art.El(0, (g, p, b, t) -> {
			int flipped = b == 0 ? 0 : b == 1 ? 1 : b == 2 ? 2 : 4;
			for (int i = 0; i < 4; i++)
			{
				double x = x0 + i * gap;
				node(g, x, y, 30, v[i], i < flipped ? alpha(GREEN, 0.35) : PANEL, i < flipped ? GREEN : DIM, INK);
				if (i < 3)
				{
					boolean back = i + 1 < flipped;
					if (back)
					{
						arrow(g, x + gap - 34, y + 14, x + 34, y + 14, GREEN, 2.6f);
					}
					else
					{
						arrow(g, x + 34, y, x + gap - 34, y, DIM, 2.6f);
					}
				}
			}
			label(g, "null", x0 - 90, y, 14, DIM, false, 0);
			if (flipped >= 1)
			{
				arrow(g, x0 - 32, y + 14, x0 - 70, y + 14, GREEN, 2.2f);
			}
			double prevX = flipped == 0 ? x0 - 90 : x0 + (flipped - 1) * gap;
			double currX = x0 + flipped * gap;
			label(g, "prev", prevX, y + 60, 14, BLUE, true, 0);
			if (flipped < 4)
			{
				label(g, "curr", currX, y + 60, 14, ORANGE, true, 0);
				if (flipped < 3)
				{
					label(g, "next", currX + gap, y - 56, 14, PURPLE, true, 0);
				}
			}
			else
			{
				label(g, "curr = null", currX + 10, y + 60, 14, ORANGE, true, 0);
				label(g, "new head", prevX, y - 56, 14, GREEN, true, 0);
			}
		}));
		return a;
	}

	/** Positions for a 7-node complete binary tree. */
	static final double[][] TREE = { { 420, 50 }, { 260, 130 }, { 580, 130 }, { 180, 220 }, { 340, 220 }, { 500, 220 }, { 660, 220 } };

	static void tree(java.awt.Graphics2D g, String[] lab, java.util.function.IntFunction<java.awt.Color> fill)
	{
		int[][] e = { { 0, 1 }, { 0, 2 }, { 1, 3 }, { 1, 4 }, { 2, 5 }, { 2, 6 } };
		for (int[] x : e)
		{
			line(g, TREE[x[0]][0], TREE[x[0]][1], TREE[x[1]][0], TREE[x[1]][1], FAINT, 2f);
		}
		for (int i = 0; i < 7; i++)
		{
			node(g, TREE[i][0], TREE[i][1], 24, lab[i], fill.apply(i), DIM, INK);
		}
	}

	static Art dfs()
	{
		String[] lab = { "8", "4", "12", "2", "6", "10", "14" };
		int[] order = { 3, 1, 4, 0, 5, 2, 6 };
		Art a = new Art(290);
		a.beat("A binary search tree: smaller values to the left, bigger to the right.");
		a.add((g, p) -> {
			fade(g, p);
			tree(g, lab, i -> PANEL);
		});
		a.beat("In-order DFS: go all the way left, visit the node, then do its right side. Recursion handles the bookkeeping.");
		a.add((g, p) -> {
			int show = (int) Math.round(p * 7);
			for (int k = 0; k < show; k++)
			{
				int i = order[k];
				node(g, TREE[i][0], TREE[i][1], 24, lab[i], alpha(TEAL, 0.45), TEAL, INK);
				label(g, String.valueOf(k + 1), TREE[i][0] + 26, TREE[i][1] - 22, 12, GOLD, true, 0);
			}
		});
		a.beat("The visits come out sorted: 2, 4, 6, 8, 10, 12, 14. Every node is visited once, $O(n)$; the call stack is as deep as the tree is tall.");
		a.add((g, p) -> {
			fade(g, p);
			text(g, "2, 4, 6, 8, 10, 12, 14", 420, 272, 18, GOLD);
		});
		return a;
	}

	static Art trie()
	{
		double[][] pos = { { 420, 40 }, { 300, 110 }, { 560, 110 }, { 300, 180 }, { 560, 180 }, { 240, 250 }, { 360, 250 }, { 560, 250 } };
		String[] lab = { "", "c", "d", "a", "o", "t", "r", "g" };
		int[][] e = { { 0, 1 }, { 1, 3 }, { 3, 5 }, { 3, 6 }, { 0, 2 }, { 2, 4 }, { 4, 7 } };
		boolean[] end = { false, false, false, false, false, true, true, true };
		Art a = new Art(300);
		a.beat("A trie stores words letter by letter. Insert \"cat\": one node per letter, and mark the end of the word.");
		a.add((g, p) -> trieDraw(g, pos, lab, e, end, new int[] { 0, 1, 3, 5 }, p));
		a.beat("\"car\" shares \"ca\" with \"cat\", so it only adds one node.");
		a.add((g, p) -> trieDraw(g, pos, lab, e, end, new int[] { 0, 1, 3, 5, 6 }, p));
		a.beat("\"dog\" starts a new branch. To check a word or a prefix, walk down one letter at a time: $O(\\text{length})$, however many words are stored.");
		a.add((g, p) -> trieDraw(g, pos, lab, e, end, new int[] { 0, 1, 3, 5, 6, 2, 4, 7 }, p));
		return a;
	}

	private static void trieDraw(java.awt.Graphics2D g, double[][] pos, String[] lab, int[][] e, boolean[] end, int[] show, double p)
	{
		java.util.Set<Integer> on = new java.util.HashSet<>();
		for (int i : show)
		{
			on.add(i);
		}
		for (int[] x : e)
		{
			if (on.contains(x[0]) && on.contains(x[1]))
			{
				line(g, pos[x[0]][0], pos[x[0]][1], pos[x[1]][0], pos[x[1]][1], FAINT, 2f);
			}
		}
		for (int i : show)
		{
			node(g, pos[i][0], pos[i][1], 22, lab[i].isEmpty() ? null : lab[i], end[i] ? alpha(GREEN, 0.4) : PANEL, end[i] ? GREEN : DIM, INK);
		}
	}

	static Art heap()
	{
		Art a = new Art(300);
		String[] before = { "1", "3", "5", "7", "9", "8", "" };
		a.beat("A min-heap is a tree where every parent is smaller than its children, so the smallest is always on top.");
		a.add((g, p) -> {
			fade(g, p);
			heapTree(g, before, -1, -1);
		});
		a.beat("Add 2: it goes in the next empty spot at the bottom.");
		a.only((g, p) -> heapTree(g, new String[] { "1", "3", "5", "7", "9", "8", "2" }, 6, -1));
		a.beat("2 is smaller than its parent 5, so they swap. 2 is bigger than 1, so it stops: \"sift up\" takes $O(\\log n)$.");
		a.add((g, p) -> heapTree(g, new String[] { "1", "3", "2", "7", "9", "8", "5" }, 2, 6));
		a.beat("Stored in an array, node $i$'s children sit at $2i + 1$ and $2i + 2$. Java's PriorityQueue is a min-heap.");
		return a;
	}

	private static void heapTree(java.awt.Graphics2D g, String[] v, int hi, int lo)
	{
		int[][] e = { { 0, 1 }, { 0, 2 }, { 1, 3 }, { 1, 4 }, { 2, 5 }, { 2, 6 } };
		for (int[] x : e)
		{
			if (!v[x[1]].isEmpty())
			{
				line(g, TREE[x[0]][0], TREE[x[0]][1], TREE[x[1]][0], TREE[x[1]][1], FAINT, 2f);
			}
		}
		for (int i = 0; i < 7; i++)
		{
			if (v[i].isEmpty())
			{
				continue;
			}
			node(g, TREE[i][0], TREE[i][1], 24, v[i], i == hi ? alpha(GOLD, 0.5) : i == lo ? alpha(ORANGE, 0.35) : PANEL, i == hi ? GOLD : DIM, INK);
		}
	}

	static Art backtrack()
	{
		Art a = new Art(320);
		double top = 34;
		double gap = 80;
		String[] items = { "1", "2", "3" };
		a.beat("All subsets of [1, 2, 3]: at each step choose to take the number or skip it.");
		for (int lv = 0; lv < 3; lv++)
		{
			final int L = lv;
			if (lv > 0)
			{
				a.beat(lv == 1 ? "Go deep down one branch first. When you reach the bottom, record the subset and **undo** the last choice (backtrack)." : "8 leaves, 8 subsets. The recursion explores every branch: $O(2^n)$ results, each built in place by choosing and un-choosing.");
			}
			a.add((g, p) -> {
				int nodes = 1 << L;
				for (int k = 0; k < nodes; k++)
				{
					double x = 420 + (k - (nodes - 1) / 2.0) * (760.0 / nodes);
					double y = top + L * gap;
					for (int c = 0; c < 2; c++)
					{
						int idx = 2 * k + c;
						double cx = 420 + (idx - (2 * nodes - 1) / 2.0) * (760.0 / (2 * nodes));
						double cy = top + (L + 1) * gap;
						grow(g, x, y, cx, cy, p, c == 0 ? GREEN : FAINT, 2f);
						fade(g, p);
						label(g, c == 0 ? "take " + items[L] : "skip", (x + cx) / 2 + (c == 0 ? -20 : 18), (y + cy) / 2 - 6, 11, c == 0 ? GREEN : DIM, false, 0);
						fade(g, 1);
					}
					dot(g, x, y, 4, INK);
				}
				if (L == 2)
				{
					String[] leaves = { "123", "12", "13", "1", "23", "2", "3", "" };
					fade(g, p);
					for (int k = 0; k < 8; k++)
					{
						double cx = 420 + (k - 3.5) * 95;
						label(g, "[" + leaves[k].replace("", ",").replaceAll("^,|,$", "") + "]", cx, top + 3 * gap + 18, 13, TEAL, true, 0);
						dot(g, cx, top + 3 * gap, 4, TEAL);
					}
				}
			});
		}
		return a;
	}

	static Art bfs()
	{
		int n = 6;
		double c = 44;
		double x0 = 280;
		double y0 = 20;
		boolean[][] wall = new boolean[n][n];
		int[][] walls = { { 1, 1 }, { 2, 1 }, { 3, 3 }, { 1, 4 }, { 4, 1 }, { 3, 4 } };
		for (int[] w : walls)
		{
			wall[w[0]][w[1]] = true;
		}
		int[][] dist = new int[n][n];
		for (int[] row : dist)
		{
			java.util.Arrays.fill(row, -1);
		}
		java.util.ArrayDeque<int[]> q = new java.util.ArrayDeque<>();
		dist[0][0] = 0;
		q.add(new int[] { 0, 0 });
		while (!q.isEmpty())
		{
			int[] cur = q.poll();
			int[][] d = { { 1, 0 }, { -1, 0 }, { 0, 1 }, { 0, -1 } };
			for (int[] dd : d)
			{
				int r = cur[0] + dd[0];
				int cc = cur[1] + dd[1];
				if (r >= 0 && r < n && cc >= 0 && cc < n && !wall[r][cc] && dist[r][cc] < 0)
				{
					dist[r][cc] = dist[cur[0]][cur[1]] + 1;
					q.add(new int[] { r, cc });
				}
			}
		}
		Art a = new Art(290);
		a.beat("Shortest path on a grid from the top-left corner, around the walls (gray). BFS explores in rings: everything 1 step away, then 2, then 3...");
		a.add((g, p, b, t) -> {
			double ring = b == 0 ? -1 : b == 1 ? 3 * t : 3 + 7 * t;
			for (int r = 0; r < n; r++)
			{
				for (int cc = 0; cc < n; cc++)
				{
					double x = x0 + cc * c;
					double y = y0 + r * c;
					if (wall[r][cc])
					{
						box(g, x, y, c - 4, c - 4, new java.awt.Color(71, 85, 105), new java.awt.Color(100, 116, 139));
						line(g, x + 10, y + 10, x + c - 14, y + c - 14, new java.awt.Color(30, 41, 59), 3f);
						line(g, x + c - 14, y + 10, x + 10, y + c - 14, new java.awt.Color(30, 41, 59), 3f);
						continue;
					}
					int d = dist[r][cc];
					boolean on = d >= 0 && d <= ring;
					java.awt.Color col = Theme.mix(BLUE, GOLD, Math.min(1, Math.max(0, d) / 10.0));
					cell(g, x, y, c - 4, c - 4, on ? String.valueOf(d) : "", on ? alpha(col, 0.55) : PANEL, on ? col : FAINT, INK, 14);
				}
			}
			dot(g, x0 + c / 2 - 2, y0 + c / 2 - 2, 5, INK);
		});
		a.beat("A queue does it: take the oldest cell, and add its unvisited neighbors (one step further) to the back.");
		a.beat("The number in each cell is its shortest distance. Each cell enters the queue once: $O(\\text{rows} \\times \\text{cols})$.");
		return a;
	}

	static Art stairs()
	{
		long[] w = { 1, 1, 2, 3, 5, 8, 13, 21 };
		double x0 = 130;
		double y = 120;
		Art a = new Art(290);
		a.beat("Climbing stairs, 1 or 2 steps at a time. How many ways to reach step $n$?");
		a.add((g, p) -> {
			fade(g, p);
			for (int i = 0; i < 8; i++)
			{
				box(g, x0 + i * 78, y + 120 - i * 14, 70, 14 + i * 14, alpha(FAINT, 0.4), null);
				label(g, String.valueOf(i), x0 + i * 78 + 35, y + 150, 12, DIM, false, 0);
			}
		});
		a.beat("To land on step $i$ your last move came from $i - 1$ or $i - 2$, so $\\text{ways}[i] = \\text{ways}[i - 1] + \\text{ways}[i - 2]$.");
		a.add((g, p) -> {
			int show = (int) Math.floor(p * 8 + 0.0001);
			for (int i = 0; i < Math.min(8, show); i++)
			{
				cell(g, x0 + i * 78 + 4, y + 120 - i * 14 - 48, 62, 40, String.valueOf(w[i]), alpha(TEAL, 0.4), TEAL, INK, 17);
			}
		});
		a.beat("Fill the table left to right, each from the two before it: $O(n)$ time, and only the last two values are needed, so $O(1)$ space.");
		return a;
	}

	static Art gridDp()
	{
		int rows = 4;
		int cols = 5;
		long[][] w = new long[rows][cols];
		for (int r = 0; r < rows; r++)
		{
			for (int c = 0; c < cols; c++)
			{
				w[r][c] = r == 0 || c == 0 ? 1 : w[r - 1][c] + w[r][c - 1];
			}
		}
		double c0 = 66;
		double x0 = 250;
		double y0 = 20;
		Art a = new Art(300);
		a.beat("Count paths from the top-left to the bottom-right moving only right or down.");
		a.add((g, p) -> {
			fade(g, p);
			for (int r = 0; r < rows; r++)
			{
				for (int c = 0; c < cols; c++)
				{
					cell(g, x0 + c * c0, y0 + r * c0, c0 - 6, c0 - 6, "", PANEL, FAINT, INK, 16);
				}
			}
		});
		a.beat("The top row and left column have 1 way each. Any other cell is reached from above or from the left: add those two.");
		a.add((g, p) -> {
			int total = rows * cols;
			int show = (int) Math.round(p * total);
			for (int k = 0; k < show; k++)
			{
				int r = k / cols;
				int c = k % cols;
				boolean edge = r == 0 || c == 0;
				cell(g, x0 + c * c0, y0 + r * c0, c0 - 6, c0 - 6, String.valueOf(w[r][c]), alpha(edge ? BLUE : TEAL, 0.4), edge ? BLUE : TEAL, INK, 17);
			}
		});
		a.beat("The corner holds the answer, 35. Each cell is filled once from cells already done: $O(\\text{rows} \\times \\text{cols})$.");
		a.add((g, p) -> {
			fade(g, p);
			cell(g, x0 + (cols - 1) * c0, y0 + (rows - 1) * c0, c0 - 6, c0 - 6, "35", alpha(GOLD, 0.6), GOLD, INK, 18);
			arrow(g, x0 + (cols - 2) * c0 + c0 / 2, y0 + (rows - 1) * c0 + c0 / 2 - 3, x0 + (cols - 1) * c0 + 4, y0 + (rows - 1) * c0 + c0 / 2 - 3, GOLD, 2f);
			arrow(g, x0 + (cols - 1) * c0 + c0 / 2 - 3, y0 + (rows - 2) * c0 + c0 / 2, x0 + (cols - 1) * c0 + c0 / 2 - 3, y0 + (rows - 1) * c0 + 4, GOLD, 2f);
		});
		return a;
	}

	static Art greedy()
	{
		double[] price = { 7, 1, 5, 3, 6, 4, 8 };
		Axes ax = new Axes(-0.5, 6.5, 0, 9, 170, 20, 500, 250);
		Art a = new Art(300);
		a.beat("Stock prices by day. You may buy and sell as often as you like (one share at a time). What's the most profit?");
		a.add((g, p) -> {
			ax.draw(g, "day", "price");
			java.awt.geom.Path2D.Double path = new java.awt.geom.Path2D.Double();
			for (int k = 0; k < price.length; k++)
			{
				if (k == 0)
				{
					path.moveTo(ax.X(k), ax.Y(price[k]));
				}
				else
				{
					path.lineTo(ax.X(k), ax.Y(price[k]));
				}
			}
			fade(g, p);
			g.setColor(DIM);
			stroke(g, 2.4f);
			g.draw(path);
			for (int k = 0; k < price.length; k++)
			{
				ax.point(g, k, price[k], INK, 5);
			}
		});
		a.beat("Greedy: grab every rise from one day to the next. 1 to 5, 3 to 6, 4 to 8.");
		a.add((g, p) -> {
			for (int k = 1; k < price.length; k++)
			{
				if (price[k] > price[k - 1])
				{
					grow(g, ax.X(k - 1), ax.Y(price[k - 1]), ax.X(k), ax.Y(price[k]), p, GREEN, 4f);
				}
			}
		});
		a.beat("$4 + 3 + 4 = 11$. Any longer trade is just a sum of daily rises, so taking every rise can't be beaten. The greedy choice is safe here.");
		a.add((g, p) -> {
			fade(g, p);
			text(g, "profit 11", ax.X(5), ax.Y(8.6), 18, GREEN);
		});
		return a;
	}

	static Art intervals()
	{
		double lo = 0;
		double hi = 18;
		double x0 = 110;
		double x1 = 730;
		int[][] iv = { { 1, 3 }, { 2, 6 }, { 8, 10 }, { 9, 12 }, { 15, 18 } };
		Art a = new Art(300);
		a.beat("Merge overlapping intervals. First sort them by start time.");
		a.add((g, p) -> {
			grow(g, x0, 250, x1, 250, p, DIM, 2f);
			fade(g, p);
			for (int k = 0; k <= 18; k += 3)
			{
				label(g, String.valueOf(k), x0 + (k - lo) / (hi - lo) * (x1 - x0), 266, 12, DIM, false, 0);
			}
			for (int i = 0; i < iv.length; i++)
			{
				double xa = x0 + iv[i][0] / hi * (x1 - x0);
				double xb = x0 + iv[i][1] / hi * (x1 - x0);
				box(g, xa, 30 + i * 32, xb - xa, 22, alpha(BLUE, 0.45), BLUE);
			}
		});
		a.beat("Walk through in order. If the next one starts before the current one ends, stretch the current end; otherwise start a new one.");
		a.add((g, p) -> {
			int[][] merged = { { 1, 6 }, { 8, 12 }, { 15, 18 } };
			for (int i = 0; i < merged.length; i++)
			{
				double vis = Math.max(0, Math.min(1, p * 3 - i));
				double xa = x0 + merged[i][0] / hi * (x1 - x0);
				double xb = x0 + merged[i][1] / hi * (x1 - x0);
				fade(g, vis);
				box(g, xa, 200, (xb - xa), 28, alpha(GREEN, 0.5), GREEN);
				label(g, "[" + merged[i][0] + ", " + merged[i][1] + "]", (xa + xb) / 2, 214, 13, INK, true, 0);
			}
		});
		a.beat("Result: [1, 6], [8, 12], [15, 18]. Sorting costs $O(n \\log n)$ and the walk $O(n)$.");
		return a;
	}

	static Art rotate()
	{
		String[][] m = { { "1", "2", "3" }, { "4", "5", "6" }, { "7", "8", "9" } };
		String[][] t = { { "1", "4", "7" }, { "2", "5", "8" }, { "3", "6", "9" } };
		String[][] r = { { "7", "4", "1" }, { "8", "5", "2" }, { "9", "6", "3" } };
		double c = 56;
		Art a = new Art(260);
		a.beat("Rotate a square matrix 90° clockwise, in place.");
		a.add((g, p) -> {
			fade(g, p);
			ArtsAlgebra.matrix(g, 100, 50, c, m, null, BLUE);
		});
		a.beat("Step 1, transpose: swap across the main diagonal (rows become columns).");
		a.add((g, p) -> {
			fade(g, p);
			text(g, "$\\to$", 300, 134, 26, DIM);
			ArtsAlgebra.matrix(g, 350, 50, c, t, (i, j) -> i == j, GOLD);
		});
		a.beat("Step 2, reverse each row. That's the rotation: $O(n^2)$ time, no extra matrix.");
		a.add((g, p) -> {
			fade(g, p);
			text(g, "$\\to$", 550, 134, 26, DIM);
			ArtsAlgebra.matrix(g, 600, 50, c, r, (i, j) -> j == 0, GREEN);
		});
		return a;
	}

	static Art bits()
	{
		double x0 = 260;
		double cw = 62;
		String[] n = { "1", "0", "1", "1", "0", "0" };
		String[] n1 = { "1", "0", "1", "0", "1", "1" };
		String[] and = { "1", "0", "1", "0", "0", "0" };
		Art a = new Art(290);
		a.beat("$n = 44$ in binary is 101100.");
		a.add((g, p) -> {
			fade(g, p);
			label(g, "n", x0 - 40, 60, 16, INK, true, 0);
			for (int i = 0; i < 6; i++)
			{
				cell(g, x0 + i * cw, 40, cw - 6, 42, n[i], i == 3 ? alpha(GOLD, 0.4) : PANEL, i == 3 ? GOLD : DIM, INK, 20);
			}
		});
		a.beat("$n - 1 = 43$ is 101011: the lowest 1 becomes 0 and every bit below it flips to 1.");
		a.add((g, p) -> {
			fade(g, p);
			label(g, "n - 1", x0 - 40, 120, 16, INK, true, 0);
			for (int i = 0; i < 6; i++)
			{
				cell(g, x0 + i * cw, 100, cw - 6, 42, n1[i], i >= 3 ? alpha(ORANGE, 0.35) : PANEL, i >= 3 ? ORANGE : DIM, INK, 20);
			}
		});
		a.beat("So $n \\& (n - 1) = 101000$: the lowest set bit is cleared. Repeat until 0 to count the 1s, or test powers of two ($n \\& (n - 1) = 0$).");
		a.add((g, p) -> {
			fade(g, p);
			line(g, x0 - 60, 158, x0 + 6 * cw, 158, DIM, 1.6f);
			label(g, "AND", x0 - 40, 190, 16, GREEN, true, 0);
			for (int i = 0; i < 6; i++)
			{
				cell(g, x0 + i * cw, 170, cw - 6, 42, and[i], alpha(GREEN, 0.3), GREEN, INK, 20);
			}
		});
		return a;
	}
}
