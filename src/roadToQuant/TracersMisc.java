package roadToQuant;

import static roadToQuant.Tracers.c;
import static roadToQuant.Tracers.number;
import static roadToQuant.Tracers.yesNo;
import static roadToQuant.Viz.ALT;
import static roadToQuant.Viz.BAD;
import static roadToQuant.Viz.CUR;
import static roadToQuant.Viz.DIM;
import static roadToQuant.Viz.OK;
import static roadToQuant.Viz.SEEN;
import static roadToQuant.Viz.WIN;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.PriorityQueue;

import roadToQuant.Trace.Args;
import roadToQuant.Viz.ArrayViz;
import roadToQuant.Viz.GridViz;
import roadToQuant.Viz.StackViz;
import roadToQuant.Viz.TextViz;
import roadToQuant.Viz.TimelineViz;

/** Greedy, intervals, matrix, bit manipulation, backtracking and heap walkthroughs. */
final class TracersMisc {

	private TracersMisc()
	{
	}

	static void reg(Map<String, Tracer> m)
	{
		m.put("maximum-subarray", TracersMisc::maxSubarray);
		m.put("jump-game", TracersMisc::jumpGame);
		m.put("insert-interval", TracersMisc::insertInterval);
		m.put("merge-intervals", TracersMisc::mergeIntervals);
		m.put("non-overlapping-intervals", TracersMisc::nonOverlapping);
		m.put("meeting-rooms", TracersMisc::meetingRooms);
		m.put("meeting-rooms-ii", TracersMisc::meetingRooms2);
		m.put("rotate-image", TracersMisc::rotate);
		m.put("spiral-matrix", TracersMisc::spiral);
		m.put("set-matrix-zeroes", TracersMisc::setZeroes);
		m.put("number-of-1-bits", TracersMisc::oneBits);
		m.put("counting-bits", TracersMisc::countingBits);
		m.put("reverse-bits", TracersMisc::reverseBits);
		m.put("missing-number", TracersMisc::missingNumber);
		m.put("sum-of-two-integers", TracersMisc::sumBits);
		m.put("combination-sum", TracersMisc::combinationSum);
		m.put("word-search", TracersMisc::wordSearch);
		m.put("find-median-from-data-stream", TracersMisc::median);
	}

	// ------------------------------------------------------------------ greedy

	static Object maxSubarray(Trace t, Args a)
	{
		int[] nums = a.ints(0);
		ArrayViz arr = t.array("nums", nums);
		int cur = nums[0];
		int best = nums[0];
		int start = 0;
		int bestLo = 0;
		int bestHi = 0;
		TextViz bv = t.text("best", best);
		arr.range("run", 0, 0, WIN).range("best", 0, 0, OK).ptr("i", 0);
		t.var("cur", cur);
		t.step("int best = nums[0];", "`cur` = best sum of a run that ends right here. At each number: extend the run, or start over if the run so far is dragging us down.");
		for (int i = 1; i < nums.length; i++)
		{
			int x = nums[i];
			boolean restart = x > cur + x;
			arr.clear().ptr("i", i).color(i, CUR);
			t.ask("cur is " + c(cur) + " and the next number is " + c(x) + ". Extend the run or start over?", restart ? 1 : 0,
					restart ? "cur is negative, so it only drags " + x + " down." : "Adding " + x + " to " + cur + " gives " + (cur + x) + ", at least as good as starting over.", "Extend (cur + x)", "Start over (x)");
			cur = Math.max(x, cur + x);
			if (restart)
			{
				start = i;
			}
			arr.range("run", start, i, WIN);
			t.var("cur", cur);
			t.step("cur = Math.max(nums[i], cur + nums[i]);", restart ? "The old run summed to less than 0: start a new run at " + c(x) + "." : "Extend the run: cur = " + c(cur) + ".");
			if (cur > best)
			{
				best = cur;
				bestLo = start;
				bestHi = i;
				bv.set(best);
				arr.range("best", bestLo, bestHi, OK);
				t.var("best", best);
				t.step("best = Math.max(best, cur);", "New best: " + c(best) + ".");
			}
		}
		arr.clear().noPtr("i").noRange("run");
		t.step("return best;", "Largest run sum: " + c(best) + " (Kadane's algorithm). O(n), O(1) space.");
		return best;
	}

	static Object jumpGame(Trace t, Args a)
	{
		int[] nums = a.ints(0);
		ArrayViz arr = t.array("max jump from each spot", nums);
		int far = 0;
		arr.range("reachable", 0, 0, OK);
		t.var("farthest", 0);
		t.step("int farthest = 0;", "Walk left to right keeping `farthest`: the farthest index any spot so far can reach. If we ever stand past it, we're stuck.");
		for (int i = 0; i < nums.length; i++)
		{
			arr.clear().ptr("i", i).color(i, CUR);
			yesNo(t, "Can we reach index " + i + " (farthest so far is " + far + ")?", i <= far, i <= far ? i + " ≤ " + far + "." : i + " is past " + far + ".");
			if (i > far)
			{
				arr.color(i, BAD);
				t.step("return false;", "Index " + i + " is past the farthest reachable spot (" + far + "). Stuck: `false`.");
				return false;
			}
			int nf = Math.max(far, i + nums[i]);
			boolean grew = nf > far;
			far = nf;
			arr.range("reachable", 0, Math.min(far, nums.length - 1), OK);
			t.var("i", i);
			t.var("farthest", far);
			t.step("farthest = Math.max(farthest, i + nums[i]);", grew ? "From " + i + " we can jump up to " + nums[i] + ": farthest grows to " + far + "." : "From " + i + " we reach " + (i + nums[i]) + ", not farther than " + far + ".");
		}
		arr.clear().noPtr("i");
		t.step("return true;", "Every index was reachable, including the last: `true`. O(n), no backtracking needed.");
		return true;
	}

