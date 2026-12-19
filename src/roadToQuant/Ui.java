package roadToQuant;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;

import javax.swing.BorderFactory;
import javax.swing.JComponent;
import javax.swing.JEditorPane;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTextArea;
import javax.swing.event.HyperlinkEvent;
import javax.swing.text.html.HTMLEditorKit;

/** Small shared widgets: HTML text panes, wrapping labels, chips, answer options, cards. */
final class Ui {

	private Ui()
	{
	}

	// ------------------------------------------------------------------ HTML text

	/** A read-only HTML pane in the dark theme. Links (href="#x") call onLink with "x". */
	static JEditorPane html(Color bg, java.util.function.Consumer<String> onLink)
	{
		JEditorPane p = new JEditorPane();
		p.setEditorKit(new HTMLEditorKit());
		p.setEditable(false);
		p.setOpaque(true);
		p.setBackground(bg);
		p.setBorder(BorderFactory.createEmptyBorder(10, 14, 14, 14));
		p.putClientProperty(JEditorPane.HONOR_DISPLAY_PROPERTIES, Boolean.TRUE);
		p.setFont(Theme.font(14, false));
		p.setForeground(Theme.TEXT);
		if (onLink != null)
		{
			p.addHyperlinkListener(e -> {
				if (e.getEventType() == HyperlinkEvent.EventType.ACTIVATED && e.getDescription() != null)
				{
					String d = e.getDescription();
					onLink.accept(d.startsWith("#") ? d.substring(1) : d);
				}
			});
		}
		return p;
	}

	static void setHtml(JEditorPane p, String body)
	{
		Color bg = p.getBackground();
		String css = "body { font-family: SansSerif; font-size: 13pt; color: " + Theme.hex(Theme.TEXT) + "; background: " + Theme.hex(bg) + "; }"
				+ "code { font-family: '" + Theme.monoFamily() + "'; font-size: 12pt; color: #7fdbca; }"
				+ "pre { font-family: '" + Theme.monoFamily() + "'; font-size: 12pt; color: #d6deeb; margin-top: 2px; margin-bottom: 6px; }"
				+ "h2 { font-size: 17pt; margin-top: 2px; margin-bottom: 6px; }"
				+ "h3 { font-size: 14pt; margin-top: 10px; margin-bottom: 4px; color: " + Theme.hex(Theme.ACCENT) + "; }"
				+ "p { margin-top: 0px; margin-bottom: 8px; }"
				+ "ul { margin-top: 0px; margin-bottom: 8px; margin-left: 18px; }"
				+ "li { margin-bottom: 3px; }"
				+ ".muted { color: " + Theme.hex(Theme.MUTED) + "; }"
				+ ".good { color: " + Theme.hex(Theme.GOOD) + "; }"
				+ ".bad { color: " + Theme.hex(Theme.BAD) + "; }"
				+ ".warn { color: " + Theme.hex(Theme.WARN) + "; }"
				+ ".accent { color: " + Theme.hex(Theme.ACCENT) + "; }"
				+ "a { color: " + Theme.hex(Theme.BLUE) + "; text-decoration: none; }"
				+ "td { padding: 3px 6px 3px 0px; vertical-align: top; }"
				+ ".label { color: " + Theme.hex(Theme.MUTED) + "; }";
		p.setText("<html><head><style>" + css + "</style></head><body>" + body + "</body></html>");
		p.setCaretPosition(0);
	}

	static String esc(String s)
	{
		return s == null ? "" : s.replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;");
	}

	/** The problem text format to HTML: `code`, "- " bullet lines, blank lines between paragraphs. */
	static String text(String s)
	{
		StringBuilder b = new StringBuilder();
		boolean inList = false;
		StringBuilder para = new StringBuilder();
		for (String line : s.split("\n", -1))
		{
			String t = line.trim();
			if (t.startsWith("- "))
			{
				flush(b, para);
				if (!inList)
				{
					b.append("<ul>");
					inList = true;
				}
				b.append("<li>").append(inline(t.substring(2))).append("</li>");
				continue;
			}
			if (inList)
			{
				b.append("</ul>");
				inList = false;
			}
			if (t.isEmpty())
			{
				flush(b, para);
			}
			else
			{
				if (para.length() > 0)
				{
					para.append("<br>");
				}
				para.append(inline(t));
			}
		}
		if (inList)
		{
			b.append("</ul>");
		}
		flush(b, para);
		return b.toString();
	}

