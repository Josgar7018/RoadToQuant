package roadToQuant;

import static roadToQuant.Art.*;

/** Linear algebra and discrete math pictures. */
final class ArtsAlgebra {

	private ArtsAlgebra()
	{
	}

	static Art of(String id)
	{
		switch (id)
		{
		case "discrete.sets.ops":
			return setOps();
		case "linalg.vec.add":
			return vecAdd();
		case "linalg.vec.dot":
			return dotProduct();
		case "linalg.vec.angle":
			return angle();
		case "linalg.mat.mul":
			return matMul();
		case "linalg.mat.mv":
			return matVec();
		case "linalg.mat.trans":
			return transpose();
		case "linalg.det.det2":
			return det2();
		case "linalg.det.inv":
			return inverse();
		case "linalg.sys.solve2":
			return twoLines();
		case "linalg.sys.count":
			return howMany();
		case "linalg.eigen.vals":
		case "linalg.eigen.vecs":
			return eigen();
		case "linalg.fin.cov":
			return clouds();
		case "linalg.fin.port":
			return frontier(false);
		case "linalg.fin.minvar":
			return frontier(true);
		case "discrete.logic.count":
			return truthTable();
		case "discrete.sets.ie":
			return inclusionExclusion();
		case "discrete.sets.power":
			return subsetTree();
		case "discrete.sets.func":
			return functions();
		case "discrete.proofs.step":
			return dominoes();
		case "discrete.nt.gcd":
			return euclid();
		case "discrete.nt.mod":
			return clock();
		case "discrete.nt.base":
			return binary();
		case "discrete.nt.div":
			return factorTree();
		case "discrete.rec.linear":
			return fibBars();
		case "discrete.rec.count":
			return tilings();
		case "discrete.rec.master":
			return recursionTree();
		case "discrete.comb.pigeon":
			return pigeons();
		case "discrete.comb.binom":
			return pascal();
		case "discrete.comb.catalan":
			return dyck();
		case "discrete.graphs.degree":
			return degrees();
		case "discrete.graphs.trees":
			return treeEdges();
		case "discrete.graphs.euler":
			return euler();
		case "discrete.graphs.paths":
			return lattice();
		case "discrete.rel.props":
			return relation();
		case "discrete.algo.loops":
			return loops();
		case "discrete.algo.growth":
			return growth();
		case "discrete.algo.bits":
			return halving();
		default:
			return null;
		}
	}

	static Art setOps()
	{
		Art a = new Art(300);
		double cx = 420;
		double cy = 160;
		double r = 100;
		a.beat("Two sets, $A$ and $B$, drawn as circles. The overlap is what they share.");
		a.add((g, p) -> {
			fade(g, p);
			LessonArt.universe(g, 150, 30, 540, 255, "everything");
			LessonArt.venn(g, cx, cy, r, "none", p, "$A$", "$B$");
		});
		a.beat("**Union** $A \\cup B$: in $A$, in $B$, or in both.");
		a.only((g, p) -> LessonArt.venn(g, cx, cy, r, "AorB", p, "$A$", "$B$"));
		a.beat("**Intersection** $A \\cap B$: in both at once.");
		a.only((g, p) -> LessonArt.venn(g, cx, cy, r, "AB", p, "$A$", "$B$"));
		a.beat("**Difference** $A \\setminus B$: in $A$ but not in $B$.");
		a.only((g, p) -> LessonArt.venn(g, cx, cy, r, "AnotB", p, "$A$", "$B$"));
		return a;
	}

	// ------------------------------------------------------------------ linear algebra

	/** A square grid for vectors: unit = px per unit, origin at (ox, oy). */
	static void plane(java.awt.Graphics2D g, double ox, double oy, double unit, int nx0, int nx1, int ny0, int ny1)
	{
		g.setColor(alpha(FAINT, 0.4));
		stroke(g, 1f);
		for (int i = nx0; i <= nx1; i++)
		{
			g.draw(new java.awt.geom.Line2D.Double(ox + i * unit, oy - ny1 * unit, ox + i * unit, oy - ny0 * unit));
		}
		for (int j = ny0; j <= ny1; j++)
		{
			g.draw(new java.awt.geom.Line2D.Double(ox + nx0 * unit, oy - j * unit, ox + nx1 * unit, oy - j * unit));
		}
		line(g, ox + nx0 * unit, oy, ox + nx1 * unit, oy, FAINT, 1.8f);
		line(g, ox, oy - ny1 * unit, ox, oy - ny0 * unit, FAINT, 1.8f);
	}

	static Art vecAdd()
	{
		double ox = 260;
		double oy = 250;
		double u = 40;
		Art a = new Art(290);
		a.beat("Two vectors: $u = (3, 1)$ and $v = (1, 3)$. Each is an arrow: so far right, so far up.");
		a.add((g, p) -> {
			plane(g, ox, oy, u, -1, 8, -1, 5);
			arrowGrow(g, ox, oy, ox + 3 * u, oy - 1 * u, p, BLUE, 3f);
			arrowGrow(g, ox, oy, ox + 1 * u, oy - 3 * u, p, ORANGE, 3f);
			fade(g, p);
			text(g, "$u$", ox + 3 * u + 14, oy - u + 10, 18, BLUE);
			text(g, "$v$", ox + u - 14, oy - 3 * u - 10, 18, ORANGE);
		});
		a.beat("To add, put $v$'s tail on $u$'s tip (tip to tail).");
		a.add((g, p) -> {
			double sx = ox + 3 * u * Art.ease(p);
			double sy = oy - 1 * u * Art.ease(p);
			fade(g, 0.9);
			arrow(g, sx, sy, sx + u, sy - 3 * u, alpha(ORANGE, 0.9), 2.6f);
		});
		a.beat("The sum goes from the start to the end: $u + v = (3 + 1, 1 + 3) = (4, 4)$. Add the parts.");
		a.add((g, p) -> {
			arrowGrow(g, ox, oy, ox + 4 * u, oy - 4 * u, p, GREEN, 3.4f);
			fade(g, p);
			text(g, "$u + v = (4, 4)$", ox + 4 * u + 70, oy - 4 * u, 18, GREEN);
		});
		a.beat("Scaling stretches: $2u = (6, 2)$, same direction, twice as long.");
		a.add((g, p) -> {
			arrowGrow(g, ox, oy + 2, ox + 6 * u, oy - 2 * u + 2, p, alpha(BLUE, 0.6), 2.2f);
			fade(g, p);
			text(g, "$2u$", ox + 6 * u + 20, oy - 2 * u, 17, BLUE);
		});
		return a;
	}

	static Art dotProduct()
	{
		double ox = 200;
		double oy = 230;
		double u = 50;
		double[] av = { 4, 2.2 };
		double[] bv = { 5, 0 };
		Art a = new Art(290);
		a.beat("$a = (4, 2.2)$ and $b = (5, 0)$. The dot product multiplies matching parts and adds: $a \\cdot b = 4 \\cdot 5 + 2.2 \\cdot 0 = 20$.");
		a.add((g, p) -> {
			plane(g, ox, oy, u, -1, 9, -1, 4);
			arrowGrow(g, ox, oy, ox + av[0] * u, oy - av[1] * u, p, BLUE, 3f);
			arrowGrow(g, ox, oy, ox + bv[0] * u, oy, p, ORANGE, 3f);
			fade(g, p);
			text(g, "$a$", ox + av[0] * u + 14, oy - av[1] * u, 18, BLUE);
			text(g, "$b$", ox + bv[0] * u + 18, oy + 16, 18, ORANGE);
		});
		a.beat("Geometrically: drop $a$ straight down onto $b$. The shadow has length 4.");
		a.add((g, p) -> {
			g.setColor(alpha(DIM, p));
			dashed(g, 1.6f);
			g.draw(new java.awt.geom.Line2D.Double(ox + av[0] * u, oy - av[1] * u, ox + av[0] * u, oy - av[1] * u * (1 - p)));
			line(g, ox, oy, ox + av[0] * u * Art.ease(p), oy, GOLD, 6f);
			fade(g, p);
			text(g, "shadow 4", ox + 2 * u, oy + 22, 15, GOLD);
		});
		a.beat("$a \\cdot b$ = (shadow) $\\times$ (length of $b$) $= 4 \\times 5 = 20$. Perpendicular vectors cast no shadow, so their dot product is 0.");
		return a;
	}

