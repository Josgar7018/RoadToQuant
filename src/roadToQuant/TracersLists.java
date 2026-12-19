package roadToQuant;

import static roadToQuant.Tracers.c;
import static roadToQuant.Tracers.yesNo;
import static roadToQuant.Viz.ALT;
import static roadToQuant.Viz.BAD;
import static roadToQuant.Viz.CUR;
import static roadToQuant.Viz.DIM;
import static roadToQuant.Viz.OK;
import static roadToQuant.Viz.SEEN;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import roadToQuant.Trace.Args;
import roadToQuant.Viz.LNode;
import roadToQuant.Viz.ListViz;
import roadToQuant.Viz.StackViz;

/** Linked list walkthroughs. */
final class TracersLists {

	private TracersLists()
	{
	}

	static void reg(Map<String, Tracer> m)
	{
		m.put("reverse-linked-list", TracersLists::reverse);
		m.put("merge-two-sorted-lists", TracersLists::mergeTwo);
		m.put("linked-list-cycle", TracersLists::cycle);
		m.put("reorder-list", TracersLists::reorder);
		m.put("remove-nth-node-from-end-of-list", TracersLists::removeNth);
		m.put("merge-k-sorted-lists", TracersLists::mergeK);
	}

	static int[] values(LNode head)
	{
		List<Integer> out = new ArrayList<>();
		int guard = 0;
		for (LNode n = head; n != null && guard < 100_000; n = n.next, guard++)
		{
			out.add(n.val);
		}
		int[] a = new int[out.size()];
		for (int i = 0; i < a.length; i++)
		{
			a[i] = out.get(i);
		}
		return a;
	}

	private static String v(LNode n)
	{
		return n == null ? "null" : "node(" + n.val + ")";
	}

	static Object reverse(Trace t, Args a)
	{
		int[] vals = a.ints(0);
		ListViz l = t.list("list");
		LNode head = l.chain(vals, 0);
		l.nullCol = -1;
		LNode prev = null;
		LNode curr = head;
		l.ptr("prev", prev).ptr("curr", curr);
		t.step("ListNode curr = head;", "Walk the list once and flip each arrow to point backward. `prev` is the part already reversed (empty so far).");
		while (curr != null)
		{
			LNode next = curr.next;
			l.clear().color(curr, CUR);
			if (next != null)
			{
				l.ptr("next", next);
			}
			else
			{
				l.noPtr("next");
			}
			t.var("curr", curr);
			t.var("next", next);
			t.step("ListNode next = curr.next;", "Save `next` first: once the arrow flips, we'd lose the rest of the list.");
			t.ask("Where will " + v(curr) + "'s arrow point after the flip?", prev == null ? 0 : 1, "It points back to `prev`, which is " + v(prev) + ".",
					prev == null ? "null" : "node(" + (next == null ? curr.val : next.val) + ")", prev == null ? "node(" + (next == null ? curr.val : next.val) + ")" : v(prev));
			curr.next = prev;
			l.color(curr, OK);
			t.step("curr.next = prev;", "Flip: " + v(curr) + " now points back to " + v(prev) + ".");
			prev = curr;
			l.ptr("prev", prev);
			t.var("prev", prev);
			t.step("prev = curr;", "`prev` moves up: everything up to " + v(prev) + " is reversed.");
			curr = next;
			if (curr != null)
			{
				l.ptr("curr", curr);
			}
			else
			{
				l.noPtr("curr");
			}
			t.var("curr", curr);
			t.step("curr = next;", curr == null ? "`curr` is null: we're past the end." : "`curr` moves to " + v(curr) + ".");
		}
		l.clear().noPtr("next").noPtr("curr").ptr("new head", prev);
		l.noPtr("prev");
		t.step("return prev;", "The old tail " + v(prev) + " is the new head. O(n) time, O(1) space.");
		return values(prev);
	}

