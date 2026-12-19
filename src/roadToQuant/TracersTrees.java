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

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Deque;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import roadToQuant.Trace.Args;
import roadToQuant.Viz.ArrayViz;
import roadToQuant.Viz.GridViz;
import roadToQuant.Viz.NTreeViz;
import roadToQuant.Viz.StackViz;
import roadToQuant.Viz.TNode;
import roadToQuant.Viz.TextViz;
import roadToQuant.Viz.TreeViz;

/** Tree and trie walkthroughs. */
final class TracersTrees {

	private TracersTrees()
	{
	}

	static void reg(Map<String, Tracer> m)
	{
		m.put("invert-binary-tree", TracersTrees::invert);
		m.put("maximum-depth-of-binary-tree", TracersTrees::maxDepth);
		m.put("same-tree", TracersTrees::sameTree);
		m.put("subtree-of-another-tree", TracersTrees::subtree);
		m.put("lowest-common-ancestor-of-a-binary-search-tree", TracersTrees::lca);
		m.put("binary-tree-level-order-traversal", TracersTrees::levelOrder);
		m.put("validate-binary-search-tree", TracersTrees::validate);
		m.put("kth-smallest-element-in-a-bst", TracersTrees::kth);
		m.put("construct-binary-tree-from-preorder-and-inorder-traversal", TracersTrees::construct);
		m.put("binary-tree-maximum-path-sum", TracersTrees::maxPath);
		m.put("serialize-and-deserialize-binary-tree", TracersTrees::codec);
		m.put("implement-trie", TracersTrees::trie);
		m.put("design-add-and-search-words-data-structure", TracersTrees::wordDictionary);
		m.put("word-search-ii", TracersTrees::wordSearch2);
	}

	/** LeetCode level order with nulls, trailing nulls trimmed. */
	static List<Integer> level(TNode root)
	{
		List<Integer> out = new ArrayList<>();
		if (root == null)
		{
			return out;
		}
		java.util.LinkedList<TNode> q = new java.util.LinkedList<>();
		q.add(root);
		while (!q.isEmpty())
		{
			TNode n = q.poll();
			if (n == null)
			{
				out.add(null);
				continue;
			}
			out.add(n.val);
			q.add(n.left);
			q.add(n.right);
		}
		while (!out.isEmpty() && out.get(out.size() - 1) == null)
		{
			out.remove(out.size() - 1);
		}
		return out;
	}

	static String nv(TNode n)
	{
		return n == null ? "null" : String.valueOf(n.val);
	}

	// ------------------------------------------------------------------ invert

	static Object invert(Trace t, Args a)
	{
		TreeViz tv = t.tree("root", a.tree(0));
		t.step("public TreeNode invertTree", "Mirror the tree: at every node swap the left and right children, then do the same inside both subtrees.");
		inv(t, tv, tv.root);
		tv.clear().noPtr("root");
		t.step("return root;", "Every node was swapped once: the tree is mirrored. O(n) time, O(height) stack.");
		return level(tv.root);
	}

	private static void inv(Trace t, TreeViz tv, TNode n)
	{
		if (n == null)
		{
			t.leaf("∅", null);
			return;
		}
		t.call("invert(" + n.val + ")");
		tv.color(n, CUR).ptr("root", n);
		t.ask("After the swap, what will " + c(n.val) + "'s left child be?", 0, "The right child moves to the left.", nv(n.right), nv(n.left));
		t.step("TreeNode tmp = root.left;", "At " + c(n.val) + ": swap its children (" + nv(n.left) + " and " + nv(n.right) + ").");
		TNode tmp = n.left;
		n.left = n.right;
		n.right = tmp;
		tv.color(n, OK);
		t.step("root.right = tmp;", "Swapped. Now mirror the left subtree, then the right one.");
		inv(t, tv, n.left);
		inv(t, tv, n.right);
		t.ret(n.val);
	}

	// ------------------------------------------------------------------ max depth

	static Object maxDepth(Trace t, Args a)
	{
		TreeViz tv = t.tree("root", a.tree(0));
		t.step("public int maxDepth", "The depth of a tree is 1 (this node) + the depth of its deeper subtree. An empty tree has depth 0.");
		int d = depth(t, tv, tv.root);
		tv.noPtr("root");
		t.step("return 1 + Math.max", "Maximum depth: " + c(d) + ". Every node is visited once: O(n).");
		return d;
	}

