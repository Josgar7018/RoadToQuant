package roadToQuant;

import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics2D;
import java.awt.Rectangle;
import java.awt.RenderingHints;
import java.awt.geom.Line2D;
import java.awt.geom.Path2D;
import java.awt.geom.Rectangle2D;
import java.awt.image.BufferedImage;
import java.util.ArrayList;
import java.util.List;

/**
 * The calculus formula sheet from Calc Reps: five pages (Derivatives & Limits, Integrals, Trig Identities,
 * Trig Definitions, Algebra) laid out like a printed exam formula sheet, typed up so they stay sharp. The sum index
 * is i everywhere, like a loop variable in code.
 *
 * Coordinates are "page units": every page is 1500 wide; the height comes from the content. {@link Pages} draws
 * them into pictures for the floating sheet panel (F1 on calculus screens), in its three looks.
 */
final class FormulaSheet {

	static final double W = 1500;
	static final double MARGIN = 18;
	static final double GUTTER = 12;
	static final double HEAD = 30;     // section title bar
	static final float MATH = 22;      // formula size
	static final int PROSE = 15;       // sentence size


	/** The colors of one look: Light is the printed sheet; Regular matches the game; Black is for dark rooms. */
	static final class Look {
		final Color paper;
		final Color box;
		final Color header;
		final Color headText;
		final Color rule;
		final Color ink;
		final Color soft;
		final Color art;
		final Color spoke;

		Look(Color paper, Color box, Color header, Color headText, Color rule, Color ink, Color soft, Color art, Color spoke)
		{
			this.paper = paper;
			this.box = box;
			this.header = header;
			this.headText = headText;
			this.rule = rule;
			this.ink = ink;
			this.soft = soft;
			this.art = art;
			this.spoke = spoke;
		}
	}

	/** Indexed like {@link SheetLook}: LIGHT, REGULAR, BLACK. */
	static final Look[] LOOKS = {
		new Look(new Color(236, 236, 230), new Color(252, 252, 250), new Color(92, 92, 92), Color.WHITE, new Color(160, 160, 160), new Color(20, 20, 20),
				new Color(90, 90, 90), new Color(60, 90, 170), new Color(200, 200, 200)),
		new Look(Theme.BG, Theme.BG2, new Color(38, 54, 80), Theme.TEXT, Theme.LINE, Theme.TEXT, Theme.MUTED, new Color(96, 165, 250),
				new Color(44, 58, 82)),
		new Look(Color.BLACK, new Color(12, 12, 14), new Color(40, 40, 44), new Color(240, 240, 240), new Color(58, 58, 64), new Color(236, 236, 236),
				new Color(150, 150, 156), new Color(110, 170, 255), new Color(46, 46, 52)) };

	enum Art {
		NONE, TRIANGLE, CIRCLE
	}

	/** One row: one or more cells side by side; a cell can hold several lines ("\n"). "#..." = a sentence. */
	static final class Row {
		final String[] cells;
		final double[] at;   // where each cell starts, as a fraction of the section's inner width
		boolean header;      // a table's column titles
		double h;

		Row(String[] cells, double[] at)
		{
			this.cells = cells;
			this.at = at;
		}
	}

	static final class Section {
		final String title;
		final double f0;
		final double f1;
		final List<Row> rows = new ArrayList<>();
		Art art = Art.NONE;
		double artFrac;     // share of the width the drawing takes (on the right)
		double artHeight;   // minimum body height for the drawing
		double x;
		double y;
		double w;
		double h;

		Section(String title, double f0, double f1)
		{
			this.title = title;
			this.f0 = f0;
			this.f1 = f1;
		}

		/** A formula row. */
		Section m(String markup)
		{
			rows.add(new Row(new String[] { markup }, new double[] { 0 }));
			return this;
		}

		/** A sentence row. */
		Section t(String text)
		{
			rows.add(new Row(new String[] { "#" + text }, new double[] { 0 }));
			return this;
		}

		/** Two formulas side by side. */
		Section m2(String a, String b)
		{
			rows.add(new Row(new String[] { a, b }, new double[] { 0, 0.5 }));
			return this;
		}

		/** A table row: cells start at the given fractions. */
		Section cols(double[] at, String... cells)
		{
			rows.add(new Row(cells, at));
			return this;
		}

		Section head(double[] at, String... cells)
		{
			Row r = new Row(cells, at);
			r.header = true;
			rows.add(r);
			return this;
		}

		Section art(Art a, double frac, double height)
		{
			art = a;
			artFrac = frac;
			artHeight = height;
			return this;
		}
	}

	static final class Page {
		final String tab;
		final String title;
		final String subtitle;
		final List<Section> sections = new ArrayList<>();
		double h;

		Page(String tab, String title, String subtitle)
		{
			this.tab = tab;
			this.title = title;
			this.subtitle = subtitle;
		}

		Section section(String title, double f0, double f1)
		{
			Section s = new Section(title, f0, f1);
			sections.add(s);
			return s;
		}
	}

	/** For measuring text (must exist before the pages are laid out). */
	private static final Graphics2D MEASURE = new BufferedImage(4, 4, BufferedImage.TYPE_INT_ARGB).createGraphics();

	static final List<Page> PAGES = build();

	private FormulaSheet()
	{
	}

	// ------------------------------------------------------------ the sheets

	private static List<Page> build()
	{
		List<Page> pages = new ArrayList<>();
		pages.add(derivatives());
		pages.add(integrals());
		pages.add(trigIdentities());
		pages.add(trigDefinitions());
		pages.add(algebra());
		for (Page p : pages)
		{
			layout(p);
		}
		return pages;
	}

