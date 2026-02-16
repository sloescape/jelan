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
package riverbed.jelan.lexer;

import riverbed.jelan.parser.Rule;
import riverbed.jelan.parser.softparser.TokenTypeRule;

/**
 * A token representing input that was not matched by the lexer.
 */
public class UnknownToken implements Token {
    
    private String text;

    /**
     * Construct an unknown token with the give text.
     * @param text
     */
    public UnknownToken(String text) {
        this.text = text;
    }

    /**
     * Return a factory that creates an UnknownToken based on the current saved 
     * text in a CharSource.
     */
    public static final TokenFactory FACTORY = new TokenFactory() {
        public Token makeToken(CharSource cs) {
            return new UnknownToken(cs.getSaved());
        }
    };

    public boolean matches(Token token) {
        if (this == token)
            return true;

        if (token == null || !token.getClass().equals(getClass()))
            return false;

        // Constructor verifies text is non-null
        return this.text.equals(((UnknownToken)token).text);
    }
    
    public String toString() {
        return "'" + text + "'";
    }
    
    public boolean equals(Object other) {
        if (this == other)
            return true;

        if (other == null || !other.getClass().equals(getClass()))
            return false;

        // Constructor verifies text is non-null
        return this.text.equals(((UnknownToken)other).text);
    }

    public String getText() {
        return text;
    }
    
    public static final Rule TYPE_RULE = new TokenTypeRule(UnknownToken.class);

}
