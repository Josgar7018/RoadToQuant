package roadToQuant;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.FontMetrics;
import java.awt.GradientPaint;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.GridBagLayout;
import java.awt.event.KeyEvent;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.KeyStroke;
import javax.swing.Timer;

/** Home: your rank and daily goal up top, what's next, and the way into everything else, over a slow starfield. */
final class TitleScreen extends Screen {

	private static final long serialVersionUID = 1L;

	private final Starfield stars = new Starfield(260, 11);
	private final Timer anim = new Timer(33, e -> repaint());
	private final long born = System.currentTimeMillis();

	TitleScreen(App app)
	{
		super(app);
		setOpaque(true);
		JPanel center = new FitPanel();
		center.setOpaque(false);
		JPanel col = new JPanel();
		col.setOpaque(false);
		col.setLayout(new BoxLayout(col, BoxLayout.Y_AXIS));
		col.setMaximumSize(new Dimension(760, 2000));

		JPanel head = new JPanel(new BorderLayout());
		head.setOpaque(false);
		JPanel names = new JPanel();
		names.setOpaque(false);
		names.setLayout(new BoxLayout(names, BoxLayout.Y_AXIS));
		names.add(left(Ui.label("Road to Quant", Theme.font(44, true), Theme.TEXT)));
		names.add(left(Ui.label("Quick maths · calculus · linear algebra · discrete math · probability · brainteasers · markets · coding   —   offline",
				Theme.font(14, false), Theme.MUTED)));
		head.add(names, BorderLayout.WEST);
		head.setMaximumSize(new Dimension(760, 84));
		col.add(left(head));
		col.add(Box.createVerticalStrut(12));

		if (!Judge.hasCompiler())
		{
			col.add(left(Ui.label("This Java has no compiler. Run the game with a JDK (17 or newer) so it can test your code.", Theme.font(15, true), Theme.BAD)));
			col.add(Box.createVerticalStrut(10));
		}

		col.add(left(new PlayerCard(app.rewards(), progress)));
		col.add(Box.createVerticalStrut(14));
		col.add(left(new RoadView()));
		col.add(Box.createVerticalStrut(14));

		JPanel big = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
		big.setOpaque(false);
		int dueNow = app.mastery().dueSkills().size();
		GameButton review = new GameButton(dueNow == 0 ? "Daily review  ·  all caught up  (R)" : "Daily review  ·  " + dueNow + " due  (R)", dueNow == 0 ? Theme.CARD2 : Theme.ACCENT.darker(),
				e -> app.dailyReview());
		GameButton mock = new GameButton("Mock interview  (I)", new Color(161, 98, 7), e -> chooseTrack());
		review.setToolTipText("Skills fade if you don't use them. This brings back the ones that are due.");
		mock.setToolTipText("12 mixed questions, 25 minutes, no help: like a first-round interview");
		for (GameButton b : new GameButton[] { review, mock })
		{
			b.setPreferredSize(new Dimension(375, 46));
			b.setFont(Theme.font(15, true));
			big.add(b);
			big.add(Box.createHorizontalStrut(10));
		}
		col.add(left(big));
		col.add(Box.createVerticalStrut(10));

		JPanel buttons = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
		buttons.setOpaque(false);
		GameButton arcade = new GameButton("⚡ Arcade  (Q)", new Color(202, 138, 4), e -> app.arcade(SpeedScreen.Mode.zetamac()));
		GameButton list = new GameButton("Problems  (L)", Theme.BLUE, e -> app.showList());
		GameButton drill = new GameButton("Drill  (D)", Theme.PURPLE, e -> app.showDrill());
		GameButton blitz = new GameButton("Code Blitz  (B)", new Color(180, 83, 9), e -> app.showBlitz());
		GameButton stats = new GameButton("Badges  (S)", Theme.GRAY, e -> app.showStats());
		arcade.setToolTipText("2 minutes of mental math (Zetamac settings)");
		list.setToolTipText("All 75 coding problems");
		drill.setToolTipText("Coding pattern drill");
		blitz.setToolTipText("Rapid-fire coding questions");
		for (GameButton b : new GameButton[] { arcade, list, drill, blitz, stats })
		{
			b.setPreferredSize(new Dimension(144, 44));
			b.setFont(Theme.font(14, true));
			buttons.add(b);
			buttons.add(Box.createHorizontalStrut(10));
		}
		col.add(left(buttons));
		col.add(Box.createVerticalStrut(14));
		Mastery m = app.mastery();
		String line = "Skills mastered " + m.masteredCount() + " / " + Course.allSkills().size() + "   ·   Bosses " + m.bossesTotal + " math + " + SkillTree.bossesDefeated(progress)
				+ " coding   ·   Arcade best " + m.quickBest.getOrDefault("zetamac", 0);
		col.add(left(Ui.label(line, Theme.font(14, false), Theme.TEXT)));
		col.add(Box.createVerticalStrut(10));
		Course.Section cont = continueSection();
		col.add(left(Ui.label("Enter: continue " + cont.name + "  ·  1-8 sections  ·  F1 cheat sheet  ·  F2 sound  ·  F3 music", Theme.font(13, false),
				Theme.MUTED)));

		center.add(col);
		// centered when it fits; scrolls when the window is too short for everything
		javax.swing.JScrollPane sp = new javax.swing.JScrollPane(center, javax.swing.JScrollPane.VERTICAL_SCROLLBAR_AS_NEEDED,
				javax.swing.JScrollPane.HORIZONTAL_SCROLLBAR_AS_NEEDED);
		sp.setOpaque(false);
		sp.getViewport().setOpaque(false);
		sp.setBorder(null);
		sp.getVerticalScrollBar().setUnitIncrement(24);
		add(sp, BorderLayout.CENTER);

		key(KeyStroke.getKeyStroke(KeyEvent.VK_ENTER, 0), "start", () -> openSection(cont));
		key(KeyStroke.getKeyStroke(KeyEvent.VK_Q, 0), "arcade", () -> app.arcade(SpeedScreen.Mode.zetamac()));
		key(KeyStroke.getKeyStroke(KeyEvent.VK_L, 0), "list", app::showList);
		key(KeyStroke.getKeyStroke(KeyEvent.VK_D, 0), "drill", app::showDrill);
		key(KeyStroke.getKeyStroke(KeyEvent.VK_S, 0), "stats", app::showStats);
		key(KeyStroke.getKeyStroke(KeyEvent.VK_B, 0), "blitz", app::showBlitz);
		key(KeyStroke.getKeyStroke(KeyEvent.VK_M, 0), "map", app::showMap);
		key(KeyStroke.getKeyStroke(KeyEvent.VK_R, 0), "review", app::dailyReview);
		key(KeyStroke.getKeyStroke(KeyEvent.VK_I, 0), "interview", this::chooseTrack);
		java.util.List<Course.Section> secs = Course.sections();
		for (int i = 0; i < secs.size(); i++)
		{
			final Course.Section sc = secs.get(i);
			key(KeyStroke.getKeyStroke(KeyEvent.VK_1 + i, 0), "sec" + i, () -> openSection(sc));
		}
	}

