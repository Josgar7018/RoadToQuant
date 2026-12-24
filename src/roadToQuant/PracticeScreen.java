package roadToQuant;

import java.awt.BasicStroke;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.KeyboardFocusManager;
import java.awt.event.KeyEvent;
import java.awt.geom.Ellipse2D;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Random;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextField;
import javax.swing.KeyStroke;
import javax.swing.SwingUtilities;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.text.JTextComponent;

/**
 * Working problems: a set of fresh problems for one skill (or a mixed review, or a boss exam). You fill in the
 * blanks and press Enter. No hints unless you ask: "Next step" (H) shows the next blank's answer, "Show solution"
 * (G) shows everything. In a boss exam there's no help and each problem gets one check.
 */
final class PracticeScreen extends Screen {

	private static final long serialVersionUID = 1L;

	@Override
	String studyKind()
	{
		return "math";
	}

	/** What to practice. */
	static final class Plan {
		final String kind; // skill, review, boss, daily, interview
		final Course.Topic topic; // null for daily review and mock interviews
		final List<Course.Skill> skills = new ArrayList<>();
		/** A fixed order of problems (daily review, interviews); empty means build it from skills. */
		final List<Course.Skill> fixed = new ArrayList<>();
		int count;
		int track = -1;
		int seconds;

		static final int REVIEW_MAX = 10;
		static final int INTERVIEW_QUESTIONS = 12;
		static final int INTERVIEW_SECONDS = 25 * 60;
		/** A mock interview needs at least this many learned skills in the track's sections. */
		static final int INTERVIEW_MIN_SKILLS = 3;
		static final String[] TRACKS = { "Trader", "Researcher", "Developer" };

		private Plan(String kind, Course.Topic topic)
		{
			this.kind = kind;
			this.topic = topic;
		}

		static Plan skill(Course.Skill k)
		{
			Plan p = new Plan("skill", k.topic);
			p.skills.add(k);
			p.count = 6;
			return p;
		}

		/** A mixed set from the skills in the topic you've learned (null if you haven't learned any yet). */
		static Plan review(Course.Topic t, Mastery m)
		{
			Plan p = new Plan("review", t);
			for (Course.Skill s : t.skills)
			{
				if (m.learned(s))
				{
					p.skills.add(s);
				}
			}
			if (p.skills.isEmpty())
			{
				return null;
			}
			p.count = 8;
			return p;
		}

		static Plan boss(Course.Topic t)
		{
			Plan p = new Plan("boss", t);
			p.skills.addAll(t.skills);
			p.count = Math.max(5, Math.min(8, t.skills.size() * 2));
			return p;
		}

		/** Right after a lesson: one problem, help free, a miss doesn't count against you. */
		static Plan tryOne(Course.Skill s)
		{
			Plan p = new Plan("try", s.topic);
			p.skills.add(s);
			p.count = 1;
			return p;
		}

		boolean tryOne()
		{
			return kind.equals("try");
		}

		/** One problem per due skill, most overdue first (at most 10). */
		static Plan daily(List<Course.Skill> due)
		{
			Plan p = new Plan("daily", null);
			List<Course.Skill> sub = due.subList(0, Math.min(REVIEW_MAX, due.size()));
			p.skills.addAll(sub);
			p.fixed.addAll(sub);
			p.count = sub.size();
			return p;
		}

		/** The skills you've learned in the sections a track's interviews test, grouped by section. */
		static List<List<Course.Skill>> interviewPools(int track, Mastery m, List<Double> weights)
		{
			List<List<Course.Skill>> pools = new ArrayList<>();
			for (int k = 0; k < Course.TRACK_SECTIONS[track].length; k++)
			{
				Course.Section sec = Course.section(Course.TRACK_SECTIONS[track][k]);
				if (sec == null || sec.coding)
				{
					continue;
				}
				List<Course.Skill> pool = new ArrayList<>();
				for (Course.Topic t : sec.topics)
				{
					for (Course.Skill s : t.skills)
					{
						if (m.learned(s))
						{
							pool.add(s);
						}
					}
				}
				if (!pool.isEmpty())
				{
					pools.add(pool);
					if (weights != null)
					{
						weights.add(Course.TRACK_WEIGHTS[track][k]);
					}
				}
			}
			return pools;
		}

		/** How many skills you've learned that a track's mock interview can ask about. */
		static int interviewSkills(int track, Mastery m)
		{
			int n = 0;
			for (List<Course.Skill> pool : interviewPools(track, m, null))
			{
				n += pool.size();
			}
			return n;
		}

		/**
		 * A mock first round: 12 questions in 25 minutes from the sections that track's interviews test (weighted the
		 * same way as the readiness bar), only from skills you've learned. No help, one check each.
		 */
		static Plan interview(int track, Mastery m, Random r)
		{
			Plan p = new Plan("interview", null);
			p.track = track;
			p.seconds = INTERVIEW_SECONDS;
			List<Double> weights = new ArrayList<>();
			List<List<Course.Skill>> pools = interviewPools(track, m, weights);
			double total = 0;
			for (double w : weights)
			{
				total += w;
			}
			Course.Skill prev = null;
			for (int q = 0; q < INTERVIEW_QUESTIONS && !pools.isEmpty(); q++)
			{
				double x = r.nextDouble() * total;
				int pi = 0;
				while (pi < pools.size() - 1 && x >= weights.get(pi))
				{
					x -= weights.get(pi);
					pi++;
				}
				List<Course.Skill> pool = pools.get(pi);
				Course.Skill s = pool.get(r.nextInt(pool.size()));
				for (int tries = 0; tries < 5 && s == prev && pool.size() > 1; tries++)
				{
					s = pool.get(r.nextInt(pool.size()));
				}
				p.fixed.add(s);
				if (!p.skills.contains(s))
				{
					p.skills.add(s);
				}
				prev = s;
			}
			p.count = p.fixed.size();
			return p;
		}

		boolean boss()
		{
			return kind.equals("boss");
		}

		boolean daily()
		{
			return kind.equals("daily");
		}

		boolean interview()
		{
			return kind.equals("interview");
		}

		/** No help and one check per problem. */
		boolean strict()
		{
			return boss() || interview();
		}
	}

