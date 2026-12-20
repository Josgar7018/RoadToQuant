package roadToQuant;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.FontMetrics;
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
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.KeyStroke;

/** All 75 problems by topic, with your status on each. Click one to open it. */
final class ListScreen extends Screen {

	private static final long serialVersionUID = 1L;

	private static final String[] FILTERS = { "All", "Not solved", "Due", "Flagged" };
	private static int filter;   // remembered while the game is open

	private final ListView view;
	private final List<GameButton> filterButtons = new ArrayList<>();

	ListScreen(App app)
	{
		super(app);
		JPanel top = new JPanel(new BorderLayout());
		top.setOpaque(false);
		top.setBorder(BorderFactory.createEmptyBorder(14, 20, 10, 20));
		JPanel leftTop = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
		leftTop.setOpaque(false);
		GameButton back = new GameButton("◀  Home", Theme.GRAY, e -> app.showTitle());
		back.setPreferredSize(new Dimension(110, 40));
		leftTop.add(back);
		leftTop.add(Box.createHorizontalStrut(16));
		leftTop.add(Ui.label("All problems", Theme.font(24, true), Theme.TEXT));
		leftTop.add(Box.createHorizontalStrut(14));
		leftTop.add(Ui.label(progress.solvedCount() + " / " + ProblemBank.all().size() + " solved", Theme.font(15, false), Theme.MUTED));
		top.add(leftTop, BorderLayout.WEST);
		JPanel hudRow = new JPanel(new FlowLayout(FlowLayout.CENTER, 0, 0));
		hudRow.setOpaque(false);
		hudRow.add(new Hud(app.rewards()));
		top.add(hudRow, BorderLayout.CENTER);
		JPanel filters = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
		filters.setOpaque(false);
		for (int i = 0; i < FILTERS.length; i++)
		{
			final int f = i;
			GameButton b = new GameButton(FILTERS[i], Theme.CARD2, e -> setFilter(f));
			b.setFont(Theme.font(14, true));
			b.setPreferredSize(new Dimension(i == 1 ? 120 : 96, 36));
			filterButtons.add(b);
			filters.add(b);
		}
		top.add(filters, BorderLayout.EAST);
		add(top, BorderLayout.NORTH);

		view = new ListView();
		JScrollPane sp = Theme.scroll(view, Theme.BG);
		add(sp, BorderLayout.CENTER);

		JPanel foot = new JPanel(new FlowLayout(FlowLayout.LEFT, 14, 8));
		foot.setOpaque(false);
		foot.setBorder(BorderFactory.createEmptyBorder(0, 10, 6, 10));
		for (int s = 0; s < Progress.STATUS.length; s++)
		{
			foot.add(new Ui.Chip(Progress.STATUS[s], Progress.statusColor(s), false));
		}
		foot.add(new Ui.Chip("★ flagged", Theme.GOLD, false));
		foot.add(Ui.label("Solved problems open in recall mode: blank editor, no hints.", Theme.font(13, false), Theme.MUTED));
		add(foot, BorderLayout.SOUTH);

		key(KeyStroke.getKeyStroke(KeyEvent.VK_ESCAPE, 0), "back", app::showTitle);
		setFilter(filter);
	}

	private void setFilter(int f)
	{
		filter = f;
		for (int i = 0; i < filterButtons.size(); i++)
		{
			filterButtons.get(i).setBase(i == f ? Theme.BLUE : Theme.CARD2);
		}
		view.rebuild();
	}

	private boolean shown(Problem p)
	{
		switch (filter)
		{
		case 1:
			return progress.rec(p.key).level == 0;
		case 2:
			return progress.isDue(p.key);
		case 3:
			return progress.rec(p.key).flagged;
		default:
			return true;
		}
	}

	/** Rows drawn by hand: a header per topic, then its problems. */
	private final class ListView extends JComponent {
		private static final long serialVersionUID = 1L;
		private static final int HEAD = 46;
		private static final int ROW = 40;
		private final List<Object> rows = new ArrayList<>();   // String = topic header, Problem = row
		private int hover = -1;

		ListView()
		{
			setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
			MouseAdapter m = new MouseAdapter() {
				@Override
				public void mouseMoved(MouseEvent e)
				{
					int h = rowAt(e.getY());
					if (h != hover)
					{
						hover = h;
						repaint();
					}
				}

				@Override
				public void mouseExited(MouseEvent e)
				{
					hover = -1;
					repaint();
				}

				@Override
				public void mouseClicked(MouseEvent e)
				{
					int i = rowAt(e.getY());
					if (i >= 0 && rows.get(i) instanceof Problem)
					{
						Problem p = (Problem) rows.get(i);
						Sound.play("click");
						app.startProblem(p, progress.rec(p.key).level > 0);
					}
				}
			};
			addMouseListener(m);
			addMouseMotionListener(m);
		}

