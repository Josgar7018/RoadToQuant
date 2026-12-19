package roadToQuant;

import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.FileOutputStream;
import java.io.OutputStream;
import java.io.PrintStream;
import java.lang.reflect.Constructor;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.lang.reflect.Type;
import java.net.URL;
import java.net.URLClassLoader;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Random;
import java.util.Set;

/**
 * Runs the tests. This is its own little Java program, started by the Judge for every Run / Submit,
 * so an infinite loop or a crash in your code can't freeze the game (the Judge just stops it).
 *
 * Arguments: problemKey  run|submit|custom  userClassesDir  referenceClassesDir  seed  [customInputFile]
 *
 * Output, one line per event, tab separated (tabs/newlines inside fields are escaped):
 *   S  index  big                                       a test started
 *   R  index  status  ms  input  expected  got  prints  visible   a test finished (PASS, WRONG, ERROR, TLE)
 *   E  message                                          can't run at all (wrong signature, missing class)
 *   D  total  passed  refBigMs  yourBigMs               all done
 */
public final class Runner {

	static final int TLE_MIN_MS = 1000;
	static final int TLE_FACTOR = 15;
	private static final int PRINT_CAP = 6000;

	private final Problem p;
	private final PrintStream out;
	private final Class<?> refC;
	private final Class<?> userC;
	private final Set<String> userClasses = new HashSet<>();
	private long refBigMs = -1;
	private long userBigMs = -1;

	/** One test to run. */
	static final class Test {
		final String args;
		final boolean visible;
		final boolean big;

		Test(String args, boolean visible, boolean big)
		{
			this.args = args;
			this.visible = visible;
			this.big = big;
		}
	}

	/** What one implementation produced. */
	static final class Outcome {
		Object value;
		long ms;
		Throwable error;
		String prints = "";
		String extra = "";
	}

	public static void main(String[] args) throws Exception
	{
		PrintStream real = new PrintStream(new FileOutputStream(java.io.FileDescriptor.out), true, "UTF-8");
		try
		{
			Problem p = Problem.load(args[0]);
			String mode = args[1];
			long seed = Long.parseLong(args[4]);
			String custom = args.length > 5 ? new String(java.nio.file.Files.readAllBytes(new File(args[5]).toPath()), StandardCharsets.UTF_8) : null;
			Runner r = new Runner(p, real, new File(args[2]), new File(args[3]));
			r.run(tests(p, mode, seed, custom), "submit".equals(mode));
		}
		catch (Throwable t)
		{
			real.println("E\t" + esc(t instanceof ClassNotFoundException
					? "Couldn't find your class " + t.getMessage() + ". Keep the class name from the starter code."
					: t.getClass().getSimpleName() + ": " + t.getMessage()));
		}
		real.flush();
		System.exit(0);
	}

	Runner(Problem p, PrintStream out, File userDir, File refDir) throws Exception
	{
		this.p = p;
		this.out = out;
		ClassLoader parent = Runner.class.getClassLoader();
		URLClassLoader refL = new URLClassLoader(new URL[] { refDir.toURI().toURL() }, parent);
		URLClassLoader userL = new URLClassLoader(new URL[] { userDir.toURI().toURL() }, parent);
		File[] files = userDir.listFiles();
		if (files != null)
		{
			for (File f : files)
			{
				if (f.getName().endsWith(".class"))
				{
					userClasses.add(f.getName().substring(0, f.getName().length() - 6).replaceAll("\\$.*", ""));
				}
			}
		}
		refC = refL.loadClass(p.className);
		userC = userL.loadClass(p.className);
	}

	/** The tests for a mode: run = the examples; submit = examples + hidden + random + the big timing test. */
	static List<Test> tests(Problem p, String mode, long seed, String custom)
	{
		List<Test> list = new ArrayList<>();
		if ("custom".equals(mode))
		{
			for (String l : custom.split("\n"))
			{
				if (!l.isBlank())
				{
					list.add(new Test(l.trim(), true, false));
				}
			}
			return list;
		}
		for (Problem.Case c : p.examples)
		{
			list.add(new Test(c.args, true, false));
		}
		if (!"submit".equals(mode))
		{
			return list;
		}
		for (Problem.Case c : p.cases)
		{
			list.add(new Test(c.args, false, false));
		}
		Random r = new Random(seed);
		for (int k = 0; k < p.randomCount; k++)
		{
			String g = Gen.small(p.key, r, k);
			if (g != null)
			{
				list.add(new Test(g, false, false));
			}
		}
		String big = Gen.big(p.key, new Random(seed ^ 0x5DEECE66DL));
		if (big != null)
		{
			list.add(new Test(big, false, true));
		}
		return list;
	}

