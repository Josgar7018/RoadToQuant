package roadToQuant;

import java.awt.Color;
import java.awt.Cursor;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.event.ActionListener;

import javax.swing.ButtonModel;
import javax.swing.JButton;

/**
 * A flat rounded button that looks the same on Mac and Windows.
 * It can't take keyboard focus, so keys always go to the screen (or the answer box).
 */
public class GameButton extends JButton {

	private static final long serialVersionUID = 1L;

	private Color base;

	public GameButton(String text, Color base, ActionListener action)
	{
		super(text);
		this.base = base;
		setFont(Theme.font(16, true));
		setForeground(Color.WHITE);
		setFocusable(false);
		setFocusPainted(false);
		setContentAreaFilled(false);
		setBorderPainted(false);
		setOpaque(false);
		setRolloverEnabled(true);
		setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
		addActionListener(e -> Sound.play("click"));
		if (action != null)
		{
			addActionListener(action);
		}
	}

	public void setBase(Color c)
	{
		base = c;
		repaint();
	}

	@Override
	protected void paintComponent(Graphics g)
	{
		Graphics2D g2 = (Graphics2D) g.create();
		g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
		g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
		ButtonModel m = getModel();
		Color fill = isEnabled() ? base : Theme.GRAY.darker();
		int press = 0;
		if (m.isPressed())
		{
			fill = fill.darker();
			press = 1;
		}
		else if (m.isRollover() && isEnabled())
		{
			fill = new Color(Math.min(255, fill.getRed() + 22), Math.min(255, fill.getGreen() + 22), Math.min(255, fill.getBlue() + 22));
		}
		int w = getWidth() - 2;
		int h = getHeight() - 4;
		g2.setColor(new Color(0, 0, 0, 80));
		g2.fillRoundRect(1, 4, w, h, 14, 14);
		g2.setColor(fill);
		g2.fillRoundRect(0, press, w, h, 14, 14);
		g2.setFont(getFont());
		if (getText().indexOf('$') >= 0)
		{
			// Options with math in them ($...$) are typeset like the rest of the problem.
			MathText.Para p = MathText.layout(getText(), getFont().getSize2D(), isEnabled() ? getForeground() : new Color(200, 205, 215), 10_000);
			p.draw(g2, (w - p.width) / 2f, press + (h - p.height) / 2f);
			g2.dispose();
			return;
		}
		FontMetrics fm = g2.getFontMetrics();
		int tx = (w - fm.stringWidth(getText())) / 2;
		int ty = press + (h - fm.getHeight()) / 2 + fm.getAscent();
		g2.setColor(isEnabled() ? getForeground() : new Color(200, 205, 215));
		g2.drawString(getText(), tx, ty);
		g2.dispose();
	}
}
