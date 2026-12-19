package roadToQuant;

import java.lang.reflect.Array;
import java.lang.reflect.ParameterizedType;
import java.lang.reflect.Type;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

/**
 * Reads and writes test values in LeetCode's own format, like
 *   [2,7,11,15], 9        or       [["A","B"],["C","D"]], "ABD"
 *
 * Values live in a "neutral" form that doesn't depend on anyone's classes:
 *   numbers, booleans, Strings, Characters, int[] / int[][] / char[][] / String[], Lists,
 *   and three wrappers for the classes LeetCode supplies:
 *     LL    = a linked list (ListNode), with an optional cycle position
 *     Tree  = a binary tree (TreeNode) in level order with nulls
 *     Graph = an undirected graph (Node) as adjacency lists, node i has value i (1-indexed)
 * The Harness turns neutral values into real ListNode / TreeNode / Node objects for a solution.
 */
public final class Values {

	private Values()
	{
	}

	/** A linked list. cyclePos = index the tail points back to (-1 = no cycle). */
	public static final class LL {
		public final int[] vals;
		public final int cyclePos;

		public LL(int[] vals, int cyclePos)
		{
			this.vals = vals;
			this.cyclePos = cyclePos;
		}
	}

	/** A binary tree in level order ("null" = missing child). */
	public static final class Tree {
		public final Integer[] level;

		public Tree(Integer[] level)
		{
			this.level = level;
		}
	}

	/** A reference to the node with this value inside the first tree argument (Lowest Common Ancestor uses it). */
	public static final class TreeRef {
		public final int val;

		public TreeRef(int val)
		{
			this.val = val;
		}
	}

	/** A graph as adjacency lists; node i (1-indexed) has value i. */
	public static final class Graph {
		public final int[][] adj;

		public Graph(int[][] adj)
		{
			this.adj = adj;
		}
	}

	// ------------------------------------------------------------------ untyped parsing

	/** Splits "a, b, c" at top-level commas into raw values (lists, strings, numbers, null, true/false). */
	public static List<Object> parseArgs(String text)
	{
		Parser p = new Parser(text);
		List<Object> out = new ArrayList<>();
		p.skip();
		if (p.done())
		{
			return out;
		}
		while (true)
		{
			out.add(p.value());
			p.skip();
			if (p.done())
			{
				break;
			}
			p.expect(',');
		}
		return out;
	}

	public static Object parseOne(String text)
	{
		List<Object> a = parseArgs(text);
		if (a.size() != 1)
		{
			throw new IllegalArgumentException("Expected one value: " + text);
		}
		return a.get(0);
	}

	/** Raw string marker so "a" (a String) and 'a' (a char) both survive until we know the type. */
	static final class Str {
		final String s;

		Str(String s)
		{
			this.s = s;
		}
	}

	private static final class Parser {
		private final String s;
		private int i;

		Parser(String s)
		{
			this.s = s;
		}

		boolean done()
		{
			return i >= s.length();
		}

		void skip()
		{
			while (i < s.length() && Character.isWhitespace(s.charAt(i)))
			{
				i++;
			}
		}

		void expect(char c)
		{
			skip();
			if (i >= s.length() || s.charAt(i) != c)
			{
				throw new IllegalArgumentException("Expected '" + c + "' at " + i + " in: " + clip(s, 120));
			}
			i++;
		}

