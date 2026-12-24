package roadToQuant;

import java.awt.BorderLayout;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.event.KeyEvent;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTextArea;
import javax.swing.KeyStroke;

/**
 * Rapid-fire pattern recognition, no typing: read a problem, pick the approach (or the Big-O).
 * Good for a plane or a train: it's the "which tool?" half of every interview question.
 */
final class DrillScreen extends Screen {

	private static final long serialVersionUID = 1L;

	@Override
	String studyKind()
	{
		return "coding";
	}
	private static final String[] KINDS = { "Mixed", "Approach", "Big-O" };
	private static int kind;

	private final Random rng = new Random();
	private final JPanel body = new JPanel();
	private final List<GameButton> kindButtons = new ArrayList<>();
	private final JLabel score = Ui.label("", Theme.font(15, true), Theme.TEXT);
	private final List<Ui.Option> options = new ArrayList<>();
	private Problem problem;
	private Problem.Step step;
	private int[] order;
	private boolean answered;
	private boolean missedThis;
	private int right;
	private int total;
	private int streak;
	private int best;
	private JTextArea feedback;
	private GameButton nextB;
	private String lastKey = "";
	private long askedAt;
	private final Hud hud;
	private final SpeedBar speed = new SpeedBar();

	DrillScreen(App app)
	{
		super(app);
		hud = new Hud(app.rewards());
		JPanel top = new JPanel(new BorderLayout());
		top.setOpaque(false);
		top.setBorder(BorderFactory.createEmptyBorder(14, 20, 10, 20));
		JPanel lt = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
		lt.setOpaque(false);
		GameButton back = new GameButton("◀  Home", Theme.GRAY, e -> app.showTitle());
		back.setPreferredSize(new Dimension(110, 40));
		lt.add(back);
		lt.add(Box.createHorizontalStrut(16));
		lt.add(Ui.label("Pattern Drill", Theme.font(24, true), Theme.TEXT));
		top.add(lt, BorderLayout.WEST);
		JPanel scoreRow = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
		scoreRow.setOpaque(false);
		scoreRow.setBorder(BorderFactory.createEmptyBorder(8, 2, 0, 0));
		scoreRow.add(score);
		top.add(scoreRow, BorderLayout.SOUTH);
		JPanel kinds = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
		kinds.setOpaque(false);
		kinds.add(hud);
		kinds.add(Box.createHorizontalStrut(10));
		for (int i = 0; i < KINDS.length; i++)
		{
			final int k = i;
			GameButton b = new GameButton(KINDS[i], Theme.CARD2, e -> {
				kind = k;
				paintKinds();
				nextQuestion();
			});
			b.setFont(Theme.font(14, true));
			b.setPreferredSize(new Dimension(104, 36));
			kindButtons.add(b);
			kinds.add(b);
		}
		top.add(kinds, BorderLayout.EAST);
		add(top, BorderLayout.NORTH);

		body.setOpaque(false);
		body.setLayout(new BoxLayout(body, BoxLayout.Y_AXIS));
		body.setBorder(BorderFactory.createEmptyBorder(30, 0, 30, 0));
		JPanel holder = Ui.column(body, Theme.BG, 860);
		javax.swing.JScrollPane sp = Theme.scroll(holder, Theme.BG);
		sp.addComponentListener(new java.awt.event.ComponentAdapter() {
			@Override
			public void componentResized(java.awt.event.ComponentEvent e)
			{
				holder.revalidate();
			}
		});
		add(sp, BorderLayout.CENTER);

		key(KeyStroke.getKeyStroke(KeyEvent.VK_ESCAPE, 0), "back", app::showTitle);
		key(KeyStroke.getKeyStroke(KeyEvent.VK_L, 0), "list", () -> {
			if (locked())
			{
				app.showList();
			}
		});
		key(KeyStroke.getKeyStroke(KeyEvent.VK_ENTER, 0), "next", () -> {
			if (answered)
			{
				nextQuestion();
			}
		});
		for (int i = 0; i < 4; i++)
		{
			final int k = i;
			key(KeyStroke.getKeyStroke(KeyEvent.VK_1 + i, 0), "opt" + i, () -> choose(k));
		}
		paintKinds();
		nextQuestion();
	}

	String problemKey()
	{
		return problem == null ? null : problem.key;
	}

	/** Fewer than Blitz.MIN_LEARNED problems learned: the drill shows how to open it instead of a question. */
	boolean locked()
	{
		return problem == null;
	}

