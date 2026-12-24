package roadToQuant;

import java.awt.AWTEvent;
import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.Toolkit;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.io.File;

import javax.swing.JFrame;
import javax.swing.JPanel;
import javax.swing.SwingUtilities;
import javax.swing.Timer;

/**
 * Road to Quant: train for quant interviews, fully offline: quick maths, calculus, linear algebra, probability
 * and statistics, brainteasers, markets and options, and coding (the Blind 75 in Java).
 * Run this class (Run As > Java Application in Eclipse, or the Run link above main in VS Code).
 */
public final class App {

	public static final String TITLE = "Road to Quant 2.4";

	private final JFrame frame;
	private final JPanel host;
	private final Progress progress;
	private final Rewards rewards;
	private final Mastery mastery;
	private Fx fx;
	private CheatSheet cheat;
	/** The calculus formula sheet (F1 on calculus screens), and the problem or topic it was last opened for. */
	private CheatSheet formulas;
	private String formulaSpot;
	private Screen current;
	private long lastClock;
	private boolean focused = true;
	private static volatile long lastInput = System.currentTimeMillis();

	public static void main(String[] args)
	{
		System.setProperty("apple.awt.application.name", "Road to Quant");
		SwingUtilities.invokeLater(() -> new App(true, Progress.defaultDir()).showTitle());
	}

	/** @param window false for tests (no frame) */
	App(boolean window, File saveDir)
	{
		progress = new Progress(saveDir);
		rewards = new Rewards(saveDir, progress, new java.util.Random());
		mastery = new Mastery(saveDir);
		rewards.mastery = mastery;
		progress.backfillMath(rewards.dayActive);
		Theme.applyCosmetic(rewards.theme());
		Sound.setMuted(progress.muted());
		Music.setOn(progress.musicOn());
		host = new JPanel(new BorderLayout());
		host.setBackground(Theme.BG);
		frame = window ? new JFrame(TITLE) : null;
		if (frame != null)
		{
			frame.setDefaultCloseOperation(JFrame.DO_NOTHING_ON_CLOSE);
			frame.setContentPane(host);
			frame.setMinimumSize(new Dimension(1000, 660));
			frame.setSize(1320, 840);
			frame.setLocationRelativeTo(null);
			frame.addWindowListener(new WindowAdapter() {
				@Override
				public void windowClosing(WindowEvent e)
				{
					quit();
				}

				@Override
				public void windowActivated(WindowEvent e)
				{
					focused = true;
				}

				@Override
				public void windowDeactivated(WindowEvent e)
				{
					focused = false;
				}
			});
			fx = new Fx(this);
			fx.install(frame);
			cheat = new CheatSheet(frame, saveDir);
			formulas = new CheatSheet(frame, new File(saveDir, "formulas.properties"), new FormulaSheet.Pages(), SheetLook.LIGHT);
			frame.getRootPane().getInputMap(javax.swing.JComponent.WHEN_IN_FOCUSED_WINDOW).put(javax.swing.KeyStroke.getKeyStroke(java.awt.event.KeyEvent.VK_F1, 0), "cheatsheet");
			frame.getRootPane().getActionMap().put("cheatsheet", new javax.swing.AbstractAction() {
				private static final long serialVersionUID = 1L;

				@Override
				public void actionPerformed(java.awt.event.ActionEvent e)
				{
					toggleCheatSheet();
				}
			});
			frame.setVisible(true);
			Toolkit.getDefaultToolkit().addAWTEventListener(e -> touch(),
					AWTEvent.KEY_EVENT_MASK | AWTEvent.MOUSE_EVENT_MASK | AWTEvent.MOUSE_MOTION_EVENT_MASK | AWTEvent.MOUSE_WHEEL_EVENT_MASK);
			new Thread(App::warmUp, "warm-up").start();
			new Thread(() -> {
				Sound.preloadAll();
				Music.load();
			}, "sound-loader").start();
			Timer clock = new Timer(250, e -> clockTick(System.currentTimeMillis()));
			clock.start();
			Timer saver = new Timer(20_000, e -> saveAll());
			saver.start();
		}
	}