	private static int depth(Trace t, TreeViz tv, TNode n)
	{
		if (n == null)
		{
			t.leaf("∅", 0);
			return 0;
		}
		t.call("depth(" + n.val + ")");
		tv.color(n, CUR).ptr("root", n);
		t.step("if (root == null)", "Visit " + c(n.val) + ". First find the depth of both of its subtrees.");
		int l = depth(t, tv, n.left);
		int r = depth(t, tv, n.right);
		int d = 1 + Math.max(l, r);
		tv.ptr("root", n);
		number(t, "Left depth " + l + ", right depth " + r + ". What is depth(" + n.val + ")?", d, "1 for this node + the deeper side (" + Math.max(l, r) + ").", l + r + 1 == d ? d + 1 : l + r + 1, Math.max(l, r));
		tv.color(n, OK).badge(n, "d=" + d);
		t.ret(d);
		t.step("return 1 + Math.max", "depth(" + n.val + ") = 1 + max(" + l + ", " + r + ") = " + c(d) + ".");
		return d;
	}

	// ------------------------------------------------------------------ same tree

	static Object sameTree(Trace t, Args a)
	{
		TreeViz tp = t.tree("p", a.tree(0));
		TreeViz tq = t.beside(TreeViz.of("q", a.tree(1)));
		t.step("public boolean isSameTree", "Walk both trees in lockstep. At each position: both empty is fine, one empty is a mismatch, otherwise the values and both subtrees must match.");
		boolean r = same(t, tp, tq, tp.root, tq.root);
		tp.noPtr("p");
		tq.noPtr("q");
		t.step("return p.val == q.val", r ? "Every position matched: `true`." : "A position didn't match: `false`.");
		return r;
	}

	private static boolean same(Trace t, TreeViz tp, TreeViz tq, TNode p, TNode q)
	{
		if (p == null && q == null)
		{
			t.leaf("∅", true);
			return true;
		}
		t.call("same(" + nv(p) + ", " + nv(q) + ")");
		if (p != null)
		{
			tp.ptr("p", p).color(p, CUR);
		}
		if (q != null)
		{
			tq.ptr("q", q).color(q, CUR);
		}
		if (p == null || q == null)
		{
			tp.color(p, BAD);
			tq.color(q, BAD);
			t.ret(false);
			t.step("return false;", "Only one tree has a node here (" + nv(p) + " vs " + nv(q) + "): not the same.");
			return false;
		}
		yesNo(t, "Compare " + c(p.val) + " and " + c(q.val) + ". Do they match?", p.val == q.val, p.val == q.val ? "Same value; next the subtrees get compared." : "Different values.");
		if (p.val != q.val)
		{
			tp.color(p, BAD);
			tq.color(q, BAD);
			t.ret(false);
			t.step("return p.val == q.val", c(p.val) + " vs " + c(q.val) + ": different values. `false`.");
			return false;
		}
		tp.color(p, OK);
		tq.color(q, OK);
		t.step("return p.val == q.val", "Both are " + c(p.val) + ". Now the left subtrees must match, then the right subtrees.");
		boolean r = same(t, tp, tq, p.left, q.left) && same(t, tp, tq, p.right, q.right);
		t.ret(r);
		return r;
	}

	// ------------------------------------------------------------------ subtree

	static Object subtree(Trace t, Args a)
	{
		TreeViz tr = t.tree("root", a.tree(0));
		TreeViz ts = t.beside(TreeViz.of("subRoot", a.tree(1)));
		t.stackOnly();
		t.step("public boolean isSubtree", "Try every node of `root` as the top of a copy of `subRoot`: run the same-tree check there.");
		boolean r = isSub(t, tr, ts, tr.root);
		t.step("return same(root, subRoot)", r ? "Found a matching subtree: `true`." : "No node of `root` starts a copy of `subRoot`: `false`. Worst case O(n · m).");
		return r;
	}

	private static boolean isSub(Trace t, TreeViz tr, TreeViz ts, TNode n)
	{
		if (n == null)
		{
			return false;
		}
		t.call("isSubtree(" + n.val + ")");
		tr.clear().ptr("start", n).color(n, CUR);
		ts.clear();
		t.step("return same(root, subRoot)", "Try " + c(n.val) + " as the top of the match.");
		boolean m = sameCmp(t, tr, ts, n, ts.root);
		if (m)
		{
			t.ret(true);
			t.step("return same(root, subRoot)", "Every node matched starting at " + c(n.val) + ".");
			return true;
		}
		tr.clear().ptr("start", n).color(n, DIM);
		t.step("return same(root, subRoot)", "No match at " + c(n.val) + ". Try its left subtree, then its right.");
		boolean r = isSub(t, tr, ts, n.left) || isSub(t, tr, ts, n.right);
		t.ret(r);
		return r;
	}

