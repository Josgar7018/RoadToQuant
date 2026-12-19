package roadToQuant;

import java.lang.reflect.Array;
import java.lang.reflect.Constructor;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.IdentityHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * Turns neutral values (see Values) into real objects for one solution's classes and back.
 * The solution's ListNode / TreeNode / Node come from its own class loader, so everything goes
 * through reflection on the fields LeetCode defines: val, next, left, right, neighbors.
 */
final class Harness {

	/** Per-call context: the first tree (for TreeRef lookups) and every input graph node (for Clone Graph). */
	static final class Ctx {
		Object firstTree;
		final Set<Object> inputNodes = Collections.newSetFromMap(new IdentityHashMap<>());
		String mode = "exact";
	}

	private static final int LIMIT = 400_000;
	private static final Map<String, Field> FIELDS = new HashMap<>();

	private Harness()
	{
	}

	// ------------------------------------------------------------------ neutral -> actual

	static Object toActual(Object v, Class<?> target, Ctx ctx) throws Exception
	{
		if (v instanceof Values.LL)
		{
			return buildList((Values.LL) v, target);
		}
		if (v instanceof Values.Tree)
		{
			Object root = buildTree((Values.Tree) v, target);
			if (ctx.firstTree == null)
			{
				ctx.firstTree = root;
			}
			return root;
		}
		if (v instanceof Values.TreeRef)
		{
			return findTree(ctx.firstTree, ((Values.TreeRef) v).val);
		}
		if (v instanceof Values.Graph)
		{
			return buildGraph((Values.Graph) v, target, ctx);
		}
		if (v instanceof Object[] && target.isArray() && target.getComponentType().getSimpleName().equals("ListNode"))
		{
			Object[] a = (Object[]) v;
			Object arr = Array.newInstance(target.getComponentType(), a.length);
			for (int k = 0; k < a.length; k++)
			{
				Array.set(arr, k, buildList((Values.LL) a[k], target.getComponentType()));
			}
			return arr;
		}
		return Values.copy(v);
	}

	private static Object make(Class<?> c) throws Exception
	{
		Constructor<?> k = c.getDeclaredConstructor();
		k.setAccessible(true);
		return k.newInstance();
	}

	static Field field(Class<?> c, String name) throws NoSuchFieldException
	{
		String id = System.identityHashCode(c) + ":" + c.getName() + "." + name;
		Field f = FIELDS.get(id);
		if (f == null)
		{
			f = c.getDeclaredField(name);
			f.setAccessible(true);
			FIELDS.put(id, f);
		}
		return f;
	}

	private static Object buildList(Values.LL l, Class<?> c) throws Exception
	{
		Field val = field(c, "val");
		Field next = field(c, "next");
		Object head = null;
		Object prev = null;
		Object[] nodes = new Object[l.vals.length];
		for (int k = 0; k < l.vals.length; k++)
		{
			Object n = make(c);
			val.setInt(n, l.vals[k]);
			nodes[k] = n;
			if (prev == null)
			{
				head = n;
			}
			else
			{
				next.set(prev, n);
			}
			prev = n;
		}
		if (l.cyclePos >= 0 && l.cyclePos < nodes.length && prev != null)
		{
			next.set(prev, nodes[l.cyclePos]);
		}
		return head;
	}

	private static Object buildTree(Values.Tree t, Class<?> c) throws Exception
	{
		Integer[] a = t.level;
		if (a.length == 0 || a[0] == null)
		{
			return null;
		}
		Field val = field(c, "val");
		Field left = field(c, "left");
		Field right = field(c, "right");
		Object root = make(c);
		val.setInt(root, a[0]);
		ArrayDeque<Object> q = new ArrayDeque<>();
		q.add(root);
		int i = 1;
		while (!q.isEmpty() && i < a.length)
		{
			Object n = q.poll();
			if (i < a.length && a[i] != null)
			{
				Object l = make(c);
				val.setInt(l, a[i]);
				left.set(n, l);
				q.add(l);
			}
			i++;
			if (i < a.length && a[i] != null)
			{
				Object r = make(c);
				val.setInt(r, a[i]);
				right.set(n, r);
				q.add(r);
			}
			i++;
		}
		return root;
	}