	static Art angle()
	{
		double ox = 300;
		double oy = 240;
		double u = 55;
		double[] av = { 3, 3 };
		double[] bv = { 4, 0.8 };
		Art a = new Art(290);
		a.beat("$a = (3, 3)$ and $b = (4, 0.8)$. What's the angle $\\theta$ between them?");
		a.add((g, p) -> {
			plane(g, ox, oy, u, -1, 6, -1, 4);
			arrowGrow(g, ox, oy, ox + av[0] * u, oy - av[1] * u, p, BLUE, 3f);
			arrowGrow(g, ox, oy, ox + bv[0] * u, oy - bv[1] * u, p, ORANGE, 3f);
		});
		a.beat("$a \\cdot b = |a| |b| \\cos \\theta$, so $\\cos \\theta = \\frac{a \\cdot b}{|a| |b|}$. Here $\\frac{14.4}{4.24 \\times 4.08} \\approx 0.83$, so $\\theta \\approx 34$°.");
		a.add((g, p) -> {
			double a1 = Math.toDegrees(Math.atan2(av[1], av[0]));
			double a2 = Math.toDegrees(Math.atan2(bv[1], bv[0]));
			g.setColor(GOLD);
			stroke(g, 2.4f);
			g.draw(new java.awt.geom.Arc2D.Double(ox - 60, oy - 60, 120, 120, a2, (a1 - a2) * p, java.awt.geom.Arc2D.OPEN));
			fade(g, p);
			text(g, "$\\theta$", ox + 78, oy - 34, 18, GOLD);
		});
		a.beat("The sign tells a lot: positive means less than 90°, zero means exactly 90°, negative means more than 90°.");
		return a;
	}

	/** A small matrix drawn as cells with brackets. */
	static void matrix(java.awt.Graphics2D g, double x, double y, double c, String[][] m, java.util.function.BiPredicate<Integer, Integer> lit, java.awt.Color hi)
	{
		int r = m.length;
		int k = m[0].length;
		for (int i = 0; i < r; i++)
		{
			for (int j = 0; j < k; j++)
			{
				boolean on = lit != null && lit.test(i, j);
				cell(g, x + j * c, y + i * c, c - 4, c - 4, m[i][j], on ? alpha(hi, 0.4) : PANEL, on ? hi : FAINT, INK, 17);
			}
		}
		g.setColor(DIM);
		stroke(g, 2f);
		double h = r * c - 4;
		double w = k * c - 4;
		g.draw(new java.awt.geom.Line2D.Double(x - 8, y - 4, x - 8, y + h + 4));
		g.draw(new java.awt.geom.Line2D.Double(x - 8, y - 4, x - 2, y - 4));
		g.draw(new java.awt.geom.Line2D.Double(x - 8, y + h + 4, x - 2, y + h + 4));
		g.draw(new java.awt.geom.Line2D.Double(x + w + 8, y - 4, x + w + 8, y + h + 4));
		g.draw(new java.awt.geom.Line2D.Double(x + w + 8, y - 4, x + w + 2, y - 4));
		g.draw(new java.awt.geom.Line2D.Double(x + w + 8, y + h + 4, x + w + 2, y + h + 4));
	}

	static Art matMul()
	{
		String[][] A = { { "1", "2" }, { "3", "4" } };
		String[][] B = { { "5", "6" }, { "7", "8" } };
		String[][] C0 = { { "", "" }, { "", "" } };
		String[][] C1 = { { "19", "" }, { "", "" } };
		String[][] C2 = { { "19", "22" }, { "", "" } };
		String[][] C3 = { { "19", "22" }, { "43", "50" } };
		double c = 58;
		Art a = new Art(260);
		a.beat("$AB$: each entry of the answer is a **row** of $A$ times a **column** of $B$.");
		a.beat("Row 1 of $A$ with column 1 of $B$: $1 \\cdot 5 + 2 \\cdot 7 = 19$. That's entry (1, 1).");
		a.beat("Row 1 with column 2: $1 \\cdot 6 + 2 \\cdot 8 = 22$.");
		a.beat("Row 2 with each column: $3 \\cdot 5 + 4 \\cdot 7 = 43$ and $3 \\cdot 6 + 4 \\cdot 8 = 50$. Row $i$, column $j$ gives entry $(i, j)$.");
		a.els.add(0, new Art.El(0, (g, p, b, t) -> {
			fade(g, b == 0 ? p : 1);
			int row = b == 0 ? -1 : b <= 2 ? 0 : 1;
			int col = b == 1 ? 0 : b == 2 ? 1 : -1;
			matrix(g, 150, 60, c, A, (i, j) -> i == row, BLUE);
			text(g, "$\\times$", 300, 118, 24, DIM);
			matrix(g, 350, 60, c, B, (i, j) -> col < 0 ? b == 3 : j == col, ORANGE);
			text(g, "$=$", 500, 118, 24, DIM);
			String[][] C = b == 0 ? C0 : b == 1 ? C1 : b == 2 ? C2 : C3;
			matrix(g, 550, 60, c, C, (i, j) -> (b == 1 && i == 0 && j == 0) || (b == 2 && i == 0 && j == 1) || (b == 3 && i == 1), GREEN);
		}));
		return a;
	}

	static Art matVec()
	{
		double ox = 300;
		double oy = 230;
		double u = 50;
		double[][] M = { { 2, 1 }, { 0, 1 } };
		Art a = new Art(290);
		a.beat("A matrix moves the whole plane. Watch where the two basic arrows $e_1 = (1, 0)$ and $e_2 = (0, 1)$ go.");
		a.add((g, p) -> {
			plane(g, ox, oy, u, -2, 7, -1, 4);
			arrowGrow(g, ox, oy, ox + u, oy, p, BLUE, 3f);
			arrowGrow(g, ox, oy, ox, oy - u, p, ORANGE, 3f);
		});
		a.beat("$\\mat{2,1;0,1}$ sends $e_1$ to its first column $(2, 0)$ and $e_2$ to its second column $(1, 1)$.");
		a.add((g, p) -> {
			double e = Art.ease(p);
			arrow(g, ox, oy, ox + u * (1 + e), oy, BLUE, 3f);
			arrow(g, ox, oy, ox + u * e, oy - u, ORANGE, 3f);
			g.setColor(alpha(TEAL, 0.18 * p));
			java.awt.geom.Path2D.Double sq = new java.awt.geom.Path2D.Double();
			sq.moveTo(ox, oy);
			sq.lineTo(ox + 2 * u, oy);
			sq.lineTo(ox + 3 * u, oy - u);
			sq.lineTo(ox + u, oy - u);
			sq.closePath();
			g.fill(sq);
		});
		a.beat("So $v = (1, 2)$ lands at $1 \\cdot (2, 0) + 2 \\cdot (1, 1) = (4, 2)$. That's $Mv$: the columns, weighted by $v$'s entries.");
		a.add((g, p) -> {
			arrowGrow(g, ox, oy, ox + u, oy - 2 * u, p, alpha(DIM, 0.9), 2.4f);
			arrowGrow(g, ox, oy, ox + 4 * u, oy - 2 * u, p, GREEN, 3.4f);
			fade(g, p);
			text(g, "$v$", ox + u - 14, oy - 2 * u - 10, 17, DIM);
			text(g, "$Mv = (4, 2)$", ox + 4 * u + 62, oy - 2 * u, 17, GREEN);
		});
		return a;
	}

	static Art transpose()
	{
		String[][] A = { { "1", "2", "3" }, { "4", "5", "6" } };
		String[][] T = { { "1", "4" }, { "2", "5" }, { "3", "6" } };
		double c = 54;
		Art a = new Art(250);
		a.beat("$A$ is $2 \\times 3$: 2 rows, 3 columns.");
		a.add((g, p) -> {
			fade(g, p);
			matrix(g, 160, 80, c, A, (i, j) -> i == 0, BLUE);
			text(g, "$A$", 240, 52, 20, INK);
		});
		a.beat("The transpose $A^T$ turns rows into columns: row 1 of $A$ becomes column 1 of $A^T$. It's $3 \\times 2$.");
		a.add((g, p) -> {
			fade(g, p);
			text(g, "$\\to$", 400, 134, 26, DIM);
			matrix(g, 500, 52, c, T, (i, j) -> j == 0, BLUE);
			text(g, "$A^T$", 552, 28, 20, INK);
		});
		a.beat("Entry $(i, j)$ moves to $(j, i)$. For a product to work, the inner sizes must match: $(m \\times n)(n \\times p)$ gives $m \\times p$.");
		return a;
	}

