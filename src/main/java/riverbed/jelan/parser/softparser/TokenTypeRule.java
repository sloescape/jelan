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
package riverbed.jelan.parser.softparser;

import java.util.Objects;

import riverbed.jelan.lexer.Token;
import riverbed.jelan.parser.Parser;
import riverbed.jelan.parser.RuleVisitor;
/**
 * A rule that matches a given class with the class of the current token.  The match
 * is performed using class.isAssignableFrom.
 */
public class TokenTypeRule extends AbstractRule {

    private final Class<? extends Token> theClass;
    
    public TokenTypeRule(Class<? extends Token> theClass){
        super ("type " + theClass.getSimpleName());
        this.theClass = Objects.requireNonNull(theClass, "theClass cannot be null");
    }
    
    public TokenTypeRule(String name, Class<? extends Token> theClass) {
        super(name);
        this.theClass = theClass;
    }

    public Match matches(Parser parser) {
        if (parser.matchesClass(theClass)) {
            parser.nextToken();
            return Match.MATCHED;
        }
        return Match.UNMATCHED;
    }

    public Match require(Parser parser) {
        Token token = parser.currentToken();
        int location = parser.currentLocation();
        if (parser.matchesClass(theClass)) {
            parser.nextToken();
            return Match.MATCHED;
        }
        parser.error("jelan.parseError.tokenTypeRequired", "{2} expected, scanning {3} at {4}", this, token, location);
        return Match.UNMATCHED;
    }
    
    public String toString() {
        String s = super.toString();
        return s == null ? "type(" + theClass.getSimpleName() + ")" : s;
    }

    public void accept(RuleVisitor visitor) {
        visitor.visitTokenTypeRule(this);
    }

    public Class<? extends Token> getTokenType() {
        return theClass;
    }

}
