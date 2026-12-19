package roadToQuant;

import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.FontMetrics;
import java.awt.GradientPaint;
import java.awt.Graphics2D;
import java.awt.RadialGradientPaint;
import java.awt.geom.Path2D;

/** Small vector icons drawn by hand (no emoji fonts needed): star, flame, rank emblem, and friends. */
final class Icons {

	private Icons()
	{
	}

	/** kind: badge, record, loot, break, goal, theme, level, info */
	static void draw(Graphics2D g, String kind, int cx, int cy, int r, Color c)
	{
		g = (Graphics2D) g.create();
		g.setColor(new Color(c.getRed(), c.getGreen(), c.getBlue(), 50));
		g.fillOval(cx - r - 4, cy - r - 4, 2 * r + 8, 2 * r + 8);
		g.setColor(c);
		switch (kind)
		{
		case "badge":
			star(g, cx, cy, r, c);
			break;
		case "record":
		{
			Path2D p = new Path2D.Double();
			p.moveTo(cx, cy - r);
			p.lineTo(cx + r * 0.8, cy);
			p.lineTo(cx + r * 0.3, cy);
			p.lineTo(cx + r * 0.3, cy + r);
			p.lineTo(cx - r * 0.3, cy + r);
			p.lineTo(cx - r * 0.3, cy);
			p.lineTo(cx - r * 0.8, cy);
			p.closePath();
			g.fill(p);
			break;
		}
		case "loot":
		{
			Path2D p = new Path2D.Double();
			p.moveTo(cx, cy - r);
			p.lineTo(cx + r * 0.85, cy - r * 0.2);
			p.lineTo(cx, cy + r);
			p.lineTo(cx - r * 0.85, cy - r * 0.2);
			p.closePath();
			g.fill(p);
			break;
		}
		case "break":
			g.setStroke(new BasicStroke(2.4f));
			g.drawArc(cx - r + 2, cy - r + 2, 2 * r - 4, 2 * r - 4, 90, -300);
			g.drawLine(cx, cy, cx, cy - r + 6);
			g.drawLine(cx, cy, cx + r / 2, cy);
			break;
		case "goal":
			g.setStroke(new BasicStroke(3.2f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
			g.drawLine(cx - r / 2 - 2, cy, cx - 2, cy + r / 2);
			g.drawLine(cx - 2, cy + r / 2, cx + r / 2 + 3, cy - r / 2);
			break;
		case "flame":
			flame(g, cx, cy, r * 2, true);
			break;
		default:
			g.fillOval(cx - r / 2, cy - r / 2, r, r);
		}
		g.dispose();
	}

	static void star(Graphics2D g, double cx, double cy, double r, Color c)
	{
		Path2D p = new Path2D.Double();
		for (int i = 0; i < 10; i++)
		{
			double rr = i % 2 == 0 ? r : r * 0.45;
			double a = -Math.PI / 2 + i * Math.PI / 5;
			double x = cx + Math.cos(a) * rr;
			double y = cy + Math.sin(a) * rr;
			if (i == 0)
			{
				p.moveTo(x, y);
			}
			else
			{
				p.lineTo(x, y);
			}
		}
		p.closePath();
		g.setColor(c);
		g.fill(p);
	}

	/** A flame of height h centered at (cx, cy). lit = colored, otherwise gray. */
	static void flame(Graphics2D g, double cx, double cy, double h, boolean lit)
	{
		double w = h * 0.62;
		Path2D outer = new Path2D.Double();
		outer.moveTo(cx, cy - h / 2);
		outer.curveTo(cx + w * 0.15, cy - h * 0.2, cx + w * 0.62, cy - h * 0.05, cx + w * 0.5, cy + h * 0.22);
		outer.curveTo(cx + w * 0.42, cy + h * 0.48, cx - w * 0.42, cy + h * 0.48, cx - w * 0.5, cy + h * 0.22);
		outer.curveTo(cx - w * 0.6, cy - h * 0.02, cx - w * 0.22, cy - h * 0.12, cx, cy - h / 2);
		outer.closePath();
		if (lit)
		{
			g.setPaint(new GradientPaint((float) cx, (float) (cy - h / 2), new Color(255, 196, 0), (float) cx, (float) (cy + h / 2), new Color(255, 84, 30)));
		}
		else
		{
			g.setColor(new Color(90, 102, 125));
		}
		g.fill(outer);
		Path2D inner = new Path2D.Double();
		double ih = h * 0.5;
		double iw = w * 0.5;
		double icy = cy + h * 0.13;
		inner.moveTo(cx, icy - ih / 2);
		inner.curveTo(cx + iw * 0.5, icy - ih * 0.1, cx + iw * 0.55, icy + ih * 0.25, cx, icy + ih * 0.45);
		inner.curveTo(cx - iw * 0.55, icy + ih * 0.25, cx - iw * 0.5, icy - ih * 0.1, cx, icy - ih / 2);
		g.setColor(lit ? new Color(255, 240, 170) : new Color(120, 132, 155));
		g.fill(inner);
		g.setPaint(null);
	}

	/** The rank emblem: a glowing hexagon in the rank's color with the level inside. */
	static void emblem(Graphics2D g, double cx, double cy, double r, int rank, int level)
	{
		Color c = Rewards.rankColor(rank);
		Path2D hex = new Path2D.Double();
		for (int i = 0; i < 6; i++)
		{
			double a = Math.PI / 6 + i * Math.PI / 3;
			double x = cx + Math.cos(a) * r;
			double y = cy + Math.sin(a) * r;
			if (i == 0)
			{
				hex.moveTo(x, y);
			}
			else
			{
				hex.lineTo(x, y);
			}
		}
		hex.closePath();
		g.setPaint(new RadialGradientPaint((float) cx, (float) (cy - r * 0.4), (float) (r * 1.6), new float[] { 0f, 1f },
				new Color[] { c.brighter(), Theme.mix(c, Theme.BG, 0.55) }));
		g.fill(hex);
		g.setPaint(null);
		g.setStroke(new BasicStroke((float) Math.max(2, r / 12)));
		g.setColor(Theme.mix(c, Color.WHITE, 0.35));
		g.draw(hex);
		g.setStroke(new BasicStroke(1));
		if (rank >= 4)   // platinum and up get a crown of small stars
		{
			for (int i = 0; i < Math.min(4, rank - 3); i++)
			{
				double a = -Math.PI / 2 + (i - (Math.min(4, rank - 3) - 1) / 2.0) * 0.45;
				star(g, cx + Math.cos(a) * r * 1.18, cy + Math.sin(a) * r * 1.18, r * 0.16, Theme.GOLD);
			}
		}
		g.setFont(Theme.font((int) Math.max(11, r * 0.8), true));
		FontMetrics fm = g.getFontMetrics();
		String s = String.valueOf(level);
		g.setColor(new Color(0, 0, 0, 120));
		g.drawString(s, (float) (cx - fm.stringWidth(s) / 2.0 + 1), (float) (cy + fm.getAscent() * 0.36 + 2));
		g.setColor(Color.WHITE);
		g.drawString(s, (float) (cx - fm.stringWidth(s) / 2.0), (float) (cy + fm.getAscent() * 0.36));
	}

	/** A progress ring (daily goal). */
	static void ring(Graphics2D g, int cx, int cy, int r, double frac, Color c, float thick)
	{
		g.setStroke(new BasicStroke(thick, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
		g.setColor(Theme.CARD2);
		g.drawOval(cx - r, cy - r, 2 * r, 2 * r);
		g.setColor(c);
		g.drawArc(cx - r, cy - r, 2 * r, 2 * r, 90, (int) Math.round(-360 * Math.max(0, Math.min(1, frac))));
		g.setStroke(new BasicStroke(1));
	}
}
