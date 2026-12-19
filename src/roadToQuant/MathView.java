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
		para(fixedWidth > 0 ? fixedWidth : Math.max(80, getWidth())).draw(g, 0, padY);
		g.dispose();
	}
}