	private static void flush(StringBuilder b, StringBuilder para)
	{
		if (para.length() > 0)
		{
			b.append("<p>").append(para).append("</p>");
			para.setLength(0);
		}
	}

	static String inline(String s)
	{
		String e = esc(s);
		StringBuilder b = new StringBuilder();
		boolean code = false;
		for (char c : e.toCharArray())
		{
			if (c == '`')
			{
				b.append(code ? "</code>" : "<code>");
				code = !code;
			}
			else
			{
				b.append(c);
			}
		}
		if (code)
		{
			b.append("</code>");
		}
		return b.toString();
	}

	// ------------------------------------------------------------------ labels

	static JLabel label(String s, Font f, Color c)
	{
		JLabel l = new JLabel(s);
		l.setFont(f);
		l.setForeground(c);
		return l;
	}

	/** A text area that wraps words and looks like a label. */
	static JTextArea wrap(String s, Font f, Color c)
	{
		JTextArea a = new JTextArea(s);
		a.setFont(f);
		a.setForeground(c);
		a.setOpaque(false);
		a.setEditable(false);
		a.setFocusable(false);
		a.setLineWrap(true);
		a.setWrapStyleWord(true);
		a.setBorder(null);
		a.setHighlighter(null);
		return a;
	}

	static JPanel row(int gap, JComponent... cs)
	{
		JPanel p = new JPanel(new FlowLayout(FlowLayout.LEFT, gap, 0));
		p.setOpaque(false);
		for (JComponent c : cs)
		{
			p.add(c);
		}
		return p;
	}

	/**
	 * Holds a vertical column at the top of a scroll pane so it keeps its natural height (no stretching),
	 * follows the scroll pane's width, and stays centered with a maximum width (0 = no maximum).
	 */
	static JPanel column(JComponent content, Color bg, int maxWidth)
	{
		JPanel holder = new JPanel(new BorderLayout()) {
			private static final long serialVersionUID = 1L;

			@Override
			public Dimension getPreferredSize()
			{
				Dimension d = super.getPreferredSize();
				if (getParent() != null && getParent().getWidth() > 0)
				{
					d.width = getParent().getWidth();
				}
				return d;
			}

			@Override
			public void doLayout()
			{
				int w = getWidth();
				int side = maxWidth > 0 ? Math.max(0, (w - maxWidth) / 2) : 0;
				java.awt.Insets in = getInsets();
				int cw = w - 2 * side - in.left - in.right;
				content.setSize(cw, Short.MAX_VALUE);   // lets wrapped text measure its height at this width
				content.doLayout();
				for (Component c : content.getComponents())
				{
					if (c instanceof java.awt.Container)
					{
						((java.awt.Container) c).doLayout();
					}
				}
				int h = content.getPreferredSize().height;
				content.setBounds(side + in.left, in.top, cw, h);
			}

			@Override
			public Dimension getMinimumSize()
			{
				return new Dimension(100, 100);
			}
		};
		holder.setBackground(bg);
		holder.add(content, BorderLayout.NORTH);
		return holder;
	}

	/** Height that a column of content needs at width w. */
	static int heightAt(JComponent content, int w)
	{
		content.setSize(w, Short.MAX_VALUE);
		content.doLayout();
		return content.getPreferredSize().height;
	}

	// ------------------------------------------------------------------ chips and cards

	/** A small rounded tag, like "Medium" or "Linked List". */
	static final class Chip extends JComponent {
		private static final long serialVersionUID = 1L;
		private String text;
		private Color color;
		private final boolean filled;

		Chip(String text, Color color, boolean filled)
		{
			this.text = text;
			this.color = color;
			this.filled = filled;
			setFont(Theme.font(12, true));
		}

		void set(String t, Color c)
		{
			text = t;
			color = c;
			revalidate();
			repaint();
		}

		@Override
		public Dimension getPreferredSize()
		{
			FontMetrics fm = getFontMetrics(getFont());
			return new Dimension(fm.stringWidth(text) + 18, fm.getHeight() + 6);
		}

