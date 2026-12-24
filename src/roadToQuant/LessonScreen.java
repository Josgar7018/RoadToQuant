package roadToQuant;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Rectangle;
import java.awt.event.KeyEvent;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JComponent;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.KeyStroke;
import javax.swing.SwingUtilities;

/**
 * A lesson you click through. Math: the idea, why it works, the method, a worked example one step at a time, the
 * traps, then your turn. Coding: the idea and when to reach for it, why it's fast, a template walked through line by
 * line, the traps, then the problems that use it.
 */
final class LessonScreen extends Screen {

	private static final long serialVersionUID = 1L;

	@Override
	String formulaSpot()
	{
		return skill != null && skill.id.startsWith("calc.") ? skill.id : null;
	}

	@Override
	String studyKind()
	{
		return category != null ? "coding" : "math";
	}

	private final Lessons.Lesson lesson;
	private final Course.Skill skill;
	private final String category;
	private final Runnable back;
	private final Runnable resume;
	private final List<String> pages = new ArrayList<>();
	private int page;
	private int sub;
	private Quiz.Task example;
	private final Mastery mastery;
	private final JPanel card = new JPanel();
	private final JPanel content = new JPanel();
	private final PageBar bar = new PageBar();
	private JScrollPane scroll;
	// read aloud
	private final Narrator narrator = new Narrator();
	private final NarrationPack pack;
	private GameButton readB;
	private final java.util.Set<String> saidOnPage = new java.util.HashSet<>();
	private int readPage = -1;
	private int readSub = -1;
	// the picture on the idea page (null when this lesson has none)
	private final Art art;
	private ArtView artView;
	private int shownPage = -1;
	private int shownSub = -1;
	private final GameButton prevB;
	private final GameButton nextB;
	private final GameButton otherB;
	private final GameButton skipB;
	private CodeView code;

