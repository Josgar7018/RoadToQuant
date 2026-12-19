package roadToQuant;

import java.io.BufferedReader;
import java.io.File;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.StringWriter;
import java.net.URI;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.function.Consumer;

import javax.tools.Diagnostic;
import javax.tools.DiagnosticCollector;
import javax.tools.JavaCompiler;
import javax.tools.JavaFileObject;
import javax.tools.SimpleJavaFileObject;
import javax.tools.StandardJavaFileManager;
import javax.tools.StandardLocation;
import javax.tools.ToolProvider;

/**
 * Compiles your code (inside the game, with the JDK's own compiler) and runs the tests
 * in a separate Java process (Runner), so a crash or an infinite loop can't hang the game.
 *
 * Like LeetCode:
 *   - java.util.*, java.util.function.* and java.util.stream.* are imported for you,
 *   - ListNode / TreeNode / Node are supplied (don't write your own class with those names).
 */
public final class Judge {

	public static final String AUTO_IMPORTS = "import java.util.*; import java.util.function.*; import java.util.stream.*; ";

	/** One compiler error, on a line of your code. */
	public static final class CompileError {
		public final int line;
		public final String message;

		CompileError(int line, String message)
		{
			this.line = line;
			this.message = message;
		}
	}

	/** One finished test. */
	public static final class Result {
		public int index;
		public String status = "";   // PASS, WRONG, ERROR, TLE
		public long ms;
		public String input = "";
		public String expected = "";
		public String got = "";
		public String prints = "";
		public boolean visible;
		public boolean big;

		public boolean passed()
		{
			return "PASS".equals(status);
		}
	}

	/** Everything a Run / Submit produced. */
	public static final class Report {
		public final List<CompileError> compileErrors = new ArrayList<>();
		public final List<Result> results = new ArrayList<>();
		public String fatal;   // couldn't run at all
		public int total;
		public int passed;
		public long refBigMs = -1;
		public long userBigMs = -1;
		public boolean submit;
		public long wallMs;

		public boolean compiled()
		{
			return compileErrors.isEmpty() && fatal == null;
		}

		public boolean accepted()
		{
			return compiled() && total > 0 && passed == total && results.size() == total;
		}

		public Result firstFail()
		{
			for (Result r : results)
			{
				if (!r.passed())
				{
					return r;
				}
			}
			return null;
		}
	}

	private static final long SMALL_TEST_MS = 4000;
	private static final long BIG_TEST_MS = 9000;

	private static Path root;
	private static int counter;
	private static final Map<String, Path> REF_CACHE = new HashMap<>();
	private static volatile Process current;

	private Judge()
	{
	}

	/** False when Java was installed without its compiler (a JRE instead of a JDK). */
	public static boolean hasCompiler()
	{
		return ToolProvider.getSystemJavaCompiler() != null;
	}

	private static synchronized Path root() throws IOException
	{
		if (root == null)
		{
			root = Files.createTempDirectory("roadtoquant");
			root.toFile().deleteOnExit();
		}
		return root;
	}

	// ------------------------------------------------------------------ compiling

	/** Compiles one source file plus the supplied classes it needs into dir. */
	public static List<CompileError> compile(Problem p, String code, Path dir) throws IOException
	{
		JavaCompiler jc = ToolProvider.getSystemJavaCompiler();
		List<CompileError> errors = new ArrayList<>();
		if (jc == null)
		{
			errors.add(new CompileError(0, "This Java has no compiler. Install a JDK (for example Temurin or OpenJDK 17+), then run the game with it."));
			return errors;
		}
		Files.createDirectories(dir);
		List<JavaFileObject> units = new ArrayList<>();
		units.add(new Source(p.className, prepare(code)));
		for (String name : p.preludes)
		{
			units.add(new Source(name, Prelude.source(name)));
		}
		DiagnosticCollector<JavaFileObject> diags = new DiagnosticCollector<>();
		try (StandardJavaFileManager fm = jc.getStandardFileManager(diags, Locale.ENGLISH, StandardCharsets.UTF_8))
		{
			fm.setLocation(StandardLocation.CLASS_OUTPUT, Collections.singletonList(dir.toFile()));
			fm.setLocation(StandardLocation.CLASS_PATH, Collections.emptyList());
			List<String> opts = new ArrayList<>();
			Collections.addAll(opts, "-parameters", "-g", "-nowarn", "-proc:none", "-Xlint:none", "-encoding", "UTF-8");
			StringWriter sink = new StringWriter();
			boolean ok = jc.getTask(sink, fm, diags, opts, null, units).call();
			for (Diagnostic<? extends JavaFileObject> d : diags.getDiagnostics())
			{
				if (d.getKind() != Diagnostic.Kind.ERROR)
				{
					continue;
				}
				String src = d.getSource() == null ? "" : d.getSource().getName();
				int line = (int) d.getLineNumber();
				String msg = d.getMessage(Locale.ENGLISH);
				if (!src.endsWith(p.sourceFileName()))
				{
					msg = friendlyPrelude(msg);
					line = 0;
				}
				errors.add(new CompileError(line, msg));
			}
			if (!ok && errors.isEmpty())
			{
				errors.add(new CompileError(0, "It didn't compile: " + sink));
			}
		}
		return errors;
	}

