package roadToQuant;

import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.geom.Path2D;
import java.awt.image.BufferedImage;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * The formula sheet's math typesetter (from Calc Reps), so the sheet looks like the printed one.
 * It reads a LaTeX-like markup:
 *   x^{4}  x_{0}  \frac{a}{b}  \sqrt{x}  \int_{0}^{2}  \int  \eval{F}{a}{b}
 *   \sum_{i=1}^{n}  \pi  \cdot  \Delta  \to  \le  \ge  \theta
 * and draws it with real fractions, raised exponents and a drawn integral sign
 * (drawn, not a font character, so it looks the same on every computer).
 */
final class SheetMath {

	private static final Map<Integer, Font> FONTS = new HashMap<>();
	private static final Graphics2D MEASURE;

	static
	{
		BufferedImage img = new BufferedImage(1, 1, BufferedImage.TYPE_INT_ARGB);
		MEASURE = img.createGraphics();
		MEASURE.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
	}

	static Font font(float size)
	{
		int s = Math.max(6, Math.round(size));
		return FONTS.computeIfAbsent(s, k -> new Font(Font.SERIF, Font.PLAIN, k));
	}

	// ------------------------------------------------------------ boxes

	/** A laid-out piece of math: width, height above the baseline, depth below. */
	public abstract static class Box {
		double w;
		double asc;
		double desc;

		abstract void draw(Graphics2D g, double x, double base);

		public double width()
		{
			return w;
		}

		public double ascent()
		{
			return asc;
		}

		public double descent()
		{
			return desc;
		}
	}

	private static final class TextBox extends Box {
		private final String text;
		private final Font f;

		TextBox(String text, float size)
		{
			this.text = text;
			this.f = font(size);
			FontMetrics fm = MEASURE.getFontMetrics(f);
			w = fm.stringWidth(text);
			asc = size * 0.72;
			desc = size * 0.22;
		}

		@Override
		void draw(Graphics2D g, double x, double base)
		{
			g.setFont(f);
			g.drawString(text, (float) x, (float) base);
		}
	}

	private static final class Space extends Box {
		Space(double w)
		{
			this.w = w;
		}

		@Override
		void draw(Graphics2D g, double x, double base)
		{
		}
	}

	private static final class Row extends Box {
		private final List<Box> items;

		Row(List<Box> items, float size)
		{
			this.items = items;
			asc = size * 0.72;
			desc = size * 0.22;
			for (Box b : items)
			{
				w += b.w;
				asc = Math.max(asc, b.asc);
				desc = Math.max(desc, b.desc);
			}
		}

		@Override
		void draw(Graphics2D g, double x, double base)
		{
			double cx = x;
			for (Box b : items)
			{
				b.draw(g, cx, base);
				cx += b.w;
			}
		}
	}

	private static final class Script extends Box {
		private final Box base;
		private final Box sup;
		private final Box sub;
		private final double supShift;
		private final double subShift;

		Script(Box base, Box sup, Box sub, float size)
		{
			this.base = base;
			this.sup = sup;
			this.sub = sub;
			supShift = Math.max(base.asc * 0.62, size * 0.42);
			subShift = size * 0.22;
			double sw = Math.max(sup == null ? 0 : sup.w, sub == null ? 0 : sub.w);
			w = base.w + sw + (sw > 0 ? size * 0.05 : 0);
			asc = Math.max(base.asc, sup == null ? 0 : supShift + sup.asc);
			desc = Math.max(base.desc, sub == null ? 0 : subShift + sub.desc);
		}

		@Override
		void draw(Graphics2D g, double x, double y)
		{
			base.draw(g, x, y);
			double sx = x + base.w + 1;
			if (sup != null)
			{
				sup.draw(g, sx, y - supShift);
			}
			if (sub != null)
			{
				sub.draw(g, sx, y + subShift);
			}
		}
	}

	private static final class Fraction extends Box {
		private final Box num;
		private final Box den;
		private final double axis;
		private final double gap;
		private final float size;

		Fraction(Box num, Box den, float size)
		{
			this.num = num;
			this.den = den;
			this.size = size;
			axis = size * 0.3;
			gap = size * 0.12;
			w = Math.max(num.w, den.w) + size * 0.3;
			asc = axis + gap + num.desc + num.asc;
			desc = den.asc + den.desc + gap - axis;
		}