		@Override
		protected void paintComponent(Graphics g)
		{
			Graphics2D g2 = Theme.smooth(g.create());
			int h = getHeight() - 2;
			if (filled)
			{
				g2.setColor(color);
				g2.fillRoundRect(0, 1, getWidth() - 1, h, h, h);
				g2.setColor(Theme.BG);
			}
			else
			{
				g2.setColor(new Color(color.getRed(), color.getGreen(), color.getBlue(), 40));
				g2.fillRoundRect(0, 1, getWidth() - 1, h, h, h);
				g2.setColor(color);
			}
			g2.setFont(getFont());
			FontMetrics fm = g2.getFontMetrics();
			g2.drawString(text, (getWidth() - fm.stringWidth(text)) / 2, 1 + (h - fm.getHeight()) / 2 + fm.getAscent());
			g2.dispose();
		}
	}

	/** A rounded card background for a panel. */
	static JPanel card(Color fill)
	{
		JPanel p = new JPanel(new BorderLayout()) {
			private static final long serialVersionUID = 1L;

			@Override
			protected void paintComponent(Graphics g)
			{
				Graphics2D g2 = Theme.smooth(g.create());
				g2.setColor(fill);
				g2.fillRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 18, 18);
				g2.dispose();
			}
		};
		p.setOpaque(false);
		return p;
	}

	// ------------------------------------------------------------------ answer options

	/** One clickable answer in the drill: a number badge and wrapped text. */
	static final class Option extends JPanel {
		private static final long serialVersionUID = 1L;
		static final int NORMAL = 0;
		static final int RIGHT = 1;
		static final int WRONG = 2;
		static final int DIM = 3;

		private final JLabel badge;
		private final JTextArea text;
		private int state;
		private boolean hover;
		private Runnable onClick;

		Option(int number, String s, boolean code)
		{
			super(new BorderLayout(12, 0));
			setOpaque(false);
			setBorder(BorderFactory.createEmptyBorder(10, 12, 10, 14));
			badge = label(String.valueOf(number), Theme.font(14, true), Theme.TEXT);
			badge.setHorizontalAlignment(JLabel.CENTER);
			badge.setPreferredSize(new Dimension(26, 26));
			JPanel bw = new JPanel(new BorderLayout());
			bw.setOpaque(false);
			bw.add(badge, BorderLayout.NORTH);
			add(bw, BorderLayout.WEST);
			String shown = s.replace("`", "");
			text = wrap(shown, code || s.startsWith("`") ? Theme.mono(14) : Theme.font(15, false), Theme.TEXT);
			add(text, BorderLayout.CENTER);
			setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
			MouseAdapter m = new MouseAdapter() {
				@Override
				public void mouseEntered(MouseEvent e)
				{
					hover = true;
					repaint();
				}

				@Override
				public void mouseExited(MouseEvent e)
				{
					hover = false;
					repaint();
				}

				@Override
				public void mouseClicked(MouseEvent e)
				{
					if (onClick != null && isEnabled())
					{
						onClick.run();
					}
				}
			};
			addMouseListener(m);
			text.addMouseListener(m);
			badge.addMouseListener(m);
		}

		void onClick(Runnable r)
		{
			onClick = r;
		}

		void setState(int s)
		{
			state = s;
			text.setForeground(s == DIM ? Theme.MUTED : Theme.TEXT);
			repaint();
		}

		int state()
		{
			return state;
		}

		@Override
		protected void paintComponent(Graphics g)
		{
			Graphics2D g2 = Theme.smooth(g.create());
			Color fill = Theme.CARD2;
			Color edge = null;
			if (state == RIGHT)
			{
				fill = Theme.mix(Theme.CARD2, Theme.GOOD, 0.28);
				edge = Theme.GOOD;
			}
			else if (state == WRONG)
			{
				fill = Theme.mix(Theme.CARD2, Theme.BAD, 0.25);
				edge = Theme.BAD;
			}
			else if (state == DIM)
			{
				fill = Theme.CARD;
			}
			else if (hover)
			{
				fill = Theme.mix(Theme.CARD2, Theme.BLUE, 0.18);
			}
			g2.setColor(fill);
			g2.fillRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 14, 14);
			if (edge != null)
			{
				g2.setColor(edge);
				g2.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 14, 14);
			}
			Color bc = state == RIGHT ? Theme.GOOD : state == WRONG ? Theme.BAD : Theme.LINE;
			g2.setColor(bc);
			java.awt.Rectangle b = javax.swing.SwingUtilities.convertRectangle(badge.getParent(), badge.getBounds(), this);
			g2.fillOval(b.x, b.y, b.width, b.height);
			g2.dispose();
		}
	}
}
