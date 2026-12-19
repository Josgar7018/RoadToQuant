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

import java.awt.Color;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Deque;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

import roadToQuant.Trace.Args;
import roadToQuant.Viz.ArrayViz;
import roadToQuant.Viz.GraphViz;
import roadToQuant.Viz.GridViz;
import roadToQuant.Viz.MapViz;
import roadToQuant.Viz.StackViz;
import roadToQuant.Viz.TextViz;

/** Graph walkthroughs. */
final class TracersGraphs {

	private TracersGraphs()
	{
	}

	static void reg(Map<String, Tracer> m)
	{
		m.put("number-of-islands", TracersGraphs::islands);
		m.put("clone-graph", TracersGraphs::cloneGraph);
		m.put("pacific-atlantic-water-flow", TracersGraphs::pacific);
		m.put("course-schedule", TracersGraphs::courses);
		m.put("graph-valid-tree", TracersGraphs::validTree);
		m.put("number-of-connected-components-in-an-undirected-graph", TracersGraphs::components);
		m.put("alien-dictionary", TracersGraphs::alien);
	}

	private static final Color[] ISLAND = { new Color(73, 198, 182), new Color(167, 139, 250), new Color(242, 181, 68), new Color(91, 141, 239),
			new Color(238, 106, 95), new Color(76, 195, 138) };

	// ------------------------------------------------------------------ islands

	static Object islands(Trace t, Args a)
	{
		char[][] g = a.chars(0);
		GridViz gv = t.grid("grid  (1 = land, 0 = water)", g);
		for (int r = 0; r < g.length; r++)
		{
			for (int c = 0; c < g[r].length; c++)
			{
				gv.color(r, c, g[r][c] == '1' ? SEEN : DIM);
			}
		}
		TextViz count = t.text("islands", 0);
		t.stackOnly();
		t.step("int count = 0;", "Scan every cell. Land we haven't counted yet starts a new island; then flood it (sink it) so it's never counted again.");
		int n = 0;
		for (int r = 0; r < g.length; r++)
		{
			for (int c = 0; c < g[r].length; c++)
			{
				gv.mark("scan", r, c, Theme.TEXT);
				if (g[r][c] == '1')
				{
					yesNo(t, "The scan reached land at (" + r + ", " + c + ") that hasn't been sunk. New island?", true, "Every cell of an earlier island was already sunk, so this land is new.");
					n++;
					count.set(n);
					t.var("count", n);
					t.step("count++;", "Fresh land at (" + r + ", " + c + "): island #" + n + ". Sink every connected land cell.");
					sink(t, gv, g, r, c, ISLAND[(n - 1) % ISLAND.length]);
				}
			}
		}
		gv.noMark("scan").noMark("sink");
		t.step("return count;", "Islands: " + c(n) + ". Each cell is visited a constant number of times: O(rows × cols).");
		return n;
	}

	private static void sink(Trace t, GridViz gv, char[][] g, int r, int c, Color col)
	{
		if (r < 0 || c < 0 || r >= g.length || c >= g[0].length || g[r][c] != '1')
		{
			return;
		}
		t.call("sink(" + r + "," + c + ")");
		gv.noMark("scan");
		g[r][c] = '0';
		gv.set(r, c, "0").color(r, c, col).mark("sink", r, c, CUR);
		t.step("g[r][c] = '0';", "Sink (" + r + ", " + c + "), then try its 4 neighbors.");
		sink(t, gv, g, r + 1, c, col);
		sink(t, gv, g, r - 1, c, col);
		sink(t, gv, g, r, c + 1, col);
		sink(t, gv, g, r, c - 1, col);
		t.ret(null);
	}

	// ------------------------------------------------------------------ clone graph