	void run(List<Test> tests, boolean stopAtFirstFail) throws Exception
	{
		if (!checkShape())
		{
			return;
		}
		int passed = 0;
		int done = 0;
		for (int i = 0; i < tests.size(); i++)
		{
			Test t = tests.get(i);
			out.println("S\t" + i + "\t" + (t.big ? 1 : 0));
			String[] res = runOne(t);
			done++;
			boolean ok = res[0].equals("PASS");
			if (ok)
			{
				passed++;
			}
			out.println("R\t" + i + "\t" + res[0] + "\t" + res[1] + "\t" + esc(Values.clip(inputText(t.args), t.big ? 160 : 1500)) + "\t"
					+ esc(Values.clip(res[2], t.big ? 160 : 1500)) + "\t" + esc(Values.clip(res[3], t.big ? 160 : 1500)) + "\t"
					+ esc(res[4]) + "\t" + (t.visible ? 1 : 0));
			if (!ok && stopAtFirstFail)
			{
				break;
			}
		}
		out.println("D\t" + tests.size() + "\t" + passed + "\t" + refBigMs + "\t" + userBigMs + "\t" + done);
	}

	/** Does the solution still have the starter's method(s)? */
	private boolean checkShape()
	{
		List<String> missing = new ArrayList<>();
		if (p.isDesign())
		{
			for (Method m : refC.getDeclaredMethods())
			{
				if (java.lang.reflect.Modifier.isPublic(m.getModifiers()) && Harness.matching(userC, m) == null)
				{
					missing.add(Harness.signature(m));
				}
			}
		}
		else
		{
			for (String name : p.method.split(","))
			{
				Method m = Harness.findMethod(refC, name.trim());
				if (m != null && Harness.matching(userC, m) == null)
				{
					missing.add(Harness.signature(m));
				}
			}
		}
		if (!missing.isEmpty())
		{
			out.println("E\t" + esc("Your " + p.className + " needs: " + String.join(",  ", missing)
					+ "\nKeep the method names and parameter types from the starter code."));
			return false;
		}
		return true;
	}

	// ------------------------------------------------------------------ one test

	/** @return {status, ms, expected, got, prints} */
	String[] runOne(Test t)
	{
		try
		{
			if (p.isDesign())
			{
				return design(t);
			}
			if (p.isRoundtrip())
			{
				return roundtrip(t);
			}
			return plain(t);
		}
		catch (Throwable e)
		{
			return new String[] { "ERROR", "0", "", "", "Test setup problem: " + e };
		}
	}

	private String[] plain(Test t) throws Exception
	{
		Method refM = Harness.findMethod(refC, p.method);
		Method userM = Harness.matching(userC, refM);
		Type[] types = refM.getGenericParameterTypes();
		List<Object> raw = Values.parseArgs(t.args);
		int cycle = -1;
		if (raw.size() == types.length + 1 && Values.rawClass(types[0]).getSimpleName().equals("ListNode"))
		{
			cycle = ((Number) raw.remove(raw.size() - 1)).intValue();
		}
		Object[] neutral = new Object[types.length];
		for (int k = 0; k < types.length; k++)
		{
			neutral[k] = Values.convert(raw.get(k), types[k]);
		}
		if (cycle >= 0)
		{
			neutral[0] = new Values.LL(((Values.LL) neutral[0]).vals, cycle);
		}
		Outcome exp = call(refC, refM, neutral, false);
		if (exp.error != null)
		{
			return new String[] { "ERROR", "0", "", "", "The reference solution failed on this test (a bug in the game, not you): " + describe(exp.error, false) };
		}
		Outcome got = call(userC, userM, neutral, true);
		return judge(t, exp, got, neutral);
	}

