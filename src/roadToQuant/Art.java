package roadToQuant;

import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Font;
import java.awt.Graphics2D;
import java.awt.geom.Line2D;
import java.awt.geom.Path2D;
import java.util.ArrayList;
import java.util.List;
import java.util.function.DoubleUnaryOperator;

/**
 * An illustration for a lesson that builds up in steps ("beats"). Each beat has a caption (read aloud) and adds things
 * to the picture that animate in; earlier beats stay drawn. Pictures are drawn in a fixed design space {@link #W} wide
 * and {@link #height} tall, then scaled to fit.
 *
 * Painters get p (0 to 1: how far along their own entrance is) plus the current beat and its progress t, so things can
 * also move between beats ({@link #at}).
 */
final class Art {

	/** Width of the design space. */
	static final int W = 840;

	interface Painter {
		void paint(Graphics2D g, double p, int beat, double t);
	}

	/** Something drawn from beat {@code from} on (and up to {@code until}, exclusive). */
	static final class El {
		final int from;
		int until = Integer.MAX_VALUE;
		final Painter painter;

		El(int from, Painter painter)
		{
			this.from = from;
			this.painter = painter;
		}
	}

	final int height;
	final List<String> captions = new ArrayList<>();
	final List<El> els = new ArrayList<>();

	Art(int height)
	{
		this.height = height;
	}

	/** Starts the next beat, with its caption. */
	Art beat(String caption)
	{
		captions.add(caption);
		return this;
	}

	int beats()
	{
		return Math.max(1, captions.size());
	}

	private int cur()
	{
		return Math.max(0, captions.size() - 1);
	}

	/** Adds something that appears in the current beat. */
	Art add(Painter p)
	{
		els.add(new El(cur(), p));
		return this;
	}

	/** Adds something that appears now and goes away when the next beat starts. */
	Art only(Painter p)
	{
		El e = new El(cur(), p);
		e.until = cur() + 1;
		els.add(e);
		return this;
	}

	/** Adds something that appears now and stays until beat {@code until}. */
	Art until(int until, Painter p)
	{
		El e = new El(cur(), p);
		e.until = until;
		els.add(e);
		return this;
	}

	/** Shorthand for a painter that only needs its own progress. */
	interface Simple {
		void paint(Graphics2D g, double p);
	}

	Art add(Simple s)
	{
		return add((g, p, b, t) -> s.paint(g, p));
	}

	Art only(Simple s)
	{
		return only((g, p, b, t) -> s.paint(g, p));
	}

	Art until(int until, Simple s)
	{
		return until(until, (g, p, b, t) -> s.paint(g, p));
	}

	void paint(Graphics2D g, int beat, double t)
	{
		for (El e : els)
		{
			if (beat < e.from || beat >= e.until)
			{
				continue;
			}
			double p = beat > e.from ? 1 : t;
			Graphics2D g2 = (Graphics2D) g.create();
			e.painter.paint(g2, p, beat, t);
			g2.dispose();
		}
	}

	// ------------------------------------------------------------------ motion between beats

	/** A value that has one setting per beat and glides from the last beat's to this beat's as t goes 0 → 1. */
	static double at(double[] perBeat, int beat, double t)
	{
		int b = Math.min(beat, perBeat.length - 1);
		double now = perBeat[b];
		double was = b > 0 ? perBeat[b - 1] : now;
		return was + (now - was) * ease(t);
	}

	static double ease(double t)
	{
		t = Math.max(0, Math.min(1, t));
		return t < 0.5 ? 4 * t * t * t : 1 - Math.pow(-2 * t + 2, 3) / 2;
	}

	/** Fades the graphics in with p (0 invisible, 1 solid). */
	static void fade(Graphics2D g, double p)
	{
		float a = (float) Math.max(0, Math.min(1, p));
		g.setComposite(java.awt.AlphaComposite.getInstance(java.awt.AlphaComposite.SRC_OVER, a));
	}