	/** Compiles a tiny class in the background so your first Run isn't slow. */
	private static void warmUp()
	{
		try
		{
			Problem p = ProblemBank.get("two-sum");
			if (p != null && Judge.hasCompiler())
			{
				Judge.reference(p);
			}
		}
		catch (Exception e)
		{
			// not important
		}
	}

	/** Every 250 ms: the screen's own clock, plus break reminders (active time counts on every screen). */
	void clockTick(long now)
	{
		if (current != null)
		{
			current.tick(now, lastInput, focused);
		}
		long dt = lastClock == 0 ? 0 : Math.max(0, Math.min(5000, now - lastClock));   // never negative, even if the clock is set back
		lastClock = now;
		long idle = now - lastInput;
		boolean active = focused && idle < 120_000;
		String ev = rewards.activeTick(active ? dt : 0, idle);
		String kind = current == null || !active ? null : current.studyKind();
		if ("math".equals(kind))
		{
			progress.addMath(dt);
		}
		else if ("coding".equals(kind))
		{
			progress.addTime(null, dt);
		}
		if ("break".equals(ev) && fx != null)
		{
			Sound.play("break");
			fx.toast("Micro-break time", "50 minutes of focus. Stand up, drink water, and look at something far away for 20 seconds. It resets your attention.",
					Theme.ACCENT, "break");
		}
		else if ("finale".equals(ev) && fx != null && !fx.modalActive())
		{
			fx.showModal(new Finale(this));
		}
	}

	static void touch()
	{
		lastInput = System.currentTimeMillis();
	}

	static void setLastInput(long t)
	{
		lastInput = t;
	}

	void setFocusedForTest(boolean f)
	{
		focused = f;
	}

	public Progress progress()
	{
		return progress;
	}

	public Rewards rewards()
	{
		return rewards;
	}

	Mastery mastery()
	{
		return mastery;
	}

	/** The effects layer, or null when there's no window (tests). */
	Fx fx()
	{
		return fx;
	}

	/** Shows a small award (+XP near anchor, level-ups, badges, goal) and updates the HUD. */
	void award(Rewards.Award a, java.awt.Component anchor)
	{
		if (fx != null)
		{
			fx.award(a, anchor, false);
		}
		if (current != null)
		{
			current.refreshHud();
		}
	}

	/** The big Accepted payout. after runs once it's dismissed (right away with no window). */
	void reward(Rewards.Award a, String title, Runnable after)
	{
		saveAll();
		if (fx == null)
		{
			after.run();
			return;
		}
		Music.duck(true);
		fx.showModal(new RewardOverlay(fx, a, title, rewards.xp, () -> {
			Music.duck(false);
			if (current != null)
			{
				current.refreshHud();
			}
			after.run();
		}));
	}

	void saveAll()
	{
		progress.save();
		rewards.save();
		mastery.save();
	}

	void toggleMusic()
	{
		Music.setOn(!Music.isOn());
		progress.setMusicOn(Music.isOn());
		if (fx != null)
		{
			fx.toast(Music.isOn() ? "Music on" : "Music off", "F3 toggles it.  F2 mutes everything.", Theme.BLUE, "info");
		}
	}

	CheatSheet cheat()
	{
		return cheat;
	}

	CheatSheet formulas()
	{
		return formulas;
	}

	/** F1: the calculus formula sheet on calculus screens, the Java cheat sheet everywhere else. */
	void toggleCheatSheet()
	{
		String spot = current == null ? null : current.formulaSpot();
		if (spot != null && formulas != null)
		{
			if (formulas.isOpen())
			{
				formulas.close();
			}
			else
			{
				aimFormulas(spot, true);
			}
			return;
		}
		if (cheat != null)
		{
			cheat.toggle();
		}
	}

