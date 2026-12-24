package roadToQuant;

import java.awt.BasicStroke;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.GradientPaint;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Rectangle;
import java.awt.event.KeyEvent;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Random;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.JComponent;
import javax.swing.JPanel;
import javax.swing.KeyStroke;
import javax.swing.Timer;

/**
 * Rapid-fire questions at three paces: Sprint (90 s), Standard (2:30) or Practice (20 questions, no clock). Right
 * answers build a combo (and every 5 in a row adds 3 seconds); a wrong answer costs 3 seconds, then the clock stops
 * while you read the fix. Fast answers score extra, measured against how long the question takes to read.
 */
final class BlitzScreen extends Screen {

	private static final long serialVersionUID = 1L;

	@Override
	String studyKind()
	{
		return "coding";
	}
	static final long ROUND_MS = 90_000;
	static final long PENALTY_MS = 3_000;
	static final long BONUS_MS = 3_000;
	static final String[] PACES = { "Sprint", "Standard", "Practice" };
	static final long[] PACE_MS = { ROUND_MS, 150_000, 0 };
	static final int PRACTICE_QS = 20;

	private enum State { READY, COUNT, PLAY, OVER }

	private State state = State.READY;
	private String mode = Blitz.MIXED;
	private int pace = 1;
	private long roundMs = PACE_MS[1];
	private final Random rng = new Random();
	private final Board board = new Board();
	private final Hud hud;
	private final Starfield stars = new Starfield(160, 23);
	private final long born = System.currentTimeMillis();
	private final Timer timer = new Timer(16, e -> tick());

	private long last;
	private long timeLeft;
	private long countStart;
	private int score;
	private double shownScore;
	private int combo;
	private int bestCombo;
	private int right;
	private int answered;
	private Blitz.Q q;
	private long qStart;
	private int picked = -1;
	private long nextAt;
	private int lastTickSec = -1;
	private int bestBefore;
	private boolean record;
	private Rewards.Award award;
	private final List<String[]> misses = new ArrayList<>();
	private final List<Float> floats = new ArrayList<>();
	private final List<Rectangle> optionBoxes = new ArrayList<>();
	private final List<Rectangle> modeBoxes = new ArrayList<>();
	private final List<Rectangle> paceBoxes = new ArrayList<>();

	/** A floating "+150" style label: text, x, y, start time, color. */
	private static final class Float {
		final String text;
		final double x;
		final double y;
		final long at;
		final Color color;

		Float(String text, double x, double y, Color color)
		{
			this.text = text;
			this.x = x;
			this.y = y;
			this.at = System.currentTimeMillis();
			this.color = color;
		}
	}

	BlitzScreen(App app)
	{
		super(app);
		hud = new Hud(app.rewards());
		JPanel top = new JPanel(new BorderLayout());
		top.setOpaque(false);
		top.setBorder(BorderFactory.createEmptyBorder(14, 20, 6, 20));
		JPanel lt = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
		lt.setOpaque(false);
		GameButton back = new GameButton("◀  Home", Theme.GRAY, e -> leaveRound());
		back.setPreferredSize(new Dimension(110, 40));
		back.setFocusable(false);
		lt.add(back);
		lt.add(Box.createHorizontalStrut(16));
		lt.add(Ui.label("⚡ Blitz", Theme.font(24, true), Theme.TEXT));
		top.add(lt, BorderLayout.WEST);
		JPanel rt = new JPanel(new FlowLayout(FlowLayout.RIGHT, 0, 0));
		rt.setOpaque(false);
		rt.add(hud);
		top.add(rt, BorderLayout.EAST);
		add(top, BorderLayout.NORTH);
		add(board, BorderLayout.CENTER);
		setBackground(Theme.BG);
		key(KeyStroke.getKeyStroke(KeyEvent.VK_ENTER, 0), "go", this::enter2);
		key(KeyStroke.getKeyStroke(KeyEvent.VK_SPACE, 0), "go2", this::enter2);
		key(KeyStroke.getKeyStroke(KeyEvent.VK_ESCAPE, 0), "back", this::leaveRound);
		key(KeyStroke.getKeyStroke(KeyEvent.VK_M, 0), "mode", () -> cycle(1));
		key(KeyStroke.getKeyStroke(KeyEvent.VK_RIGHT, 0), "modeR", () -> cycle(1));
		key(KeyStroke.getKeyStroke(KeyEvent.VK_LEFT, 0), "modeL", () -> cycle(-1));
		key(KeyStroke.getKeyStroke(KeyEvent.VK_P, 0), "pace", () -> cyclePace(1));
		key(KeyStroke.getKeyStroke(KeyEvent.VK_DOWN, 0), "paceD", () -> cyclePace(1));
		key(KeyStroke.getKeyStroke(KeyEvent.VK_UP, 0), "paceU", () -> cyclePace(-1));
		for (int i = 0; i < 4; i++)
		{
			final int k = i;
			key(KeyStroke.getKeyStroke(KeyEvent.VK_1 + i, 0), "a" + i, () -> answer(k));
			key(KeyStroke.getKeyStroke(KeyEvent.VK_NUMPAD1 + i, 0), "n" + i, () -> answer(k));
		}
	}

