package roadToQuant;

import java.awt.BorderLayout;
import java.awt.CardLayout;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.ArrayList;
import java.util.List;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JSplitPane;
import javax.swing.JTextField;
import javax.swing.SwingUtilities;

/**
 * The walkthrough itself: the animation, the solution line that does it, the live variables, pause-and-predict
 * questions, your own inputs, and the brute force vs optimal speed race. Used full-window by {@link WatchScreen} and,
 * in a compact layout, as the Watch tab on the problem screen.
 */
final class WatchPanel extends JPanel {

	private static final long serialVersionUID = 1L;

	private final App app;
	private final Problem p;
	private final boolean full;
	private final boolean compact;
	private final Runnable back;
	private final Runnable charge;
	private String gate;
	private boolean started;

	private final CardLayout cards = new CardLayout();
	private final JPanel center = new JPanel(cards);
	private final AnimCanvas canvas = new AnimCanvas();
	private final CodeView code = new CodeView();
	private final CodeView.VarsView vars = new CodeView.VarsView();
	private final RaceView race;
	private final Scrubber scrub = new Scrubber();
	private final JLabel stepLabel = Ui.label("", Theme.font(14, true), Theme.TEXT);
	private final JLabel speedLabel = Ui.label("1×", Theme.font(14, true), Theme.TEXT);
	private final JLabel inputNote = Ui.label("", Theme.font(12, false), Theme.MUTED);
	private final JTextField input = new JTextField();
	private final List<GameButton> inputButtons = new ArrayList<>();
	private final List<String> inputTexts = new ArrayList<>();
	private GameButton playB;
	private GameButton walkTab;
	private GameButton raceTab;
	private JPanel controls;
	private JPanel header;
	private boolean onRace;
	private int chosen = -1;
	private boolean finishedOnce;
	private boolean customRun;
	private static final double[] SPEEDS = { 0.5, 0.75, 1, 1.5, 2, 3 };
	private int speedIdx = 2;

	/**
	 * @param full    the whole walkthrough with code; otherwise a preview on a different input with the code hidden
	 * @param gate    null or "recall" (or "preview"): ask before starting, then run charge
	 * @param back    what "Back" / "Not now" on the gate does
	 * @param compact the tab layout: code and variables under the animation, controls on two rows
	 * @param bigView null, or what the "Big view" button does (compact only)
	 */
	WatchPanel(App app, Problem p, boolean full, String gate, Runnable back, Runnable charge, boolean compact, Runnable bigView)
	{
		super(new BorderLayout());
		this.app = app;
		this.p = p;
		this.full = full;
		this.gate = gate;
		this.back = back;
		this.charge = charge;
		this.compact = compact;
		this.race = new RaceView(p);
		setBackground(Theme.BG);

		walkTab = new GameButton("Walkthrough", Theme.BLUE, e -> showRace(false));
		raceTab = new GameButton(compact ? "Speed race" : "Speed race  (R)", Theme.CARD2, e -> showRace(true));
		walkTab.setPreferredSize(new Dimension(compact ? 112 : 124, compact ? 32 : 38));
		raceTab.setPreferredSize(new Dimension(compact ? 104 : 142, compact ? 32 : 38));
		raceTab.setEnabled(race.available());
		raceTab.setToolTipText(race.available() ? "Brute force vs optimal, as the input grows (R)" : "No race for this problem");
		for (GameButton b : new GameButton[] { walkTab, raceTab })
		{
			b.setFocusable(false);
			if (compact)
			{
				b.setFont(Theme.font(13, true));
			}
		}

		JPanel walk = new JPanel(new BorderLayout());
		walk.setOpaque(false);
		if (compact)
		{
			JPanel below = new JPanel(new BorderLayout());
			below.setBackground(Theme.BG2);
			below.add(code, BorderLayout.CENTER);
			vars.setPreferredSize(new Dimension(230, 100));
			vars.setBorder(BorderFactory.createMatteBorder(0, 1, 0, 0, Theme.LINE));
			below.add(vars, BorderLayout.EAST);
			below.setMinimumSize(new Dimension(100, 120));
			canvas.setMinimumSize(new Dimension(100, 180));
			JSplitPane split = Theme.split(JSplitPane.VERTICAL_SPLIT, canvas, below, 0.62);
			split.setResizeWeight(0.62);
			walk.add(split, BorderLayout.CENTER);
			header = new JPanel(new BorderLayout(8, 0));
			header.setBackground(Theme.BG);
			header.setBorder(BorderFactory.createCompoundBorder(BorderFactory.createMatteBorder(0, 0, 1, 0, Theme.LINE),
					BorderFactory.createEmptyBorder(6, 10, 6, 10)));
			JPanel chip = new JPanel(new java.awt.GridBagLayout());
			chip.setOpaque(false);
			Ui.Chip c = new Ui.Chip(full ? "Full walkthrough" : "Preview: code hidden", full ? Theme.ACCENT : Theme.WARN, false);
			c.setToolTipText(full ? "The solution runs on the data, line by line" : "How the solution moves, on a different input. Solve it to see the code.");
			chip.add(c);
			header.add(chip, BorderLayout.WEST);
			JPanel right = new JPanel(new FlowLayout(FlowLayout.RIGHT, 6, 0));
			right.setOpaque(false);
			right.add(walkTab);
			right.add(raceTab);
			if (bigView != null)
			{
				GameButton big = new GameButton("⤢ Big view", Theme.CARD2, e -> {
					pause();
					bigView.run();
				});
				big.setFont(Theme.font(13, true));
				big.setPreferredSize(new Dimension(98, 32));
				big.setFocusable(false);
				big.setToolTipText("Open the walkthrough full-window");
				right.add(big);
			}
			header.add(right, BorderLayout.EAST);
			add(header, BorderLayout.NORTH);
		}
		else
		{
			walk.add(canvas, BorderLayout.CENTER);
			JPanel side = new JPanel(new BorderLayout());
			side.setPreferredSize(new Dimension(450, 100));
			side.setBorder(BorderFactory.createMatteBorder(0, 1, 0, 0, Theme.LINE));
			side.add(code, BorderLayout.CENTER);
			vars.setPreferredSize(new Dimension(450, 220));
			side.add(vars, BorderLayout.SOUTH);
			walk.add(side, BorderLayout.EAST);
		}
		center.add(walk, "walk");
		center.add(race, "race");
		center.add(new Gate(), "gate");
		add(center, BorderLayout.CENTER);
		controls = controlBar();
		add(controls, BorderLayout.SOUTH);

		code.setCode(p.solution, !full);
		canvas.onChange = this::sync;
		canvas.onAnswer = this::answered;
		canvas.onFinish = this::finished;

		if (gate != null)
		{
			cards.show(center, "gate");
			controls.setVisible(false);
		}
	}