	private final Plan plan;
	private final Mastery mastery;
	private final Random rnd = new Random();
	private final List<Course.Skill> order = new ArrayList<>();
	private final List<Integer> results = new ArrayList<>();
	private int index = -1;
	private Quiz.Task task;
	private Course.Skill skill;
	private final List<BlankRow> rows = new ArrayList<>();
	private boolean done;
	private boolean helped;
	private boolean revealed;
	private boolean wrongOnce;
	private boolean finished;
	private final long started = System.currentTimeMillis();
	private int startScore;

	private final JPanel content = new JPanel();
	private final JScrollPane scroll;
	private final MathView prompt = new MathView("", 19, Theme.TEXT).pad(4);
	private final FigureView figure = new FigureView();
	private final JPanel blanks = new JPanel();
	private final MathView feedback = new MathView("", 15, Theme.MUTED);
	private final MathView solution = new MathView("", 16, Theme.TEXT).pad(6);
	private final JPanel solutionCard = new JPanel(new BorderLayout());
	private final JPanel summary = new JPanel();
	private final Dots dots = new Dots();
	private final Meter meter = new Meter();
	private GameButton checkB;
	private GameButton helpB;
	private GameButton giveB;
	private GameButton nextB;
	private GameButton lessonB;
	private JLabel clock;
	private JLabel subLabel;
	private MathView formulasView;
	private boolean timeUp;
	private int answered;

	PracticeScreen(App app, Plan plan)
	{
		super(app);
		this.plan = plan;
		this.mastery = app.mastery();
		setBackground(Theme.BG);
		if (!plan.fixed.isEmpty())
		{
			order.addAll(plan.fixed);
		}
		else
		{
			for (int k = 0; k < plan.count; k++)
			{
				order.add(plan.skills.get(k % plan.skills.size()));
			}
			if (!plan.kind.equals("skill"))
			{
				Collections.shuffle(order, rnd);
			}
		}
		startScore = planScore();

		add(topBar(), BorderLayout.NORTH);

		content.setLayout(new BoxLayout(content, BoxLayout.Y_AXIS));
		content.setBackground(Theme.BG);
		content.setBorder(BorderFactory.createEmptyBorder(18, 28, 30, 28));
		JPanel card = new JPanel();
		card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
		card.setOpaque(false);
		card.add(left(prompt));
		card.add(Box.createVerticalStrut(10));
		card.add(left(figure));
		card.add(Box.createVerticalStrut(8));
		blanks.setLayout(new BoxLayout(blanks, BoxLayout.Y_AXIS));
		blanks.setOpaque(false);
		card.add(left(blanks));
		card.add(Box.createVerticalStrut(10));
		card.add(left(actions()));
		card.add(Box.createVerticalStrut(6));
		card.add(left(feedback));
		card.add(Box.createVerticalStrut(10));
		solutionCard.setBackground(new Color(22, 33, 50));
		solutionCard.setBorder(BorderFactory.createCompoundBorder(BorderFactory.createMatteBorder(0, 3, 0, 0, Theme.ACCENT),
				BorderFactory.createEmptyBorder(10, 14, 10, 14)));
		JLabel sh = Ui.label("Worked solution", Theme.font(13, true), Theme.ACCENT);
		solutionCard.add(sh, BorderLayout.NORTH);
		solutionCard.add(solution, BorderLayout.CENTER);
		solutionCard.setVisible(false);
		card.add(left(solutionCard));
		summary.setLayout(new BoxLayout(summary, BoxLayout.Y_AXIS));
		summary.setOpaque(false);
		summary.setVisible(false);
		card.add(left(summary));
		content.add(card);
		content.add(Box.createVerticalGlue());

		JPanel holder = new JPanel(new BorderLayout()) {
			private static final long serialVersionUID = 1L;

			@Override
			public Dimension getPreferredSize()
			{
				Dimension d = super.getPreferredSize();
				return new Dimension(Math.min(d.width, 900), d.height);
			}
		};
		holder.setBackground(Theme.BG);
		holder.add(content, BorderLayout.CENTER);
		scroll = Theme.scroll(holder, Theme.BG);
		scroll.getViewport().addComponentListener(new java.awt.event.ComponentAdapter() {
			@Override
			public void componentResized(java.awt.event.ComponentEvent e)
			{
				SwingUtilities.invokeLater(() -> {
					content.revalidate();
					content.repaint();
				});
			}
		});
		add(scroll, BorderLayout.CENTER);
		add(side(), BorderLayout.EAST);

		key(KeyStroke.getKeyStroke(KeyEvent.VK_ENTER, 0), "enter", this::enterKey);
		key(KeyStroke.getKeyStroke(KeyEvent.VK_ESCAPE, 0), "back", this::goBack);
		key(KeyStroke.getKeyStroke(KeyEvent.VK_H, 0), "help", () -> unlessTyping(this::nextStep));
		key(KeyStroke.getKeyStroke(KeyEvent.VK_G, 0), "giveup", () -> unlessTyping(this::giveUp));
		key(KeyStroke.getKeyStroke(KeyEvent.VK_K, 0), "lesson", () -> unlessTyping(this::openLesson));
		for (int k = 0; k < 4; k++)
		{
			final int c = k;
			key(KeyStroke.getKeyStroke(KeyEvent.VK_1 + k, 0), "choice" + k, () -> unlessTyping(() -> chooseKey(c)));
		}
		next();
	}

	@Override
	String musicMood()
	{
		return "space";
	}

	@Override
	void enter()
	{
		focusFirst();
	}

	@Override
	void refreshHud()
	{
		repaint();
	}

	@Override
	void tick(long now, long lastInput, boolean focused)
	{
		if (clock == null || finished)
		{
			return;
		}
		long s = (now - started) / 1000;
		if (plan.interview())
		{
			long left = Math.max(0, plan.seconds - s);
			clock.setText(String.format("%d:%02d left", left / 60, left % 60));
			clock.setForeground(left <= 60 ? Theme.BAD : left <= 300 ? Theme.WARN : Theme.TEXT);
			if (left == 0)
			{
				timeUp();
			}
		}
		else if (plan.boss())
		{
			clock.setText(String.format("%d:%02d", s / 60, s % 60));
		}
	}

	private static JComponent left(JComponent c)
	{
		c.setAlignmentX(LEFT_ALIGNMENT);
		return c;
	}

	private void unlessTyping(Runnable r)
	{
		Component f = KeyboardFocusManager.getCurrentKeyboardFocusManager().getFocusOwner();
		if (!(f instanceof JTextComponent) || !f.isEnabled() || !((JTextComponent) f).isEditable())
		{
			r.run();
		}
	}