	@Override
	void enter()
	{
		last = System.currentTimeMillis();
		timer.start();
	}

	@Override
	void leave()
	{
		timer.stop();
		app.saveAll();
	}

	@Override
	void refreshHud()
	{
		hud.refresh();
	}

	// ------------------------------------------------------------------ flow

	private void leaveRound()
	{
		if (state == State.PLAY || state == State.COUNT)
		{
			state = State.READY;
			Sound.play("click");
			return;
		}
		app.showTitle();
	}

	private void cycle(int d)
	{
		if (state != State.READY && state != State.OVER)
		{
			return;
		}
		int i = java.util.Arrays.asList(Blitz.MODES).indexOf(mode);
		mode = Blitz.MODES[(i + d + Blitz.MODES.length) % Blitz.MODES.length];
		Sound.play("click");
		state = State.READY;
	}

	private void cyclePace(int d)
	{
		if (state != State.READY && state != State.OVER)
		{
			return;
		}
		pace = (pace + d + PACES.length) % PACES.length;
		Sound.play("click");
		state = State.READY;
	}

	private boolean timed()
	{
		return PACE_MS[pace] > 0;
	}

	/** The high-score board for a mode at the current pace: Sprint keeps the plain mode name, Practice has none. */
	private String board(String m)
	{
		return boardKey(m, pace);
	}

	static String boardKey(String m, int pace)
	{
		return pace == 0 ? m : pace == 1 ? m + " (Standard)" : null;
	}

	/** Roughly how long the question takes to read: the speed bonus is measured against this. */
	static long readMs(Blitz.Q q)
	{
		int chars = q.prompt.length();
		if (q.code != null)
		{
			for (String l : q.code)
			{
				chars += l.trim().length();
			}
		}
		for (String o : q.options)
		{
			chars += o.length();
		}
		return Math.min(20_000, 1200 + 20L * chars);
	}

	private boolean holding()
	{
		return state == State.PLAY && q != null && picked >= 0 && picked != q.right && System.currentTimeMillis() < nextAt;
	}

	private void enter2()
	{
		if (state == State.READY || state == State.OVER)
		{
			start();
		}
		else if (state == State.PLAY && picked >= 0)
		{
			nextAt = 0;
		}
	}

	private boolean codeReady()
	{
		return !Blitz.codePool(progress).isEmpty();
	}

	/** How many problems you've learned (solved or revealed): Blitz opens at Blitz.MIN_LEARNED. */
	int learnedCount()
	{
		return Blitz.learned(progress).size();
	}

	void start()
	{
		if (learnedCount() < Blitz.MIN_LEARNED)
		{
			Sound.play("wrong");
			return;
		}
		if (Blitz.CODE.equals(mode) && !codeReady())
		{
			Sound.play("wrong");
			return;
		}
		state = State.COUNT;
		countStart = System.currentTimeMillis();
		score = 0;
		shownScore = 0;
		combo = 0;
		bestCombo = 0;
		right = 0;
		answered = 0;
		misses.clear();
		floats.clear();
		roundMs = PACE_MS[pace];
		timeLeft = roundMs;
		lastTickSec = -1;
		award = null;
		record = false;
		bestBefore = timed() ? app.rewards().blitzBest(board(mode)) : 0;
		Sound.play("reel_tick");
	}