	private Outcome call(Class<?> c, Method m, Object[] neutral, boolean capture)
	{
		Outcome o = new Outcome();
		PrintStream so = System.out;
		PrintStream se = System.err;
		Capped buf = new Capped();
		try
		{
			Harness.Ctx ctx = new Harness.Ctx();
			ctx.mode = p.compare;
			Object inst = Harness.newInstance(c);
			Class<?>[] pt = m.getParameterTypes();
			Object[] actual = new Object[neutral.length];
			for (int k = 0; k < neutral.length; k++)
			{
				actual[k] = Harness.toActual(Values.copy(neutral[k]), pt[k], ctx);
			}
			if (capture)
			{
				PrintStream ps = new PrintStream(buf, true, "UTF-8");
				System.setOut(ps);
				System.setErr(ps);
			}
			long t0 = System.nanoTime();
			Object ret;
			try
			{
				ret = m.invoke(inst, actual);
			}
			finally
			{
				o.ms = (System.nanoTime() - t0) / 1_000_000;
				System.setOut(so);
				System.setErr(se);
			}
			if (m.getReturnType() == void.class)
			{
				o.value = Harness.fromActual(actual[0], pt[0], ctx);
			}
			else
			{
				o.value = Harness.fromActual(ret, m.getReturnType(), ctx);
			}
		}
		catch (InvocationTargetException e)
		{
			o.error = e.getCause();
		}
		catch (Throwable e)
		{
			o.error = e;
		}
		o.prints = buf.text();
		return o;
	}

	private String[] judge(Test t, Outcome exp, Outcome got, Object[] neutral)
	{
		String expText = Values.format(exp.value);
		if ("alien".equals(p.compare))
		{
			expText = exp.value.toString().isEmpty() ? "\"\"" : "any valid order, like " + expText;
		}
		else if ("window".equals(p.compare) && !exp.value.toString().isEmpty())
		{
			expText = "any shortest window (length " + exp.value.toString().length() + "), like " + expText;
		}
		else if ("palsub".equals(p.compare))
		{
			expText = "any longest palindrome (length " + exp.value.toString().length() + "), like " + expText;
		}
		if (t.big)
		{
			refBigMs = exp.ms;
			userBigMs = got.ms;
		}
		if (got.error != null)
		{
			return new String[] { "ERROR", String.valueOf(got.ms), expText, "", describe(got.error, true) + tail(got.prints) };
		}
		String gotText = Values.format(got.value);
		boolean ok;
		switch (p.compare)
		{
		case "float":
			ok = Values.closeEnough(exp.value, got.value);
			break;
		case "alien":
			ok = alienOk((String[]) neutral[0], (String) exp.value, (String) got.value);
			break;
		case "window":
			ok = windowOk((String) neutral[0], (String) neutral[1], (String) exp.value, (String) got.value);
			break;
		case "palsub":
			ok = palOk((String) neutral[0], (String) exp.value, (String) got.value);
			break;
		default:
			ok = Values.canonical(exp.value, p.compare).equals(Values.canonical(got.value, p.compare));
		}
		if (ok && t.big && got.ms > Math.max(TLE_MIN_MS, TLE_FACTOR * Math.max(1, exp.ms)))
		{
			return new String[] { "TLE", String.valueOf(got.ms), expText, gotText,
					"Right answer, but too slow on the big test: " + got.ms + " ms (the reference takes " + exp.ms + " ms)." + tail(got.prints) };
		}
		return new String[] { ok ? "PASS" : "WRONG", String.valueOf(got.ms), expText, gotText, got.prints };
	}

	private static String tail(String prints)
	{
		return prints == null || prints.isEmpty() ? "" : "\n\nYour prints:\n" + prints;
	}

	/** Alien Dictionary: any order that respects every adjacent word pair is right. */
	static boolean alienOk(String[] words, String ref, String got)
	{
		if (got == null)
		{
			return false;
		}
		if (ref.isEmpty())
		{
			return got.isEmpty();
		}
		Set<Character> letters = new HashSet<>();
		for (String w : words)
		{
			for (char c : w.toCharArray())
			{
				letters.add(c);
			}
		}
		if (got.length() != letters.size())
		{
			return false;
		}
		int[] pos = new int[128];
		java.util.Arrays.fill(pos, -1);
		for (int k = 0; k < got.length(); k++)
		{
			char c = got.charAt(k);
			if (c >= 128 || !letters.contains(c) || pos[c] >= 0)
			{
				return false;
			}
			pos[c] = k;
		}
		for (int k = 0; k + 1 < words.length; k++)
		{
			String a = words[k];
			String b = words[k + 1];
			int n = Math.min(a.length(), b.length());
			for (int j = 0; j < n; j++)
			{
				if (a.charAt(j) != b.charAt(j))
				{
					if (pos[a.charAt(j)] > pos[b.charAt(j)])
					{
						return false;
					}
					break;
				}
			}
		}
		return true;
	}

