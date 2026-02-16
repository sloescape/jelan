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

import java.math.BigDecimal;

import riverbed.jelan.lexer.CharSource;
import riverbed.jelan.lexer.ErrorToken;
import riverbed.jelan.lexer.Token;
import riverbed.jelan.lexer.TokenFactory;
import riverbed.jelan.parser.Rule;
import riverbed.jelan.parser.softparser.TokenTypeRule;

/**
 * Token representing a number. It accepts a text string that can be translated to a BigDecimal
 * consisting of an optional sign, '+' ('\u002B') or '-' ('\u002D'), followed by a sequence of zero
 * or more decimal digits ("the integer"), optionally followed by a fraction, optionally followed by
 * an exponent.
 */
public class NumberToken extends AbstractToken {
    
    private BigDecimal value;
    
    public NumberToken(String text) {
        super(text);
        value = new BigDecimal(text);
    }

    public static final TokenFactory FACTORY = new TokenFactory() {
        public Token makeToken(CharSource cs) {
            String text = cs.getSaved();
            try {
                return new NumberToken(text);
            }
            catch (NumberFormatException e) {
                return new ErrorToken(text, "Invalid number format: " + text);
            }
        }
    };

    public static final Rule TYPE_RULE = new TokenTypeRule(NumberToken.class);

    public BigDecimal bigDecimal() {
        return value;
    }

    public boolean matches(Token token) {
        if (this == token)
            return true;
        if (token == null || !token.getClass().equals(getClass()))
            return false;
        return this.value.compareTo(((NumberToken)token).value) == 0;
    }
    
    public boolean equals(Object other) {
        if (this == other)
            return true;
        if (other == null || !other.getClass().equals(getClass()))
            return false;
        return this.value.equals(((NumberToken)other).value);
    }
    
    public int hashCode() {
        return value.hashCode();
    }
    
    public String toString() {
        return "number(" + value + ")";
    }
}
