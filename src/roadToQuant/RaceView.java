package roadToQuant;

import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.GradientPaint;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.Locale;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import javax.swing.JComponent;
import javax.swing.Timer;

/**
 * Brute force vs the optimal solution as the input grows: operation counts on a log scale, rough running time
 * (about 10^8 simple steps per second), and where LeetCode's time limit cuts in.
 */
final class RaceView extends JComponent {

	private static final long serialVersionUID = 1L;
	static final double OPS_PER_SEC = 1e8;

	private final Problem p;
	private final double[] sizes;
	private int k;
	private long stepAt;
	private boolean running;
	private final Timer timer = new Timer(16, e -> tick());

	RaceView(Problem p)
	{
		this.p = p;
		boolean expo = isExpo(p.raceBrute[1]) || isExpo(p.raceBest[1]);
		sizes = p.raceSizes != null ? p.raceSizes : expo ? new double[] { 5, 10, 15, 20, 25, 30, 40, 50 } : new double[] { 10, 100, 1_000, 10_000, 100_000, 1_000_000 };
		setOpaque(true);
		addMouseListener(new MouseAdapter() {
			@Override
			public void mousePressed(MouseEvent e)
			{
				restart();
			}
		});
	}

	boolean available()
	{
		return !p.raceBrute[0].isEmpty();
	}

	void restart()
	{
		k = 0;
		running = true;
		stepAt = System.currentTimeMillis();
		timer.start();
	}

	void stop()
	{
		running = false;
		timer.stop();
	}

	private void tick()
	{
		long now = System.currentTimeMillis();
		if (running && now - stepAt > 1500)
		{
			if (k + 1 < sizes.length)
			{
				k++;
				stepAt = now;
				Sound.play(cost(p.raceBrute[1], sizes[k]) > OPS_PER_SEC && cost(p.raceBrute[1], sizes[k - 1]) <= OPS_PER_SEC ? "nearmiss" : "soft_tick");
			}
			else
			{
				running = false;
			}
		}
		repaint();
		if (!running && now - stepAt > 900)
		{
			timer.stop();
		}
	}

	// ------------------------------------------------------------------ costs

	private static boolean isExpo(String e)
	{
		String s = e.replace(" ", "");
		return s.contains("^n") || s.contains("!");
	}

	private static final Pattern LEAD = Pattern.compile("^([0-9]+(?:\\.[0-9]+)?)\\*?(.*)$");

	static double cost(String expr, double n)
	{
		String e = expr.replace(" ", "").toLowerCase(Locale.ROOT);
		double mult = 1;
		Matcher m = LEAD.matcher(e);
		if (m.matches())
		{
			mult = Double.parseDouble(m.group(1));
			e = m.group(2);
			if (e.isEmpty())
			{
				return mult;
			}
		}
		double lg = Math.log(Math.max(2, n)) / Math.log(2);
		double v;
		switch (e)
		{
		case "1":
			v = 1;
			break;
		case "logn":
			v = lg;
			break;
		case "n":
			v = n;
			break;
		case "nlogn":
			v = n * lg;
			break;
		case "n^2":
			v = n * n;
			break;
		case "n^1.5":
			v = n * Math.sqrt(n);
			break;
		case "n^2logn":
			v = n * n * lg;
			break;
		case "n^3":
			v = n * n * n;
			break;
		case "2^n":
			v = Math.pow(2, n);
			break;
		case "n*2^n":
		case "n2^n":
			v = n * Math.pow(2, n);
			break;
		case "3^n":
			v = Math.pow(3, n);
			break;
		case "4^n":
			v = Math.pow(4, n);
			break;
		case "n!":
			v = 1;
			for (int i = 2; i <= n; i++)
			{
				v *= i;
			}
			break;
		default:
			v = n;
		}
		return Math.max(1, mult * v);
	}

