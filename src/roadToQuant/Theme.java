package roadToQuant;

import java.awt.Color;
import java.awt.Component;
import java.awt.Font;
import java.awt.GraphicsEnvironment;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.util.Arrays;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;

import javax.swing.BorderFactory;
import javax.swing.JComponent;
import javax.swing.JScrollPane;
import javax.swing.JSplitPane;
import javax.swing.plaf.basic.BasicSplitPaneDivider;
import javax.swing.plaf.basic.BasicSplitPaneUI;

/** Colors, fonts and small drawing helpers shared by every screen. */
public final class Theme {

	public static final Color BG = new Color(15, 23, 36);
	public static final Color BG2 = new Color(19, 29, 45);
	public static final Color CARD = new Color(27, 38, 56);
	public static final Color CARD2 = new Color(34, 48, 72);
	public static final Color LINE = new Color(50, 66, 92);
	public static final Color TEXT = new Color(232, 237, 245);
	public static final Color MUTED = new Color(141, 154, 179);
	public static final Color ACCENT = new Color(73, 198, 182);
	public static final Color BLUE = new Color(91, 141, 239);
	public static final Color GOOD = new Color(76, 195, 138);
	public static final Color BAD = new Color(238, 106, 95);
	public static final Color WARN = new Color(242, 181, 68);
	public static final Color PURPLE = new Color(167, 139, 250);
	public static final Color GRAY = new Color(86, 98, 122);
	public static final Color GOLD = new Color(250, 204, 21);
	/** Editor background and glow color: these two change with the editor theme you pick (unlocked by leveling up). */
	public static Color EDITOR = new Color(17, 25, 39);
	public static Color GLOW = ACCENT;

	private static final Map<String, Font> FONTS = new java.util.concurrent.ConcurrentHashMap<>();
	private static String monoFamily;

	private Theme()
	{
	}

	/** Applies an editor theme by name (see Rewards.THEMES). */
	public static void applyCosmetic(String name)
	{
		switch (name)
		{
		case "Nebula":
			EDITOR = new Color(24, 18, 42);
			GLOW = PURPLE;
			break;
		case "Ocean":
			EDITOR = new Color(9, 27, 40);
			GLOW = new Color(56, 189, 248);
			break;
		case "Synthwave":
			EDITOR = new Color(30, 14, 40);
			GLOW = new Color(244, 114, 182);
			break;
		case "Aurora":
			EDITOR = new Color(10, 30, 28);
			GLOW = new Color(52, 211, 153);
			break;
		case "Gold Rush":
			EDITOR = new Color(29, 23, 12);
			GLOW = GOLD;
			break;
		default:
			EDITOR = new Color(17, 25, 39);
			GLOW = ACCENT;
		}
	}

	public static Font font(int size, boolean bold)
	{
		return FONTS.computeIfAbsent(size + (bold ? "b" : ""), k -> new Font(Font.SANS_SERIF, bold ? Font.BOLD : Font.PLAIN, size));
	}

	/** A code font: Menlo on a Mac, then other common coding fonts, then the Java default. */
	public static Font mono(int size)
	{
		return FONTS.computeIfAbsent(size + "m", k -> new Font(monoFamily(), Font.PLAIN, size));
	}

	public static Font monoBold(int size)
	{
		return FONTS.computeIfAbsent(size + "mb", k -> new Font(monoFamily(), Font.BOLD, size));
	}

	public static synchronized String monoFamily()
	{
		if (monoFamily == null)
		{
			Set<String> have = new HashSet<>();
			try
			{
				have.addAll(Arrays.asList(GraphicsEnvironment.getLocalGraphicsEnvironment().getAvailableFontFamilyNames()));
			}
			catch (Throwable t)
			{
				// headless: fall through to the default
			}
			monoFamily = Font.MONOSPACED;
			for (String f : new String[] { "Menlo", "SF Mono", "JetBrains Mono", "Consolas", "DejaVu Sans Mono", "Liberation Mono" })
			{
				if (have.contains(f))
				{
					monoFamily = f;
					break;
				}
			}
		}
		return monoFamily;
	}

