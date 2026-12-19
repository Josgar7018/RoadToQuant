package roadToQuant;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Rectangle;
import java.awt.event.ActionEvent;
import java.awt.event.InputEvent;
import java.awt.event.KeyEvent;
import java.awt.geom.Rectangle2D;
import java.util.Arrays;
import java.util.HashSet;
import java.util.Set;
import java.util.function.IntConsumer;

import javax.swing.AbstractAction;
import javax.swing.InputMap;
import javax.swing.JComponent;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextPane;
import javax.swing.KeyStroke;
import javax.swing.Timer;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.text.AbstractDocument;
import javax.swing.text.BadLocationException;
import javax.swing.text.Element;
import javax.swing.text.SimpleAttributeSet;
import javax.swing.text.StyleConstants;
import javax.swing.text.StyledDocument;
import javax.swing.text.TabSet;
import javax.swing.text.TabStop;
import javax.swing.undo.UndoManager;

/**
 * The code editor: Java colors, line numbers, auto-indent, 4-space tabs, undo,
 * and the shortcuts you know from VS Code (Cmd on a Mac, Ctrl elsewhere):
 *   Cmd+Z / Cmd+Shift+Z  undo / redo        Tab / Shift+Tab  indent / outdent
 *   Cmd+/  comment lines                     Cmd+L  select the line
 *   Cmd+D  duplicate the line               Cmd+= / Cmd+-  bigger / smaller text
 * Also used read-only to show the reference solution.
 */
public class CodeEditor extends JPanel {

	private static final long serialVersionUID = 1L;

	static final Color C_PLAIN = new Color(214, 222, 235);
	static final Color C_KEYWORD = new Color(199, 146, 234);
	static final Color C_TYPE = new Color(130, 170, 255);
	static final Color C_STRING = new Color(195, 232, 141);
	static final Color C_NUMBER = new Color(247, 140, 108);
	static final Color C_COMMENT = new Color(105, 125, 150);
	static final Color C_ANNOT = new Color(255, 203, 107);

	private static final Set<String> KEYWORDS = new HashSet<>(Arrays.asList("abstract", "assert", "boolean", "break", "byte", "case", "catch",
			"char", "class", "const", "continue", "default", "do", "double", "else", "enum", "extends", "final", "finally", "float", "for", "if",
			"implements", "import", "instanceof", "int", "interface", "long", "new", "package", "private", "protected", "public", "return", "short",
			"static", "super", "switch", "this", "throw", "throws", "try", "void", "volatile", "while", "true", "false", "null", "var", "record"));

	private final Pane pane;
	private final Gutter gutter;
	private final JScrollPane scroll;
	private final UndoManager undo = new UndoManager();
	private final Timer recolor;
	private final boolean editable;
	private int errorLine = -1;
	private boolean coloring;
	private Runnable onChange;
	private IntConsumer onZoom;

	public CodeEditor(int fontSize, boolean editable)
	{
		super(new BorderLayout());
		this.editable = editable;
		pane = new Pane();
		pane.setEditable(editable);
		pane.setBackground(Theme.EDITOR);
		pane.setForeground(C_PLAIN);
		pane.setCaretColor(Color.WHITE);
		pane.setSelectionColor(new Color(60, 90, 150));
		pane.setSelectedTextColor(Color.WHITE);
		pane.setMargin(new java.awt.Insets(8, 10, 8, 10));
		if (!editable)
		{
			pane.getCaret().setVisible(false);
		}
		gutter = new Gutter();
		scroll = Theme.scroll(pane, Theme.EDITOR);
		scroll.setRowHeaderView(gutter);
		add(scroll, BorderLayout.CENTER);
		setFontSize(fontSize);

		recolor = new Timer(90, e -> colorize());
		recolor.setRepeats(false);
		StyledDocument doc = pane.getStyledDocument();
		doc.addUndoableEditListener(e -> {
			if (coloring)
			{
				return;
			}
			if (e.getEdit() instanceof AbstractDocument.DefaultDocumentEvent
					&& ((AbstractDocument.DefaultDocumentEvent) e.getEdit()).getType() == DocumentEvent.EventType.CHANGE)
			{
				return;   // color changes aren't undo steps
			}
			undo.addEdit(e.getEdit());
		});
		doc.addDocumentListener(new DocumentListener() {
			@Override
			public void insertUpdate(DocumentEvent e)
			{
				changed();
			}

			@Override
			public void removeUpdate(DocumentEvent e)
			{
				changed();
			}

			@Override
			public void changedUpdate(DocumentEvent e)
			{
				// style only
			}
		});
		pane.addCaretListener(e -> {
			gutter.repaint();
			pane.repaint();
		});
		if (editable)
		{
			keys();
		}
	}

