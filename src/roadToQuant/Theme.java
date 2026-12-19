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

	private static final Map<String, Font> FONTS = new HashMap<>();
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

	/** A split pane with a thin dark divider (the system look draws a light one). */
	public static JSplitPane split(int orientation, Component a, Component b, double weight)
	{
		JSplitPane s = new JSplitPane(orientation, a, b);
		s.setUI(new BasicSplitPaneUI() {
			@Override
			public BasicSplitPaneDivider createDefaultDivider()
			{
				return new BasicSplitPaneDivider(this) {
					private static final long serialVersionUID = 1L;

					@Override
					public void paint(Graphics g)
					{
						g.setColor(BG);
						g.fillRect(0, 0, getWidth(), getHeight());
						g.setColor(LINE);
						if (orientation == JSplitPane.HORIZONTAL_SPLIT)
						{
							g.fillRect(getWidth() / 2, 0, 1, getHeight());
						}
						else
						{
							g.fillRect(0, getHeight() / 2, getWidth(), 1);
						}
					}
				};
			}
		});
		s.setBorder(null);
		s.setDividerSize(7);
		s.setResizeWeight(weight);
		s.setContinuousLayout(true);
		s.setBackground(BG);
		return s;
	}

	public static void pad(JComponent c, int t, int l, int b, int r)
	{
		c.setBorder(BorderFactory.createEmptyBorder(t, l, b, r));
	}
}
