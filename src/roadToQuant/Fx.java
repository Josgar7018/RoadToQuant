package roadToQuant;

import java.awt.AlphaComposite;
import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Component;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.GradientPaint;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.KeyEventDispatcher;
import java.awt.KeyboardFocusManager;
import java.awt.Point;
import java.awt.RadialGradientPaint;
import java.awt.event.KeyEvent;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.geom.Path2D;
import java.awt.geom.RoundRectangle2D;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.Random;

import javax.swing.JComponent;
import javax.swing.JFrame;
import javax.swing.SwingUtilities;
import javax.swing.Timer;

/**
 * The "juice": a see-through layer over the whole window (the frame's glass pane) that draws
 * particles, floating +XP, toasts, banners, screen shake, and the big reward overlay after Accepted.
 * Its 60 FPS timer only runs while something is animating, so it costs nothing when idle.
 */
final class Fx extends JComponent {

	private static final long serialVersionUID = 1L;

	private final App app;
	private final Timer timer;
	private final Random rng = new Random();
	private final List<Particle> parts = new ArrayList<>();
	private final List<Floater> floats = new ArrayList<>();
	private final List<Toast> toasts = new ArrayList<>();
	private Banner banner;
	private Modal modal;
	private float flashA;
	private Color flashC = Color.WHITE;
	private int shakeLeft;
	private float shakeAmp;
	private long last;
	private final MouseAdapter blocker = new MouseAdapter() {
		@Override
		public void mousePressed(MouseEvent e)
		{
			if (modal != null)
			{
				modal.click(e.getX(), e.getY());
			}
		}
	};

	Fx(App app)
	{
		this.app = app;
		setOpaque(false);
		timer = new Timer(16, e -> step());
		timer.setCoalesce(true);
		KeyboardFocusManager.getCurrentKeyboardFocusManager().addKeyEventDispatcher(new KeyEventDispatcher() {
			@Override
			public boolean dispatchKeyEvent(KeyEvent e)
			{
				if (modal == null)
				{
					return false;
				}
				if (e.getID() == KeyEvent.KEY_PRESSED)
				{
					modal.key(e.getKeyCode());
				}
				return true;   // a modal owns the keyboard
			}
		});
	}

	void install(JFrame f)
	{
		f.setGlassPane(this);
		setVisible(true);
	}

	boolean modalActive()
	{
		return modal != null;
	}

	Modal modal()
	{
		return modal;
	}

	private void wake()
	{
		if (!timer.isRunning())
		{
			last = System.nanoTime();
			timer.start();
		}
	}

	// ------------------------------------------------------------------ simple effects

	Point center(Component c)
	{
		if (c == null || !c.isShowing() || !isShowing())
		{
			return new Point(getWidth() / 2, getHeight() / 2);
		}
		return SwingUtilities.convertPoint(c, c.getWidth() / 2, c.getHeight() / 2, this);
	}

	void burst(Component c, Color col, int n)
	{
		Point p = center(c);
		burstAt(p.x, p.y, col, n, false);
	}

	void burstAt(int x, int y, Color col, int n, boolean confettiColors)
	{
		Color[] mix = { Theme.GOOD, Theme.GOLD, Theme.BLUE, Theme.PURPLE, new Color(244, 114, 182), Theme.ACCENT };
		for (int i = 0; i < n; i++)
		{
			double ang = rng.nextDouble() * Math.PI * 2;
			double sp = 120 + rng.nextDouble() * 380;
			Particle p = new Particle();
			p.x = x;
			p.y = y;
			p.vx = Math.cos(ang) * sp;
			p.vy = Math.sin(ang) * sp - 120;
			p.life = p.max = 0.6 + rng.nextDouble() * 0.7;
			p.size = 3 + rng.nextInt(5);
			p.color = confettiColors ? mix[rng.nextInt(mix.length)] : col;
			p.square = confettiColors && rng.nextBoolean();
			p.gravity = 520;
			parts.add(p);
		}
		wake();
	}