	private void changed()
	{
		if (coloring)
		{
			return;
		}
		recolor.restart();
		gutter.revalidate();
		gutter.repaint();
		if (errorLine >= 0)
		{
			errorLine = -1;
		}
		if (onChange != null)
		{
			onChange.run();
		}
	}

	/** The height the text needs at this width, wrapped rows included (for the read-only solution view). */
	public int heightFor(int width)
	{
		int gw = gutter.getPreferredSize().width;
		java.awt.Insets in = scroll.getInsets();
		int w = Math.max(80, width - gw - in.left - in.right - 2);
		pane.setSize(w, Short.MAX_VALUE);
		return pane.getPreferredSize().height + in.top + in.bottom + 24;
	}

	/** For the read-only solution view: the panel is sized to fit, so no vertical scroll bar. */
	public void noVerticalScroll()
	{
		scroll.setVerticalScrollBarPolicy(JScrollPane.VERTICAL_SCROLLBAR_NEVER);
	}

	public void setOnChange(Runnable r)
	{
		onChange = r;
	}

	public void setOnZoom(IntConsumer r)
	{
		onZoom = r;
	}

	public JTextPane pane()
	{
		return pane;
	}

	public String getText()
	{
		return pane.getText().replace("\r\n", "\n");
	}

	/** Replaces everything (not an undo step) and colors it right away. */
	public void setText(String s)
	{
		pane.setText(s);
		undo.discardAllEdits();
		colorize();
		pane.setCaretPosition(0);
		errorLine = -1;
	}

	public void setFontSize(int size)
	{
		Font f = Theme.mono(size);
		pane.setFont(f);
		gutter.setFont(Theme.mono(Math.max(10, size - 2)));
		FontMetrics fm = pane.getFontMetrics(f);
		int w = fm.charWidth(' ') * 4;
		TabStop[] stops = new TabStop[40];
		for (int i = 0; i < stops.length; i++)
		{
			stops[i] = new TabStop((i + 1) * w);
		}
		SimpleAttributeSet a = new SimpleAttributeSet();
		StyleConstants.setTabSet(a, new TabSet(stops));
		StyleConstants.setFontFamily(a, f.getFamily());
		StyleConstants.setFontSize(a, size);
		pane.getStyledDocument().setParagraphAttributes(0, pane.getDocument().getLength() + 1, a, false);
		gutter.revalidate();
		colorize();
	}

	public int fontSize()
	{
		return pane.getFont().getSize();
	}

	/** Paints a red band behind a line (1-based) and scrolls to it. -1 clears it. */
	public void markError(int line)
	{
		errorLine = line;
		if (line > 0)
		{
			gotoLine(line);
		}
		pane.repaint();
		gutter.repaint();
	}

	public void gotoLine(int line)
	{
		Element root = pane.getDocument().getDefaultRootElement();
		int idx = Math.max(0, Math.min(root.getElementCount() - 1, line - 1));
		int off = root.getElement(idx).getStartOffset();
		pane.setCaretPosition(off);
		try
		{
			Rectangle2D r = pane.modelToView2D(off);
			if (r != null)
			{
				pane.scrollRectToVisible(new Rectangle(0, (int) r.getY() - 40, 10, (int) r.getHeight() + 80));
			}
		}
		catch (BadLocationException e)
		{
			// ignore
		}
		pane.requestFocusInWindow();
	}

	// ------------------------------------------------------------------ coloring

