package roadToQuant;

import java.awt.Color;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.util.Arrays;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Set;

import javax.swing.JComponent;
import javax.swing.Timer;

/** The solution with the current line lit up. In preview mode the code is hidden behind bars, but the light still moves. */
final class CodeView extends JComponent {

	private static final long serialVersionUID = 1L;
	private static final Set<String> KW = new HashSet<>(Arrays.asList("abstract", "boolean", "break", "byte", "case", "catch", "char", "class",
			"continue", "default", "do", "double", "else", "extends", "final", "finally", "float", "for", "if", "implements", "import", "instanceof",
			"int", "interface", "long", "new", "null", "private", "protected", "public", "return", "short", "static", "super", "switch", "this",
			"throw", "throws", "true", "false", "try", "void", "while", "var"));

	private String[] lines = new String[0];
	private boolean hidden;
	private int line = -1;
	private int span;
	private String title = "Solution";
	private double shown = -1;
	private double offset;
	private double offsetTarget;
	private boolean manual;
	private final Timer timer = new Timer(16, e -> tick());

	CodeView()
	{
		setOpaque(true);
		addMouseWheelListener(e -> {
			manual = true;
			offsetTarget = Math.max(0, Math.min(maxOffset(), offsetTarget + e.getPreciseWheelRotation() * 40));
			wake();
		});
	}

	void setCode(String code, boolean hidden)
	{
		this.lines = code == null ? new String[0] : code.replace("\t", "    ").split("\n", -1);
		this.hidden = hidden;
		layoutW = -1;
		line = -1;
		shown = -1;
		offset = 0;
		offsetTarget = 0;
		repaint();
	}

	void setLine(int l)
	{
		if (l == line && span == 0)
		{
			return;
		}
		line = l;
		span = 0;
		manual = false;
		if (shown < 0)
		{
			shown = l;
		}
		wake();
	}

	void setTitle(String t)
	{
		title = t;
		repaint();
	}

	/** Lights up lines a to b (0-based, inclusive). */
	void setRange(int a, int b)
	{
		setLine(a);
		span = Math.max(0, b - a);
		repaint();
	}

	private int lineH()
	{
		return 20;
	}

	/** First visual row of each line (plus the total at the end) for the current width. */
	private int[] rowStart = new int[0];
	private java.util.List<java.util.List<String>> wrapped = new java.util.ArrayList<>();
	private int layoutW = -1;

	private void layoutRows()
	{
		int W = getWidth();
		if (W == layoutW && rowStart.length == lines.length + 1)
		{
			return;
		}
		layoutW = W;
		int cw = Math.max(1, getFontMetrics(Theme.mono(12)).charWidth('m'));
		int max = Math.max(16, (W - 30 - 14) / cw);
		rowStart = new int[lines.length + 1];
		wrapped = new java.util.ArrayList<>();
		int r = 0;
		for (int i = 0; i < lines.length; i++)
		{
			rowStart[i] = r;
			java.util.List<String> w = hidden ? java.util.Collections.singletonList(lines[i]) : wrapCode(lines[i], max);
			wrapped.add(w);
			r += w.size();
		}
		rowStart[lines.length] = r;
	}

	private double rowOf(double line)
	{
		layoutRows();
		if (line < 0 || lines.length == 0)
		{
			return line;
		}
		int i = (int) Math.floor(line);
		double f = line - i;
		i = Math.min(i, lines.length - 1);
		int next = Math.min(lines.length, i + 1);
		return rowStart[i] + f * (rowStart[next] - rowStart[i]);
	}

	private int rowsOf(int line)
	{
		layoutRows();
		return line < 0 || line >= lines.length ? 1 : rowStart[line + 1] - rowStart[line];
	}

	private int top()
	{
		return 40;
	}

	private double maxOffset()
	{
		layoutRows();
		return Math.max(0, rowStart[lines.length] * lineH() + top() + 16 - getHeight());
	}

	private void wake()
	{
		if (!timer.isRunning())
		{
			timer.start();
		}
	}

	private void tick()
	{
		if (line >= 0)
		{
			shown += (line - shown) * 0.25;
			if (!manual)
			{
				double y = rowOf(line) * lineH();
				double view = getHeight() - top() - 20;
				if (y - offsetTarget < view * 0.25 || y - offsetTarget > view * 0.7)
				{
					offsetTarget = Math.max(0, Math.min(maxOffset(), y - view * 0.4));
				}
			}
		}
		offset += (offsetTarget - offset) * 0.25;
		repaint();
		if (Math.abs(line - shown) < 0.01 && Math.abs(offsetTarget - offset) < 0.5)
		{
			shown = line;
			offset = offsetTarget;
			timer.stop();
		}
	}