	/** Confetti raining from the top edge. */
	void confetti(int n, Color only)
	{
		Color[] mix = { Theme.GOOD, Theme.GOLD, Theme.BLUE, Theme.PURPLE, new Color(244, 114, 182), Theme.ACCENT };
		for (int i = 0; i < n; i++)
		{
			Particle p = new Particle();
			p.x = rng.nextDouble() * getWidth();
			p.y = -10 - rng.nextDouble() * 200;
			p.vx = rng.nextGaussian() * 60;
			p.vy = 80 + rng.nextDouble() * 160;
			p.life = p.max = 2.2 + rng.nextDouble() * 1.4;
			p.size = 5 + rng.nextInt(5);
			p.color = only != null ? only : mix[rng.nextInt(mix.length)];
			p.square = true;
			p.gravity = 120;
			p.spin = rng.nextDouble() * 10;
			parts.add(p);
		}
		wake();
	}

	void floatText(Component c, String text, Color col)
	{
		Point p = center(c);
		floatAt(p.x, p.y - 10, text, col, 22);
	}

	void floatAt(int x, int y, String text, Color col, int size)
	{
		Floater f = new Floater();
		f.x = x;
		f.y = y;
		f.text = text;
		f.color = col;
		f.size = size;
		f.life = f.max = 1.3;
		floats.add(f);
		wake();
	}

	void flash(Color c, float a)
	{
		flashC = c;
		flashA = Math.max(flashA, a);
		wake();
	}

	void shake(int frames, float amp)
	{
		shakeLeft = Math.max(shakeLeft, frames);
		shakeAmp = Math.max(shakeAmp, amp);
		wake();
	}

	/** Big glowing words in the middle that fade out on their own (level up, daily goal). */
	void banner(String big, String small, Color c)
	{
		banner = new Banner();
		banner.big = big;
		banner.small = small;
		banner.color = c;
		banner.life = banner.max = 2.2;
		wake();
	}

	/** kind: badge, record, loot, break, goal, theme, level, info */
	void toast(String title, String body, Color col, String kind)
	{
		Toast t = new Toast();
		t.title = title;
		t.body = body;
		t.color = col;
		t.kind = kind;
		t.life = t.max = kind.equals("break") ? 14 : 4.2;
		toasts.add(t);
		while (toasts.size() > 4)
		{
			toasts.remove(0);
		}
		wake();
	}

	void showModal(Modal m)
	{
		modal = m;
		m.t0 = System.currentTimeMillis();
		addMouseListener(blocker);
		wake();
	}

	void closeModal()
	{
		Modal m = modal;
		modal = null;
		removeMouseListener(blocker);
		repaint();
		if (m != null && m.onClose != null)
		{
			m.onClose.run();
		}
	}

	// ------------------------------------------------------------------ awards outside the big overlay

	/** Shows what a small event earned: +XP near the anchor, then level-ups, badges, goal, records. */
	void award(Rewards.Award a, Component anchor, boolean loud)
	{
		if (a == null)
		{
			return;
		}
		if (a.total > 0 && anchor != null)
		{
			String label = "+" + a.total + " XP";
			if (a.combo >= 3)
			{
				label += "   combo x" + Rewards.fmt(Rewards.comboMult(a.combo));
			}
			floatText(anchor, label, a.combo >= 6 ? Theme.GOLD : Theme.ACCENT);
		}
		if (a.bonusDrop > 0)
		{
			Point p = center(anchor);
			floatAt(p.x, p.y - 50, "BONUS DROP  +" + a.bonusDrop, Theme.GOLD, 28);
			burstAt(p.x, p.y, Theme.GOLD, 60, true);
			Sound.play(a.bonusDrop >= 100 ? "jackpot" : "coins");
			if (a.bonusDrop >= 100)
			{
				shake(14, 6);
			}
		}
		celebrateLevels(a, loud);
		for (Rewards.Badge b : a.badges)
		{
			toast("Badge: " + b.name, b.desc + "  (+50 XP)", Theme.GOLD, "badge");
			Sound.play("badge");
		}
		for (String r : a.records)
		{
			toast("New record", r, Theme.PURPLE, "record");
		}
		if (a.themeUnlocked != null)
		{
			toast("Theme unlocked: " + a.themeUnlocked, "Pick it in Stats", Theme.BLUE, "theme");
		}
		if (a.goalJustMet)
		{
			goal(a);
		}
	}

	private void celebrateLevels(Rewards.Award a, boolean loud)
	{
		if (a.rankedUp())
		{
			showModal(new RankUp(a.rankAfter, a.levelAfter));
		}
		else if (a.leveledUp())
		{
			banner("LEVEL " + a.levelAfter, Rewards.RANKS[a.rankAfter], Rewards.rankColor(a.rankAfter));
			Sound.play("levelup");
			confetti(loud ? 80 : 40, null);
			flash(Rewards.rankColor(a.rankAfter), 0.18f);
		}
	}