	private static Page derivatives()
	{
		Page p = new Page("Derivatives & Limits", "CALCULUS", "DERIVATIVES AND LIMITS");
		double a = 0.34;
		double b = 0.62;
		p.section("DERIVATIVE DEFINITION", 0, a)
				.m("\\frac{d}{dx}(f(x)) = f'(x) = \\lim_{h \\to 0} \\frac{f(x + h) - f(x)}{h}");
		p.section("BASIC PROPERTIES", 0, a)
				.m("(cf(x))' = c(f'(x))")
				.m("(f(x) \\pm g(x))' = f'(x) \\pm g'(x)")
				.m("\\frac{d}{dx}(c) = 0");
		p.section("MEAN VALUE THEOREM", 0, a)
				.t("If f is differentiable on the interval (a, b) and continuous at the end points, there exists a c in (a, b) such that")
				.m("f'(c) = \\frac{f(b) - f(a)}{b - a}");
		p.section("PRODUCT RULE", 0, a)
				.m("(f(x)g(x))' = f(x)'g(x) + f(x)g(x)'");
		p.section("QUOTIENT RULE", 0, a)
				.m("\\frac{d}{dx}(\\frac{f(x)}{g(x)}) = \\frac{f'(x)g(x) - f(x)g'(x)}{[g(x)]^{2}}");
		p.section("POWER RULE", 0, a)
				.m("\\frac{d}{dx}(x^{n}) = nx^{n-1}");
		p.section("CHAIN RULE", 0, a)
				.m("\\frac{d}{dx}(f(g(x))) = f'(g(x))g'(x)");

		p.section("COMMON DERIVATIVES", a, b)
				.m("\\frac{d}{dx}(x) = 1")
				.m("\\frac{d}{dx}(sin x) = cos x")
				.m("\\frac{d}{dx}(cos x) = -sin x")
				.m("\\frac{d}{dx}(tan x) = sec^{2} x")
				.m("\\frac{d}{dx}(sec x) = sec x tan x")
				.m("\\frac{d}{dx}(csc x) = -csc x cot x")
				.m("\\frac{d}{dx}(cot x) = -csc^{2} x")
				.m("\\frac{d}{dx}(sin^{-1} x) = \\frac{1}{\\sqrt{1 - x^{2}}}")
				.m("\\frac{d}{dx}(cos^{-1} x) = -\\frac{1}{\\sqrt{1 - x^{2}}}")
				.m("\\frac{d}{dx}(tan^{-1} x) = \\frac{1}{1 + x^{2}}")
				.m("\\frac{d}{dx}(a^{x}) = a^{x} ln(a)")
				.m("\\frac{d}{dx}(e^{x}) = e^{x}")
				.m("\\frac{d}{dx}(ln(x)) = \\frac{1}{x}, \\; x > 0")
				.m("\\frac{d}{dx}(ln|x|) = \\frac{1}{x}")
				.m("\\frac{d}{dx}(log_{a}(x)) = \\frac{1}{x ln(a)}");

		p.section("CHAIN RULE AND OTHER EXAMPLES", b, 1)
				.m("\\frac{d}{dx}([f(x)]^{n}) = n[f(x)]^{n-1} f'(x)")
				.m("\\frac{d}{dx}(e^{f(x)}) = f'(x)e^{f(x)}")
				.m("\\frac{d}{dx}(ln[f(x)]) = \\frac{f'(x)}{f(x)}")
				.m("\\frac{d}{dx}(sin[f(x)]) = f'(x)cos[f(x)]")
				.m("\\frac{d}{dx}(cos[f(x)]) = -f'(x)sin[f(x)]")
				.m("\\frac{d}{dx}(tan[f(x)]) = f'(x)sec^{2}[f(x)]")
				.m("\\frac{d}{dx}(sec[f(x)]) = f'(x)sec[f(x)]tan[f(x)]")
				.m("\\frac{d}{dx}(tan^{-1}[f(x)]) = \\frac{f'(x)}{1 + [f(x)]^{2}}")
				.m("\\frac{d}{dx}(f(x)^{g(x)}) = f(x)^{g(x)}(\\frac{g(x)f'(x)}{f(x)} + ln(f(x))g'(x))");
		p.section("PROPERTIES OF LIMITS", b, 1)
				.t("These properties require that the limit of f(x) and g(x) exist.")
				.m("\\lim_{x \\to a} [cf(x)] = c \\lim_{x \\to a} f(x)")
				.m("\\lim_{x \\to a} [f(x) \\pm g(x)] = \\lim_{x \\to a} f(x) \\pm \\lim_{x \\to a} g(x)")
				.m("\\lim_{x \\to a} [f(x)g(x)] = \\lim_{x \\to a} f(x) \\lim_{x \\to a} g(x)")
				.m("\\lim_{x \\to a} [\\frac{f(x)}{g(x)}] = \\frac{\\lim_{x \\to a} f(x)}{\\lim_{x \\to a} g(x)} \\quad if \\lim_{x \\to a} g(x) \\ne 0")
				.m("\\lim_{x \\to a} [f(x)]^{n} = [\\lim_{x \\to a} f(x)]^{n}");
		p.section("LIMIT EVALUATIONS AT \u00b1\u221e", b, 1)
				.m("\\lim_{x \\to \\infty} e^{x} = \\infty \\quad and \\quad \\lim_{x \\to -\\infty} e^{x} = 0")
				.m("\\lim_{x \\to \\infty} ln(x) = \\infty \\quad and \\quad \\lim_{x \\to 0^{+}} ln(x) = -\\infty")
				.m("If r > 0 then \\lim_{x \\to \\infty} \\frac{c}{x^{r}} = 0")
				.m("If r > 0 & x^{r} is real for x < 0 then \\lim_{x \\to -\\infty} \\frac{c}{x^{r}} = 0")
				.m("\\lim_{x \\to \u00b1\\infty} x^{r} = \\infty \\quad for even r")
				.m("\\lim_{x \\to \\infty} x^{r} = \\infty & \\lim_{x \\to -\\infty} x^{r} = -\\infty \\quad for odd r");

		p.section("LIMIT EVALUATION METHOD \u2013 FACTOR AND CANCEL", 0, b)
				.m("\\lim_{x \\to -3} \\frac{x^{2} - x - 12}{x^{2} + 3x} = \\lim_{x \\to -3} \\frac{(x + 3)(x - 4)}{x(x + 3)} = \\lim_{x \\to -3} \\frac{(x - 4)}{x} = \\frac{7}{3}");
		p.section("L'HOPITAL'S RULE", 0, b)
				.m("If \\lim_{x \\to a} \\frac{f(x)}{g(x)} = \\frac{0}{0} or \\frac{\u00b1\\infty}{\u00b1\\infty} then \\lim_{x \\to a} \\frac{f(x)}{g(x)} = \\lim_{x \\to a} \\frac{f'(x)}{g'(x)}");
		return p;
	}

