package roadToQuant;

import java.awt.Color;
import java.awt.Composite;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Rectangle;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.function.Consumer;

import javax.swing.JComponent;
import javax.swing.Timer;

/** Plays a recorded walkthrough: eases between frames, auto-plays, and stops for predict questions. */
final class AnimCanvas extends JComponent {

	private static final long serialVersionUID = 1L;

	private List<Trace.Frame> frames = Collections.emptyList();
	private int cur;
	private int from;
	private long tStart;
	private long shownAt;
	private boolean playing;
	private double speed = 1;
	private String message = "";

	private Trace.Ask asking;
	private int askFrame = -1;
	private int picked = -1;
	private final Set<Integer> answered = new HashSet<>();
	private final List<Rectangle> optionBoxes = new ArrayList<>();

	private final Map<String, Integer> heights = new HashMap<>();
	private final Timer timer = new Timer(16, e -> tick());

	Runnable onChange = () -> {
	};
	Consumer<Boolean> onAnswer = b -> {
	};
	Runnable onFinish = () -> {
	};

	AnimCanvas()
	{
		setOpaque(true);
		timer.setCoalesce(true);
		addMouseListener(new MouseAdapter() {
			@Override
			public void mousePressed(MouseEvent e)
			{
				if (asking == null)
				{
					return;
				}
				if (picked >= 0)
				{
					proceed();
					return;
				}
				for (int i = 0; i < optionBoxes.size(); i++)
				{
					if (optionBoxes.get(i).contains(e.getPoint()))
					{
						answer(i);
					}
				}
			}
		});
	}

	// ------------------------------------------------------------------ state

	void load(List<Trace.Frame> f, String msg)
	{
		frames = f == null ? Collections.emptyList() : f;
		message = msg == null ? "" : msg;
		cur = 0;
		from = 0;
		asking = null;
		picked = -1;
		answered.clear();
		heights.clear();
		playing = false;
		tStart = System.currentTimeMillis() - 1000;
		shownAt = System.currentTimeMillis();
		onChange.run();
		wake();
	}

	List<Trace.Frame> frames()
	{
		return frames;
	}

	int index()
	{
		return cur;
	}

	Trace.Frame frame()
	{
		return frames.isEmpty() ? null : frames.get(cur);
	}

	boolean playing()
	{
		return playing;
	}

	boolean asking()
	{
		return asking != null;
	}

	boolean answeredAsk()
	{
		return asking != null && picked >= 0;
	}

	void setSpeed(double s)
	{
		speed = s;
	}

	double speed()
	{
		return speed;
	}

	void play()
	{
		if (frames.isEmpty())
		{
			return;
		}
		if (cur >= frames.size() - 1)
		{
			go(0);
		}
		playing = true;
		shownAt = System.currentTimeMillis();
		wake();
		onChange.run();
	}

	void pause()
	{
		playing = false;
		onChange.run();
	}

	void toggle()
	{
		if (playing)
		{
			pause();
		}
		else
		{
			play();
		}
	}

	void next()
	{
		if (asking != null)
		{
			if (picked >= 0)
			{
				proceed();
			}
			return;
		}
		if (cur + 1 >= frames.size())
		{
			return;
		}
		if (needsAsk(cur + 1))
		{
			ask(cur + 1);
			return;
		}
		go(cur + 1);
	}

	void prev()
	{
		asking = null;
		if (cur > 0)
		{
			go(cur - 1);
		}
	}

	void first()
	{
		asking = null;
		go(0);
	}

	void last()
	{
		asking = null;
		go(frames.size() - 1);
	}

	private boolean needsAsk(int k)
	{
		return frames.get(k).ask != null && !answered.contains(k);
	}

	private void ask(int k)
	{
		asking = frames.get(k).ask;
		askFrame = k;
		picked = -1;
		Sound.play("whoosh");
		wake();
		onChange.run();
	}