	static Object cloneGraph(Trace t, Args a)
	{
		List<?> raw = a.list(0);
		int n = raw.size();
		int[][] adj = new int[n][];
		for (int i = 0; i < n; i++)
		{
			List<?> l = (List<?>) raw.get(i);
			adj[i] = new int[l.size()];
			for (int j = 0; j < l.size(); j++)
			{
				adj[i][j] = ((Number) l.get(j)).intValue() - 1;
			}
		}
		if (n == 0)
		{
			t.text("graph", "(empty: node is null)");
			t.step("return null;", "No node at all: return `null`.");
			return new ArrayList<>();
		}
		GraphViz orig = t.graph("original", n, false);
		GraphViz copy = t.beside(new GraphViz("copy", n, false));
		for (int i = 0; i < n; i++)
		{
			orig.labels[i] = String.valueOf(i + 1);
			copy.labels[i] = String.valueOf(i + 1);
			copy.color(i, DIM);
			for (int j : adj[i])
			{
				if (i < j)
				{
					orig.edge(i, j);
				}
			}
		}
		MapViz copies = t.map("copies  (original → its copy)");
		t.stackOnly();
		t.step("private final Map<Node, Node> copies", "Deep copy: every node needs exactly one copy, even though nodes are reachable many times. A map from original to copy remembers what's done.");
		@SuppressWarnings("unchecked")
		List<Integer>[] made = new List[n];
		clone(t, orig, copy, copies, adj, made, 0);
		orig.clear();
		t.step("return copy;", "Every node copied once, every edge once: O(V + E).");
		List<List<Integer>> out = new ArrayList<>();
		for (int i = 0; i < n; i++)
		{
			List<Integer> l = new ArrayList<>();
			if (made[i] != null)
			{
				for (int j : made[i])
				{
					l.add(j + 1);
				}
			}
			out.add(l);
		}
		return out;
	}

	private static void clone(Trace t, GraphViz orig, GraphViz copy, MapViz copies, int[][] adj, List<Integer>[] made, int u)
	{
		t.call("clone(" + (u + 1) + ")");
		orig.color(u, CUR);
		made[u] = new ArrayList<>();
		copy.color(u, OK);
		copies.put(u + 1, (u + 1) + "'").color(u + 1, CUR);
		t.step("copies.put(node, copy);", "Copy node " + (u + 1) + " and register it before visiting its neighbors, so a cycle back to it finds the copy.");
		copies.color(u + 1, null);
		for (int v : adj[u])
		{
			boolean seen = made[v] != null;
			yesNo(t, "Neighbor " + (v + 1) + ": does it already have a copy?", seen, seen ? "It's in the map already." : "Not yet: recurse to copy it.");
			orig.colorEdge(u, v, CUR);
			if (seen)
			{
				copies.color(v + 1, ALT);
				t.step("return seen;", "Neighbor " + (v + 1) + " was already copied: reuse its copy.");
				copies.color(v + 1, null);
			}
			else
			{
				t.step("copy.neighbors.add(cloneGraph(nb));", "Neighbor " + (v + 1) + " has no copy yet: copy it first.");
				clone(t, orig, copy, copies, adj, made, v);
			}
			made[u].add(v);
			boolean drawn = false;
			for (int[] e : copy.edges)
			{
				drawn |= (e[0] == u && e[1] == v) || (e[0] == v && e[1] == u);
			}
			if (!drawn)
			{
				copy.edge(u, v);
				copy.colorEdge(u, v, OK);
			}
			orig.colorEdge(u, v, SEEN);
		}
		orig.color(u, SEEN);
		t.ret((u + 1) + "'");
	}

	// ------------------------------------------------------------------ pacific atlantic

	static Object pacific(Trace t, Args a)
	{
		int[][] h = a.grid(0);
		int m = h.length;
		int n = h[0].length;
		GridViz gv = t.grid("heights  (Pacific: top and left · Atlantic: bottom and right)", h);
		boolean[][] pac = new boolean[m][n];
		boolean[][] atl = new boolean[m][n];
		StackViz legend = t.row("");
		legend.push("blue = reaches Pacific").color(0, SEEN);
		legend.push("purple = reaches Atlantic").color(1, ALT);
		legend.push("green = both").color(2, OK);
		t.stackOnly();
		t.step("boolean[][] pac = new boolean[m][n];", "Instead of testing every cell, go backward: start at each ocean's edge and climb uphill. Any cell you can climb to can drain into that ocean.");
		for (int r = 0; r < m; r++)
		{
			climb(t, gv, h, r, 0, pac, atl, pac, "Pacific");
			climb(t, gv, h, r, n - 1, atl, pac, atl, "Atlantic");
		}
		for (int c = 0; c < n; c++)
		{
			climb(t, gv, h, 0, c, pac, atl, pac, "Pacific");
			climb(t, gv, h, m - 1, c, atl, pac, atl, "Atlantic");
		}
		gv.noMark("at");
		List<List<Integer>> out = new ArrayList<>();
		for (int r = 0; r < m; r++)
		{
			for (int c = 0; c < n; c++)
			{
				if (pac[r][c] && atl[r][c])
				{
					out.add(Arrays.asList(r, c));
				}
			}
		}
		t.step("out.add(Arrays.asList(r, c));", "Cells marked for both oceans (green): " + out.size() + ". Each ocean's climb touches every cell at most once: O(m × n).");
		return out;
	}

