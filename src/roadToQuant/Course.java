package roadToQuant;

import java.awt.Color;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Random;
import java.util.function.Function;

/**
 * The road: sections (Quick Maths, Calculus, ...), each a skill tree of topics, each topic a few skills. A skill makes
 * fresh problems every time (a generator), so you can't run out. Topics unlock when the bosses above them are
 * beaten; a topic's boss is an exam across all of its skills, with no help.
 */
final class Course {

	private Course()
	{
	}

	/** One kind of problem. speedTarget > 0 makes it a timed 60-second round (Quick Maths). */
	static final class Skill {
		final String id;
		final String name;
		final Function<Random, Quiz.Task> gen;
		int speedTarget;
		Topic topic;

		Skill(String id, String name, Function<Random, Quiz.Task> gen)
		{
			this.id = id;
			this.name = name;
			this.gen = gen;
		}

		Quiz.Task make(Random r)
		{
			return gen.apply(r);
		}

		boolean speed()
		{
			return speedTarget > 0;
		}
	}

	static final class Topic {
		final String id;
		final String name;
		final double x;
		final int row;
		final String[] parents;
		final List<Skill> skills = new ArrayList<>();
		/** Java code tasks for this topic (problem keys), judged like the Blind 75. */
		final List<String> code = new ArrayList<>();
		/** A short formula sheet (MathText, one item per line). */
		String formulas = "";
		Section section;

		Topic(String id, String name, double x, int row, String... parents)
		{
			this.id = id;
			this.name = name;
			this.x = x;
			this.row = row;
			this.parents = parents;
		}

		Topic skill(String id, String name, Function<Random, Quiz.Task> gen)
		{
			Skill s = new Skill(this.id + "." + id, name, gen);
			s.topic = this;
			skills.add(s);
			return this;
		}

		Topic speed(String id, String name, int target, Function<Random, Quiz.Task> gen)
		{
			skill(id, name, gen);
			skills.get(skills.size() - 1).speedTarget = target;
			return this;
		}

		Topic code(String... keys)
		{
			for (String k : keys)
			{
				code.add(k);
			}
			return this;
		}

		Topic formulas(String f)
		{
			formulas = f;
			return this;
		}

		boolean speed()
		{
			return !skills.isEmpty() && skills.get(0).speed();
		}

		/** The boss's target for speed topics: a mixed 60-second round. */
		int bossTarget()
		{
			int sum = 0;
			for (Skill s : skills)
			{
				sum += s.speedTarget;
			}
			return Math.max(5, (int) Math.round(sum / (double) Math.max(1, skills.size()) * 0.85));
		}
	}

	static final class Section {
		final String id;
		final String name;
		final String blurb;
		final Color color;
		final List<Topic> topics = new ArrayList<>();
		final boolean coding;

		Section(String id, String name, String blurb, Color color, boolean coding)
		{
			this.id = id;
			this.name = name;
			this.blurb = blurb;
			this.color = color;
			this.coding = coding;
		}

		Topic topic(String id, String name, double x, int row, String... parents)
		{
			Topic t = new Topic(this.id + "." + id, name, x, row, parents);
			for (int k = 0; k < parents.length; k++)
			{
				t.parents[k] = this.id + "." + parents[k];
			}
			t.section = this;
			topics.add(t);
			return t;
		}

		int rows()
		{
			int r = 0;
			for (Topic t : topics)
			{
				r = Math.max(r, t.row);
			}
			return r + 1;
		}

		Topic find(String topicId)
		{
			for (Topic t : topics)
			{
				if (t.id.equals(topicId))
				{
					return t;
				}
			}
			return null;
		}
	}

	// ------------------------------------------------------------------ the registry

	private static List<Section> sections;
	private static Map<String, Skill> skills;

	static synchronized List<Section> sections()
	{
		if (sections == null)
		{
			List<Section> s = new ArrayList<>();
			s.add(QuickMaths.build());
			s.add(Calculus.build());
			s.add(LinearAlgebra.build());
			s.add(Discrete.build());
			s.add(Probability.build());
			s.add(Brainteasers.build());
			s.add(Markets.build());
			s.add(new Section("coding", "Coding", "The Blind 75 in Java: patterns, animated walkthroughs, Blitz.", new Color(96, 165, 250), true));
			Map<String, Skill> m = new LinkedHashMap<>();
			for (Section sec : s)
			{
				for (Topic t : sec.topics)
				{
					for (Skill k : t.skills)
					{
						m.put(k.id, k);
					}
				}
			}
			skills = m;
			sections = s;
		}
		return sections;
	}

	static Section section(String id)
	{
		for (Section s : sections())
		{
			if (s.id.equals(id))
			{
				return s;
			}
		}
		return null;
	}

	static Skill skill(String id)
	{
		sections();
		return skills.get(id);
	}

	static Topic topic(String id)
	{
		for (Section s : sections())
		{
			Topic t = s.find(id);
			if (t != null)
			{
				return t;
			}
		}
		return null;
	}

	static List<Skill> allSkills()
	{
		sections();
		return new ArrayList<>(skills.values());
	}

	/** The section and topic a code task belongs to, or null. */
	static Topic topicOfCode(String key)
	{
		for (Section s : sections())
		{
			for (Topic t : s.topics)
			{
				if (t.code.contains(key))
				{
					return t;
				}
			}
		}
		return null;
	}

	// ------------------------------------------------------------------ interview tracks

	/** Interview tracks and how much each section counts toward being ready for it. */
	static final String[] TRACKS = { "Quant Trader", "Quant Researcher", "Quant Developer" };
	static final String[][] TRACK_SECTIONS = { { "quick", "prob", "teasers", "markets" }, { "prob", "linalg", "calc", "coding", "discrete" },
			{ "coding", "discrete", "prob", "linalg", "quick" } };
	static final double[][] TRACK_WEIGHTS = { { 0.3, 0.3, 0.2, 0.2 }, { 0.3, 0.2, 0.2, 0.2, 0.1 }, { 0.55, 0.15, 0.1, 0.05, 0.15 } };
}