	@Override
	protected void paintComponent(Graphics g0)
	{
		Graphics2D g = Theme.smooth(g0.create());
		int W = getWidth();
		int H = getHeight();
		g.setColor(Theme.EDITOR);
		g.fillRect(0, 0, W, H);
		Font f = Theme.mono(12);
		FontMetrics m = g.getFontMetrics(f);
		int cw = m.charWidth('m');
		g.setClip(0, top() - 6, W, H - top() + 6);
		int gutter = 30;
		layoutRows();
		if (shown >= 0)
		{
			double y = top() + rowOf(shown) * lineH() - offset;
			int hh = lineH() * (line >= 0 ? rowsOf(line) : 1);
			if (line >= 0 && span > 0 && line < lines.length)
			{
				hh = lineH() * (rowStart[Math.min(lines.length, line + span + 1)] - rowStart[line]);
			}
			g.setColor(new Color(Theme.GLOW.getRed(), Theme.GLOW.getGreen(), Theme.GLOW.getBlue(), 46));
			g.fillRoundRect(4, (int) y - 2, W - 8, hh, 8, 8);
			g.setColor(Theme.GLOW);
			g.fillRoundRect(4, (int) y - 2, 4, hh, 4, 4);
		}
		for (int i = 0; i < lines.length; i++)
		{
			int y = (int) (top() + rowStart[i] * lineH() - offset);
			if (y < top() - lineH() || y > H + lineH())
			{
				continue;
			}
			g.setFont(Theme.mono(11));
			g.setColor(new Color(80, 94, 118));
			String num = String.valueOf(i + 1);
			g.drawString(num, gutter - 8 - g.getFontMetrics().stringWidth(num), y + 13);
			String s = lines[i];
			if (hidden)
			{
				int ind = 0;
				while (ind < s.length() && s.charAt(ind) == ' ')
				{
					ind++;
				}
				int len = Math.min(s.trim().length(), 56);
				if (len > 0)
				{
					g.setColor(new Color(60, 74, 98, i == line ? 230 : 150));
					g.fillRoundRect(gutter + ind * cw, y + 4, Math.max(cw, Math.min(len * cw, W - gutter - ind * cw - 14)), 10, 8, 8);
				}
				continue;
			}
			java.util.List<String> rows = wrapped.get(i);
			for (int k = 0; k < rows.size(); k++)
			{
				drawLine(g, rows.get(k), gutter, y + 14 + k * lineH(), f, cw);
			}
		}
		g.setClip(null);
		g.setColor(Theme.EDITOR);
		g.fillRect(0, 0, W, top() - 6);
		g.setFont(Theme.font(13, true));
		g.setColor(Theme.MUTED);
		g.drawString(hidden ? title + "  (hidden until you solve it)" : title, 12, 24);
		g.setColor(Theme.LINE);
		g.fillRect(0, top() - 7, W, 1);
		g.dispose();
	}

	/**
	 * Splits a code line into rows of at most max characters, breaking after a space or punctuation when it can.
	 * Continuation rows are indented one level deeper than the line's own code.
	 */
	static java.util.List<String> wrapCode(String line, int max)
	{
		java.util.List<String> rows = new java.util.ArrayList<>();
		max = Math.max(12, max);
		if (line.length() <= max)
		{
			rows.add(line);
			return rows;
		}
		int lead = 0;
		while (lead < line.length() && line.charAt(lead) == ' ')
		{
			lead++;
		}
		String pad = " ".repeat(Math.min(lead + 4, max / 2));
		String rest = line;
		boolean first = true;
		while (true)
		{
			String cur = first ? rest : pad + rest;
			if (cur.length() <= max)
			{
				rows.add(cur);
				break;
			}
			int cut = -1;
			for (int i = max; i > (first ? lead : pad.length()) + 4; i--)
			{
				char ch = cur.charAt(i - 1);
				if (ch == ' ' || ch == ',' || ch == '(' || ch == ';' || ch == '.' || ch == '{')
				{
					cut = i;
					break;
				}
			}
			if (cut < 0)
			{
				cut = max;
			}
			rows.add(cur.substring(0, cut).replaceAll("\\s+$", ""));
			rest = cur.substring(cut).stripLeading();
			first = false;
			if (rest.isEmpty())
			{
				break;
			}
		}
		return rows;
	}