	int rightKey()
	{
		if (order == null || step == null)
		{
			return -1;
		}
		for (int k = 0; k < order.length; k++)
		{
			if (order[k] == step.correct)
			{
				return k;
			}
		}
		return -1;
	}

	int total()
	{
		return total;
	}

	int right()
	{
		return right;
	}

	private void paintKinds()
	{
		for (int i = 0; i < kindButtons.size(); i++)
		{
			kindButtons.get(i).setBase(i == kind ? Theme.PURPLE : Theme.CARD2);
		}
	}

	void nextQuestion()
	{
		List<Problem> all = Blitz.learned(progress);
		if (all.size() < Blitz.MIN_LEARNED)
		{
			showLocked(all.size());
			return;
		}
		do
		{
			problem = all.get(rng.nextInt(all.size()));
		}
		while (problem.key.equals(lastKey) && all.size() > 1);
		lastKey = problem.key;
		boolean bigO = kind == 2 || (kind == 0 && rng.nextInt(3) == 0);
		step = bigO ? problem.steps.get(problem.steps.size() - 1) : problem.steps.get(0);
		order = step.order(rng.nextLong());
		answered = false;
		missedThis = false;
		askedAt = System.currentTimeMillis();
		render();
		speed.start();
	}

	private void showLocked(int known)
	{
		problem = null;
		step = null;
		order = null;
		answered = false;
		body.removeAll();
		options.clear();
		body.add(left(Ui.label("Learn a few problems first", Theme.font(26, true), Theme.TEXT)));
		body.add(Box.createVerticalStrut(10));
		body.add(left(Ui.wrap("The drill only asks about problems you've learned, so it never spoils one. Solve (or reveal) " + Blitz.MIN_LEARNED + " problems to open it: "
				+ known + " so far.", Theme.font(16, false), Theme.MUTED)));
		body.add(Box.createVerticalStrut(18));
		GameButton list = new GameButton("Go to the problems  (L)", Theme.BLUE, e -> app.showList());
		list.setPreferredSize(new Dimension(260, 44));
		body.add(left(list));
		body.revalidate();
		body.repaint();
	}

	private void render()
	{
		body.removeAll();
		options.clear();
		body.add(left(Ui.label(problem.category.toUpperCase() + "  ·  " + problem.difficulty.toUpperCase(), Theme.font(13, true), Theme.ACCENT)));
		body.add(Box.createVerticalStrut(6));
		body.add(left(Ui.label(problem.header(), Theme.font(26, true), Theme.TEXT)));
		body.add(Box.createVerticalStrut(8));
		body.add(left(Ui.wrap(summary(problem.desc), Theme.font(15, false), Theme.MUTED)));
		body.add(Box.createVerticalStrut(16));
		body.add(left(Ui.wrap(step.question.replace("`", ""), Theme.font(18, true), Theme.TEXT)));
		body.add(Box.createVerticalStrut(8));
		body.add(left(speed));
		body.add(Box.createVerticalStrut(10));
		for (int k = 0; k < order.length; k++)
		{
			final int key = k;
			String text = step.options.get(order[k]);
			Ui.Option o = new Ui.Option(k + 1, text, text.startsWith("`"));
			o.onClick(() -> choose(key));
			options.add(o);
			body.add(left(o));
			body.add(Box.createVerticalStrut(8));
		}
		feedback = Ui.wrap("", Theme.font(15, false), Theme.TEXT);
		body.add(left(feedback));
		body.add(Box.createVerticalStrut(10));
		nextB = new GameButton("Next  ▶   (Enter)", Theme.PURPLE.darker(), e -> nextQuestion());
		nextB.setPreferredSize(new Dimension(200, 42));
		nextB.setVisible(false);
		GameButton open = new GameButton("Open this problem", Theme.CARD2, e -> app.startProblem(problem, progress.rec(problem.key).level > 0));
		open.setFont(Theme.font(14, true));
		open.setPreferredSize(new Dimension(180, 42));
		body.add(left(Ui.row(10, nextB, open)));
		body.add(Box.createVerticalGlue());
		updateScore();
		body.revalidate();
		body.repaint();
	}

	/** The first sentence or two of the description, without the code marks. */
	static String summary(String desc)
	{
		String flat = desc.replace("`", "").replace("\n", " ");
		String[] parts = flat.split("(?<=[.!?])\\s+");
		String s = parts[0];
		if (parts.length > 1 && s.length() < 90)
		{
			s += " " + parts[1];
		}
		return s;
	}