	static Object mergeTwo(Trace t, Args a)
	{
		ListViz l = t.list("list1 (top), list2 (middle), merged (bottom)");
		LNode l1 = l.chain(a.ints(0), 0);
		LNode l2 = l.chain(a.ints(1), 1);
		LNode dummy = l.node(0, -1, 2);
		l.color(dummy, DIM);
		l.nullCol = -1;
		l.nullRow = 0;
		l.showNull = false;
		LNode tail = dummy;
		l.ptr("list1", l1).ptr("list2", l2).ptr("tail", tail);
		t.step("ListNode tail = dummy;", "A dummy node sits in front of the result so we never special-case the first node. `tail` is the end of the merged list.");
		int col = 0;
		while (l1 != null && l2 != null)
		{
			l.clear().color(dummy, DIM).color(l1, CUR).color(l2, CUR);
			for (LNode n = dummy.next; n != null && n != l1 && n != l2; n = n.next)
			{
				l.color(n, OK);
			}
			boolean first = l1.val <= l2.val;
			t.ask("Compare " + c(l1.val) + " (list1) and " + c(l2.val) + " (list2). Which goes next?", first ? 0 : 1,
					first ? c(l1.val) + " ≤ " + c(l2.val) + ", so list1's node is next (ties take list1)." : c(l2.val) + " is smaller.", "list1's " + l1.val, "list2's " + l2.val);
			t.step("if (list1.val <= list2.val)", "Compare the two front nodes: " + c(l1.val) + " vs " + c(l2.val) + ".");
			LNode take;
			if (first)
			{
				take = l1;
				tail.next = l1;
				l1 = l1.next;
			}
			else
			{
				take = l2;
				tail.next = l2;
				l2 = l2.next;
			}
			l.move(take, col++, 2).color(take, OK);
			tail = tail.next;
			l.ptr("list1", l1).ptr("list2", l2).ptr("tail", tail);
			t.step(first ? "tail.next = list1;" : "tail.next = list2;", "Link " + v(take) + " onto the merged list and advance that list. `tail` moves to it.");
		}
		tail.next = l1 != null ? l1 : l2;
		LNode rest = tail.next;
		for (LNode n = rest; n != null; n = n.next)
		{
			l.move(n, col++, 2).color(n, OK);
		}
		l.clear().color(dummy, DIM);
		t.step("tail.next = (list1 != null) ? list1 : list2;", rest == null ? "Both lists are used up." : "One list ran out. The rest of the other is already sorted, so attach it in one step.");
		l.noPtr("list1").noPtr("list2").noPtr("tail").ptr("result", dummy.next);
		t.step("return dummy.next;", "The merged list starts after the dummy. O(n + m) time, O(1) extra space.");
		return values(dummy.next);
	}

	static Object cycle(Trace t, Args a)
	{
		int[] vals = a.ints(0);
		int pos = a.num(1);
		ListViz l = t.list("list");
		LNode head = l.chain(vals, 0);
		if (pos >= 0 && head != null)
		{
			LNode at = head;
			for (int i = 0; i < pos; i++)
			{
				at = at.next;
			}
			LNode tail = head;
			while (tail.next != null)
			{
				tail = tail.next;
			}
			tail.next = at;
		}
		l.nullCol = vals.length;
		LNode slow = head;
		LNode fast = head;
		l.ptr("slow", slow).ptr("fast", fast);
		t.step("ListNode fast = head;", "Two runners: `slow` moves 1 node per step, `fast` moves 2. If there's a loop, fast laps slow and they meet. If not, fast hits null.");
		int steps = 0;
		while (fast != null && fast.next != null)
		{
			LNode ns = slow.next;
			LNode nf = fast.next.next;
			yesNo(t, "slow goes to " + v(ns) + " and fast to " + v(nf) + ". Will they be on the same node?", ns == nf, ns == nf ? "Both land on " + v(ns) + "." : "They land on different nodes.");
			slow = ns;
			fast = nf;
			steps++;
			l.clear().color(slow, ALT).color(fast, CUR).ptr("slow", slow).ptr("fast", fast);
			t.var("steps", steps);
			t.step("fast = fast.next.next;", "slow → " + v(slow) + ", fast → " + v(fast) + ".");
			if (slow == fast)
			{
				l.color(slow, OK);
				t.step("return true;", "They're on the same node (the same object, not just the same value). There's a cycle: `true`.");
				return true;
			}
		}
		t.step("return false;", "fast reached the end (null), so the list has an end and no cycle: `false`. O(n) time, O(1) space.");
		return false;
	}