	void answer(int i)
	{
		if (asking == null || picked >= 0 || i < 0 || i >= asking.options.length)
		{
			return;
		}
		picked = i;
		answered.add(askFrame);
		onAnswer.accept(i == asking.right);
		repaint();
		onChange.run();
	}

	private void proceed()
	{
		asking = null;
		go(askFrame);
		shownAt = System.currentTimeMillis() + 300;
	}

	private void go(int k)
	{
		if (frames.isEmpty())
		{
			return;
		}
		k = Math.max(0, Math.min(frames.size() - 1, k));
		from = cur;
		cur = k;
		tStart = System.currentTimeMillis();
		shownAt = tStart + tweenMs();
		wake();
		onChange.run();
		if (k == frames.size() - 1)
		{
			if (playing)
			{
				playing = false;
				onChange.run();
			}
			onFinish.run();
		}
	}

	private long tweenMs()
	{
		return (long) (420 / Math.sqrt(speed));
	}

	private long holdMs()
	{
		Trace.Frame f = frames.get(cur);
		return (long) ((1300 + f.caption.length() * 22) / speed);
	}

	private void wake()
	{
		if (!timer.isRunning())
		{
			timer.start();
		}
		repaint();
	}

	private void tick()
	{
		long now = System.currentTimeMillis();
		if (playing && asking == null && now - shownAt >= holdMs())
		{
			if (cur + 1 < frames.size())
			{
				if (needsAsk(cur + 1))
				{
					ask(cur + 1);
				}
				else
				{
					go(cur + 1);
				}
			}
			else
			{
				playing = false;
				onChange.run();
			}
		}
		repaint();
		if (!playing && now - tStart > tweenMs() + 50 && asking == null)
		{
			timer.stop();
		}
	}

	private double t()
	{
		double t = Math.min(1, (System.currentTimeMillis() - tStart) / (double) tweenMs());
		return t < 0.5 ? 4 * t * t * t : 1 - Math.pow(-2 * t + 2, 3) / 2;
	}

	// ------------------------------------------------------------------ painting

	private int heightOf(Viz v, int w)
	{
		String k = v.uid + "@" + w;
		Integer h = heights.get(k);
		if (h == null)
		{
			int m = 0;
			for (Trace.Frame f : frames)
			{
				for (Viz x : f.parts)
				{
					if (x.uid == v.uid)
					{
						m = Math.max(m, x.height(w));
					}
				}
			}
			h = Math.max(m, v.height(w));
			heights.put(k, h);
		}
		return h;
	}