	static Art det2()
	{
		double ox = 300;
		double oy = 240;
		double u = 50;
		Art a = new Art(290);
		a.beat("The unit square has area 1.");
		a.add((g, p) -> {
			plane(g, ox, oy, u, -2, 7, -1, 4);
			fade(g, p);
			box(g, ox, oy - u, u, u, alpha(TEAL, 0.3), TEAL);
		});
		a.beat("$\\mat{3,1;1,2}$ turns it into a parallelogram with sides $(3, 1)$ and $(1, 2)$.");
		a.add((g, p) -> {
			double e = Art.ease(p);
			double ax = 1 + 2 * e;
			double ay = e;
			double bx = e;
			double by = 1 + e;
			java.awt.geom.Path2D.Double q = new java.awt.geom.Path2D.Double();
			q.moveTo(ox, oy);
			q.lineTo(ox + ax * u, oy - ay * u);
			q.lineTo(ox + (ax + bx) * u, oy - (ay + by) * u);
			q.lineTo(ox + bx * u, oy - by * u);
			q.closePath();
			g.setColor(alpha(GOLD, 0.3));
			g.fill(q);
			g.setColor(GOLD);
			stroke(g, 2.4f);
			g.draw(q);
		});
		a.beat("Its area is the determinant: $ad - bc = 3 \\cdot 2 - 1 \\cdot 1 = 5$. Every area gets multiplied by 5. (Area 0 means it got flattened: no inverse.)");
		a.add((g, p) -> {
			fade(g, p);
			text(g, "area $= 5$", ox + 2 * u, oy - 1.5 * u, 18, INK);
		});
		return a;
	}

	static Art inverse()
	{
		double ox = 300;
		double oy = 240;
		double u = 50;
		Art a = new Art(290);
		a.beat("$A$ moves the plane: here it stretches and slants the unit square.");
		a.add((g, p) -> {
			plane(g, ox, oy, u, -2, 7, -1, 4);
			fade(g, p);
			box(g, ox, oy - u, u, u, alpha(TEAL, 0.3), TEAL);
		});
		a.beat("$A = \\mat{2,1;0,1}$ sends the square to a parallelogram.");
		a.only((g, p) -> shear(g, ox, oy, u, Art.ease(p)));
		a.beat("$A^{-1}$ undoes it, putting every point back where it started: $A^{-1} A = I$. For $\\mat{a,b;c,d}$ it's $\\frac{1}{ad - bc} \\mat{d,-b;-c,a}$.");
		a.only((g, p) -> shear(g, ox, oy, u, 1 - Art.ease(p)));
		return a;
	}

	private static void shear(java.awt.Graphics2D g, double ox, double oy, double u, double e)
	{
		java.awt.geom.Path2D.Double q = new java.awt.geom.Path2D.Double();
		q.moveTo(ox, oy);
		q.lineTo(ox + (1 + e) * u, oy);
		q.lineTo(ox + (1 + 2 * e) * u, oy - u);
		q.lineTo(ox + e * u, oy - u);
		q.closePath();
		g.setColor(alpha(GOLD, 0.3));
		g.fill(q);
		g.setColor(GOLD);
		stroke(g, 2.4f);
		g.draw(q);
	}

	static Art twoLines()
	{
		Axes ax = new Axes(-1, 6, -1, 6, 220, 16, 400, 270);
		Art a = new Art(300);
		a.beat("Each equation with two unknowns is a line. $x + y = 5$ is every point whose coordinates add to 5.");
		a.add((g, p) -> {
			ax.grid(g, 1);
			ax.draw(g, "x", "y");
			ax.curve(g, x -> 5 - x, -1, 6, p, BLUE, 3f);
			fade(g, p);
			text(g, "$x + y = 5$", ax.X(0.2) + 50, ax.Y(5.4), 15, BLUE);
		});
		a.beat("$x - y = 1$ is another line.");
		a.add((g, p) -> {
			ax.curve(g, x -> x - 1, -1, 6, p, ORANGE, 3f);
			fade(g, p);
			text(g, "$x - y = 1$", ax.X(5.0) + 20, ax.Y(4.0) + 26, 15, ORANGE);
		});
		a.beat("Solving both at once means finding where they cross: $(3, 2)$. Add the equations to eliminate $y$: $2x = 6$.");
		a.add((g, p) -> {
			fade(g, p);
			ax.guide(g, 3, 2, GOLD);
			ax.point(g, 3, 2, GOLD, 7);
			text(g, "$(3, 2)$", ax.X(3) + 36, ax.Y(2) + 12, 16, GOLD);
		});
		return a;
	}

	static Art howMany()
	{
		Axes[] p3 = { new Axes(-1, 5, -1, 5, 30, 40, 240, 200), new Axes(-1, 5, -1, 5, 300, 40, 240, 200), new Axes(-1, 5, -1, 5, 570, 40, 240, 200) };
		String[] name = { "one solution", "no solution", "infinitely many" };
		Art a = new Art(290);
		a.beat("Two lines can meet in exactly one point: one solution.");
		a.add((g, p) -> {
			p3[0].draw(g, null, null);
			p3[0].curve(g, x -> 4 - x, -1, 5, p, BLUE, 2.6f);
			p3[0].curve(g, x -> x, -1, 5, p, ORANGE, 2.6f);
			fade(g, p);
			p3[0].point(g, 2, 2, GOLD, 6);
			text(g, name[0], 150, 262, 15, INK);
		});
		a.beat("Parallel lines never meet: same slope, different intercept. No solution (the equations contradict each other).");
		a.add((g, p) -> {
			p3[1].draw(g, null, null);
			p3[1].curve(g, x -> 4 - x, -1, 5, p, BLUE, 2.6f);
			p3[1].curve(g, x -> 2 - x, -1, 5, p, ORANGE, 2.6f);
			fade(g, p);
			text(g, name[1], 420, 262, 15, INK);
		});
		a.beat("The same line twice: every point on it works. Infinitely many. Determinant 0 means one of the last two cases.");
		a.add((g, p) -> {
			p3[2].draw(g, null, null);
			p3[2].curve(g, x -> 4 - x, -1, 5, p, BLUE, 5f);
			p3[2].curve(g, x -> 4 - x, -1, 5, p, ORANGE, 2f);
			fade(g, p);
			text(g, name[2], 690, 262, 15, INK);
		});
		return a;
	}

	static Art eigen()
	{
		double ox = 330;
		double oy = 205;
		double u = 50;
		Art a = new Art(290);
		a.beat("$A = \\mat{2,1;1,2}$ moves most arrows off their own line: the gray one gets turned.");
		a.add((g, p) -> {
			plane(g, ox, oy, u, -3, 6, -1, 4);
			double e = Art.ease(p);
			arrow(g, ox, oy, ox + u * (1 + e), oy - u * e * 1, alpha(DIM, 0.9), 2.6f);
			fade(g, 0.5);
			arrow(g, ox, oy, ox + u, oy, alpha(DIM, 0.6), 2f);
		});
		a.beat("But $(1, 1)$ stays on its line. It just gets 3 times longer: $A(1, 1) = (3, 3)$. It's an **eigenvector**, with eigenvalue $\\lambda = 3$.");
		a.add((g, p) -> {
			g.setColor(alpha(GOLD, 0.25));
			dashed(g, 1.4f);
			g.draw(new java.awt.geom.Line2D.Double(ox - 2 * u, oy + 2 * u, ox + 4 * u, oy - 4 * u));
			double l = 1 + 2 * Art.ease(p);
			arrow(g, ox, oy, ox + u * l, oy - u * l, GOLD, 3.4f);
			fade(g, p);
			text(g, "$\\lambda = 3$", ox + 3 * u + 50, oy - 3 * u, 17, GOLD);
		});
		a.beat("$(1, -1)$ also keeps its line, and stays the same length: eigenvalue 1. Find them by solving $\\det(A - \\lambda I) = 0$.");
		a.add((g, p) -> {
			g.setColor(alpha(PINK, 0.25));
			dashed(g, 1.4f);
			g.draw(new java.awt.geom.Line2D.Double(ox - 2.4 * u, oy - 2.4 * u, ox + 2 * u, oy + 2 * u));
			arrowGrow(g, ox, oy, ox + u, oy + u, p, PINK, 3.4f);
			fade(g, p);
			text(g, "$\\lambda = 1$", ox + u + 46, oy + u, 17, PINK);
		});
		return a;
	}

