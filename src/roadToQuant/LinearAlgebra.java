package roadToQuant;

import static roadToQuant.Stats.nz;
import static roadToQuant.Stats.pick;
import static roadToQuant.Stats.ri;

import java.awt.Color;
import java.util.Random;

import roadToQuant.Course.Section;
import roadToQuant.Quiz.Task;
import roadToQuant.Stats.Q;

/** Vectors, matrices, determinants, systems, eigenvalues, and where they show up in finance (covariance, portfolios). */
final class LinearAlgebra {

	private LinearAlgebra()
	{
	}

	static Section build()
	{
		Section s = new Section("linalg", "Linear Algebra", "Vectors, matrices, eigenvalues, and covariance for portfolios.", new Color(96, 165, 250), false);
		s.topic("vec", "Vectors", 0.5, 0)
				.skill("add", "Add and scale", LinearAlgebra::vecAdd)
				.skill("dot", "Dot product & length", LinearAlgebra::dot)
				.skill("angle", "Angles & projections", LinearAlgebra::angle)
				.formulas("$u \\cdot v = u_1 v_1 + u_2 v_2 + \\ldots$\n$|v| = \\sqrt{v \\cdot v}$\n$\\cos\\theta = \\frac{u \\cdot v}{|u||v|}$; $u \\cdot v = 0$ means perpendicular\nProjection length of u on v: $\\frac{u \\cdot v}{|v|}$\nType vectors as 1, 2, 3.");
		s.topic("mat", "Matrices", 0.5, 1, "vec")
				.skill("mul", "Multiplying", LinearAlgebra::multiply)
				.skill("mv", "Matrix × vector", LinearAlgebra::matVec)
				.skill("trans", "Transpose & shapes", LinearAlgebra::shapes)
				.code("matrix-multiply")
				.formulas("$(AB)_{ij}$ = row i of A · column j of B\nAn (m × n) times an (n × p) gives (m × p)\n$(AB)^T = B^T A^T$\nType matrices row by row: 1, 2; 3, 4.");
		s.topic("det", "Determinants & Inverses", 0.22, 2, "mat")
				.skill("det2", "2 × 2 determinants", LinearAlgebra::det2)
				.skill("det3", "3 × 3 determinants", LinearAlgebra::det3)
				.skill("inv", "2 × 2 inverses", LinearAlgebra::inverse)
				.code("determinant")
				.formulas("$\\vmat{a,b;c,d} = ad - bc$\n$\\mat{a,b;c,d}^{-1} = \\frac{1}{ad - bc} \\mat{d,-b;-c,a}$\ndet = 0 means no inverse (the rows are dependent).\n3 × 3: expand along the first row.");
		s.topic("sys", "Linear Systems", 0.78, 2, "mat")
				.skill("solve2", "Solve 2 × 2", LinearAlgebra::solve2)
				.skill("solve3", "Solve 3 × 3", LinearAlgebra::solve3)
				.skill("count", "How many solutions?", LinearAlgebra::countSolutions)
				.code("solve-linear-system")
				.formulas("Elimination: subtract multiples of rows to clear columns, then back-substitute.\nCramer: $x = \\frac{\\det A_x}{\\det A}$\ndet ≠ 0: exactly one solution. det = 0: none or infinitely many.");
		s.topic("eigen", "Eigenvalues", 0.35, 3, "det", "sys")
				.skill("vals", "Eigenvalues", LinearAlgebra::eigenvalues)
				.skill("vecs", "Eigenvectors", LinearAlgebra::eigenvectors)
				.skill("facts", "Trace & determinant", LinearAlgebra::traceDet)
				.formulas("$\\det(A - \\lambda I) = 0$\n2 × 2: $\\lambda^2 - (\\text{tr} A)\\lambda + \\det A = 0$\nSum of eigenvalues = trace; product = determinant.\nSymmetric matrices have real eigenvalues and perpendicular eigenvectors.");
		s.topic("fin", "Covariance & Portfolios", 0.7, 4, "eigen")
				.skill("cov", "Covariance matrices", LinearAlgebra::covMatrix)
				.skill("port", "Portfolio variance", LinearAlgebra::portfolio)
				.skill("minvar", "Minimum variance", LinearAlgebra::minVariance)
				.formulas("Covariance matrix: $\\Sigma = \\mat{\\sigma_1^2, \\rho\\sigma_1\\sigma_2; \\rho\\sigma_1\\sigma_2, \\sigma_2^2}$\nPortfolio variance: $w^T \\Sigma w = w_1^2\\sigma_1^2 + w_2^2\\sigma_2^2 + 2w_1w_2\\rho\\sigma_1\\sigma_2$\nTwo assets, lowest variance: $w_1 = \\frac{\\sigma_2^2 - \\sigma_{12}}{\\sigma_1^2 + \\sigma_2^2 - 2\\sigma_{12}}$");
		return s;
	}