	static Object reorder(Trace t, Args a)
	{
		int[] vals = a.ints(0);
		ListViz l = t.list("list");
		LNode head = l.chain(vals, 0);
		l.nullCol = -2;
		l.showNull = true;
		LNode slow = head;
		LNode fast = head;
		l.ptr("slow", slow).ptr("fast", fast);
		t.step("ListNode fast = head;", "Goal: first, last, second, second-to-last... Three moves: find the middle, reverse the second half, then weave the halves together.");
		while (fast.next != null && fast.next.next != null)
		{
			slow = slow.next;
			fast = fast.next.next;
			l.ptr("slow", slow).ptr("fast", fast);
			t.step("fast = fast.next.next;", "slow 1 step, fast 2 steps. When fast reaches the end, slow is at the middle.");
		}
		LNode second = slow.next;
		slow.next = null;
		for (LNode n = head; n != null; n = n.next)
		{
			l.color(n, SEEN);
		}
		for (LNode n = second; n != null; n = n.next)
		{
			l.color(n, ALT);
			l.move(n, n.col, 1);
		}
		l.noPtr("fast").ptr("second", second);
		t.step("slow.next = null;", "Cut after the middle " + v(slow) + ". First half (blue) stays on top; the second half (purple) drops down.");
		LNode prev = null;
		while (second != null)
		{
			LNode next = second.next;
			second.next = prev;
			prev = second;
			second = next;
			l.ptr("second", second).ptr("prev", prev);
			t.step("second.next = prev;", "Reverse the second half: flip " + v(prev) + "'s arrow backward.");
		}
		LNode first = head;
		second = prev;
		l.noPtr("slow").noPtr("prev").ptr("first", first).ptr("second", second);
		t.step("second = prev;", "The second half now runs from the old tail backward. Weave: take one from each half in turn.");
		int col = 0;
		while (second != null)
		{
			LNode n1 = first.next;
			LNode n2 = second.next;
			t.ask("After " + v(first) + ", which node comes next?", 0, "We alternate halves, so the next node is from the reversed second half.", v(second), v(n1));
			first.next = second;
			second.next = n1;
			l.move(first, col++, 2).move(second, col++, 2).color(first, OK).color(second, OK);
			t.step("first.next = second;", v(first) + " → " + v(second) + " → " + v(n1) + ".");
			first = n1;
			second = n2;
			l.ptr("first", first).ptr("second", second);
		}
		for (LNode n = head; n != null; n = n.next)
		{
			if (n.row != 2)
			{
				l.move(n, col++, 2);
			}
			l.color(n, OK);
		}
		l.noPtr("first").noPtr("second").ptr("head", head);
		t.step("second = n2;", "Woven: " + c(values(head)) + ". O(n) time, O(1) space, done in place.");
		return values(head);
	}

	static Object removeNth(Trace t, Args a)
	{
		int[] vals = a.ints(0);
		int n = a.num(1);
		ListViz l = t.list("list");
		LNode dummy = l.node(0, 0, 0);
		LNode head = null;
		LNode tail = dummy;
		for (int i = 0; i < vals.length; i++)
		{
			LNode x = l.node(vals[i], i + 1, 0);
			tail.next = x;
			tail = x;
			if (head == null)
			{
				head = x;
			}
		}
		l.color(dummy, DIM);
		l.nullCol = vals.length + 1;
		LNode fast = dummy;
		LNode slow = dummy;
		l.ptr("slow", slow).ptr("fast", fast);
		t.var("n", n);
		t.step("ListNode dummy = new ListNode(0, head);", "A dummy in front makes removing the head the same as any other node. Plan: put `fast` n + 1 nodes ahead of `slow`, then move both.");
		for (int i = 0; i <= n; i++)
		{
			fast = fast.next;
			l.ptr("fast", fast);
			t.var("gap", i + 1);
			t.step("fast = fast.next;@1", "fast moves ahead (gap " + (i + 1) + " of " + (n + 1) + ").");
		}
		while (fast != null)
		{
			fast = fast.next;
			slow = slow.next;
			l.ptr("fast", fast).ptr("slow", slow);
			t.step("slow = slow.next;", "Move both. The gap stays " + (n + 1) + ".");
		}
		LNode gone = slow.next;
		l.color(gone, BAD).color(slow, CUR);
		t.step("while (fast != null)", "fast fell off the end, so `slow` is right before the n-th node from the end: " + v(gone) + ".");
		slow.next = slow.next.next;
		l.move(gone, gone.col, 1);
		t.step("slow.next = slow.next.next;", "Skip it: " + v(slow) + " now points past " + v(gone) + ".");
		l.forget(gone);
		l.clear().color(dummy, DIM).noPtr("fast").noPtr("slow").ptr("result", dummy.next);
		t.step("return dummy.next;", "Return the list after the dummy: " + c(values(dummy.next)) + ". One pass.");
		return values(dummy.next);
	}