	/**
	 * @param skill    the math skill (null for a coding lesson)
	 * @param category the coding pattern (null for a math lesson; "java" for the Java toolkit)
	 * @param back     Esc / the back button
	 * @param resume   when the lesson was opened from a problem in progress: go back to it (else null)
	 */
	LessonScreen(App app, Lessons.Lesson lesson, Course.Skill skill, String category, Runnable back, Runnable resume)
	{
		super(app);
		this.lesson = lesson;
		this.skill = skill;
		this.category = category;
		this.back = back;
		this.resume = resume;
		this.mastery = app.mastery();
		this.pack = NarrationPack.forLesson(lesson.id);
		this.art = LessonArt.of(lesson.id);
		if (lesson.coding())
		{
			pages.add("idea");
			if (!lesson.why.isEmpty() || !lesson.complexity.isEmpty())
			{
				pages.add("why");
			}
			if (!lesson.template.isEmpty())
			{
				pages.add("template");
			}
			if (!lesson.mistakes.isEmpty())
			{
				pages.add("mistakes");
			}
			pages.add("problems");
		}
		else
		{
			pages.add("idea");
			if (!lesson.why.isEmpty())
			{
				pages.add("why");
			}
			if (!lesson.steps.isEmpty())
			{
				pages.add("method");
			}
			pages.add("example");
			if (!lesson.mistakes.isEmpty())
			{
				pages.add("mistakes");
			}
			pages.add("turn");
			example = skill.make(new Random(lesson.id.hashCode() * 31L + 7));
		}

		add(top(), BorderLayout.NORTH);
		content.setLayout(new BoxLayout(content, BoxLayout.Y_AXIS));
		content.setBackground(Theme.BG);
		content.setBorder(BorderFactory.createEmptyBorder(16, 28, 24, 28));
		card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
		card.setOpaque(false);
		content.add(left(bar));
		content.add(Box.createVerticalStrut(14));
		content.add(left(card));
		content.add(Box.createVerticalStrut(18));
		JPanel nav = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
		nav.setOpaque(false);
		prevB = new GameButton("◀  Back", Theme.GRAY, e -> prev());
		prevB.setPreferredSize(new Dimension(120, 42));
		nextB = new GameButton("Next  ▶   (Enter)", Theme.ACCENT.darker(), e -> next());
		nextB.setPreferredSize(new Dimension(230, 42));
		otherB = new GameButton("Another example  (N)", Theme.CARD2, e -> anotherExample());
		otherB.setPreferredSize(new Dimension(210, 42));
		skipB = new GameButton(lesson.coding() ? "Skip to the problems  (S)" : "Skip to practice  (S)", Theme.CARD2, e -> skip());
		skipB.setPreferredSize(new Dimension(230, 42));
		for (GameButton b : new GameButton[] { prevB, nextB, otherB, skipB })
		{
			b.setFocusable(false);
			nav.add(b);
			nav.add(Box.createHorizontalStrut(10));
		}
		content.add(left(nav));
		content.add(Box.createVerticalGlue());
		JPanel holder = new JPanel(new BorderLayout()) {
			private static final long serialVersionUID = 1L;

			@Override
			public Dimension getPreferredSize()
			{
				Dimension d = super.getPreferredSize();
				return new Dimension(Math.min(d.width, 960), d.height);
			}
		};
		holder.setBackground(Theme.BG);
		holder.add(content, BorderLayout.CENTER);
		scroll = Theme.scroll(holder, Theme.BG);
		add(scroll, BorderLayout.CENTER);

		key(KeyStroke.getKeyStroke(KeyEvent.VK_ENTER, 0), "next", this::next);
		key(KeyStroke.getKeyStroke(KeyEvent.VK_RIGHT, 0), "right", this::next);
		key(KeyStroke.getKeyStroke(KeyEvent.VK_SPACE, 0), "space", this::next);
		key(KeyStroke.getKeyStroke(KeyEvent.VK_LEFT, 0), "left", this::prev);
		key(KeyStroke.getKeyStroke(KeyEvent.VK_BACK_SPACE, 0), "bs", this::prev);
		key(KeyStroke.getKeyStroke(KeyEvent.VK_ESCAPE, 0), "back", this::leaveLesson);
		key(KeyStroke.getKeyStroke(KeyEvent.VK_N, 0), "another", this::anotherExample);
		key(KeyStroke.getKeyStroke(KeyEvent.VK_R, 0), "read", this::toggleRead);
		key(KeyStroke.getKeyStroke(KeyEvent.VK_S, 0), "skip", this::skip);
		key(KeyStroke.getKeyStroke(KeyEvent.VK_P, 0), "practice", () -> {
			if (onLastPage())
			{
				practiceSet();
			}
		});
		render();
	}

	@Override
	String musicMood()
	{
		return "space";
	}

	@Override
	void refreshHud()
	{
		repaint();
	}

	private static JComponent left(JComponent c)
	{
		c.setAlignmentX(LEFT_ALIGNMENT);
		return c;
	}