	/** Minimum Window Substring: any window of the shortest length that covers t is right. */
	static boolean windowOk(String s, String t, String ref, String got)
	{
		if (got == null)
		{
			return false;
		}
		if (ref.isEmpty())
		{
			return got.isEmpty();
		}
		if (got.length() != ref.length() || !s.contains(got))
		{
			return false;
		}
		int[] need = new int[128];
		for (char c : t.toCharArray())
		{
			need[c]++;
		}
		for (char c : got.toCharArray())
		{
			need[c]--;
		}
		for (int v : need)
		{
			if (v > 0)
			{
				return false;
			}
		}
		return true;
	}

	/** Longest Palindromic Substring: any palindrome of the longest length is right. */
	static boolean palOk(String s, String ref, String got)
	{
		if (got == null || got.length() != ref.length() || !s.contains(got))
		{
			return false;
		}
		for (int i = 0, j = got.length() - 1; i < j; i++, j--)
		{
			if (got.charAt(i) != got.charAt(j))
			{
				return false;
			}
		}
		return true;
	}

	// ------------------------------------------------------------------ design problems (Trie, MedianFinder, ...)

	private String[] design(Test t) throws Exception
	{
		List<Object> raw = Values.parseArgs(t.args);
		List<?> ops = (List<?>) raw.get(0);
		List<?> argLists = (List<?>) raw.get(1);
		Outcome exp = runOps(refC, ops, argLists, false);
		if (exp.error != null)
		{
			return new String[] { "ERROR", "0", "", "", "The reference solution failed on this test (a bug in the game, not you): " + describe(exp.error, false) };
		}
		Outcome got = runOps(userC, ops, argLists, true);
		String expText = Values.format(exp.value);
		if (t.big)
		{
			refBigMs = exp.ms;
			userBigMs = got.ms;
		}
		if (got.error != null)
		{
			return new String[] { "ERROR", String.valueOf(got.ms), expText, Values.format(got.value),
					got.extra + describe(got.error, true) + tail(got.prints) };
		}
		boolean ok = Values.closeEnough(exp.value, got.value);
		String gotText = Values.format(got.value);
		if (ok && t.big && got.ms > Math.max(TLE_MIN_MS, TLE_FACTOR * Math.max(1, exp.ms)))
		{
			return new String[] { "TLE", String.valueOf(got.ms), expText, gotText,
					"Right answers, but too slow on the big test: " + got.ms + " ms (the reference takes " + exp.ms + " ms)." };
		}
		return new String[] { ok ? "PASS" : "WRONG", String.valueOf(got.ms), expText, gotText, got.prints };
	}

	private Outcome runOps(Class<?> c, List<?> ops, List<?> argLists, boolean capture)
	{
		Outcome o = new Outcome();
		List<Object> outputs = new ArrayList<>();
		o.value = outputs;
		PrintStream so = System.out;
		PrintStream se = System.err;
		Capped buf = new Capped();
		long t0 = System.nanoTime();
		int step = 0;
		try
		{
			if (capture)
			{
				PrintStream ps = new PrintStream(buf, true, "UTF-8");
				System.setOut(ps);
				System.setErr(ps);
			}
			Harness.Ctx ctx = new Harness.Ctx();
			List<?> a0 = (List<?>) argLists.get(0);
			Object inst = construct(c, a0);
			outputs.add(null);
			for (step = 1; step < ops.size(); step++)
			{
				String name = ((Values.Str) ops.get(step)).s;
				List<?> a = (List<?>) argLists.get(step);
				Method refM = byNameCount(refC, name, a.size());
				Method m = Harness.matching(c, refM);
				Type[] types = refM.getGenericParameterTypes();
				Object[] actual = new Object[a.size()];
				for (int k = 0; k < a.size(); k++)
				{
					actual[k] = Harness.toActual(Values.convert(a.get(k), types[k]), m.getParameterTypes()[k], ctx);
				}
				Object ret = m.invoke(inst, actual);
				outputs.add(m.getReturnType() == void.class ? null : Harness.fromActual(ret, m.getReturnType(), ctx));
			}
		}
		catch (InvocationTargetException e)
		{
			o.error = e.getCause();
			o.extra = "On operation " + step + " (" + opName(ops, step) + "): ";
		}
		catch (Throwable e)
		{
			o.error = e;
			o.extra = "On operation " + step + " (" + opName(ops, step) + "): ";
		}
		finally
		{
			System.setOut(so);
			System.setErr(se);
		}
		o.ms = (System.nanoTime() - t0) / 1_000_000;
		o.prints = buf.text();
		return o;
	}

