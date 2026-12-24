package roadToQuant;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.GridBagLayout;
import java.awt.event.KeyEvent;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import java.util.function.Function;

import javax.swing.BorderFactory;
import javax.swing.JComponent;
import javax.swing.JPanel;
import javax.swing.JTextField;
import javax.swing.KeyStroke;
import javax.swing.SwingUtilities;
import javax.swing.Timer;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;

/**
 * Timed mental math, like the trading-firm tests: the answer moves on by itself the moment it's right (no Enter),
 * wrong answers just sit there until you fix them. Rounds: one skill for 60 s, a topic boss (mixed, with a target),
 * the 2-minute arcade (Zetamac's settings) and the 8-minute trader test (80 harder questions).
 */
final class SpeedScreen extends Screen {

	private static final long serialVersionUID = 1L;

	@Override
	String studyKind()
	{
		return "math";
	}

	/** What kind of round. */
	static final class Mode {
		final String id;
		final String title;
		final String blurb;
		final long ms;
		final int maxQuestions;
		final int target;
		final Function<Random, Quiz.Task> gen;
		Course.Skill skill;
		Course.Topic topic;

		Mode(String id, String title, String blurb, long ms, int maxQuestions, int target, Function<Random, Quiz.Task> gen)
		{
			this.id = id;
			this.title = title;
			this.blurb = blurb;
			this.ms = ms;
			this.maxQuestions = maxQuestions;
			this.target = target;
			this.gen = gen;
		}

		static Mode skill(Course.Skill k)
		{
			Mode m = new Mode("skill:" + k.id, k.name, "60 seconds. Hit " + k.speedTarget + " to master it.", 60_000, 0, k.speedTarget, k.gen);
			m.skill = k;
			m.topic = k.topic;
			return m;
		}

		static Mode boss(Course.Topic t)
		{
			List<Course.Skill> ks = t.skills;
			Mode m = new Mode("boss:" + t.id, "BOSS: " + t.name, "60 seconds, every skill in the topic mixed. Hit " + t.bossTarget() + " to win.", 60_000, 0, t.bossTarget(),
					r -> ks.get(r.nextInt(ks.size())).make(r));
			m.topic = t;
			return m;
		}

		static Mode zetamac()
		{
			return new Mode("zetamac", "2-minute arcade", "Zetamac's default settings: + and − up to 100, × and ÷ up to 12 × 100. 40 is good, 60+ is trading-firm level.", 120_000, 0, 40,
					QuickMaths::zetamac);
		}

		static Mode trader()
		{
			return new Mode("trader", "8-minute trader test", "80 harder questions in 8 minutes: decimals, fractions, percents, big products. Skip with Tab if you're stuck.", 480_000, 80, 50,
					QuickMaths::trader);
		}

		boolean boss()
		{
			return id.startsWith("boss:");
		}
	}

	private enum State {
		READY, COUNT, PLAY, OVER
	}

	private final Mode mode;
	private final Mastery mastery;
	private final Random rnd = new Random();
	private State state = State.READY;
	private long countStart;
	private long playStart;
	private long last;
	private long left;
	private int score;
	private int asked;
	private int skipped;
	private Quiz.Task task;
	private long flashUntil;
	private final List<String[]> misses = new ArrayList<>();
	private final Board board = new Board();
	private final JTextField field = new JTextField();
	private final Timer anim = new Timer(33, e -> frame());
	private Rewards.Award award;
	private int bestBefore;
	private boolean won;