	private static String friendlyPrelude(String msg)
	{
		if (msg.contains("duplicate class"))
		{
			return msg + "\nListNode / TreeNode / Node are already supplied (like on LeetCode). Delete your own copy of that class.";
		}
		return msg;
	}

	/** Adds LeetCode's automatic imports on line 1 (so your line numbers stay the same) and drops any package line. */
	static String prepare(String code)
	{
		String[] lines = code.split("\n", -1);
		for (int k = 0; k < lines.length; k++)
		{
			if (lines[k].trim().startsWith("package "))
			{
				lines[k] = "";
			}
		}
		return AUTO_IMPORTS + String.join("\n", lines);
	}

	private static final class Source extends SimpleJavaFileObject {
		private final String code;

		Source(String className, String code)
		{
			super(URI.create("string:///" + className + ".java"), Kind.SOURCE);
			this.code = code;
		}

		@Override
		public CharSequence getCharContent(boolean ignoreEncodingErrors)
		{
			return code;
		}
	}

	/** The reference solution, compiled once per problem per game session. */
	public static synchronized Path reference(Problem p) throws IOException
	{
		Path cached = REF_CACHE.get(p.key);
		if (cached != null)
		{
			return cached;
		}
		Path dir = root().resolve("ref-" + p.key);
		List<CompileError> errs = compile(p, p.solution, dir);
		if (!errs.isEmpty())
		{
			throw new IOException("The reference solution for " + p.title + " didn't compile (a bug in the game): line "
					+ errs.get(0).line + ": " + errs.get(0).message);
		}
		REF_CACHE.put(p.key, dir);
		return dir;
	}

	// ------------------------------------------------------------------ running

	/**
	 * Compiles and runs. Blocks until done, so call it off the Swing thread.
	 *
	 * @param mode   "run" (the examples), "submit" (everything) or "custom" (your own input lines)
	 * @param onTest called after each finished test (for a live progress display)
	 */
	public static Report judge(Problem p, String code, String mode, String customInput, Consumer<Result> onTest)
	{
		long t0 = System.currentTimeMillis();
		Report rep = new Report();
		rep.submit = "submit".equals(mode);
		try
		{
			Path userDir;
			synchronized (Judge.class)
			{
				userDir = root().resolve("user" + (++counter));
			}
			rep.compileErrors.addAll(compile(p, code, userDir));
			if (!rep.compileErrors.isEmpty())
			{
				return rep;
			}
			Path refDir = reference(p);
			List<String> cmd = new ArrayList<>();
			cmd.add(javaBinary());
			Collections.addAll(cmd, "-Xss64m", "-Xmx768m", "-XX:+UseSerialGC", "-Djava.awt.headless=true", "-cp", System.getProperty("java.class.path"),
					"roadToQuant.Runner", p.key, mode, userDir.toString(), refDir.toString(), String.valueOf(System.nanoTime()));
			if ("custom".equals(mode))
			{
				Path in = userDir.resolve("custom.txt");
				Files.write(in, customInput.getBytes(StandardCharsets.UTF_8));
				cmd.add(in.toString());
			}
			runProcess(cmd, rep, onTest);
		}
		catch (Exception e)
		{
			rep.fatal = e.getMessage() == null ? e.toString() : e.getMessage();
		}
		rep.wallMs = System.currentTimeMillis() - t0;
		return rep;
	}

	/** Stops a Run / Submit in progress (the Stop button). */
	public static void cancel()
	{
		Process pr = current;
		if (pr != null)
		{
			pr.destroyForcibly();
		}
	}