	private JPanel top()
	{
		JPanel top = new JPanel(new BorderLayout(14, 0));
		top.setBackground(Theme.BG);
		top.setBorder(BorderFactory.createEmptyBorder(10, 16, 8, 16));
		JPanel lt = new JPanel(new FlowLayout(FlowLayout.LEFT, 12, 0));
		lt.setOpaque(false);
		GameButton b = new GameButton(resume != null ? "◀  Problem" : "◀  Map", Theme.GRAY, e -> leaveLesson());
		b.setPreferredSize(new Dimension(110, 38));
		b.setFocusable(false);
		lt.add(b);
		JPanel names = new JPanel();
		names.setOpaque(false);
		names.setLayout(new BoxLayout(names, BoxLayout.Y_AXIS));
		names.add(Ui.label("Lesson  ·  " + title(), Theme.font(20, true), Theme.TEXT));
		String sub = lesson.coding() ? (Lessons.JAVA.equals(lesson.id) ? "Coding  ·  the Java you need for interviews" : "Coding  ·  pattern")
				: skill.topic.section.name + "  ·  " + skill.topic.name;
		names.add(Ui.label(sub, Theme.font(13, false), Theme.MUTED));
		lt.add(names);
		top.add(lt, BorderLayout.WEST);

		JPanel rt = new JPanel(new FlowLayout(FlowLayout.RIGHT, 12, 0));
		rt.setOpaque(false);
		readB = new GameButton("", Theme.CARD2, e -> toggleRead());
		readB.setFocusable(false);
		readB.setToolTipText("Reads the lesson out loud and highlights each word as it's said (R). Click any paragraph to read from there.");
		readB.setPreferredSize(new Dimension(178, 38));
		rt.add(readB);
		rt.add(new Hud(app.rewards()));
		narrator.onState(this::updateReadButton);
		updateReadButton();
		top.add(rt, BorderLayout.EAST);
		return top;
	}

	String title()
	{
		if (!lesson.title.isEmpty())
		{
			return lesson.title;
		}
		if (skill != null)
		{
			return skill.name;
		}
		return category == null ? lesson.id.substring(7) : category;
	}

	private static String pageName(String kind)
	{
		switch (kind)
		{
		case "idea":
			return "The idea";
		case "why":
			return "Why it works";
		case "method":
			return "The method";
		case "example":
			return "Worked example";
		case "template":
			return "The template";
		case "mistakes":
			return "Watch out";
		case "turn":
			return "Your turn";
		default:
			return "The problems";
		}
	}

	// ------------------------------------------------------------------ navigation

	/** How many reveal steps the current page has (0 = a plain page). */
	private int subSteps()
	{
		String kind = pages.get(page);
		if (kind.equals("idea") && art != null)
		{
			return art.beats() - 1;
		}
		if (kind.equals("example"))
		{
			if (!lesson.example.isEmpty())
			{
				return lesson.example.size() - 1;
			}
			return example.blanks.size() + (example.solution == null || example.solution.isEmpty() ? 0 : 1);
		}
		if (kind.equals("template"))
		{
			return Math.max(0, lesson.walkText.size() - 1);
		}
		return 0;
	}

	void next()
	{
		if (sub < subSteps())
		{
			sub++;
			Sound.play("click");
			render();
			return;
		}
		if (page < pages.size() - 1)
		{
			page++;
			sub = 0;
			Sound.play("click");
			if (onLastPage())
			{
				finished();
			}
			render();
			return;
		}
		// Enter on the last page: the main action
		if (resume != null)
		{
			resume.run();
		}
		else if (lesson.coding())
		{
			openFirstProblem();
		}
		else
		{
			tryOne();
		}
	}

	void prev()
	{
		if (sub > 0)
		{
			sub--;
			render();
			return;
		}
		if (page > 0)
		{
			page--;
			sub = pages.get(page).equals("example") || pages.get(page).equals("template") || pages.get(page).equals("idea") ? subSteps() : 0;
			render();
		}
	}

	void jump(int p)
	{
		page = Math.max(0, Math.min(pages.size() - 1, p));
		sub = 0;
		if (onLastPage())
		{
			finished();
		}
		render();
	}

	boolean onLastPage()
	{
		return page == pages.size() - 1;
	}

	private void anotherExample()
	{
		if (!pages.get(page).equals("example") || !lesson.example.isEmpty())
		{
			return;
		}
		example = skill.make(new Random());
		sub = 0;
		Sound.play("click");
		render();
	}

	private void skip()
	{
		finished();
		if (lesson.coding() && resume == null)
		{
			page = pages.size() - 1;
			sub = 0;
			render();
		}
		else if (resume != null)
		{
			resume.run();
		}
		else
		{
			practiceSet();
		}
	}

	@Override
	void leave()
	{
		narrator.stop();
	}

