package roadToQuant;

import java.awt.AlphaComposite;
import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.FontMetrics;
import java.awt.GradientPaint;
import java.awt.Graphics2D;
import java.awt.event.KeyEvent;
import java.util.ArrayList;
import java.util.List;

/**
 * The Accepted moment, built like a slot machine payout:
 *   ACCEPTED! -> each bonus ticks in -> the reel spins and lands on a multiplier -> XP counts up and the bar fills
 *   -> level up / rank up -> loot, badges, daily goal, records -> Continue.
 * Enter skips straight to the end; Enter again closes it.
 */
final class RewardOverlay extends Fx.Modal {

	private static final int LINE_START = 650;
	private static final int LINE_GAP = 260;
	private static final int SPIN = 1500;
	private static final int COUNT = 800;
	private static final int EXTRA_GAP = 650;

	private final Fx fx;
	private final Rewards.Award a;
	private final String title;
	private final long xpAfter;
	private final long xpBefore;
	private final List<String[]> extras = new ArrayList<>();   // {kind, title, body}
	private final int reelStart;
	private final int countStart;
	private final int extrasStart;
	private final int end;
	private int linesPlayed;
	private int extrasPlayed;
	private int lastReelIdx = -1;
	private long lastTick;
	private boolean introPlayed;
	private boolean landed;
	private boolean leveledShown;
	private boolean skipped;

	RewardOverlay(Fx fx, Rewards.Award a, String title, long xpAfter, Runnable onClose)
	{
		this.fx = fx;
		this.a = a;
		this.title = title;
		this.xpAfter = xpAfter;
		this.xpBefore = xpAfter - a.total;
		this.onClose = onClose;
		if (a.rankedUp())
		{
			extras.add(new String[] { "rank", "RANK UP: " + Rewards.RANKS[a.rankAfter], "Level " + a.levelAfter });
		}
		if (a.loot != null)
		{
			extras.add(new String[] { "loot", "Loot: " + a.loot, "" });
		}
		for (Rewards.Badge b : a.badges)
		{
			extras.add(new String[] { "badge", "Badge: " + b.name, b.desc + "  (+50 XP)" });
		}
		if (a.goalJustMet)
		{
			extras.add(new String[] { "goal", "Daily goal complete!",
					(a.streakAfter > 1 ? a.streakAfter + "-day streak" : "Streak started") + (a.usedFreeze ? " (a freeze saved it)" : "") + ". The rest of today is bonus." });
		}
		for (String r : a.records)
		{
			extras.add(new String[] { "record", "New record", r });
		}
		if (a.themeUnlocked != null)
		{
			extras.add(new String[] { "theme", "Theme unlocked: " + a.themeUnlocked, "Pick it in Stats" });
		}
		int linesEnd = LINE_START + mainLines() * LINE_GAP;
		reelStart = linesEnd + 150;
		countStart = a.reel ? reelStart + SPIN + 250 : linesEnd + 100;
		extrasStart = countStart + COUNT + 600;
		end = extrasStart + extras.size() * EXTRA_GAP + 200;
	}

	private int mainLines()
	{
		int n = 0;
		for (String[] l : a.lines)
		{
			if (!l[0].equals("Daily goal"))
			{
				n++;
			}
		}
		return n;
	}

	long endMs()
	{
		return end;
	}

	boolean finished(long ms)
	{
		return ms >= end;
	}

	// ------------------------------------------------------------------ timeline