	static String javaBinary()
	{
		String home = System.getProperty("java.home");
		String exe = System.getProperty("os.name", "").toLowerCase(Locale.ROOT).contains("win") ? "java.exe" : "java";
		File f = new File(home, "bin" + File.separator + exe);
		return f.exists() ? f.getPath() : "java";
	}

	private static void runProcess(List<String> cmd, Report rep, Consumer<Result> onTest) throws Exception
	{
		ProcessBuilder pb = new ProcessBuilder(cmd);
		pb.redirectErrorStream(true);
		Process pr = pb.start();
		current = pr;
		final long[] started = { System.currentTimeMillis() };
		final boolean[] bigNow = { false };
		final int[] curIndex = { -1 };
		final boolean[] done = { false };
		final StringBuilder junk = new StringBuilder();
		Thread reader = new Thread(() -> {
			try (BufferedReader r = new BufferedReader(new InputStreamReader(pr.getInputStream(), StandardCharsets.UTF_8)))
			{
				String line;
				while ((line = r.readLine()) != null)
				{
					String[] f = line.split("\t", -1);
					switch (f[0])
					{
					case "S":
						synchronized (started)
						{
							started[0] = System.currentTimeMillis();
							curIndex[0] = Integer.parseInt(f[1]);
							bigNow[0] = f[2].equals("1");
						}
						break;
					case "R":
						Result res = new Result();
						res.index = Integer.parseInt(f[1]);
						res.status = f[2];
						res.ms = Long.parseLong(f[3]);
						res.input = Runner.unesc(f[4]);
						res.expected = Runner.unesc(f[5]);
						res.got = Runner.unesc(f[6]);
						res.prints = Runner.unesc(f[7]);
						res.visible = f[8].equals("1");
						synchronized (started)
						{
							res.big = bigNow[0];
							curIndex[0] = -1;
						}
						synchronized (rep)
						{
							rep.results.add(res);
						}
						if (onTest != null)
						{
							onTest.accept(res);
						}
						break;
					case "E":
						rep.fatal = Runner.unesc(f[1]);
						break;
					case "D":
						rep.total = Integer.parseInt(f[1]);
						rep.passed = Integer.parseInt(f[2]);
						rep.refBigMs = Long.parseLong(f[3]);
						rep.userBigMs = Long.parseLong(f[4]);
						done[0] = true;
						break;
					default:
						if (line.startsWith("Picked up "))
						{
							break;   // JVM option notices, not output
						}
						if (junk.length() < 4000)
						{
							junk.append(line).append('\n');
						}
					}
				}
			}
			catch (IOException e)
			{
				// process ended
			}
		}, "runner-output");
		reader.setDaemon(true);
		reader.start();
		while (pr.isAlive())
		{
			Thread.sleep(25);
			long limit;
			long since;
			int idx;
			synchronized (started)
			{
				idx = curIndex[0];
				limit = bigNow[0] ? BIG_TEST_MS : SMALL_TEST_MS;
				since = System.currentTimeMillis() - started[0];
			}
			if (idx >= 0 && since > limit)
			{
				pr.destroyForcibly();
				Result tle = new Result();
				tle.index = idx;
				tle.status = "TLE";
				tle.ms = since;
				tle.big = bigNow[0];
				tle.prints = "Time limit exceeded: still running after " + (limit / 1000) + " seconds. Look for a loop that never ends"
						+ (tle.big ? ", or an approach that's too slow for big input." : ".");
				synchronized (rep)
				{
					rep.results.add(tle);
				}
				if (onTest != null)
				{
					onTest.accept(tle);
				}
				rep.total = Math.max(rep.total, idx + 1);
				break;
			}
			if (System.currentTimeMillis() - started[0] > 120_000)
			{
				pr.destroyForcibly();
				break;
			}
		}
		pr.waitFor();
		reader.join(2000);
		current = null;
		if (!done[0] && rep.fatal == null && rep.results.isEmpty())
		{
			rep.fatal = junk.length() > 0 ? "The test runner stopped: " + junk.toString().trim()
					: "The test runner ended early. Did your code call System.exit()?";
		}
		if (!done[0] && rep.total == 0)
		{
			rep.total = rep.results.size();
		}
		rep.passed = 0;
		for (Result r : rep.results)
		{
			if (r.passed())
			{
				rep.passed++;
			}
		}
		if (rep.submit && !rep.results.isEmpty() && rep.firstFail() != null)
		{
			// Submit stops at the first failing test, like LeetCode
			rep.total = Math.max(rep.total, rep.results.size());
		}
	}
}