		Object value()
		{
			skip();
			if (i >= s.length())
			{
				throw new IllegalArgumentException("Missing value in: " + clip(s, 120));
			}
			char c = s.charAt(i);
			if (c == '[')
			{
				i++;
				List<Object> list = new ArrayList<>();
				skip();
				if (i < s.length() && s.charAt(i) == ']')
				{
					i++;
					return list;
				}
				while (true)
				{
					list.add(value());
					skip();
					if (i < s.length() && s.charAt(i) == ',')
					{
						i++;
						continue;
					}
					expect(']');
					return list;
				}
			}
			if (c == '"' || c == '\'')
			{
				char q = c;
				i++;
				StringBuilder b = new StringBuilder();
				while (i < s.length() && s.charAt(i) != q)
				{
					char d = s.charAt(i++);
					if (d == '\\' && i < s.length())
					{
						char e = s.charAt(i++);
						b.append(e == 'n' ? '\n' : e == 't' ? '\t' : e);
					}
					else
					{
						b.append(d);
					}
				}
				expect(q);
				return new Str(b.toString());
			}
			int st = i;
			while (i < s.length() && ",] \t\n".indexOf(s.charAt(i)) < 0)
			{
				i++;
			}
			String w = s.substring(st, i);
			if (w.equals("null"))
			{
				return null;
			}
			if (w.equals("true") || w.equals("false"))
			{
				return Boolean.valueOf(w);
			}
			try
			{
				if (w.contains(".") || w.contains("e") || w.contains("E"))
				{
					return Double.valueOf(w);
				}
				return Long.valueOf(w);
			}
			catch (NumberFormatException ex)
			{
				throw new IllegalArgumentException("Bad value '" + w + "' in: " + clip(s, 120));
			}
		}
	}

	// ------------------------------------------------------------------ typed conversion

	/** Converts a raw value to the neutral form for the Java type t (taken from the reference solution's method). */
	public static Object convert(Object raw, Type t)
	{
		Class<?> c = rawClass(t);
		String name = c.getSimpleName();
		if (name.equals("ListNode"))
		{
			return new LL(ints(raw), -1);
		}
		if (name.equals("TreeNode"))
		{
			if (raw instanceof Long)
			{
				return new TreeRef(((Long) raw).intValue());
			}
			return new Tree(levelOrder(raw));
		}
		if (name.equals("Node"))
		{
			List<?> l = (List<?>) raw;
			int[][] adj = new int[l.size()][];
			for (int k = 0; k < l.size(); k++)
			{
				adj[k] = ints(l.get(k));
			}
			return new Graph(adj);
		}
		if (c.isArray() && c.getComponentType().getSimpleName().equals("ListNode"))
		{
			List<?> l = (List<?>) raw;
			Object[] out = new Object[l.size()];
			for (int k = 0; k < l.size(); k++)
			{
				out[k] = new LL(ints(l.get(k)), -1);
			}
			return out;
		}
		if (c == int.class || c == Integer.class)
		{
			return raw == null ? null : ((Number) raw).intValue();
		}
		if (c == long.class || c == Long.class)
		{
			return ((Number) raw).longValue();
		}
		if (c == double.class || c == Double.class)
		{
			return ((Number) raw).doubleValue();
		}
		if (c == boolean.class || c == Boolean.class)
		{
			return raw;
		}
		if (c == char.class || c == Character.class)
		{
			return ((Str) raw).s.charAt(0);
		}
		if (c == String.class)
		{
			return raw == null ? null : ((Str) raw).s;
		}
		if (c == int[].class)
		{
			return ints(raw);
		}
		if (c == int[][].class)
		{
			List<?> l = (List<?>) raw;
			int[][] out = new int[l.size()][];
			for (int k = 0; k < l.size(); k++)
			{
				out[k] = ints(l.get(k));
			}
			return out;
		}
		if (c == double[].class)
		{
			List<?> l = (List<?>) raw;
			double[] out = new double[l.size()];
			for (int k = 0; k < l.size(); k++)
			{
				out[k] = ((Number) l.get(k)).doubleValue();
			}
			return out;
		}
		if (c == double[][].class)
		{
			List<?> l = (List<?>) raw;
			double[][] out = new double[l.size()][];
			for (int k = 0; k < l.size(); k++)
			{
				out[k] = (double[]) convert(l.get(k), double[].class);
			}
			return out;
		}
		if (c == char[].class)
		{
			return chars(raw);
		}
		if (c == char[][].class)
		{
			List<?> l = (List<?>) raw;
			char[][] out = new char[l.size()][];
			for (int k = 0; k < l.size(); k++)
			{
				out[k] = chars(l.get(k));
			}
			return out;
		}
		if (c == String[].class)
		{
			List<?> l = (List<?>) raw;
			String[] out = new String[l.size()];
			for (int k = 0; k < l.size(); k++)
			{
				out[k] = ((Str) l.get(k)).s;
			}
			return out;
		}
		if (List.class.isAssignableFrom(c))
		{
			Type inner = t instanceof ParameterizedType ? ((ParameterizedType) t).getActualTypeArguments()[0] : Object.class;
			List<Object> out = new ArrayList<>();
			for (Object o : (List<?>) raw)
			{
				out.add(convert(o, inner));
			}
			return out;
		}
		if (c == Object.class)
		{
			return raw instanceof Str ? ((Str) raw).s : raw;
		}
		throw new IllegalArgumentException("Unsupported type " + t.getTypeName());
	}