	// ------------------------------------------------------------------ layout

	private JPanel topBar()
	{
		JPanel bar = new JPanel(new BorderLayout(14, 0));
		bar.setBackground(Theme.BG);
		bar.setBorder(BorderFactory.createEmptyBorder(10, 16, 8, 16));
		JPanel lt = new JPanel(new FlowLayout(FlowLayout.LEFT, 12, 0));
		lt.setOpaque(false);
		GameButton back = new GameButton(plan.topic == null ? "◀  Home" : "◀  Map", Theme.GRAY, e -> goBack());
		back.setPreferredSize(new Dimension(100, 38));
		back.setFocusable(false);
		lt.add(back);
		JPanel names = new JPanel();
		names.setOpaque(false);
		names.setLayout(new BoxLayout(names, BoxLayout.Y_AXIS));
		String title = plan.boss() ? "BOSS EXAM  ·  " + plan.topic.name : plan.kind.equals("review") ? "Mixed review  ·  " + plan.topic.name : plan.daily() ? "Daily review"
				: plan.interview() ? "Mock interview" : plan.skills.get(0).name;
		names.add(Ui.label(title, Theme.font(20, true), plan.boss() ? Theme.BAD : plan.interview() ? Theme.GOLD : Theme.TEXT));
		String sub = plan.interview() ? Plan.TRACKS[plan.track] + " track  ·  " + plan.count + " questions  ·  " + plan.seconds / 60 + " minutes  ·  no help"
				: plan.daily() ? "Skills that are due, most overdue first" : plan.topic.section.name + "  ·  " + plan.topic.name;
		subLabel = Ui.label(sub, Theme.font(13, false), Theme.MUTED);
		names.add(subLabel);
		lt.add(names);
		bar.add(lt, BorderLayout.WEST);
		JPanel mid = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 8));
		mid.setOpaque(false);
		mid.add(dots);
		if (plan.strict())
		{
			clock = Ui.label(plan.interview() ? plan.seconds / 60 + ":00 left" : "0:00", Theme.font(16, true), Theme.TEXT);
			mid.add(clock);
		}
		bar.add(mid, BorderLayout.CENTER);
		JPanel rt = new JPanel(new FlowLayout(FlowLayout.RIGHT, 0, 0));
		rt.setOpaque(false);
		rt.add(new Hud(app.rewards()));
		bar.add(rt, BorderLayout.EAST);
		return bar;
	}

	private JPanel actions()
	{
		JPanel row = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
		row.setOpaque(false);
		checkB = new GameButton("Check  (Enter)", Theme.ACCENT.darker(), e -> check());
		helpB = new GameButton("Next step  (H)", Theme.CARD2, e -> nextStep());
		giveB = new GameButton("Show solution  (G)", Theme.CARD2, e -> giveUp());
		nextB = new GameButton("Next  (Enter)", Theme.BLUE, e -> next());
		lessonB = new GameButton("Lesson  (K)", new Color(91, 33, 182), e -> openLesson());
		lessonB.setPreferredSize(new Dimension(130, 40));
		lessonB.setToolTipText("The lesson for this skill; you come back to this problem after");
		lessonB.setVisible(false);
		checkB.setPreferredSize(new Dimension(150, 40));
		helpB.setPreferredSize(new Dimension(150, 40));
		giveB.setPreferredSize(new Dimension(176, 40));
		nextB.setPreferredSize(new Dimension(150, 40));
		helpB.setToolTipText("Shows the answer to the next blank (counts as help)");
		giveB.setToolTipText("Shows every answer and the worked solution");
		for (GameButton b : new GameButton[] { checkB, helpB, giveB, nextB, lessonB })
		{
			b.setFocusable(false);
			b.setFont(Theme.font(14, true));
			row.add(b);
			row.add(Box.createHorizontalStrut(10));
		}
		helpB.setVisible(!plan.strict());
		giveB.setVisible(!plan.strict());
		return row;
	}

	private JComponent side()
	{
		JPanel side = new JPanel();
		side.setLayout(new BoxLayout(side, BoxLayout.Y_AXIS));
		side.setBackground(Theme.BG2);
		side.setBorder(BorderFactory.createCompoundBorder(BorderFactory.createMatteBorder(0, 1, 0, 0, Theme.LINE), BorderFactory.createEmptyBorder(14, 16, 14, 16)));
		side.add(left(meter));
		side.add(Box.createVerticalStrut(14));
		if (!plan.strict())
		{
			side.add(left(Ui.label("Formulas", Theme.font(14, true), Theme.ACCENT)));
			side.add(Box.createVerticalStrut(4));
			formulasView = new MathView(plan.topic != null ? plan.topic.formulas : "", 13.5f, new Color(203, 213, 225)).fixed(268);
			side.add(left(formulasView));
			side.add(Box.createVerticalStrut(10));
			if (plan.topic != null && plan.topic.id.startsWith("calc."))
			{
				GameButton sheet = new GameButton("Full formula sheet  (F1)", Theme.CARD2, e -> app.toggleCheatSheet());
				sheet.setToolTipText("The calculus formula sheet: derivatives, integrals, trig, algebra. It opens at this topic's formulas.");
				sheet.setFocusable(false);
				sheet.setPreferredSize(new Dimension(220, 34));
				sheet.setMaximumSize(new Dimension(220, 34));
				side.add(left(sheet));
			}
			side.add(Box.createVerticalStrut(16));
		}
		side.add(left(Ui.label("Typing answers", Theme.font(14, true), Theme.ACCENT)));
		side.add(Box.createVerticalStrut(4));
		side.add(left(new MathView("`x^2` `sqrt(x)` `e^(3x)` `ln(x)` `sin(2x)` `pi`\nFractions or decimals: `3/8`, `0.375` (3+ significant figures).\nVectors `1, 2, 3`; matrices `1, 2; 3, 4`.\nThe line under each box shows how your answer was read.",
				12.5f, Theme.MUTED).fixed(268)));
		side.add(Box.createVerticalGlue());
		JScrollPane sp = Theme.scroll(side, Theme.BG2);
		sp.setPreferredSize(new Dimension(310, 100));
		sp.setBorder(null);
		return sp;
	}

	@Override
	String formulaSpot()
	{
		if (skill != null && skill.id.startsWith("calc."))
		{
			return skill.id;
		}
		return plan.topic != null && plan.topic.id.startsWith("calc.") ? plan.topic.id : null;
	}

	// ------------------------------------------------------------------ flow

	private void next()
	{
		if (finished)
		{
			restart();
			return;
		}
		index++;
		if (index >= order.size())
		{
			finish();
			return;
		}
		skill = order.get(index);
		task = skill.make(rnd);
		if (plan.daily())
		{
			subLabel.setText(skill.topic.section.name + "  ·  " + skill.topic.name + "  ·  " + skill.name + "   (" + (index + 1) + " of " + order.size() + ")");
			if (formulasView != null)
			{
				formulasView.setText(skill.topic.formulas);
			}
		}
		done = false;
		helped = false;
		revealed = false;
		wrongOnce = false;
		prompt.setText(task.prompt);
		figure.set(task.figure);
		rows.clear();
		blanks.removeAll();
		for (Quiz.Blank b : task.blanks)
		{
			BlankRow r = new BlankRow(b);
			rows.add(r);
			blanks.add(left(r));
			blanks.add(Box.createVerticalStrut(8));
		}
		feedback.setText("");
		solution.setText(task.solution);
		solutionCard.setVisible(false);
		summary.setVisible(false);
		checkB.setVisible(true);
		helpB.setVisible(!plan.strict());
		giveB.setVisible(!plan.strict());
		nextB.setVisible(false);
		lessonB.setVisible(false);
		dots.repaint();
		meter.repaint();
		content.revalidate();
		content.repaint();
		SwingUtilities.invokeLater(() -> scroll.getVerticalScrollBar().setValue(0));
		focusFirst();
	}

	private void focusFirst()
	{
		SwingUtilities.invokeLater(() -> {
			for (BlankRow r : rows)
			{
				if (!r.solved && r.field != null)
				{
					r.field.requestFocusInWindow();
					return;
				}
			}
			requestFocusInWindow();
		});
	}

	private void enterKey()
	{
		if (finished || done)
		{
			next();
		}
		else
		{
			check();
		}
	}

	void check()
	{
		if (done || finished)
		{
			return;
		}
		boolean anyWrong = false;
		boolean anyRight = false;
		boolean anyError = false;
		if (plan.strict())
		{
			// an Enter with nothing typed isn't your one check
			boolean blank = true;
			for (BlankRow r : rows)
			{
				String in = r.solved ? "x" : r.input();
				blank &= in == null || in.trim().isEmpty();
			}
			if (blank)
			{
				feedback.setColor(Theme.MUTED);
				feedback.setText("Fill in the boxes first. You get one check.");
				focusFirst();
				return;
			}
		}
		for (BlankRow r : rows)
		{
			if (r.solved)
			{
				continue;
			}
			String in = r.input();
			if (in == null || in.trim().isEmpty())
			{
				if (plan.strict())
				{
					anyWrong = true;
					r.mark(false);
				}
				continue;
			}
			Quiz.Result res = r.blank.check(in);
			if (res.error != null && !plan.strict())
			{
				r.error(res.error);
				anyError = true;
			}
			else if (res.ok)
			{
				r.mark(true);
				anyRight = true;
			}
			else
			{
				r.mark(false);
				anyWrong = true;
			}
		}
		boolean all = true;
		for (BlankRow r : rows)
		{
			all &= r.solved;
		}
		if (anyWrong)
		{
			wrongOnce = true;
		}
		if (plan.strict() && (anyWrong || !all))
		{
			// one check per problem in a boss exam or mock interview
			fail();
			return;
		}
		if (all)
		{
			complete();
		}
		else if (anyWrong)
		{
			Sound.play("wrong");
			if (app.fx() != null)
			{
				app.fx().shake(6, 0.3f);
			}
			feedback.setColor(Theme.WARN);
			feedback.setText(anyRight ? "Some are right (green). Fix the red ones." : "Not quite. Try again, or press H for the next step.");
			offerLesson();
		}
		else if (anyRight)
		{
			Sound.play("soft_pass");
			feedback.setColor(Theme.GOOD);
			feedback.setText("Right so far. Keep going.");
		}
		else if (!anyError)
		{
			feedback.setColor(Theme.MUTED);
			feedback.setText("Fill in a box first.");
		}
		focusFirst();
	}

	/** Shows the answer to the first unsolved blank. */
	void nextStep()
	{
		if (done || finished || plan.strict())
		{
			return;
		}
		for (BlankRow r : rows)
		{
			if (!r.solved)
			{
				helped = true;
				offerLesson();
				Sound.play("hint");
				r.reveal();
				break;
			}
		}
		boolean all = true;
		for (BlankRow r : rows)
		{
			all &= r.solved;
		}
		if (all)
		{
			complete();
		}
		else
		{
			focusFirst();
		}
	}

	void giveUp()
	{
		if (done || finished || plan.strict())
		{
			return;
		}
		revealed = true;
		for (BlankRow r : rows)
		{
			if (!r.solved)
			{
				r.reveal();
			}
		}
		complete();
	}

	/** Boss exam: a miss ends the problem. */
	private void fail()
	{
		for (BlankRow r : rows)
		{
			if (!r.solved)
			{
				r.reveal();
			}
		}
		done = true;
		results.add(Mastery.MISSED);
		answered++;
		if (plan.interview() && !skill.speed())
		{
			mastery.record(skill, Mastery.MISSED);   // speed skills are scored by timed rounds only
		}
		Sound.play("soft_fail");
		feedback.setColor(Theme.BAD);
		feedback.setText("Missed. The answers are shown in yellow.");
		offerLesson();
		after();
	}

	private void complete()
	{
		done = true;
		int outcome = revealed ? Mastery.MISSED : (helped || wrongOnce) ? Mastery.HELPED : Mastery.FIRST;
		results.add(outcome);
		answered++;
		boolean wasDue = mastery.due(skill);
		if (!plan.strict())
		{
			if (!(plan.tryOne() && outcome == Mastery.MISSED))
			{
				mastery.record(skill, outcome);   // right after a lesson, a miss doesn't count
			}
			if (plan.daily() && wasDue && outcome == Mastery.FIRST)
			{
				mastery.reviewsDone++;
			}
			Rewards.Award a = app.rewards().task(outcome, task.blanks.size());
			app.award(a, checkB);
		}
		else if (plan.interview() && !skill.speed())
		{
			mastery.record(skill, outcome);
		}
		if (outcome == Mastery.FIRST)
		{
			Sound.play("correct");
			feedback.setColor(Theme.GOOD);
			feedback.setText(pickPraise());
		}
		else if (outcome == Mastery.HELPED)
		{
			Sound.play("soft_pass");
			feedback.setColor(Theme.GOOD);
			feedback.setText("Got it. Read the worked solution, then the next one.");
		}
		else
		{
			feedback.setColor(Theme.MUTED);
			feedback.setText("Here's how it goes. Read it through, then try the next one.");
			offerLesson();
		}
		after();
	}

	private String pickPraise()
	{
		String[] p = { "Right, first try.", "Clean.", "Nailed it.", "Correct.", "Exactly right." };
		return p[rnd.nextInt(p.length)];
	}

	private void after()
	{
		solutionCard.setVisible(true);
		checkB.setVisible(false);
		helpB.setVisible(false);
		giveB.setVisible(false);
		nextB.setText(index + 1 >= order.size() ? "Finish  (Enter)" : "Next  (Enter)");
		nextB.setVisible(true);
		dots.repaint();
		meter.repaint();
		content.revalidate();
		content.repaint();
		SwingUtilities.invokeLater(() -> {
			requestFocusInWindow();
			solutionCard.scrollRectToVisible(new java.awt.Rectangle(0, 0, solutionCard.getWidth(), solutionCard.getHeight()));
		});
	}

	private void finish()
	{
		finished = true;
		int first = 0;
		for (int r : results)
		{
			first += r == Mastery.FIRST ? 1 : 0;
		}
		prompt.setText("");
		figure.set(null);
		blanks.removeAll();
		feedback.setText("");
		solutionCard.setVisible(false);
		checkB.setVisible(false);
		helpB.setVisible(false);
		giveB.setVisible(false);
		summary.removeAll();
		int n = results.size();
		if (plan.boss())
		{
			boolean pass = first >= Math.ceil(n * 0.8);
			boolean firstWin = pass && !mastery.bossBeaten(plan.topic);
			summary.add(left(Ui.label(pass ? "BOSS DEFEATED" : "Not this time", Theme.font(34, true), pass ? Theme.GOLD : Theme.WARN)));
			summary.add(Box.createVerticalStrut(6));
			summary.add(left(new MathView(first + " of " + n + " right. You needed " + (int) Math.ceil(n * 0.8) + "." + (pass ? (firstWin ? " The topics below it are unlocked." : "") : " Practice the skills you missed and come back."), 17,
					Theme.TEXT)));
			if (pass)
			{
				mastery.beatBoss(plan.topic);
				Rewards.Award a = app.rewards().bossExam(plan.topic.name, firstWin);
				Sound.play("rankup");
				if (app.fx() != null)
				{
					app.fx().banner("BOSS DEFEATED", plan.topic.name, Theme.GOLD);
					app.fx().confetti(140, Theme.GOLD);
				}
				app.award(a, nextB);
			}
			else
			{
				Sound.play("nearmiss");
			}
		}
		else if (plan.interview())
		{
			interviewSummary(first, n);
		}
		else if (plan.daily())
		{
			int left = mastery.dueSkills().size();
			summary.add(left(Ui.label("Review done", Theme.font(30, true), Theme.TEXT)));
			summary.add(Box.createVerticalStrut(6));
			summary.add(left(new MathView(first + " of " + n + " remembered first try. Those are back to full strength and won't come up again for a while; the misses come back sooner.", 17, Theme.TEXT)));
			summary.add(Box.createVerticalStrut(6));
			summary.add(left(new MathView(left == 0 ? "**All caught up.** Nothing else is due today." : "**" + left + " more** " + (left == 1 ? "skill is" : "skills are") + " due.", 16, left == 0 ? Theme.GOOD : Theme.WARN)));
			Sound.play(first == n ? "goal" : "soft_pass");
		}
		else
		{
			int now = planScore();
			summary.add(left(Ui.label(plan.tryOne() ? (first == n ? "You've got it" : "Getting there") : "Set complete", Theme.font(30, true), Theme.TEXT)));
			if (plan.tryOne())
			{
				summary.add(Box.createVerticalStrut(4));
				summary.add(left(new MathView("Next: a practice set of 6. Getting them right first try is what builds mastery.", 16, Theme.MUTED)));
			}
			summary.add(Box.createVerticalStrut(6));
			String line = first + " of " + n + " right first try.   Mastery " + startScore + "% → " + now + "%.";
			if (now >= 100 && startScore < 100)
			{
				line += "  **Mastered!**";
			}
			summary.add(left(new MathView(line, 17, Theme.TEXT)));
			if (mastery.bossReady(plan.topic) && !mastery.bossBeaten(plan.topic))
			{
				summary.add(Box.createVerticalStrut(8));
				summary.add(left(new MathView("Every skill in **" + plan.topic.name + "** is solid now. The boss exam is open on the map.", 16, Theme.GOLD)));
			}
			Sound.play(first == n ? "goal" : "soft_pass");
			startScore = now;
		}
		summary.add(Box.createVerticalStrut(14));
		JPanel b = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
		b.setOpaque(false);
		String againText = plan.tryOne() ? "Practice set of 6  (Enter)" : plan.boss() ? "Try again  (Enter)" : plan.interview() ? "New interview  (Enter)" : plan.daily() ? (mastery.dueSkills().isEmpty() ? "Home  (Enter)" : "Next batch  (Enter)")
				: "Another set  (Enter)";
		GameButton again = new GameButton(againText, Theme.ACCENT.darker(), e -> restart());
		GameButton map = new GameButton(plan.topic == null ? "Home  (Esc)" : "Back to the map  (Esc)", Theme.GRAY, e -> goBack());
		again.setPreferredSize(new Dimension(200, 44));
		map.setPreferredSize(new Dimension(220, 44));
		again.setFocusable(false);
		map.setFocusable(false);
		b.add(again);
		b.add(Box.createHorizontalStrut(12));
		b.add(map);
		summary.add(left(b));
		summary.setVisible(true);
		nextB.setVisible(false);
		dots.repaint();
		meter.repaint();
		app.saveAll();
		content.revalidate();
		content.repaint();
		SwingUtilities.invokeLater(this::requestFocusInWindow);
	}

	/** After a miss (outside exams and interviews), the Lesson button shows up. */
	private void offerLesson()
	{
		if (!plan.strict() && Lessons.forSkill(skill) != null)
		{
			lessonB.setVisible(true);
		}
	}

	/** The skill's lesson; its last page comes back to this problem. */
	void openLesson()
	{
		if (plan.strict() || finished || skill == null || Lessons.forSkill(skill) == null)
		{
			return;
		}
		app.lessonDuring(skill, this);
	}

	private void restart()
	{
		if (plan.daily())
		{
			app.dailyReview();
			return;
		}
		if (plan.interview())
		{
			app.interview(plan.track);
			return;
		}
		if (plan.kind.equals("review"))
		{
			app.review(plan.topic);
			return;
		}
		if (plan.tryOne())
		{
			app.practice(plan.skills.get(0));
			return;
		}
		app.show(new PracticeScreen(app, plan.boss() ? Plan.boss(plan.topic) : Plan.skill(plan.skills.get(0))));
	}

	private void goBack()
	{
		app.saveAll();
		if (plan.topic == null)
		{
			app.showTitle();
		}
		else
		{
			app.showSection(plan.topic.section, plan.topic);
		}
	}

	/** One skill: its strength. A topic: the topic's. Daily review / interview: the average over its skills. */
	private int planScore()
	{
		if (plan.skills.isEmpty())
		{
			return 0;
		}
		if (plan.skills.size() == 1)
		{
			return mastery.strength(plan.skills.get(0));
		}
		if (plan.topic != null)
		{
			return (int) Math.round(mastery.topicProgress(plan.topic) * 100);
		}
		double sum = 0;
		for (Course.Skill s : plan.skills)
		{
			sum += mastery.strength(s);
		}
		return (int) Math.round(sum / plan.skills.size());
	}

	/** Mock interview clock ran out: the current problem and everything after it count as missed. */
	void timeUp()
	{
		if (finished || timeUp)
		{
			return;
		}
		timeUp = true;
		if (!done && task != null)
		{
			for (BlankRow r : rows)
			{
				if (!r.solved)
				{
					r.reveal();
				}
			}
			results.add(Mastery.MISSED);
		}
		while (results.size() < order.size())
		{
			results.add(Mastery.MISSED);
		}
		index = order.size();
		Sound.play("nearmiss");
		finish();
	}

	private void interviewSummary(int first, int n)
	{
		int pct = n == 0 ? 0 : (int) Math.round(100.0 * first / n);
		boolean pass = pct >= 70;
		long secs = Math.min(plan.seconds, (System.currentTimeMillis() - started) / 1000);
		summary.add(left(Ui.label(pass ? "You'd get the next round" : "Not this time", Theme.font(32, true), pass ? Theme.GOLD : Theme.WARN)));
		summary.add(Box.createVerticalStrut(6));
		String line = first + " of " + n + " right (" + pct + "%). You needed 70%.   Time: " + secs / 60 + ":" + String.format("%02d", secs % 60) + (timeUp ? "  (time ran out with " + (n - answered) + " left)" : "") + ".";
		summary.add(left(new MathView(line, 17, Theme.TEXT)));
		summary.add(Box.createVerticalStrut(10));
		java.util.Map<String, int[]> bySection = new java.util.LinkedHashMap<>();
		for (int k = 0; k < order.size(); k++)
		{
			int[] c = bySection.computeIfAbsent(order.get(k).topic.section.name, x -> new int[2]);
			c[1]++;
			c[0] += k < results.size() && results.get(k) == Mastery.FIRST ? 1 : 0;
		}
		StringBuilder b = new StringBuilder();
		for (java.util.Map.Entry<String, int[]> e : bySection.entrySet())
		{
			b.append(b.length() == 0 ? "" : "\n").append("**").append(e.getKey()).append("**  ").append(e.getValue()[0]).append(" / ").append(e.getValue()[1]);
		}
		summary.add(left(new MathView(b.toString(), 16, Theme.TEXT)));
		mastery.mocks++;
		mastery.mockBest = Math.max(mastery.mockBest, pct);
		if (clock != null)
		{
			clock.setForeground(Theme.MUTED);
			clock.setText("done in " + secs / 60 + ":" + String.format("%02d", secs % 60));
		}
		if (pass)
		{
			mastery.mocksPassed++;
			Sound.play("rankup");
			if (app.fx() != null)
			{
				app.fx().banner("NEXT ROUND", pct + "% on the " + Plan.TRACKS[plan.track] + " track", Theme.GOLD);
				app.fx().confetti(120, Theme.GOLD);
			}
		}
		else
		{
			Sound.play("nearmiss");
		}
		Rewards.Award a = app.rewards().mockInterview(first, n, pass);
		app.award(a, nextB);
	}

	private void chooseKey(int k)
	{
		for (BlankRow r : rows)
		{
			if (!r.solved && r.blank.kind == Quiz.CHOICE && k < r.blank.options.length)
			{
				r.choose(k);
				return;
			}
		}
	}

	// ------------------------------------------------------------------ one blank

	private final class BlankRow extends JPanel {
		private static final long serialVersionUID = 1L;
		final Quiz.Blank blank;
		JTextField field;
		String chosen;
		boolean solved;
		final JLabel mark = new JLabel();
		final MathView preview = new MathView("", 14, Theme.MUTED);
		final List<GameButton> opts = new ArrayList<>();

		BlankRow(Quiz.Blank b)
		{
			super(new BorderLayout(0, 2));
			this.blank = b;
			setOpaque(false);
			JPanel line = new JPanel(new BorderLayout(12, 0));
			line.setOpaque(false);
			if (!b.label.isEmpty())
			{
				MathView lab = new MathView(b.label, 18, Theme.TEXT);
				int w = (int) Math.ceil(MathText.layout(b.label, 18, Theme.TEXT, 2000).width) + 4;
				lab.fixed(Math.min(380, w));
				JPanel lw = new JPanel(new java.awt.GridBagLayout());
				lw.setOpaque(false);
				lw.add(lab);
				line.add(lw, BorderLayout.WEST);
			}
			if (b.kind == Quiz.CHOICE)
			{
				JPanel ops = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 4));
				ops.setOpaque(false);
				for (int k = 0; k < b.options.length; k++)
				{
					final int idx = k;
					GameButton o = new GameButton((k + 1) + "   " + b.options[k], Theme.CARD2, e -> choose(idx));
					o.setFont(Theme.font(15, false));
					o.setFocusable(false);
					java.awt.FontMetrics fm = o.getFontMetrics(o.getFont());
					int tw = o.getText().indexOf('$') >= 0 ? (int) Math.ceil(MathText.layout(o.getText(), 15, Theme.TEXT, 10_000).width) : fm.stringWidth(o.getText());
					o.setPreferredSize(new Dimension(Math.min(560, tw + 44), 42));
					opts.add(o);
					ops.add(o);
					ops.add(Box.createHorizontalStrut(8));
				}
				JPanel wrap = new JPanel(new BorderLayout());
				wrap.setOpaque(false);
				wrap.add(ops, BorderLayout.CENTER);
				line.add(wrap, BorderLayout.CENTER);
			}
			else
			{
				field = new JTextField();
				field.setFont(Theme.mono(18));
				field.setBackground(Theme.EDITOR);
				field.setForeground(Theme.TEXT);
				field.setCaretColor(Theme.TEXT);
				field.setBorder(BorderFactory.createCompoundBorder(BorderFactory.createLineBorder(Theme.LINE, 1, true), BorderFactory.createEmptyBorder(6, 10, 6, 10)));
				field.setPreferredSize(new Dimension(b.kind == Quiz.EXPR || b.kind == Quiz.ANTI || b.kind == Quiz.VEC ? 460 : 300, 44));
				field.setToolTipText(b.placeholder());
				field.addActionListener(e -> enterKey());
				field.getDocument().addDocumentListener(new DocumentListener() {
					@Override
					public void insertUpdate(DocumentEvent e)
					{
						typed();
					}

					@Override
					public void removeUpdate(DocumentEvent e)
					{
						typed();
					}

					@Override
					public void changedUpdate(DocumentEvent e)
					{
						typed();
					}
				});
				JPanel fw = new JPanel(new BorderLayout());
				fw.setOpaque(false);
				fw.add(field, BorderLayout.WEST);
				line.add(fw, BorderLayout.CENTER);
			}
			mark.setPreferredSize(new Dimension(34, 34));
			mark.setFont(Theme.font(22, true));
			if (b.kind == Quiz.CHOICE)
			{
				line.add(mark, BorderLayout.EAST);
			}
			else
			{
				((JPanel) line.getComponent(line.getComponentCount() - 1)).add(mark, BorderLayout.CENTER);
				mark.setBorder(BorderFactory.createEmptyBorder(0, 10, 0, 0));
			}
			line.setMaximumSize(new Dimension(Integer.MAX_VALUE, b.kind == Quiz.CHOICE ? 400 : 50));
			add(line, BorderLayout.NORTH);
			preview.setText(b.kind == Quiz.CHOICE ? "" : "`" + b.placeholder() + "`");
			add(preview, BorderLayout.CENTER);
		}

		@Override
		public Dimension getMaximumSize()
		{
			return new Dimension(Integer.MAX_VALUE, getPreferredSize().height);
		}

		String input()
		{
			return blank.kind == Quiz.CHOICE ? chosen : field.getText();
		}

		void typed()
		{
			if (solved)
			{
				return;
			}
			String t = field.getText().trim();
			field.setBorder(BorderFactory.createCompoundBorder(BorderFactory.createLineBorder(Theme.LINE, 1, true), BorderFactory.createEmptyBorder(6, 10, 6, 10)));
			mark.setText("");
			if (t.isEmpty())
			{
				preview.setColor(Theme.MUTED);
				preview.setText("`" + blank.placeholder() + "`");
				return;
			}
			if (blank.kind == Quiz.VEC || blank.kind == Quiz.SET)
			{
				preview.setColor(Theme.MUTED);
				preview.setText("");
				return;
			}
			if (Expr.tryParse(t.replace("$", "").replaceAll("%$", "").replaceAll("\\+\\s*[cC]\\s*$", "")) == null)
			{
				preview.setColor(Theme.MUTED);
				preview.setText("…");
				return;
			}
			preview.setColor(new Color(148, 163, 184));
			preview.setText("reads as  $" + Quiz.toTex(t) + "$");
		}

		void choose(int k)
		{
			if (solved || done)
			{
				return;
			}
			chosen = String.valueOf(k);
			for (int i = 0; i < opts.size(); i++)
			{
				opts.get(i).setBase(i == k ? Theme.BLUE : Theme.CARD2);
			}
			check();
		}

		void mark(boolean ok)
		{
			if (ok)
			{
				solved = true;
				mark.setForeground(Theme.GOOD);
				mark.setText("✓");
				if (field != null)
				{
					field.setEditable(false);
					field.setBorder(BorderFactory.createCompoundBorder(BorderFactory.createLineBorder(Theme.GOOD, 2, true), BorderFactory.createEmptyBorder(5, 9, 5, 9)));
				}
				for (int i = 0; i < opts.size(); i++)
				{
					opts.get(i).setBase(String.valueOf(i).equals(chosen) ? Theme.GOOD.darker() : Theme.CARD2);
				}
				preview.setColor(Theme.GOOD);
				preview.setText(blank.answerText());
			}
			else
			{
				mark.setForeground(Theme.BAD);
				mark.setText("✗");
				if (field != null)
				{
					field.setBorder(BorderFactory.createCompoundBorder(BorderFactory.createLineBorder(Theme.BAD, 2, true), BorderFactory.createEmptyBorder(5, 9, 5, 9)));
					field.selectAll();
				}
				for (int i = 0; i < opts.size(); i++)
				{
					if (String.valueOf(i).equals(chosen))
					{
						opts.get(i).setBase(Theme.BAD.darker());
					}
				}
			}
			revalidate();
		}

		void error(String why)
		{
			preview.setColor(Theme.WARN);
			preview.setText(why);
			mark.setText("");
		}

		void reveal()
		{
			solved = true;
			mark.setForeground(Theme.GOLD);
			mark.setText("•");
			if (field != null)
			{
				field.setEditable(false);
				field.setBorder(BorderFactory.createCompoundBorder(BorderFactory.createLineBorder(Theme.GOLD, 2, true), BorderFactory.createEmptyBorder(5, 9, 5, 9)));
			}
			for (int i = 0; i < opts.size(); i++)
			{
				if (i == blank.answer)
				{
					opts.get(i).setBase(Theme.GOLD.darker());
				}
			}
			preview.setColor(Theme.GOLD);
			preview.setText("answer:  " + blank.answerText());
			revalidate();
		}
	}

	// ------------------------------------------------------------------ bits

	static final class FigureView extends JComponent {
		private static final long serialVersionUID = 1L;
		private Quiz.Figure fig;

		void set(Quiz.Figure f)
		{
			fig = f;
			setVisible(f != null);
			revalidate();
			repaint();
		}

		@Override
		public Dimension getPreferredSize()
		{
			return new Dimension(560, fig == null ? 0 : fig.height());
		}

		@Override
		public Dimension getMaximumSize()
		{
			return new Dimension(640, fig == null ? 0 : fig.height());
		}

		@Override
		protected void paintComponent(Graphics g0)
		{
			if (fig == null)
			{
				return;
			}
			Graphics2D g = Theme.smooth(g0.create());
			int w = Math.min(getWidth(), 640);
			g.setColor(Theme.LINE);
			g.drawRoundRect(0, 0, w - 1, getHeight() - 1, 12, 12);
			g.clipRect(1, 1, w - 2, getHeight() - 2);
			fig.paint(g, 1, 1, w - 2, getHeight() - 2);
			g.dispose();
		}
	}

	/** One dot per problem in the set: green first try, blue with help, gray missed, ring = current. */
	private final class Dots extends JComponent {
		private static final long serialVersionUID = 1L;

		@Override
		public Dimension getPreferredSize()
		{
			return new Dimension(order.size() * 22 + 4, 22);
		}

		@Override
		protected void paintComponent(Graphics g0)
		{
			Graphics2D g = Theme.smooth(g0.create());
			for (int k = 0; k < order.size(); k++)
			{
				double x = 2 + k * 22;
				Color c = k < results.size() ? (results.get(k) == Mastery.FIRST ? Theme.GOOD : results.get(k) == Mastery.HELPED ? Theme.BLUE : Theme.GRAY)
						: new Color(40, 54, 78);
				g.setColor(c);
				g.fill(new Ellipse2D.Double(x, 4, 14, 14));
				if (k == index && !finished)
				{
					g.setColor(Theme.ACCENT);
					g.setStroke(new BasicStroke(2f));
					g.draw(new Ellipse2D.Double(x - 3, 1, 20, 20));
				}
			}
			g.dispose();
		}
	}

	/** The skill's mastery (or the topic's, in a review / boss). */
	private final class Meter extends JComponent {
		private static final long serialVersionUID = 1L;

		@Override
		public Dimension getPreferredSize()
		{
			return new Dimension(268, 96);
		}

		@Override
		public Dimension getMaximumSize()
		{
			return getPreferredSize();
		}

		@Override
		protected void paintComponent(Graphics g0)
		{
			Graphics2D g = Theme.smooth(g0.create());
			if (plan.skills.isEmpty())
			{
				g.dispose();
				return;
			}
			Course.Skill s = skill != null ? skill : plan.skills.get(0);
			if (plan.interview())
			{
				int right = 0;
				for (int r : results)
				{
					right += r == Mastery.FIRST ? 1 : 0;
				}
				g.setFont(Theme.font(13, true));
				g.setColor(Theme.MUTED);
				g.drawString("Mock interview: 70% to pass, no help", 0, 14);
				g.setFont(Theme.font(30, true));
				g.setColor(Theme.TEXT);
				g.drawString(right + " / " + results.size(), 0, 50);
				g.setFont(Theme.font(12, false));
				g.setColor(Theme.MUTED);
				g.drawString("right so far", 100, 48);
				double frac = order.isEmpty() ? 0 : results.size() / (double) order.size();
				Viz.box(g, 0, 62, 266, 12, 6, new Color(40, 54, 78), null, 1);
				Viz.box(g, 0, 62, Math.max(12, (int) (266 * frac)), 12, 6, Theme.GOLD, null, 1);
				g.dispose();
				return;
			}
			boolean one = plan.skills.size() == 1 || plan.daily();
			int score = one ? mastery.strength(s) : (int) Math.round(mastery.topicProgress(plan.topic) * 100);
			g.setFont(Theme.font(13, true));
			g.setColor(Theme.MUTED);
			g.drawString(plan.boss() ? "Boss exam: 80% to pass, no help" : plan.daily() ? "Skill strength" : one ? "Skill mastery" : "Topic mastery", 0, 14);
			g.setFont(Theme.font(30, true));
			g.setColor(score >= 100 ? Theme.GOLD : Theme.TEXT);
			g.drawString(score + "%", 0, 50);
			g.setFont(Theme.font(12, false));
			g.setColor(Theme.MUTED);
			String sub = plan.boss() ? "" : one && mastery.due(s) ? "Review due" : score >= 100 ? "Mastered" : score >= Mastery.SOLID ? "Solid (boss-ready)" : "Solid at " + Mastery.SOLID + "%";
			g.drawString(sub, 100, 48);
			Viz.box(g, 0, 62, 266, 12, 6, new Color(40, 54, 78), null, 1);
			Color c = score >= 100 ? Theme.GOLD : score >= Mastery.SOLID ? Theme.GOOD : Theme.ACCENT;
			Viz.box(g, 0, 62, Math.max(12, (int) (266 * score / 100.0)), 12, 6, c, null, 1);
			g.setColor(new Color(255, 255, 255, 90));
			int sx = (int) (266 * Mastery.SOLID / 100.0);
			g.drawLine(sx, 58, sx, 78);
			if (!one && !plan.boss() && plan.topic != null)
			{
				g.setColor(Theme.MUTED);
				g.drawString("Now: " + s.name, 0, 94);
			}
			g.dispose();
		}
	}

	// test hooks
	void advance()
	{
		next();
	}

	Plan plan()
	{
		return plan;
	}

	Quiz.Task task()
	{
		return task;
	}

	void type(int blank, String text)
	{
		BlankRow r = rows.get(blank);
		if (r.blank.kind == Quiz.CHOICE)
		{
			r.choose(Integer.parseInt(text));
		}
		else
		{
			r.field.setText(text);
		}
	}

	boolean isDone()
	{
		return done;
	}

	boolean isFinished()
	{
		return finished;
	}

	int index()
	{
		return index;
	}

	List<Integer> results()
	{
		return results;
	}
}
