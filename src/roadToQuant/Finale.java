package roadToQuant;

import java.awt.Color;
import java.awt.FontMetrics;
import java.awt.Graphics2D;
import java.awt.event.KeyEvent;
import java.util.List;

/**
 * The 3-hour finale: a real stopping cue. Long sessions hit diminishing returns, and new skills
 * get consolidated during rest and sleep, so after 3 hours of practice in a day the game says so.
 * Enter wraps up (saves and quits); Esc keeps going.
 */
final class Finale extends Fx.Modal {

	private final App app;
	private boolean played;

	Finale(App app)
	{
		this.app = app;
		Music.duck(true);
		onClose = () -> Music.duck(false);
	}

	@Override
	void tick(long ms)
	{
		if (!played && ms > 150)
		{
			played = true;
			Sound.play("goal");
			if (app.fx() != null)
			{
				app.fx().confetti(120, null);
			}
		}
	}

	@Override
	void paint(Graphics2D g, int w, int h, long ms)
	{
		Fx.dim(g, w, h, (float) Math.min(0.8, ms / 300.0));
		int cw = Math.min(640, w - 60);
		int ch = 420;
		int x = (w - cw) / 2;
		int y = (h - ch) / 2;
		Fx.card(g, x, y, cw, ch, Theme.WARN);
		int mid = x + cw / 2;
		Fx.glowText(g, "SESSION COMPLETE", mid, y + 64, Theme.font(40, true), Theme.WARN);
		Rewards r = app.rewards();
		g.setFont(Theme.font(18, true));
		FontMetrics fm = g.getFontMetrics();
		String a = "3 hours of practice today  ·  " + r.todayXp() + " XP  ·  Level " + r.level() + " " + r.rankName();
		g.setColor(Theme.TEXT);
		g.drawString(a, mid - fm.stringWidth(a) / 2, y + 104);
		g.setFont(Theme.font(16, false));
		String body = "That's a full day of training. Past this point each extra hour sticks less, and your brain locks in "
				+ "new skills while you rest and sleep. Stopping now makes tomorrow's recalls easier. Your streak is safe and everything is saved.";
		List<String> lines = Fx.wrap(g, body, cw - 90);
		int ly = y + 150;
		g.setColor(new Color(200, 210, 228));
		for (String l : lines)
		{
			g.drawString(l, x + 45, ly);
			ly += 24;
		}
		Icons.flame(g, mid, ly + 46, 54, r.streakNow() > 0);
		g.setFont(Theme.font(18, true));
		g.setColor(Theme.TEXT);
		String s = r.streakNow() + "-day streak";
		fm = g.getFontMetrics();
		g.drawString(s, mid - fm.stringWidth(s) / 2, ly + 100);
		g.setFont(Theme.font(15, true));
		String k = "Enter: wrap up for today (saves and quits)      Esc: keep going";
		fm = g.getFontMetrics();
		g.setColor(Theme.WARN);
		g.drawString(k, mid - fm.stringWidth(k) / 2, y + ch - 24);
	}

	@Override
	void key(int code)
	{
		if (System.currentTimeMillis() - t0 < 600)
		{
			return;
		}
		if (code == KeyEvent.VK_ENTER)
		{
			app.fx().closeModal();
			app.quit();
		}
		else if (code == KeyEvent.VK_ESCAPE)
		{
			app.fx().closeModal();
		}
	}

	@Override
	void click()
	{
		// buttons are keys, so a stray click can't quit by accident
	}
}