	public static Class<?> rawClass(Type t)
	{
		if (t instanceof Class)
		{
			return (Class<?>) t;
		}
		if (t instanceof ParameterizedType)
		{
			return (Class<?>) ((ParameterizedType) t).getRawType();
		}
		if (t instanceof java.lang.reflect.GenericArrayType)
		{
			Class<?> comp = rawClass(((java.lang.reflect.GenericArrayType) t).getGenericComponentType());
			return Array.newInstance(comp, 0).getClass();
		}
		return Object.class;
	}

	private static int[] ints(Object raw)
	{
		List<?> l = (List<?>) raw;
		int[] out = new int[l.size()];
		for (int k = 0; k < l.size(); k++)
		{
			out[k] = ((Number) l.get(k)).intValue();
		}
		return out;
	}

	private static char[] chars(Object raw)
	{
		List<?> l = (List<?>) raw;
		char[] out = new char[l.size()];
		for (int k = 0; k < l.size(); k++)
		{
			out[k] = ((Str) l.get(k)).s.charAt(0);
		}
		return out;
	}

	private static Integer[] levelOrder(Object raw)
	{
		List<?> l = (List<?>) raw;
		Integer[] out = new Integer[l.size()];
		for (int k = 0; k < l.size(); k++)
		{
			Object o = l.get(k);
			out[k] = o == null ? null : ((Number) o).intValue();
		}
		return out;
	}

	// ------------------------------------------------------------------ formatting

	public static String format(Object v)
	{
		StringBuilder b = new StringBuilder();
		format(v, b);
		return b.toString();
	}

	private static void format(Object v, StringBuilder b)
	{
		if (v == null)
		{
			b.append("null");
		}
		else if (v instanceof Double || v instanceof Float)
		{
			b.append(String.format(java.util.Locale.ROOT, "%.5f", ((Number) v).doubleValue()));
		}
		else if (v instanceof Number || v instanceof Boolean)
		{
			b.append(v);
		}
		else if (v instanceof Character)
		{
			b.append('"').append(v).append('"');
		}
		else if (v instanceof String)
		{
			quote((String) v, b);
		}
		else if (v instanceof LL)
		{
			LL l = (LL) v;
			format(l.vals, b);
		}
		else if (v instanceof Tree)
		{
			format(((Tree) v).level, b);
		}
		else if (v instanceof TreeRef)
		{
			b.append(((TreeRef) v).val);
		}
		else if (v instanceof Graph)
		{
			format(((Graph) v).adj, b);
		}
		else if (v.getClass().isArray())
		{
			b.append('[');
			int n = Array.getLength(v);
			for (int k = 0; k < n; k++)
			{
				if (k > 0)
				{
					b.append(',');
				}
				format(Array.get(v, k), b);
			}
			b.append(']');
		}
		else if (v instanceof List)
		{
			b.append('[');
			boolean first = true;
			for (Object o : (List<?>) v)
			{
				if (!first)
				{
					b.append(',');
				}
				first = false;
				format(o, b);
			}
			b.append(']');
		}
		else
		{
			b.append(v);
		}
	}

	private static void quote(String s, StringBuilder b)
	{
		b.append('"');
		for (int k = 0; k < s.length(); k++)
		{
			char c = s.charAt(k);
			if (c == '"' || c == '\\')
			{
				b.append('\\').append(c);
			}
			else if (c == '\n')
			{
				b.append("\\n");
			}
			else
			{
				b.append(c);
			}
		}
		b.append('"');
	}

