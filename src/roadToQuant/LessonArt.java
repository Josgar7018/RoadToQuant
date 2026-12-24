package roadToQuant;

import java.awt.Graphics2D;
import java.awt.geom.Area;
import java.awt.geom.Ellipse2D;
import java.util.function.DoubleUnaryOperator;

import static roadToQuant.Art.*;

/**
 * The lesson pictures, by lesson id. Only lessons where a picture shows something the words can't get one. Each is a
 * short sequence of beats; the caption of each beat is read aloud as the picture builds.
 */
final class LessonArt {

	private LessonArt()
	{
	}

	/** The picture for a lesson, or null. */
	static Art of(String id)
	{
		Art a = ArtsCalc.of(id);
		if (a == null)
		{
			a = ArtsAlgebra.of(id);
		}
		if (a == null)
		{
			a = ArtsProb.of(id);
		}
		if (a == null)
		{
			a = ArtsCoding.of(id);
		}
		if (a == null)
		{
			a = ArtsMisc.of(id);
		}
		return a;
	}

	// ------------------------------------------------------------------ shared pieces

	/** A Venn diagram of two sets; shade is "A", "B", "AB" (both), "AorB", "AnotB", "none". */
	static void venn(Graphics2D g, double cx, double cy, double r, String shade, double p, String la, String lb)
	{
		double d = r * 0.62;
		Ellipse2D.Double a = new Ellipse2D.Double(cx - d - r, cy - r, 2 * r, 2 * r);
		Ellipse2D.Double b = new Ellipse2D.Double(cx + d - r, cy - r, 2 * r, 2 * r);
		Area region = null;
		switch (shade)
		{
		case "A":
			region = new Area(a);
			break;
		case "B":
			region = new Area(b);
			break;
		case "AB":
			region = new Area(a);
			region.intersect(new Area(b));
			break;
		case "AorB":
			region = new Area(a);
			region.add(new Area(b));
			break;
		case "AnotB":
			region = new Area(a);
			region.subtract(new Area(b));
			break;
		case "BnotA":
			region = new Area(b);
			region.subtract(new Area(a));
			break;
		default:
			break;
		}
		if (region != null)
		{
			g.setColor(alpha(TEAL, 0.45 * p));
			g.fill(region);
		}
		ring(g, a.getCenterX(), cy, r, BLUE, 2.4f);
		ring(g, b.getCenterX(), cy, r, ORANGE, 2.4f);
		text(g, la, a.getCenterX() - r * 0.95, cy - r * 0.92, 20, BLUE);
		text(g, lb, b.getCenterX() + r * 0.95, cy - r * 0.92, 20, ORANGE);
	}

	/** The universe box around a Venn diagram. */
	static void universe(Graphics2D g, double x, double y, double w, double h, String name)
	{
		box(g, x, y, w, h, null, FAINT);
		text(g, name, x + 16, y + 16, 15, DIM, -1);
	}

	static DoubleUnaryOperator f(DoubleUnaryOperator f)
	{
		return f;
	}
}
