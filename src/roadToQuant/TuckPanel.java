package roadToQuant;

import java.awt.Color;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;

import javax.swing.JComponent;
import javax.swing.JPanel;

/**
 * Holds the problem side of the coding screen. Wider than {@code minWidth}, its content fills it and the text re-wraps.
 * Narrower, the content keeps {@code minWidth} and the editor covers its right part: it slides behind, unchanged. When
 * only a sliver is left, a slim tab shows instead; clicking it brings the panel back.
 */
final class TuckPanel extends JPanel {

	private static final long serialVersionUID = 1L;

	/** Width of the pull-back tab (the panel never gets narrower than this). */
	static final int TAB_W = 30;

	private final JComponent content;
	private final java.util.function.IntSupplier minWidth;
	private final Tab tab;

	/** {@code minWidth} is asked again at every layout, since it depends on what the content is showing. */
	TuckPanel(JComponent content, java.util.function.IntSupplier minWidth, String label, Runnable onOpen)
	{
		super(null);
		this.content = content;
		this.minWidth = minWidth;
		this.tab = new Tab(label, onOpen);
		setBackground(Theme.BG2);
		add(tab);
		add(content);
	}

	/** True when only the tab is showing. */
	boolean tucked()
	{
		return getWidth() > 0 && getWidth() <= TAB_W + 6;
	}

	/** True when the editor is covering part of the content (it's narrower than its minimum). */
	boolean covered()
	{
		return !tucked() && getWidth() > 0 && getWidth() < minWidth();
	}

	int minWidth()
	{
		return minWidth.getAsInt();
	}

	@Override
	public void doLayout()
	{
		int w = getWidth();
		int h = getHeight();
		boolean t = tucked();
		tab.setVisible(t);
		content.setVisible(!t);
		tab.setBounds(0, 0, w, h);
		// never narrower than minWidth: below that, the part past our edge is clipped (hidden behind the editor)
		content.setBounds(0, 0, Math.max(w, minWidth()), h);
	}

	@Override
	public Dimension getMinimumSize()
	{
		return new Dimension(TAB_W, 0);
	}

	@Override
	public Dimension getPreferredSize()
	{
		return content.getPreferredSize();
	}

	/** The slim strip shown when the panel is tucked away: a chevron and the label running up the side. */
	static final class Tab extends JComponent {
		private static final long serialVersionUID = 1L;
		private final String label;
		private boolean hover;

		Tab(String label, Runnable onOpen)
		{
			this.label = label;
			setOpaque(true);
			setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
			setToolTipText("Show the " + label.toLowerCase() + " (or drag the bar to the right)");
			addMouseListener(new MouseAdapter() {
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
					onOpen.run();
				}
			});
		}

		@Override
		protected void paintComponent(Graphics g0)
		{
			Graphics2D g = Theme.smooth(g0.create());
			int w = getWidth();
			int h = getHeight();
			g.setColor(hover ? Theme.CARD : Theme.BG2);
			g.fillRect(0, 0, w, h);
			Color fg = hover ? Theme.TEXT : Theme.MUTED;
			// chevron pointing right, near the top
			g.setColor(fg);
			g.setStroke(new java.awt.BasicStroke(2f, java.awt.BasicStroke.CAP_ROUND, java.awt.BasicStroke.JOIN_ROUND));
			int cx = w / 2;
			g.drawPolyline(new int[] { cx - 3, cx + 3, cx - 3 }, new int[] { 18, 24, 30 }, 3);
			// label, reading bottom to top
			g.setFont(Theme.font(12, true));
			java.awt.FontMetrics fm = g.getFontMetrics();
			String s = label.toUpperCase();
			int len = fm.stringWidth(s) + (s.length() - 1) * 2;
			g.rotate(-Math.PI / 2);
			int x = -(46 + len);
			int y = cx + fm.getAscent() / 2 - 2;
			for (char ch : s.toCharArray())
			{
				g.drawString(String.valueOf(ch), x, y);
				x += fm.charWidth(ch) + 2;
			}
			g.dispose();
		}
	}
}
