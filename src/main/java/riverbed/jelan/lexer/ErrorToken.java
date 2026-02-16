package riverbed.jelan.lexer;

/**
 * A pseudo-token used to represent a problem detected while performing lexical analysis. 
 */
public class ErrorToken implements Token, TokenFactory {
    
    private String text;
    private String error;

    /**
     * Construct an error token with the give text and error.
     * @param text
     */
    public ErrorToken(String text, String error) {
        this.text = text;
        this.error = error;
    }

    public boolean matches(Token token) {
        return this.equals(token);
    }
    
    public String toString() {
        return "error(" + error + ")";
    }
    
    public boolean equals(Object other) {
        if (this == other)
            return true;

        if (other == null || !other.getClass().equals(getClass()))
            return false;

        ErrorToken errorToken = (ErrorToken)other;
        return this.text.equals(errorToken.text) && this.error.equals(errorToken.error);
    }

    public int hashCode() {
        return text.hashCode() ^ error.hashCode();
    }
    public String getText() {
        return text;
    }

    public String getError() {
        return error;
    }

    public Token makeToken(CharSource cs) {
        return this;
    }

}
