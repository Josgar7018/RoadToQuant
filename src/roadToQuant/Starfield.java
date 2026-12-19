package roadToQuant;

import java.awt.Color;
import java.awt.GradientPaint;
import java.awt.Graphics2D;
import java.awt.RadialGradientPaint;
import java.util.Random;

/** A slow, twinkling starfield with a soft nebula glow, drawn behind the menus. */
final class Starfield {

	private final float[] sx;
	private final float[] sy;
	private final float[] sz;
	private final float[] ph;

	Starfield(int count, long seed)
	{
		Random r = new Random(seed);
		sx = new float[count];
		sy = new float[count];
		sz = new float[count];
		ph = new float[count];
		for (int i = 0; i < count; i++)
		{
			sx[i] = r.nextFloat();
			sy[i] = r.nextFloat();
			sz[i] = r.nextFloat();
			ph[i] = r.nextFloat() * 6.28f;
		}
	}

	void paint(Graphics2D g, int w, int h, double t)
	{
		g.setPaint(new GradientPaint(0, 0, new Color(10, 14, 28), 0, h, Theme.BG));
		g.fillRect(0, 0, w, h);
		Color glow = Theme.GLOW;
		g.setPaint(new RadialGradientPaint((float) (w * 0.78), (float) (h * 0.22), Math.max(w, h) * 0.55f, new float[] { 0f, 1f },
				new Color[] { new Color(glow.getRed(), glow.getGreen(), glow.getBlue(), 34), new Color(glow.getRed(), glow.getGreen(), glow.getBlue(), 0) }));
		g.fillRect(0, 0, w, h);
		g.setPaint(new RadialGradientPaint((float) (w * 0.15), (float) (h * 0.85), Math.max(w, h) * 0.45f, new float[] { 0f, 1f },
				new Color[] { new Color(167, 139, 250, 26), new Color(167, 139, 250, 0) }));
		g.fillRect(0, 0, w, h);
		g.setPaint(null);
		for (int i = 0; i < sx.length; i++)
		{
			double drift = (t * (2 + sz[i] * 10)) / Math.max(1, w);
			double x = ((sx[i] + drift) % 1.0) * w;
			double y = sy[i] * h;
			double tw = 0.55 + 0.45 * Math.sin(t * (0.8 + sz[i] * 2) + ph[i]);
			int a = (int) (40 + 200 * sz[i] * tw);
			int size = sz[i] > 0.92 ? 3 : sz[i] > 0.6 ? 2 : 1;
			g.setColor(new Color(220, 230, 255, Math.min(255, a)));
			g.fillOval((int) x, (int) y, size, size);
		}
	}
}
