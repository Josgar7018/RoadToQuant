package roadToQuant;

import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Point;
import java.awt.Rectangle;
import java.awt.RenderingHints;
import java.awt.event.ComponentAdapter;
import java.awt.event.ComponentEvent;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.event.MouseWheelEvent;
import java.awt.geom.Line2D;
import java.awt.geom.RoundRectangle2D;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.List;
import java.util.Properties;

import javax.imageio.ImageIO;
import javax.swing.JComponent;
import javax.swing.JFrame;
import javax.swing.JLayeredPane;

/**
 * A cheat sheet as a floating panel inside the game window: scroll to zoom, drag to move around, drag the title bar
 * to move the panel, the corner to resize it. Pinned, it stays up on every screen; otherwise it closes when you
 * change screens. F1 toggles it. It never takes keyboard focus, so you can keep typing.
 *
 * Two of these exist: the Java cheat sheet (one picture, cheatsheet.png) and the calculus formula sheet (five pages
 * with tabs, see {@link FormulaSheet}). What they show comes from a {@link Pages}.
 */
final class CheatSheet extends JComponent {

	/** What a sheet panel shows: one or more pages, each a picture in each of the three looks. */
	interface Pages {
		String title();

		/** One per page; with more than one, the panel shows tabs. */
		String[] tabs();

		/** Shorter tab names for a narrow panel. */
		default String[] shortTabs()
		{
			return tabs();
		}

		/** The page as a picture in a look (see SheetLook), or null if it can't be made. */
		BufferedImage image(int page, int look);

		/** The page's background color in that look (fills the panel around the picture). */
		int paper(int page, int look);

		/** Shown when there's no picture. */
		String missing();

		/** A named section's box on the page picture, or null. */
		default Rectangle section(int page, String title)
		{
			return null;
		}

		/** The name of the section under a picture point, or null. */
		default String sectionAt(int page, double x, double y)
		{
			return null;
		}
	}

	/** The Java cheat sheet: cheatsheet.png, recolored for each look. */
	static final class JavaPages implements Pages {
		private BufferedImage original;
		private boolean failed;
		private final BufferedImage[] looks = new BufferedImage[3];
		private final int[] lookPage = new int[3];

		@Override
		public String title()
		{
			return "Java cheat sheet";
		}

		@Override
		public String[] tabs()
		{
			return new String[] { "Java" };
		}

		@Override
		public BufferedImage image(int page, int look)
		{
			if (original == null && !failed)
			{
				try (InputStream in = CheatSheet.class.getResourceAsStream("/cheatsheet.png"))
				{
					if (in == null)
					{
						failed = true;
						return null;
					}
					BufferedImage raw = ImageIO.read(in);
					original = new BufferedImage(raw.getWidth(), raw.getHeight(), BufferedImage.TYPE_INT_RGB);
					Graphics2D g = original.createGraphics();
					g.drawImage(raw, 0, 0, null);
					g.dispose();
				}
				catch (Exception e)
				{
					failed = true;
				}
			}
			if (original == null)
			{
				return null;
			}
			if (looks[look] == null)
			{
				SheetLook.Result r = SheetLook.recolor(original, look);
				looks[look] = r.image;
				lookPage[look] = r.page;
			}
			return looks[look];
		}

		@Override
		public int paper(int page, int look)
		{
			return lookPage[look];
		}

		@Override
		public String missing()
		{
			return "Couldn't load the cheat sheet image (cheatsheet.png).";
		}
	}

	private static final long serialVersionUID = 1L;
	private static final int BAR = 32;
	private static final int TABS = 30;
	private static final int GRIP = 18;
	private static final double MIN_SCALE = 0.12;
	private static final double MAX_SCALE = 3;

	private final JFrame frame;
	private final File file;
	private final Pages pages;
	private int page;
	private BufferedImage image;
	private final List<BufferedImage> mips = new ArrayList<>();
	private int look;
	private final List<Rectangle> tabBoxes = new ArrayList<>();
	private int hoverTab = -1;
	/** The section the view was last fitted to (double-click it again to see the whole page). */
	private String fitted;
	private double scale = -1;
	private double panX;
	private double panY;
	private boolean pinned;
	private Rectangle restore;
	private final List<Rectangle> buttons = new ArrayList<>();
	private int hover = -1;
	private boolean failed;