	static Art clouds()
	{
		java.util.Random r = new java.util.Random(5);
		int n = 70;
		double[][] pts = new double[n][2];
		for (int i = 0; i < n; i++)
		{
			pts[i][0] = r.nextGaussian();
			pts[i][1] = r.nextGaussian();
		}
		Axes[] pan = { new Axes(-3, 3, -3, 3, 40, 30, 230, 220), new Axes(-3, 3, -3, 3, 305, 30, 230, 220), new Axes(-3, 3, -3, 3, 570, 30, 230, 220) };
		double[] rho = { 0.85, 0, -0.85 };
		String[] lab = { "positive covariance", "zero", "negative covariance" };
		Art a = new Art(290);
		a.beat("Each dot is a day: one asset's return across, the other's up.");
		for (int k = 0; k < 3; k++)
		{
			final int kk = k;
			if (k > 0)
			{
				a.beat(k == 1 ? "Covariance zero: knowing one tells you nothing about the other." : "Negative: when one is up, the other tends to be down. The covariance matrix holds every pair's covariance, with variances down the diagonal.");
			}
			a.add((g, p) -> {
				pan[kk].draw(g, null, null);
				double c = rho[kk];
				for (int i = 0; i < n; i++)
				{
					double vis = Math.max(0, Math.min(1, p * n / 6.0 - i / 6.0));
					double x = pts[i][0];
					double y = c * x + Math.sqrt(1 - c * c) * pts[i][1];
					if (Math.abs(x) > 2.8 || Math.abs(y) > 2.8)
					{
						continue;
					}
					dot(g, pan[kk].X(x), pan[kk].Y(y), 3.4, alpha(kk == 0 ? GREEN : kk == 1 ? DIM : ORANGE, 0.85 * vis));
				}
				fade(g, p);
				text(g, lab[kk], pan[kk].px + pan[kk].pw / 2, 268, 14, INK);
			});
		}
		a.captions.set(0, "Each dot is a day: one asset's return across, the other's up. Here they rise and fall together: **positive covariance**.");
		return a;
	}

	static Art frontier(boolean minimum)
	{
		double s1 = 0.2;
		double s2 = 0.3;
		double rho = 0.1;
		double m1 = 0.06;
		double m2 = 0.10;
		Axes ax = new Axes(0, 0.36, 0, 0.12, 180, 20, 500, 250);
		java.util.function.DoubleFunction<double[]> mix = w -> {
			double var = w * w * s1 * s1 + (1 - w) * (1 - w) * s2 * s2 + 2 * w * (1 - w) * rho * s1 * s2;
			return new double[] { Math.sqrt(var), w * m1 + (1 - w) * m2 };
		};
		double wMin = (s2 * s2 - rho * s1 * s2) / (s1 * s1 + s2 * s2 - 2 * rho * s1 * s2);
		Art a = new Art(300);
		a.beat("Two assets: A (lower risk, lower return) and B. Risk across, expected return up.");
		a.add((g, p) -> {
			ax.draw(g, "risk $\\sigma$", "return");
			fade(g, p);
			ax.point(g, s1, m1, BLUE, 7);
			ax.point(g, s2, m2, ORANGE, 7);
			text(g, "A", ax.X(s1) + 16, ax.Y(m1) + 4, 16, BLUE);
			text(g, "B", ax.X(s2) + 16, ax.Y(m2) + 4, 16, ORANGE);
		});
		a.beat("Mixing them traces a curve, not a straight line: because they don't move together perfectly, the mix is less risky than the average.");
		a.add((g, p) -> {
			java.awt.geom.Path2D.Double path = new java.awt.geom.Path2D.Double();
			int steps = 100;
			for (int k = 0; k <= steps * p; k++)
			{
				double[] q = mix.apply(1 - k / (double) steps);
				if (k == 0)
				{
					path.moveTo(ax.X(q[0]), ax.Y(q[1]));
				}
				else
				{
					path.lineTo(ax.X(q[0]), ax.Y(q[1]));
				}
			}
			g.setColor(TEAL);
			stroke(g, 3f);
			g.draw(path);
			g.setColor(alpha(DIM, 0.6 * p));
			dashed(g, 1.4f);
			g.draw(new java.awt.geom.Line2D.Double(ax.X(s1), ax.Y(m1), ax.X(s2), ax.Y(m2)));
		});
		if (minimum)
		{
			a.beat("The leftmost point is the **minimum-variance** mix: $w_A = \\frac{\\sigma_B^2 - \\sigma_{AB}}{\\sigma_A^2 + \\sigma_B^2 - 2\\sigma_{AB}}$, here about " + Math.round(wMin * 100) + "% in A.");
			a.add((g, p) -> {
				double[] q = mix.apply(wMin);
				fade(g, p);
				ax.point(g, q[0], q[1], GOLD, 7);
				text(g, "least risk", ax.X(q[0]) - 50, ax.Y(q[1]), 15, GOLD);
			});
		}
		else
		{
			a.beat("Portfolio variance: $w_A^2 \\sigma_A^2 + w_B^2 \\sigma_B^2 + 2 w_A w_B \\sigma_{AB}$. The covariance term is what bends the curve.");
		}
		return a;
	}

	// ------------------------------------------------------------------ discrete

	static Art truthTable()
	{
		String[] head = { "p", "q", "p ∧ q", "p ∨ q" };
		String[][] rows = { { "T", "T", "T", "T" }, { "T", "F", "F", "T" }, { "F", "T", "F", "T" }, { "F", "F", "F", "F" } };
		double x0 = 230;
		double y0 = 40;
		double cw = 96;
		double ch = 44;
		Art a = new Art(290);
		a.beat("With 2 variables there are $2^2 = 4$ rows: every way to set $p$ and $q$ to true or false.");
		a.add((g, p) -> {
			for (int j = 0; j < 2; j++)
			{
				cell(g, x0 + j * cw, y0, cw - 6, ch - 6, head[j], alpha(BLUE, 0.3), BLUE, INK, 17);
			}
			for (int i = 0; i < 4; i++)
			{
				fade(g, Math.max(0, Math.min(1, p * 4 - i)));
				for (int j = 0; j < 2; j++)
				{
					cell(g, x0 + j * cw, y0 + (i + 1) * ch, cw - 6, ch - 6, rows[i][j], PANEL, FAINT, rows[i][j].equals("T") ? GREEN : RED, 17);
				}
			}
		});
		a.beat("Then fill each column from the ones before it. $p \\land q$ (and) is true only in the top row; $p \\lor q$ (or) is false only in the bottom row.");
		a.add((g, p) -> {
			for (int j = 2; j < 4; j++)
			{
				double vis = Math.max(0, Math.min(1, p * 2 - (j - 2)));
				fade(g, vis);
				cell(g, x0 + j * cw, y0, cw - 6, ch - 6, head[j], alpha(ORANGE, 0.3), ORANGE, INK, 17);
				for (int i = 0; i < 4; i++)
				{
					cell(g, x0 + j * cw, y0 + (i + 1) * ch, cw - 6, ch - 6, rows[i][j], PANEL, FAINT, rows[i][j].equals("T") ? GREEN : RED, 17);
				}
			}
		});
		a.beat("Each new variable doubles the rows: 3 variables give 8, $n$ give $2^n$.");
		return a;
	}

	static Art inclusionExclusion()
	{
		double cx = 420;
		double cy = 160;
		double r = 100;
		Art a = new Art(300);
		a.beat("30 students take math, 20 take art, 8 take both. How many take at least one?");
		a.add((g, p) -> {
			fade(g, p);
			LessonArt.venn(g, cx, cy, r, "none", 1, "math", "art");
			text(g, "22", cx - 100, cy, 24, BLUE);
			text(g, "8", cx, cy, 24, GOLD);
			text(g, "12", cx + 100, cy, 24, ORANGE);
		});
		a.beat("Adding $30 + 20$ counts the 8 in the middle **twice**: once in each circle.");
		a.only((g, p) -> LessonArt.venn(g, cx, cy, r, "AB", p, "math", "art"));
		a.beat("So subtract them once: $|A \\cup B| = |A| + |B| - |A \\cap B| = 30 + 20 - 8 = 42$.");
		a.add((g, p) -> {
			LessonArt.venn(g, cx, cy, r, "AorB", p, "math", "art");
			fade(g, p);
			text(g, "$42$", 720, 160, 30, TEAL);
		});
		return a;
	}

