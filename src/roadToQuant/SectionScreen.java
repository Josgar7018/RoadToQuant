package roadToQuant;

import java.awt.BasicStroke;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Rectangle;
import java.awt.event.KeyEvent;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.geom.Arc2D;
import java.awt.geom.Ellipse2D;
import java.awt.geom.Line2D;
import java.awt.geom.Path2D;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.JComponent;
import javax.swing.JPanel;
import javax.swing.KeyStroke;
import javax.swing.Timer;

/**
 * One section's skill tree: topics light up as your skills grow, each topic's boss exam guards the topics below it,
 * and clicking a topic shows its skills (click one to practice it), its Java code tasks, and its boss.
 */
final class SectionScreen extends Screen {

	private static final long serialVersionUID = 1L;

	private final Course.Section sec;
	private final Mastery mastery;
	private final MapView board = new MapView();
	private final Starfield stars = new Starfield(200, 41);
	private final long born = System.currentTimeMillis();
	private final Timer anim = new Timer(33, e -> board.repaint());
	private Course.Topic selected;
	private Course.Topic hover;
	private final Map<Course.Topic, Rectangle> nodeBoxes = new HashMap<>();
	private final List<Object[]> rows = new ArrayList<>();   // {Rectangle, Object: Skill | Problem key | "boss" | "review"}
	private Rectangle playBox;

	SectionScreen(App app, Course.Section sec, Course.Topic sel)
	{
		super(app);
		this.sec = sec;
		this.mastery = app.mastery();
		setBackground(Theme.BG);
		selected = sel != null ? sel : mastery.nextTopic(sec);
		JPanel top = new JPanel(new BorderLayout());
		top.setOpaque(false);
		top.setBorder(BorderFactory.createEmptyBorder(14, 20, 6, 20));
		JPanel lt = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
		lt.setOpaque(false);
		GameButton back = new GameButton("◀  Road", Theme.GRAY, e -> app.showTitle());
		back.setPreferredSize(new Dimension(110, 40));
		back.setFocusable(false);
		lt.add(back);
		lt.add(Box.createHorizontalStrut(16));
		lt.add(Ui.label(sec.name, Theme.font(24, true), Theme.TEXT));
		lt.add(Box.createHorizontalStrut(16));
		int pct = (int) Math.round(mastery.sectionProgress(sec, progress) * 100);
		lt.add(Ui.label(pct + "% complete   ·   Bosses " + mastery.bossesBeaten(sec) + " / " + sec.topics.size(), Theme.font(14, false), Theme.MUTED));
		if (sec.id.equals("quick"))
		{
			lt.add(Box.createHorizontalStrut(18));
			GameButton z = new GameButton("⚡ 2-min arcade  (A)", new Color(202, 138, 4), e -> app.arcade(SpeedScreen.Mode.zetamac()));
			GameButton t = new GameButton("8-min trader test  (T)", Theme.PURPLE, e -> app.arcade(SpeedScreen.Mode.trader()));
			z.setPreferredSize(new Dimension(190, 40));
			t.setPreferredSize(new Dimension(200, 40));
			z.setFocusable(false);
			t.setFocusable(false);
			lt.add(z);
			lt.add(Box.createHorizontalStrut(10));
			lt.add(t);
			key(KeyStroke.getKeyStroke(KeyEvent.VK_A, 0), "arcade", () -> app.arcade(SpeedScreen.Mode.zetamac()));
			key(KeyStroke.getKeyStroke(KeyEvent.VK_T, 0), "trader", () -> app.arcade(SpeedScreen.Mode.trader()));
		}
		if (sec.id.equals("calc"))
		{
			lt.add(Box.createHorizontalStrut(18));
			GameButton f = new GameButton("Formula sheet  (F1)", Theme.CARD2, e -> app.toggleCheatSheet());
			f.setToolTipText("The calculus formula sheet: derivatives, integrals, trig, algebra");
			f.setPreferredSize(new Dimension(180, 40));
			f.setFocusable(false);
			lt.add(f);
		}
		top.add(lt, BorderLayout.WEST);
		JPanel rt = new JPanel(new FlowLayout(FlowLayout.RIGHT, 0, 0));
		rt.setOpaque(false);
		rt.add(new Hud(app.rewards()));
		top.add(rt, BorderLayout.EAST);
		add(top, BorderLayout.NORTH);
		add(board, BorderLayout.CENTER);
		key(KeyStroke.getKeyStroke(KeyEvent.VK_ESCAPE, 0), "back", app::showTitle);
		key(KeyStroke.getKeyStroke(KeyEvent.VK_ENTER, 0), "play", this::playSelected);
		key(KeyStroke.getKeyStroke(KeyEvent.VK_R, 0), "review", this::review);
		key(KeyStroke.getKeyStroke(KeyEvent.VK_K, 0), "lesson", () -> {
			if (selected != null && mastery.unlocked(selected))
			{
				app.lesson(mastery.next(selected));
			}
		});
		key(KeyStroke.getKeyStroke(KeyEvent.VK_RIGHT, 0), "r", () -> move(1));
		key(KeyStroke.getKeyStroke(KeyEvent.VK_DOWN, 0), "d", () -> move(1));
		key(KeyStroke.getKeyStroke(KeyEvent.VK_LEFT, 0), "l", () -> move(-1));
		key(KeyStroke.getKeyStroke(KeyEvent.VK_UP, 0), "u", () -> move(-1));
	}