	private Course.Section continueSection()
	{
		Course.Section s = Course.section(app.mastery().lastSection);
		return s != null ? s : Course.section("quick");
	}

	/** Pick a track for the mock interview: 1 Trader, 2 Researcher, 3 Developer (click or key; Esc cancels). */
	private void chooseTrack()
	{
		if (app.fx() == null)
		{
			app.interview(0);
			return;
		}
		app.fx().showModal(new TrackPicker());
	}

	private final class TrackPicker extends Fx.Modal {
		private final java.awt.Rectangle[] cards = new java.awt.Rectangle[3];
		private final String[] blurbs = { "Mental math, Probability, Brainteasers, Markets", "Probability, Linear algebra, Calculus, Discrete math",
				"Mental math, Discrete math, Probability, Linear algebra" };

		@Override
		void paint(Graphics2D g, int w, int h, long ms)
		{
			Fx.dim(g, w, h, (float) Math.min(0.8, ms / 250.0));
			int cw = 720;
			int ch = 330;
			int x = (w - cw) / 2;
			int y = (h - ch) / 2;
			Fx.card(g, x, y, cw, ch, Theme.GOLD);
			g.setFont(Theme.font(28, true));
			g.setColor(Theme.TEXT);
			g.drawString("Mock interview", x + 30, y + 52);
			g.setFont(Theme.font(14, false));
			g.setColor(Theme.MUTED);
			g.drawString("12 questions, 25 minutes, no help, one check each. 70% passes. Only skills you've learned come up.", x + 30, y + 80);
			int bw = (cw - 60 - 2 * 14) / 3;
			for (int k = 0; k < 3; k++)
			{
				int bx = x + 30 + k * (bw + 14);
				int by = y + 104;
				cards[k] = new java.awt.Rectangle(bx, by, bw, 170);
				int have = PracticeScreen.Plan.interviewSkills(k, app.mastery());
				boolean open = have >= PracticeScreen.Plan.INTERVIEW_MIN_SKILLS;
				Viz.box(g, bx, by, bw, 170, 16, open ? new Color(30, 42, 62) : new Color(24, 32, 46), Theme.LINE, 1.2f);
				g.setFont(Theme.font(12, true));
				g.setColor(Theme.MUTED);
				g.drawString(String.valueOf(k + 1), bx + bw - 22, by + 26);
				g.setFont(Theme.font(20, true));
				g.setColor(open ? Theme.GOLD : Theme.MUTED);
				g.drawString(PracticeScreen.Plan.TRACKS[k], bx + 18, by + 40);
				g.setFont(Theme.font(13, false));
				g.setColor(open ? Theme.TEXT : Theme.MUTED);
				int ly = by + 70;
				for (String part : blurbs[k].split(", "))
				{
					g.drawString("· " + part, bx + 18, ly);
					ly += 22;
				}
				double ready = app.mastery().trackReadiness(k, progress);
				g.setFont(Theme.font(11, open ? false : true));
				g.setColor(open ? Theme.MUTED : Theme.WARN);
				int need = PracticeScreen.Plan.INTERVIEW_MIN_SKILLS - have;
				g.drawString(open ? "Ready " + Math.round(ready * 100) + "%  ·  " + have + " skills learned" : "Learn " + need + " more skill" + (need == 1 ? "" : "s") + " to open",
						bx + 18, by + 156);
			}
			g.setFont(Theme.font(13, false));
			g.setColor(Theme.MUTED);
			g.drawString("Press 1, 2 or 3 (or click). Esc to cancel.", x + 30, y + ch - 22);
		}