	@Override
	protected void paintComponent(Graphics g0)
	{
		Graphics2D g = Theme.smooth(g0.create());
		int W = getWidth();
		int H = getHeight();
		g.setColor(Theme.BG);
		g.fillRect(0, 0, W, H);
		if (frames.isEmpty())
		{
			g.setFont(Theme.font(16, false));
			g.setColor(Theme.MUTED);
			int y = 60;
			for (String line : wrap(g.getFontMetrics(), message.isEmpty() ? "Nothing to show." : message, W - 80))
			{
				g.drawString(line, 40, y);
				y += 24;
			}
			g.dispose();
			return;
		}
		Trace.Frame f = frames.get(cur);
		Trace.Frame pf = frames.get(from);
		double t = t();
		// caption card
		Font cf = Theme.font(16, false);
		List<String> cap = wrap(g.getFontMetrics(cf), f.caption, W - 90);
		if (cap.size() > 4)
		{
			cap = cap.subList(0, 4);
		}
		int capH = 22 + cap.size() * 23;
		int area = H - capH - 34;
		// parts
		Map<Integer, Viz> before = new HashMap<>();
		for (Viz v : pf.parts)
		{
			before.put(v.uid, v);
		}
		int x0 = 24;
		int w = W - 48;
		List<List<Viz>> rows = new ArrayList<>();
		for (Viz v : f.parts)
		{
			if (v.beside && !rows.isEmpty())
			{
				rows.get(rows.size() - 1).add(v);
			}
			else
			{
				List<Viz> r = new ArrayList<>();
				r.add(v);
				rows.add(r);
			}
		}
		int gap = 18;
		int[] rowH = new int[rows.size()];
		int total = layout(rows, rowH, w, gap);
		double s = Math.max(0.45, Math.min(1.3, area / (double) total));
		int lw = w;
		if (s > 1)
		{
			// small scene: lay it out narrower and scale it up to fill the space
			lw = (int) (w / s);
			total = layout(rows, rowH, lw, gap);
			s = Math.max(0.45, Math.min(1.3, Math.min(area / (double) total, w / (double) lw)));
		}
		w = lw;
		Graphics2D gp = (Graphics2D) g.create();
		gp.translate(x0 + (W - 48 - w * s) / 2, 16 + Math.max(0, (area - total * s) / 2.5));
		gp.scale(s, s);
		int y = 0;
		for (int i = 0; i < rows.size(); i++)
		{
			List<Viz> r = rows.get(i);
			int pw = (w - (r.size() - 1) * gap) / r.size();
			int x = 0;
			for (Viz v : r)
			{
				Graphics2D gv = (Graphics2D) gp.create();
				Viz prev = from == cur ? null : before.get(v.uid);
				if (prev == null && from != cur)
				{
					Viz.alpha(gv, t);
				}
				v.paint(gv, x, y, pw, rowH[i], prev, from == cur ? 1 : t);
				gv.dispose();
				x += pw + gap;
			}
			y += rowH[i] + gap;
		}
		gp.dispose();
		// caption
		int cy = H - capH - 14;
		Viz.box(g, 20, cy, W - 40, capH, 16, Theme.CARD, null, 1);
		g.setColor(f.done ? Theme.GOOD : Theme.ACCENT);
		g.fillRoundRect(20, cy, 6, capH, 6, 6);
		int ly = cy + 27;
		for (String line : cap)
		{
			drawRich(g, line, 40, ly, cf);
			ly += 23;
		}
		if (asking != null)
		{
			paintAsk(g, W, H);
		}
		g.dispose();
	}

	private int layout(List<List<Viz>> rows, int[] rowH, int w, int gap)
	{
		int total = 0;
		for (int i = 0; i < rows.size(); i++)
		{
			List<Viz> r = rows.get(i);
			int pw = (w - (r.size() - 1) * gap) / r.size();
			rowH[i] = 0;
			for (Viz v : r)
			{
				rowH[i] = Math.max(rowH[i], heightOf(v, pw));
			}
			total += rowH[i] + (i > 0 ? gap : 0);
		}
		return Math.max(1, total);
	}

	/** Word wrap that ignores the backticks marking code spans (and keeps explicit line breaks). */
	static List<String> wrap(FontMetrics fm, String text, int width)
	{
		List<String> out = new ArrayList<>();
		for (String para : text.split("\n"))
		{
			StringBuilder line = new StringBuilder();
			for (String word : para.split(" "))
			{
				String t = line.length() == 0 ? word : line + " " + word;
				if (fm.stringWidth(t.replace("`", "")) > width && line.length() > 0)
				{
					out.add(line.toString());
					line = new StringBuilder(word);
				}
				else
				{
					line = new StringBuilder(t);
				}
			}
			out.add(line.toString());
		}
		// a code span cut by a line break is closed and re-opened
		boolean open = false;
		for (int i = 0; i < out.size(); i++)
		{
			String l = open ? "`" + out.get(i) : out.get(i);
			long ticks = l.chars().filter(ch -> ch == '`').count();
			open = ticks % 2 == 1;
			out.set(i, open ? l + "`" : l);
		}
		return out;
	}

	/** Text with `code` spans drawn in gold monospace. */
	static void drawRich(Graphics2D g, String line, int x, int y, Font f)
	{
		Font mono = Theme.mono(f.getSize() - 1);
		boolean code = false;
		int cx = x;
		for (String part : line.split("`", -1))
		{
			if (!part.isEmpty())
			{
				g.setFont(code ? mono : f);
				g.setColor(code ? Theme.GOLD : Theme.TEXT);
				g.drawString(part, cx, y);
				cx += g.getFontMetrics().stringWidth(part);
			}
			code = !code;
		}
	}