	// ------------------------------------------------------------------ read aloud

	/** Saved setting for reading lessons aloud. Off until you turn it on with R or the button (remembered). */
	static final String READ_ALOUD = "readAloud";

	boolean readAloud()
	{
		return progress.layout(READ_ALOUD, 0) == 1;
	}

	void toggleRead()
	{
		boolean on = !readAloud();
		progress.setLayout(READ_ALOUD, on ? 1 : 0);
		for (MathView v : narratable())
		{
			v.setCursor(on ? Cursor.getPredefinedCursor(Cursor.HAND_CURSOR) : Cursor.getDefaultCursor());
		}
		if (on)
		{
			narrator.read(items(narratable()));
		}
		else
		{
			narrator.stop();
		}
		updateReadButton();
	}

	private void updateReadButton()
	{
		if (readB == null)
		{
			return;
		}
		boolean on = readAloud();
		readB.setText(on ? (narrator.reading() ? "◼  Reading  (R)" : "▶  Read aloud  (R)") : "Read aloud: off  (R)");
		readB.setBase(on ? new Color(20, 83, 91) : Theme.CARD2);
	}

	/** Every text block on the page that has something to say, top to bottom. */
	List<MathView> narratable()
	{
		List<MathView> out = new ArrayList<>();
		collect(card, out);
		return out;
	}

	private static void collect(java.awt.Container c, List<MathView> out)
	{
		for (java.awt.Component k : c.getComponents())
		{
			if (k instanceof MathView)
			{
				MathView v = (MathView) k;
				if (v.isVisible() && Speech.speaks(v.spoken()))
				{
					out.add(v);
				}
			}
			else if (k instanceof java.awt.Container)
			{
				collect((java.awt.Container) k, out);
			}
		}
	}

	/** The blocks that have a recording, paired with it. */
	private List<Narrator.Item> items(List<MathView> views)
	{
		List<Narrator.Item> out = new ArrayList<>();
		for (MathView v : views)
		{
			NarrationPack.Clip c = pack.get(Speech.key(v.spoken()));
			if (c != null)
			{
				out.add(new Narrator.Item(v, c));
			}
		}
		return out;
	}

	/** After each render: a new page is read from the top; a newly revealed step is read on its own. */
	private void narrate()
	{
		List<MathView> views = narratable();
		for (MathView v : views)
		{
			// with reading on, click a paragraph to read from there
			v.setCursor(readAloud() ? Cursor.getPredefinedCursor(Cursor.HAND_CURSOR) : Cursor.getDefaultCursor());
			if (v.getMouseListeners().length == 0)
			{
				v.addMouseListener(new MouseAdapter() {
					@Override
					public void mouseClicked(MouseEvent e)
					{
						readFrom(v);
					}
				});
			}
		}
		boolean newPage = page != readPage;
		boolean forward = !newPage && sub > readSub;
		boolean backward = !newPage && sub < readSub;
		readPage = page;
		readSub = sub;
		List<MathView> fresh = new ArrayList<>();
		if (newPage)
		{
			saidOnPage.clear();
		}
		for (MathView v : views)
		{
			if (saidOnPage.add(Speech.key(v.spoken())))
			{
				fresh.add(v);
			}
		}
		if (!readAloud() || backward)
		{
			narrator.stop();
			return;
		}
		if (newPage || forward || !fresh.isEmpty())
		{
			narrator.read(items(newPage ? views : fresh));
		}
	}

	/** Click on a paragraph (with reading on): read from there to the end of the page. */
	void readFrom(MathView v)
	{
		List<MathView> views = narratable();
		int i = views.indexOf(v);
		if (i < 0 || !readAloud())
		{
			return;
		}
		narrator.read(items(views.subList(i, views.size())));
		updateReadButton();
	}

	Narrator narrator()
	{
		return narrator;
	}

	NarrationPack pack()
	{
		return pack;
	}