	public static String hex(Color c)
	{
		return String.format("#%02x%02x%02x", c.getRed(), c.getGreen(), c.getBlue());
	}

	public static Graphics2D smooth(Graphics g)
	{
		Graphics2D g2 = (Graphics2D) g;
		g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
		g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
		g2.setRenderingHint(RenderingHints.KEY_FRACTIONALMETRICS, RenderingHints.VALUE_FRACTIONALMETRICS_ON);
		return g2;
	}

	public static Color difficulty(String d)
	{
		switch (d)
		{
		case "Easy":
			return GOOD;
		case "Medium":
			return WARN;
		default:
			return BAD;
		}
	}

	public static Color mix(Color a, Color b, double t)
	{
		return new Color((int) (a.getRed() + (b.getRed() - a.getRed()) * t), (int) (a.getGreen() + (b.getGreen() - a.getGreen()) * t),
				(int) (a.getBlue() + (b.getBlue() - a.getBlue()) * t));
	}

	/** A dark, borderless scroll pane. */
	public static JScrollPane scroll(Component view, Color bg)
	{
		JScrollPane sp = new JScrollPane(view);
		sp.setBorder(BorderFactory.createEmptyBorder());
		sp.getViewport().setBackground(bg);
		sp.setBackground(bg);
		sp.getVerticalScrollBar().setUnitIncrement(16);
		sp.getHorizontalScrollBar().setUnitIncrement(16);
		return sp;
	}

	/**
	 * A split pane whose divider looks like a 1-pixel line but is {@value #GRAB} pixels wide to grab. It stays plain until
	 * the mouse comes close, then a handle fades in (and stays lit while you drag). The strip around the line is painted
	 * in the colors of the panels on each side, so the wide grab zone doesn't show as a gap.
	 */
	public static JSplitPane split(int orientation, Component a, Component b, double weight)
	{
		JSplitPane s = new JSplitPane(orientation, a, b);
		s.setUI(new BasicSplitPaneUI() {
			@Override
			public BasicSplitPaneDivider createDefaultDivider()
			{
				return new GlowDivider(this, orientation);
			}
		});
		s.setBorder(null);
		s.setDividerSize(GRAB);
		s.setResizeWeight(weight);
		s.setContinuousLayout(true);
		s.setBackground(BG);
		return s;
	}

	/** How wide a split divider is to grab (it draws as a 1-pixel line). */
	public static final int GRAB = 11;

	/** The divider for {@link #split}: a hairline, a wide hit zone, and a handle that fades in on approach. */
	static final class GlowDivider extends BasicSplitPaneDivider {
		private static final long serialVersionUID = 1L;
		private final int orientation;
		private float glow;
		private float target;
		private boolean dragging;
		private final javax.swing.Timer fade = new javax.swing.Timer(15, null);

		GlowDivider(BasicSplitPaneUI ui, int orientation)
		{
			super(ui);
			this.orientation = orientation;
			setBorder(null);
			fade.addActionListener(e -> {
				float step = target > glow ? 0.16f : 0.08f;   // in fast, out slow
				glow = target > glow ? Math.min(target, glow + step) : Math.max(target, glow - step);
				repaint();
				if (glow == target)
				{
					fade.stop();
				}
			});
			addMouseListener(new java.awt.event.MouseAdapter() {
				@Override
				public void mouseEntered(java.awt.event.MouseEvent e)
				{
					to(1f);
				}

				@Override
				public void mouseExited(java.awt.event.MouseEvent e)
				{
					if (!dragging)
					{
						to(0f);
					}
				}

				@Override
				public void mousePressed(java.awt.event.MouseEvent e)
				{
					dragging = true;
					to(1f);
				}

				@Override
				public void mouseReleased(java.awt.event.MouseEvent e)
				{
					dragging = false;
					if (!contains(e.getPoint()))
					{
						to(0f);
					}
				}
			});
		}

		private void to(float t)
		{
			target = t;
			if (glow != target)
			{
				fade.start();
			}
		}