	/** The Walkthrough / Speed race toggle, for a screen that puts it in its own top bar. */
	JComponent tabs()
	{
		JPanel t = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
		t.setOpaque(false);
		t.add(walkTab);
		t.add(raceTab);
		return t;
	}

	/** Shown (again): starts the first time, unless the gate is up. */
	void activate()
	{
		if (gate == null && !started && !onRace)
		{
			start();
		}
	}

	void pause()
	{
		canvas.pause();
		race.stop();
	}

	boolean typing()
	{
		return input.isFocusOwner();
	}

	void leaveInput()
	{
		focusScreen();
	}

	// keys
	void togglePlay()
	{
		if (gate != null)
		{
			return;
		}
		if (onRace)
		{
			race.restart();
			return;
		}
		if (!started)
		{
			start();
			return;
		}
		canvas.toggle();
	}

	void next()
	{
		canvas.next();
	}

	void prev()
	{
		canvas.prev();
	}

	void first()
	{
		canvas.first();
	}

	void last()
	{
		canvas.last();
	}

	void answer(int k)
	{
		canvas.answer(k);
	}

	void toggleRace()
	{
		showRace(!onRace);
	}

	void enter()
	{
		if (gate != null)
		{
			openGate();
			return;
		}
		if (canvas.asking())
		{
			canvas.next();
			return;
		}
		togglePlay();
	}

	private void openGate()
	{
		gate = null;
		if (charge != null)
		{
			charge.run();
		}
		controls.setVisible(true);
		start();
	}

	private void start()
	{
		started = true;
		cards.show(center, "walk");
		choose(0);
		focusScreen();
	}

	private void focusScreen()
	{
		SwingUtilities.invokeLater(() -> {
			Component s = SwingUtilities.getAncestorOfClass(Screen.class, this);
			if (s != null)
			{
				s.requestFocusInWindow();
			}
		});
	}

	// ------------------------------------------------------------------ layout