		@Override
		void key(int code)
		{
			if (code == KeyEvent.VK_ESCAPE)
			{
				app.fx().closeModal();
			}
			else if (code >= KeyEvent.VK_1 && code <= KeyEvent.VK_3)
			{
				pick(code - KeyEvent.VK_1);
			}
		}

		@Override
		void click()
		{
		}

		@Override
		void click(int x, int y)
		{
			for (int k = 0; k < 3; k++)
			{
				if (cards[k] != null && cards[k].contains(x, y))
				{
					pick(k);
					return;
				}
			}
		}

		private void pick(int k)
		{
			if (PracticeScreen.Plan.interviewSkills(k, app.mastery()) < PracticeScreen.Plan.INTERVIEW_MIN_SKILLS)
			{
				Sound.play("wrong");
				return;
			}
			app.fx().closeModal();
			Sound.play("click");
			app.interview(k);
		}
	}

	private void openSection(Course.Section s)
	{
		Sound.play("click");
		app.showSection(s.id);
	}

	/** The seven sections as tiles (progress, next topic), plus how ready you are for each kind of quant job. */
	private final class RoadView extends JComponent {
		private static final long serialVersionUID = 1L;
		private final java.util.List<java.awt.Rectangle> boxes = new java.util.ArrayList<>();
		private int hover = -1;

