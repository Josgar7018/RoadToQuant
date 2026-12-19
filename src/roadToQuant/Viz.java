package roadToQuant;

import java.awt.AlphaComposite;
import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Composite;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics2D;
import java.awt.geom.Path2D;
import java.awt.geom.QuadCurve2D;
import java.awt.geom.RoundRectangle2D;
import java.awt.image.BufferedImage;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * One drawable part of an animation frame: an array, a linked list, a tree, a grid, a graph, a map, a stack,
 * a call tree or a single value. A frame holds copies; each part eases from how it looked in the frame before.
 */
abstract class Viz {

	private static int nextUid = 1;

	int uid = nextUid++;
	String name = "";
	/** Lay this part out to the right of the previous one. */
	boolean beside;

	abstract Viz copy();

	abstract int height(int w);

	abstract void paint(Graphics2D g, int x, int y, int w, int h, Viz prev, double t);

	<T extends Viz> T base(T c)
	{
		c.uid = uid;
		c.name = name;
		c.beside = beside;
		return c;
	}

	// ------------------------------------------------------------------ colors and helpers

	static final Color CUR = Theme.GOLD;
	static final Color OK = Theme.GOOD;
	static final Color BAD = Theme.BAD;
	static final Color WIN = Theme.ACCENT;
	static final Color SEEN = Theme.BLUE;
	static final Color ALT = Theme.PURPLE;
	static final Color HOT = Theme.WARN;
	/** Grayed out: excluded, done with, out of range. */
	static final Color DIM = new Color(1, 2, 3);

	static final Color[] PTR = { Theme.ACCENT, Theme.PURPLE, Theme.GOLD, Theme.BLUE, Theme.WARN, Theme.GOOD, Theme.BAD };

	private static final Color BASE = Theme.CARD2;
	private static final Color DIM_BG = new Color(21, 29, 42);

	static Color bg(Color role)
	{
		if (role == null)
		{
			return BASE;
		}
		if (role == DIM)
		{
			return DIM_BG;
		}
		return Theme.mix(BASE, role, 0.42);
	}

	static Color edge(Color role)
	{
		if (role == null)
		{
			return Theme.LINE;
		}
		if (role == DIM)
		{
			return Theme.CARD;
		}
		return role;
	}

	static Color ink(Color role)
	{
		return role == DIM ? new Color(88, 99, 120) : Theme.TEXT;
	}

	static Color mixBg(Color a, Color b, double t)
	{
		return Theme.mix(bg(a), bg(b), t);
	}

	static Color mixEdge(Color a, Color b, double t)
	{
		return Theme.mix(edge(a), edge(b), t);
	}

	static double lerp(double a, double b, double t)
	{
		return a + (b - a) * t;
	}

	static void alpha(Graphics2D g, double a)
	{
		g.setComposite(AlphaComposite.SrcOver.derive((float) Math.max(0, Math.min(1, a))));
	}

	private static final Graphics2D MEASURE = new BufferedImage(1, 1, BufferedImage.TYPE_INT_ARGB).createGraphics();

	static synchronized FontMetrics fm(Font f)
	{
		return MEASURE.getFontMetrics(f);
	}

	static int head(Graphics2D g, Viz v, int x, int y)
	{
		if (v.name.isEmpty())
		{
			return 0;
		}
		g.setFont(Theme.font(13, true));
		g.setColor(Theme.MUTED);
		g.drawString(v.name, x, y + 13);
		return 20;
	}

	/** Draws s centered at (cx, cy), shrinking the font until it fits maxW. */
	static void center(Graphics2D g, String s, double cx, double cy, int size, boolean mono, Color c, double maxW)
	{
		Font f = mono ? Theme.mono(size) : Theme.font(size, true);
		FontMetrics m = g.getFontMetrics(f);
		while (size > 7 && m.stringWidth(s) > maxW)
		{
			size--;
			f = mono ? Theme.mono(size) : Theme.font(size, true);
			m = g.getFontMetrics(f);
		}
		g.setFont(f);
		g.setColor(c);
		g.drawString(s, (float) (cx - m.stringWidth(s) / 2.0), (float) (cy + (m.getAscent() - m.getDescent()) / 2.0));
	}

	static void box(Graphics2D g, double x, double y, double w, double h, double arc, Color fill, Color border, float stroke)
	{
		RoundRectangle2D r = new RoundRectangle2D.Double(x, y, w, h, arc, arc);
		g.setColor(fill);
		g.fill(r);
		if (border != null)
		{
			g.setColor(border);
			g.setStroke(new BasicStroke(stroke));
			g.draw(r);
			g.setStroke(new BasicStroke(1));
		}
	}

	static void head(Graphics2D g, double x, double y, double dx, double dy, Color c, double size)
	{
		double len = Math.hypot(dx, dy);
		if (len < 1e-6)
		{
			return;
		}
		double ux = dx / len;
		double uy = dy / len;
		Path2D p = new Path2D.Double();
		p.moveTo(x, y);
		p.lineTo(x - ux * size - uy * size * 0.55, y - uy * size + ux * size * 0.55);
		p.lineTo(x - ux * size + uy * size * 0.55, y - uy * size - ux * size * 0.55);
		p.closePath();
		g.setColor(c);
		g.fill(p);
	}