	private static final String[] TIPS = { "Zoom out", "Zoom in", "Fit the whole sheet", "Look: Light / Regular / Black (click to switch)", "Bigger / smaller",
			"Pin: keep it up on every screen", "Close (F1)" };

	/** The Java cheat sheet. */
	CheatSheet(JFrame frame, File saveDir)
	{
		this(frame, new File(saveDir, "cheatsheet.properties"), new JavaPages(), SheetLook.BLACK);
	}

	CheatSheet(JFrame frame, File file, Pages pages, int defaultLook)
	{
		this.frame = frame;
		this.file = file;
		this.pages = pages;
		this.look = defaultLook;
		setVisible(false);
		setOpaque(false);
		setFocusable(false);
		frame.getLayeredPane().add(this, JLayeredPane.PALETTE_LAYER);
		load();
		Mouse m = new Mouse();
		addMouseListener(m);
		addMouseMotionListener(m);
		addMouseWheelListener(m);
		frame.getLayeredPane().addComponentListener(new ComponentAdapter() {
			@Override
			public void componentResized(ComponentEvent e)
			{
				clampBounds();
			}
		});
		addComponentListener(new ComponentAdapter() {
			@Override
			public void componentResized(ComponentEvent e)
			{
				clampPan();
			}
		});
		if (pinned && wasOpen)
		{
			open();
		}
	}

	private boolean wasOpen;
	private boolean placed;

	// ------------------------------------------------------------------ open / close

	void toggle()
	{
		if (isVisible())
		{
			close();
		}
		else
		{
			open();
		}
	}

	boolean isOpen()
	{
		return isVisible();
	}

	boolean isPinned()
	{
		return pinned;
	}

	void open()
	{
		if (image == null && !failed)
		{
			showPage();
		}
		if (!placed || getWidth() < 100)
		{
			placed = true;
			Dimension d = frame.getLayeredPane().getSize();
			int w = Math.min(860, Math.max(400, d.width / 2));
			int h = Math.min(560, Math.max(280, d.height / 2));
			setBounds(Math.max(0, d.width - w - 24), Math.max(0, d.height - h - 24), w, h);
		}
		clampBounds();
		if (scale < 0)
		{
			fit();
		}
		setVisible(true);
		Sound.play("click");
		repaint();
		save();
	}

	void close()
	{
		setVisible(false);
		save();
	}

	/** Called when the game changes screens: an unpinned sheet closes. */
	void screenChanged()
	{
		if (isVisible() && !pinned)
		{
			close();
		}
	}

	void setPinned(boolean p)
	{
		pinned = p;
		repaint();
		save();
	}

	// ------------------------------------------------------------------ pages

	/** Loads the current page in the current look. */
	private void showPage()
	{
		image = pages.image(page, look);
		failed = image == null;
		mips.clear();
		if (image != null)
		{
			mips.addAll(mipsOf(image));
		}
		repaint();
	}