	static String vec(int... v)
	{
		StringBuilder b = new StringBuilder("(");
		for (int i = 0; i < v.length; i++)
		{
			b.append(i == 0 ? "" : ", ").append(v[i]);
		}
		return b.append(")").toString();
	}

	static String mat(int[][] m)
	{
		StringBuilder b = new StringBuilder("\\mat{");
		for (int i = 0; i < m.length; i++)
		{
			for (int j = 0; j < m[i].length; j++)
			{
				b.append(j == 0 ? (i == 0 ? "" : ";") : ",").append(m[i][j]);
			}
		}
		return b.append("}").toString();
	}

	static int[][] randMat(Random r, int rows, int cols, int range)
	{
		int[][] m = new int[rows][cols];
		for (int i = 0; i < rows; i++)
		{
			for (int j = 0; j < cols; j++)
			{
				m[i][j] = ri(r, -range, range);
			}
		}
		return m;
	}

	static double[][] dbl(int[][] m)
	{
		double[][] o = new double[m.length][];
		for (int i = 0; i < m.length; i++)
		{
			o[i] = new double[m[i].length];
			for (int j = 0; j < m[i].length; j++)
			{
				o[i][j] = m[i][j];
			}
		}
		return o;
	}

	// ------------------------------------------------------------------ vectors

	static Task vecAdd(Random r)
	{
		int n = ri(r, 2, 3);
		int[] u = new int[n];
		int[] v = new int[n];
		for (int i = 0; i < n; i++)
		{
			u[i] = ri(r, -6, 6);
			v[i] = ri(r, -6, 6);
		}
		int a = nz(r, -4, 4);
		int b = nz(r, -4, 4);
		double[] w = new double[n];
		for (int i = 0; i < n; i++)
		{
			w[i] = a * u[i] + b * v[i];
		}
		Task t = new Task("$u = " + vec(u) + "$, $v = " + vec(v) + "$. Find $" + Stats.coef(a) + "u " + (b < 0 ? "- " + Stats.coef(-b) : "+ " + Stats.coef(b)) + "v$.");
		t.add(Quiz.vec("Result =", w));
		if (n == 2)
		{
			t.figure(new Plot(-12, 12).y(-12, 12).square().labels("", "").arrow(0, 0, u[0], u[1], 0).arrow(0, 0, v[0], v[1], 1).arrow(0, 0, w[0], w[1], 2).height(220));
		}
		return t.solution("Work entry by entry: $" + a + " \\cdot u_i + " + b + " \\cdot v_i$.");
	}