	static void arrow(Graphics2D g, double x1, double y1, double x2, double y2, Color c, float w)
	{
		g.setColor(c);
		g.setStroke(new BasicStroke(w, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
		double len = Math.hypot(x2 - x1, y2 - y1);
		double sx = len < 1e-6 ? 0 : (x2 - x1) / len * 7;
		double sy = len < 1e-6 ? 0 : (y2 - y1) / len * 7;
		g.draw(new java.awt.geom.Line2D.Double(x1, y1, x2 - sx, y2 - sy));
		g.setStroke(new BasicStroke(1));
		head(g, x2, y2, x2 - x1, y2 - y1, c, 9);
	}

	static void curve(Graphics2D g, double x1, double y1, double cx, double cy, double x2, double y2, Color c, float w, boolean tip)
	{
		g.setColor(c);
		g.setStroke(new BasicStroke(w, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
		g.draw(new QuadCurve2D.Double(x1, y1, cx, cy, x2, y2));
		g.setStroke(new BasicStroke(1));
		if (tip)
		{
			head(g, x2, y2, x2 - cx, y2 - cy, c, 9);
		}
	}

	/** Shortens s to at most max characters, ending with an ellipsis. */
	static String clip(String s, int max)
	{
		if (s == null || s.length() <= max)
		{
			return s;
		}
		return max <= 1 ? "…" : s.substring(0, max - 1) + "…";
	}

	static String cell(Object v)
	{
		if (v == null)
		{
			return "";
		}
		if (v instanceof Character)
		{
			return String.valueOf(v);
		}
		if (v instanceof Integer && ((Integer) v == Integer.MAX_VALUE))
		{
			return "∞";
		}
		if (v instanceof Integer && ((Integer) v == Integer.MIN_VALUE))
		{
			return "-∞";
		}
		if (v instanceof Boolean)
		{
			return (Boolean) v ? "T" : "F";
		}
		return String.valueOf(v);
	}

	static Color ptrColor(Map<String, Color> colors, String label)
	{
		Color c = colors.get(label);
		if (c == null)
		{
			c = PTR[colors.size() % PTR.length];
			colors.put(label, c);
		}
		return c;
	}

	/** Draws pointer labels under a set of x positions, stacking labels that share a spot. */
	static void pointer(Graphics2D g, double x, double y, String label, Color c, double a)
	{
		Composite old = g.getComposite();
		alpha(g, a);
		Path2D tri = new Path2D.Double();
		tri.moveTo(x, y);
		tri.lineTo(x - 5, y + 7);
		tri.lineTo(x + 5, y + 7);
		tri.closePath();
		g.setColor(c);
		g.fill(tri);
		g.setFont(Theme.font(12, true));
		FontMetrics m = g.getFontMetrics();
		g.drawString(label, (float) (x - m.stringWidth(label) / 2.0), (float) (y + 19));
		g.setComposite(old);
	}

	// ==================================================================== array / string

	static final class ArrayViz extends Viz {
		String[] cells;
		Color[] fill;
		String[] heads;
		final LinkedHashMap<String, Integer> ptr = new LinkedHashMap<>();
		final Map<String, Color> ptrColor = new LinkedHashMap<>();
		final LinkedHashMap<String, int[]> ranges = new LinkedHashMap<>();
		final Map<String, Color> rangeColor = new HashMap<>();
		final List<int[]> arcs = new ArrayList<>();
		boolean indices = true;
		int maxCell = 62;

		ArrayViz(String name, String[] cells)
		{
			this.name = name;
			this.cells = cells;
			this.fill = new Color[cells.length];
		}

		static ArrayViz of(String name, int[] a)
		{
			String[] s = new String[a.length];
			for (int i = 0; i < a.length; i++)
			{
				s[i] = cell(a[i]);
			}
			return new ArrayViz(name, s);
		}

		static ArrayViz chars(String name, String str)
		{
			String[] s = new String[str.length()];
			for (int i = 0; i < s.length; i++)
			{
				s[i] = str.charAt(i) == ' ' ? "␣" : String.valueOf(str.charAt(i));
			}
			return new ArrayViz(name, s);
		}

		int size()
		{
			return cells.length;
		}

		ArrayViz set(int i, Object v)
		{
			cells[i] = cell(v);
			return this;
		}

		ArrayViz resize(int n)
		{
			cells = Arrays.copyOf(cells, n);
			fill = Arrays.copyOf(fill, n);
			for (int i = 0; i < n; i++)
			{
				if (cells[i] == null)
				{
					cells[i] = "";
				}
			}
			return this;
		}

		ArrayViz push(Object v)
		{
			resize(cells.length + 1);
			cells[cells.length - 1] = cell(v);
			return this;
		}

		ArrayViz color(int i, Color c)
		{
			if (i >= 0 && i < fill.length)
			{
				fill[i] = c;
			}
			return this;
		}

		ArrayViz colors(int lo, int hi, Color c)
		{
			for (int i = Math.max(0, lo); i <= hi && i < fill.length; i++)
			{
				fill[i] = c;
			}
			return this;
		}

		ArrayViz clear()
		{
			Arrays.fill(fill, null);
			return this;
		}

		ArrayViz ptr(String label, int i)
		{
			ptr.put(label, i);
			ptrColor(ptrColor, label);
			return this;
		}

		ArrayViz ptr(String label, int i, Color c)
		{
			ptrColor.put(label, c);
			return ptr(label, i);
		}

		ArrayViz noPtr(String label)
		{
			ptr.remove(label);
			return this;
		}

		ArrayViz range(String label, int lo, int hi, Color c)
		{
			ranges.put(label, new int[] { lo, hi });
			rangeColor.put(label, c);
			return this;
		}

		ArrayViz noRange(String label)
		{
			ranges.remove(label);
			return this;
		}

		ArrayViz arc(int from, int to)
		{
			arcs.add(new int[] { from, to });
			return this;
		}

		ArrayViz noArcs()
		{
			arcs.clear();
			return this;
		}

		@Override
		Viz copy()
		{
			ArrayViz c = base(new ArrayViz(name, cells.clone()));
			c.fill = fill.clone();
			c.heads = heads == null ? null : heads.clone();
			c.ptr.putAll(ptr);
			c.ptrColor.putAll(ptrColor);
			for (Map.Entry<String, int[]> e : ranges.entrySet())
			{
				c.ranges.put(e.getKey(), e.getValue().clone());
			}
			c.rangeColor.putAll(rangeColor);
			for (int[] a : arcs)
			{
				c.arcs.add(a.clone());
			}
			c.indices = indices;
			c.maxCell = maxCell;
			return c;
		}

		double cs(int w)
		{
			int n = Math.max(1, cells.length);
			return Math.max(13, Math.min(maxCell, (w - 12) / (double) n));
		}

		private int ptrRows()
		{
			Map<Integer, Integer> count = new HashMap<>();
			int rows = 0;
			for (int i : ptr.values())
			{
				int k = count.merge(i, 1, Integer::sum);
				rows = Math.max(rows, k);
			}
			return rows;
		}

		@Override
		int height(int w)
		{
			return (name.isEmpty() ? 0 : 20) + 24 + (int) cs(w) + (indices ? 15 : 2) + ptrRows() * 22 + 4;
		}

		@Override
		void paint(Graphics2D g, int x, int y, int w, int h, Viz prev, double t)
		{
			ArrayViz p = prev instanceof ArrayViz ? (ArrayViz) prev : null;
			int n = cells.length;
			double cs = cs(w);
			double x0 = x + (w - n * cs) / 2.0;
			int yy = y + head(g, this, (int) x0, y);
			double top = yy + 24;
			Composite old = g.getComposite();
			if (n == 0)
			{
				g.setFont(Theme.font(13, false));
				g.setColor(Theme.MUTED);
				g.drawString("(empty)", (int) x0 - 20, (int) (top + 18));
			}
			// window ranges behind the cells
			for (Map.Entry<String, int[]> e : ranges.entrySet())
			{
				int[] r = e.getValue();
				double lo = r[0];
				double hi = r[1];
				double a = 1;
				if (p != null && p.ranges.containsKey(e.getKey()))
				{
					int[] q = p.ranges.get(e.getKey());
					lo = lerp(q[0], lo, t);
					hi = lerp(q[1], hi, t);
				}
				else
				{
					a = t;
				}
				Color c = rangeColor.getOrDefault(e.getKey(), WIN);
				alpha(g, a);
				double rx = x0 + lo * cs - 1;
				double rw = Math.max(4, (hi - lo + 1) * cs + 2);
				box(g, rx, top - 4, rw, cs + 8, 12, new Color(c.getRed(), c.getGreen(), c.getBlue(), 34), c, 2.2f);
				g.setFont(Theme.font(11, true));
				g.setColor(c);
				g.drawString(e.getKey(), (float) rx + 2, (float) top - 8);
				g.setComposite(old);
			}
			double fs = Math.max(9, Math.min(20, cs * 0.4));
			for (int i = 0; i < n; i++)
			{
				double cx = x0 + i * cs;
				boolean fresh = p == null || i >= p.cells.length;
				Color pf = fresh ? fill[i] : p.fill[i];
				boolean changed = !fresh && !cells[i].equals(p.cells[i]);
				Color bgc = mixBg(pf, fill[i], t);
				if (changed)
				{
					bgc = Theme.mix(bgc, CUR, (1 - t) * 0.55);
				}
				if (fresh && p != null)
				{
					alpha(g, t);
				}
				box(g, cx + 2, top, cs - 4, cs, Math.min(10, cs / 3), bgc, mixEdge(pf, fill[i], t), 1.6f);
				double pop = changed ? 1 + 0.35 * (1 - t) : 1;
				center(g, cells[i], cx + cs / 2, top + cs / 2, (int) Math.round(fs * pop), true, ink(fill[i]), cs - 6);
				if (indices)
				{
					String hd = heads != null && i < heads.length ? heads[i] : String.valueOf(i);
					center(g, hd, cx + cs / 2, top + cs + 8, 10, false, Theme.MUTED, cs + 6);
				}
				g.setComposite(old);
			}
			// arcs (dependencies) above the cells
			for (int[] a : arcs)
			{
				double x1 = x0 + (a[0] + 0.5) * cs;
				double x2 = x0 + (a[1] + 0.5) * cs;
				boolean had = false;
				if (p != null)
				{
					for (int[] q : p.arcs)
					{
						had |= q[0] == a[0] && q[1] == a[1];
					}
				}
				alpha(g, had ? 1 : t);
				curve(g, x1, top - 2, (x1 + x2) / 2, top - 26, x2, top - 2, CUR, 2f, true);
				g.setComposite(old);
			}
			// pointers below
			double py = top + cs + (indices ? 16 : 4);
			Map<Integer, Integer> level = new HashMap<>();
			for (Map.Entry<String, Integer> e : ptr.entrySet())
			{
				int idx = e.getValue();
				int lv = level.merge(idx, 1, Integer::sum) - 1;
				double px = x0 + (idx + 0.5) * cs;
				double a = 1;
				if (p != null && p.ptr.containsKey(e.getKey()))
				{
					px = lerp(x0 + (p.ptr.get(e.getKey()) + 0.5) * cs, px, t);
				}
				else if (p != null)
				{
					a = t;
				}
				pointer(g, px, py + lv * 22, e.getKey(), ptrColor.getOrDefault(e.getKey(), WIN), a);
			}
		}
	}

	// ==================================================================== a single value

	static final class TextViz extends Viz {
		String value = "";
		Color color = Theme.TEXT;

		TextViz(String name, String value)
		{
			this.name = name;
			this.value = value;
		}

		TextViz set(Object v)
		{
			value = v instanceof String ? (String) v : Trace.fmt(v);
			return this;
		}

		TextViz color(Color c)
		{
			color = c;
			return this;
		}

		@Override
		Viz copy()
		{
			TextViz c = base(new TextViz(name, value));
			c.color = color;
			return c;
		}

		@Override
		int height(int w)
		{
			return 34;
		}

		@Override
		void paint(Graphics2D g, int x, int y, int w, int h, Viz prev, double t)
		{
			TextViz p = prev instanceof TextViz ? (TextViz) prev : null;
			boolean changed = p != null && !p.value.equals(value);
			g.setFont(Theme.font(14, true));
			FontMetrics m = g.getFontMetrics();
			int full = m.stringWidth(name) + (name.isEmpty() ? 0 : 12) + g.getFontMetrics(Theme.mono(18)).stringWidth(value);
			int nx = x + Math.max(8, (w - full) / 2);
			g.setColor(Theme.MUTED);
			g.drawString(name, nx, y + 22);
			int vx = nx + m.stringWidth(name) + (name.isEmpty() ? 0 : 12);
			int size = 18;
			Font f = Theme.mono(size);
			String v = value;
			FontMetrics vm = g.getFontMetrics(f);
			while (vm.stringWidth(v) > w - (vx - x) - 10 && size > 10)
			{
				size--;
				f = Theme.mono(size);
				vm = g.getFontMetrics(f);
			}
			if (vm.stringWidth(v) > w - (vx - x) - 10)
			{
				v = clip(v, Math.max(8, (w - (vx - x)) / Math.max(1, vm.charWidth('m')) - 2));
			}
			if (changed)
			{
				box(g, vx - 6, y + 2, vm.stringWidth(v) + 12, 30, 10, new Color(250, 204, 21, (int) (70 * (1 - t))), null, 1);
			}
			g.setFont(f);
			g.setColor(changed ? Theme.mix(CUR, color, t) : color);
			g.drawString(v, vx, y + 23);
		}
	}

	// ==================================================================== hash map / set as chips

	static final class MapViz extends Viz {
		final LinkedHashMap<String, String> map = new LinkedHashMap<>();
		final Map<String, Color> colors = new HashMap<>();
		boolean set;
		String empty = "empty";

		MapViz(String name, boolean set)
		{
			this.name = name;
			this.set = set;
		}

		MapViz put(Object k, Object v)
		{
			map.put(Trace.fmt(k), v == null ? null : Trace.fmt(v));
			return this;
		}

		MapViz add(Object k)
		{
			map.put(Trace.fmt(k), null);
			return this;
		}

		MapViz remove(Object k)
		{
			map.remove(Trace.fmt(k));
			colors.remove(Trace.fmt(k));
			return this;
		}

		MapViz color(Object k, Color c)
		{
			colors.put(Trace.fmt(k), c);
			return this;
		}

		MapViz clear()
		{
			colors.clear();
			return this;
		}

		MapViz reset()
		{
			map.clear();
			colors.clear();
			return this;
		}

		@Override
		Viz copy()
		{
			MapViz c = base(new MapViz(name, set));
			c.map.putAll(map);
			c.colors.putAll(colors);
			c.empty = empty;
			return c;
		}

		private static final Font F = Theme.mono(13);
		private static final int MAX = 40;

		private String text(String k)
		{
			String v = map.get(k);
			return v == null ? k : k + " → " + v;
		}

		/** key -> {x, y, w} relative to the chip area. */
		private LinkedHashMap<String, double[]> layout(int w)
		{
			LinkedHashMap<String, double[]> out = new LinkedHashMap<>();
			FontMetrics m = fm(F);
			double cx = 0;
			double cy = 0;
			int k = 0;
			for (String key : map.keySet())
			{
				if (k++ >= MAX)
				{
					break;
				}
				double cw = Math.min(w - 4, m.stringWidth(text(key)) + 18);
				if (cx > 0 && cx + cw > w)
				{
					cx = 0;
					cy += 32;
				}
				out.put(key, new double[] { cx, cy, cw });
				cx += cw + 8;
			}
			// center each row
			Map<Double, Double> rowEnd = new HashMap<>();
			for (double[] r : out.values())
			{
				rowEnd.merge(r[1], r[0] + r[2], Math::max);
			}
			for (double[] r : out.values())
			{
				r[0] += Math.max(0, (w - rowEnd.get(r[1])) / 2);
			}
			return out;
		}

		private double left(int w)
		{
			double m = w;
			for (double[] r : layout(w).values())
			{
				m = Math.min(m, r[0]);
			}
			return map.isEmpty() ? w / 2.0 - 40 : m;
		}

		@Override
		int height(int w)
		{
			double last = 0;
			for (double[] r : layout(w - 8).values())
			{
				last = Math.max(last, r[1]);
			}
			return (name.isEmpty() ? 0 : 20) + (int) last + 34 + (map.size() > MAX ? 18 : 0);
		}

		@Override
		void paint(Graphics2D g, int x, int y, int w, int h, Viz prev, double t)
		{
			MapViz p = prev instanceof MapViz ? (MapViz) prev : null;
			int yy = y + head(g, this, (int) (x + 4 + left(w - 8)), y);
			Composite old = g.getComposite();
			if (map.isEmpty())
			{
				g.setFont(Theme.font(13, false));
				g.setColor(Theme.MUTED);
				g.drawString("{ " + empty + " }", (int) (x + 6 + left(w - 8)), yy + 20);
			}
			LinkedHashMap<String, double[]> lay = layout(w - 8);
			LinkedHashMap<String, double[]> play = p == null ? null : p.layout(w - 8);
			for (Map.Entry<String, double[]> e : lay.entrySet())
			{
				String k = e.getKey();
				double[] r = e.getValue();
				double cx = r[0];
				double cy = r[1];
				boolean fresh = p == null || !p.map.containsKey(k);
				if (!fresh && play.containsKey(k))
				{
					cx = lerp(play.get(k)[0], cx, t);
					cy = lerp(play.get(k)[1], cy, t);
				}
				boolean changed = !fresh && !String.valueOf(p.map.get(k)).equals(String.valueOf(map.get(k)));
				Color pc = fresh ? colors.get(k) : p.colors.get(k);
				Color c = colors.get(k);
				Color bgc = mixBg(pc, c, t);
				if (fresh && p != null)
				{
					alpha(g, t);
					bgc = Theme.mix(bgc, CUR, (1 - t) * 0.6);
				}
				if (changed)
				{
					bgc = Theme.mix(bgc, CUR, (1 - t) * 0.6);
				}
				double pop = (fresh && p != null) || changed ? 1 + 0.15 * (1 - t) : 1;
				double bx = x + 4 + cx;
				double by = yy + cy;
				double bw = r[2] * pop;
				box(g, bx - (bw - r[2]) / 2, by + 2 - (pop - 1) * 12, bw, 26 * pop, 13, bgc, mixEdge(pc, c, t), 1.4f);
				g.setFont(F);
				g.setColor(ink(c));
				String s = text(k);
				FontMetrics m = g.getFontMetrics();
				if (m.stringWidth(s) > r[2] - 12)
				{
					s = clip(s, (int) ((r[2] - 12) / m.charWidth('m')));
				}
				g.drawString(s, (float) (bx + 9), (float) (by + 20));
				g.setComposite(old);
			}
			if (map.size() > MAX)
			{
				g.setFont(Theme.font(12, false));
				g.setColor(Theme.MUTED);
				g.drawString("+" + (map.size() - MAX) + " more", x + 6, y + h - 4);
			}
		}
	}

	// ==================================================================== stack / queue / heap

	static final class StackViz extends Viz {
		static final class Item {
			final int id;
			String text;
			Color fill;

			Item(int id, String text, Color fill)
			{
				this.id = id;
				this.text = text;
				this.fill = fill;
			}
		}

		private static int nextItem = 1;
		final List<Item> items = new ArrayList<>();
		final boolean vertical;
		String note = "";

		StackViz(String name, boolean vertical)
		{
			this.name = name;
			this.vertical = vertical;
		}

		int size()
		{
			return items.size();
		}

		/** Adds to the end (the top of a stack, the back of a queue). */
		StackViz push(Object v)
		{
			items.add(new Item(nextItem++, Trace.fmt(v), null));
			return this;
		}

		/** Adds an item with a caller-chosen id, so the same thing keeps its place across rebuilds. */
		StackViz key(int id, Object v)
		{
			items.add(new Item(-1_000_000 - id, v instanceof String ? (String) v : Trace.fmt(v), null));
			return this;
		}

		StackViz pushFront(Object v)
		{
			items.add(0, new Item(nextItem++, Trace.fmt(v), null));
			return this;
		}

		StackViz insert(int at, Object v)
		{
			items.add(at, new Item(nextItem++, Trace.fmt(v), null));
			return this;
		}

		StackViz pop()
		{
			if (!items.isEmpty())
			{
				items.remove(items.size() - 1);
			}
			return this;
		}

		StackViz popFront()
		{
			if (!items.isEmpty())
			{
				items.remove(0);
			}
			return this;
		}

		StackViz remove(int at)
		{
			items.remove(at);
			return this;
		}

		StackViz set(int at, Object v)
		{
			items.get(at).text = Trace.fmt(v);
			return this;
		}

		StackViz color(int at, Color c)
		{
			if (at >= 0 && at < items.size())
			{
				items.get(at).fill = c;
			}
			return this;
		}

		StackViz clear()
		{
			for (Item it : items)
			{
				it.fill = null;
			}
			return this;
		}

		StackViz reset()
		{
			items.clear();
			return this;
		}

		/** Re-orders items to match the given texts (used to show a heap in sorted order). */
		StackViz sortBy(java.util.Comparator<Item> c)
		{
			items.sort(c);
			return this;
		}

		@Override
		Viz copy()
		{
			StackViz c = base(new StackViz(name, vertical));
			for (Item it : items)
			{
				c.items.add(new Item(it.id, it.text, it.fill));
			}
			c.note = note;
			return c;
		}

		private static final Font F = Theme.mono(13);

		private double itemW(Item it)
		{
			return Math.max(38, fm(F).stringWidth(it.text) + 18);
		}

		@Override
		int height(int w)
		{
			int hd = name.isEmpty() ? 0 : 20;
			if (!vertical)
			{
				return hd + 40;
			}
			return hd + Math.max(1, Math.min(items.size(), 12)) * 30 + 22;
		}

		private double[] positions(int w, List<Item> list)
		{
			double[] pos = new double[list.size()];
			double cx = 0;
			for (int i = 0; i < list.size(); i++)
			{
				pos[i] = cx;
				cx += itemW(list.get(i)) + 6;
			}
			double total = cx;
			if (total > w - 8 && total > 0)
			{
				double k = (w - 8) / total;
				for (int i = 0; i < pos.length; i++)
				{
					pos[i] *= k;
				}
			}
			else
			{
				double off = (w - 8 - total) / 2;
				for (int i = 0; i < pos.length; i++)
				{
					pos[i] += off;
				}
			}
			return pos;
		}

		@Override
		void paint(Graphics2D g, int x, int y, int w, int h, Viz prev, double t)
		{
			StackViz p = prev instanceof StackViz ? (StackViz) prev : null;
			double startX = vertical ? (w - Math.min(w - 8, 200)) / 2.0 - 4 : (items.isEmpty() ? w / 2.0 - 40 : positions(w, items)[0]);
			int yy = y + head(g, this, (int) (x + 4 + startX), y);
			x += vertical ? (int) startX : 0;
			Composite old = g.getComposite();
			Map<Integer, Integer> now = new HashMap<>();
			for (int i = 0; i < items.size(); i++)
			{
				now.put(items.get(i).id, i);
			}
			if (items.isEmpty())
			{
				g.setFont(Theme.font(13, false));
				g.setColor(Theme.MUTED);
				g.drawString("(empty)", (int) (x + 6 + (vertical ? 0 : startX)), yy + 22);
			}
			if (!vertical)
			{
				double[] pos = positions(w, items);
				double[] ppos = p == null ? null : p.positions(w, p.items);
				Map<Integer, Integer> before = new HashMap<>();
				if (p != null)
				{
					for (int i = 0; i < p.items.size(); i++)
					{
						before.put(p.items.get(i).id, i);
						if (!now.containsKey(p.items.get(i).id))
						{
							// leaving: fade out where it was
							Item it = p.items.get(i);
							alpha(g, 1 - t);
							box(g, x + 4 + ppos[i], yy + 2 - 10 * t, itemW(it), 30, 10, bg(it.fill), edge(it.fill), 1.4f);
							center(g, it.text, x + 4 + ppos[i] + itemW(it) / 2, yy + 17 - 10 * t, 13, true, Theme.TEXT, itemW(it) - 6);
							g.setComposite(old);
						}
					}
				}
				for (int i = 0; i < items.size(); i++)
				{
					Item it = items.get(i);
					double bx = pos[i];
					Integer was = before.get(it.id);
					Color pc = it.fill;
					double a = 1;
					if (was != null)
					{
						bx = lerp(ppos[was], bx, t);
						pc = p.items.get(was).fill;
					}
					else if (p != null)
					{
						a = t;
						bx += 14 * (1 - t);
					}
					alpha(g, a);
					double iw = Math.min(itemW(it), w - 8);
					box(g, x + 4 + bx, yy + 2, iw, 30, 10, mixBg(pc, it.fill, t), mixEdge(pc, it.fill, t), 1.4f);
					center(g, it.text, x + 4 + bx + iw / 2, yy + 17, 13, true, ink(it.fill), iw - 6);
					g.setComposite(old);
				}
				return;
			}
			// vertical stack: bottom item at the bottom, top at the top
			int shown = Math.min(items.size(), 12);
			double bw = Math.min(w - 8, 200);
			double bottom = y + h - 26;
			Map<Integer, Integer> before = new HashMap<>();
			if (p != null)
			{
				for (int i = 0; i < p.items.size(); i++)
				{
					before.put(p.items.get(i).id, i);
					if (!now.containsKey(p.items.get(i).id))
					{
						Item it = p.items.get(i);
						alpha(g, 1 - t);
						double by = bottom - (i + 1) * 30 - 16 * t;
						box(g, x + 4, by, bw, 26, 8, bg(it.fill), edge(it.fill), 1.4f);
						center(g, it.text, x + 4 + bw / 2, by + 13, 13, true, Theme.TEXT, bw - 8);
						g.setComposite(old);
					}
				}
			}
			int start = items.size() - shown;
			for (int i = start; i < items.size(); i++)
			{
				Item it = items.get(i);
				int slot = i - start;
				double by = bottom - (slot + 1) * 30;
				Integer was = before.get(it.id);
				Color pc = it.fill;
				double a = 1;
				if (was != null)
				{
					by = lerp(bottom - (was - start + 1) * 30, by, t);
					pc = p.items.get(was).fill;
				}
				else if (p != null)
				{
					a = t;
					by -= 16 * (1 - t);
				}
				alpha(g, a);
				Color fillc = mixBg(pc, it.fill, t);
				Color border = i == items.size() - 1 ? CUR : mixEdge(pc, it.fill, t);
				box(g, x + 4, by, bw, 26, 8, fillc, border, i == items.size() - 1 ? 2f : 1.4f);
				center(g, it.text, x + 4 + bw / 2, by + 13, 13, true, ink(it.fill), bw - 8);
				g.setComposite(old);
			}
			if (!items.isEmpty())
			{
				g.setFont(Theme.font(11, true));
				g.setColor(CUR);
				g.drawString("top", (float) (x + 10 + bw), (float) (bottom - Math.min(items.size(), 12) * 30 + 17));
			}
			if (items.size() > 12)
			{
				g.setFont(Theme.font(11, false));
				g.setColor(Theme.MUTED);
				g.drawString("+" + (items.size() - 12) + " below", x + 6, (int) bottom + 16);
			}
			g.setColor(Theme.LINE);
			g.fillRect(x + 2, (int) bottom + 2, (int) bw + 4, 2);
		}
	}

	// ==================================================================== grid / DP table

	static final class GridViz extends Viz {
		String[][] cells;
		Color[][] fill;
		String[] rowHead;
		String[] colHead;
		final LinkedHashMap<String, int[]> marks = new LinkedHashMap<>();
		final Map<String, Color> markColor = new LinkedHashMap<>();
		final List<int[]> arrows = new ArrayList<>();
		int maxCell = 46;

		GridViz(String name, String[][] cells)
		{
			this.name = name;
			this.cells = cells;
			this.fill = new Color[cells.length][cells.length == 0 ? 0 : cells[0].length];
		}

		static GridViz of(String name, int rows, int cols, Object v)
		{
			String[][] c = new String[rows][cols];
			for (String[] r : c)
			{
				Arrays.fill(r, cell(v));
			}
			return new GridViz(name, c);
		}

		int rows()
		{
			return cells.length;
		}

		int cols()
		{
			return cells.length == 0 ? 0 : cells[0].length;
		}

		GridViz set(int r, int c, Object v)
		{
			cells[r][c] = cell(v);
			return this;
		}

		GridViz color(int r, int c, Color col)
		{
			if (r >= 0 && r < rows() && c >= 0 && c < cols())
			{
				fill[r][c] = col;
			}
			return this;
		}

		GridViz clear()
		{
			for (Color[] r : fill)
			{
				Arrays.fill(r, null);
			}
			return this;
		}

		GridViz mark(String label, int r, int c)
		{
			marks.put(label, new int[] { r, c });
			ptrColor(markColor, label);
			return this;
		}

		GridViz mark(String label, int r, int c, Color col)
		{
			markColor.put(label, col);
			return mark(label, r, c);
		}

		GridViz noMark(String label)
		{
			marks.remove(label);
			return this;
		}

		GridViz arrow(int r1, int c1, int r2, int c2)
		{
			arrows.add(new int[] { r1, c1, r2, c2 });
			return this;
		}

		GridViz noArrows()
		{
			arrows.clear();
			return this;
		}

		@Override
		Viz copy()
		{
			String[][] c = new String[cells.length][];
			Color[][] f = new Color[fill.length][];
			for (int i = 0; i < cells.length; i++)
			{
				c[i] = cells[i].clone();
				f[i] = fill[i].clone();
			}
			GridViz g = base(new GridViz(name, c));
			g.fill = f;
			g.rowHead = rowHead == null ? null : rowHead.clone();
			g.colHead = colHead == null ? null : colHead.clone();
			for (Map.Entry<String, int[]> e : marks.entrySet())
			{
				g.marks.put(e.getKey(), e.getValue().clone());
			}
			g.markColor.putAll(markColor);
			for (int[] a : arrows)
			{
				g.arrows.add(a.clone());
			}
			g.maxCell = maxCell;
			return g;
		}

		private int headW()
		{
			return rowHead == null ? 0 : 30;
		}

		double cs(int w)
		{
			int c = Math.max(1, cols());
			return Math.max(12, Math.min(maxCell, (w - 10 - headW()) / (double) c));
		}

		@Override
		int height(int w)
		{
			return (name.isEmpty() ? 0 : 20) + (colHead == null ? 0 : 18) + (int) (rows() * cs(w)) + 6;
		}

		@Override
		void paint(Graphics2D g, int x, int y, int w, int h, Viz prev, double t)
		{
			GridViz p = prev instanceof GridViz ? (GridViz) prev : null;
			if (p != null && (p.rows() != rows() || p.cols() != cols()))
			{
				p = null;
			}
			double cs = cs(w);
			double gw = cols() * cs + headW();
			double x0 = x + (w - gw) / 2.0 + headW();
			int yy = y + head(g, this, (int) (x0 - headW()), y);
			if (colHead != null)
			{
				for (int c = 0; c < cols() && c < colHead.length; c++)
				{
					center(g, colHead[c], x0 + (c + 0.5) * cs, yy + 8, 11, false, Theme.MUTED, cs);
				}
				yy += 18;
			}
			Composite old = g.getComposite();
			double fs = Math.max(8, Math.min(16, cs * 0.4));
			for (int r = 0; r < rows(); r++)
			{
				if (rowHead != null && r < rowHead.length)
				{
					center(g, rowHead[r], x0 - headW() / 2.0, yy + (r + 0.5) * cs, 11, false, Theme.MUTED, headW());
				}
				for (int c = 0; c < cols(); c++)
				{
					Color pf = p == null ? fill[r][c] : p.fill[r][c];
					boolean changed = p != null && !cells[r][c].equals(p.cells[r][c]);
					Color bgc = mixBg(pf, fill[r][c], t);
					if (changed)
					{
						bgc = Theme.mix(bgc, CUR, (1 - t) * 0.55);
					}
					double cx = x0 + c * cs;
					double cy = yy + r * cs;
					box(g, cx + 1.5, cy + 1.5, cs - 3, cs - 3, Math.min(8, cs / 4), bgc, mixEdge(pf, fill[r][c], t), 1.2f);
					if (!cells[r][c].isEmpty())
					{
						double pop = changed ? 1 + 0.35 * (1 - t) : 1;
						center(g, cells[r][c], cx + cs / 2, cy + cs / 2, (int) Math.round(fs * pop), true, ink(fill[r][c]), cs - 4);
					}
				}
			}
			for (int[] a : arrows)
			{
				boolean had = false;
				if (p != null)
				{
					for (int[] q : p.arrows)
					{
						had |= Arrays.equals(q, a);
					}
				}
				alpha(g, had ? 0.9 : 0.9 * t);
				double ax = x0 + (a[1] + 0.5) * cs;
				double ay = yy + (a[0] + 0.5) * cs;
				double bx = x0 + (a[3] + 0.5) * cs;
				double by = yy + (a[2] + 0.5) * cs;
				double len = Math.hypot(bx - ax, by - ay);
				double sh = Math.min(cs * 0.32, len / 3);
				if (len > 1)
				{
					arrow(g, ax + (bx - ax) / len * sh, ay + (by - ay) / len * sh, bx - (bx - ax) / len * sh, by - (by - ay) / len * sh, CUR, 2.2f);
				}
				g.setComposite(old);
			}
			for (Map.Entry<String, int[]> e : marks.entrySet())
			{
				double r = e.getValue()[0];
				double c = e.getValue()[1];
				double a = 1;
				if (p != null && p.marks.containsKey(e.getKey()))
				{
					r = lerp(p.marks.get(e.getKey())[0], r, t);
					c = lerp(p.marks.get(e.getKey())[1], c, t);
				}
				else if (p != null)
				{
					a = t;
				}
				alpha(g, a);
				Color col = markColor.getOrDefault(e.getKey(), CUR);
				g.setColor(col);
				g.setStroke(new BasicStroke(3f));
				g.draw(new RoundRectangle2D.Double(x0 + c * cs, yy + r * cs, cs, cs, 10, 10));
				g.setStroke(new BasicStroke(1));
				g.setFont(Theme.font(11, true));
				g.drawString(e.getKey(), (float) (x0 + c * cs + 3), (float) (yy + r * cs - 3));
				g.setComposite(old);
			}
		}
	}

	// ==================================================================== graph

	static final class GraphViz extends Viz {
		String[] labels;
		double[][] pos;
		boolean directed;
		final List<int[]> edges = new ArrayList<>();
		final Map<Long, Color> edgeColor = new HashMap<>();
		Color[] fill;
		String[] badge;

		GraphViz(String name, int n, boolean directed)
		{
			this.name = name;
			this.directed = directed;
			labels = new String[n];
			pos = new double[n][2];
			fill = new Color[n];
			badge = new String[n];
			for (int i = 0; i < n; i++)
			{
				labels[i] = String.valueOf(i);
				double a = -Math.PI / 2 + 2 * Math.PI * i / Math.max(1, n);
				pos[i][0] = 0.5 + 0.42 * Math.cos(a);
				pos[i][1] = 0.5 + 0.40 * Math.sin(a);
			}
		}

		int n()
		{
			return labels.length;
		}

		private static long key(int u, int v)
		{
			return ((long) u << 32) | (v & 0xffffffffL);
		}

		GraphViz edge(int u, int v)
		{
			edges.add(new int[] { u, v });
			return this;
		}

		GraphViz colorEdge(int u, int v, Color c)
		{
			edgeColor.put(key(u, v), c);
			if (!directed)
			{
				edgeColor.put(key(v, u), c);
			}
			return this;
		}

		GraphViz color(int u, Color c)
		{
			fill[u] = c;
			return this;
		}

		GraphViz badge(int u, Object s)
		{
			badge[u] = s == null ? null : s instanceof String ? (String) s : Trace.fmt(s);
			return this;
		}

		GraphViz clear()
		{
			Arrays.fill(fill, null);
			edgeColor.clear();
			return this;
		}

		/** Lays the nodes out left to right in layers (for DAGs). */
		GraphViz layers(int[] layer)
		{
			Map<Integer, Integer> count = new HashMap<>();
			Map<Integer, Integer> seen = new HashMap<>();
			int maxL = 0;
			for (int l : layer)
			{
				count.merge(l, 1, Integer::sum);
				maxL = Math.max(maxL, l);
			}
			for (int i = 0; i < n(); i++)
			{
				int l = layer[i];
				int k = seen.merge(l, 1, Integer::sum) - 1;
				pos[i][0] = maxL == 0 ? 0.5 : 0.08 + 0.84 * l / maxL;
				pos[i][1] = (k + 1.0) / (count.get(l) + 1);
			}
			return this;
		}

		@Override
		Viz copy()
		{
			GraphViz c = base(new GraphViz(name, 0, directed));
			c.labels = labels.clone();
			c.pos = new double[pos.length][];
			for (int i = 0; i < pos.length; i++)
			{
				c.pos[i] = pos[i].clone();
			}
			for (int[] e : edges)
			{
				c.edges.add(e.clone());
			}
			c.edgeColor.putAll(edgeColor);
			c.fill = fill.clone();
			c.badge = badge.clone();
			return c;
		}

		@Override
		int height(int w)
		{
			return (name.isEmpty() ? 0 : 20) + (int) Math.max(190, Math.min(300, w * 0.42));
		}

		@Override
		void paint(Graphics2D g, int x, int y, int w, int h, Viz prev, double t)
		{
			GraphViz p = prev instanceof GraphViz && ((GraphViz) prev).n() == n() ? (GraphViz) prev : null;
			int yy = y + head(g, this, x + 4, y);
			double gh = h - (yy - y) - 4;
			double gw = Math.min(w - 10, gh * 1.9);
			double gx = x + (w - gw) / 2;
			double r = Math.max(11, Math.min(18, gh / (n() > 10 ? 9 : 7)));
			double[] px = new double[n()];
			double[] py = new double[n()];
			for (int i = 0; i < n(); i++)
			{
				px[i] = gx + r + pos[i][0] * (gw - 2 * r);
				py[i] = yy + r + pos[i][1] * (gh - 2 * r);
			}
			for (int[] e : edges)
			{
				Color c = edgeColor.get(key(e[0], e[1]));
				Color pc = p == null ? c : p.edgeColor.get(key(e[0], e[1]));
				Color col = Theme.mix(pc == null ? Theme.LINE : pc, c == null ? Theme.LINE : c, t);
				float sw = c != null ? 3f : 1.8f;
				double dx = px[e[1]] - px[e[0]];
				double dy = py[e[1]] - py[e[0]];
				double len = Math.max(1, Math.hypot(dx, dy));
				double ax = px[e[0]] + dx / len * r;
				double ay = py[e[0]] + dy / len * r;
				double bx = px[e[1]] - dx / len * (r + 1);
				double by = py[e[1]] - dy / len * (r + 1);
				if (directed)
				{
					arrow(g, ax, ay, bx, by, col, sw);
				}
				else
				{
					g.setColor(col);
					g.setStroke(new BasicStroke(sw, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
					g.draw(new java.awt.geom.Line2D.Double(ax, ay, bx, by));
					g.setStroke(new BasicStroke(1));
				}
			}
			for (int i = 0; i < n(); i++)
			{
				Color pc = p == null ? fill[i] : p.fill[i];
				g.setColor(mixBg(pc, fill[i], t));
				g.fill(new java.awt.geom.Ellipse2D.Double(px[i] - r, py[i] - r, 2 * r, 2 * r));
				g.setColor(mixEdge(pc, fill[i], t));
				g.setStroke(new BasicStroke(2f));
				g.draw(new java.awt.geom.Ellipse2D.Double(px[i] - r, py[i] - r, 2 * r, 2 * r));
				g.setStroke(new BasicStroke(1));
				center(g, labels[i], px[i], py[i], (int) Math.min(15, r * 0.9), true, ink(fill[i]), 2 * r - 4);
				if (badge[i] != null)
				{
					g.setFont(Theme.font(11, true));
					FontMetrics m = g.getFontMetrics();
					double bw = m.stringWidth(badge[i]) + 10;
					box(g, px[i] + r * 0.6, py[i] - r - 12, bw, 16, 8, Theme.mix(Theme.BG, CUR, 0.25), CUR, 1f);
					g.setColor(Theme.TEXT);
					g.drawString(badge[i], (float) (px[i] + r * 0.6 + 5), (float) (py[i] - r));
				}
			}
		}
	}

	// ==================================================================== binary tree

	static final class TNode {
		final int id;
		int val;
		TNode left;
		TNode right;

		TNode(int id, int val)
		{
			this.id = id;
			this.val = val;
		}
	}

	static final class TreeViz extends Viz {
		private static int nextId = 1;
		TNode root;
		/** Extra roots drawn too (a tree being built from pieces). */
		final Map<Integer, Color> fill = new HashMap<>();
		final Map<Integer, String> badge = new HashMap<>();
		final Set<Integer> hotEdge = new HashSet<>();
		final LinkedHashMap<String, TNode> ptr = new LinkedHashMap<>();
		final Map<String, Color> ptrColor = new LinkedHashMap<>();
		// snapshot
		final LinkedHashMap<Integer, String> sval = new LinkedHashMap<>();
		final Map<Integer, int[]> skid = new HashMap<>();
		int sroot = -1;
		final LinkedHashMap<String, Integer> sptr = new LinkedHashMap<>();

		TreeViz(String name)
		{
			this.name = name;
		}

		static TreeViz of(String name, Integer[] level)
		{
			TreeViz tv = new TreeViz(name);
			tv.root = build(level);
			return tv;
		}

		static TNode node(int val)
		{
			return new TNode(nextId++, val);
		}

		static TNode build(Integer[] level)
		{
			if (level == null || level.length == 0 || level[0] == null)
			{
				return null;
			}
			TNode root = node(level[0]);
			java.util.ArrayDeque<TNode> q = new java.util.ArrayDeque<>();
			q.add(root);
			int i = 1;
			while (!q.isEmpty() && i < level.length)
			{
				TNode cur = q.poll();
				if (i < level.length && level[i] != null)
				{
					cur.left = node(level[i]);
					q.add(cur.left);
				}
				i++;
				if (i < level.length && level[i] != null)
				{
					cur.right = node(level[i]);
					q.add(cur.right);
				}
				i++;
			}
			return root;
		}

		TreeViz color(TNode n, Color c)
		{
			if (n != null)
			{
				fill.put(n.id, c);
			}
			return this;
		}

		TreeViz badge(TNode n, Object s)
		{
			if (n != null)
			{
				if (s == null)
				{
					badge.remove(n.id);
				}
				else
				{
					badge.put(n.id, s instanceof String ? (String) s : Trace.fmt(s));
				}
			}
			return this;
		}

		TreeViz hot(TNode child, boolean on)
		{
			if (child != null)
			{
				if (on)
				{
					hotEdge.add(child.id);
				}
				else
				{
					hotEdge.remove(child.id);
				}
			}
			return this;
		}

		TreeViz ptr(String label, TNode n)
		{
			ptr.put(label, n);
			ptrColor(ptrColor, label);
			return this;
		}

		TreeViz noPtr(String label)
		{
			ptr.remove(label);
			return this;
		}

		TreeViz clear()
		{
			fill.clear();
			badge.clear();
			hotEdge.clear();
			return this;
		}

		@Override
		Viz copy()
		{
			TreeViz c = base(new TreeViz(name));
			if (root != null)
			{
				c.sroot = root.id;
				walk(root, c);
			}
			for (Map.Entry<String, TNode> e : ptr.entrySet())
			{
				c.sptr.put(e.getKey(), e.getValue() == null ? -1 : e.getValue().id);
			}
			c.ptrColor.putAll(ptrColor);
			c.fill.putAll(fill);
			c.badge.putAll(badge);
			c.hotEdge.addAll(hotEdge);
			return c;
		}

		private static void walk(TNode n, TreeViz c)
		{
			c.sval.put(n.id, String.valueOf(n.val));
			c.skid.put(n.id, new int[] { n.left == null ? -1 : n.left.id, n.right == null ? -1 : n.right.id });
			if (n.left != null)
			{
				walk(n.left, c);
			}
			if (n.right != null)
			{
				walk(n.right, c);
			}
		}

		private int depth(int id)
		{
			if (id < 0)
			{
				return 0;
			}
			int[] k = skid.get(id);
			return 1 + Math.max(depth(k[0]), depth(k[1]));
		}

		/** id -> {inorder index, depth} */
		private Map<Integer, int[]> layout()
		{
			Map<Integer, int[]> out = new HashMap<>();
			int[] idx = { 0 };
			in(sroot, 0, out, idx);
			return out;
		}

		private void in(int id, int d, Map<Integer, int[]> out, int[] idx)
		{
			if (id < 0)
			{
				return;
			}
			int[] k = skid.get(id);
			in(k[0], d + 1, out, idx);
			out.put(id, new int[] { idx[0]++, d });
			in(k[1], d + 1, out, idx);
		}

		private static final int GAP = 56;

		@Override
		int height(int w)
		{
			return (name.isEmpty() ? 0 : 20) + Math.max(1, depth(sroot)) * GAP + 6 + (sptr.isEmpty() ? 0 : 14);
		}

		@Override
		void paint(Graphics2D g, int x, int y, int w, int h, Viz prev, double t)
		{
			TreeViz p = prev instanceof TreeViz ? (TreeViz) prev : null;
			int yy = y + head(g, this, x + 4, y);
			Composite old = g.getComposite();
			if (sroot < 0)
			{
				g.setFont(Theme.font(13, false));
				g.setColor(Theme.MUTED);
				g.drawString("(empty tree: null)", x + 6, yy + 22);
				return;
			}
			Map<Integer, int[]> lay = layout();
			Map<Integer, int[]> play = p == null || p.sroot < 0 ? null : p.layout();
			int count = lay.size();
			int pcount = play == null ? 0 : play.size();
			double r = Math.max(10, Math.min(19, w / (count * 2.3 + 1)));
			double pr = play == null ? r : Math.max(10, Math.min(19, w / (pcount * 2.3 + 1)));
			Map<Integer, double[]> at = new HashMap<>();
			for (Map.Entry<Integer, int[]> e : lay.entrySet())
			{
				double nx = x + (e.getValue()[0] + 0.5) * w / count;
				double ny = yy + r + 4 + e.getValue()[1] * GAP;
				if (play != null && play.containsKey(e.getKey()))
				{
					int[] q = play.get(e.getKey());
					nx = lerp(x + (q[0] + 0.5) * w / pcount, nx, t);
					ny = lerp(yy + pr + 4 + q[1] * GAP, ny, t);
				}
				at.put(e.getKey(), new double[] { nx, ny });
			}
			// nodes leaving fade out where they were
			if (play != null)
			{
				for (Map.Entry<Integer, int[]> e : play.entrySet())
				{
					if (!lay.containsKey(e.getKey()))
					{
						double nx = x + (e.getValue()[0] + 0.5) * w / pcount;
						double ny = yy + pr + 4 + e.getValue()[1] * GAP;
						alpha(g, 1 - t);
						g.setColor(bg(p.fill.get(e.getKey())));
						g.fill(new java.awt.geom.Ellipse2D.Double(nx - pr, ny - pr, 2 * pr, 2 * pr));
						center(g, p.sval.get(e.getKey()), nx, ny, 13, true, Theme.TEXT, 2 * pr - 2);
						g.setComposite(old);
					}
				}
			}
			for (Map.Entry<Integer, int[]> e : skid.entrySet())
			{
				double[] a = at.get(e.getKey());
				for (int k : e.getValue())
				{
					if (k < 0)
					{
						continue;
					}
					double[] b = at.get(k);
					boolean hot = hotEdge.contains(k);
					boolean fresh = p != null && (!p.skid.containsKey(e.getKey()) || (p.skid.get(e.getKey())[0] != k && p.skid.get(e.getKey())[1] != k));
					alpha(g, fresh ? t : 1);
					g.setColor(hot ? CUR : Theme.LINE);
					g.setStroke(new BasicStroke(hot ? 3.2f : 2f));
					double dx = b[0] - a[0];
					double dy = b[1] - a[1];
					double len = Math.max(1, Math.hypot(dx, dy));
					g.draw(new java.awt.geom.Line2D.Double(a[0] + dx / len * r, a[1] + dy / len * r, b[0] - dx / len * r, b[1] - dy / len * r));
					g.setStroke(new BasicStroke(1));
					g.setComposite(old);
				}
			}
			for (Map.Entry<Integer, double[]> e : at.entrySet())
			{
				int id = e.getKey();
				double[] a = e.getValue();
				boolean fresh = p != null && !p.sval.containsKey(id);
				alpha(g, fresh ? t : 1);
				Color pc = p == null || fresh ? fill.get(id) : p.fill.get(id);
				Color c = fill.get(id);
				boolean changed = !fresh && p != null && p.sval.containsKey(id) && !p.sval.get(id).equals(sval.get(id));
				Color bgc = mixBg(pc, c, t);
				if (changed)
				{
					bgc = Theme.mix(bgc, CUR, (1 - t) * 0.5);
				}
				g.setColor(bgc);
				double rr = fresh ? r * (0.6 + 0.4 * t) : r;
				g.fill(new java.awt.geom.Ellipse2D.Double(a[0] - rr, a[1] - rr, 2 * rr, 2 * rr));
				g.setColor(mixEdge(pc, c, t));
				g.setStroke(new BasicStroke(2f));
				g.draw(new java.awt.geom.Ellipse2D.Double(a[0] - rr, a[1] - rr, 2 * rr, 2 * rr));
				g.setStroke(new BasicStroke(1));
				center(g, sval.get(id), a[0], a[1], (int) Math.min(15, r * 0.85), true, ink(c), 2 * rr - 3);
				String b = badge.get(id);
				if (b != null)
				{
					boolean newBadge = p == null || !b.equals(p.badge.get(id));
					g.setFont(Theme.font(11, true));
					FontMetrics m = g.getFontMetrics();
					double bw = m.stringWidth(b) + 10;
					Color bc = newBadge ? Theme.mix(Theme.TEXT, CUR, 0.5 + 0.5 * t) : CUR;
					box(g, a[0] + r * 0.55, a[1] - r - 13, bw, 16, 8, Theme.mix(Theme.BG, CUR, 0.22), bc, 1f);
					g.setColor(Theme.TEXT);
					g.drawString(b, (float) (a[0] + r * 0.55 + 5), (float) (a[1] - r - 1));
				}
				g.setComposite(old);
			}
			Map<Integer, Integer> level = new HashMap<>();
			for (Map.Entry<String, Integer> e : sptr.entrySet())
			{
				if (e.getValue() < 0 || !at.containsKey(e.getValue()))
				{
					continue;
				}
				double[] a = at.get(e.getValue());
				double px = a[0];
				double py = a[1];
				double al = 1;
				if (p != null && p.sptr.containsKey(e.getKey()))
				{
					Integer was = p.sptr.get(e.getKey());
					if (was >= 0 && at.containsKey(was) && play != null && play.containsKey(was))
					{
						int[] q = play.get(was);
						px = lerp(x + (q[0] + 0.5) * w / pcount, px, t);
						py = lerp(yy + pr + 4 + q[1] * GAP, py, t);
					}
				}
				else if (p != null)
				{
					al = t;
				}
				int lv = level.merge(e.getValue(), 1, Integer::sum) - 1;
				g.setFont(Theme.font(12, true));
				FontMetrics m = g.getFontMetrics();
				String s = e.getKey();
				Color c = ptrColor.getOrDefault(s, WIN);
				alpha(g, al);
				g.setColor(c);
				g.setStroke(new BasicStroke(2.4f));
				if (lv == 0)
				{
					g.draw(new java.awt.geom.Ellipse2D.Double(px - r - 4, py - r - 4, 2 * r + 8, 2 * r + 8));
				}
				g.setStroke(new BasicStroke(1));
				g.drawString(s, (float) (px - r - 6 - m.stringWidth(s)), (float) (py + 4 + lv * 14));
				g.setComposite(old);
			}
		}
	}

	// ==================================================================== linked list

	static final class LNode {
		final int id;
		int val;
		LNode next;
		double col;
		double row;

		LNode(int id, int val, double col, double row)
		{
			this.id = id;
			this.val = val;
			this.col = col;
			this.row = row;
		}
	}

	static final class ListViz extends Viz {
		private static int nextId = 1;
		final List<LNode> all = new ArrayList<>();
		final LinkedHashMap<String, LNode> ptr = new LinkedHashMap<>();
		final Map<String, Color> ptrColor = new LinkedHashMap<>();
		final Map<Integer, Color> fill = new HashMap<>();
		/** Where a pointer that is null gets drawn. */
		double nullCol = -1;
		double nullRow = 0;
		boolean showNull = true;
		// snapshot
		int[] sid = new int[0];
		String[] sval = new String[0];
		int[] snext = new int[0];
		double[] scol = new double[0];
		double[] srow = new double[0];
		final LinkedHashMap<String, Integer> sptr = new LinkedHashMap<>();

		ListViz(String name)
		{
			this.name = name;
		}

		LNode node(int val, double col, double row)
		{
			LNode n = new LNode(nextId++, val, col, row);
			all.add(n);
			return n;
		}

		/** Builds a chain in a row; returns the head (null for an empty list). */
		LNode chain(int[] vals, double row)
		{
			LNode head = null;
			LNode tail = null;
			for (int i = 0; i < vals.length; i++)
			{
				LNode n = node(vals[i], i, row);
				if (head == null)
				{
					head = n;
				}
				else
				{
					tail.next = n;
				}
				tail = n;
			}
			return head;
		}

		ListViz move(LNode n, double col, double row)
		{
			n.col = col;
			n.row = row;
			return this;
		}

		ListViz color(LNode n, Color c)
		{
			if (n != null)
			{
				fill.put(n.id, c);
			}
			return this;
		}

		ListViz clear()
		{
			fill.clear();
			return this;
		}

		ListViz ptr(String label, LNode n)
		{
			ptr.put(label, n);
			ptrColor(ptrColor, label);
			return this;
		}

		ListViz noPtr(String label)
		{
			ptr.remove(label);
			return this;
		}

		ListViz forget(LNode n)
		{
			all.remove(n);
			return this;
		}

		@Override
		Viz copy()
		{
			ListViz c = base(new ListViz(name));
			int n = all.size();
			c.sid = new int[n];
			c.sval = new String[n];
			c.snext = new int[n];
			c.scol = new double[n];
			c.srow = new double[n];
			for (int i = 0; i < n; i++)
			{
				LNode a = all.get(i);
				c.sid[i] = a.id;
				c.sval[i] = String.valueOf(a.val);
				c.snext[i] = a.next == null ? -1 : a.next.id;
				c.scol[i] = a.col;
				c.srow[i] = a.row;
			}
			for (Map.Entry<String, LNode> e : ptr.entrySet())
			{
				c.sptr.put(e.getKey(), e.getValue() == null ? -1 : e.getValue().id);
			}
			c.ptrColor.putAll(ptrColor);
			c.fill.putAll(fill);
			c.nullCol = nullCol;
			c.nullRow = nullRow;
			c.showNull = showNull;
			return c;
		}

		private int index(int id)
		{
			for (int i = 0; i < sid.length; i++)
			{
				if (sid[i] == id)
				{
					return i;
				}
			}
			return -1;
		}

		private double maxCol()
		{
			double m = nullCol;
			for (double c : scol)
			{
				m = Math.max(m, c);
			}
			return m;
		}

		private double minCol()
		{
			double m = nullCol >= -1 && sptr.containsValue(-1) ? Math.min(0, nullCol) : 0;
			for (double c : scol)
			{
				m = Math.min(m, c);
			}
			return m;
		}

		private int rowCount()
		{
			double m = nullRow;
			for (double r : srow)
			{
				m = Math.max(m, r);
			}
			return (int) Math.round(m) + 1;
		}

		private static final double BW = 46;
		private static final double BH = 34;
		private static final double ROW = 86;

		@Override
		int height(int w)
		{
			return (name.isEmpty() ? 0 : 20) + rowCount() * (int) ROW + 4;
		}

		@Override
		void paint(Graphics2D g, int x, int y, int w, int h, Viz prev, double t)
		{
			ListViz p = prev instanceof ListViz ? (ListViz) prev : null;
			int yy = y + head(g, this, x + 4, y);
			Composite old = g.getComposite();
			double lo = Math.min(minCol(), p == null ? 0 : p.minCol());
			double hi = Math.max(maxCol(), p == null ? 0 : p.maxCol());
			double span = hi - lo + 1;
			double colW = Math.min(84, (w - 20) / Math.max(1, span));
			double bw = Math.min(BW, colW - 14);
			double x0 = x + (w - span * colW) / 2.0 - lo * colW;
			int n = sid.length;
			double[] nx = new double[n];
			double[] ny = new double[n];
			for (int i = 0; i < n; i++)
			{
				double c = scol[i];
				double r = srow[i];
				int j = p == null ? -1 : p.index(sid[i]);
				if (j >= 0)
				{
					c = lerp(p.scol[j], c, t);
					r = lerp(p.srow[j], r, t);
				}
				nx[i] = x0 + (c + 0.5) * colW;
				ny[i] = yy + 22 + r * ROW + BH / 2;
			}
			if (n == 0 && sptr.isEmpty())
			{
				g.setFont(Theme.font(13, false));
				g.setColor(Theme.MUTED);
				g.drawString("(empty list: null)", x + 6, yy + 24);
			}
			// arrows
			for (int i = 0; i < n; i++)
			{
				int j = p == null ? -1 : p.index(sid[i]);
				boolean same = j >= 0 && p.snext[j] == snext[i];
				if (snext[i] >= 0)
				{
					int k = index(snext[i]);
					if (k < 0)
					{
						continue;
					}
					alpha(g, same || p == null ? 1 : t);
					link(g, nx[i], ny[i], nx[k], ny[k], bw, Theme.MUTED);
					g.setComposite(old);
				}
				else if (showNull)
				{
					alpha(g, same || p == null ? 1 : t);
					g.setFont(Theme.font(12, true));
					g.setColor(new Color(110, 122, 146));
					g.drawString("∅", (float) (nx[i] + bw / 2 + 4), (float) (ny[i] - 4));
					g.setComposite(old);
				}
				if (j >= 0 && !same && p.snext[j] >= 0)
				{
					// old link fading away
					int k = p.index(p.snext[j]);
					int kk = k < 0 ? -1 : index(p.sid[k]);
					if (kk >= 0)
					{
						alpha(g, 1 - t);
						link(g, nx[i], ny[i], nx[kk], ny[kk], bw, BAD);
						g.setComposite(old);
					}
				}
			}
			// nodes
			for (int i = 0; i < n; i++)
			{
				int j = p == null ? -1 : p.index(sid[i]);
				boolean fresh = p != null && j < 0;
				alpha(g, fresh ? t : 1);
				Color pc = j >= 0 ? p.fill.get(sid[i]) : fill.get(sid[i]);
				Color c = fill.get(sid[i]);
				box(g, nx[i] - bw / 2, ny[i] - BH / 2, bw, BH, 10, mixBg(pc, c, t), mixEdge(pc, c, t), 1.8f);
				center(g, sval[i], nx[i], ny[i], 15, true, ink(c), bw - 4);
				g.setComposite(old);
			}
			// pointers
			Map<String, Integer> level = new HashMap<>();
			for (Map.Entry<String, Integer> e : sptr.entrySet())
			{
				double px;
				double py;
				String spot;
				if (e.getValue() < 0)
				{
					px = x0 + (nullCol + 0.5) * colW;
					py = yy + 22 + nullRow * ROW + BH / 2;
					spot = "null";
				}
				else
				{
					int i = index(e.getValue());
					if (i < 0)
					{
						continue;
					}
					px = nx[i];
					py = ny[i];
					spot = "n" + e.getValue();
				}
				double a = 1;
				if (p != null && p.sptr.containsKey(e.getKey()))
				{
					int was = p.sptr.get(e.getKey());
					double qx;
					double qy;
					if (was < 0)
					{
						qx = x0 + (p.nullCol + 0.5) * colW;
						qy = yy + 22 + p.nullRow * ROW + BH / 2;
					}
					else
					{
						int k = index(was);
						if (k < 0)
						{
							qx = px;
							qy = py;
						}
						else
						{
							qx = nx[k];
							qy = ny[k];
						}
					}
					px = lerp(qx, px, t);
					py = lerp(qy, py, t);
				}
				else if (p != null)
				{
					a = t;
				}
				if (spot.equals("null"))
				{
					alpha(g, a * 0.9);
					g.setFont(Theme.font(12, true));
					g.setColor(new Color(110, 122, 146));
					FontMetrics m = g.getFontMetrics();
					g.drawString("null", (float) (px - m.stringWidth("null") / 2.0), (float) (py + 4));
					g.setComposite(old);
				}
				int lv = level.merge(spot, 1, Integer::sum) - 1;
				pointer(g, px, py + BH / 2 + 4 + lv * 20, e.getKey(), ptrColor.getOrDefault(e.getKey(), WIN), a);
			}
		}

		private static void link(Graphics2D g, double ax, double ay, double bx, double by, double bw, Color c)
		{
			if (Math.abs(ay - by) < 1 && bx > ax + bw * 0.6)
			{
				arrow(g, ax + bw / 2, ay, bx - bw / 2 - 1, by, c, 2f);
			}
			else if (Math.abs(ay - by) < 1)
			{
				// backwards or onto itself: an arc over the top
				double top = ay - BH / 2;
				double lift = 26 + Math.min(30, Math.abs(ax - bx) * 0.12);
				curve(g, ax, top, (ax + bx) / 2, top - lift, bx, top - 1, c, 2f, true);
			}
			else
			{
				double dx = bx - ax;
				double dy = by - ay;
				double len = Math.max(1, Math.hypot(dx, dy));
				double sx = ax + dx / len * (BH / 2 + 4);
				double sy = ay + dy / len * (BH / 2);
				double ex = bx - dx / len * (BH / 2 + 4);
				double ey = by - dy / len * (BH / 2 + 1);
				arrow(g, sx, sy, ex, ey, c, 2f);
			}
		}
	}

	// ==================================================================== call stack + recursion tree

	static final class CallsViz extends Viz {
		static final int ACTIVE = 0;
		static final int DONE = 1;
		static final int MEMO = 2;
		static final int PRUNED = 3;

		static final class CNode {
			final int id;
			final String label;
			final int parent;
			int state;
			String ret;

			CNode(int id, String label, int parent)
			{
				this.id = id;
				this.label = label;
				this.parent = parent;
			}

			CNode copy()
			{
				CNode c = new CNode(id, label, parent);
				c.state = state;
				c.ret = ret;
				return c;
			}
		}

		final List<CNode> nodes = new ArrayList<>();
		final List<Integer> stack = new ArrayList<>();
		boolean tree = true;
		static final int TREE_MAX = 64;

		CallsViz(String name)
		{
			this.name = name;
		}

		@Override
		Viz copy()
		{
			CallsViz c = base(new CallsViz(name));
			for (CNode n : nodes)
			{
				c.nodes.add(n.copy());
			}
			c.stack.addAll(stack);
			c.tree = tree;
			return c;
		}

		private boolean drawTree()
		{
			return tree && nodes.size() <= TREE_MAX && !nodes.isEmpty();
		}

		private int depthOf(CNode n, Map<Integer, CNode> byId)
		{
			int d = 0;
			while (n.parent >= 0)
			{
				n = byId.get(n.parent);
				d++;
			}
			return d;
		}

		@Override
		int height(int w)
		{
			int stackH = 20 + Math.max(1, Math.min(stack.size(), 10)) * 26 + 24;
			int treeH = 0;
			if (drawTree())
			{
				Map<Integer, CNode> byId = new HashMap<>();
				int maxD = 0;
				for (CNode n : nodes)
				{
					byId.put(n.id, n);
				}
				for (CNode n : nodes)
				{
					maxD = Math.max(maxD, depthOf(n, byId));
				}
				treeH = 20 + (maxD + 1) * 44 + 10;
			}
			return Math.max(stackH, treeH);
		}

		/** id -> {x in leaf units, depth} */
		private Map<Integer, double[]> layout()
		{
			Map<Integer, List<CNode>> kids = new HashMap<>();
			List<CNode> roots = new ArrayList<>();
			for (CNode n : nodes)
			{
				if (n.parent < 0)
				{
					roots.add(n);
				}
				else
				{
					kids.computeIfAbsent(n.parent, k -> new ArrayList<>()).add(n);
				}
			}
			Map<Integer, double[]> out = new HashMap<>();
			double[] leaf = { 0 };
			for (CNode r : roots)
			{
				place(r, 0, kids, out, leaf);
			}
			out.put(-99, new double[] { leaf[0], 0 });
			return out;
		}

		private double place(CNode n, int d, Map<Integer, List<CNode>> kids, Map<Integer, double[]> out, double[] leaf)
		{
			List<CNode> ks = kids.get(n.id);
			double x;
			if (ks == null || ks.isEmpty())
			{
				x = leaf[0]++;
			}
			else
			{
				double first = 0;
				double last = 0;
				for (int i = 0; i < ks.size(); i++)
				{
					double cx = place(ks.get(i), d + 1, kids, out, leaf);
					if (i == 0)
					{
						first = cx;
					}
					last = cx;
				}
				x = (first + last) / 2;
			}
			out.put(n.id, new double[] { x, d });
			return x;
		}

		private static Color stateColor(int s)
		{
			switch (s)
			{
			case ACTIVE:
				return CUR;
			case MEMO:
				return ALT;
			case PRUNED:
				return BAD;
			default:
				return OK;
			}
		}

		@Override
		void paint(Graphics2D g, int x, int y, int w, int h, Viz prev, double t)
		{
			CallsViz p = prev instanceof CallsViz ? (CallsViz) prev : null;
			Composite old = g.getComposite();
			Map<Integer, CNode> byId = new HashMap<>();
			for (CNode n : nodes)
			{
				byId.put(n.id, n);
			}
			// call stack on the left
			int sw = Math.min(210, w / 3);
			g.setFont(Theme.font(13, true));
			g.setColor(Theme.MUTED);
			g.drawString("call stack", x + 4, y + 13);
			int shown = Math.min(stack.size(), 10);
			for (int i = 0; i < shown; i++)
			{
				int idx = stack.size() - 1 - i;
				CNode n = byId.get(stack.get(idx));
				boolean fresh = p == null || p.stack.size() <= idx || !p.stack.get(idx).equals(stack.get(idx));
				alpha(g, fresh && p != null ? t : 1);
				double by = y + 20 + i * 26 + (fresh && p != null ? -8 * (1 - t) : 0);
				box(g, x + 4, by, sw - 8, 22, 8, i == 0 ? Theme.mix(Theme.CARD2, CUR, 0.3) : Theme.CARD2, i == 0 ? CUR : Theme.LINE, i == 0 ? 2f : 1.2f);
				g.setFont(Theme.mono(12));
				g.setColor(Theme.TEXT);
				String s = n == null ? "?" : n.label;
				FontMetrics m = g.getFontMetrics();
				if (m.stringWidth(s) > sw - 20)
				{
					s = clip(s, (sw - 20) / Math.max(1, m.charWidth('m')));
				}
				g.drawString(s, x + 12, (float) by + 15);
				g.setComposite(old);
			}
			if (stack.isEmpty())
			{
				g.setFont(Theme.font(12, false));
				g.setColor(Theme.MUTED);
				g.drawString("(empty)", x + 8, y + 36);
			}
			if (stack.size() > 10)
			{
				g.setFont(Theme.font(11, false));
				g.setColor(Theme.MUTED);
				g.drawString("+" + (stack.size() - 10) + " deeper calls", x + 8, y + 20 + 10 * 26 + 12);
			}
			if (!tree)
			{
				return;
			}
			int tx = x + sw + 10;
			int tw = w - sw - 14;
			g.setFont(Theme.font(13, true));
			g.setColor(Theme.MUTED);
			g.drawString("recursion tree", tx, y + 13);
			if (!drawTree())
			{
				if (nodes.size() > TREE_MAX)
				{
					g.setFont(Theme.font(12, false));
					g.drawString(nodes.size() + " calls so far: too many to draw. Try a smaller input.", tx, y + 36);
				}
				return;
			}
			Map<Integer, double[]> lay = layout();
			Map<Integer, double[]> play = p == null || !p.drawTree() ? null : p.layout();
			double leaves = Math.max(1, lay.get(-99)[0]);
			double pleaves = play == null ? leaves : Math.max(1, play.get(-99)[0]);
			double unit = tw / leaves;
			double punit = tw / pleaves;
			Map<Integer, double[]> at = new HashMap<>();
			for (CNode n : nodes)
			{
				double[] l = lay.get(n.id);
				double nx = tx + (l[0] + 0.5) * unit;
				double ny = y + 30 + l[1] * 44;
				if (play != null && play.containsKey(n.id))
				{
					double[] q = play.get(n.id);
					nx = lerp(tx + (q[0] + 0.5) * punit, nx, t);
				}
				at.put(n.id, new double[] { nx, ny });
			}
			for (CNode n : nodes)
			{
				if (n.parent >= 0 && at.containsKey(n.parent))
				{
					double[] a = at.get(n.parent);
					double[] b = at.get(n.id);
					g.setColor(Theme.LINE);
					g.setStroke(new BasicStroke(1.6f));
					g.draw(new java.awt.geom.Line2D.Double(a[0], a[1] + 10, b[0], b[1] - 10));
					g.setStroke(new BasicStroke(1));
				}
			}
			Map<Integer, CNode> pById = new HashMap<>();
			if (p != null)
			{
				for (CNode n : p.nodes)
				{
					pById.put(n.id, n);
				}
			}
			for (CNode n : nodes)
			{
				double[] a = at.get(n.id);
				CNode pn = pById.get(n.id);
				boolean fresh = p != null && pn == null;
				alpha(g, fresh ? t : 1);
				Color c = stateColor(n.state);
				Color pc = pn == null ? c : stateColor(pn.state);
				Color col = Theme.mix(pc, c, t);
				boolean onStack = stack.contains(n.id);
				String s = n.ret != null && n.state != ACTIVE ? n.label + " = " + n.ret : n.label;
				Font f = Theme.mono(11);
				FontMetrics m = g.getFontMetrics(f);
				double bw = Math.min(m.stringWidth(s) + 10, Math.max(16, unit - 3));
				if (unit < 22)
				{
					g.setColor(col);
					g.fill(new java.awt.geom.Ellipse2D.Double(a[0] - 5, a[1] - 5, 10, 10));
				}
				else
				{
					box(g, a[0] - bw / 2, a[1] - 10, bw, 20, 8, Theme.mix(Theme.CARD2, col, onStack ? 0.35 : 0.2), col, onStack ? 2f : 1.2f);
					g.setFont(f);
					g.setColor(Theme.TEXT);
					String shown2 = s;
					if (m.stringWidth(shown2) > bw - 8)
					{
						shown2 = clip(shown2, (int) Math.max(1, (bw - 8) / Math.max(1, m.charWidth('m'))));
					}
					g.drawString(shown2, (float) (a[0] - m.stringWidth(shown2) / 2.0), (float) (a[1] + 4));
				}
				g.setComposite(old);
			}
		}
	}
	// ==================================================================== bar chart

	static final class BarsViz extends Viz {
		int[] vals;
		Color[] fill;
		final LinkedHashMap<String, Integer> ptr = new LinkedHashMap<>();
		final Map<String, Color> ptrColor = new LinkedHashMap<>();
		/** Water (or any area) between lo and hi up to level; null = none. */
		int[] water;
		Color waterColor = SEEN;
		/** A labeled horizontal line at a value; null = none. */
		Integer line;
		String lineLabel = "";
		int chartH = 170;

		BarsViz(String name, int[] vals)
		{
			this.name = name;
			this.vals = vals.clone();
			this.fill = new Color[vals.length];
		}

		BarsViz color(int i, Color c)
		{
			if (i >= 0 && i < fill.length)
			{
				fill[i] = c;
			}
			return this;
		}

		BarsViz clear()
		{
			Arrays.fill(fill, null);
			return this;
		}

		BarsViz ptr(String label, int i)
		{
			ptr.put(label, i);
			ptrColor(ptrColor, label);
			return this;
		}

		BarsViz noPtr(String label)
		{
			ptr.remove(label);
			return this;
		}

		BarsViz water(int lo, int hi, int level, Color c)
		{
			water = new int[] { lo, hi, level };
			waterColor = c;
			return this;
		}

		BarsViz line(Integer level, String label)
		{
			line = level;
			lineLabel = label;
			return this;
		}

		@Override
		Viz copy()
		{
			BarsViz c = base(new BarsViz(name, vals));
			c.fill = fill.clone();
			c.ptr.putAll(ptr);
			c.ptrColor.putAll(ptrColor);
			c.water = water == null ? null : water.clone();
			c.waterColor = waterColor;
			c.line = line;
			c.lineLabel = lineLabel;
			c.chartH = chartH;
			return c;
		}

		double cs(int w)
		{
			return Math.max(14, Math.min(58, (w - 12) / (double) Math.max(1, vals.length)));
		}

		private int ptrRows()
		{
			Map<Integer, Integer> count = new HashMap<>();
			int rows = 0;
			for (int i : ptr.values())
			{
				rows = Math.max(rows, count.merge(i, 1, Integer::sum));
			}
			return rows;
		}

		@Override
		int height(int w)
		{
			return (name.isEmpty() ? 0 : 20) + chartH + 32 + ptrRows() * 22;
		}

		@Override
		void paint(Graphics2D g, int x, int y, int w, int h, Viz prev, double t)
		{
			BarsViz p = prev instanceof BarsViz ? (BarsViz) prev : null;
			int n = vals.length;
			double cs = cs(w);
			double x0 = x + (w - n * cs) / 2.0;
			int yy = y + head(g, this, (int) x0, y);
			int max = 1;
			int min = 0;
			for (int v : vals)
			{
				max = Math.max(max, v);
				min = Math.min(min, v);
			}
			double unit = chartH / (double) (max - min);
			double base = yy + 14 + max * unit;
			Composite old = g.getComposite();
			if (water != null)
			{
				double lo = water[0];
				double hi = water[1];
				double lv = water[2];
				double a = 1;
				if (p != null && p.water != null)
				{
					lo = lerp(p.water[0], lo, t);
					hi = lerp(p.water[1], hi, t);
					lv = lerp(p.water[2], lv, t);
				}
				else if (p != null)
				{
					a = t;
				}
				alpha(g, a * 0.55);
				g.setColor(waterColor);
				double wx = x0 + (lo + 0.5) * cs;
				double ww = (hi - lo) * cs;
				g.fill(new java.awt.geom.Rectangle2D.Double(wx, base - lv * unit, ww, lv * unit));
				g.setComposite(old);
			}
			for (int i = 0; i < n; i++)
			{
				Color pf = p == null || i >= p.fill.length ? fill[i] : p.fill[i];
				double bh = Math.abs(vals[i]) * unit;
				double by = vals[i] >= 0 ? base - bh : base;
				Color bc = Theme.mix(edge(pf == null ? SEEN : pf), edge(fill[i] == null ? SEEN : fill[i]), t);
				if (fill[i] == null && (pf == null || t > 0.99))
				{
					bc = new Color(70, 92, 130);
				}
				if (fill[i] == DIM)
				{
					bc = new Color(40, 50, 68);
				}
				box(g, x0 + i * cs + cs * 0.14, by, cs * 0.72, Math.max(2, bh), 6, bc, null, 1);
				center(g, String.valueOf(vals[i]), x0 + (i + 0.5) * cs, (vals[i] >= 0 ? by - 9 : by + bh + 10), 12, true, Theme.TEXT, cs);
				center(g, String.valueOf(i), x0 + (i + 0.5) * cs, base + (min < 0 ? -min * unit : 0) + 12, 10, false, Theme.MUTED, cs);
			}
			g.setColor(Theme.LINE);
			g.fillRect((int) x0, (int) base, (int) (n * cs), 1);
			if (line != null)
			{
				double ly = base - line * unit;
				if (p != null && p.line != null)
				{
					ly = lerp(base - p.line * unit, ly, t);
				}
				g.setColor(CUR);
				g.setStroke(new BasicStroke(1.6f, BasicStroke.CAP_BUTT, BasicStroke.JOIN_MITER, 10f, new float[] { 6, 5 }, 0));
				g.draw(new java.awt.geom.Line2D.Double(x0 - 6, ly, x0 + n * cs + 6, ly));
				g.setStroke(new BasicStroke(1));
				g.setFont(Theme.font(11, true));
				g.drawString(lineLabel, (float) (x0 + n * cs + 10), (float) ly + 4);
			}
			double py = base + (min < 0 ? -min * unit : 0) + 20;
			Map<Integer, Integer> level = new HashMap<>();
			for (Map.Entry<String, Integer> e : ptr.entrySet())
			{
				int idx = e.getValue();
				int lv = level.merge(idx, 1, Integer::sum) - 1;
				double px = x0 + (idx + 0.5) * cs;
				double a = 1;
				if (p != null && p.ptr.containsKey(e.getKey()))
				{
					px = lerp(x0 + (p.ptr.get(e.getKey()) + 0.5) * cs, px, t);
				}
				else if (p != null)
				{
					a = t;
				}
				pointer(g, px, py + lv * 22, e.getKey(), ptrColor.getOrDefault(e.getKey(), WIN), a);
			}
		}
	}
	// ==================================================================== n-ary tree (tries)

	static final class NTreeViz extends Viz {
		static final class N {
			final int id;
			final String label;
			final int parent;
			boolean end;

			N(int id, String label, int parent)
			{
				this.id = id;
				this.label = label;
				this.parent = parent;
			}
		}

		final List<N> nodes = new ArrayList<>();
		final Map<Integer, Color> fill = new HashMap<>();
		final LinkedHashMap<String, Integer> ptr = new LinkedHashMap<>();
		final Map<String, Color> ptrColor = new LinkedHashMap<>();

		NTreeViz(String name, String rootLabel)
		{
			this.name = name;
			nodes.add(new N(0, rootLabel, -1));
		}

		int add(int parent, String label)
		{
			N n = new N(nodes.size(), label, parent);
			nodes.add(n);
			return n.id;
		}

		NTreeViz end(int id, boolean on)
		{
			nodes.get(id).end = on;
			return this;
		}

		NTreeViz color(int id, Color c)
		{
			fill.put(id, c);
			return this;
		}

		NTreeViz clear()
		{
			fill.clear();
			return this;
		}

		NTreeViz ptr(String label, int id)
		{
			ptr.put(label, id);
			ptrColor(ptrColor, label);
			return this;
		}

		NTreeViz noPtr(String label)
		{
			ptr.remove(label);
			return this;
		}

		@Override
		Viz copy()
		{
			NTreeViz c = base(new NTreeViz(name, nodes.get(0).label));
			c.nodes.clear();
			for (N n : nodes)
			{
				N k = new N(n.id, n.label, n.parent);
				k.end = n.end;
				c.nodes.add(k);
			}
			c.fill.putAll(fill);
			c.ptr.putAll(ptr);
			c.ptrColor.putAll(ptrColor);
			return c;
		}

		private int depth(N n)
		{
			int d = 0;
			while (n.parent >= 0)
			{
				n = nodes.get(n.parent);
				d++;
			}
			return d;
		}

		@Override
		int height(int w)
		{
			int m = 0;
			for (N n : nodes)
			{
				m = Math.max(m, depth(n));
			}
			return (name.isEmpty() ? 0 : 20) + (m + 1) * 50 + 22;
		}

		/** id -> {x in leaf units, depth}; plus -1 -> {leaf count}. */
		private Map<Integer, double[]> layout()
		{
			Map<Integer, List<N>> kids = new HashMap<>();
			for (N n : nodes)
			{
				if (n.parent >= 0)
				{
					kids.computeIfAbsent(n.parent, k -> new ArrayList<>()).add(n);
				}
			}
			for (List<N> l : kids.values())
			{
				l.sort((a, b) -> a.label.compareTo(b.label));
			}
			Map<Integer, double[]> out = new HashMap<>();
			double[] leaf = { 0 };
			place(nodes.get(0), 0, kids, out, leaf);
			out.put(-1, new double[] { leaf[0] });
			return out;
		}

		private double place(N n, int d, Map<Integer, List<N>> kids, Map<Integer, double[]> out, double[] leaf)
		{
			List<N> ks = kids.get(n.id);
			double x;
			if (ks == null)
			{
				x = leaf[0]++;
			}
			else
			{
				double first = 0;
				double last = 0;
				for (int i = 0; i < ks.size(); i++)
				{
					double cx = place(ks.get(i), d + 1, kids, out, leaf);
					if (i == 0)
					{
						first = cx;
					}
					last = cx;
				}
				x = (first + last) / 2;
			}
			out.put(n.id, new double[] { x, d });
			return x;
		}

		@Override
		void paint(Graphics2D g, int x, int y, int w, int h, Viz prev, double t)
		{
			NTreeViz p = prev instanceof NTreeViz ? (NTreeViz) prev : null;
			int yy = y + head(g, this, x + 4, y);
			Composite old = g.getComposite();
			Map<Integer, double[]> lay = layout();
			Map<Integer, double[]> play = p == null ? null : p.layout();
			double unit = w / Math.max(1, lay.get(-1)[0]);
			double punit = play == null ? unit : w / Math.max(1, play.get(-1)[0]);
			double r = Math.max(9, Math.min(16, unit * 0.38));
			Map<Integer, double[]> at = new HashMap<>();
			for (N n : nodes)
			{
				double[] l = lay.get(n.id);
				double nx = x + (l[0] + 0.5) * unit;
				double ny = yy + r + 4 + l[1] * 50;
				if (play != null && play.containsKey(n.id))
				{
					nx = lerp(x + (play.get(n.id)[0] + 0.5) * punit, nx, t);
				}
				at.put(n.id, new double[] { nx, ny });
			}
			for (N n : nodes)
			{
				if (n.parent >= 0)
				{
					double[] a = at.get(n.parent);
					double[] b = at.get(n.id);
					boolean fresh = p != null && n.id >= p.nodes.size();
					alpha(g, fresh ? t : 1);
					g.setColor(fill.get(n.id) != null && fill.get(n.id) != DIM ? edge(fill.get(n.id)) : Theme.LINE);
					g.setStroke(new BasicStroke(1.8f));
					g.draw(new java.awt.geom.Line2D.Double(a[0], a[1] + r, b[0], b[1] - r));
					g.setStroke(new BasicStroke(1));
					g.setComposite(old);
				}
			}
			for (N n : nodes)
			{
				double[] a = at.get(n.id);
				boolean fresh = p != null && n.id >= p.nodes.size();
				alpha(g, fresh ? t : 1);
				Color pc = p == null || fresh ? fill.get(n.id) : p.fill.get(n.id);
				Color c = fill.get(n.id);
				double rr = fresh ? r * (0.5 + 0.5 * t) : r;
				g.setColor(mixBg(pc, c, t));
				g.fill(new java.awt.geom.Ellipse2D.Double(a[0] - rr, a[1] - rr, 2 * rr, 2 * rr));
				g.setColor(mixEdge(pc, c, t));
				g.setStroke(new BasicStroke(1.8f));
				g.draw(new java.awt.geom.Ellipse2D.Double(a[0] - rr, a[1] - rr, 2 * rr, 2 * rr));
				if (n.end)
				{
					g.setColor(CUR);
					g.setStroke(new BasicStroke(2f));
					g.draw(new java.awt.geom.Ellipse2D.Double(a[0] - rr - 3.5, a[1] - rr - 3.5, 2 * rr + 7, 2 * rr + 7));
				}
				g.setStroke(new BasicStroke(1));
				center(g, n.label, a[0], a[1], (int) Math.min(14, r), true, ink(c), 2 * rr - 2);
				g.setComposite(old);
			}
			for (Map.Entry<String, Integer> e : ptr.entrySet())
			{
				double[] a = at.get(e.getValue());
				if (a == null)
				{
					continue;
				}
				double px = a[0];
				double py = a[1];
				double al = 1;
				if (p != null && p.ptr.containsKey(e.getKey()) && at.containsKey(p.ptr.get(e.getKey())))
				{
					double[] b = at.get(p.ptr.get(e.getKey()));
					px = lerp(b[0], px, t);
					py = lerp(b[1], py, t);
				}
				else if (p != null)
				{
					al = t;
				}
				Color pcol = ptrColor.getOrDefault(e.getKey(), WIN);
				Composite pold = g.getComposite();
				alpha(g, al);
				g.setColor(pcol);
				g.setStroke(new BasicStroke(2.4f));
				g.draw(new java.awt.geom.Ellipse2D.Double(px - r - 5, py - r - 5, 2 * r + 10, 2 * r + 10));
				g.setStroke(new BasicStroke(1));
				g.setFont(Theme.font(12, true));
				g.drawString(e.getKey(), (float) (px - r - 10 - g.getFontMetrics().stringWidth(e.getKey())), (float) (py + 4));
				g.setComposite(pold);
			}
		}
	}

	// ==================================================================== intervals on a timeline

	static final class TimelineViz extends Viz {
		static final class Item {
			final int id;
			int lo;
			int hi;
			int row;
			Color fill;

			Item(int id, int lo, int hi, int row)
			{
				this.id = id;
				this.lo = lo;
				this.hi = hi;
				this.row = row;
			}
		}

		private static int nextItem = 1;
		final List<Item> items = new ArrayList<>();
		Integer marker;
		String markerLabel = "";
		int min;
		int max;

		TimelineViz(String name, int min, int max)
		{
			this.name = name;
			this.min = min;
			this.max = Math.max(min + 1, max);
		}

		Item add(int lo, int hi, int row)
		{
			Item it = new Item(nextItem++, lo, hi, row);
			items.add(it);
			return it;
		}

		TimelineViz color(Item it, Color c)
		{
			it.fill = c;
			return this;
		}

		TimelineViz clear()
		{
			for (Item it : items)
			{
				it.fill = null;
			}
			return this;
		}

		TimelineViz marker(Integer at, String label)
		{
			marker = at;
			markerLabel = label;
			return this;
		}

		@Override
		Viz copy()
		{
			TimelineViz c = base(new TimelineViz(name, min, max));
			for (Item it : items)
			{
				Item k = new Item(it.id, it.lo, it.hi, it.row);
				k.fill = it.fill;
				c.items.add(k);
			}
			c.marker = marker;
			c.markerLabel = markerLabel;
			return c;
		}

		private int rows()
		{
			int r = 0;
			for (Item it : items)
			{
				r = Math.max(r, it.row + 1);
			}
			return Math.max(1, r);
		}

		@Override
		int height(int w)
		{
			return (name.isEmpty() ? 0 : 20) + rows() * 32 + 40;
		}

		@Override
		void paint(Graphics2D g, int x, int y, int w, int h, Viz prev, double t)
		{
			TimelineViz p = prev instanceof TimelineViz ? (TimelineViz) prev : null;
			int yy = y + head(g, this, x + 4, y);
			Composite old = g.getComposite();
			double x0 = x + 20;
			double span = w - 40;
			double unit = span / (max - min);
			int rows = rows();
			double axisY = yy + rows * 32 + 10;
			g.setColor(Theme.LINE);
			g.fillRect((int) x0, (int) axisY, (int) span, 1);
			int step = Math.max(1, (int) Math.ceil((max - min) / 12.0));
			g.setFont(Theme.font(10, false));
			for (int v = min; v <= max; v += step)
			{
				double vx = x0 + (v - min) * unit;
				g.setColor(new Color(40, 54, 78));
				g.drawLine((int) vx, yy, (int) vx, (int) axisY);
				center(g, String.valueOf(v), vx, axisY + 12, 10, false, Theme.MUTED, 40);
			}
			Map<Integer, Item> before = new HashMap<>();
			if (p != null)
			{
				for (Item it : p.items)
				{
					before.put(it.id, it);
				}
			}
			for (Item it : items)
			{
				double lo = it.lo;
				double hi = it.hi;
				double row = it.row;
				Color pc = it.fill;
				Item b = before.get(it.id);
				double a = 1;
				if (b != null)
				{
					lo = lerp(b.lo, lo, t);
					hi = lerp(b.hi, hi, t);
					row = lerp(b.row, row, t);
					pc = b.fill;
				}
				else if (p != null)
				{
					a = t;
				}
				alpha(g, a);
				double bx = x0 + (lo - min) * unit;
				double bw = Math.max(6, (hi - lo) * unit);
				double by = yy + row * 32 + 4;
				box(g, bx, by, bw, 24, 10, mixBg(pc, it.fill, t), mixEdge(pc, it.fill, t), 1.6f);
				center(g, "[" + it.lo + ", " + it.hi + "]", bx + bw / 2, by + 12, 12, true, ink(it.fill), Math.max(30, bw + 30));
				g.setComposite(old);
			}
			if (marker != null)
			{
				double mx = x0 + (marker - min) * unit;
				if (p != null && p.marker != null)
				{
					mx = lerp(x0 + (p.marker - min) * unit, mx, t);
				}
				g.setColor(CUR);
				g.setStroke(new BasicStroke(2f, BasicStroke.CAP_BUTT, BasicStroke.JOIN_MITER, 10f, new float[] { 5, 4 }, 0));
				g.draw(new java.awt.geom.Line2D.Double(mx, yy - 2, mx, axisY));
				g.setStroke(new BasicStroke(1));
				g.setFont(Theme.font(11, true));
				g.drawString(markerLabel, (float) mx + 4, (float) yy + 8);
			}
		}
	}
}