		void rebuild()
		{
			rows.clear();
			for (String cat : ProblemBank.CATEGORIES)
			{
				List<Problem> ps = new ArrayList<>();
				for (Problem p : ProblemBank.inCategory(cat))
				{
					if (shown(p))
					{
						ps.add(p);
					}
				}
				if (!ps.isEmpty())
				{
					rows.add(cat);
					rows.addAll(ps);
				}
			}
			if (rows.isEmpty())
			{
				rows.add("Nothing here yet");
			}
			revalidate();
			repaint();
		}

		private int y(int i)
		{
			int y = 6;
			for (int k = 0; k < i; k++)
			{
				y += rows.get(k) instanceof String ? HEAD : ROW;
			}
			return y;
		}

		int rowAt(int py)
		{
			int y = 6;
			for (int k = 0; k < rows.size(); k++)
			{
				int h = rows.get(k) instanceof String ? HEAD : ROW;
				if (py >= y && py < y + h)
				{
					return k;
				}
				y += h;
			}
			return -1;
		}

		@Override
		public Dimension getPreferredSize()
		{
			return new Dimension(900, y(rows.size()) + 20);
		}

		@Override
		protected void paintComponent(Graphics g)
		{
			Graphics2D g2 = Theme.smooth(g.create());
			g2.setColor(Theme.BG);
			g2.fillRect(0, 0, getWidth(), getHeight());
			int w = getWidth();
			int x0 = 24;
			int y = 6;
			for (int i = 0; i < rows.size(); i++)
			{
				Object o = rows.get(i);
				if (o instanceof String)
				{
					String cat = (String) o;
					g2.setFont(Theme.font(17, true));
					g2.setColor(Theme.ACCENT);
					g2.drawString(cat, x0, y + 30);
					List<Problem> ps = ProblemBank.inCategory(cat);
					int solved = 0;
					for (Problem p : ps)
					{
						if (progress.rec(p.key).level > 0)
						{
							solved++;
						}
					}
					if (!ps.isEmpty())
					{
						int tx = x0 + g2.getFontMetrics().stringWidth(cat) + 14;
						g2.setFont(Theme.font(13, false));
						g2.setColor(Theme.MUTED);
						g2.drawString(solved + " / " + ps.size(), tx, y + 29);
						int bx = tx + 50;
						g2.setColor(Theme.CARD);
						g2.fillRoundRect(bx, y + 21, 120, 8, 8, 8);
						g2.setColor(Theme.GOOD);
						g2.fillRoundRect(bx, y + 21, 120 * solved / ps.size(), 8, 8, 8);
					}
					y += HEAD;
					continue;
				}
				Problem p = (Problem) o;
				Progress.Rec r = progress.rec(p.key);
				int s = progress.status(p.key);
				if (i == hover)
				{
					g2.setColor(Theme.CARD2);
				}
				else
				{
					g2.setColor(Theme.CARD);
				}
				g2.fillRoundRect(x0 - 8, y + 2, w - 2 * x0 + 16, ROW - 4, 12, 12);
				Color sc = Progress.statusColor(s);
				g2.setColor(sc);
				g2.fillOval(x0 + 2, y + 14, 12, 12);
				g2.setFont(Theme.font(15, true));
				g2.setColor(Theme.TEXT);
				String name = p.header();
				g2.drawString(name, x0 + 26, y + 25);
				int nx = x0 + 26 + g2.getFontMetrics().stringWidth(name) + 12;
				g2.setFont(Theme.font(13, true));
				g2.setColor(Theme.difficulty(p.difficulty));
				g2.drawString(p.difficulty, nx, y + 25);
				if (r.stepsDone || r.level > 0)
				{
					int px = nx + g2.getFontMetrics().stringWidth(p.difficulty) + 14;
					g2.setFont(Theme.font(13, false));
					g2.setColor(Theme.MUTED);
					FontMetrics fm = g2.getFontMetrics();
					String pat = p.pattern;
					int room = w - x0 - 260 - px;
					while (pat.length() > 4 && fm.stringWidth(pat) > room)
					{
						pat = pat.substring(0, pat.length() - 4) + "…";
					}
					if (room > 40)
					{
						g2.drawString(pat, px, y + 25);
					}
				}
				String right = Progress.STATUS[s];
				Color rc = sc;
				if (progress.isDue(p.key))
				{
					right = "Review due";
					rc = Theme.WARN;
				}
				else if (r.level > 0)
				{
					int d = progress.daysUntilDue(p.key);
					right = Progress.STATUS[s] + " · review in " + d + (d == 1 ? " day" : " days");
				}
				g2.setFont(Theme.font(13, true));
				FontMetrics fm = g2.getFontMetrics();
				g2.setColor(rc);
				int rx = w - x0 - 30 - fm.stringWidth(right);
				g2.drawString(right, rx, y + 25);
				if (r.flagged)
				{
					g2.setColor(Theme.GOLD);
					g2.setFont(Theme.font(16, true));
					g2.drawString("★", w - x0 - 18, y + 26);
				}
				y += ROW;
			}
			g2.dispose();
		}
	}
}