	static String time(double ops)
	{
		double s = ops / OPS_PER_SEC;
		if (s < 1e-3)
		{
			return Math.max(1, Math.round(s * 1e6)) + " µs";
		}
		if (s < 1)
		{
			return Math.round(s * 1000) + " ms";
		}
		if (s < 60)
		{
			return String.format(Locale.ROOT, "%.1f s", s);
		}
		if (s < 3600)
		{
			return Math.round(s / 60) + " min";
		}
		if (s < 86400)
		{
			return String.format(Locale.ROOT, "%.1f hours", s / 3600);
		}
		if (s < 86400 * 365)
		{
			return Math.round(s / 86400) + " days";
		}
		double y = s / (86400 * 365.0);
		if (y > 1e10)
		{
			return "longer than the universe has existed";
		}
		return String.format(Locale.ROOT, "%,.0f years", y);
	}

	static String count(double v)
	{
		if (v < 1e6)
		{
			return String.format(Locale.ROOT, "%,.0f", v);
		}
		int e = (int) Math.floor(Math.log10(v));
		double mant = v / Math.pow(10, e);
		return String.format(Locale.ROOT, "%.1f × 10^%d", mant, e);
	}

	private static String n(double v)
	{
		return String.format(Locale.ROOT, "%,.0f", v);
	}

	// ------------------------------------------------------------------ painting

	@Override
	protected void paintComponent(Graphics g0)
	{
		Graphics2D g = Theme.smooth(g0.create());
		int W = getWidth();
		int H = getHeight();
		g.setColor(Theme.BG);
		g.fillRect(0, 0, W, H);
		if (!available())
		{
			g.setFont(Theme.font(16, false));
			g.setColor(Theme.MUTED);
			g.drawString("No speed race for this problem.", 40, 60);
			g.dispose();
			return;
		}
		double t = Math.min(1, (System.currentTimeMillis() - stepAt) / 700.0);
		t = 1 - Math.pow(1 - t, 3);
		double size = sizes[k];
		double prevSize = k == 0 ? size : sizes[k - 1];
		double b = cost(p.raceBrute[1], size);
		double o = cost(p.raceBest[1], size);
		double pb = k == 0 ? b : cost(p.raceBrute[1], prevSize);
		double po = k == 0 ? o : cost(p.raceBest[1], prevSize);
		double maxLog = Math.max(10, Math.log10(cost(p.raceBrute[1], sizes[sizes.length - 1])) + 0.5);
		maxLog = Math.min(maxLog, 40);
		int x = 40;
		int w = W - 80;
		int y = 46;
		g.setFont(Theme.font(22, true));
		g.setColor(Theme.TEXT);
		g.drawString("Speed race", x, y);
		g.setFont(Theme.font(14, false));
		g.setColor(Theme.MUTED);
		g.drawString(p.raceN + "   ·   about 100 million simple steps per second   ·   click to replay", x, y + 24);
		y += 66;
		g.setFont(Theme.font(30, true));
		g.setColor(Theme.ACCENT);
		g.drawString("n = " + n(size), x, y);
		y += 30;
		int barX = x + 10;
		int barW = w - 20;
		double tleX = barX + barW * Math.min(1, 8 / maxLog);
		y = lane(g, "Brute force", p.raceBrute[0], p.raceBrute[1], pb, b, t, barX, barW, y, maxLog, Theme.BAD);
		y = lane(g, "Optimal", p.raceBest[0], p.raceBest[1], po, o, t, barX, barW, y, maxLog, Theme.GOOD);
		// the time limit line
		g.setColor(new Color(250, 204, 21, 170));
		g.setStroke(new BasicStroke(2f, BasicStroke.CAP_BUTT, BasicStroke.JOIN_MITER, 10f, new float[] { 6, 6 }, 0));
		g.drawLine((int) tleX, y - 230, (int) tleX, y - 14);
		g.setStroke(new BasicStroke(1));
		g.setFont(Theme.font(12, true));
		g.setColor(Theme.GOLD);
		g.drawString("≈ 1 second: about where LeetCode says Time Limit Exceeded", (int) Math.min(tleX + 6, W - 380), y - 236);
		// headline
		y += 10;
		double ratio = b / o;
		g.setFont(Theme.font(19, true));
		g.setColor(Theme.TEXT);
		String head = b <= o * 1.5 ? "Here both finish about as fast." : "The optimal way is about " + count(Math.round(ratio)) + "× faster at this size.";
		g.drawString(head, x, y);
		y += 34;
		// table of all sizes
		g.setFont(Theme.font(13, true));
		g.setColor(Theme.MUTED);
		int c1 = x;
		int c2 = x + 160;
		int c3 = x + 160 + Math.max(260, w / 3);
		g.drawString("n", c1, y);
		g.drawString("brute force", c2, y);
		g.drawString("optimal", c3, y);
		y += 8;
		Font tf = Theme.mono(13);
		for (int i = 0; i < sizes.length && y < H - 16; i++)
		{
			y += 24;
			if (i == k)
			{
				g.setColor(new Color(73, 198, 182, 40));
				g.fillRoundRect(x - 8, y - 17, w + 16, 24, 8, 8);
			}
			if (i > k)
			{
				g.setColor(new Color(90, 102, 126));
			}
			else
			{
				g.setColor(Theme.TEXT);
			}
			g.setFont(tf);
			double bi = cost(p.raceBrute[1], sizes[i]);
			double oi = cost(p.raceBest[1], sizes[i]);
			g.drawString(n(sizes[i]), c1, y);
			if (i <= k && bi > OPS_PER_SEC)
			{
				g.setColor(Theme.BAD);
			}
			g.drawString(time(bi) + (bi > OPS_PER_SEC ? "   TLE" : ""), c2, y);
			g.setColor(i > k ? new Color(90, 102, 126) : Theme.GOOD);
			g.drawString(time(oi), c3, y);
		}
		g.dispose();
	}

