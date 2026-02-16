/* 
 *  Java Embedded Language Analyzer(JELAN)
 *
 *  Copyright (C) 2008 Steve Potter (steve@riverbed.demon.co.uk)
 *
 *  This file is part of the Java Embedded Language Analyzer(JELAN).
 *
 *  JELAN is free software: you can redistribute it and/or modify
 *  it under the terms of the GNU Lesser General Public License as
 *  published by the Free Software Foundation, either version 3 of
 *  the License, or (at your option) any later version.
 *
 *  JELAN is distributed in the hope that it will be useful,
 *  but WITHOUT ANY WARRANTY; without even the implied warranty of
 *  MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the
 *  GNU General Public License for more details.
 *
 *  You should have received a copy of the GNU Lesser General Public
 *  License along with JELAN.  If not, see <http://www.gnu.org/licenses/>.
 */
package riverbed.jelan.parser.standardtokens;

import riverbed.jelan.lexer.CharSource;
import riverbed.jelan.lexer.ErrorToken;
import riverbed.jelan.lexer.Token;
import riverbed.jelan.lexer.TokenFactory;
import riverbed.jelan.parser.Rule;
import riverbed.jelan.parser.softparser.TokenTypeRule;


/** 
 * Token holding a string assumed to start end end with a single string marker character and supporting java backslash escaped characters.  Backslash
 * escaped characters are replaced by the real character in the value.
 */
public class StringToken extends AbstractToken {
    
    String value;
    
    public StringToken(String text) {
        super(text);
        value = getValue(text);
    }
    
    private static String getValue(String text) {
        int inx = 1;
        int start = inx;
        int end = text.length() - 1;
        if (end < 1)
            throw new IllegalArgumentException("Invalid string: " + text);
        StringBuilder sb = null;
        
        while (inx < end) {
            char ch = text.charAt(inx);
            if (ch == '\\') {
                if (sb == null)
                    sb = new StringBuilder();
                sb.append(text.substring(start, inx));
                if (++inx == end)
                    throw new IllegalArgumentException("Invalid escape sequence in string: " + text);
                int i = "btnfr\"\'\\".indexOf(text.charAt(inx));
                if (i < 0)
                    throw new IllegalArgumentException("Invalid escape character in string: " + text);
                sb.append("\b\t\n\f\r\"\'\\".charAt(i));
                start = inx+1;
            }
            inx++;
        }
        if (sb != null)
            return sb.append(text.substring(start, end)).toString();
        else
            return text.substring(1, end);
    }
    
    public static final TokenFactory FACTORY = new TokenFactory() {
        public Token makeToken(CharSource cs) {
            String text = cs.getSaved();
            try {
                return new StringToken(text);
            }
            catch (IllegalArgumentException e) {
                return new ErrorToken(text, e.getMessage());
            }
        }
    };
    
    public static final Rule TYPE_RULE = new TokenTypeRule(StringToken.class);
    
    public String stringValue() {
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
        return value.equals(((StringToken)other).value);
    }
    
    public int hashCode() {
        return value.hashCode();
    }
    
    public String toString() {
        return "string(\'" + value + "\')";
    }
}