	private static boolean sameCmp(Trace t, TreeViz tr, TreeViz ts, TNode x, TNode y)
	{
		if (x == null || y == null)
		{
			if (x != y)
			{
				tr.color(x, BAD);
				ts.color(y, BAD);
				t.step("return a == b;", "One side is missing here (" + nv(x) + " vs " + nv(y) + "): mismatch.");
			}
			return x == y;
		}
		boolean eq = x.val == y.val;
		tr.color(x, eq ? OK : BAD);
		ts.color(y, eq ? OK : BAD);
		t.step("return a.val == b.val && same(a.left, b.left)", c(x.val) + (eq ? " matches " : " doesn't match ") + c(y.val) + ".");
		return eq && sameCmp(t, tr, ts, x.left, y.left) && sameCmp(t, tr, ts, x.right, y.right);
	}

	// ------------------------------------------------------------------ LCA in a BST

	private static TNode find(TNode n, int v)
	{
		while (n != null && n.val != v)
		{
			n = v < n.val ? n.left : n.right;
		}
		return n;
	}

	static Object lca(Trace t, Args a)
	{
		TreeViz tv = t.tree("root", a.tree(0));
		int p = a.num(1);
		int q = a.num(2);
		TNode pn = find(tv.root, p);
		TNode qn = find(tv.root, q);
		tv.badge(pn, "p").badge(qn, "q");
		t.var("p", p);
		t.var("q", q);
		TNode n = tv.root;
		tv.ptr("n", n);
		t.step("TreeNode n = root;", "In a BST, smaller values go left and bigger go right. Walk down from the root until p and q are no longer on the same side.");
		while (n != null)
		{
			tv.color(n, CUR);
			boolean left = p < n.val && q < n.val;
			boolean right = p > n.val && q > n.val;
			t.ask("At " + c(n.val) + " with p = " + p + " and q = " + q + ". Where next?", left ? 0 : right ? 1 : 2,
					left ? "Both are smaller than " + n.val + "." : right ? "Both are bigger than " + n.val + "." : "They split here (or one of them is " + n.val + "), so this is the answer.",
					"Go left", "Go right", "Stop: this is the LCA");
			if (left)
			{
				tv.color(n, DIM);
				n = n.left;
				tv.ptr("n", n);
				t.step("n = n.left;", "Both " + p + " and " + q + " are smaller: the answer is in the left subtree.");
			}
			else if (right)
			{
				tv.color(n, DIM);
				n = n.right;
				tv.ptr("n", n);
				t.step("n = n.right;", "Both are bigger: go right.");
			}
			else
			{
				tv.color(n, OK);
				t.step("return n;", "p and q split at " + c(n.val) + " (or one of them is it). It's the lowest common ancestor. O(height).");
				return n.val;
			}
		}
		return null;
	}

	// ------------------------------------------------------------------ level order

	static Object levelOrder(Trace t, Args a)
	{
		TreeViz tv = t.tree("root", a.tree(0));
		StackViz qv = t.row("queue  (front on the left)");
		StackViz lv = t.row("this level");
		TextViz outV = t.text("out", "[]");
		List<List<Integer>> out = new ArrayList<>();
		if (tv.root == null)
		{
			t.step("return out;@1", "Empty tree: return `[]`.");
			return out;
		}
		ArrayDeque<TNode> q = new ArrayDeque<>();
		q.add(tv.root);
		qv.key(tv.root.id, tv.root.val);
		tv.color(tv.root, SEEN);
		t.step("queue.offer(root);", "Breadth-first: a queue holds the nodes waiting to be visited, closest level first.");
		while (!q.isEmpty())
		{
			int size = q.size();
			List<Integer> level = new ArrayList<>();
			lv.reset();
			t.var("size", size);
			number(t, "How many nodes are in this level?", size, "Everything in the queue right now is exactly one level.", size + 1, Math.max(1, size - 1) == size ? size + 2 : Math.max(1, size - 1));
			t.step("int size = queue.size();", "The queue holds exactly one level: " + size + (size == 1 ? " node." : " nodes."));
			for (int i = 0; i < size; i++)
			{
				TNode n = q.poll();
				qv.popFront();
				level.add(n.val);
				lv.push(n.val);
				tv.color(n, OK).ptr("n", n);
				t.step("TreeNode n = queue.poll();", "Take " + c(n.val) + " from the front.");
				boolean added = false;
				for (TNode k : new TNode[] { n.left, n.right })
				{
					if (k != null)
					{
						q.add(k);
						qv.key(k.id, k.val);
						tv.color(k, SEEN);
						added = true;
					}
				}
				if (added)
				{
					t.step("queue.offer(n.left);", "Its children (" + nv(n.left) + ", " + nv(n.right) + ") join the back of the queue for the next level.");
				}
			}
			out.add(level);
			outV.set(out);
			t.step("out.add(level);", "Level done: " + c(level) + ".");
		}
		tv.noPtr("n");
		t.step("return out;@2", "All levels: " + c(out) + ". Each node is queued once: O(n).");
		return out;
	}

