package roadToQuant;

import java.awt.Color;
import java.awt.Dimension;
import java.awt.Graphics;
import java.awt.Graphics2D;

import javax.swing.JComponent;

/** A component showing MathText that wraps to its width and asks for exactly the height it needs. */
final class MathView extends JComponent {

	private static final long serialVersionUID = 1L;

	private String text;
	private final float size;
	private Color color;
	private int fixedWidth;
	private MathText.Para para;
	private int laidW = -1;
	private int padY = 2;
	/** The chunk being read aloud (-1: none). */
	private int highlight = -1;
	private java.util.List<String> spoken;
	static final Color READING = new Color(73, 198, 182, 80);

	MathView(String text, float size, Color color)
	{
		this.text = text == null ? "" : text;
		this.size = size;
		this.color = color;
		setOpaque(false);
	}

	/** Lay out to this width instead of the parent's (for labels in a row). */
	MathView fixed(int w)
	{
		fixedWidth = w;
		return this;
	}

	MathView pad(int y)
	{
		padY = y;
		return this;
	}

	void setText(String t)
	{
		text = t == null ? "" : t;
		laidW = -1;
		spoken = null;
		highlight = -1;
		revalidate();
		repaint();
	}

	void setColor(Color c)
	{
		color = c;
		laidW = -1;
		repaint();
	}

	String text()
	{
		return text;
	}

	/** The words the narrator says for each chunk of this text. */
	java.util.List<String> spoken()
	{
		if (spoken == null)
		{
			spoken = Speech.chunks(text);
		}
		return spoken;
	}

	/** Highlight chunk k (the word or formula being read aloud); -1 clears it. */
	void highlight(int k)
	{
		if (highlight != k)
		{
			highlight = k;
			repaint();
		}
	}

	int highlighted()
	{
		return highlight;
	}

	/** Where chunk k is drawn, in this component's coordinates (for tests and scrolling), or null. */
	java.awt.Rectangle chunkBounds(int k)
	{
		float[] r = para(fixedWidth > 0 ? fixedWidth : Math.max(80, getWidth())).chunkBox(k, 0, padY);
		return r == null ? null : new java.awt.Rectangle((int) r[0], (int) r[1], (int) Math.ceil(r[2]), (int) Math.ceil(r[3]));
	}

	private int availWidth()
	{
		if (fixedWidth > 0)
		{
			return fixedWidth;
		}
		if (getParent() != null && getParent().getWidth() > 0)
		{
			java.awt.Insets in = getParent().getInsets();
			return Math.max(80, getParent().getWidth() - in.left - in.right);
		}
		return 640;
	}

	private MathText.Para para(int w)
	{
		if (para == null || laidW != w)
		{
			para = MathText.layout(text, size, color, w);
			laidW = w;
		}
		return para;
	}

	@Override
	public Dimension getPreferredSize()
	{
		int w = availWidth();
		MathText.Para p = para(w);
		int pw = fixedWidth > 0 ? fixedWidth : (int) Math.ceil(Math.min(w, p.width + 2));
		return new Dimension(text.isEmpty() ? 0 : pw, text.isEmpty() ? 0 : (int) Math.ceil(p.height) + 2 * padY);
	}

	@Override
	public Dimension getMaximumSize()
	{
		Dimension d = getPreferredSize();
		return new Dimension(fixedWidth > 0 ? d.width : Integer.MAX_VALUE, d.height);
	}

	@Override
	public Dimension getMinimumSize()
	{
		return getPreferredSize();
	}

	@Override
	protected void paintComponent(Graphics g0)
	{
		if (text.isEmpty())
		{
			return;
		}
		Graphics2D g = Theme.smooth(g0.create());
		MathText.Para p = para(fixedWidth > 0 ? fixedWidth : Math.max(80, getWidth()));
		if (highlight >= 0)
		{
			p.highlight(g, 0, padY, highlight, READING);
		}
		p.draw(g, 0, padY);
		g.dispose();
	}
}
