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
import riverbed.jelan.lexer.Token;
import riverbed.jelan.lexer.TokenFactory;
import riverbed.jelan.parser.Rule;
import riverbed.jelan.parser.softparser.TokenTypeRule;


public class SpecialToken extends AbstractToken {
    
    public SpecialToken(String text) {
        super(text);
    }

    public static final TokenFactory FACTORY = new TokenFactory() {
        public Token makeToken(CharSource cs) {
            return new SpecialToken(cs.getSaved());
        }
    };
    
    public static final Rule TYPE_RULE = new TokenTypeRule(SpecialToken.class);

    public boolean matches(Token token) {
        return equals(token);
    }
    
    public boolean equals(Object other) {
        if (this == other)
            return true;
        if (other == null || !other.getClass().equals(getClass()))
            return false;
        return this.text.equals(((SpecialToken)other).text);
    }
    
    public int hashCode() {
        return text.hashCode();
    }

    public String toString() {
        return "special('" + text + "')";
    }
}