	private void goal(Rewards.Award a)
	{
		banner("DAILY GOAL!", a.streakAfter > 1 ? a.streakAfter + "-day streak" + (a.usedFreeze ? " (a freeze saved it)" : "") : "Streak started", Theme.WARN);
		Sound.play("goal");
		confetti(90, null);
		toast("Daily goal complete", "Nice work. Anything more today is bonus, so stopping here is a win too.", Theme.WARN, "goal");
	}

	// ------------------------------------------------------------------ the loop

	private void step()
	{
		long now = System.nanoTime();
		double dt = Math.min(0.05, (now - last) / 1e9);
		last = now;
		for (Iterator<Particle> it = parts.iterator(); it.hasNext();)
		{
			Particle p = it.next();
			p.life -= dt;
			if (p.life <= 0)
			{
				it.remove();
				continue;
			}
			p.vy += p.gravity * dt;
			p.vx *= 0.99;
			p.x += p.vx * dt;
			p.y += p.vy * dt;
			p.rot += p.spin * dt;
		}
		for (Iterator<Floater> it = floats.iterator(); it.hasNext();)
		{
			Floater f = it.next();
			f.life -= dt;
			f.y -= 46 * dt;
			if (f.life <= 0)
			{
				it.remove();
			}
		}
		for (Iterator<Toast> it = toasts.iterator(); it.hasNext();)
		{
			Toast t = it.next();
			t.life -= dt;
			if (t.life <= 0)
			{
				it.remove();
			}
		}
		if (banner != null)
		{
			banner.life -= dt;
			if (banner.life <= 0)
			{
				banner = null;
			}
		}
		flashA = Math.max(0, flashA - (float) dt * 1.6f);
		Component scr = app.current();
		if (shakeLeft > 0 && scr != null)
		{
			shakeLeft--;
			float a = shakeAmp * shakeLeft / 18f;
			scr.setLocation((int) (rng.nextGaussian() * a), (int) (rng.nextGaussian() * a));
			if (shakeLeft == 0)
			{
				scr.setLocation(0, 0);
				shakeAmp = 0;
			}
		}
		if (modal != null)
		{
			modal.tick(System.currentTimeMillis() - modal.t0);
		}
		repaint();
		if (parts.isEmpty() && floats.isEmpty() && toasts.isEmpty() && banner == null && flashA <= 0 && shakeLeft == 0 && modal == null)
		{
			timer.stop();
		}
	}