	// ------------------------------------------------------------------ validate BST

	private static String b(long v)
	{
		return v == Long.MIN_VALUE ? "-∞" : v == Long.MAX_VALUE ? "∞" : String.valueOf(v);
	}

	static Object validate(Trace t, Args a)
	{
		TreeViz tv = t.tree("root", a.tree(0));
		t.step("return valid(root, Long.MIN_VALUE, Long.MAX_VALUE);", "Every node must fit inside a range set by ALL its ancestors, not just its parent. The root can be anything: (-∞, ∞).");
		boolean r = valid(t, tv, tv.root, Long.MIN_VALUE, Long.MAX_VALUE);
		tv.noPtr("n");
		t.step("return valid(n.left, low, n.val)", r ? "Every node fit its range: it's a valid BST." : "A node broke its range: not a valid BST.");
		return r;
	}

	private static boolean valid(Trace t, TreeViz tv, TNode n, long low, long high)
	{
		if (n == null)
		{
			t.leaf("∅", true);
			return true;
		}
		t.call("valid(" + n.val + ", " + b(low) + ", " + b(high) + ")");
		tv.color(n, CUR).ptr("n", n).badge(n, "(" + b(low) + ", " + b(high) + ")");
		boolean in = n.val > low && n.val < high;
		yesNo(t, "Is " + c(n.val) + " strictly inside (" + b(low) + ", " + b(high) + ")?", in, in ? "It is." : "It's outside the range its ancestors allow.");
		if (!in)
		{
			tv.color(n, BAD);
			t.ret(false);
			t.step("return false;", c(n.val) + " is outside (" + b(low) + ", " + b(high) + "): not a valid BST.");
			return false;
		}
		tv.color(n, OK);
		t.step("return valid(n.left, low, n.val)", c(n.val) + " fits. Its left subtree must stay in (" + b(low) + ", " + n.val + "), its right subtree in (" + n.val + ", " + b(high) + ").");
		boolean r = valid(t, tv, n.left, low, n.val) && valid(t, tv, n.right, n.val, high);
		t.ret(r);
		return r;
	}

	// ------------------------------------------------------------------ kth smallest

	static Object kth(Trace t, Args a)
	{
		TreeViz tv = t.tree("root", a.tree(0));
		int k = a.num(1);
		StackViz sv = t.stack("stack");
		sv.beside = true;
		Deque<TNode> stack = new ArrayDeque<>();
		TNode n = tv.root;
		t.var("k", k);
		t.step("Deque<TreeNode> stack", "In-order (left, node, right) visits a BST from smallest to largest. Do it with a stack and count down k.");
		while (n != null || !stack.isEmpty())
		{
			while (n != null)
			{
				stack.push(n);
				sv.key(n.id, n.val);
				tv.color(n, SEEN).ptr("n", n);
				t.step("stack.push(n);", "Push " + c(n.val) + " and keep going left.");
				n = n.left;
			}
			n = stack.pop();
			sv.pop();
			tv.color(n, CUR).ptr("n", n);
			yesNo(t, "Pop " + c(n.val) + ". k is " + k + " before counting it. Is it the answer?", k - 1 == 0, k - 1 == 0 ? "Counting it brings k to 0." : "After counting it, k is " + (k - 1) + ".");
			k--;
			t.var("k", k);
			t.step("n = stack.pop();", "Pop " + c(n.val) + ": the next smallest value. k counts down to " + k + ".");
			if (k == 0)
			{
				tv.color(n, OK);
				t.step("return n.val;", "k hit 0: the answer is " + c(n.val) + ". O(height + k).");
				return n.val;
			}
			tv.color(n, DIM);
			n = n.right;
			t.step("n = n.right;", "Now visit " + (n == null ? "the right subtree (empty)." : c(n.val) + "'s side: the right subtree."));
		}
		return -1;
	}