	SpeedScreen(App app, Mode mode)
	{
		super(app);
		this.mode = mode;
		this.mastery = app.mastery();
		setBackground(Theme.BG);
		bestBefore = mode.skill != null ? mastery.best(mode.skill.id) : mastery.quickBest.getOrDefault(mode.id, 0);
		JPanel top = new JPanel(new BorderLayout());
		top.setOpaque(false);
		top.setBorder(BorderFactory.createEmptyBorder(10, 16, 6, 16));
		JPanel lt = new JPanel(new FlowLayout(FlowLayout.LEFT, 12, 0));
		lt.setOpaque(false);
		GameButton back = new GameButton(mode.topic != null ? "◀  Map" : "◀  Home", Theme.GRAY, e -> goBack());
		back.setPreferredSize(new Dimension(100, 38));
		back.setFocusable(false);
		lt.add(back);
		lt.add(Ui.label(mode.title, Theme.font(22, true), mode.boss() ? Theme.BAD : Theme.TEXT));
		top.add(lt, BorderLayout.WEST);
		JPanel rt = new JPanel(new FlowLayout(FlowLayout.RIGHT, 0, 0));
		rt.setOpaque(false);
		rt.add(new Hud(app.rewards()));
		top.add(rt, BorderLayout.EAST);
		add(top, BorderLayout.NORTH);
		add(board, BorderLayout.CENTER);

		field.setFont(Theme.mono(40));
		field.setHorizontalAlignment(JTextField.CENTER);
		field.setBackground(Theme.EDITOR);
		field.setForeground(Theme.TEXT);
		field.setCaretColor(Theme.TEXT);
		field.setBorder(BorderFactory.createCompoundBorder(BorderFactory.createLineBorder(Theme.LINE, 2, true), BorderFactory.createEmptyBorder(6, 14, 6, 14)));
		field.setPreferredSize(new Dimension(300, 72));
		field.getDocument().addDocumentListener(new DocumentListener() {
			@Override
			public void insertUpdate(DocumentEvent e)
			{
				typed();
			}

			@Override
			public void removeUpdate(DocumentEvent e)
			{
			}

			@Override
			public void changedUpdate(DocumentEvent e)
			{
			}
		});
		field.addActionListener(e -> {
			if (state != State.PLAY)
			{
				start();
			}
		});
		field.setFocusTraversalKeysEnabled(false);
		field.getInputMap().put(KeyStroke.getKeyStroke(KeyEvent.VK_TAB, 0), "skip");
		field.getActionMap().put("skip", new javax.swing.AbstractAction() {
			private static final long serialVersionUID = 1L;

			@Override
			public void actionPerformed(java.awt.event.ActionEvent e)
			{
				skip();
			}
		});
		board.setLayout(new GridBagLayout());
		JPanel fw = new JPanel(new BorderLayout());
		fw.setOpaque(false);
		fw.add(field);
		fw.setBorder(BorderFactory.createEmptyBorder(150, 0, 0, 0));
		board.add(fw);
		field.setVisible(false);

		key(KeyStroke.getKeyStroke(KeyEvent.VK_ENTER, 0), "start", () -> {
			if (state == State.READY || state == State.OVER)
			{
				start();
			}
		});
		key(KeyStroke.getKeyStroke(KeyEvent.VK_ESCAPE, 0), "back", this::goBack);
	}

	@Override
	void enter()
	{
		anim.start();
		SwingUtilities.invokeLater(this::requestFocusInWindow);
	}

	@Override
	void leave()
	{
		anim.stop();
		if (state == State.PLAY)
		{
			finish();
		}
	}

	private void goBack()
	{
		if (state == State.PLAY)
		{
			state = State.OVER;
		}
		app.saveAll();
		if (mode.topic != null)
		{
			app.showSection(mode.topic.section, mode.topic);
		}
		else
		{
			app.showTitle();
		}
	}

	void start()
	{
		state = State.COUNT;
		countStart = System.currentTimeMillis();
		score = 0;
		asked = 0;
		skipped = 0;
		misses.clear();
		award = null;
		won = false;
		bestBefore = mode.skill != null ? mastery.best(mode.skill.id) : mastery.quickBest.getOrDefault(mode.id, 0);
		field.setText("");
		field.setVisible(false);
		Sound.play("click");
		board.repaint();
	}

	private void begin()
	{
		state = State.PLAY;
		playStart = System.currentTimeMillis();
		last = playStart;
		left = mode.ms;
		field.setVisible(true);
		board.revalidate();
		nextQ();
		SwingUtilities.invokeLater(field::requestFocusInWindow);
	}

	private void nextQ()
	{
		Quiz.Task t;
		do
		{
			t = mode.gen.apply(rnd);
		}
		while (task != null && t.quick != null && t.quick.equals(task.quick));
		task = t;
		asked++;
		field.setText("");
	}