	static Art subsetTree()
	{
		String[] items = { "a", "b", "c" };
		double top = 40;
		double gap = 78;
		Art a = new Art(320);
		a.beat("Build a subset of $\\{a, b, c\\}$ one item at a time: each item is either in or out.");
		for (int level = 0; level < 3; level++)
		{
			final int lv = level;
			if (level > 0)
			{
				a.beat(level == 1 ? "Two choices for $a$, then two for $b$: 4 branches so far." : "Two more for $c$: $2 \\times 2 \\times 2 = 8$ subsets in all (including the empty set). In general $2^n$.");
			}
			a.add((g, p) -> {
				int nodes = 1 << lv;
				int kids = nodes * 2;
				for (int k = 0; k < nodes; k++)
				{
					double x = 420 + (k - (nodes - 1) / 2.0) * (760.0 / nodes);
					double y = top + lv * gap;
					for (int c = 0; c < 2; c++)
					{
						int idx = 2 * k + c;
						double cx = 420 + (idx - (kids - 1) / 2.0) * (760.0 / kids);
						double cy = top + (lv + 1) * gap;
						grow(g, x, y, cx, cy, p, c == 0 ? GREEN : FAINT, 2f);
						fade(g, p);
						label(g, c == 0 ? "+" + items[lv] : "no " + items[lv], (x + cx) / 2 + (c == 0 ? -16 : 16), (y + cy) / 2 - 4, 12, c == 0 ? GREEN : DIM, false, 0);
						fade(g, 1);
					}
					dot(g, x, y, 5, INK);
				}
				if (lv == 2)
				{
					String[] leaves = { "abc", "ab", "ac", "a", "bc", "b", "c", "∅" };
					fade(g, p);
					for (int k = 0; k < 8; k++)
					{
						double cx = 420 + (k - 3.5) * 95;
						label(g, "{" + leaves[k].replace("∅", "") + "}", cx, top + 3 * gap + 18, 14, TEAL, true, 0);
						dot(g, cx, top + 3 * gap, 4, TEAL);
					}
				}
			});
		}
		return a;
	}

	static Art functions()
	{
		double lx = 280;
		double rx = 560;
		String[] dom = { "1", "2", "3" };
		String[] cod = { "a", "b" };
		int[][] picks = { { 0, 1, 0 } };
		Art a = new Art(280);
		a.beat("A function from a 3-element set to a 2-element set: every input gets exactly one output.");
		a.add((g, p) -> {
			fade(g, p);
			for (int i = 0; i < 3; i++)
			{
				node(g, lx, 70 + i * 70, 22, dom[i], alpha(BLUE, 0.3), BLUE, INK);
			}
			for (int j = 0; j < 2; j++)
			{
				node(g, rx, 105 + j * 70, 22, cod[j], alpha(ORANGE, 0.3), ORANGE, INK);
			}
		});
		a.beat("Input 1 has 2 choices, input 2 has 2, input 3 has 2. Here's one of them.");
		a.add((g, p) -> {
			for (int i = 0; i < 3; i++)
			{
				int j = picks[0][i];
				double vis = Math.max(0, Math.min(1, p * 3 - i));
				arrowGrow(g, lx + 24, 70 + i * 70, rx - 26, 105 + j * 70, vis, GOLD, 2.4f);
			}
		});
		a.beat("Multiply the choices: $2 \\times 2 \\times 2 = 2^3 = 8$ functions. From $n$ inputs to $m$ outputs: $m^n$.");
		a.add((g, p) -> {
			fade(g, p);
			text(g, "$2^3 = 8$", 720, 140, 26, GOLD);
		});
		return a;
	}

	static Art dominoes()
	{
		int n = 9;
		double x0 = 130;
		double gap = 66;
		double h = 120;
		double base = 230;
		Art a = new Art(280);
		a.beat("Induction is a row of dominoes. **Base case:** knock over the first one (show it's true for $n = 1$).");
		a.beat("**Inductive step:** show that if domino $k$ falls, it knocks over $k + 1$ (true for $k$ implies true for $k + 1$).");
		a.beat("Together: the first falls, which knocks the next, and the next... so all of them fall. The statement is true for every $n$.");
		a.els.add(new Art.El(0, (g, p, b, t) -> {
			for (int i = 0; i < n; i++)
			{
				double fall;
				if (b == 0)
				{
					fall = i == 0 ? Art.ease(t) * 0.25 : 0;
				}
				else if (b == 1)
				{
					fall = i == 0 ? 0.25 + 0.75 * Art.ease(t) : i == 1 ? 0.35 * Art.ease(t) : 0;
				}
				else
				{
					double sweep = t * (n + 1);
					fall = i == 0 ? 1 : Math.max(0, Math.min(1, sweep - i + 1));
					if (i == 1)
					{
						fall = Math.max(0.35, fall);
					}
				}
				double ang = fall * Math.toRadians(68);
				double x = x0 + i * gap;
				java.awt.geom.AffineTransform save = g.getTransform();
				g.rotate(ang, x + 14, base);
				box(g, x, base - h, 14, h, alpha(i == 0 ? GOLD : BLUE, 0.6), i == 0 ? GOLD : BLUE);
				g.setTransform(save);
				label(g, i < 3 ? String.valueOf(i + 1) : i == 3 ? "..." : i == 4 ? "k" : i == 5 ? "k+1" : "", x + 7, base + 18, 13, DIM, false, 0);
			}
			line(g, 90, base, 760, base, FAINT, 2f);
		}));
		return a;
	}

	static Art euclid()
	{
		double x0 = 160;
		double y0 = 40;
		double sc = 10;
		Art a = new Art(300);
		a.beat("$\\gcd(21, 12)$: picture a 21 by 12 rectangle. The gcd is the biggest square tile that fits it exactly.");
		a.add((g, p) -> {
			fade(g, p);
			box(g, x0, y0, 21 * sc * 2, 12 * sc * 2, null, DIM);
			text(g, "21", x0 + 21 * sc, y0 + 24 * sc + 16, 15, DIM);
			text(g, "12", x0 - 18, y0 + 12 * sc, 15, DIM);
		});
		a.beat("Cut off the biggest square you can: a 12 by 12 leaves a 9 by 12 piece. ($21 = 1 \\times 12 + 9$)");
		a.add((g, p) -> {
			fade(g, p);
			box(g, x0, y0, 24 * sc, 24 * sc, alpha(BLUE, 0.35), BLUE);
			text(g, "12", x0 + 12 * sc, y0 + 12 * sc, 18, INK);
		});
		a.beat("From 9 by 12, cut a 9 by 9, leaving 9 by 3. ($12 = 1 \\times 9 + 3$)");
		a.add((g, p) -> {
			fade(g, p);
			box(g, x0 + 24 * sc, y0, 18 * sc, 18 * sc, alpha(ORANGE, 0.35), ORANGE);
			text(g, "9", x0 + 33 * sc, y0 + 9 * sc, 18, INK);
		});
		a.beat("3 by 3 squares fill 9 by 3 exactly ($9 = 3 \\times 3 + 0$). So $\\gcd(21, 12) = 3$: keep replacing $(a, b)$ with $(b, a \\bmod b)$ until the remainder is 0.");
		a.add((g, p) -> {
			for (int k = 0; k < 3; k++)
			{
				fade(g, Math.max(0, Math.min(1, p * 3 - k)));
				box(g, x0 + 24 * sc + k * 6 * sc, y0 + 18 * sc, 6 * sc, 6 * sc, alpha(GREEN, 0.4), GREEN);
			}
			fade(g, p);
			text(g, "3", x0 + 27 * sc, y0 + 21 * sc, 15, INK);
			text(g, "$\\gcd = 3$", 680, 150, 24, GREEN);
		});
		return a;
	}

	static Art clock()
	{
		double cx = 330;
		double cy = 150;
		double r = 110;
		int m = 7;
		Art a = new Art(300);
		a.beat("Arithmetic mod 7 lives on a clock with 7 spots: 0 to 6.");
		a.add((g, p) -> {
			fade(g, p);
			ring(g, cx, cy, r, FAINT, 2f);
			for (int k = 0; k < m; k++)
			{
				double ang = -Math.PI / 2 + 2 * Math.PI * k / m;
				node(g, cx + r * Math.cos(ang), cy + r * Math.sin(ang), 20, String.valueOf(k), PANEL, DIM, INK);
			}
		});
		a.beat("Start at 0 and step forward 17 times: twice around the clock (14 steps) and then 3 more.");
		a.add((g, p) -> {
			double steps = 17 * Art.ease(p);
			java.awt.geom.Path2D.Double path = new java.awt.geom.Path2D.Double();
			for (int k = 0; k <= 200; k++)
			{
				double s = steps * k / 200.0;
				double ang = -Math.PI / 2 + 2 * Math.PI * s / m;
				double rr = r - 30 - s * 1.3;
				double x = cx + rr * Math.cos(ang);
				double y = cy + rr * Math.sin(ang);
				if (k == 0)
				{
					path.moveTo(x, y);
				}
				else
				{
					path.lineTo(x, y);
				}
			}
			g.setColor(GOLD);
			stroke(g, 2.4f);
			g.draw(path);
			double ang = -Math.PI / 2 + 2 * Math.PI * steps / m;
			double rr = r - 30 - steps * 1.3;
			dot(g, cx + rr * Math.cos(ang), cy + rr * Math.sin(ang), 6, GOLD);
		});
		a.beat("You land on 3, so $17 \\equiv 3 \\pmod 7$: 3 is the remainder of $17 \\div 7$. Numbers that land on the same spot are equivalent.");
		a.add((g, p) -> {
			double ang = -Math.PI / 2 + 2 * Math.PI * 3 / m;
			fade(g, p);
			node(g, cx + r * Math.cos(ang), cy + r * Math.sin(ang), 22, "3", alpha(GOLD, 0.6), GOLD, INK);
			text(g, "$17 \\equiv 3 \\pmod 7$", 650, 150, 22, GOLD);
		});
		return a;
	}