	private void nextQuestion()
	{
		q = Blitz.next(mode, progress, rng, q == null || q.p == null ? null : q.p.key);
		picked = -1;
		qStart = System.currentTimeMillis();
	}

	void answer(int i)
	{
		if (state != State.PLAY || q == null || picked >= 0 || i >= q.options.length)
		{
			return;
		}
		picked = i;
		answered++;
		long now = System.currentTimeMillis();
		Rectangle box = i < optionBoxes.size() ? optionBoxes.get(i) : new Rectangle(getWidth() / 2, getHeight() / 2, 0, 0);
		if (i == q.right)
		{
			combo++;
			bestCombo = Math.max(bestCombo, combo);
			right++;
			long took = now - qStart;
			long read = readMs(q);
			int bonus = took < read ? 50 : took < read * 9 / 5 ? 25 : 0;
			int gained = (int) Math.round(100 * Rewards.comboMult(combo)) + bonus;
			score += gained;
			floats.add(new Float("+" + gained + (bonus > 0 ? (bonus == 50 ? "  lightning" : "  quick") : ""), box.getCenterX(), box.y, bonus == 50 ? Theme.GOLD : Theme.GOOD));
			Sound.play(Rewards.comboSound(combo));
			if (combo % 5 == 0)
			{
				timeLeft += BONUS_MS;
				floats.add(new Float("+3s  TIME BONUS", board.getWidth() - 160, 70, Theme.GOLD));
				Sound.play("coins");
				if (app.fx() != null)
				{
					app.fx().burst(board, Theme.GOLD, 30);
				}
			}
			nextAt = now + 380;
		}
		else
		{
			combo = 0;
			if (timed())
			{
				timeLeft -= PENALTY_MS;
				floats.add(new Float("−3s", board.getWidth() - 140, 70, Theme.BAD));
			}
			Sound.play("wrong");
			if (app.fx() != null)
			{
				app.fx().shake(14, 7f);
			}
			misses.add(new String[] { q.kind + " · " + q.p.title, q.why });
			nextAt = Long.MAX_VALUE; // the clock stops until you've read the fix (Enter or click)
		}
	}

	private void tick()
	{
		long now = System.currentTimeMillis();
		long dt = Math.min(100, now - last);
		last = now;
		if (state == State.COUNT)
		{
			int sec = (int) ((now - countStart) / 700);
			if (sec != lastTickSec)
			{
				lastTickSec = sec;
				if (sec >= 1 && sec <= 2)
				{
					Sound.play("reel_tick");
				}
				if (sec == 3)
				{
					Sound.play("whoosh");
					state = State.PLAY;
					lastTickSec = -1;
					nextQuestion();
				}
			}
		}
		else if (state == State.PLAY)
		{
			boolean hold = holding();
			if (timed() && !hold)
			{
				timeLeft -= dt;
				int sec = (int) Math.ceil(timeLeft / 1000.0);
				if (sec <= 10 && sec != lastTickSec && sec > 0)
				{
					lastTickSec = sec;
					Sound.play("soft_tick");
				}
			}
			if (picked >= 0 && now >= nextAt)
			{
				if (timed() ? timeLeft > 0 : answered < PRACTICE_QS)
				{
					nextQuestion();
				}
				else
				{
					finish();
				}
			}
			else if (timed() && timeLeft <= 0 && !hold)
			{
				finish();
			}
		}
		shownScore += (score - shownScore) * 0.2;
		floats.removeIf(f -> now - f.at > 1200);
		board.repaint();
	}

	private void finish()
	{
		state = State.OVER;
		timeLeft = 0;
		record = timed() && score > bestBefore && score > 0;
		award = app.rewards().blitz(board(mode), score, right, answered);
		Sound.play(record ? "jackpot" : "goal");
		if (record && app.fx() != null)
		{
			app.fx().confetti(160, null);
		}
		app.award(award, board);
		app.saveAll();
	}

	// ------------------------------------------------------------------ painting

	private final class Board extends JComponent {
		private static final long serialVersionUID = 1L;