	private static String opName(List<?> ops, int step)
	{
		return step < ops.size() ? ((Values.Str) ops.get(step)).s : "?";
	}

	private Object construct(Class<?> c, List<?> args) throws Exception
	{
		for (Constructor<?> k : refC.getDeclaredConstructors())
		{
			if (k.getParameterCount() == args.size())
			{
				Type[] types = k.getGenericParameterTypes();
				Class<?>[] pt = k.getParameterTypes();
				Class<?>[] want = new Class<?>[pt.length];
				Object[] actual = new Object[args.size()];
				for (int j = 0; j < args.size(); j++)
				{
					actual[j] = Values.convert(args.get(j), types[j]);
					want[j] = pt[j];
				}
				for (Constructor<?> u : c.getDeclaredConstructors())
				{
					if (Harness.sameShape(u.getParameterTypes(), want))
					{
						u.setAccessible(true);
						try
						{
							return u.newInstance(actual);
						}
						catch (InvocationTargetException e)
						{
							throw e;
						}
					}
				}
			}
		}
		if (args.isEmpty())
		{
			return Harness.newInstance(c);
		}
		throw new NoSuchMethodException("constructor with " + args.size() + " argument(s)");
	}

	private static Method byNameCount(Class<?> c, String name, int n) throws NoSuchMethodException
	{
		for (Method m : c.getDeclaredMethods())
		{
			if (m.getName().equals(name) && m.getParameterCount() == n)
			{
				m.setAccessible(true);
				return m;
			}
		}
		throw new NoSuchMethodException(name);
	}

	// ------------------------------------------------------------------ round trips (Codec)

	private String[] roundtrip(Test t) throws Exception
	{
		String[] names = p.method.split(",");
		Method refA = Harness.findMethod(refC, names[0].trim());
		Method refB = Harness.findMethod(refC, names[1].trim());
		Method userA = Harness.matching(userC, refA);
		Method userB = Harness.matching(userC, refB);
		Object input = Values.convert(Values.parseOne(t.args), refA.getGenericParameterTypes()[0]);
		Outcome exp = trip(refC, refA, refB, input, false);
		if (exp.error != null)
		{
			return new String[] { "ERROR", "0", "", "", "The reference solution failed on this test (a bug in the game, not you): " + describe(exp.error, false) };
		}
		Outcome got = trip(userC, userA, userB, input, true);
		String expText = Values.format(input);
		if (t.big)
		{
			refBigMs = exp.ms;
			userBigMs = got.ms;
		}
		if (got.error != null)
		{
			return new String[] { "ERROR", String.valueOf(got.ms), expText, "", got.extra + describe(got.error, true) + tail(got.prints) };
		}
		String gotText = Values.format(got.value);
		boolean ok = Values.canonical(input, "exact").equals(Values.canonical(got.value, "exact"));
		String prints = "Your " + names[0].trim() + "() gave: " + Values.clip(got.extra, 400) + tail(got.prints);
		if (ok && t.big && got.ms > Math.max(TLE_MIN_MS, TLE_FACTOR * Math.max(1, exp.ms)))
		{
			return new String[] { "TLE", String.valueOf(got.ms), expText, gotText, "Right, but too slow on the big test: " + got.ms + " ms." };
		}
		return new String[] { ok ? "PASS" : "WRONG", String.valueOf(got.ms), expText, gotText, prints };
	}

	private Outcome trip(Class<?> c, Method a, Method b, Object input, boolean capture)
	{
		Outcome o = new Outcome();
		PrintStream so = System.out;
		PrintStream se = System.err;
		Capped buf = new Capped();
		long t0 = System.nanoTime();
		try
		{
			if (capture)
			{
				PrintStream ps = new PrintStream(buf, true, "UTF-8");
				System.setOut(ps);
				System.setErr(ps);
			}
			Harness.Ctx ctx = new Harness.Ctx();
			Object ser = Harness.newInstance(c);
			Object deser = Harness.newInstance(c);   // LeetCode uses two separate objects
			Object mid = a.invoke(ser, Harness.toActual(Values.copy(input), a.getParameterTypes()[0], ctx));
			o.extra = mid == null ? "null" : Values.format(mid);
			if (!(mid instanceof String))
			{
				throw new IllegalStateException(a.getName() + "() must return a String.");
			}
			Object back = b.invoke(deser, mid);
			o.value = Harness.fromActual(back, b.getReturnType(), ctx);
		}
		catch (InvocationTargetException e)
		{
			o.error = e.getCause();
		}
		catch (Throwable e)
		{
			o.error = e;
		}
		finally
		{
			System.setOut(so);
			System.setErr(se);
		}
		o.ms = (System.nanoTime() - t0) / 1_000_000;
		o.prints = buf.text();
		return o;
	}

