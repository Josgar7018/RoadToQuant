package roadToQuant;

import java.lang.reflect.Array;
import java.util.ArrayList;
import java.util.Collection;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

import roadToQuant.Viz.ArrayViz;
import roadToQuant.Viz.CallsViz;
import roadToQuant.Viz.GraphViz;
import roadToQuant.Viz.GridViz;
import roadToQuant.Viz.ListViz;
import roadToQuant.Viz.MapViz;
import roadToQuant.Viz.StackViz;
import roadToQuant.Viz.TextViz;
import roadToQuant.Viz.TreeViz;

/**
 * Records an animation while a tracer runs the real algorithm: each step() snapshots every part, the live
 * variables, a caption and the solution line it belongs to.
 */
final class Trace {

	static final int CAP = 420;
	static final int MAX_ASKS = 3;

	/** A pause-and-predict question shown before its frame. */
	static final class Ask {
		final String question;
		final String[] options;
		final int right;
		final String why;

		Ask(String question, String[] options, int right, String why)
		{
			this.question = question;
			this.options = options;
			this.right = right;
			this.why = why;
		}
	}

	static final class Frame {
		String caption = "";
		int line = -1;
		final List<Viz> parts = new ArrayList<>();
		final LinkedHashMap<String, String> vars = new LinkedHashMap<>();
		Ask ask;
		boolean done;
	}

	/** Thrown to unwind a tracer when the frame cap is hit. */
	static final class Stop extends RuntimeException {
		private static final long serialVersionUID = 1L;

		Stop()
		{
			super(null, null, false, false);
		}
	}

	final List<Frame> frames = new ArrayList<>();
	final Set<String> missing = new LinkedHashSet<>();
	private final String[] code;
	private final List<Viz> parts = new ArrayList<>();
	private final LinkedHashMap<String, String> vars = new LinkedHashMap<>();
	private Ask pending;
	private CallsViz calls;
	boolean cut;
	Object result;

	Trace(String code)
	{
		this.code = code == null ? new String[0] : code.split("\n", -1);
	}

	// ------------------------------------------------------------------ parts

	<T extends Viz> T add(T v)
	{
		parts.add(v);
		return v;
	}

	<T extends Viz> T beside(T v)
	{
		v.beside = true;
		return add(v);
	}

	void remove(Viz v)
	{
		parts.remove(v);
	}

	ArrayViz array(String name, int[] a)
	{
		return add(ArrayViz.of(name, a));
	}

	ArrayViz array(String name, String[] cells)
	{
		return add(new ArrayViz(name, cells));
	}

	ArrayViz chars(String name, String s)
	{
		return add(ArrayViz.chars(name, s));
	}

	ArrayViz empty(String name, int n)
	{
		String[] s = new String[n];
		java.util.Arrays.fill(s, "");
		return add(new ArrayViz(name, s));
	}

	Viz.BarsViz bars(String name, int[] a)
	{
		return add(new Viz.BarsViz(name, a));
	}

	Viz.NTreeViz ntree(String name, String rootLabel)
	{
		return add(new Viz.NTreeViz(name, rootLabel));
	}

	/** A finished call that never went on the stack (a null child, a base case). */
	void leaf(String label, Object value)
	{
		CallsViz c = calls();
		int parent = c.stack.isEmpty() ? -1 : c.stack.get(c.stack.size() - 1);
		CallsViz.CNode n = new CallsViz.CNode(c.nodes.size() + 1, label, parent);
		n.state = CallsViz.DONE;
		n.ret = fmt(value);
		c.nodes.add(n);
	}

	MapViz map(String name)
	{
		return add(new MapViz(name, false));
	}

	MapViz set(String name)
	{
		return add(new MapViz(name, true));
	}

	StackViz stack(String name)
	{
		return add(new StackViz(name, true));
	}

	StackViz row(String name)
	{
		return add(new StackViz(name, false));
	}

	TextViz text(String name, Object v)
	{
		return add(new TextViz(name, v instanceof String ? (String) v : fmt(v)));
	}

	GridViz grid(String name, String[][] cells)
	{
		return add(new GridViz(name, cells));
	}