	private void leaveLesson()
	{
		app.saveAll();
		back.run();
	}

	/** The lesson counts as done once you reach the last page (or skip). */
	private void finished()
	{
		if (mastery.lessonsSeen.add(lesson.id))
		{
			Rewards.Award a = app.rewards().lesson();
			app.award(a, nextB);
			app.saveAll();
		}
	}

	private void tryOne()
	{
		if (skill.speed())
		{
			app.show(new SpeedScreen(app, SpeedScreen.Mode.skill(skill)));
		}
		else
		{
			app.show(new PracticeScreen(app, PracticeScreen.Plan.tryOne(skill)));
		}
	}

	private void practiceSet()
	{
		if (lesson.coding())
		{
			openFirstProblem();
			return;
		}
		app.practice(skill);
	}

	private List<Problem> problems()
	{
		List<Problem> out = new ArrayList<>();
		if (category == null || Lessons.JAVA.equals(lesson.id))
		{
			return out;
		}
		for (Problem p : ProblemBank.roadmap())
		{
			if (p.category.equals(category))
			{
				out.add(p);
			}
		}
		return out;
	}

	private void openFirstProblem()
	{
		if (Lessons.JAVA.equals(lesson.id))
		{
			// the toolkit leads into the first pattern
			back.run();
			return;
		}
		for (Problem p : problems())
		{
			if (progress.rec(p.key).level == 0)
			{
				app.openProblem(p, false);
				return;
			}
		}
		List<Problem> ps = problems();
		if (!ps.isEmpty())
		{
			app.openProblem(ps.get(0), progress.rec(ps.get(0).key).level > 0);
		}
		else
		{
			back.run();
		}
	}

	// ------------------------------------------------------------------ pages

	private void render()
	{
		card.removeAll();
		String kind = pages.get(page);
		card.add(left(Ui.label((page + 1) + "  ·  " + pageName(kind).toUpperCase(), Theme.font(13, true), Theme.ACCENT)));
		card.add(Box.createVerticalStrut(10));
		switch (kind)
		{
		case "idea":
			text(lesson.idea, 19, Theme.TEXT);
			if (art != null)
			{
				renderArt(page != shownPage || sub > shownSub);
			}
			if (lesson.coding() && !lesson.signals.isEmpty())
			{
				card.add(Box.createVerticalStrut(14));
				heading("Reach for it when");
				bullets(lesson.signals, "•");
			}
			break;
		case "why":
			text(lesson.why, 18, Theme.TEXT);
			if (lesson.coding() && !lesson.complexity.isEmpty())
			{
				card.add(Box.createVerticalStrut(14));
				heading("Time and space");
				text(lesson.complexity, 17, Theme.TEXT);
			}
			break;
		case "method":
			numbered(lesson.steps, -1);
			break;
		case "example":
			renderExample();
			break;
		case "template":
			renderTemplate();
			break;
		case "mistakes":
			bullets(lesson.mistakes, "✗");
			break;
		case "turn":
			renderTurn();
			break;
		default:
			renderProblems();
		}
		boolean multi = subSteps() > 0;
		prevB.setVisible(page > 0 || sub > 0);
		otherB.setVisible(kind.equals("example") && lesson.example.isEmpty());
		skipB.setVisible(!onLastPage());
		String nt;
		if (onLastPage())
		{
			nt = resume != null ? "Back to your problem  (Enter)" : lesson.coding() ? (Lessons.JAVA.equals(lesson.id) ? "Done  (Enter)" : "Start the first problem  (Enter)")
					: skill.speed() ? "Start a round  (Enter)" : "Try one  (Enter)";
		}
		else if (multi && sub < subSteps())
		{
			nt = kind.equals("template") ? "Next line  ▶   (Enter)" : "Next step  ▶   (Enter)";
		}
		else
		{
			nt = "Next  ▶   (Enter)";
		}
		nextB.setText(nt);
		nextB.setPreferredSize(new Dimension(Math.max(230, getFontMetrics(nextB.getFont()).stringWidth(nt) + 50), 42));
		shownPage = page;
		shownSub = sub;
		bar.repaint();
		card.revalidate();
		card.repaint();
		content.revalidate();
		narrate();
		SwingUtilities.invokeLater(() -> {
			if (!multi || sub == 0)
			{
				scroll.getVerticalScrollBar().setValue(0);
			}
		});
	}