	/**
	 * Opens the formula sheet on the page and section for a skill or topic. For the same one as last time it opens
	 * the way you left it, so your own zoom isn't undone.
	 */
	private void aimFormulas(String spot, boolean open)
	{
		if (spot.equals(formulaSpot))
		{
			if (open)
			{
				formulas.open();
			}
			return;
		}
		formulaSpot = spot;
		Object[] at = FormulaSheet.spot(spot);
		formulas.openAt((Integer) at[0], (String) at[1]);
	}

	public JFrame frame()
	{
		return frame;
	}

	public Screen current()
	{
		return current;
	}

	// ------------------------------------------------------------------ navigation

	void show(Screen s)
	{
		if (cheat != null)
		{
			cheat.screenChanged();
		}
		if (formulas != null)
		{
			formulas.screenChanged();
		}
		if (current != null)
		{
			current.leave();
		}
		current = s;
		// a pinned formula sheet follows you to the formulas for the next calculus topic
		String spot = s == null ? null : s.formulaSpot();
		if (formulas != null && formulas.isOpen() && spot != null)
		{
			aimFormulas(spot, false);
		}
		host.removeAll();
		host.add(s, BorderLayout.CENTER);
		host.revalidate();
		host.repaint();
		s.enter();
		Music.play(s.musicMood());
		saveAll();
	}

	void showTitle()
	{
		show(new TitleScreen(this));
	}

	void showList()
	{
		show(new ListScreen(this));
	}

	void showDrill()
	{
		show(new DrillScreen(this));
	}

	void showStats()
	{
		show(new StatsScreen(this));
	}

	void showBlitz()
	{
		show(new BlitzScreen(this));
	}

	void showMap()
	{
		show(new SkillMapScreen(this));
	}

	/** A section's skill tree (Coding opens the Blind 75 map). */
	void showSection(String id)
	{
		Course.Section s = Course.section(id);
		if (s == null || s.coding)
		{
			showMap();
			return;
		}
		show(new SectionScreen(this, s, null));
	}

	void showSection(Course.Section s, Course.Topic selected)
	{
		show(new SectionScreen(this, s, selected));
	}

	/** Practice a skill (a set of problems), or a speed round for Quick Maths. */
	/** Starting a skill from the map: its lesson comes first the first time. */
	void startSkill(Course.Skill k)
	{
		Lessons.Lesson l = Lessons.forSkill(k);
		if (l != null && !mastery.lessonsSeen.contains(l.id))
		{
			lesson(k);
			return;
		}
		practice(k);
	}

	/** A skill's lesson, from the map (Esc goes back to the map). */
	void lesson(Course.Skill k)
	{
		Lessons.Lesson l = Lessons.forSkill(k);
		if (l == null)
		{
			practice(k);
			return;
		}
		show(new LessonScreen(this, l, k, null, () -> showSection(k.topic.section, k.topic), null));
	}

	/** A skill's lesson in the middle of a problem: the last page goes back to that same problem. */
	void lessonDuring(Course.Skill k, Screen problem)
	{
		Lessons.Lesson l = Lessons.forSkill(k);
		if (l == null)
		{
			return;
		}
		Runnable back = () -> show(problem);
		show(new LessonScreen(this, l, k, null, back, back));
	}

	/** A coding pattern's lesson (or "java" for the toolkit). Esc goes to the coding map. */
	void codingLesson(String category)
	{
		Lessons.Lesson l = "java".equals(category) ? Lessons.of(Lessons.JAVA) : Lessons.forCategory(category);
		if (l == null)
		{
			return;
		}
		show(new LessonScreen(this, l, null, "java".equals(category) ? null : category, this::showMap, null));
	}

	/** A pattern's lesson from inside a problem: Esc and the last page go back to that problem. */
	void codingLessonDuring(String category, Screen problem)
	{
		Lessons.Lesson l = Lessons.forCategory(category);
		if (l == null)
		{
			return;
		}
		show(new LessonScreen(this, l, null, category, () -> show(problem), () -> show(problem)));
	}