	@Override
	void tick(long ms)
	{
		if (skipped)
		{
			return;
		}
		if (!introPlayed && ms >= 120)
		{
			introPlayed = true;
			Sound.play("accepted");
			fx.burstAt(fx.getWidth() / 2, fx.getHeight() / 2 - 160, Theme.GOOD, 70, true);
			fx.shake(10, 4);
		}
		int lines = mainLines();
		while (linesPlayed < lines && ms >= LINE_START + linesPlayed * LINE_GAP)
		{
			linesPlayed++;
			Sound.play("xp_tick");
		}
		if (a.reel && ms >= reelStart && !landed)
		{
			int idx = reelIndex(ms);
			if (idx != lastReelIdx)
			{
				lastReelIdx = idx;
				Sound.play("reel_tick");
			}
			if (ms >= reelStart + SPIN)
			{
				landed = true;
				land();
			}
		}
		if (ms >= countStart && ms < countStart + COUNT && ms - lastTick > 70)
		{
			lastTick = ms;
			Sound.play("xp_tick");
		}
		if (!leveledShown && a.leveledUp() && ms >= countStart + crossFraction() * COUNT)
		{
			leveledShown = true;
			Sound.play("levelup");
			fx.flash(Rewards.rankColor(a.rankAfter), 0.2f);
			fx.confetti(60, null);
		}
		while (extrasPlayed < extras.size() && ms >= extrasStart + extrasPlayed * EXTRA_GAP)
		{
			String kind = extras.get(extrasPlayed)[0];
			extrasPlayed++;
			switch (kind)
			{
			case "rank":
				Sound.play("rankup");
				fx.confetti(140, null);
				fx.shake(18, 6);
				break;
			case "loot":
				Sound.play("loot");
				break;
			case "goal":
				Sound.play("goal");
				fx.confetti(80, Theme.WARN);
				break;
			case "badge":
				Sound.play("badge");
				break;
			default:
				Sound.play("correct");
			}
		}
	}

	/** The reel slows down like a real one: fast at first, then easing into the result. */
	private int reelIndex(long ms)
	{
		double t = Math.min(1, (ms - reelStart) / (double) SPIN);
		double pos = 26 * Fx.easeOutCubic(t);
		int finalIdx = indexOf(a.mult);
		return (int) Math.floor(pos) + finalIdx - 26;
	}

	private static int indexOf(double m)
	{
		for (int i = 0; i < Rewards.REEL.length; i++)
		{
			if (Rewards.REEL[i] == m)
			{
				return i;
			}
		}
		return 0;
	}

	private void land()
	{
		Sound.play("reel_stop");
		int i = indexOf(a.mult);
		if (i == Rewards.REEL.length - 1)
		{
			Sound.play("jackpot");
			fx.confetti(220, Theme.GOLD);
			fx.flash(Theme.GOLD, 0.35f);
			fx.shake(26, 9);
		}
		else if (i >= 3)
		{
			Sound.play("coins");
			fx.confetti(90, Theme.GOLD);
			fx.flash(Theme.GOLD, 0.18f);
			fx.shake(14, 5);
		}
		else if (i >= 2)
		{
			Sound.play("coins");
			fx.burstAt(fx.getWidth() / 2, fx.getHeight() / 2, Theme.GOLD, 60, false);
		}
		else if (i == 1)
		{
			Sound.play("xp_tick");
		}
	}

	/** How far into the count-up the level boundary falls (for timing the level-up sound). */
	private double crossFraction()
	{
		long boundary = Rewards.startOf(a.levelBefore + 1);
		if (a.total <= 0)
		{
			return 0;
		}
		return Math.max(0, Math.min(1, (boundary - xpBefore) / (double) a.total));
	}

	@Override
	void key(int code)
	{
		if (code != KeyEvent.VK_ENTER && code != KeyEvent.VK_SPACE && code != KeyEvent.VK_ESCAPE)
		{
			return;
		}
		long ms = System.currentTimeMillis() - t0;
		if (ms < 500)
		{
			return;
		}
		if (ms < end)
		{
			skip();
		}
		else
		{
			fx.closeModal();
		}
	}

	@Override
	void click()
	{
		key(KeyEvent.VK_ENTER);
	}

	/** Jump to the end state (sounds that were due play once, as a single flourish). */
	void skip()
	{
		skipped = true;
		t0 = System.currentTimeMillis() - end;
		if (!landed && a.reel)
		{
			landed = true;
			land();
		}
		else if (a.leveledUp() && !leveledShown)
		{
			Sound.play("levelup");
		}
		leveledShown = true;
		linesPlayed = mainLines();
		extrasPlayed = extras.size();
	}

	// ------------------------------------------------------------------ drawing