	/** Smaller copies so zoomed-out views stay crisp instead of shimmering. */
	private static List<BufferedImage> mipsOf(BufferedImage img)
	{
		List<BufferedImage> out = new ArrayList<>();
		BufferedImage cur = img;
		out.add(cur);
		while (cur.getWidth() > 500)
		{
			BufferedImage half = new BufferedImage(cur.getWidth() / 2, cur.getHeight() / 2, BufferedImage.TYPE_INT_RGB);
			Graphics2D hg = half.createGraphics();
			hg.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BILINEAR);
			hg.drawImage(cur, 0, 0, half.getWidth(), half.getHeight(), null);
			hg.dispose();
			out.add(half);
			cur = half;
		}
		return out;
	}

	int page()
	{
		return page;
	}

	int pageCount()
	{
		return pages.tabs().length;
	}

	/** Switches page, keeping the zoom and going to the top of the new page. */
	void setPage(int p)
	{
		p = Math.max(0, Math.min(pageCount() - 1, p));
		if (p == page && image != null)
		{
			return;
		}
		page = p;
		fitted = null;
		showPage();
		if (scale < 0)
		{
			fit();
		}
		panY = 0;
		clampPan();
		repaint();
		save();
	}

	/** Opens (if needed) on a page, zoomed to a section's width when one is named. */
	void openAt(int p, String section)
	{
		if (!isVisible())
		{
			open();
		}
		setPage(p);
		if (section != null)
		{
			fitSection(section);
		}
		save();
	}

	/** Zooms so a section fills the width (not past a comfortable reading size) and puts it at the top. */
	boolean fitSection(String title)
	{
		Rectangle r = pages.section(page, title);
		if (r == null || image == null)
		{
			return false;
		}
		Rectangle v = view();
		double pad = 12;
		double comfy = 1.25 / FormulaSheet.PX;   // about 1.25 screen pixels per page unit at most
		scale = Math.max(MIN_SCALE, Math.min(Math.min(MAX_SCALE, comfy), (v.width - 2 * pad) / r.width));
		panX = r.x - (v.width / scale - r.width) / 2;
		panY = r.y - pad / scale;
		clampPan();
		fitted = title;
		repaint();
		return true;
	}

	String fitted()
	{
		return fitted;
	}

	/** Where the page tabs were last drawn (for tests). */
	List<Rectangle> tabBoxes()
	{
		return new ArrayList<>(tabBoxes);
	}

	/** A point on the page picture, in panel coordinates (for tests). */
	Point toView(double ix, double iy)
	{
		Rectangle v = view();
		return new Point((int) Math.round(v.x + (ix - panX) * scale), (int) Math.round(v.y + (iy - panY) * scale));
	}

	Pages pages()
	{
		return pages;
	}

	/** Light, Regular or Black. */
	void setLook(int l)
	{
		look = Math.max(0, Math.min(2, l));
		if (isVisible() || image != null)
		{
			showPage();
		}
		save();
	}

	int look()
	{
		return look;
	}

	BufferedImage shown()
	{
		return image;
	}

	private int tabsHeight()
	{
		return pageCount() > 1 ? TABS : 0;
	}

	private Rectangle view()
	{
		int top = BAR + tabsHeight();
		return new Rectangle(1, top, getWidth() - 2, getHeight() - top - 1);
	}

	void fit()
	{
		fitted = null;
		if (image == null)
		{
			scale = 0.3;
			return;
		}
		Rectangle v = view();
		scale = Math.max(MIN_SCALE, Math.min((double) v.width / image.getWidth(), (double) v.height / image.getHeight()));
		panX = (image.getWidth() * scale - v.width) / 2 / scale;
		panY = (image.getHeight() * scale - v.height) / 2 / scale;
		clampPan();
		repaint();
	}

	/** Zooms keeping the image point under (vx, vy) where it is. */
	void zoom(double factor, double vx, double vy)
	{
		if (image == null)
		{
			return;
		}
		double ns = Math.max(MIN_SCALE, Math.min(MAX_SCALE, scale * factor));
		double ix = panX + vx / scale;
		double iy = panY + vy / scale;
		scale = ns;
		panX = ix - vx / scale;
		panY = iy - vy / scale;
		clampPan();
		repaint();
	}

	double scale()
	{
		return scale;
	}

	private void clampPan()
	{
		if (image == null)
		{
			return;
		}
		Rectangle v = view();
		double vw = v.width / scale;
		double vh = v.height / scale;
		if (vw >= image.getWidth())
		{
			panX = -(vw - image.getWidth()) / 2;
		}
		else
		{
			panX = Math.max(0, Math.min(image.getWidth() - vw, panX));
		}
		if (vh >= image.getHeight())
		{
			panY = -(vh - image.getHeight()) / 2;
		}
		else
		{
			panY = Math.max(0, Math.min(image.getHeight() - vh, panY));
		}
	}

	private void clampBounds()
	{
		Dimension d = frame.getLayeredPane().getSize();
		if (d.width <= 0 || !placed)
		{
			return;
		}
		int w = Math.max(320, Math.min(getWidth(), d.width));
		int h = Math.max(200, Math.min(getHeight(), d.height));
		int x = Math.max(0, Math.min(getX(), d.width - w));
		int y = Math.max(0, Math.min(getY(), d.height - h));
		setBounds(x, y, w, h);
		clampPan();
	}

	private void expand()
	{
		Dimension d = frame.getLayeredPane().getSize();
		if (restore != null)
		{
			setBounds(restore);
			restore = null;
		}
		else
		{
			restore = getBounds();
			setBounds(16, 16, d.width - 32, d.height - 32);
		}
		clampBounds();
		fit();
		save();
	}

	// ------------------------------------------------------------------ saving

	private void load()
	{
		if (!file.exists())
		{
			return;
		}
		Properties p = new Properties();
		try (FileInputStream in = new FileInputStream(file))
		{
			p.load(in);
			pinned = Boolean.parseBoolean(p.getProperty("pinned", "false"));
			wasOpen = Boolean.parseBoolean(p.getProperty("open", "false"));
			int x = Integer.parseInt(p.getProperty("x", "-1"));
			int y = Integer.parseInt(p.getProperty("y", "-1"));
			int w = Integer.parseInt(p.getProperty("w", "0"));
			int h = Integer.parseInt(p.getProperty("h", "0"));
			if (w > 0 && h > 0)
			{
				setBounds(x, y, w, h);
				placed = true;
			}
			scale = Double.parseDouble(p.getProperty("scale", "-1"));
			panX = Double.parseDouble(p.getProperty("panX", "0"));
			panY = Double.parseDouble(p.getProperty("panY", "0"));
			look = Math.max(0, Math.min(2, Integer.parseInt(p.getProperty("look", String.valueOf(look)))));
			page = Math.max(0, Math.min(pageCount() - 1, Integer.parseInt(p.getProperty("page", "0"))));
		}
		catch (Exception e)
		{
			// start fresh
		}
	}

	void save()
	{
		Properties p = new Properties();
		p.setProperty("pinned", String.valueOf(pinned));
		p.setProperty("open", String.valueOf(isVisible()));
		Rectangle b = restore != null ? restore : getBounds();
		p.setProperty("x", String.valueOf(b.x));
		p.setProperty("y", String.valueOf(b.y));
		p.setProperty("w", String.valueOf(b.width));
		p.setProperty("h", String.valueOf(b.height));
		p.setProperty("scale", String.valueOf(scale));
		p.setProperty("panX", String.valueOf(panX));
		p.setProperty("panY", String.valueOf(panY));
		p.setProperty("look", String.valueOf(look));
		p.setProperty("page", String.valueOf(page));
		try
		{
			file.getParentFile().mkdirs();
			try (FileOutputStream out = new FileOutputStream(file))
			{
				p.store(out, "Road to Quant " + pages.title());
			}
		}
		catch (Exception e)
		{
			// not important
		}
	}

	// ------------------------------------------------------------------ painting

	@Override
	protected void paintComponent(Graphics g0)
	{
		Graphics2D g = Theme.smooth(g0.create());
		int w = getWidth();
		int h = getHeight();
		// shadow + body
		g.setColor(new Color(0, 0, 0, 90));
		g.fill(new RoundRectangle2D.Double(3, 5, w - 3, h - 4, 14, 14));
		g.setColor(image != null ? new Color(pages.paper(page, look)) : new Color(12, 18, 28));
		g.fill(new RoundRectangle2D.Double(0, 0, w - 1, h - 1, 14, 14));
		Rectangle v = view();
		Graphics2D gi = (Graphics2D) g.create();
		gi.clip(new RoundRectangle2D.Double(1, v.y, w - 3, h - v.y - 2, 12, 12));
		gi.clipRect(v.x, v.y, v.width, v.height);
		if (image != null)
		{
			gi.setRenderingHint(RenderingHints.KEY_INTERPOLATION, scale > 1.2 ? RenderingHints.VALUE_INTERPOLATION_BILINEAR : RenderingHints.VALUE_INTERPOLATION_BICUBIC);
			BufferedImage src = image;
			for (BufferedImage m : mips)
			{
				if (m.getWidth() >= image.getWidth() * scale)
				{
					src = m;
				}
			}
			double k = (double) image.getWidth() / src.getWidth();
			int sx1 = (int) Math.floor(Math.max(0, panX) / k);
			int sy1 = (int) Math.floor(Math.max(0, panY) / k);
			int sx2 = (int) Math.ceil(Math.min(image.getWidth(), panX + v.width / scale) / k);
			int sy2 = (int) Math.ceil(Math.min(image.getHeight(), panY + v.height / scale) / k);
			sx2 = Math.min(src.getWidth(), Math.max(sx1 + 1, sx2));
			sy2 = Math.min(src.getHeight(), Math.max(sy1 + 1, sy2));
			double dx1 = v.x + (sx1 * k - panX) * scale;
			double dy1 = v.y + (sy1 * k - panY) * scale;
			double dx2 = v.x + (sx2 * k - panX) * scale;
			double dy2 = v.y + (sy2 * k - panY) * scale;
			gi.drawImage(src, (int) Math.round(dx1), (int) Math.round(dy1), (int) Math.round(dx2), (int) Math.round(dy2), sx1, sy1, sx2, sy2, null);
		}
		else
		{
			gi.setFont(Theme.font(14, false));
			gi.setColor(Theme.MUTED);
			gi.drawString(failed ? pages.missing() : "Loading...", v.x + 16, v.y + 30);
		}
		gi.dispose();
		// title bar
		boolean black = look == SheetLook.BLACK;
		g.setColor(pinned ? (black ? new Color(10, 30, 32) : new Color(24, 44, 50)) : black ? new Color(14, 14, 16) : new Color(27, 38, 56));
		g.fill(new RoundRectangle2D.Double(0, 0, w - 1, BAR + 8, 14, 14));
		g.fillRect(0, BAR - 6, w - 1, 6);
		g.setColor(black ? new Color(44, 44, 48) : Theme.LINE);
		g.drawLine(0, BAR, w, BAR);
		buttons.clear();
		int bx = w - 8;
		String[] kinds = { "close", "pin", "expand", "look", "fit", "plus", "minus" };
		Rectangle[] tmp = new Rectangle[kinds.length];
		for (int i = 0; i < kinds.length; i++)
		{
			int bw = kinds[i].equals("fit") ? 36 : kinds[i].equals("look") ? 64 : 26;
			bx -= bw + 4;
			tmp[i] = new Rectangle(bx, 4, bw, 24);
		}
		// the title (shortened when the panel is narrow), then the zoom and a hint if there's room before the buttons
		g.setFont(Theme.font(13, true));
		g.setColor(Theme.TEXT);
		int titleRoom = bx - 12 - 8;
		String title = pages.title();
		for (String t : new String[] { title, title.replace(" cheat sheet", "").replace(" formula sheet", " formulas"), title.split(" ")[0], "" })
		{
			title = t;
			if (g.getFontMetrics().stringWidth(t) <= titleRoom)
			{
				break;
			}
		}
		g.drawString(title, 12, 21);
		int hintX = 12 + g.getFontMetrics().stringWidth(title) + 18;
		g.setFont(Theme.font(12, false));
		g.setColor(Theme.MUTED);
		String zs = Math.round(scale * 100) + "%";
		int room = bx - 8 - hintX;
		String hint = zs + "   ·   scroll to zoom, drag to move";
		java.awt.FontMetrics fm = g.getFontMetrics();
		if (fm.stringWidth(hint) > room)
		{
			hint = zs;
		}
		if (fm.stringWidth(hint) <= room && !title.isEmpty())
		{
			g.drawString(hint, hintX, 21);
		}
		if (pageCount() > 1)
		{
			drawTabs(g, w, black);
		}
		for (int i = kinds.length - 1; i >= 0; i--)
		{
			buttons.add(tmp[i]);
		}
		String[] order = { "minus", "plus", "fit", "look", "expand", "pin", "close" };
		for (int i = 0; i < order.length; i++)
		{
			drawButton(g, buttons.get(i), order[i], i == hover);
		}
		// resize grip
		g.setColor(new Color(120, 135, 160));
		for (int i = 0; i < 3; i++)
		{
			int o = 5 + i * 4;
			g.drawLine(w - o, h - 3, w - 3, h - o);
		}
		// border
		g.setColor(pinned ? Theme.ACCENT : black ? new Color(44, 44, 48) : Theme.LINE);
		g.setStroke(new BasicStroke(pinned ? 2f : 1f));
		g.draw(new RoundRectangle2D.Double(0.5, 0.5, w - 2, h - 2, 14, 14));
		g.dispose();
	}

	/** The page tabs under the title bar: full names, or shorter ones (then numbers) when the panel is narrow. */
	private void drawTabs(Graphics2D g, int w, boolean black)
	{
		g.setColor(black ? new Color(8, 8, 10) : new Color(20, 30, 46));
		g.fillRect(1, BAR + 1, w - 2, TABS - 1);
		g.setColor(black ? new Color(44, 44, 48) : Theme.LINE);
		g.drawLine(0, BAR + TABS, w, BAR + TABS);
		java.awt.Font f = Theme.font(12, true);
		java.awt.FontMetrics fm = g.getFontMetrics(f);
		String[] names = pages.tabs();
		String[][] tries = { names, pages.shortTabs(), numbers(names.length) };
		int pad = 12;
		int gap = 4;
		for (String[] t : tries)
		{
			int need = 8;
			for (String n : t)
			{
				need += fm.stringWidth(n) + 2 * pad + gap;
			}
			names = t;
			if (need <= w - 8)
			{
				break;
			}
		}
		tabBoxes.clear();
		int x = 8;
		for (int i = 0; i < names.length; i++)
		{
			int tw = fm.stringWidth(names[i]) + 2 * pad;
			Rectangle r = new Rectangle(x, BAR + 4, tw, TABS - 8);
			tabBoxes.add(r);
			boolean on = i == page;
			g.setColor(on ? Theme.mix(Theme.CARD2, Theme.ACCENT, 0.35) : i == hoverTab ? Theme.CARD2 : new Color(0, 0, 0, 0));
			g.fillRoundRect(r.x, r.y, r.width, r.height, 10, 10);
			g.setFont(f);
			g.setColor(on || i == hoverTab ? Theme.TEXT : new Color(170, 182, 204));
			g.drawString(names[i], r.x + pad, r.y + r.height / 2 + fm.getAscent() / 2 - 2);
			x += tw + gap;
		}
	}

	private static String[] numbers(int n)
	{
		String[] out = new String[n];
		for (int i = 0; i < n; i++)
		{
			out[i] = String.valueOf(i + 1);
		}
		return out;
	}

	private int tabAt(Point p)
	{
		for (int i = 0; i < tabBoxes.size(); i++)
		{
			if (tabBoxes.get(i).contains(p))
			{
				return i;
			}
		}
		return -1;
	}

	private void drawButton(Graphics2D g, Rectangle r, String kind, boolean hot)
	{
		boolean on = kind.equals("pin") && pinned;
		g.setColor(on ? Theme.mix(Theme.CARD2, Theme.ACCENT, 0.45) : hot ? Theme.CARD2 : new Color(0, 0, 0, 0));
		g.fillRoundRect(r.x, r.y, r.width, r.height, 8, 8);
		g.setColor(on ? Theme.TEXT : hot ? Theme.TEXT : new Color(170, 182, 204));
		g.setStroke(new BasicStroke(1.8f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
		double cx = r.getCenterX();
		double cy = r.getCenterY();
		switch (kind)
		{
		case "minus":
			g.draw(new Line2D.Double(cx - 5, cy, cx + 5, cy));
			break;
		case "plus":
			g.draw(new Line2D.Double(cx - 5, cy, cx + 5, cy));
			g.draw(new Line2D.Double(cx, cy - 5, cx, cy + 5));
			break;
		case "fit":
			g.setFont(Theme.font(11, true));
			g.drawString("Fit", (float) (cx - g.getFontMetrics().stringWidth("Fit") / 2.0), (float) (cy + 4));
			break;
		case "look":
			lookIcon(g, r.x + 13, cy);
			g.setFont(Theme.font(11, true));
			g.drawString(SheetLook.NAMES[look], r.x + 23, (float) (cy + 4));
			break;
		case "expand":
			if (restore == null)
			{
				g.draw(new java.awt.geom.Rectangle2D.Double(cx - 6, cy - 5, 12, 10));
			}
			else
			{
				g.draw(new java.awt.geom.Rectangle2D.Double(cx - 4, cy - 2, 8, 7));
				g.draw(new Line2D.Double(cx - 2, cy - 5, cx + 6, cy - 5));
				g.draw(new Line2D.Double(cx + 6, cy - 5, cx + 6, cy + 2));
			}
			break;
		case "pin":
			g.fill(new java.awt.geom.Ellipse2D.Double(cx - 4.5, cy - 7, 9, 9));
			g.draw(new Line2D.Double(cx, cy + 1, cx, cy + 7));
			break;
		default:
			g.draw(new Line2D.Double(cx - 4.5, cy - 4.5, cx + 4.5, cy + 4.5));
			g.draw(new Line2D.Double(cx + 4.5, cy - 4.5, cx - 4.5, cy + 4.5));
		}
		g.setStroke(new BasicStroke(1));
	}

	/** Sun for Light, half-filled circle for Regular, filled circle for Black. */
	private void lookIcon(Graphics2D g, double cx, double cy)
	{
		java.awt.geom.Ellipse2D.Double c = new java.awt.geom.Ellipse2D.Double(cx - 4, cy - 4, 8, 8);
		if (look == SheetLook.LIGHT)
		{
			g.draw(new java.awt.geom.Ellipse2D.Double(cx - 3, cy - 3, 6, 6));
			for (int i = 0; i < 8; i++)
			{
				double an = i * Math.PI / 4;
				g.draw(new Line2D.Double(cx + Math.cos(an) * 5, cy + Math.sin(an) * 5, cx + Math.cos(an) * 6.6, cy + Math.sin(an) * 6.6));
			}
		}
		else if (look == SheetLook.REGULAR)
		{
			g.draw(c);
			g.fill(new java.awt.geom.Arc2D.Double(cx - 4, cy - 4, 8, 8, 90, 180, java.awt.geom.Arc2D.PIE));
		}
		else
		{
			g.fill(c);
			g.draw(c);
		}
	}

	// ------------------------------------------------------------------ mouse

	private final class Mouse extends MouseAdapter {
		private Point press;
		private Rectangle startBounds;
		private double startPanX;
		private double startPanY;
		private int mode;   // 0 none, 1 move panel, 2 resize, 3 pan image

		private int buttonAt(Point p)
		{
			for (int i = 0; i < buttons.size(); i++)
			{
				if (buttons.get(i).contains(p))
				{
					return i;
				}
			}
			return -1;
		}

		@Override
		public void mousePressed(MouseEvent e)
		{
			Point p = e.getPoint();
			press = e.getLocationOnScreen();
			startBounds = getBounds();
			startPanX = panX;
			startPanY = panY;
			int b = buttonAt(p);
			if (b >= 0)
			{
				mode = 0;
				click(b);
				return;
			}
			int t = pageCount() > 1 ? tabAt(p) : -1;
			if (t >= 0)
			{
				mode = 0;
				if (t != page)
				{
					setPage(t);
					Sound.play("click");
				}
				return;
			}
			if (pageCount() > 1 && p.y >= BAR && p.y < BAR + TABS)
			{
				mode = 0;
				return;
			}
			if (p.x > getWidth() - GRIP && p.y > getHeight() - GRIP)
			{
				mode = 2;
			}
			else if (p.y < BAR)
			{
				mode = 1;
			}
			else
			{
				mode = 3;
				setCursor(Cursor.getPredefinedCursor(Cursor.MOVE_CURSOR));
			}
			getParent().setComponentZOrder(CheatSheet.this, 0);
		}

		@Override
		public void mouseDragged(MouseEvent e)
		{
			if (press == null)
			{
				return;
			}
			int dx = e.getXOnScreen() - press.x;
			int dy = e.getYOnScreen() - press.y;
			if (mode == 1)
			{
				Dimension d = getParent().getSize();
				int x = Math.max(-startBounds.width + 120, Math.min(d.width - 120, startBounds.x + dx));
				int y = Math.max(0, Math.min(d.height - BAR, startBounds.y + dy));
				setLocation(x, y);
				restore = null;
			}
			else if (mode == 2)
			{
				setSize(Math.max(320, startBounds.width + dx), Math.max(200, startBounds.height + dy));
				clampPan();
				restore = null;
			}
			else if (mode == 3)
			{
				panX = startPanX - dx / scale;
				panY = startPanY - dy / scale;
				clampPan();
			}
			revalidate();
			repaint();
		}

		@Override
		public void mouseReleased(MouseEvent e)
		{
			if (mode != 0)
			{
				save();
			}
			mode = 0;
			press = null;
			setCursor(Cursor.getDefaultCursor());
			mouseMoved(e);
		}

		@Override
		public void mouseClicked(MouseEvent e)
		{
			Rectangle v = view();
			if (e.getClickCount() == 2 && e.getY() > v.y)
			{
				String sec = pages.sectionAt(page, panX + (e.getX() - v.x) / scale, panY + (e.getY() - v.y) / scale);
				if (sec != null)
				{
					// a section: zoom to it; the same one again: the whole page
					if (sec.equals(fitted))
					{
						fit();
					}
					else
					{
						fitSection(sec);
					}
				}
				else if (scale < 0.9)
				{
					zoom(1.0 / scale, e.getX() - v.x, e.getY() - v.y);
				}
				else
				{
					fit();
				}
				save();
			}
		}

		@Override
		public void mouseMoved(MouseEvent e)
		{
			int b = buttonAt(e.getPoint());
			int t = pageCount() > 1 ? tabAt(e.getPoint()) : -1;
			if (b != hover || t != hoverTab)
			{
				hover = b;
				hoverTab = t;
				repaint();
			}
			setToolTipText(b >= 0 ? TIPS[b] : t >= 0 ? pages.tabs()[t] : null);
			if (e.getX() > getWidth() - GRIP && e.getY() > getHeight() - GRIP)
			{
				setCursor(Cursor.getPredefinedCursor(Cursor.SE_RESIZE_CURSOR));
			}
			else if ((e.getY() < BAR && b < 0) || t >= 0)
			{
				setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
			}
			else
			{
				setCursor(Cursor.getDefaultCursor());
			}
		}

		@Override
		public void mouseExited(MouseEvent e)
		{
			hover = -1;
			hoverTab = -1;
			repaint();
		}

		@Override
		public void mouseWheelMoved(MouseWheelEvent e)
		{
			Rectangle v = view();
			double r = e.getPreciseWheelRotation();
			zoom(Math.pow(1.12, -r), e.getX() - v.x, Math.max(0, e.getY() - v.y));
			save();
		}
	}

	private void click(int b)
	{
		Rectangle v = view();
		switch (b)
		{
		case 0:
			zoom(1 / 1.25, v.width / 2.0, v.height / 2.0);
			break;
		case 1:
			zoom(1.25, v.width / 2.0, v.height / 2.0);
			break;
		case 2:
			fit();
			break;
		case 3:
			setLook((look + 1) % 3);
			Sound.play("click");
			break;
		case 4:
			expand();
			break;
		case 5:
			setPinned(!pinned);
			Sound.play(pinned ? "correct" : "click");
			break;
		default:
			close();
		}
		save();
	}
}
