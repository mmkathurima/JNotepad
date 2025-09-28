package com.github.jnotepad;

import javax.xml.bind.annotation.XmlRootElement;
import java.io.Serializable;

@XmlRootElement
public class Settings implements Serializable {
    private String font;
    private Integer fontStyle;
    private Integer fontSize;
    private Boolean displayLineNumbers;
    private Boolean displayStatusBar;
    private Boolean wordWrap;

    public String getFont() {
        return this.font;
    }

    public void setFont(String font) {
        this.font = font;
    }

    public Integer getFontStyle() {
        return this.fontStyle;
    }

    public void setFontStyle(Integer fontStyle) {
        this.fontStyle = fontStyle;
    }

    public Integer getFontSize() {
        return this.fontSize;
    }

    public void setFontSize(Integer fontSize) {
        this.fontSize = fontSize;
    }

    public Boolean isDisplayLineNumbers() {
        return this.displayLineNumbers;
    }

    public void setDisplayLineNumbers(Boolean displayLineNumbers) {
        this.displayLineNumbers = displayLineNumbers;
    }

    public Boolean isDisplayStatusBar() {
        return this.displayStatusBar;
    }

    public void setDisplayStatusBar(Boolean displayStatusBar) {
        this.displayStatusBar = displayStatusBar;
    }

    public Boolean isWordWrap() {
        return this.wordWrap;
    }

    public void setWordWrap(Boolean wordWrap) {
        this.wordWrap = wordWrap;
    }
}