	@Override
	protected void paintComponent(Graphics g0)
	{
		Graphics2D g = Theme.smooth(g0.create());
		int w = getWidth();
		int h = getHeight();
		if (modal != null)
		{
			modal.paint(g, w, h, System.currentTimeMillis() - modal.t0);
		}
		for (Particle p : parts)
		{
			float a = (float) Math.max(0, Math.min(1, p.life / p.max * 1.4));
			g.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, a));
			g.setColor(p.color);
			if (p.square)
			{
				Graphics2D g2 = (Graphics2D) g.create();
				g2.translate(p.x, p.y);
				g2.rotate(p.rot);
				g2.fillRect(-p.size / 2, -p.size / 4, p.size, p.size / 2 + 1);
				g2.dispose();
			}
			else
			{
				g.fillOval((int) p.x - p.size / 2, (int) p.y - p.size / 2, p.size, p.size);
			}
		}
		g.setComposite(AlphaComposite.SrcOver);
		for (Floater f : floats)
		{
			float a = (float) Math.max(0, Math.min(1, f.life / f.max * 1.6));
			g.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, a));
			Font font = Theme.font(f.size, true);
			g.setFont(font);
			FontMetrics fm = g.getFontMetrics();
			int tx = (int) f.x - fm.stringWidth(f.text) / 2;
			g.setColor(new Color(0, 0, 0, 140));
			g.drawString(f.text, tx + 2, (int) f.y + 2);
			g.setColor(f.color);
			g.drawString(f.text, tx, (int) f.y);
		}
		g.setComposite(AlphaComposite.SrcOver);
		if (banner != null)
		{
			paintBanner(g, w, h);
		}
		paintToasts(g, w);
		if (flashA > 0)
		{
			g.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, flashA));
			g.setColor(flashC);
			g.fillRect(0, 0, w, h);
			g.setComposite(AlphaComposite.SrcOver);
		}
		g.dispose();
	}

	private void paintBanner(Graphics2D g, int w, int h)
	{
		double t = 1 - banner.life / banner.max;
		float a = (float) (t < 0.1 ? t / 0.1 : t > 0.75 ? (1 - t) / 0.25 : 1);
		double scale = t < 0.12 ? 0.6 + 0.4 * easeOutBack(t / 0.12) : 1;
		Graphics2D b = (Graphics2D) g.create();
		b.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, Math.max(0, a)));
		b.translate(w / 2.0, h / 2.4);
		b.scale(scale, scale);
		glowText(b, banner.big, 0, 0, Theme.font(64, true), banner.color);
		b.setFont(Theme.font(22, true));
		FontMetrics fm = b.getFontMetrics();
		b.setColor(Theme.TEXT);
		b.drawString(banner.small, -fm.stringWidth(banner.small) / 2, 46);
		b.dispose();
	}

	private void paintToasts(Graphics2D g, int w)
	{
		int y = 70;
		for (int i = toasts.size() - 1; i >= 0; i--)
		{
			Toast t = toasts.get(i);
			double age = t.max - t.life;
			double slide = age < 0.25 ? 1 - easeOutCubic(age / 0.25) : 0;
			float a = (float) Math.min(1, t.life / 0.4);
			int tw = 360;
			int th = t.body.length() > 48 ? 78 : 62;
			int x = (int) (w - tw - 18 + slide * (tw + 30));
			Graphics2D b = (Graphics2D) g.create();
			b.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, Math.max(0, a)));
			b.setColor(new Color(0, 0, 0, 90));
			b.fillRoundRect(x + 3, y + 5, tw, th, 16, 16);
			b.setColor(Theme.CARD2);
			b.fillRoundRect(x, y, tw, th, 16, 16);
			b.setColor(t.color);
			b.setStroke(new BasicStroke(2f));
			b.drawRoundRect(x, y, tw, th, 16, 16);
			Icons.draw(b, t.kind, x + 30, y + th / 2, 16, t.color);
			b.setFont(Theme.font(15, true));
			b.setColor(Theme.TEXT);
			b.drawString(t.title, x + 58, y + 24);
			b.setFont(Theme.font(13, false));
			b.setColor(Theme.MUTED);
			List<String> lines = wrap(b, t.body, tw - 72);
			for (int k = 0; k < Math.min(2, lines.size()); k++)
			{
				b.drawString(lines.get(k), x + 58, y + 44 + k * 17);
			}
			b.dispose();
			y += th + 10;
		}
	}

	// ------------------------------------------------------------------ helpers

	static double easeOutBack(double t)
	{
		double c1 = 1.70158;
		double c3 = c1 + 1;
		return 1 + c3 * Math.pow(t - 1, 3) + c1 * Math.pow(t - 1, 2);
	}

	static double easeOutCubic(double t)
	{
		return 1 - Math.pow(1 - Math.max(0, Math.min(1, t)), 3);
	}

	static void glowText(Graphics2D g, String s, int cx, int baseline, Font f, Color c)
	{
		g.setFont(f);
		FontMetrics fm = g.getFontMetrics();
		int x = cx - fm.stringWidth(s) / 2;
		java.awt.Composite old = g.getComposite();
		float baseA = old instanceof AlphaComposite ? ((AlphaComposite) old).getAlpha() : 1f;
		for (int r = 6; r >= 2; r -= 2)
		{
			g.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, 0.10f * baseA));
			g.setColor(c);
			for (int dx = -r; dx <= r; dx += r)
			{
				for (int dy = -r; dy <= r; dy += r)
				{
					g.drawString(s, x + dx, baseline + dy);
				}
			}
		}
		g.setComposite(old);
		g.setColor(new Color(0, 0, 0, 120));
		g.drawString(s, x + 2, baseline + 3);
		g.setColor(c);
		g.drawString(s, x, baseline);
	}

	static List<String> wrap(Graphics2D g, String text, int width)
	{
		List<String> out = new ArrayList<>();
		FontMetrics fm = g.getFontMetrics();
		StringBuilder line = new StringBuilder();
		for (String word : text.split(" "))
		{
			String t = line.length() == 0 ? word : line + " " + word;
			if (fm.stringWidth(t) > width && line.length() > 0)
			{
				out.add(line.toString());
				line = new StringBuilder(word);
			}
			else
			{
				line = new StringBuilder(t);
			}
		}
		if (line.length() > 0)
		{
			out.add(line.toString());
		}
		return out;
	}

	static final class Particle {
		double x, y, vx, vy, life, max, gravity, rot, spin;
		int size;
		Color color;
		boolean square;
	}

	static final class Floater {
		double x, y, life, max;
		String text;
		Color color;
		int size;
	}

	static final class Toast {
		String title, body, kind;
		Color color;
		double life, max;
	}

	static final class Banner {
		String big, small;
		Color color;
		double life, max;
	}

	// ------------------------------------------------------------------ modals

	/** A full-window card that owns the keyboard until it's dismissed. */
	abstract static class Modal {
		long t0;
		Runnable onClose;

		abstract void paint(Graphics2D g, int w, int h, long ms);

		void tick(long ms)
		{
		}

		abstract void key(int code);

		abstract void click();

		/** A click at a point; most modals don't care where. */
		void click(int x, int y)
		{
			click();
		}
	}

	static void dim(Graphics2D g, int w, int h, float a)
	{
		g.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, a));
		g.setColor(new Color(5, 8, 15));
		g.fillRect(0, 0, w, h);
		g.setComposite(AlphaComposite.SrcOver);
	}

	static void card(Graphics2D g, int x, int y, int w, int h, Color edge)
	{
		g.setColor(new Color(0, 0, 0, 120));
		g.fillRoundRect(x + 6, y + 10, w, h, 26, 26);
		g.setPaint(new GradientPaint(x, y, Theme.CARD2, x, y + h, Theme.CARD));
		g.fill(new RoundRectangle2D.Double(x, y, w, h, 26, 26));
		g.setPaint(null);
		g.setStroke(new BasicStroke(2.5f));
		g.setColor(edge);
		g.draw(new RoundRectangle2D.Double(x, y, w, h, 26, 26));
		g.setStroke(new BasicStroke(1f));
	}

	/** Rank-up: a rare, big moment. */
	final class RankUp extends Modal {
		private final int rank;
		private final int level;
		private boolean played;

		RankUp(int rank, int level)
		{
			this.rank = rank;
			this.level = level;
			Music.duck(true);
			onClose = () -> Music.duck(false);
		}

		@Override
		void tick(long ms)
		{
			if (!played && ms > 120)
			{
				played = true;
				Sound.play("rankup");
				confetti(160, null);
				flash(Rewards.rankColor(rank), 0.35f);
				shake(20, 7);
			}
		}

		@Override
		void paint(Graphics2D g, int w, int h, long ms)
		{
			dim(g, w, h, (float) Math.min(0.78, ms / 300.0));
			double s = ms < 400 ? 0.5 + 0.5 * easeOutBack(ms / 400.0) : 1;
			Graphics2D b = (Graphics2D) g.create();
			b.translate(w / 2.0, h / 2.0);
			b.scale(s, s);
			Color c = Rewards.rankColor(rank);
			b.setPaint(new RadialGradientPaint(0, -20, 260, new float[] { 0f, 1f }, new Color[] { new Color(c.getRed(), c.getGreen(), c.getBlue(), 90),
					new Color(c.getRed(), c.getGreen(), c.getBlue(), 0) }));
			b.fillOval(-260, -280, 520, 520);
			b.setPaint(null);
			Icons.emblem(b, 0, -70, 80, rank, level);
			glowText(b, "RANK UP!", 0, 60, Theme.font(54, true), c);
			b.setFont(Theme.font(26, true));
			FontMetrics fm = b.getFontMetrics();
			String r = Rewards.RANKS[rank] + "  ·  Level " + level;
			b.setColor(Theme.TEXT);
			b.drawString(r, -fm.stringWidth(r) / 2, 104);
			if (ms > 1200)
			{
				b.setFont(Theme.font(15, false));
				fm = b.getFontMetrics();
				String k = "Enter to continue";
				b.setColor(Theme.MUTED);
				b.drawString(k, -fm.stringWidth(k) / 2, 150);
			}
			b.dispose();
		}

		@Override
		void key(int code)
		{
			if (System.currentTimeMillis() - t0 > 700 && (code == KeyEvent.VK_ENTER || code == KeyEvent.VK_SPACE || code == KeyEvent.VK_ESCAPE))
			{
				closeModal();
			}
		}

		@Override
		void click()
		{
			key(KeyEvent.VK_ENTER);
		}
	}
}
