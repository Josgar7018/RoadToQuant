package roadToQuant;

/**
 * The stopwatch on each problem.
 *  - It counts only while you're answering: not on the solution screen, not when the game window is in the back.
 *  - After 5 minutes with no key or mouse input it asks "Still on it?". Any input keeps ALL the time.
 *  - No answer within 2 more minutes: the idle stretch (since your last input) is dropped and the watch
 *    pauses until you're back.
 *  - One problem counts for at most 90 minutes per sitting.
 *  - A computer that goes to sleep doesn't count (gaps of more than 5 seconds between ticks are skipped).
 *
 * Times are in milliseconds and come from outside (tick), so the self-tests can fake an hour in a second.
 */
public final class Stopwatch {

	public static final long ASK_AFTER = 5 * 60_000L;
	public static final long GRACE = 2 * 60_000L;
	public static final long CAP = 90 * 60_000L;
	static final long MAX_GAP = 5_000L;

	private long counted;
	private long lastTick = -1;
	private long seenInput = Long.MIN_VALUE;
	private long countedAtInput;
	private boolean asking;
	private boolean idlePaused;
	private long dropped;
	private long askLeft;

	/**
	 * Moves the watch to "now".
	 *
	 * @param lastInput when the last key press / mouse move happened
	 * @param active    true while the problem is being answered with the window in front
	 * @return the change in counted time (negative when an idle stretch was dropped), for study-time totals
	 */
	public long tick(long now, long lastInput, boolean active)
	{
		long before = counted;
		long dt = lastTick < 0 ? 0 : now - lastTick;
		lastTick = now;
		if (dt < 0 || dt > MAX_GAP)
		{
			dt = 0;   // asleep, or the clock jumped
		}
		if (lastInput != seenInput)
		{
			seenInput = lastInput;
			countedAtInput = counted;
			asking = false;
			if (idlePaused)
			{
				idlePaused = false;   // back: start again from now, the gap doesn't count
				dt = 0;
			}
		}
		if (idlePaused || !active)
		{
			asking = false;
			return 0;
		}
		long idle = now - lastInput;
		if (idle >= ASK_AFTER + GRACE)
		{
			dropped = counted - countedAtInput;
			counted = countedAtInput;
			idlePaused = true;
			asking = false;
			return counted - before;
		}
		asking = idle >= ASK_AFTER;
		askLeft = asking ? ASK_AFTER + GRACE - idle : 0;
		counted = Math.min(CAP, counted + dt);
		return counted - before;
	}

	/** Time that counts on this problem. */
	public long counted()
	{
		return counted;
	}

	public int seconds()
	{
		return (int) (counted / 1000);
	}

	/** "Still on it?" is showing. */
	public boolean isAsking()
	{
		return asking;
	}

	/** Paused after no answer to "Still on it?" (until the next key or mouse move). */
	public boolean isIdlePaused()
	{
		return idlePaused;
	}

	/** How long the last dropped idle stretch was. */
	public long dropped()
	{
		return dropped;
	}

	/** While asking: time left to answer before the idle stretch is dropped. */
	public long askLeft()
	{
		return askLeft;
	}

	public boolean isCapped()
	{
		return counted >= CAP;
	}

	/** m:ss (or h:mm:ss). */
	public static String clock(long ms)
	{
		long s = Math.max(0, ms / 1000);
		return s >= 3600 ? String.format("%d:%02d:%02d", s / 3600, s / 60 % 60, s % 60) : String.format("%d:%02d", s / 60, s % 60);
	}

	/** 1h 42m, 42m, 3m 05s style for totals. */
	public static String human(long ms)
	{
		long s = Math.max(0, ms / 1000);
		if (s >= 3600)
		{
			return s / 3600 + "h " + String.format("%02d", s / 60 % 60) + "m";
		}
		if (s >= 600 || s == 0)
		{
			return s / 60 + "m";
		}
		return s / 60 + "m " + String.format("%02d", s % 60) + "s";
	}
}