	// ------------------------------------------------------------------ construct from preorder + inorder

	private static int preIdx;

	static Object construct(Trace t, Args a)
	{
		int[] pre = a.ints(0);
		int[] in = a.ints(1);
		ArrayViz pa = t.array("preorder", pre);
		ArrayViz ia = t.array("inorder", in);
		TreeViz tv = t.tree("built so far", new Integer[0]);
		t.stackOnly();
		Map<Integer, Integer> where = new HashMap<>();
		for (int i = 0; i < in.length; i++)
		{
			where.put(in[i], i);
		}
		preIdx = 0;
		t.step("where.put(inorder[i], i);", "Preorder lists each root before its subtrees. Inorder puts the left subtree before the root and the right subtree after. A map finds any value's spot in inorder.");
		TNode root = build(t, pa, ia, tv, pre, where, 0, in.length - 1, null, false);
		pa.clear().noPtr("pre");
		ia.clear().noRange("subtree");
		t.step("return build(preorder, 0, inorder.length - 1);", "Built the whole tree. Each value is placed once with an O(1) lookup: O(n).");
		return level(root);
	}

	private static TNode build(Trace t, ArrayViz pa, ArrayViz ia, TreeViz tv, int[] pre, Map<Integer, Integer> where, int lo, int hi, TNode parent, boolean right)
	{
		if (lo > hi)
		{
			return null;
		}
		t.call("build(" + lo + ", " + hi + ")");
		int v = pre[preIdx++];
		TNode node = TreeViz.node(v);
		if (parent == null)
		{
			tv.root = node;
		}
		else if (right)
		{
			parent.right = node;
		}
		else
		{
			parent.left = node;
		}
		int r = where.get(v);
		pa.clear().ptr("pre", preIdx - 1).color(preIdx - 1, CUR);
		for (int k = 0; k < preIdx - 1; k++)
		{
			pa.color(k, DIM);
		}
		ia.clear().range("subtree", lo, hi, WIN);
		tv.clear().color(node, CUR);
		t.step("TreeNode root = new TreeNode(preorder[pre++]);", "Next in preorder is " + c(v) + ": the root of inorder[" + lo + ".." + hi + "].");
		ia.color(r, CUR).colors(lo, r - 1, SEEN).colors(r + 1, hi, ALT);
		t.step("int r = where.get(root.val);", c(v) + " sits at inorder index " + r + ": " + (r - lo) + " value(s) left of it form its left subtree (blue), " + (hi - r) + " right of it form its right subtree (purple).");
		build(t, pa, ia, tv, pre, where, lo, r - 1, node, false);
		build(t, pa, ia, tv, pre, where, r + 1, hi, node, true);
		t.ret(v);
		return node;
	}

	// ------------------------------------------------------------------ max path sum

	private static int best;
	private static TextViz bestV;

	static Object maxPath(Trace t, Args a)
	{
		TreeViz tv = t.tree("root", a.tree(0));
		bestV = t.text("best", "-∞");
		best = Integer.MIN_VALUE;
		t.step("best = Integer.MIN_VALUE;", "Any path has one highest point where it bends. For each node: best path bending here = node + best gain down the left + best gain down the right.");
		gain(t, tv, tv.root);
		tv.noPtr("n");
		t.step("return best;", "The best path sum is " + c(best) + ". One post-order pass: O(n).");
		return best;
	}

	private static int gain(Trace t, TreeViz tv, TNode n)
	{
		if (n == null)
		{
			t.leaf("∅", 0);
			return 0;
		}
		t.call("gain(" + n.val + ")");
		int l = Math.max(0, gain(t, tv, n.left));
		int r = Math.max(0, gain(t, tv, n.right));
		int path = n.val + l + r;
		tv.color(n, CUR).ptr("n", n);
		number(t, "At " + c(n.val) + ": left gain " + l + ", right gain " + r + ". Best path bending here?", path, c(n.val + " + " + l + " + " + r + " = " + path) + ".", n.val + Math.max(l, r) == path ? path + 1 : n.val + Math.max(l, r), n.val);
		boolean better = path > best;
		best = Math.max(best, path);
		bestV.set(best);
		t.var("best", best);
		if (better)
		{
			tv.color(n, OK);
		}
		t.step("best = Math.max(best, n.val + left + right);", "A path bending at " + c(n.val) + ": " + c(n.val + " + " + l + " + " + r + " = " + path) + (better ? ". New best!" : "."));
		int g = n.val + Math.max(l, r);
		tv.badge(n, "gain " + g);
		if (!better)
		{
			tv.color(n, SEEN);
		}
		t.ret(g);
		t.step("return n.val + Math.max(left, right);", "Going up to its parent, a path can use only one side: gain = " + c(n.val + " + " + Math.max(l, r) + " = " + g) + ". (A negative gain counts as 0: we'd just skip it.)");
		return g;
	}