	// ------------------------------------------------------------------ intervals

	private static int[] range(int[][] iv, int[] extra)
	{
		int lo = Integer.MAX_VALUE;
		int hi = Integer.MIN_VALUE;
		for (int[] x : iv)
		{
			lo = Math.min(lo, x[0]);
			hi = Math.max(hi, x[1]);
		}
		if (extra != null)
		{
			lo = Math.min(lo, extra[0]);
			hi = Math.max(hi, extra[1]);
		}
		if (lo == Integer.MAX_VALUE)
		{
			return new int[] { 0, 10 };
		}
		return new int[] { lo, hi };
	}

	static Object insertInterval(Trace t, Args a)
	{
		int[][] iv = a.grid(0);
		int[] ni = a.ints(1);
		int[] r = range(iv, ni);
		TimelineViz tl = t.add(new TimelineViz("intervals (rows) and the new one (bottom)", r[0], r[1]));
		List<TimelineViz.Item> items = new ArrayList<>();
		for (int i = 0; i < iv.length; i++)
		{
			items.add(tl.add(iv[i][0], iv[i][1], i));
		}
		TimelineViz.Item nw = tl.add(ni[0], ni[1], iv.length);
		tl.color(nw, CUR);
		List<int[]> out = new ArrayList<>();
		TextViz ov = t.text("out", "[]");
		t.step("int e = newInterval[1];", "The intervals are sorted and don't overlap. Three phases: copy the ones entirely before the new interval, merge every one that overlaps it, copy the rest.");
		int s = ni[0];
		int e = ni[1];
		int i = 0;
		int n = iv.length;
		while (i < n && iv[i][1] < s)
		{
			tl.color(items.get(i), SEEN);
			out.add(iv[i]);
			ov.set(out);
			t.step("out.add(intervals[i++]);@1", c("[" + iv[i][0] + ", " + iv[i][1] + "]") + " ends before " + s + ": entirely before. Copy it.");
			i++;
		}
		while (i < n && iv[i][0] <= e)
		{
			s = Math.min(s, iv[i][0]);
			e = Math.max(e, iv[i][1]);
			tl.color(items.get(i), DIM);
			nw.lo = s;
			nw.hi = e;
			t.var("s", s);
			t.var("e", e);
			t.step("e = Math.max(e, intervals[i][1]);", c("[" + iv[i][0] + ", " + iv[i][1] + "]") + " overlaps: absorb it. The new interval grows to " + c("[" + s + ", " + e + "]") + ".");
			i++;
		}
		out.add(new int[] { s, e });
		tl.color(nw, OK);
		ov.set(out);
		t.step("out.add(new int[] { s, e });", "Add the merged interval " + c("[" + s + ", " + e + "]") + ".");
		while (i < n)
		{
			tl.color(items.get(i), SEEN);
			out.add(iv[i]);
			ov.set(out);
			t.step("out.add(intervals[i++]);@2", c("[" + iv[i][0] + ", " + iv[i][1] + "]") + " starts after: copy it.");
			i++;
		}
		t.step("return out.toArray(new int[0][]);", "Done in one pass: O(n).");
		return out.toArray(new int[0][]);
	}

	static Object mergeIntervals(Trace t, Args a)
	{
		int[][] iv = a.grid(0);
		int[] r = range(iv, null);
		TimelineViz tl = t.add(new TimelineViz("intervals", r[0], r[1]));
		List<TimelineViz.Item> items = new ArrayList<>();
		for (int i = 0; i < iv.length; i++)
		{
			items.add(tl.add(iv[i][0], iv[i][1], i));
		}
		TimelineViz mt = t.add(new TimelineViz("merged", r[0], r[1]));
		t.step("public int[][] merge(int[][] intervals)", "Overlapping intervals are only easy to spot when they're in order.");
		Integer[] order = new Integer[iv.length];
		for (int i = 0; i < order.length; i++)
		{
			order[i] = i;
		}
		Arrays.sort(order, (x, y) -> Integer.compare(iv[x][0], iv[y][0]));
		for (int k = 0; k < order.length; k++)
		{
			items.get(order[k]).row = k;
		}
		t.step("Arrays.sort(intervals, (a, b) -> Integer.compare(a[0], b[0]));", "Sort by start. Now each interval either overlaps the last merged one or starts a new one.");
		List<int[]> out = new ArrayList<>();
		TimelineViz.Item last = null;
		for (int k = 0; k < order.length; k++)
		{
			int[] x = iv[order[k]];
			TimelineViz.Item it = items.get(order[k]);
			tl.clear().color(it, CUR);
			if (!out.isEmpty())
			{
				int[] l = out.get(out.size() - 1);
				yesNo(t, c("[" + x[0] + ", " + x[1] + "]") + " vs the last merged " + c("[" + l[0] + ", " + l[1] + "]") + ". Do they overlap?", x[0] <= l[1],
						x[0] <= l[1] ? x[0] + " ≤ " + l[1] + ": it starts before the last one ends." : x[0] + " > " + l[1] + ": there's a gap.");
			}
			if (out.isEmpty() || x[0] > out.get(out.size() - 1)[1])
			{
				out.add(new int[] { x[0], x[1] });
				last = mt.add(x[0], x[1], out.size() - 1);
				mt.clear().color(last, CUR);
				t.step("out.add(new int[] { iv[0], iv[1] });", c("[" + x[0] + ", " + x[1] + "]") + " starts after the last merged interval ends: start a new one.");
			}
			else
			{
				int[] l = out.get(out.size() - 1);
				l[1] = Math.max(l[1], x[1]);
				last.hi = l[1];
				mt.clear().color(last, OK);
				t.step("last[1] = Math.max(last[1], iv[1]);", "Overlaps: stretch the last merged interval to end at " + l[1] + ".");
			}
		}
		tl.clear();
		mt.clear();
		t.step("return out.toArray(new int[0][]);", out.size() + " merged interval(s). Sorting dominates: O(n log n).");
		return out.toArray(new int[0][]);
	}