	void choose(int k)
	{
		if (locked() || answered || k >= options.size())
		{
			return;
		}
		Ui.Option o = options.get(k);
		if (o.state() == Ui.Option.WRONG)
		{
			return;
		}
		int orig = order[k];
		if (orig == step.correct)
		{
			answered = true;
			speed.stop();
			total++;
			long ms = System.currentTimeMillis() - askedAt;
			Rewards.Award aw = app.rewards().drill(!missedThis, ms);
			if (!missedThis)
			{
				right++;
				streak++;
				best = Math.max(best, streak);
				Sound.play(Rewards.comboSound(aw.combo));
				if (app.fx() != null)
				{
					app.fx().burst(o, ms < 6000 ? Theme.GOLD : Theme.GOOD, 20 + 3 * Math.min(10, aw.combo));
				}
			}
			app.award(aw, o);
			for (Ui.Option x : options)
			{
				if (x != o)
				{
					x.setState(Ui.Option.DIM);
				}
			}
			o.setState(Ui.Option.RIGHT);
			feedback.setForeground(Theme.GOOD);
			feedback.setText((missedThis ? "Got it. " : "Right. ") + step.feedback.get(orig).replace("`", ""));
			nextB.setVisible(true);
			if (missedThis)
			{
				Sound.play("correct");
			}
		}
		else
		{
			missedThis = true;
			streak = 0;
			app.rewards().breakCombo();
			o.setState(Ui.Option.WRONG);
			feedback.setForeground(Theme.BAD);
			feedback.setText("Not quite. " + step.feedback.get(orig).replace("`", ""));
			Sound.play("wrong");
		}
		updateScore();
		body.revalidate();
		body.repaint();
	}

	private void updateScore()
	{
		int c = app.rewards().combo();
		String combo = c >= 3 ? "   ·   COMBO " + c + " (x" + Rewards.fmt(Rewards.comboMult(c)) + ")" : "";
		score.setText(total == 0 ? "Fast answers earn more." : right + " / " + total + " first try   ·   streak " + streak + combo);
		score.setForeground(c >= 6 ? Theme.GOLD : c >= 3 ? Theme.ACCENT : Theme.TEXT);
		hud.refresh();
	}

	@Override
	void refreshHud()
	{
		hud.refresh();
	}

	@Override
	void leave()
	{
		speed.stop();
		app.saveAll();
	}

	/** The speed bonus window shrinking as you think: gold = x1.5, teal = x1.2. */
	private final class SpeedBar extends JComponent {
		private static final long serialVersionUID = 1L;
		private final javax.swing.Timer t = new javax.swing.Timer(33, e -> repaint());
		private long frozen = -1;

		SpeedBar()
		{
			setPreferredSize(new Dimension(600, 28));
			setMaximumSize(new Dimension(Integer.MAX_VALUE, 28));
		}

		void start()
		{
			frozen = -1;
			t.start();
		}

		void stop()
		{
			frozen = System.currentTimeMillis() - askedAt;
			t.stop();
			repaint();
		}

		@Override
		protected void paintComponent(java.awt.Graphics g0)
		{
			java.awt.Graphics2D g = Theme.smooth(g0.create());
			long ms = frozen >= 0 ? frozen : System.currentTimeMillis() - askedAt;
			int w = getWidth();
			double left = Math.max(0, 1 - ms / 12_000.0);
			java.awt.Color c = ms < 6000 ? Theme.GOLD : ms < 12_000 ? Theme.ACCENT : Theme.GRAY;
			g.setColor(Theme.CARD);
			g.fillRoundRect(0, 16, w, 8, 8, 8);
			g.setColor(c);
			g.fillRoundRect(0, 16, (int) (w * left), 8, 8, 8);
			g.setFont(Theme.font(11, true));
			g.setColor(c);
			String lab = ms < 6000 ? "LIGHTNING x1.5" : ms < 12_000 ? "QUICK x1.2" : "";
			g.drawString(lab, Math.max(0, (int) (w * left) - g.getFontMetrics().stringWidth(lab)), 12);
			g.dispose();
		}
	}

	private static JComponent left(JComponent c)
	{
		c.setAlignmentX(Component.LEFT_ALIGNMENT);
		if (c instanceof JTextArea || c instanceof Ui.Option)
		{
			c.setMaximumSize(new Dimension(Integer.MAX_VALUE, Integer.MAX_VALUE));
		}
		return c;
	}
}