	/** The picture at the current step, its caption (read aloud), and where you are in it. */
	private void renderArt(boolean animate)
	{
		if (artView == null)
		{
			artView = new ArtView(art, 880);
		}
		card.add(Box.createVerticalStrut(14));
		artView.show(sub, animate);
		card.add(left(artView));
		card.add(Box.createVerticalStrut(10));
		String cap = sub < art.captions.size() ? art.captions.get(sub) : "";
		if (!cap.isEmpty())
		{
			card.add(left(new MathView(cap, 17, Theme.TEXT).fixed(880)));
			card.add(Box.createVerticalStrut(4));
		}
		if (art.beats() > 1)
		{
			card.add(left(Ui.label("Picture " + (sub + 1) + " of " + art.beats() + "   ·   click it to replay", Theme.font(12, false), Theme.MUTED)));
		}
	}

	ArtView artView()
	{
		return artView;
	}

	private void heading(String s)
	{
		card.add(left(new MathView("**" + s + "**", 15, Theme.GOLD).fixed(880)));
		card.add(Box.createVerticalStrut(6));
	}

	private void text(String s, float size, Color c)
	{
		card.add(left(new MathView(s, size, c).fixed(880)));
	}

	private void bullets(List<String> items, String mark)
	{
		for (String s : items)
		{
			card.add(left(new MathView("**" + mark + "**  " + s, 17, Theme.TEXT).fixed(880)));
			card.add(Box.createVerticalStrut(8));
		}
	}

	private void numbered(List<String> items, int current)
	{
		for (int i = 0; i < items.size(); i++)
		{
			Color c = current < 0 || i == current ? Theme.TEXT : current > i ? new Color(148, 163, 184) : new Color(100, 116, 139);
			card.add(left(new MathView("**" + (i + 1) + ".**  " + items.get(i), current >= 0 ? 15 : 17, c).fixed(current >= 0 ? 860 : 880)));
			card.add(Box.createVerticalStrut(current >= 0 ? 4 : 8));
		}
	}

