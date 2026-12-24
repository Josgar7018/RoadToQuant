package roadToQuant;

import java.io.File;
import java.io.PrintWriter;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.util.LinkedHashSet;
import java.util.Set;
import javax.swing.SwingUtilities;

/**
 * Build tool: steps through every lesson page and step, exactly as the lesson screen shows them, and writes out every
 * block of text the narrator would read (lesson id, clip key, words per chunk). The audio is made from this list.
 * Usage: NarrationDump out.jsonl
 */
public class NarrationDump {
	static App app;
	static void edt(Runnable r) throws Exception { SwingUtilities.invokeAndWait(r); }

	static String json(String s) {
		StringBuilder b = new StringBuilder("\"");
		for (char c : s.toCharArray()) {
			if (c == '"' || c == '\\') b.append('\\').append(c);
			else if (c < 32) b.append(String.format("\\u%04x", (int) c));
			else b.append(c);
		}
		return b.append('"').toString();
	}

	public static void main(String[] a) throws Exception {
		Sound.setEnabled(false);
		File save = Files.createTempDirectory("rtqnd").toFile();
		edt(() -> { app = new App(false, save); app.progress().setLayout(LessonScreen.READ_ALOUD, 0); });
		int blocks = 0;
		long words = 0;
		try (PrintWriter out = new PrintWriter(new File(a[0]), StandardCharsets.UTF_8)) {
			for (String id : Lessons.all().keySet()) {
				if (id.startsWith("coding:")) edt(() -> app.codingLesson(id.substring(7)));
				else edt(() -> app.lesson(Course.skill(id)));
				LessonScreen ls = (LessonScreen) app.current();
				Set<String> seen = new LinkedHashSet<>();
				int guard = 0;
				while (true) {
					for (MathView v : ls.narratable()) {
						String k = Speech.key(v.spoken());
						if (seen.add(k)) {
							StringBuilder c = new StringBuilder("[");
							for (String s : v.spoken()) c.append(c.length() > 1 ? "," : "").append(json(s));
							c.append("]");
							out.println("{\"lesson\":" + json(id) + ",\"key\":" + json(k) + ",\"chunks\":" + c + ",\"text\":" + json(v.text()) + "}");
							blocks++;
							words += Speech.line(v.spoken()).split("\\s+").length;
						}
					}
					if (ls.onLastPage() || guard++ > 80) break;
					edt(() -> ls.next());
				}
			}
		}
		System.out.println("NARRATION DUMP: " + blocks + " blocks, " + words + " words");
		System.exit(0);
	}
}