	/** Checks as you type: right answers move on immediately. */
	private void typed()
	{
		if (state != State.PLAY || task == null)
		{
			return;
		}
		String in = field.getText().trim();
		if (in.isEmpty() || in.equals("-") || in.endsWith("/") || in.endsWith("."))
		{
			return;
		}
		Quiz.Blank b = task.blanks.get(0);
		Expr e = Expr.tryParse(in.replace("%", ""));
		if (e == null || !e.vars.isEmpty())
		{
			return;
		}
		double v = e.value();
		boolean ok = Expr.close(v, b.value, 1e-9) || (b.tol > 0 && Math.abs(v - b.value) <= b.tol && in.length() >= 4);
		if (ok)
		{
			score++;
			flashUntil = System.currentTimeMillis() + 160;
			Sound.play(score % 10 == 0 ? "combo2" : "soft_tick");
			SwingUtilities.invokeLater(() -> {
				if (mode.maxQuestions > 0 && asked >= mode.maxQuestions)
				{
					finish();
				}
				else
				{
					nextQ();
				}
			});
		}
	}

	private void skip()
	{
		if (state != State.PLAY || mode.maxQuestions == 0)
		{
			return;
		}
		misses.add(new String[] { task.quick, task.blanks.get(0).answerText() });
		skipped++;
		if (asked >= mode.maxQuestions)
		{
			finish();
		}
		else
		{
			nextQ();
		}
	}

	private void frame()
	{
		long now = System.currentTimeMillis();
		if (state == State.COUNT && now - countStart >= 2400)
		{
			begin();
		}
		else if (state == State.PLAY)
		{
			left -= now - last;
			last = now;
			if (left <= 0)
			{
				finish();
			}
		}
		board.repaint();
	}

	private void finish()
	{
		if (state != State.PLAY)
		{
			return;
		}
		state = State.OVER;
		field.setVisible(false);
		if (task != null && mode.maxQuestions == 0)
		{
			misses.add(new String[] { task.quick, task.blanks.get(0).answerText() });
		}
		String board0 = mode.skill == null ? mode.id : null;
		if (mode.skill != null)
		{
			mastery.speedRound(mode.skill, score);
		}
		won = score >= mode.target;
		if (mode.boss() && won)
		{
			boolean first = !mastery.bossBeaten(mode.topic);
			mastery.beatBoss(mode.topic);
			Rewards.Award a = app.rewards().bossExam(mode.topic.name, first);
			app.award(a, board);
			Sound.play("rankup");
			if (app.fx() != null)
			{
				app.fx().banner("BOSS DEFEATED", mode.topic.name, Theme.GOLD);
				app.fx().confetti(140, Theme.GOLD);
			}
		}
		award = app.rewards().speedRound(board0, score);
		app.award(award, board);
		if (!mode.boss())
		{
			Sound.play(score > bestBefore && bestBefore > 0 ? "goal" : won ? "soft_pass" : "whoosh");
		}
		app.saveAll();
		SwingUtilities.invokeLater(this::requestFocusInWindow);
	}

	// ------------------------------------------------------------------ drawing

	private final class Board extends JPanel {
		private static final long serialVersionUID = 1L;

		Board()
		{
			setOpaque(true);
			setBackground(Theme.BG);
		}