	static Task dot(Random r)
	{
		int[] u = { ri(r, -6, 6), ri(r, -6, 6), ri(r, -6, 6) };
		int[] v = { ri(r, -6, 6), ri(r, -6, 6), ri(r, -6, 6) };
		int[][] py = { { 3, 4, 0 }, { 2, 3, 6 }, { 1, 2, 2 }, { 4, 4, 2 }, { 2, 6, 9 }, { 6, 2, 3 } };
		int[] l = py[r.nextInt(py.length)];
		int[] w = { l[0] * (r.nextBoolean() ? 1 : -1), l[1], l[2] * (r.nextBoolean() ? 1 : -1) };
		Task t = new Task("$u = " + vec(u) + "$, $v = " + vec(v) + "$, $w = " + vec(w) + "$.");
		t.add(Quiz.num("$u \\cdot v =$", u[0] * v[0] + u[1] * v[1] + u[2] * v[2]));
		t.add(Quiz.num("$|w| =$", Math.sqrt(w[0] * w[0] + w[1] * w[1] + w[2] * w[2])));
		return t.solution("$u \\cdot v = " + u[0] * v[0] + Stats.signed(u[1] * v[1]) + Stats.signed(u[2] * v[2]) + " = " + (u[0] * v[0] + u[1] * v[1] + u[2] * v[2]) + "$.\n$|w| = \\sqrt{" + w[0] * w[0] + " + " + w[1] * w[1]
				+ " + " + w[2] * w[2] + "} = " + Stats.num(Math.sqrt(w[0] * w[0] + w[1] * w[1] + w[2] * w[2])) + "$.");
	}

	static Task angle(Random r)
	{
		int[][] pairs = { { 1, 0, 1, 1 }, { 1, 0, 0, 1 }, { 1, 1, -1, 1 }, { 1, 0, -1, 0 }, { 2, 0, 1, 1 }, { 1, 1, 0, 3 }, { 3, 0, -2, 2 } };
		if (r.nextBoolean())
		{
			int[] p = pairs[r.nextInt(pairs.length)];
			double dot = p[0] * p[2] + p[1] * p[3];
			double ang = Math.toDegrees(Math.acos(dot / (Math.hypot(p[0], p[1]) * Math.hypot(p[2], p[3]))));
			Task t = new Task("What's the angle between $" + vec(p[0], p[1]) + "$ and $" + vec(p[2], p[3]) + "$, in degrees?");
			t.add(Quiz.num("θ (degrees) =", Math.round(ang), 0.6));
			t.figure(new Plot(-4, 4).y(-4, 4).square().labels("", "").arrow(0, 0, p[0], p[1], 0).arrow(0, 0, p[2], p[3], 1).height(200));
			return t.solution("$\\cos\\theta = \\frac{u \\cdot v}{|u||v|} = \\frac{" + Stats.num(dot) + "}{" + Stats.num(Math.hypot(p[0], p[1]) * Math.hypot(p[2], p[3])) + "}$, so $\\theta = " + Math.round(ang) + "°$.");
		}
		int[] u = { ri(r, -5, 5), ri(r, -5, 5) };
		int[][] unit = { { 3, 4 }, { 4, 3 }, { 1, 0 }, { 0, 1 }, { 5, 12 } };
		int[] v = unit[r.nextInt(unit.length)];
		double len = Math.hypot(v[0], v[1]);
		double proj = (u[0] * v[0] + u[1] * v[1]) / len;
		Task t = new Task("How long is the projection of $u = " + vec(u) + "$ onto the direction of $v = " + vec(v) + "$? (Negative if it points the other way.)");
		t.add(Quiz.num("$\\frac{u \\cdot v}{|v|} =$", proj));
		return t.solution("$\\frac{" + (u[0] * v[0] + u[1] * v[1]) + "}{" + Stats.num(len) + "} = " + Stats.num(proj) + "$.");
	}

	// ------------------------------------------------------------------ matrices

	static double[][] times(int[][] a, int[][] b)
	{
		double[][] c = new double[a.length][b[0].length];
		for (int i = 0; i < a.length; i++)
		{
			for (int j = 0; j < b[0].length; j++)
			{
				for (int k = 0; k < b.length; k++)
				{
					c[i][j] += a[i][k] * b[k][j];
				}
			}
		}
		return c;
	}

	static Task multiply(Random r)
	{
		int m = 2;
		int n = ri(r, 2, 3);
		int p = 2;
		int[][] a = randMat(r, m, n, 4);
		int[][] b = randMat(r, n, p, 4);
		Task t = new Task("Compute $AB$ for $A = " + mat(a) + "$ and $B = " + mat(b) + "$.");
		t.add(Quiz.matrix("$AB =$", times(a, b)));
		return t.solution("Each entry is a row of A dotted with a column of B. For example, the top-left is $" + a[0][0] + " \\cdot " + b[0][0] + " + " + a[0][1] + " \\cdot " + b[1][0] + (n == 3 ? " + " + a[0][2] + " \\cdot " + b[2][0] : "")
				+ " = " + Stats.num(times(a, b)[0][0]) + "$.");
	}

