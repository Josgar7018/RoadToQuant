package roadToQuant;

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
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.JComponent;
import javax.swing.JPanel;
import javax.swing.KeyStroke;

/** Your numbers: rank, records, badges, editor themes, solved by topic, minutes per day. */
final class StatsScreen extends Screen {

	private static final long serialVersionUID = 1L;

	private final Rewards r;

	StatsScreen(App app)
	{
		super(app);
		r = app.rewards();
		JPanel top = new JPanel(new BorderLayout());
		top.setOpaque(false);
		top.setBorder(BorderFactory.createEmptyBorder(14, 20, 10, 20));
		JPanel lt = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
		lt.setOpaque(false);
		GameButton back = new GameButton("◀  Home", Theme.GRAY, e -> app.showTitle());
		back.setPreferredSize(new Dimension(110, 40));
		lt.add(back);
		lt.add(Box.createHorizontalStrut(16));
		lt.add(Ui.label("Stats & Badges", Theme.font(24, true), Theme.TEXT));
		top.add(lt, BorderLayout.WEST);
		JPanel rt = new JPanel(new FlowLayout(FlowLayout.RIGHT, 0, 0));
		rt.setOpaque(false);
		rt.add(new Hud(r));
		top.add(rt, BorderLayout.EAST);
		add(top, BorderLayout.NORTH);
		add(Theme.scroll(new Board(), Theme.BG), BorderLayout.CENTER);
		key(KeyStroke.getKeyStroke(KeyEvent.VK_ESCAPE, 0), "back", app::showTitle);
	}

	/** Everything drawn by hand on one scrolling board. Theme swatches are clickable. */
	private final class Board extends JComponent {
		private static final long serialVersionUID = 1L;
		private final List<Rectangle> swatches = new ArrayList<>();

		Board()
		{
			addMouseListener(new MouseAdapter() {
				@Override
				public void mouseClicked(MouseEvent e)
				{
					for (int i = 0; i < swatches.size(); i++)
					{
						if (swatches.get(i).contains(e.getPoint()) && r.themeUnlocked(Rewards.THEMES[i]))
						{
							r.setTheme(Rewards.THEMES[i]);
							Sound.play("loot");
							app.saveAll();
							repaint();
						}
					}
				}
			});
			addMouseMotionListener(new MouseAdapter() {
				@Override
				public void mouseMoved(MouseEvent e)
				{
					boolean over = false;
					for (Rectangle s : swatches)
					{
						over |= s.contains(e.getPoint());
					}
					setCursor(Cursor.getPredefinedCursor(over ? Cursor.HAND_CURSOR : Cursor.DEFAULT_CURSOR));
				}
			});
		}

		@Override
		public Dimension getPreferredSize()
		{
			int cols = Math.max(3, (getWidth() - 60) / 250);
			int badgeRows = (Rewards.BADGES.size() + cols - 1) / cols;
			return new Dimension(1000, 150 + 230 + 120 + badgeRows * 64 + 80 + ProblemBank.CATEGORIES.length * 30 + 60 + 230);
		}

		private int section(Graphics2D g, String title, int x, int y)
		{
			g.setColor(Theme.ACCENT);
			g.setFont(Theme.font(17, true));
			g.drawString(title, x, y);
			return y + 14;
		}