		Board()
		{
			addMouseListener(new MouseAdapter() {
				@Override
				public void mousePressed(MouseEvent e)
				{
					if (state == State.PLAY)
					{
						if (picked >= 0)
						{
							nextAt = 0;
							return;
						}
						for (int i = 0; i < optionBoxes.size(); i++)
						{
							if (optionBoxes.get(i).contains(e.getPoint()))
							{
								answer(i);
							}
						}
						return;
					}
					for (int i = 0; i < paceBoxes.size(); i++)
					{
						if (paceBoxes.get(i).contains(e.getPoint()) && (state == State.READY || state == State.OVER))
						{
							pace = i;
							state = State.READY;
							Sound.play("click");
							return;
						}
					}
					for (int i = 0; i < modeBoxes.size(); i++)
					{
						if (modeBoxes.get(i).contains(e.getPoint()) && (state == State.READY || state == State.OVER))
						{
							mode = Blitz.MODES[i];
							state = State.READY;
							Sound.play("click");
							return;
						}
					}
					if (state == State.READY || state == State.OVER)
					{
						start();
					}
				}
			});
		}

		@Override
		protected void paintComponent(Graphics g0)
		{
			Graphics2D g = Theme.smooth(g0.create());
			int W = getWidth();
			int H = getHeight();
			g.setColor(Theme.BG);
			g.fillRect(0, 0, W, H);
			stars.paint(g, W, H, (System.currentTimeMillis() - born) / 1000.0);
			switch (state)
			{
			case READY:
				paintReady(g, W, H);
				break;
			case COUNT:
				paintCount(g, W, H);
				break;
			case PLAY:
				paintPlay(g, W, H);
				break;
			default:
				paintOver(g, W, H);
			}
			long now = System.currentTimeMillis();
			for (Float f : floats)
			{
				double k = (now - f.at) / 1200.0;
				Viz.alpha(g, 1 - k * k);
				g.setFont(Theme.font(20, true));
				g.setColor(f.color);
				FontMetrics m = g.getFontMetrics();
				g.drawString(f.text, (float) (f.x - m.stringWidth(f.text) / 2.0), (float) (f.y - 30 * k));
				Viz.alpha(g, 1);
			}
			g.dispose();
		}

		private void modes(Graphics2D g, int cx, int y)
		{
			modeBoxes.clear();
			int bw = 200;
			int gap = 14;
			int x = cx - (Blitz.MODES.length * bw + (Blitz.MODES.length - 1) * gap) / 2;
			for (String m : Blitz.MODES)
			{
				Rectangle r = new Rectangle(x, y, bw, 70);
				modeBoxes.add(r);
				boolean on = m.equals(mode);
				boolean locked = Blitz.CODE.equals(m) && !codeReady();
				Viz.box(g, r.x, r.y, r.width, r.height, 16, on ? Theme.mix(Theme.CARD2, Theme.ACCENT, 0.35) : Theme.CARD, on ? Theme.ACCENT : Theme.LINE, on ? 2.4f : 1.2f);
				g.setFont(Theme.font(17, true));
				g.setColor(locked ? Theme.MUTED : Theme.TEXT);
				g.drawString(m, r.x + 16, r.y + 28);
				g.setFont(Theme.font(12, false));
				g.setColor(Theme.MUTED);
				String sub = locked ? "solve a problem first"
						: timed() ? "best " + String.format(Locale.ROOT, "%,d", app.rewards().blitzBest(board(m))) : "no clock · no high score";
				g.drawString(sub, r.x + 16, r.y + 50);
				x += bw + gap;
			}
		}