		RoadView()
		{
			setPreferredSize(new Dimension(760, 268));
			setMaximumSize(new Dimension(760, 268));
			java.awt.event.MouseAdapter m = new java.awt.event.MouseAdapter() {
				@Override
				public void mousePressed(java.awt.event.MouseEvent e)
				{
					for (int i = 0; i < boxes.size() && i < Course.sections().size(); i++)
					{
						if (boxes.get(i).contains(e.getPoint()))
						{
							openSection(Course.sections().get(i));
							return;
						}
					}
				}

				@Override
				public void mouseMoved(java.awt.event.MouseEvent e)
				{
					int h = -1;
					for (int i = 0; i < boxes.size() && i < Course.sections().size(); i++)
					{
						if (boxes.get(i).contains(e.getPoint()))
						{
							h = i;
						}
					}
					if (h != hover)
					{
						hover = h;
						setCursor(java.awt.Cursor.getPredefinedCursor(h >= 0 ? java.awt.Cursor.HAND_CURSOR : java.awt.Cursor.DEFAULT_CURSOR));
						repaint();
					}
				}
			};
			addMouseListener(m);
			addMouseMotionListener(m);
		}

		@Override
		protected void paintComponent(Graphics g0)
		{
			Graphics2D g = Theme.smooth(g0.create());
			java.util.List<Course.Section> secs = Course.sections();
			Mastery m = app.mastery();
			int cols = 4;
			int gap = 10;
			int tw = (getWidth() - gap * (cols - 1)) / cols;
			int th = 104;
			boxes.clear();
			for (int i = 0; i < secs.size(); i++)
			{
				int x = (i % cols) * (tw + gap);
				int y = (i / cols) * (th + gap);
				java.awt.Rectangle r = new java.awt.Rectangle(x, y, tw, th);
				boxes.add(r);
				Course.Section s = secs.get(i);
				boolean hot = i == hover;
				Viz.box(g, x, y, tw, th, 16, hot ? Theme.mix(new Color(27, 38, 56), s.color, 0.18) : new Color(27, 38, 56, 235), hot ? s.color : null, 1.5f);
				g.setColor(s.color);
				g.fillRoundRect(x, y + 14, 4, th - 28, 4, 4);
				g.setFont(Theme.font(11, true));
				g.setColor(Theme.MUTED);
				g.drawString(String.valueOf(i + 1), x + tw - 18, y + 92);
				g.setFont(Theme.font(16, true));
				g.setColor(Theme.TEXT);
				g.drawString(Viz.clip(s.name, 20), x + 16, y + 28);
				double p = m.sectionProgress(s, progress);
				g.setFont(Theme.font(24, true));
				g.setColor(s.color);
				g.drawString(Math.round(p * 100) + "%", x + 16, y + 58);
				Viz.box(g, x + 16, y + 67, tw - 32, 8, 4, new Color(40, 54, 78), null, 1);
				if (p > 0)
				{
					Viz.box(g, x + 16, y + 67, Math.max(8, (int) ((tw - 32) * p)), 8, 4, s.color, null, 1);
				}
				g.setFont(Theme.font(11, false));
				g.setColor(Theme.MUTED);
				String sub;
				if (s.coding)
				{
					sub = "Solved " + progress.solvedCount() + " / 75";
				}
				else
				{
					Course.Topic t = m.nextTopic(s);
					sub = "Next: " + (t == null ? "" : t.name);
				}
				g.drawString(Viz.clip(sub, 24), x + 16, y + 92);
			}
			int ry = ((secs.size() + cols - 1) / cols) * (th + gap);
			readiness(g, new java.awt.Rectangle(0, ry, getWidth(), getHeight() - ry), m);
			g.dispose();
		}

		/** A strip with three readiness bars, one per kind of quant job. */
		private void readiness(Graphics2D g, java.awt.Rectangle r, Mastery m)
		{
			Viz.box(g, r.x, r.y, r.width, r.height, 14, new Color(20, 30, 46, 235), Theme.LINE, 1);
			g.setFont(Theme.font(11, true));
			g.setColor(Theme.MUTED);
			int cy = r.y + r.height / 2 + 4;
			g.drawString("INTERVIEW READY", r.x + 14, cy);
			String[] names = { "Trader", "Researcher", "Developer" };
			int x0 = r.x + 130;
			int each = (r.width - 130 - 10) / 3;
			for (int k = 0; k < 3; k++)
			{
				double v = m.trackReadiness(k, progress);
				int x = x0 + k * each;
				g.setFont(Theme.font(12, true));
				g.setColor(Theme.TEXT);
				g.drawString(names[k], x, cy);
				int bx = x + 78;
				int bw = each - 78 - 46;
				Viz.box(g, bx, cy - 9, bw, 9, 5, new Color(40, 54, 78), null, 1);
				if (v > 0)
				{
					Viz.box(g, bx, cy - 9, Math.max(9, (int) (bw * v)), 9, 5, v >= 0.75 ? Theme.GOLD : Theme.ACCENT, null, 1);
				}
				g.setFont(Theme.font(11, false));
				g.setColor(Theme.MUTED);
				g.drawString(Math.round(v * 100) + "%", bx + bw + 6, cy);
			}
		}
	}