	static Object nonOverlapping(Trace t, Args a)
	{
		int[][] iv = a.grid(0);
		int[] r = range(iv, null);
		TimelineViz tl = t.add(new TimelineViz("intervals", r[0], r[1]));
		List<TimelineViz.Item> items = new ArrayList<>();
		for (int i = 0; i < iv.length; i++)
		{
			items.add(tl.add(iv[i][0], iv[i][1], i));
		}
		t.step("public int eraseOverlapIntervals", "Keep as many intervals as possible. Greedy: always keep the one that ends first, since it leaves the most room for the rest.");
		Integer[] order = new Integer[iv.length];
		for (int i = 0; i < order.length; i++)
		{
			order[i] = i;
		}
		Arrays.sort(order, (x, y) -> Integer.compare(iv[x][1], iv[y][1]));
		for (int k = 0; k < order.length; k++)
		{
			items.get(order[k]).row = k;
		}
		t.step("Arrays.sort(intervals, (a, b) -> Integer.compare(a[1], b[1]));", "Sort by END time.");
		int removed = 0;
		int lastEnd = iv[order[0]][1];
		tl.color(items.get(order[0]), OK).marker(lastEnd, "last kept ends");
		TextViz rv = t.text("removed", 0);
		t.var("lastEnd", lastEnd);
		t.step("int lastEnd = intervals[0][1];", "Keep the first (it ends soonest).");
		for (int k = 1; k < order.length; k++)
		{
			int[] x = iv[order[k]];
			TimelineViz.Item it = items.get(order[k]);
			tl.color(it, CUR);
			boolean overlap = x[0] < lastEnd;
			t.ask(c("[" + x[0] + ", " + x[1] + "]") + " with the last kept one ending at " + lastEnd + ". Keep it or remove it?", overlap ? 1 : 0,
					overlap ? "It starts at " + x[0] + ", before " + lastEnd + ": it overlaps, and it ends later, so it's the one to drop." : "It starts at " + x[0] + ", at or after " + lastEnd + ": no overlap.", "Keep it", "Remove it");
			if (overlap)
			{
				removed++;
				rv.set(removed);
				tl.color(it, BAD);
				t.var("removed", removed);
				t.step("removed++;", "Overlaps the kept one: remove it (the kept one ends sooner).");
			}
			else
			{
				lastEnd = x[1];
				tl.color(it, OK).marker(lastEnd, "last kept ends");
				t.var("lastEnd", lastEnd);
				t.step("lastEnd = intervals[i][1];", "No overlap: keep it. lastEnd = " + lastEnd + ".");
			}
		}
		t.step("return removed;", "Removed " + c(removed) + ". O(n log n) for the sort.");
		return removed;
	}

	static Object meetingRooms(Trace t, Args a)
	{
		int[][] iv = a.grid(0);
		int[] r = range(iv, null);
		TimelineViz tl = t.add(new TimelineViz("meetings", r[0], r[1]));
		List<TimelineViz.Item> items = new ArrayList<>();
		for (int i = 0; i < iv.length; i++)
		{
			items.add(tl.add(iv[i][0], iv[i][1], i));
		}
		Integer[] order = new Integer[iv.length];
		for (int i = 0; i < order.length; i++)
		{
			order[i] = i;
		}
		Arrays.sort(order, (x, y) -> Integer.compare(iv[x][0], iv[y][0]));
		for (int k = 0; k < order.length; k++)
		{
			items.get(order[k]).row = k;
		}
		t.step("Arrays.sort(intervals, (a, b) -> Integer.compare(a[0], b[0]));", "Sort by start time. Then only neighbors can clash.");
		for (int k = 1; k < order.length; k++)
		{
			int[] p = iv[order[k - 1]];
			int[] x = iv[order[k]];
			tl.clear().color(items.get(order[k - 1]), SEEN).color(items.get(order[k]), CUR).marker(p[1], "previous ends");
			yesNo(t, "Does " + c("[" + x[0] + ", " + x[1] + "]") + " start before the previous meeting ends at " + p[1] + "?", x[0] < p[1], x[0] < p[1] ? x[0] + " < " + p[1] + "." : x[0] + " ≥ " + p[1] + ".");
			if (x[0] < p[1])
			{
				tl.color(items.get(order[k]), BAD).color(items.get(order[k - 1]), BAD);
				t.step("return false;", "It starts at " + x[0] + ", before " + p[1] + ": the two meetings clash. `false`.");
				return false;
			}
			t.step("if (intervals[i][0] < intervals[i - 1][1])", "Starts at " + x[0] + ", after the previous one ends: fine.");
		}
		tl.clear().marker(null, "");
		t.step("return true;", "No clashes: one person can attend them all. O(n log n).");
		return true;
	}