	private int lane(Graphics2D g, String who, String label, String expr, double prevOps, double ops, double t, int x, int w, int y, double maxLog,
			Color c)
	{
		g.setFont(Theme.font(15, true));
		g.setColor(c);
		g.drawString(who, x, y + 18);
		FontMetrics m = g.getFontMetrics();
		g.setFont(Theme.font(15, false));
		g.setColor(Theme.TEXT);
		g.drawString(label + "   ·   O(" + expr.replace(" ", "") + ")", x + m.stringWidth(who) + 14, y + 18);
		int by = y + 30;
		double lp = Math.log10(Math.max(1, prevOps)) / maxLog;
		double l = Math.log10(Math.max(1, ops)) / maxLog;
		double frac = Math.min(1, lp + (l - lp) * t);
		g.setColor(Theme.CARD);
		g.fillRoundRect(x, by, w, 34, 16, 16);
		int bw = (int) Math.max(18, w * frac);
		boolean slow = ops > OPS_PER_SEC;
		Color c2 = slow ? Theme.BAD : c;
		g.setPaint(new GradientPaint(x, 0, c2.darker(), x + bw, 0, c2));
		g.fillRoundRect(x, by, bw, 34, 16, 16);
		g.setPaint(null);
		g.setFont(Theme.font(13, true));
		g.setColor(Theme.TEXT);
		String s = count(Math.pow(10, frac * maxLog)) + " steps  ≈  " + time(Math.pow(10, frac * maxLog));
		FontMetrics fm = g.getFontMetrics();
		int sx = x + bw + 10;
		if (sx + fm.stringWidth(s) > x + w)
		{
			sx = x + bw - fm.stringWidth(s) - 12;
			g.setColor(new Color(10, 16, 26));
		}
		g.drawString(s, Math.max(x + 8, sx), by + 22);
		return by + 64;
	}
}