		@Override
		protected void paintComponent(Graphics g0)
		{
			Graphics2D g = Theme.smooth(g0.create());
			g.setColor(Theme.BG);
			g.fillRect(0, 0, getWidth(), getHeight());
			int w = getWidth();
			int x = 30;
			int y = 16;
			// big numbers
			String[][] big = { { String.format("%,d", r.xp), "total XP  ·  level " + r.level() }, { String.valueOf(progress.solvedCount()), "solved of " + ProblemBank.all().size() },
					{ String.valueOf(progress.masteredCount()), "mastered" }, { String.valueOf(r.streakNow()), "day streak  (best " + r.bestStreak + ")" },
					{ Stopwatch.human(progress.totalMs()), "time on problems" } };
			int cw = Math.max(150, (w - 60 - 4 * 14) / 5);
			int bx = x;
			for (String[] b : big)
			{
				g.setColor(Theme.CARD);
				g.fillRoundRect(bx, y, cw, 92, 16, 16);
				g.setColor(Theme.TEXT);
				g.setFont(Theme.font(30, true));
				g.drawString(b[0], bx + 18, y + 48);
				g.setColor(Theme.MUTED);
				g.setFont(Theme.font(13, false));
				g.drawString(b[1], bx + 18, y + 76);
				bx += cw + 14;
			}
			y += 132;
			// rank ladder
			y = section(g, "Rank", x, y);
			int lw = (w - 60) / Rewards.RANKS.length;
			for (int i = 0; i < Rewards.RANKS.length; i++)
			{
				int cx = x + i * lw + lw / 2;
				boolean have = r.rank() >= i;
				Icons.emblem(g, cx, y + 42, 26, i, have ? (i == r.rank() ? r.level() : Math.max(1, rankStart(i))) : rankStart(i));
				if (!have)
				{
					g.setColor(new Color(15, 23, 36, 170));
					g.fillOval(cx - 30, y + 12, 60, 60);
				}
				g.setFont(Theme.font(12, true));
				FontMetrics fm = g.getFontMetrics();
				g.setColor(have ? Rewards.rankColor(i) : Theme.MUTED);
				g.drawString(Rewards.RANKS[i], cx - fm.stringWidth(Rewards.RANKS[i]) / 2, y + 90);
				g.setFont(Theme.font(11, false));
				fm = g.getFontMetrics();
				String lv = "level " + rankStart(i);
				g.setColor(Theme.MUTED);
				g.drawString(lv, cx - fm.stringWidth(lv) / 2, y + 104);
			}
			y += 132;
			// records
			y = section(g, "Personal records", x, y);
			String[][] rec = { { String.valueOf(r.bestCombo), "best combo" }, { String.valueOf(r.bestDrillStreak), "best drill streak" },
					{ String.valueOf(r.bestDayXp), "most XP in a day" }, { String.valueOf(r.jackpots), "jackpots" }, { String.valueOf(r.cleanRecalls), "clean recalls" },
					{ String.valueOf(r.freezes()), "streak freezes" } };
			int rw = (w - 60 - 5 * 10) / 6;
			for (int i = 0; i < rec.length; i++)
			{
				int rx = x + i * (rw + 10);
				g.setColor(Theme.CARD);
				g.fillRoundRect(rx, y + 4, rw, 64, 14, 14);
				g.setFont(Theme.font(22, true));
				g.setColor(Theme.GOLD);
				g.drawString(rec[i][0], rx + 14, y + 36);
				g.setFont(Theme.font(12, false));
				g.setColor(Theme.MUTED);
				g.drawString(rec[i][1], rx + 14, y + 56);
			}
			y += 100;
			// badges
			y = section(g, "Badges  " + r.badges.size() + " / " + Rewards.BADGES.size(), x, y);
			int cols = Math.max(3, (w - 60) / 250);
			int bw2 = (w - 60 - (cols - 1) * 10) / cols;
			for (int i = 0; i < Rewards.BADGES.size(); i++)
			{
				Rewards.Badge b = Rewards.BADGES.get(i);
				boolean have = r.has(b.id);
				int col = i % cols;
				int row = i / cols;
				int ax = x + col * (bw2 + 10);
				int ay = y + 4 + row * 64;
				g.setColor(have ? Theme.mix(Theme.CARD, Theme.GOLD, 0.12) : Theme.CARD);
				g.fillRoundRect(ax, ay, bw2, 56, 12, 12);
				if (have)
				{
					Icons.star(g, ax + 26, ay + 28, 14, Theme.GOLD);
				}
				else
				{
					Icons.star(g, ax + 26, ay + 28, 14, new Color(60, 74, 98));
				}
				g.setFont(Theme.font(14, true));
				g.setColor(have ? Theme.TEXT : Theme.MUTED);
				g.drawString(clip(g, b.name, bw2 - 60), ax + 50, ay + 24);
				g.setFont(Theme.font(12, false));
				g.setColor(Theme.MUTED);
				g.drawString(clip(g, b.desc, bw2 - 60), ax + 50, ay + 42);
			}
			y += 4 + ((Rewards.BADGES.size() + cols - 1) / cols) * 64 + 30;
			// themes
			y = section(g, "Editor themes  (unlock by leveling up, or from loot drops)", x, y);
			swatches.clear();
			int sw = Math.min(150, (w - 60 - 5 * 12) / 6);
			for (int i = 0; i < Rewards.THEMES.length; i++)
			{
				String t = Rewards.THEMES[i];
				int sx = x + i * (sw + 12);
				Rectangle rect = new Rectangle(sx, y + 6, sw, 70);
				swatches.add(rect);
				Color saveE = Theme.EDITOR;
				Color saveG = Theme.GLOW;
				Theme.applyCosmetic(t);
				Color ed = Theme.EDITOR;
				Color gl = Theme.GLOW;
				Theme.EDITOR = saveE;
				Theme.GLOW = saveG;
				boolean have = r.themeUnlocked(t);
				g.setColor(ed);
				g.fillRoundRect(rect.x, rect.y, rect.width, rect.height, 12, 12);
				g.setColor(gl);
				g.fillRoundRect(rect.x + 10, rect.y + 12, rect.width / 2, 6, 6, 6);
				g.setColor(CodeEditor.C_KEYWORD);
				g.fillRoundRect(rect.x + 10, rect.y + 24, rect.width / 3, 6, 6, 6);
				g.setColor(CodeEditor.C_STRING);
				g.fillRoundRect(rect.x + 18, rect.y + 36, rect.width / 2, 6, 6, 6);
				if (t.equals(r.theme()))
				{
					g.setColor(Theme.GOOD);
					g.setStroke(new java.awt.BasicStroke(3));
					g.drawRoundRect(rect.x, rect.y, rect.width, rect.height, 12, 12);
					g.setStroke(new java.awt.BasicStroke(1));
				}
				if (!have)
				{
					g.setColor(new Color(15, 23, 36, 190));
					g.fillRoundRect(rect.x, rect.y, rect.width, rect.height, 12, 12);
				}
				g.setFont(Theme.font(13, true));
				g.setColor(have ? Theme.TEXT : Theme.MUTED);
				g.drawString(t, rect.x + 10, rect.y + 62);
				if (!have)
				{
					g.setFont(Theme.font(11, false));
					g.drawString("level " + Rewards.THEME_LEVEL[i], rect.x + rect.width - 52, rect.y + 62);
				}
			}
			y += 110;
			// by topic
			y = section(g, "By topic", x, y);
			int barX = x + 230;
			int barW = Math.max(200, w - barX - 160);
			for (String cat : ProblemBank.CATEGORIES)
			{
				List<Problem> ps = ProblemBank.inCategory(cat);
				int solved = 0;
				int mastered = 0;
				for (Problem p : ps)
				{
					int lv = progress.rec(p.key).level;
					solved += lv > 0 ? 1 : 0;
					mastered += lv >= 3 ? 1 : 0;
				}
				g.setColor(Theme.TEXT);
				g.setFont(Theme.font(14, false));
				g.drawString(cat, x, y + 19);
				g.setColor(Theme.CARD);
				g.fillRoundRect(barX, y + 8, barW, 14, 14, 14);
				if (!ps.isEmpty())
				{
					g.setColor(Theme.GOOD);
					g.fillRoundRect(barX, y + 8, barW * solved / ps.size(), 14, 14, 14);
					g.setColor(Theme.ACCENT);
					g.fillRoundRect(barX, y + 8, barW * mastered / ps.size(), 14, 14, 14);
				}
				g.setColor(Theme.MUTED);
				g.drawString(solved + " / " + ps.size() + (mastered > 0 ? "  (" + mastered + " mastered)" : ""), barX + barW + 12, y + 20);
				y += 30;
			}
			y += 34;
			// last 14 days
			y = section(g, "Last 14 days (XP)", x, y);
			int max = Rewards.DAILY_GOAL;
			LocalDate today = progress.today();
			for (int d = 13; d >= 0; d--)
			{
				max = Math.max(max, r.dayXp.getOrDefault(today.minusDays(d).toString(), 0));
			}
			int chartH = 120;
			int colW = Math.max(30, (w - 60) / 14);
			int goalY = y + chartH - chartH * Rewards.DAILY_GOAL / max;
			for (int d = 13; d >= 0; d--)
			{
				LocalDate day = today.minusDays(d);
				int dxp = r.dayXp.getOrDefault(day.toString(), 0);
				int cx = x + (13 - d) * colW;
				int h = chartH * dxp / max;
				g.setColor(Theme.CARD);
				g.fillRoundRect(cx + 4, y, colW - 8, chartH, 8, 8);
				g.setColor(dxp >= Rewards.DAILY_GOAL ? Theme.WARN : Theme.BLUE);
				if (h > 0)
				{
					g.fillRoundRect(cx + 4, y + chartH - h, colW - 8, h, 8, 8);
				}
				g.setColor(Theme.MUTED);
				g.setFont(Theme.font(11, false));
				String lab = d == 0 ? "today" : day.getMonthValue() + "/" + day.getDayOfMonth();
				FontMetrics fm = g.getFontMetrics();
				g.drawString(lab, cx + (colW - fm.stringWidth(lab)) / 2, y + chartH + 16);
				if (dxp > 0)
				{
					String t = String.valueOf(dxp);
					g.setColor(Theme.TEXT);
					g.drawString(t, cx + (colW - fm.stringWidth(t)) / 2, Math.max(y + 12, y + chartH - h - 4));
				}
			}
			g.setColor(new Color(242, 181, 68, 150));
			g.drawLine(x, goalY, x + 14 * colW, goalY);
			g.setFont(Theme.font(11, true));
			g.drawString("goal", x + 14 * colW + 6, goalY + 4);
			g.dispose();
		}

		private int rankStart(int i)
		{
			int[] s = { 1, 4, 8, 12, 16, 21, 26, 32 };
			return s[i];
		}

		private String clip(Graphics2D g, String s, int width)
		{
			FontMetrics fm = g.getFontMetrics();
			String t = s;
			while (t.length() > 3 && fm.stringWidth(t) > width)
			{
				t = t.substring(0, t.length() - 2);
			}
			return t.length() < s.length() ? t + "…" : s;
		}
	}
}