	// ------------------------------------------------------------------ colors

	static final Color TEAL = new Color(73, 198, 182);
	static final Color BLUE = new Color(96, 165, 250);
	static final Color ORANGE = new Color(251, 146, 60);
	static final Color GREEN = new Color(74, 222, 128);
	static final Color PINK = new Color(244, 114, 182);
	static final Color PURPLE = new Color(167, 139, 250);
	static final Color GOLD = new Color(250, 204, 21);
	static final Color RED = new Color(248, 113, 113);
	static final Color INK = new Color(226, 232, 240);
	static final Color DIM = new Color(148, 163, 184);
	static final Color FAINT = new Color(71, 85, 105);
	static final Color PANEL = new Color(30, 41, 59);

	static Color alpha(Color c, double a)
	{
		return new Color(c.getRed(), c.getGreen(), c.getBlue(), (int) Math.max(0, Math.min(255, a * 255)));
	}

	// ------------------------------------------------------------------ text

	/** Math text centered (align 0), left (-1) or right (1) at x, vertically centered on y. */
	static void text(Graphics2D g, String s, double x, double y, float size, Color c, int align)
	{
		MathText.Para p = MathText.layout(s, size, c, 2000);
		double w = p.width;
		double left = align == 0 ? x - w / 2 : align < 0 ? x : x - w;
		p.draw(g, (float) left, (float) (y - p.height / 2));
	}

	static void text(Graphics2D g, String s, double x, double y, float size, Color c)
	{
		text(g, s, x, y, size, c, 0);
	}

	/** Plain (non-math) label, quick to draw. */
	static void label(Graphics2D g, String s, double x, double y, float size, Color c, boolean bold, int align)
	{
		Font f = Theme.font(Math.round(size), bold).deriveFont(size);
		g.setFont(f);
		g.setColor(c);
		java.awt.FontMetrics fm = g.getFontMetrics();
		int w = fm.stringWidth(s);
		double left = align == 0 ? x - w / 2.0 : align < 0 ? x : x - w;
		g.drawString(s, (float) left, (float) (y + fm.getAscent() / 2.0 - 2));
	}

	// ------------------------------------------------------------------ shapes