	// ------------------------------------------------------------------ serialize / deserialize

	static Object codec(Trace t, Args a)
	{
		TreeViz tv = t.tree("tree", a.tree(0));
		StackViz tokens = t.row("serialized tokens");
		t.stackOnly();
		t.step("public String serialize(TreeNode root)", "Write the tree in preorder (node, left, right) and write `#` for every missing child. With the `#`s, the shape can be rebuilt exactly.");
		List<String> toks = new ArrayList<>();
		write(t, tv, tokens, tv.root, toks);
		tv.clear();
		t.step("return sb.toString();", "Serialized: " + c(String.join(",", toks) + ",") + ".");
		TreeViz out = t.tree("rebuilt", new Integer[0]);
		int[] at = { 0 };
		read(t, out, tokens, toks, at, null, false);
		tokens.clear();
		t.step("return build(tokens, at);", "Rebuilt the same tree from the tokens. Both directions are O(n).");
		return level(out.root);
	}

	private static void write(Trace t, TreeViz tv, StackViz tokens, TNode n, List<String> toks)
	{
		if (n == null)
		{
			toks.add("#");
			tokens.push("#").color(tokens.size() - 1, DIM);
			t.step("sb.append(\"#,\");", "Missing child: write `#`.");
			return;
		}
		t.call("write(" + n.val + ")");
		toks.add(String.valueOf(n.val));
		tokens.push(n.val).color(tokens.size() - 1, CUR);
		tv.color(n, OK);
		t.step("sb.append(n.val).append(',');", "Write " + c(n.val) + ", then its left subtree, then its right subtree.");
		tokens.color(tokens.size() - 1, null);
		write(t, tv, tokens, n.left, toks);
		write(t, tv, tokens, n.right, toks);
		t.ret(null);
	}

	private static TNode read(Trace t, TreeViz out, StackViz tokens, List<String> toks, int[] at, TNode parent, boolean right)
	{
		int i = at[0]++;
		String tok = toks.get(i);
		tokens.clear().color(i, CUR);
		if (tok.equals("#"))
		{
			t.step("return null;", "Token `#`: no node here.");
			return null;
		}
		t.call("build(" + tok + ")");
		TNode n = TreeViz.node(Integer.parseInt(tok));
		if (parent == null)
		{
			out.root = n;
		}
		else if (right)
		{
			parent.right = n;
		}
		else
		{
			parent.left = n;
		}
		out.clear().color(n, CUR);
		t.ask("Token " + c(tok) + " became a node. Which part of the tree do the next tokens build?", 0, "Preorder: after a node comes its whole left subtree.", "Its left subtree", "Its right subtree", "Its parent's other child");
		t.step("TreeNode n = new TreeNode(Integer.parseInt(t));", "Token " + c(tok) + ": make the node, then build its left subtree from the next tokens, then its right.");
		read(t, out, tokens, toks, at, n, false);
		read(t, out, tokens, toks, at, n, true);
		out.color(n, OK);
		t.ret(null);
		return n;
	}

	// ------------------------------------------------------------------ trie

	/** A small trie mirror: node id -> children by letter. */
	private static final class Mini {
		final NTreeViz v;
		final List<Map<Character, Integer>> kids = new ArrayList<>();
		final List<Boolean> end = new ArrayList<>();

		Mini(NTreeViz v)
		{
			this.v = v;
			kids.add(new java.util.TreeMap<>());
			end.add(false);
		}

		Integer child(int n, char c)
		{
			return kids.get(n).get(c);
		}

		int add(int n, char c)
		{
			int id = v.add(n, String.valueOf(c));
			kids.get(n).put(c, id);
			kids.add(new java.util.TreeMap<>());
			end.add(false);
			return id;
		}
	}