	private void paintAsk(Graphics2D g, int W, int H)
	{
		Composite old = g.getComposite();
		Viz.alpha(g, 0.72);
		g.setColor(new Color(6, 10, 18));
		g.fillRect(0, 0, W, H);
		g.setComposite(old);
		int cw = Math.min(620, W - 60);
		Font qf = Theme.font(18, true);
		Font of = Theme.font(15, false);
		List<String> q = wrap(g.getFontMetrics(qf), asking.question, cw - 48);
		List<List<String>> opts = new ArrayList<>();
		int optsH = 0;
		for (String o : asking.options)
		{
			List<String> l = wrap(g.getFontMetrics(of), o, cw - 100);
			opts.add(l);
			optsH += Math.max(42, 16 + l.size() * 20) + 8;
		}
		List<String> why = picked >= 0 && asking.why != null ? wrap(g.getFontMetrics(of), asking.why, cw - 48) : new ArrayList<>();
		int ch = 64 + q.size() * 25 + 14 + optsH + (picked >= 0 ? why.size() * 21 + 44 : 22);
		int cx = (W - cw) / 2;
		int cy = Math.max(10, (H - ch) / 2);
		Viz.box(g, cx, cy, cw, ch, 22, Theme.CARD, Theme.PURPLE, 2f);
		g.setFont(Theme.font(13, true));
		g.setColor(Theme.PURPLE);
		g.drawString("PREDICT THE NEXT STEP", cx + 24, cy + 32);
		g.setFont(qf);
		g.setColor(Theme.TEXT);
		int y = cy + 62;
		for (String l : q)
		{
			drawRich(g, l, cx + 24, y, qf);
			y += 25;
		}
		y += 4;
		optionBoxes.clear();
		for (int i = 0; i < opts.size(); i++)
		{
			List<String> l = opts.get(i);
			int oh = Math.max(42, 16 + l.size() * 20);
			Color bgc = Theme.CARD2;
			Color bc = Theme.LINE;
			if (picked >= 0)
			{
				if (i == asking.right)
				{
					bgc = Theme.mix(Theme.CARD2, Theme.GOOD, 0.35);
					bc = Theme.GOOD;
				}
				else if (i == picked)
				{
					bgc = Theme.mix(Theme.CARD2, Theme.BAD, 0.35);
					bc = Theme.BAD;
				}
			}
			Viz.box(g, cx + 24, y, cw - 48, oh, 12, bgc, bc, 1.6f);
			Viz.box(g, cx + 34, y + oh / 2.0 - 13, 26, 26, 8, Theme.BG, Theme.PURPLE, 1.2f);
			Viz.center(g, String.valueOf(i + 1), cx + 47, y + oh / 2.0, 13, false, Theme.TEXT, 24);
			int ty = y + oh / 2 - (l.size() - 1) * 10 + 5;
			for (String s : l)
			{
				drawRich(g, s, cx + 72, ty, of);
				ty += 20;
			}
			optionBoxes.add(new Rectangle(cx + 24, y, cw - 48, oh));
			y += oh + 8;
		}
		if (picked >= 0)
		{
			boolean right = picked == asking.right;
			g.setFont(Theme.font(15, true));
			g.setColor(right ? Theme.GOOD : Theme.BAD);
			g.drawString(right ? "Nice read!" : "Not quite.", cx + 24, y + 18);
			y += 26;
			for (String s : why)
			{
				drawRich(g, s, cx + 24, y + 12, of);
				y += 21;
			}
			g.setFont(Theme.font(13, true));
			g.setColor(Theme.MUTED);
			g.drawString("Enter or click to see it happen", cx + 24, y + 18);
		}
		else
		{
			g.setFont(Theme.font(12, false));
			g.setColor(Theme.MUTED);
			g.drawString("Press 1-" + opts.size() + " or click an answer", cx + 24, y + 10);
		}
	}
}