	private static void climb(Trace t, GridViz gv, int[][] h, int r, int c, boolean[][] seen, boolean[][] other, boolean[][] pac, String ocean)
	{
		if (seen[r][c])
		{
			return;
		}
		t.call(ocean.charAt(0) + "(" + r + "," + c + ")");
		seen[r][c] = true;
		boolean both = other[r][c];
		gv.color(r, c, both ? OK : ocean.equals("Pacific") ? SEEN : ALT).mark("at", r, c, CUR);
		t.step("seen[r][c] = true;", "(" + r + ", " + c + ") height " + h[r][c] + " can drain to the " + ocean + (both ? ", and also to the other ocean." : "."));
		int[][] dirs = { { 1, 0 }, { -1, 0 }, { 0, 1 }, { 0, -1 } };
		for (int[] d : dirs)
		{
			int nr = r + d[0];
			int nc = c + d[1];
			if (nr >= 0 && nc >= 0 && nr < h.length && nc < h[0].length && h[nr][nc] >= h[r][c])
			{
				climb(t, gv, h, nr, nc, seen, other, pac, ocean);
			}
		}
		t.ret(null);
	}

	// ------------------------------------------------------------------ course schedule

	static Object courses(Trace t, Args a)
	{
		int n = a.num(0);
		int[][] pre = a.grid(1);
		GraphViz g = t.graph("courses  (arrow: take this first → then that)", n, true);
		List<List<Integer>> next = new ArrayList<>();
		for (int i = 0; i < n; i++)
		{
			next.add(new ArrayList<>());
		}
		int[] indeg = new int[n];
		for (int[] p : pre)
		{
			next.get(p[1]).add(p[0]);
			indeg[p[0]]++;
			g.edge(p[1], p[0]);
		}
		layerize(g, n, next);
		for (int i = 0; i < n; i++)
		{
			g.badge(i, "in " + indeg[i]);
		}
		StackViz qv = t.row("ready  (no unmet prerequisites)");
		TextViz takenV = t.text("taken", 0);
		t.step("indegree[p[0]]++;", "Build the graph. Each course's badge counts its unmet prerequisites (its in-degree).");
		Deque<Integer> q = new ArrayDeque<>();
		for (int i = 0; i < n; i++)
		{
			if (indeg[i] == 0)
			{
				q.offer(i);
				qv.key(i, i);
				g.color(i, SEEN);
			}
		}
		t.step("queue.offer(i);", "Courses with 0 unmet prerequisites can be taken now: queue them.");
		int taken = 0;
		while (!q.isEmpty())
		{
			int course = q.poll();
			qv.popFront();
			taken++;
			takenV.set(taken);
			g.color(course, OK);
			t.var("taken", taken);
			t.step("taken++;", "Take course " + course + ".");
			for (int after : next.get(course))
			{
				indeg[after]--;
				g.badge(after, "in " + indeg[after]).colorEdge(course, after, OK);
				if (indeg[after] == 0)
				{
					q.offer(after);
					qv.key(after, after);
					g.color(after, SEEN);
					t.step("queue.offer(after);", "Course " + after + " has no unmet prerequisites left: it's ready.");
				}
				else
				{
					t.step("if (--indegree[after] == 0)", "Course " + after + " still waits on " + indeg[after] + " more.");
				}
			}
		}
		for (int i = 0; i < n; i++)
		{
			if (indeg[i] > 0)
			{
				g.color(i, BAD);
			}
		}
		boolean ok = taken == n;
		t.step("return taken == numCourses;", ok ? "All " + n + " courses taken: `true`." : (n - taken) + " course(s) never became ready: they're in a cycle (red). `false`. O(V + E).");
		return ok;
	}

	/** Left-to-right layers by longest path from a source (cycles fall back to a circle). */
	private static void layerize(GraphViz g, int n, List<List<Integer>> next)
	{
		int[] indeg = new int[n];
		for (List<Integer> l : next)
		{
			for (int v : l)
			{
				indeg[v]++;
			}
		}
		int[] layer = new int[n];
		Deque<Integer> q = new ArrayDeque<>();
		for (int i = 0; i < n; i++)
		{
			if (indeg[i] == 0)
			{
				q.add(i);
			}
		}
		int seen = 0;
		while (!q.isEmpty())
		{
			int u = q.poll();
			seen++;
			for (int v : next.get(u))
			{
				layer[v] = Math.max(layer[v], layer[u] + 1);
				if (--indeg[v] == 0)
				{
					q.add(v);
				}
			}
		}
		if (seen == n && n > 1)
		{
			g.layers(layer);
		}
	}