	private static Page integrals()
	{
		Page p = new Page("Integrals", "CALCULUS", "INTEGRALS");
		double a = 0.42;
		p.section("DEFINITE INTEGRAL DEFINITION", 0, a)
				.m("\\int_{a}^{b} f(x)\\,dx = \\lim_{n \\to \\infty} \\sum_{i=1}^{n} f(x_{i})\\Delta x")
				.m("where \\; \\Delta x = \\frac{b - a}{n} \\; and \\; x_{i} = a + i\\Delta x");
		p.section("FUNDAMENTAL THEOREM OF CALCULUS", 0, a)
				.m("\\int_{a}^{b} f(x)\\,dx = \\eval{F(x)}{a}{b} = F(b) - F(a)")
				.t("where f is continuous on [a, b] and F' = f");
		p.section("INTEGRATION PROPERTIES", 0, a)
				.m("\\int_{a}^{b} cf(x)\\,dx = c\\int_{a}^{b} f(x)\\,dx")
				.m("\\int_{a}^{b} f(x) \\pm g(x)\\,dx = \\int_{a}^{b} f(x)\\,dx \\pm \\int_{a}^{b} g(x)\\,dx")
				.m("\\int_{a}^{a} f(x)\\,dx = 0 \\quad and \\quad \\int_{a}^{b} f(x)\\,dx = -\\int_{b}^{a} f(x)\\,dx")
				.m("\\int_{a}^{b} f(x)\\,dx + \\int_{b}^{c} f(x)\\,dx = \\int_{a}^{c} f(x)\\,dx");
		p.section("APPROXIMATING DEFINITE INTEGRALS", 0, a)
				.t("Left-hand and right-hand rectangle approximations")
				.m2("L_{n} = \\Delta x \\sum_{i=0}^{n-1} f(x_{i})", "R_{n} = \\Delta x \\sum_{i=1}^{n} f(x_{i})")
				.t("Midpoint Rule")
				.m("M_{n} = \\Delta x \\sum_{i=0}^{n-1} f(\\frac{x_{i} + x_{i+1}}{2})")
				.t("Trapezoid Rule")
				.m("T_{n} = \\frac{\\Delta x}{2}(f(x_{0}) + 2f(x_{1}) + 2f(x_{2}) + \u2026 + f(x_{n}))");
		p.section("APPROXIMATION BY SIMPSON RULE FOR EVEN N", 0, a)
				.m("S_{n} = \\frac{\\Delta x}{3}(f(x_{0}) + 4f(x_{1}) + 2f(x_{2}) + \u2026 + 2f(x_{n-2}) + 4f(x_{n-1}) + f(x_{n}))");

		p.section("COMMON INTEGRALS", a, 1)
				.m2("\\int k\\,dx = kx + C", "\\int sec^{2} x\\,dx = tan x + C")
				.m2("\\int x^{n}\\,dx = \\frac{1}{n + 1}x^{n+1} + C, \\; n \\ne -1", "\\int sec x tan x\\,dx = sec x + C")
				.m2("\\int x^{-1}\\,dx = \\int \\frac{1}{x}\\,dx = ln|x| + C", "\\int csc x cot x\\,dx = -csc x + C")
				.m2("\\int \\frac{1}{ax + b}\\,dx = \\frac{1}{a}ln|ax + b| + C", "\\int csc^{2} x\\,dx = -cot x + C")
				.m2("\\int ln(x)\\,dx = x ln(x) - x + C", "\\int tan x\\,dx = ln|sec x| + C")
				.m2("\\int e^{x}\\,dx = e^{x} + C", "\\int sec x\\,dx = ln|sec x + tan x| + C")
				.m2("\\int cos x\\,dx = sin x + C", "\\int \\frac{1}{a^{2} + u^{2}}\\,du = \\frac{1}{a}tan^{-1}(\\frac{u}{a}) + C")
				.m2("\\int sin x\\,dx = -cos x + C", "\\int \\frac{1}{\\sqrt{a^{2} - u^{2}}}\\,du = sin^{-1}(\\frac{u}{a}) + C");
		double[] tc = { 0, 0.17, 0.43, 0.73 };
		p.section("TRIGONOMETRIC SUBSTITUTION", a, 1)
				.head(tc, "#EXPRESSION", "#SUBSTITUTION", "#EXPRESSION EVALUATION", "#IDENTITY USED")
				.cols(tc, "\\sqrt{a^{2} - x^{2}}", "x = a sin \\theta\ndx = a cos \\theta\\,d\\theta", "\\sqrt{a^{2} - a^{2}sin^{2} \\theta}\n= a cos \\theta", "1 - sin^{2} \\theta\n= cos^{2} \\theta")
				.cols(tc, "\\sqrt{x^{2} - a^{2}}", "x = a sec \\theta\ndx = a sec \\theta tan \\theta\\,d\\theta", "\\sqrt{a^{2}sec^{2} \\theta - a^{2}}\n= a tan \\theta", "sec^{2} \\theta - 1\n= tan^{2} \\theta")
				.cols(tc, "\\sqrt{a^{2} + x^{2}}", "x = a tan \\theta\ndx = a sec^{2} \\theta\\,d\\theta", "\\sqrt{a^{2} + a^{2}tan^{2} \\theta}\n= a sec \\theta", "1 + tan^{2} \\theta\n= sec^{2} \\theta");
		p.section("INTEGRATION BY SUBSTITUTION", a, 1)
				.m("\\int_{a}^{b} f(g(x))g'(x)\\,dx = \\int_{g(a)}^{g(b)} f(u)\\,du")
				.m("where \\; u = g(x) \\; and \\; du = g'(x)\\,dx");
		p.section("INTEGRATION BY PARTS", a, 1)
				.m("\\int u\\,dv = uv - \\int v\\,du \\quad where \\; v = \\int dv")
				.t("or")
				.m("\\int f(x)g'(x)\\,dx = f(x)g(x) - \\int f'(x)g(x)\\,dx");
		return p;
	}