	static Object mergeK(Trace t, Args a)
	{
		List<?> raw = a.list(0);
		int k = raw.size();
		ListViz l = t.list("lists (one per row), merged (bottom)");
		l.showNull = false;
		LNode[] heads = new LNode[k];
		Map<LNode, Integer> from = new java.util.HashMap<>();
		for (int i = 0; i < k; i++)
		{
			List<?> one = (List<?>) raw.get(i);
			int[] v = new int[one.size()];
			for (int j = 0; j < v.length; j++)
			{
				v[j] = ((Number) one.get(j)).intValue();
			}
			heads[i] = l.chain(v, i);
			for (LNode x = heads[i]; x != null; x = x.next)
			{
				from.put(x, i);
			}
		}
		LNode dummy = l.node(0, -1, k);
		l.color(dummy, DIM);
		StackViz heapV = t.row("min-heap  (smallest first)");
		java.util.PriorityQueue<LNode> heap = new java.util.PriorityQueue<>((x, y) -> Integer.compare(x.val, y.val));
		t.step("PriorityQueue<ListNode> heap", "Keep the front node of every list in a min-heap. The smallest front is always the next node of the answer.");
		for (LNode h : heads)
		{
			if (h != null)
			{
				heap.offer(h);
				l.color(h, CUR);
			}
		}
		showHeap(heapV, heap, from);
		t.step("heap.offer(head);", "Put each list's first node in the heap (" + heap.size() + " nodes).");
		LNode tail = dummy;
		int col = 0;
		while (!heap.isEmpty())
		{
			LNode smallest = heap.peek();
			t.ask("Which value comes out of the heap next?", 0, "The heap always gives the smallest: " + c(smallest.val) + ".", String.valueOf(smallest.val),
					String.valueOf(heap.size() > 1 ? maxOf(heap) : smallest.val + 1));
			LNode n = heap.poll();
			tail.next = n;
			tail = n;
			l.move(n, col++, k).color(n, OK);
			l.ptr("tail", tail);
			showHeap(heapV, heap, from);
			t.step("ListNode n = heap.poll();", "Poll the smallest, " + c(n.val) + " (from list " + from.get(n) + "), and attach it to the result.");
			if (n.next != null)
			{
				heap.offer(n.next);
				l.color(n.next, CUR);
				showHeap(heapV, heap, from);
				t.step("heap.offer(n.next);", "Its list's next node " + c(n.next.val) + " joins the heap.");
			}
		}
		tail.next = null;
		l.noPtr("tail").ptr("result", dummy.next);
		t.step("return dummy.next;", "All nodes merged. Each of the N nodes passes through a heap of size k: O(N log k).");
		return values(dummy.next);
	}

	private static int maxOf(java.util.PriorityQueue<LNode> heap)
	{
		int m = Integer.MIN_VALUE;
		for (LNode x : heap)
		{
			m = Math.max(m, x.val);
		}
		return m;
	}

	private static void showHeap(StackViz h, java.util.PriorityQueue<LNode> heap, Map<LNode, Integer> from)
	{
		h.reset();
		List<LNode> sorted = new ArrayList<>(heap);
		sorted.sort((x, y) -> x.val != y.val ? Integer.compare(x.val, y.val) : Integer.compare(from.get(x), from.get(y)));
		for (LNode x : sorted)
		{
			h.key(x.id, x.val + "  (list " + from.get(x) + ")");
		}
		if (!sorted.isEmpty())
		{
			h.color(0, CUR);
		}
	}
}
