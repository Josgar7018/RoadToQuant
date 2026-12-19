package roadToQuant;

import java.awt.image.BufferedImage;
import java.awt.image.DataBufferInt;

/**
 * Recolors the cheat sheet image for its three looks: Light, Regular (the image as it is) and Black (pure black
 * background, for dark rooms and OLED screens).
 * <p>
 * Works in OKLab, so hues stay the same while lightness is remapped: the page and panel backgrounds go to the new
 * background shades, text and syntax colors go to their new lightness, and the slight blue tint of the original
 * background is removed. Anti-aliased edges are blends of the two, so they stay smooth. The settings are measured
 * from the image itself, so a replacement cheatsheet.png gets the same treatment.
 */
final class SheetLook {

	static final int LIGHT = 0;
	static final int REGULAR = 1;
	static final int BLACK = 2;
	static final String[] NAMES = { "Light", "Regular", "Black" };

	private SheetLook()
	{
	}

	/** The result: the recolored image and its page color (for the area around it). */
	static final class Result {
		final BufferedImage image;
		final int page;

		Result(BufferedImage image, int page)
		{
			this.image = image;
			this.page = page;
		}
	}

	/** src must be TYPE_INT_RGB. Regular returns src itself. */
	static Result recolor(BufferedImage src, int look)
	{
		int[] in = ((DataBufferInt) src.getRaster().getDataBuffer()).getData();
		int[] bg = backgrounds(in);
		double lPage = lab(bg[0])[0];
		double lPanel = lab(bg[1])[0];
		if (look == REGULAR)
		{
			return new Result(src, bg[0]);
		}
		boolean darkSheet = lPanel < 0.5;
		double lText = textLightness(in, darkSheet);
		double chromaBg = Math.max(chroma(bg[0]), chroma(bg[1]));
		// new lightness for the page, the panels, and the text; how mid-tones bend; how much more color
		double newPage = look == LIGHT ? 0.965 : 0.0;
		double newPanel = look == LIGHT ? 1.0 : 0.0;
		double newText = look == LIGHT ? 0.25 : 0.97;
		double gamma = look == LIGHT ? 0.9 : 0.8;
		double boost = look == LIGHT ? 1.05 : 1.12;

		BufferedImage out = new BufferedImage(src.getWidth(), src.getHeight(), BufferedImage.TYPE_INT_RGB);
		int[] o = ((DataBufferInt) out.getRaster().getDataBuffer()).getData();
		IntMap cache = new IntMap();
		for (int i = 0; i < in.length; i++)
		{
			int c = in[i] & 0xFFFFFF;
			int v = cache.get(c);
			if (v < 0)
			{
				double[] p = lab(c);
				double L = p[0];
				double t;
				double nl;
				// how far from the page toward the panel, and from the panel toward the text (works for light sheets too)
				double low = clamp01((L - lPage) / (lPanel - lPage == 0 ? 1e-9 : lPanel - lPage));
				boolean beforePanel = darkSheet ? L < lPanel : L > lPanel;
				if (beforePanel)
				{
					nl = newPage + (newPanel - newPage) * low;
				}
				else
				{
					t = Math.pow(clamp01((L - lPanel) / (lText - lPanel)), gamma);
					nl = newPanel + (newText - newPanel) * t;
				}
				double ch = Math.hypot(p[1], p[2]);
				double k = smooth(chromaBg * 1.3 + 0.004, chromaBg * 1.3 + 0.032, ch) * boost;
				v = rgb(nl, p[1] * k, p[2] * k);
				cache.put(c, v);
			}
			o[i] = v;
		}
		int page = cache.get(bg[0] & 0xFFFFFF);
		return new Result(out, page < 0 ? 0 : page);
	}

	/** The two most common colors: [page, panel], the page being the one farther from the text. */
	static int[] backgrounds(int[] px)
	{
		IntMap counts = new IntMap();
		int step = Math.max(1, px.length / 400_000);
		for (int i = 0; i < px.length; i += step)
		{
			int c = px[i] & 0xFFFFFF;
			int n = counts.get(c);
			counts.put(c, n < 0 ? 1 : n + 1);
		}
		int a = -1;
		int na = 0;
		int b = -1;
		int nb = 0;
		for (int s = 0; s < counts.keys.length; s++)
		{
			if (counts.keys[s] < 0)
			{
				continue;
			}
			int n = counts.vals[s];
			if (n > na)
			{
				b = a;
				nb = na;
				a = counts.keys[s];
				na = n;
			}
			else if (n > nb)
			{
				b = counts.keys[s];
				nb = n;
			}
		}
		if (b < 0)
		{
			b = a;
		}
		double la = lab(a)[0];
		double lb = lab(b)[0];
		boolean dark = Math.max(la, lb) < 0.5;
		// the page is darker than the panels on a dark sheet (lighter on a light one)
		if (dark ? la < lb : la > lb)
		{
			return new int[] { a, b };
		}
		return new int[] { b, a };
	}