		/** Sprint / Standard / Practice pills under the mode boxes. */
		private void paces(Graphics2D g, int cx, int y)
		{
			paceBoxes.clear();
			String[] sub = { "1:30", "2:30", PRACTICE_QS + " Qs, no clock" };
			int bw = 190;
			int gap = 10;
			int x = cx - (PACES.length * bw + (PACES.length - 1) * gap) / 2;
			for (int i = 0; i < PACES.length; i++)
			{
				Rectangle r = new Rectangle(x, y, bw, 36);
				paceBoxes.add(r);
				boolean on = i == pace;
				Viz.box(g, r.x, r.y, r.width, r.height, 18, on ? Theme.mix(Theme.CARD2, Theme.GOLD, 0.25) : Theme.CARD, on ? Theme.GOLD : Theme.LINE,
						on ? 2f : 1f);
				g.setFont(Theme.font(14, true));
				g.setColor(on ? Theme.TEXT : Theme.MUTED);
				FontMetrics m1 = g.getFontMetrics();
				g.setFont(Theme.font(12, false));
				FontMetrics m2 = g.getFontMetrics();
				int tw = m1.stringWidth(PACES[i]) + 8 + m2.stringWidth(sub[i]);
				int tx = r.x + (bw - tw) / 2;
				g.setFont(Theme.font(14, true));
				g.drawString(PACES[i], tx, r.y + 23);
				g.setFont(Theme.font(12, false));
				g.setColor(Theme.MUTED);
				g.drawString(sub[i], tx + m1.stringWidth(PACES[i]) + 8, r.y + 23);
				x += bw + gap;
			}
		}

		private void paintReady(Graphics2D g, int W, int H)
		{
			int cx = W / 2;
			int y = Math.max(40, H / 2 - 220);
			g.setFont(Theme.font(64, true));
			Fx.glowText(g, "BLITZ", cx, y + 60, Theme.font(64, true), Theme.GOLD);
			g.setFont(Theme.font(16, false));
			g.setColor(Theme.MUTED);
			String[] lines = { "Name the pattern, pick the Big-O, fill in the missing line, spot the bug.",
					"Right answers build a combo (x1.5 at 3, x2 at 6, x3 at 10). Fast answers score extra (longer questions allow more time).",
					timed() ? "Every 5 in a row: +3 seconds. A wrong answer costs 3 seconds, then the clock stops while you read the fix."
							: "Practice: " + PRACTICE_QS + " questions, no clock. Read every fix, then press Enter for the next one." };
			int ly = y + 100;
			for (String l : lines)
			{
				FontMetrics m = g.getFontMetrics();
				g.drawString(l, cx - m.stringWidth(l) / 2, ly);
				ly += 24;
			}
			modes(g, cx, ly + 20);
			paces(g, cx, ly + 104);
			g.setFont(Theme.font(13, false));
			g.setColor(Theme.MUTED);
			int known = learnedCount();
			boolean open = known >= Blitz.MIN_LEARNED;
			String note = open ? "Every question is about a problem you've learned (" + known + " solved or revealed), so nothing gets spoiled. Each wrong code option is a real bug that fails the tests."
					: "Blitz only asks about problems you've learned. Solve (or reveal) " + Blitz.MIN_LEARNED + " problems to open it: " + known + " so far.";
			if (!open)
			{
				g.setFont(Theme.font(14, true));
				g.setColor(Theme.WARN);
			}
			FontMetrics m = g.getFontMetrics();
			g.drawString(note, cx - m.stringWidth(note) / 2, ly + 168);
			Viz.box(g, cx - 160, ly + 190, 320, 56, 18, open ? Theme.ACCENT.darker() : Theme.GRAY, null, 1);
			Viz.center(g, open ? "Start  (Enter)" : "Locked", cx, ly + 218, 20, false, Theme.TEXT, 300);
			g.setFont(Theme.font(12, false));
			g.setColor(Theme.MUTED);
			String keys = "Left/Right or M: mode   ·   Up/Down or P: pace   ·   1-4: answer   ·   Esc: quit the round";
			g.drawString(keys, cx - g.getFontMetrics().stringWidth(keys) / 2, ly + 272);
		}

		private void paintCount(Graphics2D g, int W, int H)
		{
			long t = System.currentTimeMillis() - countStart;
			int n = 3 - (int) (t / 700);
			double k = (t % 700) / 700.0;
			String s = n > 0 ? String.valueOf(n) : "GO!";
			Font f = Theme.font((int) (140 - 40 * k), true);
			Viz.alpha(g, 1 - k * 0.6);
			Fx.glowText(g, s, W / 2, H / 2 + 40, f, n > 0 ? Theme.TEXT : Theme.GOLD);
			Viz.alpha(g, 1);
		}