	static Task matVec(Random r)
	{
		int n = ri(r, 2, 3);
		int[][] a = randMat(r, n, n, 5);
		int[][] x = randMat(r, n, 1, 5);
		double[][] y = times(a, x);
		double[] flat = new double[n];
		int[] xs = new int[n];
		for (int i = 0; i < n; i++)
		{
			flat[i] = y[i][0];
			xs[i] = x[i][0];
		}
		Task t = new Task("Compute $Ax$ for $A = " + mat(a) + "$ and $x = " + vec(xs) + "$.");
		t.add(Quiz.vec("$Ax =$", flat));
		return t.solution("Row by row: each entry is that row of A dotted with x.");
	}

	static Task shapes(Random r)
	{
		int m = ri(r, 2, 6);
		int n = ri(r, 2, 6);
		int p = ri(r, 2, 6);
		if (r.nextBoolean())
		{
			Task t = new Task("A is " + m + " × " + n + " and B is " + n + " × " + p + ". What's the shape of $(AB)^T$?");
			t.add(Quiz.num("rows =", p));
			t.add(Quiz.num("columns =", m));
			return t.solution("$AB$ is " + m + " × " + p + ", so its transpose is " + p + " × " + m + ".");
		}
		int[][] a = randMat(r, 2, 3, 6);
		double[][] at = new double[3][2];
		for (int i = 0; i < 2; i++)
		{
			for (int j = 0; j < 3; j++)
			{
				at[j][i] = a[i][j];
			}
		}
		Task t = new Task("Find $A^T$ for $A = " + mat(a) + "$.");
		t.add(Quiz.matrix("$A^T =$", at));
		return t.solution("Rows become columns.");
	}

	// ------------------------------------------------------------------ determinants

	static Task det2(Random r)
	{
		int[][] a = randMat(r, 2, 2, 9);
		Task t = new Task("Find $\\vmat{" + a[0][0] + "," + a[0][1] + ";" + a[1][0] + "," + a[1][1] + "}$");
		t.add(Quiz.num("det =", a[0][0] * a[1][1] - a[0][1] * a[1][0]));
		return t.solution("$ad - bc = " + a[0][0] + " \\cdot " + a[1][1] + " - (" + a[0][1] + ")(" + a[1][0] + ") = " + (a[0][0] * a[1][1] - a[0][1] * a[1][0]) + "$.");
	}

	static long det3v(int[][] a)
	{
		return (long) a[0][0] * (a[1][1] * a[2][2] - a[1][2] * a[2][1]) - (long) a[0][1] * (a[1][0] * a[2][2] - a[1][2] * a[2][0]) + (long) a[0][2] * (a[1][0] * a[2][1] - a[1][1] * a[2][0]);
	}

	static Task det3(Random r)
	{
		int[][] a = randMat(r, 3, 3, 4);
		StringBuilder m = new StringBuilder("\\vmat{");
		for (int i = 0; i < 3; i++)
		{
			for (int j = 0; j < 3; j++)
			{
				m.append(j == 0 ? (i == 0 ? "" : ";") : ",").append(a[i][j]);
			}
		}
		Task t = new Task("Find $" + m + "}$");
		t.add(Quiz.num("det =", det3v(a)));
		return t.solution("Expand along the top row: $" + a[0][0] + "(" + a[1][1] + " \\cdot " + a[2][2] + " - " + a[1][2] + " \\cdot " + a[2][1] + ") - " + a[0][1] + "(" + a[1][0] + " \\cdot " + a[2][2] + " - " + a[1][2] + " \\cdot "
				+ a[2][0] + ") + " + a[0][2] + "(" + a[1][0] + " \\cdot " + a[2][1] + " - " + a[1][1] + " \\cdot " + a[2][0] + ") = " + det3v(a) + "$.");
	}