	private JPanel controlBar()
	{
		JPanel south = new JPanel(new BorderLayout());
		south.setBackground(Theme.BG2);
		south.setBorder(BorderFactory.createCompoundBorder(BorderFactory.createMatteBorder(1, 0, 0, 0, Theme.LINE),
				BorderFactory.createEmptyBorder(compact ? 4 : 6, compact ? 8 : 14, compact ? 6 : 10, compact ? 8 : 14)));
		scrub.setPreferredSize(new Dimension(100, 22));
		south.add(scrub, BorderLayout.NORTH);
		JPanel play = new JPanel(new FlowLayout(FlowLayout.LEFT, compact ? 4 : 6, compact ? 2 : 4));
		play.setOpaque(false);
		int w = compact ? 40 : 44;
		play.add(small("⏮", "First step (Home)", e -> canvas.first(), w));
		play.add(small("◀", "Step back (←)", e -> canvas.prev(), w));
		playB = small("▶  Play", "Play / pause (Space)", e -> togglePlay(), 96);
		playB.setBase(Theme.ACCENT.darker());
		play.add(playB);
		play.add(small("▶|", "Next step (→)", e -> canvas.next(), w));
		play.add(small("⏭", "Last step (End)", e -> canvas.last(), w));
		stepLabel.setPreferredSize(new Dimension(compact ? 104 : 110, 30));
		stepLabel.setHorizontalAlignment(JLabel.CENTER);
		play.add(Box.createHorizontalStrut(compact ? 2 : 6));
		play.add(stepLabel);
		play.add(small("−", "Slower (-)", e -> speed(-1), 36));
		speedLabel.setPreferredSize(new Dimension(40, 30));
		speedLabel.setHorizontalAlignment(JLabel.CENTER);
		play.add(speedLabel);
		play.add(small("+", "Faster (=)", e -> speed(1), 36));

		JPanel ins = new JPanel(new FlowLayout(compact ? FlowLayout.LEFT : FlowLayout.RIGHT, compact ? 4 : 6, compact ? 2 : 4));
		ins.setOpaque(false);
		if (full)
		{
			for (int i = 0; i < p.examples.size() && i < 3; i++)
			{
				addInput(compact ? "Ex " + (i + 1) : "Example " + (i + 1), p.examples.get(i).args);
			}
		}
		if (!p.preview.isEmpty())
		{
			addInput(full ? "Extra" : "Preview input", p.preview);
		}
		if (inputTexts.isEmpty() && !p.examples.isEmpty())
		{
			addInput(compact ? "Ex 1" : "Example 1", p.examples.get(0).args);
		}
		for (GameButton b : inputButtons)
		{
			ins.add(b);
		}
		JPanel mine = new JPanel(new BorderLayout(compact ? 4 : 6, 0));
		mine.setOpaque(false);
		if (full)
		{
			input.setFont(Theme.mono(13));
			input.setBackground(Theme.EDITOR);
			input.setForeground(Theme.TEXT);
			input.setCaretColor(Theme.TEXT);
			input.setBorder(BorderFactory.createCompoundBorder(BorderFactory.createLineBorder(Theme.LINE), BorderFactory.createEmptyBorder(4, 8, 4, 8)));
			input.setPreferredSize(new Dimension(compact ? 120 : 230, 34));
			input.setToolTipText("Your own input, same format as the examples (then Enter)");
			input.addActionListener(e -> runCustom());
			mine.add(input, BorderLayout.CENTER);
			mine.add(small("Run mine", "Watch it on your input", e -> runCustom(), 86), BorderLayout.EAST);
			mine.setBorder(BorderFactory.createEmptyBorder(compact ? 2 : 4, 0, compact ? 2 : 4, 0));
		}
		if (compact)
		{
			JPanel rows = new JPanel();
			rows.setOpaque(false);
			rows.setLayout(new javax.swing.BoxLayout(rows, javax.swing.BoxLayout.Y_AXIS));
			play.setAlignmentX(LEFT_ALIGNMENT);
			rows.add(play);
			JPanel row2 = new JPanel(new BorderLayout(4, 0));
			row2.setOpaque(false);
			row2.add(ins, BorderLayout.WEST);
			row2.add(mine, BorderLayout.CENTER);
			row2.setAlignmentX(LEFT_ALIGNMENT);
			rows.add(row2);
			south.add(rows, BorderLayout.CENTER);
		}
		else
		{
			JPanel row = new JPanel(new BorderLayout(10, 0));
			row.setOpaque(false);
			row.add(play, BorderLayout.WEST);
			JPanel right = new JPanel(new BorderLayout(6, 0));
			right.setOpaque(false);
			right.add(ins, BorderLayout.CENTER);
			if (full)
			{
				mine.setPreferredSize(new Dimension(322, 42));
				right.add(mine, BorderLayout.EAST);
			}
			row.add(right, BorderLayout.EAST);
			south.add(row, BorderLayout.CENTER);
		}
		inputNote.setBorder(BorderFactory.createEmptyBorder(0, 4, 0, 0));
		south.add(inputNote, BorderLayout.SOUTH);
		return south;
	}