	private static Page trigIdentities()
	{
		Page p = new Page("Trig Identities", "TRIGONOMETRY", "LAWS AND IDENTITIES");
		p.section("TANGENT IDENTITIES", 0, 0.22)
				.m("tan \\theta = \\frac{sin \\theta}{cos \\theta}")
				.m("cot \\theta = \\frac{cos \\theta}{sin \\theta}");
		p.section("RECIPROCAL IDENTITIES", 0.22, 0.52)
				.m2("csc \\theta = \\frac{1}{sin \\theta}", "sin \\theta = \\frac{1}{csc \\theta}")
				.m2("sec \\theta = \\frac{1}{cos \\theta}", "cos \\theta = \\frac{1}{sec \\theta}")
				.m2("cot \\theta = \\frac{1}{tan \\theta}", "tan \\theta = \\frac{1}{cot \\theta}");
		p.section("PYTHAGOREAN IDENTITIES", 0.52, 0.76)
				.m("sin^{2} \\theta + cos^{2} \\theta = 1")
				.m("tan^{2} \\theta + 1 = sec^{2} \\theta")
				.m("cot^{2} \\theta + 1 = csc^{2} \\theta");
		p.section("PERIODIC IDENTITIES", 0.76, 1)
				.m("sin(\\theta + 2\\pi n) = sin \\theta")
				.m("cos(\\theta + 2\\pi n) = cos \\theta")
				.m("tan(\\theta + \\pi n) = tan \\theta")
				.m("csc(\\theta + 2\\pi n) = csc \\theta")
				.m("sec(\\theta + 2\\pi n) = sec \\theta")
				.m("cot(\\theta + \\pi n) = cot \\theta");
		p.section("EVEN/ODD IDENTITIES", 0, 0.22)
				.m("sin(-\\theta) = -sin \\theta")
				.m("cos(-\\theta) = cos \\theta")
				.m("tan(-\\theta) = -tan \\theta")
				.m("csc(-\\theta) = -csc \\theta")
				.m("sec(-\\theta) = sec \\theta")
				.m("cot(-\\theta) = -cot \\theta");
		p.section("DOUBLE ANGLE IDENTITIES", 0.22, 0.52)
				.m("sin(2\\theta) = 2 sin \\theta cos \\theta")
				.m("cos(2\\theta) = cos^{2} \\theta - sin^{2} \\theta")
				.m("= 2cos^{2} \\theta - 1")
				.m("= 1 - 2sin^{2} \\theta")
				.m("tan(2\\theta) = \\frac{2 tan \\theta}{1 - tan^{2} \\theta}");
		p.section("HALF ANGLE IDENTITIES", 0.52, 0.76)
				.m("sin(\\frac{\\theta}{2}) = \\pm\\sqrt{\\frac{1 - cos \\theta}{2}}")
				.m("cos(\\frac{\\theta}{2}) = \\pm\\sqrt{\\frac{1 + cos \\theta}{2}}")
				.m("tan(\\frac{\\theta}{2}) = \\pm\\sqrt{\\frac{1 - cos \\theta}{1 + cos \\theta}}");
		p.section("LAW OF COSINES", 0.76, 1)
				.m("a^{2} = b^{2} + c^{2} - 2bc cos \\alpha")
				.m("b^{2} = a^{2} + c^{2} - 2ac cos \\beta")
				.m("c^{2} = a^{2} + b^{2} - 2ab cos \\gamma");
		p.section("PRODUCT TO SUM IDENTITIES", 0, 0.38)
				.m("sin \\alpha sin \\beta = \\frac{1}{2}[cos(\\alpha - \\beta) - cos(\\alpha + \\beta)]")
				.m("cos \\alpha cos \\beta = \\frac{1}{2}[cos(\\alpha - \\beta) + cos(\\alpha + \\beta)]")
				.m("sin \\alpha cos \\beta = \\frac{1}{2}[sin(\\alpha + \\beta) + sin(\\alpha - \\beta)]")
				.m("cos \\alpha sin \\beta = \\frac{1}{2}[sin(\\alpha + \\beta) - sin(\\alpha - \\beta)]");
		p.section("SUM TO PRODUCT IDENTITIES", 0.38, 0.76)
				.m("sin \\alpha + sin \\beta = 2 sin(\\frac{\\alpha + \\beta}{2}) cos(\\frac{\\alpha - \\beta}{2})")
				.m("sin \\alpha - sin \\beta = 2 cos(\\frac{\\alpha + \\beta}{2}) sin(\\frac{\\alpha - \\beta}{2})")
				.m("cos \\alpha + cos \\beta = 2 cos(\\frac{\\alpha + \\beta}{2}) cos(\\frac{\\alpha - \\beta}{2})")
				.m("cos \\alpha - cos \\beta = -2 sin(\\frac{\\alpha + \\beta}{2}) sin(\\frac{\\alpha - \\beta}{2})");
		p.section("LAW OF SINES", 0.76, 1)
				.m("\\frac{sin \\alpha}{a} = \\frac{sin \\beta}{b} = \\frac{sin \\gamma}{c}");
		p.section("LAW OF TANGENTS", 0.76, 1)
				.m("\\frac{a - b}{a + b} = \\frac{tan[\\frac{1}{2}(\\alpha - \\beta)]}{tan[\\frac{1}{2}(\\alpha + \\beta)]}")
				.m("\\frac{b - c}{b + c} = \\frac{tan[\\frac{1}{2}(\\beta - \\gamma)]}{tan[\\frac{1}{2}(\\beta + \\gamma)]}")
				.m("\\frac{a - c}{a + c} = \\frac{tan[\\frac{1}{2}(\\alpha - \\gamma)]}{tan[\\frac{1}{2}(\\alpha + \\gamma)]}");
		p.section("SUM/DIFFERENCE IDENTITIES", 0, 0.38)
				.m("sin(\\alpha \\pm \\beta) = sin \\alpha cos \\beta \\pm cos \\alpha sin \\beta")
				.m("cos(\\alpha \\pm \\beta) = cos \\alpha cos \\beta \\mp sin \\alpha sin \\beta")
				.m("tan(\\alpha \\pm \\beta) = \\frac{tan \\alpha \\pm tan \\beta}{1 \\mp tan \\alpha tan \\beta}");
		p.section("MOLLWEIDE'S FORMULA", 0.38, 0.76)
				.m("\\frac{a + b}{c} = \\frac{cos[\\frac{1}{2}(\\alpha - \\beta)]}{sin(\\frac{1}{2}\\gamma)}");
		p.section("COFUNCTION IDENTITIES", 0.76, 1)
				.m("sin(\\frac{\\pi}{2} - \\theta) = cos \\theta")
				.m("csc(\\frac{\\pi}{2} - \\theta) = sec \\theta")
				.m("tan(\\frac{\\pi}{2} - \\theta) = cot \\theta")
				.m("cos(\\frac{\\pi}{2} - \\theta) = sin \\theta")
				.m("sec(\\frac{\\pi}{2} - \\theta) = csc \\theta")
				.m("cot(\\frac{\\pi}{2} - \\theta) = tan \\theta");
		return p;
	}