	/** Wrapped rows of a line start one indent deeper than the line's own code. */
	private void hangingIndents(StyledDocument doc, String t)
	{
		int cw = pane.getFontMetrics(pane.getFont()).charWidth('m');
		int start = 0;
		while (start <= t.length())
		{
			int end = t.indexOf('\n', start);
			if (end < 0)
			{
				end = t.length();
			}
			int k = 0;
			while (start + k < end && t.charAt(start + k) == ' ')
			{
				k++;
			}
			if (start + k < end && t.charAt(start + k) == '\t')
			{
				k += 4;
			}
			javax.swing.text.SimpleAttributeSet a = new javax.swing.text.SimpleAttributeSet();
			float in = (k + 4) * cw;
			StyleConstants.setLeftIndent(a, in);
			StyleConstants.setFirstLineIndent(a, -in);
			doc.setParagraphAttributes(start, Math.max(1, end - start), a, false);
			start = end + 1;
		}
	}

	private void colorize()
	{
		StyledDocument doc = pane.getStyledDocument();
		String t;
		try
		{
			t = doc.getText(0, doc.getLength());
		}
		catch (BadLocationException e)
		{
			return;
		}
		coloring = true;
		try
		{
			doc.setCharacterAttributes(0, t.length(), style(C_PLAIN, false), true);
			hangingIndents(doc, t);
			int i = 0;
			int n = t.length();
			while (i < n)
			{
				char c = t.charAt(i);
				if (c == '/' && i + 1 < n && t.charAt(i + 1) == '/')
				{
					int e = t.indexOf('\n', i);
					e = e < 0 ? n : e;
					doc.setCharacterAttributes(i, e - i, style(C_COMMENT, true), false);
					i = e;
				}
				else if (c == '/' && i + 1 < n && t.charAt(i + 1) == '*')
				{
					int e = t.indexOf("*/", i + 2);
					e = e < 0 ? n : e + 2;
					doc.setCharacterAttributes(i, e - i, style(C_COMMENT, true), false);
					i = e;
				}
				else if (c == '"' || c == '\'')
				{
					int e = i + 1;
					while (e < n && t.charAt(e) != c && t.charAt(e) != '\n')
					{
						e += t.charAt(e) == '\\' ? 2 : 1;
					}
					e = Math.min(n, e + 1);
					doc.setCharacterAttributes(i, e - i, style(C_STRING, false), false);
					i = e;
				}
				else if (Character.isDigit(c) && (i == 0 || !Character.isJavaIdentifierPart(t.charAt(i - 1))))
				{
					int e = i;
					while (e < n && (Character.isLetterOrDigit(t.charAt(e)) || t.charAt(e) == '_' || t.charAt(e) == '.'))
					{
						e++;
					}
					doc.setCharacterAttributes(i, e - i, style(C_NUMBER, false), false);
					i = e;
				}
				else if (c == '@' && i + 1 < n && Character.isJavaIdentifierStart(t.charAt(i + 1)))
				{
					int e = i + 1;
					while (e < n && Character.isJavaIdentifierPart(t.charAt(e)))
					{
						e++;
					}
					doc.setCharacterAttributes(i, e - i, style(C_ANNOT, false), false);
					i = e;
				}
				else if (Character.isJavaIdentifierStart(c))
				{
					int e = i;
					while (e < n && Character.isJavaIdentifierPart(t.charAt(e)))
					{
						e++;
					}
					String w = t.substring(i, e);
					if (KEYWORDS.contains(w))
					{
						doc.setCharacterAttributes(i, e - i, style(C_KEYWORD, false), false);
					}
					else if (Character.isUpperCase(c))
					{
						doc.setCharacterAttributes(i, e - i, style(C_TYPE, false), false);
					}
					i = e;
				}
				else
				{
					i++;
				}
			}
		}
		finally
		{
			coloring = false;
		}
	}

	private SimpleAttributeSet style(Color c, boolean italic)
	{
		SimpleAttributeSet a = new SimpleAttributeSet();
		StyleConstants.setForeground(a, c);
		StyleConstants.setItalic(a, italic);
		StyleConstants.setFontFamily(a, pane.getFont().getFamily());
		StyleConstants.setFontSize(a, pane.getFont().getSize());
		return a;
	}