	GridViz grid(String name, int[][] g)
	{
		String[][] s = new String[g.length][];
		for (int r = 0; r < g.length; r++)
		{
			s[r] = new String[g[r].length];
			for (int c = 0; c < g[r].length; c++)
			{
				s[r][c] = Viz.cell(g[r][c]);
			}
		}
		return add(new GridViz(name, s));
	}

	GridViz grid(String name, char[][] g)
	{
		String[][] s = new String[g.length][];
		for (int r = 0; r < g.length; r++)
		{
			s[r] = new String[g[r].length];
			for (int c = 0; c < g[r].length; c++)
			{
				s[r][c] = String.valueOf(g[r][c]);
			}
		}
		return add(new GridViz(name, s));
	}

	TreeViz tree(String name, Integer[] level)
	{
		return add(TreeViz.of(name, level));
	}

	ListViz list(String name)
	{
		return add(new ListViz(name));
	}

	GraphViz graph(String name, int n, boolean directed)
	{
		return add(new GraphViz(name, n, directed));
	}

	// ------------------------------------------------------------------ variables

	void var(String k, Object v)
	{
		vars.put(k, fmt(v));
	}

	void unvar(String k)
	{
		vars.remove(k);
	}

	// ------------------------------------------------------------------ recursion

	private CallsViz calls()
	{
		if (calls == null)
		{
			calls = new CallsViz("");
			parts.add(calls);
		}
		return calls;
	}

	/** Removes the call stack / recursion tree from later frames. */
	void dropCalls()
	{
		if (calls != null)
		{
			parts.remove(calls);
			calls = null;
		}
	}

	/** Shows only the call stack (no recursion tree). */
	void stackOnly()
	{
		calls().tree = false;
	}

	/** A call starts: pushed on the stack and added to the recursion tree under the current call. */
	int call(String label)
	{
		CallsViz c = calls();
		int parent = c.stack.isEmpty() ? -1 : c.stack.get(c.stack.size() - 1);
		CallsViz.CNode n = new CallsViz.CNode(c.nodes.size() + 1, label, parent);
		c.nodes.add(n);
		c.stack.add(n.id);
		return n.id;
	}

	/** The current call returns this value. */
	void ret(Object value)
	{
		CallsViz c = calls();
		if (c.stack.isEmpty())
		{
			return;
		}
		int id = c.stack.remove(c.stack.size() - 1);
		CallsViz.CNode n = c.nodes.get(id - 1);
		n.state = CallsViz.DONE;
		n.ret = value == null ? null : (value instanceof String ? (String) value : fmt(value));
	}

	/** A call answered from the memo without recursing. */
	void memo(String label, Object value)
	{
		CallsViz c = calls();
		int parent = c.stack.isEmpty() ? -1 : c.stack.get(c.stack.size() - 1);
		CallsViz.CNode n = new CallsViz.CNode(c.nodes.size() + 1, label, parent);
		n.state = CallsViz.MEMO;
		n.ret = fmt(value);
		c.nodes.add(n);
	}

	/** A call cut off early (out of bounds, over target, already visited...). */
	void prune(String label)
	{
		CallsViz c = calls();
		int parent = c.stack.isEmpty() ? -1 : c.stack.get(c.stack.size() - 1);
		CallsViz.CNode n = new CallsViz.CNode(c.nodes.size() + 1, label, parent);
		n.state = CallsViz.PRUNED;
		c.nodes.add(n);
	}

	int depth()
	{
		return calls == null ? 0 : calls.stack.size();
	}

	// ------------------------------------------------------------------ frames

	/** Snapshots everything. marker = text found on the solution line to light up ("@2" for its 2nd match). */
	void step(String marker, String caption)
	{
		if (frames.size() >= CAP)
		{
			cut = true;
			throw new Stop();
		}
		Frame f = new Frame();
		f.caption = caption == null ? "" : caption;
		f.line = line(marker);
		for (Viz v : parts)
		{
			f.parts.add(v.copy());
		}
		f.vars.putAll(vars);
		f.ask = pending;
		pending = null;
		frames.add(f);
	}

	/** Offers a prediction question for the next step (the player only sees a few, spread out). */
	void ask(String question, int right, String why, String... options)
	{
		if (right < 0 || right >= options.length)
		{
			return;
		}
		pending = new Ask(question, options, right, why);
	}