	static Object meetingRooms2(Trace t, Args a)
	{
		int[][] iv = a.grid(0);
		int n = iv.length;
		int[] r = range(iv, null);
		TimelineViz tl = t.add(new TimelineViz("meetings", r[0], r[1]));
		for (int i = 0; i < n; i++)
		{
			tl.add(iv[i][0], iv[i][1], i);
		}
		int[] starts = new int[n];
		int[] ends = new int[n];
		for (int i = 0; i < n; i++)
		{
			starts[i] = iv[i][0];
			ends[i] = iv[i][1];
		}
		Arrays.sort(starts);
		Arrays.sort(ends);
		ArrayViz sv = t.array("starts (sorted)", starts);
		ArrayViz ev = t.array("ends (sorted)", ends);
		int rooms = 0;
		int e = 0;
		TextViz rv = t.text("rooms", 0);
		t.step("Arrays.sort(ends);", "Only the order of events matters, not which meeting is which. Sort starts and ends separately and sweep through the starts.");
		for (int k = 0; k < n; k++)
		{
			int s = starts[k];
			sv.clear().ptr("s", k).color(k, CUR);
			ev.clear().ptr("e", e).color(e, ALT);
			tl.marker(s, "now");
			boolean reuse = s >= ends[e];
			t.ask("A meeting starts at " + s + ". The earliest unfinished meeting ends at " + ends[e] + ". Reuse a room or open a new one?", reuse ? 0 : 1,
					reuse ? s + " ≥ " + ends[e] + ": that meeting is over, so its room is free." : s + " < " + ends[e] + ": every room is still busy.", "Reuse a room", "Open a new room");
			if (reuse)
			{
				e++;
				ev.color(e - 1, DIM).ptr("e", Math.min(e, n - 1));
				t.step("e++;", "A meeting ended by " + s + ": reuse its room. Rooms stay " + rooms + ".");
			}
			else
			{
				rooms++;
				rv.set(rooms);
				t.var("rooms", rooms);
				t.step("rooms++;", "Everyone is busy at " + s + ": open room #" + rooms + ".");
			}
		}
		tl.marker(null, "");
		sv.clear().noPtr("s");
		ev.clear().noPtr("e");
		t.step("return rooms;", "Rooms needed: " + c(rooms) + ". O(n log n) for the sorts.");
		return rooms;
	}

	// ------------------------------------------------------------------ matrix

	static Object rotate(Trace t, Args a)
	{
		int[][] m = a.grid(0);
		int n = m.length;
		GridViz g = t.grid("matrix", m);
		t.step("int n = matrix.length;", "Rotating 90° clockwise = transpose (flip across the diagonal) then reverse each row. Both are in place.");
		for (int i = 0; i < n; i++)
		{
			g.color(i, i, DIM);
		}
		for (int i = 0; i < n; i++)
		{
			for (int j = i + 1; j < n; j++)
			{
				int tmp = m[i][j];
				m[i][j] = m[j][i];
				m[j][i] = tmp;
				g.set(i, j, m[i][j]).set(j, i, m[j][i]).color(i, j, CUR).color(j, i, CUR);
				t.step("matrix[j][i] = t;", "Transpose: swap (" + i + ", " + j + ") with (" + j + ", " + i + ").");
				g.color(i, j, SEEN).color(j, i, SEEN);
			}
		}
		g.clear();
		t.step("for (int[] row : matrix)", "Transposed: rows became columns. Now reverse each row.");
		for (int i = 0; i < n; i++)
		{
			int[] row = m[i];
			for (int x = 0, y = n - 1; x < y; x++, y--)
			{
				int tmp = row[x];
				row[x] = row[y];
				row[y] = tmp;
				g.set(i, x, row[x]).set(i, y, row[y]).color(i, x, CUR).color(i, y, CUR);
				t.step("row[b] = t;", "Row " + i + ": swap columns " + x + " and " + y + ".");
				g.color(i, x, OK).color(i, y, OK);
			}
			for (int x = 0; x < n; x++)
			{
				g.color(i, x, OK);
			}
		}
		t.step("public void rotate(int[][] matrix)", "Rotated 90° clockwise. O(n²) time, O(1) extra space.");
		return m;
	}

