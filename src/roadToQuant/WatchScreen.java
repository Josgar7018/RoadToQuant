package roadToQuant;

import java.awt.BorderLayout;
import java.awt.CardLayout;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.event.KeyEvent;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.ArrayList;
import java.util.List;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTextField;
import javax.swing.KeyStroke;
import javax.swing.SwingUtilities;

/**
 * Watch a problem's solution work: a step-by-step animation of the data, the solution line that does it, the
 * live variables, pause-and-predict questions, your own inputs, and a brute force vs optimal speed race.
 */
final class WatchScreen extends Screen {

	private static final long serialVersionUID = 1L;

	@Override
	String studyKind()
	{
		return "coding";
	}
	static final int MAX_WEIGHT = 60;
	/** Per problem: which numeric argument is capped for custom inputs, and its cap (they set the size of the picture). */
	private static final java.util.Map<String, int[][]> LIMITS = new java.util.HashMap<>();

	static
	{
		LIMITS.put("climbing-stairs", new int[][] { { 0, 45 } });
		LIMITS.put("coin-change", new int[][] { { 1, 150 } });
		LIMITS.put("unique-paths", new int[][] { { 0, 12 }, { 1, 12 } });
		LIMITS.put("counting-bits", new int[][] { { 0, 64 } });
	}

	private final Problem p;
	private final boolean full;
	private final Screen back;
	private final WatchPanel panel;

	/**
	 * @param full   the whole walkthrough with code; otherwise a preview on a different input with the code hidden
	 * @param gate   null, "preview" or "recall": ask before starting, then run charge
	 */
	WatchScreen(App app, Problem p, boolean full, String gate, Screen back, Runnable charge)
	{
		super(app);
		this.p = p;
		this.full = full;
		this.back = back;
		panel = new WatchPanel(app, p, full, gate, this::goBack, charge, false, null);
		setBackground(Theme.BG);
		add(topBar(), BorderLayout.NORTH);
		add(panel, BorderLayout.CENTER);

		key(KeyStroke.getKeyStroke(KeyEvent.VK_ESCAPE, 0), "back", this::goBack);
		key(KeyStroke.getKeyStroke(KeyEvent.VK_SPACE, 0), "play", () -> unlessTyping(panel::togglePlay));
		key(KeyStroke.getKeyStroke(KeyEvent.VK_RIGHT, 0), "next", () -> unlessTyping(panel::next));
		key(KeyStroke.getKeyStroke(KeyEvent.VK_LEFT, 0), "prev", () -> unlessTyping(panel::prev));
		key(KeyStroke.getKeyStroke(KeyEvent.VK_HOME, 0), "first", () -> unlessTyping(panel::first));
		key(KeyStroke.getKeyStroke(KeyEvent.VK_END, 0), "last", () -> unlessTyping(panel::last));
		key(KeyStroke.getKeyStroke(KeyEvent.VK_ENTER, 0), "enter", () -> unlessTyping(panel::enter));
		key(KeyStroke.getKeyStroke(KeyEvent.VK_MINUS, 0), "slower", () -> unlessTyping(() -> panel.speedStep(-1)));
		key(KeyStroke.getKeyStroke(KeyEvent.VK_EQUALS, 0), "faster", () -> unlessTyping(() -> panel.speedStep(1)));
		key(KeyStroke.getKeyStroke(KeyEvent.VK_R, 0), "race", () -> unlessTyping(panel::toggleRace));
		for (int i = 0; i < 4; i++)
		{
			final int k = i;
			key(KeyStroke.getKeyStroke(KeyEvent.VK_1 + i, 0), "ans" + i, () -> unlessTyping(() -> panel.answer(k)));
		}
		panel.activate();
	}

	private void unlessTyping(Runnable r)
	{
		if (panel.typing())
		{
			return;
		}
		r.run();
	}

	private void goBack()
	{
		if (panel.typing())
		{
			panel.leaveInput();
			return;
		}
		panel.pause();
		if (back != null)
		{
			app.show(back);
		}
		else
		{
			app.showList();
		}
	}

	@Override
	String musicMood()
	{
		return "space";
	}

	@Override
	void leave()
	{
		panel.pause();
	}