	/** Lightness of the text: nearly the brightest pixels on a dark sheet (darkest on a light one). */
	private static double textLightness(int[] px, boolean darkSheet)
	{
		int[] hist = new int[1001];
		int step = Math.max(1, px.length / 400_000);
		int n = 0;
		IntMap seen = new IntMap();
		for (int i = 0; i < px.length; i += step)
		{
			int c = px[i] & 0xFFFFFF;
			int l = seen.get(c);
			if (l < 0)
			{
				l = (int) Math.round(clamp01(lab(c)[0]) * 1000);
				seen.put(c, l);
			}
			hist[l]++;
			n++;
		}
		int want = Math.max(1, (int) (n * 0.0005));
		int acc = 0;
		if (darkSheet)
		{
			for (int l = 1000; l >= 0; l--)
			{
				acc += hist[l];
				if (acc >= want)
				{
					return l / 1000.0;
				}
			}
			return 1;
		}
		for (int l = 0; l <= 1000; l++)
		{
			acc += hist[l];
			if (acc >= want)
			{
				return l / 1000.0;
			}
		}
		return 0;
	}

	// ------------------------------------------------------------------ color math (OKLab)

	private static final double[] LIN = new double[256];
	private static final int GAMMA_STEPS = 4096;
	private static final int[] GAMMA = new int[GAMMA_STEPS + 1];

	static
	{
		for (int i = 0; i < 256; i++)
		{
			double c = i / 255.0;
			LIN[i] = c <= 0.04045 ? c / 12.92 : Math.pow((c + 0.055) / 1.055, 2.4);
		}
		for (int i = 0; i <= GAMMA_STEPS; i++)
		{
			double c = i / (double) GAMMA_STEPS;
			double s = c <= 0.0031308 ? c * 12.92 : 1.055 * Math.pow(c, 1 / 2.4) - 0.055;
			GAMMA[i] = (int) Math.round(clamp01(s) * 255);
		}
	}

	static double[] lab(int rgb)
	{
		double r = LIN[(rgb >> 16) & 255];
		double g = LIN[(rgb >> 8) & 255];
		double b = LIN[rgb & 255];
		double l = Math.cbrt(0.4122214708 * r + 0.5363325363 * g + 0.0514459929 * b);
		double m = Math.cbrt(0.2119034982 * r + 0.6806995451 * g + 0.1073969566 * b);
		double s = Math.cbrt(0.0883024619 * r + 0.2817188376 * g + 0.6299787005 * b);
		return new double[] { 0.2104542553 * l + 0.7936177850 * m - 0.0040720468 * s, 1.9779984951 * l - 2.4285922050 * m + 0.4505937099 * s,
				0.0259040371 * l + 0.7827717662 * m - 0.8086757660 * s };
	}

	static int rgb(double L, double a, double b)
	{
		double l = L + 0.3963377774 * a + 0.2158037573 * b;
		double m = L - 0.1055613458 * a - 0.0638541728 * b;
		double s = L - 0.0894841775 * a - 1.2914855480 * b;
		l = l * l * l;
		m = m * m * m;
		s = s * s * s;
		double r = 4.0767416621 * l - 3.3077115913 * m + 0.2309699292 * s;
		double g = -1.2684380046 * l + 2.6097574011 * m - 0.3413193965 * s;
		double bb = -0.0041960771 * l - 0.7034186147 * m + 1.7076147010 * s;
		return (gamma(r) << 16) | (gamma(g) << 8) | gamma(bb);
	}

	private static int gamma(double c)
	{
		return GAMMA[(int) Math.round(clamp01(c) * GAMMA_STEPS)];
	}

	private static double chroma(int rgb)
	{
		double[] p = lab(rgb);
		return Math.hypot(p[1], p[2]);
	}

	private static double clamp01(double x)
	{
		return x < 0 ? 0 : x > 1 ? 1 : x;
	}

	private static double smooth(double e0, double e1, double x)
	{
		double t = clamp01((x - e0) / (e1 - e0));
		return t * t * (3 - 2 * t);
	}

	/** A small int-to-int hash map (colors are 24-bit, so -1 means empty / missing). */
	private static final class IntMap {
		int[] keys = new int[1 << 14];
		int[] vals = new int[1 << 14];
		int size;

		IntMap()
		{
			java.util.Arrays.fill(keys, -1);
		}

		int get(int k)
		{
			int mask = keys.length - 1;
			int i = (k * 0x9E3779B1) >>> (32 - Integer.numberOfTrailingZeros(keys.length));
			while (keys[i] != -1)
			{
				if (keys[i] == k)
				{
					return vals[i];
				}
				i = (i + 1) & mask;
			}
			return -1;
		}

		void put(int k, int v)
		{
			if (size * 2 >= keys.length)
			{
				grow();
			}
			int mask = keys.length - 1;
			int i = (k * 0x9E3779B1) >>> (32 - Integer.numberOfTrailingZeros(keys.length));
			while (keys[i] != -1 && keys[i] != k)
			{
				i = (i + 1) & mask;
			}
			if (keys[i] == -1)
			{
				size++;
			}
			keys[i] = k;
			vals[i] = v;
		}

		private void grow()
		{
			int[] ok = keys;
			int[] ov = vals;
			keys = new int[ok.length * 2];
			vals = new int[ok.length * 2];
			java.util.Arrays.fill(keys, -1);
			size = 0;
			for (int i = 0; i < ok.length; i++)
			{
				if (ok[i] != -1)
				{
					put(ok[i], ov[i]);
				}
			}
		}
	}
}