	private static void insert(Trace t, Mini m, String w, boolean wd)
	{
		int n = 0;
		m.v.clear().ptr("n", 0).color(0, CUR);
		t.step(wd ? "public void addWord(String word)" : "public void insert(String word)", "Insert " + c(w) + ": follow its letters from the root, making nodes that don't exist yet.");
		for (char ch : w.toCharArray())
		{
			Integer k = m.child(n, ch);
			if (k == null)
			{
				k = m.add(n, ch);
				m.v.color(k, CUR);
				n = k;
				m.v.ptr("n", n);
				t.step(wd ? "n.next[i] = new Node();" : "n.next[i] = new TrieNode();", "No " + c(ch) + " branch yet: create it.");
			}
			else
			{
				n = k;
				m.v.color(n, SEEN).ptr("n", n);
				t.step("n = n.next[i];", c(ch) + " already exists (shared prefix): just walk down.");
			}
		}
		m.end.set(n, true);
		m.v.end(n, true).color(n, OK);
		t.step("n.end = true;", "Mark this node: a word ends here (gold ring).");
	}

	static Object trie(Trace t, Args a)
	{
		String[] ops = a.strs(0);
		List<?> args = a.list(1);
		NTreeViz tv = t.ntree("trie", "·");
		Mini m = new Mini(tv);
		TextViz call = t.text("call", "");
		List<Object> out = new ArrayList<>();
		for (int i = 0; i < ops.length; i++)
		{
			String op = ops[i];
			List<?> as = (List<?>) args.get(i);
			String w = as.isEmpty() ? "" : ((Values.Str) as.get(0)).s;
			call.set(op + (as.isEmpty() ? "()" : "(\"" + w + "\")"));
			tv.clear().noPtr("n");
			if (op.equals("Trie"))
			{
				out.add(null);
				t.step("public Trie()", "A trie stores words letter by letter down from a shared root. Words with the same prefix share nodes.");
				continue;
			}
			if (op.equals("insert"))
			{
				insert(t, m, w, false);
				out.add(null);
				continue;
			}
			boolean search = op.equals("search");
			int n = 0;
			boolean ok = true;
			for (char ch : w.toCharArray())
			{
				Integer k = m.child(n, ch);
				if (k == null)
				{
					ok = false;
					tv.color(n, BAD);
					t.step("return null;", "No " + c(ch) + " branch under here: the walk fails.");
					break;
				}
				n = k;
				tv.color(n, SEEN).ptr("n", n);
				t.step("n = n.next[c - 'a'];", "Follow " + c(ch) + ".");
			}
			boolean res = ok && (!search || m.end.get(n));
			if (ok)
			{
				yesNo(t, op + "(\"" + w + "\"): the walk reached the last letter. Does it return true?", res,
						search ? (m.end.get(n) ? "A word ends at this node." : "The path exists, but no word ends here (it's only a prefix).") : "Any existing path is a prefix.");
				tv.color(n, res ? OK : BAD);
				t.step(search ? "return n != null && n.end;" : "return walk(prefix) != null;",
						search ? (res ? "A word ends here: `true`." : "The path exists but no word ends at this node: `false`.") : "The prefix path exists: `true`.");
			}
			out.add(res);
		}
		tv.clear().noPtr("n");
		call.set("");
		t.step("private TrieNode walk(String s)", "Each operation costs O(length of the word), no matter how many words are stored.");
		return out;
	}

	static Object wordDictionary(Trace t, Args a)
	{
		String[] ops = a.strs(0);
		List<?> args = a.list(1);
		NTreeViz tv = t.ntree("trie", "·");
		Mini m = new Mini(tv);
		TextViz call = t.text("call", "");
		t.stackOnly();
		List<Object> out = new ArrayList<>();
		for (int i = 0; i < ops.length; i++)
		{
			String op = ops[i];
			List<?> as = (List<?>) args.get(i);
			String w = as.isEmpty() ? "" : ((Values.Str) as.get(0)).s;
			call.set(op + (as.isEmpty() ? "()" : "(\"" + w + "\")"));
			tv.clear().noPtr("n");
			if (op.equals("WordDictionary"))
			{
				out.add(null);
				t.step("public WordDictionary()", "A trie of the added words. A `.` in a search can be any letter, so at a `.` we try every branch.");
				continue;
			}
			if (op.equals("addWord"))
			{
				insert(t, m, w, true);
				out.add(null);
				continue;
			}
			tv.clear();
			t.step("return dfs(root, word, 0);", "Search " + c(w) + " from the root.");
			boolean res = dfsWord(t, m, w, 0, 0);
			tv.clear().noPtr("n");
			t.step("return dfs(root, word, 0);", "search(" + c(w) + ") = " + c(res) + ".");
			out.add(res);
		}
		call.set("");
		t.step("private boolean dfs(Node n, String word, int i)", "Plain letters cost O(1) each; a `.` can branch up to 26 ways.");
		return out;
	}