	// ------------------------------------------------------------------ editing keys

	private void keys()
	{
		int cmd = java.awt.Toolkit.getDefaultToolkit().getMenuShortcutKeyMaskEx();
		InputMap im = pane.getInputMap(JComponent.WHEN_FOCUSED);
		bind(im, KeyStroke.getKeyStroke(KeyEvent.VK_ENTER, 0), "smartEnter", this::smartEnter);
		bind(im, KeyStroke.getKeyStroke(KeyEvent.VK_TAB, 0), "indent", () -> indent(true));
		bind(im, KeyStroke.getKeyStroke(KeyEvent.VK_TAB, InputEvent.SHIFT_DOWN_MASK), "outdent", () -> indent(false));
		bind(im, KeyStroke.getKeyStroke('}'), "closeBrace", this::closeBrace);
		bind(im, KeyStroke.getKeyStroke(KeyEvent.VK_Z, cmd), "undo", () -> {
			if (undo.canUndo())
			{
				undo.undo();
			}
		});
		bind(im, KeyStroke.getKeyStroke(KeyEvent.VK_Z, cmd | InputEvent.SHIFT_DOWN_MASK), "redo", this::redo);
		bind(im, KeyStroke.getKeyStroke(KeyEvent.VK_Y, cmd), "redo2", this::redo);
		bind(im, KeyStroke.getKeyStroke(KeyEvent.VK_SLASH, cmd), "comment", this::toggleComment);
		bind(im, KeyStroke.getKeyStroke(KeyEvent.VK_L, cmd), "selectLine", this::selectLine);
		bind(im, KeyStroke.getKeyStroke(KeyEvent.VK_D, cmd), "duplicate", this::duplicateLine);
		bind(im, KeyStroke.getKeyStroke(KeyEvent.VK_EQUALS, cmd), "zoomIn", () -> zoom(1));
		bind(im, KeyStroke.getKeyStroke(KeyEvent.VK_PLUS, cmd), "zoomIn2", () -> zoom(1));
		bind(im, KeyStroke.getKeyStroke(KeyEvent.VK_MINUS, cmd), "zoomOut", () -> zoom(-1));
		pane.setFocusTraversalKeysEnabled(false);
	}

	private void redo()
	{
		if (undo.canRedo())
		{
			undo.redo();
		}
	}

	private void bind(InputMap im, KeyStroke ks, String name, Runnable r)
	{
		im.put(ks, name);
		pane.getActionMap().put(name, new AbstractAction() {
			private static final long serialVersionUID = 1L;

			@Override
			public void actionPerformed(ActionEvent e)
			{
				r.run();
			}
		});
	}

	private void zoom(int d)
	{
		setFontSize(fontSize() + d);
		if (onZoom != null)
		{
			onZoom.accept(fontSize());
		}
	}

	private String text()
	{
		try
		{
			return pane.getDocument().getText(0, pane.getDocument().getLength());
		}
		catch (BadLocationException e)
		{
			return "";
		}
	}

	private int lineStart(String t, int pos)
	{
		int s = t.lastIndexOf('\n', Math.max(0, pos - 1));
		return pos == 0 ? 0 : s + 1;
	}

	private void insert(int pos, String s)
	{
		try
		{
			pane.getDocument().insertString(pos, s, null);
		}
		catch (BadLocationException e)
		{
			// ignore
		}
	}

	private void remove(int pos, int len)
	{
		try
		{
			pane.getDocument().remove(pos, len);
		}
		catch (BadLocationException e)
		{
			// ignore
		}
	}

	/** New line keeps the indentation, adds 4 after '{', and puts a '}' that follows on its own line. */
	void smartEnter()
	{
		pane.replaceSelection("");
		String t = text();
		int pos = pane.getCaretPosition();
		int ls = lineStart(t, pos);
		String before = t.substring(ls, pos);
		String indent = before.replaceAll("^(\\s*).*$", "$1");
		boolean open = before.trim().endsWith("{");
		boolean closeNext = pos < t.length() && t.charAt(pos) == '}';
		if (open && closeNext)
		{
			insert(pos, "\n" + indent + "    \n" + indent);
			pane.setCaretPosition(pos + 1 + indent.length() + 4);
		}
		else
		{
			String add = "\n" + indent + (open ? "    " : "");
			insert(pos, add);
			pane.setCaretPosition(pos + add.length());
		}
	}