	int line(String marker)
	{
		if (marker == null || marker.isEmpty())
		{
			return -1;
		}
		int nth = 1;
		String m = marker;
		int at = marker.lastIndexOf('@');
		if (at > 0 && at < marker.length() - 1 && Character.isDigit(marker.charAt(at + 1)))
		{
			nth = Integer.parseInt(marker.substring(at + 1));
			m = marker.substring(0, at);
		}
		int seen = 0;
		for (int i = 0; i < code.length; i++)
		{
			if (code[i].contains(m) && ++seen == nth)
			{
				return i;
			}
		}
		missing.add(marker);
		return -1;
	}

	/** Keeps at most MAX_ASKS questions, spread across the walkthrough. */
	void pickAsks()
	{
		List<Integer> have = new ArrayList<>();
		for (int i = 2; i < frames.size(); i++)
		{
			if (frames.get(i).ask != null)
			{
				have.add(i);
			}
		}
		Set<Integer> keep = new LinkedHashSet<>();
		double[] targets = { 0.3, 0.55, 0.8 };
		for (double tg : targets)
		{
			int best = -1;
			double bd = 1e9;
			for (int i : have)
			{
				double d = Math.abs(i - tg * frames.size());
				if (!keep.contains(i) && d < bd)
				{
					boolean near = false;
					for (int k : keep)
					{
						near |= Math.abs(k - i) < 3;
					}
					if (!near)
					{
						bd = d;
						best = i;
					}
				}
			}
			if (best >= 0 && keep.size() < MAX_ASKS)
			{
				keep.add(best);
			}
		}
		for (int i = 0; i < frames.size(); i++)
		{
			if (!keep.contains(i))
			{
				frames.get(i).ask = null;
			}
		}
	}

	// ------------------------------------------------------------------ formatting

	static String fmt(Object v)
	{
		if (v == null)
		{
			return "null";
		}
		if (v instanceof String)
		{
			return "\"" + v + "\"";
		}
		if (v instanceof Character)
		{
			return "'" + v + "'";
		}
		if (v instanceof Integer && (Integer) v == Integer.MAX_VALUE)
		{
			return "∞";
		}
		if (v instanceof Integer && (Integer) v == Integer.MIN_VALUE)
		{
			return "-∞";
		}
		if (v instanceof Viz.LNode)
		{
			return "node(" + ((Viz.LNode) v).val + ")";
		}
		if (v instanceof Viz.TNode)
		{
			return "node(" + ((Viz.TNode) v).val + ")";
		}
		if (v.getClass().isArray())
		{
			StringBuilder b = new StringBuilder("[");
			int n = Array.getLength(v);
			for (int i = 0; i < n; i++)
			{
				if (i > 0)
				{
					b.append(", ");
				}
				b.append(fmt(Array.get(v, i)));
			}
			return b.append("]").toString();
		}
		if (v instanceof Collection)
		{
			StringBuilder b = new StringBuilder("[");
			int i = 0;
			for (Object o : (Collection<?>) v)
			{
				if (i++ > 0)
				{
					b.append(", ");
				}
				b.append(fmt(o));
			}
			return b.append("]").toString();
		}
		if (v instanceof Map)
		{
			StringBuilder b = new StringBuilder("{");
			int i = 0;
			for (Map.Entry<?, ?> e : ((Map<?, ?>) v).entrySet())
			{
				if (i++ > 0)
				{
					b.append(", ");
				}
				b.append(fmt(e.getKey())).append("=").append(fmt(e.getValue()));
			}
			return b.append("}").toString();
		}
		return String.valueOf(v);
	}

	/** LeetCode-style output text for comparing a tracer's answer with the reference. */
	static String out(Object v)
	{
		if (v == null)
		{
			return "null";
		}
		if (v instanceof String)
		{
			return "\"" + ((String) v).replace("\\", "\\\\").replace("\"", "\\\"") + "\"";
		}
		if (v instanceof Character)
		{
			return "\"" + v + "\"";
		}
		if (v.getClass().isArray())
		{
			StringBuilder b = new StringBuilder("[");
			int n = Array.getLength(v);
			for (int i = 0; i < n; i++)
			{
				if (i > 0)
				{
					b.append(",");
				}
				b.append(out(Array.get(v, i)));
			}
			return b.append("]").toString();
		}
		if (v instanceof Collection)
		{
			StringBuilder b = new StringBuilder("[");
			int i = 0;
			for (Object o : (Collection<?>) v)
			{
				if (i++ > 0)
				{
					b.append(",");
				}
				b.append(out(o));
			}
			return b.append("]").toString();
		}
		return String.valueOf(v);
	}