	@Override
	String formulaSpot()
	{
		if (!sec.id.equals("calc"))
		{
			return null;
		}
		return selected != null ? selected.id : "calc";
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

	private void move(int d)
	{
		int i = sec.topics.indexOf(selected);
		selected = sec.topics.get((i + d + sec.topics.size()) % sec.topics.size());
		Sound.play("click");
		board.repaint();
	}

	/** Enter: the boss when it's ready, otherwise the weakest skill. */
	void playSelected()
	{
		if (!mastery.unlocked(selected))
		{
			Sound.play("soft_fail");
			return;
		}
		if (mastery.bossReady(selected) && !mastery.bossBeaten(selected))
		{
			fight();
			return;
		}
		app.startSkill(mastery.next(selected));
	}

	private void fight()
	{
		if (app.fx() != null)
		{
			Sound.play("rankup");
			app.fx().banner("BOSS EXAM", selected.name, Theme.BAD);
		}
		app.boss(selected);
	}

	private void review()
	{
		if (mastery.unlocked(selected) && !selected.speed())
		{
			app.review(selected);
		}
	}

	Course.Topic selected()
	{
		return selected;
	}

	void select(Course.Topic t)
	{
		selected = t;
	}

	// ------------------------------------------------------------------ the map

	private final class MapView extends JComponent {
		private static final long serialVersionUID = 1L;

		MapView()
		{
			MouseAdapter m = new MouseAdapter() {
				@Override
				public void mousePressed(MouseEvent e)
				{
					for (Map.Entry<Course.Topic, Rectangle> n : nodeBoxes.entrySet())
					{
						if (n.getValue().contains(e.getPoint()))
						{
							selected = n.getKey();
							Sound.play("click");
							repaint();
							if (e.getClickCount() == 2)
							{
								playSelected();
							}
							return;
						}
					}
					if (playBox != null && playBox.contains(e.getPoint()))
					{
						playSelected();
						return;
					}
					for (Object[] r : rows)
					{
						if (((Rectangle) r[0]).contains(e.getPoint()))
						{
							click(r[1]);
							return;
						}
					}
				}

				@Override
				public void mouseMoved(MouseEvent e)
				{
					Course.Topic h = null;
					for (Map.Entry<Course.Topic, Rectangle> n : nodeBoxes.entrySet())
					{
						if (n.getValue().contains(e.getPoint()))
						{
							h = n.getKey();
						}
					}
					boolean link = h != null || (playBox != null && playBox.contains(e.getPoint()));
					for (Object[] r : rows)
					{
						link |= ((Rectangle) r[0]).contains(e.getPoint());
					}
					hover = h;
					setCursor(Cursor.getPredefinedCursor(link ? Cursor.HAND_CURSOR : Cursor.DEFAULT_CURSOR));
				}
			};
			addMouseListener(m);
			addMouseMotionListener(m);
		}

		private void click(Object o)
		{
			if (!mastery.unlocked(selected))
			{
				Sound.play("soft_fail");
				return;
			}
			if (o instanceof Course.Skill)
			{
				app.startSkill((Course.Skill) o);
			}
			else if (o instanceof String && ((String) o).startsWith("lesson:"))
			{
				app.lesson(Course.skill(((String) o).substring(7)));
			}
			else if ("boss".equals(o))
			{
				if (mastery.bossReady(selected) || mastery.bossBeaten(selected))
				{
					fight();
				}
				else
				{
					Sound.play("soft_fail");
				}
			}
			else if ("review".equals(o))
			{
				review();
			}
			else if (o instanceof String)
			{
				Problem p = ProblemBank.get((String) o);
				if (p != null)
				{
					app.openProblem(p, progress.rec(p.key).level > 0);
				}
			}
		}

		@Override
		protected void paintComponent(Graphics g0)
		{
			Graphics2D g = Theme.smooth(g0.create());
			int W = getWidth();
			int H = getHeight();
			double secs = (System.currentTimeMillis() - born) / 1000.0;
			g.setColor(Theme.BG);
			g.fillRect(0, 0, W, H);
			stars.paint(g, W, H, secs);
			int panelW = 380;
			int mw = W - panelW - 30;
			int top = 56;
			int rowsN = Math.max(2, sec.rows());
			double rowH = Math.min(150, (H - top - 70) / (double) (rowsN - 1));
			Map<Course.Topic, double[]> at = new HashMap<>();
			for (Course.Topic t : sec.topics)
			{
				at.put(t, new double[] { 40 + t.x * (mw - 80), top + t.row * rowH });
			}
			for (Course.Topic t : sec.topics)
			{
				for (String pid : t.parents)
				{
					Course.Topic par = Course.topic(pid);
					double[] a = at.get(par);
					double[] b = at.get(t);
					if (a == null || b == null)
					{
						continue;
					}
					boolean open = mastery.bossBeaten(par);
					if (open)
					{
						g.setColor(Theme.mix(sec.color, Theme.BG, 0.35));
						g.setStroke(new BasicStroke(3f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
						g.draw(new Line2D.Double(a[0], a[1] + 32, b[0], b[1] - 32));
						for (int k = 0; k < 3; k++)
						{
							double f = (secs * 0.45 + k / 3.0) % 1.0;
							double px = a[0] + (b[0] - a[0]) * f;
							double py = a[1] + 32 + (b[1] - a[1] - 64) * f;
							Color c = sec.color;
							g.setColor(new Color(c.getRed(), c.getGreen(), c.getBlue(), (int) (210 * Math.sin(Math.PI * f))));
							g.fill(new Ellipse2D.Double(px - 3, py - 3, 6, 6));
						}
					}
					else
					{
						g.setColor(new Color(60, 74, 98));
						g.setStroke(new BasicStroke(2f, BasicStroke.CAP_BUTT, BasicStroke.JOIN_MITER, 10f, new float[] { 6, 6 }, 0));
						g.draw(new Line2D.Double(a[0], a[1] + 32, b[0], b[1] - 32));
					}
					g.setStroke(new BasicStroke(1));
				}
			}
			nodeBoxes.clear();
			for (Course.Topic t : sec.topics)
			{
				double[] c = at.get(t);
				node(g, t, c[0], c[1], secs);
				nodeBoxes.put(t, new Rectangle((int) c[0] - 50, (int) c[1] - 36, 100, 86));
			}
			panel(g, W - panelW - 10, 10, panelW, H - 20, secs);
			g.dispose();
		}

		private void node(Graphics2D g, Course.Topic t, double x, double y, double secs)
		{
			boolean unlocked = mastery.unlocked(t);
			double prog = mastery.topicProgress(t);
			String tier = mastery.tier(t);
			boolean sel = t == selected;
			double r = 30;
			if (sel)
			{
				double pulse = 0.5 + 0.5 * Math.sin(secs * 3);
				Color c = sec.color;
				g.setColor(new Color(c.getRed(), c.getGreen(), c.getBlue(), (int) (50 + 60 * pulse)));
				g.fill(new Ellipse2D.Double(x - r - 10, y - r - 10, 2 * r + 20, 2 * r + 20));
			}
			Color tc = "Gold".equals(tier) ? Theme.GOLD : "Silver".equals(tier) ? new Color(203, 213, 225) : "Bronze".equals(tier) ? new Color(205, 127, 50) : null;
			g.setColor(unlocked ? Theme.CARD2 : new Color(22, 30, 44));
			g.fill(new Ellipse2D.Double(x - r, y - r, 2 * r, 2 * r));
			g.setStroke(new BasicStroke(5f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
			g.setColor(new Color(40, 54, 78));
			g.draw(new Ellipse2D.Double(x - r, y - r, 2 * r, 2 * r));
			if (prog > 0)
			{
				g.setColor(tc != null ? tc : sec.color);
				g.draw(new Arc2D.Double(x - r, y - r, 2 * r, 2 * r, 90, -360.0 * prog, Arc2D.OPEN));
			}
			g.setStroke(new BasicStroke(1));
			if (t == hover || sel)
			{
				g.setColor(sec.color);
				g.setStroke(new BasicStroke(2f));
				g.draw(new Ellipse2D.Double(x - r - 5, y - r - 5, 2 * r + 10, 2 * r + 10));
				g.setStroke(new BasicStroke(1));
			}
			if (!unlocked)
			{
				lock(g, x, y, new Color(110, 122, 146));
			}
			else
			{
				Viz.center(g, Math.round(prog * 100) + "%", x, y, 15, false, Theme.TEXT, 2 * r - 6);
			}
			double bx = x + r * 0.78;
			double by = y - r * 0.78;
			if (mastery.bossBeaten(t))
			{
				crown(g, bx, by, Theme.GOLD);
			}
			else if (unlocked && mastery.bossReady(t))
			{
				double pulse = 0.5 + 0.5 * Math.sin(secs * 5);
				g.setColor(new Color(238, 106, 95, (int) (90 + 120 * pulse)));
				g.fill(new Ellipse2D.Double(bx - 12, by - 12, 24, 24));
				skull(g, bx, by, Theme.TEXT);
			}
			else
			{
				g.setColor(new Color(30, 40, 58));
				g.fill(new Ellipse2D.Double(bx - 10, by - 10, 20, 20));
				skull(g, bx, by, new Color(100, 112, 136));
			}
			g.setFont(Theme.font(12, true));
			FontMetrics m = g.getFontMetrics();
			String label = t.name;
			g.setColor(unlocked ? Theme.TEXT : new Color(110, 122, 146));
			g.drawString(label, (float) (x - m.stringWidth(label) / 2.0), (float) (y + r + 18));
			if (tc != null)
			{
				g.setFont(Theme.font(10, true));
				g.setColor(tc);
				FontMetrics tm = g.getFontMetrics();
				g.drawString(tier.toUpperCase(), (float) (x - tm.stringWidth(tier.toUpperCase()) / 2.0), (float) (y + r + 31));
			}
		}

		private void panel(Graphics2D g, int x, int y, int w, int h, double secs)
		{
			Viz.box(g, x, y, w, h, 18, new Color(27, 38, 56, 238), Theme.LINE, 1);
			Course.Topic t = selected;
			boolean unlocked = mastery.unlocked(t);
			int px = x + 20;
			int py = y + 34;
			g.setFont(Theme.font(20, true));
			g.setColor(Theme.TEXT);
			g.drawString(t.name, px, py);
			py += 22;
			g.setFont(Theme.font(13, false));
			g.setColor(Theme.MUTED);
			String tier = mastery.tier(t);
			g.drawString(Math.round(mastery.topicProgress(t) * 100) + "% mastered" + (tier.isEmpty() ? "" : "   ·   " + tier + " tier"), px, py);
			if (!unlocked)
			{
				StringBuilder need = new StringBuilder();
				for (String p : t.parents)
				{
					Course.Topic pt = Course.topic(p);
					if (pt != null && !mastery.bossBeaten(pt))
					{
						need.append(need.length() == 0 ? "" : " and ").append(pt.name);
					}
				}
				g.setColor(Theme.WARN);
				for (String l : AnimCanvas.wrap(g.getFontMetrics(), "Locked: beat the " + need + " boss to open it.", w - 40))
				{
					py += 18;
					g.drawString(l, px, py);
				}
			}
			py += 16;
			rows.clear();
			for (Course.Skill k : t.skills)
			{
				int score = mastery.strength(k);
				boolean due = mastery.due(k);
				Rectangle r = new Rectangle(px - 8, py, w - 24, 40);
				rows.add(new Object[] { r, k });
				Viz.box(g, r.x, r.y, r.width, r.height, 10, Theme.CARD, null, 1);
				g.setFont(Theme.font(13, true));
				g.setColor(unlocked ? Theme.TEXT : new Color(120, 132, 156));
				g.drawString(Viz.clip(k.name, 28), px + 4, py + 17);
				g.setFont(Theme.font(11, false));
				g.setColor(Theme.MUTED);
				String sub = k.speed() ? "best " + mastery.best(k.id) + " / " + k.speedTarget + " in 60 s" : mastery.answered(k.id) + " done";
				g.drawString(sub, px + 4, py + 32);
				if (due)
				{
					int sw = g.getFontMetrics().stringWidth(sub + "   ");
					g.setColor(Theme.WARN);
					g.drawString(score < mastery.score(k.id) ? "fading: review" : "review due", px + 4 + sw, py + 32);
				}
				int bw = 96;
				int bxx = r.x + r.width - bw - 48;
				Viz.box(g, bxx, py + 15, bw, 9, 5, new Color(40, 54, 78), null, 1);
				Color c = score >= 100 ? Theme.GOLD : score >= Mastery.SOLID ? Theme.GOOD : sec.color;
				if (score > 0)
				{
					Viz.box(g, bxx, py + 15, Math.max(9, bw * score / 100), 9, 5, c, null, 1);
				}
				g.setFont(Theme.font(12, true));
				g.setColor(score >= 100 ? Theme.GOLD : Theme.TEXT);
				String ps = score >= 100 ? "★" : score + "%";
				g.drawString(ps, r.x + r.width - 10 - g.getFontMetrics().stringWidth(ps), py + 25);
				if (Lessons.forSkill(k) != null)
				{
					boolean seen = mastery.lessonsSeen.contains(k.id);
					String lt = seen ? "Lesson" : "New lesson";
					g.setFont(Theme.font(10, true));
					int lw = g.getFontMetrics().stringWidth(lt) + 14;
					Rectangle lr = new Rectangle(bxx, py + 27, lw, 13);
					rows.add(rows.size() - 1, new Object[] { lr, "lesson:" + k.id });
					Viz.box(g, lr.x, lr.y, lr.width, lr.height, 6, seen ? new Color(40, 54, 78) : Theme.mix(sec.color, Theme.BG, 0.35), null, 1);
					g.setColor(seen ? new Color(186, 198, 214) : Theme.TEXT);
					g.drawString(lt, lr.x + 7, lr.y + 10);
				}
				py += 46;
			}
			for (String key : t.code)
			{
				Problem p = ProblemBank.get(key);
				if (p == null)
				{
					continue;
				}
				Rectangle r = new Rectangle(px - 8, py, w - 24, 34);
				rows.add(new Object[] { r, key });
				Viz.box(g, r.x, r.y, r.width, r.height, 10, new Color(24, 36, 58), new Color(60, 90, 140), 1);
				g.setFont(Theme.mono(12));
				g.setColor(new Color(147, 197, 253));
				g.drawString("</>", px + 2, py + 22);
				g.setFont(Theme.font(13, true));
				g.setColor(Theme.TEXT);
				g.drawString(Viz.clip("Code: " + p.title, 30), px + 32, py + 22);
				int st = progress.status(p.key);
				g.setFont(Theme.font(11, true));
				g.setColor(st >= 3 ? Theme.GOOD : Theme.MUTED);
				String s = st >= 3 ? "Solved" : "Java";
				g.drawString(s, r.x + r.width - 10 - g.getFontMetrics().stringWidth(s), py + 22);
				py += 40;
			}
			// boss row
			boolean ready = mastery.bossReady(t);
			boolean beaten = mastery.bossBeaten(t);
			Rectangle br = new Rectangle(px - 8, py + 4, w - 24, 40);
			rows.add(new Object[] { br, "boss" });
			Viz.box(g, br.x, br.y, br.width, br.height, 10, new Color(60, 30, 38), beaten ? Theme.GOLD : Theme.BAD, 1.4f);
			skull(g, px + 10, br.getCenterY(), beaten ? Theme.GOLD : ready ? Theme.TEXT : new Color(130, 110, 120));
			g.setFont(Theme.font(13, true));
			g.setColor(Theme.TEXT);
			String bl = t.speed() ? "Boss: " + t.bossTarget() + " mixed in 60 s" : "Boss exam: 80% with no help";
			g.drawString(bl, px + 28, (int) br.getCenterY() + 5);
			g.setFont(Theme.font(10, true));
			String tag = beaten ? "BEATEN" : ready ? "READY" : "all skills 60%+";
			g.setColor(beaten ? Theme.GOLD : ready ? Theme.BAD : Theme.MUTED);
			g.drawString(tag, br.x + br.width - 10 - g.getFontMetrics().stringWidth(tag), (int) br.getCenterY() + 4);
			py += 58;
			// play button
			boolean fight = unlocked && ready && !beaten;
			Course.Skill nx = mastery.next(t);
			playBox = new Rectangle(px - 8, py, w - 24, 48);
			double pulse = fight ? 0.5 + 0.5 * Math.sin(secs * 4) : 0;
			Viz.box(g, playBox.x, playBox.y, playBox.width, playBox.height, 14, !unlocked ? Theme.GRAY : fight ? Theme.mix(Theme.BAD.darker(), Theme.BAD, pulse * 0.5) : Theme.mix(sec.color, Theme.BG, 0.45), null, 1);
			String label = !unlocked ? "Locked" : fight ? "Fight the boss  (Enter)" : "Practice " + (nx == null ? "" : nx.name) + "  (Enter)";
			Viz.center(g, Viz.clip(label, 40), playBox.getCenterX(), playBox.getCenterY(), 15, false, Theme.TEXT, playBox.width - 16);
			py += 56;
			if (!t.speed() && unlocked)
			{
				Rectangle rr = new Rectangle(px - 8, py, w - 24, 36);
				rows.add(new Object[] { rr, "review" });
				int learned = mastery.learnedCount(t);
				Viz.box(g, rr.x, rr.y, rr.width, rr.height, 12, learned == 0 ? new Color(30, 40, 58) : Theme.CARD2, null, 1);
				String rl = learned == 0 ? "Mixed review: learn a skill first" : learned < t.skills.size() ? "Mixed review of your " + learned + " learned skills  (R)" : "Mixed review of the topic  (R)";
				Viz.center(g, rl, rr.getCenterX(), rr.getCenterY(), 13, false, learned == 0 ? Theme.MUTED : Theme.TEXT, rr.width - 16);
				py += 44;
			}
			py += 10;
			g.setFont(Theme.font(12, false));
			g.setColor(Theme.MUTED);
			String[] legend = { "Click a skill to practice it. Ring: topic mastery.", "Skull: the boss. It opens when every skill is 60%+;", "  beat it to unlock the topics below. Crown: beaten.",
					"Bronze, Silver, Gold: boss beaten, all 80%+, all 100%." };
			for (String l : legend)
			{
				if (py > y + h - 12)
				{
					break;
				}
				g.drawString(l, px, py);
				py += 17;
			}
		}

		private void lock(Graphics2D g, double x, double y, Color c)
		{
			g.setColor(c);
			g.setStroke(new BasicStroke(2.4f));
			g.draw(new Arc2D.Double(x - 7, y - 13, 14, 14, 0, 180, Arc2D.OPEN));
			g.setStroke(new BasicStroke(1));
			g.fill(new java.awt.geom.RoundRectangle2D.Double(x - 10, y - 6, 20, 15, 4, 4));
		}

		private void skull(Graphics2D g, double x, double y, Color c)
		{
			g.setColor(c);
			g.fill(new Ellipse2D.Double(x - 6.5, y - 7, 13, 11));
			g.fill(new java.awt.geom.RoundRectangle2D.Double(x - 4, y + 1, 8, 6, 2, 2));
			g.setColor(new Color(20, 26, 38));
			g.fill(new Ellipse2D.Double(x - 4.5, y - 4, 3.6, 3.6));
			g.fill(new Ellipse2D.Double(x + 0.9, y - 4, 3.6, 3.6));
		}

		private void crown(Graphics2D g, double x, double y, Color c)
		{
			Path2D p = new Path2D.Double();
			p.moveTo(x - 9, y + 6);
			p.lineTo(x - 9, y - 4);
			p.lineTo(x - 4.5, y + 1);
			p.lineTo(x, y - 7);
			p.lineTo(x + 4.5, y + 1);
			p.lineTo(x + 9, y - 4);
			p.lineTo(x + 9, y + 6);
			p.closePath();
			g.setColor(new Color(60, 46, 10));
			g.fill(new Ellipse2D.Double(x - 12, y - 12, 24, 24));
			g.setColor(c);
			g.fill(p);
		}
	}
}
