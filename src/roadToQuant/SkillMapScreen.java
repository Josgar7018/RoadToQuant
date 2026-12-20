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

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.JComponent;
import javax.swing.JPanel;
import javax.swing.KeyStroke;
import javax.swing.Timer;

/** The skill tree: topics light up as you solve them, bosses guard the way down, and clicking a topic lets you play it. */
final class SkillMapScreen extends Screen {

	private static final long serialVersionUID = 1L;

	private final MapView board = new MapView();
	private final Starfield stars = new Starfield(200, 31);
	private final long born = System.currentTimeMillis();
	private final Timer anim = new Timer(33, e -> board.repaint());
	private final List<String> topics = new ArrayList<>(SkillTree.POS.keySet());
	private String selected;
	private String hover;
	private final java.util.Map<String, Rectangle> nodeBoxes = new HashMap<>();
	private final List<Object[]> rows = new ArrayList<>();
	private Rectangle playBox;
	private Rectangle lessonBox;
	private Rectangle javaBox;

	SkillMapScreen(App app)
	{
		super(app);
		setBackground(Theme.BG);
		JPanel top = new JPanel(new BorderLayout());
		top.setOpaque(false);
		top.setBorder(BorderFactory.createEmptyBorder(14, 20, 6, 20));
		JPanel lt = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
		lt.setOpaque(false);
		GameButton back = new GameButton("◀  Home", Theme.GRAY, e -> app.showTitle());
		back.setPreferredSize(new Dimension(110, 40));
		back.setFocusable(false);
		lt.add(back);
		lt.add(Box.createHorizontalStrut(16));
		lt.add(Ui.label("Skill Map", Theme.font(24, true), Theme.TEXT));
		lt.add(Box.createHorizontalStrut(16));
		lt.add(Ui.label("Bosses " + SkillTree.bossesDefeated(progress) + " / 17   ·   Solved " + progress.solvedCount() + " / 75", Theme.font(14, false), Theme.MUTED));
		top.add(lt, BorderLayout.WEST);
		JPanel rt = new JPanel(new FlowLayout(FlowLayout.RIGHT, 0, 0));
		rt.setOpaque(false);
		rt.add(new Hud(app.rewards()));
		top.add(rt, BorderLayout.EAST);
		add(top, BorderLayout.NORTH);
		add(board, BorderLayout.CENTER);
		Problem next = progress.next(ProblemBank.roadmap()).problem;
		selected = next == null ? topics.get(0) : next.category;
		key(KeyStroke.getKeyStroke(KeyEvent.VK_ESCAPE, 0), "back", app::showTitle);
		key(KeyStroke.getKeyStroke(KeyEvent.VK_ENTER, 0), "play", this::playSelected);
		key(KeyStroke.getKeyStroke(KeyEvent.VK_K, 0), "lesson", () -> app.codingLesson(selected));
		key(KeyStroke.getKeyStroke(KeyEvent.VK_J, 0), "java", () -> app.codingLesson("java"));
		key(KeyStroke.getKeyStroke(KeyEvent.VK_RIGHT, 0), "r", () -> move(1));
		key(KeyStroke.getKeyStroke(KeyEvent.VK_DOWN, 0), "d", () -> move(1));
		key(KeyStroke.getKeyStroke(KeyEvent.VK_LEFT, 0), "l", () -> move(-1));
		key(KeyStroke.getKeyStroke(KeyEvent.VK_UP, 0), "u", () -> move(-1));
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
		int i = topics.indexOf(selected);
		selected = topics.get((i + d + topics.size()) % topics.size());
		Sound.play("click");
		board.repaint();
	}

	void playSelected()
	{
		Problem p = SkillTree.next(progress, selected);
		if (p != null)
		{
			open(p);
		}
	}

	private void open(Problem p)
	{
		boolean recall = progress.rec(p.key).level > 0;
		boolean boss = SkillTree.isBoss(p);
		app.startProblem(p, recall);
		if (boss && progress.rec(p.key).level == 0 && app.fx() != null)
		{
			Sound.play("rankup");
			app.fx().banner("BOSS FIGHT", p.title, Theme.BAD);
		}
	}