	private void indent(boolean in)
	{
		String t = text();
		int a = pane.getSelectionStart();
		int b = pane.getSelectionEnd();
		if (a == b && in)
		{
			int col = a - lineStart(t, a);
			insert(a, "    ".substring(col % 4));
			return;
		}
		int first = lineStart(t, a);
		int lastEnd = b > a && b > 0 && t.charAt(b - 1) == '\n' ? b - 1 : b;
		StringBuilder out = new StringBuilder();
		String block = t.substring(first, Math.max(first, lineEnd(t, lastEnd)));
		String[] lines = block.split("\n", -1);
		for (int k = 0; k < lines.length; k++)
		{
			String l = lines[k];
			if (in)
			{
				out.append(l.isEmpty() ? l : "    " + l);
			}
			else
			{
				int strip = 0;
				while (strip < 4 && strip < l.length() && l.charAt(strip) == ' ')
				{
					strip++;
				}
				out.append(l.substring(strip));
			}
			if (k < lines.length - 1)
			{
				out.append('\n');
			}
		}
		remove(first, block.length());
		insert(first, out.toString());
		if (a == b)
		{
			pane.setCaretPosition(Math.max(first, Math.min(first + out.length(), a + (in ? 4 : -Math.min(4, a - first)))));
		}
		else
		{
			pane.select(first, first + out.length());
		}
	}

	private int lineEnd(String t, int pos)
	{
		int e = t.indexOf('\n', pos);
		return e < 0 ? t.length() : e;
	}

	private void closeBrace()
	{
		pane.replaceSelection("");
		String t = text();
		int pos = pane.getCaretPosition();
		int ls = lineStart(t, pos);
		String before = t.substring(ls, pos);
		if (!before.isEmpty() && before.trim().isEmpty())
		{
			int strip = Math.min(4, before.length());
			remove(pos - strip, strip);
			pos -= strip;
		}
		insert(pos, "}");
		pane.setCaretPosition(pos + 1);
	}

	private void toggleComment()
	{
		String t = text();
		int a = pane.getSelectionStart();
		int b = pane.getSelectionEnd();
		int first = lineStart(t, a);
		int last = lineEnd(t, b > a && t.charAt(b - 1) == '\n' ? b - 1 : b);
		String block = t.substring(first, last);
		String[] lines = block.split("\n", -1);
		boolean allCommented = true;
		for (String l : lines)
		{
			if (!l.trim().isEmpty() && !l.trim().startsWith("//"))
			{
				allCommented = false;
			}
		}
		StringBuilder out = new StringBuilder();
		for (int k = 0; k < lines.length; k++)
		{
			String l = lines[k];
			if (allCommented)
			{
				out.append(l.replaceFirst("^(\\s*)// ?", "$1"));
			}
			else
			{
				out.append(l.trim().isEmpty() ? l : l.replaceFirst("^(\\s*)", "$1// "));
			}
			if (k < lines.length - 1)
			{
				out.append('\n');
			}
		}
		remove(first, block.length());
		insert(first, out.toString());
		if (a == b)
		{
			pane.setCaretPosition(Math.min(first + out.length(), Math.max(first, a + (out.length() - block.length()))));
		}
		else
		{
			pane.select(first, first + out.length());
		}
	}

	private void selectLine()
	{
		String t = text();
		int a = lineStart(t, pane.getSelectionStart());
		int e = lineEnd(t, pane.getSelectionEnd());
		if (pane.getSelectionStart() == a && pane.getSelectionEnd() >= e && e < t.length())
		{
			e = lineEnd(t, e + 1);   // pressed again: grow by a line, like VS Code
		}
		pane.select(a, Math.min(t.length(), e + (e < t.length() ? 1 : 0)));
	}