	private static Page trigDefinitions()
	{
		Page p = new Page("Trig Definitions", "TRIGONOMETRY", "DEFINITION");
		p.section("RIGHT TRIANGLE DEFINITION", 0, 0.62)
				.m2("sin \\theta = \\frac{opposite}{hypotenuse}", "csc \\theta = \\frac{hypotenuse}{opposite}")
				.m2("cos \\theta = \\frac{adjacent}{hypotenuse}", "sec \\theta = \\frac{hypotenuse}{adjacent}")
				.m2("tan \\theta = \\frac{opposite}{adjacent}", "cot \\theta = \\frac{adjacent}{opposite}")
				.art(Art.TRIANGLE, 0.36, 0);
		p.section("UNIT CIRCLE DEFINITION", 0, 0.62)
				.m("sin \\theta = y")
				.m("cos \\theta = x")
				.m("tan \\theta = \\frac{y}{x}")
				.m("csc \\theta = \\frac{1}{y}")
				.m("sec \\theta = \\frac{1}{x}")
				.m("cot \\theta = \\frac{x}{y}")
				.art(Art.CIRCLE, 0.8, 560);
		p.section("INVERSE TRIG FUNCTION NOTATION", 0, 0.31)
				.m("sin^{-1} x \\equiv arcsin x \\equiv Asin x")
				.m("cos^{-1} x \\equiv arccos x \\equiv Acos x")
				.m("tan^{-1} x \\equiv arctan x \\equiv Atan x");
		p.section("INVERSE TRIG DOMAIN", 0.31, 0.62)
				.m("sin^{-1} x : \\; -1 \\le x \\le 1")
				.m("cos^{-1} x : \\; -1 \\le x \\le 1")
				.m("tan^{-1} x : \\; -\\infty \\le x \\le \\infty");
		p.section("TRIG FUNCTIONS RANGE", 0.62, 1)
				.m("-1 \\le sin \\theta \\le 1")
				.m("-1 \\le cos \\theta \\le 1")
				.m("-\\infty \\le tan \\theta \\le \\infty")
				.m("csc \\theta \\ge 1 \\; and \\; csc \\theta \\le -1")
				.m("sec \\theta \\ge 1 \\; and \\; sec \\theta \\le -1")
				.m("-\\infty \\le cot \\theta \\le \\infty");
		p.section("TRIG FUNCTIONS DOMAIN", 0.62, 1)
				.m("sin \\theta, \\; \\theta can be any angle")
				.m("cos \\theta, \\; \\theta can be any angle")
				.m("tan \\theta, \\; \\theta \\ne (n + \\frac{1}{2})\\pi, \\quad n = 0, \u00b11, \u00b12, \u2026")
				.m("csc \\theta, \\; \\theta \\ne n\\pi, \\quad n = 0, \u00b11, \u00b12, \u2026")
				.m("sec \\theta, \\; \\theta \\ne (n + \\frac{1}{2})\\pi, \\quad n = 0, \u00b11, \u00b12, \u2026")
				.m("cot \\theta, \\; \\theta \\ne n\\pi, \\quad n = 0, \u00b11, \u00b12, \u2026");
		p.section("TRIG FUNCTIONS PERIOD", 0.62, 1)
				.m2("sin(\\omega\\theta) \\to T = \\frac{2\\pi}{\\omega}", "csc(\\omega\\theta) \\to T = \\frac{2\\pi}{\\omega}")
				.m2("cos(\\omega\\theta) \\to T = \\frac{2\\pi}{\\omega}", "sec(\\omega\\theta) \\to T = \\frac{2\\pi}{\\omega}")
				.m2("tan(\\omega\\theta) \\to T = \\frac{\\pi}{\\omega}", "cot(\\omega\\theta) \\to T = \\frac{\\pi}{\\omega}");
		p.section("INVERSE TRIG FUNCTION RANGE", 0.62, 1)
				.m("-\\frac{\\pi}{2} \\le sin^{-1} x \\le \\frac{\\pi}{2}")
				.m("0 \\le cos^{-1} x \\le \\pi")
				.m("-\\frac{\\pi}{2} \\le tan^{-1} x \\le \\frac{\\pi}{2}");
		return p;
	}

	private static Page algebra()
	{
		Page p = new Page("Algebra", "ALGEBRA", "PROPERTIES");
		double[] lab = { 0, 0.3 };
		p.section("ARITHMETIC PROPERTIES", 0, 0.45)
				.cols(lab, "#ASSOCIATIVE", "a(bc) = (ab)c")
				.cols(lab, "#COMMUTATIVE", "a + b = b + a \\; and \\; ab = ba")
				.cols(lab, "#DISTRIBUTIVE", "a(b + c) = ab + ac");
		p.section("ARITHMETIC OPERATIONS EXAMPLES", 0, 0.45)
				.m2("ab + ac = a(b + c)", "\\frac{a}{b} - \\frac{c}{d} = \\frac{ad - bc}{bd}")
				.m2("a(\\frac{b}{c}) = \\frac{ab}{c}", "\\frac{a - b}{c - d} = \\frac{b - a}{d - c}")
				.m2("\\frac{(\\frac{a}{b})}{c} = \\frac{a}{bc}", "\\frac{a + b}{c} = \\frac{a}{c} + \\frac{b}{c}")
				.m2("\\frac{a}{(\\frac{b}{c})} = \\frac{ac}{b}", "\\frac{ab + ac}{a} = b + c, \\; a \\ne 0")
				.m2("\\frac{a}{b} + \\frac{c}{d} = \\frac{ad + bc}{bd}", "\\frac{(\\frac{a}{b})}{(\\frac{c}{d})} = \\frac{ad}{bc}");
		p.section("QUADRATIC EQUATION", 0, 0.45)
				.m("For the equation \\; ax^{2} + bx + c = 0, \\qquad x = \\frac{-b \\pm \\sqrt{b^{2} - 4ac}}{2a}");
		p.section("EXPONENT PROPERTIES", 0.45, 0.70)
				.m("a^{n}a^{m} = a^{n+m}")
				.m("(a^{n})^{m} = a^{nm}")
				.m("(ab)^{n} = a^{n}b^{n}")
				.m("a^{-n} = \\frac{1}{a^{n}}")
				.m("(\\frac{a}{b})^{-n} = (\\frac{b}{a})^{n} = \\frac{b^{n}}{a^{n}}")
				.m("\\frac{a^{n}}{a^{m}} = a^{n - m} = \\frac{1}{a^{m - n}}")
				.m("a^{0} = 1, \\; a \\ne 0")
				.m("(\\frac{a}{b})^{n} = \\frac{a^{n}}{b^{n}}")
				.m("\\frac{1}{a^{-n}} = a^{n}")
				.m("a^{\\frac{n}{m}} = (a^{\\frac{1}{m}})^{n} = (a^{n})^{\\frac{1}{m}}");
		p.section("PROPERTIES OF INEQUALITIES", 0.70, 1)
				.t("If a < b then a + c < b + c and a \u2212 c < b \u2212 c")
				.t("If a < b and c > 0 then ac < bc and a/c < b/c")
				.t("If a < b and c < 0 then ac > bc and a/c > b/c");
		p.section("PROPERTIES OF COMPLEX NUMBERS", 0.70, 1)
				.m("i = \\sqrt{-1}")
				.m("i^{2} = -1")
				.m("\\sqrt{-a} = i\\sqrt{a}, \\quad a \\ge 0")
				.m("(a + bi) + (c + di) = a + c + (b + d)i")
				.m("(a + bi) - (c + di) = a - c + (b - d)i")
				.m("(a + bi)(c + di) = ac - bd + (ad + bc)i")
				.m("(a + bi)(a - bi) = a^{2} + b^{2}")
				.m("|a + bi| = \\sqrt{a^{2} + b^{2}}")
				.m("\\overline{(a + bi)} = a - bi")
				.m("\\overline{(a + bi)}(a + bi) = |a + bi|^{2}")
				.m("\\frac{1}{(a + bi)} = \\frac{(a - bi)}{(a + bi)(a - bi)} = \\frac{a - bi}{a^{2} + b^{2}}");
		p.section("RADICAL PROPERTIES", 0, 0.22)
				.t("a, b \u2265 0 for even n")
				.m("\\sqrt[n]{a} = a^{\\frac{1}{n}}")
				.m("\\sqrt[m]{\\sqrt[n]{a}} = \\sqrt[mn]{a}")
				.m("\\sqrt[n]{ab} = \\sqrt[n]{a}\\sqrt[n]{b}")
				.m("\\sqrt[n]{\\frac{a}{b}} = \\frac{\\sqrt[n]{a}}{\\sqrt[n]{b}}")
				.m("\\sqrt[n]{a^{n}} = a, \\; if n is odd")
				.m("\\sqrt[n]{a^{n}} = |a|, \\; if n is even");
		p.section("LOGARITHM PROPERTIES", 0.22, 0.47)
				.m("if \\; y = log_{b} x \\; then \\; b^{y} = x")
				.m("log_{b} b = 1 \\; and \\; log_{b} 1 = 0")
				.m("log_{b} b^{x} = x")
				.m("b^{log_{b} x} = x")
				.m("log_{a} x = \\frac{log_{b} x}{log_{b} a}")
				.m("log_{b}(x^{r}) = r log_{b} x")
				.m("log_{b}(xy) = log_{b} x + log_{b} y")
				.m("log_{b}(\\frac{x}{y}) = log_{b} x - log_{b} y");
		p.section("COMMON FACTORING EXAMPLES", 0.47, 0.76)
				.m("x^{2} - a^{2} = (x + a)(x - a)")
				.m("x^{2} + 2ax + a^{2} = (x + a)^{2}")
				.m("x^{2} - 2ax + a^{2} = (x - a)^{2}")
				.m("x^{2} + (a + b)x + ab = (x + a)(x + b)")
				.m("x^{3} + 3ax^{2} + 3a^{2}x + a^{3} = (x + a)^{3}")
				.m("x^{3} + a^{3} = (x + a)(x^{2} - ax + a^{2})")
				.m("x^{3} - a^{3} = (x - a)(x^{2} + ax + a^{2})")
				.m("x^{2n} - a^{2n} = (x^{n} - a^{n})(x^{n} + a^{n})");
		p.section("ABSOLUTE VALUE", 0.76, 1)
				.m("|a| = a, \\; if a \\ge 0")
				.m("|a| = -a, \\; if a < 0")
				.m("|a| = |-a|")
				.m("|a| \\ge 0")
				.m("|ab| = |a||b|")
				.m("|\\frac{a}{b}| = \\frac{|a|}{|b|}")
				.m("|a + b| \\le |a| + |b|");
		p.section("COMPLETING THE SQUARE", 0.47, 1)
				.m("ax^{2} + bx + c = a(\u2026)^{2} + constant")
				.t("1. Divide by the coefficient a.")
				.t("2. Move the constant to the other side.")
				.t("3. Take half of the coefficient b/a, square it and add it to both sides.")
				.t("4. Factor the left side of the equation.")
				.t("5. Use the square root property.")
				.t("6. Solve for x.");
		return p;
	}

