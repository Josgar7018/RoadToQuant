package roadToQuant;

import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Font;
import java.awt.Graphics2D;
import java.awt.Shape;
import java.awt.geom.Ellipse2D;
import java.awt.geom.Line2D;
import java.awt.geom.Path2D;
import java.awt.geom.Rectangle2D;
import java.util.ArrayList;
import java.util.List;
import java.util.function.DoubleUnaryOperator;

/** A small graph for problems: curves, shaded areas, Riemann rectangles, points, arrows, and a normal curve. */
final class Plot implements Quiz.Figure {

	private double x0;
	private double x1;
	private double y0 = Double.NaN;
	private double y1 = Double.NaN;
	private final List<Object[]> curves = new ArrayList<>();      // {fn, color, label}
	private final List<Object[]> shades = new ArrayList<>();      // {fn, a, b, color, lower fn or null}
	private final List<Object[]> rects = new ArrayList<>();       // {fn, a, b, n, mode}
	private final List<double[]> points = new ArrayList<>();
	private final List<String> pointLabels = new ArrayList<>();
	private final List<double[]> arrows = new ArrayList<>();      // {x, y, dx, dy, colorIndex}
	private final List<double[]> vlines = new ArrayList<>();
	private String xLabel = "x";
	private String yLabel = "y";
	private int height = 230;
	private boolean square;

	Plot(double x0, double x1)
	{
		this.x0 = x0;
		this.x1 = x1;
	}

	Plot y(double y0, double y1)
	{
		this.y0 = y0;
		this.y1 = y1;
		return this;
	}

	Plot fn(DoubleUnaryOperator f, Color c, String label)
	{
		curves.add(new Object[] { f, c, label });
		return this;
	}

	Plot fn(DoubleUnaryOperator f)
	{
		return fn(f, Theme.ACCENT, null);
	}

	Plot shade(DoubleUnaryOperator f, double a, double b)
	{
		shades.add(new Object[] { f, a, b, new Color(73, 198, 182, 70), null });
		return this;
	}

	Plot between(DoubleUnaryOperator top, DoubleUnaryOperator bottom, double a, double b)
	{
		shades.add(new Object[] { top, a, b, new Color(167, 139, 250, 80), bottom });
		return this;
	}

	/** mode: "left", "right" or "mid". */
	Plot riemann(DoubleUnaryOperator f, double a, double b, int n, String mode)
	{
		rects.add(new Object[] { f, a, b, n, mode });
		return this;
	}

	Plot point(double x, double y, String label)
	{
		points.add(new double[] { x, y });
		pointLabels.add(label);
		return this;
	}

	Plot arrow(double x, double y, double dx, double dy, int color)
	{
		arrows.add(new double[] { x, y, dx, dy, color });
		return this;
	}

	Plot vline(double x)
	{
		vlines.add(new double[] { x });
		return this;
	}

	Plot labels(String x, String y)
	{
		xLabel = x;
		yLabel = y;
		return this;
	}

	Plot height(int h)
	{
		height = h;
		return this;
	}

	/** Same scale on both axes (for vectors). */
	Plot square()
	{
		square = true;
		return this;
	}

	@Override
	public int height()
	{
		return height;
	}

	private static final Color[] ARROW = { new Color(96, 165, 250), new Color(251, 146, 60), new Color(74, 222, 128), new Color(244, 114, 182) };

