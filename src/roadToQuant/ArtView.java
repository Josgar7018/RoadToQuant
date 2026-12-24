package roadToQuant;

import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;

import javax.swing.JComponent;
import javax.swing.Timer;

/** Shows a lesson illustration at one beat, animating each new beat in. Click it to replay the current beat. */
final class ArtView extends JComponent {

	private static final long serialVersionUID = 1L;
	/** How long a beat takes to animate in. */
	static final int BEAT_MS = 900;

	private final Art art;
	private final int maxWidth;
	private int beat;
	private double t = 1;
	private long t0;
	private final Timer timer = new Timer(16, e -> step());

	ArtView(Art art, int maxWidth)
	{
		this.art = art;
		this.maxWidth = maxWidth;
		setOpaque(false);
		setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
		setToolTipText("Click to replay");
		addMouseListener(new MouseAdapter() {
			@Override
			public void mouseClicked(MouseEvent e)
			{
				replay();
			}
		});
	}

	Art art()
	{
		return art;
	}

	int beat()
	{
		return beat;
	}

	/** Shows beat b; moving forward animates it in, moving back just shows it. */
	void show(int b, boolean animate)
	{
		b = Math.max(0, Math.min(art.beats() - 1, b));
		beat = b;
		if (animate)
		{
			replay();
		}
		else
		{
			t = 1;
			timer.stop();
			repaint();
		}
	}

	void replay()
	{
		t = 0;
		t0 = System.currentTimeMillis();
		timer.start();
		repaint();
	}

	/** Jump to the end of the current animation (tests and screenshots). */
	void finish()
	{
		t = 1;
		timer.stop();
		repaint();
	}

	/** Set the animation progress directly (tests and screenshots). */
	void freeze(double tt)
	{
		timer.stop();
		t = tt;
		repaint();
	}

	private void step()
	{
		t = Math.min(1, (System.currentTimeMillis() - t0) / (double) BEAT_MS);
		repaint();
		if (t >= 1)
		{
			timer.stop();
		}
	}

	private double scale()
	{
		int w = getWidth() > 0 ? Math.min(getWidth(), maxWidth) : maxWidth;
		return Math.min(1.0, w / (double) Art.W);
	}

	@Override
	public Dimension getPreferredSize()
	{
		double s = Math.min(1.0, maxWidth / (double) Art.W);
		return new Dimension((int) Math.ceil(Art.W * s), (int) Math.ceil(art.height * s));
	}

	@Override
	public Dimension getMaximumSize()
	{
		return getPreferredSize();
	}

	@Override
	public Dimension getMinimumSize()
	{
		return getPreferredSize();
	}

	@Override
	protected void paintComponent(Graphics g0)
	{
		Graphics2D g = Theme.smooth(g0.create());
		double s = scale();
		java.awt.geom.RoundRectangle2D.Double bg = new java.awt.geom.RoundRectangle2D.Double(0, 0, Art.W * s - 1, art.height * s - 1, 16, 16);
		g.setColor(new java.awt.Color(19, 29, 46));
		g.fill(bg);
		g.setColor(new java.awt.Color(44, 58, 82));
		g.draw(bg);
		g.clip(bg);
		g.scale(s, s);
		art.paint(g, beat, t);
		g.dispose();
	}
}
