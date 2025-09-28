package com.github.jnotepad;

import org.kordamp.ikonli.fontawesome5.FontAwesomeSolid;
import org.kordamp.ikonli.swing.FontIcon;

import javax.swing.*;
import javax.swing.undo.UndoManager;
import java.io.File;

public class ViewModel {
    private JPanel tab;
    private JTextArea textEditor;
    private JScrollPane scrollPane;
    private UndoManager undoManager;
    private JPanel statusBar;
    private File backingFile = null;
    private String title;
    private final JButton searchUpButton = new JButton(FontIcon.of(FontAwesomeSolid.ARROW_UP));
    private final JButton searchDownButton = new JButton(FontIcon.of(FontAwesomeSolid.ARROW_DOWN));
    private final JCheckBox matchCaseCheckBox = new JCheckBox("Match Case");
    private final JCheckBox regexCheckBox = new JCheckBox("Regex");
    private final JCheckBox wholeWordCheckBox = new JCheckBox("Whole Word");
    private final JPlaceholderTextField searchField = new JPlaceholderTextField();
    private final JPlaceholderTextField replaceField = new JPlaceholderTextField();
    private final JButton replaceButton = new JButton("Replace");
    private final JButton replaceAllButton = new JButton("Replace All");
    private final JLabel searchOccurrencesLabel = new JLabel();
    private final JPanel findPanel = new JPanel();
    private int searchIndex;
    private String backingFileContent;

    public ViewModel() {
        this(null, null, null, null, null, null);
    }

    private ViewModel(JPanel tab, JTextArea textEditor, JScrollPane scrollPane, UndoManager undoManager,
                      JPanel statusBar, String title) {
        this.textEditor = textEditor;
        this.scrollPane = scrollPane;
        this.undoManager = undoManager;
        this.statusBar = statusBar;
        this.title = title;
        this.tab = tab;
    }

    public JPanel getTab() {
        return this.tab;
    }

    public void setTab(JPanel tab) {
        this.tab = tab;
    }

    public JTextArea getTextEditor() {
        return this.textEditor;
    }

    public void setTextEditor(JTextArea textEditor) {
        this.textEditor = textEditor;
    }

    public JScrollPane getScrollPane() {
        return this.scrollPane;
    }

    public void setScrollPane(JScrollPane scrollPane) {
        this.scrollPane = scrollPane;
    }

    public UndoManager getUndoManager() {
        return this.undoManager;
    }

    public void setUndoManager(UndoManager undoManager) {
        this.undoManager = undoManager;
    }

    public JPanel getStatusBar() {
        return this.statusBar;
    }

    public void setStatusBar(JPanel statusBar) {
        this.statusBar = statusBar;
    }

    public File getBackingFile() {
        return this.backingFile;
    }

    public void setBackingFile(File backingFile) {
        this.backingFile = backingFile;
    }

    public String getTitle() {
        return this.title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public JButton getSearchUpButton() {
        return searchUpButton;
    }

    public JButton getSearchDownButton() {
        return searchDownButton;
    }

    public JCheckBox getMatchCaseCheckBox() {
        return matchCaseCheckBox;
    }

    public JCheckBox getRegexCheckBox() {
        return regexCheckBox;
    }

    public JCheckBox getWholeWordCheckBox() {
        return wholeWordCheckBox;
    }

    public JPlaceholderTextField getSearchField() {
        return searchField;
    }

    public JPlaceholderTextField getReplaceField() {
        return replaceField;
    }

    public JButton getReplaceButton() {
        return replaceButton;
    }

    public JButton getReplaceAllButton() {
        return replaceAllButton;
    }

    public JPanel getFindPanel() {
        return findPanel;
    }

    public JLabel getSearchOccurrencesLabel() {
        return searchOccurrencesLabel;
    }

    public int getSearchIndex() {
        return searchIndex;
    }

    public void setSearchIndex(int searchIndex) {
        this.searchIndex = searchIndex;
    }

    public String getBackingFileContent() {
        return this.backingFileContent;
    }

    public void setBackingFileContent(String backingFileContent) {
        this.backingFileContent = backingFileContent;
    }
}