		private void paintPlay(Graphics2D g, int W, int H)
		{
			int pad = 30;
			// HUD: score, combo, time
			g.setFont(Theme.font(13, true));
			g.setColor(Theme.MUTED);
			g.drawString("SCORE", pad, 26);
			g.setFont(Theme.font(34, true));
			g.setColor(Theme.TEXT);
			g.drawString(String.format(Locale.ROOT, "%,d", Math.round(shownScore)), pad, 62);
			g.setFont(Theme.font(12, false));
			g.setColor(Theme.MUTED);
			g.drawString(timed() ? "best " + String.format(Locale.ROOT, "%,d", bestBefore) + (score > bestBefore && bestBefore > 0 ? "   NEW BEST PACE!" : "")
					: "practice", pad, 80);
			int cx = W / 2;
			if (combo >= 2)
			{
				Color cc = combo >= 10 ? Theme.GOLD : combo >= 6 ? Theme.WARN : combo >= 3 ? Theme.ACCENT : Theme.TEXT;
				Icons.flame(g, cx - 70, 50, 30, true);
				g.setFont(Theme.font(28, true));
				g.setColor(cc);
				g.drawString(combo + " in a row", cx - 48, 58);
				g.setFont(Theme.font(13, true));
				g.drawString("x" + Rewards.fmt(Rewards.comboMult(combo)), cx - 46, 78);
			}
			int sec = (int) Math.ceil(Math.max(0, timeLeft) / 1000.0);
			boolean low = timed() && sec <= 10;
			boolean hold = holding();
			g.setFont(Theme.font(34, true));
			String ts = timed() ? String.format(Locale.ROOT, "%d:%02d", sec / 60, sec % 60) : Math.min(PRACTICE_QS, answered + (picked >= 0 ? 0 : 1)) + " / " + PRACTICE_QS;
			FontMetrics tm = g.getFontMetrics();
			g.setColor(hold && timed() ? Theme.MUTED : low ? (System.currentTimeMillis() / 250 % 2 == 0 ? Theme.BAD : Theme.WARN) : Theme.TEXT);
			g.drawString(ts, W - pad - tm.stringWidth(ts), 62);
			if (hold && timed())
			{
				g.setFont(Theme.font(12, true));
				g.setColor(Theme.MUTED);
				String ps = "clock paused";
				g.drawString(ps, W - pad - g.getFontMetrics().stringWidth(ps), 80);
			}
			// time bar (practice: progress through the questions)
			double frac = timed() ? Math.max(0, Math.min(1, timeLeft / (double) roundMs)) : answered / (double) PRACTICE_QS;
			g.setColor(Theme.CARD);
			g.fillRoundRect(pad, 92, W - 2 * pad, 10, 10, 10);
			Color bc = low ? Theme.BAD : frac < 0.33 ? Theme.WARN : Theme.ACCENT;
			g.setPaint(new GradientPaint(pad, 0, bc.darker(), pad + (float) ((W - 2 * pad) * frac), 0, bc));
			g.fillRoundRect(pad, 92, (int) ((W - 2 * pad) * Math.min(1, frac)), 10, 10, 10);
			g.setPaint(null);
			if (q == null)
			{
				return;
			}
			// question card
			int cw = Math.min(980, W - 2 * pad);
			int x = (W - cw) / 2;
			int y = 122;
			Color kc = q.kind.startsWith("SPOT") ? Theme.BAD : q.kind.startsWith("MISSING") ? Theme.PURPLE : q.kind.startsWith("BIG") ? Theme.BLUE : Theme.ACCENT;
			g.setFont(Theme.font(13, true));
			g.setColor(kc);
			g.drawString(q.kind + "   ·   " + q.p.category + "   ·   " + q.p.difficulty, x, y + 14);
			y += 26;
			Font pf = Theme.font(19, true);
			for (String l : AnimCanvas.wrap(g.getFontMetrics(pf), q.prompt, cw))
			{
				AnimCanvas.drawRich(g, l, x, y + 18, pf);
				y += 26;
			}
			y += 8;
			if (q.code != null)
			{
				Font cf = Theme.mono(14);
				FontMetrics cm = g.getFontMetrics(cf);
				int lh = 21;
				int indent = Integer.MAX_VALUE;
				for (String l : q.code)
				{
					if (!l.trim().isEmpty())
					{
						int k = 0;
						while (k < l.length() && l.charAt(k) == ' ')
						{
							k++;
						}
						indent = Math.min(indent, k);
					}
				}
				indent = indent == Integer.MAX_VALUE ? 0 : indent;
				int maxChars = (cw - 60) / cm.charWidth('m');
				List<List<String>> rows = new ArrayList<>();
				int total = 0;
				for (int i = 0; i < q.code.length; i++)
				{
					String line = q.code[i].length() > indent ? q.code[i].substring(indent) : q.code[i].trim();
					List<String> w = i == q.blank ? java.util.Collections.singletonList(line) : CodeView.wrapCode(line, maxChars);
					rows.add(w);
					total += w.size();
				}
				int chh = total * lh + 16;
				Viz.box(g, x, y, cw, chh, 12, Theme.EDITOR, Theme.LINE, 1);
				int row = 0;
				for (int i = 0; i < q.code.length; i++)
				{
					int ly = y + 8 + row * lh + 15;
					g.setFont(Theme.mono(11));
					g.setColor(new Color(80, 94, 118));
					String num = String.valueOf(q.firstLine + i + 1);
					g.drawString(num, x + 34 - g.getFontMetrics().stringWidth(num), ly);
					List<String> w = rows.get(i);
					if (i == q.blank)
					{
						String line = w.get(0);
						int lead = 0;
						while (lead < line.length() && line.charAt(lead) == ' ')
						{
							lead++;
						}
						int bx = x + 46 + lead * cm.charWidth('m');
						g.setColor(new Color(167, 139, 250, 50));
						g.fillRoundRect(bx, ly - 15, Math.min(cw - (bx - x) - 14, 420), 20, 8, 8);
						g.setColor(Theme.PURPLE);
						g.setStroke(new BasicStroke(1.5f, BasicStroke.CAP_BUTT, BasicStroke.JOIN_MITER, 10f, new float[] { 5, 4 }, 0));
						g.drawRoundRect(bx, ly - 15, Math.min(cw - (bx - x) - 14, 420), 20, 8, 8);
						g.setStroke(new BasicStroke(1));
						g.setFont(Theme.font(13, true));
						g.drawString("?", bx + 10, ly);
						row++;
						continue;
					}
					for (String part : w)
					{
						CodeView.drawLine(g, part, x + 46, y + 8 + row * lh + 15, cf, cm.charWidth('m'));
						row++;
					}
				}
				y += chh + 12;
			}
			optionBoxes.clear();
			boolean codeOpts = q.kind.startsWith("MISSING");
			Font of = codeOpts ? Theme.mono(14) : Theme.font(16, false);
			for (int i = 0; i < q.options.length; i++)
			{
				List<String> l = AnimCanvas.wrap(g.getFontMetrics(of), q.options[i], cw - 80);
				int oh = Math.max(44, 18 + l.size() * 21);
				Color bg = Theme.CARD2;
				Color bd = Theme.LINE;
				if (picked >= 0)
				{
					if (i == q.right)
					{
						bg = Theme.mix(Theme.CARD2, Theme.GOOD, 0.4);
						bd = Theme.GOOD;
					}
					else if (i == picked)
					{
						bg = Theme.mix(Theme.CARD2, Theme.BAD, 0.4);
						bd = Theme.BAD;
					}
				}
				Viz.box(g, x, y, cw, oh, 12, bg, bd, 1.6f);
				Viz.box(g, x + 10, y + oh / 2.0 - 13, 26, 26, 8, Theme.BG, kc, 1.2f);
				Viz.center(g, String.valueOf(i + 1), x + 23, y + oh / 2.0, 13, false, Theme.TEXT, 24);
				int ty = y + oh / 2 - (l.size() - 1) * 10 + 5;
				for (String s : l)
				{
					if (codeOpts)
					{
						CodeView.drawLine(g, s, x + 50, ty, of, g.getFontMetrics(of).charWidth('m'));
					}
					else
					{
						AnimCanvas.drawRich(g, s, x + 50, ty, of);
					}
					ty += 21;
				}
				optionBoxes.add(new Rectangle(x, y, cw, oh));
				y += oh + 8;
			}
			if (picked >= 0 && picked != q.right)
			{
				Font wf = Theme.font(15, true);
				List<String> why = AnimCanvas.wrap(g.getFontMetrics(wf), q.why, cw);
				int wy = y + 18;
				g.setColor(Theme.WARN);
				for (String l : why)
				{
					g.setColor(Theme.WARN);
					AnimCanvas.drawRich(g, l, x, wy, wf);
					wy += 21;
				}
				g.setFont(Theme.font(13, true));
				g.setColor(Theme.ACCENT);
				g.drawString("Enter or click: next question", x, wy + 6);
			}
		}

