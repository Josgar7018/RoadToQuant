package roadToQuant;

import java.awt.BorderLayout;
import java.awt.CardLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.KeyboardFocusManager;
import java.awt.event.KeyEvent;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JComponent;
import javax.swing.JEditorPane;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JSplitPane;
import javax.swing.JTextArea;
import javax.swing.KeyStroke;
import javax.swing.SwingUtilities;

/**
 * One problem: the description, the animated walkthrough and the solution on the left; your editor and the test results on the right.
 *
 * Guided mode (new problems): code right away; hints and a code-hidden walkthrough preview are there if you need them.
 * Recall mode (solved problems): a blank editor, no hints. A clean recall on a later day levels the problem up.
 */
final class ProblemScreen extends Screen {

	private static final long serialVersionUID = 1L;

	private final Problem p;
	private final boolean recall;
	private final Progress.Rec rec;
	private final Stopwatch watch = new Stopwatch();
	private final Random rng = new Random();

	// left side
	private final CardLayout leftCards = new CardLayout();
	private final JPanel leftBody = new JPanel(leftCards);
	private final List<GameButton> tabButtons = new ArrayList<>();
	private String tab = "";
	private final JEditorPane problemPane;
	private final JPanel watchHolder = new JPanel(new BorderLayout());
	private WatchPanel watchPanel;
	private JSplitPane main;
	private int dividerBeforeWatch = -1;
	/** The problem side: re-wraps down to MIN_TEXT wide, then slides behind the editor; a tab brings it back. */
	private TuckPanel tuck;
	/** Editor above, console below. */
	private JSplitPane vsplit;
	private javax.swing.Timer slide;
	/** Narrowest the problem text gets before the editor starts covering it. */
	static final int MIN_TEXT = 340;
	/** A problem with a very long unbreakable line still re-wraps down to this, and scrolls sideways past it. */
	static final int MAX_TEXT_MIN = 620;
	/** Let go of the bar with less than this showing and the panel tucks away. */
	static final int SNAP = 130;
	private final JPanel solutionPanel = new JPanel(new BorderLayout());

	// right side
	private final CardLayout editorCards = new CardLayout();
	private final JPanel editorHost = new JPanel(editorCards);
	private final CodeEditor editor;
	private final JEditorPane console;
	private final JPanel customPanel = new JPanel(new BorderLayout());
	private final JTextArea customInput = new JTextArea();
	private GameButton runB;
	private GameButton submitB;
	private GameButton hintB;
	private GameButton stopB;
	private GameButton customB;

	// top bar
	private final JLabel clock = Ui.label("0:00", Theme.mono(16), Theme.MUTED);
	private GameButton flagB;

	// state
	private boolean accepted;
	private boolean revealedNow;
	private boolean running;
	private int hintsShown;
	private int hintsThisSession;
	private boolean dirty;
	private long lastDraftSave;
	private Judge.Report lastReport;
	private int selectedCase;
	private List<String> notes = new ArrayList<>();
	private boolean askedSound;
	private final Hud hud;
	private int failedSubmits;
	private boolean examplesRewarded;
	private long lastSoftTick;
	/** This attempt's splits {first Run, examples pass, Accepted} in active ms (-1 = not yet). */
	private final long[] splitsNow = { -1, -1, -1 };
	private long[] pb;
	private Ghost ghost;

	ProblemScreen(App app, Problem p, boolean recall)
	{
		super(app);
		this.p = p;
		this.section = Course.topicOfCode(p.key);
		this.recall = recall;
		this.rec = progress.rec(p.key);
		progress.opened(p.key);
		hud = new Hud(app.rewards());

		problemPane = Ui.html(Theme.BG2, null);
		console = Ui.html(Theme.BG2, this::onLink);
		editor = new CodeEditor(progress.fontSize(), true);
		editor.setOnChange(() -> dirty = true);
		editor.setOnZoom(s -> progress.setFontSize(s));

		add(topBar(), BorderLayout.NORTH);
		tuck = new TuckPanel(leftSide(), this::textMinWidth, "Problem", this::untuck);
		// weight 0: when the window grows, the editor gets the room and the problem keeps the width you gave it
		main = Theme.split(JSplitPane.HORIZONTAL_SPLIT, tuck, rightSide(), 0.0);
		main.setDividerLocation(progress.layout("code.tucked", 0) == 1 ? TuckPanel.TAB_W : progress.layout("code.left", 540));
		onDragEnd(main, this::mainDragged);
		add(main, BorderLayout.CENTER);

		renderProblem();
		buildSolution();
		loadCode();
		editorCards.show(editorHost, "editor");
		showTab("problem");
		updateButtons();
		consoleIntro();

		int c = cmd();
		key(KeyStroke.getKeyStroke(KeyEvent.VK_QUOTE, c), "run", this::run);
		key(KeyStroke.getKeyStroke(KeyEvent.VK_ENTER, c), "submit", this::submit);
		key(KeyStroke.getKeyStroke(KeyEvent.VK_F6, 0), "flag", this::toggleFlag);
		key(KeyStroke.getKeyStroke(KeyEvent.VK_F5, 0), "watch", this::watch);
		key(KeyStroke.getKeyStroke(KeyEvent.VK_ESCAPE, 0), "back", () -> {
			if (!editorFocused())
			{
				goBack();
			}
		});
		// walkthrough keys while the Watch tab is showing and you're not typing
		watchKey(KeyEvent.VK_SPACE, "wPlay", () -> watchPanel.togglePlay());
		watchKey(KeyEvent.VK_RIGHT, "wNext", () -> watchPanel.next());
		watchKey(KeyEvent.VK_LEFT, "wPrev", () -> watchPanel.prev());
		watchKey(KeyEvent.VK_HOME, "wFirst", () -> watchPanel.first());
		watchKey(KeyEvent.VK_END, "wLast", () -> watchPanel.last());
		watchKey(KeyEvent.VK_ENTER, "wEnter", () -> watchPanel.enter());
		watchKey(KeyEvent.VK_MINUS, "wSlower", () -> watchPanel.speedStep(-1));
		watchKey(KeyEvent.VK_EQUALS, "wFaster", () -> watchPanel.speedStep(1));
		watchKey(KeyEvent.VK_R, "wRace", () -> watchPanel.toggleRace());
		for (int i = 0; i < 4; i++)
		{
			final int k = i;
			watchKey(KeyEvent.VK_1 + i, "wAns" + i, () -> watchPanel.answer(k));
		}
	}

	private void watchKey(int code, String name, Runnable r)
	{
		key(KeyStroke.getKeyStroke(code, 0), name, () -> {
			if (tab.equals("watch") && watchPanel != null && !editorFocused() && !watchPanel.typing())
			{
				r.run();
			}
		});
	}

	Problem problem()
	{
		return p;
	}

	boolean isRecall()
	{
		return recall;
	}

	CodeEditor editor()
	{
		return editor;
	}

	WatchPanel watchPanel()
	{
		return watchPanel;
	}

	boolean isAccepted()
	{
		return accepted;
	}

	String consoleText()
	{
		return console.getText();
	}

	String currentTab()
	{
		return tab;
	}

	private boolean editorFocused()
	{
		Component f = KeyboardFocusManager.getCurrentKeyboardFocusManager().getFocusOwner();
		return f == editor.pane() || f == customInput;
	}

	@Override
	void enter()
	{
		if (tab.equals("watch") && watchPanel != null)
		{
			SwingUtilities.invokeLater(this::requestFocusInWindow);
		}
		else
		{
			SwingUtilities.invokeLater(() -> editor.pane().requestFocusInWindow());
		}
	}