	private static Object findTree(Object root, int target) throws Exception
	{
		if (root == null)
		{
			return null;
		}
		Class<?> c = root.getClass();
		Field val = field(c, "val");
		Field left = field(c, "left");
		Field right = field(c, "right");
		ArrayDeque<Object> st = new ArrayDeque<>();
		st.push(root);
		while (!st.isEmpty())
		{
			Object n = st.pop();
			if (val.getInt(n) == target)
			{
				return n;
			}
			Object l = left.get(n);
			Object r = right.get(n);
			if (l != null)
			{
				st.push(l);
			}
			if (r != null)
			{
				st.push(r);
			}
		}
		return null;
	}

	@SuppressWarnings("unchecked")
	private static Object buildGraph(Values.Graph g, Class<?> c, Ctx ctx) throws Exception
	{
		int n = g.adj.length;
		if (n == 0)
		{
			return null;
		}
		Field val = field(c, "val");
		Field nb = field(c, "neighbors");
		Object[] nodes = new Object[n + 1];
		for (int k = 1; k <= n; k++)
		{
			nodes[k] = make(c);
			val.setInt(nodes[k], k);
			nb.set(nodes[k], new ArrayList<>());
			ctx.inputNodes.add(nodes[k]);
		}
		for (int k = 1; k <= n; k++)
		{
			List<Object> list = (List<Object>) nb.get(nodes[k]);
			for (int to : g.adj[k - 1])
			{
				list.add(nodes[to]);
			}
		}
		return nodes[1];
	}

	// ------------------------------------------------------------------ actual -> neutral

	static Object fromActual(Object v, Class<?> declared, Ctx ctx) throws Exception
	{
		String dn = declared == null ? "" : declared.getSimpleName();
		if (v == null)
		{
			if (dn.equals("ListNode"))
			{
				return new Values.LL(new int[0], -1);
			}
			if (dn.equals("TreeNode"))
			{
				return "nodeval".equals(ctx.mode) ? null : new Values.Tree(new Integer[0]);
			}
			if (dn.equals("Node"))
			{
				return new Values.Graph(new int[0][]);
			}
			return null;
		}
		String an = v.getClass().getSimpleName();
		if (an.equals("ListNode"))
		{
			return readList(v);
		}
		if (an.equals("TreeNode"))
		{
			if ("nodeval".equals(ctx.mode))
			{
				return field(v.getClass(), "val").getInt(v);
			}
			return readTree(v);
		}
		if (an.equals("Node") && dn.equals("Node"))
		{
			return readGraph(v, ctx);
		}
		if (v instanceof List)
		{
			List<Object> out = new ArrayList<>();
			for (Object o : (List<?>) v)
			{
				out.add(fromActual(o, o == null ? null : o.getClass(), ctx));
			}
			return out;
		}
		return Values.copy(v);
	}

	private static Values.LL readList(Object head) throws Exception
	{
		Class<?> c = head.getClass();
		Field val = field(c, "val");
		Field next = field(c, "next");
		List<Integer> vals = new ArrayList<>();
		Set<Object> seen = Collections.newSetFromMap(new IdentityHashMap<>());
		Object n = head;
		while (n != null)
		{
			if (!seen.add(n) || vals.size() > LIMIT)
			{
				throw new IllegalStateException("Your returned list loops back on itself (a cycle), so it never ends.");
			}
			vals.add(val.getInt(n));
			n = next.get(n);
		}
		int[] a = new int[vals.size()];
		for (int k = 0; k < a.length; k++)
		{
			a[k] = vals.get(k);
		}
		return new Values.LL(a, -1);
	}

	private static Values.Tree readTree(Object root) throws Exception
	{
		Class<?> c = root.getClass();
		Field val = field(c, "val");
		Field left = field(c, "left");
		Field right = field(c, "right");
		List<Integer> out = new ArrayList<>();
		ArrayDeque<Object> q = new ArrayDeque<>();
		List<Object> level = new ArrayList<>();
		level.add(root);
		Set<Object> seen = Collections.newSetFromMap(new IdentityHashMap<>());
		// level-order with nulls, LeetCode style
		java.util.LinkedList<Object> queue = new java.util.LinkedList<>();
		queue.add(root);
		while (!queue.isEmpty())
		{
			Object n = queue.poll();
			if (n == null)
			{
				out.add(null);
				continue;
			}
			if (!seen.add(n) || out.size() > LIMIT)
			{
				throw new IllegalStateException("Your returned tree has a loop (a node points back up), so it isn't a tree.");
			}
			out.add(val.getInt(n));
			queue.add(left.get(n));
			queue.add(right.get(n));
		}
		int z = out.size();
		while (z > 0 && out.get(z - 1) == null)
		{
			z--;
		}
		q.clear();
		return new Values.Tree(out.subList(0, z).toArray(new Integer[0]));
	}