	static Task inverse(Random r)
	{
		int[][] a;
		int d;
		do
		{
			a = randMat(r, 2, 2, 6);
			d = a[0][0] * a[1][1] - a[0][1] * a[1][0];
		}
		while (d == 0 || Math.abs(d) > 12);
		Q k = new Q(1, d);
		double[][] inv = { { a[1][1] / (double) d, -a[0][1] / (double) d }, { -a[1][0] / (double) d, a[0][0] / (double) d } };
		Task t = new Task("Find $A^{-1}$ for $A = " + mat(a) + "$. (Fractions are fine: 1/2, -3/4.)");
		t.add(Quiz.num("$\\det A =$", d));
		t.add(Quiz.matrix("$A^{-1} =$", inv));
		return t.solution("$\\frac{1}{ad - bc}\\mat{d,-b;-c,a} = " + k.tex() + "\\mat{" + a[1][1] + "," + (-a[0][1]) + ";" + (-a[1][0]) + "," + a[0][0] + "}$.");
	}

	// ------------------------------------------------------------------ systems

	static Task solve2(Random r)
	{
		int x = ri(r, -6, 6);
		int y = ri(r, -6, 6);
		int[][] a;
		do
		{
			a = randMat(r, 2, 2, 5);
		}
		while (a[0][0] * a[1][1] - a[0][1] * a[1][0] == 0);
		int b0 = a[0][0] * x + a[0][1] * y;
		int b1 = a[1][0] * x + a[1][1] * y;
		Task t = new Task("Solve:\n$" + Stats.lead(a[0][0], "x") + Stats.term(a[0][1], "y") + " = " + b0 + "$\n$" + Stats.lead(a[1][0], "x") + Stats.term(a[1][1], "y") + " = " + b1 + "$");
		t.add(Quiz.vec("$(x, y) =$", x, y));
		return t.solution("Eliminate one variable (or use Cramer's rule with $\\det = " + (a[0][0] * a[1][1] - a[0][1] * a[1][0]) + "$): $x = " + x + "$, $y = " + y + "$.");
	}

	static Task solve3(Random r)
	{
		int[] s = { ri(r, -4, 4), ri(r, -4, 4), ri(r, -4, 4) };
		int[][] a;
		do
		{
			a = randMat(r, 3, 3, 3);
		}
		while (det3v(a) == 0);
		int[] b = new int[3];
		String[] names = { "x", "y", "z" };
		StringBuilder p = new StringBuilder("Solve:");
		for (int i = 0; i < 3; i++)
		{
			b[i] = a[i][0] * s[0] + a[i][1] * s[1] + a[i][2] * s[2];
			StringBuilder row = new StringBuilder();
			for (int j = 0; j < 3; j++)
			{
				row.append(row.length() == 0 ? (a[i][j] == 0 ? "" : Stats.lead(a[i][j], names[j])) : Stats.term(a[i][j], names[j]));
			}
			String rs = row.toString().trim();
			if (rs.startsWith("+ "))
			{
				rs = rs.substring(2);
			}
			else if (rs.startsWith("- "))
			{
				rs = "-" + rs.substring(2);
			}
			p.append("\n$").append(rs.isEmpty() ? "0" : rs).append(" = ").append(b[i]).append("$");
		}
		Task t = new Task(p.toString());
		t.add(Quiz.vec("$(x, y, z) =$", s[0], s[1], s[2]));
		return t.solution("Elimination: clear x from rows 2 and 3, then y from row 3, then back-substitute. The solution is $(" + s[0] + ", " + s[1] + ", " + s[2] + ")$.");
	}

