package roadToQuant;

import java.awt.Color;
import java.awt.Dimension;
import java.awt.FontMetrics;
import java.awt.GradientPaint;
import java.awt.Graphics;
import java.awt.Graphics2D;

import javax.swing.JComponent;
import javax.swing.Timer;

/** The always-visible game bar: rank emblem + level, XP bar, streak flame, daily goal ring. */
final class Hud extends JComponent {

	private static final long serialVersionUID = 1L;

	private final Rewards r;
	private double shownXp;
	private final Timer anim;

	Hud(Rewards r)
	{
		this.r = r;
		shownXp = r.xp;
		setPreferredSize(new Dimension(372, 40));
		setToolTipText("");
		anim = new Timer(33, e -> {
			double d = r.xp - shownXp;
			if (Math.abs(d) < 1)
			{
				shownXp = r.xp;
				((Timer) e.getSource()).stop();
			}
			else
			{
				shownXp += d * 0.12 + Math.signum(d);
			}
			repaint();
		});
	}

	/** Call when XP may have changed: the bar slides to the new value. */
	void refresh()
	{
		if (shownXp != r.xp && !anim.isRunning())
		{
			anim.start();
		}
		repaint();
	}

	@Override
	public String getToolTipText(java.awt.event.MouseEvent e)
	{
		return "Level " + r.level() + " " + r.rankName() + "  ·  " + r.xpInto() + " / " + r.xpSpan() + " XP to the next level  ·  streak " + r.streakNow()
				+ " (freezes: " + r.freezes() + ")  ·  today " + r.todayXp() + " / " + Rewards.DAILY_GOAL + " XP";
	}

	@Override
	protected void paintComponent(Graphics g0)
	{
		Graphics2D g = Theme.smooth(g0.create());
		int h = getHeight();
		int cy = h / 2;
		long xp = Math.round(shownXp);
		int lvl = Rewards.levelFor(xp);
		int rank = Rewards.rankFor(lvl);
		Color rc = Rewards.rankColor(rank);
		Icons.emblem(g, 18, cy, 15, rank, lvl);
		int x = 40;
		long into = xp - Rewards.startOf(lvl);
		long span = Rewards.span(lvl);
		int bw = 128;
		// long rank names (Portfolio Manager) shrink so they never run into the XP numbers
		String rn = Rewards.RANKS[rank].toUpperCase().replace("PORTFOLIO MANAGER", "PORTFOLIO MGR");
		int room = bw - g.getFontMetrics(Theme.font(11, false)).stringWidth(into + "/" + span) - 6;
		int fs = 12;
		while (fs > 9 && g.getFontMetrics(Theme.font(fs, true)).stringWidth(rn) > room)
		{
			fs--;
		}
		g.setFont(Theme.font(fs, true));
		g.setColor(rc);
		g.drawString(rn, x, cy - 4);
		g.setColor(Theme.CARD2);
		g.fillRoundRect(x, cy + 3, bw, 8, 8, 8);
		g.setPaint(new GradientPaint(x, 0, rc.darker(), x + bw, 0, rc));
		g.fillRoundRect(x, cy + 3, (int) (bw * into / (double) span), 8, 8, 8);
		g.setPaint(null);
		g.setFont(Theme.font(11, false));
		g.setColor(Theme.MUTED);
		String n = into + "/" + span;
		FontMetrics fm = g.getFontMetrics();
		g.drawString(n, x + bw - fm.stringWidth(n), cy - 4);
		x += bw + 22;
		int s = r.streakNow();
		Icons.flame(g, x + 8, cy, 24, s > 0);
		g.setFont(Theme.font(16, true));
		g.setColor(s > 0 ? (r.streakAtRisk() ? Theme.WARN : Theme.TEXT) : Theme.MUTED);
		g.drawString(String.valueOf(s), x + 22, cy + 6);
		x += 52;
		double frac = r.todayXp() / (double) Rewards.DAILY_GOAL;
		Icons.ring(g, x + 14, cy, 13, frac, r.goalMet() ? Theme.WARN : Theme.ACCENT, 4f);
		if (r.goalMet())
		{
			Icons.draw(g, "goal", x + 14, cy, 7, Theme.WARN);
		}
		g.setFont(Theme.font(12, true));
		g.setColor(r.goalMet() ? Theme.WARN : Theme.TEXT);
		String t = r.goalMet() ? "Goal done" : r.todayXp() + "/" + Rewards.DAILY_GOAL;
		g.drawString(t, x + 34, cy + 5);
		g.dispose();
	}
}