	static Object spiral(Trace t, Args a)
	{
		int[][] m = a.grid(0);
		GridViz g = t.grid("matrix", m);
		List<Integer> out = new ArrayList<>();
		StackViz ov = t.row("out");
		int top = 0;
		int bottom = m.length - 1;
		int left = 0;
		int right = m[0].length - 1;
		t.var("top", top);
		t.var("bottom", bottom);
		t.var("left", left);
		t.var("right", right);
		t.step("int right = matrix[0].length - 1;", "Peel the matrix like an onion: walk the top row, right column, bottom row, left column, then shrink the borders inward.");
		while (top <= bottom && left <= right)
		{
			for (int c = left; c <= right; c++)
			{
				take(t, g, ov, out, m, top, c, "out.add(matrix[top][c]);", "Top row, left to right.");
			}
			top++;
			t.var("top", top);
			for (int r = top; r <= bottom; r++)
			{
				take(t, g, ov, out, m, r, right, "out.add(matrix[r][right]);", "Right column, downward.");
			}
			right--;
			t.var("right", right);
			if (top <= bottom)
			{
				for (int c = right; c >= left; c--)
				{
					take(t, g, ov, out, m, bottom, c, "out.add(matrix[bottom][c]);", "Bottom row, right to left.");
				}
				bottom--;
				t.var("bottom", bottom);
			}
			if (left <= right)
			{
				for (int r = bottom; r >= top; r--)
				{
					take(t, g, ov, out, m, r, left, "out.add(matrix[r][left]);", "Left column, upward.");
				}
				left++;
				t.var("left", left);
			}
		}
		g.noMark("at");
		t.step("return out;", "Spiral order: " + c(out) + ". Each cell once: O(m × n).");
		return out;
	}

	private static void take(Trace t, GridViz g, StackViz ov, List<Integer> out, int[][] m, int r, int c, String marker, String caption)
	{
		out.add(m[r][c]);
		ov.clear().push(m[r][c]).color(ov.size() - 1, CUR);
		g.color(r, c, OK).mark("at", r, c, CUR);
		t.step(marker, caption + " Take " + c(m[r][c]) + ".");
		g.color(r, c, DIM);
	}

	static Object setZeroes(Trace t, Args a)
	{
		int[][] m = a.grid(0);
		int rows = m.length;
		int cols = m[0].length;
		GridViz g = t.grid("matrix", m);
		boolean[] zr = new boolean[rows];
		boolean[] zc = new boolean[cols];
		String[] rs = new String[rows];
		String[] cs = new String[cols];
		Arrays.fill(rs, "F");
		Arrays.fill(cs, "F");
		ArrayViz rv = t.array("zeroRow", rs);
		ArrayViz cv = t.beside(new ArrayViz("zeroCol", cs));
		t.step("boolean[] zeroCol = new boolean[n];", "Zeroing as we go would create fake zeros. First just record which rows and columns hold an ORIGINAL zero.");
		for (int r = 0; r < rows; r++)
		{
			for (int c = 0; c < cols; c++)
			{
				if (m[r][c] == 0)
				{
					zr[r] = true;
					zc[c] = true;
					g.color(r, c, BAD);
					rv.set(r, "T").color(r, BAD);
					cv.set(c, "T").color(c, BAD);
					t.step("zeroCol[c] = true;", "Original zero at (" + r + ", " + c + "): mark row " + r + " and column " + c + ".");
				}
			}
		}
		for (int r = 0; r < rows; r++)
		{
			boolean any = false;
			for (int c = 0; c < cols; c++)
			{
				if (zr[r] || zc[c])
				{
					if (m[r][c] != 0)
					{
						any = true;
					}
					m[r][c] = 0;
					g.set(r, c, 0).color(r, c, DIM);
				}
			}
			if (any)
			{
				t.step("matrix[r][c] = 0;", "Row " + r + ": zero every cell whose row or column is marked.");
			}
		}
		t.step("public void setZeroes(int[][] matrix)", "Done. O(m × n) time, O(m + n) space for the marks.");
		return m;
	}

	// ------------------------------------------------------------------ bits

	private static ArrayViz bits(Trace t, String name, int v, int width)
	{
		String[] cells = new String[width];
		String[] heads = new String[width];
		for (int i = 0; i < width; i++)
		{
			int b = width - 1 - i;
			cells[i] = String.valueOf((v >>> b) & 1);
			heads[i] = String.valueOf(b);
		}
		ArrayViz av = t.array(name, cells);
		av.heads = heads;
		av.maxCell = 40;
		colorBits(av);
		return av;
	}

	private static void setBits(ArrayViz av, int v)
	{
		int width = av.size();
		for (int i = 0; i < width; i++)
		{
			av.set(i, (v >>> (width - 1 - i)) & 1);
		}
		colorBits(av);
	}

	private static void colorBits(ArrayViz av)
	{
		for (int i = 0; i < av.size(); i++)
		{
			av.color(i, "1".equals(av.cells[i]) ? SEEN : null);
		}
	}

	private static int width(int... vs)
	{
		int w = 8;
		for (int v : vs)
		{
			if (v < 0)
			{
				return 32;
			}
			w = Math.max(w, 32 - Integer.numberOfLeadingZeros(v));
		}
		return Math.min(32, (w + 3) / 4 * 4);
	}