	// ------------------------------------------------------------ where to open

	/**
	 * The page and section that go with a calculus skill or topic id (calc.rules.chain, calc.integrals), so the
	 * sheet opens on the formulas you need. The section is null when the whole page is the best fit.
	 */
	static Object[] spot(String id)
	{
		String[][] map = {
			{ "calc.limits.factor", "0", "LIMIT EVALUATION METHOD \u2013 FACTOR AND CANCEL" },
			{ "calc.limits.inf", "0", "LIMIT EVALUATIONS AT \u00b1\u221e" },
			{ "calc.limits", "0", "PROPERTIES OF LIMITS" },
			{ "calc.deriv.power", "0", "POWER RULE" },
			{ "calc.deriv.point", "0", "DERIVATIVE DEFINITION" },
			{ "calc.deriv", "0", "COMMON DERIVATIVES" },
			{ "calc.rules.product", "0", "PRODUCT RULE" },
			{ "calc.rules.quotient", "0", "QUOTIENT RULE" },
			{ "calc.rules", "0", "CHAIN RULE AND OTHER EXAMPLES" },
			{ "calc.riemann.sigma", "1", "DEFINITE INTEGRAL DEFINITION" },
			{ "calc.riemann", "1", "APPROXIMATING DEFINITE INTEGRALS" },
			{ "calc.integrals.ftc", "1", "FUNDAMENTAL THEOREM OF CALCULUS" },
			{ "calc.integrals.usub", "1", "INTEGRATION BY SUBSTITUTION" },
			{ "calc.integrals.area", "1", "INTEGRATION PROPERTIES" },
			{ "calc.integrals", "1", "COMMON INTEGRALS" },
			{ "calc.tech.parts", "1", "INTEGRATION BY PARTS" },
			{ "calc.tech", "1", "COMMON INTEGRALS" },
			{ "calc.volumes", "1", null },
			{ "calc.double", "1", null } };
		if (id != null)
		{
			for (String[] m : map)
			{
				if (id.equals(m[0]) || id.startsWith(m[0] + "."))
				{
					return new Object[] { Integer.parseInt(m[1]), m[2] };
				}
			}
		}
		return new Object[] { 0, null };
	}

	static Section section(int page, String title)
	{
		if (title == null || page < 0 || page >= PAGES.size())
		{
			return null;
		}
		for (Section s : PAGES.get(page).sections)
		{
			if (s.title.equals(title))
			{
				return s;
			}
		}
		return null;
	}

	/** The section under a page point, or null. */
	static Section sectionAt(int page, double x, double y)
	{
		for (Section s : PAGES.get(page).sections)
		{
			if (x >= s.x && x <= s.x + s.w && y >= s.y && y <= s.y + s.h)
			{
				return s;
			}
		}
		return null;
	}

	/** Splits text into lines that fit in width. */
	static List<String> wrap(Graphics2D g, String s, Font f, double width)
	{
		s = SheetMath.fnParens(s);
		FontMetrics fm = g.getFontMetrics(f);
		List<String> lines = new ArrayList<>();
		for (String para : s.split("\n"))
		{
			StringBuilder line = new StringBuilder();
			for (String word : para.split(" "))
			{
				String test = line.length() == 0 ? word : line + " " + word;
				if (fm.stringWidth(test) > width && line.length() > 0)
				{
					lines.add(line.toString());
					line = new StringBuilder(word);
				}
				else
				{
					line = new StringBuilder(test);
				}
			}
			lines.add(line.toString());
		}
		return lines;
	}

	// ------------------------------------------------------------ the pictures for the sheet panel

	/** Page-unit to picture-pixel scale: sharp when the panel is widened to a full Retina window. */
	static final double PX = 2.0;

	/** The five pages as pictures for {@link CheatSheet}, drawn on demand and the last two kept. */
	static final class Pages implements CheatSheet.Pages {
		private final java.util.LinkedHashMap<String, BufferedImage> cache = new java.util.LinkedHashMap<>(4, 0.75f, true);