	private void renderExample()
	{
		if (!lesson.example.isEmpty())
		{
			// hand-written: the first bullet is the problem, then one bullet per step
			card.add(left(new MathView(lesson.example.get(0), 20, Theme.TEXT).fixed(880)));
			card.add(Box.createVerticalStrut(12));
			for (int i = 1; i <= sub && i < lesson.example.size(); i++)
			{
				card.add(left(new MathView("**" + i + ".**  " + lesson.example.get(i), 18, i == sub ? Theme.GOOD : Theme.TEXT).fixed(880)));
				card.add(Box.createVerticalStrut(8));
			}
			return;
		}
		Quiz.Task t = example;
		card.add(left(new MathView(t.prompt, 19, Theme.TEXT).fixed(880)));
		card.add(Box.createVerticalStrut(8));
		if (t.figure != null)
		{
			PracticeScreen.FigureView fv = new PracticeScreen.FigureView();
			fv.set(t.figure);
			card.add(left(fv));
			card.add(Box.createVerticalStrut(8));
		}
		for (Quiz.Blank b : t.blanks)
		{
			if (b.kind == Quiz.CHOICE)
			{
				StringBuilder o = new StringBuilder("Choices:  ");
				for (int k = 0; k < b.options.length; k++)
				{
					o.append(k == 0 ? "" : "   ·   ").append(b.options[k]);
				}
				card.add(left(new MathView(o.toString(), 15, Theme.MUTED).fixed(880)));
				card.add(Box.createVerticalStrut(6));
			}
		}
		boolean aligned = lesson.steps.size() == t.blanks.size();
		int shownSteps = Math.min(sub, t.blanks.size());
		if (shownSteps == 0)
		{
			card.add(Box.createVerticalStrut(6));
			card.add(left(new MathView("Press Enter to see it worked one step at a time. Try each step in your head first.", 15, Theme.MUTED).fixed(880)));
		}
		for (int i = 0; i < shownSteps; i++)
		{
			Quiz.Blank b = t.blanks.get(i);
			card.add(Box.createVerticalStrut(8));
			if (aligned)
			{
				card.add(left(new MathView("**Step " + (i + 1) + ".**  " + lesson.steps.get(i), 15, new Color(148, 163, 184)).fixed(880)));
				card.add(Box.createVerticalStrut(2));
			}
			String label = b.label == null || b.label.trim().isEmpty() ? "Answer:" : b.label;
			String ans = b.answerText();
			String core = label.replace("$", "").replace("=", "").trim();
			if (!core.isEmpty() && ans.replace("$", "").trim().startsWith(core))
			{
				label = "";   // the answer already says "x_i = …"
			}
			card.add(left(new MathView((aligned ? "" : "**Step " + (i + 1) + ".**  ") + label + "  " + ans, 19, i == shownSteps - 1 && sub <= t.blanks.size() ? Theme.GOOD : Theme.TEXT)
					.fixed(880)));
		}
		if (sub > t.blanks.size() && t.solution != null)
		{
			card.add(Box.createVerticalStrut(14));
			JPanel sol = new JPanel(new BorderLayout());
			sol.setBackground(new Color(22, 33, 50));
			sol.setBorder(BorderFactory.createCompoundBorder(BorderFactory.createMatteBorder(0, 3, 0, 0, Theme.ACCENT), BorderFactory.createEmptyBorder(10, 14, 10, 14)));
			sol.add(Ui.label("Why each step", Theme.font(13, true), Theme.ACCENT), BorderLayout.NORTH);
			sol.add(new MathView(t.solution, 16, Theme.TEXT).fixed(840), BorderLayout.CENTER);
			card.add(left(sol));
		}
		if (!aligned && !lesson.steps.isEmpty() && sub > 0)
		{
			card.add(Box.createVerticalStrut(14));
			heading("The method");
			numbered(lesson.steps, -1);
		}
	}

	private void renderTemplate()
	{
		if (code == null)
		{
			code = new CodeView();
			code.setTitle("Template");
			code.setCode(lesson.template, false);
		}
		int lines = lesson.template.split("\n", -1).length;
		code.setPreferredSize(new Dimension(860, Math.min(520, 60 + lines * 20)));
		code.setMaximumSize(new Dimension(880, Math.min(520, 60 + lines * 20)));
		card.add(left(code));
		card.add(Box.createVerticalStrut(12));
		if (!lesson.walkText.isEmpty())
		{
			int[] r = lesson.walkLines.get(sub);
			code.setRange(r[0] - 1, r[1] - 1);
			String where = r[0] == r[1] ? "Line " + r[0] : "Lines " + r[0] + "–" + r[1];
			card.add(left(new MathView("**" + where + ".**  " + lesson.walkText.get(sub), 18, Theme.TEXT).fixed(880)));
			card.add(Box.createVerticalStrut(6));
			card.add(left(Ui.label((sub + 1) + " of " + lesson.walkText.size(), Theme.font(12, false), Theme.MUTED)));
		}
	}

