package roadToQuant;

import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Font;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.font.FontRenderContext;
import java.awt.geom.Line2D;
import java.awt.geom.Path2D;
import java.util.ArrayList;
import java.util.List;

/**
 * A small math typesetter for problem text. Plain text, with:
 * <ul>
 * <li>$...$ for math: x^2, x_i, x^{n+1}, \frac{a}{b}, \sqrt{x}, \int_{0}^{1}, \sum_{i=1}^{n}, \lim_{x \to 0}, \binom{n}{k},
 * \mat{1,2;3,4}, \vmat{...} (determinant bars), \bar{x}, \hat{p}, \vec{v}, \text{...}, Greek letters, \le \ge \ne \approx
 * \cdot \times \pm \to \infty \partial \nabla. Brackets grow to fit what's inside them.</li>
 * <li>`code` in a monospaced font, **bold** text, and a new line for every \n.</li>
 * </ul>
 * Lines wrap at spaces; a math piece never breaks across lines.
 */
final class MathText {

	private MathText()
	{
	}

	private static final FontRenderContext FRC = new FontRenderContext(null, true, true);

	// ------------------------------------------------------------------ boxes

	/** Something laid out: width, height above the baseline (asc) and below it (desc). */
	abstract static class Box {
		float w;
		float asc;
		float desc;

		abstract void draw(Graphics2D g, float x, float base);

		float h()
		{
			return asc + desc;
		}
	}

	static final class Glyph extends Box {
		final String text;
		final Font font;
		final Color color;

		Glyph(String text, Font font, Color color, float size)
		{
			this.text = text;
			this.font = font;
			this.color = color;
			w = (float) font.getStringBounds(text, FRC).getWidth();
			asc = size * 0.74f;
			desc = size * 0.24f;
		}

		@Override
		void draw(Graphics2D g, float x, float base)
		{
			g.setFont(font);
			g.setColor(color);
			g.drawString(text, x, base);
		}
	}

	static final class Space extends Box {
		Space(float w)
		{
			this.w = w;
		}

		@Override
		void draw(Graphics2D g, float x, float base)
		{
		}
	}

	static final class Row extends Box {
		final List<Box> items = new ArrayList<>();

		Row add(Box b)
		{
			if (b == null)
			{
				return this;
			}
			items.add(b);
			w += b.w;
			asc = Math.max(asc, b.asc);
			desc = Math.max(desc, b.desc);
			return this;
		}

		@Override
		void draw(Graphics2D g, float x, float base)
		{
			for (Box b : items)
			{
				b.draw(g, x, base);
				x += b.w;
			}
		}
	}

	/** base with a superscript and / or subscript. */
	static final class Scripts extends Box {
		final Box base;
		final Box sup;
		final Box sub;
		final float up;
		final float down;

		Scripts(Box base, Box sup, Box sub, float size)
		{
			this.base = base;
			this.sup = sup;
			this.sub = sub;
			float gap = size * 0.06f;
			up = sup == null ? 0 : Math.max(size * 0.42f, base.asc - sup.asc * 0.55f);
			down = sub == null ? 0 : Math.max(size * 0.22f, base.desc + (sub.asc * 0.35f) - size * 0.05f);
			w = base.w + gap + Math.max(sup == null ? 0 : sup.w, sub == null ? 0 : sub.w) + size * 0.04f;
			asc = Math.max(base.asc, sup == null ? 0 : up + sup.asc);
			desc = Math.max(base.desc, sub == null ? 0 : down + sub.desc);
		}

		@Override
		void draw(Graphics2D g, float x, float base0)
		{
			base.draw(g, x, base0);
			float sx = x + base.w + 1;
			if (sup != null)
			{
				sup.draw(g, sx, base0 - up);
			}
			if (sub != null)
			{
				sub.draw(g, sx, base0 + down);
			}
		}
	}

	static final class Frac extends Box {
		final Box num;
		final Box den;
		final float axis;
		final float gap;
		final Color color;
		final float size;

		Frac(Box num, Box den, float size, Color color)
		{
			this.num = num;
			this.den = den;
			this.size = size;
			this.color = color;
			axis = size * 0.28f;
			gap = size * 0.14f;
			w = Math.max(num.w, den.w) + size * 0.4f;
			asc = axis + gap + num.h();
			desc = den.h() + gap - axis;
		}

		@Override
		void draw(Graphics2D g, float x, float base)
		{
			float bar = base - axis;
			num.draw(g, x + (w - num.w) / 2, bar - gap - num.desc);
			den.draw(g, x + (w - den.w) / 2, bar + gap + den.asc);
			g.setColor(color);
			g.setStroke(new BasicStroke(Math.max(1f, size * 0.06f)));
			g.draw(new Line2D.Float(x + size * 0.1f, bar, x + w - size * 0.1f, bar));
			g.setStroke(new BasicStroke(1));
		}
	}

	static final class Sqrt extends Box {
		final Box in;
		final Color color;
		final float size;
		final float lead;

		Sqrt(Box in, float size, Color color)
		{
			this.in = in;
			this.size = size;
			this.color = color;
			lead = size * 0.62f;
			w = lead + in.w + size * 0.12f;
			asc = in.asc + size * 0.16f;
			desc = Math.max(in.desc, size * 0.1f);
		}