		private void paintOver(Graphics2D g, int W, int H)
		{
			int cx = W / 2;
			int y = Math.max(30, H / 2 - 260);
			g.setFont(Theme.font(16, true));
			g.setColor(Theme.MUTED);
			String hd = (timed() ? "TIME!   " : "DONE!   ") + mode + " Blitz  ·  " + PACES[pace];
			g.drawString(hd, cx - g.getFontMetrics().stringWidth(hd) / 2, y + 10);
			Fx.glowText(g, String.format(Locale.ROOT, "%,d", Math.round(shownScore)), cx, y + 90, Theme.font(72, true), record ? Theme.GOLD : Theme.TEXT);
			if (record)
			{
				Fx.glowText(g, "NEW HIGH SCORE!", cx, y + 132, Theme.font(26, true), Theme.GOLD);
			}
			else
			{
				g.setFont(Theme.font(15, false));
				g.setColor(Theme.MUTED);
				String b = "best " + String.format(Locale.ROOT, "%,d", Math.max(bestBefore, score));
				g.drawString(b, cx - g.getFontMetrics().stringWidth(b) / 2, y + 128);
			}
			int acc = answered == 0 ? 0 : Math.round(100f * right / answered);
			String[][] stats = { { right + " / " + answered, "right" }, { acc + "%", "accuracy" }, { String.valueOf(bestCombo), "best combo" },
					{ "+" + (award == null ? 0 : award.total), "XP" } };
			int sw = 150;
			int sx = cx - (stats.length * sw) / 2;
			for (String[] st : stats)
			{
				Viz.box(g, sx + 6, y + 156, sw - 12, 70, 14, Theme.CARD, null, 1);
				Viz.center(g, st[0], sx + sw / 2.0, y + 184, 22, false, Theme.TEXT, sw - 20);
				Viz.center(g, st[1], sx + sw / 2.0, y + 210, 12, false, Theme.MUTED, sw - 20);
				sx += sw;
			}
			int my = y + 256;
			if (!misses.isEmpty())
			{
				g.setFont(Theme.font(14, true));
				g.setColor(Theme.WARN);
				g.drawString("Review your misses", cx - 360, my);
				my += 8;
				for (int i = 0; i < misses.size() && i < 4; i++)
				{
					my += 22;
					g.setFont(Theme.font(12, true));
					g.setColor(Theme.MUTED);
					g.drawString(Viz.clip(misses.get(i)[0], 70), cx - 360, my);
					my += 19;
					g.setFont(Theme.mono(13));
					g.setColor(Theme.TEXT);
					g.drawString(Viz.clip(misses.get(i)[1], 92), cx - 360, my);
				}
				my += 10;
			}
			modes(g, cx, my + 14);
			paces(g, cx, my + 96);
			g.setFont(Theme.font(14, true));
			g.setColor(Theme.ACCENT);
			String again = "Enter: play again   ·   Esc: home";
			g.drawString(again, cx - g.getFontMetrics().stringWidth(again) / 2, my + 160);
		}
	}

	// test hooks
	String state()
	{
		return state.name();
	}

	Blitz.Q question()
	{
		return q;
	}

	void skipTime(long ms)
	{
		timeLeft -= ms;
		if (picked >= 0)
		{
			nextAt = 0;
		}
	}

	/** Moves on from a shown fix, like Enter. */
	void next()
	{
		enter2();
	}

	void setPace(int i)
	{
		pace = i;
	}

	String board()
	{
		return board(mode);
	}

	int score()
	{
		return score;
	}

	void setMode(String m)
	{
		mode = m;
	}
}
