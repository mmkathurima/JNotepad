package com.github.jnotepad;

import javax.swing.*;
import javax.swing.text.Document;
import java.awt.*;

public class JPlaceholderTextField extends JTextField {
    private String placeholder;

    public JPlaceholderTextField() {
    }

    public JPlaceholderTextField(Document pDoc, String pText, int pColumns) {
        super(pDoc, pText, pColumns);
    }

    public JPlaceholderTextField(final int pColumns) {
        super(pColumns);
    }

    public JPlaceholderTextField(final String pText) {
        super(pText);
    }

    public JPlaceholderTextField(final String pText, final int pColumns) {
        super(pText, pColumns);
    }

    public String getPlaceholder() {
        return this.placeholder;
    }

    @Override
    protected void paintComponent(final Graphics pG) {
        super.paintComponent(pG);

        if (placeholder == null || placeholder.isEmpty() || !getText().isEmpty())
            return;

        final Graphics2D g = (Graphics2D) pG;
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g.setColor(getDisabledTextColor());
        g.drawString(placeholder, getInsets().left, pG.getFontMetrics().getMaxAscent() + getInsets().top);
    }

    public void setPlaceholder(final String s) {
        placeholder = s;
    }
}