	static Art binary()
	{
		int[] bits = { 1, 1, 0, 1 };
		int[] vals = { 8, 4, 2, 1 };
		double x0 = 230;
		double cw = 90;
		Art a = new Art(260);
		a.beat("In binary each place is worth twice the one to its right: 8, 4, 2, 1.");
		a.add((g, p) -> {
			fade(g, p);
			for (int i = 0; i < 4; i++)
			{
				label(g, String.valueOf(vals[i]), x0 + i * cw + 38, 58, 18, DIM, true, 0);
			}
		});
		a.beat("$13 = 8 + 4 + 1$, so put a 1 under 8, 4 and 1 and a 0 under 2: $13 = 1101_2$.");
		a.add((g, p) -> {
			for (int i = 0; i < 4; i++)
			{
				double vis = Math.max(0, Math.min(1, p * 4 - i));
				fade(g, vis);
				cell(g, x0 + i * cw, 80, 76, 70, String.valueOf(bits[i]), bits[i] == 1 ? alpha(TEAL, 0.35) : PANEL, bits[i] == 1 ? TEAL : FAINT, INK, 30);
			}
		});
		a.beat("Going back: add up the places that have a 1. Other bases work the same way with powers of that base.");
		a.add((g, p) -> {
			fade(g, p);
			text(g, "$8 + 4 + 0 + 1 = 13$", 410, 200, 22, GOLD);
		});
		return a;
	}

	static Art factorTree()
	{
		Art a = new Art(300);
		double[][] pos = { { 420, 40 }, { 330, 110 }, { 510, 110 }, { 280, 180 }, { 380, 180 }, { 460, 180 }, { 560, 180 } };
		String[] lab = { "72", "8", "9", "2", "4", "3", "3" };
		a.beat("Break 72 into factors, and keep breaking until only primes are left.");
		a.add((g, p) -> {
			fade(g, p);
			node(g, pos[0][0], pos[0][1], 24, lab[0], PANEL, DIM, INK);
		});
		a.beat("$72 = 8 \\times 9$, $8 = 2 \\times 4$, $4 = 2 \\times 2$, $9 = 3 \\times 3$.");
		a.add((g, p) -> {
			int[][] edges = { { 0, 1 }, { 0, 2 }, { 1, 3 }, { 1, 4 }, { 2, 5 }, { 2, 6 } };
			for (int[] e : edges)
			{
				grow(g, pos[e[0]][0], pos[e[0]][1] + 22, pos[e[1]][0], pos[e[1]][1] - 22, p, FAINT, 2f);
			}
			fade(g, p);
			for (int i = 1; i < 7; i++)
			{
				boolean prime = i == 3 || i == 5 || i == 6;
				node(g, pos[i][0], pos[i][1], 22, lab[i], prime ? alpha(GREEN, 0.35) : PANEL, prime ? GREEN : DIM, INK);
			}
			grow(g, 380, 202, 350, 248, p, FAINT, 2f);
			grow(g, 380, 202, 410, 248, p, FAINT, 2f);
			node(g, 350, 262, 20, "2", alpha(GREEN, 0.35), GREEN, INK);
			node(g, 410, 262, 20, "2", alpha(GREEN, 0.35), GREEN, INK);
		});
		a.beat("So $72 = 2^3 \\cdot 3^2$. Number of divisors: add 1 to each power and multiply, $(3 + 1)(2 + 1) = 12$.");
		a.add((g, p) -> {
			fade(g, p);
			text(g, "$72 = 2^3 \\cdot 3^2$", 720, 120, 22, GREEN);
			text(g, "$(3+1)(2+1) = 12$ divisors", 720, 170, 16, INK);
		});
		return a;
	}

	static Art fibBars()
	{
		double[] f = { 1, 1, 2, 3, 5, 8, 13, 21, 34 };
		Axes ax = new Axes(0, 10, 0, 36, 160, 20, 520, 240);
		Art a = new Art(290);
		a.beat("$a_n = a_{n-1} + a_{n-2}$ with $a_1 = a_2 = 1$: each bar is the two before it stacked.");
		a.add((g, p) -> {
			ax.draw(g, "n", null);
			ax.bars(g, f, 1, 0.7, p, alpha(BLUE, 0.7));
		});
		a.beat("The ratio of neighbors settles down: $\\frac{34}{21} \\approx 1.619$. Growth is about $r^n$, where $r$ solves the characteristic equation $r^2 = r + 1$.");
		a.add((g, p) -> {
			fade(g, p);
			text(g, "$\\frac{34}{21} \\approx 1.619$", 760, 70, 20, GOLD);
		});
		return a;
	}

	static Art tilings()
	{
		double x0 = 140;
		double c = 34;
		Art a = new Art(300);
		a.beat("Count the ways to tile a 2 by $n$ strip with dominoes. Look at the left end: a domino stands up, or two lie flat.");
		a.add((g, p) -> {
			fade(g, p);
			box(g, x0, 60, c - 3, 2 * c - 3, alpha(BLUE, 0.5), BLUE);
			box(g, x0 + c, 60, 5 * c - 3, 2 * c - 3, null, FAINT);
			text(g, "$n - 1$ left", x0 + 3.5 * c, 60 + c, 15, DIM);
			box(g, x0, 180, 2 * c - 3, c - 3, alpha(ORANGE, 0.5), ORANGE);
			box(g, x0, 180 + c, 2 * c - 3, c - 3, alpha(ORANGE, 0.5), ORANGE);
			box(g, x0 + 2 * c, 180, 4 * c - 3, 2 * c - 3, null, FAINT);
			text(g, "$n - 2$ left", x0 + 4 * c, 180 + c, 15, DIM);
		});
		a.beat("Standing leaves a 2 by $(n - 1)$ strip; lying flat leaves 2 by $(n - 2)$. So $T(n) = T(n - 1) + T(n - 2)$.");
		a.add((g, p) -> {
			fade(g, p);
			text(g, "$T(n - 1)$ ways", 560, 94, 18, BLUE);
			text(g, "$T(n - 2)$ ways", 560, 214, 18, ORANGE);
		});
		a.beat("With $T(1) = 1$ and $T(2) = 2$ you get 1, 2, 3, 5, 8, ... Counting problems often split by what happens first.");
		return a;
	}

	static Art recursionTree()
	{
		Art a = new Art(320);
		int levels = 4;
		a.beat("$T(n) = 2T(n/2) + n$: split into 2 halves, plus $n$ work to combine (like merge sort).");
		a.add((g, p) -> {
			for (int lv = 0; lv < levels; lv++)
			{
				double vis = Math.max(0, Math.min(1, p * levels - lv));
				fade(g, vis);
				int nodes = 1 << lv;
				double w = 600.0 / nodes;
				for (int k = 0; k < nodes; k++)
				{
					double x = 120 + w * k;
					box(g, x + 3, 30 + lv * 62, w - 6, 40, alpha(BLUE, 0.35), BLUE);
					String lab = lv == 0 ? "n" : "n/" + nodes;
					if (w > 50)
					{
						label(g, lab, x + w / 2, 50 + lv * 62, 14, INK, false, 0);
					}
				}
			}
		});
		a.beat("Each level does $n$ work in total ($2 \\times n/2$, $4 \\times n/4$, ...), and there are $\\log_2 n$ levels.");
		a.add((g, p) -> {
			fade(g, p);
			for (int lv = 0; lv < levels; lv++)
			{
				label(g, "= n", 760, 50 + lv * 62, 16, GOLD, true, 0);
			}
		});
		a.beat("So $T(n) = n \\log n$. In general compare $n^{\\log_b a}$ with the extra work $f(n)$: whichever is bigger wins (the master theorem).");
		return a;
	}