	String selected()
	{
		return selected;
	}

	void select(String t)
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
					for (java.util.Map.Entry<String, Rectangle> n : nodeBoxes.entrySet())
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
					if (lessonBox != null && lessonBox.contains(e.getPoint()))
					{
						app.codingLesson(selected);
						return;
					}
					if (javaBox != null && javaBox.contains(e.getPoint()))
					{
						app.codingLesson("java");
						return;
					}
					for (Object[] r : rows)
					{
						if (((Rectangle) r[0]).contains(e.getPoint()))
						{
							open((Problem) r[1]);
							return;
						}
					}
				}

				@Override
				public void mouseMoved(MouseEvent e)
				{
					String h = null;
					for (java.util.Map.Entry<String, Rectangle> n : nodeBoxes.entrySet())
					{
						if (n.getValue().contains(e.getPoint()))
						{
							h = n.getKey();
						}
					}
					boolean link = h != null || (playBox != null && playBox.contains(e.getPoint())) || (lessonBox != null && lessonBox.contains(e.getPoint())) || (javaBox != null && javaBox.contains(e.getPoint()));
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
			int panelW = 360;
			int mw = W - panelW - 30;
			int top = 46;
			double rowH = (H - top - 56) / (double) (SkillTree.rows() - 1);
			java.util.Map<String, double[]> at = new HashMap<>();
			for (String t : topics)
			{
				double[] p = SkillTree.POS.get(t);
				at.put(t, new double[] { 30 + p[0] * (mw - 60), top + p[1] * rowH });
			}
			// edges
			for (String t : topics)
			{
				for (String par : SkillTree.PARENTS.get(t))
				{
					double[] a = at.get(par);
					double[] b = at.get(t);
					boolean open = SkillTree.bossDefeated(progress, par);
					if (open)
					{
						g.setColor(new Color(73, 198, 182, 140));
						g.setStroke(new BasicStroke(3f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
						g.draw(new Line2D.Double(a[0], a[1] + 30, b[0], b[1] - 30));
						// energy flowing down the path
						for (int k = 0; k < 3; k++)
						{
							double f = ((secs * 0.45 + k / 3.0) % 1.0);
							double px = a[0] + (b[0] - a[0]) * f;
							double py = a[1] + 30 + (b[1] - a[1] - 60) * f;
							g.setColor(new Color(160, 255, 240, (int) (200 * Math.sin(Math.PI * f))));
							g.fill(new Ellipse2D.Double(px - 3, py - 3, 6, 6));
						}
					}
					else
					{
						g.setColor(new Color(60, 74, 98));
						g.setStroke(new BasicStroke(2f, BasicStroke.CAP_BUTT, BasicStroke.JOIN_MITER, 10f, new float[] { 6, 6 }, 0));
						g.draw(new Line2D.Double(a[0], a[1] + 30, b[0], b[1] - 30));
					}
					g.setStroke(new BasicStroke(1));
				}
			}
			// nodes
			nodeBoxes.clear();
			for (String t : topics)
			{
				double[] c = at.get(t);
				node(g, t, c[0], c[1], secs);
				nodeBoxes.put(t, new Rectangle((int) c[0] - 44, (int) c[1] - 34, 88, 82));
			}
			panel(g, W - panelW - 10, 10, panelW, H - 20, secs);
			g.dispose();
		}

		private void node(Graphics2D g, String t, double x, double y, double secs)
		{
			boolean unlocked = SkillTree.unlocked(progress, t);
			int total = ProblemBank.inCategory(t).size();
			int solved = SkillTree.solved(progress, t);
			String tier = SkillTree.tier(progress, t);
			boolean sel = t.equals(selected);
			boolean hov = t.equals(hover);
			double r = 28;
			if (sel)
			{
				double pulse = 0.5 + 0.5 * Math.sin(secs * 3);
				g.setColor(new Color(73, 198, 182, (int) (60 + 60 * pulse)));
				g.fill(new Ellipse2D.Double(x - r - 10, y - r - 10, 2 * r + 20, 2 * r + 20));
			}
			Color tc = "Gold".equals(tier) ? Theme.GOLD : "Silver".equals(tier) ? new Color(203, 213, 225) : "Bronze".equals(tier) ? new Color(205, 127, 50) : null;
			g.setColor(unlocked ? Theme.CARD2 : new Color(22, 30, 44));
			g.fill(new Ellipse2D.Double(x - r, y - r, 2 * r, 2 * r));
			// progress ring
			g.setStroke(new BasicStroke(5f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
			g.setColor(new Color(40, 54, 78));
			g.draw(new Ellipse2D.Double(x - r, y - r, 2 * r, 2 * r));
			if (solved > 0)
			{
				g.setColor(tc != null ? tc : Theme.GOOD);
				g.draw(new Arc2D.Double(x - r, y - r, 2 * r, 2 * r, 90, -360.0 * solved / Math.max(1, total), Arc2D.OPEN));
			}
			g.setStroke(new BasicStroke(1));
			if (hov || sel)
			{
				g.setColor(Theme.ACCENT);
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
				Viz.center(g, solved + "/" + total, x, y, 15, false, Theme.TEXT, 2 * r - 6);
			}
			// boss badge
			Problem b = SkillTree.boss(t);
			if (b != null)
			{
				double bx = x + r * 0.78;
				double by = y - r * 0.78;
				if (SkillTree.bossDefeated(progress, t))
				{
					crown(g, bx, by, Theme.GOLD);
				}
				else if (unlocked && SkillTree.bossReady(progress, t))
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
			}
			g.setFont(Theme.font(12, true));
			FontMetrics m = g.getFontMetrics();
			String label = t.replace(" Dynamic Programming", " DP");
			g.setColor(unlocked ? Theme.TEXT : new Color(110, 122, 146));
			g.drawString(label, (float) (x - m.stringWidth(label) / 2.0), (float) (y + r + 17));
			if (tc != null)
			{
				g.setFont(Theme.font(10, true));
				g.setColor(tc);
				FontMetrics tm = g.getFontMetrics();
				g.drawString(tier.toUpperCase(), (float) (x - tm.stringWidth(tier.toUpperCase()) / 2.0), (float) (y + r + 30));
			}
		}

		private void panel(Graphics2D g, int x, int y, int w, int h, double secs)
		{
			Viz.box(g, x, y, w, h, 18, new Color(27, 38, 56, 235), Theme.LINE, 1);
			String t = selected;
			boolean unlocked = SkillTree.unlocked(progress, t);
			int px = x + 20;
			int py = y + 34;
			g.setFont(Theme.font(20, true));
			g.setColor(Theme.TEXT);
			g.drawString(t, px, py);
			py += 22;
			g.setFont(Theme.font(13, false));
			g.setColor(Theme.MUTED);
			String tier = SkillTree.tier(progress, t);
			g.drawString(SkillTree.solved(progress, t) + " of " + ProblemBank.inCategory(t).size() + " solved" + (tier.isEmpty() ? "" : "   ·   " + tier + " tier"), px, py);
			py += 18;
			if (!unlocked)
			{
				StringBuilder need = new StringBuilder();
				for (String p : SkillTree.PARENTS.get(t))
				{
					if (!SkillTree.bossDefeated(progress, p))
					{
						need.append(need.length() == 0 ? "" : " and ").append(p);
					}
				}
				g.setColor(Theme.WARN);
				for (String l : AnimCanvas.wrap(g.getFontMetrics(), "Locked: beat the " + need + " boss to unlock it. You can still play it from All Problems.", w - 40))
				{
					py += 18;
					g.drawString(l, px, py);
				}
				py += 6;
			}
			py += 12;
			rows.clear();
			Problem boss = SkillTree.boss(t);
			for (Problem p : ProblemBank.inCategory(t))
			{
				boolean isBoss = p == boss;
				Progress.Rec rec = progress.rec(p.key);
				Rectangle r = new Rectangle(px - 8, py, w - 24, 38);
				rows.add(new Object[] { r, p });
				Color bg = isBoss ? new Color(60, 30, 38) : Theme.CARD;
				Viz.box(g, r.x, r.y, r.width, r.height, 10, bg, isBoss ? (SkillTree.bossDefeated(progress, t) ? Theme.GOLD : Theme.BAD) : null, 1.4f);
				int st = progress.status(p.key);
				g.setColor(st == 0 ? Theme.GRAY : Progress.statusColor(st));
				g.fill(new Ellipse2D.Double(px + 2, py + 14, 10, 10));
				g.setFont(Theme.font(13, true));
				g.setColor(Theme.TEXT);
				String name = Viz.clip(p.num + ". " + p.title, isBoss ? 30 : 36);
				g.drawString(name, px + 20, py + 24);
				if (isBoss)
				{
					String tag = SkillTree.bossDefeated(progress, t) ? "BEATEN" : SkillTree.bossReady(progress, t) ? "BOSS" : "BOSS (locked)";
					g.setFont(Theme.font(10, true));
					FontMetrics m = g.getFontMetrics();
					g.setColor(SkillTree.bossDefeated(progress, t) ? Theme.GOLD : Theme.BAD);
					g.drawString(tag, r.x + r.width - m.stringWidth(tag) - 10, py + 24);
				}
				else
				{
					g.setFont(Theme.font(11, true));
					g.setColor(Theme.difficulty(p.difficulty));
					FontMetrics m = g.getFontMetrics();
					g.drawString(rec.level >= 3 ? "Mastered" : p.difficulty, r.x + r.width - m.stringWidth(rec.level >= 3 ? "Mastered" : p.difficulty) - 10, py + 24);
				}
				py += 44;
			}
			py += 10;
			Problem next = SkillTree.next(progress, t);
			boolean fight = next != null && next == boss && progress.rec(next.key).level == 0;
			playBox = new Rectangle(px - 8, py, w - 24, 50);
			double pulse = fight ? 0.5 + 0.5 * Math.sin(secs * 4) : 0;
			Viz.box(g, playBox.x, playBox.y, playBox.width, playBox.height, 14, fight ? Theme.mix(Theme.BAD.darker(), Theme.BAD, pulse * 0.5) : Theme.ACCENT.darker(), null, 1);
			String label = next == null ? "" : fight ? "Fight the boss  (Enter)" : (progress.rec(next.key).level > 0 ? "Review " : "Play ") + next.title + "  (Enter)";
			Viz.center(g, Viz.clip(label, 38), playBox.getCenterX(), playBox.getCenterY(), 15, false, Theme.TEXT, playBox.width - 16);
			py += 58;
			lessonBox = null;
			javaBox = null;
			if (Lessons.forCategory(t) != null)
			{
				boolean seen = app.mastery().lessonsSeen.contains("coding:" + t);
				int lw = (w - 24) * 62 / 100;
				lessonBox = new Rectangle(px - 8, py, lw, 34);
				Viz.box(g, lessonBox.x, lessonBox.y, lessonBox.width, lessonBox.height, 12, seen ? Theme.CARD2 : new Color(91, 33, 182), null, 1);
				Viz.center(g, (seen ? "Pattern lesson" : "New: pattern lesson") + "  (K)", lessonBox.getCenterX(), lessonBox.getCenterY(), 13, false, Theme.TEXT, lessonBox.width - 12);
				javaBox = new Rectangle(px - 8 + lw + 8, py, (w - 24) - lw - 8, 34);
				Viz.box(g, javaBox.x, javaBox.y, javaBox.width, javaBox.height, 12, Theme.CARD2, null, 1);
				Viz.center(g, "Java toolkit  (J)", javaBox.getCenterX(), javaBox.getCenterY(), 13, false, Theme.TEXT, javaBox.width - 12);
				py += 44;
			}
			py += 8;
			g.setFont(Theme.font(12, false));
			g.setColor(Theme.MUTED);
			String[] legend = { "Ring: how much of the topic you've solved.", "Skull: the topic boss (its hardest problem). It opens", "  once the rest of the topic is solved. Beat it to unlock", "  the topics below. Crown: boss beaten.", "Bronze, Silver, Gold: all solved, recalled, mastered." };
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