		/** 0 (plain line) to 1 (handle fully shown). For tests. */
		float glow()
		{
			return glow;
		}

		@Override
		public void paint(Graphics g0)
		{
			Graphics2D g = (Graphics2D) g0.create();
			boolean horiz = orientation == JSplitPane.HORIZONTAL_SPLIT;
			int w = getWidth();
			int h = getHeight();
			JSplitPane sp = getBasicSplitPaneUI().getSplitPane();
			Component before = horiz ? sp.getLeftComponent() : sp.getTopComponent();
			Component after = horiz ? sp.getRightComponent() : sp.getBottomComponent();
			// each half of the strip repeats the pixels right next to it, so only the line shows
			int mid = horiz ? w / 2 : h / 2;
			java.awt.image.BufferedImage a = edge(before, horiz, true, horiz ? h : w);
			java.awt.image.BufferedImage b = edge(after, horiz, false, horiz ? h : w);
			if (horiz)
			{
				g.drawImage(a, 0, 0, mid, h, null);
				g.drawImage(b, mid, 0, w - mid, h, null);
			}
			else
			{
				g.drawImage(a, 0, 0, w, mid, null);
				g.drawImage(b, 0, mid, w, h - mid, null);
			}
			// the hairline, tinted toward blue as the handle appears
			g.setColor(mix(LINE, BLUE, glow * 0.85f));
			if (horiz)
			{
				g.fillRect(mid, 0, 1, h);
			}
			else
			{
				g.fillRect(0, mid, w, 1);
			}
			if (glow > 0.01f)
			{
				g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
				g.setColor(new Color(BLUE.getRed(), BLUE.getGreen(), BLUE.getBlue(), (int) (70 * glow)));
				if (horiz)
				{
					g.fillRect(mid - 1, 0, 3, h);
				}
				else
				{
					g.fillRect(0, mid - 1, w, 3);
				}
				// a pill-shaped grip in the middle, with three dots
				int gl = (int) (28 + 16 * glow);
				g.setColor(new Color(BLUE.getRed(), BLUE.getGreen(), BLUE.getBlue(), (int) (235 * glow)));
				if (horiz)
				{
					g.fillRoundRect(mid - 2, h / 2 - gl / 2, 5, gl, 5, 5);
				}
				else
				{
					g.fillRoundRect(w / 2 - gl / 2, mid - 2, gl, 5, 5, 5);
				}
				g.setColor(new Color(255, 255, 255, (int) (200 * glow)));
				for (int k = -1; k <= 1; k++)
				{
					if (horiz)
					{
						g.fillOval(mid - 1, h / 2 + k * 7 - 1, 3, 3);
					}
					else
					{
						g.fillOval(w / 2 + k * 7 - 1, mid - 1, 3, 3);
					}
				}
			}
			g.dispose();
		}

		/** The 1-pixel row or column of c that touches the divider, as c draws it right now (BG where c is missing). */
		private static java.awt.image.BufferedImage edge(Component c, boolean horiz, boolean before, int len)
		{
			int iw = horiz ? 1 : Math.max(1, len);
			int ih = horiz ? Math.max(1, len) : 1;
			java.awt.image.BufferedImage img = new java.awt.image.BufferedImage(iw, ih, java.awt.image.BufferedImage.TYPE_INT_RGB);
			Graphics2D ig = img.createGraphics();
			ig.setColor(BG);
			ig.fillRect(0, 0, iw, ih);
			if (c != null && c.getWidth() > 0 && c.getHeight() > 0)
			{
				int off = before ? (horiz ? c.getWidth() - 1 : c.getHeight() - 1) : 0;
				if (horiz)
				{
					ig.translate(-off, 0);
					ig.clipRect(off, 0, 1, ih);
				}
				else
				{
					ig.translate(0, -off);
					ig.clipRect(0, off, iw, 1);
				}
				c.paint(ig);
			}
			ig.dispose();
			return img;
		}
	}

	public static void pad(JComponent c, int t, int l, int b, int r)
	{
		c.setBorder(BorderFactory.createEmptyBorder(t, l, b, r));
	}
}