	static Art pigeons()
	{
		Art a = new Art(260);
		double x0 = 200;
		double w = 110;
		a.beat("5 pigeons, 4 holes.");
		a.add((g, p) -> {
			fade(g, p);
			for (int i = 0; i < 4; i++)
			{
				box(g, x0 + i * w, 120, w - 14, 100, PANEL, DIM);
			}
		});
		a.until(1, (g, p) -> {
			fade(g, p);
			for (int k = 0; k < 5; k++)
			{
				dot(g, 230 + k * 90, 60, 16, alpha(ORANGE, 0.8));
			}
		});
		a.beat("Put one in each hole: that uses 4. The fifth has to share.");
		a.add((g, p) -> {
			for (int k = 0; k < 5; k++)
			{
				double vis = Math.max(0, Math.min(1, p * 5 - k));
				int hole = k < 4 ? k : 2;
				double tx = x0 + hole * w + (w - 14) / 2 + (k == 4 ? 20 : k == 2 ? -20 : 0);
				double ty = 190;
				double sx = 230 + k * 90;
				double sy = 60;
				double e = Art.ease(vis);
				dot(g, sx + (tx - sx) * e, sy + (ty - sy) * e, 16, k == 4 || k == 2 ? GOLD : ORANGE);
			}
		});
		a.beat("So some hole holds at least 2. In general, $n$ items in $k$ boxes put at least $\\lceil n/k \\rceil$ in some box.");
		return a;
	}

	static Art pascal()
	{
		int rows = 6;
		double cx = 420;
		double dy = 42;
		double dx = 62;
		long[][] t = new long[rows][];
		for (int i = 0; i < rows; i++)
		{
			t[i] = new long[i + 1];
			t[i][0] = t[i][i] = 1;
			for (int j = 1; j < i; j++)
			{
				t[i][j] = t[i - 1][j - 1] + t[i - 1][j];
			}
		}
		Art a = new Art(300);
		a.beat("Pascal's triangle: each number is the sum of the two above it.");
		a.add((g, p, b, tt) -> {
			for (int i = 0; i < rows; i++)
			{
				fade(g, Math.max(0, Math.min(1, p * rows - i)));
				for (int j = 0; j <= i; j++)
				{
					double x = cx + (j - i / 2.0) * dx;
					boolean hi = i == 4 && b >= 1;
					node(g, x, 32 + i * dy, 18, String.valueOf(t[i][j]), hi ? alpha(TEAL, 0.25) : PANEL, hi ? TEAL : FAINT, INK);
				}
			}
		});
		a.beat("Row 4 (counting from 0) is 1, 4, 6, 4, 1: the coefficients of $(a + b)^4 = a^4 + 4a^3 b + 6a^2 b^2 + 4ab^3 + b^4$.");
		a.beat("Entry $k$ of row $n$ is $\\binom{n}{k}$: the number of ways to pick which $k$ of the $n$ factors give a $b$.");
		a.add((g, p) -> {
			fade(g, p);
			text(g, "$\\binom{4}{2} = 6$", 700, 200, 22, TEAL);
		});
		return a;
	}

	static Art dyck()
	{
		double ox = 300;
		double oy = 250;
		double c = 54;
		int[][] paths = { { 0, 0, 0, 1, 1, 1 }, { 0, 0, 1, 0, 1, 1 }, { 0, 0, 1, 1, 0, 1 }, { 0, 1, 0, 0, 1, 1 }, { 0, 1, 0, 1, 0, 1 } };
		java.awt.Color[] col = { BLUE, ORANGE, GREEN, PINK, PURPLE };
		Art a = new Art(300);
		a.beat("Paths on a 3 by 3 grid from bottom-left to top-right, moving right or up, that never go above the diagonal.");
		a.add((g, p) -> {
			fade(g, p);
			for (int i = 0; i <= 3; i++)
			{
				line(g, ox + i * c, oy, ox + i * c, oy - 3 * c, FAINT, 1.2f);
				line(g, ox, oy - i * c, ox + 3 * c, oy - i * c, FAINT, 1.2f);
			}
			g.setColor(alpha(RED, 0.7));
			dashed(g, 1.6f);
			g.draw(new java.awt.geom.Line2D.Double(ox, oy, ox + 3 * c, oy - 3 * c));
		});
		a.beat("There are exactly 5 of them. (Right is like an open bracket, up a close bracket: these are the 5 balanced bracket strings of length 6.)");
		a.add((g, p) -> {
			for (int k = 0; k < paths.length; k++)
			{
				double vis = Math.max(0, Math.min(1, p * 5 - k));
				if (vis <= 0)
				{
					break;
				}
				double x = ox;
				double y = oy;
				double off = (k - 2) * 3;
				g.setColor(col[k]);
				stroke(g, 2.6f);
				for (int s = 0; s < 6 * vis; s++)
				{
					double nx = x + (paths[k][s] == 0 ? c : 0);
					double ny = y - (paths[k][s] == 1 ? c : 0);
					g.draw(new java.awt.geom.Line2D.Double(x + off, y + off, nx + off, ny + off));
					x = nx;
					y = ny;
				}
			}
		});
		a.beat("That's the Catalan number $C_3 = \\frac{1}{3 + 1} \\binom{6}{3} = 5$. The same count shows up for trees, brackets and triangulations.");
		return a;
	}

	static Art degrees()
	{
		double[][] v = { { 260, 80 }, { 460, 60 }, { 580, 170 }, { 420, 240 }, { 230, 210 } };
		int[][] e = { { 0, 1 }, { 1, 2 }, { 2, 3 }, { 3, 4 }, { 4, 0 }, { 0, 3 }, { 1, 3 } };
		int[] deg = new int[v.length];
		for (int[] x : e)
		{
			deg[x[0]]++;
			deg[x[1]]++;
		}
		Art a = new Art(300);
		a.beat("A graph: 5 vertices, 7 edges.");
		a.add((g, p) -> {
			for (int[] x : e)
			{
				grow(g, v[x[0]][0], v[x[0]][1], v[x[1]][0], v[x[1]][1], p, DIM, 2.4f);
			}
			for (double[] q : v)
			{
				node(g, q[0], q[1], 16, null, PANEL, DIM, INK);
			}
		});
		a.beat("A vertex's **degree** is how many edges touch it.");
		a.add((g, p) -> {
			fade(g, p);
			for (int i = 0; i < v.length; i++)
			{
				node(g, v[i][0], v[i][1], 18, String.valueOf(deg[i]), alpha(TEAL, 0.4), TEAL, INK);
			}
		});
		a.beat("Every edge has two ends, so the degrees add up to twice the edges: $3 + 3 + 2 + 4 + 2 = 14 = 2 \\times 7$.");
		a.add((g, p) -> {
			fade(g, p);
			text(g, "$\\sum \\text{deg} = 2E$", 720, 150, 22, GOLD);
		});
		return a;
	}

	static Art treeEdges()
	{
		double[][] v = { { 420, 40 }, { 300, 120 }, { 540, 120 }, { 230, 200 }, { 360, 200 }, { 480, 200 }, { 610, 200 } };
		int[][] e = { { 0, 1 }, { 0, 2 }, { 1, 3 }, { 1, 4 }, { 2, 5 }, { 2, 6 } };
		Art a = new Art(260);
		a.beat("A tree: connected, no loops. 7 vertices and 6 edges: always $n - 1$.");
		a.add((g, p) -> {
			for (int[] x : e)
			{
				grow(g, v[x[0]][0], v[x[0]][1], v[x[1]][0], v[x[1]][1], p, DIM, 2.4f);
			}
			for (double[] q : v)
			{
				node(g, q[0], q[1], 16, null, alpha(GREEN, 0.35), GREEN, INK);
			}
		});
		a.beat("Add any edge and you make a loop (a cycle). Remove any edge and it falls into two pieces.");
		a.add((g, p) -> {
			g.setColor(alpha(RED, p));
			dashed(g, 2.4f);
			g.draw(new java.awt.geom.Line2D.Double(v[4][0], v[4][1], v[5][0], v[5][1]));
			fade(g, p);
			text(g, "cycle!", 420, 230, 15, RED);
		});
		return a;
	}