	private void addInput(String label, String text)
	{
		final int k = inputTexts.size();
		inputTexts.add(text);
		GameButton b = small(label, text, e -> choose(k), label.length() > 9 ? 112 : 92);
		inputButtons.add(b);
	}

	private GameButton small(String text, String tip, java.awt.event.ActionListener a, int w)
	{
		GameButton b = new GameButton(text, Theme.CARD2, a);
		b.setFont(Theme.font(13, true));
		b.setPreferredSize(new Dimension(w, 34));
		b.setToolTipText(tip);
		b.setFocusable(false);
		return b;
	}

	// ------------------------------------------------------------------ running

	private void choose(int k)
	{
		if (k < 0 || k >= inputTexts.size())
		{
			canvas.load(null, "No input to show.");
			return;
		}
		chosen = k;
		customRun = false;
		for (int i = 0; i < inputButtons.size(); i++)
		{
			inputButtons.get(i).setBase(i == k ? Theme.BLUE : Theme.CARD2);
		}
		if (full)
		{
			input.setText(inputTexts.get(k));
			input.setCaretPosition(0);
		}
		run(inputTexts.get(k), false);
	}

	private void runCustom()
	{
		String s = input.getText().trim();
		if (s.isEmpty())
		{
			inputNote.setText("Type an input first, like the examples: " + Viz.clip(inputTexts.isEmpty() ? "" : inputTexts.get(0), 60));
			return;
		}
		chosen = -1;
		customRun = true;
		for (GameButton b : inputButtons)
		{
			b.setBase(Theme.CARD2);
		}
		focusScreen();
		run(s, true);
	}

	/** Runs the tracer for this input and loads the frames. */
	private void run(String text, boolean custom)
	{
		WatchScreen.Result r = WatchScreen.trace(p, text, custom);
		inputNote.setText(r.note);
		inputNote.setForeground(r.error ? Theme.BAD : Theme.MUTED);
		canvas.load(r.frames, r.message);
		if (r.frames != null && !r.frames.isEmpty())
		{
			canvas.play();
		}
	}

	// ------------------------------------------------------------------ events

	void speedStep(int d)
	{
		speed(d);
	}

	private void speed(int d)
	{
		speedIdx = Math.max(0, Math.min(SPEEDS.length - 1, speedIdx + d));
		canvas.setSpeed(SPEEDS[speedIdx]);
		double s = SPEEDS[speedIdx];
		speedLabel.setText((s == Math.floor(s) ? String.valueOf((int) s) : String.valueOf(s)) + "×");
	}

	private void showRace(boolean on)
	{
		if (gate != null || (on && !race.available()))
		{
			return;
		}
		if (!started && !on)
		{
			start();
		}
		onRace = on;
		walkTab.setBase(on ? Theme.CARD2 : Theme.BLUE);
		raceTab.setBase(on ? Theme.BLUE : Theme.CARD2);
		cards.show(center, on ? "race" : "walk");
		controls.setVisible(!on);
		if (header != null)
		{
			header.revalidate();
		}
		if (on)
		{
			canvas.pause();
			race.restart();
		}
		else
		{
			race.stop();
		}
		revalidate();
	}

	private void sync()
	{
		Trace.Frame f = canvas.frame();
		int n = canvas.frames().size();
		stepLabel.setText(n == 0 ? "" : "Step " + (canvas.index() + 1) + " / " + n);
		playB.setText(canvas.playing() ? "❚❚  Pause" : canvas.index() >= n - 1 && n > 0 ? "↻  Replay" : "▶  Play");
		if (f != null)
		{
			code.setLine(f.line);
			vars.setVars(f.vars);
		}
		else
		{
			vars.setVars(null);
		}
		scrub.repaint();
	}

	private void answered(boolean right)
	{
		Sound.play(right ? "correct" : "wrong");
		Rewards.Award a = app.rewards().predict(right);
		app.award(a, canvas);
	}

	private void finished()
	{
		if (finishedOnce || customRun)
		{
			return;
		}
		finishedOnce = true;
		app.progress().watchedWalkthrough(p.key);
		Rewards.Award a = app.rewards().watched(p.key);
		if (a != null)
		{
			app.award(a, canvas);
		}
	}

	// ------------------------------------------------------------------ bits

	/** Thin progress track: click to jump; purple dots mark predict questions. */
	private final class Scrubber extends JComponent {
		private static final long serialVersionUID = 1L;