	@Override
	void enter()
	{
		anim.start();
	}

	@Override
	void leave()
	{
		anim.stop();
	}

	@Override
	protected void paintComponent(Graphics g)
	{
		Graphics2D g2 = Theme.smooth(g.create());
		stars.paint(g2, getWidth(), getHeight(), (System.currentTimeMillis() - born) / 1000.0);
		g2.dispose();
	}

	private static JComponent left(JComponent c)
	{
		c.setAlignmentX(Component.LEFT_ALIGNMENT);
		return c;
	}

	private JPanel nextCard(Progress.Next n)
	{
		JPanel card = Ui.card(new Color(27, 38, 56, 235));
		card.setBorder(BorderFactory.createEmptyBorder(16, 22, 18, 22));
		JPanel inner = new JPanel();
		inner.setOpaque(false);
		inner.setLayout(new BoxLayout(inner, BoxLayout.Y_AXIS));
		inner.add(left(Ui.label(n.recall ? "REVIEW" : "NEXT UP", Theme.font(13, true), n.recall ? Theme.WARN : Theme.ACCENT)));
		inner.add(Box.createVerticalStrut(4));
		inner.add(left(Ui.label(n.problem.header(), Theme.font(25, true), Theme.TEXT)));
		inner.add(Box.createVerticalStrut(6));
		JPanel chips = Ui.row(8, new Ui.Chip(n.problem.category, Theme.BLUE, false),
				new Ui.Chip(n.problem.difficulty, Theme.difficulty(n.problem.difficulty), false));
		String reward = n.recall ? "Clean recall: +100 XP and a level-up" : "Worth " + ("Hard".equals(n.problem.difficulty) ? 150
				: "Medium".equals(n.problem.difficulty) ? 100 : 60) + "+ XP, then the bonus reel";
		chips.add(new Ui.Chip(reward, Theme.GOLD, false));
		inner.add(left(chips));
		inner.add(Box.createVerticalStrut(6));
		inner.add(left(Ui.label(n.reason, Theme.font(15, false), Theme.MUTED)));
		inner.add(Box.createVerticalStrut(12));
		GameButton go = new GameButton(n.recall ? "Recall it  ▶   (Enter)" : "Start  ▶   (Enter)", n.recall ? Theme.WARN.darker() : Theme.ACCENT.darker(),
				e -> app.startProblem(n.problem, n.recall));
		go.setPreferredSize(new Dimension(240, 48));
		inner.add(left(Ui.row(0, go)));
		card.add(inner, BorderLayout.CENTER);
		card.setPreferredSize(new Dimension(720, card.getPreferredSize().height));
		card.setMaximumSize(new Dimension(760, 400));
		return card;
	}

	/** Fills the viewport when there's room (so its content stays centered), and grows past it (so it scrolls) when there isn't. */
	static final class FitPanel extends JPanel implements javax.swing.Scrollable {
		private static final long serialVersionUID = 1L;

		FitPanel()
		{
			super(new GridBagLayout());
		}

		@Override
		public Dimension getPreferredScrollableViewportSize()
		{
			return getPreferredSize();
		}

		@Override
		public int getScrollableUnitIncrement(java.awt.Rectangle r, int orientation, int direction)
		{
			return 24;
		}

		@Override
		public int getScrollableBlockIncrement(java.awt.Rectangle r, int orientation, int direction)
		{
			return 200;
		}

		@Override
		public boolean getScrollableTracksViewportWidth()
		{
			return getParent() != null && getParent().getWidth() >= getPreferredSize().width;
		}

		@Override
		public boolean getScrollableTracksViewportHeight()
		{
			return getParent() != null && getParent().getHeight() >= getPreferredSize().height;
		}
	}