	/** Shortens long text for display: keeps the start and says how much is hidden. */
	public static String clip(String s, int max)
	{
		if (s == null || s.length() <= max)
		{
			return s;
		}
		return s.substring(0, max) + " ... (" + (s.length() - max) + " more characters)";
	}

	// ------------------------------------------------------------------ comparing

	/**
	 * A canonical string for comparing outputs.
	 *  exact      = as is
	 *  sorted     = the top-level list order doesn't matter
	 *  sortedDeep = order doesn't matter inside each inner list either (3Sum, Group Anagrams, Combination Sum)
	 */
	public static String canonical(Object v, String mode)
	{
		if ("sorted".equals(mode) || "sortedDeep".equals(mode))
		{
			List<String> parts = new ArrayList<>();
			for (Object o : elements(v))
			{
				if ("sortedDeep".equals(mode) && (o instanceof List || (o != null && o.getClass().isArray())))
				{
					List<String> inner = new ArrayList<>();
					for (Object x : elements(o))
					{
						inner.add(format(x));
					}
					inner.sort(null);
					parts.add("[" + String.join(",", inner) + "]");
				}
				else
				{
					parts.add(format(o));
				}
			}
			parts.sort(null);
			return "[" + String.join(",", parts) + "]";
		}
		return format(v);
	}

	private static List<Object> elements(Object v)
	{
		List<Object> out = new ArrayList<>();
		if (v instanceof List)
		{
			out.addAll((List<?>) v);
		}
		else if (v != null && v.getClass().isArray())
		{
			int n = Array.getLength(v);
			for (int k = 0; k < n; k++)
			{
				out.add(Array.get(v, k));
			}
		}
		else if (v != null)
		{
			out.add(v);
		}
		return out;
	}

	/** Equal, with doubles allowed to differ by 1e-5 (Find Median uses it). */
	public static boolean closeEnough(Object a, Object b)
	{
		if (a instanceof Number && b instanceof Number && (a instanceof Double || b instanceof Double))
		{
			return Math.abs(((Number) a).doubleValue() - ((Number) b).doubleValue()) <= 1e-5;
		}
		List<Object> ea = a instanceof List || (a != null && a.getClass().isArray()) ? elements(a) : null;
		List<Object> eb = b instanceof List || (b != null && b.getClass().isArray()) ? elements(b) : null;
		if (ea != null && eb != null)
		{
			if (ea.size() != eb.size())
			{
				return false;
			}
			for (int k = 0; k < ea.size(); k++)
			{
				if (!closeEnough(ea.get(k), eb.get(k)))
				{
					return false;
				}
			}
			return true;
		}
		return format(a).equals(format(b));
	}

	// ------------------------------------------------------------------ copying

	/** Deep copy so a solution that changes its input can't change the other run's input. */
	public static Object copy(Object v)
	{
		if (v instanceof int[])
		{
			return ((int[]) v).clone();
		}
		if (v instanceof char[])
		{
			return ((char[]) v).clone();
		}
		if (v instanceof double[])
		{
			return ((double[]) v).clone();
		}
		if (v instanceof double[][])
		{
			double[][] a = (double[][]) v;
			double[][] o = new double[a.length][];
			for (int k = 0; k < a.length; k++)
			{
				o[k] = a[k].clone();
			}
			return o;
		}
		if (v instanceof String[])
		{
			return ((String[]) v).clone();
		}
		if (v instanceof int[][])
		{
			int[][] a = (int[][]) v;
			int[][] o = new int[a.length][];
			for (int k = 0; k < a.length; k++)
			{
				o[k] = a[k].clone();
			}
			return o;
		}
		if (v instanceof char[][])
		{
			char[][] a = (char[][]) v;
			char[][] o = new char[a.length][];
			for (int k = 0; k < a.length; k++)
			{
				o[k] = a[k].clone();
			}
			return o;
		}
		if (v instanceof Object[])
		{
			return Arrays.copyOf((Object[]) v, ((Object[]) v).length);
		}
		if (v instanceof List)
		{
			List<Object> o = new ArrayList<>();
			for (Object x : (List<?>) v)
			{
				o.add(copy(x));
			}
			return o;
		}
		return v;
	}
}