	private JPanel topBar()
	{
		JPanel bar = new JPanel(new BorderLayout(12, 0));
		bar.setBackground(Theme.BG);
		bar.setBorder(BorderFactory.createEmptyBorder(8, 14, 8, 14));
		GameButton backB = new GameButton("◀  Problem", Theme.GRAY, e -> goBack());
		backB.setPreferredSize(new Dimension(118, 38));
		backB.setToolTipText("Back to the problem (Esc)");
		JPanel left = new JPanel(new BorderLayout(12, 0));
		left.setOpaque(false);
		JPanel bw = new JPanel(new java.awt.GridBagLayout());
		bw.setOpaque(false);
		bw.add(backB);
		left.add(bw, BorderLayout.WEST);
		JLabel title = Ui.label("Watch  ·  " + p.header(), Theme.font(20, true), Theme.TEXT);
		title.setToolTipText(p.header());
		title.setMinimumSize(new Dimension(60, 30));
		left.add(title, BorderLayout.CENTER);
		JPanel chip = new JPanel(new java.awt.GridBagLayout());
		chip.setOpaque(false);
		chip.add(new Ui.Chip(full ? "Full walkthrough" : "Preview: code hidden", full ? Theme.ACCENT : Theme.WARN, false));
		left.add(chip, BorderLayout.EAST);
		bar.add(left, BorderLayout.CENTER);
		JPanel right = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
		right.setOpaque(false);
		right.add(panel.tabs());
		right.add(Box.createHorizontalStrut(6));
		right.add(new Hud(app.rewards()));
		bar.add(right, BorderLayout.EAST);
		return bar;
	}

	static final class Result {
		List<Trace.Frame> frames;
		String message = "";
		String note = "";
		boolean error;
		Object answer;
		Trace trace;
	}

	/** Records a walkthrough. Shared with the tests. */
	static Result trace(Problem p, String text, boolean custom)
	{
		Result r = new Result();
		Tracer tr = Tracers.get(p.key);
		if (tr == null)
		{
			r.message = "No walkthrough for this problem yet.";
			return r;
		}
		Trace.Args args;
		try
		{
			args = new Trace.Args(text);
		}
		catch (RuntimeException e)
		{
			r.error = true;
			r.note = "Couldn't read that input. Use the same format as the examples.";
			r.message = r.note;
			return r;
		}
		if (custom && args.weight() > MAX_WEIGHT)
		{
			r.error = true;
			r.note = "That input is too big to animate. Keep it under " + MAX_WEIGHT + " numbers or letters.";
			r.message = r.note;
			return r;
		}
		if (custom && LIMITS.containsKey(p.key))
		{
			for (int[] lim : LIMITS.get(p.key))
			{
				Object o = lim[0] < args.size() ? args.get(lim[0]) : null;
				if (o instanceof Number && ((Number) o).longValue() > lim[1])
				{
					r.error = true;
					r.note = "To keep the animation watchable, input " + (lim[0] + 1) + " can be at most " + lim[1] + " here.";
					r.message = r.note;
					return r;
				}
			}
		}
		Trace t = new Trace(p.solution);
		r.trace = t;
		try
		{
			t.result = tr.run(t, args);
			if (!t.frames.isEmpty())
			{
				t.frames.get(t.frames.size() - 1).done = true;
			}
			r.answer = t.result;
		}
		catch (Trace.Stop stop)
		{
			if (!t.frames.isEmpty())
			{
				Trace.Frame last = t.frames.get(t.frames.size() - 1);
				Trace.Frame f = new Trace.Frame();
				f.parts.addAll(last.parts);
				f.vars.putAll(last.vars);
				f.line = last.line;
				f.caption = "Stopped after " + Trace.CAP + " steps so the animation stays watchable. Try a smaller input.";
				t.frames.add(f);
			}
			r.note = "Long input: the walkthrough stops after " + Trace.CAP + " steps.";
		}
		catch (IllegalArgumentException e)
		{
			r.error = true;
			r.note = e.getMessage() == null ? "That input doesn't fit this problem." : e.getMessage();
			r.message = r.note;
			return r;
		}
		catch (RuntimeException | StackOverflowError e)
		{
			r.error = true;
			r.note = "That input breaks this problem's rules (check the Constraints in the Problem tab).";
			r.message = r.note;
			return r;
		}
		t.pickAsks();
		r.frames = t.frames;
		if (r.note.isEmpty() && custom)
		{
			r.note = "Your input: " + Viz.clip(text, 80);
		}
		return r;
	}

	// test hooks
	AnimCanvas canvas()
	{
		return panel.canvas();
	}

	boolean gated()
	{
		return panel.gated();
	}

	void open()
	{
		panel.open();
	}

	void race(boolean on)
	{
		panel.race(on);
	}

	void runInput(String s)
	{
		panel.runInput(s);
	}

	String note()
	{
		return panel.note();
	}
}