	/** Rank on the left (emblem, level, XP bar); daily goal, streak and study time on the right. */
	static final class PlayerCard extends JComponent {
		private static final long serialVersionUID = 1L;
		private final Rewards r;
		private final Progress progress;

		PlayerCard(Rewards r, Progress progress)
		{
			this.r = r;
			this.progress = progress;
			setPreferredSize(new Dimension(720, 176));
			setMaximumSize(new Dimension(760, 176));
		}

		/** 0m, 40m, 1h 05m. */
		static String hm(long ms)
		{
			long m = Math.max(0, ms / 60_000L);
			return m >= 60 ? m / 60 + "h " + String.format("%02d", m % 60) + "m" : m + "m";
		}

		@Override
		protected void paintComponent(Graphics g0)
		{
			Graphics2D g = Theme.smooth(g0.create());
			int w = getWidth();
			int h = getHeight();
			int half = (int) (w * 0.53);
			g.setColor(new Color(27, 38, 56, 235));
			g.fillRoundRect(0, 0, half - 7, h, 18, 18);
			g.fillRoundRect(half + 7, 0, w - half - 7, h, 18, 18);
			// rank (the top block is 132 tall; center it in the card)
			int dy = (h - 132) / 2;
			g.translate(0, dy);
			int rank = r.rank();
			Color rc = Rewards.rankColor(rank);
			Icons.emblem(g, 62, 66, 42, rank, r.level());
			int x = 124;
			g.setFont(Theme.font(13, true));
			g.setColor(rc);
			g.drawString(r.rankName().toUpperCase() + "  ·  LEVEL " + r.level(), x, 34);
			g.setFont(Theme.font(28, true));
			g.setColor(Theme.TEXT);
			g.drawString(String.format("%,d XP", r.xp), x, 68);
			int bw = half - 7 - x - 22;
			g.setColor(Theme.BG);
			g.fillRoundRect(x, 82, bw, 12, 12, 12);
			g.setPaint(new GradientPaint(x, 0, rc.darker(), x + bw, 0, rc));
			g.fillRoundRect(x, 82, (int) (bw * r.xpInto() / (double) r.xpSpan()), 12, 12, 12);
			g.setPaint(null);
			g.setFont(Theme.font(12, false));
			g.setColor(Theme.MUTED);
			int nr = r.nextRankLevel();
			String sub = (r.xpSpan() - r.xpInto()) + " XP to level " + (r.level() + 1)
					+ (nr > 0 ? "   ·   " + Rewards.RANKS[rank + 1] + " at level " + nr : "   ·   top rank!");
			g.drawString(sub, x, 114);
			g.translate(0, -dy);
			// daily goal + streak
			int dx = half + 7;
			int ringX = dx + 58;
			double frac = r.todayXp() / (double) Rewards.DAILY_GOAL;
			Icons.ring(g, ringX, 66, 36, frac, r.goalMet() ? Theme.WARN : Theme.ACCENT, 8f);
			g.setFont(Theme.font(15, true));
			FontMetrics fm = g.getFontMetrics();
			String pct = r.goalMet() ? "DONE" : (int) Math.min(99, Math.round(frac * 100)) + "%";
			g.setColor(r.goalMet() ? Theme.WARN : Theme.TEXT);
			g.drawString(pct, ringX - fm.stringWidth(pct) / 2, 66 + 6);
			int tx = dx + 112;
			g.setFont(Theme.font(13, true));
			g.setColor(Theme.MUTED);
			g.drawString("DAILY GOAL", tx, 34);
			g.setFont(Theme.font(20, true));
			g.setColor(Theme.TEXT);
			g.drawString(Math.min(r.todayXp(), 9999) + " / " + Rewards.DAILY_GOAL + " XP", tx, 60);
			int s = r.streakNow();
			Icons.flame(g, tx + 10, 88, 26, s > 0);
			g.setFont(Theme.font(17, true));
			g.setColor(s > 0 ? Theme.TEXT : Theme.MUTED);
			g.drawString(s + (s == 1 ? " day" : " days"), tx + 26, 95);
			if (r.freezes() > 0)
			{
				g.setFont(Theme.font(12, true));
				g.setColor(new Color(125, 211, 252));
				g.drawString("  " + r.freezes() + " freeze" + (r.freezes() > 1 ? "s" : ""), tx + 26 + g.getFontMetrics(Theme.font(17, true)).stringWidth(s + " days"), 95);
			}
			g.setFont(Theme.font(12, false));
			String note;
			Color nc;
			if (r.goalMet())
			{
				note = "Goal done. The rest of today is bonus.";
				nc = Theme.WARN;
			}
			else if (r.streakAtRisk())
			{
				note = (Rewards.DAILY_GOAL - r.todayXp()) + " XP left to keep the flame.";
				nc = Theme.WARN;
			}
			else
			{
				note = "Earn " + Rewards.DAILY_GOAL + " XP to " + (s > 0 ? "grow" : "start") + " a streak.";
				nc = Theme.MUTED;
			}
			g.setColor(nc);
			g.drawString(note, tx, 118);
			// study time: today (coding / math) and all-time
			g.setColor(Theme.LINE);
			g.fillRect(dx + 18, 134, w - dx - 36, 1);
			clockIcon(g, ringX, 155, 11);
			long today = progress.todayStudyMs();
			g.setFont(Theme.font(13, true));
			g.setColor(Theme.MUTED);
			g.drawString("TODAY", tx, 151);
			int lx = tx + g.getFontMetrics().stringWidth("TODAY") + 9;
			g.setFont(Theme.font(17, true));
			g.setColor(today > 0 ? Theme.TEXT : Theme.MUTED);
			g.drawString(hm(today), lx, 152);
			// all-time, right-aligned on the same two rows
			String all = hm(progress.totalStudyMs());
			g.setFont(Theme.font(15, true));
			g.setColor(Theme.TEXT);
			g.drawString(all, w - 20 - g.getFontMetrics().stringWidth(all), 152);
			g.setFont(Theme.font(12, false));
			g.setColor(Theme.MUTED);
			int labelW = g.getFontMetrics().stringWidth("all-time");
			g.drawString("all-time", w - 20 - labelW, 169);
			String split = "coding " + hm(progress.todayMs()) + "  ·  math " + hm(progress.todayMathMs());
			if (tx + g.getFontMetrics().stringWidth(split) > w - 32 - labelW)
			{
				split = "code " + hm(progress.todayMs()) + " · math " + hm(progress.todayMathMs());
			}
			g.drawString(split, tx, 169);
			g.dispose();
		}
	}

