package de.netnexus.CamelCasePlugin;

import com.intellij.openapi.actionSystem.DataContext;
import com.intellij.core.CoreApplicationEnvironment;
import com.intellij.openapi.Disposable;
import com.intellij.openapi.editor.textarea.TextComponentEditorImpl;
import com.intellij.openapi.util.Disposer;
import junit.framework.TestCase;

import javax.swing.JTextField;
import javax.swing.SwingUtilities;
import java.util.concurrent.atomic.AtomicReference;

public class SearchFieldConversionTest extends TestCase {
    private Disposable disposable;

    @Override
    public void runBare() throws Throwable {
        AtomicReference<Throwable> failure = new AtomicReference<>();
        SwingUtilities.invokeAndWait(() -> {
            try {
                super.runBare();
            } catch (Throwable error) {
                failure.set(error);
            }
        });
        if (failure.get() != null) {
            throw failure.get();
        }
    }

    @Override
    protected void setUp() {
        disposable = Disposer.newDisposable();
        new CoreApplicationEnvironment(disposable);
    }

    @Override
    protected void tearDown() {
        Disposer.dispose(disposable);
    }

    private static final String[] CYCLE = {
            "get_element_by_id", "get element by id", "Get Element By Id",
            "get-element-by-id", "GET_ELEMENT_BY_ID", "GetElementById", "getElementById"
    };

    public void testCycleFromUnselectedWordEnd() {
        assertCycle(false);
    }

    public void testCycleFromSelectedWord() {
        assertCycle(true);
    }

    private void assertCycle(boolean selected) {
        JTextField field = new JTextField("getElementById");
        if (selected) {
            field.selectAll();
        } else {
            field.setCaretPosition(field.getText().length());
        }
        var editor = new TextComponentEditorImpl(null, field);
        var handler = new CamelCaseEditorActionHandler<>();
        for (int i = 0; i < CYCLE.length * 2; i++) {
            handler.execute(editor, editor.getCaretModel().getCurrentCaret(), DataContext.EMPTY_CONTEXT);
            assertEquals(CYCLE[i % CYCLE.length], field.getText());
            assertEquals(field.getText(), field.getSelectedText());
        }
    }

    public void testUnselectedSnakeCaseAtEveryCaretPosition() {
        String word = "get_element_by_id";
        for (int offset = 0; offset <= word.length(); offset++) {
            JTextField field = new JTextField("before " + word + " after");
            field.setCaretPosition("before ".length() + offset);
            var editor = new TextComponentEditorImpl(null, field);
            new CamelCaseEditorActionHandler<>().execute(
                    editor, editor.getCaretModel().getCurrentCaret(), DataContext.EMPTY_CONTEXT);
            assertEquals("before get element by id after", field.getText());
            assertEquals("get element by id", field.getSelectedText());
        }
    }

    public void testExplicitPartialSelection() {
        JTextField field = new JTextField("get_element_by_id");
        field.select(field.getText().length() - 2, field.getText().length());
        var editor = new TextComponentEditorImpl(null, field);
        new CamelCaseEditorActionHandler<>().execute(
                editor, editor.getCaretModel().getCurrentCaret(), DataContext.EMPTY_CONTEXT);
        assertEquals("get_element_by_ID", field.getText());
        assertEquals("ID", field.getSelectedText());
    }

    public void testEmptyAndDelimiterFieldsAreUnchanged() {
        for (String text : new String[]{"", "   / : "}) {
            for (int offset = 0; offset <= text.length(); offset++) {
                JTextField field = new JTextField(text);
                field.setCaretPosition(offset);
                var editor = new TextComponentEditorImpl(null, field);
                new CamelCaseEditorActionHandler<>().execute(
                        editor, editor.getCaretModel().getCurrentCaret(), DataContext.EMPTY_CONTEXT);
                assertEquals(text, field.getText());
                assertNull(field.getSelectedText());
                assertEquals(offset, field.getCaretPosition());
            }
        }
    }
}