		@Override
		protected void paintComponent(Graphics g0)
		{
			super.paintComponent(g0);
			Graphics2D g = Theme.smooth(g0.create());
			int W = getWidth();
			int H = getHeight();
			int cx = W / 2;
			if (state == State.READY)
			{
				int y = Math.max(60, H / 2 - 160);
				Viz.center(g, mode.title, cx, y, 34, true, mode.boss() ? Theme.BAD : Theme.TEXT, W - 80);
				MathText.Para p = MathText.layout(mode.blurb, 17, Theme.MUTED, Math.min(720, W - 80));
				p.draw(g, cx - p.width / 2, y + 26);
				int by = y + 40 + (int) p.height + 20;
				String best = mode.skill != null ? "Best: " + bestBefore + "   ·   Mastery " + mastery.score(mode.skill.id) + "%" : "Best: " + bestBefore;
				Viz.center(g, best, cx, by, 16, false, Theme.TEXT, W - 80);
				Viz.box(g, cx - 150, by + 30, 300, 56, 18, Theme.ACCENT.darker(), null, 1);
				Viz.center(g, "Start  (Enter)", cx, by + 58, 20, false, Theme.TEXT, 280);
				Viz.center(g, "Type the answer. It moves on by itself when it's right." + (mode.maxQuestions > 0 ? "  Tab skips." : ""), cx, by + 120, 14, false, Theme.MUTED, W - 80);
			}
			else if (state == State.COUNT)
			{
				long t = System.currentTimeMillis() - countStart;
				String n = t < 800 ? "3" : t < 1600 ? "2" : "1";
				Viz.center(g, n, cx, H / 2, 120, true, Theme.ACCENT, 300);
			}
			else if (state == State.PLAY)
			{
				// timer bar
				double frac = Math.max(0, left / (double) mode.ms);
				int bw = Math.min(760, W - 80);
				Viz.box(g, cx - bw / 2, 26, bw, 12, 6, new Color(40, 54, 78), null, 1);
				Viz.box(g, cx - bw / 2, 26, Math.max(12, (int) (bw * frac)), 12, 6, left < 10_000 ? Theme.BAD : Theme.ACCENT, null, 1);
				int sec = (int) Math.ceil(left / 1000.0);
				g.setFont(Theme.font(18, true));
				g.setColor(left < 10_000 ? Theme.BAD : Theme.TEXT);
				String ts = sec / 60 + ":" + String.format("%02d", sec % 60);
				g.drawString(ts, cx + bw / 2 - g.getFontMetrics().stringWidth(ts), 62);
				g.setColor(Theme.TEXT);
				String sc = "Score " + score + (mode.maxQuestions > 0 ? "   ·   Q " + Math.min(asked, mode.maxQuestions) + " / " + mode.maxQuestions : "");
				g.drawString(sc, cx - bw / 2, 62);
				// target marker
				if (mode.target > 0)
				{
					g.setFont(Theme.font(13, false));
					g.setColor(score >= mode.target ? Theme.GOLD : Theme.MUTED);
					String tg = score >= mode.target ? "Target hit!" : "Target " + mode.target;
					g.drawString(tg, cx - g.getFontMetrics().stringWidth(tg) / 2, 62);
				}
				boolean flash = System.currentTimeMillis() < flashUntil;
				g.setFont(Theme.mono(Math.min(84, Math.max(48, W / 14))));
				FontMetrics m = g.getFontMetrics();
				String q = task == null ? "" : task.quick;
				g.setColor(flash ? Theme.GOOD : Theme.TEXT);
				g.drawString(q, cx - m.stringWidth(q) / 2, H / 2 - 30);
			}
			else
			{
				int y = Math.max(50, H / 2 - 200);
				boolean record = score > bestBefore && bestBefore > 0;
				String head = mode.boss() ? (won ? "BOSS DEFEATED" : "Not this time") : record ? "NEW BEST!" : won && mode.skill != null ? "MASTERED" : "Time!";
				Viz.center(g, head, cx, y, 40, true, won || record ? Theme.GOLD : Theme.TEXT, W - 80);
				Viz.center(g, score + " right", cx, y + 64, 56, true, Theme.TEXT, W - 80);
				String sub = (mode.target > 0 ? "Target " + mode.target : "") + "   ·   Best " + Math.max(bestBefore, score) + (mode.skill != null ? "   ·   Mastery " + mastery.score(mode.skill.id) + "%" : "");
				Viz.center(g, sub, cx, y + 104, 16, false, Theme.MUTED, W - 80);
				int my = y + 140;
				if (!misses.isEmpty())
				{
					g.setFont(Theme.font(14, true));
					g.setColor(Theme.MUTED);
					String t = mode.maxQuestions > 0 ? "Skipped" : "The one on screen when time ran out";
					g.drawString(t, cx - 200, my);
					my += 8;
					for (int k = 0; k < Math.min(6, misses.size()); k++)
					{
						my += 24;
						g.setFont(Theme.mono(16));
						g.setColor(Theme.TEXT);
						g.drawString(misses.get(k)[0], cx - 200, my);
						MathText.draw(g, "= " + misses.get(k)[1], cx + 60, my - 16, 16, Theme.GOLD, 200);
					}
					my += 20;
				}
				Viz.box(g, cx - 150, my + 10, 300, 54, 18, Theme.ACCENT.darker(), null, 1);
				Viz.center(g, "Again  (Enter)", cx, my + 37, 19, false, Theme.TEXT, 280);
				Viz.center(g, "Esc: back", cx, my + 90, 14, false, Theme.MUTED, 280);
			}
			g.dispose();
		}
	}

	// test hooks
	String state()
	{
		return state.name();
	}

	Quiz.Task task()
	{
		return task;
	}

	void answer(String s)
	{
		field.setText(s);
	}

	void skipTime(long ms)
	{
		left -= ms;
		frame();
	}

	void beginNow()
	{
		begin();
	}

	int score()
	{
		return score;
	}

	JComponent boardForTest()
	{
		return board;
	}
}