	/**
	 * Opening a coding problem from the map, list or "Next up": the Java toolkit lesson comes first the first time,
	 * then each pattern's lesson the first time you open one of its problems.
	 */
	void startProblem(Problem p, boolean recall)
	{
		if (p.num > 0 && !recall)
		{
			Lessons.Lesson java = Lessons.of(Lessons.JAVA);
			if (java != null && !mastery.lessonsSeen.contains(java.id))
			{
				show(new LessonScreen(this, java, null, null, () -> startProblem(p, recall), null));
				return;
			}
			Lessons.Lesson l = Lessons.forCategory(p.category);
			if (l != null && !mastery.lessonsSeen.contains(l.id))
			{
				show(new LessonScreen(this, l, null, p.category, this::showMap, null));
				return;
			}
		}
		openProblem(p, recall);
	}

	void practice(Course.Skill k)
	{
		if (k.speed())
		{
			show(new SpeedScreen(this, SpeedScreen.Mode.skill(k)));
		}
		else
		{
			show(new PracticeScreen(this, PracticeScreen.Plan.skill(k)));
		}
	}

	void review(Course.Topic t)
	{
		if (t.speed())
		{
			show(new SpeedScreen(this, SpeedScreen.Mode.boss(t)));   // Quick Maths is reviewed against the clock
			return;
		}
		PracticeScreen.Plan p = PracticeScreen.Plan.review(t, mastery);
		if (p == null)
		{
			if (fx != null)
			{
				fx.toast("Nothing to review yet", "Mixed review only uses skills you've learned. Get one right in " + t.name + " first.", Theme.WARN, "info");
			}
			return;
		}
		show(new PracticeScreen(this, p));
	}

	void boss(Course.Topic t)
	{
		if (t.speed())
		{
			show(new SpeedScreen(this, SpeedScreen.Mode.boss(t)));
		}
		else
		{
			show(new PracticeScreen(this, PracticeScreen.Plan.boss(t)));
		}
	}

	/** Today's spaced review: the skills that are due, or a note that nothing is. */
	void dailyReview()
	{
		java.util.List<Course.Skill> due = mastery.dueSkills();
		if (due.isEmpty())
		{
			showTitle();
			if (fx != null)
			{
				fx.toast("All caught up", "Nothing is due for review. Skills come due a few days after you practice them.", Theme.GOOD, "info");
			}
			return;
		}
		show(new PracticeScreen(this, PracticeScreen.Plan.daily(due)));
	}

	/** A mock interview for a track (0 Trader, 1 Researcher, 2 Developer). */
	void interview(int track)
	{
		int have = PracticeScreen.Plan.interviewSkills(track, mastery);
		if (have < PracticeScreen.Plan.INTERVIEW_MIN_SKILLS)
		{
			if (fx != null)
			{
				fx.toast("Not yet", "Mock interviews only ask about skills you've learned. Learn " + PracticeScreen.Plan.INTERVIEW_MIN_SKILLS + " skills in the "
						+ PracticeScreen.Plan.TRACKS[track] + " sections first (" + have + " so far).", Theme.WARN, "info");
			}
			return;
		}
		show(new PracticeScreen(this, PracticeScreen.Plan.interview(track, mastery, new java.util.Random())));
	}

	void arcade(SpeedScreen.Mode m)
	{
		show(new SpeedScreen(this, m));
	}

	void openProblem(Problem p, boolean recall)
	{
		show(new ProblemScreen(this, p, recall));
	}

	/** Opens whatever "Next up" says. */
	void openNext()
	{
		Progress.Next n = progress.next(ProblemBank.roadmap());
		startProblem(n.problem, n.recall);
	}

	void toggleSound()
	{
		Sound.toggleMute();
		progress.setMuted(Sound.isMuted());
	}

	void quit()
	{
		if (cheat != null)
		{
			cheat.save();
		}
		if (formulas != null)
		{
			formulas.save();
		}
		if (current != null)
		{
			current.leave();
		}
		saveAll();
		Judge.cancel();
		if (frame != null)
		{
			frame.dispose();
		}
		System.exit(0);
	}
}