	static Object oneBits(Trace t, Args a)
	{
		int n = (int) a.lng(0);
		int w = width(n);
		ArrayViz bv = bits(t, "n in binary", n, w);
		int count = 0;
		TextViz cv = t.text("count", 0);
		t.step("int count = 0;", "`n & (n - 1)` clears exactly the lowest 1 bit. Count how many times we can do that before n is 0.");
		while (n != 0)
		{
			int low = Integer.numberOfTrailingZeros(n);
			bv.clear();
			colorBits(bv);
			bv.color(w - 1 - low, CUR);
			int after = Bits.clearLow(n);
			number(t, "n has " + Integer.bitCount(n) + " one-bits now. After n & (n - 1), how many remain?", Integer.bitCount(after), "It removes exactly one: the lowest.", Integer.bitCount(n), Math.max(0, Integer.bitCount(after) - 1) == Integer.bitCount(after) ? Integer.bitCount(n) + 1 : Math.max(0, Integer.bitCount(after) - 1));
			t.step("n &= n - 1;", "The lowest 1 is at bit " + low + ". n - 1 flips it to 0 and turns the 0s below it into 1s, so AND-ing wipes exactly that bit.");
			n = after;
			count++;
			setBits(bv, n);
			cv.set(count);
			t.var("count", count);
			t.step("count++;", "One bit cleared. Count: " + count + ".");
		}
		t.step("return count;", "Number of 1 bits: " + c(count) + ". The loop runs once per 1 bit.");
		return count;
	}

	private static final class Bits {
		static int clearLow(int n)
		{
			return n & (n - 1);
		}
	}

	static Object countingBits(Trace t, Args a)
	{
		int n = a.num(0);
		int[] ans = new int[n + 1];
		String[] cells = new String[n + 1];
		Arrays.fill(cells, "");
		cells[0] = "0";
		ArrayViz av = t.array("ans[i] = number of 1 bits in i", cells);
		TextViz bin = t.text("i in binary", "");
		t.step("int[] ans = new int[n + 1];", "i >> 1 is i with its last bit chopped off, and we already know its count. Add back the last bit (i & 1).");
		for (int i = 1; i <= n; i++)
		{
			av.clear().noArcs().ptr("i", i).color(i, CUR).color(i >> 1, SEEN).arc(i >> 1, i);
			bin.set(Integer.toBinaryString(i) + "  =  " + (i >> 1 == 0 ? "0" : Integer.toBinaryString(i >> 1)) + " + last bit " + (i & 1));
			if (i == 3 || i == 6 || i == n && n > 6)
			{
				number(t, "ans[" + i + "] = ans[" + (i >> 1) + "] + (" + i + " & 1) = ?", ans[i >> 1] + (i & 1), ans[i >> 1] + " + " + (i & 1) + ".", ans[i >> 1], ans[i >> 1] + 2);
			}
			ans[i] = ans[i >> 1] + (i & 1);
			av.set(i, ans[i]);
			t.step("ans[i] = ans[i >> 1] + (i & 1);", "ans[" + i + "] = ans[" + (i >> 1) + "] (" + ans[i >> 1] + ") + " + (i & 1) + " = " + ans[i] + ".");
		}
		av.clear().noArcs().noPtr("i");
		bin.set("");
		t.step("return ans;", "Each answer reuses a smaller one: O(n).");
		return ans;
	}

	static Object reverseBits(Trace t, Args a)
	{
		int n = (int) a.lng(0);
		ArrayViz nv = bits(t, "n", n, 32);
		int result = 0;
		ArrayViz rv = bits(t, "result", 0, 32);
		t.step("int result = 0;", "32 times: shift result left to make room, copy n's lowest bit into it, then shift n right. The first bit taken ends up highest.");
		for (int i = 0; i < 32; i++)
		{
			int bit = n & 1;
			result = (result << 1) | bit;
			setBits(rv, result);
			rv.color(31, CUR);
			nv.clear();
			colorBits(nv);
			nv.color(31, CUR);
			t.var("i", i);
			t.step("result = (result << 1) | (n & 1);", "Bit " + i + ": n's lowest bit is " + bit + ". Shift result left and drop it in at the bottom.");
			n >>>= 1;
			setBits(nv, n);
		}
		t.step("return result;", "Reversed: " + c(result) + ". Always 32 steps: O(1).");
		return result;
	}

	static Object missingNumber(Trace t, Args a)
	{
		int[] nums = a.ints(0);
		int n = nums.length;
		int[] idx = new int[n + 1];
		for (int i = 0; i <= n; i++)
		{
			idx[i] = i;
		}
		ArrayViz iv = t.array("every number 0..n", idx);
		ArrayViz nvz = t.array("nums", nums);
		int x = n;
		TextViz xv = t.text("x", x);
		Map<Integer, int[]> open = new HashMap<>();
		open.put(n, new int[] { 0, n });
		iv.color(n, CUR);
		t.step("int x = nums.length;", "XOR every number 0..n and every value in nums. Anything that appears twice cancels (v ^ v = 0), so only the missing number survives.");
		for (int i = 0; i < n; i++)
		{
			x ^= i ^ nums[i];
			int[][] adds = { { 0, i }, { 1, i } };
			for (int[] ad : adds)
			{
				int val = ad[0] == 0 ? i : nums[i];
				int[] prev = open.remove(val);
				if (prev != null)
				{
					(prev[0] == 0 ? iv : nvz).color(prev[1], DIM);
					(ad[0] == 0 ? iv : nvz).color(ad[1], DIM);
				}
				else
				{
					open.put(val, new int[] { ad[0], ad[1] });
					(ad[0] == 0 ? iv : nvz).color(ad[1], CUR);
				}
			}
			xv.set(x);
			t.var("x", x);
			t.step("x ^= i ^ nums[i];", "XOR in index " + i + " and value " + nums[i] + ". Pairs that met cancel out (gray).");
		}
		for (int i = 0; i <= n; i++)
		{
			if (i == x)
			{
				iv.color(i, OK);
			}
		}
		t.step("return x;", "Only " + c(x) + " never got a partner: it's missing. O(n) time, O(1) space.");
		return x;
	}

