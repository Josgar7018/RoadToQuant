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
 * The Java cheat sheet as a floating panel inside the game window: scroll to zoom, drag to move around, drag the
 * title bar to move the panel, the corner to resize it. Pinned, it stays up on every screen; otherwise it closes
 * when you change screens. F1 toggles it. It never takes keyboard focus, so you can keep typing code.
 */
final class CheatSheet extends JComponent {

	private static final long serialVersionUID = 1L;
	private static final int BAR = 32;
	private static final int GRIP = 18;
	private static final double MIN_SCALE = 0.12;
	private static final double MAX_SCALE = 3;

	private final JFrame frame;
	private final File file;
	private BufferedImage image;
	private final List<BufferedImage> mips = new ArrayList<>();
	/** The image as shipped, then each look's recolored copy, its smaller copies and its page color. */
	private BufferedImage original;
	private int look = SheetLook.BLACK;
	private final BufferedImage[] looks = new BufferedImage[3];
	@SuppressWarnings("unchecked")
	private final List<BufferedImage>[] lookMips = new List[3];
	private final int[] lookPage = new int[3];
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

	CheatSheet(JFrame frame, File saveDir)
	{
		this.frame = frame;
		this.file = new File(saveDir, "cheatsheet.properties");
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
			loadImage();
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

	// ------------------------------------------------------------------ image

	private void loadImage()
	{
		try (InputStream in = CheatSheet.class.getResourceAsStream("/cheatsheet.png"))
		{
			if (in == null)
			{
				failed = true;
				return;
			}
			BufferedImage raw = ImageIO.read(in);
			original = new BufferedImage(raw.getWidth(), raw.getHeight(), BufferedImage.TYPE_INT_RGB);
			Graphics2D g = original.createGraphics();
			g.drawImage(raw, 0, 0, null);
			g.dispose();
			applyLook();
		}
		catch (Exception e)
		{
			failed = true;
		}
	}

	/** Shows the current look, recoloring the image the first time it's used. */
	private void applyLook()
	{
		if (original == null)
		{
			return;
		}
		if (looks[look] == null)
		{
			SheetLook.Result r = SheetLook.recolor(original, look);
			looks[look] = r.image;
			lookPage[look] = r.page;
			lookMips[look] = mipsOf(r.image);
		}
		image = looks[look];
		mips.clear();
		mips.addAll(lookMips[look]);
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

	/** Light, Regular or Black. */
	void setLook(int l)
	{
		look = Math.max(0, Math.min(2, l));
		applyLook();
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

	private Rectangle view()
	{
		return new Rectangle(1, BAR, getWidth() - 2, getHeight() - BAR - 1);
	}

	void fit()
	{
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
			look = Math.max(0, Math.min(2, Integer.parseInt(p.getProperty("look", String.valueOf(SheetLook.BLACK)))));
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
		try
		{
			file.getParentFile().mkdirs();
			try (FileOutputStream out = new FileOutputStream(file))
			{
				p.store(out, "Road to Quant cheat sheet panel");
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
		g.setColor(image != null ? new Color(lookPage[look]) : new Color(12, 18, 28));
		g.fill(new RoundRectangle2D.Double(0, 0, w - 1, h - 1, 14, 14));
		Rectangle v = view();
		Graphics2D gi = (Graphics2D) g.create();
		gi.clip(new RoundRectangle2D.Double(1, BAR, w - 3, h - BAR - 2, 12, 12));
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
			gi.drawString(failed ? "Couldn't load the cheat sheet image (cheatsheet.png)." : "Loading...", v.x + 16, v.y + 30);
		}
		gi.dispose();
		// title bar
		boolean black = look == SheetLook.BLACK;
		g.setColor(pinned ? (black ? new Color(10, 30, 32) : new Color(24, 44, 50)) : black ? new Color(14, 14, 16) : new Color(27, 38, 56));
		g.fill(new RoundRectangle2D.Double(0, 0, w - 1, BAR + 8, 14, 14));
		g.fillRect(0, BAR - 6, w - 1, 6);
		g.setColor(black ? new Color(44, 44, 48) : Theme.LINE);
		g.drawLine(0, BAR, w, BAR);
		g.setFont(Theme.font(13, true));
		g.setColor(Theme.TEXT);
		g.drawString("Java cheat sheet", 12, 21);
		g.setFont(Theme.font(12, false));
		g.setColor(Theme.MUTED);
		String zs = Math.round(scale * 100) + "%";
		int room = (w - 8 - 7 * 30 - 30) - 136;
		String hint = zs + "   ·   scroll to zoom, drag to move";
		java.awt.FontMetrics fm = g.getFontMetrics();
		if (fm.stringWidth(hint) > room)
		{
			hint = zs;
		}
		if (fm.stringWidth(hint) <= room)
		{
			g.drawString(hint, 136, 21);
		}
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
			if (e.getClickCount() == 2 && e.getY() > BAR)
			{
				Rectangle v = view();
				if (scale < 0.9)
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
			if (b != hover)
			{
				hover = b;
				repaint();
			}
			setToolTipText(b >= 0 ? TIPS[b] : null);
			if (e.getX() > getWidth() - GRIP && e.getY() > getHeight() - GRIP)
			{
				setCursor(Cursor.getPredefinedCursor(Cursor.SE_RESIZE_CURSOR));
			}
			else if (e.getY() < BAR && b < 0)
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
