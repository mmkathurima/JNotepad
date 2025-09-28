package com.github.jnotepad;

import org.kordamp.ikonli.fontawesome5.FontAwesomeSolid;
import org.kordamp.ikonli.swing.FontIcon;

import javax.swing.*;
import javax.swing.border.CompoundBorder;
import javax.swing.event.ChangeEvent;
import javax.swing.filechooser.FileNameExtensionFilter;
import javax.swing.text.BadLocationException;
import javax.swing.text.DefaultHighlighter;
import javax.swing.text.Document;
import javax.swing.text.Highlighter;
import javax.swing.undo.CannotRedoException;
import javax.swing.undo.CannotUndoException;
import javax.swing.undo.UndoManager;
import javax.xml.bind.JAXBContext;
import javax.xml.bind.JAXBException;
import javax.xml.bind.Marshaller;
import javax.xml.bind.Unmarshaller;
import javax.xml.transform.stream.StreamSource;
import java.awt.*;
import java.awt.event.*;
import java.io.*;
import java.net.URISyntaxException;
import java.nio.charset.Charset;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.format.FormatStyle;
import java.util.List;
import java.util.*;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class JNotepad {
    private final JFrame frame = new JFrame();
    private final JTabbedPane tabPane = new JTabbedPane();
    private final List<ViewModel> viewModels = new ArrayList<>();
    private final AtomicInteger tabCounter = new AtomicInteger(1);
    private boolean ignore = false;

    public JNotepad() {
        this.setupUI();
    }

    private void setupUI() {
        JMenuBar menuBar = this.createMenuBar();
        this.frame.setJMenuBar(menuBar);
        Map.Entry<ViewModel, JPanel> entry = this.createTab(false);
        JPanel tab = entry.getValue();
        this.addTabButton();
        this.setupMiddleMouseListener();

        this.frame.addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosing(WindowEvent e) {
                if (exitAction(null))
                    e.getWindow().dispose();
            }
        });
        this.frame.add(this.tabPane);
        this.frame.setSize(800, 600);
        this.frame.setLocationRelativeTo(null);
        this.frame.setVisible(true);
        this.frame.setDefaultCloseOperation(JFrame.DO_NOTHING_ON_CLOSE);
        entry.getKey().getTextEditor().requestFocusInWindow();
    }

    private JPopupMenu createContextMenu() {
        JPopupMenu popupMenu = new JPopupMenu();

        JMenuItem undoItem = new JMenuItem("Undo");
        undoItem.setAccelerator(KeyStroke.getKeyStroke(KeyEvent.VK_Z, InputEvent.CTRL_DOWN_MASK));
        undoItem.addActionListener(this::undoAction);
        popupMenu.add(undoItem);
        JMenuItem redoItem = new JMenuItem("Redo");
        redoItem.setAccelerator(KeyStroke.getKeyStroke(KeyEvent.VK_Y, InputEvent.CTRL_DOWN_MASK));
        redoItem.addActionListener(this::redoAction);
        popupMenu.add(redoItem);
        popupMenu.addSeparator();
        JMenuItem cutItem = new JMenuItem("Cut");
        cutItem.setAccelerator(KeyStroke.getKeyStroke(KeyEvent.VK_X, InputEvent.CTRL_DOWN_MASK));
        cutItem.addActionListener(this::cutAction);
        popupMenu.add(cutItem);
        JMenuItem copyItem = new JMenuItem("Copy");
        copyItem.setAccelerator(KeyStroke.getKeyStroke(KeyEvent.VK_C, InputEvent.CTRL_DOWN_MASK));
        copyItem.addActionListener(this::copyAction);
        popupMenu.add(copyItem);
        JMenuItem pasteItem = new JMenuItem("Paste");
        pasteItem.setAccelerator(KeyStroke.getKeyStroke(KeyEvent.VK_V, InputEvent.CTRL_DOWN_MASK));
        pasteItem.addActionListener(this::pasteAction);
        popupMenu.add(pasteItem);
        JMenuItem deleteItem = new JMenuItem("Delete");
        deleteItem.setAccelerator(KeyStroke.getKeyStroke(KeyEvent.VK_D, InputEvent.CTRL_DOWN_MASK));
        deleteItem.addActionListener(this::deleteAction);
        popupMenu.add(deleteItem);
        popupMenu.addSeparator();
        JMenuItem selectAllItem = new JMenuItem("Select All");
        selectAllItem.setAccelerator(KeyStroke.getKeyStroke(KeyEvent.VK_A, InputEvent.CTRL_DOWN_MASK));
        selectAllItem.addActionListener(this::selectAllAction);
        popupMenu.add(selectAllItem);
        return popupMenu;
    }

    private JMenuBar createMenuBar() {
        JMenuBar menuBar = new JMenuBar();
        JMenu fileMenu = new JMenu("File");
        JMenuItem newItem = new JMenuItem("New");
        newItem.addActionListener(e -> this.createTab(true));
        newItem.setAccelerator(KeyStroke.getKeyStroke(KeyEvent.VK_N, InputEvent.CTRL_DOWN_MASK));
        fileMenu.add(newItem);
        JMenuItem newWindowItem = new JMenuItem("New Window");
        newWindowItem.addActionListener(e -> new JNotepad());
        newWindowItem.setAccelerator(KeyStroke.getKeyStroke(KeyEvent.VK_N, InputEvent.CTRL_DOWN_MASK | InputEvent.SHIFT_DOWN_MASK));
        fileMenu.add(newWindowItem);
        JMenuItem openItem = new JMenuItem("Open");
        openItem.addActionListener(e -> this.openFile());
        openItem.setAccelerator(KeyStroke.getKeyStroke(KeyEvent.VK_O, InputEvent.CTRL_DOWN_MASK));
        fileMenu.add(openItem);
        JMenuItem saveItem = new JMenuItem("Save");
        saveItem.addActionListener(e -> this.saveFile());
        saveItem.setAccelerator(KeyStroke.getKeyStroke(KeyEvent.VK_S, InputEvent.CTRL_DOWN_MASK));
        fileMenu.add(saveItem);
        JMenuItem saveAsItem = new JMenuItem("Save As");
        saveAsItem.addActionListener(e -> this.saveFileAs());
        saveAsItem.setAccelerator(KeyStroke.getKeyStroke(KeyEvent.VK_S, InputEvent.CTRL_DOWN_MASK | InputEvent.SHIFT_DOWN_MASK));
        fileMenu.add(saveAsItem);
        fileMenu.addSeparator();
        JMenuItem exitItem = new JMenuItem("Exit");
        exitItem.setAccelerator(KeyStroke.getKeyStroke(KeyEvent.VK_F4, InputEvent.ALT_DOWN_MASK));
        exitItem.addActionListener(event -> {
            if (exitAction(event)) this.frame.dispose();
        });
        fileMenu.add(exitItem);
        menuBar.add(fileMenu);

        JMenu editMenu = new JMenu("Edit");
        JMenuItem undoItem = new JMenuItem("Undo");
        undoItem.setAccelerator(KeyStroke.getKeyStroke(KeyEvent.VK_Z, InputEvent.CTRL_DOWN_MASK));
        undoItem.addActionListener(this::undoAction);
        editMenu.add(undoItem);
        JMenuItem redoItem = new JMenuItem("Redo");
        redoItem.setAccelerator(KeyStroke.getKeyStroke(KeyEvent.VK_Y, InputEvent.CTRL_DOWN_MASK));
        redoItem.addActionListener(this::redoAction);
        editMenu.add(redoItem);
        editMenu.addSeparator();
        JMenuItem cutItem = new JMenuItem("Cut");
        cutItem.setAccelerator(KeyStroke.getKeyStroke(KeyEvent.VK_X, InputEvent.CTRL_DOWN_MASK));
        cutItem.addActionListener(this::cutAction);
        editMenu.add(cutItem);
        JMenuItem copyItem = new JMenuItem("Copy");
        copyItem.setAccelerator(KeyStroke.getKeyStroke(KeyEvent.VK_C, InputEvent.CTRL_DOWN_MASK));
        copyItem.addActionListener(this::copyAction);
        editMenu.add(copyItem);
        JMenuItem pasteItem = new JMenuItem("Paste");
        pasteItem.setAccelerator(KeyStroke.getKeyStroke(KeyEvent.VK_V, InputEvent.CTRL_DOWN_MASK));
        pasteItem.addActionListener(this::pasteAction);
        editMenu.add(pasteItem);
        JMenuItem deleteItem = new JMenuItem("Delete");
        deleteItem.setAccelerator(KeyStroke.getKeyStroke(KeyEvent.VK_D, InputEvent.CTRL_DOWN_MASK));
        deleteItem.addActionListener(this::deleteAction);
        editMenu.add(deleteItem);
        editMenu.addSeparator();
        JMenuItem findItem = new JMenuItem("Find");
        findItem.setAccelerator(KeyStroke.getKeyStroke(KeyEvent.VK_F, InputEvent.CTRL_DOWN_MASK));
        findItem.addActionListener(this::findAction);
        editMenu.add(findItem);
        JMenuItem replaceItem = new JMenuItem("Replace");
        replaceItem.setAccelerator(KeyStroke.getKeyStroke(KeyEvent.VK_R, InputEvent.CTRL_DOWN_MASK));
        replaceItem.addActionListener(this::replaceAction);
        editMenu.add(replaceItem);
        JMenuItem goToItem = new JMenuItem("Go To");
        goToItem.setAccelerator(KeyStroke.getKeyStroke(KeyEvent.VK_G, InputEvent.CTRL_DOWN_MASK));
        goToItem.addActionListener(this::goToLineAction);
        editMenu.add(goToItem);
        editMenu.addSeparator();
        JMenuItem selectAllItem = new JMenuItem("Select All");
        selectAllItem.setAccelerator(KeyStroke.getKeyStroke(KeyEvent.VK_A, InputEvent.CTRL_DOWN_MASK));
        selectAllItem.addActionListener(this::selectAllAction);
        editMenu.add(selectAllItem);
        JMenuItem dateTimeItem = new JMenuItem("Date Time");
        dateTimeItem.addActionListener(this::dateTimeAction);
        editMenu.add(dateTimeItem);
        menuBar.add(editMenu);

        Settings settings = this.loadSettings();
        JMenu formatMenu = new JMenu("Format");
        JCheckBoxMenuItem wordWrapItem = new JCheckBoxMenuItem("Word Wrap");
        if (settings != null) {
            Boolean wordWrap = settings.isWordWrap();
            if (wordWrap != null)
                wordWrapItem.setSelected(wordWrap);
        }
        wordWrapItem.addActionListener(this::toggleWordWrap);
        formatMenu.add(wordWrapItem);
        JMenuItem fontItem = new JMenuItem("Font");
        fontItem.addActionListener(this::updateFontAction);
        formatMenu.add(fontItem);
        menuBar.add(formatMenu);

        JMenu viewMenu = new JMenu("View");
        JCheckBoxMenuItem viewStatusBarItem = new JCheckBoxMenuItem("Status Bar");
        if (settings != null) {
            Boolean viewStatusBar = settings.isDisplayStatusBar();
            if (viewStatusBar != null)
                viewStatusBarItem.setSelected(viewStatusBar);
        } else viewStatusBarItem.setSelected(true);
        viewStatusBarItem.addActionListener(this::toggleStatusBar);
        viewMenu.add(viewStatusBarItem);
        JCheckBoxMenuItem viewLineNumbersItem = new JCheckBoxMenuItem("Line Numbers");
        if (settings != null) {
            Boolean viewLineNumbers = settings.isDisplayLineNumbers();
            if (viewLineNumbers != null)
                viewLineNumbersItem.setSelected(viewLineNumbers);
        } else viewLineNumbersItem.setSelected(true);
        viewLineNumbersItem.addActionListener(this::toggleLineNumbers);
        viewMenu.add(viewLineNumbersItem);
        menuBar.add(viewMenu);

        JMenu helpMenu = new JMenu("Help");
        JMenuItem aboutItem = new JMenuItem("About");
        //TODO
        helpMenu.add(aboutItem);
        menuBar.add(helpMenu);
        return menuBar;
    }

    private Map.Entry<ViewModel, JPanel> createTab(boolean prepend) {
        return this.createTab(prepend, null);
    }

    private Map.Entry<ViewModel, JPanel> createTab(boolean prepend, File file) {
        String title;
        if (file == null) {
            if (this.tabPane.getTabCount() > 1)
                title = String.format("Tab %d", this.tabCounter.incrementAndGet());
            else title = "Tab 1";
        } else title = file.getName();
        ViewModel model = new ViewModel();
        this.frame.setTitle(title);
        model.setTitle(title);

        JPanel tab = new JPanel();
        JTextArea textArea = new JTextArea();
        GridBagLayout layout = new GridBagLayout();
        GridBagConstraints c = new GridBagConstraints();
        layout.setConstraints(tab, c);
        tab.setLayout(layout);

        c.fill = GridBagConstraints.HORIZONTAL;
        c.weightx = 1;
        c.weighty = .01;
        c.gridx = 0;
        c.gridy = 0;
        tab.add(model.getFindPanel(), c);
        model.getFindPanel().setVisible(false);

        c.fill = GridBagConstraints.BOTH;
        c.weighty = .989;
        c.gridy = 1;
        JLabel lineLabel = new JLabel(), lineSeparatorLabel = new JLabel(), encodingLabel = new JLabel();
        JPopupMenu popupMenu = this.createContextMenu();

        this.updateCaretPosition(textArea, lineLabel);
        lineSeparatorLabel.setText(this.getLineSeparator());
        if (file == null)
            encodingLabel.setText(Charset.defaultCharset().name());
        else try (InputStream inputStream = new FileInputStream(file);
                  InputStreamReader reader = new InputStreamReader(inputStream)) {
            encodingLabel.setText(reader.getEncoding());
        } catch (IOException e) {
            throw new RuntimeException(e);
        }

        Document document = textArea.getDocument();
        UndoManager undoManager = new UndoManager();
        textArea.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseReleased(MouseEvent e) {
                if (e.isPopupTrigger())
                    popupMenu.show(e.getComponent(), e.getX(), e.getY());
            }
        });
        document.addUndoableEditListener(undoManager);

        textArea.getActionMap().put("Undo", new AbstractAction("Undo") {
            @Override
            public void actionPerformed(ActionEvent evt) {
                try {
                    if (undoManager.canUndo()) {
                        undoManager.undo();
                    }
                } catch (CannotUndoException e) {
                }
            }
        });

        textArea.getInputMap().put(KeyStroke.getKeyStroke(KeyEvent.VK_Z, InputEvent.CTRL_DOWN_MASK), "Undo");

        textArea.getActionMap().put("Redo", new AbstractAction("Redo") {
            @Override
            public void actionPerformed(ActionEvent evt) {
                try {
                    if (undoManager.canRedo()) {
                        undoManager.redo();
                    }
                } catch (CannotRedoException e) {
                }
            }
        });

        textArea.getInputMap().put(KeyStroke.getKeyStroke(KeyEvent.VK_Y, InputEvent.CTRL_DOWN_MASK), "Redo");
        textArea.addCaretListener(e -> this.updateCaretPosition(textArea, lineLabel));

        JScrollPane scrollPane = new JScrollPane(textArea);
        TextLineNumber lineNumber = new TextLineNumber(textArea, 3);
        lineNumber.setUpdateFont(true);
        scrollPane.setRowHeaderView(lineNumber);
        tab.add(scrollPane, c);

        JPanel statusPanel = new JPanel();
        statusPanel.add(lineLabel);
        statusPanel.add(Box.createHorizontalGlue());
        statusPanel.add(lineSeparatorLabel);
        statusPanel.add(Box.createHorizontalGlue());
        statusPanel.add(encodingLabel);
        statusPanel.add(Box.createHorizontalGlue());
        c.weighty = .0001;
        c.gridy = 2;
        tab.add(statusPanel, c);

        if (!prepend)
            this.tabPane.addTab(title, tab);
        else this.tabPane.insertTab(title, null, tab, null, this.tabPane.getTabCount() - 1);

        this.setupClosableTabs(title);
        model.setUndoManager(undoManager);
        model.setTab(tab);
        model.setStatusBar(statusPanel);
        model.setTextEditor(textArea);
        model.setScrollPane(scrollPane);

        Settings settings = this.loadSettings();
        if (settings != null) {
            String font = settings.getFont();
            Integer fontStyle = settings.getFontStyle();
            Integer fontSize = settings.getFontSize();
            Boolean wordWrap = settings.isWordWrap();
            Boolean displayStatusBar = settings.isDisplayStatusBar();
            Boolean displayLineNumbers = settings.isDisplayLineNumbers();
            if (wordWrap != null)
                textArea.setLineWrap(wordWrap);
            if (font != null && fontStyle != null && fontSize != null)
                textArea.setFont(new Font(font, fontStyle, fontSize));
            if (displayLineNumbers != null) {
                if (displayLineNumbers) {
                    TextLineNumber textLineNumber = new TextLineNumber(model.getTextEditor(), 3);
                    textLineNumber.setUpdateFont(true);
                    scrollPane.setRowHeaderView(textLineNumber);
                } else scrollPane.setRowHeaderView(null);
            }
            if (displayStatusBar != null)
                model.getStatusBar().setVisible(displayStatusBar);
        }

        textArea.grabFocus();
        this.viewModels.add(model);
        return new AbstractMap.SimpleEntry<>(model, tab);
    }

    private void addTabButton() {
        this.tabPane.addTab(null, FontIcon.of(FontAwesomeSolid.PLUS, 12), new JPanel());
        this.tabPane.getModel().addChangeListener(this::tabStateChanged);
    }

    private Settings loadSettings() {
        try {
            JAXBContext context = JAXBContext.newInstance(Settings.class);
            Unmarshaller unmarshaller = context.createUnmarshaller();
            Path path = Paths.get(this.getClass().getProtectionDomain().getCodeSource().getLocation().toURI())
                    .getParent()
                    .resolve("settings.xml");
            File file = path.toFile();
            if (file.exists())
                return unmarshaller.unmarshal(new StreamSource(file), Settings.class).getValue();
            return null;
        } catch (JAXBException | URISyntaxException e) {
            throw new RuntimeException(e);
        }
    }

    private void saveSettings(Settings settings) {
        try {
            JAXBContext context = JAXBContext.newInstance(Settings.class);
            Settings s = this.loadSettings();
            Marshaller marshaller = context.createMarshaller();
            if (s == null)
                s = new Settings();
            if (settings != null) {
                String font = settings.getFont();
                Integer fontSize = settings.getFontSize();
                Integer fontStyle = settings.getFontStyle();
                Boolean displayLineNumbers = settings.isDisplayLineNumbers();
                Boolean wordWrap = settings.isWordWrap();
                Boolean displayStatusBar = settings.isDisplayStatusBar();

                if (font != null)
                    s.setFont(font);
                if (fontSize != null)
                    s.setFontSize(fontSize);
                if (fontStyle != null)
                    s.setFontStyle(fontStyle);
                if (displayLineNumbers != null)
                    s.setDisplayLineNumbers(displayLineNumbers);
                if (wordWrap != null)
                    s.setWordWrap(wordWrap);
                if (displayStatusBar != null)
                    s.setDisplayStatusBar(displayStatusBar);
            }
            Path path = Paths.get(this.getClass().getProtectionDomain().getCodeSource().getLocation().toURI())
                    .getParent()
                    .resolve("settings.xml");
            marshaller.marshal(s, path.toFile());
        } catch (JAXBException | URISyntaxException e) {
            throw new RuntimeException(e);
        }
    }

    private void createFindPane(boolean containsReplace) {
        ViewModel viewModel = this.getCurrentView();
        JPanel findPanel = viewModel.getFindPanel();
        JButton searchUpButton = viewModel.getSearchUpButton();
        if (searchUpButton.getActionListeners().length == 0)
            searchUpButton.addActionListener(this::searchUpAction);
        JButton searchDownButton = viewModel.getSearchDownButton();
        if (searchDownButton.getActionListeners().length == 0)
            searchDownButton.addActionListener(this::searchDownAction);
        JCheckBox matchCaseCheckBox = viewModel.getMatchCaseCheckBox();
        JCheckBox regexCheckBox = viewModel.getRegexCheckBox();
        JCheckBox wholeWordCheckBox = viewModel.getWholeWordCheckBox();
        JPlaceholderTextField searchField = viewModel.getSearchField();
        JPlaceholderTextField replaceField = viewModel.getReplaceField();
        JButton replaceButton = viewModel.getReplaceButton();
        if (replaceButton.getActionListeners().length == 0)
            replaceButton.addActionListener(this::replaceNextAction);
        JButton replaceAllButton = viewModel.getReplaceAllButton();
        if (replaceAllButton.getActionListeners().length == 0)
            replaceAllButton.addActionListener(this::replaceAllAction);
        findPanel.setLayout(new GridBagLayout());
        // creates a constraints object
        GridBagConstraints findConstraints = new GridBagConstraints();
        findConstraints.fill = GridBagConstraints.HORIZONTAL;
        findConstraints.weightx = .9;
        findConstraints.gridx = 0;
        findConstraints.gridy = 0;
        searchField.setPlaceholder("Find");
        findPanel.add(searchField, findConstraints);
        findConstraints.fill = GridBagConstraints.NONE;
        findConstraints.gridx = 1;
        findConstraints.weightx = .1;
        JPanel checkBoxPanel = new JPanel();
        checkBoxPanel.add(viewModel.getSearchOccurrencesLabel());
        checkBoxPanel.add(searchUpButton);
        checkBoxPanel.add(searchDownButton);
        checkBoxPanel.add(matchCaseCheckBox);
        checkBoxPanel.add(regexCheckBox);
        checkBoxPanel.add(wholeWordCheckBox);
        JButton closeFindPanelButton = new JButton(FontIcon.of(FontAwesomeSolid.TIMES));
        if (closeFindPanelButton.getActionListeners().length == 0)
            closeFindPanelButton.addActionListener(e -> this.findAction(null));
        checkBoxPanel.add(closeFindPanelButton);
        findPanel.add(checkBoxPanel, findConstraints);

        if (containsReplace) {
            findConstraints.fill = GridBagConstraints.HORIZONTAL;
            findConstraints.weightx = .9;
            findConstraints.gridx = 0;
            findConstraints.gridy = 1;
            replaceField.setPlaceholder("Replace");
            findPanel.add(replaceField, findConstraints);
            findConstraints.fill = GridBagConstraints.NONE;
            findConstraints.weightx = .1;
            findConstraints.gridx = 1;
            checkBoxPanel = new JPanel();
            checkBoxPanel.add(replaceButton);
            checkBoxPanel.add(replaceAllButton);
            findPanel.add(checkBoxPanel, findConstraints);
        }
    }

    private void tabStateChanged(ChangeEvent e) {
        if (!this.ignore) {
            this.ignore = true;
            try {
                int selected = this.tabPane.getSelectedIndex();
                FontIcon icon = (FontIcon) this.tabPane.getIconAt(selected);
                if (icon != null && FontAwesomeSolid.PLUS.getCode() == icon.getIkon().getCode() &&
                        selected == this.tabPane.getTabCount() - 1) {
                    Map.Entry<ViewModel, JPanel> tabEntry = this.createTab(false);
                    JPanel pane = tabEntry.getValue();
                    String tl = tabEntry.getKey().getTitle();
                    this.tabPane.insertTab(tl, null, pane, null, this.tabPane.getTabCount() - 2);
                    this.tabPane.setSelectedComponent(pane);
                    this.setupClosableTabs(tl);
                }
            } finally {
                this.ignore = false;
            }
        }
    }

    private void setupClosableTabs(String title) {
        int index = this.tabPane.indexOfTab(title);
        JPanel pnlTab = new JPanel(new GridBagLayout());
        pnlTab.setOpaque(false);
        JLabel lblTitle = new JLabel(title);
        JButton btnClose = new JButton();
        btnClose.setIcon(FontIcon.of(FontAwesomeSolid.TIMES, 12));
        CompoundBorder border = BorderFactory.createCompoundBorder(BorderFactory
                .createEmptyBorder(), BorderFactory.createEmptyBorder(2, 2, 0, 2));
        btnClose.setBorder(border);
        btnClose.setContentAreaFilled(false);
        btnClose.setFocusable(false);
        btnClose.addActionListener(e -> this.removeTabByTitle(title));

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.gridx = 0;
        gbc.gridy = 0;
        gbc.weightx = 1;
        gbc.insets = new Insets(0, 10, 0, 1);

        pnlTab.add(lblTitle, gbc);

        gbc.gridx++;
        gbc.weightx = 0;
        pnlTab.add(btnClose, gbc);

        this.tabPane.setTabComponentAt(index, pnlTab);
    }

    private void setupMiddleMouseListener() {
        this.tabPane.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                if (tabPane.getBoundsAt(tabPane.getSelectedIndex()).contains(e.getPoint())) {
                    int index = tabPane.indexAtLocation(e.getX(), e.getY());
                    if (tabPane.getTabCount() > 2 && SwingUtilities.isMiddleMouseButton(e)) {
                        if (index != -1) {
                            String title = tabPane.getTitleAt(index);
                            tabPane.removeTabAt(index);
                            tabPane.setSelectedComponent(tabPane.getComponentAt(tabPane.getTabCount() - 2));
                            for (Iterator<ViewModel> iterator = viewModels.iterator(); iterator.hasNext(); ) {
                                ViewModel viewModel = iterator.next();
                                if (viewModel.getTitle().equals(title))
                                    iterator.remove();
                            }
                        }
                    } else if (index != -1) {
                        String title = tabPane.getTitleAt(index);
                        frame.setTitle(title);
                    }
                }
            }
        });
    }

    private void removeCurrentTab() {
        if (this.tabPane.getTabCount() <= 2) return;
        this.viewModels.remove(this.tabPane.getSelectedIndex());
        this.tabPane.remove(this.tabPane.getSelectedComponent());
        this.tabPane.setSelectedComponent(this.tabPane.getComponentAt(this.tabPane.getTabCount() - 2));
    }

    private void removeTabByTitle(String title) {
        if (this.tabPane.getTabCount() <= 2) return;
        for (Iterator<ViewModel> iterator = this.viewModels.iterator(); iterator.hasNext(); ) {
            ViewModel viewModel = iterator.next();
            if (viewModel.getTitle().equals(title)) {
                iterator.remove();
                this.tabPane.remove(viewModel.getTab());
            }
        }
        this.tabPane.setSelectedComponent(this.tabPane.getComponentAt(this.tabPane.getTabCount() - 2));
    }

    private void closeAllDuplicateTabs() {
        String selectedTitle = this.tabPane.getTitleAt(this.tabPane.getSelectedIndex());
        Set<String> checker = new HashSet<>();
        for (int i = 0; i < this.tabPane.getTabCount(); i++) {
            if (!checker.add(this.tabPane.getTitleAt(i)))
                this.tabPane.removeTabAt(i);
        }
        checker.clear();
        for (Iterator<ViewModel> iterator = this.viewModels.iterator(); iterator.hasNext(); ) {
            ViewModel viewModel = iterator.next();
            File backingFile = viewModel.getBackingFile();
            if (backingFile != null && !checker.add(backingFile.getPath()))
                iterator.remove();
        }
        this.tabPane.setSelectedIndex(this.tabPane.indexOfTab(selectedTitle));
    }

    private ViewModel getCurrentView() {
        return this.viewModels.get(this.tabPane.getSelectedIndex());
    }

    private JTextArea getCurrentTextArea() {
        return this.getCurrentView().getTextEditor();
    }

    private void undoAction(ActionEvent event) {
        ViewModel viewModel = this.getCurrentView();
        UndoManager undoManager = viewModel.getUndoManager();
        if (undoManager.canUndo())
            undoManager.undo();
    }

    private void redoAction(ActionEvent event) {
        ViewModel viewModel = this.getCurrentView();
        UndoManager undoManager = viewModel.getUndoManager();
        if (undoManager.canRedo())
            undoManager.redo();
    }

    private void cutAction(ActionEvent event) {
        JTextArea textArea = this.getCurrentTextArea();
        textArea.cut();
    }

    private void copyAction(ActionEvent event) {
        JTextArea textArea = this.getCurrentTextArea();
        textArea.copy();
    }

    private void pasteAction(ActionEvent event) {
        JTextArea textArea = this.getCurrentTextArea();
        textArea.paste();
    }

    private void selectAllAction(ActionEvent event) {
        JTextArea textArea = this.getCurrentTextArea();
        textArea.selectAll();
    }

    private void deleteAction(ActionEvent event) {
        JTextArea textArea = this.getCurrentTextArea();
        textArea.replaceSelection("");
    }

    private void openFile() {
        JFileChooser chooser = new JFileChooser();
        chooser.setFileFilter(new FileNameExtensionFilter("Text File", "txt"));
        chooser.setFileFilter(chooser.getAcceptAllFileFilter());
        if (chooser.showOpenDialog(this.frame) == JFileChooser.APPROVE_OPTION) {
            this.openFile(chooser.getSelectedFile());
            this.closeAllDuplicateTabs();
        }
    }

    private JPanel openFile(File file) {
        ViewModel model = this.createTab(true, file).getKey();
        model.setBackingFile(file);
        try {
            model.setBackingFileContent(String.join("\n", Files.readAllLines(file.toPath())));
            for (ViewModel viewModel : this.viewModels) {
                if (viewModel.getTitle().equals(model.getTitle()) &&
                        !file.getPath().equals(viewModel.getBackingFile().getPath())) {
                    model.setTitle(file.getPath());
                    this.frame.setTitle(model.getTitle());
                    break;
                }
            }
            JPanel tab = model.getTab();
            this.tabPane.setSelectedComponent(tab);
            JTextArea textEditor = model.getTextEditor();
            textEditor.setText(String.join("\n", Files.readAllLines(file.toPath())));
            textEditor.setCaretPosition(0);
            return tab;
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }

    private void saveFile() {
        ViewModel currentViewModel = this.getCurrentView();
        File savedFile = this.saveFile(currentViewModel);
        if (savedFile != null) {
            this.openFile(savedFile);
            this.tabPane.removeTabAt(this.viewModels.indexOf(currentViewModel));
            this.setupClosableTabs(savedFile.getName());
            this.viewModels.remove(currentViewModel);
        }
    }

    private void saveFileAs() {
        ViewModel currentViewModel = this.getCurrentView();
        File savedFile = this.saveFileAs(currentViewModel);
        if (savedFile != null)
            this.openFile(savedFile);
    }

    /**
     * NOTE: Never call this method
     */
    private File saveFile(ViewModel viewModel) {
        try {
            File backingFile = viewModel.getBackingFile();
            if (backingFile == null)
                backingFile = this.saveFileAs(viewModel);
            else try (Writer writer = new FileWriter(backingFile)) {
                writer.write(viewModel.getTextEditor().getText());
            }
            return backingFile;
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }

    /**
     * NOTE: Never call this method
     */
    private File saveFileAs(ViewModel viewModel) {
        try {
            JFileChooser chooser = new JFileChooser();
            chooser.setFileFilter(new FileNameExtensionFilter("Text file", "txt"));
            chooser.setFileFilter(chooser.getAcceptAllFileFilter());
            if (chooser.showSaveDialog(viewModel.getTab()) == JFileChooser.APPROVE_OPTION) {
                File selectedFile = chooser.getSelectedFile();
                try (Writer writer = new FileWriter(selectedFile)) {
                    writer.write(viewModel.getTextEditor().getText());
                    return selectedFile;
                }
            }
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
        return null;
    }

    private void toggleWordWrap(ActionEvent event) {
        for (ViewModel viewModel : this.viewModels) {
            JTextArea textArea = viewModel.getTextEditor();
            if (event.getSource() instanceof JCheckBoxMenuItem) {
                JCheckBoxMenuItem checkBoxMenuItem = (JCheckBoxMenuItem) event.getSource();
                textArea.setLineWrap(checkBoxMenuItem.isSelected());
                Settings settings = new Settings();
                settings.setWordWrap(checkBoxMenuItem.isSelected());
                this.saveSettings(settings);
            }
        }
    }

    private void updateFontAction(ActionEvent event) {
        JFontChooser fontChooser = new JFontChooser();
        int result = fontChooser.showDialog(this.frame);
        if (result == JFontChooser.OK_OPTION) {
            Font font = fontChooser.getSelectedFont();
            for (ViewModel viewModel : this.viewModels)
                viewModel.getTextEditor().setFont(font);
            Settings settings = new Settings();
            settings.setFont(font.getFontName());
            settings.setFontStyle(font.getStyle());
            settings.setFontSize(font.getSize());
            this.saveSettings(settings);
        }
    }

    private void toggleLineNumbers(ActionEvent event) {
        for (ViewModel viewModel : this.viewModels) {
            if (event.getSource() instanceof JCheckBoxMenuItem) {
                JCheckBoxMenuItem checkBoxMenuItem = (JCheckBoxMenuItem) event.getSource();
                JScrollPane scrollPane = viewModel.getScrollPane();
                if (checkBoxMenuItem.isSelected()) {
                    TextLineNumber lineNumber = new TextLineNumber(viewModel.getTextEditor(), 3);
                    lineNumber.setUpdateFont(true);
                    scrollPane.setRowHeaderView(lineNumber);
                } else scrollPane.setRowHeaderView(null);
                Settings settings = new Settings();
                settings.setDisplayLineNumbers(checkBoxMenuItem.isSelected());
                this.saveSettings(settings);
            }
        }
    }

    private void toggleStatusBar(ActionEvent event) {
        for (ViewModel viewModel : this.viewModels) {
            if (event.getSource() instanceof JCheckBoxMenuItem) {
                JCheckBoxMenuItem checkBoxMenuItem = (JCheckBoxMenuItem) event.getSource();
                viewModel.getStatusBar().setVisible(checkBoxMenuItem.isSelected());
                Settings settings = new Settings();
                settings.setDisplayStatusBar(checkBoxMenuItem.isSelected());
                this.saveSettings(settings);
            }
        }
    }

    private void dateTimeAction(ActionEvent event) {
        JTextArea textArea = this.getCurrentTextArea();
        DateTimeFormatter formatter = DateTimeFormatter.ofLocalizedDateTime(FormatStyle.SHORT)
                .withLocale(new Locale(System.getProperty("user.language")));
        textArea.insert(formatter.format(LocalDateTime.now()), textArea.getCaretPosition());
    }

    private void findAction(ActionEvent event) {
        this.toggleFindPanel(false);
    }

    private void replaceAction(ActionEvent event) {
        this.toggleFindPanel(true);
    }

    private void toggleFindPanel(boolean withReplace) {
        ViewModel viewModel = this.getCurrentView();
        boolean toggleVisibility = !viewModel.getFindPanel().isVisible();
        viewModel.getFindPanel().setVisible(toggleVisibility);

        if (toggleVisibility) {
            this.createFindPane(withReplace);
            viewModel.getSearchField().requestFocusInWindow();
        } else {
            this.clearHighlights();
            viewModel.getFindPanel().removeAll();
            this.getCurrentTextArea().requestFocusInWindow();
        }
    }

    private void searchUpAction(ActionEvent event) {
        this.navigateSearch(false);
    }

    private void searchDownAction(ActionEvent event) {
        this.navigateSearch(true);
    }

    private void navigateSearch(boolean forward) {
        try {
            ViewModel vm = this.getCurrentView();
            JTextArea textArea = this.getCurrentTextArea();
            String searchText = vm.getSearchField().getText();

            List<Integer> matches = this.findMatches(
                    textArea.getText(), searchText,
                    !vm.getMatchCaseCheckBox().isSelected(),
                    vm.getRegexCheckBox().isSelected(),
                    vm.getWholeWordCheckBox().isSelected()
            );

            this.updateSearchResults(vm, textArea, matches, searchText, forward);
        } catch (BadLocationException e) {
            throw new RuntimeException(e);
        }
    }

    private void replaceNextAction(ActionEvent event) {
        try {
            ViewModel vm = this.getCurrentView();
            JTextArea textArea = this.getCurrentTextArea();

            String searchText = vm.getSearchField().getText();
            String replacement = vm.getReplaceField().getText();

            List<Integer> matches = this.findMatches(
                    textArea.getText(), searchText,
                    !vm.getMatchCaseCheckBox().isSelected(),
                    vm.getRegexCheckBox().isSelected(),
                    vm.getWholeWordCheckBox().isSelected()
            );

            if (!matches.isEmpty()) {
                vm.setSearchIndex((vm.getSearchIndex() + 1) % matches.size());
                int idx = matches.get(vm.getSearchIndex());
                int end = idx + searchText.length();

                textArea.replaceRange(replacement, idx, end);
                this.highlightMatch(textArea, idx, replacement.length());
                this.updateResultLabel(vm, matches.size());
            } else {
                vm.getSearchOccurrencesLabel().setText("0 results");
            }
        } catch (BadLocationException e) {
            throw new RuntimeException(e);
        }
    }

    private void replaceAllAction(ActionEvent event) {
        try {
            ViewModel vm = this.getCurrentView();
            JTextArea textArea = this.getCurrentTextArea();

            String searchText = vm.getSearchField().getText();
            String replacement = vm.getReplaceField().getText();

            List<Integer> matches = this.findMatches(
                    textArea.getText(), searchText,
                    !vm.getMatchCaseCheckBox().isSelected(),
                    vm.getRegexCheckBox().isSelected(),
                    vm.getWholeWordCheckBox().isSelected()
            );

            if (!matches.isEmpty()) {
                this.clearHighlights();
                int offset = 0; // adjust indices as replacements change length
                for (int idx : matches) {
                    int adjustedIdx = idx + offset;
                    int end = adjustedIdx + searchText.length();
                    textArea.replaceRange(replacement, adjustedIdx, end);
                    this.highlightMatch(textArea, adjustedIdx, replacement.length());
                    offset += replacement.length() - searchText.length();
                }
                this.updateResultLabel(vm, matches.size());
            } else vm.getSearchOccurrencesLabel().setText("0 results");
        } catch (BadLocationException e) {
            throw new RuntimeException(e);
        }
    }

    /* ---------- Helpers ---------- */
    private List<Integer> findMatches(String haystack, String needle,
                                      boolean ignoreCase, boolean useRegex, boolean matchWord) {
        List<Integer> indices = new ArrayList<>();
        if (needle.isEmpty())
            return indices;

        String patternStr;

        if (useRegex)
            patternStr = needle;
        else patternStr = Pattern.quote(needle);

        if (matchWord)
            patternStr = String.format("\\b%s\\b", patternStr);

        Pattern pattern;
        if (ignoreCase)
            pattern = Pattern.compile(patternStr, Pattern.CASE_INSENSITIVE);
        else pattern = Pattern.compile(patternStr);
        Matcher matcher = pattern.matcher(haystack);

        while (matcher.find())
            indices.add(matcher.start());

        return indices;
    }

    private void updateSearchResults(ViewModel vm, JTextArea textArea,
                                     List<Integer> matches, String searchText,
                                     boolean forward) throws BadLocationException {
        if (matches.isEmpty()) {
            vm.getSearchOccurrencesLabel().setText("0 results");
            this.clearHighlights();
            return;
        }

        int index = vm.getSearchIndex();
        if (forward)
            index = (index + 1) % matches.size();
        else index = (index - 1 + matches.size()) % matches.size();
        vm.setSearchIndex(index);

        int start = matches.get(index);
        int end = start + searchText.length();

        this.clearHighlights();
        this.highlightMatch(textArea, start, searchText.length());
        textArea.setCaretPosition(end);

        this.updateResultLabel(vm, matches.size());
    }

    private void updateResultLabel(ViewModel vm, int total) {
        vm.getSearchOccurrencesLabel().setText(
                String.format("%d/%d", vm.getSearchIndex() + 1, total)
        );
    }

    private void highlightMatch(JTextArea textArea, int start, int length) throws BadLocationException {
        Highlighter highlighter = textArea.getHighlighter();
        Highlighter.HighlightPainter painter = new DefaultHighlighter.DefaultHighlightPainter(Color.yellow);
        highlighter.addHighlight(start, start + length, painter);
    }

    private void clearHighlights() {
        this.getCurrentTextArea().getHighlighter().removeAllHighlights();
    }

    private void goToLineAction(ActionEvent event) {
        JTextArea textEditor = this.getCurrentTextArea();
        Frame frame = JOptionPane.getFrameForComponent(textEditor);

        Map.Entry<Integer, Integer> caretPosition = this.getCaretPosition(textEditor);
        Object goTo = JOptionPane.showInputDialog(
                frame, "Go to line", "Go to line", JOptionPane.QUESTION_MESSAGE,
                UIManager.getIcon("OptionPane.questionIcon"),
                null, caretPosition.getKey() + 1
        );
        if (goTo != null) {
            SwingUtilities.invokeLater(new Runnable() {
                @Override
                public void run() {
                    try {
                        int y = Integer.parseInt(String.valueOf(goTo)) - 1;
                        //viewModel.getScrollPane().getVerticalScrollBar().setValue(textEditor.yForLine(y));
                        textEditor.setCaretPosition(textEditor.getLineStartOffset(y));
                        textEditor.requestFocusInWindow();
                    } catch (BadLocationException | NumberFormatException e) {
                        UIManager.getLookAndFeel().provideErrorFeedback(textEditor);
                        JOptionPane.showMessageDialog(
                                frame, "Invalid line", "Go to line", JOptionPane.ERROR_MESSAGE
                        );
                        throw new RuntimeException(e);
                    }
                }
            });
        }
    }

    private Map.Entry<Integer, Integer> getCaretPosition(JTextArea textArea) {
        try {
            int caretPosition = textArea.getCaretPosition();
            int row = textArea.getLineOfOffset(caretPosition);
            int col = caretPosition - textArea.getLineStartOffset(row);
            return new AbstractMap.SimpleEntry<>(row, col);
        } catch (BadLocationException ex) {
            throw new RuntimeException(ex);
        }
    }

    private void updateCaretPosition(JTextArea textArea, JLabel lineLabel) {
        Map.Entry<Integer, Integer> caretPosition = this.getCaretPosition(textArea);
        lineLabel.setText(String.format("Ln %d, Col %d", caretPosition.getKey() + 1, caretPosition.getValue() + 1));
    }

    private String getLineSeparator() {
        String sep = System.lineSeparator();
        switch (sep) {
            case "\r\n":
                return "CRLF (\\r\\n)";
            case "\n":
                return "LF (\\n)";
            case "\r":
                return "CR (\\r)";
            default:
                return sep.replace("\r", "\\r").replace("\n", "\\n");
        }
    }

    private boolean exitAction(ActionEvent event) {
        // Collect unsaved view models
        List<ViewModel> unsavedViewModels = new ArrayList<>();
        List<String> unsavedFileNames = new ArrayList<>();

        for (ViewModel viewModel : this.viewModels) {
            // Skip if viewModel is null
            if (viewModel == null) continue;

            // Get the text editor content safely
            String currentContent = null;
            if (viewModel.getTextEditor() != null) {
                currentContent = viewModel.getTextEditor().getText();
            }

            // Skip if we can't get current content
            if (currentContent == null) continue;

            // Get the backing file content for comparison
            String savedContent = viewModel.getBackingFileContent();

            // Determine if the file is dirty
            boolean isDirty;
            File backingFile = viewModel.getBackingFile();

            if (backingFile != null) {
                // For existing files, compare content
                isDirty = !Objects.equals(savedContent, currentContent);
            } else {
                // For new files, check if content is not empty
                isDirty = !currentContent.trim().isEmpty();
            }

            // Add to unsaved list if dirty
            if (isDirty) {
                unsavedViewModels.add(viewModel);
                String name = (backingFile != null) ? backingFile.getName() : viewModel.getTitle();
                unsavedFileNames.add(name);
            }
        }

        // Show save prompt if there are unsaved changes
        if (!unsavedViewModels.isEmpty()) {
            SavePromptDialog dialog = new SavePromptDialog(this.frame, unsavedFileNames);
            int result = dialog.getResult();

            switch (result) {
                case JOptionPane.YES_OPTION:
                    for (ViewModel vm : unsavedViewModels) {
                        File backingFile = vm.getBackingFile();
                        if (backingFile != null) {
                            try (Writer writer = new FileWriter(backingFile)) {
                                writer.write(vm.getTextEditor().getText());
                                // Update the saved content reference after saving
                                vm.setBackingFileContent(vm.getTextEditor().getText());
                            } catch (IOException e) {
                                // Handle error more gracefully
                                JOptionPane.showMessageDialog(frame,
                                        String.format("Error saving file: %s", e.getMessage()),
                                        "Save Error", JOptionPane.ERROR_MESSAGE);
                            }
                        } else {
                            this.saveFileAs(vm);
                        }
                    }
                    return true;

                case JOptionPane.NO_OPTION:
                    this.frame.dispose();
                    return true;

                case JOptionPane.CANCEL_OPTION:
                case JOptionPane.CLOSED_OPTION:
                    return false;
            }
        }

        return true;
    }

    public static void main(String[] args) {
        final JNotepad notepad = new JNotepad();
    }
}