	static Object sumBits(Trace t, Args a)
	{
		int x = a.num(0);
		int y = a.num(1);
		int w = width(x, y, x + y);
		ArrayViz av = bits(t, "a", x, w);
		ArrayViz bv = bits(t, "b", y, w);
		ArrayViz cv = bits(t, "carry = (a & b) << 1", 0, w);
		t.step("public int getSum(int a, int b)", "Adding in binary: XOR adds each column ignoring carries; AND finds the columns that carry, shifted one left. Repeat until nothing carries.");
		int rounds = 0;
		while (y != 0)
		{
			int carry = (x & y) << 1;
			setBits(cv, carry);
			for (int i = 0; i < w; i++)
			{
				if ("1".equals(cv.cells[i]))
				{
					cv.color(i, CUR);
				}
			}
			t.step("int carry = (a & b) << 1;", "Columns where a and b are both 1 carry into the next column: carry = " + c(carry) + ".");
			x = x ^ y;
			setBits(av, x);
			t.var("a", x);
			t.step("a = a ^ b;", "a = a XOR b: the sum without carries = " + c(x) + ".");
			y = carry;
			setBits(bv, y);
			t.var("b", y);
			rounds++;
			t.step("b = carry;", y == 0 ? "No carries left." : "Now add the carry the same way (round " + (rounds + 1) + ").");
		}
		t.step("return a;", "Sum: " + c(x) + ", with no + or -. At most 32 rounds.");
		return x;
	}

	// ------------------------------------------------------------------ backtracking

	static Object combinationSum(Trace t, Args a)
	{
		int[] cand = a.ints(0);
		int target = a.num(1);
		int[] sorted = cand.clone();
		Arrays.sort(sorted);
		ArrayViz cv = t.array("candidates (sorted)", sorted);
		StackViz path = t.row("path");
		StackViz found = t.row("found");
		List<List<Integer>> out = new ArrayList<>();
		t.step("Arrays.sort(candidates);", "Build combinations one choice at a time. Each call picks the next number (the same one again is allowed), and backs up when the remainder hits 0 or can't be met.");
		bt(t, cv, path, found, sorted, 0, target, new ArrayList<>(), out);
		path.reset();
		cv.clear().noPtr("i");
		t.step("return out;", out.size() + " combination(s). Sorting lets each loop stop as soon as a number is too big.");
		return out;
	}

	private static void bt(Trace t, ArrayViz cv, StackViz path, StackViz found, int[] c, int start, int rem, List<Integer> p, List<List<Integer>> out)
	{
		if (rem == 0)
		{
			out.add(new ArrayList<>(p));
			found.push(new ArrayList<>(p)).color(found.size() - 1, OK);
			t.leaf("rem 0", "✓");
			t.step("out.add(new ArrayList<>(path));", "Remainder is 0: " + c(p) + " works. Save a copy.");
			found.clear();
			return;
		}
		t.call("rem " + rem);
		for (int i = start; i < c.length && c[i] <= rem; i++)
		{
			p.add(c[i]);
			path.push(c[i]).color(path.size() - 1, CUR);
			cv.clear().ptr("i", i).color(i, CUR);
			t.var("remaining", rem - c[i]);
			t.step("path.add(c[i]);", "Choose " + c(c[i]) + ": remaining " + rem + " - " + c[i] + " = " + (rem - c[i]) + ".");
			path.color(path.size() - 1, null);
			bt(t, cv, path, found, c, i, rem - c[i], p, out);
			p.remove(p.size() - 1);
			path.pop();
			t.step("path.remove(path.size() - 1);", "Undo " + c(c[i]) + " and try the next choice.");
		}
		if (start < c.length && c[start] > rem)
		{
			t.prune("too big");
		}
		t.ret(null);
	}

	static Object wordSearch(Trace t, Args a)
	{
		char[][] b = a.chars(0);
		String word = a.str(1);
		GridViz g = t.grid("board", b);
		ArrayViz wv = t.chars("word", word);
		t.stackOnly();
		t.step("public boolean exist(char[][] board, String word)", "Try every cell as the first letter. From there, step to a neighbor that matches the next letter, never reusing a cell on the same path, and back up at dead ends.");
		for (int r = 0; r < b.length; r++)
		{
			for (int c = 0; c < b[0].length; c++)
			{
				if (word.isEmpty() || b[r][c] == word.charAt(0))
				{
					if (dfs(t, g, wv, b, word, r, c, 0))
					{
						t.step("return true;@1", "Found " + c(word) + " on the board: `true`.");
						return true;
					}
				}
			}
		}
		g.noMark("at");
		t.step("return false;@1", c(word) + " isn't on the board: `false`.");
		return false;
	}