	private void duplicateLine()
	{
		String t = text();
		int pos = pane.getCaretPosition();
		int a = lineStart(t, pos);
		int e = lineEnd(t, pos);
		String line = t.substring(a, e);
		insert(e, "\n" + line);
		pane.setCaretPosition(Math.min(text().length(), pos + line.length() + 1));
	}

	// ------------------------------------------------------------------ painting

	private int caretLine()
	{
		return pane.getDocument().getDefaultRootElement().getElementIndex(pane.getCaretPosition()) + 1;
	}

	/** The text area: long lines wrap (continuing one indent deeper), plus the current-line and error-line bands. */
	private final class Pane extends JTextPane {
		private static final long serialVersionUID = 1L;

		Pane()
		{
			setOpaque(false);
		}

		@Override
		public boolean getScrollableTracksViewportWidth()
		{
			return true;
		}

		@Override
		protected void paintComponent(Graphics g)
		{
			g.setColor(Theme.EDITOR);
			g.fillRect(0, 0, getWidth(), getHeight());
			if (editable && hasFocus())
			{
				band(g, caretLine(), new Color(255, 255, 255, 10));
			}
			if (errorLine > 0)
			{
				band(g, errorLine, new Color(238, 106, 95, 60));
			}
			super.paintComponent(g);
		}

		private void band(Graphics g, int line, Color c)
		{
			try
			{
				Element root = getDocument().getDefaultRootElement();
				if (line - 1 >= root.getElementCount())
				{
					return;
				}
				Element el = root.getElement(line - 1);
				Rectangle2D r = modelToView2D(el.getStartOffset());
				Rectangle2D e = modelToView2D(Math.max(el.getStartOffset(), el.getEndOffset() - 1));
				if (r != null)
				{
					double bottom = e == null ? r.getY() + r.getHeight() : Math.max(r.getY() + r.getHeight(), e.getY() + e.getHeight());
					g.setColor(c);
					g.fillRect(0, (int) r.getY(), getWidth(), (int) Math.ceil(bottom - r.getY()));
				}
			}
			catch (BadLocationException e)
			{
				// ignore
			}
		}
	}

	/** Line numbers down the left side. */
	private final class Gutter extends JComponent {
		private static final long serialVersionUID = 1L;

		@Override
		public Dimension getPreferredSize()
		{
			int lines = pane.getDocument().getDefaultRootElement().getElementCount();
			FontMetrics fm = getFontMetrics(getFont());
			int digits = Math.max(2, String.valueOf(lines).length());
			return new Dimension(fm.charWidth('0') * digits + 22, pane.getPreferredSize().height);
		}

		@Override
		protected void paintComponent(Graphics g)
		{
			Graphics2D g2 = Theme.smooth(g);
			g2.setColor(Theme.EDITOR);
			g2.fillRect(0, 0, getWidth(), getHeight());
			g2.setColor(new Color(40, 54, 78));
			g2.fillRect(getWidth() - 1, 0, 1, getHeight());
			g2.setFont(getFont());
			FontMetrics fm = g2.getFontMetrics();
			Element root = pane.getDocument().getDefaultRootElement();
			Rectangle clip = g2.getClipBounds();
			int cur = caretLine();
			for (int i = 0; i < root.getElementCount(); i++)
			{
				try
				{
					Rectangle2D r = pane.modelToView2D(root.getElement(i).getStartOffset());
					if (r == null)
					{
						continue;
					}
					if (r.getY() > clip.y + clip.height)
					{
						break;
					}
					if (r.getY() + r.getHeight() < clip.y)
					{
						continue;
					}
					String s = String.valueOf(i + 1);
					g2.setColor(i + 1 == errorLine ? Theme.BAD : (i + 1 == cur && editable ? Theme.TEXT : new Color(90, 106, 132)));
					int base = (int) (r.getY() + (r.getHeight() + fm.getAscent() - fm.getDescent()) / 2);
					g2.drawString(s, getWidth() - 10 - fm.stringWidth(s), base);
				}
				catch (BadLocationException e)
				{
					// ignore
				}
			}
		}
	}
}
