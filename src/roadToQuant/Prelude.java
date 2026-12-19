package roadToQuant;

/**
 * The classes LeetCode supplies for you, exactly as LeetCode defines them.
 * They're compiled next to your code when a problem needs them.
 */
public final class Prelude {

	private Prelude()
	{
	}

	public static final String LIST_NODE = String.join("\n",
			"class ListNode {",
			"    int val;",
			"    ListNode next;",
			"    ListNode() {}",
			"    ListNode(int val) { this.val = val; }",
			"    ListNode(int val, ListNode next) { this.val = val; this.next = next; }",
			"}");

	public static final String TREE_NODE = String.join("\n",
			"class TreeNode {",
			"    int val;",
			"    TreeNode left;",
			"    TreeNode right;",
			"    TreeNode() {}",
			"    TreeNode(int val) { this.val = val; }",
			"    TreeNode(int val, TreeNode left, TreeNode right) {",
			"        this.val = val;",
			"        this.left = left;",
			"        this.right = right;",
			"    }",
			"}");

	public static final String NODE = String.join("\n",
			"import java.util.*;",
			"class Node {",
			"    public int val;",
			"    public List<Node> neighbors;",
			"    public Node() { val = 0; neighbors = new ArrayList<Node>(); }",
			"    public Node(int _val) { val = _val; neighbors = new ArrayList<Node>(); }",
			"    public Node(int _val, ArrayList<Node> _neighbors) { val = _val; neighbors = _neighbors; }",
			"}");

	public static String source(String name)
	{
		switch (name)
		{
		case "ListNode":
			return LIST_NODE;
		case "TreeNode":
			return TREE_NODE;
		case "Node":
			return NODE;
		default:
			throw new IllegalArgumentException("No supplied class " + name);
		}
	}

	/** The comment block shown above the starter code, like LeetCode's. */
	public static String comment(String name)
	{
		StringBuilder b = new StringBuilder("/**\n * Supplied for you (don't paste it in):\n");
		for (String l : source(name).split("\n"))
		{
			if (l.startsWith("import"))
			{
				continue;
			}
			int brace = l.indexOf("{ this.");
			if (l.length() > 52 && brace > 0)
			{
				// keep the comment narrow: constructor body on its own line
				String pad = l.substring(0, l.length() - l.stripLeading().length());
				b.append(" * ").append(l, 0, brace + 1).append('\n');
				b.append(" * ").append(pad).append("    ").append(l.substring(brace + 2)).append('\n');
				continue;
			}
			b.append(" * ").append(l).append('\n');
		}
		return b.append(" */\n").toString();
	}
}