	private static boolean dfs(Trace t, GridViz g, ArrayViz wv, char[][] b, String word, int r, int c, int i)
	{
		if (i == word.length())
		{
			t.step("return true;@2", "Every letter matched.");
			return true;
		}
		if (r < 0 || c < 0 || r >= b.length || c >= b[0].length || b[r][c] != word.charAt(i))
		{
			return false;
		}
		t.call("dfs(" + r + "," + c + ", " + i + ")");
		char saved = b[r][c];
		b[r][c] = '#';
		g.color(r, c, CUR).mark("at", r, c, CUR);
		wv.clear().colors(0, i - 1, OK).color(i, CUR).ptr("i", i);
		t.step("b[r][c] = '#';", "(" + r + ", " + c + ") is " + c(saved) + ", letter " + (i + 1) + " of " + c(word) + ". Mark it used and look for " + (i + 1 < word.length() ? c(word.charAt(i + 1)) : "nothing more") + " next door.");
		g.color(r, c, ALT);
		boolean found = dfs(t, g, wv, b, word, r + 1, c, i + 1) || dfs(t, g, wv, b, word, r - 1, c, i + 1) || dfs(t, g, wv, b, word, r, c + 1, i + 1)
				|| dfs(t, g, wv, b, word, r, c - 1, i + 1);
		b[r][c] = saved;
		if (!found)
		{
			g.color(r, c, null).noMark("at");
			wv.clear().colors(0, i - 1, OK).ptr("i", i);
			t.step("b[r][c] = saved;", "Dead end from (" + r + ", " + c + "): free the cell and back up.");
		}
		else
		{
			g.color(r, c, OK);
		}
		t.ret(found);
		return found;
	}

	// ------------------------------------------------------------------ median

	static Object median(Trace t, Args a)
	{
		String[] ops = a.strs(0);
		List<?> args = a.list(1);
		PriorityQueue<Integer> low = new PriorityQueue<>(Collections.reverseOrder());
		PriorityQueue<Integer> high = new PriorityQueue<>();
		StackViz lv = t.row("low half  (max-heap: biggest first)");
		StackViz hv = t.row("high half  (min-heap: smallest first)");
		TextViz call = t.text("call", "");
		List<Object> out = new ArrayList<>();
		int[] ids = { 0 };
		Map<Integer, List<Integer>> idOf = new HashMap<>();
		for (int i = 0; i < ops.length; i++)
		{
			List<?> as = (List<?>) args.get(i);
			String op = ops[i];
			if (op.equals("MedianFinder"))
			{
				out.add(null);
				call.set("MedianFinder()");
				t.step("public MedianFinder()", "Keep two heaps: the smaller half (top = its biggest) and the larger half (top = its smallest). The median sits at the tops.");
				continue;
			}
			if (op.equals("addNum"))
			{
				int num = ((Number) as.get(0)).intValue();
				call.set("addNum(" + num + ")");
				low.offer(num);
				show(lv, low, true, idOf, ids);
				t.step("low.offer(num);", "Put " + c(num) + " in the low half first.");
				int moved = low.poll();
				high.offer(moved);
				show(lv, low, true, idOf, ids);
				show(hv, high, false, idOf, ids);
				t.step("high.offer(low.poll());", "Move the low half's biggest (" + c(moved) + ") up, so every low value ≤ every high value.");
				if (high.size() > low.size())
				{
					int back = high.poll();
					low.offer(back);
					show(lv, low, true, idOf, ids);
					show(hv, high, false, idOf, ids);
					t.step("low.offer(high.poll());", "High got bigger than low: move its smallest (" + c(back) + ") back down. Low keeps the extra one.");
				}
				out.add(null);
				continue;
			}
			call.set("findMedian()");
			double med = low.size() > high.size() ? low.peek() : (low.peek() + high.peek()) / 2.0;
			lv.clear().color(0, OK);
			if (low.size() == high.size())
			{
				hv.clear().color(0, OK);
			}
			t.ask("Low has " + low.size() + ", high has " + high.size() + ". The median is...", low.size() > high.size() ? 0 : 1, low.size() > high.size() ? "Odd count: low's top is the middle." : "Even count: average the two tops.",
					"low's top: " + low.peek(), "the average of both tops");
			t.step(low.size() > high.size() ? "return low.peek();" : "return (low.peek() + high.peek()) / 2.0;",
					low.size() > high.size() ? "Odd count: the median is low's top, " + c(low.peek()) + "." : "Even count: (" + low.peek() + " + " + high.peek() + ") / 2 = " + c(med) + ".");
			lv.clear();
			hv.clear();
			out.add(med);
		}
		call.set("");
		t.step("public double findMedian()", "addNum is O(log n), findMedian is O(1).");
		return out;
	}

	private static void show(StackViz v, PriorityQueue<Integer> pq, boolean desc, Map<Integer, List<Integer>> idOf, int[] ids)
	{
		List<Integer> vals = new ArrayList<>(pq);
		vals.sort(desc ? Collections.reverseOrder() : null);
		v.reset();
		Map<Integer, Integer> used = new HashMap<>();
		for (int x : vals)
		{
			List<Integer> l = idOf.computeIfAbsent(x, k -> new ArrayList<>());
			int k = used.merge(x, 1, Integer::sum) - 1;
			while (l.size() <= k)
			{
				l.add(++ids[0]);
			}
			v.key(l.get(k), x);
		}
		if (!vals.isEmpty())
		{
			v.color(0, CUR);
		}
	}
}
