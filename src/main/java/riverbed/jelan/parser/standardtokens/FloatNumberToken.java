package riverbed.jelan.parser.standardtokens;

import riverbed.jelan.lexer.CharSource;
import riverbed.jelan.lexer.ErrorToken;
import riverbed.jelan.lexer.Token;
import riverbed.jelan.lexer.TokenFactory;
import riverbed.jelan.parser.Rule;
import riverbed.jelan.parser.softparser.TokenTypeRule;

public class FloatNumberToken extends AbstractToken {

    private float value;
    
    public FloatNumberToken(String text) {
        super(text);
        value = Float.valueOf(text);
    }

    public static final TokenFactory FACTORY = new TokenFactory() {
        public Token makeToken(CharSource cs) {
            String text = cs.getSaved();
            try {
                return new FloatNumberToken(text);
            }
            catch (NumberFormatException e) {
                return new ErrorToken(text, "Float format error: " + e.getMessage());
            }
        }
    };

    public static final Rule TYPE_RULE = new TokenTypeRule(FloatNumberToken.class);
    
    public float floatValue() {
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
        return this.value == ((FloatNumberToken)other).value;
    }
    
    public int hashCode() {
        return Float.floatToIntBits(value);
    }

    public String toString() {
        return "float(" + text + ")";
    }
}