	// ------------------------------------------------------------------ helpers

	/** Shows the input with parameter names, like LeetCode: nums = [2,7,11,15], target = 9 */
	private String inputText(String args)
	{
		try
		{
			if (p.isDesign() || p.isRoundtrip())
			{
				return args;
			}
			Method refM = Harness.findMethod(refC, p.method);
			java.lang.reflect.Parameter[] ps = refM.getParameters();
			List<String> parts = splitTop(args);
			StringBuilder b = new StringBuilder();
			for (int k = 0; k < parts.size(); k++)
			{
				if (k > 0)
				{
					b.append(", ");
				}
				String name = k < ps.length ? (ps[k].isNamePresent() ? ps[k].getName() : "arg" + k) : "pos";
				b.append(name).append(" = ").append(parts.get(k).trim());
			}
			return b.toString();
		}
		catch (Exception e)
		{
			return args;
		}
	}

	static List<String> splitTop(String s)
	{
		List<String> out = new ArrayList<>();
		int depth = 0;
		boolean str = false;
		int st = 0;
		for (int k = 0; k < s.length(); k++)
		{
			char c = s.charAt(k);
			if (str)
			{
				if (c == '\\')
				{
					k++;
				}
				else if (c == '"')
				{
					str = false;
				}
				continue;
			}
			if (c == '"')
			{
				str = true;
			}
			else if (c == '[')
			{
				depth++;
			}
			else if (c == ']')
			{
				depth--;
			}
			else if (c == ',' && depth == 0)
			{
				out.add(s.substring(st, k));
				st = k + 1;
			}
		}
		out.add(s.substring(st));
		return out;
	}

	/** A readable error, pointing at your line when possible. */
	String describe(Throwable e, boolean user)
	{
		if (e instanceof StackOverflowError)
		{
			return "Stack overflow: your recursion went too deep or never reaches its base case." + line(e);
		}
		if (e instanceof OutOfMemoryError)
		{
			return "Out of memory: something keeps growing (a list, queue or recursion that never stops).";
		}
		String msg = e.getMessage();
		return "Runtime error: " + e.getClass().getSimpleName() + (msg == null ? "" : ": " + msg) + (user ? line(e) : "");
	}

	private String line(Throwable e)
	{
		for (StackTraceElement f : e.getStackTrace())
		{
			String cls = f.getClassName().replaceAll("\\$.*", "");
			if (userClasses.contains(cls) && f.getLineNumber() > 0)
			{
				return "  (line " + f.getLineNumber() + ")";
			}
		}
		return "";
	}

	static String esc(String s)
	{
		if (s == null)
		{
			return "";
		}
		return s.replace("\\", "\\\\").replace("\t", "\\t").replace("\n", "\\n").replace("\r", "");
	}

	static String unesc(String s)
	{
		StringBuilder b = new StringBuilder();
		for (int k = 0; k < s.length(); k++)
		{
			char c = s.charAt(k);
			if (c == '\\' && k + 1 < s.length())
			{
				char d = s.charAt(++k);
				b.append(d == 't' ? '\t' : d == 'n' ? '\n' : d);
			}
			else
			{
				b.append(c);
			}
		}
		return b.toString();
	}

	/** Collects printed output up to a cap. */
	static final class Capped extends OutputStream {
		private final ByteArrayOutputStream b = new ByteArrayOutputStream();
		private boolean cut;

		@Override
		public void write(int x)
		{
			if (b.size() < PRINT_CAP)
			{
				b.write(x);
			}
			else
			{
				cut = true;
			}
		}

		String text()
		{
			String s = new String(b.toByteArray(), StandardCharsets.UTF_8);
			return cut ? s + "\n... (more output cut off)" : s;
		}
	}
}