	static void stroke(Graphics2D g, float w)
	{
		g.setStroke(new BasicStroke(w, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
	}

	static void dashed(Graphics2D g, float w)
	{
		g.setStroke(new BasicStroke(w, BasicStroke.CAP_BUTT, BasicStroke.JOIN_ROUND, 1f, new float[] { 6f, 5f }, 0f));
	}

	static void line(Graphics2D g, double x1, double y1, double x2, double y2, Color c, float w)
	{
		g.setColor(c);
		stroke(g, w);
		g.draw(new Line2D.Double(x1, y1, x2, y2));
	}

	/** A line drawn from its start to fraction p of the way. */
	static void grow(Graphics2D g, double x1, double y1, double x2, double y2, double p, Color c, float w)
	{
		line(g, x1, y1, x1 + (x2 - x1) * p, y1 + (y2 - y1) * p, c, w);
	}

	static void arrow(Graphics2D g, double x1, double y1, double x2, double y2, Color c, float w)
	{
		line(g, x1, y1, x2, y2, c, w);
		double a = Math.atan2(y2 - y1, x2 - x1);
		double h = 8 + w * 2;
		Path2D.Double head = new Path2D.Double();
		head.moveTo(x2, y2);
		head.lineTo(x2 - h * Math.cos(a - 0.42), y2 - h * Math.sin(a - 0.42));
		head.lineTo(x2 - h * Math.cos(a + 0.42), y2 - h * Math.sin(a + 0.42));
		head.closePath();
		g.fill(head);
	}

	/** An arrow that grows from its tail with p. */
	static void arrowGrow(Graphics2D g, double x1, double y1, double x2, double y2, double p, Color c, float w)
	{
		if (p <= 0.02)
		{
			return;
		}
		arrow(g, x1, y1, x1 + (x2 - x1) * p, y1 + (y2 - y1) * p, c, w);
	}

	static void dot(Graphics2D g, double x, double y, double r, Color c)
	{
		g.setColor(c);
		g.fill(new java.awt.geom.Ellipse2D.Double(x - r, y - r, 2 * r, 2 * r));
	}

	static void ring(Graphics2D g, double x, double y, double r, Color c, float w)
	{
		g.setColor(c);
		stroke(g, w);
		g.draw(new java.awt.geom.Ellipse2D.Double(x - r, y - r, 2 * r, 2 * r));
	}

	static void box(Graphics2D g, double x, double y, double w, double h, Color fill, Color edge)
	{
		java.awt.geom.RoundRectangle2D.Double r = new java.awt.geom.RoundRectangle2D.Double(x, y, w, h, 10, 10);
		if (fill != null)
		{
			g.setColor(fill);
			g.fill(r);
		}
		if (edge != null)
		{
			g.setColor(edge);
			stroke(g, 1.6f);
			g.draw(r);
		}
	}

	/** A cell with text in it (arrays, tables, grids). */
	static void cell(Graphics2D g, double x, double y, double w, double h, String s, Color fill, Color edge, Color ink, float size)
	{
		box(g, x, y, w, h, fill, edge);
		if (s != null && !s.isEmpty())
		{
			text(g, s, x + w / 2, y + h / 2, size, ink);
		}
	}

	/** A row of cells. Returns nothing; cell i is at x + i * (w + gap). */
	static void cells(Graphics2D g, double x, double y, double w, double h, double gap, String[] vals, Color fill, Color edge, Color ink, float size)
	{
		for (int i = 0; i < vals.length; i++)
		{
			cell(g, x + i * (w + gap), y, w, h, vals[i], fill, edge, ink, size);
		}
	}

	/** A circle node with a label (trees, graphs, states). */
	static void node(Graphics2D g, double x, double y, double r, String s, Color fill, Color edge, Color ink)
	{
		dot(g, x, y, r, fill);
		if (edge != null)
		{
			ring(g, x, y, r, edge, 2f);
		}
		if (s != null)
		{
			text(g, s, x, y, (float) Math.max(11, r * 0.8), ink);
		}
	}

	/** A pointer arrow under (or over) a cell, with a name. */
	static void pointer(Graphics2D g, double x, double y, String name, Color c, boolean below)
	{
		double d = below ? 1 : -1;
		arrow(g, x, y + d * 26, x, y + d * 4, c, 2.4f);
		label(g, name, x, y + d * 36, 14, c, true, 0);
	}

	// ------------------------------------------------------------------ graphs

	/** Maps a world rectangle onto a box of the picture, and draws axes and curves in it. */
	static final class Axes {
		final double x0;
		final double x1;
		final double y0;
		final double y1;
		final double px;
		final double py;
		final double pw;
		final double ph;

		Axes(double x0, double x1, double y0, double y1, double px, double py, double pw, double ph)
		{
			this.x0 = x0;
			this.x1 = x1;
			this.y0 = y0;
			this.y1 = y1;
			this.px = px;
			this.py = py;
			this.pw = pw;
			this.ph = ph;
		}

		double X(double x)
		{
			return px + (x - x0) / (x1 - x0) * pw;
		}

		double Y(double y)
		{
			return py + ph - (y - y0) / (y1 - y0) * ph;
		}

		/** Axes through 0 (or along the edges if 0 is outside), with optional names. */
		void draw(Graphics2D g, String xName, String yName)
		{
			double ax = Y(Math.max(y0, Math.min(y1, 0)));
			double ay = X(Math.max(x0, Math.min(x1, 0)));
			line(g, px, ax, px + pw, ax, FAINT, 1.6f);
			line(g, ay, py, ay, py + ph, FAINT, 1.6f);
			if (xName != null)
			{
				text(g, xName, px + pw + 4, ax, 15, DIM, -1);
			}
			if (yName != null)
			{
				text(g, yName, ay, py - 10, 15, DIM, 0);
			}
		}

		/** Light grid lines every step. */
		void grid(Graphics2D g, double step)
		{
			g.setColor(alpha(FAINT, 0.35));
			stroke(g, 1f);
			for (double x = Math.ceil(x0 / step) * step; x <= x1 + 1e-9; x += step)
			{
				g.draw(new Line2D.Double(X(x), py, X(x), py + ph));
			}
			for (double y = Math.ceil(y0 / step) * step; y <= y1 + 1e-9; y += step)
			{
				g.draw(new Line2D.Double(px, Y(y), px + pw, Y(y)));
			}
		}

		/** Tick labels at these x values. */
		void xTicks(Graphics2D g, double... xs)
		{
			double ax = Y(Math.max(y0, Math.min(y1, 0)));
			for (double x : xs)
			{
				line(g, X(x), ax - 4, X(x), ax + 4, FAINT, 1.4f);
				label(g, fmt(x), X(x), ax + 16, 12, DIM, false, 0);
			}
		}

		void yTicks(Graphics2D g, double... ys)
		{
			double ay = X(Math.max(x0, Math.min(x1, 0)));
			for (double y : ys)
			{
				line(g, ay - 4, Y(y), ay + 4, Y(y), FAINT, 1.4f);
				label(g, fmt(y), ay - 8, Y(y), 12, DIM, false, 1);
			}
		}

		/** The curve y = f(x) from a to b, drawn up to fraction p of the way. Gaps where f is NaN or off the chart. */
		void curve(Graphics2D g, DoubleUnaryOperator f, double a, double b, double p, Color c, float w)
		{
			if (p <= 0)
			{
				return;
			}
			Path2D.Double path = new Path2D.Double();
			boolean pen = false;
			int n = 400;
			double end = a + (b - a) * Math.min(1, p);
			for (int k = 0; k <= n; k++)
			{
				double x = a + (end - a) * k / n;
				double y = f.applyAsDouble(x);
				if (Double.isNaN(y) || Double.isInfinite(y) || y < y0 - (y1 - y0) * 2 || y > y1 + (y1 - y0) * 2)
				{
					pen = false;
					continue;
				}
				if (pen)
				{
					path.lineTo(X(x), Y(y));
				}
				else
				{
					path.moveTo(X(x), Y(y));
					pen = true;
				}
			}
			Graphics2D g2 = (Graphics2D) g.create();
			g2.clip(new java.awt.geom.Rectangle2D.Double(px - 2, py - 2, pw + 4, ph + 4));
			g2.setColor(c);
			stroke(g2, w);
			g2.draw(path);
			g2.dispose();
		}

		/** Shades between f and g (or the x-axis when g is null) from a to b, revealed left to right with p. */
		void area(Graphics2D g, DoubleUnaryOperator f, DoubleUnaryOperator lower, double a, double b, double p, Color c)
		{
			if (p <= 0)
			{
				return;
			}
			double end = a + (b - a) * Math.min(1, p);
			Path2D.Double path = new Path2D.Double();
			int n = 200;
			for (int k = 0; k <= n; k++)
			{
				double x = a + (end - a) * k / n;
				double y = clampY(f.applyAsDouble(x));
				if (k == 0)
				{
					path.moveTo(X(x), Y(y));
				}
				else
				{
					path.lineTo(X(x), Y(y));
				}
			}
			for (int k = n; k >= 0; k--)
			{
				double x = a + (end - a) * k / n;
				double y = lower == null ? 0 : clampY(lower.applyAsDouble(x));
				path.lineTo(X(x), Y(y));
			}
			path.closePath();
			g.setColor(c);
			g.fill(path);
		}

		private double clampY(double y)
		{
			if (Double.isNaN(y))
			{
				return 0;
			}
			return Math.max(y0 - (y1 - y0), Math.min(y1 + (y1 - y0), y));
		}

		/** Riemann rectangles; with p they appear one by one. mode: left, right, mid. */
		void rects(Graphics2D g, DoubleUnaryOperator f, double a, double b, int n, String mode, double p, Color fill, Color edge)
		{
			double dx = (b - a) / n;
			double show = p * n;
			for (int i = 0; i < n; i++)
			{
				double vis = Math.max(0, Math.min(1, show - i));
				if (vis <= 0)
				{
					break;
				}
				double xl = a + i * dx;
				double xs = mode.equals("left") ? xl : mode.equals("right") ? xl + dx : xl + dx / 2;
				double h = f.applyAsDouble(xs) * vis;
				double top = Math.max(Y(h), Y(0));
				double bot = Math.min(Y(h), Y(0));
				double ry = Math.min(Y(h), Y(0));
				double rh = Math.abs(Y(h) - Y(0));
				g.setColor(fill);
				g.fill(new java.awt.geom.Rectangle2D.Double(X(xl), ry, X(xl + dx) - X(xl), rh));
				g.setColor(edge);
				stroke(g, 1.4f);
				g.draw(new java.awt.geom.Rectangle2D.Double(X(xl), ry, X(xl + dx) - X(xl), rh));
				if (vis >= 1)
				{
					dot(g, X(xs), Y(f.applyAsDouble(xs)), 3.5, edge);
				}
				if (top < bot)
				{
					continue;
				}
			}
		}

		/** Bars (a histogram or a probability distribution): value i at x = start + i. Revealed one by one with p. */
		void bars(Graphics2D g, double[] v, double start, double width, double p, Color fill)
		{
			double show = p * v.length;
			for (int i = 0; i < v.length; i++)
			{
				double vis = Math.max(0, Math.min(1, show - i));
				if (vis <= 0)
				{
					break;
				}
				double x = start + i;
				double h = v[i] * ease(vis);
				g.setColor(fill);
				g.fill(new java.awt.geom.Rectangle2D.Double(X(x - width / 2), Y(h), X(x + width / 2) - X(x - width / 2), Y(0) - Y(h)));
			}
		}

		void point(Graphics2D g, double x, double y, Color c, double r)
		{
			dot(g, X(x), Y(y), r, c);
		}

		/** A dashed guide from the point down to the x-axis (and across to the y-axis). */
		void guide(Graphics2D g, double x, double y, Color c)
		{
			g.setColor(alpha(c, 0.7));
			dashed(g, 1.4f);
			g.draw(new Line2D.Double(X(x), Y(y), X(x), Y(Math.max(y0, Math.min(y1, 0)))));
			g.draw(new Line2D.Double(X(x), Y(y), X(Math.max(x0, Math.min(x1, 0))), Y(y)));
		}

		/** A straight line through (x, y) with this slope, across [a, b]. */
		void slopeLine(Graphics2D g, double x, double y, double slope, double a, double b, double p, Color c, float w)
		{
			double xa = x + (a - x) * p;
			double xb = x + (b - x) * p;
			Graphics2D g2 = (Graphics2D) g.create();
			g2.clip(new java.awt.geom.Rectangle2D.Double(px, py, pw, ph));
			line(g2, X(xa), Y(y + slope * (xa - x)), X(xb), Y(y + slope * (xb - x)), c, w);
			g2.dispose();
		}
	}

	static String fmt(double v)
	{
		if (Math.abs(v - Math.round(v)) < 1e-9)
		{
			return String.valueOf(Math.round(v));
		}
		String s = String.format("%.2f", v);
		while (s.contains(".") && (s.endsWith("0") || s.endsWith(".")))
		{
			s = s.substring(0, s.length() - 1);
		}
		return s;
	}
}
