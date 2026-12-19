package roadToQuant;

import java.util.HashMap;
import java.util.Map;

/** Every problem's walkthrough, by problem key. */
final class Tracers {

	private static final Map<String, Tracer> ALL = new HashMap<>();

	static
	{
		TracersArrays.reg(ALL);
		TracersPointers.reg(ALL);
		TracersLists.reg(ALL);
		TracersTrees.reg(ALL);
		TracersGraphs.reg(ALL);
		TracersDp.reg(ALL);
		TracersMisc.reg(ALL);
	}

	private Tracers()
	{
	}

	static Tracer get(String key)
	{
		return ALL.get(key);
	}

	static int count()
	{
		return ALL.size();
	}

	// ------------------------------------------------------------------ helpers shared by the tracer files

	/** A value as an inline code span for captions. */
	static String c(Object v)
	{
		return "`" + (v instanceof String ? (String) v : Trace.fmt(v)) + "`";
	}

	static void yesNo(Trace t, String question, boolean yes, String why)
	{
		t.ask(question, yes ? 0 : 1, why, "Yes", "No");
	}

	/** Asks for a number, with two nearby wrong answers. */
	static void number(Trace t, String question, int right, String why, int wrong1, int wrong2)
	{
		java.util.LinkedHashSet<Integer> s = new java.util.LinkedHashSet<>();
		s.add(right);
		s.add(wrong1);
		s.add(wrong2);
		if (s.size() < 3)
		{
			s.add(right + 2);
		}
		if (s.size() < 3)
		{
			s.add(right - 2);
		}
		Integer[] vals = s.toArray(new Integer[0]);
		java.util.Arrays.sort(vals);
		String[] opts = new String[vals.length];
		int idx = 0;
		for (int i = 0; i < vals.length; i++)
		{
			opts[i] = String.valueOf(vals[i]);
			if (vals[i] == right)
			{
				idx = i;
			}
		}
		t.ask(question, idx, why, opts);
	}

	static int[] rev(int[] a)
	{
		int[] b = new int[a.length];
		for (int i = 0; i < a.length; i++)
		{
			b[i] = a[a.length - 1 - i];
		}
		return b;
	}
}