	// ------------------------------------------------------------------ union-find

	private static int find(Trace t, int[] parent, ArrayViz pv, int x)
	{
		while (parent[x] != x)
		{
			parent[x] = parent[parent[x]];
			pv.set(x, parent[x]);
			x = parent[x];
		}
		return x;
	}

	private static void colorGroups(GraphViz g, int[] parent)
	{
		for (int i = 0; i < parent.length; i++)
		{
			int r = i;
			while (parent[r] != r)
			{
				r = parent[r];
			}
			g.color(i, ISLAND[r % ISLAND.length]);
		}
	}

	static Object validTree(Trace t, Args a)
	{
		int n = a.num(0);
		int[][] edges = a.grid(1);
		GraphViz g = t.graph("graph", n, false);
		for (int[] e : edges)
		{
			g.edge(e[0], e[1]);
		}
		t.var("n", n);
		t.var("edges", edges.length);
		t.step("public boolean validTree", "A tree on n nodes has exactly n - 1 edges and no cycle.");
		if (edges.length != n - 1)
		{
			t.step("return false;@1", edges.length + " edges, but a tree on " + n + " nodes needs " + (n - 1) + ": `false`.");
			return false;
		}
		int[] parent = new int[n];
		for (int i = 0; i < n; i++)
		{
			parent[i] = i;
		}
		ArrayViz pv = t.array("parent  (union-find)", parent);
		colorGroups(g, parent);
		t.step("parent[i] = i;", "Union-find: every node starts as its own group (its own root). Same color = same group.");
		for (int[] e : edges)
		{
			int ra = find(t, parent, pv, e[0]);
			int rb = find(t, parent, pv, e[1]);
			g.colorEdge(e[0], e[1], CUR);
			yesNo(t, "Edge " + e[0] + "–" + e[1] + ": are they already in the same group?", ra == rb, ra == rb ? "Both lead to root " + ra + "." : "Roots " + ra + " and " + rb + " differ.");
			t.step("int b = find(e[1]);", "Edge " + e[0] + "–" + e[1] + ": find the roots, " + ra + " and " + rb + ".");
			if (ra == rb)
			{
				g.colorEdge(e[0], e[1], BAD);
				t.step("return false;@2", "Same root: they're already connected, so this edge closes a cycle. `false`.");
				return false;
			}
			parent[ra] = rb;
			pv.clear().set(ra, rb).color(ra, CUR);
			g.colorEdge(e[0], e[1], OK);
			colorGroups(g, parent);
			t.step("parent[a] = b;", "Different groups: merge them (root " + ra + " now points to " + rb + ").");
		}
		pv.clear();
		t.step("return true;", "n - 1 edges and no cycle: it's a tree. Nearly O(n) with path compression.");
		return true;
	}

	static Object components(Trace t, Args a)
	{
		int n = a.num(0);
		int[][] edges = a.grid(1);
		GraphViz g = t.graph("graph", n, false);
		for (int[] e : edges)
		{
			g.edge(e[0], e[1]);
		}
		int[] parent = new int[n];
		for (int i = 0; i < n; i++)
		{
			parent[i] = i;
		}
		ArrayViz pv = t.array("parent  (union-find)", parent);
		int count = n;
		TextViz cv = t.text("count", count);
		colorGroups(g, parent);
		t.step("int count = n;", "Union-find: every node starts alone, so " + n + " components. Each edge that joins two different groups removes one.");
		for (int[] e : edges)
		{
			int ra = find(t, parent, pv, e[0]);
			int rb = find(t, parent, pv, e[1]);
			g.colorEdge(e[0], e[1], CUR);
			number(t, "Edge " + e[0] + "–" + e[1] + " (roots " + ra + " and " + rb + "). Count after it?", ra != rb ? count - 1 : count, ra != rb ? "Different groups merge: one fewer component." : "Same group already: nothing changes.", count + 1 == count ? count : count + 1, ra != rb ? count : count - 1);
			t.step("int b = find(e[1]);", "Edge " + e[0] + "–" + e[1] + ": roots " + ra + " and " + rb + ".");
			if (ra != rb)
			{
				parent[ra] = rb;
				count--;
				cv.set(count);
				pv.clear().set(ra, rb).color(ra, CUR);
				g.colorEdge(e[0], e[1], OK);
				colorGroups(g, parent);
				t.var("count", count);
				t.step("count--;", "Two groups became one. Components: " + count + ".");
			}
			else
			{
				g.colorEdge(e[0], e[1], SEEN);
				t.step("if (a != b)", "Already in the same group: no change.");
			}
		}
		pv.clear();
		t.step("return count;", "Components: " + c(count) + ".");
		return count;
	}