	static Art euler()
	{
		double[][] v = { { 240, 200 }, { 420, 200 }, { 330, 70 }, { 600, 200 }, { 510, 70 } };
		int[][] e = { { 0, 1 }, { 1, 2 }, { 2, 0 }, { 1, 3 }, { 3, 4 }, { 4, 1 } };
		Art a = new Art(260);
		a.beat("Can you trace every edge exactly once? Count the odd-degree vertices.");
		a.add((g, p) -> {
			for (int[] x : e)
			{
				grow(g, v[x[0]][0], v[x[0]][1], v[x[1]][0], v[x[1]][1], p, DIM, 2.6f);
			}
			int[] deg = { 2, 4, 2, 2, 2 };
			for (int i = 0; i < v.length; i++)
			{
				node(g, v[i][0], v[i][1], 17, String.valueOf(deg[i]), PANEL, DIM, INK);
			}
		});
		a.beat("All even here, so there's a closed loop (an Euler circuit) through every edge. With exactly 2 odd vertices you get a path from one to the other; with more, it's impossible.");
		a.add((g, p) -> {
			int[] order = { 0, 1, 3, 4, 1, 2, 0 };
			double total = order.length - 1;
			double show = p * total;
			for (int k = 0; k < total; k++)
			{
				double vis = Math.max(0, Math.min(1, show - k));
				if (vis <= 0)
				{
					break;
				}
				double[] s = v[order[k]];
				double[] t = v[order[k + 1]];
				grow(g, s[0], s[1], t[0], t[1], vis, GOLD, 4f);
			}
		});
		return a;
	}

	static Art lattice()
	{
		double ox = 260;
		double oy = 240;
		double c = 60;
		int[] path = { 0, 0, 1, 0, 1 };
		Art a = new Art(290);
		a.beat("Walk from the corner to $(3, 2)$ using only right (R) and up (U) steps.");
		a.add((g, p) -> {
			fade(g, p);
			for (int i = 0; i <= 3; i++)
			{
				line(g, ox + i * c, oy, ox + i * c, oy - 2 * c, FAINT, 1.4f);
			}
			for (int j = 0; j <= 2; j++)
			{
				line(g, ox, oy - j * c, ox + 3 * c, oy - j * c, FAINT, 1.4f);
			}
			dot(g, ox, oy, 6, INK);
			dot(g, ox + 3 * c, oy - 2 * c, 6, GOLD);
		});
		a.beat("Every path is 5 steps: 3 R's and 2 U's in some order. This one is R R U R U.");
		a.add((g, p) -> {
			double x = ox;
			double y = oy;
			for (int s = 0; s < path.length; s++)
			{
				double vis = Math.max(0, Math.min(1, p * 5 - s));
				double nx = x + (path[s] == 0 ? c : 0);
				double ny = y - (path[s] == 1 ? c : 0);
				grow(g, x, y, nx, ny, vis, TEAL, 4f);
				x = nx;
				y = ny;
			}
			fade(g, p);
			label(g, "R R U R U", ox + 1.5 * c, oy + 28, 16, TEAL, true, 0);
		});
		a.beat("So count the ways to place the 2 U's among 5 steps: $\\binom{5}{2} = 10$ paths.");
		a.add((g, p) -> {
			fade(g, p);
			text(g, "$\\binom{5}{2} = 10$", 650, 140, 26, GOLD);
		});
		return a;
	}

	static Art relation()
	{
		double[][] v = { { 280, 150 }, { 480, 80 }, { 480, 220 } };
		Art a = new Art(290);
		a.beat("A relation on $\\{1, 2, 3\\}$, drawn as arrows: $a \\to b$ means $a$ is related to $b$.");
		a.add((g, p) -> {
			fade(g, p);
			for (int i = 0; i < 3; i++)
			{
				node(g, v[i][0], v[i][1], 22, String.valueOf(i + 1), PANEL, DIM, INK);
			}
			arrowGrow(g, v[0][0] + 22, v[0][1] - 8, v[1][0] - 24, v[1][1] + 6, p, BLUE, 2.4f);
			arrowGrow(g, v[1][0] - 6, v[1][1] + 24, v[2][0] - 6, v[2][1] - 24, p, BLUE, 2.4f);
		});
		a.beat("**Reflexive**: every point has a loop to itself.");
		a.add((g, p) -> {
			for (double[] q : v)
			{
				g.setColor(alpha(GREEN, p));
				stroke(g, 2.2f);
				g.draw(new java.awt.geom.Arc2D.Double(q[0] - 16, q[1] - 50, 32, 36, -30, 240, java.awt.geom.Arc2D.OPEN));
			}
		});
		a.beat("**Symmetric**: every arrow has a return arrow. **Transitive**: $1 \\to 2$ and $2 \\to 3$ force $1 \\to 3$.");
		a.add((g, p) -> {
			arrowGrow(g, v[1][0] - 24, v[1][1] + 14, v[0][0] + 20, v[0][1] + 2, p, ORANGE, 2.2f);
			arrowGrow(g, v[0][0] + 22, v[0][1] + 10, v[2][0] - 24, v[2][1] - 4, p, PURPLE, 2.4f);
			fade(g, p);
			text(g, "$1 \\to 3$ needed", 640, 230, 15, PURPLE);
		});
		return a;
	}

	static Art loops()
	{
		int n = 8;
		double x0 = 260;
		double y0 = 30;
		double c = 28;
		Art a = new Art(290);
		a.beat("Two nested loops, each running $n$ times: one square per (i, j) pair. That's $n \\times n = n^2$ steps.");
		a.add((g, p) -> {
			int show = (int) Math.round(p * n * n);
			for (int k = 0; k < n * n; k++)
			{
				int i = k / n;
				int j = k % n;
				cell(g, x0 + j * c, y0 + i * c, c - 3, c - 3, null, k < show ? alpha(BLUE, 0.55) : PANEL, k < show ? BLUE : FAINT, INK, 10);
			}
		});
		a.beat("If the inner loop only goes up to $i$, it covers half the square: $\\frac{n(n+1)}{2}$, still $O(n^2)$.");
		a.add((g, p) -> {
			for (int i = 0; i < n; i++)
			{
				for (int j = 0; j <= i; j++)
				{
					fade(g, p);
					cell(g, x0 + j * c, y0 + i * c, c - 3, c - 3, null, alpha(GOLD, 0.6), GOLD, INK, 10);
				}
			}
		});
		a.beat("A loop that halves its counter each time runs only $\\log_2 n$ times. Multiply nested loops, add loops that come one after another.");
		return a;
	}

	static Art growth()
	{
		Axes ax = new Axes(0, 20, 0, 60, 120, 20, 600, 250);
		java.util.function.DoubleUnaryOperator lg = x -> Math.log(x) / Math.log(2);
		Art a = new Art(300);
		a.beat("How the number of steps grows with $n$: $\\log n$ hardly moves, $n$ climbs steadily...");
		a.add((g, p) -> {
			ax.draw(g, "n", "steps");
			ax.xTicks(g, 5, 10, 15, 20);
			ax.curve(g, lg, 1, 20, p, GREEN, 2.6f);
			ax.curve(g, x -> x, 0, 20, p, BLUE, 2.6f);
			fade(g, p);
			text(g, "$\\log n$", ax.X(20) + 24, ax.Y(4.3), 14, GREEN);
			text(g, "$n$", ax.X(20) + 12, ax.Y(20), 14, BLUE);
		});
		a.beat("... $n \\log n$ a bit faster, $n^2$ much faster, and $2^n$ shoots off the chart almost at once.");
		a.add((g, p) -> {
			ax.curve(g, x -> x * lg.applyAsDouble(x), 1, 20, p, PURPLE, 2.6f);
			ax.curve(g, x -> x * x, 0, 20, p, ORANGE, 2.6f);
			ax.curve(g, x -> Math.pow(2, x), 0, 20, p, RED, 2.6f);
			fade(g, p);
			text(g, "$n \\log n$", ax.X(12.3) + 34, ax.Y(57), 14, PURPLE);
			text(g, "$n^2$", ax.X(7.7) + 20, ax.Y(57), 14, ORANGE);
			text(g, "$2^n$", ax.X(5.9) - 22, ax.Y(57), 14, RED);
		});
		a.beat("Big-O keeps only the fastest-growing term: $3n^2 + 100n$ is $O(n^2)$, because for large $n$ the square wins.");
		return a;
	}

	static Art halving()
	{
		int[] v = { 16, 8, 4, 2, 1 };
		Art a = new Art(260);
		a.beat("Halve 16 until you reach 1.");
		a.add((g, p) -> {
			for (int k = 0; k < v.length; k++)
			{
				double vis = Math.max(0, Math.min(1, p * v.length - k));
				fade(g, vis);
				double w = v[k] * 32;
				box(g, 420 - w / 2, 30 + k * 42, w, 32, alpha(BLUE, 0.45), BLUE);
				label(g, String.valueOf(v[k]), 420, 46 + k * 42, 15, INK, true, 0);
			}
		});
		a.beat("That took 4 halvings, and $2^4 = 16$. So the number of halvings is $\\log_2 n$, and $n$ needs about $\\log_2 n$ bits.");
		a.add((g, p) -> {
			fade(g, p);
			text(g, "$\\log_2 16 = 4$", 720, 120, 22, GOLD);
		});
		return a;
	}
}