	private void renderTurn()
	{
		if (resume != null)
		{
			text("That's the lesson. Go back to your problem and try the step you were stuck on.", 18, Theme.TEXT);
			return;
		}
		if (skill.speed())
		{
			text("Now use it against the clock: a 60-second round. Answers go in the moment they're right. The target is " + skill.speedTarget + " in 60 seconds.", 18, Theme.TEXT);
		}
		else
		{
			text("Try one on your own. **H** shows the next step if you get stuck (no penalty here), and **G** shows the full solution.\n\nAfter that, a practice set of 6 builds your mastery.", 18, Theme.TEXT);
		}
		card.add(Box.createVerticalStrut(16));
		GameButton set = new GameButton(skill.speed() ? "Back to the map  (Esc)" : "Go straight to a practice set  (P)", Theme.CARD2, e -> {
			if (skill.speed())
			{
				leaveLesson();
			}
			else
			{
				practiceSet();
			}
		});
		set.setPreferredSize(new Dimension(320, 42));
		set.setMaximumSize(new Dimension(320, 42));
		set.setMinimumSize(new Dimension(320, 42));
		card.add(left(set));
	}

	private void renderProblems()
	{
		if (Lessons.JAVA.equals(lesson.id))
		{
			text("That's the toolkit. The cheat sheet (F1) has all of it on one page while you code. Next: the first pattern, **Arrays & Hashing**.", 18, Theme.TEXT);
			return;
		}
		List<Problem> ps = problems();
		text("The Blind 75 problems that use this pattern, in order:", 17, Theme.TEXT);
		card.add(Box.createVerticalStrut(10));
		for (Problem p : ps)
		{
			Progress.Rec r = progress.rec(p.key);
			String status = r.level >= 3 ? "Mastered" : r.level == 2 ? "Recalled" : r.level == 1 ? "Solved" : r.revealed ? "Revealed" : "New";
			GameButton b = new GameButton(p.header() + "   ·   " + p.difficulty + "   ·   " + status, r.level > 0 ? new Color(22, 101, 52) : Theme.CARD2,
					e -> app.openProblem(p, progress.rec(p.key).level > 0));
			b.setPreferredSize(new Dimension(620, 40));
			b.setMaximumSize(new Dimension(620, 40));
			b.setMinimumSize(new Dimension(620, 40));
			b.setFont(Theme.font(14, false));
			card.add(left(b));
			card.add(Box.createVerticalStrut(6));
		}
	}

	// ------------------------------------------------------------------ test hooks

	int page()
	{
		return page;
	}

	int pageCount()
	{
		return pages.size();
	}

	String pageKind()
	{
		return pages.get(page);
	}

	int sub()
	{
		return sub;
	}

	Quiz.Task example()
	{
		return example;
	}

	Lessons.Lesson lesson()
	{
		return lesson;
	}

	/** The row of page names at the top; click one to jump to it. */
	private final class PageBar extends JComponent {
		private static final long serialVersionUID = 1L;
		private final List<Rectangle> boxes = new ArrayList<>();

		PageBar()
		{
			setOpaque(false);
			setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
			addMouseListener(new MouseAdapter() {
				@Override
				public void mousePressed(MouseEvent e)
				{
					for (int i = 0; i < boxes.size(); i++)
					{
						if (boxes.get(i).contains(e.getPoint()))
						{
							jump(i);
							return;
						}
					}
				}
			});
		}

		@Override
		public Dimension getPreferredSize()
		{
			return new Dimension(Math.max(200, pages.size() * 118), 30);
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
			boxes.clear();
			int w = 110;
			for (int i = 0; i < pages.size(); i++)
			{
				int x = i * 118;
				Rectangle r = new Rectangle(x, 2, w, 26);
				boxes.add(r);
				Color bg = i == page ? Theme.ACCENT.darker() : i < page ? new Color(30, 58, 92) : new Color(30, 41, 59);
				Viz.box(g, r.x, r.y, r.width, r.height, 13, bg, null, 1);
				Viz.center(g, pageName(pages.get(i)), r.getCenterX(), r.getCenterY() + 1, 11, false, i <= page ? Theme.TEXT : Theme.MUTED, w - 8);
			}
			g.dispose();
		}
	}
}