		@Override
		void draw(Graphics2D g, float x, float base)
		{
			in.draw(g, x + lead, base);
			float top = base - asc + 1;
			Path2D p = new Path2D.Float();
			p.moveTo(x + size * 0.05f, base - size * 0.32f);
			p.lineTo(x + size * 0.2f, base - size * 0.4f);
			p.lineTo(x + size * 0.36f, base + desc - 1);
			p.lineTo(x + lead - size * 0.06f, top);
			p.lineTo(x + w, top);
			g.setColor(color);
			g.setStroke(new BasicStroke(Math.max(1f, size * 0.065f), BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
			g.draw(p);
			g.setStroke(new BasicStroke(1));
		}
	}

	/** Sum / product / limit with limits above and below; integrals with limits beside. */
	static final class BigOp extends Box {
		final Box op;
		final Box over;
		final Box under;
		final boolean beside;
		final float size;

		BigOp(Box op, Box over, Box under, boolean beside, float size)
		{
			this.op = op;
			this.over = over;
			this.under = under;
			this.beside = beside;
			this.size = size;
			if (beside)
			{
				float lw = Math.max(over == null ? 0 : over.w, under == null ? 0 : under.w);
				w = op.w + lw + size * 0.12f;
				asc = Math.max(op.asc, over == null ? 0 : op.asc * 0.85f + over.asc * 0.4f);
				desc = Math.max(op.desc, under == null ? 0 : op.desc + under.h() * 0.55f);
			}
			else
			{
				w = Math.max(op.w, Math.max(over == null ? 0 : over.w, under == null ? 0 : under.w)) + size * 0.1f;
				asc = op.asc + (over == null ? 0 : over.h() + size * 0.08f);
				desc = op.desc + (under == null ? 0 : under.h() + size * 0.08f);
			}
		}

		@Override
		void draw(Graphics2D g, float x, float base)
		{
			if (beside)
			{
				op.draw(g, x, base);
				float lx = x + op.w + size * 0.02f;
				if (over != null)
				{
					over.draw(g, lx + size * 0.1f, base - op.asc * 0.85f + over.asc * 0.4f);
				}
				if (under != null)
				{
					under.draw(g, lx - size * 0.05f, base + op.desc + under.h() * 0.55f - under.desc);
				}
				return;
			}
			op.draw(g, x + (w - op.w) / 2, base);
			if (over != null)
			{
				over.draw(g, x + (w - over.w) / 2, base - op.asc - size * 0.08f - over.desc);
			}
			if (under != null)
			{
				under.draw(g, x + (w - under.w) / 2, base + op.desc + size * 0.08f + under.asc);
			}
		}
	}

	/** Brackets that grow to fit: ( ), [ ], | |. */
	static final class Delim extends Box {
		final Box in;
		final char open;
		final char close;
		final float size;
		final Color color;
		final boolean big;
		final float dw;

		Delim(Box in, char open, char close, float size, Color color, Font f)
		{
			this.in = in;
			this.open = open;
			this.close = close;
			this.size = size;
			this.color = color;
			big = in.h() > size * 1.6f;
			dw = big ? size * 0.38f : (float) f.getStringBounds("(", FRC).getWidth();
			w = in.w + (open == 0 ? 0 : dw) + (close == 0 ? 0 : dw) + (big ? size * 0.08f : 0);
			float axis = size * 0.28f;
			float half = Math.max(in.asc - axis, in.desc + axis) + (big ? size * 0.1f : 0);
			asc = big ? axis + half : Math.max(in.asc, size * 0.74f);
			desc = big ? half - axis : Math.max(in.desc, size * 0.24f);
			this.f = f;
		}

		private final Font f;

		@Override
		void draw(Graphics2D g, float x, float base)
		{
			float ix = x + (open == 0 ? 0 : dw) + (big ? size * 0.04f : 0);
			in.draw(g, ix, base);
			if (!big)
			{
				g.setFont(f);
				g.setColor(color);
				if (open != 0)
				{
					g.drawString(String.valueOf(open), x, base);
				}
				if (close != 0)
				{
					g.drawString(String.valueOf(close), ix + in.w + (big ? size * 0.04f : 0), base);
				}
				return;
			}
			float top = base - asc;
			float bot = base + desc;
			g.setColor(color);
			g.setStroke(new BasicStroke(Math.max(1.1f, size * 0.07f), BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
			if (open != 0)
			{
				shape(g, open, x + size * 0.06f, top, dw - size * 0.12f, bot - top, true);
			}
			if (close != 0)
			{
				shape(g, close, ix + in.w + size * 0.04f + size * 0.06f, top, dw - size * 0.12f, bot - top, false);
			}
			g.setStroke(new BasicStroke(1));
		}

		private void shape(Graphics2D g, char c, float x, float top, float w, float h, boolean left)
		{
			Path2D p = new Path2D.Float();
			if (c == '(' || c == ')')
			{
				float a = left ? x + w : x;
				float b = left ? x : x + w;
				p.moveTo(a, top);
				p.quadTo(b - (left ? -w * 0.1f : w * 0.1f), top + h / 2, a, top + h);
			}
			else if (c == '[' || c == ']')
			{
				float a = left ? x + w : x;
				float b = left ? x + w * 0.3f : x + w * 0.7f;
				p.moveTo(a, top);
				p.lineTo(b, top);
				p.lineTo(b, top + h);
				p.lineTo(a, top + h);
			}
			else
			{
				p.moveTo(x + w / 2, top);
				p.lineTo(x + w / 2, top + h);
			}
			g.draw(p);
		}
	}

	static final class Matrix extends Box {
		final Box[][] cells;
		final float[] colW;
		final float[] rowAsc;
		final float[] rowDesc;
		final float gapX;
		final float gapY;

		Matrix(Box[][] cells, float size)
		{
			this.cells = cells;
			int cols = 0;
			for (Box[] r : cells)
			{
				cols = Math.max(cols, r.length);
			}
			colW = new float[cols];
			rowAsc = new float[cells.length];
			rowDesc = new float[cells.length];
			for (int i = 0; i < cells.length; i++)
			{
				for (int j = 0; j < cells[i].length; j++)
				{
					colW[j] = Math.max(colW[j], cells[i][j].w);
					rowAsc[i] = Math.max(rowAsc[i], cells[i][j].asc);
					rowDesc[i] = Math.max(rowDesc[i], cells[i][j].desc);
				}
			}
			gapX = size * 0.8f;
			gapY = size * 0.28f;
			float tw = 0;
			for (float c : colW)
			{
				tw += c;
			}
			w = tw + gapX * Math.max(0, cols - 1);
			float th = 0;
			for (int i = 0; i < cells.length; i++)
			{
				th += rowAsc[i] + rowDesc[i];
			}
			th += gapY * Math.max(0, cells.length - 1);
			float axis = size * 0.28f;
			asc = th / 2 + axis;
			desc = th / 2 - axis;
		}

		@Override
		void draw(Graphics2D g, float x, float base)
		{
			float y = base - asc;
			for (int i = 0; i < cells.length; i++)
			{
				float bl = y + rowAsc[i];
				float cx = x;
				for (int j = 0; j < cells[i].length; j++)
				{
					Box c = cells[i][j];
					c.draw(g, cx + (colW[j] - c.w) / 2, bl);
					cx += colW[j] + gapX;
				}
				y += rowAsc[i] + rowDesc[i] + gapY;
			}
		}
	}

	/** A bar, hat or arrow over something. */
	static final class Accent extends Box {
		final Box in;
		final String kind;
		final float size;
		final Color color;

		Accent(Box in, String kind, float size, Color color)
		{
			this.in = in;
			this.kind = kind;
			this.size = size;
			this.color = color;
			w = in.w;
			asc = in.asc + size * 0.2f;
			desc = in.desc;
		}

		@Override
		void draw(Graphics2D g, float x, float base)
		{
			in.draw(g, x, base);
			float y = base - in.asc - size * 0.08f;
			g.setColor(color);
			g.setStroke(new BasicStroke(Math.max(1f, size * 0.06f), BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
			float x1 = x + size * 0.06f;
			float x2 = x + w - size * 0.02f;
			if (kind.equals("hat"))
			{
				float m = (x1 + x2) / 2;
				g.draw(new Line2D.Float(m - size * 0.2f, y + size * 0.06f, m, y - size * 0.08f));
				g.draw(new Line2D.Float(m, y - size * 0.08f, m + size * 0.2f, y + size * 0.06f));
			}
			else
			{
				g.draw(new Line2D.Float(x1, y, x2, y));
				if (kind.equals("vec"))
				{
					g.draw(new Line2D.Float(x2 - size * 0.14f, y - size * 0.09f, x2, y));
					g.draw(new Line2D.Float(x2 - size * 0.14f, y + size * 0.09f, x2, y));
				}
			}
			g.setStroke(new BasicStroke(1));
		}
	}

	// ------------------------------------------------------------------ math parsing

	private static final String[] FUNCS = { "arcsin", "arccos", "arctan", "sinh", "cosh", "tanh", "sin", "cos", "tan", "sec", "csc", "cot", "ln", "log",
			"exp", "max", "min", "det", "Var", "Cov", "Corr", "SD", "SE", "Phi", "gcd", "lcm" };

	private static final java.util.Map<String, String> SYMBOLS = new java.util.HashMap<>();

	static
	{
		String[][] s = { { "alpha", "α" }, { "beta", "β" }, { "gamma", "γ" }, { "delta", "δ" }, { "epsilon", "ε" }, { "theta", "θ" }, { "lambda", "λ" },
				{ "mu", "μ" }, { "sigma", "σ" }, { "rho", "ρ" }, { "pi", "π" }, { "phi", "φ" }, { "omega", "ω" }, { "tau", "τ" }, { "nu", "ν" },
				{ "Delta", "Δ" }, { "Sigma", "Σ" }, { "Phi", "Φ" }, { "Omega", "Ω" }, { "Gamma", "Γ" }, { "Lambda", "Λ" }, { "Pi", "Π" },
				{ "to", "→" }, { "infty", "∞" }, { "le", "≤" }, { "ge", "≥" }, { "ne", "≠" }, { "approx", "≈" }, { "cdot", "·" }, { "times", "×" },
				{ "pm", "±" }, { "partial", "∂" }, { "nabla", "∇" }, { "in", "∈" }, { "sim", "∼" }, { "ldots", "…" }, { "dots", "…" }, { "cdots", "⋯" },
				{ "Rightarrow", "⇒" }, { "iff", "⇔" }, { "mid", "|" }, { "perp", "⊥" }, { "circ", "∘" }, { "deg", "°" }, { "prime", "′" },
				{ "cap", "∩" }, { "cup", "∪" }, { "emptyset", "∅" }, { "neg", "¬" }, { "equiv", "≡" }, { "propto", "∝" }, { "div", "÷" },
				{ "land", "∧" }, { "lor", "∨" }, { "lnot", "¬" }, { "leftrightarrow", "↔" }, { "oplus", "⊕" }, { "forall", "∀" }, { "exists", "∃" },
				{ "subseteq", "⊆" }, { "subset", "⊂" }, { "setminus", "∖" }, { "notin", "∉" }, { "lfloor", "⌊" }, { "rfloor", "⌋" }, { "lceil", "⌈" },
				{ "rceil", "⌉" } };
		for (String[] p : s)
		{
			SYMBOLS.put(p[0], p[1]);
		}
	}

	private static final String RELATIONS = "=<>≤≥≠≈→⇒⇔∼∈≡∝↔⊆⊂∉";
	private static final String BINARY = "+−-×·±÷∩∪∧∨⊕∖";

	private static final class MathParser {
		final String s;
		int i;
		final float size;
		final Color color;
		final Font italic;
		final Font roman;

		MathParser(String s, float size, Color color)
		{
			this.s = s;
			this.size = size;
			this.color = color;
			italic = new Font("Serif", Font.ITALIC, Math.round(size * 1.1f)).deriveFont(size * 1.1f);
			roman = new Font("Serif", Font.PLAIN, Math.round(size * 1.1f)).deriveFont(size * 1.1f);
		}

		MathParser sub(String text, float scale)
		{
			return new MathParser(text, Math.max(8.5f, size * scale), color);
		}

		Glyph it(String t)
		{
			return new Glyph(t, italic, color, size);
		}

		Glyph rm(String t)
		{
			return new Glyph(t, roman, color, size);
		}

		Row list(char stop)
		{
			Row r = new Row();
			Box prev = null;
			while (i < s.length())
			{
				char c = s.charAt(i);
				if (c == stop)
				{
					i++;
					return r;
				}
				Box a = atom(prev);
				if (a == null)
				{
					continue;
				}
				a = scripts(a);
				r.add(a);
				prev = a;
			}
			return r;
		}

		/** The next piece: a group, command, letter, number or symbol. */
		Box atom(Box prev)
		{
			char c = s.charAt(i);
			if (c == ' ')
			{
				i++;
				return null;
			}
			if (c == '{')
			{
				i++;
				return list('}');
			}
			if (c == '\\')
			{
				return command(prev);
			}
			if (Character.isLetter(c))
			{
				for (String f : FUNCS)
				{
					if (s.startsWith(f, i) && (i + f.length() >= s.length() || !Character.isLetter(s.charAt(i + f.length())) || f.length() > 2))
					{
						i += f.length();
						Row r = new Row().add(rm(f));
						if (i < s.length() && s.charAt(i) != '(' && s.charAt(i) != '^' && s.charAt(i) != '_')
						{
							r.add(new Space(size * 0.18f));
						}
						return r;
					}
				}
				i++;
				Row r = new Row().add(it(String.valueOf(c)));
				r.add(new Space(size * 0.05f));
				return r;
			}
			if (Character.isDigit(c) || (c == '.' && i + 1 < s.length() && Character.isDigit(s.charAt(i + 1))))
			{
				int st = i;
				while (i < s.length() && (Character.isDigit(s.charAt(i)) || s.charAt(i) == '.' || (s.charAt(i) == ',' && i + 3 < s.length()
						&& Character.isDigit(s.charAt(i + 1)) && Character.isDigit(s.charAt(i + 2)) && Character.isDigit(s.charAt(i + 3)))))
				{
					i++;
				}
				return rm(s.substring(st, i));
			}
			if (c == '(' || c == '[')
			{
				int close = match(i, c, c == '(' ? ')' : ']');
				if (close > 0)
				{
					MathParser in = new MathParser(s.substring(i + 1, close), size, color);
					Row inner = in.list((char) 0);
					i = close + 1;
					return new Delim(inner, c, c == '(' ? ')' : ']', size, color, roman);
				}
			}
			if (c == '|')
			{
				int close = s.indexOf('|', i + 1);
				int paren = s.indexOf(')', i + 1);
				if (close > 0 && (paren < 0 || close < paren))
				{
					MathParser in = new MathParser(s.substring(i + 1, close), size, color);
					Row inner = in.list((char) 0);
					i = close + 1;
					return new Delim(inner, '|', '|', size, color, roman);
				}
			}
			i++;
			if (c == '\'')
			{
				return rm("′");
			}
			if (c == '-')
			{
				c = '−';
			}
			if (c == '*')
			{
				c = '·';
			}
			String t = String.valueOf(c);
			boolean unary = c == '−' && (prev == null || isOp(prev));
			if (RELATIONS.indexOf(c) >= 0)
			{
				return new Row().add(new Space(size * 0.28f)).add(op(rm(t))).add(new Space(size * 0.28f));
			}
			if (BINARY.indexOf(c) >= 0 && !unary)
			{
				return new Row().add(new Space(size * 0.2f)).add(op(rm(t))).add(new Space(size * 0.2f));
			}
			if (c == ',' || c == ';')
			{
				return new Row().add(rm(t)).add(new Space(size * 0.22f));
			}
			return rm(t);
		}

		private final java.util.Set<Box> ops = new java.util.HashSet<>();

		Box op(Box b)
		{
			ops.add(b);
			return b;
		}

		boolean isOp(Box b)
		{
			if (b instanceof Row)
			{
				for (Box x : ((Row) b).items)
				{
					if (ops.contains(x))
					{
						return true;
					}
				}
			}
			return ops.contains(b);
		}

		int match(int from, char open, char close)
		{
			int depth = 0;
			for (int k = from; k < s.length(); k++)
			{
				char c = s.charAt(k);
				if (c == '\\' && k + 1 < s.length())
				{
					k++;
					continue;
				}
				if (c == open)
				{
					depth++;
				}
				else if (c == close)
				{
					depth--;
					if (depth == 0)
					{
						return k;
					}
				}
			}
			return -1;
		}

		/** {...} or the next single thing. */
		Box arg(float scale)
		{
			while (i < s.length() && s.charAt(i) == ' ')
			{
				i++;
			}
			if (i >= s.length())
			{
				return new Space(0);
			}
			if (s.charAt(i) == '{')
			{
				int close = match(i, '{', '}');
				if (close < 0)
				{
					close = s.length();
				}
				MathParser p = sub(s.substring(i + 1, Math.min(close, s.length())), scale);
				i = Math.min(s.length(), close + 1);
				return p.list((char) 0);
			}
			MathParser p = sub(s.substring(i), scale);
			Box b = p.atom(null);
			i += p.i;
			return b == null ? new Space(0) : b;
		}

		String rawArg()
		{
			while (i < s.length() && s.charAt(i) == ' ')
			{
				i++;
			}
			if (i < s.length() && s.charAt(i) == '{')
			{
				int close = match(i, '{', '}');
				String t = s.substring(i + 1, close < 0 ? s.length() : close);
				i = close < 0 ? s.length() : close + 1;
				return t;
			}
			return i < s.length() ? String.valueOf(s.charAt(i++)) : "";
		}

		Box scripts(Box base)
		{
			Box sup = null;
			Box sub = null;
			while (i < s.length() && (s.charAt(i) == '^' || s.charAt(i) == '_'))
			{
				char c = s.charAt(i++);
				Box a = arg(0.7f);
				if (c == '^')
				{
					sup = a;
				}
				else
				{
					sub = a;
				}
			}
			if (sup == null && sub == null)
			{
				return base;
			}
			if (base instanceof BigOpHolder)
			{
				BigOpHolder h = (BigOpHolder) base;
				return new BigOp(h.op, sup, sub, h.beside, size);
			}
			return new Scripts(base, sup, sub, size);
		}

		Box command(Box prev)
		{
			i++;
			int st = i;
			while (i < s.length() && Character.isLetter(s.charAt(i)))
			{
				i++;
			}
			String name = s.substring(st, i);
			if (name.isEmpty() && i < s.length())
			{
				char c = s.charAt(i++);
				if (c == ',')
				{
					return new Space(size * 0.17f);
				}
				if (c == ';')
				{
					return new Space(size * 0.3f);
				}
				if (c == '!')
				{
					return new Space(-size * 0.1f);
				}
				return rm(String.valueOf(c));
			}
			switch (name)
			{
			case "frac":
			case "dfrac":
			{
				Box a = arg(name.equals("dfrac") ? 1f : 0.88f);
				Box b = arg(name.equals("dfrac") ? 1f : 0.88f);
				return new Frac(a, b, size, color);
			}
			case "binom":
			{
				Box a = arg(0.88f);
				Box b = arg(0.88f);
				Matrix m = new Matrix(new Box[][] { { a }, { b } }, size * 0.8f);
				return new Delim(m, '(', ')', size, color, roman);
			}
			case "sqrt":
				return new Sqrt(arg(1f), size, color);
			case "text":
			case "mathrm":
			case "textbf":
			{
				String t = rawArg();
				Font f = new Font(Theme.font(12, false).getFamily(), name.equals("textbf") ? Font.BOLD : Font.PLAIN, 1).deriveFont(size);
				return new Glyph(t, f, color, size);
			}
			case "bar":
			case "overline":
				return new Accent(arg(1f), "bar", size, color);
			case "hat":
				return new Accent(arg(1f), "hat", size, color);
			case "vec":
				return new Accent(arg(1f), "vec", size, color);
			case "mat":
			case "vmat":
			{
				String body = rawArg();
				String[] rows = body.split(";");
				Box[][] cells = new Box[rows.length][];
				for (int r = 0; r < rows.length; r++)
				{
					String[] cs = rows[r].split(",");
					cells[r] = new Box[cs.length];
					for (int k = 0; k < cs.length; k++)
					{
						cells[r][k] = new MathParser(cs[k].trim(), size, color).list((char) 0);
					}
				}
				Matrix m = new Matrix(cells, size);
				return name.equals("vmat") ? new Delim(m, '|', '|', size, color, roman) : new Delim(m, '[', ']', size, color, roman);
			}
			case "sum":
			case "prod":
			{
				float big = size * 1.45f;
				Glyph g = new Glyph(name.equals("sum") ? "∑" : "∏", roman.deriveFont(big * 1.1f), color, big);
				g.asc = size * 0.95f;
				g.desc = size * 0.35f;
				return new BigOpHolder(g, false);
			}
			case "int":
			{
				float big = size * 1.6f;
				Glyph g = new Glyph("∫", roman.deriveFont(big * 1.05f), color, big);
				g.asc = size * 1.05f;
				g.desc = size * 0.4f;
				return new BigOpHolder(g, true);
			}
			case "lim":
			case "max":
			case "min":
				return new BigOpHolder(rm(name), false);
			case "left":
			case "right":
			case "displaystyle":
				return null;
			case "quad":
				return new Space(size);
			case "bmod":
				return new Row().add(new Space(size * 0.28f)).add(op(rm("mod"))).add(new Space(size * 0.28f));
			case "pmod":
			{
				Box m = arg(1f);
				return new Row().add(new Space(size * 0.35f)).add(new Delim(new Row().add(rm("mod")).add(new Space(size * 0.22f)).add(m), '(', ')', size, color, roman));
			}
			default:
				if (SYMBOLS.containsKey(name))
				{
					String t = SYMBOLS.get(name);
					if (RELATIONS.contains(t))
					{
						return new Row().add(new Space(size * 0.28f)).add(op(rm(t))).add(new Space(size * 0.28f));
					}
					if (BINARY.contains(t))
					{
						return new Row().add(new Space(size * 0.2f)).add(op(rm(t))).add(new Space(size * 0.2f));
					}
					boolean lower = Character.isLowerCase(name.charAt(0)) && t.length() == 1 && Character.isLetter(t.charAt(0));
					return lower ? it(t) : rm(t);
				}
				for (String f : FUNCS)
				{
					if (f.equals(name))
					{
						return new Row().add(rm(f)).add(new Space(size * 0.22f));
					}
				}
				return rm("\\" + name);
			}
		}
	}

	/** A big operator waiting for its limits. */
	private static final class BigOpHolder extends Box {
		final Box op;
		final boolean beside;

		BigOpHolder(Box op, boolean beside)
		{
			this.op = op;
			this.beside = beside;
			w = op.w + 2;
			asc = op.asc;
			desc = op.desc;
		}

		@Override
		void draw(Graphics2D g, float x, float base)
		{
			op.draw(g, x, base);
		}
	}

	/** Lays out one math expression (no $ signs). */
	static Box math(String src, float size, Color color)
	{
		return new MathParser(src, size, color).list((char) 0);
	}

	// ------------------------------------------------------------------ paragraphs

	/** Laid-out text: lines of pieces, ready to draw. */
	static final class Para {
		final List<List<Box>> lines = new ArrayList<>();
		final List<float[]> xs = new ArrayList<>();
		final List<float[]> metrics = new ArrayList<>(); // {asc, desc}
		/** For each chunk (in reading order, across paragraphs): {line, index in that line}. */
		final List<int[]> chunkAt = new ArrayList<>();
		float width;
		float height;
		float lineGap;

		/** The box around chunk k when drawn at (x, y top): {x, y, w, h}, or null. */
		float[] chunkBox(int k, float x, float y)
		{
			if (k < 0 || k >= chunkAt.size())
			{
				return null;
			}
			int[] at = chunkAt.get(k);
			if (at == null)
			{
				return null;
			}
			float top = y;
			for (int i = 0; i < at[0]; i++)
			{
				float[] m = metrics.get(i);
				top += m[0] + m[1] + lineGap;
			}
			float[] m = metrics.get(at[0]);
			Box b = lines.get(at[0]).get(at[1]);
			float base = top + m[0];
			float a = Math.max(b.asc, m[0] * 0.8f);
			float d = Math.max(b.desc, m[1] * 0.8f);
			return new float[] { x + xs.get(at[0])[at[1]], base - a, b.w, a + d };
		}

		/** A soft rounded highlight behind chunk k. */
		void highlight(Graphics2D g, float x, float y, int k, Color c)
		{
			float[] r = chunkBox(k, x, y);
			if (r == null)
			{
				return;
			}
			float pad = 3;
			g.setColor(c);
			g.fill(new java.awt.geom.RoundRectangle2D.Float(r[0] - pad, r[1] - 1, r[2] + 2 * pad, r[3] + 2, 8, 8));
			// a firmer line under it, so the eye can follow even in a long paragraph
			g.setColor(new Color(c.getRed(), c.getGreen(), c.getBlue(), Math.min(255, c.getAlpha() * 3)));
			g.fill(new java.awt.geom.RoundRectangle2D.Float(r[0] - pad + 2, r[1] + r[3] + 1, r[2] + 2 * pad - 4, 2.2f, 2, 2));
		}

		void draw(Graphics2D g, float x, float y)
		{
			Object fm = g.getRenderingHint(RenderingHints.KEY_FRACTIONALMETRICS);
			g.setRenderingHint(RenderingHints.KEY_FRACTIONALMETRICS, RenderingHints.VALUE_FRACTIONALMETRICS_ON);
			g.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
			float top = y;
			for (int k = 0; k < lines.size(); k++)
			{
				float[] m = metrics.get(k);
				float base = top + m[0];
				List<Box> line = lines.get(k);
				float[] lx = xs.get(k);
				for (int j = 0; j < line.size(); j++)
				{
					line.get(j).draw(g, x + lx[j], base);
				}
				top += m[0] + m[1] + lineGap;
			}
			if (fm != null)
			{
				g.setRenderingHint(RenderingHints.KEY_FRACTIONALMETRICS, fm);
			}
		}
	}

	/** Lays out text with $math$, `code` and **bold** into lines no wider than maxWidth. */
	static Para layout(String src, float size, Color color, float maxWidth)
	{
		Para p = new Para();
		p.lineGap = size * 0.42f;
		Font text = Theme.font(Math.round(size), false).deriveFont(size);
		Font bold = Theme.font(Math.round(size), true).deriveFont(size);
		Font mono = Theme.mono(Math.round(size * 0.92f)).deriveFont(size * 0.92f);
		float space = (float) text.getStringBounds(" ", FRC).getWidth();
		for (String para : (src == null ? "" : src).split("\n", -1))
		{
			List<Box> chunks = chunks(para, size, color, text, bold, mono);
			List<Box> line = new ArrayList<>();
			List<Float> lx = new ArrayList<>();
			float x = 0;
			for (Box c : chunks)
			{
				if (c instanceof Space && c.w == -1)
				{
					p.chunkAt.add(null);
					continue;
				}
				float nx = line.isEmpty() ? 0 : x + space;
				if (!line.isEmpty() && nx + c.w > maxWidth)
				{
					flush(p, line, lx, size);
					line = new ArrayList<>();
					lx = new ArrayList<>();
					nx = 0;
				}
				p.chunkAt.add(new int[] { p.lines.size(), line.size() });
				line.add(c);
				lx.add(nx);
				x = nx + c.w;
				p.width = Math.max(p.width, x);
			}
			flush(p, line, lx, size);
		}
		float h = 0;
		for (float[] m : p.metrics)
		{
			h += m[0] + m[1];
		}
		p.height = h + p.lineGap * Math.max(0, p.metrics.size() - 1);
		return p;
	}

	private static void flush(Para p, List<Box> line, List<Float> lx, float size)
	{
		float a = size * 0.74f;
		float d = size * 0.24f;
		for (Box b : line)
		{
			a = Math.max(a, b.asc);
			d = Math.max(d, b.desc);
		}
		float[] xs = new float[lx.size()];
		for (int k = 0; k < xs.length; k++)
		{
			xs[k] = lx.get(k);
		}
		p.lines.add(line);
		p.xs.add(xs);
		p.metrics.add(new float[] { a, d });
	}

	/** One chunk's source text, and whether it starts inside **bold**. */
	static final class Src {
		final String text;
		final boolean bold;

		Src(String text, boolean bold)
		{
			this.text = text;
			this.bold = bold;
		}
	}

	/**
	 * Splits one paragraph at spaces that aren't inside $math$ or `code`. Each piece becomes one unbreakable row when laid
	 * out, so these are also the units the read-aloud highlight moves over. Pieces that would draw nothing (only **) are
	 * dropped, but their bold switch carries on.
	 */
	static List<Src> splitChunks(String s)
	{
		List<Src> out = new ArrayList<>();
		StringBuilder cur = new StringBuilder();
		boolean bold = false;
		boolean startBold = false;
		int i = 0;
		while (i < s.length())
		{
			char c = s.charAt(i);
			if (c == '\\' && i + 1 < s.length() && s.charAt(i + 1) == '$')
			{
				cur.append("\\$");
				i += 2;
				continue;
			}
			if (c == '$' || c == '`')
			{
				int end = c == '$' ? closingDollar(s, i + 1) : s.indexOf('`', i + 1);
				if (end < 0)
				{
					end = s.length();
				}
				cur.append(s, i, Math.min(s.length(), end + 1));
				i = end + 1;
				continue;
			}
			if (c == '*' && i + 1 < s.length() && s.charAt(i + 1) == '*')
			{
				cur.append("**");
				bold = !bold;
				i += 2;
				continue;
			}
			if (c == ' ')
			{
				if (!cur.toString().replace("**", "").isEmpty())
				{
					out.add(new Src(cur.toString(), startBold));
				}
				cur.setLength(0);
				startBold = bold;
				i++;
				continue;
			}
			cur.append(c);
			i++;
		}
		if (!cur.toString().replace("**", "").isEmpty())
		{
			out.add(new Src(cur.toString(), startBold));
		}
		return out;
	}

	/** The chunk sources of a whole text (all its paragraphs), in the order layout numbers them. */
	static List<String> chunkTexts(String src)
	{
		List<String> out = new ArrayList<>();
		for (String para : (src == null ? "" : src).split("\n", -1))
		{
			for (Src c : splitChunks(para))
			{
				out.add(c.text);
			}
		}
		return out;
	}

	/** Splits a paragraph at spaces (not inside $math$ or `code`); each chunk is one unbreakable row. */
	private static List<Box> chunks(String s, float size, Color color, Font text, Font bold, Font mono)
	{
		List<Box> out = new ArrayList<>();
		for (Src src : splitChunks(s))
		{
			out.add(chunkRow(src, size, color, text, bold, mono));
		}
		return out;
	}

	private static Row chunkRow(Src src, float size, Color color, Font text, Font bold, Font mono)
	{
		String s = src.text;
		Row cur = new Row();
		StringBuilder word = new StringBuilder();
		boolean isBold = src.bold;
		Color codeColor = Theme.mix(color, Theme.ACCENT, 0.55);
		int i = 0;
		while (i < s.length())
		{
			char c = s.charAt(i);
			if (c == '\\' && i + 1 < s.length() && s.charAt(i + 1) == '$')
			{
				word.append('$');
				i += 2;
				continue;
			}
			if (c == '$')
			{
				int end = closingDollar(s, i + 1);
				if (end < 0)
				{
					end = s.length();
				}
				flushWord(cur, word, isBold ? bold : text, color, size);
				cur.add(math(tidy(s.substring(i + 1, end)), size, color));
				i = end + 1;
				continue;
			}
			if (c == '`')
			{
				int end = s.indexOf('`', i + 1);
				if (end < 0)
				{
					end = s.length();
				}
				flushWord(cur, word, isBold ? bold : text, color, size);
				cur.add(new Glyph(s.substring(i + 1, end), mono, codeColor, size));
				i = end + 1;
				continue;
			}
			if (c == '*' && i + 1 < s.length() && s.charAt(i + 1) == '*')
			{
				flushWord(cur, word, isBold ? bold : text, color, size);
				isBold = !isBold;
				i += 2;
				continue;
			}
			word.append(c);
			i++;
		}
		flushWord(cur, word, isBold ? bold : text, color, size);
		return cur;
	}

	/** The next $ that isn't written as \$. */
	private static final java.util.regex.Pattern PLUS_MINUS = java.util.regex.Pattern.compile("\\+\\s*-\\s*(?=[\\d\\w\\\\(])");
	private static final java.util.regex.Pattern MINUS_MINUS = java.util.regex.Pattern.compile("(?<=[\\w)}\\]|])\\s*-\\s*-\\s*(?=[\\d\\w\\\\(])");
	private static final java.util.regex.Pattern TIMES_NEG = java.util.regex.Pattern.compile("(\\\\cdot|\\\\times)\\s*-\\s*(\\d+(?:\\.\\d+)?(?![\\d.^])|[a-zA-Z](?![a-zA-Z^_]))");
	private static final java.util.regex.Pattern ONE_COEF = java.util.regex.Pattern.compile("(?<![\\d.\\w}^_\\\\])1(?=[a-zA-Z](?![a-zA-Z]))");
	private static final java.util.regex.Pattern POW_ONE = java.util.regex.Pattern.compile("(?<=[a-zA-Z)])\\^\\{1\\}");

	/**
	 * Cleans up generated math so it reads the way a person writes it: "a + -3" → "a - 3", "x - -2" → "x + 2",
	 * "4 \\cdot -3" → "4 \\cdot (-3)", "1x" → "x", "x^{1}" → "x". Every change keeps the value the same.
	 */
	static String tidy(String m)
	{
		if (m.indexOf('-') < 0 && m.indexOf('1') < 0)
		{
			return m;
		}
		String t = TIMES_NEG.matcher(m).replaceAll("$1 (-$2)");
		t = PLUS_MINUS.matcher(t).replaceAll("- ");
		t = MINUS_MINUS.matcher(t).replaceAll(" + ");
		t = ONE_COEF.matcher(t).replaceAll("");
		t = POW_ONE.matcher(t).replaceAll("");
		return t;
	}

	private static int closingDollar(String s, int from)
	{
		for (int k = from; k < s.length(); k++)
		{
			if (s.charAt(k) == '\\' && k + 1 < s.length())
			{
				k++;
				continue;
			}
			if (s.charAt(k) == '$')
			{
				return k;
			}
		}
		return -1;
	}

	private static void flushWord(Row cur, StringBuilder word, Font f, Color color, float size)
	{
		if (word.length() > 0)
		{
			cur.add(new Glyph(word.toString(), f, color, size));
			word.setLength(0);
		}
	}

	/** Draws text at (x, y top) wrapped to maxWidth; returns the height used. */
	static float draw(Graphics2D g, String src, float x, float y, float size, Color color, float maxWidth)
	{
		Para p = layout(src, size, color, maxWidth);
		p.draw(g, x, y);
		return p.height;
	}
}