	private static boolean dfsWord(Trace t, Mini m, String w, int n, int i)
	{
		if (i == w.length())
		{
			boolean e = m.end.get(n);
			m.v.color(n, e ? OK : BAD).ptr("n", n);
			t.step("return n.end;", e ? "All letters matched and a word ends here." : "All letters matched, but no word ends here.");
			return e;
		}
		char ch = w.charAt(i);
		t.call("dfs(" + m.v.nodes.get(n).label + ", " + i + ")");
		if (ch == '.')
		{
			m.v.color(n, CUR).ptr("n", n);
			t.step("if (c == '.')", "`.` at position " + i + ": try every child of this node.");
			for (Map.Entry<Character, Integer> e : m.kids.get(n).entrySet())
			{
				m.v.color(e.getValue(), SEEN).ptr("n", e.getValue());
				t.step("if (child != null && dfs(child, word, i + 1))", "Try branch " + c(e.getKey()) + " for the `.`.");
				if (dfsWord(t, m, w, e.getValue(), i + 1))
				{
					t.ret(true);
					return true;
				}
				m.v.color(e.getValue(), DIM);
			}
			t.ret(false);
			return false;
		}
		Integer k = m.child(n, ch);
		if (k == null)
		{
			m.v.color(n, BAD).ptr("n", n);
			t.ret(false);
			t.step("return child != null && dfs(child, word, i + 1);", "No " + c(ch) + " branch here: dead end.");
			return false;
		}
		m.v.color(k, SEEN).ptr("n", k);
		t.step("Node child = n.next[c - 'a'];", "Follow " + c(ch) + ".");
		boolean r = dfsWord(t, m, w, k, i + 1);
		t.ret(r);
		return r;
	}

	// ------------------------------------------------------------------ word search II

	static Object wordSearch2(Trace t, Args a)
	{
		char[][] board = a.chars(0);
		String[] words = a.strs(1);
		GridViz g = t.grid("board", board);
		NTreeViz tv = t.beside(new NTreeViz("trie of the words", "·"));
		Mini m = new Mini(tv);
		Map<Integer, String> wordAt = new HashMap<>();
		StackViz found = t.row("found");
		t.step("Node root = new Node();", "Searching each word separately repeats work. Put all words in one trie, then do one DFS per cell and follow the trie as we walk.");
		for (String w : words)
		{
			int n = 0;
			for (char ch : w.toCharArray())
			{
				Integer k = m.child(n, ch);
				n = k == null ? m.add(n, ch) : k;
			}
			wordAt.put(n, w);
			tv.end(n, true);
			t.step("n.word = w;", "Add " + c(w) + " to the trie.");
		}
		List<String> res = new ArrayList<>();
		for (int r = 0; r < board.length; r++)
		{
			for (int c = 0; c < board[0].length; c++)
			{
				dfsBoard(t, g, m, wordAt, found, res, board, r, c, 0);
			}
		}
		g.clear().noMark("at");
		tv.clear().noPtr("n");
		t.step("return found;", "Found " + c(res) + ". The trie lets one walk check every word at once, and prunes paths no word continues.");
		return res;
	}

	private static void dfsBoard(Trace t, GridViz g, Mini m, Map<Integer, String> wordAt, StackViz found, List<String> res, char[][] b, int r, int c, int parent)
	{
		if (r < 0 || c < 0 || r >= b.length || c >= b[0].length)
		{
			return;
		}
		char ch = b[r][c];
		if (ch == '#' || m.child(parent, ch) == null)
		{
			return;
		}
		int n = m.child(parent, ch);
		g.mark("at", r, c).color(r, c, CUR);
		m.v.clear().color(n, CUR).ptr("n", n);
		t.step("Node n = parent.next[ch - 'a'];", "Cell " + c(ch) + " continues a word in the trie. Step in.");
		if (wordAt.containsKey(n))
		{
			String w = wordAt.remove(n);
			res.add(w);
			found.push(w).color(found.size() - 1, OK);
			m.v.color(n, OK);
			t.step("found.add(n.word);", "A word ends here: found " + c(w) + ". Clear it so it's reported once.");
		}
		b[r][c] = '#';
		g.color(r, c, ALT);
		dfsBoard(t, g, m, wordAt, found, res, b, r + 1, c, n);
		dfsBoard(t, g, m, wordAt, found, res, b, r - 1, c, n);
		dfsBoard(t, g, m, wordAt, found, res, b, r, c + 1, n);
		dfsBoard(t, g, m, wordAt, found, res, b, r, c - 1, n);
		b[r][c] = ch;
		g.color(r, c, null);
	}
}