	@Override
	void leave()
	{
		if (watchPanel != null)
		{
			watchPanel.pause();
		}
		Judge.cancel();
		saveDraft();
		progress.save();
	}

	@Override
	void tick(long now, long lastInput, boolean focused)
	{
		long d = watch.tick(now, lastInput, focused && !accepted);
		progress.addTime(p.key, d);
		if (watch.isAsking())
		{
			clock.setText("Still on it?");
			clock.setForeground(Theme.WARN);
			if (!askedSound)
			{
				Sound.play("hint");
				askedSound = true;
			}
		}
		else if (watch.isIdlePaused())
		{
			clock.setText("Paused");
			clock.setForeground(Theme.MUTED);
		}
		else
		{
			askedSound = false;
			clock.setText(Stopwatch.clock(watch.counted()));
			clock.setForeground(accepted ? Theme.GOOD : Theme.MUTED);
		}
		if (dirty && now - lastDraftSave > 3000)
		{
			saveDraft();
		}
		if (ghost != null)
		{
			ghost.repaint();
		}
	}

	// ------------------------------------------------------------------ layout

	private JPanel topBar()
	{
		JPanel bar = new JPanel(new BorderLayout(12, 0));
		bar.setBackground(Theme.BG);
		bar.setBorder(BorderFactory.createEmptyBorder(8, 14, 8, 14));
		GameButton back = new GameButton(section != null ? "◀  Map" : "◀  List", Theme.GRAY, e -> goBack());
		back.setPreferredSize(new Dimension(96, 38));
		JPanel bw = new JPanel(new java.awt.GridBagLayout());
		bw.setOpaque(false);
		bw.add(back);
		bar.add(bw, BorderLayout.WEST);
		JPanel mid = new JPanel(new BorderLayout(10, 0));
		mid.setOpaque(false);
		JLabel name = Ui.label(p.header(), Theme.font(21, true), Theme.TEXT);
		name.setToolTipText(p.header());
		name.setMinimumSize(new Dimension(80, 30));
		mid.add(name, BorderLayout.CENTER);
		JPanel chips = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 10));
		chips.setOpaque(false);
		chips.add(new Ui.Chip(p.difficulty, Theme.difficulty(p.difficulty), false));
		chips.add(new Ui.Chip(recall ? "Recall · Speedrun" : "Guided", recall ? Theme.WARN : Theme.ACCENT, false));
		if (SkillTree.isBoss(p))
		{
			chips.add(new Ui.Chip(SkillTree.bossDefeated(progress, p.category) ? "Boss (beaten)" : "BOSS", SkillTree.bossDefeated(progress, p.category) ? Theme.GOLD : Theme.BAD, false));
		}
		mid.add(chips, BorderLayout.EAST);
		bar.add(mid, BorderLayout.CENTER);
		JPanel right = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
		right.setOpaque(false);
		right.add(hud);
		if (recall)
		{
			pb = app.rewards().splits(p.key);
			ghost = new Ghost();
			right.add(ghost);
		}
		else
		{
			right.add(clock);
		}
		if (rec.level > 0 || recall)
		{
			GameButton mode = new GameButton(recall ? "Guided" : "Recall", Theme.CARD2, e -> app.openProblem(p, !recall));
			mode.setToolTipText(recall ? "Switch to guided mode (hints; won't level up)" : "Switch to recall mode (blank editor, no hints)");
			mode.setFont(Theme.font(13, true));
			mode.setPreferredSize(new Dimension(84, 38));
			right.add(mode);
		}
		if (!recall && p.num > 0 && Lessons.forCategory(p.category) != null)
		{
			GameButton lessonB = new GameButton("Lesson", Theme.CARD2, e -> app.codingLessonDuring(p.category, this));
			lessonB.setToolTipText("The " + p.category + " pattern lesson; you come back to this problem after");
			lessonB.setFont(Theme.font(13, true));
			lessonB.setPreferredSize(new Dimension(84, 38));
			right.add(lessonB);
		}
		flagB = new GameButton("", Theme.CARD2, e -> toggleFlag());
		flagB.setFont(Theme.font(13, true));
		flagB.setPreferredSize(new Dimension(52, 38));
		flagB.setToolTipText("Flag this problem (F6)");
		updateFlag();
		right.add(flagB);
		bar.add(right, BorderLayout.EAST);
		clock.setPreferredSize(new Dimension(58, 30));
		return bar;
	}

	@Override
	String musicMood()
	{
		return "space";
	}

	@Override
	void refreshHud()
	{
		hud.refresh();
	}

	private JPanel leftSide()
	{
		JPanel side = new JPanel(new BorderLayout());
		side.setBackground(Theme.BG2);
		JPanel tabs = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 8));
		tabs.setBackground(Theme.BG);
		String[][] names = { { "problem", "Problem" }, { "watch", "▶ Watch" }, { "solution", "Solution" } };
		for (String[] n : names)
		{
			if (n[0].equals("watch") && !hasWalkthrough())
			{
				continue;
			}
			GameButton b = new GameButton(n[1], Theme.CARD, e -> showTab(n[0]));
			b.setFont(Theme.font(14, true));
			b.setPreferredSize(new Dimension(110, 34));
			b.setName(n[0]);
			if (n[0].equals("watch"))
			{
				b.setToolTipText("Animated walkthrough of the solution (F5)");
			}
			tabButtons.add(b);
			tabs.add(b);
		}
		side.add(tabs, BorderLayout.NORTH);
		leftBody.setBackground(Theme.BG2);
		leftBody.add(Theme.scroll(problemPane, Theme.BG2), "problem");
		watchHolder.setBackground(Theme.BG);
		leftBody.add(watchHolder, "watch");
		solutionPanel.setBackground(Theme.BG2);
		leftBody.add(solutionPanel, "solution");
		side.add(leftBody, BorderLayout.CENTER);
		return side;
	}

	void showTab(String name)
	{
		String was = tab;
		tab = name;
		if (name.equals("watch"))
		{
			if (watchPanel == null)
			{
				buildWatch();
			}
			widenForWatch();
		}
		else if ("watch".equals(was))
		{
			if (watchPanel != null)
			{
				watchPanel.pause();
			}
			restoreDivider();
		}
		leftCards.show(leftBody, name);
		if (name.equals("watch"))
		{
			watchPanel.activate();
			if (!editorFocused())
			{
				requestFocusInWindow();
			}
		}
		for (GameButton b : tabButtons)
		{
			b.setBase(b.getName().equals(name) ? Theme.BLUE : Theme.CARD);
		}
	}

	private JPanel rightSide()
	{
		JPanel top = new JPanel(new BorderLayout());
		top.setBackground(Theme.BG);
		editorHost.add(editor, "editor");
		top.add(editorHost, BorderLayout.CENTER);
		top.add(toolbar(), BorderLayout.SOUTH);

		JPanel bottom = new JPanel(new BorderLayout());
		bottom.setBackground(Theme.BG2);
		customPanel.setBackground(Theme.BG);
		customPanel.setBorder(BorderFactory.createEmptyBorder(6, 10, 6, 10));
		JLabel cl = Ui.label("Custom input (one test per line, same format as the examples):", Theme.font(13, true), Theme.MUTED);
		customPanel.add(cl, BorderLayout.NORTH);
		customInput.setFont(Theme.mono(13));
		customInput.setBackground(Theme.EDITOR);
		customInput.setForeground(CodeEditor.C_PLAIN);
		customInput.setCaretColor(Color.WHITE);
		customInput.setRows(3);
		customInput.setBorder(BorderFactory.createEmptyBorder(6, 8, 6, 8));
		StringBuilder ex = new StringBuilder();
		for (Problem.Case c : p.examples)
		{
			ex.append(c.args).append('\n');
		}
		customInput.setText(ex.toString().trim());
		customPanel.add(Theme.scroll(customInput, Theme.EDITOR), BorderLayout.CENTER);
		customPanel.setVisible(false);
		bottom.add(customPanel, BorderLayout.NORTH);
		bottom.add(Theme.scroll(console, Theme.BG2), BorderLayout.CENTER);

		top.setMinimumSize(new Dimension(200, 150));
		bottom.setMinimumSize(new Dimension(200, 56));
		// weight 1: a taller window makes the editor taller; the console keeps its height
		JSplitPane s = Theme.split(JSplitPane.VERTICAL_SPLIT, top, bottom, 1.0);
		vsplit = s;
		int consoleH = progress.layout("code.console", -1);
		s.setDividerLocation(470);
		if (consoleH > 0)
		{
			// the console height needs the real size, which comes with the first layout
			s.addComponentListener(new java.awt.event.ComponentAdapter() {
				@Override
				public void componentResized(java.awt.event.ComponentEvent e)
				{
					if (s.getHeight() > 0)
					{
						s.removeComponentListener(this);
						s.setDividerLocation(Math.max(150, s.getHeight() - consoleH - s.getDividerSize()));
					}
				}
			});
		}
		onDragEnd(s, () -> progress.setLayout("code.console", s.getHeight() - s.getDividerLocation() - s.getDividerSize()));
		JPanel w = wrapPanel(s);
		w.setMinimumSize(new Dimension(360, 200));
		return w;
	}

	/** Runs r when the mouse lets go of the split's divider (a drag just ended). */
	private static void onDragEnd(JSplitPane s, Runnable r)
	{
		((javax.swing.plaf.basic.BasicSplitPaneUI) s.getUI()).getDivider().addMouseListener(new java.awt.event.MouseAdapter() {
			@Override
			public void mouseReleased(java.awt.event.MouseEvent e)
			{
				javax.swing.SwingUtilities.invokeLater(r);
			}
		});
	}

	/** After you drag the problem/editor bar: remember the width, or tuck the panel away if you nearly closed it. */
	void mainDragged()
	{
		if ("watch".equals(tab))
		{
			return;   // the walkthrough widens the panel for itself; don't save that
		}
		int x = main.getDividerLocation();
		if (x < SNAP)
		{
			progress.setLayout("code.tucked", 1);
			slideTo(TuckPanel.TAB_W);
		}
		else
		{
			progress.setLayout("code.tucked", 0);
			progress.setLayout("code.left", x);
		}
	}

	/**
	 * How narrow the problem text can get by re-wrapping: MIN_TEXT, or wider when the problem has a line that can't
	 * wrap (a long example input). Below this the editor covers it instead, so it never needs a sideways scroll bar.
	 */
	int textMinWidth()
	{
		if (problemPane.getUI() == null || problemPane.getDocument().getLength() == 0)
		{
			return MIN_TEXT;
		}
		int text = problemPane.getUI().getMinimumSize(problemPane).width;
		return Math.max(MIN_TEXT, Math.min(MAX_TEXT_MIN, text + 18));   // + room for the vertical scroll bar
	}

	/** The tab was clicked: slide the problem back out to the width you last gave it (at least its minimum). */
	void untuck()
	{
		int min = textMinWidth();
		int want = Math.max(min, progress.layout("code.left", 540));
		want = Math.min(want, Math.max(min, main.getWidth() - 420));
		progress.setLayout("code.tucked", 0);
		slideTo(want);
	}

	boolean tucked()
	{
		return tuck.tucked();
	}

	JScrollPane problemScroll()
	{
		return (JScrollPane) javax.swing.SwingUtilities.getAncestorOfClass(JScrollPane.class, problemPane);
	}

	TuckPanel tuckPanel()
	{
		return tuck;
	}

	JSplitPane mainSplit()
	{
		return main;
	}

	JSplitPane editorSplit()
	{
		return vsplit;
	}

	/** Eases the problem/editor bar to x over a fifth of a second. */
	private void slideTo(int x)
	{
		if (slide != null)
		{
			slide.stop();
		}
		int from = main.getDividerLocation();
		if (from == x || !main.isShowing())
		{
			main.setDividerLocation(x);
			return;
		}
		long t0 = System.currentTimeMillis();
		slide = new javax.swing.Timer(15, null);
		slide.addActionListener(e -> {
			double t = Math.min(1, (System.currentTimeMillis() - t0) / 190.0);
			double ease = 1 - Math.pow(1 - t, 3);
			main.setDividerLocation((int) Math.round(from + (x - from) * ease));
			if (t >= 1)
			{
				((javax.swing.Timer) e.getSource()).stop();
			}
		});
		slide.start();
	}

	private static JPanel wrapPanel(JComponent c)
	{
		JPanel w = new JPanel(new BorderLayout());
		w.add(c, BorderLayout.CENTER);
		return w;
	}

	/**
	 * Two button groups: on one row when they fit, otherwise the right group drops to a second row, so buttons never
	 * overlap when the editor side is narrow.
	 */
	static final class SplitRow implements java.awt.LayoutManager {
		private final int gap;
		private boolean wrapped;

		SplitRow(int gap)
		{
			this.gap = gap;
		}

		private boolean fits(java.awt.Container c, int w)
		{
			return c.getComponent(0).getPreferredSize().width + gap + c.getComponent(1).getPreferredSize().width <= w;
		}

		@Override
		public void layoutContainer(java.awt.Container c)
		{
			java.awt.Insets in = c.getInsets();
			Component l = c.getComponent(0);
			Component r = c.getComponent(1);
			Dimension lp = l.getPreferredSize();
			Dimension rp = r.getPreferredSize();
			int w = c.getWidth() - in.left - in.right;
			if (fits(c, w))
			{
				int h = Math.max(lp.height, rp.height);
				l.setBounds(in.left, in.top + (h - lp.height) / 2, lp.width, lp.height);
				r.setBounds(in.left + w - rp.width, in.top + (h - rp.height) / 2, rp.width, rp.height);
			}
			else
			{
				l.setBounds(in.left, in.top, Math.min(w, lp.width), lp.height);
				r.setBounds(in.left + Math.max(0, w - rp.width), in.top + lp.height + gap, Math.min(w, rp.width), rp.height);
			}
		}

		@Override
		public Dimension preferredLayoutSize(java.awt.Container c)
		{
			java.awt.Insets in = c.getInsets();
			Dimension lp = c.getComponent(0).getPreferredSize();
			Dimension rp = c.getComponent(1).getPreferredSize();
			int one = lp.width + gap + rp.width;
			int w = c.getWidth() > 0 ? c.getWidth() - in.left - in.right : one;
			wrapped = !fits(c, w);
			int h = wrapped ? lp.height + gap + rp.height : Math.max(lp.height, rp.height);
			return new Dimension(Math.max(lp.width, rp.width) + in.left + in.right, h + in.top + in.bottom);
		}

		@Override
		public Dimension minimumLayoutSize(java.awt.Container c)
		{
			return preferredLayoutSize(c);
		}

		@Override
		public void addLayoutComponent(String name, Component comp)
		{
		}

		@Override
		public void removeLayoutComponent(Component comp)
		{
		}

		/** Re-lays out the parent when the row count has to change. */
		static void watch(JPanel bar)
		{
			bar.addComponentListener(new java.awt.event.ComponentAdapter() {
				@Override
				public void componentResized(java.awt.event.ComponentEvent e)
				{
					SplitRow lay = (SplitRow) bar.getLayout();
					java.awt.Insets in = bar.getInsets();
					if (lay.wrapped == lay.fits(bar, bar.getWidth() - in.left - in.right))
					{
						bar.revalidate();
					}
				}
			});
		}
	}

	private JPanel toolbar()
	{
		JPanel bar = new JPanel(new SplitRow(8));
		SplitRow.watch(bar);
		bar.setBackground(Theme.BG);
		bar.setBorder(BorderFactory.createEmptyBorder(8, 8, 8, 8));
		JPanel left = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
		left.setOpaque(false);
		String c = cmdName();
		runB = new GameButton("Run", Theme.CARD2, e -> run());
		submitB = new GameButton("Submit", Theme.GOOD.darker(), e -> submit());
		hintB = new GameButton("Hint", Theme.PURPLE.darker(), e -> hint());
		stopB = new GameButton("Stop", Theme.BAD.darker(), e -> Judge.cancel());
		runB.setToolTipText("Run the examples  (" + c + "+')");
		submitB.setToolTipText("Run every test  (" + c + "+Enter)");
		runB.setPreferredSize(new Dimension(76, 38));
		submitB.setPreferredSize(new Dimension(94, 38));
		hintB.setPreferredSize(new Dimension(104, 38));
		stopB.setPreferredSize(new Dimension(64, 38));
		for (GameButton b : new GameButton[] { runB, submitB, hintB, stopB })
		{
			b.setFont(Theme.font(14, true));
			left.add(b);
		}
		bar.add(left);
		JPanel right = new JPanel(new FlowLayout(FlowLayout.RIGHT, 6, 0));
		right.setOpaque(false);
		customB = new GameButton("Custom", Theme.CARD, e -> toggleCustom());
		customB.setToolTipText("Run your own input lines instead of the examples");
		GameButton reset = new GameButton("↺", Theme.CARD, e -> resetCode());
		reset.setToolTipText("Reset the code to the starter");
		GameButton smaller = new GameButton("A−", Theme.CARD, e -> zoom(-1));
		GameButton bigger = new GameButton("A+", Theme.CARD, e -> zoom(1));
		GameButton sheetB = new GameButton("Java ☰", Theme.CARD, e -> app.toggleCheatSheet());
		sheetB.setToolTipText("Java cheat sheet (F1): zoom, move around, pin it on screen");
		sheetB.setPreferredSize(new Dimension(64, 34));
		sheetB.setFont(Theme.font(13, true));
		sheetB.setFocusable(false);
		right.add(sheetB);
		customB.setPreferredSize(new Dimension(70, 34));
		reset.setPreferredSize(new Dimension(36, 34));
		smaller.setPreferredSize(new Dimension(38, 34));
		bigger.setPreferredSize(new Dimension(38, 34));
		smaller.setToolTipText("Smaller code");
		bigger.setToolTipText("Bigger code");
		for (GameButton b : new GameButton[] { customB, reset, smaller, bigger })
		{
			b.setFont(Theme.font(13, true));
			right.add(b);
		}
		bar.add(right);
		return bar;
	}

	// ------------------------------------------------------------------ problem text

	private void renderProblem()
	{
		StringBuilder b = new StringBuilder();
		b.append("<h2>").append(Ui.esc(p.header())).append("</h2>");
		b.append(Ui.text(p.desc));
		int i = 1;
		for (Problem.Case c : p.examples)
		{
			b.append("<h3>Example ").append(i++).append("</h3>");
			b.append(exampleHtml(c));
		}
		if (!p.constraints.isEmpty())
		{
			b.append("<h3>Constraints</h3><ul>");
			for (String l : p.constraints.split("\n"))
			{
				b.append("<li><code>").append(Ui.esc(l.trim())).append("</code></li>");
			}
			b.append("</ul>");
		}
		if (!p.preludes.isEmpty())
		{
			b.append("<p class='muted'>Supplied for you, like on LeetCode: <code>").append(String.join(", ", p.preludes))
					.append("</code>. java.util.* is imported automatically.</p>");
		}
		else
		{
			b.append("<p class='muted'>java.util.* is imported for you, like on LeetCode.</p>");
		}
		if (hintsShown > 0)
		{
			b.append("<h3>Hints you opened</h3><ul>");
			for (int h = 0; h < hintsShown; h++)
			{
				b.append("<li>").append(Ui.inline(p.hints.get(h))).append("</li>");
			}
			b.append("</ul>");
		}
		Ui.setHtml(problemPane, b.toString());
	}

	private String exampleHtml(Problem.Case c)
	{
		StringBuilder b = new StringBuilder("<table>");
		if (p.isDesign())
		{
			b.append(row("Calls", "<code>" + Ui.esc(designCalls(c)) + "</code>"));
		}
		else
		{
			b.append(row("Input", "<code>" + Ui.esc(wrappable(inputWithNames(c.args))) + "</code>"));
			if (p.isRoundtrip())
			{
				b.append(row("Output", "the same " + (p.method.startsWith("serialize") ? "tree" : "list") + " back after encoding and decoding"));
			}
			else if (c.expected != null)
			{
				b.append(row("Output", "<code>" + Ui.esc(wrappable(c.expected)) + "</code>"));
			}
		}
		return b.append("</table>").toString();
	}

	private static String row(String label, String value)
	{
		return "<tr><td class='label'><b>" + label + "</b></td><td>" + value + "</td></tr>";
	}

	/** nums = [2,7,11,15], target = 9  (names read from the starter's method). */
	/** A space between the rows of a grid, so a narrow panel can wrap it one row per line. */
	static String wrappable(String value)
	{
		return value.replace("],[", "], [");
	}

	String inputWithNames(String args)
	{
		List<String> names = paramNames();
		List<String> parts = Runner.splitTop(args);
		StringBuilder b = new StringBuilder();
		for (int k = 0; k < parts.size(); k++)
		{
			if (k > 0)
			{
				b.append(", ");
			}
			String n = k < names.size() ? names.get(k) : "pos";
			b.append(n).append(" = ").append(parts.get(k).trim());
		}
		return b.toString();
	}

	List<String> paramNames()
	{
		List<String> out = new ArrayList<>();
		java.util.regex.Matcher m = java.util.regex.Pattern.compile("\\b" + java.util.regex.Pattern.quote(p.method.split(",")[0]) + "\\s*\\(([^)]*)\\)")
				.matcher(p.starter);
		if (m.find())
		{
			for (String part : m.group(1).split(","))
			{
				String t = part.trim();
				if (!t.isEmpty())
				{
					out.add(t.substring(t.lastIndexOf(' ') + 1));
				}
			}
		}
		return out;
	}

	/** insert("apple") → null, search("apple") → true, ... */
	private String designCalls(Problem.Case c)
	{
		try
		{
			List<Object> raw = Values.parseArgs(c.args);
			List<?> ops = (List<?>) raw.get(0);
			List<?> argz = (List<?>) raw.get(1);
			List<?> outs = c.expected == null ? null : (List<?>) Values.parseArgs(c.expected).get(0);
			StringBuilder b = new StringBuilder();
			for (int i = 0; i < ops.size(); i++)
			{
				if (i > 0)
				{
					b.append(",  ");
				}
				String name = ((Values.Str) ops.get(i)).s;
				b.append(i == 0 ? name : name).append('(');
				List<?> a = (List<?>) argz.get(i);
				for (int j = 0; j < a.size(); j++)
				{
					if (j > 0)
					{
						b.append(", ");
					}
					Object v = a.get(j);
					b.append(v instanceof Values.Str ? Values.format(((Values.Str) v).s) : Values.format(v));
				}
				b.append(')');
				if (outs != null && i < outs.size() && outs.get(i) != null)
				{
					b.append(" → ").append(Values.format(outs.get(i)));
				}
			}
			return b.toString();
		}
		catch (Exception e)
		{
			return c.args;
		}
	}

	// ------------------------------------------------------------------ solution tab

	private boolean solutionOpen()
	{
		return accepted || revealedNow || (!recall && (rec.level > 0 || rec.revealed));
	}

	private void buildSolution()
	{
		solutionPanel.removeAll();
		if (!solutionOpen())
		{
			JPanel lp = new JPanel(new java.awt.GridBagLayout());
			lp.setBackground(Theme.BG2);
			JPanel col = new JPanel();
			col.setOpaque(false);
			col.setLayout(new BoxLayout(col, BoxLayout.Y_AXIS));
			JLabel a = Ui.label("Solution locked", Theme.font(20, true), Theme.TEXT);
			JLabel b = Ui.label("Pass Submit and a clean solution with an explanation opens here.", Theme.font(14, false), Theme.MUTED);
			a.setAlignmentX(Component.CENTER_ALIGNMENT);
			b.setAlignmentX(Component.CENTER_ALIGNMENT);
			col.add(a);
			col.add(Box.createVerticalStrut(8));
			col.add(b);
			col.add(Box.createVerticalStrut(16));
			GameButton reveal = new GameButton("Reveal it anyway", Theme.CARD2, e -> reveal());
			reveal.setPreferredSize(new Dimension(190, 40));
			JPanel rw = Ui.row(0, reveal);
			rw.setAlignmentX(Component.CENTER_ALIGNMENT);
			col.add(rw);
			lp.add(col);
			solutionPanel.add(lp, BorderLayout.CENTER);
		}
		else
		{
			JPanel col = new JPanel();
			col.setBackground(Theme.BG2);
			col.setLayout(new BoxLayout(col, BoxLayout.Y_AXIS));
			JEditorPane top = Ui.html(Theme.BG2, this::onLink);
			StringBuilder b = new StringBuilder();
			b.append("<p><a href='#watch'>▶ Watch it animated</a> (F5): step through it with the data, the code and your own inputs.</p>");
			b.append("<h2>How it works</h2>");
			b.append("<p class='accent'><b>").append(Ui.esc(p.pattern)).append("</b><br>").append(Ui.esc(p.complexity)).append("</p>");
			b.append(Ui.text(p.explain));
			Ui.setHtml(top, b.toString());
			col.add(top);
			CodeEditor view = new CodeEditor(Math.max(12, progress.fontSize() - 1), false);
			view.setText(p.solution.trim() + "\n");
			view.noVerticalScroll();
			int lines = p.solution.trim().split("\n").length + 1;
			int guess = lines * view.pane().getFontMetrics(view.pane().getFont()).getHeight() + 40;
			// sized to the wrapped text at the current width, so long lines wrap instead of being cut off
			JPanel vw = new JPanel(new BorderLayout()) {
				private static final long serialVersionUID = 1L;

				private int h()
				{
					int w = getParent() == null ? 0 : getParent().getWidth();
					return w > 120 ? view.heightFor(w - 28) : guess;
				}

				@Override
				public Dimension getPreferredSize()
				{
					return new Dimension(400, h());
				}

				@Override
				public Dimension getMaximumSize()
				{
					return new Dimension(Integer.MAX_VALUE, h());
				}
			};
			vw.setBackground(Theme.BG2);
			vw.setBorder(BorderFactory.createEmptyBorder(0, 14, 0, 14));
			vw.add(view);
			col.add(vw);
			if (accepted)
			{
				JEditorPane fb = Ui.html(Theme.BG2, null);
				StringBuilder f = new StringBuilder("<h3>Your solution</h3><ul>");
				f.append("<li>").append(Lint.lines(editor.getText())).append(" lines of code (the one above has ").append(Lint.lines(p.solution))
						.append(").</li>");
				if (lastReport != null && lastReport.userBigMs >= 0)
				{
					f.append("<li>Big test: ").append(lastReport.userBigMs).append(" ms (reference ").append(lastReport.refBigMs).append(" ms).</li>");
				}
				f.append("</ul><h3>Cleanup notes</h3>");
				if (notes.isEmpty())
				{
					f.append("<p class='good'>Nothing to flag. Clean code.</p>");
				}
				else
				{
					f.append("<ul>");
					for (String n : notes)
					{
						f.append("<li>").append(Ui.esc(n)).append("</li>");
					}
					f.append("</ul>");
				}
				Ui.setHtml(fb, f.toString());
				col.add(fb);
			}
			col.add(Box.createVerticalGlue());
			JPanel holder = new JPanel(new BorderLayout()) {
				private static final long serialVersionUID = 1L;

				@Override
				public Dimension getPreferredSize()
				{
					Dimension d = super.getPreferredSize();
					if (getParent() != null && getParent().getWidth() > 0)
					{
						d.width = getParent().getWidth();
					}
					return d;
				}
			};
			holder.add(col, BorderLayout.NORTH);
			holder.setBackground(Theme.BG2);
			JScrollPane sp = Theme.scroll(holder, Theme.BG2);
			sp.getViewport().addComponentListener(new java.awt.event.ComponentAdapter() {
				private int lastW = -1;

				@Override
				public void componentResized(java.awt.event.ComponentEvent e)
				{
					int w = sp.getViewport().getWidth();
					if (w != lastW)
					{
						lastW = w;
						SwingUtilities.invokeLater(() -> {
							holder.revalidate();
							holder.repaint();
						});
					}
				}
			});
			solutionPanel.add(sp, BorderLayout.CENTER);
		}
		solutionPanel.revalidate();
		solutionPanel.repaint();
	}

	private void reveal()
	{
		int ok = app.frame() == null ? JOptionPane.YES_OPTION
				: JOptionPane.showConfirmDialog(this, "Show the solution now?\nYou can still solve it after, but trying first teaches much more.", "Reveal solution",
						JOptionPane.YES_NO_OPTION);
		if (ok == JOptionPane.YES_OPTION)
		{
			revealedNow = true;
			progress.revealed(p.key);
			buildSolution();
			rebuildWatch();
			showTab("solution");
		}
	}

	// ------------------------------------------------------------------ code

	private String starter()
	{
		StringBuilder b = new StringBuilder();
		for (String pre : p.preludes)
		{
			b.append(Prelude.comment(pre));
		}
		return b.append(p.starter).toString();
	}

	private String draftKey()
	{
		return recall ? p.key + ".recall" : p.key;
	}

	private void loadCode()
	{
		String d = recall ? null : progress.draft(draftKey());
		boolean fresh = d == null || d.isBlank();
		editor.setText(fresh ? starter() : d);
		if (fresh)
		{
			caretToFirstBlank();
		}
		dirty = false;
	}

	/** Puts the cursor on the first empty line inside the starter's method, ready to type. */
	private void caretToFirstBlank()
	{
		String t = editor.getText();
		java.util.regex.Matcher m = java.util.regex.Pattern.compile("\\{\\n( +)\\n").matcher(t);
		if (m.find())
		{
			editor.pane().setCaretPosition(m.start(1) + m.group(1).length());
		}
	}

	private void saveDraft()
	{
		if (dirty || lastDraftSave == 0)
		{
			progress.saveDraft(draftKey(), editor.getText());
			dirty = false;
		}
		lastDraftSave = System.currentTimeMillis();
	}

	private void resetCode()
	{
		int ok = app.frame() == null ? JOptionPane.YES_OPTION
				: JOptionPane.showConfirmDialog(this, "Replace your code with the starter code?", "Reset code", JOptionPane.YES_NO_OPTION);
		if (ok == JOptionPane.YES_OPTION)
		{
			editor.setText(starter());
			caretToFirstBlank();
			dirty = true;
		}
	}

	private void zoom(int d)
	{
		editor.setFontSize(editor.fontSize() + d);
		progress.setFontSize(editor.fontSize());
	}

	private void toggleCustom()
	{
		customPanel.setVisible(!customPanel.isVisible());
		customB.setBase(customPanel.isVisible() ? Theme.BLUE : Theme.CARD);
		customPanel.getParent().revalidate();
	}

	private void toggleFlag()
	{
		progress.toggleFlag(p.key);
		updateFlag();
	}

	private void updateFlag()
	{
		flagB.setText(rec.flagged ? "★" : "☆");
		flagB.setForeground(rec.flagged ? Theme.GOLD : Color.WHITE);
	}

	private void updateButtons()
	{
		runB.setEnabled(!running);
		submitB.setEnabled(!running);
		stopB.setEnabled(running);
		boolean hintsLeft = hintsShown < p.hints.size();
		hintB.setEnabled(!recall && hintsLeft);
		hintB.setText(recall ? "No hints" : hintsLeft ? "Hint  (" + (p.hints.size() - hintsShown) + ")" : "No hints left");
	}

	// ------------------------------------------------------------------ hints

	void hint()
	{
		if (recall || hintsShown >= p.hints.size())
		{
			return;
		}
		hintsShown++;
		hintsThisSession++;
		progress.hint(p.key);
		Sound.play("hint");
		renderProblem();
		updateButtons();
		StringBuilder b = new StringBuilder("<h2 class='accent'>Hint " + hintsShown + " of " + p.hints.size() + "</h2>");
		b.append("<p>").append(Ui.inline(p.hints.get(hintsShown - 1))).append("</p>");
		if (hintsShown > 1)
		{
			b.append("<p class='muted'>Earlier hints are listed at the bottom of the Problem tab.</p>");
		}
		Ui.setHtml(console, b.toString());
	}

	// ------------------------------------------------------------------ run and submit

	void run()
	{
		if (customPanel.isVisible() && !customInput.getText().isBlank())
		{
			judge("custom");
		}
		else
		{
			judge("run");
		}
	}

	void submit()
	{
		judge("submit");
	}

	private void judge(String mode)
	{
		if (running)
		{
			return;
		}
		running = true;
		if (splitsNow[0] < 0)
		{
			split(0);
		}
		updateButtons();
		saveDraft();
		editor.markError(-1);
		String code = editor.getText();
		String custom = customInput.getText();
		boolean submit = mode.equals("submit");
		Ui.setHtml(console, "<h2 class='muted'>" + (submit ? "Submitting" : "Running") + "...</h2><p class='muted'>Compiling your code.</p>");
		Thread t = new Thread(() -> {
			final int[] count = { 0 };
			Judge.Report rep = Judge.judge(p, code, mode, custom, r -> {
				count[0]++;
				final int n = count[0];
				SwingUtilities.invokeLater(() -> {
					if (running)
					{
						progressBar(submit, n, r);
					}
				});
			});
			SwingUtilities.invokeLater(() -> finished(rep, mode));
		}, "judge");
		t.setDaemon(true);
		t.start();
	}

	/** The live test bar: fills one block per passing test, like a reel ticking up. */
	private void progressBar(boolean submit, int n, Judge.Result r)
	{
		int total = submit ? Math.max(n, 30 + p.cases.size() + p.examples.size() + 1) : p.examples.size();
		int blocks = 30;
		int filled = Math.min(blocks, (int) Math.round(blocks * n / (double) Math.max(1, total)));
		StringBuilder bar = new StringBuilder();
		for (int i = 0; i < blocks; i++)
		{
			bar.append(i < filled ? "▰" : "▱");
		}
		String color = r.passed() ? "good" : "bad";
		Ui.setHtml(console, "<h2 class='muted'>" + (submit ? "Submitting" : "Running") + "...</h2><p class='" + color + "' style='font-size:16pt'>" + bar
				+ "</p><p class='muted'>" + n + " test" + (n == 1 ? "" : "s") + " passed" + (r.big ? " (the big timing test)" : "") + "</p>");
		long now = System.currentTimeMillis();
		if (r.passed() && now - lastSoftTick > 55)
		{
			lastSoftTick = now;
			Sound.play("soft_tick");
		}
	}

	/** Called on the Swing thread when a Run / Submit is done (tests call it directly). */
	void finished(Judge.Report rep, String mode)
	{
		running = false;
		lastReport = rep;
		selectedCase = 0;
		boolean submit = mode.equals("submit");
		if (!submit && rep.compiled())
		{
			progress.ran(p.key);
		}
		if (submit && rep.accepted() && !accepted)
		{
			accepted = true;
			boolean clean = recall && hintsThisSession == 0 && !revealedNow;
			int levelBefore = rec.level;
			java.util.Set<String> unlockedBefore = SkillTree.unlockedSet(progress);
			if (splitsNow[1] < 0)
			{
				split(1);
			}
			split(2);
			String note = progress.accepted(p.key, clean, rep.userBigMs);
			notes = Lint.notes(p, editor.getText());
			Rewards.Solve sv = new Rewards.Solve();
			sv.difficulty = p.difficulty;
			sv.firstTry = failedSubmits == 0;
			sv.noHints = hintsThisSession == 0 && !revealedNow;
			sv.activeMs = watch.counted();
			sv.recallLevelUp = recall && rec.level > levelBefore;
			sv.problemLevel = rec.level;
			sv.resolve = levelBefore > 0 && rec.level == levelBefore;
			sv.key = p.key;
			sv.title = p.title;
			sv.bossTopic = SkillTree.isBoss(p) && levelBefore == 0 ? p.category : null;
			Rewards.Award aw = app.rewards().accepted(sv);
			for (String t : SkillTree.unlockedSet(progress))
			{
				if (!unlockedBefore.contains(t))
				{
					aw.records.add("Unlocked on the Skill Map: " + t);
				}
			}
			Rewards.Award run = recall ? app.rewards().speedrun(p.key, p.title, splitsNow) : null;
			boolean bossDown = sv.bossTopic != null;
			showReport(rep, mode, note);
			buildSolution();
			rebuildWatch();
			app.reward(aw, p.header(), () -> {
				hud.refresh();
				if (bossDown && app.fx() != null)
				{
					Sound.play("jackpot");
					app.fx().confetti(200, Theme.GOLD);
					app.fx().banner("BOSS DEFEATED", p.category + " is yours", Theme.GOLD);
				}
				if (run != null)
				{
					if (!bossDown && app.fx() != null && pb != null)
					{
						Sound.play("jackpot");
						app.fx().confetti(140, null);
						app.fx().banner("NEW PB!", Stopwatch.clock(splitsNow[2]) + "  (ghost: " + Stopwatch.clock(pb[2]) + ")", Theme.GOLD);
					}
					app.award(run, ghost != null ? ghost : hud);
				}
				pb = app.rewards().splits(p.key);
				if (ghost != null)
				{
					ghost.repaint();
				}
				editor.pane().requestFocusInWindow();
			});
		}
		else
		{
			if (submit && rep.compiled() && !rep.accepted())
			{
				progress.failedSubmit(p.key);
				failedSubmits++;
			}
			Judge.Result f = rep.firstFail();
			if (!rep.compiled())
			{
				Sound.play("soft_fail");
			}
			else if (submit && f != null)
			{
				Sound.play(nearMiss(rep, f) != null ? "nearmiss" : "soft_fail");
			}
			else if (!submit && rep.compiled() && f == null && !rep.results.isEmpty())
			{
				if (mode.equals("run") && splitsNow[1] < 0)
				{
					split(1);
				}
				Sound.play("soft_pass");
				if (!examplesRewarded && mode.equals("run"))
				{
					examplesRewarded = true;
					app.award(app.rewards().examples(), runB);
				}
			}
			else if (!submit && f != null)
			{
				Sound.play("soft_fail");
			}
			showReport(rep, mode, null);
		}
		updateButtons();
	}

	private void showReport(Judge.Report rep, String mode, String acceptNote)
	{
		boolean submit = mode.equals("submit");
		StringBuilder b = new StringBuilder();
		if (!rep.compileErrors.isEmpty())
		{
			b.append("<h2 class='bad'>Compile error</h2><ul>");
			int first = -1;
			for (Judge.CompileError e : rep.compileErrors)
			{
				if (e.line > 0)
				{
					b.append("<li><a href='#line:").append(e.line).append("'>Line ").append(e.line).append("</a>: ");
					if (first < 0)
					{
						first = e.line;
					}
				}
				else
				{
					b.append("<li>");
				}
				b.append("<code>").append(Ui.esc(e.message).replace("\n", "<br>")).append("</code></li>");
			}
			b.append("</ul><p class='muted'>Click a line number to jump to it.</p>");
			if (first > 0)
			{
				editor.markError(first);
			}
			Ui.setHtml(console, b.toString());
			return;
		}
		if (rep.fatal != null)
		{
			b.append("<h2 class='bad'>Couldn't run it</h2><p><code>").append(Ui.esc(rep.fatal).replace("\n", "<br>")).append("</code></p>");
			Ui.setHtml(console, b.toString());
			return;
		}
		if (submit)
		{
			Judge.Result f = rep.firstFail();
			if (rep.accepted())
			{
				b.append("<h2 class='good'>Accepted</h2>");
				b.append("<p>").append(rep.total).append(" / ").append(rep.total).append(" tests passed");
				if (rep.userBigMs >= 0)
				{
					b.append("  ·  big test ").append(rep.userBigMs).append(" ms (reference ").append(rep.refBigMs).append(" ms)");
				}
				b.append(".</p>");
				if (acceptNote != null)
				{
					b.append("<p class='accent'><b>").append(Ui.esc(acceptNote)).append("</b></p>");
				}
				b.append("<p><a href='#solution'>See the clean solution and cleanup notes</a>   ·   <a href='#watch'>Watch it animated</a>   ·   <a href='#next'>Next problem ▶</a></p>");
			}
			else if (f != null)
			{
				String close = nearMiss(rep, f);
				if (close != null)
				{
					b.append("<h2 class='warn'>So close!</h2><p class='warn'><b>").append(Ui.esc(close)).append("</b></p>");
				}
				b.append("<h2 class='bad'>").append(statusName(f.status)).append("</h2>");
				b.append("<p>Failed on test ").append(f.index + 1).append(" of ").append(rep.total).append(f.big ? " (the big timing test)" : "")
						.append(f.visible ? " (an example)" : "").append(".  ").append(rep.passed).append(" passed before it.</p>");
				b.append(caseTable(f));
			}
			else
			{
				b.append("<h2 class='warn'>Stopped</h2><p>").append(rep.passed).append(" tests passed before it stopped.</p>");
			}
		}
		else
		{
			int n = rep.results.size();
			int passed = 0;
			for (Judge.Result r : rep.results)
			{
				if (r.passed())
				{
					passed++;
				}
			}
			boolean custom = mode.equals("custom");
			b.append("<h2 class='").append(passed == n && n > 0 ? "good" : "bad").append("'>")
					.append(custom ? "Custom input: " : "Run: ").append(passed).append(" / ").append(n).append(custom ? " match the reference" : " examples passed")
					.append("</h2>");
			if (n > 0)
			{
				b.append("<p>");
				for (int i = 0; i < n; i++)
				{
					Judge.Result r = rep.results.get(i);
					String mark = r.passed() ? "✓" : "✗";
					if (i == selectedCase)
					{
						b.append("<b>[Case ").append(i + 1).append(' ').append(mark).append("]</b>   ");
					}
					else
					{
						b.append("<a href='#case:").append(i).append("'>Case ").append(i + 1).append(' ').append(mark).append("</a>   ");
					}
				}
				b.append("</p>");
				b.append(caseTable(rep.results.get(Math.min(selectedCase, n - 1))));
				if (passed == n)
				{
					b.append("<p class='muted'>Examples pass. Submit (").append(cmdName()).append("+Enter) to run the hidden, random and big tests.</p>");
				}
			}
		}
		Ui.setHtml(console, b.toString());
	}

	/** A "you're nearly there" line when a failed Submit was close, or null. */
	static String nearMiss(Judge.Report rep, Judge.Result f)
	{
		if (f.big && f.status.equals("TLE") && !f.got.isEmpty())
		{
			return "Right answers on every test. It's only too slow on the big one: one optimization away.";
		}
		if (f.big)
		{
			return "Everything passed until the big timing test. Just one test left.";
		}
		int left = rep.total - rep.passed;
		if (rep.total >= 10 && rep.passed >= rep.total * 0.75)
		{
			return rep.passed + " of " + rep.total + " tests passed. Only " + left + " to go.";
		}
		return null;
	}

	private static String statusName(String s)
	{
		switch (s)
		{
		case "WRONG":
			return "Wrong Answer";
		case "ERROR":
			return "Runtime Error";
		case "TLE":
			return "Time Limit Exceeded";
		default:
			return s;
		}
	}

	private String caseTable(Judge.Result r)
	{
		StringBuilder b = new StringBuilder("<table>");
		b.append(row("Input", pre(r.input)));
		if (!r.status.equals("TLE") || !r.got.isEmpty())
		{
			b.append(row("Your output", r.status.equals("ERROR") ? "<span class='bad'>(crashed)</span>" : pre(r.got.isEmpty() ? "(nothing)" : r.got)));
		}
		b.append(row("Expected", pre(r.expected)));
		if (!r.passed() && !r.status.equals("WRONG"))
		{
			b.append(row(r.status.equals("TLE") ? "Why" : "Error", "<span class='bad'>" + Ui.esc(r.prints).replace("\n", "<br>") + "</span>"));
		}
		else if (!r.prints.isEmpty())
		{
			b.append(row("Your prints", pre(r.prints)));
		}
		if (r.ms > 0 && !r.status.equals("TLE"))
		{
			b.append(row("Time", r.ms + " ms"));
		}
		return b.append("</table>").toString();
	}

	private static String pre(String s)
	{
		return "<code>" + Ui.esc(s).replace("\n", "<br>") + "</code>";
	}

	private void onLink(String target)
	{
		if (target.startsWith("line:"))
		{
			editor.markError(Integer.parseInt(target.substring(5)));
		}
		else if (target.startsWith("case:") && lastReport != null)
		{
			selectedCase = Integer.parseInt(target.substring(5));
			showReport(lastReport, lastReport.submit ? "submit" : "run", null);
		}
		else if (target.equals("solution"))
		{
			showTab("solution");
		}
		else if (target.equals("next"))
		{
			if (section != null)
			{
				goBack();
			}
			else
			{
				app.openNext();
			}
		}
		else if (target.equals("watch"))
		{
			watch();
		}
	}

	/** Shows the Watch tab: the full walkthrough once solved (or revealed, or in recall), otherwise a preview with the code hidden. */
	void watch()
	{
		if (hasWalkthrough())
		{
			showTab("watch");
		}
	}

	/** Blind 75 problems have animated walkthroughs; the math sections' code tasks don't. */
	boolean hasWalkthrough()
	{
		return Tracers.get(p.key) != null;
	}

	/** The section a code task belongs to (null for the Blind 75). */
	private Course.Topic section;

	private void goBack()
	{
		if (section != null)
		{
			app.showSection(section.section, section);
		}
		else
		{
			app.showList();
		}
	}

	private boolean watchFull()
	{
		return solutionOpen() || recall;
	}

	private void buildWatch()
	{
		boolean full = watchFull();
		String gate = recall && !accepted ? "recall" : null;
		watchPanel = new WatchPanel(app, p, full, gate, () -> showTab("problem"), () -> {
			hintsThisSession++;
			updateButtons();
		}, true, this::bigWatch);
		watchHolder.removeAll();
		watchHolder.add(watchPanel, BorderLayout.CENTER);
		watchHolder.revalidate();
		watchHolder.repaint();
	}

	/** After a solve or a reveal the walkthrough switches from the preview to the full one. */
	private void rebuildWatch()
	{
		if (watchPanel == null)
		{
			return;
		}
		boolean wasGated = watchPanel.gated();
		if (watchPanel.isFull() == watchFull() && !(wasGated && accepted))
		{
			return;
		}
		watchPanel.pause();
		buildWatch();
		if (tab.equals("watch"))
		{
			watchPanel.activate();
		}
	}

	void bigWatch()
	{
		saveDraft();
		app.show(new WatchScreen(app, p, watchFull(), null, this, null));
	}

	private void widenForWatch()
	{
		if (main == null || main.getWidth() <= 0)
		{
			return;
		}
		int want = (int) (main.getWidth() * 0.58);
		if (main.getDividerLocation() < want)
		{
			dividerBeforeWatch = main.getDividerLocation();
			main.setDividerLocation(want);
		}
	}

	private void restoreDivider()
	{
		if (main != null && dividerBeforeWatch > 0)
		{
			main.setDividerLocation(dividerBeforeWatch);
		}
		dividerBeforeWatch = -1;
	}

	private void consoleIntro()
	{
		String c = cmdName();
		StringBuilder b = new StringBuilder();
		if (recall)
		{
			b.append("<h2 class='warn'>Recall</h2><p>Blank editor, no hints. A clean pass on a new day levels this problem up.</p>");
		}
		else
		{
			b.append("<h2 class='muted'>Ready</h2><p class='muted'>Stuck on the idea? The <b>▶ Watch</b> tab (F5) shows how the solution moves, with the code hidden until you solve it.</p>");
		}
		b.append("<p class='muted'><b>Run</b> (").append(c).append("+') tests the examples.  <b>Submit</b> (").append(c)
				.append("+Enter) runs everything: hidden cases, about 30 random tests, and a big timing test that catches brute force.</p>");
		if (rec.level > 0)
		{
			b.append("<p class='muted'>Solved before. Level ").append(rec.level).append(" of 3")
					.append(progress.isDue(p.key) ? ", review due now." : ", next review in " + progress.daysUntilDue(p.key) + " day(s).").append("</p>");
		}
		Ui.setHtml(console, b.toString());
	}
	// ------------------------------------------------------------------ speedrun ghost

	private static final String[] SPLITS = { "First Run", "Examples pass", "Accepted" };

	/** Records split i now; in recall mode with a PB, says how it compares. */
	private void split(int i)
	{
		splitsNow[i] = watch.counted();
		if (!recall || pb == null || pb[i] < 0 || app.fx() == null || i == 2)
		{
			return;
		}
		long d = splitsNow[i] - pb[i];
		boolean ahead = d <= 0;
		app.fx().toast("Split: " + SPLITS[i], Stopwatch.clock(splitsNow[i]) + "   (" + delta(d) + " vs your ghost)", ahead ? Theme.GOOD : Theme.BAD, "record");
		Sound.play(ahead ? "coins" : "soft_fail");
	}

	static String delta(long d)
	{
		return (d <= 0 ? "−" : "+") + Stopwatch.clock(Math.abs(d));
	}

	/** The race against your best: elapsed time, PB, ghost bar with split marks, and how far ahead or behind you are. */
	private final class Ghost extends JComponent {
		private static final long serialVersionUID = 1L;

		Ghost()
		{
			setPreferredSize(new Dimension(230, 40));
			setToolTipText("Speedrun: race your best recall time on this problem. Splits: first Run, examples pass, Accepted.");
		}

		@Override
		protected void paintComponent(java.awt.Graphics g0)
		{
			java.awt.Graphics2D g = Theme.smooth(g0.create());
			int w = getWidth();
			long el = accepted && splitsNow[2] >= 0 ? splitsNow[2] : watch.counted();
			g.setFont(Theme.mono(16));
			g.setColor(accepted ? Theme.GOOD : Theme.TEXT);
			g.drawString(Stopwatch.clock(el), 2, 17);
			g.setFont(Theme.font(11, true));
			if (pb == null)
			{
				g.setColor(Theme.MUTED);
				g.drawString("no PB yet: set one", 62, 15);
				g.setColor(Theme.CARD);
				g.fillRoundRect(2, 26, w - 4, 8, 8, 8);
				g.dispose();
				return;
			}
			long target = pb[2];
			// live delta: vs the next split the ghost has already hit
			String dtxt;
			Color dc;
			int next = splitsNow[0] < 0 ? 0 : splitsNow[1] < 0 ? 1 : splitsNow[2] < 0 ? 2 : 3;
			if (next == 3)
			{
				long d = splitsNow[2] - pb[2];
				dtxt = delta(d);
				dc = d <= 0 ? Theme.GOOD : Theme.BAD;
			}
			else if (pb[next] >= 0 && el > pb[next])
			{
				dtxt = delta(el - pb[next]);
				dc = Theme.BAD;
			}
			else
			{
				int last = next - 1;
				if (last >= 0 && pb[last] >= 0)
				{
					long d = splitsNow[last] - pb[last];
					dtxt = delta(d);
					dc = d <= 0 ? Theme.GOOD : Theme.BAD;
				}
				else
				{
					dtxt = "on pace";
					dc = Theme.GOOD;
				}
			}
			g.setColor(Theme.MUTED);
			g.drawString("PB " + Stopwatch.clock(target), 64, 15);
			g.setFont(Theme.font(13, true));
			g.setColor(dc);
			java.awt.FontMetrics m = g.getFontMetrics();
			g.drawString(dtxt, w - m.stringWidth(dtxt) - 2, 16);
			// the bar: you vs the ghost
			int bx = 2;
			int bw = w - 4;
			double span = Math.max(target, el) * 1.08;
			g.setColor(Theme.CARD);
			g.fillRoundRect(bx, 26, bw, 8, 8, 8);
			g.setColor(el <= target ? Theme.ACCENT : Theme.BAD);
			g.fillRoundRect(bx, 26, (int) (bw * Math.min(1, el / span)), 8, 8, 8);
			for (int i = 0; i < 3; i++)
			{
				if (pb[i] >= 0)
				{
					int x = bx + (int) (bw * pb[i] / span);
					g.setColor(new Color(200, 210, 230, 180));
					g.fillRect(x - 1, 22, 2, 16);
				}
				if (splitsNow[i] >= 0)
				{
					int x = bx + (int) (bw * splitsNow[i] / span);
					g.setColor(pb[i] >= 0 && splitsNow[i] <= pb[i] ? Theme.GOOD : Theme.WARN);
					g.fillOval(x - 4, 26, 8, 8);
				}
			}
			int gx = bx + (int) (bw * Math.min(el, target) / span);
			g.setColor(new Color(167, 139, 250, 200));
			g.fillOval(gx - 5, 25, 10, 10);
			g.dispose();
		}
	}
}