	@Override
	void paint(Graphics2D g, int w, int h, long ms)
	{
		Fx.dim(g, w, h, (float) Math.min(0.74, ms / 250.0));
		int cw = Math.min(600, w - 60);
		int rows = mainLines();
		int ch = 250 + rows * 28 + (a.reel ? 110 : 0) + 90 + extras.size() * 48 + 40;
		ch = Math.min(ch, h - 40);
		int cx = (w - cw) / 2;
		int cy = Math.max(20, (h - ch) / 2);
		double s = ms < 300 ? 0.7 + 0.3 * Fx.easeOutBack(ms / 300.0) : 1;
		Graphics2D b = (Graphics2D) g.create();
		b.translate(w / 2.0, h / 2.0);
		b.scale(s, s);
		b.translate(-w / 2.0, -h / 2.0);
		Fx.card(b, cx, cy, cw, ch, Theme.GOOD);
		int mid = cx + cw / 2;
		Fx.glowText(b, "ACCEPTED!", mid, cy + 70, Theme.font(48, true), Theme.GOOD);
		b.setFont(Theme.font(17, false));
		FontMetrics fm = b.getFontMetrics();
		b.setColor(Theme.MUTED);
		b.drawString(title, mid - fm.stringWidth(title) / 2, cy + 100);
		int y = cy + 140;
		int shown = 0;
		b.setFont(Theme.font(17, false));
		for (String[] l : a.lines)
		{
			if (l[0].equals("Daily goal"))
			{
				continue;
			}
			if (ms < LINE_START + shown * LINE_GAP)
			{
				break;
			}
			double age = ms - (LINE_START + shown * LINE_GAP);
			float al = (float) Math.min(1, age / 180.0);
			b.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, al));
			b.setColor(Theme.TEXT);
			b.setFont(Theme.font(17, false));
			b.drawString(l[0], cx + 60, y);
			b.setFont(Theme.font(17, true));
			b.setColor(Theme.ACCENT);
			fm = b.getFontMetrics();
			b.drawString(l[1], cx + cw - 60 - fm.stringWidth(l[1]), y);
			b.setComposite(AlphaComposite.SrcOver);
			y += 28;
			shown++;
		}
		y = cy + 140 + rows * 28 + 10;
		if (a.reel)
		{
			paintReel(b, mid, y, ms);
			y += 110;
		}
		// count-up and the XP bar
		if (ms >= countStart - 100)
		{
			double t = Math.max(0, Math.min(1, (ms - countStart) / (double) COUNT));
			double e = Fx.easeOutCubic(t);
			int shownXp = (int) Math.round(a.total * e);
			String tot = "+" + shownXp + " XP";
			Fx.glowText(b, tot, mid, y + 34, Theme.font(38, true), Theme.GOLD);
			long v = xpBefore + Math.round(a.total * e);
			int lvl = Rewards.levelFor(v);
			long into = v - Rewards.startOf(lvl);
			long span = Rewards.span(lvl);
			int bx = cx + 60;
			int bw = cw - 120;
			int by = y + 54;
			b.setColor(Theme.BG);
			b.fillRoundRect(bx, by, bw, 14, 14, 14);
			Color rc = Rewards.rankColor(Rewards.rankFor(lvl));
			b.setPaint(new GradientPaint(bx, by, rc.darker(), bx + bw, by, rc));
			b.fillRoundRect(bx, by, (int) (bw * into / (double) span), 14, 14, 14);
			b.setPaint(null);
			b.setFont(Theme.font(13, true));
			b.setColor(Theme.TEXT);
			String lv = "Level " + lvl + "  ·  " + Rewards.RANKS[Rewards.rankFor(lvl)];
			b.drawString(lv, bx, by - 6);
			String num = into + " / " + span + " XP";
			fm = b.getFontMetrics();
			b.setColor(Theme.MUTED);
			b.drawString(num, bx + bw - fm.stringWidth(num), by - 6);
			if (a.leveledUp() && v >= Rewards.startOf(a.levelBefore + 1))
			{
				Fx.glowText(b, "LEVEL UP!", mid, by + 44, Theme.font(24, true), Theme.GOLD);
			}
			y += 90 + (a.leveledUp() ? 24 : 0);
		}
		// extras
		for (int i = 0; i < extras.size(); i++)
		{
			if (ms < extrasStart + i * EXTRA_GAP)
			{
				break;
			}
			String[] x = extras.get(i);
			double age = ms - (extrasStart + i * EXTRA_GAP);
			double slide = 1 - Fx.easeOutCubic(age / 250.0);
			Color c = x[0].equals("rank") ? Rewards.rankColor(a.rankAfter) : x[0].equals("goal") ? Theme.WARN : x[0].equals("loot") ? Theme.BLUE
					: x[0].equals("badge") ? Theme.GOLD : Theme.PURPLE;
			int ex = (int) (cx + 40 + slide * 60);
			b.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, (float) Math.min(1, age / 200.0)));
			b.setColor(Theme.mix(Theme.CARD, c, 0.16));
			b.fillRoundRect(ex, y, cw - 80, 40, 12, 12);
			Icons.draw(b, x[0].equals("rank") ? "badge" : x[0], ex + 22, y + 20, 11, c);
			b.setFont(Theme.font(15, true));
			b.setColor(Theme.TEXT);
			b.drawString(x[1], ex + 44, y + 17);
			b.setFont(Theme.font(12, false));
			b.setColor(Theme.MUTED);
			b.drawString(x[2], ex + 44, y + 33);
			b.setComposite(AlphaComposite.SrcOver);
			y += 48;
		}
		b.setFont(Theme.font(14, false));
		fm = b.getFontMetrics();
		String k = ms >= end ? "Enter to continue" : "Enter to skip";
		b.setColor(ms >= end ? Theme.TEXT : Theme.MUTED);
		b.drawString(k, mid - fm.stringWidth(k) / 2, cy + ch - 18);
		b.dispose();
	}

	private void paintReel(Graphics2D b, int mid, int y, long ms)
	{
		int rw = 220;
		int rh = 84;
		int rx = mid - rw / 2;
		b.setColor(new Color(8, 12, 22));
		b.fillRoundRect(rx, y, rw, rh, 18, 18);
		b.setStroke(new BasicStroke(3f));
		b.setColor(Theme.GOLD);
		b.drawRoundRect(rx, y, rw, rh, 18, 18);
		b.setStroke(new BasicStroke(1f));
		java.awt.Shape oldClip = b.getClip();
		b.clipRect(rx + 3, y + 3, rw - 6, rh - 6);
		double pos;
		if (ms < reelStart)
		{
			pos = indexOf(a.mult) - 26;
		}
		else if (ms < reelStart + SPIN)
		{
			double t = (ms - reelStart) / (double) SPIN;
			pos = indexOf(a.mult) - 26 + 26 * Fx.easeOutCubic(t);
		}
		else
		{
			pos = indexOf(a.mult);
		}
		int n = Rewards.REEL.length;
		for (int k = -1; k <= 1; k++)
		{
			double slot = Math.floor(pos) + k;
			double off = (slot - pos) * rh;
			int idx = (int) (((slot % n) + n) % n);
			double m = Rewards.REEL[idx];
			String s = "x" + Rewards.fmt(m);
			Color c = idx == n - 1 ? Theme.GOLD : idx >= 2 ? new Color(255, 214, 102) : Theme.TEXT;
			b.setFont(Theme.font(idx == n - 1 ? 40 : 36, true));
			FontMetrics fm = b.getFontMetrics();
			int ty = (int) (y + rh / 2 + off + fm.getAscent() / 2.6);
			b.setColor(c);
			b.drawString(s, mid - fm.stringWidth(s) / 2, ty);
		}
		b.setClip(oldClip);
		b.setPaint(new GradientPaint(0, y, new Color(8, 12, 22, 230), 0, y + 26, new Color(8, 12, 22, 0)));
		b.fillRect(rx + 3, y + 3, rw - 6, 24);
		b.setPaint(new GradientPaint(0, y + rh - 26, new Color(8, 12, 22, 0), 0, y + rh, new Color(8, 12, 22, 230)));
		b.fillRect(rx + 3, y + rh - 27, rw - 6, 24);
		b.setPaint(null);
		if (landed || ms >= reelStart + SPIN)
		{
			int i = indexOf(a.mult);
			String tag = i == n - 1 ? "JACKPOT!" : i >= 3 ? "BIG WIN!" : i >= 2 ? "DOUBLE!" : i == 1 ? "Nice!" : "";
			if (!tag.isEmpty())
			{
				b.setFont(Theme.font(16, true));
				FontMetrics fm = b.getFontMetrics();
				b.setColor(Theme.GOLD);
				b.drawString(tag, mid + rw / 2 + 14, y + rh / 2 + 6);
			}
		}
		b.setFont(Theme.font(12, true));
		b.setColor(Theme.MUTED);
		String lab = "BONUS REEL";
		b.drawString(lab, rx, y - 6);
	}
}