		@Override
		public String title()
		{
			return "Calculus formula sheet";
		}

		@Override
		public String[] tabs()
		{
			String[] t = new String[PAGES.size()];
			for (int i = 0; i < t.length; i++)
			{
				t[i] = PAGES.get(i).tab;
			}
			return t;
		}

		@Override
		public String[] shortTabs()
		{
			return new String[] { "Derivatives", "Integrals", "Trig IDs", "Trig Defs", "Algebra" };
		}

		@Override
		public synchronized BufferedImage image(int page, int look)
		{
			String key = page + ":" + look;
			BufferedImage img = cache.get(key);
			if (img == null)
			{
				img = render(PAGES.get(page), LOOKS[look]);
				cache.put(key, img);
				while (cache.size() > 2)
				{
					cache.remove(cache.keySet().iterator().next());
				}
			}
			return img;
		}

		@Override
		public int paper(int page, int look)
		{
			return LOOKS[look].paper.getRGB();
		}

		@Override
		public String missing()
		{
			return "Couldn't draw the formula sheet.";
		}

		@Override
		public Rectangle section(int page, String title)
		{
			Section s = FormulaSheet.section(page, title);
			return s == null ? null : px(s);
		}

		@Override
		public String sectionAt(int page, double x, double y)
		{
			Section s = FormulaSheet.sectionAt(page, x / PX, y / PX);
			return s == null ? null : s.title;
		}

		private static Rectangle px(Section s)
		{
			return new Rectangle((int) Math.floor(s.x * PX), (int) Math.floor(s.y * PX), (int) Math.ceil(s.w * PX), (int) Math.ceil(s.h * PX));
		}
	}

	static BufferedImage render(Page p, Look k)
	{
		BufferedImage img = new BufferedImage((int) Math.ceil(W * PX), (int) Math.ceil(p.h * PX), BufferedImage.TYPE_INT_RGB);
		Graphics2D g = img.createGraphics();
		g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
		g.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
		g.setRenderingHint(RenderingHints.KEY_FRACTIONALMETRICS, RenderingHints.VALUE_FRACTIONALMETRICS_ON);
		g.setRenderingHint(RenderingHints.KEY_STROKE_CONTROL, RenderingHints.VALUE_STROKE_PURE);
		g.scale(PX, PX);
		draw(g, p, k);
		g.dispose();
		return img;
	}

	// ------------------------------------------------------------ layout

	static Font prose(boolean bold)
	{
		return Theme.font(PROSE, bold);
	}

	/** Size a formula so it fits in the width it has (never bigger than MATH). */
	static float fitSize(String markup, double width)
	{
		double w = SheetMath.layout(markup, MATH).width();
		return w <= width ? MATH : (float) (MATH * width / w * 0.98);
	}

	/** The inner width of cell i of a row in a section body of the given width. */
	static double cellWidth(Row r, int i, double inner)
	{
		double end = i + 1 < r.at.length ? r.at[i + 1] : 1;
		return (end - r.at[i]) * inner - (i + 1 < r.at.length ? 14 : 0);
	}

	static double lineHeight(String line, double width)
	{
		if (line.startsWith("#"))
		{
			return wrap(MEASURE, line.substring(1), prose(false), width).size() * PROSE * 1.35 + 4;
		}
		SheetMath.Box b = SheetMath.layout(line, fitSize(line, width));
		return b.ascent() + b.descent() + 9;
	}

	static double rowHeight(Row r, double inner)
	{
		double h = 0;
		for (int i = 0; i < r.cells.length; i++)
		{
			double ch = 0;
			for (String line : r.cells[i].split("\n"))
			{
				ch += lineHeight(line, cellWidth(r, i, inner));
			}
			h = Math.max(h, ch);
		}
		return h + 2;
	}

	/** Sections go top to bottom, each one starting below whatever is already in its columns. */
	static void layout(Page p)
	{
		int buckets = 200;
		double top = MARGIN + 62;   // under the page banner
		double[] floor = new double[buckets];
		java.util.Arrays.fill(floor, top);
		double usable = W - 2 * MARGIN;
		for (Section s : p.sections)
		{
			int b0 = (int) Math.round(s.f0 * buckets);
			int b1 = (int) Math.round(s.f1 * buckets);
			double y = top;
			for (int i = b0; i < b1; i++)
			{
				y = Math.max(y, floor[i]);
			}
			s.x = MARGIN + s.f0 * usable + GUTTER / 2;
			s.w = (s.f1 - s.f0) * usable - GUTTER;
			s.y = y;
			double inner = innerWidth(s);
			double body = 10;
			for (Row r : s.rows)
			{
				r.h = rowHeight(r, inner);
				body += r.h;
			}
			body = Math.max(body + 8, s.artHeight);
			if (s.art == Art.TRIANGLE)
			{
				body = Math.max(body, 190);
			}
			s.h = HEAD + body;
			for (int i = b0; i < b1; i++)
			{
				floor[i] = y + s.h + GUTTER;
			}
		}
		double bottom = top;
		for (double f : floor)
		{
			bottom = Math.max(bottom, f);
		}
		p.h = bottom + MARGIN - GUTTER;
	}

	static double innerWidth(Section s)
	{
		return (s.w - 24) * (1 - s.artFrac);
	}

	// ------------------------------------------------------------ drawing (in page units)

	static void draw(Graphics2D g, Page p, Look k)
	{
		g.setColor(k.paper);
		g.fill(new Rectangle2D.Double(0, 0, W, p.h));
		// banner like the paper sheet
		g.setColor(k.header);
		g.fill(new Rectangle2D.Double(MARGIN, MARGIN, W - 2 * MARGIN, 50));
		g.setColor(k.headText);
		g.setFont(Theme.font(34, true));
		g.drawString(p.title, (float) (MARGIN + 14), (float) (MARGIN + 38));
		g.setFont(Theme.font(24, true));
		FontMetrics fm = g.getFontMetrics();
		g.drawString(p.subtitle, (float) (W - MARGIN - 14 - fm.stringWidth(p.subtitle)), (float) (MARGIN + 36));
		for (Section s : p.sections)
		{
			drawSection(g, s, k);
		}
	}