	// ------------------------------------------------------------------ alien dictionary

	static Object alien(Trace t, Args a)
	{
		String[] words = a.strs(0);
		StackViz wv = t.row("words  (in alien order)");
		for (String w : words)
		{
			wv.push(w);
		}
		Map<Character, Set<Character>> next = new LinkedHashMap<>();
		Map<Character, Integer> indeg = new LinkedHashMap<>();
		for (String w : words)
		{
			for (char ch : w.toCharArray())
			{
				next.putIfAbsent(ch, new LinkedHashSet<>());
				indeg.putIfAbsent(ch, 0);
			}
		}
		List<Character> letters = new ArrayList<>(indeg.keySet());
		GraphViz g = t.graph("letters  (arrow: comes before)", letters.size(), true);
		for (int i = 0; i < letters.size(); i++)
		{
			g.labels[i] = String.valueOf(letters.get(i));
		}
		t.step("indegree.putIfAbsent(c, 0);", "Each letter is a node. Neighboring words tell us one ordering rule each: at their first different letter.");
		for (int i = 0; i + 1 < words.length; i++)
		{
			String x = words[i];
			String y = words[i + 1];
			wv.clear().color(i, CUR).color(i + 1, CUR);
			if (x.length() > y.length() && x.startsWith(y))
			{
				wv.color(i, BAD).color(i + 1, BAD);
				t.step("return \"\";@1", c(x) + " comes before its own prefix " + c(y) + ": no order can do that. Return `\"\"`.");
				return "";
			}
			boolean found = false;
			for (int j = 0; j < Math.min(x.length(), y.length()); j++)
			{
				char p = x.charAt(j);
				char q = y.charAt(j);
				if (p != q)
				{
					found = true;
					if (next.get(p).add(q))
					{
						indeg.merge(q, 1, Integer::sum);
						int u = letters.indexOf(p);
						int v = letters.indexOf(q);
						g.edge(u, v).colorEdge(u, v, CUR);
						g.badge(v, "in " + indeg.get(q));
					}
					t.step("if (next.get(x).add(y))", c(x) + " before " + c(y) + ": first difference at position " + j + ", so " + c(p) + " comes before " + c(q) + ".");
					break;
				}
			}
			if (!found)
			{
				t.step("for (int j = 0; j < Math.min(a.length(), b.length()); j++)", c(x) + " and " + c(y) + " don't differ where they overlap: no rule from this pair.");
			}
		}
		wv.clear();
		g.clear();
		for (int i = 0; i < letters.size(); i++)
		{
			g.badge(i, "in " + indeg.get(letters.get(i)));
		}
		Deque<Character> q = new ArrayDeque<>();
		StackViz qv = t.row("ready letters");
		for (Map.Entry<Character, Integer> e : indeg.entrySet())
		{
			if (e.getValue() == 0)
			{
				q.offer(e.getKey());
				qv.push(e.getKey());
				g.color(letters.indexOf(e.getKey()), SEEN);
			}
		}
		TextViz outV = t.text("order", "\"\"");
		t.step("queue.offer(e.getKey());", "Topological sort: letters with nothing required before them can go first.");
		StringBuilder out = new StringBuilder();
		while (!q.isEmpty())
		{
			char ch = q.poll();
			qv.popFront();
			out.append(ch);
			outV.set(out.toString());
			int u = letters.indexOf(ch);
			g.color(u, OK);
			t.step("out.append(c);", "Next in the order: " + c(ch) + ".");
			for (char d : next.get(ch))
			{
				int left = indeg.merge(d, -1, Integer::sum);
				int v = letters.indexOf(d);
				g.badge(v, "in " + left).colorEdge(u, v, OK);
				if (left == 0)
				{
					q.offer(d);
					qv.push(d);
					g.color(v, SEEN);
					t.step("queue.offer(d);", c(d) + " has nothing left before it: ready.");
				}
			}
		}
		boolean ok = out.length() == indeg.size();
		String res = ok ? out.toString() : "";
		if (!ok)
		{
			for (int i = 0; i < letters.size(); i++)
			{
				if (indeg.get(letters.get(i)) > 0)
				{
					g.color(i, BAD);
				}
			}
		}
		t.step("return out.length() == indegree.size()", ok ? "Order: " + c(res) + "." : "Some letters never became ready (a cycle): return `\"\"`.");
		return res;
	}
}
