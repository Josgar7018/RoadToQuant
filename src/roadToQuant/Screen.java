package roadToQuant;

import java.awt.BorderLayout;
import java.awt.event.ActionEvent;
import java.awt.event.KeyEvent;

import javax.swing.AbstractAction;
import javax.swing.JComponent;
import javax.swing.JPanel;
import javax.swing.KeyStroke;

/** Base class for every screen: enter/leave hooks, a clock tick, and window-wide shortcuts. */
abstract class Screen extends JPanel {

	private static final long serialVersionUID = 1L;

	protected final App app;
	protected final Progress progress;

	Screen(App app)
	{
		super(new BorderLayout());
		this.app = app;
		this.progress = app.progress();
		setBackground(Theme.BG);
		key(KeyStroke.getKeyStroke(KeyEvent.VK_F2, 0), "sound", app::toggleSound);
		key(KeyStroke.getKeyStroke(KeyEvent.VK_F3, 0), "music", app::toggleMusic);
	}

	/** "arcade" (menus, Blitz, drill) or "space" (while coding). */
	String musicMood()
	{
		return "arcade";
	}

	/** Screens with a HUD update it here after XP changes. */
	void refreshHud()
	{
	}

	/** Called after the screen is shown. */
	void enter()
	{
	}

	/** Called before another screen replaces this one. */
	void leave()
	{
	}

	/** Every 250 ms. */
	void tick(long now, long lastInput, boolean focused)
	{
	}

	/**
	 * What the active time on this screen counts as on the study clock: "math", "coding", or null (menus).
	 * The coding problem screen keeps its own clock (it pauses when you go idle or solve), so it says null here.
	 */
	String studyKind()
	{
		return null;
	}

	/**
	 * On calculus screens, the skill or topic id (calc.rules.chain) whose formulas F1 should open the formula sheet
	 * at, or "calc" for the section in general. Null everywhere else: there F1 opens the Java cheat sheet.
	 */
	String formulaSpot()
	{
		return null;
	}

	/** A shortcut that works anywhere in the window while this screen is showing. */
	protected void key(KeyStroke ks, String name, Runnable r)
	{
		getInputMap(JComponent.WHEN_IN_FOCUSED_WINDOW).put(ks, name);
		getActionMap().put(name, new AbstractAction() {
			private static final long serialVersionUID = 1L;

			@Override
			public void actionPerformed(ActionEvent e)
			{
				r.run();
			}
		});
	}

	/** Cmd on a Mac, Ctrl elsewhere. */
	static int cmd()
	{
		return java.awt.Toolkit.getDefaultToolkit().getMenuShortcutKeyMaskEx();
	}

	static String cmdName()
	{
		return System.getProperty("os.name", "").toLowerCase().contains("mac") ? "Cmd" : "Ctrl";
	}
}