	static Task countSolutions(Random r)
	{
		int a = nz(r, -4, 4);
		int b = nz(r, -4, 4);
		int c = ri(r, -9, 9);
		int k = nz(r, -3, 3);
		int kind = r.nextInt(3);
		int c2 = kind == 1 ? k * c : k * c + nz(r, -3, 3);
		int a2 = kind == 0 ? a * k + 1 : a * k;
		Task t = new Task("How many solutions?\n$" + Stats.lead(a, "x") + Stats.term(b, "y") + " = " + c + "$\n$" + Stats.lead(a2, "x") + Stats.term((long) b * k, "y") + " = " + c2 + "$");
		t.add(Quiz.choice("", kind, "Exactly one", "Infinitely many", "None"));
		return t.solution(kind == 0 ? "The rows aren't multiples of each other (det ≠ 0), so the lines cross once." : kind == 1 ? "The second equation is " + k + " × the first: the same line, so infinitely many."
				: "The left sides are multiples (parallel lines) but the right sides don't match, so they never meet.");
	}

	// ------------------------------------------------------------------ eigenvalues

	/** A = P D P^-1 with det P = 1, so A has whole entries and eigenvalues l1, l2. */
	static int[][] withEigen(Random r, int l1, int l2)
	{
		int p = ri(r, -2, 2);
		int q = Stats.nz(r, -2, 2);
		int[][] P = { { 1, p }, { q, 1 + p * q } };
		int[][] Pi = { { 1 + p * q, -p }, { -q, 1 } };
		int[][] PD = { { P[0][0] * l1, P[0][1] * l2 }, { P[1][0] * l1, P[1][1] * l2 } };
		int[][] A = new int[2][2];
		for (int i = 0; i < 2; i++)
		{
			for (int j = 0; j < 2; j++)
			{
				A[i][j] = PD[i][0] * Pi[0][j] + PD[i][1] * Pi[1][j];
			}
		}
		return A;
	}

	static Task eigenvalues(Random r)
	{
		int l1 = ri(r, -4, 6);
		int l2 = ri(r, -4, 6);
		int[][] a = withEigen(r, l1, l2);
		while (Math.abs(a[0][0]) > 30 || Math.abs(a[0][1]) > 30 || Math.abs(a[1][0]) > 30 || Math.abs(a[1][1]) > 30)
		{
			a = withEigen(r, l1, l2);
		}
		Task t = new Task("Find the eigenvalues of $A = " + mat(a) + "$.");
		t.add(Quiz.set("λ =", l1, l2));
		int tr = a[0][0] + a[1][1];
		int det = a[0][0] * a[1][1] - a[0][1] * a[1][0];
		return t.solution("$\\lambda^2 " + (tr < 0 ? "+ " + (-tr) : "- " + tr) + "\\lambda " + (det < 0 ? "- " + (-det) : "+ " + det) + " = 0$ (trace " + tr + ", determinant " + det + "), so $\\lambda = " + l1 + "$ and $" + l2
				+ "$. Check: they add to the trace and multiply to the determinant.");
	}

	static Task eigenvectors(Random r)
	{
		int a = ri(r, 1, 5);
		int b = nz(r, -3, 3);
		int[][] m = { { a, b }, { b, a } };
		boolean plus = r.nextBoolean();
		int lam = plus ? a + b : a - b;
		Task t = new Task("$A = " + mat(m) + "$ has eigenvalue $\\lambda = " + lam + "$. Find an eigenvector, scaled so its first entry is 1.");
		t.add(Quiz.vec("$v =$", 1, plus ? 1 : -1));
		return t.solution("Solve $(A - " + lam + "I)v = 0$: $\\mat{" + (a - lam) + "," + b + ";" + b + "," + (a - lam) + "} v = 0$ gives $v = (1, " + (plus ? 1 : -1) + ")$. For this kind of symmetric matrix the eigenvectors are always $(1, 1)$ and $(1, -1)$.");
	}

	static Task traceDet(Random r)
	{
		int l1 = ri(r, -5, 8);
		int l2 = ri(r, -5, 8);
		int l3 = ri(r, -5, 8);
		Task t = new Task("A 3 × 3 matrix has eigenvalues " + l1 + ", " + l2 + " and " + l3 + ". Find its trace and determinant.");
		t.add(Quiz.num("trace =", l1 + l2 + l3));
		t.add(Quiz.num("det =", (long) l1 * l2 * l3));
		return t.solution("Trace = sum of eigenvalues = " + (l1 + l2 + l3) + ". Determinant = product = " + (long) l1 * l2 * l3 + ".");
	}