	static void drawLine(Graphics2D g, String s, int x, int y, Font f, int cw)
	{
		g.setFont(f);
		int i = 0;
		int n = s.length();
		while (i < n)
		{
			char c = s.charAt(i);
			int j;
			Color col;
			if (c == '/' && i + 1 < n && s.charAt(i + 1) == '/')
			{
				j = n;
				col = CodeEditor.C_COMMENT;
			}
			else if (c == '"' || c == '\'')
			{
				j = i + 1;
				while (j < n && s.charAt(j) != c)
				{
					if (s.charAt(j) == '\\')
					{
						j++;
					}
					j++;
				}
				j = Math.min(n, j + 1);
				col = CodeEditor.C_STRING;
			}
			else if (Character.isDigit(c))
			{
				j = i;
				while (j < n && (Character.isLetterOrDigit(s.charAt(j)) || s.charAt(j) == '_'))
				{
					j++;
				}
				col = CodeEditor.C_NUMBER;
			}
			else if (Character.isJavaIdentifierStart(c))
			{
				j = i;
				while (j < n && Character.isJavaIdentifierPart(s.charAt(j)))
				{
					j++;
				}
				String w = s.substring(i, j);
				col = KW.contains(w) ? CodeEditor.C_KEYWORD : Character.isUpperCase(c) ? CodeEditor.C_TYPE : Theme.TEXT;
			}
			else
			{
				j = i + 1;
				col = new Color(190, 200, 220);
			}
			g.setColor(col);
			g.drawString(s.substring(i, j), x + i * cw, y);
			i = j;
		}
	}

	// ==================================================================== variables

	/** Live variables; a value that just changed glows gold for a moment. */
	static final class VarsView extends JComponent {
		private static final long serialVersionUID = 1L;
		private LinkedHashMap<String, String> vars = new LinkedHashMap<>();
		private final Map<String, Long> changedAt = new HashMap<>();
		private final Timer timer = new Timer(30, e -> {
			repaint();
			boolean any = false;
			long now = System.currentTimeMillis();
			for (long t : changedAt.values())
			{
				any |= now - t < 900;
			}
			if (!any)
			{
				((Timer) e.getSource()).stop();
			}
		});

		VarsView()
		{
			setOpaque(true);
		}

		void setVars(LinkedHashMap<String, String> v)
		{
			LinkedHashMap<String, String> nv = v == null ? new LinkedHashMap<>() : v;
			long now = System.currentTimeMillis();
			for (Map.Entry<String, String> e : nv.entrySet())
			{
				if (!e.getValue().equals(vars.get(e.getKey())))
				{
					changedAt.put(e.getKey(), now);
				}
			}
			vars = nv;
			timer.start();
			repaint();
		}

		@Override
		protected void paintComponent(Graphics g0)
		{
			Graphics2D g = Theme.smooth(g0.create());
			int W = getWidth();
			g.setColor(Theme.BG2);
			g.fillRect(0, 0, W, getHeight());
			g.setFont(Theme.font(13, true));
			g.setColor(Theme.MUTED);
			g.drawString("Variables", 12, 22);
			int y = 34;
			long now = System.currentTimeMillis();
			Font f = Theme.mono(13);
			g.setFont(f);
			FontMetrics m = g.getFontMetrics();
			int nameW = 0;
			for (String k : vars.keySet())
			{
				nameW = Math.max(nameW, m.stringWidth(k));
			}
			nameW = Math.min(nameW, W / 2 - 20);
			if (vars.isEmpty())
			{
				g.setFont(Theme.font(12, false));
				g.setColor(Theme.MUTED);
				g.drawString("(none yet)", 12, y + 16);
			}
			for (Map.Entry<String, String> e : vars.entrySet())
			{
				if (y > getHeight() - 20)
				{
					break;
				}
				long age = now - changedAt.getOrDefault(e.getKey(), 0L);
				if (age < 900)
				{
					int a = (int) (90 * (1 - age / 900.0));
					g.setColor(new Color(250, 204, 21, a));
					g.fillRoundRect(6, y, W - 12, 22, 8, 8);
				}
				g.setFont(f);
				g.setColor(new Color(160, 172, 196));
				String k = e.getKey();
				if (m.stringWidth(k) > nameW)
				{
					k = Viz.clip(k, Math.max(3, nameW / m.charWidth('m')));
				}
				g.drawString(k, 14, y + 16);
				g.setColor(Theme.MUTED);
				g.drawString("=", 22 + nameW, y + 16);
				g.setColor(age < 900 ? Theme.GOLD : Theme.TEXT);
				String v = e.getValue();
				int room = (W - 44 - nameW) / Math.max(1, m.charWidth('m'));
				g.drawString(Viz.clip(v, Math.max(4, room)), 38 + nameW, y + 16);
				y += 24;
			}
			g.dispose();
		}
	}
}