	// ------------------------------------------------------------------ inputs

	/** A problem's arguments parsed from LeetCode-style text, with typed getters. */
	static final class Args {
		final List<Object> raw;

		Args(String text)
		{
			raw = Values.parseArgs(text);
		}

		int size()
		{
			return raw.size();
		}

		Object get(int k)
		{
			if (k >= raw.size())
			{
				throw new IllegalArgumentException("Expected " + (k + 1) + " input value" + (k == 0 ? "" : "s") + ", got " + raw.size() + ".");
			}
			return raw.get(k);
		}

		int num(int k)
		{
			Object o = get(k);
			if (!(o instanceof Number))
			{
				throw new IllegalArgumentException("Input " + (k + 1) + " should be a number.");
			}
			return ((Number) o).intValue();
		}

		long lng(int k)
		{
			return ((Number) get(k)).longValue();
		}

		String str(int k)
		{
			Object o = get(k);
			if (o instanceof Values.Str)
			{
				return ((Values.Str) o).s;
			}
			if (o == null)
			{
				throw new IllegalArgumentException("Input " + (k + 1) + " should be a string in quotes.");
			}
			return String.valueOf(o);
		}

		List<?> list(int k)
		{
			Object o = get(k);
			if (!(o instanceof List))
			{
				throw new IllegalArgumentException("Input " + (k + 1) + " should be a list like [1,2,3].");
			}
			return (List<?>) o;
		}

		int[] ints(int k)
		{
			List<?> l = list(k);
			int[] a = new int[l.size()];
			for (int i = 0; i < a.length; i++)
			{
				if (!(l.get(i) instanceof Number))
				{
					throw new IllegalArgumentException("Input " + (k + 1) + " should hold numbers.");
				}
				a[i] = ((Number) l.get(i)).intValue();
			}
			return a;
		}

		String[] strs(int k)
		{
			List<?> l = list(k);
			String[] a = new String[l.size()];
			for (int i = 0; i < a.length; i++)
			{
				Object o = l.get(i);
				a[i] = o instanceof Values.Str ? ((Values.Str) o).s : String.valueOf(o);
			}
			return a;
		}

		int[][] grid(int k)
		{
			List<?> l = list(k);
			int[][] g = new int[l.size()][];
			for (int r = 0; r < g.length; r++)
			{
				List<?> row = (List<?>) l.get(r);
				g[r] = new int[row.size()];
				for (int c = 0; c < g[r].length; c++)
				{
					g[r][c] = ((Number) row.get(c)).intValue();
				}
			}
			return g;
		}

		char[][] chars(int k)
		{
			List<?> l = list(k);
			char[][] g = new char[l.size()][];
			for (int r = 0; r < g.length; r++)
			{
				List<?> row = (List<?>) l.get(r);
				g[r] = new char[row.size()];
				for (int c = 0; c < g[r].length; c++)
				{
					Object o = row.get(c);
					String s = o instanceof Values.Str ? ((Values.Str) o).s : String.valueOf(o);
					g[r][c] = s.isEmpty() ? ' ' : s.charAt(0);
				}
			}
			return g;
		}

		Integer[] tree(int k)
		{
			List<?> l = list(k);
			Integer[] a = new Integer[l.size()];
			for (int i = 0; i < a.length; i++)
			{
				a[i] = l.get(i) == null ? null : ((Number) l.get(i)).intValue();
			}
			return a;
		}

		/** Total count of numbers and characters, to keep custom inputs animation-sized. */
		int weight()
		{
			return weigh(raw);
		}

		private static int weigh(Object o)
		{
			if (o instanceof List)
			{
				int s = 0;
				for (Object x : (List<?>) o)
				{
					s += Math.max(1, weigh(x));
				}
				return s;
			}
			if (o instanceof Values.Str)
			{
				return ((Values.Str) o).s.length();
			}
			return 1;
		}
	}
}

/** Runs one problem's algorithm on an input, recording frames into the trace, and returns the answer. */
interface Tracer {
	Object run(Trace t, Trace.Args a);
}