	// ------------------------------------------------------------------ finance

	static Task covMatrix(Random r)
	{
		int s1 = pick(r, 10, 15, 20, 25, 30);
		int s2 = pick(r, 5, 10, 20, 40);
		double rho = pick(r, -0.5, -0.2, 0.2, 0.3, 0.5, 0.8);
		double c = rho * s1 * s2 / 10000.0;
		double v1 = s1 * s1 / 10000.0;
		double v2 = s2 * s2 / 10000.0;
		Task t = new Task("Asset 1 has volatility " + s1 + "%, asset 2 has " + s2 + "%, and their correlation is " + Stats.num(rho) + ". Write the covariance matrix (use decimals: 20% is 0.2).");
		t.add(Quiz.matrix("$\\Sigma =$", new double[][] { { v1, c }, { c, v2 } }));
		return t.solution("Diagonal: variances $0." + (s1 < 10 ? "0" : "") + s1 + "^2 = " + Stats.num(v1) + "$ and $" + Stats.num(v2) + "$. Off-diagonal: $\\rho\\sigma_1\\sigma_2 = " + Stats.num(rho) + " \\cdot " + Stats.num(s1 / 100.0) + " \\cdot "
				+ Stats.num(s2 / 100.0) + " = " + Stats.num(c) + "$.");
	}

	static Task portfolio(Random r)
	{
		int s1 = pick(r, 10, 20, 30);
		int s2 = pick(r, 10, 20, 40);
		double rho = pick(r, -0.5, 0.0, 0.25, 0.5);
		double w1 = pick(r, 0.25, 0.5, 0.75, 0.6, 0.4);
		double w2 = 1 - w1;
		double a = s1 / 100.0;
		double b = s2 / 100.0;
		double var = w1 * w1 * a * a + w2 * w2 * b * b + 2 * w1 * w2 * rho * a * b;
		Task t = new Task("You put " + Stats.num(w1 * 100) + "% in asset 1 (vol " + s1 + "%) and the rest in asset 2 (vol " + s2 + "%). Correlation " + Stats.num(rho) + ". Find the portfolio's variance and volatility.");
		t.add(Quiz.num("variance =", var));
		t.add(Quiz.num("volatility =", Math.sqrt(var), 0.0005));
		return t.solution("$w_1^2\\sigma_1^2 + w_2^2\\sigma_2^2 + 2w_1w_2\\rho\\sigma_1\\sigma_2 = " + Stats.num(var) + "$, and volatility $= \\sqrt{" + Stats.num(var) + "} \\approx " + Stats.num(Math.sqrt(var), 4) + "$.");
	}

	static Task minVariance(Random r)
	{
		int s1 = pick(r, 10, 20, 30);
		int s2 = pick(r, 10, 20, 40);
		while (s2 == s1)
		{
			s2 = pick(r, 10, 20, 40);
		}
		double rho = pick(r, 0.0, -0.5, 0.25);
		double a = s1 / 100.0;
		double b = s2 / 100.0;
		double c = rho * a * b;
		double w1 = (b * b - c) / (a * a + b * b - 2 * c);
		Task t = new Task("Two assets: vol " + s1 + "% and " + s2 + "%, correlation " + Stats.num(rho) + ". What weight in asset 1 gives the lowest-variance portfolio (weights add to 1)?");
		t.add(Quiz.num("$w_1 =$", w1, 0.001));
		return t.solution("$w_1 = \\frac{\\sigma_2^2 - \\sigma_{12}}{\\sigma_1^2 + \\sigma_2^2 - 2\\sigma_{12}} = \\frac{" + Stats.num(b * b) + " - " + Stats.num(c) + "}{" + Stats.num(a * a) + " + " + Stats.num(b * b) + " - " + Stats.num(2 * c) + "} \\approx "
				+ Stats.num(w1, 3) + "$. More weight goes to the calmer asset.");
	}
}