	@Override
	public void paint(Graphics2D g, int px, int py, int pw, int ph)
	{
		if (Double.isNaN(y0))
		{
			double lo = Double.MAX_VALUE;
			double hi = -Double.MAX_VALUE;
			for (Object[] c : curves)
			{
				DoubleUnaryOperator f = (DoubleUnaryOperator) c[0];
				for (int k = 0; k <= 200; k++)
				{
					double v = f.applyAsDouble(x0 + (x1 - x0) * k / 200);
					if (!Double.isNaN(v) && !Double.isInfinite(v))
					{
						lo = Math.min(lo, v);
						hi = Math.max(hi, v);
					}
				}
			}
			for (double[] p : points)
			{
				lo = Math.min(lo, p[1]);
				hi = Math.max(hi, p[1]);
			}
			if (lo == Double.MAX_VALUE)
			{
				lo = -1;
				hi = 1;
			}
			lo = Math.min(lo, 0);
			hi = Math.max(hi, 0);
			double pad = (hi - lo) * 0.12 + 1e-9;
			y0 = lo - pad;
			y1 = hi + pad;
		}
		int left = px + 36;
		int right = px + pw - 14;
		int top = py + 10;
		int bot = py + ph - 26;
		if (square)
		{
			double sx = (right - left) / (x1 - x0);
			double sy = (bot - top) / (y1 - y0);
			double s = Math.min(sx, sy);
			int w = (int) (s * (x1 - x0));
			int h = (int) (s * (y1 - y0));
			left += (right - left - w) / 2;
			right = left + w;
			top += (bot - top - h) / 2;
			bot = top + h;
		}
		final int L = left;
		final int R = right;
		final int T = top;
		final int B = bot;
		java.util.function.DoubleUnaryOperator X = x -> L + (x - x0) / (x1 - x0) * (R - L);
		java.util.function.DoubleUnaryOperator Y = y -> B - (y - y0) / (y1 - y0) * (B - T);
		g.setColor(new Color(15, 23, 35));
		g.fill(new Rectangle2D.Double(px, py, pw, ph));
		// grid
		g.setStroke(new BasicStroke(1));
		double gx = nice((x1 - x0) / 8);
		double gy = nice((y1 - y0) / 6);
		g.setFont(Theme.font(10, false));
		for (double x = Math.ceil(x0 / gx) * gx; x <= x1 + 1e-9; x += gx)
		{
			double sx = X.applyAsDouble(x);
			g.setColor(new Color(36, 48, 68));
			g.draw(new Line2D.Double(sx, T, sx, B));
			g.setColor(Theme.MUTED);
			String t = Stats.num(Math.round(x * 1000) / 1000.0);
			g.drawString(t, (float) sx - g.getFontMetrics().stringWidth(t) / 2f, B + 14);
		}
		for (double y = Math.ceil(y0 / gy) * gy; y <= y1 + 1e-9; y += gy)
		{
			double sy = Y.applyAsDouble(y);
			g.setColor(new Color(36, 48, 68));
			g.draw(new Line2D.Double(L, sy, R, sy));
			g.setColor(Theme.MUTED);
			String t = Stats.num(Math.round(y * 1000) / 1000.0);
			g.drawString(t, L - 6 - g.getFontMetrics().stringWidth(t), (float) sy + 4);
		}
		// axes
		g.setColor(new Color(120, 135, 160));
		g.setStroke(new BasicStroke(1.4f));
		if (y0 <= 0 && y1 >= 0)
		{
			g.draw(new Line2D.Double(L, Y.applyAsDouble(0), R, Y.applyAsDouble(0)));
		}
		if (x0 <= 0 && x1 >= 0)
		{
			g.draw(new Line2D.Double(X.applyAsDouble(0), T, X.applyAsDouble(0), B));
		}
		g.setFont(Theme.font(11, true));
		g.drawString(xLabel, R - g.getFontMetrics().stringWidth(xLabel), B - 4);
		g.drawString(yLabel, L + 4, T + 12);
		Shape clip = g.getClip();
		g.clipRect(L, T, R - L, B - T);
		// shaded areas
		for (Object[] s : shades)
		{
			DoubleUnaryOperator f = (DoubleUnaryOperator) s[0];
			DoubleUnaryOperator low = (DoubleUnaryOperator) s[4];
			double a = (double) s[1];
			double b = (double) s[2];
			Path2D p = new Path2D.Double();
			p.moveTo(X.applyAsDouble(a), Y.applyAsDouble(low == null ? 0 : low.applyAsDouble(a)));
			for (int k = 0; k <= 120; k++)
			{
				double x = a + (b - a) * k / 120;
				p.lineTo(X.applyAsDouble(x), Y.applyAsDouble(f.applyAsDouble(x)));
			}
			for (int k = 120; k >= 0; k--)
			{
				double x = a + (b - a) * k / 120;
				p.lineTo(X.applyAsDouble(x), Y.applyAsDouble(low == null ? 0 : low.applyAsDouble(x)));
			}
			p.closePath();
			g.setColor((Color) s[3]);
			g.fill(p);
		}
		// Riemann rectangles
		for (Object[] r : rects)
		{
			DoubleUnaryOperator f = (DoubleUnaryOperator) r[0];
			double a = (double) r[1];
			double b = (double) r[2];
			int n = (int) r[3];
			String mode = (String) r[4];
			double dx = (b - a) / n;
			for (int i = 0; i < n; i++)
			{
				double xi = mode.equals("left") ? a + i * dx : mode.equals("mid") ? a + (i + 0.5) * dx : a + (i + 1) * dx;
				double h = f.applyAsDouble(xi);
				double sx = X.applyAsDouble(a + i * dx);
				double ex = X.applyAsDouble(a + (i + 1) * dx);
				double sy = Y.applyAsDouble(Math.max(0, h));
				double ey = Y.applyAsDouble(Math.min(0, h));
				g.setColor(new Color(250, 204, 21, 60));
				g.fill(new Rectangle2D.Double(sx, sy, ex - sx, ey - sy));
				g.setColor(new Color(250, 204, 21, 200));
				g.draw(new Rectangle2D.Double(sx, sy, ex - sx, ey - sy));
				g.fill(new Ellipse2D.Double(X.applyAsDouble(xi) - 3, Y.applyAsDouble(h) - 3, 6, 6));
			}
		}
		for (double[] v : vlines)
		{
			g.setColor(new Color(200, 210, 225, 120));
			g.setStroke(new BasicStroke(1.2f, BasicStroke.CAP_BUTT, BasicStroke.JOIN_MITER, 10f, new float[] { 5, 4 }, 0));
			g.draw(new Line2D.Double(X.applyAsDouble(v[0]), T, X.applyAsDouble(v[0]), B));
		}
		// curves
		g.setStroke(new BasicStroke(2.4f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
		int legend = 0;
		for (Object[] c : curves)
		{
			DoubleUnaryOperator f = (DoubleUnaryOperator) c[0];
			Path2D p = new Path2D.Double();
			boolean pen = false;
			for (int k = 0; k <= 400; k++)
			{
				double x = x0 + (x1 - x0) * k / 400;
				double y = f.applyAsDouble(x);
				if (Double.isNaN(y) || Double.isInfinite(y) || Math.abs(y - (y0 + y1) / 2) > 50 * (y1 - y0))
				{
					pen = false;
					continue;
				}
				if (pen)
				{
					p.lineTo(X.applyAsDouble(x), Y.applyAsDouble(y));
				}
				else
				{
					p.moveTo(X.applyAsDouble(x), Y.applyAsDouble(y));
					pen = true;
				}
			}
			g.setColor((Color) c[1]);
			g.draw(p);
			if (c[2] != null)
			{
				g.setClip(clip);
				MathText.draw(g, (String) c[2], R - 170, T + 6 + legend * 22, 13, (Color) c[1], 170);
				g.clipRect(L, T, R - L, B - T);
				legend++;
			}
		}
		g.setStroke(new BasicStroke(1));
		// arrows (vectors)
		for (double[] a : arrows)
		{
			Color col = ARROW[(int) a[4] % ARROW.length];
			double sx = X.applyAsDouble(a[0]);
			double sy = Y.applyAsDouble(a[1]);
			double ex = X.applyAsDouble(a[0] + a[2]);
			double ey = Y.applyAsDouble(a[1] + a[3]);
			g.setColor(col);
			g.setStroke(new BasicStroke(2.6f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
			g.draw(new Line2D.Double(sx, sy, ex, ey));
			double ang = Math.atan2(ey - sy, ex - sx);
			Path2D head = new Path2D.Double();
			head.moveTo(ex, ey);
			head.lineTo(ex - 11 * Math.cos(ang - 0.4), ey - 11 * Math.sin(ang - 0.4));
			head.lineTo(ex - 11 * Math.cos(ang + 0.4), ey - 11 * Math.sin(ang + 0.4));
			head.closePath();
			g.fill(head);
		}
		g.setStroke(new BasicStroke(1));
		g.setClip(clip);
		for (int k = 0; k < points.size(); k++)
		{
			double[] p = points.get(k);
			double sx = X.applyAsDouble(p[0]);
			double sy = Y.applyAsDouble(p[1]);
			g.setColor(Theme.GOLD);
			g.fill(new Ellipse2D.Double(sx - 4.5, sy - 4.5, 9, 9));
			if (pointLabels.get(k) != null)
			{
				g.setFont(Theme.font(11, true));
				g.drawString(pointLabels.get(k), (float) sx + 7, (float) sy - 6);
			}
		}
	}

	private static double nice(double step)
	{
		double mag = Math.pow(10, Math.floor(Math.log10(step)));
		double f = step / mag;
		return (f < 1.5 ? 1 : f < 3.5 ? 2 : f < 7.5 ? 5 : 10) * mag;
	}

	/** The standard normal curve with [a, b] shaded (use ±inf for tails). */
	static Plot normal(double a, double b)
	{
		DoubleUnaryOperator f = z -> Math.exp(-z * z / 2) / Math.sqrt(2 * Math.PI);
		Plot p = new Plot(-3.6, 3.6).y(-0.02, 0.45).fn(f).labels("z", "");
		p.shade(f, Math.max(-3.6, a), Math.min(3.6, b));
		return p.height(190);
	}

	/** Option payoff at expiry against the stock price. */
	static Plot payoff(DoubleUnaryOperator f, double lo, double hi, double strike)
	{
		Plot p = new Plot(lo, hi).fn(f, new Color(74, 222, 128), null).labels("S", "payoff");
		p.vline(strike);
		return p.height(200);
	}

	static Font mathFont(int size)
	{
		return new Font("Serif", Font.ITALIC, size);
	}
}
