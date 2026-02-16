package riverbed.jelan.parser.standardtokens;

import riverbed.jelan.lexer.CharSource;
import riverbed.jelan.lexer.ErrorToken;
import riverbed.jelan.lexer.Token;
import riverbed.jelan.lexer.TokenFactory;
import riverbed.jelan.parser.Rule;
import riverbed.jelan.parser.softparser.TokenTypeRule;


public class LongNumberToken extends AbstractToken {

    private long value;

    public LongNumberToken(String text) {
        super(text);
        value = Long.decode(text);
    }
    
    public static final TokenFactory FACTORY = new TokenFactory() {
        public Token makeToken(CharSource cs) {
            String text = cs.getSaved();
            try {
                return new LongNumberToken(text);
            }
            catch (NumberFormatException e) {
                return new ErrorToken(text, "Long format error: " + e.getMessage());
            }
        }
    };

    public static final Rule TYPE_RULE = new TokenTypeRule(LongNumberToken.class);
    
    public float longValue() {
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
        return this.value == ((LongNumberToken)other).value;
    }

    public int hashCode() {
        return (int)(value ^ (value >>> 32));
    }

    public String toString() {
        return "long(" + value + ")";
    }
}