		@Override
		void draw(Graphics2D g, double x, double base)
		{
			double line = base - axis;
			num.draw(g, x + (w - num.w) / 2, line - gap - num.desc);
			den.draw(g, x + (w - den.w) / 2, line + gap + den.asc);
			Graphics2D g2 = (Graphics2D) g.create();
			g2.setStroke(new BasicStroke(Math.max(1.2f, size / 16f)));
			g2.drawLine((int) Math.round(x + size * 0.08), (int) Math.round(line), (int) Math.round(x + w - size * 0.08), (int) Math.round(line));
			g2.dispose();
		}
	}

	private static final class Root extends Box {
		private final Box body;
		private final Box index;
		private final float size;
		private final double shift;

		Root(Box body, Box index, float size)
		{
			this.body = body;
			this.index = index;
			this.size = size;
			shift = index == null ? 0 : Math.max(0, index.w - size * 0.12);
			w = body.w + size * 0.62 + shift;
			asc = body.asc + size * 0.14;
			desc = body.desc + size * 0.04;
		}

		@Override
		void draw(Graphics2D g, double x0, double base)
		{
			if (index != null)
			{
				index.draw(g, x0, base - body.asc * 0.42);
			}
			double x = x0 + shift;
			body.draw(g, x + size * 0.55, base);
			double top = base - asc + size * 0.02;
			double bottom = base + body.desc;
			Path2D p = new Path2D.Double();
			p.moveTo(x + size * 0.04, base - body.asc * 0.35);
			p.lineTo(x + size * 0.16, base - body.asc * 0.45);
			p.lineTo(x + size * 0.3, bottom);
			p.lineTo(x + size * 0.48, top);
			p.lineTo(x + w, top);
			Graphics2D g2 = (Graphics2D) g.create();
			g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
			g2.setStroke(new BasicStroke(Math.max(1.3f, size / 15f), BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
			g2.draw(p);
			g2.dispose();
		}
	}

	/** The integral sign, with optional limits on the right. */
	private static final class Integral extends Box {
		private final Box lower;
		private final Box upper;
		private final float size;
		private final double glyphW;
		private final double half;

		Integral(Box lower, Box upper, float size)
		{
			this.lower = lower;
			this.upper = upper;
			this.size = size;
			glyphW = size * 0.5;
			half = size * 0.95;
			double lw = Math.max(lower == null ? 0 : lower.w, upper == null ? 0 : upper.w);
			w = glyphW + lw + size * 0.25;
			double axis = size * 0.3;
			asc = axis + half + (upper == null ? 0 : upper.asc * 0.4);
			desc = half - axis + (lower == null ? 0 : lower.desc + size * 0.1);
		}

		@Override
		void draw(Graphics2D g, double x, double base)
		{
			double axis = base - size * 0.3;
			double top = axis - half;
			double bottom = axis + half;
			double s = size;
			Path2D p = new Path2D.Double();
			p.moveTo(x + glyphW * 1.05, top + s * 0.14);
			p.curveTo(x + glyphW * 0.98, top - s * 0.02, x + glyphW * 0.62, top - s * 0.04, x + glyphW * 0.56, top + s * 0.28);
			p.lineTo(x + glyphW * 0.44, bottom - s * 0.28);
			p.curveTo(x + glyphW * 0.38, bottom + s * 0.04, x + glyphW * 0.02, bottom + s * 0.02, x - glyphW * 0.05, bottom - s * 0.14);
			Graphics2D g2 = (Graphics2D) g.create();
			g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
			g2.setStroke(new BasicStroke(Math.max(1.5f, size / 11f), BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
			g2.draw(p);
			g2.dispose();
			double lx = x + glyphW + size * 0.12;
			if (upper != null)
			{
				upper.draw(g, lx + size * 0.1, top + upper.asc * 0.6);
			}
			if (lower != null)
			{
				lower.draw(g, lx - size * 0.12, bottom + lower.asc * 0.25);
			}
		}
	}

	/** Evaluation bars: [ F(x) ] with a on the bottom right and b on top. */
	private static final class Eval extends Box {
		private final Box body;
		private final Box lower;
		private final Box upper;
		private final float size;

		Eval(Box body, Box lower, Box upper, float size)
		{
			this.body = body;
			this.lower = lower;
			this.upper = upper;
			this.size = size;
			double lw = Math.max(lower.w, upper.w);
			w = body.w + size * 0.6 + lw;
			asc = Math.max(body.asc, size * 0.75) + size * 0.15 + upper.asc * 0.3;
			desc = Math.max(body.desc, size * 0.25) + size * 0.1 + lower.desc + lower.asc * 0.4;
		}

		@Override
		void draw(Graphics2D g, double x, double base)
		{
			double top = base - Math.max(body.asc, size * 0.75) - size * 0.1;
			double bottom = base + Math.max(body.desc, size * 0.25) + size * 0.08;
			Graphics2D g2 = (Graphics2D) g.create();
			g2.setStroke(new BasicStroke(Math.max(1.3f, size / 15f)));
			double lx = x + size * 0.06;
			g2.drawLine((int) lx, (int) top, (int) lx, (int) bottom);
			g2.drawLine((int) lx, (int) top, (int) (lx + size * 0.12), (int) top);
			g2.drawLine((int) lx, (int) bottom, (int) (lx + size * 0.12), (int) bottom);
			double rx = x + size * 0.28 + body.w;
			g2.drawLine((int) rx, (int) top, (int) rx, (int) bottom);
			g2.drawLine((int) rx, (int) top, (int) (rx - size * 0.12), (int) top);
			g2.drawLine((int) rx, (int) bottom, (int) (rx - size * 0.12), (int) bottom);
			g2.dispose();
			body.draw(g, x + size * 0.18, base);
			upper.draw(g, rx + size * 0.08, top + upper.asc * 0.5);
			lower.draw(g, rx + size * 0.08, bottom + lower.asc * 0.4);
		}
	}

	/** Big sigma with limits above and below. */
	private static final class Sigma extends Box {
		private final Box sym;
		private final Box lower;
		private final Box upper;

		Sigma(Box lower, Box upper, float size)
		{
			this.sym = new TextBox("Σ", size * 1.4f);
			this.lower = lower;
			this.upper = upper;
			w = Math.max(sym.w, Math.max(lower == null ? 0 : lower.w, upper == null ? 0 : upper.w)) + size * 0.15;
			asc = sym.asc + (upper == null ? 0 : upper.asc + upper.desc + size * 0.05);
			desc = sym.desc + (lower == null ? 0 : lower.asc + lower.desc + size * 0.05);
		}

		@Override
		void draw(Graphics2D g, double x, double base)
		{
			sym.draw(g, x + (w - sym.w) / 2, base);
			if (upper != null)
			{
				upper.draw(g, x + (w - upper.w) / 2, base - sym.asc - upper.desc - 2);
			}
			if (lower != null)
			{
				lower.draw(g, x + (w - lower.w) / 2, base + sym.desc + lower.asc + 2);
			}
		}
	}

	/** "lim" with the limit written underneath (new in 1.3, for the formula sheets). */
	private static final class Under extends Box {
		private final Box sym;
		private final Box lower;

		Under(Box sym, Box lower, float size)
		{
			this.sym = sym;
			this.lower = lower;
			w = Math.max(sym.w, lower.w) + size * 0.12;
			asc = sym.asc;
			desc = Math.max(sym.desc, size * 0.12 + lower.asc + lower.desc);
		}

		@Override
		void draw(Graphics2D g, double x, double base)
		{
			sym.draw(g, x + (w - sym.w) / 2, base);
			lower.draw(g, x + (w - lower.w) / 2, base + sym.desc * 0.4 + lower.asc + 1);
		}
	}

	/** A bar over the top: the complex conjugate on the algebra sheet (new in 1.3). */
	private static final class Overline extends Box {
		private final Box body;
		private final float size;

		Overline(Box body, float size)
		{
			this.body = body;
			this.size = size;
			w = body.w;
			asc = body.asc + size * 0.12;
			desc = body.desc;
		}

		@Override
		void draw(Graphics2D g, double x, double base)
		{
			body.draw(g, x, base);
			g.setStroke(new java.awt.BasicStroke(Math.max(1f, size * 0.05f)));
			g.draw(new java.awt.geom.Line2D.Double(x + size * 0.05, base - body.asc - size * 0.04, x + w - size * 0.05, base - body.asc - size * 0.04));
		}
	}

	/** A drawn check mark (fonts don't all have one). */
	private static final class Check extends Box {
		private final float size;

		Check(float size)
		{
			this.size = size;
			w = size * 0.8;
			asc = size * 0.62;
			desc = size * 0.05;
		}

		@Override
		void draw(Graphics2D g, double x, double base)
		{
			Path2D p = new Path2D.Double();
			p.moveTo(x + size * 0.1, base - size * 0.28);
			p.lineTo(x + size * 0.3, base - size * 0.04);
			p.lineTo(x + size * 0.68, base - size * 0.58);
			Graphics2D g2 = (Graphics2D) g.create();
			g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
			g2.setColor(new Color(76, 195, 138));
			g2.setStroke(new BasicStroke(Math.max(2f, size / 9f), BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
			g2.draw(p);
			g2.dispose();
		}
	}

	// ------------------------------------------------------------ parser

	private final String src;
	private int pos;

	private SheetMath(String src)
	{
		this.src = src;
	}

	private static final Map<String, Box> CACHE = new java.util.LinkedHashMap<String, Box>(256, 0.75f, true) {
		private static final long serialVersionUID = 1L;

		@Override
		protected boolean removeEldestEntry(Map.Entry<String, Box> eldest)
		{
			return size() > 400;
		}
	};

	// ------------------------------------------------------------ 1.7: parentheses on every function

	private static final String[] FUNCTIONS = { "arcsin", "arccos", "arctan", "sin", "cos", "tan", "sec", "csc", "cot", "ln", "log" };
	private static final String[] GREEK = { "\\theta", "\\alpha", "\\beta", "\\gamma", "\\omega", "\\pi" };
	private static final java.util.Map<String, String> PAREN_CACHE = new java.util.concurrent.ConcurrentHashMap<>();
	/** Every change fnParens made (tests print and check these). */
	static final java.util.Set<String> PAREN_LOG = java.util.Collections.synchronizedSet(new java.util.TreeSet<>());

	/**
	 * Puts parentheses around what a function applies to, so you can see where it ends:
	 * "x ln x - x" becomes "x ln(x) - x", "sin^{2} \\theta" becomes "sin^{2}(\\theta)", "sec\u00b2x" becomes
	 * "sec\u00b2(x)", "ln x^{2}" becomes "ln(x^{2})". Already-delimited ones (ln|x|, sin(x), tan[...]) are left alone.
	 * Works on both math markup and plain sentences.
	 */
	static String fnParens(String s)
	{
		if (s == null || s.isEmpty())
		{
			return s;
		}
		String cached = PAREN_CACHE.get(s);
		if (cached != null)
		{
			return cached;
		}
		StringBuilder out = new StringBuilder();
		int n = s.length();
		int i = 0;
		while (i < n)
		{
			String name = null;
			if (i == 0 || !Character.isLetter(s.charAt(i - 1)) && s.charAt(i - 1) != '\\')
			{
				for (String f : FUNCTIONS)
				{
					if (s.startsWith(f, i))
					{
						name = f;
						break;
					}
				}
			}
			if (name == null)
			{
				out.append(s.charAt(i));
				i++;
				continue;
			}
			int j = i + name.length();
			if (j < n && Character.isLetterOrDigit(s.charAt(j)) && "\u00b2\u00b3".indexOf(s.charAt(j)) < 0)
			{
				out.append(s, i, j);   // part of a longer word (cost, tangent, second...)
				i = j;
				continue;
			}
			while (j < n)   // ^{..}, _{..}, ^2, \u00b2, \u207b\u00b9 belong to the function name
			{
				char c = s.charAt(j);
				if ((c == '^' || c == '_') && j + 1 < n && s.charAt(j + 1) == '{')
				{
					j = closeBrace(s, j + 1) + 1;
				}
				else if ((c == '^' || c == '_') && j + 1 < n)
				{
					j += 2;
				}
				else if ("\u00b2\u00b3\u207b\u00b9".indexOf(c) >= 0)
				{
					j++;
				}
				else
				{
					break;
				}
			}
			boolean script = j > i + name.length();
			int k = j;
			while (k < n && s.charAt(k) == ' ')
			{
				k++;
			}
			if (k >= n || (k == j && !script) || "(|[{".indexOf(s.charAt(k)) >= 0)
			{
				out.append(s, i, Math.min(k, n));
				i = Math.min(k, n);
				continue;
			}
			int t = k;
			while (t < n && (Character.isDigit(s.charAt(t)) || s.charAt(t) == '.'))
			{
				t++;
			}
			int digitsEnd = t;
			String greek = null;
			for (String gk : GREEK)
			{
				if (s.startsWith(gk, t) && (t + gk.length() >= n || !Character.isLetter(s.charAt(t + gk.length()))))
				{
					greek = gk;
				}
			}
			if (greek != null)
			{
				t += greek.length();
			}
			else if (s.startsWith("\\frac{", t))
			{
				t = closeBrace(s, closeBrace(s, t + 5) + 1) + 1;
			}
			else if (t < n && (Character.isLetter(s.charAt(t)) && (t + 1 >= n || !Character.isLetter(s.charAt(t + 1))) || "\u03b8\u03c0".indexOf(s.charAt(t)) >= 0))
			{
				t++;
			}
			if (t == k || (t == digitsEnd && t < n && Character.isLetter(s.charAt(t))))
			{
				out.append(s, i, k);   // no clean argument here ("cos is on top"): leave it
				i = k;
				continue;
			}
			while (t < n && s.charAt(t) == '^')   // a power on the argument goes inside: ln x^{2} = ln(x^{2})
			{
				t = t + 1 < n && s.charAt(t + 1) == '{' ? closeBrace(s, t + 1) + 1 : Math.min(n, t + 2);
			}
			while (t < n && "\u00b2\u00b3".indexOf(s.charAt(t)) >= 0)
			{
				t++;
			}
			out.append(s, i, j).append('(').append(s, k, t).append(')');
			i = t;
		}
		String result = out.toString();
		if (!result.equals(s))
		{
			PAREN_LOG.add(s + "   =>   " + result);
		}
		PAREN_CACHE.put(s, result);
		return result;
	}

	/** Index of the } that closes the { at position open (or the end of the string). */
	private static int closeBrace(String s, int open)
	{
		int depth = 0;
		for (int i = open; i < s.length(); i++)
		{
			if (s.charAt(i) == '{')
			{
				depth++;
			}
			else if (s.charAt(i) == '}' && --depth == 0)
			{
				return i;
			}
		}
		return s.length() - 1;
	}

	/** Lays out markup at a font size (cached, so it's cheap to call every frame). */
	public static synchronized Box layout(String markup, float size)
	{
		String key = size + "|" + markup;
		Box b = CACHE.get(key);
		if (b == null)
		{
			SheetMath p = new SheetMath(markup == null ? "" : fnParens(markup));
			b = p.parseRow(size, '\0');
			CACHE.put(key, b);
		}
		return b;
	}

	/** Draws markup with its left edge at x and its baseline at base. Returns the width. */
	public static double draw(Graphics2D g, String markup, double x, double base, float size, Color color)
	{
		Box b = layout(markup, size);
		Graphics2D g2 = (Graphics2D) g.create();
		g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
		g2.setColor(color);
		b.draw(g2, x, base);
		g2.dispose();
		return b.w;
	}

	/** Same, centered on cx. */
	public static void drawCentered(Graphics2D g, String markup, double cx, double base, float size, Color color)
	{
		Box b = layout(markup, size);
		draw(g, markup, cx - b.w / 2, base, size, color);
	}

	/** Largest size (up to max) that fits in maxWidth. */
	public static float fit(String markup, float max, double maxWidth)
	{
		float s = max;
		while (s > 12 && layout(markup, s).w > maxWidth)
		{
			s -= 2;
		}
		return s;
	}

	private Box parseRow(float size, char stop)
	{
		List<Box> items = new ArrayList<>();
		StringBuilder text = new StringBuilder();
		while (pos < src.length())
		{
			char ch = src.charAt(pos);
			if (ch == stop)
			{
				break;
			}
			if (ch == '^' || ch == '_')
			{
				flush(items, text, size);
				Box base = items.isEmpty() ? new Space(0) : items.remove(items.size() - 1);
				Box sup = null;
				Box sub = null;
				while (pos < src.length() && (src.charAt(pos) == '^' || src.charAt(pos) == '_'))
				{
					char kind = src.charAt(pos++);
					Box arg = parseArg(size * 0.68f);
					if (kind == '^')
					{
						sup = arg;
					}
					else
					{
						sub = arg;
					}
				}
				items.add(new Script(base, sup, sub, size));
				continue;
			}
			if (ch == '\\')
			{
				if (isOperator(commandAt(pos + 1)))
				{
					while (text.length() > 0 && text.charAt(text.length() - 1) == ' ')
					{
						text.setLength(text.length() - 1);   // the operator brings its own spacing
					}
				}
				flush(items, text, size);
				items.add(parseCommand(size));
				continue;
			}
			if (ch == '{')
			{
				flush(items, text, size);
				pos++;
				items.add(parseRow(size, '}'));
				pos++;
				continue;
			}
			// keep the last letter/digit run separate so x^{2} only raises the x, not "3x"
			if (pos + 1 < src.length() && (src.charAt(pos + 1) == '^' || src.charAt(pos + 1) == '_') && ch != ')')
			{
				flush(items, text, size);
				items.add(new TextBox(display(String.valueOf(ch)), size));
				pos++;
				continue;
			}
			if (ch == ')' && pos + 1 < src.length() && src.charAt(pos + 1) == '^')
			{
				// (x+1)^{5}: raise the whole group, back to the matching '('
				text.append(ch);
				flushGroup(items, text, size);
				pos++;
				continue;
			}
			text.append(ch);
			pos++;
		}
		flush(items, text, size);
		return new Row(items, size);
	}

	/** Splits off "(...)" at the end of the text so the exponent covers the whole parenthesis. */
	private void flushGroup(List<Box> items, StringBuilder text, float size)
	{
		String s = text.toString();
		int depth = 0;
		int open = -1;
		for (int i = s.length() - 1; i >= 0; i--)
		{
			char c = s.charAt(i);
			if (c == ')')
			{
				depth++;
			}
			else if (c == '(')
			{
				depth--;
				if (depth == 0)
				{
					open = i;
					break;
				}
			}
		}
		if (open <= 0)
		{
			flush(items, text, size);
			if (open < 0)
			{
				return;
			}
			return;
		}
		text.setLength(0);
		text.append(s, 0, open);
		flush(items, text, size);
		text.append(s.substring(open));
		flush(items, text, size);
	}

	private void flush(List<Box> items, StringBuilder text, float size)
	{
		if (text.length() > 0)
		{
			items.add(new TextBox(display(text.toString()), size));
			text.setLength(0);
		}
	}

	/** Minus signs become real minus signs, except hyphens inside words (x-axis). */
	private static String display(String s)
	{
		StringBuilder sb = new StringBuilder(s.length());
		for (int i = 0; i < s.length(); i++)
		{
			char c = s.charAt(i);
			if (c == '-')
			{
				boolean word = i > 0 && i + 1 < s.length() && Character.isLetter(s.charAt(i - 1)) && Character.isLetter(s.charAt(i + 1));
				sb.append(word ? '-' : '−');
			}
			else
			{
				sb.append(c == '*' ? '·' : c == '\'' ? '′' : c);
			}
		}
		return sb.toString();
	}

	private String commandAt(int i)
	{
		int j = i;
		while (j < src.length() && Character.isLetter(src.charAt(j)))
		{
			j++;
		}
		return src.substring(i, j);
	}

	private static boolean isOperator(String cmd)
	{
		switch (cmd)
		{
			case "to":
			case "le":
			case "ge":
			case "approx":
			case "ne":
			case "cdot":
			case "pm":
			case "mp":
			case "equiv":
				return true;
			default:
				return false;
		}
	}

	private Box parseArg(float size)
	{
		if (pos < src.length() && src.charAt(pos) == '{')
		{
			pos++;
			Box b = parseRow(size, '}');
			pos++;
			return b;
		}
		if (pos < src.length() && src.charAt(pos) == '\\')
		{
			return parseCommand(size);
		}
		if (pos < src.length())
		{
			return new TextBox(display(String.valueOf(src.charAt(pos++))), size);
		}
		return new Space(0);
	}

	private Box parseCommand(float size)
	{
		pos++;   // backslash
		int start = pos;
		while (pos < src.length() && Character.isLetter(src.charAt(pos)))
		{
			pos++;
		}
		String cmd = src.substring(start, pos);
		if (isOperator(cmd))
		{
			while (pos < src.length() && src.charAt(pos) == ' ')
			{
				pos++;
			}
		}
		else if (cmd.equals("Delta") && pos < src.length() && src.charAt(pos) == ' ')
		{
			pos++;   // like LaTeX: "\Delta x" is one symbol
		}
		switch (cmd)
		{
			case "frac":
				return new Fraction(parseArg(size * 0.9f), parseArg(size * 0.9f), size);
			case "sqrt":
			{
				Box index = null;
				if (pos < src.length() && src.charAt(pos) == '[')
				{
					int close = src.indexOf(']', pos);
					index = new TextBox(src.substring(pos + 1, close), size * 0.55f);
					pos = close + 1;
				}
				return new Root(parseArg(size), index, size);
			}
			case "int":
			{
				Box lower = null;
				Box upper = null;
				while (pos < src.length() && (src.charAt(pos) == '_' || src.charAt(pos) == '^'))
				{
					char k = src.charAt(pos++);
					Box arg = parseArg(size * 0.6f);
					if (k == '_')
					{
						lower = arg;
					}
					else
					{
						upper = arg;
					}
				}
				return new Integral(lower, upper, size);
			}
			case "sum":
			{
				Box lower = null;
				Box upper = null;
				while (pos < src.length() && (src.charAt(pos) == '_' || src.charAt(pos) == '^'))
				{
					char k = src.charAt(pos++);
					Box arg = parseArg(size * 0.6f);
					if (k == '_')
					{
						lower = arg;
					}
					else
					{
						upper = arg;
					}
				}
				return new Sigma(lower, upper, size);
			}
			case "eval":
			{
				Box body = parseArg(size);
				Box lower = parseArg(size * 0.62f);
				Box upper = parseArg(size * 0.62f);
				return new Eval(body, lower, upper, size);
			}
			case "pi":
				return new TextBox("π", size);
			case "theta":
				return new TextBox("θ", size);
			case "Delta":
				return new TextBox("Δ", size);
			case "cdot":
				return new TextBox(" · ", size);
			case "to":
				return new TextBox(" → ", size);
			case "le":
				return new TextBox(" ≤ ", size);
			case "ge":
				return new TextBox(" ≥ ", size);
			case "approx":
				return new TextBox(" ≈ ", size);
			case "ne":
				return new TextBox(" ≠ ", size);
			case "check":
				return new Check(size);
			case "quad":
				return new Space(size);
			case "qquad":
				return new Space(size * 2);
			case "infty":
				return new TextBox("∞", size);
			case "lim":
				if (pos < src.length() && src.charAt(pos) == '_')
				{
					pos++;
					return new Under(new TextBox("lim", size), parseArg(size * 0.6f), size);
				}
				return new TextBox("lim", size);
			case "alpha":
				return new TextBox("α", size);
			case "beta":
				return new TextBox("β", size);
			case "gamma":
				return new TextBox("γ", size);
			case "omega":
				return new TextBox("ω", size);
			case "pm":
				return new TextBox(" ± ", size);
			case "mp":
				return new TextBox(" ∓ ", size);
			case "equiv":
				return new TextBox(" ≡ ", size);
			case "overline":
				return new Overline(parseArg(size), size);
			case "ldots":
			case "cdots":
			case "dots":
				return new TextBox("…", size);   // 1.6: fixes hints that showed "ldots"
			default:
				if (cmd.isEmpty() && pos < src.length())
				{
					char c = src.charAt(pos++);   // "\," thin space, "\{" literal
					if (c == ',' || c == ':' || c == ';')
					{
						return new Space(size * (c == ',' ? 0.18 : c == ':' ? 0.24 : 0.3));
					}
					return c == '!' ? new Space(0) : new TextBox(String.valueOf(c), size);
				}
				UNKNOWN.add(cmd);   // 1.6: tests fail on any command the renderer doesn't know (like the old "ldots")
				return new TextBox(cmd, size);
		}
	}

	/** Commands seen that the renderer doesn't support (should always stay empty). */
	static final java.util.Set<String> UNKNOWN = java.util.Collections.synchronizedSet(new java.util.TreeSet<>());
}