	@SuppressWarnings("unchecked")
	private static Values.Graph readGraph(Object start, Ctx ctx) throws Exception
	{
		Class<?> c = start.getClass();
		Field val = field(c, "val");
		Field nb = field(c, "neighbors");
		Map<Integer, Object> byVal = new HashMap<>();
		Set<Object> seen = Collections.newSetFromMap(new IdentityHashMap<>());
		ArrayDeque<Object> q = new ArrayDeque<>();
		q.add(start);
		seen.add(start);
		while (!q.isEmpty())
		{
			Object n = q.poll();
			if (ctx.inputNodes.contains(n))
			{
				throw new IllegalStateException("Your graph reuses an original node (value " + val.getInt(n) + "). A clone needs brand-new Node objects.");
			}
			int v = val.getInt(n);
			if (byVal.put(v, n) != null)
			{
				throw new IllegalStateException("Your graph has two different nodes with value " + v + ".");
			}
			List<Object> list = (List<Object>) nb.get(n);
			if (list == null)
			{
				continue;
			}
			for (Object m : list)
			{
				if (m != null && seen.add(m))
				{
					q.add(m);
				}
			}
		}
		int n = byVal.size();
		int[][] adj = new int[n][];
		for (int k = 1; k <= n; k++)
		{
			Object node = byVal.get(k);
			if (node == null)
			{
				throw new IllegalStateException("Your graph is missing node " + k + ".");
			}
			List<Object> list = (List<Object>) nb.get(node);
			adj[k - 1] = new int[list == null ? 0 : list.size()];
			for (int j = 0; j < adj[k - 1].length; j++)
			{
				adj[k - 1][j] = val.getInt(list.get(j));
			}
		}
		return new Values.Graph(adj);
	}

	// ------------------------------------------------------------------ method lookup

	/** The reference method: the public method with this name (the one with the most parameters if overloaded). */
	static Method findMethod(Class<?> c, String name)
	{
		Method best = null;
		for (Method m : c.getDeclaredMethods())
		{
			if (m.getName().equals(name) && (best == null || m.getParameterCount() > best.getParameterCount()))
			{
				best = m;
			}
		}
		if (best != null)
		{
			best.setAccessible(true);
		}
		return best;
	}

	/** The solution's method matching the reference one (same name, same parameter kinds). */
	static Method matching(Class<?> c, Method ref)
	{
		for (Method m : c.getDeclaredMethods())
		{
			if (m.getName().equals(ref.getName()) && sameShape(m.getParameterTypes(), ref.getParameterTypes()))
			{
				m.setAccessible(true);
				return m;
			}
		}
		return null;
	}

	static boolean sameShape(Class<?>[] a, Class<?>[] b)
	{
		if (a.length != b.length)
		{
			return false;
		}
		for (int k = 0; k < a.length; k++)
		{
			if (!a[k].getSimpleName().equals(b[k].getSimpleName()))
			{
				return false;
			}
		}
		return true;
	}

	static String signature(Method m)
	{
		StringBuilder b = new StringBuilder();
		b.append(m.getReturnType().getSimpleName()).append(' ').append(m.getName()).append('(');
		java.lang.reflect.Type[] ts = m.getGenericParameterTypes();
		java.lang.reflect.Parameter[] ps = m.getParameters();
		for (int k = 0; k < ts.length; k++)
		{
			if (k > 0)
			{
				b.append(", ");
			}
			b.append(simple(ts[k].getTypeName()));
			if (ps[k].isNamePresent())
			{
				b.append(' ').append(ps[k].getName());
			}
		}
		return b.append(')').toString();
	}

	static String simple(String typeName)
	{
		return typeName.replaceAll("[a-zA-Z_$][a-zA-Z0-9_$]*\\.", "");
	}

	static Object newInstance(Class<?> c) throws Exception
	{
		return make(c);
	}
}
