package riverbed.jelan.parser.standardtokens;

import riverbed.jelan.lexer.CharSource;
import riverbed.jelan.lexer.ErrorToken;
import riverbed.jelan.lexer.Token;
import riverbed.jelan.lexer.TokenFactory;
import riverbed.jelan.parser.Rule;
import riverbed.jelan.parser.softparser.TokenTypeRule;

public class IntNumberToken extends AbstractToken {

    private int value;
    
    public IntNumberToken(String text) {
        super(text);
        value = Integer.decode(text);
    }

    public static final TokenFactory FACTORY = new TokenFactory() {
        public Token makeToken(CharSource cs) {
            String text = cs.getSaved();
            try {
                return new IntNumberToken(text);
            }
            catch (NumberFormatException e) {
                return new ErrorToken(text, "Integer format error: " + e.getMessage());
            }
        }
    };

    public static final Rule TYPE_RULE = new TokenTypeRule(IntNumberToken.class);
    
    public int intValue() {
        return value;
    }

    public boolean matches(Token token) {
        return equals(token);
    }
    
    public boolean equals(Object other) {
        if (this == other)
            return true;
        if (other == null || !other.getClass().equals(getClass()))
            return false;
        return this.value == ((IntNumberToken)other).value;
    }
    
    public String toString() {
        return "integer(" + value + ")";
    }
    
    public int hashCode() {
        return value;
    }
}