	static void drawSection(Graphics2D g, Section s, Look k)
	{
		g.setColor(k.box);
		g.fill(new Rectangle2D.Double(s.x, s.y, s.w, s.h));
		g.setColor(k.header);
		g.fill(new Rectangle2D.Double(s.x, s.y, s.w, HEAD));
		g.setColor(k.rule);
		g.setStroke(new BasicStroke(1f));
		g.draw(new Rectangle2D.Double(s.x, s.y, s.w, s.h));
		g.setColor(k.headText);
		g.setFont(Theme.font(15, true));
		g.drawString(s.title, (float) (s.x + 10), (float) (s.y + 21));

		double inner = innerWidth(s);
		double x0 = s.x + 12;
		double y = s.y + HEAD + 10;
		for (Row r : s.rows)
		{
			for (int i = 0; i < r.cells.length; i++)
			{
				double cx = x0 + r.at[i] * inner;
				double cw = cellWidth(r, i, inner);
				double ly = y;
				for (String line : r.cells[i].split("\n"))
				{
					double lh = lineHeight(line, cw);
					if (line.startsWith("#"))
					{
						Font f = prose(r.header);
						g.setFont(f);
						g.setColor(r.header ? k.soft : k.ink);
						double ty = ly + PROSE;
						for (String w : wrap(MEASURE, line.substring(1), f, cw))
						{
							g.drawString(w, (float) cx, (float) ty);
							ty += PROSE * 1.35;
						}
					}
					else
					{
						float size = fitSize(line, cw);
						SheetMath.Box b = SheetMath.layout(line, size);
						SheetMath.draw(g, line, cx, ly + 4 + b.ascent(), size, k.ink);
					}
					ly += lh;
				}
			}
			y += r.h;
		}
		if (s.art == Art.TRIANGLE)
		{
			drawTriangle(g, s.x + s.w * (1 - s.artFrac), s.y + HEAD, s.w * s.artFrac, s.h - HEAD, k);
		}
		else if (s.art == Art.CIRCLE)
		{
			drawCircle(g, s.x + s.w * (1 - s.artFrac), s.y + HEAD, s.w * s.artFrac, s.h - HEAD, k);
		}
	}

	private static void drawTriangle(Graphics2D g, double x, double y, double w, double h, Look k)
	{
		double ax = x + 30;
		double ay = y + h - 36;
		double bx = x + w - 96;
		double cy = y + 22;
		Path2D t = new Path2D.Double();
		t.moveTo(ax, ay);
		t.lineTo(bx, ay);
		t.lineTo(bx, cy);
		t.closePath();
		g.setColor(k.ink);
		g.setStroke(new BasicStroke(2f));
		g.draw(t);
		g.setStroke(new BasicStroke(1.2f));
		g.draw(new Rectangle2D.Double(bx - 14, ay - 14, 14, 14));   // right angle
		g.draw(new java.awt.geom.Arc2D.Double(ax - 46, ay - 46, 92, 92, 0, Math.toDegrees(Math.atan2(ay - cy, bx - ax)), java.awt.geom.Arc2D.OPEN));
		Font f = Theme.font(16, false);
		g.setFont(f);
		g.drawString("θ", (float) (ax + 52), (float) (ay - 10));
		g.drawString("adjacent", (float) ((ax + bx) / 2 - 30), (float) (ay + 22));
		g.drawString("opposite", (float) (bx + 8), (float) ((ay + cy) / 2 + 5));
		java.awt.geom.AffineTransform old = g.getTransform();
		double ang = Math.atan2(cy - ay, bx - ax);
		g.translate((ax + bx) / 2 - 40, (ay + cy) / 2 - 12);
		g.rotate(ang);
		g.drawString("hypotenuse", 0f, 0f);
		g.setTransform(old);
	}

	/** The unit circle: every 30° and 45° angle with degrees, radians and (cos, sin). */
	private static void drawCircle(Graphics2D g, double x, double y, double w, double h, Look k)
	{
		double cx = x + w / 2 - 10;
		double cy = y + h / 2;
		double r = Math.min(w, h) / 2 - 92;
		int[] deg = { 0, 30, 45, 60, 90, 120, 135, 150, 180, 210, 225, 240, 270, 300, 315, 330 };
		String[] rad = { "0", "π/6", "π/4", "π/3", "π/2", "2π/3", "3π/4", "5π/6", "π", "7π/6", "5π/4", "4π/3", "3π/2", "5π/3", "7π/4", "11π/6" };
		String[] pt = { "(1, 0)", "(√3/2, 1/2)", "(√2/2, √2/2)", "(1/2, √3/2)", "(0, 1)", "(−1/2, √3/2)", "(−√2/2, √2/2)", "(−√3/2, 1/2)", "(−1, 0)",
			"(−√3/2, −1/2)", "(−√2/2, −√2/2)", "(−1/2, −√3/2)", "(0, −1)", "(1/2, −√3/2)", "(√2/2, −√2/2)", "(√3/2, −1/2)" };
		g.setStroke(new BasicStroke(1f));
		g.setColor(k.rule);
		g.draw(new Line2D.Double(cx - r - 14, cy, cx + r + 14, cy));
		g.draw(new Line2D.Double(cx, cy - r - 14, cx, cy + r + 14));
		for (int d : deg)
		{
			double t = Math.toRadians(d);
			g.setColor(k.spoke);
			g.draw(new Line2D.Double(cx, cy, cx + r * Math.cos(t), cy - r * Math.sin(t)));
		}
		g.setColor(k.ink);
		g.setStroke(new BasicStroke(2f));
		g.draw(new java.awt.geom.Ellipse2D.Double(cx - r, cy - r, 2 * r, 2 * r));
		Font small = Theme.font(12, false);
		Font rf = Theme.font(13, true);
		Font cf = Theme.font(14, false);
		for (int i = 0; i < deg.length; i++)
		{
			double t = Math.toRadians(deg[i]);
			double c = Math.cos(t);
			double s = Math.sin(t);
			g.setColor(k.art);
			g.fill(new java.awt.geom.Ellipse2D.Double(cx + r * c - 3.5, cy - r * s - 3.5, 7, 7));
			// radians just inside the circle, degrees further in
			centered(g, rad[i], cx + (r - 26) * c, cy - (r - 26) * s, rf, k.art);
			centered(g, deg[i] + "°", cx + (r * 0.58) * c, cy - (r * 0.58) * s, small, k.soft);
			// (cos, sin) outside
			g.setFont(cf);
			FontMetrics fm = g.getFontMetrics();
			int tw = fm.stringWidth(pt[i]);
			double px = cx + (r + 10) * c;
			double py = cy - (r + 10) * s;
			double tx = Math.abs(c) < 0.01 ? px - tw / 2.0 : c > 0 ? px + 2 : px - tw - 2;
			double ty = Math.abs(s) < 0.01 ? py + 5 : s > 0 ? py - 2 : py + 13;
			if (Math.abs(c) < 0.01)
			{
				ty = s > 0 ? py - 4 : py + 16;
			}
			g.setColor(k.ink);
			g.drawString(pt[i], (float) tx, (float) ty);
		}
	}

	private static void centered(Graphics2D g, String s, double x, double y, Font f, Color c)
	{
		g.setFont(f);
		g.setColor(c);
		FontMetrics fm = g.getFontMetrics();
		g.drawString(s, (float) (x - fm.stringWidth(s) / 2.0), (float) (y + fm.getAscent() / 2.0 - 2));
	}
}