		Scrubber()
		{
			addMouseListener(new MouseAdapter() {
				@Override
				public void mousePressed(MouseEvent e)
				{
					int n = canvas.frames().size();
					if (n < 2)
					{
						return;
					}
					int k = (int) Math.round((e.getX() - 8) / (double) (getWidth() - 16) * (n - 1));
					jump(k);
				}
			});
		}

		private void jump(int k)
		{
			canvas.pause();
			int cur = canvas.index();
			if (k > cur)
			{
				canvas.last();
				for (int i = canvas.frames().size() - 1; i > k; i--)
				{
					canvas.prev();
				}
			}
			else
			{
				for (int i = cur; i > k; i--)
				{
					canvas.prev();
				}
			}
		}

		@Override
		protected void paintComponent(Graphics g0)
		{
			Graphics2D g = Theme.smooth(g0.create());
			int n = canvas.frames().size();
			int w = getWidth() - 16;
			g.setColor(Theme.CARD);
			g.fillRoundRect(8, 8, w, 6, 6, 6);
			if (n > 1)
			{
				double frac = canvas.index() / (double) (n - 1);
				g.setColor(Theme.ACCENT);
				g.fillRoundRect(8, 8, (int) (w * frac), 6, 6, 6);
				for (int i = 0; i < n; i++)
				{
					if (canvas.frames().get(i).ask != null)
					{
						int x = 8 + (int) (w * i / (double) (n - 1));
						g.setColor(Theme.PURPLE);
						g.fillOval(x - 5, 6, 10, 10);
					}
				}
				g.setColor(Theme.TEXT);
				g.fillOval(8 + (int) (w * frac) - 6, 5, 12, 12);
			}
			g.dispose();
		}
	}

	/** Shown before a preview (counts as a hint) or a recall-mode walkthrough (ends the clean recall). */
	private final class Gate extends JComponent {
		private static final long serialVersionUID = 1L;

		Gate()
		{
			setLayout(new java.awt.GridBagLayout());
			JPanel card = new JPanel();
			card.setOpaque(false);
			card.setLayout(new javax.swing.BoxLayout(card, javax.swing.BoxLayout.Y_AXIS));
			boolean recall = "recall".equals(gate);
			JLabel h = Ui.label(recall ? "Watch during a recall?" : "Watch a preview", Theme.font(compact ? 24 : 28, true), Theme.TEXT);
			h.setAlignmentX(LEFT_ALIGNMENT);
			card.add(h);
			card.add(Box.createVerticalStrut(12));
			String body = recall
					? "You're in recall mode. Watching the full walkthrough now means this attempt won't count as a clean recall, so no level-up today. Try the code first if you can."
					: "The preview shows how the solution moves through a different input than the examples. The code stays hidden, but the highlight still shows which line is running. Watching counts as one hint (no +25% no-hint bonus on this solve).";
			javax.swing.JTextArea t = Ui.wrap(body, Theme.font(16, false), Theme.MUTED);
			t.setAlignmentX(LEFT_ALIGNMENT);
			int tw = compact ? 440 : 620;
			t.setMaximumSize(new Dimension(tw, 260));
			t.setPreferredSize(new Dimension(tw, compact ? 150 : 96));
			card.add(t);
			card.add(Box.createVerticalStrut(18));
			JPanel b = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
			b.setOpaque(false);
			b.setAlignmentX(LEFT_ALIGNMENT);
			GameButton go = new GameButton(recall ? "Watch anyway  (Enter)" : "Watch the preview  (Enter)", Theme.ACCENT.darker(), e -> openGate());
			go.setPreferredSize(new Dimension(compact ? 220 : 250, 46));
			GameButton no = new GameButton(compact ? "Not now" : "Back  (Esc)", Theme.GRAY, e -> back.run());
			no.setPreferredSize(new Dimension(140, 46));
			b.add(go);
			b.add(Box.createHorizontalStrut(12));
			b.add(no);
			card.add(b);
			add(card);
		}

		@Override
		protected void paintComponent(Graphics g)
		{
			g.setColor(Theme.BG);
			g.fillRect(0, 0, getWidth(), getHeight());
		}
	}

	// test hooks
	AnimCanvas canvas()
	{
		return canvas;
	}

	boolean gated()
	{
		return gate != null;
	}

	boolean started()
	{
		return started;
	}

	boolean isFull()
	{
		return full;
	}

	boolean onRace()
	{
		return onRace;
	}

	void open()
	{
		openGate();
	}

	void race(boolean on)
	{
		showRace(on);
	}

	void runInput(String s)
	{
		input.setText(s);
		runCustom();
	}

	String note()
	{
		return inputNote.getText();
	}
}