	/** A small clock face. */
	static void clockIcon(Graphics2D g, int cx, int cy, int r)
	{
		g.setStroke(new java.awt.BasicStroke(2f));
		g.setColor(Theme.BLUE);
		g.drawOval(cx - r, cy - r, 2 * r, 2 * r);
		g.drawLine(cx, cy, cx, cy - r + 4);
		g.drawLine(cx, cy, cx + r - 5, cy + 1);
		g.setStroke(new java.awt.BasicStroke(1f));
	}

	/** One thin bar: each problem is a slice colored by its status. */
	static final class StatusBar extends JComponent {
		private static final long serialVersionUID = 1L;
		private final Progress progress;

		StatusBar(Progress p)
		{
			progress = p;
			setPreferredSize(new Dimension(720, 14));
			setMaximumSize(new Dimension(760, 14));
		}

		@Override
		protected void paintComponent(Graphics g)
		{
			Graphics2D g2 = Theme.smooth(g.create());
			java.util.List<Problem> all = ProblemBank.all();
			int w = getWidth();
			int n = all.size();
			g2.setColor(Theme.CARD);
			g2.fillRoundRect(0, 0, w, getHeight(), getHeight(), getHeight());
			java.awt.Shape clip = new java.awt.geom.RoundRectangle2D.Double(0, 0, w, getHeight(), getHeight(), getHeight());
			g2.setClip(clip);
			for (int i = 0; i < n; i++)
			{
				int s = progress.status(all.get(i).key);
				if (s == 0)
				{
					continue;
				}
				Color c = Progress.statusColor(s);
				int x0 = i * w / n;
				int x1 = (i + 1) * w / n;
				g2.setColor(c);
				g2.fillRect(x0, 0, Math.max(1, x1 - x0 - 1), getHeight());
			}
			g2.dispose();
		}
	}
}
